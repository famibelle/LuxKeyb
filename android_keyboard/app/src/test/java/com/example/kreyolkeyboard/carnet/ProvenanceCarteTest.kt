package com.example.kreyolkeyboard.carnet

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Calendar

/**
 * La phrase sous la carte ouverte : d'où elle vient et depuis quand. Voir
 * [CarteCarnet.provenance].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ProvenanceCarteTest {

    /** Le 3 novembre 2026 à midi, heure du téléphone. */
    private val troisNovembre: Long = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.NOVEMBER, 3, 12, 0)
    }.timeInMillis

    private fun carte(vararg jeux: JeuCarte, quand: Long = troisNovembre) = CarteMot(
        forme = "Kaz",
        premiereFois = quand,
        rencontres = 1,
        numero = 1,
        jeux = linkedSetOf(*jeux)
    )

    private fun provenance(c: CarteMot) = CarteCarnet.provenance(RuntimeEnvironment.getApplication(), c)

    @Test
    @Config(qualifiers = "fr")
    fun `le jeu qui a fait entrer la carte, en francais`() {
        assertEquals(
            "Gagnée le 3 novembre 2026 dans Wuertplaz",
            provenance(carte(JeuCarte.WUERTPLAZ))
        )
    }

    @Test
    @Config(qualifiers = "fr")
    fun `seul le premier jeu compte`() {
        assertEquals(
            "Gagnée le 3 novembre 2026 dans Kräizwuert",
            provenance(carte(JeuCarte.KRAIZWUERT, JeuCarte.WUERTPLAZ, JeuCarte.WUERTLUECK))
        )
    }

    @Test
    @Config(qualifiers = "fr")
    fun `les provenances qui ne sont pas des jeux`() {
        assertEquals("Offerte en bienvenue le 3 novembre 2026", provenance(carte(JeuCarte.ACCUEIL)))
        assertEquals("Reçue en cadeau le 3 novembre 2026", provenance(carte(JeuCarte.CADEAU)))
        assertEquals(
            "Ajoutée depuis une carte en papier le 3 novembre 2026",
            provenance(carte(JeuCarte.PAPIER))
        )
    }

    @Test
    @Config(qualifiers = "de")
    fun `la date suit la langue, en allemand`() {
        assertEquals(
            "Gewonnen am 3. November 2026 bei Wuertplaz",
            provenance(carte(JeuCarte.WUERTPLAZ))
        )
    }

    @Test
    @Config(qualifiers = "en")
    fun `la date suit la langue, en anglais`() {
        assertEquals(
            "Won on November 3, 2026 in Wuertplaz",
            provenance(carte(JeuCarte.WUERTPLAZ))
        )
    }

    @Test
    fun `une carte que personne ne possede n'a pas de provenance`() {
        assertNull(provenance(carte(JeuCarte.CADEAU, quand = 0L)))
    }
}
