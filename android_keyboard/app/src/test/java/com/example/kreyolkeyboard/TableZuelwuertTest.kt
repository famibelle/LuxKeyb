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
import android.widget.TextView
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.Sensations
import com.example.kreyolkeyboard.table.Perles
import com.example.kreyolkeyboard.zuelen.ZuelenQuestion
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
 * Zuelwuert sur la table de Wuertlück (71.1.0) : les orthographes sont des
 * tuiles de bois qu'on pose dans la fente sous le compteur ; une tuile qui
 * n'entre pas s'éteint sans bruit et l'on réessaie ; la bonne fait jaillir
 * une gerbe et s'envoler ses points ; la question suivante vient seule ; la
 * fin de manche a ses cases de chiffres et « Relire les nombres ».
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images, et
 * `-PplancheVif` ajoute les images serrées d'un GIF.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TableZuelwuertTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val gif = System.getProperty("planche.vif") != null
    private val classe = SettingsActivity.ZuelenFragment::class.java
    private val looper = shadowOf(Looper.getMainLooper())

    /** Aucun bonus surprise : le tirage tombe toujours sur la dernière case. */
    private class Rien : Random() {
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = until - 1
    }

    @After
    fun fin() { Sensations.journal = null }

    /** Avance l'horloge tâche par tâche, pour photographier une animation en cours. */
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
        File(dossier, "zuelwuert/$nom").parentFile!!.mkdirs()
        File(dossier, "zuelwuert/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Une suite d'images toutes les [pas] ms pendant [duree] ms, pour le GIF. */
    private fun filmer(v: View, prefixe: String, duree: Long, pas: Long = 50L) {
        if (!garder() || !gif) { avancer(duree); return }
        var t = 0L
        var i = 0
        while (t < duree) {
            capturer(v, "gif/${prefixe}_%03d.png".format(i++))
            avancer(pas)
            t += pas
        }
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
        File(dossier, "zuelwuert/$nom").parentFile!!.mkdirs()
        File(dossier, "zuelwuert/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun textes(v: View): List<TextView> = when (v) {
        is TextView -> listOf(v)
        is ViewGroup -> (0 until v.childCount).flatMap { textes(v.getChildAt(it)) }
        else -> emptyList()
    }

    @Test
    fun tuilesFenteAvanceEtBilan() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear().commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        Carnet.vider(ctx)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.ZuelenFragment()
        fragment.hasard = Rien()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "zuelwuert").commitNow()
        avancer(2_500)
        val decor = activite.window.decorView
        val hote = activite.findViewById<ViewGroup>(android.R.id.content)

        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.ZuelenFragment.Partie
        @Suppress("UNCHECKED_CAST")
        val tuiles = classe.getDeclaredField("optionButtons").apply { isAccessible = true }
            .get(fragment) as List<Button>
        val retour = classe.getDeclaredField("tvFeedback").apply { isAccessible = true }.get(fragment) as TextView
        val suivant = classe.getDeclaredField("btnNext").apply { isAccessible = true }.get(fragment) as Button
        val poser = classe.getDeclaredMethod("poserTuile", Int::class.javaPrimitiveType).apply { isAccessible = true }
        val manche: List<ZuelenQuestion> = memoire.round
        fun juste(q: ZuelenQuestion) = q.options.indexOfFirst { it.juste }
        fun fausse(q: ZuelenQuestion) = q.options.indexOfFirst { !it.juste }

        assertEquals("plus de bouton « Suivant » pendant la manche", View.GONE, suivant.visibility)
        assertTrue("les orthographes sont des tuiles de bois", tuiles.all { it.visibility == View.VISIBLE && it.isEnabled })
        capturer(decor, "1_question.png")

        // Question 1, du premier coup : la tuile vole jusqu'à la fente, une
        // gerbe jaillit et les points s'envolent vers la jauge.
        val enfantsAvant = hote.childCount
        Sensations.journal = mutableListOf()
        poser.invoke(fragment, juste(manche[0]))
        filmer(decor, "a", 300L)
        capturer(decor, "2_tuile_posee.png")
        assertEquals(1, memoire.score)
        assertEquals(Perles.Etat.JUSTE, memoire.perles[0])
        assertEquals(listOf(Sensations.Geste.MOT_TROUVE), Sensations.journal)
        assertTrue("la gerbe et les points sont posés sur la fenêtre", hote.childCount > enfantsAvant)
        assertTrue("des points s'envolent", textes(hote).any { it.text.startsWith("+") })
        filmer(decor, "b", 1_400L)
        capturer(decor, "3_mot_tombe.png")
        assertEquals("pas encore la suite : le temps de lire", 0, memoire.questionIndex)

        // La question suivante vient seule.
        avancer(4_000)
        assertEquals(1, memoire.questionIndex)
        assertFalse(memoire.answered)
        filmer(decor, "c", 500L)

        // Question 2 : une orthographe qui n'entre pas s'éteint, sans son ;
        // la question reste ouverte et l'on réessaie.
        Sensations.journal = mutableListOf()
        poser.invoke(fragment, fausse(manche[1]))
        filmer(decor, "d", 900L)
        avancer(5_000)
        assertFalse("on peut réessayer", memoire.answered)
        assertFalse("tuile éteinte : idx=${memoire.questionIndex} essais=${memoire.essais} retirees=${memoire.retirees} fausse=${fausse(manche[1])} q=${manche[1].options.map { it.texte }} enVol=${classe.getDeclaredField("enVol").apply { isAccessible = true }.get(fragment)} tx=${tuiles[fausse(manche[1])].translationX}", tuiles[fausse(manche[1])].isEnabled)
        assertEquals(listOf(Sensations.Geste.ESSAI_RATE), Sensations.journal)
        assertEquals(0f, Sensations.Geste.ESSAI_RATE.vibration, 0f)
        capturer(decor, "4_tuile_eteinte.png")
        Sensations.journal = mutableListOf()
        poser.invoke(fragment, juste(manche[1]))
        avancer(400)
        assertTrue(memoire.answered)
        assertEquals("retrouvée après un essai : ni point ni combo", 1, memoire.score)
        assertEquals(Perles.Etat.APRES_ESSAI, memoire.perles[1])
        assertEquals(listOf(Sensations.Geste.LETTRE), Sensations.journal)
        // Le retour dit ce qui clochait, à l'encre de la table : ni croix, ni rouge.
        val raisonEssai = manche[1].options[fausse(manche[1])].raison.texte(ctx)
        assertTrue("le retour explique l'essai : ${retour.text}", retour.text.startsWith(raisonEssai))
        assertFalse(retour.text.contains("❌"))
        assertEquals(Color.parseColor("#5F5F5F"), retour.currentTextColor)
        filmer(decor, "e", 1_200L)
        capturer(decor, "5_apres_essai.png")

        // Le reste de la manche, du premier coup.
        avancer(6_000)
        for (i in 2 until manche.size) {
            assertEquals(i, memoire.questionIndex)
            poser.invoke(fragment, juste(manche[i]))
            avancer(if (i < manche.size - 1) 7_000 else 400)
        }
        assertEquals(manche.size - 1, memoire.score)
        assertEquals(manche.size - 2, memoire.serieMax)
        assertEquals(1, memoire.ratees)

        classe.getDeclaredMethod("compterLaFin").apply { isAccessible = true }.invoke(fragment)
        classe.getDeclaredMethod("montrerLeBilan").apply { isAccessible = true }.invoke(fragment)
        val bilan = ShadowDialog.getLatestDialog() as AlertDialog
        avancer(1_400)
        capturerDialogue(bilan, "6_confettis.png")
        avancer(5_000)
        capturerDialogue(bilan, "7_bilan.png")
        val lus = textes(bilan.window!!.decorView).map { it.text.toString() }
        val attendue = java.text.NumberFormat.getPercentInstance(java.util.Locale.FRENCH)
            .format(manche.size.toDouble() / (manche.size + 1))
        assertTrue("la précision des tuiles : $attendue dans $lus", lus.contains(attendue))
        assertTrue(lus.contains(ctx.getString(R.string.bilan_meilleure_serie)))
        val relire = textes(bilan.window!!.decorView).first { it.text == ctx.getString(R.string.bilan_relire_nombres) }
        relire.performClick()
        avancer(500)
        val nombres = ShadowDialog.getLatestDialog() as AlertDialog
        assertTrue(nombres !== bilan)
        val lignes = textes(nombres.window!!.decorView).map { it.text.toString() }
        assertTrue("chaque nombre de la manche est relu : $lignes",
            manche.all { q -> lignes.any { it.contains(q.reponse) } })
        capturerDialogue(nombres, "8_relire.png")
    }
}
