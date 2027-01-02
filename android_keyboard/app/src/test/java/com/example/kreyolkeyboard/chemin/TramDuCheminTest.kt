package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.Calendar
import kotlin.math.hypot

/**
 * Le tram de la Rout Bréck : il reste dans la ville, sur ses rails, et
 * disparaît tout entier sous le jalon où il s'arrête.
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

    @Test
    fun leTramResteDansLaVille() {
        val premier = Chemin.Monde.STAD.ordinal * Chemin.PAR_MONDE
        for (largeur in intArrayOf(320, 360, 411, 600, 800, 1280)) {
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
            for (temps in floatArrayOf(0f, 3f, 5.5f, 6.5f, 9f, 13f, 17f, 20f, 25f, 27f)) {
                image.eraseColor(Color.TRANSPARENT)
                vie.temps = temps
                vie.peindreLeTram(Canvas(image).apply { translate(0f, -cadre.toFloat()) })
                image.getPixels(points, 0, image.width, 0, 0, image.width, image.height)
                var peints = 0
                var horsDuJalon = 0
                for (i in points.indices) {
                    if (Color.alpha(points[i]) < 120) continue
                    peints++
                    val x = (i % image.width).toFloat()
                    val y = (i / image.width + cadre).toFloat()
                    assertTrue("le tram sort de la ville à $largeur dp ($temps s)", y > haut && y < bas)
                    assertTrue("le tram déraille en ($x, $y) à $largeur dp", carte.rails.ecart(x, y) < 7f)
                    if ((premier..premier + 1).none {
                            hypot(carte.centreX(it) - x, carte.centreY(it) - y) < carte.rayonDuJeton + 1f
                        }) horsDuJalon++
                }
                assertTrue("pas de tram à $largeur dp", peints > 200)
                if (temps == 0f || temps == 13f || temps == 27f) {
                    assertEquals("à l'arrêt, la rame dépasse du jalon à $largeur dp", 0, horsDuJalon)
                }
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
            for (temps in floatArrayOf(4.4f, 5.9f)) {
                vie.temps = temps
                val image = Bitmap.createBitmap(largeur * 2, bas, Bitmap.Config.ARGB_8888)
                pile.draw(Canvas(image))
                File(dossier, "tram_${nom}_${largeur}_$temps.png").outputStream()
                    .use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
    }
}
