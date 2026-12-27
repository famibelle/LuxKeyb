package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.cloze.ClozeQuestion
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
import java.io.File
import java.time.Duration
import kotlin.random.Random

/**
 * Le joker de Wuertlück : gagné par trois bonnes réponses d'affilée, posé
 * sur la question suivante, il éteint deux mauvaises réponses. Ne tourne
 * qu'avec `-Pplanche=<dossier> -PplancheCarnet`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureJokerTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    private val classe = SettingsActivity.ClozeFragment::class.java

    /** Aucun bonus ; le joker retire les dernières mauvaises réponses. */
    private class Rien : Random() {
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = until - 1
    }

    private fun capturer(activite: SettingsActivity, nom: String) {
        val decor = activite.window.decorView
        decor.measure(View.MeasureSpec.makeMeasureSpec(decor.width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(decor.height, View.MeasureSpec.EXACTLY))
        decor.layout(decor.left, decor.top, decor.right, decor.bottom)
        val b = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        decor.draw(Canvas(b))
        File(dossier, "joker").mkdirs()
        File(dossier, "joker/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun joker() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        Carnet.vider(ctx)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.ClozeFragment()
        fragment.hasard = Rien()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertlueck").commitNow()
        val looper = shadowOf(Looper.getMainLooper())
        looper.idleFor(Duration.ofMillis(1_500))

        @Suppress("UNCHECKED_CAST")
        val manche = classe.getDeclaredMethod("getRound").apply { isAccessible = true }
            .invoke(fragment) as List<ClozeQuestion>
        val choisir = classe.getDeclaredMethod("onOptionChosen", Int::class.javaPrimitiveType).apply { isAccessible = true }
        val suivante = classe.getDeclaredMethod("goToNextQuestion").apply { isAccessible = true }
        val utiliser = classe.getDeclaredMethod("utiliserJoker").apply { isAccessible = true }
        val champ = classe.getDeclaredField("pastilleCri").apply { isAccessible = true }
        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.ClozeFragment.Partie

        capturer(activite, "0_joker_a_gagner.png")
        var i = 0
        while (!memoire.joker) {
            val q = manche[i]
            choisir.invoke(fragment, q.options.indexOf(q.answer))
            Fanfare.retirer(champ.get(fragment) as? View)
            looper.idleFor(Duration.ofMillis(2_000))
            if (memoire.joker) break
            suivante.invoke(fragment); i++
            looper.idleFor(Duration.ofMillis(1_000))
        }
        val sv = activite.window.decorView.findViewById<View>(android.R.id.content)
        capturer(activite, "1_joker_gagne.png")
        suivante.invoke(fragment); i++
        looper.idleFor(Duration.ofMillis(500))
        capturer(activite, "2_joker_en_main.png")
        utiliser.invoke(fragment)
        looper.idleFor(Duration.ofMillis(500))
        capturer(activite, "3_joker_joue.png")
        val q = manche[i]
        choisir.invoke(fragment, q.options.indexOf(q.answer))
        Fanfare.retirer(champ.get(fragment) as? View)
        looper.idleFor(Duration.ofMillis(2_000))
        capturer(activite, "4_joker_utilise.png")
        check(sv != null)
    }
}
