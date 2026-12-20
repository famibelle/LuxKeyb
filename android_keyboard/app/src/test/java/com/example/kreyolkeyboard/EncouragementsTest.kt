package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.crossword.CrosswordGrid
import com.example.kreyolkeyboard.crossword.CrosswordWord
import com.example.kreyolkeyboard.crossword.Encouragements
import com.example.kreyolkeyboard.crossword.Encouragements.Cri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Les encouragements de Kräizwuert, sans Android : quel cri suit quel mot,
 * dans quel ordre la récapitulation repasse la grille, et combien de temps.
 */
class EncouragementsTest {

    @Test
    fun `un premier mot court ne crie rien`() {
        assertNull(Encouragements.apresMots(serie = 1, trouves = 1, plusLong = 4))
    }

    @Test
    fun `la serie monte d un cri par mot jusqu a Fantastesch`() {
        assertEquals(Cri.GUTT, Encouragements.apresMots(2, 1, 4))
        assertEquals(Cri.SUPER, Encouragements.apresMots(3, 1, 4))
        assertEquals(Cri.WONNERBAR, Encouragements.apresMots(4, 1, 4))
        assertEquals(Cri.FANTASTESCH, Encouragements.apresMots(5, 1, 4))
        assertEquals(Cri.FANTASTESCH, Encouragements.apresMots(12, 1, 4))
    }

    @Test
    fun `un mot long ou un croisement valent un cran de plus`() {
        assertEquals(Cri.GUTT, Encouragements.apresMots(1, 1, Encouragements.LONG))
        assertEquals(Cri.SUPER, Encouragements.apresMots(2, 2, 4))
    }

    @Test
    fun `rien de trouve ne crie rien`() {
        assertNull(Encouragements.apresMots(5, 0, 0))
    }

    @Test
    fun `Perfekt se merite sans faute`() {
        assertEquals(Cri.PERFEKT, Encouragements.finDeGrille(sansFaute = true))
        assertEquals(Cri.GUTT_GEMAACH, Encouragements.finDeGrille(sansFaute = false))
    }

    @Test
    fun `les cris restent en luxembourgeois et ont chacun un sens`() {
        Cri.values().forEach { cri ->
            assertTrue(cri.mot, cri.mot.endsWith("!"))
            assertTrue(cri.mot, cri.glose != 0)
        }
    }

    @Test
    fun `la recapitulation suit l ordre des definitions`() {
        // HAUS (0,0) horizontal et HEEM (0,0) vertical portent le 1,
        // USER (0,2) vertical porte le 2.
        val grille = CrosswordGrid(
            width = 4,
            height = 4,
            difficulty = CrosswordDifficulty.FACILE,
            words = listOf(
                CrosswordWord("USER", "user", "notre", 0, 2, across = false),
                CrosswordWord("HEEM", "Heem", "foyer", 0, 0, across = false),
                CrosswordWord("HAUS", "Haus", "maison", 0, 0, across = true),
            )
        )
        assertEquals(listOf(2, 1, 0), Encouragements.ordreRecapitulation(grille))
    }

    @Test
    fun `la recapitulation tient en six secondes et laisse le temps de lire`() {
        for (mots in 7..12) {
            val pas = Encouragements.pas(mots)
            assertTrue(pas >= Encouragements.PAS_MIN)
            assertTrue(pas * mots <= Encouragements.RECAP_TOTAL)
        }
        assertEquals(Encouragements.PAS_MAX, Encouragements.pas(3))
    }
}
