package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import com.example.kreyolkeyboard.crossword.Encouragements
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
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
 * Le combo de Wuertlück, rendu par le vrai code dans un téléphone de
 * 360 × 800 dp : une manche jouée question par question, juste sauf la
 * septième. Ne tourne qu'avec `-Pplanche=<dossier> -PplancheCarnet`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureComboTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    private val classe = SettingsActivity.ClozeFragment::class.java

    private fun capturer(v: View, nom: String) {
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "wuertlueck").mkdirs()
        File(dossier, "wuertlueck/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Le cri en cours, figé pleinement entré (voir CaptureEncouragementsTest). */
    private fun figerCri(fragment: SettingsActivity.ClozeFragment) {
        val champ = classe.getDeclaredField("pastilleCri").apply { isAccessible = true }
        val looper = shadowOf(Looper.getMainLooper())
        repeat(200) {
            val cri = champ.get(fragment) as? View ?: return
            if (cri.width > 0 && cri.x != 0f) {
                cri.animate().cancel()
                cri.alpha = 1f; cri.scaleX = 1f; cri.scaleY = 1f
                return
            }
            if (looper.isIdle) return
            looper.runOneTask()
        }
    }

    @Test
    fun combo() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences(Encouragements.PREFS, Context.MODE_PRIVATE).edit().clear().commit()
        Carnet.vider(ctx)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.ClozeFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertlueck").commitNow()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1_500))

        @Suppress("UNCHECKED_CAST")
        val manche = classe.getDeclaredMethod("getRound").apply { isAccessible = true }
            .invoke(fragment) as List<ClozeQuestion>
        val choisir = classe.getDeclaredMethod("onOptionChosen", Int::class.javaPrimitiveType)
            .apply { isAccessible = true }
        val suivante = classe.getDeclaredMethod("goToNextQuestion").apply { isAccessible = true }
        val decor = activite.window.decorView

        capturer(decor, "0_depart.png")
        manche.forEachIndexed { i, q ->
            val juste = q.options.indexOf(q.answer)
            val position = if (i == 6) (juste + 1) % q.options.size else juste
            choisir.invoke(fragment, position)
            figerCri(fragment)
            if (i in setOf(1, 3, 4, 6, 9)) capturer(decor, "${i + 1}_question.png")
            // Figé, le cri ne partirait plus de lui-même.
            com.example.kreyolkeyboard.crossword.Fanfare.retirer(
                classe.getDeclaredField("pastilleCri").apply { isAccessible = true }.get(fragment) as? View
            )
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1_500))
            if (i < manche.size - 1) suivante.invoke(fragment)
        }
        classe.getDeclaredMethod("montrerLeBilan").apply { isAccessible = true }.invoke(fragment)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60_000))
        val dialogue = org.robolectric.shadows.ShadowDialog.getLatestDialog() as android.app.AlertDialog
        val v = dialogue.window!!.decorView
        val d = v.resources.displayMetrics.density
        v.measure(
            View.MeasureSpec.makeMeasureSpec((328 * d).toInt(), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec((700 * d).toInt(), View.MeasureSpec.AT_MOST)
        )
        v.layout(0, 0, v.measuredWidth, v.measuredHeight)
        capturer(v, "bilan.png")
        assertTrue(File(dossier, "wuertlueck").listFiles()!!.size >= 6)
    }
}
