package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.wuertriet.Rouleaux
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Les rouleaux de Wuertriet, sans Android : la bande finit sur la lettre
 * tapée, ne passe jamais sur la lettre cherchée (pas de quasi-gain, pas de
 * réponse soufflée), et ne doit rien au hasard.
 */
class RouleauxTest {

    @Test
    fun `la bande finit sur la lettre tapee`() {
        for (rang in 0 until 5) {
            val bande = Rouleaux.bande('k', 'a', rang)
            assertEquals('k', bande.last())
            assertEquals(Rouleaux.LONGUEUR_BASE + rang * Rouleaux.LONGUEUR_PAR_CASE, bande.size)
        }
    }

    @Test
    fun `la bande remonte l alphabet dans l ordre`() {
        assertEquals("ëfghijk".toList(), Rouleaux.bande('k', 'z', 0))
    }

    @Test
    fun `la lettre cherchee ne passe jamais avant l arret`() {
        for (arret in Rouleaux.ALPHABET) for (cible in Rouleaux.ALPHABET) for (rang in 0 until 5) {
            val bande = Rouleaux.bande(arret, cible, rang)
            val avant = bande.dropLast(1)
            assertFalse("$arret/$cible/$rang", cible in avant)
            assertFalse("$arret/$cible/$rang", arret in avant)
            assertEquals(arret, bande.last())
        }
    }

    @Test
    fun `les accents et les majuscules tournent comme les autres`() {
        assertEquals('ë', Rouleaux.bande('Ë', 'a', 2).last())
        assertTrue(Rouleaux.bande('ö', 'o', 1).none { it == 'o' })
    }

    @Test
    fun `la meme lettre donne toujours la meme bande`() {
        assertEquals(Rouleaux.bande('m', 'r', 3), Rouleaux.bande('m', 'r', 3))
    }

    @Test
    fun `les rouleaux s arretent de gauche a droite en un peu plus d une seconde`() {
        for (rang in 1 until 5) assertTrue(Rouleaux.duree(rang) > Rouleaux.duree(rang - 1))
        assertTrue(Rouleaux.dureeRangee(5) <= 1_200L)
    }
}
