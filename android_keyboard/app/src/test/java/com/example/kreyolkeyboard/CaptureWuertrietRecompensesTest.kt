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
 * Wuertriet : étoiles selon les essais, série d'une partie à l'autre et
 * brillant tiré pour un mot trouvé. Ne tourne qu'avec
 * `-Pplanche=<dossier> -PplancheCarnet`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureWuertrietRecompensesTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    private val classe = SettingsActivity.WuertrietFragment::class.java

    /** Un tirage écrit d'avance ; ensuite, plus rien. */
    private class Ecrit(vararg cases: Int) : Random() {
        private val suite = ArrayDeque(cases.toList())
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = suite.removeFirstOrNull() ?: (until - 1)
    }

    private fun ecrire(b: Bitmap, nom: String) {
        File(dossier, "wuertriet").mkdirs()
        File(dossier, "wuertriet/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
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
            .putInt("wuertriet_serie", 3).putInt("wuertriet_serie_record", 3).commit()
        Carnet.vider(ctx)
        android.provider.Settings.Global.putFloat(ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.WuertrietFragment()
        fragment.hasard = Ecrit(0)
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertriet").commitNow()
        val looper = shadowOf(Looper.getMainLooper())
        looper.idleFor(Duration.ofMillis(1_500))
        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.WuertrietFragment.Partie
        val champ = classe.getDeclaredField("editGuess").apply { isAccessible = true }.get(fragment) as android.widget.EditText
        val soumettre = classe.getDeclaredMethod("submitGuess").apply { isAccessible = true }
        memoire.targetWord = "affer"
        capturer(activite, "1_serie.png")
        for (essai in listOf("haus", "kaffi", "affer")) {
            champ.setText(essai)
            soumettre.invoke(fragment)
            looper.idleFor(Duration.ofMillis(500))
        }
        classe.getDeclaredMethod("montrerLeBilan", Boolean::class.javaPrimitiveType).apply { isAccessible = true }.invoke(fragment, true)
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
        ecrire(b, "2_bilan.png")
        dialogue.dismiss()
        looper.idleFor(Duration.ofMillis(500))
        capturer(activite, "3_apres.png")
    }

    /** Le plateau en pleine partie (68.0.0) : deux essais joués, un troisième en cours d'écriture. */
    @Test
    fun plateau() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear()
            .putInt("wuertriet_serie", 3).putInt("wuertriet_serie_record", 3).commit()
        android.provider.Settings.Global.putFloat(ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.WuertrietFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertriet").commitNow()
        val looper = shadowOf(Looper.getMainLooper())
        looper.idleFor(Duration.ofMillis(1_500))
        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.WuertrietFragment.Partie
        val champ = classe.getDeclaredField("editGuess").apply { isAccessible = true }.get(fragment) as android.widget.EditText
        val soumettre = classe.getDeclaredMethod("submitGuess").apply { isAccessible = true }
        memoire.targetWord = "affer"
        for (essai in listOf("kaffi", "fuere")) {
            champ.setText(essai)
            soumettre.invoke(fragment)
            looper.idleFor(Duration.ofMillis(3_000))
        }
        champ.setText("af")
        looper.idleFor(Duration.ofMillis(300))
        capturer(activite, "0_plateau.png")
    }
}
