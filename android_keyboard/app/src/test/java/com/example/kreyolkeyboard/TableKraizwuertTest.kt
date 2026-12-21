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
 * Zuelwuert sur la table de Wuertlück (71.1.0) : les orthographes sont des
 * tuiles de bois qu'on pose dans la fente sous le compteur ; une tuile qui
 * n'entre pas s'éteint sans bruit et l'on réessaie ; la bonne fait jaillir
 * une gerbe et s'envoler ses points ; la question suivante vient seule ; la
 * fin de manche a ses cases de chiffres et « Relire les nombres ».
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images, et
 * `-PplancheVif` ajoute les images serrées d'un GIF.
 */
/**
 * Kräizwuert, 71.2.0 : chaque mot trouvé garde sa couleur dans la grille et
 * sa définition se barre dans la même couleur ; une gerbe et l'étiquette
 * « MOT · définition » le fêtent ; une lettre fausse est grise, sans rouge ;
 * l'indice écrit la prochaine juste lettre, deux fois par grille ; la grille
 * finie a son bilan chiffré.
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images, et
 * `-PplancheVif` ajoute les images serrées d'un GIF.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TableKraizwuertTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val gif = System.getProperty("planche.vif") != null
    private val classe = SettingsActivity.CrosswordFragment::class.java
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
        File(dossier, "kraizwuert/$nom").parentFile!!.mkdirs()
        File(dossier, "kraizwuert/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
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
        File(dossier, "kraizwuert/$nom").parentFile!!.mkdirs()
        File(dossier, "kraizwuert/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun textes(v: View): List<TextView> = when (v) {
        is TextView -> listOf(v)
        is ViewGroup -> (0 until v.childCount).flatMap { textes(v.getChildAt(it)) }
        else -> emptyList()
    }

    @Test
    fun couleursIndiceEtBilan() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear().commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        Carnet.vider(ctx)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.CrosswordFragment()
        fragment.hasard = Rien()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "kraizwuert").commitNow()
        avancer(2_000)
        val decor = activite.window.decorView
        val hote = activite.findViewById<ViewGroup>(android.R.id.content)

        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.CrosswordFragment.Partie
        val session = memoire.session!!
        val grille = session.grid
        val apresSaisie = classe.getDeclaredMethod("apresSaisie").apply { isAccessible = true }
        val rafraichir = classe.getDeclaredMethod("rafraichir").apply { isAccessible = true }
        val retour = classe.getDeclaredField("tvRetour").apply { isAccessible = true }.get(fragment) as TextView
        val indice = classe.getDeclaredField("btnIndice").apply { isAccessible = true }.get(fragment) as Button
        @Suppress("UNCHECKED_CAST")
        val fonds = classe.getDeclaredField("fondsCase").apply { isAccessible = true }
            .get(fragment) as Map<Int, android.graphics.drawable.GradientDrawable>
        @Suppress("UNCHECKED_CAST")
        val lignes = classe.getDeclaredField("lignesDefinition").apply { isAccessible = true }
            .get(fragment) as Map<Int, TextView>
        val ordre = grille.words.indices.sortedWith(compareBy({ grille.numeros[it] }, { !grille.words[it].across }))
        fun fond(r: Int, c: Int) = fonds[r * grille.width + c]!!.color!!.defaultColor

        /** Écrit le mot [index] lettre à lettre, ou de travers si [faux]. */
        fun ecrire(index: Int, faux: Boolean = false, film: String? = null) {
            val mot = grille.words[index]
            session.selectionnerMot(index)
            rafraichir.invoke(fragment)
            var k = 0
            while (!session.motRempli(index) && k++ < mot.length + 2) {
                val juste = mot.answer[session.caseSelectionnee]
                session.ecrire(if (!faux) juste else if (juste == 'Z') 'Q' else 'Z')
                rafraichir.invoke(fragment)
                if (film != null) filmer(decor, film + "%02d".format(k), 120L, 120L) else avancer(20)
            }
            apresSaisie.invoke(fragment)
        }

        capturer(decor, "1_grille.png")
        assertEquals("💡 Indice · 2", indice.text.toString())

        // Le premier mot, écrit juste : sa couleur, une gerbe, son étiquette.
        val premier = ordre[0]
        Sensations.journal = mutableListOf()
        val enfants = hote.childCount
        ecrire(premier, film = "a")
        avancer(200)
        assertTrue("la gerbe et l'étiquette sont posées", hote.childCount > enfants)
        assertTrue("l'étiquette dit le mot et sa définition",
            textes(hote).any { it.text.startsWith(grille.words[premier].canonical + " · ") })
        filmer(decor, "b", 1_200L)
        capturer(decor, "2_premier_mot.png")
        val m0 = grille.words[premier]
        assertEquals(0, memoire.rangs[premier])
        assertEquals(SettingsActivity.CrosswordFragment.fondDuRang(0), fond(m0.rowAt(m0.length - 1), m0.colAt(m0.length - 1)))
        val ligne = lignes[premier]!!
        assertEquals(SettingsActivity.CrosswordFragment.encreDuRang(0), ligne.currentTextColor)
        assertTrue(ligne.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG != 0)
        avancer(2_000)

        // Le deuxième, rempli de travers : gris, sans croix ni rouge.
        val deuxieme = ordre.first { it != premier && !session.motJuste(it) }
        Sensations.journal = mutableListOf()
        ecrire(deuxieme, faux = true)
        avancer(300)
        assertTrue("une faute ne sonne pas (${Sensations.journal})", Sensations.journal!!.none { it.cran >= Sensations.Geste.MOT_TROUVE.cran })
        assertEquals(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE), retour.currentTextColor)
        assertFalse(retour.text.contains("❌"))
        val m1 = grille.words[deuxieme]
        val fausse = (0 until m1.length).first { session.caseFausse(m1.rowAt(it), m1.colAt(it)) }
        assertEquals(Color.parseColor("#E3E3E3"), fond(m1.rowAt(fausse), m1.colAt(fausse)))
        filmer(decor, "c", 600L)
        capturer(decor, "3_mot_faux.png")
        // On efface les lettres fausses, pas celles qui sont justes.
        (0 until m1.length).filter { session.caseFausse(m1.rowAt(it), m1.colAt(it)) }.reversed().forEach {
            session.selectionner(m1.rowAt(it), m1.colAt(it))
            if (session.motSelectionne != deuxieme) session.selectionner(m1.rowAt(it), m1.colAt(it))
            session.effacer()
        }

        // L'indice : la prochaine juste lettre s'écrit, avec son son.
        session.selectionnerMot(deuxieme)
        rafraichir.invoke(fragment)
        val attendu = (0 until m1.length).first { session.lettreAt(m1.rowAt(it), m1.colAt(it)) != m1.answer[it] }
        Sensations.journal = mutableListOf()
        indice.performClick()
        assertEquals(Sensations.Geste.INDICE, Sensations.journal!!.first())
        assertEquals(1, memoire.indicesRestants)
        assertEquals(m1.answer[attendu], session.lettreAt(m1.rowAt(attendu), m1.colAt(attendu)))
        filmer(decor, "d", 500L)
        capturer(decor, "4_indice.png")
        ecrire(deuxieme, film = "e")
        filmer(decor, "f", 1_200L)
        assertEquals(1, memoire.rangs[deuxieme])
        avancer(2_000)

        // Deux indices, pas un de plus.
        val troisieme = ordre.first { !session.motJuste(it) }
        session.selectionnerMot(troisieme)
        indice.performClick()
        avancer(300)
        assertEquals(0, memoire.indicesRestants)
        assertFalse(indice.isEnabled)

        // Le reste de la grille, puis son bilan.
        ordre.filter { !session.motJuste(it) }.forEach { ecrire(it); avancer(2_500) }
        assertTrue(session.termine())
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
        val attendue = java.text.NumberFormat.getPercentInstance(java.util.Locale.FRENCH)
            .format((total - 1).toDouble() / total)
        assertTrue("la précision des mots : $attendue dans $lus", lus.contains(attendue))
        assertTrue(lus.contains("$total / $total"))
        assertTrue(lus.contains(ctx.getString(R.string.bilan_indices)))
        assertTrue("les définitions reviennent", lus.contains(grille.words[premier].clue))
    }
}
