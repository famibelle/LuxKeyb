package com.example.kreyolkeyboard.carnet

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Le Buergbrennen : le printemps suit le cortège, et chaque image n'a qu'un cortège. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CortegeTest {

    private val fete = Souvenir(Saison.WANTER, Fete.BUERGBRENNEN)

    private fun image(lieu: Lieu, s: Souvenir, vivant: Boolean): Bitmap = Paysages.image(
        lieu, Heure.de(Rarete.COMMUN, null), null, 236, 152, s, Paysages.Facture.GOUACHE, cortegeVivant = vivant)!!

    /** Le décor tout blanc, le printemps tout vert : où en est-il après [secondes] ? */
    private fun avancee(secondes: Float): Bitmap {
        val a = CortegeVivant(android.graphics.RectF(0f, 0f, 200f, 132f), 1, false)
        val vert = Bitmap.createBitmap(200, 132, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.GREEN) }
        a.installer(CortegeVivant.Decor(0f, 0f, 2f, android.graphics.RectF(0f, 0f, 100f, 66f)) { vert })
        var t = 0f
        while (t < secondes) { a.avancer(0.05f); t += 0.05f }
        return Bitmap.createBitmap(200, 132, Bitmap.Config.ARGB_8888).also {
            it.eraseColor(Color.WHITE)
            a.dessiner(Canvas(it), Paint())
        }
    }

    /** La part de vert dans la bande du ciel, autour de [x]. */
    private fun verdi(b: Bitmap, x: Int): Boolean {
        var n = 0
        for (i in x - 6..x + 6) for (y in 20 until 60) if (Color.red(b.getPixel(i, y)) < 60) n++
        return n > 13 * 40 / 2
    }

    @Test
    fun lePrintempsSuitLeCortege() {
        val debut = avancee(0f)
        assertTrue("l'hiver d'abord", !verdi(debut, 100) && !verdi(debut, 185))
        val milieu = avancee(10f)
        assertTrue("fleuri derrière", verdi(milieu, 40))
        assertTrue("l'hiver devant", !verdi(milieu, 185))
        // Et il reste, quand le cortège est passé puis repassé.
        for (t in floatArrayOf(25f, 60f)) for (x in intArrayOf(15, 100, 185)) assertTrue("$t s, $x", verdi(avancee(t), x))
    }

    @Test
    fun lImageFigeeEtLaCarteOuverteNeSeConfondentPas() {
        for (lieu in listOf(Lieu.MUSEL, Lieu.MELLERDALL)) {
            // Dans cet ordre : le cache ne doit pas confondre les deux rendus.
            val fige = image(lieu, fete, vivant = false)
            val nu = image(lieu, fete, vivant = true)
            assertTrue("$lieu : un seul rendu pour les deux", !fige.sameAs(nu))
            assertTrue("$lieu : image figée perdue", image(lieu, fete, vivant = false).sameAs(fige))
        }
    }

    @Test
    fun lesAutresFetesGardentLeurDecor() {
        val noel = Souvenir(Saison.WANTER, Fete.CHRESCHTMAART)
        assertEquals(image(Lieu.MUSEL, noel, vivant = false), image(Lieu.MUSEL, noel, vivant = true))
    }
}
