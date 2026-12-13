package com.example.kreyolkeyboard

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.JeuCarte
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

/**
 * La fiche d'un mot du Wierderbuch, rendue par le vrai code, en entier (on
 * déroule ce qui défile), sur un téléphone et dans le panneau d'une
 * tablette couchée. Ne tourne qu'avec `-Pplanche=<dossier> -PplancheCarnet`,
 * comme les captures du carnet.
 *
 * Les mots : un adjectif riche qu'on a au carnet (le pont « Voir ma carte »),
 * un verbe qu'on n'a pas (la conjugaison, « Où retrouver ce mot »), et des
 * mots pauvres, pour voir les sections disparaître sans laisser de trou.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureWierderbuchTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    private fun attendre(fois: Int = 30) {
        repeat(fois) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(150)
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    /** [v] en entier, sur [largeur] pixels, fond blanc comme la fiche. */
    private fun capturerLongue(v: View, largeur: Int, nom: String) {
        v.measure(
            View.MeasureSpec.makeMeasureSpec(largeur, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        v.layout(0, 0, largeur, v.measuredHeight)
        val b = Bitmap.createBitmap(largeur, v.measuredHeight, Bitmap.Config.ARGB_8888)
        b.eraseColor(0xFFFFFFFF.toInt())
        v.draw(Canvas(b))
        File(dossier, "wierderbuch").mkdirs()
        File(dossier, "wierderbuch/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun fiches() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, android.content.Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        Carnet.vider(ctx)
        Carnet.ajouter(ctx, "gënschteg", JeuCarte.WUERTPLAZ)
        // Un téléphone connecté : sans réseau, les 🔊 pas encore écoutés
        // sont grisés, et ce n'est pas ce que voit la plupart des gens.
        val cm = ctx.getSystemService(android.net.ConnectivityManager::class.java)
        cm.activeNetwork?.let { reseau ->
            val capacites = org.robolectric.shadows.ShadowNetworkCapabilities.newInstance()
            shadowOf(capacites).addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
            shadowOf(cm).setNetworkCapabilities(reseau, capacites)
        }

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.DictionaryFragment()
        activite.supportFragmentManager.beginTransaction().add(fragment, "wierderbuch").commitNow()
        attendre(10)

        val contenu = SettingsActivity.DictionaryFragment::class.java.getDeclaredMethod(
            "contenuFiche", SettingsActivity::class.java,
            TranslationDictionary.Resultat::class.java, android.app.Dialog::class.java
        ).apply { isAccessible = true }

        val mots = (System.getProperty("wierderbuch.mots") ?: "gënschteg,schwätzen,Haus,Dokteraarbecht")
            .split(',').map { it.trim() }.filter { it.isNotEmpty() }
        for (mot in mots) {
            val resultat = TranslationDictionary.fiche(activite, mot)
            for ((largeur, appareil) in listOf(720 to "telephone", 960 to "tablette")) {
                val vue = contenu.invoke(fragment, activite, resultat, null) as ScrollView
                // Hors de toute fenêtre, la vue doit être dans un parent pour
                // que les posts du fil de fond lui reviennent.
                val hote = android.widget.FrameLayout(activite)
                activite.setContentView(hote)
                hote.addView(vue, ViewGroup.LayoutParams(-1, -2))
                attendre()
                val colonne = vue.getChildAt(0)
                capturerLongue(colonne, largeur, "${mot}_$appareil.png")
            }
        }
        assertTrue(File(dossier, "wierderbuch").listFiles()!!.isNotEmpty())
    }
}
