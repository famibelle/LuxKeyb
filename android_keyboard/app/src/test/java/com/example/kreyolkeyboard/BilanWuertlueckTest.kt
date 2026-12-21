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
import android.widget.TextView
import com.example.kreyolkeyboard.carnet.BilanPartie
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import com.example.kreyolkeyboard.crossword.Fanfare
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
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
 * La fin de manche de Wuertlück (70.7.0) : le bilan montre la précision
 * (les tuiles posées qui sont entrées), les points du combo et la plus
 * longue série, la pastille du nouveau record et une pluie de confettis ;
 * « Relire les phrases » rouvre les dix phrases complétées.
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BilanWuertlueckTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val classe = SettingsActivity.ClozeFragment::class.java
    private val looper = shadowOf(Looper.getMainLooper())

    private class Rien : Random() {
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = until - 1
    }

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

    private fun capturer(dialogue: AlertDialog, nom: String) {
        if (dossier == null || System.getProperty("planche.carnet") == null) return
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
        File(dossier, "bilan").mkdirs()
        File(dossier, "bilan/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun textes(v: View): List<TextView> = when (v) {
        is TextView -> listOf(v)
        is ViewGroup -> (0 until v.childCount).flatMap { textes(v.getChildAt(it)) }
        else -> emptyList()
    }

    @Test
    fun bilanDeLaManche() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear().commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        Carnet.vider(ctx)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.ClozeFragment()
        fragment.hasard = Rien()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertlueck").commitNow()
        looper.idleFor(Duration.ofMillis(1_500))

        @Suppress("UNCHECKED_CAST")
        val manche = classe.getDeclaredMethod("getRound").apply { isAccessible = true }
            .invoke(fragment) as List<ClozeQuestion>
        val choisir = classe.getDeclaredMethod("onOptionChosen", Int::class.javaPrimitiveType).apply { isAccessible = true }
        val suivante = classe.getDeclaredMethod("goToNextQuestion").apply { isAccessible = true }
        val champ = classe.getDeclaredField("pastilleCri").apply { isAccessible = true }
        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.ClozeFragment.Partie

        // Une tuile ratée à la deuxième phrase, tout le reste du premier coup.
        manche.forEachIndexed { i, q ->
            val juste = q.options.indexOf(q.answer)
            if (i == 1) choisir.invoke(fragment, q.options.indices.first { it != juste })
            choisir.invoke(fragment, juste)
            Fanfare.retirer(champ.get(fragment) as? View)
            looper.idleFor(Duration.ofMillis(300))
            if (i < manche.size - 1) {
                suivante.invoke(fragment)
                looper.idleFor(Duration.ofMillis(900))
            }
        }
        assertEquals(1, memoire.ratees)
        assertEquals(manche.size - 2, memoire.serieMax)

        classe.getDeclaredMethod("compterLaFin").apply { isAccessible = true }.invoke(fragment)
        assertTrue("au moins une étoile : la pluie de confettis tombe", memoire.etoiles >= 1)
        classe.getDeclaredMethod("montrerLeBilan").apply { isAccessible = true }.invoke(fragment)
        val bilan = ShadowDialog.getLatestDialog() as AlertDialog

        val score = manche.size - 1
        val pluie = BilanPartie.instantsDesEtoiles(score, memoire.etoiles, true).last() + 120L
        avancer(pluie + 380L)
        val hote = bilan.window!!.decorView.findViewById<ViewGroup>(android.R.id.content)
        val pose = hote.childCount
        capturer(bilan, "1_confettis.png")
        avancer(4_000)
        assertTrue("les confettis sont partis", hote.childCount < pose)
        capturer(bilan, "2_bilan.png")

        val lus = textes(bilan.window!!.decorView).map { it.text.toString() }
        assertTrue("la précision : 10 tuiles entrées sur 11 posées", lus.any { it.startsWith("91") && it.contains("%") })
        assertTrue(lus.contains(ctx.getString(R.string.bilan_precision)))
        assertTrue(lus.contains(ctx.getString(R.string.bilan_meilleure_serie)))
        assertTrue(lus.contains(ctx.getString(R.string.bilan_nouveau_record)))

        val relire = textes(bilan.window!!.decorView).firstOrNull { it.text == ctx.getString(R.string.bilan_relire) }
        assertNotNull(relire)
        relire!!.performClick()
        looper.idleFor(Duration.ofMillis(500))
        val phrases = ShadowDialog.getLatestDialog() as AlertDialog
        assertNotSame(bilan, phrases)
        assertTrue("le bilan reste dessous", bilan.isShowing)
        val lignes = textes(phrases.window!!.decorView).map { it.text.toString() }
        manche.forEach { q -> assertTrue("« ${q.completed} » se relit", lignes.any { it.contains(q.completed) }) }
        capturer(phrases, "3_phrases.png")
    }
}
