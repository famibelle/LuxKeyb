package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.GridView
import com.example.kreyolkeyboard.carnet.Carnet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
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
 * Wuertmix au doigt : une lettre se glisse dans la case de son choix, change
 * de case, s'échange, ressort du mot ; lâchée à côté ou sur une lettre donnée,
 * elle revient. Les gestes passent par la fenêtre entière, comme sur un
 * téléphone : le défilement et les grilles pourraient les intercepter.
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images du geste.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GlisserLettreWuertmixTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val classe = SettingsActivity.WordScrambleFragment::class.java
    private val looper = shadowOf(Looper.getMainLooper())
    private lateinit var decor: View
    private lateinit var memoire: SettingsActivity.WordScrambleFragment.Partie
    private lateinit var melange: GridView
    private lateinit var reponse: GridView

    @Before
    fun ouvrir() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        Carnet.vider(ctx)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.WordScrambleFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertmix").commitNow()
        attendre(1_500)
        decor = activite.window.decorView
        memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.WordScrambleFragment.Partie
        melange = classe.getDeclaredField("gridScrambled").apply { isAccessible = true }.get(fragment) as GridView
        reponse = classe.getDeclaredField("gridAnswer").apply { isAccessible = true }.get(fragment) as GridView
        // « Gudden Owend » : deux rangées, G et D donnés d'avance.
        memoire.gameWords = listOf("Gudden Owend", "Haus")
        memoire.currentWordIndex = 0
        classe.getDeclaredMethod("loadNextWord").apply { isAccessible = true }.invoke(fragment)
        attendre(300)
    }

    /**
     * Avance de [ms] exactement : `idleFor` déborde quand une animation
     * tourne, et le mot suivant arriverait trop tôt (voir TableWuertmixTest).
     */
    private fun attendre(ms: Long) {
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

    private fun capturer(nom: String) {
        if (dossier == null || System.getProperty("planche.carnet") == null) return
        val b = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        decor.draw(Canvas(b))
        File(dossier, "glisser-wuertmix").mkdirs()
        File(dossier, "glisser-wuertmix/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun centre(v: View): Pair<Float, Float> {
        val o = IntArray(2).also { v.getLocationInWindow(it) }
        return (o[0] + v.width / 2f) to (o[1] + v.height / 2f)
    }

    private fun geste(action: Int, x: Float, y: Float, debut: Long) {
        val e = MotionEvent.obtain(debut, SystemClock.uptimeMillis(), action, x, y, 0)
        decor.dispatchTouchEvent(e)
        e.recycle()
    }

    private fun glisser(de: View, x: Float, y: Float, photo: String? = null) {
        val (x0, y0) = centre(de)
        val debut = SystemClock.uptimeMillis()
        geste(MotionEvent.ACTION_DOWN, x0, y0, debut)
        for (k in 1..10) {
            geste(MotionEvent.ACTION_MOVE, x0 + (x - x0) * k / 10, y0 + (y - y0) * k / 10, debut)
            attendre(16)
        }
        photo?.let { capturer(it) }
        geste(MotionEvent.ACTION_UP, x, y, debut)
        attendre(900)
    }

    private fun glisser(de: View, vers: View, photo: String? = null) =
        centre(vers).let { (x, y) -> glisser(de, x, y, photo) }

    private fun toucher(v: View) {
        val (x, y) = centre(v)
        val debut = SystemClock.uptimeMillis()
        geste(MotionEvent.ACTION_DOWN, x, y, debut)
        geste(MotionEvent.ACTION_UP, x, y, debut)
        attendre(300)
    }

    @Test
    fun glisserDeplacerEchangerRetirer() {
        val l = memoire.scrambledLetters
        // Première rangée « Gudden » (cases 0 à 5), puis « Owend » (6 à 10) ;
        // le caractère 7 du mot, « O », est à la case 6.
        glisser(melange.getChildAt(0), reponse.getChildAt(3), "1_vise.png")
        assertEquals("dans la case choisie, pas la première libre", l[0], memoire.currentAnswer[3])
        assertNull(memoire.currentAnswer[1])
        glisser(melange.getChildAt(7), reponse.getChildAt(6))
        assertEquals("la seconde rangée", l[7], memoire.currentAnswer[7])

        // Le toucher remplit toujours la première case libre.
        toucher(melange.getChildAt(1))
        assertEquals(l[1], memoire.currentAnswer[1])

        // D'une case à l'autre, puis échange.
        glisser(reponse.getChildAt(3), reponse.getChildAt(4), "2_deplace.png")
        assertNull(memoire.currentAnswer[3])
        assertEquals(l[0], memoire.currentAnswer[4])
        glisser(reponse.getChildAt(4), reponse.getChildAt(1))
        assertEquals(l[0], memoire.currentAnswer[1])
        assertEquals(l[1], memoire.currentAnswer[4])

        // Du mélange sur une case prise : l'ancienne lettre y retourne.
        glisser(melange.getChildAt(2), reponse.getChildAt(1))
        assertEquals(mapOf(1 to 2, 4 to 1, 7 to 7), memoire.origines.toMap())

        // Sur une lettre donnée, ou à côté : rien ne change.
        val avant = memoire.currentAnswer.toList()
        glisser(melange.getChildAt(3), reponse.getChildAt(0))
        glisser(melange.getChildAt(3), 20f, decor.height - 20f)
        centre(reponse.getChildAt(1)).let { (x, y) -> glisser(reponse.getChildAt(1), x + 32f, y + 32f) }
        assertEquals(avant, memoire.currentAnswer.toList())
        val revenue = (melange.getChildAt(3) as ViewGroup).getChildAt(0)
        assertEquals(0f, revenue.translationX, 0.5f)
        assertTrue("revenue, elle se joue encore", revenue.isEnabled)
        capturer("3_revenue.png")

        // Touchée, une lettre posée s'en va sans déplacer les autres ;
        // glissée hors des cases aussi.
        toucher(reponse.getChildAt(1))
        assertNull(memoire.currentAnswer[1])
        assertEquals(l[1], memoire.currentAnswer[4])
        glisser(reponse.getChildAt(4), melange.getChildAt(4))
        assertEquals(mapOf(7 to 7), memoire.origines.toMap())
        assertFalse(memoire.trouve)
    }

    @Test
    fun leMotGlisseSeVerifieSeul() {
        // Les lettres dans l'ordre inverse des cases.
        val mot = memoire.currentWord
        val cases = com.example.kreyolkeyboard.wordscramble.MiseEnPage.cases(mot).first
        for (i in mot.indices.reversed().filter { memoire.currentAnswer[it] == null }) {
            val p = memoire.scrambledLetters.indices.first {
                it !in memoire.origines.values && memoire.scrambledLetters[it] == mot[i]
            }
            glisser(melange.getChildAt(p), reponse.getChildAt(cases.indexOf(i)))
        }
        assertTrue(memoire.trouve)
        assertEquals(0, memoire.ratees)
    }
}
