package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.GridView
import android.widget.TextView
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.Sensations
import com.example.kreyolkeyboard.wordsearch.Gelule
import com.example.kreyolkeyboard.wordsearch.WordSearchGridAdapter
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration
import kotlin.random.Random

/**
 * Wuertsich, 70.9.0 : l'indice entoure la première lettre d'un mot (et
 * sonne), le mot trouvé fait monter son étiquette « MOT · sens » de la grille
 * et s'envoler ses points, à moitié s'il a eu son indice ; deux indices par
 * grille, pas un de plus.
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BulleIndiceWuertsichTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val classe = SettingsActivity.WordSearchFragment::class.java
    private val looper = shadowOf(Looper.getMainLooper())

    private class Rien : Random() {
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = until - 1
    }

    @After
    fun fin() { Sensations.journal = null }

    private fun avancer(ms: Long) {
        val fin = SystemClock.uptimeMillis() + ms
        var garde = 0
        while (garde++ < 20_000) {
            val prochaine = looper.nextScheduledTaskTime.toMillis()
            if (prochaine == 0L || prochaine > fin) break
            looper.runOneTask()
        }
        val reste = fin - SystemClock.uptimeMillis()
        if (reste > 0) org.robolectric.shadows.ShadowSystemClock.advanceBy(Duration.ofMillis(reste))
    }

    private fun capturer(v: View, nom: String) {
        if (dossier == null || System.getProperty("planche.carnet") == null) return
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "indice").mkdirs()
        File(dossier, "indice/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun textes(g: ViewGroup): List<String> =
        (0 until g.childCount).mapNotNull { (g.getChildAt(it) as? TextView)?.text?.toString() }

    @Test
    fun indiceEtiquettePoints() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        Carnet.vider(ctx)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.WordSearchFragment()
        fragment.hasard = Rien()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertsich").commitNow()
        looper.idleFor(Duration.ofMillis(1_500))
        val decor = activite.window.decorView
        val hote = activite.findViewById<ViewGroup>(android.R.id.content)

        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.WordSearchFragment.Partie
        val grille = classe.getDeclaredField("gridView").apply { isAccessible = true }.get(fragment) as GridView
        val gelule = classe.getDeclaredField("gelule").apply { isAccessible = true }.get(fragment) as Gelule
        val bouton = classe.getDeclaredField("btnIndice").apply { isAccessible = true }.get(fragment) as TextView
        val adaptateur = grille.adapter as WordSearchGridAdapter
        val puzzle = memoire.puzzle!!
        val n = puzzle.gridSize
        val mots = puzzle.words

        fun toucher(action: Int, position: Int) {
            val e = MotionEvent.obtain(0L, 0L, action, 0f, 0f, 0)
            adaptateur.handleTouchEvent(position, e, grille)
            e.recycle()
        }
        fun tracer(cases: List<Int>) {
            toucher(MotionEvent.ACTION_DOWN, cases.first())
            cases.drop(1).forEach { toucher(MotionEvent.ACTION_MOVE, it) }
            toucher(MotionEvent.ACTION_UP, cases.last())
        }

        // L'indice : la première lettre du premier mot s'entoure, et sonne.
        Sensations.journal = mutableListOf()
        bouton.performClick()
        avancer(100)
        assertEquals(listOf(Sensations.Geste.INDICE), Sensations.journal)
        assertEquals(SettingsActivity.WordSearchFragment.INDICES - 1, memoire.indicesRestants)
        assertEquals(setOf(mots[0].cases(n).first()), gelule.reperes)
        capturer(decor, "1_indice.png")

        // Trouvé, il rapporte la moitié de ses points ; son étiquette monte.
        val avant = memoire.score
        tracer(mots[0].cases(n))
        avancer(360)
        assertEquals(mots[0].word.length * 10 / 2, memoire.score - avant)
        val bulle = textes(hote).firstOrNull { it.startsWith(mots[0].word.uppercase()) }
        assertTrue("l'étiquette du mot est posée : ${textes(hote)}", bulle != null)
        assertTrue("des points s'envolent", textes(hote).any { it.startsWith("+") })
        assertTrue("l'indice a servi : plus de repère", gelule.reperes.isEmpty())
        capturer(decor, "2_etiquette.png")
        avancer(2_200)
        assertFalse("l'étiquette est repartie", textes(hote).any { it.startsWith(mots[0].word.uppercase()) })

        // Un mot sans indice : ses points entiers.
        val avant2 = memoire.score
        tracer(mots[1].cases(n))
        avancer(2_400)
        assertEquals(mots[1].word.length * 10, memoire.score - avant2)

        // Deux indices par grille, pas un de plus.
        bouton.performClick()
        avancer(100)
        assertEquals(0, memoire.indicesRestants)
        assertFalse(bouton.isEnabled)
        bouton.performClick()
        assertEquals(2, memoire.indices.size)
        capturer(decor, "3_indices_epuises.png")
    }
}
