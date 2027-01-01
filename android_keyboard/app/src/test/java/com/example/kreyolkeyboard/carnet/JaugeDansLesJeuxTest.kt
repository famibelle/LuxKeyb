package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.kreyolkeyboard.KeyboardPreferences
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VisiteGuidee
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import com.example.kreyolkeyboard.fuedem.FuedemFragment
import com.example.kreyolkeyboard.ouerwuert.OuerwuertFragment
import com.example.kreyolkeyboard.recompense.JaugeRare
import com.example.kreyolkeyboard.recompense.PetitTube
import com.example.kreyolkeyboard.zuelen.ZuelenQuestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowChoreographer
import org.robolectric.shadows.ShadowDialog
import java.io.File
import java.time.Duration
import java.util.concurrent.TimeUnit

/**
 * Dans les neuf jeux, chaque mot trouvé envoie une goutte dans le petit tube,
 * la partie tient ce qu'elle a promis, et le bilan verse ses points. Avec
 * `-Pplanche=<dossier>`, la goutte de chaque jeu est gardée en images.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
class JaugeDansLesJeuxTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()
    private lateinit var activite: SettingsActivity
    private lateinit var jeu: Fragment

    @Before
    fun preparer() {
        for (p in listOf("jauge_rare", "etoiles")) ctx.getSharedPreferences(p, Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit().putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        Carnet.vider(ctx)
        ShadowChoreographer.setPaused(true)
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16))
    }

    private fun avancer(ms: Long, pas: () -> Unit = {}) = repeat((ms / 16).toInt() + 1) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(16, TimeUnit.MILLISECONDS)
        pas()
    }

    private fun tous(v: View): List<View> = listOf(v) +
        ((v as? ViewGroup)?.let { g -> (0 until g.childCount).flatMap { tous(g.getChildAt(it)) } } ?: emptyList())

    private fun methode(nom: String, n: Int) = jeu.javaClass.declaredMethods.first { it.name == nom && it.parameterCount == n }.apply { isAccessible = true }
    private fun appeler(nom: String, vararg a: Any?): Any? = methode(nom, a.size).invoke(jeu, *a)
    @Suppress("UNCHECKED_CAST")
    private fun <T> champ(nom: String): T = jeu.javaClass.getDeclaredField(nom).apply { isAccessible = true }.get(jeu) as T
    private val tube get() = tous(jeu.requireView()).filterIsInstance<PetitTube>().single()
    private val contenu get() = activite.findViewById<ViewGroup>(android.R.id.content)
    private fun goutte() = (0 until contenu.childCount).map { contenu.getChildAt(it) }.firstOrNull { it.javaClass.simpleName == "Goutte" }

    private fun garder(nom: String) {
        val dossier = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it, "jauge_jeux") } ?: return
        dossier.mkdirs()
        val v = activite.window.decorView
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /**
     * Joue une partie sans faute : chaque coup de [coups] rend combien de mots
     * il a trouvés. [suite] passe au mot suivant, [attente] ms après le coup.
     */
    private fun jouer(
        nom: String, fragment: Fragment, points: Int, attente: Long = 2_600,
        suite: () -> Unit = {}, coups: () -> List<() -> Int>
    ) {
        activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        jeu = fragment
        activite.supportFragmentManager.beginTransaction().add(android.R.id.content, jeu, "jeu").commitNow()
        // Certains jeux tirent leur partie sur un autre fil.
        repeat(60) { avancer(48); Thread.sleep(10) }
        val liste = coups()
        assertTrue("$nom : une partie", liste.isNotEmpty())
        var vus = 0
        var photo = 0
        for ((i, coup) in liste.withIndex()) {
            val trouves = coup()
            var parties = 0
            var derniere: View? = null
            var t = 0
            avancer(attente) {
                val g = goutte()
                if (g != null && g !== derniere) { parties++; derniere = g; t = 0 }
                if (g != null && vus == 0 && parties == 1 && ++t in listOf(20, 38, 50)) garder("${nom}_goutte_${++photo}")
                assertTrue("$nom : jamais plus que ce qui sera versé", tube.promis <= points)
            }
            assertEquals("$nom : une goutte par mot, coup ${i + 1}", trouves, parties)
            vus += parties
            suite()
        }
        assertTrue("$nom : des gouttes", vus > 0)
        avancer(1_000)
        assertEquals("$nom : les points", points, JaugeRare.etat(ctx).points)
        assertEquals("$nom : le vrai niveau a suivi la dernière goutte", points.toFloat(), tube.niveau)
        methode("montrerLeBilan", if (nom == "wuertriet") 1 else 0).let { if (nom == "wuertriet") it.invoke(jeu, true) else it.invoke(jeu) }
        val vue = ShadowDialog.getLatestDialog().window!!.decorView
        avancer(14_000)
        val textes = tous(vue).filterIsInstance<JaugeDuBilan>().single().let { tous(it) }.filterIsInstance<TextView>().map { it.text.toString() }
        assertTrue("$nom : $textes", "+$points points" in textes)
    }

    @Test fun wuertsich() = jouer("wuertsich", SettingsActivity.WordSearchFragment(), 2) {
        val memoire = appeler("getMemoire") as SettingsActivity.WordSearchFragment.Partie
        memoire.puzzle!!.words.map { mot -> { appeler("onWordFound", mot.word); 1 } }
    }

    @Test fun wuertmix() = jouer("wuertmix", SettingsActivity.WordScrambleFragment(), 4, suite = { appeler("passer") }) {
        val memoire = appeler("getMemoire") as SettingsActivity.WordScrambleFragment.Partie
        memoire.gameWords.map { mot ->
            {
                assertEquals(mot, memoire.currentWord)
                memoire.currentAnswer.clear()
                memoire.currentAnswer.addAll(mot.toList())
                appeler("validateAnswer"); 1
            }
        }
    }

    @Test fun wuertriet() = jouer("wuertriet", SettingsActivity.WuertrietFragment(), 4, attente = 5_000) {
        val memoire = appeler("getMemoire") as SettingsActivity.WuertrietFragment.Partie
        listOf { champ<EditText>("editGuess").setText(memoire.targetWord); appeler("submitGuess"); 1 }
    }

    @Test fun wuertluck() = jouer("wuertluck", SettingsActivity.ClozeFragment(), 4, suite = { appeler("annulerAvance"); appeler("goToNextQuestion"); avancer(600) }) {
        @Suppress("UNCHECKED_CAST")
        (appeler("getRound") as List<ClozeQuestion>).map { q -> { appeler("onOptionChosen", q.options.indexOf(q.answer)); appeler("annulerAvance"); 1 } }
    }

    @Test fun zuelwuert() = jouer("zuelwuert", SettingsActivity.ZuelenFragment(), 4, suite = { appeler("goToNextQuestion") }) {
        @Suppress("UNCHECKED_CAST")
        (appeler("getRound") as List<ZuelenQuestion>).map { q -> { appeler("onOptionChosen", q.options.indexOfFirst { it.juste }); appeler("annulerAvance"); 1 } }
    }

    @Test fun kraizwuert() = jouer("kraizwuert", SettingsActivity.CrosswordFragment(), 4) {
        val memoire = appeler("getMemoire") as SettingsActivity.CrosswordFragment.Partie
        val session = memoire.session!!
        session.grid.words.indices.map { i ->
            {
                val avant = memoire.resolus.size
                if (i !in memoire.resolus) {
                    session.selectionnerMot(i)
                    repeat(session.grid.words[i].length) { session.ecrire(session.grid.words[i].answer[session.caseSelectionnee]) }
                    appeler("apresSaisie")
                }
                memoire.resolus.size - avant
            }
        }
    }

    @Test fun wuertplaz() = jouer("wuertplaz", SettingsActivity.ChasseCroiseFragment(), 4) {
        val memoire = appeler("getMemoire") as SettingsActivity.ChasseCroiseFragment.Partie
        val session = memoire.session!!
        session.grid.words.indices.map { i ->
            {
                val avant = memoire.resolus.size
                session.choisir(i)
                assertTrue(session.poser(i))
                appeler("apresCoup")
                memoire.resolus.size - avant
            }
        }
    }

    @Test fun fuedem() = jouer("fuedem", FuedemFragment(), 3) {
        val memoire = appeler("getMemoire") as FuedemFragment.Partie
        memoire.session!!.roue.cibles.map { mot -> { appeler("proposer", mot); 1 } }
    }

    @Test fun ouerwuert() = jouer("ouerwuert", OuerwuertFragment(), 3, suite = { champ<View>("btnSuite").performClick() }) {
        val memoire = appeler("getMemoire") as OuerwuertFragment.Partie
        memoire.phrases.map { p -> { p.mots.indices.forEach { appeler("poser", it) }; 1 } }
    }
}
