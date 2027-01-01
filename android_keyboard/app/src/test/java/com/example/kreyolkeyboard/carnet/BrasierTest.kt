package com.example.kreyolkeyboard.carnet

import android.app.Application
import android.graphics.Bitmap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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

    private fun foyer(lieu: Lieu, s: Souvenir) =
        Paysages.foyer(lieu, Heure.de(Rarete.COMMUN, null), null, l, h, s, Paysages.Facture.GOUACHE)

    @Test
    fun leFeuPeintSeffaceSousLeFeuVivant() {
        for (lieu in listOf(Lieu.ANSEBUERG, Lieu.MUSEL)) {
            // Dans cet ordre : le cache ne doit pas confondre les deux rendus.
            val peint = image(lieu, feu, vivant = false)
            val nu = image(lieu, feu, vivant = true)
            val f = foyer(lieu, feu)
            assertNotNull("$lieu : pas de foyer", f)
            assertTrue("$lieu : ${f!!.toList()}", f[0] in 0.05f..0.45f && f[1] in 0.1f..0.76f)
            // Une flamme, un peu au-dessus du bûcher.
            val x = (f[0] * l).toInt()
            val y = (f[1] * h).toInt() - 6
            assertTrue("$lieu : le feu peint est resté", peint.getPixel(x, y) != nu.getPixel(x, y))
            assertTrue("$lieu : image figée sans feu", image(lieu, feu, vivant = false).sameAs(peint))
        }
    }

    /** Partout, le feu vivant brûle dans la fenêtre, même là où rien ne laisse voir le ciel. */
    @Test
    fun leFeuVivantBruleDansLaFenetreDeChaqueLieu() {
        for (lieu in Lieu.values()) {
            image(lieu, feu, vivant = true)
            val f = foyer(lieu, feu)!!
            assertTrue("$lieu : ${f.toList()}", f[0] in 0.05f..0.45f && f[1] in 0.06f..0.95f)
        }
    }

    /** Les autres fêtes ne changent pas : la carte ouverte montre le même lieu qu'avant. */
    @Test
    fun lesAutresFetesGardentLeurDecor() {
        val noel = Souvenir(Saison.WANTER, Fete.CHRESCHTMAART)
        assertEquals(image(Lieu.MUSEL, noel, vivant = false), image(Lieu.MUSEL, noel, vivant = true))
        assertNull(foyer(Lieu.MUSEL, noel))
    }
}
