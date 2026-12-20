package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.zuelen.Compteur
import com.example.kreyolkeyboard.zuelen.ZuelenSpeller
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.floor

/**
 * Le compteur mécanique de Zuelwuert, sans Android : les roues s'arrêtent
 * sur le nombre, l'unité la première comme le nombre se dit, et la
 * plaquette du « n » ne tombe que là où la règle d'Eifel le fait tomber.
 */
class CompteurTest {

    @Test
    fun `une roue par chiffre`() {
        assertEquals(1, Compteur.roues(0))
        assertEquals(1, Compteur.roues(7))
        assertEquals(2, Compteur.roues(56))
        assertEquals(3, Compteur.roues(100))
    }

    @Test
    fun `a l arret les roues montrent le nombre`() {
        for (n in 0..100) {
            val roues = Compteur.roues(n)
            val fin = Compteur.duree(n).toFloat()
            val lu = (roues - 1 downTo 0).joinToString("") {
                Compteur.chiffre(Compteur.position(n, it, fin)).toString()
            }
            assertEquals(n.toString().padStart(roues, '0'), lu)
        }
    }

    @Test
    fun `l unite s arrete avant la dizaine comme le nombre se dit`() {
        assertTrue(Compteur.arret(0) < Compteur.arret(1))
        assertTrue(Compteur.arret(1) < Compteur.arret(2))
        assertEquals(Compteur.arret(1), Compteur.duree(56))
        assertEquals(Compteur.arret(0), Compteur.duree(7))
        // Entre les deux arrêts, l'unité est fixée sur son chiffre et la
        // dizaine tourne encore.
        val entre = (Compteur.arret(0) + Compteur.arret(1)) / 2f
        val unite = Compteur.position(56, 0, entre)
        assertEquals(6, Compteur.chiffre(unite))
        assertEquals(0f, unite - floor(unite), 0.0001f)
        // La dizaine a encore au moins un chiffre à passer.
        val dizaine = Compteur.position(56, 1, entre)
        assertTrue(Compteur.position(56, 1, Compteur.arret(1).toFloat()) - dizaine >= 1f)
        // Quand l'unité se fixe, la dizaine n'a pas commencé à freiner.
        val a = Compteur.position(56, 1, Compteur.arret(0) - 10f)
        val b = Compteur.position(56, 1, Compteur.arret(0).toFloat())
        val c = Compteur.position(56, 1, Compteur.arret(0) - 20f)
        assertEquals(b - a, a - c, 0.0001f)
    }

    @Test
    fun `une roue ne recule jamais`() {
        for (rang in 0..2) {
            var avant = -1f
            for (t in 0..Compteur.duree(100).toInt() step 10) {
                val p = Compteur.position(100, rang, t.toFloat())
                assertTrue(p >= avant)
                avant = p
            }
        }
    }

    @Test
    fun `la plaquette tombe quand la regle d Eifel fait tomber le n`() {
        val m = Compteur.morceaux(56)
        assertEquals("sechsa", m.avant)
        assertEquals("n", m.plaquette)
        assertEquals("fofzeg", m.apres)
        assertEquals("sechsafofzeg", m.mot)
    }

    @Test
    fun `le n maintenu reste dans l unite et rien ne tombe`() {
        assertEquals(Compteur.Morceaux("sechsan", "", "drësseg"), Compteur.morceaux(36))
        assertEquals(Compteur.Morceaux("fofzeg", "", ""), Compteur.morceaux(50))
        assertEquals(Compteur.Morceaux("siechzéng", "", ""), Compteur.morceaux(16))
        assertEquals(Compteur.Morceaux("honnert", "", ""), Compteur.morceaux(100))
    }

    @Test
    fun `le mot reconstitue est toujours la graphie du jeu`() {
        for (n in 0..100) assertEquals(ZuelenSpeller.enLettres(n), Compteur.morceaux(n).mot)
    }
}
