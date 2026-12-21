package com.example.kreyolkeyboard.recompense

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class JokerTest {

    @Test
    fun `trois bonnes reponses d affilee rapportent le joker`() {
        assertFalse(Joker.gagne(1, "Hond", tenu = false, utiliseIci = false))
        assertFalse(Joker.gagne(2, "Hond", tenu = false, utiliseIci = false))
        assertTrue(Joker.gagne(3, "Hond", tenu = false, utiliseIci = false))
        assertTrue(Joker.gagne(6, "Hond", tenu = false, utiliseIci = false))
    }

    @Test
    fun `un mot long le rapporte aussi`() {
        assertTrue(Joker.gagne(1, "Krankheet", tenu = false, utiliseIci = false))
        assertFalse(Joker.gagne(1, "Membren", tenu = false, utiliseIci = false))
        assertTrue(Joker.parMotLong("Krankheet"))
    }

    @Test
    fun `on n en tient qu un et il ne se regagne pas sur la question ou il a servi`() {
        assertFalse(Joker.gagne(3, "Krankheet", tenu = true, utiliseIci = false))
        assertFalse(Joker.gagne(3, "Krankheet", tenu = false, utiliseIci = true))
        assertFalse(Joker.gagne(0, "Krankheet", tenu = false, utiliseIci = false))
    }

    @Test
    fun `le joker retire deux mauvaises reponses et jamais la bonne`() {
        val propositions = listOf("Woch", "Deeg", "Joer", "Joren")
        repeat(200) { graine ->
            val retirees = Joker.retirer(propositions, "Deeg", Random(graine))
            assertEquals(2, retirees.size)
            assertEquals(2, retirees.toSet().size)
            assertFalse(1 in retirees)
        }
    }

    @Test
    fun `avec deux propositions il ne retire que la mauvaise`() {
        assertEquals(listOf(0), Joker.retirer(listOf("Woch", "Deeg"), "Deeg", Random(1)))
    }

    @Test
    fun `dans Zuelwuert seule la serie compte`() {
        assertFalse(Joker.gagneParLaSerie(1, tenu = false, utiliseIci = false))
        assertFalse(Joker.gagneParLaSerie(2, tenu = false, utiliseIci = false))
        assertTrue(Joker.gagneParLaSerie(3, tenu = false, utiliseIci = false))
        assertFalse(Joker.gagneParLaSerie(3, tenu = true, utiliseIci = false))
        assertFalse(Joker.gagneParLaSerie(3, tenu = false, utiliseIci = true))
        assertFalse(Joker.gagneParLaSerie(0, tenu = false, utiliseIci = false))
    }
}
