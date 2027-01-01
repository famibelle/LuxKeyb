package com.example.kreyolkeyboard.ouerwuert

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import com.example.kreyolkeyboard.KeyboardPreferences
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VisiteGuidee
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowNetworkCapabilities
import java.io.File
import java.time.Duration

/**
 * Les vrais écrans de l'animation « glisser un mot » de la page Nouveautés.
 * Aucun son n'est demandé : le chargement est simulé. À copier dans les tests
 * de l'appli, paquet `ouerwuert`, le temps du rendu :
 *   ./gradlew testDebugUnitTest --tests '*FilmGlisserTest' -Pplanche=<dossier>
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FilmGlisserTest {

    private val dossier = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it, "glisser") }
    private lateinit var a: SettingsActivity
    private lateinit var jeu: OuerwuertFragment
    private var rang = 0
    private fun avancer(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** Une image, montrée [duree] ms, et le doigt s'il est posé. */
    private fun image(duree: Int, doigt: Pair<Float, Float>? = null) {
        val v = a.window.decorView
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        dossier!!.mkdirs()
        val nom = "%03d_%d".format(rang++, duree)
        File(dossier, "$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        doigt?.let { File(dossier, "$nom.txt").writeText("${it.first.toInt()} ${it.second.toInt()}") }
    }

    private fun appeler(nom: String, vararg x: Any?): Any? = OuerwuertFragment::class.java.declaredMethods
        .first { it.name == nom && it.parameterTypes.size == x.size }.apply { isAccessible = true }.invoke(jeu, *x)

    private fun champ(nom: String): Any? =
        OuerwuertFragment::class.java.getDeclaredField(nom).apply { isAccessible = true }.get(jeu)

    private fun vues(n: String) = (champ(n) as ViewGroup).let { g -> (0 until g.childCount).map { g.getChildAt(it) } }
    private fun tuile(groupe: String, mot: String) =
        vues(groupe).first { it.visibility == View.VISIBLE && (it as? Button)?.text == mot }

    private fun centre(v: View) = IntArray(2).also { v.getLocationInWindow(it) }
        .let { it[0] + v.width / 2f to it[1] + v.height / 2f }

    private fun glisser(v: View, case: Int, pas: Int) {
        val (x, y) = centre(v)
        val (x2, y2) = centre(vues("ligne")[case])
        fun geste(action: Int, rx: Float, ry: Float) = MotionEvent.obtain(0, 0, action, rx, ry, 0)
            .let { a.window.decorView.dispatchTouchEvent(it); it.recycle() }
        geste(MotionEvent.ACTION_DOWN, x, y)
        image(260, x to y)
        for (i in 1..pas) {
            val t = i / pas.toFloat()
            val p = x + (x2 - x) * t to y + (y2 - y) * t
            geste(MotionEvent.ACTION_MOVE, p.first, p.second)
            avancer(16)
            image(if (i == pas) 450 else 70, p)
        }
        geste(MotionEvent.ACTION_UP, x2, y2)
        avancer(500)
    }

    @Test
    fun film() {
        assumeTrue(dossier != null)
        val ctx: Context = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val capacites = ShadowNetworkCapabilities.newInstance()
        shadowOf(capacites).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, capacites)
        a = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        jeu = OuerwuertFragment()
        a.supportFragmentManager.beginTransaction().add(android.R.id.content, jeu, "ouerwuert").commitNow()
        val m = appeler("getMemoire") as OuerwuertFragment.Partie
        val limite = System.currentTimeMillis() + 60_000
        do { avancer(32); Thread.sleep(10) } while (m.enAttente && System.currentTimeMillis() < limite)
        val phrases = OuerwuertData.charger(ctx)
        val p = (1..400).asSequence().flatMap { OuerwuertData.tirer(phrases, m.difficulte) { true } }
            .first { it.mots.joinToString(" ") == PHRASE }
        appeler("commencer", listOf(p) + m.phrases.drop(1))
        avancer(1_500)

        // Le son se charge.
        val bouton = champ("btnEcouter") as View
        image(900); image(260, centre(bouton))
        for (part in listOf(0f, 0.25f, 0.5f, 0.75f, 1f)) {
            appeler("suivreLeChargement", part); avancer(300); image(300)
        }
        appeler("suivreLeChargement", null)
        m.ecoutee = true; appeler("peindreLeSon"); avancer(300)
        image(700)

        // Deux mots posés à l'envers, puis échangés ; le reste suit.
        val mots = p.mots
        glisser(tuile("choix", mots[2]), 1, 6); image(500)
        glisser(tuile("choix", mots[1]), 2, 6); image(700)
        glisser(tuile("ligne", mots[1]), 1, 5); image(900)
        mots.indices.filter { it !in 1..2 }.forEach { glisser(tuile("choix", mots[it]), it, 3); image(200) }
        avancer(2_500)
        assertTrue(m.chantier!!.juste)
        image(2_800)
    }

    private companion object { const val PHRASE = "am Hierscht falen d'Blieder vun de Beem" }
}
