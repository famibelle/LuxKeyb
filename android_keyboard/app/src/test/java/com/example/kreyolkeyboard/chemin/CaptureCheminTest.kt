package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VisiteGuidee
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.recompense.Etoiles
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

/**
 * Le chemin des niveaux de bout en bout, dans le vrai hub : la bannière, le
 * chemin, « Jouer » qui ouvre le jeu du niveau à sa difficulté, les étoiles
 * de la partie qui vont au niveau, et le retour au chemin. Les captures ne
 * s'écrivent qu'avec `-Pplanche=<dossier> -PplancheCarnet` ; le parcours,
 * lui, est vérifié à chaque fois.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureCheminTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
        ?.takeIf { System.getProperty("planche.carnet") != null }

    private fun avancer(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun capturer(v: View, nom: String) {
        val d = dossier ?: return
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(d, "chemin").mkdirs()
        File(d, "chemin/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun appeler(objet: Any, nom: String) =
        objet.javaClass.getDeclaredMethod(nom).apply { isAccessible = true }.invoke(objet)

    @Test
    fun parcours() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit().clear().commit()
        // Onze niveaux déjà joués : on en est au douzième.
        val gagnees = listOf(3, 2, 3, 1, 3, 2, 3, 3, 2, 1, 2)
        val prefsChemin = ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit()
        gagnees.forEachIndexed { i, e -> prefsChemin.putInt("n_${i + 1}", e) }
        prefsChemin.commit()
        assertEquals(12, Chemin.actuel(ctx))

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val hub = SettingsActivity.GamesFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, hub, "hub").commitNow()
        avancer(500)
        val decor = activite.window.decorView
        capturer(decor, "1_hub.png")

        // La bannière ouvre le chemin.
        val chemin = hub.javaClass.getDeclaredField("chemin").apply { isAccessible = true }.get(hub)
        hub.javaClass.declaredMethods.first { it.name == "ouvrirLeJeu" && it.parameterCount == 2 }
            .apply { isAccessible = true }
            .invoke(hub, chemin, CheminFragment())
        avancer(800)
        val vueChemin = hub.childFragmentManager.fragments.single() as CheminFragment
        capturer(decor, "2_chemin.png")

        // Un niveau de Kräizwuert, lancé depuis le chemin.
        val niveau = Chemin.NIVEAUX.first {
            it.jeu == Chemin.JeuDuChemin.KRAIZWUERT && it.numero <= 12
        }
        vueChemin.javaClass.getDeclaredMethod("choisir", Int::class.java).apply { isAccessible = true }
            .invoke(vueChemin, niveau.numero)
        appeler(vueChemin, "jouer")
        avancer(1_500)
        val jeu = hub.childFragmentManager.fragments.single()
        assertTrue(jeu is SettingsActivity.CrosswordFragment)
        val difficulte = jeu.javaClass.getDeclaredMethod("getDifficulte").apply { isAccessible = true }
            .invoke(jeu) as CrosswordDifficulty
        assertEquals(niveau.palier.ordinal + 1, difficulte.level)

        // La partie note trois étoiles : elles vont au niveau.
        Etoiles.noter(ctx, niveau.cle, 3)
        assertEquals(3, Chemin.etoiles(ctx, niveau.numero))

        // Le retour ramène au chemin, et le niveau n'est plus en cours.
        appeler(hub, "fermerLeJeu")
        avancer(800)
        assertTrue(hub.childFragmentManager.fragments.single() is CheminFragment)
        assertEquals(null, Chemin.enCours(ctx))
        // Puis au choix des jeux.
        appeler(hub, "fermerLeJeu")
        avancer(300)
        assertTrue(hub.childFragmentManager.fragments.isEmpty())
    }
}
