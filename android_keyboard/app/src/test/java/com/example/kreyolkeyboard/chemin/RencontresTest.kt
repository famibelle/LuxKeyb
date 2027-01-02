package com.example.kreyolkeyboard.chemin

import android.content.Context
import com.example.kreyolkeyboard.MotsEcartes
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import kotlin.random.Random

/** Les rencontres de l'appui long : leur ordre, leur rythme, leurs cartes et leurs mots. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr")
class RencontresTest {

    private val ctx: Context = RuntimeEnvironment.getApplication()
    private val toutes = Rencontres.Scene.values()

    @Test
    fun lesVingtScenesPassentToutesEtLesSurprisesChangentDePlace() {
        val ordres = (0L..40L).map { Rencontres.ordre(it) }
        for (o in ordres) {
            assertEquals(20, o.size)
            assertEquals(toutes.toSet(), o.toSet())
            assertEquals(Rencontres.Scene.MOT, o.first())
            assertEquals(Rencontres.Scene.SOUVENIR, o.last())
        }
        for (s in toutes.filter { it.surprise })
            assertTrue("$s est toujours au même rang", ordres.map { it.indexOf(s) }.toSet().size >= 3)
    }

    @Test
    fun troisNouvellesParJourPuisOnRevoit() {
        for (o in Rencontres.Objet.values()) {
            val hasard = Random(5)
            val vues = LinkedHashSet<Rencontres.Scene>()
            for (jour in 100..106) {
                repeat(3) { val r = Rencontres.suivante(ctx, o, jour, hasard); assertTrue(r.compte); vues += r.scene }
                val avant = Rencontres.vues(ctx, o)
                var derniere: Rencontres.Scene? = null
                repeat(8) {
                    val r = Rencontres.suivante(ctx, o, jour, hasard)
                    assertFalse(r.compte)
                    assertTrue("${r.scene} n'a pas encore été vue", r.scene in vues)
                    assertNotEquals("la même deux fois de suite", derniere, r.scene)
                    derniere = r.scene
                }
                assertEquals(avant, Rencontres.vues(ctx, o))
            }
            assertEquals(20, Rencontres.vues(ctx, o))
            assertTrue(Rencontres.marque(ctx, o))
            // Ensuite, un sac qu'on vide : en dix-huit tirages, presque toutes reviennent.
            val suite = (0 until 400).map { Rencontres.suivante(ctx, o, 200 + it, hasard).scene }
            assertTrue(suite.take(19).toSet().size >= 15)
            assertFalse("le souvenir se reçoit deux fois", Rencontres.Scene.SOUVENIR in suite)
            val rares = suite.count { it == Rencontres.Scene.MERVEILLE }
            assertTrue("$rares merveilles sur 400", rares in 2..25)
        }
    }

    @Test
    fun uneCarteParfoisMaisJamaisEnInsistant() {
        val o = Rencontres.Objet.TRAM
        val hasard = Random(9)
        val compte = Rencontres.Rencontre(Rencontres.Scene.PHRASE, true)
        var gagnees = 0
        for (jour in 1..800) {
            val duJour = (0 until 3).mapNotNull { Rencontres.carte(ctx, o, compte, jour, hasard) { false } }
            assertTrue("deux cartes le même jour", duJour.size <= 1)
            gagnees += duJour.size
        }
        assertTrue("$gagnees cartes en 800 jours", gagnees in 200..330)
        val rejouee = Rencontres.Rencontre(Rencontres.Scene.PHRASE, false)
        repeat(200) { assertNull(Rencontres.carte(ctx, o, rejouee, 5000 + it, hasard) { false }) }
        repeat(200) { assertNull("une carte déjà au carnet", Rencontres.carte(ctx, o, compte, 9000 + it, hasard) { true }) }
        assertEquals(o.souvenir, Rencontres.carte(ctx, o, Rencontres.Rencontre(Rencontres.Scene.SOUVENIR, true), 1, hasard) { true })
    }

    private fun section(fichier: String, section: String) =
        JSONObject(File("src/main/assets/$fichier").readText()).getJSONObject(section)

    @Test
    fun aucuneCarteNeSeraitMuette() {
        val dico = JSONArray(File("src/main/assets/luxemburgish_dict.json").readText())
            .let { t -> (0 until t.length()).mapTo(HashSet()) { t.getJSONArray(it).getString(0) } }
        val gloses = section("luxemburgish_translations.json", "translations")
        val exemples = section("luxemburgish_exemples.json", "exemples")
        for (o in Rencontres.Objet.values()) for (mot in o.mots + o.souvenir) {
            assertTrue("$mot absent du dictionnaire", mot in dico)
            assertTrue("$mot sans glose", gloses.optString(mot).isNotBlank())
            assertTrue("$mot sans exemple", (exemples.optJSONArray(mot)?.length() ?: 0) > 0)
            assertFalse("$mot est écarté", MotsEcartes.estEcarte(mot))
            assertFalse("$mot est déjà une carte cachée", Trouvailles.CACHETTES.any { it.mot == mot })
        }
    }

    /** Les phrases viennent du LOD, à la majuscule, au point et à l'apostrophe près. */
    @Test
    fun lesPhrasesViennentDuLod() {
        fun plat(s: String) = s.lowercase().replace('’', '\'').trimEnd('.', '!', '?', ' ')
        val lod = HashSet<String>()
        section("luxemburgish_exemples.json", "exemples").let { e ->
            for (k in e.keys()) e.getJSONArray(k).let { t -> for (i in 0 until t.length()) lod += plat(t.getString(i)) }
        }
        for (o in Rencontres.Objet.values()) {
            val p = Paroles.de(o)
            for (l in p.phrases) if (l.lb != "Zanter 2020 ass den Tram gratis.")
                assertTrue("${l.lb} n'est pas au LOD", plat(l.lb) in lod)
            assertTrue("${p.trou.enonce.lb} n'est pas au LOD", plat(p.trou.enonce.lb.replace("…", p.trou.choix.first())) in lod)
            for (q in listOf(p.article, p.trou, p.devinette)) assertEquals(3, q.choix.toSet().size)
            val lignes = p.phrases + listOf(
                p.mot, p.voisin, p.imprevu, p.marque, p.lettres, p.nuit, p.hiver, p.jour, p.reponse, p.motRare,
                p.trou.enonce, p.devinette.enonce
            )
            for (l in lignes) {
                for (langue in listOf("fr", "de", "en", "pt")) assertFalse("${l.lb} sans $langue", l.en(langue).isNullOrBlank())
                for (mot in l.lb.split(Regex("[^\\p{L}]+"))) assertFalse("$mot est écarté (${l.lb})", mot.isNotEmpty() && MotsEcartes.estEcarte(mot))
                assertEquals("${l.lb} : quatre langues", 4, l.sens.split('|').size)
            }
            for (l in listOf(p.mot, p.voisin, p.imprevu, p.marque, p.reponse)) assertFalse(
                "${l.lb} nomme une carte cachée", Trouvailles.CACHETTES.any { c -> l.lb.endsWith(c.mot) }
            )
        }
    }
}
