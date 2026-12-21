package com.example.kreyolkeyboard.recompense

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EtoilesTest {

    @Test
    fun `les etoiles ne comptent que les bonnes reponses`() {
        assertEquals(listOf(0, 0, 0, 0, 0, 1, 1, 1, 2, 2, 3), (0..10).map { Etoiles.pour(it, 10) })
        assertEquals(0, Etoiles.pour(0, 0))
    }

    @Test
    fun `le texte montre les etoiles pleines puis vides`() {
        assertEquals("★★☆", Etoiles.texte(2))
        assertEquals("☆☆☆", Etoiles.texte(0))
        assertEquals("★★★", Etoiles.texte(5))
    }

    @Test
    fun `le bouquet rapporte un point par reponse de la serie`() {
        assertEquals(4, Etoiles.bouquet(4))
        assertEquals(0, Etoiles.bouquet(0))
    }

    @Test
    fun `le record ne garde que le meilleur`() {
        val ctx = RuntimeEnvironment.getApplication()
        val cle = "test_record"
        assertEquals(0, Etoiles.record(ctx, cle))
        assertTrue(Etoiles.noter(ctx, cle, 2))
        assertFalse("égaler n'est pas battre", Etoiles.noter(ctx, cle, 2))
        assertFalse(Etoiles.noter(ctx, cle, 1))
        assertEquals(2, Etoiles.record(ctx, cle))
        assertTrue(Etoiles.noter(ctx, cle, 3))
        assertEquals(3, Etoiles.record(ctx, cle))
    }

    @Test
    fun `dans Wuertriet les etoiles comptent les essais`() {
        assertEquals(listOf(3, 3, 3, 2, 2, 1), (1..6).map { Etoiles.pourEssais(it, trouve = true) })
        assertEquals(0, Etoiles.pourEssais(6, trouve = false))
    }

    @Test
    fun `une grille sans faute vaut trois etoiles, une ou deux fautes deux, au-dela une`() {
        assertEquals(listOf(3, 2, 2, 1, 1), (0..4).map { Etoiles.pourFautes(it) })
    }

    @Test
    fun `la serie monte avec les mots trouves et un mot manque la remet a zero`() {
        val ctx = RuntimeEnvironment.getApplication()
        val cle = "test_serie"
        assertEquals(1, Etoiles.noterSerie(ctx, cle, true).longueur)
        val deux = Etoiles.noterSerie(ctx, cle, true)
        assertEquals(2, deux.longueur)
        assertTrue(deux.nouveauRecord)
        val zero = Etoiles.noterSerie(ctx, cle, false)
        assertEquals(0, zero.longueur)
        assertEquals(2, zero.record)
        assertFalse(Etoiles.noterSerie(ctx, cle, true).nouveauRecord)
        assertEquals(Etoiles.Serie(1, 2, false), Etoiles.serie(ctx, cle))
    }
}
