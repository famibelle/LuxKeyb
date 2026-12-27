package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VisiteGuidee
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
 * PLANCHE JETABLE, à ne jamais committer : elle dessine l'onglet
 * « Mäi Lëtzebuergesch » tel qu'il est, pour le juger à l'œil.
 *
 * ./gradlew :app:testDebugUnitTest --tests '*MaquetteOnglet*' -Pplanche=<dossier>
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MaquetteOngletTest {

    private val dossier = File(System.getProperty("planche") ?: "/tmp/planche").apply { mkdirs() }
    private fun avancer(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    @Test
    fun onglet() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit().clear().commit()
        val gagnees = listOf(3, 2, 3, 1, 3, 2, 3, 3, 2, 1, 2)
        val p = ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit()
        gagnees.forEachIndexed { i, e -> p.putInt("n_${i + 1}", e) }
        p.commit()

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val onglet = SettingsActivity.StatsFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, onglet, "stats").commitNow()
        avancer(1_500)

        val decor = activite.window.decorView
        val b = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        decor.draw(Canvas(b))
        File(dossier, "onglet.png").outputStream().use {
            b.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
