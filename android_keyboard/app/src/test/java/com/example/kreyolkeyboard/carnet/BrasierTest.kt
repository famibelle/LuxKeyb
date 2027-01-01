package com.example.kreyolkeyboard.carnet

import android.app.Application
import android.graphics.Bitmap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Le décor du Buergbrennen sans ses flammes peintes : la carte ouverte ne doit
 * pas montrer deux feux, et les images figées doivent garder le leur.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BrasierTest {

    private val feu = Souvenir(Saison.WANTER, Fete.BUERGBRENNEN)
    private val l = 236
    private val h = 152

    private fun image(lieu: Lieu, s: Souvenir, vivant: Boolean): Bitmap = Paysages.image(
        lieu, Heure.de(Rarete.COMMUN, null), null, l, h, s, Paysages.Facture.GOUACHE, feuVivant = vivant)!!

    /** Partout : le feu (ou sa lueur) est peint sur l'image figée, et seulement là. */
    @Test
    fun leFeuPeintSeffaceSousLeFeuVivant() {
        for (lieu in Lieu.values()) {
            // Dans cet ordre : le cache ne doit pas confondre les deux rendus.
            val peint = image(lieu, feu, vivant = false)
            val nu = image(lieu, feu, vivant = true)
            val f = GrandFeu.place(lieu)
            val k = Paysages.cadrage(l.toFloat(), h.toFloat())
            val x = (k[1] + f.x * k[0]).toInt()
            val y = (k[2] + (f.y - 3f * f.taille) * k[0]).toInt()
            assertTrue("$lieu : hors de la fenêtre ($x, $y)", x in 0 until l && y in 0 until h)
            assertTrue("$lieu : un seul rendu pour les deux", peint.getPixel(x, y) != nu.getPixel(x, y))
            assertTrue("$lieu : image figée sans feu", image(lieu, feu, vivant = false).sameAs(peint))
        }
    }

    /** Les autres fêtes ne changent pas : la carte ouverte montre le même lieu qu'avant. */
    @Test
    fun lesAutresFetesGardentLeurDecor() {
        val noel = Souvenir(Saison.WANTER, Fete.CHRESCHTMAART)
        assertEquals(image(Lieu.MUSEL, noel, vivant = false), image(Lieu.MUSEL, noel, vivant = true))
    }
}
