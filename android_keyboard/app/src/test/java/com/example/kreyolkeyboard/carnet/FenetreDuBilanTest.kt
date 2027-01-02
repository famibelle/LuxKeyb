package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VisiteGuidee
import com.example.kreyolkeyboard.recompense.JaugeRare
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowChoreographer
import java.time.Duration
import java.util.concurrent.TimeUnit

/**
 * La fenêtre du bilan garde sa taille pendant la pluie de confettis et les
 * gouttes de la jauge : elle s'élargissait, puis se resserrait d'un coup.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
class FenetreDuBilanTest {

    /** La taille que la fenêtre demande quand on lui laisse tout l'écran. */
    private fun taille(v: View): Pair<Int, Int> {
        val ecran = v.resources.displayMetrics
        v.measure(
            View.MeasureSpec.makeMeasureSpec(ecran.widthPixels, View.MeasureSpec.AT_MOST),
            View.MeasureSpec.makeMeasureSpec(ecran.heightPixels, View.MeasureSpec.AT_MOST)
        )
        return v.measuredWidth to v.measuredHeight
    }

    @Test
    fun laFenetreNeBougePas() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ShadowChoreographer.setPaused(true)
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16))
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val gain = JaugeRare.Gain(JaugeRare.etat(ctx), listOf(0, 1, 2), retenus = false)
        JaugeRare.prefs(ctx).edit().putInt("points", 3).commit()
        val bilan = BilanPartie.montrer(
            activite, "Bravo", "Partie finie.", score = 5, sur = 5,
            mots = listOf(BilanPartie.Mot("Haus", "maison")), etoiles = 3, confettis = true, gain = gain
        ) {}
        val fenetre = bilan.window!!.decorView
        val contenu = fenetre.findViewById<ViewGroup>(android.R.id.content)
        fun paillettes() = (0 until contenu.childCount).map { contenu.getChildAt(it) }
            .filter { it.javaClass.simpleName == "Paillettes" }

        val avant = taille(fenetre)
        assertTrue("il reste de la place autour : $avant", avant.first < fenetre.resources.displayMetrics.widthPixels)
        var pluie = 0
        repeat(900) {
            Shadows.shadowOf(Looper.getMainLooper()).idleFor(16, TimeUnit.MILLISECONDS)
            val confettis = paillettes()
            assertEquals("la fenêtre à ${it * 16} ms, confettis : ${confettis.size}", avant, taille(fenetre))
            if (confettis.isNotEmpty()) pluie++
            confettis.forEach { p ->
                assertEquals("les confettis couvrent le bilan", contenu.measuredWidth to contenu.measuredHeight, p.measuredWidth to p.measuredHeight)
            }
        }
        assertTrue("les confettis sont tombés", pluie > 50)
        assertTrue("et sont repartis", paillettes().isEmpty())
    }
}
