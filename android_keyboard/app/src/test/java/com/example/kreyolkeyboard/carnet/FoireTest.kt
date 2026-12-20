package com.example.kreyolkeyboard.carnet

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Les règles du chenillard et de la jauge de la pochette ([Foire]). */
class FoireTest {

    @Test
    fun `le palet ne depasse jamais le palier tire`() {
        for (r in Rarete.values()) {
            var avant = -1f
            for (i in 0..100) {
                val h = Foire.hauteur(r, i / 100f)
                assertTrue("$r redescend à ${i}%", h >= avant)
                assertTrue("$r dépasse son palier à ${i}%", h <= Foire.cible(r) + 1e-6f)
                avant = h
            }
            assertEquals("$r n'arrive pas", Foire.cible(r), Foire.hauteur(r, 1f), 1e-6f)
        }
    }

    @Test
    fun `chaque palier a sa hauteur, la tres rare tout en haut`() {
        assertEquals(0f, Foire.cible(Rarete.COMMUN), 0f)
        assertEquals(1f, Foire.cible(Rarete.TRES_RARE), 0f)
        assertEquals(Rarete.values().size, Rarete.values().map { Foire.cible(it) }.toSet().size)
    }

    @Test
    fun `deux ampoules voisines ne s allument jamais ensemble`() {
        for (ms in listOf(0L, 50L, Foire.BATTEMENT, 3 * Foire.BATTEMENT + 10)) {
            for (rang in 0 until 10) {
                assertNotEquals(Foire.allumee(rang, ms), Foire.allumee(rang + 1, ms))
            }
        }
        assertNotEquals(Foire.allumee(0, 0L), Foire.allumee(0, Foire.BATTEMENT))
    }
}
