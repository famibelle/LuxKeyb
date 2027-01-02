package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Le tram de la Rout Bréck : il traverse la ville d'un bord à l'autre de
 * l'écran, sur ses rails, sans en sortir ni rien toucher.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TramDuCheminTest {

    private val ctx: Context = RuntimeEnvironment.getApplication()

    @After
    fun rendreLHeure() {
        Nuit.maintenant = { Calendar.getInstance() }
        Saisons.rafraichir()
    }

    private fun poser(vue: View, largeur: Int) {
        vue.measure(
            View.MeasureSpec.makeMeasureSpec(largeur, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        vue.layout(0, 0, vue.measuredWidth, vue.measuredHeight)
    }

    private val largeurs = intArrayOf(320, 360, 411, 600, 800, 1280)

    @Test
    fun leTramTraverseLaVille() {
        val premier = Chemin.Monde.STAD.ordinal * Chemin.PAR_MONDE
        for (largeur in largeurs) {
            val carte = VueChemin(ctx)
            poser(carte, largeur)
            val vie = VieDuChemin(ctx)
            vie.carte = carte
            vie.layout(0, 0, largeur, carte.height)
            val (haut, bas) = carte.bornesDeLaRegion(Chemin.Monde.STAD.ordinal)
            // Le drapeau du palais, dans la même couche, est plus haut : il ne compte pas.
            val cadre = (carte.centreY(premier + 1) - 60f).toInt()
            val image = Bitmap.createBitmap(largeur, bas.toInt() - cadre + 80, Bitmap.Config.ARGB_8888)
            val points = IntArray(image.width * image.height)
            var gauche = Float.MAX_VALUE
            var droite = 0f
            var absences = 0
            for (temps in 0..110 step 2) {
                image.eraseColor(Color.TRANSPARENT)
                if (temps > 0) repeat(40) { vie.avancer(.05f) }
                vie.peindreLeTram(Canvas(image).apply { translate(0f, -cadre.toFloat()) })
                image.getPixels(points, 0, image.width, 0, 0, image.width, image.height)
                var peints = 0
                for (i in points.indices) {
                    if (Color.alpha(points[i]) < 120) continue
                    peints++
                    val x = (i % image.width).toFloat()
                    val y = (i / image.width + cadre).toFloat()
                    gauche = minOf(gauche, x)
                    droite = maxOf(droite, x)
                    assertTrue("le tram sort de la ville à $largeur dp ($temps s)", y > haut && y < bas)
                    assertTrue("le tram déraille en ($x, $y) à $largeur dp", carte.rails.ecart(x, y) < 7f)
                }
                if (temps == 0) assertTrue("pas de tram sans animation à $largeur dp", peints > 200)
                if (peints == 0) absences++
            }
            assertTrue("le tram ne va pas d'un bord à l'autre à $largeur dp", gauche < 2f && droite > largeur - 3f)
            assertTrue("le tram ne sort jamais de l'écran à $largeur dp", absences > 0)
        }
    }

    /** Penché à rebours, il freine, s'arrête et repart dans l'autre sens ; à peine penché, il ralentit seulement. */
    @Test
    fun leTramSuitLaPente() {
        val tram = Tram(1f)
        fun rouler(secondes: Float, pente: Float) = repeat((secondes * 20).toInt()) { tram.avancer(.05f, pente, 600f) }
        rouler(1f, 0f)
        assertEquals(Tram.ALLURE, tram.vitesse, .1f)
        rouler(3f, .8f)
        assertTrue("la pente ne l'accélère pas", tram.vitesse > Tram.ALLURE * 1.3f)
        rouler(2f, -.3f)
        assertTrue("une petite pente le fait déjà tourner", tram.vitesse > 0f && tram.vitesse < Tram.ALLURE)
        rouler(.5f, -.8f)
        assertTrue("il fait demi-tour d'un coup", tram.vitesse > 0f)
        rouler(3f, -.8f)
        assertTrue("il ne fait pas demi-tour", tram.vitesse < -Tram.ALLURE)
        rouler(2f, 0f)
        assertEquals("à plat, il ne garde pas son sens", -Tram.ALLURE, tram.vitesse, .1f)
        tram.toucher()
        rouler(1f, 0f)
        assertEquals("le doigt ne l'arrête pas", 0f, tram.vitesse, .1f)
        rouler(3f, 0f)
        assertEquals("il ne repart pas", -Tram.ALLURE, tram.vitesse, .1f)
    }

    /** Une pente tenue ne le garde pas coincé hors de l'écran : le suivant arrive par l'autre bord. */
    @Test
    fun unePenteTenueNeVidePasLaVoie() {
        val tram = Tram(1f)
        var vu = 0
        repeat(4000) {
            tram.avancer(.05f, 1f, 600f)
            if (it > 1000 && tram.place in .2f.. .8f) vu++
        }
        assertTrue("plus de tram quand on penche", vu > 800)
    }

    /** La voie ne passe l'eau que sur le pont, et ne touche ni le Grund, ni une maison, ni un autre jalon. */
    @Test
    fun laVoieEstLibre() {
        val premier = Chemin.Monde.STAD.ordinal * Chemin.PAR_MONDE
        val p = FloatArray(4)
        for (largeur in largeurs) {
            val carte = VueChemin(ctx)
            poser(carte, largeur)
            val pont = carte.eaux.fils.getValue(Chemin.Monde.STAD.ordinal).ponts
                .minByOrNull { abs(it.y - (carte.centreY(0) - Eaux.ROUT_BRECK.toFloat() * carte.hauteurDuPas)) }!!
            for (i in 0 until carte.rails.taille) {
                carte.rails.lire(i * 2f, 0f, p)
                val (x, y) = p
                if (x < 0f || x > largeur) continue
                assertTrue(
                    "la voie est dans l'eau en ($x, $y) à $largeur dp",
                    hypot(x - pont.x, y - pont.y) < 24f || !carte.surLEau(x, y, 0f)
                )
                assertFalse("la voie touche la ville en ($x, $y) à $largeur dp", carte.surLaVille(x, y, 2f))
                for (n in Chemin.NIVEAUX.indices) if (n !in premier..premier + 1) assertTrue(
                    "la voie passe sous le jalon ${n + 1} à $largeur dp",
                    hypot(x - carte.centreX(n), y - carte.centreY(n)) > carte.rayonDuJeton + 8f
                )
            }
        }
    }

    /** Une planche de relecture : la Rout Bréck et la ville au-dessus. */
    @Test
    @Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-xhdpi")
    fun planche() {
        val dossier = System.getProperty("planche") ?: return
        for (largeur in intArrayOf(320, 411, 800)) for ((nom, mois, nuit) in listOf(
            Triple("hiver", 1, false), Triple("ete", 7, false), Triple("nuit", 7, true)
        )) {
            Nuit.maintenant = { Calendar.getInstance().apply { set(2027, mois - 1, 15, 11, 0, 0) } }
            Saisons.rafraichir()
            val carte = VueChemin(ctx)
            carte.etat = VueChemin.Etat(
                IntArray(36) { if (it < 33) 1 + it % 3 else 0 }, BooleanArray(36) { it < 34 }, 34, 34,
                List(6) { "STAD" }
            )
            carte.nuit = nuit
            val vie = VieDuChemin(ctx)
            vie.carte = carte
            vie.nuit = nuit
            val pile = carte.empiler(vie)
            poser(pile, largeur * 2)
            vie.layout(0, 0, largeur * 2, pile.height)
            val bas = carte.bornesDeLaRegion(Chemin.Monde.STAD.ordinal).second.toInt()
            for (temps in floatArrayOf(0f, 7.5f)) {
                if (temps > 0f) repeat((temps * 20).toInt()) { vie.avancer(.05f) }
                val image = Bitmap.createBitmap(largeur * 2, bas, Bitmap.Config.ARGB_8888)
                pile.draw(Canvas(image))
                File(dossier, "tram_${nom}_${largeur}_$temps.png").outputStream()
                    .use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
    }
}
