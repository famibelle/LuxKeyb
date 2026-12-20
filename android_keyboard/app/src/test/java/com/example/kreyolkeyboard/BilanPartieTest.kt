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
}
