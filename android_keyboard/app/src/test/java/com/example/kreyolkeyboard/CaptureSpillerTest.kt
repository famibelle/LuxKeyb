package com.example.kreyolkeyboard

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.JeuCarte
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowChoreographer
import java.io.File
import java.time.Duration

/**
 * L'onglet Spiller tel que l'application le dessine, dans les cinq langues,
 * pour la fiche Play (capture 4) et les pages presse du site. Sans la barre
 * d'état du téléphone, que Robolectric ne dessine pas.
 *
 * ./gradlew :app:testDebugUnitTest --tests '*CaptureSpiller*' -Pplanche=<dossier> -PplancheCarnet
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-420dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureSpillerTest {

    /** Le rang de l'onglet, privé dans SettingsActivity. */
    private val ongletSpiller = 1

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val looper = shadowOf(Looper.getMainLooper())

    private fun attendre(ms: Long) = repeat((ms / 16).toInt()) { looper.idleFor(Duration.ofMillis(16)) }

    @Test
    fun francais() = capturer("fr-FR", "fr")

    @Test
    fun luxembourgeois() = capturer("lb", "lb")

    @Test
    fun allemand() = capturer("de-DE", "de")

    @Test
    fun anglais() = capturer("en-US", "en")

    @Test
    fun portugais() = capturer("pt-PT", "pt")

    private fun capturer(nom: String, langue: String) {
        assumeTrue(dossier != null && System.getProperty("planche.carnet") != null)
        RuntimeEnvironment.setQualifiers("+$langue")
        ShadowChoreographer.setPaused(true)
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16))
        val ctx: Context = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true)
            .putBoolean(VisiteGuidee.VISITE_APPLICATION, true).commit()
        Carnet.vider(ctx)
        val mots = ("Haus Brout Mound Blumm Hond Kaz Kuch Bam Sonn Kaffi Waasser Duerf Stad Schoul Buch " +
            "Fënster Dier Dësch Stull Gaart Bësch Musel Kand Mamm Papp Frënd Moien Owend Nuecht Dag").split(" ")
        val jeux = listOf(
            JeuCarte.WUERTSICH, JeuCarte.WUERTMIX, JeuCarte.WUERTRIET, JeuCarte.WUERTLUECK,
            JeuCarte.ZUELWUERT, JeuCarte.KRAIZWUERT, JeuCarte.WUERTPLAZ
        )
        mots.forEachIndexed { i, m -> Carnet.ajouter(ctx, m, jeux[i % jeux.size]) }

        val intent = Intent(ctx, SettingsActivity::class.java)
            .putExtra(SettingsActivity.EXTRA_OPEN_TAB, ongletSpiller)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java, intent).setup().get()
        val decor = activite.window.decorView
        repeat(20) { attendre(160); Thread.sleep(50) }
        val image = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        decor.draw(Canvas(image))
        File(dossier, "spiller/$nom.png").apply { parentFile!!.mkdirs() }.outputStream()
            .use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
