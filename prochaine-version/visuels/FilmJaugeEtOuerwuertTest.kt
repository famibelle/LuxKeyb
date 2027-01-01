package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.GridView
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.kreyolkeyboard.KeyboardPreferences
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VisiteGuidee
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import com.example.kreyolkeyboard.ouerwuert.LiensDeMots
import com.example.kreyolkeyboard.ouerwuert.OuerwuertFragment
import com.example.kreyolkeyboard.ouerwuert.Phrase
import com.example.kreyolkeyboard.recompense.JaugeRare
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowChoreographer
import org.robolectric.shadows.ShadowNetworkCapabilities
import java.io.File
import java.time.Duration
import java.util.concurrent.TimeUnit

/**
 * Les vrais écrans des animations « la goutte dans tous les jeux » et
 * « Ouerwuert » de la page Nouveautés, une image toutes les 64 ms. Aucun son
 * n'est demandé. À copier dans les tests de l'appli, paquet `carnet`, le temps
 * du rendu, sur une base qui a la jauge en jeu et les mots reliés :
 *   ./gradlew testDebugUnitTest --tests '*FilmJaugeEtOuerwuertTest' -Pplanche=<dossier>
 * puis monter.py jauge <dossier> et monter.py ouerwuert <dossier>.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FilmJaugeEtOuerwuertTest {

    private val dossier = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it, "film") }
    private val ctx: Context get() = RuntimeEnvironment.getApplication()
    private lateinit var activite: SettingsActivity
    private lateinit var jeu: Fragment

    private var film: File? = null
    private var image = 0
    private var pas = 0
    private var doigt: Pair<Float, Float>? = null

    /** Aucun bonus : rien ne recouvre la goutte. */
    private val sansBonus = object : kotlin.random.Random() {
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int) = until - 1
    }

    @Before
    fun preparer() {
        assumeTrue(dossier != null)
        for (p in listOf("jauge_rare", "etoiles")) ctx.getSharedPreferences(p, Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit().putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        Carnet.vider(ctx)
        JaugeRare.ajouter(ctx, 4)
        // Le début de la journée : les 4 points sont d'hier.
        JaugeRare.prefs(ctx).edit().putInt("points_du_jour", 0).commit()
        ShadowChoreographer.setPaused(true)
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16))
    }

    private fun avancer(ms: Long) = repeat((ms / 16).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(16, TimeUnit.MILLISECONDS)
        if (film != null && pas++ % 4 == 0) photographier()
    }

    private fun photographier() {
        val v = activite.window.decorView
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        v.draw(c)
        doigt?.let { (x, y) ->
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(90, 40, 40, 40) }
            c.drawCircle(x, y, 42f, p)
            p.style = Paint.Style.STROKE; p.strokeWidth = 5f; p.color = Color.argb(230, 255, 255, 255)
            c.drawCircle(x, y, 42f, p)
        }
        File(film, "%03d.png".format(image++)).outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun filmer(nom: String) {
        film = File(dossier, nom).apply { deleteRecursively(); mkdirs() }
        image = 0; pas = 0
    }

    private fun appeler(nom: String, vararg a: Any?): Any? = jeu.javaClass.declaredMethods
        .first { it.name == nom && it.parameterCount == a.size }.apply { isAccessible = true }.invoke(jeu, *a)
    @Suppress("UNCHECKED_CAST")
    private fun <T> champ(nom: String): T = jeu.javaClass.getDeclaredField(nom).apply { isAccessible = true }.get(jeu) as T
    private fun enfants(nom: String) = champ<ViewGroup>(nom).let { g -> (0 until g.childCount).map { g.getChildAt(it) } }
    private fun tuile(groupe: String, mot: String) =
        enfants(groupe).first { it.visibility == View.VISIBLE && (it as? Button)?.text == mot }
    private fun centre(v: View) = IntArray(2).also { v.getLocationInWindow(it) }.let { it[0] + v.width / 2f to it[1] + v.height / 2f }

    /** Le doigt se pose sur [v], puis [geste]. */
    private fun toucher(v: View, geste: () -> Unit = { v.performClick() }) {
        doigt = centre(v)
        avancer(192)
        geste()
        avancer(64)
        doigt = null
    }

    private fun glisser(v: View, vers: View) {
        val (x, y) = centre(v)
        val (x2, y2) = centre(vers)
        fun geste(action: Int, rx: Float, ry: Float) {
            doigt = rx to ry
            val t = SystemClock.uptimeMillis()
            MotionEvent.obtain(t, t, action, rx, ry, 0).let { activite.window.decorView.dispatchTouchEvent(it); it.recycle() }
        }
        geste(MotionEvent.ACTION_DOWN, x, y); avancer(192)
        val n = 14
        for (i in 1..n) {
            val f = i / n.toFloat()
            val s = f * f * (3 - 2 * f)
            geste(MotionEvent.ACTION_MOVE, x + (x2 - x) * s, y + (y2 - y) * s)
            avancer(64)
        }
        avancer(192)
        geste(MotionEvent.ACTION_UP, x2, y2)
        doigt = null
        avancer(448)
    }

    private fun ouvrir(f: Fragment) {
        val controleur = Robolectric.buildActivity(SettingsActivity::class.java).setup()
        activite = controleur.get()
        // L'horloge est figée : la fenêtre ne s'attache qu'après une image.
        avancer(64)
        controleur.windowFocusChanged(true)
        jeu = f
        activite.supportFragmentManager.beginTransaction().add(android.R.id.content, f, "jeu").commitNow()
        repeat(60) { avancer(48); Thread.sleep(10) }
    }

    /** Les 4e et 5e bonnes réponses : la 5e assure la première étoile. */
    @Test
    fun wuertluck() {
        ouvrir(SettingsActivity.ClozeFragment().apply { hasard = sansBonus })
        // Des phrases courtes : une longue fait défiler la page, et le tube sort du cadre.
        // Ni maladie ni mort en vitrine : regarder quand même les phrases tirées avant de publier.
        @Suppress("UNCHECKED_CAST")
        fun tirage() = appeler("getRound") as List<ClozeQuestion>
        for (essai in 1..300) {
            if (tirage().subList(3, 5).all { it.sentence.length <= 42 && it.traductions["fr"].orEmpty().length <= 42 &&
                !TRISTE.containsMatchIn(it.sentence) }) break
            appeler("startNewRound"); avancer(64)
        }
        avancer(1_500)
        val manche = tirage()
        for (i in 0..4) {
            val q = manche[i]
            if (i == 3) { filmer("jauge_wuertluck"); avancer(640) }
            val t = champ<List<Button>>("tuiles")[q.options.indexOf(q.answer)]
            if (i < 3) t.performClick() else toucher(t)
            // La tuile vole vers le trou, puis la réponse compte.
            avancer(1_200); appeler("annulerAvance"); avancer(2_000)
            if (i < 4) { appeler("goToNextQuestion"); avancer(1_408) }
        }
        avancer(640)
    }

    /** Les deux derniers mots de la grille. */
    @Test
    fun wuertplaz() {
        ouvrir(SettingsActivity.ChasseCroiseFragment().apply { hasard = sansBonus })
        val memoire = appeler("getMemoire") as SettingsActivity.ChasseCroiseFragment.Partie
        val session = memoire.session!!
        val ordre = session.grid.words.indices.toList()
        for (i in ordre.dropLast(2)) if (i !in memoire.resolus) { session.choisir(i); session.poser(i); appeler("apresCoup"); avancer(3_000) }
        avancer(3_000)
        filmer("jauge_wuertplaz"); avancer(640)
        for (i in ordre.takeLast(2)) {
            if (i in memoire.resolus) continue
            toucher(champ<Map<Int, TextView>>("chipsParMot").getValue(i))
            avancer(256)
            val m = session.grid.words[i]
            val libre = (0 until m.length).first { k -> session.grid.motsSur(m.rowAt(k), m.colAt(k)).size == 1 }
            val cle = m.rowAt(libre) to m.colAt(libre)
            val cases = champ<Map<Int, TextView>>("lettresCase")
            val vue = cases.getValue(cle.first * session.grid.width + cle.second)
            toucher(vue) { appeler("toucherCase", cle.first, cle.second) }
            avancer(2_880)
        }
        avancer(640)
    }

    /** Les deux derniers mots de la manche, lettre à lettre. */
    @Test
    fun wuertmix() {
        ouvrir(SettingsActivity.WordScrambleFragment().apply { hasard = sansBonus })
        val memoire = appeler("getMemoire") as SettingsActivity.WordScrambleFragment.Partie
        val debut = memoire.gameWords.size - 2
        repeat(debut) {
            memoire.currentAnswer.clear(); memoire.currentAnswer.addAll(memoire.currentWord.toList())
            appeler("validateAnswer"); avancer(3_200); appeler("passer"); avancer(400)
        }
        filmer("jauge_wuertmix"); avancer(640)
        val grille = champ<GridView>("gridScrambled")
        repeat(2) { mot ->
            for ((rang, lettre) in memoire.currentWord.toList().withIndex()) {
                if (memoire.currentAnswer.getOrNull(rang) != null) continue
                val p = memoire.scrambledLetters.indices.first { it !in memoire.selectedPositions && memoire.scrambledLetters[it].equals(lettre, true) }
                val v = grille.getChildAt(p)
                toucher(v) { grille.performItemClick(v, p, p.toLong()) }
            }
            avancer(2_944)
            if (mot == 0) { appeler("passer"); avancer(640) }
        }
    }

    private fun ouvrirOuerwuert(): OuerwuertFragment.Partie {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val capacites = ShadowNetworkCapabilities.newInstance()
        shadowOf(capacites).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, capacites)
        ouvrir(OuerwuertFragment())
        val m = appeler("getMemoire") as OuerwuertFragment.Partie
        val limite = System.currentTimeMillis() + 60_000
        while (m.enAttente && System.currentTimeMillis() < limite) { avancer(32); Thread.sleep(10) }
        val fr = "Il prend beaucoup de plaisir à son travail."
        val mots = listOf("hien", "huet", "vill", "Freed", "u", "senger", "Aarbecht")
        val p = Phrase(mots, ".", "Freed", mapOf("fr" to fr), "0".repeat(32), listOf(4, 1, 6, 0, 3, 5, 2),
            mapOf("fr" to LiensDeMots.lire("0.0 1.1 2.23 3.4 4.5 5.6 6.7", mots.size, LiensDeMots.morceaux(fr).size)))
        appeler("commencer", List(5) { p.copy() })
        m.ecoutee = true
        appeler("peindreLeSon")
        avancer(1_500)
        return m
    }

    /** À gauche du film : des mots glissés à leur place, puis la phrase juste. */
    @Test
    fun ouerwuertGlisser() {
        ouvrirOuerwuert()
        filmer("ouerwuert_glisser"); avancer(640)
        glisser(tuile("choix", "Aarbecht"), enfants("ligne")[6])
        glisser(tuile("choix", "Freed"), enfants("ligne")[3])
        for (mot in listOf("hien", "huet", "vill", "u", "senger")) { toucher(tuile("choix", mot)); avancer(64) }
        avancer(4_800)
    }

    /** À droite : les mots se répondent, et le bouton se remplit. */
    @Test
    fun ouerwuertRepondre() {
        val m = ouvrirOuerwuert()
        m.chantier!!.phrase.mots.forEach { tuile("choix", it).performClick(); avancer(64) }
        avancer(4_000)
        // La page remonte comme au doigt, pour montrer la phrase et le bouton.
        val page = jeu.requireView() as ScrollView
        page.scrollTo(0, page.getChildAt(0).height)
        avancer(200)
        filmer("ouerwuert_repondre"); avancer(900)
        toucher(tuile("ligne", "Freed")); avancer(2_000)
        @Suppress("UNCHECKED_CAST")
        fun traduits() = appeler("vuesTraduites") as List<TextView>
        toucher(traduits().first { it.text == "beaucoup" }); avancer(2_000)
        toucher(tuile("ligne", "Aarbecht")); avancer(5_000)
    }

    private companion object { val TRISTE = Regex("krank|schluecht|dout|doud|stierw|stuerw|Krich|Accident", RegexOption.IGNORE_CASE) }
}
