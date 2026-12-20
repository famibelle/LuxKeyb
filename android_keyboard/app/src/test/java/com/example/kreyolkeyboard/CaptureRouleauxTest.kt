package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import android.widget.EditText
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.wuertriet.RouleauView
import com.example.kreyolkeyboard.wuertriet.WuertrietData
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
 * Les rouleaux de Wuertriet, rendus par le vrai code dans un téléphone de
 * 360 × 800 dp : un essai en plein tour, le même arrêté, puis le mot trouvé.
 * Ne tourne qu'avec `-Pplanche=<dossier> -PplancheCarnet`, comme les autres
 * captures.
 *
 * Robolectric déroule une animation d'un seul bond : l'instant « en plein
 * tour » est donc posé à la main (deux rouleaux arrêtés, un à mi-lettre, deux
 * qui tournent encore), pas saisi au vol.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureRouleauxTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    private fun avancer(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun capturer(v: View, nom: String) {
        // Une rangée vient d'être redessinée : sans cette mise en page, elle
        // serait photographiée avant d'avoir une taille.
        v.measure(
            View.MeasureSpec.makeMeasureSpec(v.width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(v.height, View.MeasureSpec.EXACTLY)
        )
        v.layout(0, 0, v.width, v.height)
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "wuertriet").mkdirs()
        File(dossier, "wuertriet/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun champ(nom: String) = SettingsActivity.WuertrietFragment::class.java
        .getDeclaredField(nom).apply { isAccessible = true }

    /**
     * Pose un rouleau à [position] (en lettres de sa bande), arrêté ou non,
     * sans toucher à son animation : celle-ci continue et finira la partie.
     */
    private fun poser(rouleau: RouleauView, position: Float, arrete: Boolean = false) {
        RouleauView::class.java.getDeclaredField("position").apply { isAccessible = true }
            .setFloat(rouleau, position)
        RouleauView::class.java.getDeclaredField("arrete").apply { isAccessible = true }
            .setBoolean(rouleau, arrete)
        rouleau.invalidate()
    }

    @Test
    fun rouleaux() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        Carnet.vider(ctx)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = SettingsActivity.WuertrietFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "wuertriet").commitNow()
        avancer(1_500)

        val cible = SettingsActivity.WuertrietFragment::class.java
            .getDeclaredMethod("getTargetWord").apply { isAccessible = true }
            .invoke(fragment) as String
        val saisie = champ("editGuess").get(fragment) as EditText
        val valider = SettingsActivity.WuertrietFragment::class.java
            .getDeclaredMethod("submitGuess").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        val rouleaux = champ("rouleaux").get(fragment) as MutableList<RouleauView>
        val decor = activite.window.decorView

        // Un premier essai qui n'est pas le mot.
        var essai = WuertrietData.pickRandomWord(activite)
        while (essai == cible) essai = WuertrietData.pickRandomWord(activite)
        saisie.setText(essai)
        valider.invoke(fragment)
        rouleaux.forEachIndexed { i, r ->
            when {
                i < 2 -> poser(r, 99f, arrete = true)
                i == 2 -> poser(r, 4.5f)
                else -> poser(r, 3.3f + i)
            }
        }
        capturer(decor, "1_en_plein_tour.png")
        avancer(1_500)
        capturer(decor, "2_essai_arrete.png")

        // Puis le mot.
        saisie.setText(cible)
        valider.invoke(fragment)
        rouleaux.forEachIndexed { i, r -> if (i < 3) poser(r, 99f, arrete = true) else poser(r, 2.6f + i) }
        capturer(decor, "3_mot_en_plein_tour.png")
        avancer(1_300)
        capturer(decor, "4_mot_trouve.png")
        assertTrue(File(dossier, "wuertriet").listFiles()!!.isNotEmpty())
    }
}
