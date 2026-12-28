package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VisiteGuidee
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.cloze.ClozeDifficulty
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
import kotlin.random.Random

/**
 * Un niveau à thème de bout en bout : la fiche « 3 mots du thème Famille »,
 * Wuertlück ouvert en Normal avec cinq questions du thème, la ligne
 * d'objectif qui avance et la pastille « Objectif atteint ! », puis le niveau
 * gagné. Les captures ne s'écrivent qu'avec `-Pplanche=<dossier> -PplancheCarnet`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureCheminThemeTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
        ?.takeIf { System.getProperty("planche.carnet") != null }

    /** Aucun bonus surprise : la pastille de l'objectif reste seule. */
    private class Rien : Random() {
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = until - 1
    }

    private fun capturer(v: View, nom: String) {
        val d = dossier ?: return
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(d, "chemin").mkdirs()
        File(d, "chemin/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun niveauATheme() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        android.provider.Settings.Global.putFloat(ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        Carnet.vider(ctx)
        val prefs = ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit().clear()
        listOf(3, 2, 3, 1, 2).forEachIndexed { i, e -> prefs.putInt("n_${i + 1}", e) }
        prefs.commit()
        val six = Chemin.niveau(6)!!
        assertEquals(6, Chemin.actuel(ctx))
        assertEquals(Chemin.JeuDuChemin.WUERTLUECK, six.jeu)

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        // Le voyage est la page de l'onglet « Mäi Lëtzebuergesch » (76.1.0) :
        // c'est de là qu'on ouvre un niveau, et le jeu s'ouvre dans Spiller.
        val onglet = SettingsActivity.StatsFragment()
        activite.supportFragmentManager.beginTransaction().add(android.R.id.content, onglet, "stats").commitNow()
        val looper = shadowOf(Looper.getMainLooper())
        looper.idleFor(Duration.ofMillis(1_000))
        val decor = activite.window.decorView
        capturer(decor, "3_fiche_theme.png")

        val fiche = onglet.childFragmentManager.fragments
            .filterIsInstance<CheminFragment>().single()
        fiche.javaClass.getDeclaredMethod("jouer").apply { isAccessible = true }.invoke(fiche)
        looper.idleFor(Duration.ofMillis(1_500))
        val hub = activite.supportFragmentManager.fragments
            .filterIsInstance<SettingsActivity.GamesFragment>().first()
        val jeu = hub.childFragmentManager.fragments.single() as SettingsActivity.ClozeFragment
        jeu.hasard = Rien()
        val classe = SettingsActivity.ClozeFragment::class.java
        assertEquals(ClozeDifficulty.NORMALE, classe.getDeclaredMethod("getDifficulty").apply { isAccessible = true }.invoke(jeu))

        @Suppress("UNCHECKED_CAST")
        val manche = classe.getDeclaredMethod("getRound").apply { isAccessible = true }.invoke(jeu) as List<ClozeQuestion>
        val mots = ThemesDuChemin.mots(ctx, six.theme!!)
        assertEquals(Chemin.DANS_LA_MANCHE, manche.count { it.answer.lowercase() in mots })

        val choisir = classe.getDeclaredMethod("onOptionChosen", Int::class.javaPrimitiveType).apply { isAccessible = true }
        val suivante = classe.getDeclaredMethod("goToNextQuestion").apply { isAccessible = true }
        var photo = false
        manche.forEachIndexed { i, q ->
            choisir.invoke(jeu, q.options.indexOf(q.answer))
            looper.idleFor(Duration.ofMillis(200))
            if (!photo && Chemin.avancee(ctx, "wuertlueck")?.atteint == true) {
                capturer(decor, "4_objectif_atteint.png")
                photo = true
            }
            looper.idleFor(Duration.ofMillis(2_500))
            if (i < manche.size - 1) suivante.invoke(jeu)
        }
        assertTrue(photo)
        classe.getDeclaredMethod("compterLaFin").apply { isAccessible = true }.invoke(jeu)
        assertEquals(3, Chemin.etoiles(ctx, 6))
    }
}
