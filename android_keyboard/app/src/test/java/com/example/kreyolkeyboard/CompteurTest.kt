package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.zuelen.Compteur
import com.example.kreyolkeyboard.zuelen.ZuelenSpeller
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Le compteur mécanique de Zuelwuert, sans Android : les roues tournent
 * comme celles d'un compteur kilométrique et s'arrêtent sur le nombre, et la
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
            val lu = (roues - 1 downTo 0).joinToString("") {
                Compteur.chiffre(Compteur.position(n.toFloat(), it)).toString()
            }
            assertEquals(n.toString().padStart(roues, '0'), lu)
        }
    }

    @Test
    fun `les dizaines ne tournent que pendant le passage de 9 a 0`() {
        assertEquals(1f, Compteur.position(15f, 1), 0.0001f)
        assertEquals(1f, Compteur.position(18.9f, 1), 0.0001f)
        assertEquals(1.5f, Compteur.position(19.5f, 1), 0.0001f)
        assertEquals(2f, Compteur.position(20f, 1), 0.0001f)
        assertEquals(19.5f, Compteur.position(19.5f, 0), 0.0001f)
        assertEquals(9, Compteur.chiffre(Compteur.position(19.5f, 0)))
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
    fun `rien ne tombe quand le n se maintient ou sans liaison`() {
        assertEquals(Compteur.Morceaux("sechsandrësseg", "", ""), Compteur.morceaux(36))
        assertEquals(Compteur.Morceaux("fofzeg", "", ""), Compteur.morceaux(50))
        assertEquals(Compteur.Morceaux("siechzéng", "", ""), Compteur.morceaux(16))
        assertEquals(Compteur.Morceaux("honnert", "", ""), Compteur.morceaux(100))
    }

    @Test
    fun `le mot reconstitue est toujours la graphie du jeu`() {
        for (n in 0..100) assertEquals(ZuelenSpeller.enLettres(n), Compteur.morceaux(n).mot)
    }
}
