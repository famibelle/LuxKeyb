package com.example.kreyolkeyboard.carnet

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** La Fête nationale et le Nouvel An : les feux vivent, derrière le lieu, et chaque image n'a que les siens. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FeuxTest {

    private val fete = Souvenir(Saison.SUMMER, Fete.NATIONALFEIERDAG)
    private val boite = RectF(0f, 0f, 100f, 66f)

    /** Un premier plan noir du rang [haut] jusqu'en bas, transparent au-dessus. */
    private fun devant(haut: Int): Bitmap = Bitmap.createBitmap(200, 132, Bitmap.Config.ARGB_8888).also {
        Canvas(it).drawRect(0f, haut.toFloat(), 200f, 132f, Paint().apply { color = Color.BLACK })
    }

    private fun vivant(devant: Bitmap, nouvelAn: Boolean = false) = FeuxVivants(RectF(0f, 0f, 200f, 132f), 1, false, nouvelAn).apply {
        installer(DecorVivant(0f, 0f, 2f, boite, null) { devant })
    }

    private fun voir(a: Ambiance, fond: Int = Color.BLACK): Bitmap = Bitmap.createBitmap(200, 132, Bitmap.Config.ARGB_8888).also {
        it.eraseColor(fond)
        a.dessiner(Canvas(it), Paint())
    }

    private fun passer(a: Ambiance, secondes: Float) {
        var t = 0f
        while (t < secondes) { a.avancer(0.05f); t += 0.05f }
    }

    private fun allumes(b: Bitmap, deY: Int, aY: Int): Int {
        var n = 0
        for (y in deY until aY) for (x in 0 until 200) if (b.getPixel(x, y) != Color.BLACK) n++
        return n
    }

    @Test
    fun lesFeuxBougentEtRestentDerriereLeLieu() {
        val a = vivant(devant(80))
        voir(a)
        var precedente = voir(a)
        var vus = 0
        repeat(30) {
            passer(a, 0.4f)
            val b = voir(a)
            assertTrue("image immobile", !b.sameAs(precedente))
            assertEquals("un feu devant le lieu", 0, allumes(b, 81, 132))
            if (allumes(b, 0, 79) > 200) vus++
            precedente = b
        }
        assertTrue("trop peu de feux : $vus images sur 30", vus > 20)
    }

    @Test
    fun uneSecousseTireLeBouquet() {
        fun lumiere(secousse: Boolean): Int {
            val a = vivant(devant(80))
            voir(a)
            passer(a, 4f)
            if (secousse) a.secouer(1f)
            var n = 0
            repeat(8) { passer(a, 0.4f); n += allumes(voir(a), 0, 79) }
            return n
        }
        val calme = lumiere(false)
        val bouquet = lumiere(true)
        assertTrue("$calme puis $bouquet", bouquet > calme * 1.4f)
    }

    /** Le Nouvel An est en or et blanc : ni rouge ni bleu, sur un fond noir. */
    @Test
    fun leNouvelAnEstEnOrEtBlanc() {
        fun francs(nouvelAn: Boolean): Int {
            val a = vivant(devant(80), nouvelAn)
            voir(a)
            var n = 0
            repeat(20) {
                passer(a, 0.4f)
                val b = voir(a)
                for (y in 0 until 79) for (x in 0 until 200) {
                    val c = b.getPixel(x, y)
                    if (Color.red(c) > 2 * Color.green(c) + 40 || Color.blue(c) > 2 * Color.red(c) + 40) n++
                }
            }
            return n
        }
        assertEquals(0, francs(true))
        assertTrue(francs(false) > 500)
    }

    /** Une grotte : pas de fusée devant la roche, des confettis jusqu'en bas. */
    @Test
    fun sansCielDesConfettis() {
        val a = vivant(devant(0))
        voir(a)
        passer(a, 3f)
        val b = voir(a)
        assertTrue("pas de confettis en bas", allumes(b, 66, 132) > 50)
        assertTrue("plus que des confettis", allumes(b, 0, 132) < 200 * 132 / 20)
    }

    @Test
    fun chaqueLieuSaitOuEstSonCiel() {
        val s = fete
        fun ouvert(l: Lieu) = Feux.ciel(
            Paysages.premierPlan(l, Heure.de(Rarete.COMMUN, null), null, 236, 152, s, Paysages.Facture.VIGNETTE), boite).ouvert
        for (l in listOf(Lieu.MUSEL, Lieu.GELLE_FRA, Lieu.PEITRUSDALL)) assertTrue("$l", ouvert(l))
        for (l in listOf(Lieu.HOHLLAY, Lieu.BREEDEWEE, Lieu.WOLLEFSSCHLUCHT)) assertTrue("$l", !ouvert(l))
    }

    @Test
    fun lImageFigeeEtLaCarteOuverteNeSeConfondentPas() {
        for (fete in listOf(fete, Souvenir(Saison.WANTER, Fete.NEIJOERSCHDAG))) {
        fun image(vivant: Boolean) = Paysages.image(
            Lieu.MUSEL, Heure.de(Rarete.COMMUN, null), null, 236, 152, fete, Paysages.Facture.GOUACHE, sceneVivante = vivant)!!
        val fige = image(false)
        val nu = image(true)
        assertTrue("un seul rendu pour les deux", !fige.sameAs(nu))
        assertTrue("image figée perdue", image(false).sameAs(fige))
        }
    }
}
