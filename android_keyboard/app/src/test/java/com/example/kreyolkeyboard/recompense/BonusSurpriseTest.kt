package com.example.kreyolkeyboard.recompense

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BonusSurpriseTest {

    @Test
    fun `les chances affichees sont celles du tirage`() {
        val parLot = (0 until BonusSurprise.TIRAGES).mapNotNull { BonusSurprise.lot(it) }
            .groupingBy { it }.eachCount()
        assertEquals(1, parLot[BonusSurprise.Lot.BRILLANT])
        assertEquals(1, parLot[BonusSurprise.Lot.CARTE])
        assertEquals(2, parLot[BonusSurprise.Lot.DOUBLE])
        assertEquals(20, BonusSurprise.Lot.BRILLANT.surN)
        assertEquals(20, BonusSurprise.Lot.CARTE.surN)
        assertEquals(10, BonusSurprise.Lot.DOUBLE.surN)
        // Un bonus sur cinq bonnes réponses, en tout.
        assertEquals(BonusSurprise.TIRAGES / 5, BonusSurprise.gagnantes)
    }

    @Test
    fun `les cases hors des lots ne donnent rien`() {
        for (case in BonusSurprise.gagnantes until BonusSurprise.TIRAGES) {
            assertNull(BonusSurprise.lot(case))
        }
    }

    @Test
    fun `sur cent mille tirages, un bonus tombe une fois sur cinq`() {
        val hasard = Random(52)
        val n = 100_000
        val gagnes = (1..n).count { BonusSurprise.tirer(hasard) != null }
        assertTrue("$gagnes", gagnes in 19_500..20_500)
    }

    @Test
    fun `des points doubles redonnent ceux de la derniere reponse`() {
        val etat = Combo.Etat().apres(true).apres(true).apres(true).apres(true)
        assertEquals(1 + 2 + 2 + 3, etat.points)
        assertEquals(etat.points + 3, etat.doubler().points)
        // Sans série, il n'y a rien à doubler.
        assertEquals(etat.apres(false), etat.apres(false).doubler())
    }

    @Test
    fun `sans carte en plus la case de la carte compte double`() {
        val tirages = (0 until BonusSurprise.TIRAGES).map { case ->
            BonusSurprise.tirerSansCarte(object : kotlin.random.Random() {
                override fun nextBits(bitCount: Int) = 0
                override fun nextInt(until: Int) = case
            })
        }
        assertEquals(1, tirages.count { it == BonusSurprise.Lot.BRILLANT })
        assertEquals(BonusSurprise.casesDoubleSansCarte, tirages.count { it == BonusSurprise.Lot.DOUBLE })
        assertEquals(0, tirages.count { it == BonusSurprise.Lot.CARTE })
        assertEquals(3, BonusSurprise.casesDoubleSansCarte)
    }
}
