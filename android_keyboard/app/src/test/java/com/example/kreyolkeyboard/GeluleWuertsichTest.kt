package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.widget.GridView
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.wordsearch.CouleursDesMots
import com.example.kreyolkeyboard.wordsearch.WordSearchGridAdapter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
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
 * Wuertsich au surligneur (70.8.0) : le tracé est une gélule qui s'étire
 * sous le doigt, un mot trouvé prend sa propre couleur dans la grille et
 * dans la liste, où il se barre. Un mot déjà trouvé ne se compte pas deux
 * fois, un tracé pour rien ne colore rien.
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GeluleWuertsichTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val classe = SettingsActivity.WordSearchFragment::class.java
    private val looper = shadowOf(Looper.getMainLooper())

    /** Aucun bonus surprise. */
    private class Rien : Random() {
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = until - 1
    }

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
        File(dossier, "gelule").mkdirs()
        File(dossier, "gelule/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun geluleEtCouleurs() {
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

        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.WordSearchFragment.Partie
        val grille = classe.getDeclaredField("gridView").apply { isAccessible = true }.get(fragment) as GridView
        val adaptateur = grille.adapter as WordSearchGridAdapter
        val teinte = classe.getDeclaredMethod("teinte", Int::class.javaPrimitiveType).apply { isAccessible = true }
        val puzzle = memoire.puzzle!!
        val n = puzzle.gridSize
        val mots = puzzle.words

        fun toucher(action: Int, position: Int) {
            val e = MotionEvent.obtain(0L, 0L, action, 0f, 0f, 0)
            adaptateur.handleTouchEvent(position, e, grille)
            e.recycle()
        }
        fun tracer(cases: List<Int>, photo: String? = null) {
            toucher(MotionEvent.ACTION_DOWN, cases.first())
            for (k in 1 until cases.size) {
                toucher(MotionEvent.ACTION_MOVE, cases[k])
                if (photo != null && k == cases.size - 2) { avancer(16); capturer(decor, photo) }
            }
            toucher(MotionEvent.ACTION_UP, cases.last())
        }

        // Le premier mot, tracé : la gélule s'étire, puis vire au vert.
        val premier = mots[0].cases(n)
        tracer(premier, "1_trace.png")
        avancer(90)
        capturer(decor, "2_trouve.png")
        assertEquals(listOf(0), memoire.ordre)
        assertEquals(0, teinte.invoke(fragment, premier.first()))
        avancer(800)

        // Deux autres mots, chacun sa couleur.
        tracer(mots[1].cases(n))
        avancer(600)
        tracer(mots[2].cases(n).reversed())
        avancer(800)
        assertEquals(listOf(0, 1, 2), memoire.ordre)
        assertNotEquals(CouleursDesMots.fond(0), CouleursDesMots.fond(1))
        val seule = mots[1].cases(n).first { c -> mots[2].cases(n).none { it == c } && premier.none { it == c } }
        assertEquals(1, teinte.invoke(fragment, seule))

        // Retracé, un mot trouvé ne compte pas deux fois.
        val trouves = memoire.wordsFound
        tracer(premier)
        avancer(500)
        assertEquals(trouves, memoire.wordsFound)

        // Un tracé qui ne donne rien ne colore rien.
        val toutes = mots.flatMap { it.cases(n) }.toSet()
        val libre = (0 until n * n).firstOrNull { it !in toutes && it + 1 < n * n && (it + 1) % n != 0 && it + 1 !in toutes }
        if (libre != null) {
            tracer(listOf(libre, libre + 1))
            avancer(400)
            assertNull(teinte.invoke(fragment, libre))
            assertEquals(3, memoire.ordre.size)
        }
        // Un quatrième, en cours de tracé, pour la photo du plateau.
        val enCours = mots[3].cases(n)
        toucher(MotionEvent.ACTION_DOWN, enCours.first())
        toucher(MotionEvent.ACTION_MOVE, enCours[enCours.size - 2])
        avancer(16)
        capturer(decor, "3_plateau.png")
        toucher(MotionEvent.ACTION_UP, enCours[enCours.size - 2])
    }
}
