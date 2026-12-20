package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.CarteCarnet
import com.example.kreyolkeyboard.carnet.CarteMot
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
import kotlin.random.Random

/**
 * Le bonus surprise de Wuertlück, rendu par le vrai code dans un téléphone de
 * 360 × 800 dp, avec un tirage écrit d'avance : un brillant à la première
 * question, une carte en plus à la troisième, des points doublés à la
 * quatrième. Puis la carte brillante, ouverte et en vignette, à côté de la
 * même carte sans brillant. Ne tourne qu'avec `-Pplanche=<dossier> -PplancheCarnet`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureBonusTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    private val classe = SettingsActivity.ClozeFragment::class.java

    private fun ecrire(b: Bitmap, nom: String) {
        File(dossier, "bonus").mkdirs()
        File(dossier, "bonus/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun capturer(v: View, nom: String) {
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        ecrire(b, nom)
    }

    /** Un tirage écrit d'avance : les cases données, puis rien. */
    private class Ecrit(vararg cases: Int) : Random() {
        private val suite = ArrayDeque(cases.toList())
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = suite.removeFirstOrNull() ?: (until - 1)
    }

    private fun figerPastille(fragment: SettingsActivity.ClozeFragment) {
        val champ = classe.getDeclaredField("pastilleCri").apply { isAccessible = true }
        val looper = shadowOf(Looper.getMainLooper())
        repeat(200) {
            val p = champ.get(fragment) as? View ?: return
            if (p.width > 0 && p.x != 0f) {
                p.animate().cancel(); p.alpha = 1f; p.scaleX = 1f; p.scaleY = 1f
                return
            }
            if (looper.isIdle) return
            looper.runOneTask()
        }
    }

    @Test
    fun bonus() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences(Encouragements.PREFS, Context.MODE_PRIVATE).edit().clear().commit()
        Carnet.vider(ctx)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.ClozeFragment()
        // Brillant (case 0), rien, carte en plus (case 1), points doublés (case 2).
        fragment.hasard = Ecrit(0, 19, 1, 2)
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
        val champ = classe.getDeclaredField("pastilleCri").apply { isAccessible = true }

        for (i in 0 until 4) {
            val q = manche[i]
            choisir.invoke(fragment, q.options.indexOf(q.answer))
            figerPastille(fragment)
            if (i != 1) capturer(decor, "${i + 1}_question.png")
            com.example.kreyolkeyboard.crossword.Fanfare.retirer(champ.get(fragment) as? View)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1_500))
            suivante.invoke(fragment)
        }

        // La carte brillante, à côté de la même sans brillant.
        val brillante = Carnet.cartes(ctx).first { it.forme == manche[0].answer }
        val terne = brillante.copy(brillant = false)
        val l = 600
        val h = 880
        val b = Bitmap.createBitmap(l * 2 + 60, h + 40, Bitmap.Config.ARGB_8888)
        val toile = Canvas(b)
        toile.drawColor(0xFFF5F5F5.toInt())
        listOf(terne, brillante).forEachIndexed { i, m: CarteMot ->
            val v = CarteCarnet.complete(ctx, CarteCarnet.contenu(ctx, m))
            v.measure(View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
            v.layout(0, 0, l, h)
            toile.save(); toile.translate(20f + i * (l + 20f), 20f); v.draw(toile); toile.restore()
        }
        ecrire(b, "carte_ouverte.png")

        val cote = 300
        val bv = Bitmap.createBitmap(cote * 2 + 60, cote + 40, Bitmap.Config.ARGB_8888)
        val tv = Canvas(bv)
        tv.drawColor(0xFFF5F5F5.toInt())
        listOf(terne, brillante).forEachIndexed { i, m ->
            val v = CarteCarnet.vignette(ctx, CarteCarnet.contenu(ctx, m), cote)
            v.measure(View.MeasureSpec.makeMeasureSpec(cote, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(cote, View.MeasureSpec.EXACTLY))
            v.layout(0, 0, cote, cote)
            tv.save(); tv.translate(20f + i * (cote + 20f), 20f); v.draw(tv); tv.restore()
        }
        ecrire(bv, "vignette.png")
        assertTrue(File(dossier, "bonus").listFiles()!!.size >= 5)
    }
}
