package com.example.kreyolkeyboard.ouerwuert

import android.content.Context
import com.example.kreyolkeyboard.cloze.ClozeDifficulty
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.random.Random

/** Ce qui décide dans Ouerwuert, sans écran : les phrases retenues, et la phrase qui se refait. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class OuerwuertTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    /** Celles dont les mots sont reliés ; le portugais montre la traduction française. */
    private val LANGUES = listOf("fr", "de", "en")

    private fun phrase(vararg mots: String) =
        Phrase(mots.toList(), ".", mots[1], mapOf("fr" to "Une phrase."), "abc")

    @Test
    fun `le premier mot ne se trahit pas, et un nom garde sa majuscule`() {
        val connus = setOf("deng", "Salz", "Gréngen", "gréngen")
        val f = { m: String -> OuerwuertData.sansMajuscule(m) { it in connus } }
        assertEquals("deng", f("Deng"))
        assertEquals("Salz", f("Salz"))
        assertEquals("d'Kanner", f("D'Kanner"))
        assertEquals("am", f("Am"))
        assertNull("le dictionnaire ne tranche pas", f("Gréngen"))
        assertNull("mot inconnu", f("Dovu"))
    }

    @Test
    fun `une virgule, une phrase trop longue ou sans son ne se jouent pas`() {
        fun q(s: String, son: String? = "abc") =
            ClozeQuestion(s, "mir", listOf("mir"), ClozeDifficulty.values()[0], "", mapOf("fr" to "x"), son)
        val p = { q: ClozeQuestion -> OuerwuertData.phrase(q) { it == "haut" } }
        val bonne = p(q("Haut schaffe ___ am Gaart."))!!
        assertEquals(listOf("haut", "schaffe", "mir", "am", "Gaart"), bonne.mots)
        assertEquals(".", bonne.fin)
        assertEquals("mir", bonne.reponse)
        assertNull(p(q("Haut, schaffe ___ am Gaart.")))
        assertNull(p(q("Haut schaffe ___ am Gaart.", son = null)))
        assertNull(p(q("Haut ___ am Gaart.")))
        assertNull(p(q("Haut schaffe ___ am Gaart an a a a a a.")))
    }

    @Test
    fun `les phrases livrees suffisent a chaque niveau`() {
        val toutes = OuerwuertData.charger(ctx)
        CrosswordDifficulty.values().forEach { niveau ->
            val n = toutes.count { it.niveau == niveau }
            assertTrue("$niveau : $n phrases", n >= 150)
        }
        toutes.forEach {
            assertTrue(it.mots.size in 5..9)
            assertTrue(it.mots.all(String::isNotBlank))
            assertTrue(it.son.isNotBlank())
            // Le mot de la carte est bien dans la phrase.
            assertTrue("${it.reponse} dans ${it.mots}", it.mots.any { m -> m.contains(it.reponse, ignoreCase = true) })
        }
    }

    @Test
    fun `une partie prend d'abord les phrases qui s'entendent, et les melange`() {
        val toutes = (1..40).map { phrase("a$it", "b", "c", "d", "e").copy(son = "s$it") }
        val gardees = setOf("s3", "s17", "s29")
        val partie = OuerwuertData.tirer(toutes, CrosswordDifficulty.FACILE, Random(1)) { it.son in gardees }
        assertEquals(10, partie.size)
        assertEquals(10, partie.map { it.son }.toSet().size)
        assertTrue(partie.map { it.son }.containsAll(gardees))
        partie.forEach {
            assertEquals(it.mots.indices.toList(), it.melange.sorted())
            assertNotEquals("déjà dans l'ordre", it.mots, it.melange.map { i -> it.mots[i] })
        }
        assertTrue(OuerwuertData.tirer(toutes, CrosswordDifficulty.DIFFICILE).isEmpty())
    }

    @Test
    fun `seuls les mots mal places se signalent, et on corrige sans recommencer`() {
        val c = Chantier(phrase("mir", "ginn", "haut", "an", "d'Stad"))
        listOf(0, 2, 1, 3).forEach { assertTrue(c.poser(it) >= 0) }
        assertEquals("rien avant la fin", emptySet<Int>(), c.malPlacees)
        c.poser(4)
        assertFalse(c.juste)
        assertTrue(c.ratee)
        assertEquals(setOf(1, 2), c.malPlacees)
        assertTrue(c.reprendre(1)); assertTrue(c.reprendre(2))
        assertEquals("le trou de gauche d'abord", 1, c.poser(1))
        c.poser(2)
        assertTrue(c.juste)
        assertTrue("la faute reste comptée", c.ratee)
        assertFalse("finie, elle ne bouge plus", c.reprendre(0))
    }

    @Test
    fun `deux mots identiques se valent`() {
        val c = Chantier(phrase("an", "du", "an", "ech", "och"))
        listOf(2, 1, 0, 3, 4).forEach { c.poser(it) }
        assertTrue(c.juste)
        assertFalse(c.ratee)
    }

    @Test
    fun `une tuile ne se pose pas deux fois`() {
        val c = Chantier(phrase("a", "b", "c", "d", "e"))
        assertEquals(0, c.poser(3))
        assertEquals(-1, c.poser(3))
    }

    @Test
    fun `au troisieme essai rate, la phrase s'affiche`() {
        val c = Chantier(phrase("mir", "ginn", "haut"))
        listOf(1, 0, 2).forEach { c.poser(it) }
        repeat(2) {
            assertFalse(c.montree)
            c.reprendre(0); c.reprendre(1)
            c.poser(1); c.poser(0)
        }
        assertTrue(c.montree)
        assertEquals(listOf(0, 1, 2), c.posees)
        assertEquals(emptySet<Int>(), c.malPlacees)
        assertFalse("elle ne bouge plus", c.reprendre(0))
    }

    @Test
    fun `un mot se pose dans la case choisie, et s'echange`() {
        val c = Chantier(phrase("mir", "ginn", "haut", "an", "d'Stad"))
        assertTrue(c.poserDans(3, 3))
        assertEquals(listOf(null, null, null, 3, null), c.posees)
        assertFalse("déjà là", c.poserDans(3, 3))
        assertFalse("hors de la phrase", c.poserDans(0, 5))
        assertTrue("vers une case vide", c.poserDans(3, 0))
        assertEquals(listOf(3, null, null, null, null), c.posees)
        c.poserDans(0, 0)
        assertEquals("l'autre retourne sur la table", listOf(0, null, null, null, null), c.posees)
        c.poserDans(1, 1); c.poserDans(0, 1)
        assertEquals("échangés", listOf(1, 0, null, null, null), c.posees)
        c.poserDans(0, 0)
        listOf(2, 3, 4).forEach { c.poser(it) }
        assertTrue(c.juste)
        assertFalse(c.ratee)
        assertFalse("finie, elle ne bouge plus", c.poserDans(0, 1))
    }

    @Test
    fun `un echange qui range un mot n'est pas un essai rate`() {
        val c = Chantier(phrase("a", "b", "c", "d", "e", "f"))
        listOf(1, 0, 3, 2, 5, 4).forEach { c.poser(it) }
        assertEquals(6, c.malPlacees.size)
        c.poserDans(0, 0); c.poserDans(2, 2)
        assertEquals(setOf(4, 5), c.malPlacees)
        assertFalse(c.montree)
        c.poserDans(4, 4)
        assertTrue(c.juste)
        assertFalse(c.montree)
        assertTrue("la première faute reste comptée", c.ratee)
    }

    @Test
    fun `des echanges au hasard restent des essais`() {
        val c = Chantier(phrase("a", "b", "c", "d"))
        listOf(1, 0, 3, 2).forEach { c.poser(it) }
        c.poserDans(1, 2)
        assertFalse(c.montree)
        c.poserDans(0, 3)
        assertTrue(c.montree)
    }

    @Test
    fun `une phrase trouvee au dernier essai reste au joueur`() {
        val c = Chantier(phrase("mir", "ginn", "haut"))
        listOf(1, 0, 2).forEach { c.poser(it) }
        c.reprendre(0); c.reprendre(1); c.poser(1); c.poser(0)
        c.reprendre(0); c.reprendre(1); c.poser(0); c.poser(1)
        assertTrue(c.juste)
        assertFalse(c.montree)
        c.montrer()
        assertFalse("on ne passe pas une phrase trouvée", c.montree)
    }

    @Test
    fun `l'intrus vient d'ailleurs et ne ressemble a aucun mot de la phrase`() {
        val toutes = OuerwuertData.charger(ctx)
        val partie = (1..20).flatMap { OuerwuertData.tirer(toutes, CrosswordDifficulty.DIFFICILE, Random(it)) }
        partie.forEach { p ->
            val intrus = p.intrus!!
            assertTrue(intrus.length >= 4)
            assertTrue("$intrus dans ${p.mots}", p.mots.none { it.take(3).equals(intrus.take(3), ignoreCase = true) })
            assertEquals(p.tuiles.indices.toList(), p.melange.sorted())
        }
        assertTrue(OuerwuertData.tirer(toutes, CrosswordDifficulty.NORMALE).all { it.intrus == null })
    }

    @Test
    fun `l'intrus pose rend la phrase fausse, et le troisieme essai l'ecarte`() {
        val c = Chantier(phrase("mir", "ginn", "haut").copy(intrus = "Kaffi"))
        listOf(0, 1, 3).forEach { c.poser(it) }
        assertEquals(setOf(2), c.malPlacees)
        repeat(2) { c.reprendre(2); c.poser(3) }
        assertTrue(c.montree)
        assertEquals(listOf(0, 1, 2), c.posees)
    }

    @Test
    fun `chaque phrase a ses mots relies dans les trois langues`() {
        for (p in OuerwuertData.charger(ctx)) for (langue in LANGUES) {
            val liens = p.liens[langue].orEmpty()
            assertTrue("sans liens, $langue : ${p.mots}", liens.isNotEmpty())
            liens.forEach { assertTrue("${p.mots}", it.mots.isNotEmpty() && it.traduits.isNotEmpty()) }
            // Un mot n'est que dans un lien : sinon le toucher en choisirait un au hasard.
            listOf(liens.flatMap { it.mots }, liens.flatMap { it.traduits }).forEach {
                assertEquals("${p.mots}", it.size, it.toSet().size)
            }
            assertTrue("trop peu de liens, $langue : ${p.mots}", liens.sumOf { it.mots.size } * 2 >= p.mots.size)
        }
    }

    @Test
    fun `la traduction se decoupe sans rien perdre`() {
        for (p in OuerwuertData.charger(ctx)) for (langue in LANGUES) {
            val texte = p.traductions.getValue(langue)
            val refait = LiensDeMots.morceaux(texte, langue).joinToString("") { (if (it.colle) "" else " ") + it.texte }
            fun nu(t: String) = t.filterNot { it.isWhitespace() }
            assertEquals(nu(texte), nu(refait))
        }
        val m = LiensDeMots.morceaux("Où est-il ? « L'armoire » !", "fr")
        assertEquals(listOf("Où", "est-il ?", "« L'", "armoire » !"), m.map { it.texte })
        assertEquals(listOf(false, false, false, true), m.map { it.colle })
        assertEquals(listOf("Où", "est-il", "L'", "armoire"), m.map { it.mot })
        // L'apostrophe anglaise reste dans le mot, sauf au bout.
        val anglais = LiensDeMots.morceaux("My friends’ cat can’t swim!", "en")
        assertEquals(listOf("My", "friends’", "cat", "can’t", "swim!"), anglais.map { it.texte })
        assertEquals(listOf("My", "friends", "cat", "can’t", "swim"), anglais.map { it.mot })
    }

    @Test
    fun `un groupe se lit, se retrouve et se cite`() {
        val liens = LiensDeMots.lire("0.0 156.1", 7, 2)
        assertEquals(Lien(setOf(1, 5, 6), setOf(1)), LiensDeMots.lien(liens, MotTouche(true, 5)))
        assertEquals(Lien(setOf(1, 5, 6), setOf(1)), LiensDeMots.lien(liens, MotTouche(false, 1)))
        assertNull(LiensDeMots.lien(liens, MotTouche(true, 2)))
        val mots = listOf("ech", "hunn", "de", "Kaffi", "moies", "am", "léifsten")
        assertEquals("hunn … am léifsten", LiensDeMots.citer(mots, setOf(1, 5, 6)))
        assertEquals("l'eau", LiensDeMots.citer(listOf("l'", "eau"), setOf(0, 1)))
        assertEquals("un rang de trop", emptyList<Lien>(), LiensDeMots.lire("0.0 7.1", 7, 2))
    }
}
