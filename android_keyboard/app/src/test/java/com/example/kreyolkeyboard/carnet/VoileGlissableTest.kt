package com.example.kreyolkeyboard.carnet

import android.app.Activity
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.ScrollView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Le glissé vertical sur une carte ouverte : il chasse la carte, sauf quand
 * il tombe sur un texte qui peut encore défiler, comme la fiche du mot au dos.
 *
 * Le voile ne regardait que son enfant direct, le porte-carte, qui ne défile
 * jamais : le glissé qui voulait lire la fiche fermait la carte.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xhdpi")
class VoileGlissableTest {

    private val envols = mutableListOf<Pair<Int, Int>>()

    /** Un voile, son porte-carte, et au dos une fiche de [hauteurTexte] px dans un défilement. */
    private fun monter(hauteurTexte: Int): Pair<VoileGlissable, ScrollView> {
        val activite = Robolectric.buildActivity(Activity::class.java).setup().get()
        val voile = VoileGlissable(activite) { x, y -> envols += x to y }
        val porte = FrameLayout(activite)
        val dos = FrameLayout(activite)
        val defile = ScrollView(activite).apply {
            // Un `ScrollView` mesure son enfant sans contrainte de hauteur : la
            // hauteur se donne par le minimum, pas par les paramètres de pose.
            addView(View(activite).apply { minimumHeight = hauteurTexte })
        }
        dos.addView(defile, FrameLayout.LayoutParams(-1, -1))
        porte.addView(dos, FrameLayout.LayoutParams(-1, -1))
        voile.addView(porte, FrameLayout.LayoutParams(-1, -1))
        activite.setContentView(voile, FrameLayout.LayoutParams(-1, -1))
        shadowOf(Looper.getMainLooper()).idle()
        return voile to defile
    }

    /** Un glissé de [dy] px, du milieu de l'écran, en dix pas. */
    private fun glisser(voile: VoileGlissable, dy: Float) {
        val debut = SystemClock.uptimeMillis()
        val x = voile.width / 2f
        val y = voile.height / 2f
        fun envoyer(action: Int, t: Long, yy: Float) {
            val e = MotionEvent.obtain(debut, debut + t, action, x, yy, 0)
            voile.dispatchTouchEvent(e)
            e.recycle()
        }
        envoyer(MotionEvent.ACTION_DOWN, 0, y)
        for (i in 1..10) envoyer(MotionEvent.ACTION_MOVE, i * 16L, y + dy * i / 10)
        envoyer(MotionEvent.ACTION_UP, 11 * 16L, y + dy)
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun laFicheQuiDefileSeLitSansChasserLaCarte() {
        val (voile, defile) = monter(hauteurTexte = 5000)
        glisser(voile, -600f)
        assertEquals("la carte ne doit pas être chassée", emptyList<Pair<Int, Int>>(), envols)
        assertTrue("la fiche doit avoir défilé", defile.scrollY > 0)
    }

    @Test
    fun uneCarteQuiNeDefilePasSeChasseToujours() {
        val (voile, _) = monter(hauteurTexte = 100)
        glisser(voile, -600f)
        assertEquals(listOf(0 to -1), envols)
    }
}
