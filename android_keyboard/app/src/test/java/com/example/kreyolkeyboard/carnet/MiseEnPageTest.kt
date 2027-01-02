package com.example.kreyolkeyboard.carnet

import com.example.kreyolkeyboard.wordscramble.MiseEnPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** La grille de Wuertmix pour un mot, un mot très court et une expression. */
class MiseEnPageTest {

    @Test
    fun unMotGardeSaGrilleDAvant() {
        assertEquals(setOf(0, 3), MiseEnPage.fixes("Haus"))
        assertEquals(listOf(0, 1, 2, 3), MiseEnPage.cases("Haus"))
        // Un mot tient sur une seule rangée (71.4.1), sans plaque, même sur
        // un petit écran.
        for (mot in listOf("Haus", "Méindeg", "Fräiheeten", "Schwammbaseng")) for (largeur in listOf(256f, 296f, 600f)) {
            val d = MiseEnPage.disposer(MiseEnPage.longueurs(mot), largeur)
            assertEquals(listOf(listOf(mot.length)), d.rangees)
            assertEquals(false, d.plaques)
            assertTrue(d.largeur(d.rangees[0]) <= largeur + 0.01f)
        }
    }

    @Test
    fun unMotTropCourtNeDonneRienDAvance() {
        assertEquals(emptySet<Int>(), MiseEnPage.fixes("A"))
        assertEquals(emptySet<Int>(), MiseEnPage.fixes("Ee"))
    }

    @Test
    fun uneExpressionTientSurUneRangeeSiElleLePeut() {
        // « Gudde Moien » : l'espace et les deux lettres du bout sont donnés.
        assertEquals(setOf(0, 5, 10), MiseEnPage.fixes("Gudde Moien"))
        assertEquals(listOf(0, 1, 2, 3, 4, 6, 7, 8, 9, 10), MiseEnPage.cases("Gudde Moien"))
        assertEquals(true, 19 in MiseEnPage.fixes("Wéi vill kascht dat?"))
        fun rangees(mot: String, largeur: Float) = MiseEnPage.disposer(MiseEnPage.longueurs(mot), largeur).rangees
        // « an der Mëtt », trois mots, d'un seul tenant sur un téléphone.
        assertEquals(listOf(listOf(2, 3, 4)), rangees("an der Mëtt", 312f))
        // Trop long pour une rangée : on coupe entre deux mots.
        assertEquals(listOf(listOf(3, 4), listOf(6, 4)), rangees("Wéi vill kascht dat?", 312f))
        assertEquals(listOf(listOf(3, 4, 6, 4)), rangees("Wéi vill kascht dat?", 680f))
    }

    @Test
    fun leBlancEntreDeuxMotsSeVoit() {
        for (mot in listOf("an der Mëtt", "Gudde Moien", "Wéi vill kascht dat?", "Gudde Wanderwochen", "a wa"))
            for (largeur in listOf(232f, 272f, 312f, 360f, 680f)) {
                val d = MiseEnPage.disposer(MiseEnPage.longueurs(mot), largeur)
                assertTrue(d.plaques)
                assertEquals(MiseEnPage.longueurs(mot), d.rangees.flatten())
                d.rangees.forEach { assertTrue("$mot à $largeur", d.largeur(it) + 2 * MiseEnPage.PLAQUE <= largeur + 0.01f) }
                if (d.rangees.any { it.size > 1 }) {
                    assertTrue("$mot à $largeur : ${d.blanc} dp", d.blanc >= 20f && d.blanc >= 3 * d.ecart)
                    assertTrue(d.case >= MiseEnPage.CASE_MIN)
                }
            }
    }

    @Test
    fun lesLettresAPoserSePartagentLesRangees() {
        assertEquals(listOf(listOf(4), listOf(3)), MiseEnPage.disposerMelange(7, 312f).rangees)
        assertEquals(listOf(listOf(5)), MiseEnPage.disposerMelange(5, 312f).rangees)
        assertEquals(emptyList<List<Int>>(), MiseEnPage.disposerMelange(0, 312f).rangees)
    }
}
