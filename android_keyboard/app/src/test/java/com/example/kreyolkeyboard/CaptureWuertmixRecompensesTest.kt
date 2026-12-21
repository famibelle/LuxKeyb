package com.example.kreyolkeyboard

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.View
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.crossword.Fanfare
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
 * Wuertmix reçoit la base commune des récompenses : combo, bonus surprise
 * (brillant ou points doublés), étoiles et bouquet final. Ne tourne qu'avec
 * `-Pplanche=<dossier> -PplancheCarnet`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureWuertmixRecompensesTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    private val classe = SettingsActivity.WordScrambleFragment::class.java

    /** Un tirage écrit d'avance ; ensuite, plus rien. */
    private class Ecrit(vararg cases: Int) : Random() {
        private val suite = ArrayDeque(cases.toList())
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = suite.removeFirstOrNull() ?: (until - 1)
    }

    private fun ecrire(b: Bitmap, nom: String) {
        File(dossier, "wuertmix").mkdirs()
        File(dossier, "wuertmix/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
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
    fun recompenses() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear()
            .putInt("wuertmix", 1).commit()
        Carnet.vider(ctx)
        // Animations réduites : les pastilles restent posées le temps de la photo.
        android.provider.Settings.Global.putFloat(ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.WordScrambleFragment()
        // Rien, rien, puis un brillant à la troisième bonne réponse.
        fragment.hasard = Ecrit(19, 19, 0)
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertmix").commitNow()
        val looper = shadowOf(Looper.getMainLooper())
        looper.idleFor(Duration.ofMillis(1_500))

        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.WordScrambleFragment.Partie
        val valider = classe.getDeclaredMethod("validateAnswer").apply { isAccessible = true }
        val passer = classe.getDeclaredMethod("skipWord").apply { isAccessible = true }
        val n = memoire.gameWords.size
        for (i in 0 until n) {
            if (i == 6) {
                passer.invoke(fragment)
            } else {
                val mot = memoire.currentWord
                memoire.currentAnswer.clear()
                mot.forEach { memoire.currentAnswer.add(it) }
                valider.invoke(fragment)
            }
            looper.idleFor(Duration.ofMillis(300))
            if (i == 2) capturer(activite, "1_brillant.png")
            if (i == n - 2) capturer(activite, "2_fin.png")
            // Le mot suivant vient seul (71.4.0).
            looper.idleFor(Duration.ofMillis(3_500))
        }
        Fanfare.retirer(classe.getDeclaredField("pastilleBonus").apply { isAccessible = true }.get(fragment) as? View)
        classe.getDeclaredMethod("compterLaFin").apply { isAccessible = true }.invoke(fragment)
        classe.getDeclaredMethod("montrerLeBilan").apply { isAccessible = true }.invoke(fragment)
        looper.idleFor(Duration.ofMillis(60_000))
        val dialogue = ShadowDialog.getLatestDialog() as AlertDialog
        val v = dialogue.window!!.decorView
        val d = v.resources.displayMetrics.density
        v.measure(View.MeasureSpec.makeMeasureSpec((328 * d).toInt(), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec((700 * d).toInt(), View.MeasureSpec.AT_MOST))
        v.layout(0, 0, v.measuredWidth, v.measuredHeight)
        val marge = (16 * d).toInt()
        val b = Bitmap.createBitmap(v.measuredWidth + 2 * marge, v.measuredHeight + 2 * marge, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        c.drawColor(Color.parseColor("#757575"))
        c.translate(marge.toFloat(), marge.toFloat())
        v.draw(c)
        ecrire(b, "3_bilan.png")
        dialogue.dismiss()
        looper.idleFor(Duration.ofMillis(500))
        capturer(activite, "4_record.png")
    }

    /** Le plateau en plein mot (68.0.0) : trois mots trouvés, une lettre posée sur le quatrième. */
    @Test
    fun plateau() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear()
            .putInt("wuertmix", 1).commit()
        android.provider.Settings.Global.putFloat(ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.WordScrambleFragment()
        fragment.hasard = Ecrit()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertmix").commitNow()
        val looper = shadowOf(Looper.getMainLooper())
        looper.idleFor(Duration.ofMillis(1_500))
        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.WordScrambleFragment.Partie
        val valider = classe.getDeclaredMethod("validateAnswer").apply { isAccessible = true }
        repeat(3) {
            val mot = memoire.currentWord
            memoire.currentAnswer.clear()
            mot.forEach { memoire.currentAnswer.add(it) }
            valider.invoke(fragment)
            looper.idleFor(Duration.ofMillis(3_500))
        }
        val poser = classe.getDeclaredMethod("addLetterToAnswer", Int::class.javaPrimitiveType).apply { isAccessible = true }
        poser.invoke(fragment, 0)
        looper.idleFor(Duration.ofMillis(300))
        capturer(activite, "0_plateau.png")
    }
}
