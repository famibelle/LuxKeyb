package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VisiteGuidee
import com.example.kreyolkeyboard.carnet.Sensations
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.ouerwuert.OuerwuertFragment
import com.example.kreyolkeyboard.recompense.Etoiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
 * Le voyage de bout en bout : l'onglet « Mäi Lëtzebuergesch » qui le porte
 * (76.1.0), « Jouer » qui demande le jeu du niveau dans Spiller, le jeu qui
 * s'y ouvre à la difficulté du palier, les étoiles de la partie qui vont au
 * niveau, et le retour qui ramène à l'onglet. Les captures ne s'écrivent
 * qu'avec `-Pplanche=<dossier> -PplancheCarnet` ; le parcours, lui, est
 * vérifié à chaque fois.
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

    /** Ouerwuert au douzième niveau, en normal : pas la difficulté qu'il prend seul. */
    @Test
    fun parcours() = parcourir(12, "1_onglet.png") { jeu ->
        assertTrue(jeu is OuerwuertFragment)
        (appeler(appeler(jeu, "getMemoire")!!, "getDifficulte") as CrosswordDifficulty).level
    }

    @Test
    fun parcoursDeKraizwuert() = parcourir(30, "1_onglet_kraizwuert.png") { jeu ->
        assertTrue(jeu is SettingsActivity.CrosswordFragment)
        (appeler(jeu, "getDifficulte") as CrosswordDifficulty).level
    }

    /** Joue le niveau [numero] depuis le voyage ; [difficulteDe] vérifie le jeu et rend sa difficulté. */
    private fun parcourir(numero: Int, image: String, difficulteDe: (Any) -> Int) {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit().clear().commit()
        // Les niveaux d'avant sont joués : on en est à celui-ci.
        val gagnees = List(numero - 1) { 1 + it % 3 }
        val prefsChemin = ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit()
        gagnees.forEachIndexed { i, e -> prefsChemin.putInt("n_${i + 1}", e) }
        prefsChemin.commit()
        assertEquals(numero, Chemin.actuel(ctx))

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        // Le voyage est la page de « Mäi Lëtzebuergesch », sans rien
        // au-dessus : c'est cet onglet qui le porte, plus le hub des jeux.
        val onglet = SettingsActivity.StatsFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, onglet, "stats").commitNow()
        avancer(1_000)
        val decor = activite.window.decorView
        val vueChemin = onglet.childFragmentManager.fragments
            .filterIsInstance<CheminFragment>().single()
        capturer(decor, image)

        // Le niveau, lancé depuis le voyage : il demande son jeu dans
        // Spiller, et le retour est fléché vers cet onglet.
        val niveau = Chemin.niveau(numero)!!
        vueChemin.javaClass.getDeclaredMethod("choisir", Int::class.java).apply { isAccessible = true }
            .invoke(vueChemin, niveau.numero)
        appeler(vueChemin, "jouer")
        // La demande se lit tout de suite : dès que l'onglet Spiller paraît,
        // son hub la consomme pour ouvrir le jeu.
        assertEquals(niveau.jeu.nom, activite.jeuDemande)
        assertEquals(SettingsActivity.TAB_STATS, activite.ongletDOrigine)
        avancer(1_500)

        // Le hub est celui que le pager a réveillé : en ajouter un second à la
        // main ne trouverait plus de demande à honorer.
        val hub = activite.supportFragmentManager.fragments
            .filterIsInstance<SettingsActivity.GamesFragment>().first()
        val jeu = hub.childFragmentManager.fragments.single()
        assertEquals(niveau.palier.ordinal + 1, difficulteDe(jeu))

        // La partie note trois étoiles : elles vont au niveau.
        Etoiles.noter(ctx, niveau.cle, 3)
        assertEquals(3, Chemin.etoiles(ctx, niveau.numero))

        // Le retour clôt le niveau et rend la main à l'onglet d'origine.
        appeler(hub, "fermerLeJeu")
        avancer(800)
        assertTrue(hub.childFragmentManager.fragments.isEmpty())
        assertEquals(null, Chemin.enCours(ctx))
        assertNull(activite.ongletDOrigine)
    }

    /**
     * Le retour d'une partie qui a fait gagner le chemin (67.0.0) : une note
     * par étoile gagnée, puis un palier (niveau franchi) ou un grand moment
     * (région ouverte), avec sa pastille. Une seule fois : le gain est lu.
     */
    private fun feter(numero: Int, etoiles: Int, nom: String): List<Sensations.Geste> {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        android.provider.Settings.Global.putFloat(
            ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f
        )
        val prefs = ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit().clear()
        (1 until numero).forEach { prefs.putInt("n_$it", 2) }
        prefs.commit()
        val niveau = Chemin.niveau(numero)!!
        Chemin.lancer(ctx, numero)
        if (niveau.theme != null) Chemin.themeDemande(ctx, niveau.jeu.prefixe)!!
            .take(Chemin.OBJECTIF).forEach { Chemin.motTrouve(ctx, niveau.jeu.prefixe, it) }
        Etoiles.noter(ctx, niveau.cle, etoiles)
        Chemin.quitter(ctx)

        val journal = mutableListOf<Sensations.Geste>()
        Sensations.oublierRafale()
        Sensations.journal = journal
        try {
            val controleur = Robolectric.buildActivity(SettingsActivity::class.java).setup()
            val activite = controleur.get()
            activite.supportFragmentManager.beginTransaction()
                .add(android.R.id.content, CheminFragment(), "chemin").commitNow()
            avancer(400)
            capturer(activite.window.decorView, nom)
            avancer(3_000)
            assertNull("le gain ne se fête qu'une fois", Chemin.prendreGain(ctx))
            controleur.pause().stop().destroy()
            return journal.toList()
        } finally {
            Sensations.journal = null
            Sensations.oublierRafale()
        }
    }

    @Test
    fun niveauReussi() {
        val gestes = feter(2, 2, "3_niveau_reussi.png")
        assertEquals(
            listOf(Sensations.Geste.ETOILE, Sensations.Geste.ETOILE, Sensations.Geste.PALIER),
            gestes
        )
    }

    @Test
    fun nouvelleRegion() {
        val gestes = feter(Chemin.PAR_MONDE, 3, "4_nouvelle_region.png")
        assertEquals(3, gestes.count { it == Sensations.Geste.ETOILE })
        assertEquals(Sensations.Geste.GRAND_MOMENT, gestes.last())
    }
}
