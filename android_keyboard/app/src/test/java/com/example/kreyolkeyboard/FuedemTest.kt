package com.example.kreyolkeyboard

import android.content.Context
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.fuedem.FuedemData
import com.example.kreyolkeyboard.fuedem.FuedemData.Reglage
import com.example.kreyolkeyboard.fuedem.FuedemSession
import com.example.kreyolkeyboard.fuedem.MotJouable
import com.example.kreyolkeyboard.fuedem.Roue
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.random.Random

/** Les règles de Fuedem, et les roues que le dictionnaire livré permet. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr")
class FuedemTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    private fun mots(vararg formes: String) = formes.map { MotJouable(it, 5) }

    @Test
    fun uneLettreNeSertQuUneFoisEtLaMajusculeNeComptePas() {
        assertTrue(FuedemData.sEcritAvec("Sand", "Strand"))
        assertTrue(FuedemData.sEcritAvec("Rand", "strand"))
        assertFalse(FuedemData.sEcritAvec("Radar", "Strand"))
        // Les cinq lettres accentuées sont des lettres à part entière.
        for ((avec, sans) in listOf("Käs" to "kase", "Hëllef" to "helleff", "Kéis" to "kiesen", "schéin" to "scheine",
            "Bréck" to "breck", "Kös" to "kose", "Bünn" to "bunne")) assertFalse(avec, FuedemData.sEcritAvec(avec, sans))
        assertTrue(FuedemData.sEcritAvec("Kéis", "éiskal"))
    }

    @Test
    fun deuxMotsQueSeulUnAccentOuUneMajusculeSepareNeSontPasDemandesEnsemble() {
        val reserve = mots("Rei", "réi", "rei", "Éier", "eier", "frei", "Fréi", "Ier")
        repeat(20) { graine ->
            val roue = FuedemData.composer(reserve, "fréiere", Reglage.FACILE, Random(graine))!!
            val plis = roue.cibles.map { AccentTolerantMatcher.normalize(it) }
            assertEquals(roue.cibles.toString(), plis.size, plis.toSet().size)
            // Un même tracé ne vaut jamais deux mots, en plus compris.
            val traces = (roue.cibles + roue.enPlus).map { it.lowercase() }
            assertEquals(traces.size, traces.toSet().size)
        }
    }

    @Test
    fun unTraceRendLaFormeDuDictionnaire() {
        val s = FuedemSession(Roue("Strand", "strand".toList(), listOf("sat", "Sand", "Strand"), setOf("Stand")))
        assertEquals(FuedemSession.Verdict.TROUVE, s.essayer("sand"))
        assertEquals(setOf("Sand"), s.trouves)
        assertEquals(FuedemSession.Verdict.DEJA_TROUVE, s.essayer("SAND"))
        assertEquals("Stand", s.forme("stand"))
        assertFalse("un mot en plus n'est pas attendu", s.attendu("stand"))
        assertTrue(s.attendu("strand"))
    }

    @Test
    fun troisIndicesMontrentUnMotSansLeDonner() {
        val s = FuedemSession(Roue("Strand", "strand".toList(), listOf("sat", "Strand"), setOf("Stand")))
        repeat(3) { assertTrue(s.donnerUneLettre("sat")) }
        assertFalse(s.donnerUneLettre("sat"))
        assertEquals(setOf("sat"), s.montres)
        assertEquals(FuedemSession.Verdict.DEJA_TROUVE, s.essayer("sat"))
        assertTrue(s.trouves.isEmpty())
        assertEquals(FuedemSession.Verdict.EN_PLUS, s.essayer("stand"))
        assertEquals(FuedemSession.Verdict.DEJA_EN_PLUS, s.essayer("stand"))
        assertEquals(FuedemSession.Verdict.INCONNU, s.essayer("tan"))
        assertFalse(s.finie)
        assertEquals(FuedemSession.Verdict.TROUVE, s.essayer("strand"))
        assertTrue(s.finie)
    }

    private fun verifierLaLangue() {
        val langue = ctx.getString(R.string.langue_traductions)
        val debut = System.currentTimeMillis()
        val reserve = FuedemData.reserve(ctx)
        println("Fuedem [$langue] : ${reserve.size} mots en ${System.currentTimeMillis() - debut} ms")
        assertTrue("${reserve.size} mots", reserve.size > 1_500)
        assertEquals(reserve.size, reserve.map { it.forme.lowercase() }.toSet().size)
        assertTrue("« Strooss » garde sa majuscule", reserve.any { it.forme == "Strooss" })
        assertTrue("« Sak » ne se demande pas", reserve.none { it.forme == "Sak" })
        reserve.forEach {
            assertTrue(it.forme, it.forme.length in 3..7 && it.forme.all(Char::isLetter))
            assertTrue(it.forme, it.forme.drop(1) == it.forme.drop(1).lowercase())
            assertFalse(it.forme, MotsEcartes.estEcarte(it.forme) || MotsEcartes.estGrossier(it.forme))
            assertFalse("${it.forme} n'a pas de sens", TranslationDictionary.traduire(ctx, it.forme).isNullOrBlank())
        }
        Reglage.values().forEach { r ->
            val roues = reserve.filter { it.forme.length == r.lettres }
                .mapNotNull { m -> FuedemData.composer(reserve, m.forme, r, Random(7))?.let { m.frequence to it } }
            val parSeuil = listOf(1, 2, 3, 5, 10, 20).joinToString { s -> "≥$s : ${roues.count { it.first >= s }}" }
            println("Fuedem [$langue] ${r.name} : $parSeuil")
            val gardees = roues.filter { it.first >= r.frequenceMin }.map { it.second }
            println("Fuedem [$langue] ${r.name} : " + gardees.shuffled(Random(3)).take(6).joinToString { it.cibles.toString() })
            assertTrue("${r.name} : ${gardees.size} roues", gardees.size >= 100)
            gardees.forEach { roue ->
                assertEquals(r.mots, roue.cibles.map { AccentTolerantMatcher.normalize(it) }.toSet().size)
                assertEquals(roue.mot.lowercase().toList().sorted(), roue.lettres.sorted())
                assertEquals("le plus long prend toutes les lettres", r.lettres, roue.cibles.last().length)
                (roue.cibles + roue.enPlus).forEach { assertTrue(it, FuedemData.sEcritAvec(it, roue.mot)) }
                assertTrue((roue.cibles intersect roue.enPlus).isEmpty())
            }
        }
    }

    /** Toutes les roues possibles, sur les actifs livrés et dans chaque langue de gloses. */
    @Test fun lesRouesDuDictionnaireLivre() = verifierLaLangue()
    @Test @Config(qualifiers = "de") fun lesRouesEnAllemand() = verifierLaLangue()
    @Test @Config(qualifiers = "en") fun lesRouesEnAnglais() = verifierLaLangue()
    @Test @Config(qualifiers = "pt") fun lesRouesEnPortugais() = verifierLaLangue()

    @Test
    fun deuxRouesDeSuiteNeSeRepetentPas() {
        val tetes = List(20) { FuedemData.tirer(ctx, CrosswordDifficulty.FACILE)!!.mot }
        assertEquals(20, tetes.toSet().size)
    }
}
