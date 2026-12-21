package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.BilanPartie
import com.example.kreyolkeyboard.zuelen.Compteur
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Le bilan de fin de partie, sans Android : les mots attendent que le
 * compteur soit arrêté, puis tombent un à un.
 */
class BilanPartieTest {

    @Test
    fun `les mots attendent que le compteur s arrete`() {
        assertEquals(Compteur.duree(7), BilanPartie.departDuMot(7, 0))
        assertEquals(Compteur.duree(10), BilanPartie.departDuMot(10, 0))
        assertTrue(BilanPartie.departDuMot(10, 0) > BilanPartie.departDuMot(7, 0))
    }

    @Test
    fun `sans compteur les mots tombent tout de suite`() {
        assertEquals(0L, BilanPartie.departDuMot(null, 0))
        assertEquals(2 * BilanPartie.PAS, BilanPartie.departDuMot(null, 2))
    }

    @Test
    fun `un mot apres l autre`() {
        for (rang in 0..8) {
            assertEquals(BilanPartie.PAS, BilanPartie.departDuMot(5, rang + 1) - BilanPartie.departDuMot(5, rang))
        }
    }

    /**
     * 60.0.0 : une note par étoile pleine, au sommet de son rebond, dans
     * l'ordre ; aucune sans étoile ; serrées en animations réduites.
     */
    @Test
    fun uneNoteParEtoile() {
        assertTrue(BilanPartie.instantsDesEtoiles(7, 0, anime = true).isEmpty())
        val t = BilanPartie.instantsDesEtoiles(7, 3, anime = true)
        assertEquals(3, t.size)
        assertTrue("après le compteur", t.first() >= Compteur.duree(7))
        assertEquals(listOf(260L, 260L), t.zipWithNext { a, b -> b - a })
        val fixe = BilanPartie.instantsDesEtoiles(7, 2, anime = false)
        assertEquals(2, fixe.size)
        assertTrue("tout de suite après l'ouverture", fixe.last() < 600L)
        assertEquals(3, BilanPartie.instantsDesEtoiles(null, 5, anime = true).size)
    }
}
