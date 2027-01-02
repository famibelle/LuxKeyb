package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.MotionEvent
import android.view.View
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Calendar

/** Ce que le doigt éveille sur la planche, sans prendre la place d'un jalon ni du défilement. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TouchersDuCheminTest {

    private val ctx: Context = RuntimeEnvironment.getApplication()
    private lateinit var carte: VueChemin
    private lateinit var vie: VieDuChemin

    @Before
    fun poser() {
        Nuit.maintenant = { Calendar.getInstance().apply { set(2027, 6, 15, 11, 0, 0) } }
        Saisons.rafraichir()
        carte = VueChemin(ctx)
        vie = VieDuChemin(ctx)
        vie.carte = carte
        val pile = carte.empiler(vie)
        pile.measure(
            View.MeasureSpec.makeMeasureSpec(411, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        pile.layout(0, 0, pile.measuredWidth, pile.measuredHeight)
        vie.layout(0, 0, 411, pile.measuredHeight)
    }

    @After
    fun rendreLHeure() {
        Nuit.maintenant = { Calendar.getInstance() }
        Saisons.rafraichir()
    }

    private fun toucher(x: Float, y: Float, duree: Long = 60) {
        carte.onTouchEvent(MotionEvent.obtain(0, 0, MotionEvent.ACTION_DOWN, x, y, 0))
        carte.onTouchEvent(MotionEvent.obtain(0, duree, MotionEvent.ACTION_UP, x, y, 0))
    }

    private fun attendre(secondes: Float) = repeat((secondes * 20).toInt()) { vie.avancer(.05f) }

    /** Une rivière, loin des jalons. */
    private fun dansLErnz(): Pair<Float, Float> {
        val fil = carte.eaux.fils.getValue(1)
        return (0 until fil.taille).map { fil.x(it) to fil.y(it) }.first { (x, y) ->
            x in 30f..380f && !carte.poseSurLaCarte(x, y, 30f) && !vie.sousLaChute(x, y)
        }
    }

    @Test
    fun lEauFremitEtLePoissonEstUneSurprise() {
        val (x, y) = dansLErnz()
        toucher(x, y)
        assertEquals("pas de poisson au premier doigt", 1, vie.touchers.nombreDeSauts)
        attendre(3f)
        assertTrue("l'eau frémit encore", vie.touchers.calme)
        var sauts = 0
        repeat(60) { toucher(x, y); sauts += vie.touchers.nombreDeSauts; attendre(3f) }
        assertTrue("$sauts poissons en 60 touchers", sauts in 10..32)
    }

    @Test
    fun unJalonPasseAvantTout() {
        var ouvert = 0
        carte.surNiveau = { ouvert = it }
        for (i in Chemin.NIVEAUX.indices) {
            toucher(carte.centreX(i) + 20f, carte.centreY(i))
            assertEquals(i + 1, ouvert)
            assertTrue("le jalon ${i + 1} éveille autre chose", vie.touchers.calme)
        }
    }

    @Test
    fun unDoigtQuiSePoseNEveilleRien() {
        val (x, y) = dansLErnz()
        toucher(x, y, 900)
        assertTrue(vie.touchers.calme)
    }

    @Test
    fun laForetFrissonneEtLOiseauSEnvole() {
        val arbre = carte.houppiers(0f, carte.height.toFloat()).last {
            it.y > carte.centreY(10) && it.r > 14f && it.x in 30f..380f && !carte.poseSurLaCarte(it.x, it.y, 30f)
        }
        toucher(arbre.x, arbre.y)
        assertFalse("la forêt ne répond pas", vie.touchers.calme)
        assertEquals("pas d'oiseau au premier doigt", 1, vie.touchers.nombreDOiseaux)
        attendre(4f)
        assertTrue("la forêt ne se calme pas", vie.touchers.calme)
    }

    @Test
    fun lesEdificesSontRelevesLaOuIlsSontPeints() {
        for (largeur in intArrayOf(320, 411, 800)) {
            val carte = VueChemin(ctx)
            carte.measure(
                View.MeasureSpec.makeMeasureSpec(largeur, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            carte.layout(0, 0, largeur, carte.measuredHeight)
            val edifices = carte.ville.edifices
            assertTrue("trop peu d'édifices à $largeur dp : ${edifices.size}", edifices.size > 40)
            assertEquals("la cathédrale, Saint-Michel et l'abbaye", 3, edifices.count { it.aDesCloches })
            assertTrue(edifices.filter { it.aDesCloches }.all { it.clochers.isNotEmpty() })
            // Sous chaque fenêtre relevée, la ville est bien peinte.
            val image = Bitmap.createBitmap(largeur, VilleHaute.PROFONDEUR.toInt(), Bitmap.Config.ARGB_8888)
            carte.ville.dessiner(Canvas(image), false, 10f) { _, _, _, _ -> }
            for (f in edifices.flatMap { it.fenetres }) {
                val x = f.centerX().toInt()
                val y = f.centerY().toInt()
                if (x !in 0 until image.width || y !in 0 until image.height) continue
                assertTrue("une fenêtre dans le vide en ($x, $y)", android.graphics.Color.alpha(image.getPixel(x, y)) > 200)
            }
        }
    }
}
