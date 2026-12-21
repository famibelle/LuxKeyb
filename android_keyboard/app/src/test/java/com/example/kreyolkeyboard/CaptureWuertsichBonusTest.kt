package com.example.kreyolkeyboard

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.View
import com.example.kreyolkeyboard.carnet.Carnet
import org.junit.Assume.assumeTrue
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
 * Le bonus surprise de Wuertsich : un brillant, puis des points doublés.
 * Ne tourne qu'avec `-Pplanche=<dossier> -PplancheCarnet`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureWuertsichBonusTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    private val classe = SettingsActivity.WordSearchFragment::class.java

    /** Un tirage écrit d'avance ; ensuite, plus rien. */
    private class Ecrit(vararg cases: Int) : Random() {
        private val suite = ArrayDeque(cases.toList())
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = suite.removeFirstOrNull() ?: (until - 1)
    }

    private fun ecrire(b: Bitmap, nom: String) {
        File(dossier, "wuertsich").mkdirs()
        File(dossier, "wuertsich/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun capturer(activite: SettingsActivity, nom: String) {
        val decor = activite.window.decorView
        decor.measure(View.MeasureSpec.makeMeasureSpec(decor.width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(decor.height, View.MeasureSpec.EXACTLY))
        decor.layout(decor.left, decor.top, decor.right, decor.bottom)
        val b = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        decor.draw(Canvas(b))
        ecrire(b, nom)
    }

    @Test
    fun bonus() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        Carnet.vider(ctx)
        android.provider.Settings.Global.putFloat(ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.WordSearchFragment()
        fragment.hasard = Ecrit(0, 2)
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertsich").commitNow()
        val looper = shadowOf(Looper.getMainLooper())
        looper.idleFor(Duration.ofMillis(1_500))
        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.WordSearchFragment.Partie
        val trouver = classe.getDeclaredMethod("onWordFound", String::class.java).apply { isAccessible = true }
        val mots = memoire.puzzle!!.words
        trouver.invoke(fragment, mots[0].word)
        looper.idleFor(Duration.ofMillis(300))
        capturer(activite, "1_brillant.png")
        looper.idleFor(Duration.ofMillis(3_000))
        trouver.invoke(fragment, mots[1].word)
        looper.idleFor(Duration.ofMillis(300))
        capturer(activite, "2_double.png")

        // 70.2.0 : la table de jeu. Un mot tracé au doigt passe au vert dans
        // la grille, un autre est en cours de tracé.
        looper.idleFor(Duration.ofMillis(6_000))
        val grille = classe.getDeclaredField("gridView").apply { isAccessible = true }
            .get(fragment) as android.widget.GridView
        val adaptateur = grille.adapter as com.example.kreyolkeyboard.wordsearch.WordSearchGridAdapter
        val n = memoire.puzzle!!.gridSize
        fun cases(m: com.example.kreyolkeyboard.wordsearch.WordSearchWord): List<Int> {
            val (dl, dc) = when (m.direction) {
                com.example.kreyolkeyboard.wordsearch.WordDirection.HORIZONTAL -> 0 to 1
                com.example.kreyolkeyboard.wordsearch.WordDirection.VERTICAL -> 1 to 0
                com.example.kreyolkeyboard.wordsearch.WordDirection.DIAGONAL_DOWN_RIGHT -> 1 to 1
                com.example.kreyolkeyboard.wordsearch.WordDirection.DIAGONAL_DOWN_LEFT -> 1 to -1
                com.example.kreyolkeyboard.wordsearch.WordDirection.HORIZONTAL_REVERSE -> 0 to -1
                com.example.kreyolkeyboard.wordsearch.WordDirection.VERTICAL_REVERSE -> -1 to 0
                com.example.kreyolkeyboard.wordsearch.WordDirection.DIAGONAL_UP_RIGHT -> -1 to 1
                com.example.kreyolkeyboard.wordsearch.WordDirection.DIAGONAL_UP_LEFT -> -1 to -1
            }
            return m.word.indices.map { (m.startRow + dl * it) * n + m.startCol + dc * it }
        }
        fun toucher(action: Int, position: Int) {
            val evenement = android.view.MotionEvent.obtain(0L, 0L, action, 0f, 0f, 0)
            adaptateur.handleTouchEvent(position, evenement, grille)
            evenement.recycle()
        }
        val trace = cases(mots[2])
        toucher(android.view.MotionEvent.ACTION_DOWN, trace.first())
        toucher(android.view.MotionEvent.ACTION_MOVE, trace.last())
        toucher(android.view.MotionEvent.ACTION_UP, trace.last())
        looper.idleFor(Duration.ofMillis(6_000))
        val enCours = cases(mots[3])
        toucher(android.view.MotionEvent.ACTION_DOWN, enCours.first())
        toucher(android.view.MotionEvent.ACTION_MOVE, enCours[enCours.size - 2])
        looper.idleFor(Duration.ofMillis(100))
        (classe.getDeclaredField("pastilleBonus").apply { isAccessible = true }.get(fragment) as? View)
            ?.let { com.example.kreyolkeyboard.crossword.Fanfare.retirer(it) }
        looper.idleFor(Duration.ofMillis(100))
        capturer(activite, "3_plateau.png")
    }
}
