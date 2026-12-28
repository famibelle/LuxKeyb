package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import com.example.kreyolkeyboard.carnet.Carillon
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.Sensations
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import org.junit.Assert.assertArrayEquals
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
import java.io.File
import java.time.Duration
import kotlin.random.Random

/**
 * La récompense d'un mot trouvé à Wuertlück (70.6.0) : la gerbe qui jaillit
 * du trou, les points qui s'envolent vers la jauge, la bulle de la traduction
 * qui sort du mot, le carillon qui monte avec la série, et les tuiles que le
 * joker fait tomber en miettes. Tout ce qui se pose par-dessus l'écran s'en
 * va de lui-même.
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RecompenseWuertlueckTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val classe = SettingsActivity.ClozeFragment::class.java
    private val looper = shadowOf(Looper.getMainLooper())

    /** Aucun bonus surprise : la récompense est celle d'un mot ordinaire. */
    private class Rien : Random() {
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = until - 1
    }

    private fun capturer(v: View, nom: String) {
        if (dossier == null || System.getProperty("planche.carnet") == null) return
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "recompense").mkdirs()
        File(dossier, "recompense/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun toucher(tuile: View) {
        val o = IntArray(2).also { tuile.getLocationInWindow(it) }
        val x = o[0] + tuile.width / 2f
        val y = o[1] + tuile.height / 2f
        val debut = SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val e = MotionEvent.obtain(debut, SystemClock.uptimeMillis(), action, x, y, 0)
            tuile.dispatchTouchEvent(e)
            e.recycle()
        }
    }

    /**
     * Avance l'horloge de [ms] tâche par tâche. `idleFor` enchaîne les images
     * d'une animation en avançant l'horloge au-delà de ce qu'on lui demande :
     * les images de mi-parcours ne se prendraient jamais.
     */
    private fun avancer(ms: Long) {
        val fin = SystemClock.uptimeMillis() + ms
        var garde = 0
        while (garde++ < 10_000) {
            val prochaine = looper.nextScheduledTaskTime.toMillis()
            if (prochaine == 0L || prochaine > fin) break
            looper.runOneTask()
        }
        val reste = fin - SystemClock.uptimeMillis()
        if (reste > 0) org.robolectric.shadows.ShadowSystemClock.advanceBy(Duration.ofMillis(reste))
    }

    private fun textes(groupe: ViewGroup): List<String> =
        (0 until groupe.childCount).mapNotNull { (groupe.getChildAt(it) as? TextView)?.text?.toString() }

    @Test
    fun leMotTrouveMonteAvecLaSerie() {
        val premier = Carillon.motTrouve()
        assertArrayEquals("sans série, le son d'avant", premier, Carillon.motTrouve(0))
        assertEquals(premier.size, Carillon.motTrouve(3).size)
        assertFalse("trois réponses d'affilée sonnent plus haut", premier.contentEquals(Carillon.motTrouve(3)))
        assertArrayEquals("la montée s'arrête à la quinte", Carillon.motTrouve(Carillon.TRANSPOSITION_MAX), Carillon.motTrouve(40))
        assertArrayEquals(Carillon.motTrouve(2), Sensations.son(Sensations.Geste.MOT_TROUVE, 2f))
    }

    @Test
    fun gerbePointsBulleEtMiettes() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        Carnet.vider(ctx)
        // Le son se synthétise en avançant l'horloge du test : sans lui, les
        // images se prennent au bon moment.
        KeyboardPreferences.setSonsCartes(ctx, false)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.ClozeFragment()
        fragment.hasard = Rien()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertlueck").commitNow()
        looper.idleFor(Duration.ofMillis(1_500))
        val decor = activite.window.decorView
        val hote = activite.findViewById<ViewGroup>(android.R.id.content)
        val avant = hote.childCount

        @Suppress("UNCHECKED_CAST")
        val manche = classe.getDeclaredMethod("getRound").apply { isAccessible = true }.invoke(fragment) as List<ClozeQuestion>
        @Suppress("UNCHECKED_CAST")
        val tuiles = classe.getDeclaredField("tuiles").apply { isAccessible = true }.get(fragment) as List<Button>
        val glose = classe.getDeclaredField("tvGlose").apply { isAccessible = true }.get(fragment) as TextView
        val index = { classe.getDeclaredMethod("getQuestionIndex").apply { isAccessible = true }.invoke(fragment) as Int }
        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.ClozeFragment.Partie

        // Trois mots du premier coup : chacun a sa gerbe et ses points.
        for (i in 0 until 3) {
            assertEquals(i, index())
            val q = manche[i]
            toucher(tuiles[q.options.indexOf(q.answer)])
            avancer(360)
            assertTrue("la gerbe et les points se posent par-dessus l'écran", hote.childCount > avant)
            val points = textes(hote).filter { it.startsWith("+") }
            assertEquals("un « +n » s'envole", 1, points.size)
            assertTrue("la bulle sort du trou", glose.scaleX < 1f || glose.translationY != 0f)
            if (i == 2) capturer(decor, "1_gerbe.png")
            avancer(420)
            if (i == 2) capturer(decor, "2_points.png")
            avancer(780)
            assertEquals("la bulle s'est posée", 1f, glose.scaleX, 0.01f)
            assertEquals(0f, glose.translationY, 0.5f)
            if (i == 2) capturer(decor, "3_bulle.png")
            assertTrue("rien ne reste des points", textes(hote).none { it.startsWith("+") })
            // La pause se lit (78.0.0), puis la suite vient seule.
            looper.idleFor(Duration.ofSeconds(18))
        }
        assertEquals("tout ce qui s'est posé est reparti", avant, hote.childCount)

        // Le joker : les deux tuiles retirées tombent en miettes.
        assertEquals(3, index())
        memoire.joker = true
        classe.getDeclaredMethod("utiliserJoker").apply { isAccessible = true }.invoke(fragment)
        val retirees = memoire.retirees
        assertEquals(2, retirees.size)
        assertTrue("retirées, elles ne se jouent plus tout de suite", retirees.none { tuiles[it].isEnabled })
        avancer(420)
        capturer(decor, "4_miettes.png")
        looper.idleFor(Duration.ofMillis(1_200))
        retirees.forEach {
            assertEquals("la place est creuse", Color.TRANSPARENT, tuiles[it].currentTextColor)
            assertEquals(1f, tuiles[it].alpha, 0.01f)
            assertEquals(1f, tuiles[it].scaleX, 0.01f)
        }
        assertEquals(avant, hote.childCount)
        capturer(decor, "5_joker_joue.png")
    }
}
