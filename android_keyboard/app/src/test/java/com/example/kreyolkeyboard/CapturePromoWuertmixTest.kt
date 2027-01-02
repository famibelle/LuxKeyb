package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.os.SystemClock
import android.widget.GridView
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
import kotlin.random.Random

/**
 * La scène de Wuertmix de la vidéo de promotion, rendue par le vrai code :
 * « Famill » se pose lettre à lettre, puis la gerbe, une image toutes les
 * 50 ms. Voir `LuxKeybPlayStore/graphics/video/README.md`.
 *
 * ./gradlew :app:testDebugUnitTest --tests '*CapturePromo*' -Pplanche=<dossier> -PplancheCarnet
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CapturePromoWuertmixTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val classe = SettingsActivity.WordScrambleFragment::class.java
    private val looper = shadowOf(Looper.getMainLooper())

    /** Aucun bonus surprise : le tirage tombe toujours sur la dernière case. */
    private class Rien : Random() {
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = until - 1
    }

    /** Avance tâche par tâche : les animations se rejouent à l'infini sinon. */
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

    @Test
    fun famill() {
        assumeTrue(dossier != null && System.getProperty("planche.carnet") != null)
        System.getProperty("planche.langue")?.let { RuntimeEnvironment.setQualifiers("+$it") }
        dossier!!.mkdirs()
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true)
            .putBoolean(VisiteGuidee.VISITE_APPLICATION, true).commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.WordScrambleFragment()
        fragment.hasard = Rien()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertmix").commitNow()
        avancer(2_000)
        val decor = activite.window.decorView
        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.WordScrambleFragment.Partie
        val melange = classe.getDeclaredField("gridScrambled").apply { isAccessible = true }.get(fragment) as GridView

        fun capturer(nom: String) {
            val b = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
            decor.draw(Canvas(b))
            File(dossier, "$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }

        memoire.gameWords = listOf("Famill") + memoire.gameWords.drop(1)
        memoire.currentWordIndex = 0
        classe.getDeclaredMethod("loadNextWord").apply { isAccessible = true }.invoke(fragment)
        avancer(800)
        capturer("mix_0")
        val pris = mutableSetOf<Int>()
        val libres = memoire.currentAnswer.indices.filter { memoire.currentAnswer[it] == null }
        libres.forEachIndexed { k, i ->
            val p = memoire.scrambledLetters.indices.first {
                it !in pris && memoire.scrambledLetters[it] == memoire.currentWord[i]
            }.also { pris += it }
            melange.performItemClick(melange.getChildAt(p), p, p.toLong())
            avancer(if (k == libres.lastIndex) 20 else 170)
            if (k < libres.lastIndex) capturer("mix_${k + 1}")
        }
        assertTrue("« Famill » est trouvé", memoire.trouve)
        repeat(28) {
            capturer("mix_fin_%02d".format(it))
            avancer(50)
        }
    }
}
