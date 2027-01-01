package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import com.example.kreyolkeyboard.KeyboardPreferences
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VisiteGuidee
import com.example.kreyolkeyboard.ouerwuert.OuerwuertData
import com.example.kreyolkeyboard.ouerwuert.OuerwuertFragment
import com.example.kreyolkeyboard.ouerwuert.Phrase
import com.example.kreyolkeyboard.recompense.Etoiles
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
 * Les vrais écrans de l'animation « le voyage » de la page Nouveautés. Aucun
 * son n'est demandé : l'écoute est simulée. À copier dans les tests de l'appli,
 * paquet `chemin`, le temps du rendu :
 *   ./gradlew testDebugUnitTest --tests '*FilmVoyageTest' -Pplanche=<dossier>
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FilmVoyageTest {

    private val dossier = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it, "voyage") }
    private val ctx: Context get() = RuntimeEnvironment.getApplication()
    private fun avancer(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun capturer(v: View, nom: String, touche: View? = null) {
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        dossier!!.mkdirs()
        File(dossier, "$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val t = touche ?: return
        val p = IntArray(2).also { t.getLocationInWindow(it) }
        File(dossier, "$nom.txt").writeText("${p[0] + t.width / 2} ${p[1] + t.height / 2}")
    }

    private fun Any.appeler(nom: String, vararg a: Any?): Any? = javaClass.declaredMethods
        .first { it.name == nom && it.parameterTypes.size == a.size }.apply { isAccessible = true }.invoke(this, *a)

    private fun Any.champ(nom: String): Any? =
        javaClass.getDeclaredField(nom).apply { isAccessible = true }.get(this)

    private fun preparer(joues: Int) {
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        val e = ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit().clear()
        for (i in 1..joues) e.putInt("n_$i", 2 + i % 2)
        e.commit()
        if (Ciel.ilFaitNuit(ctx)) Ciel.basculer(ctx)
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val capacites = ShadowNetworkCapabilities.newInstance()
        shadowOf(capacites).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, capacites)
    }

    private fun ouvrirLeVoyage(): Pair<SettingsActivity, CheminFragment> {
        val a = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val f = CheminFragment()
        a.supportFragmentManager.beginTransaction().add(android.R.id.content, f, "chemin").commitNow()
        avancer(1_000)
        return a to f
    }

    @Test
    fun a_niveauDeux() {
        assumeTrue(dossier != null)
        preparer(1)
        val (a, _) = ouvrirLeVoyage()
        capturer(a.window.decorView, "1_niveau2")
    }

    @Test
    fun b_niveauSept() {
        assumeTrue(dossier != null)
        preparer(6)
        val (a, f) = ouvrirLeVoyage()
        capturer(a.window.decorView, "2_niveau7", f.champ("bouton") as View)
        f.appeler("jouer")
        avancer(1_500)
        a.supportFragmentManager.beginTransaction().remove(f).commitNow()
        val hub = a.supportFragmentManager.fragments.filterIsInstance<SettingsActivity.GamesFragment>().first()
        val jeu = hub.childFragmentManager.fragments.single() as OuerwuertFragment
        val m = jeu.appeler("getMemoire") as OuerwuertFragment.Partie
        val limite = System.currentTimeMillis() + 60_000
        do { avancer(32); Thread.sleep(10) } while (m.enAttente && System.currentTimeMillis() < limite)
        val toutes = OuerwuertData.tirer(OuerwuertData.charger(ctx), m.difficulte) { true }
        val voulue = PHRASE
        val p: Phrase = (sequenceOf(toutes) + generateSequence {
            OuerwuertData.tirer(OuerwuertData.charger(ctx), m.difficulte) { true } }.take(400))
            .flatten().first { it.mots.joinToString(" ") == voulue }
        jeu.appeler("commencer", listOf(p) + m.phrases.drop(1))
        avancer(1_500)
        val decor = a.window.decorView
        fun vues(n: String) = (jeu.champ(n) as ViewGroup).let { g -> (0 until g.childCount).map { g.getChildAt(it) } }
        capturer(decor, "3_jeu_00", jeu.champ("btnEcouter") as View)
        m.ecoutee = true
        jeu.appeler("peindreLeSon")
        avancer(300)
        p.mots.forEachIndexed { i, mot ->
            val tuile = vues("choix").first { it.visibility == View.VISIBLE && (it as Button).text == mot }
            capturer(decor, "3_jeu_%02d".format(i + 1), tuile)
            tuile.performClick()
            avancer(if (i == p.mots.lastIndex) 2_500 else 400)
        }
        capturer(decor, "4_juste")
    }

    @Test
    fun c_retour() {
        assumeTrue(dossier != null)
        preparer(6)
        // Sans animation, la pastille du niveau réussi se pose tout de suite.
        android.provider.Settings.Global.putFloat(
            ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f
        )
        Chemin.lancer(ctx, 7)
        Etoiles.noter(ctx, Chemin.niveau(7)!!.cle, 3)
        Chemin.quitter(ctx)
        val a = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        a.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, CheminFragment(), "chemin").commitNow()
        avancer(400)
        capturer(a.window.decorView, "5_reussi")
        avancer(4_000)
        capturer(a.window.decorView, "6_niveau8")
    }

    private companion object { const val PHRASE = "am Hierscht falen d'Blieder vun de Beem" }
}
