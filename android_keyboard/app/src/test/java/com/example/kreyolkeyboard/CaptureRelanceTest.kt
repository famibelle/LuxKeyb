package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import com.example.kreyolkeyboard.crossword.Encouragements
import com.example.kreyolkeyboard.crossword.Fanfare
import com.example.kreyolkeyboard.recompense.BonusSurprise
import org.junit.Assert.assertEquals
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
 * Le quasi-gain et « Encore un coup » de Wuertlück, rendus par le vrai code
 * dans un téléphone de 360 × 800 dp. Le tirage est écrit d'avance : des
 * points doublés à la première question, rien ensuite. La troisième question
 * est manquée, puis rattrapée en fin de manche. Ne tourne qu'avec
 * `-Pplanche=<dossier> -PplancheCarnet`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureRelanceTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    private val classe = SettingsActivity.ClozeFragment::class.java

    private fun capturer(v: View, nom: String) {
        // Le texte vient de changer : la page se remet en place avant la photo.
        v.measure(View.MeasureSpec.makeMeasureSpec(v.width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(v.height, View.MeasureSpec.EXACTLY))
        v.layout(v.left, v.top, v.right, v.bottom)
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "relance").mkdirs()
        File(dossier, "relance/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private class Ecrit(vararg cases: Int) : Random() {
        private val suite = ArrayDeque(cases.toList())
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = suite.removeFirstOrNull() ?: (until - 1)
    }

    private fun tous(v: View): List<View> = listOf(v) +
        ((v as? ViewGroup)?.let { g -> (0 until g.childCount).flatMap { tous(g.getChildAt(it)) } } ?: emptyList())

    /** Attend que le rouleau soit posé, puis le fige à [part] de sa course (1 = arrêté). */

    @Test
    fun relance() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences(Encouragements.PREFS, Context.MODE_PRIVATE).edit().clear().commit()
        Carnet.vider(ctx)
        // Robolectric joue une animation d'un seul saut : la pastille dorée
        // entrerait et sortirait d'un coup. Sans animation, elle reste posée.
        android.provider.Settings.Global.putFloat(
            ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f
        )
        // Un carnet d'avant, où « Encore un coup » trouvera un mot à revoir.
        listOf("Hond", "Kaz", "Mëllech", "Bréif", "Stär", "Fënster").forEach { Carnet.ajouter(ctx, it, JeuCarte.WUERTPLAZ) }

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.ClozeFragment()
        fragment.hasard = Ecrit(2)
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertlueck").commitNow()
        val looper = shadowOf(Looper.getMainLooper())
        looper.idleFor(Duration.ofMillis(1_500))

        @Suppress("UNCHECKED_CAST")
        val manche = classe.getDeclaredMethod("getRound").apply { isAccessible = true }
            .invoke(fragment) as List<ClozeQuestion>
        val choisir = classe.getDeclaredMethod("onOptionChosen", Int::class.javaPrimitiveType)
            .apply { isAccessible = true }
        val suivante = classe.getDeclaredMethod("goToNextQuestion").apply { isAccessible = true }
        val champ = classe.getDeclaredField("pastilleCri").apply { isAccessible = true }
        val boutonSuivant = classe.getDeclaredField("btnNext").apply { isAccessible = true }.get(fragment) as Button
        val decor = activite.window.decorView
        // 70.0.0 : la table de jeu, avant la première réponse.
        capturer(decor, "0_plateau.png")

        manche.forEachIndexed { i, q ->
            val juste = q.options.indexOf(q.answer)
            choisir.invoke(fragment, if (i == 2) (juste + 1) % q.options.size else juste)
            if (i == 0) {
                // 60.0.0 : le bonus s'annonce par la pastille dorée, sans
                // rouleau ni relance.
                looper.idleFor(Duration.ofMillis(400))
                assertTrue("la pastille dorée du bonus", champ.get(fragment) != null)
                capturer(decor, "1_bonus_dore.png")
                Fanfare.retirer(champ.get(fragment) as? View)
                assertEquals(com.example.kreyolkeyboard.table.TableDeJeu.sansEmoji(ctx.getString(R.string.sa_question_suivante)), boutonSuivant.text.toString())
            }
            Fanfare.retirer(champ.get(fragment) as? View)
            looper.idleFor(Duration.ofMillis(3_000))
            if (i == 2) {
                Fanfare.retirer(champ.get(fragment) as? View)
                capturer(decor, "2_faux.png")
                // 70.5.0 : la tuile s'est éteinte, on réessaie avec la bonne.
                choisir.invoke(fragment, juste)
                looper.idleFor(Duration.ofMillis(300))
                capturer(decor, "3_retrouve.png")
                looper.idleFor(Duration.ofMillis(3_000))
            }
            suivante.invoke(fragment)
            looper.idleFor(Duration.ofMillis(1_000))
        }
        // La dernière « suivante » ouvre l'offre.
        capturer(decor, "4_encore_un_coup.png")
        val options = classe.getDeclaredField("optionButtons").apply { isAccessible = true }
            .get(fragment) as List<*>
        choisir.invoke(fragment, 0)
        capturer(decor, "5_revision.png")
        val sens = (0 until 4).map { (options[it] as Button).text.toString() }
        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }.invoke(fragment)
        val juste = memoire.javaClass.getMethod("getSensJuste").invoke(memoire) as String
        choisir.invoke(fragment, sens.indexOf(juste))
        capturer(decor, "6_revision_juste.png")
        suivante.invoke(fragment)
        capturer(decor, "7_rattrapage.png")
        val q = manche[2]
        val rattrapage = (0 until q.options.size).map { (options[it] as Button).text.toString() }
        choisir.invoke(fragment, rattrapage.indexOf(q.answer))
        capturer(decor, "8_rattrape.png")
        assertTrue(Carnet.contient(ctx, q.answer))
    }
}
