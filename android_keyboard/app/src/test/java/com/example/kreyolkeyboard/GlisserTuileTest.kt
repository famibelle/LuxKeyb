package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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

/**
 * Wuertlück au doigt (70.5.0) : une tuile **glissée** jusqu'au trou de la
 * phrase s'y pose et se juge, une tuile **touchée** y vole aussi, une tuile
 * lâchée loin du trou revient à sa place sans rien juger. Les autres tests
 * appellent la réponse directement ; celui-ci passe par les vrais gestes et
 * les vraies coordonnées, animations comprises.
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images du geste.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GlisserTuileTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val classe = SettingsActivity.ClozeFragment::class.java
    private val looper = shadowOf(Looper.getMainLooper())

    private fun capturer(v: View, nom: String) {
        if (dossier == null || System.getProperty("planche.carnet") == null) return
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "glisser").mkdirs()
        File(dossier, "glisser/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun centre(v: View): Pair<Float, Float> {
        val o = IntArray(2).also { v.getLocationInWindow(it) }
        return (o[0] + v.width / 2f) to (o[1] + v.height / 2f)
    }

    private fun geste(v: View, action: Int, x: Float, y: Float, debut: Long) {
        val e = MotionEvent.obtain(debut, SystemClock.uptimeMillis(), action, x, y, 0)
        v.dispatchTouchEvent(e)
        e.recycle()
    }

    /** Glisse [tuile] jusqu'en ([x], [y]) en fenêtre ; [photo] est prise à mi-chemin. */
    private fun glisser(tuile: View, x: Float, y: Float, photo: (() -> Unit)? = null) {
        val (x0, y0) = centre(tuile)
        val debut = SystemClock.uptimeMillis()
        geste(tuile, MotionEvent.ACTION_DOWN, x0, y0, debut)
        for (k in 1..10) {
            geste(tuile, MotionEvent.ACTION_MOVE, x0 + (x - x0) * k / 10, y0 + (y - y0) * k / 10, debut)
            looper.idleFor(Duration.ofMillis(16))
            if (k == 9) photo?.invoke()
        }
        geste(tuile, MotionEvent.ACTION_UP, x, y, debut)
    }

    private fun toucher(tuile: View) {
        val (x, y) = centre(tuile)
        val debut = SystemClock.uptimeMillis()
        geste(tuile, MotionEvent.ACTION_DOWN, x, y, debut)
        geste(tuile, MotionEvent.ACTION_UP, x, y, debut)
    }

    @Test
    fun glisserToucherLacher() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        Carnet.vider(ctx)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.ClozeFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertlueck").commitNow()
        looper.idleFor(Duration.ofMillis(1_500))
        val decor = activite.window.decorView

        @Suppress("UNCHECKED_CAST")
        val manche = classe.getDeclaredMethod("getRound").apply { isAccessible = true }.invoke(fragment) as List<ClozeQuestion>
        @Suppress("UNCHECKED_CAST")
        val tuiles = classe.getDeclaredField("tuiles").apply { isAccessible = true }.get(fragment) as List<Button>
        val boite = { classe.getDeclaredMethod("boiteDuTrou").apply { isAccessible = true }.invoke(fragment) as RectF? }
        val repondu = { classe.getDeclaredMethod("getAnswered").apply { isAccessible = true }.invoke(fragment) as Boolean }
        val index = { classe.getDeclaredMethod("getQuestionIndex").apply { isAccessible = true }.invoke(fragment) as Int }
        capturer(decor, "0_plateau.png")

        val q = manche[0]
        val juste = q.options.indexOf(q.answer)
        val fausse = q.options.indices.first { it != juste }
        val trou = boite()
        assertNotNull("le trou a une place à l'écran", trou)

        // Lâchée loin du trou : elle revient, rien n'est jugé.
        // Dans l'autre moitié de l'écran : selon la phrase tirée, la tuile peut
        // se trouver juste sous le trou, et un geste sur place est un toucher.
        val ailleurs = decor.width * if (centre(tuiles[fausse]).first < decor.width / 2f) 0.75f else 0.25f
        glisser(tuiles[fausse], ailleurs, trou!!.bottom + 400f)
        looper.idleFor(Duration.ofMillis(600))
        assertFalse(repondu())
        assertEquals(0f, tuiles[fausse].translationX, 0.5f)
        assertTrue("revenue, elle se joue encore", tuiles[fausse].isEnabled)

        // Touchée, la fausse vole au trou, n'entre pas et s'éteint.
        toucher(tuiles[fausse])
        looper.idleFor(Duration.ofMillis(1_200))
        assertFalse(repondu())
        assertFalse("éteinte", tuiles[fausse].isEnabled)
        assertEquals(0f, tuiles[fausse].translationY, 0.5f)
        capturer(decor, "1_eteinte.png")

        // Glissée jusqu'au trou, la bonne s'y pose.
        val t = boite()!!
        glisser(tuiles[juste], t.centerX(), t.centerY()) { capturer(decor, "2_glisse.png") }
        looper.idleFor(Duration.ofMillis(500))
        assertTrue("la bonne tuile glissée dans le trou répond", repondu())
        capturer(decor, "3_pose.png")

        // La phrase suivante vient seule.
        looper.idleFor(Duration.ofSeconds(18))
        assertEquals(1, index())
        assertFalse(repondu())
        capturer(decor, "4_suivante.png")

        // Touchée, la bonne y vole aussi ; un toucher sur la table passe à la suite.
        val q2 = manche[1]
        toucher(tuiles[q2.options.indexOf(q2.answer)])
        looper.idleFor(Duration.ofMillis(500))
        assertTrue(repondu())
        assertTrue("trouvée du premier coup, la carte est au carnet", Carnet.contient(ctx, q2.answer))
        (classe.getDeclaredField("btnNext").apply { isAccessible = true }.get(fragment) as Button).performClick()
        looper.idleFor(Duration.ofMillis(1_000))
        assertEquals(2, index())
        // Retrouvée après un essai, la première n'a pas donné de carte.
        if (q.answer != q2.answer) assertFalse(Carnet.contient(ctx, q.answer))
        assertTrue("les tuiles de la nouvelle phrase se jouent", tuiles.filter { it.parent != null }.all { it.isEnabled })
    }
}
