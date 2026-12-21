package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.chemin.Chemin
import com.example.kreyolkeyboard.cloze.ClozeData
import com.example.kreyolkeyboard.cloze.ClozeDifficulty
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import org.junit.Assert.assertEquals
import org.junit.Test

/** La manche d'un niveau à thème : au plus cinq questions du thème, dix en tout. */
class ClozeThemeTest {

    private fun q(reponse: String) =
        ClozeQuestion("a ___ b", reponse, listOf(reponse, "x", "y", "z"), ClozeDifficulty.NORMALE, "test")

    @Test
    fun auPlusCinqQuestionsDuThemeEtDixEnTout() {
        val dispo = (1..8).map { q("Papp$it") } + (1..30).map { q("autre$it") }
        val theme = (1..8).map { "papp$it" }
        repeat(20) {
            val manche = ClozeData.choisir(dispo, theme)
            assertEquals(ClozeData.QUESTIONS_PER_ROUND, manche.size)
            assertEquals(Chemin.DANS_LA_MANCHE, manche.count { it.answer.startsWith("Papp") })
        }
    }

    @Test
    fun sansThemeLaMancheResteAuHasard() {
        val dispo = (1..30).map { q("mot$it") }
        assertEquals(ClozeData.QUESTIONS_PER_ROUND, ClozeData.choisir(dispo, null).size)
    }

    @Test
    fun unThemePauvreDonneCeQuIlA() {
        val dispo = (1..2).map { q("Papp$it") } + (1..30).map { q("autre$it") }
        val manche = ClozeData.choisir(dispo, listOf("papp1", "papp2"))
        assertEquals(10, manche.size)
        assertEquals(2, manche.count { it.answer.startsWith("Papp") })
    }
}
