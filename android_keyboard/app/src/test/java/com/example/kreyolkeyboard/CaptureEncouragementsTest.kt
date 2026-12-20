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

/**
 * Les encouragements et la récapitulation de Kräizwuert, rendus par le vrai
 * code dans un téléphone de 360 × 800 dp, à des instants choisis des
 * animations. Le test joue une grille entière sans faute, mot par mot, comme
 * le ferait le pavé. Ne tourne qu'avec `-Pplanche=<dossier> -PplancheCarnet`,
 * comme les autres captures.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureEncouragementsTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    private fun avancer(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun capturer(v: View, nom: String) {
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "kraizwuert").mkdirs()
        File(dossier, "kraizwuert/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /**
     * Le cri en cours, figé à son état de tenue (pleinement entré, immobile).
     * Robolectric déroule une animation d'un seul bond quand on avance
     * l'horloge : on ne peut pas la saisir au vol, on la fige donc à l'instant
     * que le joueur voit le plus longtemps.
     */
    private fun figerCri(fragment: SettingsActivity.CrosswordFragment): View? {
        val champ = SettingsActivity.CrosswordFragment::class.java
            .getDeclaredField("pastilleCri").apply { isAccessible = true }
        val looper = shadowOf(Looper.getMainLooper())
        repeat(200) {
            val cri = champ.get(fragment) as? View
            if (cri != null && cri.width > 0 && cri.x != 0f) {
                cri.animate().cancel()
                cri.alpha = 1f
                cri.scaleX = 1f
                cri.scaleY = 1f
                return cri
            }
            if (cri == null || looper.isIdle) return null
            looper.runOneTask()
        }
        return null
    }

    @Test
    fun encouragements() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        Carnet.vider(ctx)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.CrosswordFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "kraizwuert").commitNow()
        avancer(1_500)

        val session = SettingsActivity.CrosswordFragment::class.java
            .getDeclaredMethod("getSession").apply { isAccessible = true }
            .invoke(fragment) as CrosswordSession
        val apresSaisie = SettingsActivity.CrosswordFragment::class.java
            .getDeclaredMethod("apresSaisie").apply { isAccessible = true }
        val decor = activite.window.decorView
        val grille = session.grid
        val ordre = grille.words.indices.sortedBy { grille.numeros[it] }

        capturer(decor, "0_depart.png")
        ordre.forEachIndexed { rang, index ->
            if (session.motJuste(index)) return@forEachIndexed
            session.selectionnerMot(index)
            val mot = grille.words[index]
            repeat(mot.length) {
                if (!session.motRempli(index)) session.ecrire(mot.answer[session.caseSelectionnee])
            }
            apresSaisie.invoke(fragment)
            if (!session.termine()) {
                figerCri(fragment)?.let { cri ->
                    capturer(decor, "1_mot_${rang + 1}.png")
                    com.example.kreyolkeyboard.crossword.Fanfare.retirer(cri)
                }
                avancer(1_500)
            }
        }
        figerCri(fragment)?.let { cri ->
            capturer(decor, "2_grille_finie.png")
            com.example.kreyolkeyboard.crossword.Fanfare.retirer(cri)
        }
        // La récapitulation : on suit la carte de définition, qui change à
        // chaque mot, et on photographie le troisième puis le dernier.
        val definition = SettingsActivity.CrosswordFragment::class.java
            .getDeclaredField("tvDefinition").apply { isAccessible = true }
            .get(fragment) as android.widget.TextView
        val vus = mutableListOf<String>()
        val looper = shadowOf(Looper.getMainLooper())
        repeat(50_000) {
            if (looper.isIdle) looper.idleFor(Duration.ofMillis(50)) else looper.runOneTask()
            val texte = definition.text.toString()
            if ("  ·  " in texte && vus.lastOrNull() != texte) {
                vus += texte
                if (vus.size == 3) capturer(decor, "3_recapitulation_3.png")
                if (vus.size == grille.words.size) {
                    capturer(decor, "4_recapitulation_fin.png")
                    return@repeat
                }
            }
        }
        assertTrue(File(dossier, "kraizwuert").listFiles()!!.isNotEmpty())
    }
}
