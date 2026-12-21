package com.example.kreyolkeyboard

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.Sensations
import com.example.kreyolkeyboard.table.TableDeJeu
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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
 * Wuertriet, 71.5.0 : à la révélation, chaque lettre bien placée monte d'une
 * note ; le mot trouvé fait jaillir une gerbe et son étiquette « mot · sens » ;
 * l'indice donne la première lettre, une fois par partie ; un refus s'écrit
 * à l'encre de la table ; le bilan a ses cases de chiffres et le mot retombe
 * avec son sens.
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images, et
 * `-PplancheVif` ajoute les images serrées d'un GIF.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TableWuertrietTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val gif = System.getProperty("planche.vif") != null
    private val classe = SettingsActivity.WuertrietFragment::class.java
    private val looper = shadowOf(Looper.getMainLooper())

    /** Aucun bonus surprise : le tirage tombe toujours sur la dernière case. */
    private class Rien : Random() {
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = until - 1
    }

    @After
    fun fin() { Sensations.journal = null }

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

    private fun garder() = dossier != null && System.getProperty("planche.carnet") != null

    private fun capturer(v: View, nom: String) {
        if (!garder()) return
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "wuertriet/$nom").parentFile!!.mkdirs()
        File(dossier, "wuertriet/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /**
     * Avance de [duree] par pas de [pas] (en filmant si demandé) et rend vrai
     * si [guetter] a été vrai à l'un des pas : une gerbe ne vit que 760 ms,
     * on la cherche pendant qu'elle est là plutôt qu'à une heure fixe.
     */
    private fun filmer(v: View, prefixe: String, duree: Long, pas: Long = 50L, guetter: () -> Boolean = { false }): Boolean {
        val filme = garder() && gif
        var vu = false
        var t = 0L
        var i = 0
        while (t < duree) {
            if (filme) capturer(v, "gif/${prefixe}_%03d.png".format(i++))
            avancer(pas)
            t += pas
            vu = vu || guetter()
        }
        return vu
    }

    private fun capturerDialogue(dialogue: AlertDialog, nom: String) {
        if (!garder()) return
        val v = dialogue.window!!.decorView
        val d = v.resources.displayMetrics.density
        v.measure(View.MeasureSpec.makeMeasureSpec((328 * d).toInt(), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec((720 * d).toInt(), View.MeasureSpec.AT_MOST))
        v.layout(0, 0, v.measuredWidth, v.measuredHeight)
        val marge = (16 * d).toInt()
        val b = Bitmap.createBitmap(v.measuredWidth + 2 * marge, v.measuredHeight + 2 * marge, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        c.drawColor(Color.parseColor("#757575"))
        c.translate(marge.toFloat(), marge.toFloat())
        v.draw(c)
        File(dossier, "wuertriet/$nom").parentFile!!.mkdirs()
        File(dossier, "wuertriet/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun textes(v: View): List<TextView> = when (v) {
        is TextView -> listOf(v)
        is ViewGroup -> (0 until v.childCount).flatMap { textes(v.getChildAt(it)) }
        else -> emptyList()
    }

    @Test
    fun gammeIndiceGerbeEtBilan() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear()
            .putInt("wuertriet_serie", 2).putInt("wuertriet_serie_record", 4).commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        Carnet.vider(ctx)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.WuertrietFragment()
        fragment.hasard = Rien()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertriet").commitNow()
        avancer(2_000)
        val decor = activite.window.decorView
        val hote = activite.findViewById<ViewGroup>(android.R.id.content)

        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.WuertrietFragment.Partie
        val champ = classe.getDeclaredField("editGuess").apply { isAccessible = true }.get(fragment) as EditText
        val message = classe.getDeclaredField("tvMessage").apply { isAccessible = true }.get(fragment) as TextView
        val indice = classe.getDeclaredField("btnIndice").apply { isAccessible = true }.get(fragment) as Button
        val soumettre = classe.getDeclaredMethod("submitGuess").apply { isAccessible = true }

        // Deux mots du jeu qui partagent trois lettres bien placées, la
        // première comprise : l'essai monte trois notes, l'indice la donne.
        val mots = com.example.kreyolkeyboard.wuertriet.WuertrietData.loadWords(ctx)
            .filter { it.length == 5 && it.all { c -> c.isLetter() } }.take(4_000)
        fun justes(a: String, b: String) = a.indices.count { a[it] == b[it] }
        val (essai, cible) = mots.asSequence().flatMap { a ->
            mots.asSequence().filter { b -> b != a && a[0] == b[0] && justes(a, b) == 3 }.map { a to it }
        }.first()
        memoire.targetWord = cible
        capturer(decor, "1_grille.png")

        // Un mot inconnu : refusé à l'encre de la table, sans rouge.
        champ.setText("qqqqq")
        soumettre.invoke(fragment)
        assertEquals(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE), message.currentTextColor)
        champ.setText("")

        // L'indice : la première lettre, en vert, en tête de la rangée.
        Sensations.journal = mutableListOf()
        assertEquals("💡 Indice · 1", indice.text.toString())
        indice.performClick()
        assertEquals(Sensations.Geste.INDICE, Sensations.journal!!.first())
        assertEquals(cible.first().toString(), champ.text.toString().lowercase())
        assertTrue(memoire.indicePris)
        assertFalse(indice.isEnabled)
        assertTrue(message.text.contains(cible.first().uppercaseChar()))
        filmer(decor, "a", 600L)
        capturer(decor, "2_indice.png")

        // L'essai : trois lettres justes, trois notes qui montent.
        Sensations.journal = mutableListOf()
        champ.setText(essai)
        filmer(decor, "b", 300L, 150L)
        soumettre.invoke(fragment)
        filmer(decor, "c", 2_200L)
        assertEquals(3, Sensations.journal!!.count { it == Sensations.Geste.LETTRE_JUSTE })
        capturer(decor, "3_essai.png")

        // Le mot : cinq notes, une gerbe et son étiquette.
        Sensations.journal = mutableListOf()
        val enfants = hote.childCount
        champ.setText(cible)
        filmer(decor, "d", 300L, 150L)
        soumettre.invoke(fragment)
        val gerbe = filmer(decor, "e", 2_000L) { hote.childCount > enfants }
        assertEquals(5, Sensations.journal!!.count { it == Sensations.Geste.LETTRE_JUSTE })
        val gerbeEnsuite = filmer(decor, "f", 900L) { hote.childCount > enfants }
        assertTrue("la gerbe est lancée", gerbe || gerbeEnsuite)
        capturer(decor, "4_trouve.png")

        avancer(30_000)
        classe.getDeclaredMethod("montrerLeBilan", Boolean::class.javaPrimitiveType).apply { isAccessible = true }
            .invoke(fragment, true)
        val bilan = ShadowDialog.getLatestDialog() as AlertDialog
        avancer(1_400)
        capturerDialogue(bilan, "5_confettis.png")
        avancer(5_000)
        capturerDialogue(bilan, "6_bilan.png")
        val lus = textes(bilan.window!!.decorView).map { it.text.toString() }
        assertTrue("2 / 6 dans $lus", lus.contains("2 / 6"))
        assertTrue(lus.contains(ctx.getString(R.string.bilan_serie)))
        assertTrue(lus.contains(ctx.getString(R.string.bilan_indices)))
        assertTrue(lus.contains("3"))
    }
}
