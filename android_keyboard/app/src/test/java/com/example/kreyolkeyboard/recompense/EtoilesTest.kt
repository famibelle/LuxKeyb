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
}
