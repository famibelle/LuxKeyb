package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.ouerwuert.OuerwuertData
import com.example.kreyolkeyboard.ouerwuert.PhraseAPoser
import com.example.kreyolkeyboard.ouerwuert.PhraseAPoser.Verdict
import com.example.kreyolkeyboard.ouerwuert.PhraseEntendue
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
import kotlin.random.Random

/** Les règles d'Ouerwuert, et les phrases que l'appli livre. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class OuerwuertTest {

    private fun phrase(texte: String) = PhraseEntendue(texte, "Auto", 0..3, "ab", emptyMap())
    private fun table(texte: String, graine: Int = 1) = PhraseAPoser(phrase(texte), Random(graine)).apply { entendue = true }

    /** Pose [mots] dans cet ordre, en prenant à chaque fois une tuile libre. */
    private fun PhraseAPoser.poserMots(vararg mots: String) = mots.forEach { m ->
        assertTrue(m, poser(tuiles.indices.first { tuiles[it] == m && !posee(it) }))
    }

    @Test
    fun laPonctuationNEstPasSurLesTuiles() {
        assertEquals(listOf("Ou", "schaffs", "du", "ewell", "op", "der", "Gemeng"),
            OuerwuertData.decouper("Ou, schaffs du ewell op der Gemeng?"))
        assertEquals(listOf("D'Stëmm", "vum", "Vollek"), OuerwuertData.decouper("D'Stëmm vum Vollek."))
        assertEquals(listOf("Eng", "Bipap-Maschinn", "hëlleft"), OuerwuertData.decouper("Eng Bipap-Maschinn hëlleft …"))
    }

    @Test
    fun onEntendAvantDePoser() {
        val t = PhraseAPoser(phrase("Mäin Auto ass rout."), Random(1))
        assertFalse(t.poser(0))
        t.entendue = true
        assertTrue(t.poser(0))
        assertFalse("une tuile ne se pose qu'une fois", t.poser(0))
        assertTrue(t.reprendre(0))
        assertFalse(t.posee(0))
    }

    @Test
    fun lesTuilesNArriventJamaisDansLOrdre() = repeat(200) {
        assertNotEquals(listOf("Mäin", "Auto", "ass", "rout"), table("Mäin Auto ass rout.", it).tuiles)
    }

    @Test
    fun troisPointsDuPremierCoup() {
        val t = table("Mäin Auto ass rout.")
        assertNull("une phrase incomplète ne se vérifie pas", t.verifier())
        t.poserMots("Mäin", "Auto", "ass", "rout")
        assertEquals(Verdict.JUSTE, t.verifier())
        assertEquals(3, t.points)
        assertFalse("la phrase est finie", t.reprendre(0))
    }

    @Test
    fun ceQuiEstJusteResteEtLeResteRevient() {
        val t = table("Mäin Auto ass rout.")
        t.poserMots("Mäin", "ass", "Auto", "rout")
        assertEquals(Verdict.A_REPRENDRE, t.verifier())
        assertEquals(2, t.nombreTenues)
        assertFalse("un mot juste ne se reprend pas", t.reprendre(0))
        assertNull(t.tuileEn(1)); assertNull(t.tuileEn(2))
        t.poserMots("Auto", "ass")
        assertEquals(Verdict.JUSTE, t.verifier())
        assertEquals(2, t.points)
    }

    @Test
    fun auTroisiemeEssaiRateLaPhraseSeMontre() {
        val t = table("Mäin Auto ass rout.")
        repeat(2) {
            if (it == 0) t.poserMots("Mäin", "ass", "Auto", "rout") else t.poserMots("ass", "Auto")
            assertEquals(Verdict.A_REPRENDRE, t.verifier())
        }
        t.poserMots("ass", "Auto")
        assertEquals(Verdict.MONTREE, t.verifier())
        assertTrue(t.resolue)
        assertEquals(0, t.points)
    }

    @Test
    fun deuxTuilesDuMemeMotSeValent() {
        val t = table("De Mann an de Bouf.")
        t.poserMots("de", "Mann", "an", "De", "Bouf")
        assertEquals(Verdict.JUSTE, t.verifier())
    }

    @Test
    fun lesPhrasesLivrees() {
        val toutes = OuerwuertData.phrases(RuntimeEnvironment.getApplication())
        println("Ouerwuert : ${toutes.size} phrases, ${toutes.groupingBy { it.mots.size }.eachCount().toSortedMap()}")
        assertTrue("${toutes.size} phrases", toutes.size >= 500)
        toutes.forEach {
            assertTrue(it.texte, it.mots.size in OuerwuertData.MOTS)
            assertTrue(it.texte, it.son.matches(Regex("[0-9a-f]{32}")))
            assertEquals(it.texte, it.mot, it.texte.substring(it.placeDuMot))
            assertTrue("${it.texte} : sans traduction", it.traduction("pt") != null)
            assertTrue(it.texte, it.mots.all { m -> m.any { c -> c.isLetterOrDigit() } })
        }
    }
}
