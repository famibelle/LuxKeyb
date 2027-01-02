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
import android.widget.GridView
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
 * Wuertmix, 71.4.0 : le mot se vérifie seul à la dernière lettre ; une
 * réponse fausse se secoue et se vide, sans son ni message ; un mot trouvé
 * passe au vert, fait jaillir une gerbe, envoie ses points à la jauge et
 * montre son sens dans la bulle ; le suivant vient seul ; des perles suivent
 * la manche ; le bilan a ses cases de chiffres.
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images, et
 * `-PplancheVif` ajoute les images serrées d'un GIF.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TableWuertmixTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val gif = System.getProperty("planche.vif") != null
    private val classe = SettingsActivity.WordScrambleFragment::class.java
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
        File(dossier, "wuertmix/$nom").parentFile!!.mkdirs()
        File(dossier, "wuertmix/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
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
        File(dossier, "wuertmix/$nom").parentFile!!.mkdirs()
        File(dossier, "wuertmix/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun textes(v: View): List<TextView> = when (v) {
        is TextView -> listOf(v)
        is ViewGroup -> (0 until v.childCount).flatMap { textes(v.getChildAt(it)) }
        else -> emptyList()
    }

    @Test
    fun verificationSeuleRecompenseEtBilan() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear().commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        Carnet.vider(ctx)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.WordScrambleFragment()
        fragment.hasard = Rien()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertmix").commitNow()
        avancer(2_000)
        val decor = activite.window.decorView
        val hote = activite.findViewById<ViewGroup>(android.R.id.content)

        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.WordScrambleFragment.Partie
        val melange = classe.getDeclaredField("gridScrambled").apply { isAccessible = true }.get(fragment) as GridView
        val bulle = classe.getDeclaredField("tvTranslation").apply { isAccessible = true }.get(fragment) as TextView
        val valider = classe.getDeclaredMethod("validateAnswer").apply { isAccessible = true }
        val n = memoire.gameWords.size
        val etat = com.example.kreyolkeyboard.table.Perles.Etat::class.java

        fun toucher(position: Int) {
            melange.performItemClick(melange.getChildAt(position), position, position.toLong())
        }
        /** Pose les lettres libres, dans l'ordre juste ou de travers. */
        fun poser(juste: Boolean, film: String?) {
            val pris = mutableSetOf<Int>()
            var k = 0
            val libres = memoire.currentAnswer.indices.filter { memoire.currentAnswer[it] == null }
            val ordre = if (juste) libres.map { i ->
                memoire.scrambledLetters.indices.first { it !in pris && memoire.scrambledLetters[it] == memoire.currentWord[i] }.also { pris += it }
            } else {
                // De travers : le mélange tel quel, ou à l'envers s'il donnait le mot.
                val tel = memoire.scrambledLetters.indices.toList()
                val mot = memoire.currentWord.filterIndexed { i, _ -> i in libres }
                if (tel.map { memoire.scrambledLetters[it] }.joinToString("") == mot) tel.reversed() else tel
            }
            for (p in ordre) {
                toucher(p)
                // La grille se redessine au tour suivant de la boucle.
                avancer(20)
                if (film != null) filmer(decor, film + "%02d".format(k++), 150L, 150L)
            }
        }

        capturer(decor, "1_mot.png")

        // Un premier essai de travers : il se secoue et se vide, sans son.
        Sensations.journal = mutableListOf()
        poser(juste = false, film = "a")
        assertEquals(1, memoire.ratees)
        assertTrue("un essai faux ne sonne pas (${Sensations.journal})",
            Sensations.journal!!.none { it.cran >= Sensations.Geste.MOT_TROUVE.cran })
        filmer(decor, "b", 600L)
        assertTrue("la réponse s'est vidée", memoire.currentAnswer.indices.all {
            memoire.currentAnswer[it] == null || it in com.example.kreyolkeyboard.wordscramble.MiseEnPage.fixes(memoire.currentWord)
        })
        assertFalse(memoire.trouve)

        // Puis le bon ordre : vert, gerbe, points, sens dans la bulle.
        val premier = memoire.currentWord
        val enfants = hote.childCount
        poser(juste = true, film = "c")
        assertTrue(memoire.trouve)
        avancer(200)
        assertTrue("la gerbe et les points sont lancés", hote.childCount > enfants)
        assertTrue(bulle.text.startsWith("$premier · "))
        assertEquals(etat.enumConstants.first { it.name == "APRES_ESSAI" }, memoire.perles[0])
        filmer(decor, "d", 1_000L)
        capturer(decor, "2_mot_trouve.png")
        // Le suivant vient seul.
        filmer(decor, "e", 1_400L)
        avancer(1_000)
        assertEquals(1, memoire.currentWordIndex)
        assertFalse(memoire.trouve)

        // Le deuxième, du premier coup : la perle pleine.
        Sensations.journal = mutableListOf()
        poser(juste = true, film = "f")
        filmer(decor, "g", 1_200L)
        capturer(decor, "3_deuxieme.png")
        assertEquals(etat.enumConstants.first { it.name == "JUSTE" }, memoire.perles[1])
        assertEquals(2, memoire.serieMax)
        avancer(3_500)

        // Le reste de la manche.
        while (memoire.currentWordIndex < n) {
            val i = memoire.currentWordIndex
            memoire.currentAnswer.clear()
            memoire.currentWord.forEach { memoire.currentAnswer.add(it) }
            valider.invoke(fragment)
            avancer(3_500)
            if (memoire.currentWordIndex == i) break
        }
        capturer(decor, "4_fin.png")
        avancer(30_000)
        classe.getDeclaredMethod("compterLaFin").apply { isAccessible = true }.invoke(fragment)
        classe.getDeclaredMethod("montrerLeBilan").apply { isAccessible = true }.invoke(fragment)
        val bilan = ShadowDialog.getLatestDialog() as AlertDialog
        avancer(1_400)
        capturerDialogue(bilan, "5_confettis.png")
        avancer(5_000)
        capturerDialogue(bilan, "6_bilan.png")
        val lus = textes(bilan.window!!.decorView).map { it.text.toString() }
        val attendue = java.text.NumberFormat.getPercentInstance(java.util.Locale.FRENCH)
            .format(n.toDouble() / (n + 1))
        assertTrue("la précision : $attendue dans $lus", lus.contains(attendue))
        assertTrue(lus.contains(ctx.getString(R.string.bilan_meilleure_serie)))
        assertTrue(lus.contains(n.toString()))
    }

    /**
     * Un mot tient sur une seule rangée (71.4.1) : coupé en deux, « VE… / N »
     * ne se lisait plus comme un mot. Ses cases rétrécissent s'il est long,
     * et aucune ne sort du tapis. Les mots d'une expression se suivent si la
     * largeur le permet, séparés d'un blanc qui se voit.
     */
    @Test
    fun unMotTientSurUneSeuleRangee() = verifierLesRangees("telephone", mapOf("Wéi vill kascht dat?" to 2))

    @Test
    @Config(sdk = [35], qualifiers = "fr-w320dp-h640dp-xhdpi")
    fun lesRangeesSurUnPetitEcran() = verifierLesRangees("petit",
        mapOf("an der Mëtt" to 2, "Gudde Moien" to 2, "Wéi vill kascht dat?" to 3))

    @Test
    @Config(sdk = [35], qualifiers = "fr-w411dp-h890dp-xhdpi")
    fun lesRangeesSurUnGrandTelephone() = verifierLesRangees("grand", mapOf("Wéi vill kascht dat?" to 2))

    @Test
    @Config(sdk = [35], qualifiers = "fr-w800dp-h1280dp-xhdpi")
    fun lesRangeesSurUneTablette() = verifierLesRangees("tablette", emptyMap())

    private fun verifierLesRangees(ecran: String, coupees: Map<String, Int>) {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.WordScrambleFragment()
        fragment.hasard = Rien()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertmix").commitNow()
        avancer(2_000)
        val decor = activite.window.decorView
        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as SettingsActivity.WordScrambleFragment.Partie
        val reponse = classe.getDeclaredField("gridAnswer").apply { isAccessible = true }.get(fragment) as GridView
        val suivant = classe.getDeclaredMethod("loadNextWord").apply { isAccessible = true }
        // « Haus » d'abord : la grille garde ses cases de 52 dp, et le mot
        // long qui suit doit quand même tenir dans le tapis.
        val mots = listOf("Haus", "Ventil", "Méindeg", "Fräiheeten", "Haus", "Schwammbaseng",
            "an der Mëtt", "Gudde Moien", "Wéi vill kascht dat?")
        memoire.gameWords = mots
        mots.forEachIndexed { i, mot ->
            memoire.currentWordIndex = i
            suivant.invoke(fragment)
            avancer(500)
            val cases = (0 until reponse.childCount).map { reponse.getChildAt(it) }
            assertEquals("toutes les cases de « $mot » sont dessinées", reponse.adapter.count, cases.size)
            val rangees = cases.groupBy { it.top }.values.toList()
            assertEquals("« $mot » : rangées", coupees[mot] ?: 1, rangees.size)
            // D'une case à la suivante : serrées dans un mot, un blanc entre deux mots.
            val premieres = mot.split(' ').runningFold(0) { a, m -> a + m.length }.toSet()
            val d = ctx.resources.displayMetrics.density
            for (k in 1 until cases.size) if (cases[k].top == cases[k - 1].top) {
                val ecart = (cases[k].left - cases[k - 1].right) / d
                if (k in premieres) assertTrue("« $mot » : $ecart dp avant la case $k", ecart >= 19f)
                else assertTrue("« $mot » : $ecart dp avant la case $k", ecart in 2f..7f)
            }
            for (r in rangees) assertEquals("« $mot » : rangée centrée",
                r.first().left.toFloat(), (reponse.width - r.last().right).toFloat(), 3f)
            assertTrue("« $mot » ne sort pas du tapis : ${cases.map { it.left to it.right }} dans ${reponse.width}, colonnes ${reponse.numColumns}, largeur ${reponse.columnWidth}", cases.all { it.left >= 0 && it.right <= reponse.width })
            assertTrue("« $mot » : la grille montre toutes ses rangées", cases.all { it.bottom <= reponse.height })
            capturer(decor, "${ecran}_${i}_${mot.substringBefore(' ')}.png")
        }
    }
}
