package com.example.kreyolkeyboard

import android.app.Dialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ScrollView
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
 * La scène du Wierderbuch de la vidéo de promotion, rendue par le vrai code :
 * une image par lettre de « gromperekich », puis la fiche en entier, avec sa
 * croix. Voir `LuxKeybPlayStore/graphics/video/README.md`.
 *
 * ./gradlew :app:testDebugUnitTest --tests '*CapturePromo*' -Pplanche=<dossier> -PplancheCarnet
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CapturePromoWierderbuchTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun attendre(fois: Int) {
        repeat(fois) {
            shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(100))
            Thread.sleep(100)
        }
    }

    private fun ecrire(v: View, nom: String) {
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        b.eraseColor(0xFFFFFFFF.toInt())
        v.draw(Canvas(b))
        File(dossier!!, nom).outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun rechercheEtFiche() {
        assumeTrue(dossier != null && System.getProperty("planche.carnet") != null)
        System.getProperty("planche.langue")?.let { RuntimeEnvironment.setQualifiers("+$it") }
        dossier!!.mkdirs()
        val ctx = RuntimeEnvironment.getApplication()
        // Les visites guidées poseraient leur bulle par-dessus l'écran.
        ctx.getSharedPreferences(VisiteGuidee.PREFS, android.content.Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true)
            .putBoolean(VisiteGuidee.VISITE_APPLICATION, true).commit()
        val cm = ctx.getSystemService(android.net.ConnectivityManager::class.java)
        cm.activeNetwork?.let { reseau ->
            val capacites = org.robolectric.shadows.ShadowNetworkCapabilities.newInstance()
            shadowOf(capacites).addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
            shadowOf(cm).setNetworkCapabilities(reseau, capacites)
        }

        val intent = Intent(ctx, SettingsActivity::class.java).putExtra(SettingsActivity.EXTRA_OPEN_TAB, 2)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java, intent).setup().get()
        attendre(40)
        val decor = activite.window.decorView
        val champ = decor.findViewById<EditText>(R.id.recherche_wierderbuch)
        ecrire(decor, "recherche_00.png")
        val mot = "gromperekich"
        for (n in 1..mot.length) {
            champ.setText(mot.take(n))
            champ.setSelection(n)
            attendre(5)
            ecrire(decor, "recherche_%02d.png".format(n))
        }

        val fragment = activite.supportFragmentManager.fragments
            .filterIsInstance<SettingsActivity.DictionaryFragment>().first()
        val contenu = SettingsActivity.DictionaryFragment::class.java.getDeclaredMethod(
            "contenuFiche", SettingsActivity::class.java,
            TranslationDictionary.Resultat::class.java, Dialog::class.java
        ).apply { isAccessible = true }
        val resultat = TranslationDictionary.fiche(activite, "Gromperekichelchen")
        val vue = contenu.invoke(fragment, activite, resultat, Dialog(activite)) as View
        val largeur = decor.width
        val hote = FrameLayout(activite)
        activite.setContentView(hote)
        hote.addView(vue, ViewGroup.LayoutParams(-1, -2))
        attendre(30)
        // Tout ce qui défile, déroulé ; la croix reste en haut.
        val defile = vue as? ScrollView
            ?: (vue as ViewGroup).let { g -> (0 until g.childCount).map { g.getChildAt(it) }.filterIsInstance<ScrollView>().first() }
        val colonne = defile.getChildAt(0)
        colonne.measure(
            View.MeasureSpec.makeMeasureSpec(largeur, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        colonne.layout(0, 0, largeur, colonne.measuredHeight)
        ecrire(vue, "fiche_ecran.png")
        ecrire(colonne, "fiche.png")
        assertTrue(File(dossier, "fiche.png").length() > 0)
    }
}
