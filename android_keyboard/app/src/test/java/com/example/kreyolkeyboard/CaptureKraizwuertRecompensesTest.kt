package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.crossword.CrosswordSession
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
 * Les récompenses de Kräizwuert : un mot rempli de travers puis corrigé,
 * un brillant tiré sur le deuxième mot trouvé, la grille finie avec deux
 * étoiles et le record sur le bouton de la difficulté. Ne tourne qu'avec
 * `-Pplanche=<dossier> -PplancheCarnet`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureKraizwuertRecompensesTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    /** Un tirage écrit d'avance : chaque appel prend la case suivante, puis aucune case gagnante. */
    private class Ecrit(vararg cases: Int) : Random() {
        private val suite = ArrayDeque(cases.toList())
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = suite.removeFirstOrNull() ?: (until - 1)
    }

    private fun capturer(v: View, nom: String) {
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "kraizwuert").mkdirs()
        File(dossier, "kraizwuert/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun recompenses() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        Carnet.vider(ctx)
        android.provider.Settings.Global.putFloat(ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.CrosswordFragment()
        fragment.hasard = kotlin.random.Random.Default
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "kraizwuert").commitNow()
        val looper = shadowOf(Looper.getMainLooper())
        looper.idleFor(Duration.ofMillis(1_500))
        // Le premier mot trouvé ne gagne rien, le deuxième gagne le brillant.
        fragment.hasard = Ecrit(19, 0)

        val classe = SettingsActivity.CrosswordFragment::class.java
        val session = classe.getDeclaredMethod("getSession").apply { isAccessible = true }
            .invoke(fragment) as CrosswordSession
        val apresSaisie = classe.getDeclaredMethod("apresSaisie").apply { isAccessible = true }
        val champCri = classe.getDeclaredField("pastilleCri").apply { isAccessible = true }
        val decor = activite.window.decorView
        val grille = session.grid
        val ordre = grille.words.indices.sortedBy { grille.numeros[it] }

        ordre.forEachIndexed { rang, index ->
            if (session.motJuste(index)) return@forEachIndexed
            val mot = grille.words[index]
            if (rang == 0) {
                // Rempli de travers d'abord : la grille ne sera plus « sans faute ».
                session.selectionnerMot(index)
                repeat(mot.length) {
                    if (!session.motRempli(index)) session.ecrire(if (mot.answer[session.caseSelectionnee] == 'Z') 'Q' else 'Z')
                }
                apresSaisie.invoke(fragment)
                looper.idleFor(Duration.ofMillis(300))
                repeat(mot.length + 2) { session.effacer() }
            }
            session.selectionnerMot(index)
            repeat(mot.length) {
                if (!session.motRempli(index)) session.ecrire(mot.answer[session.caseSelectionnee])
            }
            apresSaisie.invoke(fragment)
            looper.idleFor(Duration.ofMillis(200))
            if (rang == 1 && champCri.get(fragment) != null) capturer(decor, "recompenses_1_brillant.png")
            looper.idleFor(Duration.ofMillis(2_500))
        }
        looper.idleFor(Duration.ofMillis(200))
        capturer(decor, "recompenses_2_fin.png")
        assertTrue(File(dossier, "kraizwuert/recompenses_2_fin.png").exists())
    }
}
