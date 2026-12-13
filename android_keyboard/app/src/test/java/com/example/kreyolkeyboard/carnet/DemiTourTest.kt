package com.example.kreyolkeyboard.carnet

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Le demi-tour de la carte ouverte (idée 32) : un coup sec jusqu'au profil,
 * puis une longue glissade jusqu'à plat. Voir [LecteurCartes.angleDemiTour].
 */
class DemiTourTest {

    private fun angle(ms: Long) = LecteurCartes.angleDemiTour(ms.toFloat())

    @Test
    fun partDePlatEtArriveAPlat() {
        assertEquals(0f, angle(0), 0.001f)
        assertEquals(180f, angle(LecteurCartes.COUP_SEC_MS + LecteurCartes.GLISSADE_MS), 0.001f)
        assertEquals(180f, angle(5_000), 0.001f)
    }

    @Test
    fun leProfilEstAtteintVite() {
        assertEquals(90f, angle(LecteurCartes.COUP_SEC_MS), 0.001f)
        assertTrue("le coup sec dure moins de 100 ms", LecteurCartes.COUP_SEC_MS < 100)
        assertTrue("la glissade dure au moins trois fois le coup sec",
            LecteurCartes.GLISSADE_MS >= 3 * LecteurCartes.COUP_SEC_MS)
    }

    @Test
    fun leCoupSecAccelereEtLaGlissadeRalentit() {
        // Coup sec : moins d'un quart du chemin à mi-temps.
        assertTrue(angle(LecteurCartes.COUP_SEC_MS / 2) < 90f / 4f + 0.001f)
        // Glissade : plus des trois quarts de sa course faite à mi-temps.
        val mi = LecteurCartes.COUP_SEC_MS + LecteurCartes.GLISSADE_MS / 2
        assertTrue(angle(mi) - 90f > 90f * 0.75f)
        // Toujours croissant, d'une milliseconde à l'autre.
        var avant = -1f
        for (ms in 0..(LecteurCartes.COUP_SEC_MS + LecteurCartes.GLISSADE_MS)) {
            val a = angle(ms)
            assertTrue("$ms ms", a >= avant)
            avant = a
        }
    }
}
