package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import org.junit.After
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
 * La ville haute de la dernière région du voyage : elle ne cache ni la
 * route, ni un jalon, ni un nom de lieu, ni l'Alzette, du petit téléphone à
 * la tablette. Avec `-Pplanche=<dossier>`, la région entière en images.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class VilleHauteTest {

    private val ctx: Context = RuntimeEnvironment.getApplication()
    private val profondeur = VilleHaute.PROFONDEUR.toInt()

    @After
    fun rendreLHeure() {
        Nuit.maintenant = { Calendar.getInstance() }
        Saisons.rafraichir()
    }

    private fun enJuillet(mois: Int = 7) {
        Nuit.maintenant = { Calendar.getInstance().apply { set(2027, mois - 1, 15, 11, 0, 0) } }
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
    fun rienNEstCache() {
        enJuillet()
        val tout = ArrayList<String>()
        for (largeur in intArrayOf(320, 360, 393, 411, 480, 600, 800, 1280)) {
            val carte = VueChemin(ctx)
            poser(carte, largeur)
            val image = Bitmap.createBitmap(largeur, profondeur, Bitmap.Config.ARGB_8888)
            carte.ville.dessiner(Canvas(image), false, 10.5f) { _, _, _, _ -> }
            val fil = carte.eaux.fils.getValue(5)
            val fautes = HashMap<String, Int>()
            var peints = 0
            for (y in 0 until profondeur step 2) for (x in 0 until largeur step 2) {
                // Les ombres portées ne comptent pas : elles ne cachent rien.
                if (Color.alpha(image.getPixel(x, y)) < 120) continue
                peints++
                val fx = x.toFloat()
                val fy = y.toFloat()
                val quoi = when {
                    (30..35).any { hypot(carte.centreX(it) - fx, carte.centreY(it) - fy) < 24f } -> "un jalon"
                    (30..35).any {
                        kotlin.math.abs(carte.centreX(it) - fx) < 36f && fy - carte.centreY(it) in 30f..48f
                    } -> "un nom"
                    kotlin.math.abs(carte.xDuChemin(fy) - fx) < 9f -> "la route"
                    // La flèche de l'abbaye, elle, passe devant la rivière.
                    fy < 340f && kotlin.math.abs(fx - carte.ville.abbaye()) < 30f -> null
                    fil.ecart(fx, fy) < 5.5f -> "l'Alzette"
                    else -> null
                } ?: continue
                fautes.merge("$quoi vers ${y / 40 * 40}", 1, Int::plus)
            }
            if (fautes.isNotEmpty()) tout += "$largeur dp : $fautes"
            assertTrue("pas de ville à $largeur dp", peints > largeur * 40)
        }
        assertTrue("la ville cache $tout", tout.isEmpty())
    }

    /** Une maison isolée posée sur un houppier a l'air de tenir dans l'arbre. */
    @Test
    fun aucunArbreNePorteUneMaison() {
        for (largeur in intArrayOf(320, 360, 411, 600, 800, 1280)) {
            val carte = VueChemin(ctx)
            poser(carte, largeur)
            assertTrue("pas de maison isolée à $largeur dp", carte.ville.isolees.isNotEmpty())
            for ((_, x, y) in carte.ville.isolees) for (r in intArrayOf(7, 11, 16)) for (cote in -1..1) {
                assertTrue(
                    "un arbre peut porter la maison de $x, $y à $largeur dp",
                    carte.ville.occupe(x + cote * (8f + r), y, r.toFloat())
                )
            }
        }
    }

    /** Une planche de relecture : chaque largeur, l'hiver, l'été et la nuit. */
    @Test
    @Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-xhdpi")
    fun planche() {
        val dossier = System.getProperty("planche") ?: return
        for (largeur in intArrayOf(320, 360, 411, 800)) for ((nom, mois, nuit) in listOf(
            Triple("hiver", 1, false), Triple("ete", 7, false), Triple("nuit", 7, true)
        )) {
            enJuillet(mois)
            val carte = VueChemin(ctx)
            carte.etat = VueChemin.Etat(
                IntArray(36) { if (it < 33) 1 + it % 3 else 0 }, BooleanArray(36) { it < 34 }, 34, 34,
                List(6) { "STAD" }
            )
            carte.nuit = nuit
            val vie = VieDuChemin(ctx)
            vie.carte = carte
            vie.nuit = nuit
            vie.layout(0, 0, largeur * 2, profondeur * 2)
            val pile = carte.empiler(vie)
            poser(pile, largeur * 2)
            vie.temps = 4f
            val image = Bitmap.createBitmap(largeur * 2, profondeur * 2, Bitmap.Config.ARGB_8888)
            pile.draw(Canvas(image))
            File(dossier, "ville_${nom}_$largeur.png").outputStream()
                .use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
