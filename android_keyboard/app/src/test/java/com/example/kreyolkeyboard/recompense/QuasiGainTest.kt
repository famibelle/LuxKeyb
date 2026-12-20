package com.example.kreyolkeyboard.recompense

import com.example.kreyolkeyboard.recompense.BonusSurprise.Lot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuasiGainTest {

    @Test
    fun `le rouleau s'arrete sur le lot tire`() {
        for (lot in Lot.values()) {
            val bande = QuasiGain.bande(lot)
            assertEquals(lot, bande[QuasiGain.arret(lot)])
            // La case qui suit l'arrêt existe : elle reste visible sous la fenêtre.
            assertEquals(QuasiGain.arret(lot) + 2, bande.size)
        }
    }

    @Test
    fun `des points doubles s'arretent juste avant le brillant`() {
        val bande = QuasiGain.bande(Lot.DOUBLE)
        assertEquals(Lot.BRILLANT, bande[QuasiGain.arret(Lot.DOUBLE) + 1])
        assertEquals(Lot.BRILLANT, QuasiGain.voisin(Lot.DOUBLE))
    }

    @Test
    fun `seuls les points doubles font un quasi-gain`() {
        assertNull(QuasiGain.voisin(Lot.BRILLANT))
        assertNull(QuasiGain.voisin(Lot.CARTE))
    }
}
