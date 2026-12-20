package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import android.widget.LinearLayout
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.zuelen.Compteur
import com.example.kreyolkeyboard.zuelen.CompteurView
import com.example.kreyolkeyboard.zuelen.ZuelenDifficulty
import com.example.kreyolkeyboard.zuelen.ZuelenQuestion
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
import java.io.File
import java.time.Duration

/**
 * Le compteur mécanique de Zuelwuert, rendu par le vrai code dans un
 * téléphone de 360 × 800 dp : le nombre qui roule, la graphie qui tombe avec
 * sa plaquette « n », la plaquette qui tombe, et le « ? » du niveau
 * difficile. Ne tourne qu'avec `-Pplanche=<dossier> -PplancheCarnet`.
 *
 * Robolectric déroule une animation d'un seul bond : les instants
 * intermédiaires sont posés à la main, pas saisis au vol.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureCompteurTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    private fun avancer(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun capturer(v: View, nom: String) {
        v.measure(
            View.MeasureSpec.makeMeasureSpec(v.width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(v.height, View.MeasureSpec.EXACTLY)
        )
        v.layout(0, 0, v.width, v.height)
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "zuelwuert").mkdirs()
        File(dossier, "zuelwuert/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private val classe = SettingsActivity.ZuelenFragment::class.java
    private fun methode(nom: String, vararg types: Class<*>) =
        classe.getDeclaredMethod(nom, *types).apply { isAccessible = true }
    private fun champ(f: Any, nom: String) =
        classe.getDeclaredField(nom).apply { isAccessible = true }.get(f)

    private fun poserCompteur(c: CompteurView, temps: Float) {
        CompteurView::class.java.getDeclaredField("temps").apply { isAccessible = true }.setFloat(c, temps)
        c.invalidate()
    }

    @Test
    fun compteur() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        Carnet.vider(ctx)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.ZuelenFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "zuelwuert").commitNow()
        avancer(1_500)
        val decor = activite.window.decorView
        val compteur = champ(fragment, "compteur") as CompteurView
        val motTombe = champ(fragment, "motTombe") as LinearLayout

        @Suppress("UNCHECKED_CAST")
        fun manche() = methode("getRound").invoke(fragment) as List<ZuelenQuestion>
        fun index() = methode("getQuestionIndex").invoke(fragment) as Int
        val repondre = methode("onOptionChosen", Int::class.javaPrimitiveType!!)
        val suivante = methode("goToNextQuestion")

        // On avance jusqu'à une question dont la graphie perd son n.
        while (Compteur.morceaux(manche()[index()].nombre).plaquette.isEmpty() && index() + 1 < manche().size) {
            repondre.invoke(fragment, manche()[index()].options.indexOfFirst { it.juste })
            avancer(2_500)
            suivante.invoke(fragment)
            avancer(1_500)
        }
        // On repose la question pour la voir rouler.
        methode("renderQuestion", Boolean::class.javaPrimitiveType!!).invoke(fragment, true)
        val q = manche()[index()]
        poserCompteur(compteur, Compteur.arret(0) * 0.6f)
        capturer(decor, "1_compteur_roule.png")
        // L'unité est fixée, la dizaine tourne encore.
        poserCompteur(compteur, (Compteur.arret(0) + Compteur.arret(1)) / 2f)
        capturer(decor, "1b_unite_fixee.png")
        avancer(1_500)
        capturer(decor, "2_compteur_arrete.png")

        repondre.invoke(fragment, q.options.indexOfFirst { it.juste })
        motTombe.animate().cancel()
        motTombe.alpha = 1f
        motTombe.translationY = 0f
        capturer(decor, "3_mot_avec_plaquette.png")
        val plaquette = (0 until motTombe.childCount).map { motTombe.getChildAt(it) }
            .firstOrNull { (it as? android.widget.TextView)?.text == "n" }
        plaquette?.apply {
            animate().cancel()
            translationY = 18 * resources.displayMetrics.density
            rotation = 20f
            alpha = 0.55f
        }
        capturer(decor, "4_plaquette_tombe.png")
        plaquette?.visibility = View.GONE
        capturer(decor, "5_mot_referme.png")

        // Le niveau difficile : « ? » jusqu'à la réponse.
        classe.getDeclaredMethod("setDifficulty", ZuelenDifficulty::class.java)
            .apply { isAccessible = true }.invoke(fragment, ZuelenDifficulty.DIFFICILE)
        methode("startNewRound").invoke(fragment)
        avancer(1_500)
        capturer(decor, "6_difficile_question.png")
        repondre.invoke(fragment, manche()[index()].options.indexOfFirst { it.juste })
        avancer(2_500)
        capturer(decor, "7_difficile_repondu.png")
        assertTrue(File(dossier, "zuelwuert").listFiles()!!.isNotEmpty())
    }
}
