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
import android.view.MotionEvent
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
 * Wuertplaz, 71.3.0 : un mot se glisse du doigt jusqu'à sa place, et
 * l'emplacement visé s'appuie ; lâché sur une case qui n'en veut pas, il se
 * dandine et revient, sans son ni rouge ; chaque mot gagné garde sa couleur,
 * dans la grille et sur sa tuile ; une gerbe et l'étiquette « mot · sens »
 * le fêtent ; la grille finie a son bilan chiffré.
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images, et
 * `-PplancheVif` ajoute les images serrées d'un GIF.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TableWuertplazTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val gif = System.getProperty("planche.vif") != null
    private val classe = SettingsActivity.ChasseCroiseFragment::class.java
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
        File(dossier, "wuertplaz/$nom").parentFile!!.mkdirs()
        File(dossier, "wuertplaz/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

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
        File(dossier, "wuertplaz/$nom").parentFile!!.mkdirs()
        File(dossier, "wuertplaz/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun textes(v: View): List<TextView> = when (v) {
        is TextView -> listOf(v)
        is ViewGroup -> (0 until v.childCount).flatMap { textes(v.getChildAt(it)) }
        else -> emptyList()
    }

    private fun centre(v: View): Pair<Float, Float> {
        val o = IntArray(2).also { v.getLocationInWindow(it) }
        return (o[0] + v.width / 2f) to (o[1] + v.height / 2f)
    }

    @Test
    fun glisserCouleursEtBilan() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear().commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        Carnet.vider(ctx)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.ChasseCroiseFragment()
        fragment.hasard = Rien()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertplaz").commitNow()
        avancer(2_000)
        val decor = activite.window.decorView
        val hote = activite.findViewById<ViewGroup>(android.R.id.content)

        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.ChasseCroiseFragment.Partie
        val session = memoire.session!!
        val grille = session.grid
        val retour = classe.getDeclaredField("tvRetour").apply { isAccessible = true }.get(fragment) as TextView
        val toucherCase = classe.getDeclaredMethod("toucherCase", Int::class.java, Int::class.java)
            .apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        val fonds = classe.getDeclaredField("fondsCase").apply { isAccessible = true }
            .get(fragment) as Map<Int, android.graphics.drawable.GradientDrawable>
        @Suppress("UNCHECKED_CAST")
        val lettres = classe.getDeclaredField("lettresCase").apply { isAccessible = true }
            .get(fragment) as Map<Int, TextView>
        @Suppress("UNCHECKED_CAST")
        val chips = classe.getDeclaredField("chipsParMot").apply { isAccessible = true }
            .get(fragment) as Map<Int, TextView>
        fun fond(r: Int, c: Int) = fonds[r * grille.width + c]!!.color!!.defaultColor
        fun cadre(r: Int, c: Int) = lettres[r * grille.width + c]!!.parent as View

        /** Glisse la tuile du mot [mot] jusqu'à la case (r, c), en [pas] étapes filmées. */
        fun glisser(mot: Int, r: Int, c: Int, film: String?, survol: (() -> Unit)? = null) {
            val tuile = chips[mot]!!
            val (x0, y0) = centre(tuile)
            val (x1, y1) = centre(cadre(r, c))
            val t0 = SystemClock.uptimeMillis()
            tuile.dispatchTouchEvent(MotionEvent.obtain(t0, t0, MotionEvent.ACTION_DOWN, x0, y0, 0))
            val pas = 8
            for (i in 1..pas) {
                val x = x0 + (x1 - x0) * i / pas
                val y = y0 + (y1 - y0) * i / pas
                val t = SystemClock.uptimeMillis()
                tuile.dispatchTouchEvent(MotionEvent.obtain(t0, t, MotionEvent.ACTION_MOVE, x, y, 0))
                if (film != null) filmer(decor, film + "%02d".format(i), 60L, 60L) else avancer(16)
            }
            survol?.invoke()
            val t = SystemClock.uptimeMillis()
            tuile.dispatchTouchEvent(MotionEvent.obtain(t0, t, MotionEvent.ACTION_UP, x1, y1, 0))
        }

        capturer(decor, "1_grille.png")

        // L'ordre de pose : d'abord les mots qui se croisent, pour que des
        // mots se verrouillent vite.
        val ordre = grille.words.indices.sortedByDescending { i ->
            val m = grille.words[i]
            (0 until m.length).count { grille.motsSur(m.rowAt(it), m.colAt(it)).size > 1 }
        }

        // Un mot glissé sur une case qui n'en veut pas : il revient, sans son.
        val refuse = ordre.first()
        val ailleurs = (0 until grille.height).flatMap { r -> (0 until grille.width).map { r to it } }
            .firstOrNull { (r, c) ->
                grille.estCaseJouable(r, c) && grille.motsSur(r, c).none { session.peutPoser(it, refuse) }
            }
        if (ailleurs != null) {
            Sensations.journal = mutableListOf()
            glisser(refuse, ailleurs.first, ailleurs.second, film = "a")
            filmer(decor, "b", 700L)
            assertFalse(session.estPose(refuse))
            assertTrue("un refus ne sonne pas (${Sensations.journal})",
                Sensations.journal!!.none { it.cran >= Sensations.Geste.MOT_TROUVE.cran })
            assertEquals(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE), retour.currentTextColor)
            capturer(decor, "2_refus.png")
        }

        // Les mots glissés à leur place : l'emplacement visé s'appuie.
        var vu = false
        var premierGagne = -1
        var n = 0
        val gagnants = mutableListOf<Int>()
        for (mot in ordre) {
            if (session.estPose(mot) || session.termine()) continue
            val m = grille.words[mot]
            // Une case du mot que nul autre ne croise, s'il y en a une.
            val i = (0 until m.length).firstOrNull { grille.motsSur(m.rowAt(it), m.colAt(it)).size == 1 } ?: 0
            val avant = grille.words.indices.count { session.verrouille(it) }
            glisser(mot, m.rowAt(i), m.colAt(i), "c%02d_".format(n)) {
                if (!vu && grille.motsSur(m.rowAt(i), m.colAt(i)).size == 1) {
                    assertEquals(Color.parseColor("#80CBC4"), fond(m.rowAt(i), m.colAt(i)))
                    capturer(decor, "3_survol.png")
                    vu = true
                }
            }
            filmer(decor, "d%02d_a".format(n), 600L)
            assertTrue("le mot ${m.canonical} est posé", session.estPose(mot))
            val apres = grille.words.indices.count { session.verrouille(it) }
            if (apres > avant && !session.termine()) {
                gagnants += n
                if (premierGagne < 0) {
                    premierGagne = grille.words.indices.first { session.verrouille(it) }
                    capturer(decor, "4_mot_gagne.png")
                }
            }
            filmer(decor, "d%02d_b".format(n), 1_000L)
            n++
            avancer(1_500)
        }
        if (garder()) File(dossier, "wuertplaz/gagnants.txt").writeText(gagnants.joinToString(" "))
        assertTrue(session.termine())
        assertTrue(premierGagne >= 0)
        val m0 = grille.words[premierGagne]
        val r0 = memoire.rangs[premierGagne]!!
        val seul = (0 until m0.length).first { grille.motsSur(m0.rowAt(it), m0.colAt(it)).size == 1 ||
            grille.motsSur(m0.rowAt(it), m0.colAt(it)).all { o -> (memoire.rangs[o] ?: 99) >= r0 } }
        assertEquals(SettingsActivity.ChasseCroiseFragment.fondDuRang(r0), fond(m0.rowAt(seul), m0.colAt(seul)))
        assertEquals(SettingsActivity.ChasseCroiseFragment.encreDuRang(r0), chips[premierGagne]!!.currentTextColor)
        assertTrue(memoire.serieMax >= 1)
        capturer(decor, "5_grille_finie.png")

        avancer(30_000)
        classe.getDeclaredMethod("montrerLeBilan").apply { isAccessible = true }.invoke(fragment)
        val bilan = ShadowDialog.getLatestDialog() as AlertDialog
        avancer(1_400)
        capturerDialogue(bilan, "6_confettis.png")
        avancer(5_000)
        capturerDialogue(bilan, "7_bilan.png")
        val lus = textes(bilan.window!!.decorView).map { it.text.toString() }
        val total = grille.words.size
        assertTrue(lus.contains("$total / $total"))
        assertTrue(lus.contains(ctx.getString(R.string.bilan_reprises)))
        assertTrue(lus.contains(ctx.getString(R.string.bilan_meilleure_serie)))
        assertTrue("les sens reviennent", lus.contains(grille.words[premierGagne].clue))
        assertTrue(hote.childCount >= 1)
        // Un mot posé ne se reprend que s'il n'est pas gagné : rien à reprendre ici.
        toucherCase.invoke(fragment, m0.rowAt(0), m0.colAt(0))
        assertEquals(0, memoire.retraits)
    }
}
