package com.example.kreyolkeyboard

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.example.kreyolkeyboard.carnet.Carnet
import android.view.MotionEvent
import android.widget.GridView
import com.example.kreyolkeyboard.wordsearch.WordSearchGridAdapter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.io.File
import java.time.Duration
import kotlin.random.Random

/**
 * La fin d'une grille de Wuertsich (70.10.0) : le bilan montre les points de
 * la grille, la précision des tracés, les indices pris et les mots trouvés,
 * sous une pluie de confettis.
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BilanWuertsichTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val classe = SettingsActivity.WordSearchFragment::class.java
    private val looper = shadowOf(Looper.getMainLooper())

    private class Rien : Random() {
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = until - 1
    }

    /** Avance l'horloge tâche par tâche, pour photographier une animation en cours. */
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

    private fun capturer(dialogue: AlertDialog, nom: String) {
        if (dossier == null || System.getProperty("planche.carnet") == null) return
        val v = dialogue.window!!.decorView
        val d = v.resources.displayMetrics.density
        v.measure(View.MeasureSpec.makeMeasureSpec((328 * d).toInt(), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec((720 * d).toInt(), View.MeasureSpec.AT_MOST))
        v.layout(0, 0, v.measuredWidth, v.measuredHeight)
        val marge = (16 * d).toInt()
        val b = Bitmap.createBitmap(v.measuredWidth + 2 * marge, v.measuredHeight + 2 * marge, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        c.drawColor(Color.parseColor("#757575"))
        c.translate(marge.toFloat(), marge.toFloat())
        v.draw(c)
        File(dossier, "bilan_wuertsich").mkdirs()
        File(dossier, "bilan_wuertsich/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun textes(v: View): List<TextView> = when (v) {
        is TextView -> listOf(v)
        is ViewGroup -> (0 until v.childCount).flatMap { textes(v.getChildAt(it)) }
        else -> emptyList()
    }

    @Test
    fun bilanDeLaGrille() {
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

        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.WordSearchFragment.Partie
        val grille = classe.getDeclaredField("gridView").apply { isAccessible = true }.get(fragment) as GridView
        val bouton = classe.getDeclaredField("btnIndice").apply { isAccessible = true }.get(fragment) as TextView
        val adaptateur = grille.adapter as WordSearchGridAdapter
        val puzzle = memoire.puzzle!!
        val n = puzzle.gridSize
        fun toucher(action: Int, position: Int) {
            val e = MotionEvent.obtain(0L, 0L, action, 0f, 0f, 0)
            adaptateur.handleTouchEvent(position, e, grille)
            e.recycle()
        }
        fun tracer(cases: List<Int>) {
            toucher(MotionEvent.ACTION_DOWN, cases.first())
            cases.drop(1).forEach { toucher(MotionEvent.ACTION_MOVE, it) }
            toucher(MotionEvent.ACTION_UP, cases.last())
            looper.idleFor(Duration.ofMillis(2_500))
        }

        // Un tracé pour rien, un indice, puis tous les mots.
        val toutes = puzzle.words.flatMap { it.cases(n) }.toSet()
        val libre = (0 until n * n).first { it !in toutes && (it + 1) % n != 0 && it + 1 !in toutes }
        tracer(listOf(libre, libre + 1))
        bouton.performClick()
        puzzle.words.forEach { tracer(it.cases(n)) }
        assertEquals(puzzle.words.size + 1, memoire.traces)
        assertEquals(puzzle.words.size, memoire.tracesJustes)
        assertTrue(memoire.pointsGrille > 0)

        classe.getDeclaredMethod("montrerLeBilan").apply { isAccessible = true }.invoke(fragment)
        val bilan = ShadowDialog.getLatestDialog() as AlertDialog
        val pluie = com.example.kreyolkeyboard.zuelen.Compteur.duree(memoire.pointsGrille) + 120L
        avancer(pluie + 380L)
        val hote = bilan.window!!.decorView.findViewById<ViewGroup>(android.R.id.content)
        val pose = hote.childCount
        capturer(bilan, "1_confettis.png")
        avancer(4_000)
        assertTrue("les confettis sont partis", hote.childCount < pose)
        capturer(bilan, "2_bilan.png")

        val lus = textes(bilan.window!!.decorView).map { it.text.toString() }
        val attendue = java.text.NumberFormat.getPercentInstance(java.util.Locale.FRENCH)
            .format(puzzle.words.size.toDouble() / (puzzle.words.size + 1))
        assertTrue("la précision des tracés : $attendue dans $lus", lus.contains(attendue))
        assertTrue(lus.contains(ctx.getString(R.string.bilan_indices)))
        assertTrue(lus.contains("${puzzle.words.size} / ${puzzle.words.size}"))
        assertTrue("pas de pastille de record sans record", !lus.contains(ctx.getString(R.string.bilan_nouveau_record)))
    }
}
