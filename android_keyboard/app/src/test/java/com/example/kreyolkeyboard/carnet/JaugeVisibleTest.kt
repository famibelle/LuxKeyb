package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import com.example.kreyolkeyboard.KeyboardPreferences
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.VisiteGuidee
import com.example.kreyolkeyboard.fuedem.FuedemFragment
import com.example.kreyolkeyboard.recompense.JaugeRare
import com.example.kreyolkeyboard.recompense.PetitTube
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * La jauge des cartes rares se voit (81.2.0) : un petit tube dans l'en-tête de
 * chaque jeu, et la grande qui éclate quand la carte gagnée en sort. Avec
 * `-Pplanche=<dossier>`, les écrans sont gardés en images.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
class JaugeVisibleTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    @Before
    fun preparer() {
        ctx.getSharedPreferences("jauge_rare", Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit().putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
    }

    private fun tous(v: View): List<View> = listOf(v) +
        ((v as? ViewGroup)?.let { g -> (0 until g.childCount).flatMap { tous(g.getChildAt(it)) } } ?: emptyList())

    private fun avancer(ms: Long) = Shadows.shadowOf(Looper.getMainLooper()).idleFor(ms, TimeUnit.MILLISECONDS)

    private fun garder(v: View, nom: String) {
        val dossier = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it, "jauge812") } ?: return
        dossier.mkdirs()
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun chaqueJeuMontreSaJauge(langue: String) {
        val jeux: Map<String, () -> Fragment> = linkedMapOf(
            "wuertsich" to { SettingsActivity.WordSearchFragment() }, "wuertmix" to { SettingsActivity.WordScrambleFragment() },
            "wuertriet" to { SettingsActivity.WuertrietFragment() }, "wuertluck" to { SettingsActivity.ClozeFragment() },
            "zuelwuert" to { SettingsActivity.ZuelenFragment() }, "kraizwuert" to { SettingsActivity.CrosswordFragment() },
            "wuertplaz" to { SettingsActivity.ChasseCroiseFragment() }, "fuedem" to { FuedemFragment() },
            "ouerwuert" to { com.example.kreyolkeyboard.ouerwuert.OuerwuertFragment() }
        )
        JaugeRare.ajouter(ctx, 5)
        // Un carnet bien garni : la puce est au plus large.
        Carnet.vider(ctx)
        com.example.kreyolkeyboard.carnet.Vivier.formes(ctx).take(320).forEach { Carnet.ajouter(ctx, it, JeuCarte.FUEDEM) }
        val coupes = ArrayList<String>()
        for ((nom, jeu) in jeux) {
            val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
            activite.supportFragmentManager.beginTransaction().add(android.R.id.content, jeu(), "jeu").commitNow()
            avancer(1_500)
            val racine = activite.supportFragmentManager.findFragmentByTag("jeu")!!.requireView()
            val tubes = tous(racine).filterIsInstance<PetitTube>()
            assertEquals("$nom : une jauge dans l'en-tête", 1, tubes.size)
            val enTete = tubes.single().parent as ViewGroup
            val titre = (0 until enTete.childCount).map { enTete.getChildAt(it) }.filterIsInstance<TextView>().first()
            if (titre.layout.getEllipsisCount(0) > 0) coupes += "$nom (${titre.text})"
            garder(activite.window.decorView, "jeu_${langue}_$nom")
            activite.finish()
        }
        assertEquals("aucun nom de jeu coupé", emptyList<String>(), coupes)
    }

    @Test fun lesNeufJeux() = chaqueJeuMontreSaJauge("fr")
    @Test @Config(qualifiers = "de-w360dp-h800dp-xhdpi") fun lesNeufJeuxEnAllemand() = chaqueJeuMontreSaJauge("de")

    @Test
    fun lePetitTubeSuitLaJaugeSansQuitterLaPartie() {
        val activite = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val tube = PetitTube(activite)
        activite.setContentView(tube)
        avancer(100)
        val avant = tube.contentDescription.toString()
        JaugeRare.ajouter(activite, 3)
        avancer(1_200)
        assertNotEquals(avant, tube.contentDescription.toString())
        assertEquals(JaugeRare.texteNu(activite), tube.contentDescription.toString())
        assertTrue("le 💎 ne se lit pas", "💎" !in tube.contentDescription)
    }

    /** Le bilan montre le même tube, et dit ce qui manque. */
    @Test
    fun leBilanMontreLaJauge() {
        JaugeRare.ajouter(ctx, 8)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val bilan = BilanPartie.montrer(
            activite, activite.getString(R.string.sa_partie_terminee),
            activite.getString(R.string.sa_score_final_mots_reussis, 240, 3, 5), 3, 5, emptyList()
        ) {}
        avancer(3_000)
        val racine = bilan.window!!.decorView
        assertEquals(1, vues<PetitTube>(racine).size)
        assertTrue(JaugeRare.texteNu(ctx) in vues<TextView>(racine).map { it.text.toString() })
        garder(racine, "bilan")
    }

    /** Une pochette d'une carte, puis celle que la jauge devait. */
    private fun pochette(mot: String, palier: Rarete?, animations: Boolean): ViewGroup {
        Carnet.vider(ctx); Carnet.preparer(ctx); TranslationDictionary.charger(ctx)
        for (m in listOf("Haus", mot)) Carnet.ajouter(ctx, m, JeuCarte.FUEDEM)
        val cartes = Carnet.cartes(ctx).associate { it.forme to CarteCarnet.contenu(ctx, it) }
        val activite = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val hote = activite.findViewById<ViewGroup>(android.R.id.content)
        Booster.ouvrir(
            hote, JeuCarte.FUEDEM, listOf(cartes.getValue("Haus")), setOf("Haus"), animations,
            surprise = cartes.getValue(mot), palierGagne = palier, surCarnet = {}, surFin = {}
        )!!.performClick()
        return hote
    }

    private inline fun <reified T> vues(v: View) = tous(v).filterIsInstance<T>()

    @Test
    fun unToucherPasseLaJaugeEtMontreLaCarte() {
        // Animations coupées : la scène attend, posée, et rien ne bouge.
        val hote = pochette("Monolog", Rarete.RARE, animations = false)
        assertEquals(1, vues<SceneJauge>(hote).size)
        val textes = vues<TextView>(hote).map { it.text.toString() }
        assertTrue(textes.toString(), ctx.getString(R.string.jauge_gagne_rare) in textes)
        assertTrue("★ " + ctx.getString(R.string.pochette_grace_a_la_jauge) in textes)
        hote.getChildAt(hote.childCount - 1).performClick()
        assertEquals(0, vues<SceneJauge>(hote).size)
        assertEquals("la carte, pas le bilan", 1, vues<CarteOrnee>(hote).filter { it.isShown }.size)
    }

    @Test
    fun uneSurpriseOrdinaireNaPasDeJauge() {
        assertEquals(0, vues<SceneJauge>(pochette("Monolog", null, animations = false)).size)
    }

    @Test
    fun laCarteSortDeLaJaugePuisSeRetourne() {
        for ((mot, palier) in listOf("Monolog" to Rarete.RARE, "Skrupel" to Rarete.TRES_RARE)) {
            var passee = 0
            val activite = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
            val scene = SceneJauge(activite, JeuCarte.FUEDEM, palier) { passee++ }
            activite.setContentView(scene)
            scene.setBackgroundColor(0xFF15181C.toInt())
            avancer(100)
            val eclat = scene.instantEclat
            for ((i, t) in listOf(300L, 700L, eclat - 60, eclat + 160, eclat + 600, eclat + 1900, scene.duree - 120).withIndex()) {
                scene.poser(t)
                garder(scene, "scene_${palier.ordinal}_$i")
            }
            scene.passer(); scene.passer()
            assertEquals("une seule fois", 1, passee)

            val hote = pochette(mot, palier, animations = true)
            // Le paysage se peint sur un autre fil : la carte l'attend pour tourner.
            repeat(40) { Thread.sleep(50); avancer(400) }
            assertEquals(0, vues<SceneJauge>(hote).size)
            assertEquals("pas de seconde jauge", 0, vues<Jauge>(hote).filter { it.isShown && it.alpha > 0f }.size)
            garder(hote, "carte_${palier.ordinal}")
            assertTrue("la carte s'est retournée", vues<CarteOrnee>(hote).any { it.isShown })
        }
    }
}
