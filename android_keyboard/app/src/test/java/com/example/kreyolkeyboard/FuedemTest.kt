package com.example.kreyolkeyboard

import android.content.Context
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.fuedem.FuedemData
import com.example.kreyolkeyboard.fuedem.FuedemData.Reglage
import com.example.kreyolkeyboard.fuedem.FuedemSession
import com.example.kreyolkeyboard.fuedem.MotJouable
import com.example.kreyolkeyboard.fuedem.Roue
import com.example.kreyolkeyboard.carnet.Tranche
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

    /** Les plus élémentaires d'abord ; un mot rare n'est jamais demandé en Facile, mais compte en plus. */
    @Test
    fun facileDemandeLesMotsDesManuelsDAbord() {
        val reserve = listOf(
            MotJouable("Strand", 1, Tranche.A2), MotJouable("Rand", 9, Tranche.RARE), MotJouable("Sand", 9, Tranche.COURANT),
            MotJouable("Stand", 1, Tranche.A1), MotJouable("Rad", 1, Tranche.A2), MotJouable("Art", 1, Tranche.A2),
            MotJouable("Tas", 99, Tranche.TRES_RARE)
        )
        repeat(10) { graine ->
            val roue = FuedemData.composer(reserve, "Strand", Reglage.FACILE, Random(graine))!!
            assertEquals(setOf("Strand", "Stand", "Rad", "Art"), roue.cibles.toSet())
            assertEquals(setOf("Rand", "Sand", "Tas"), roue.enPlus)
        }
        assertNull(FuedemData.composer(reserve.filter { it.tranche != Tranche.A2 }, "Strand", Reglage.FACILE, Random(1)))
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
            val roues = reserve.filter { r.admetEnTete(it) }
                .mapNotNull { FuedemData.composer(reserve, it.forme, r, Random(7)) }
            val tranches = reserve.associate { it.forme to it.tranche }
            val parts = roues.flatMap { it.cibles }.groupingBy { tranches.getValue(it) }.eachCount()
            val total = parts.values.sum()
            println("Fuedem [$langue] ${r.name} : ${roues.size} roues, " +
                Tranche.values().joinToString { "$it ${100 * (parts[it] ?: 0) / total} %" })
            println("Fuedem [$langue] ${r.name} : " + roues.shuffled(Random(3)).take(6).joinToString { it.cibles.toString() })
            // Facile n'a que des mots simples : de 88 roues (allemand) à 113
            // (portugais) à la 80.0.0. Les autres niveaux dépassent 200.
            assertTrue("${r.name} : ${roues.size} roues", roues.size >= if (r == Reglage.FACILE) 80 else 100)
            // Aucun niveau ne demande un mot au-delà de ses tranches.
            val admises = r.ordre.flatten().toSet()
            assertTrue("${r.name} demande ${parts.keys}", admises.containsAll(parts.keys))
            assertFalse(Tranche.TRES_RARE in parts.keys)
            if (r == Reglage.FACILE) {
                assertTrue("Facile sans mot rare", Tranche.RARE !in parts.keys)
                val manuels = (parts[Tranche.A1] ?: 0) + (parts[Tranche.A2] ?: 0)
                assertTrue("Facile : $manuels mots des manuels sur $total", manuels * 100 / total >= 75)
            }
            roues.forEach { roue ->
                assertEquals(r.mots, roue.cibles.map { AccentTolerantMatcher.normalize(it) }.toSet().size)
                assertEquals(roue.mot.lowercase().toList().sorted(), roue.lettres.sorted())
                assertEquals("le plus long prend toutes les lettres", roue.mot.length, roue.cibles.last().length)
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
