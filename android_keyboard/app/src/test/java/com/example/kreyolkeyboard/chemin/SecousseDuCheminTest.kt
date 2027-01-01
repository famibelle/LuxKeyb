package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VisiteGuidee
import com.example.kreyolkeyboard.chemin.Secousse.Genre
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration
import java.util.Calendar

/**
 * La secousse de la carte du voyage : chaque saison répond à sa manière, rien
 * ne se pose sur un nom de lieu, et tout finit par se calmer.
 *
 * Les planches ne s'écrivent qu'avec `-Pplanche=<dossier>`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SecousseDuCheminTest {

    private val dossier: File? =
        System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val ctx: Context = RuntimeEnvironment.getApplication()

    /** L'écran ouvert : un seul à la fois, chacun pèse des dizaines de Mo. */
    private var ouvert: ActivityController<SettingsActivity>? = null

    private fun refermer() {
        ouvert?.pause()?.stop()?.destroy()
        ouvert = null
    }

    @After
    fun rendreLHeure() {
        refermer()
        Nuit.maintenant = { Calendar.getInstance() }
        Saisons.rafraichir()
    }

    private fun leJour(mois: Int, jour: Int = 15, heure: Int = 12) {
        Nuit.maintenant = {
            Calendar.getInstance().apply {
                set(2027, mois - 1, jour, heure, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
        Saisons.rafraichir()
    }

    private class Scene(val racine: View, val vie: VieDuChemin) {
        val carte: VueChemin get() = vie.carte!!
        val s: Secousse get() = vie.secousse
        fun passer(secondes: Float) = repeat((secondes * 30).toInt()) { vie.avancer(1f / 30f) }
    }

    private fun trouver(v: View): VieDuChemin? {
        if (v is VieDuChemin) return v
        if (v is ViewGroup) for (i in 0 until v.childCount) trouver(v.getChildAt(i))?.let { return it }
        return null
    }

    private fun scene(niveau: Int = 9): Scene {
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        val prefs = ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit().clear()
        for (i in 1..26) prefs.putInt("n_$i", 1 + i % 3)
        prefs.commit()
        refermer()
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup()
            .also { ouvert = it }.get()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, CheminFragment(), "chemin").commitNow()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1_200))
        val fragment = activite.supportFragmentManager.findFragmentByTag("chemin")!!
        aller(niveau)
        return Scene(fragment.requireView(), trouver(fragment.requireView())!!)
    }

    /** Amène l'écran ouvert sur [niveau]. */
    private fun aller(niveau: Int) {
        val fragment = ouvert!!.get().supportFragmentManager.findFragmentByTag("chemin")!!
        for (nom in listOf("choisir", "centrerSur")) {
            fragment.javaClass.getDeclaredMethod(nom, Int::class.java)
                .apply { isAccessible = true }.invoke(fragment, niveau)
        }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(1_500))
    }

    @Test
    fun lePrintempsLacheDesPetalesEtFleuritLeSentier() {
        leJour(4)
        val c = scene()
        c.vie.secouer(1f)
        assertTrue("pas de pétales", c.s.nombre(Genre.PETALE) > 30)
        assertTrue("le sentier ne fleurit pas", c.s.nombreDeFleurs > 10)
        assertEquals("des feuilles d'automne en avril", 0, c.s.nombre(Genre.FEUILLE))
        assertEquals("de la neige en avril", 0, c.carte.nombreDeDeneiges)
    }

    @Test
    fun lEteSortLesMachaonsLeJourEtPasLaNuit() {
        leJour(7)
        val jour = scene()
        jour.vie.secouer(1f)
        assertTrue("pas de machaon", jour.s.nombre(Genre.MACHAON) >= 3)
        assertTrue("pas d'aigrette", jour.s.nombre(Genre.AIGRETTE) > 10)
        leJour(7, heure = 23)
        val nuit = scene()
        nuit.vie.secouer(1f)
        assertEquals("un papillon de jour vole la nuit", 0, nuit.s.nombre(Genre.MACHAON))
        // La lumière part du bas du sentier et arrive en haut ensuite.
        nuit.passer(0.6f)
        assertTrue("le bas ne s'allume pas", nuit.s.vague(0f) > 0.9f)
        assertEquals("le haut s'allume trop tôt", 0f, nuit.s.vague(1f), 0.01f)
        nuit.passer(1.2f)
        assertTrue("le haut ne s'allume pas", nuit.s.vague(1f) > 0.9f)
        nuit.passer(5f)
        assertEquals("la vague ne s'éteint pas", 0f, nuit.s.vague(0f), 0.01f)
    }

    @Test
    fun lAutomneFaitUnTapisQueLaSecousseSouleve() {
        leJour(10)
        val c = scene()
        c.vie.secouer(1f)
        assertTrue("pas de feuilles", c.s.nombre(Genre.FEUILLE) > 60)
        c.passer(5f)
        assertTrue("pas de tapis : ${c.s.auSol}", c.s.auSol > 25)
        c.vie.secouer(1f)
        assertEquals("le tapis ne se soulève pas", 0, c.s.auSol)
    }

    @Test
    fun lHiverFaitTomberLaNeigeQuiRevient() {
        leJour(1)
        val c = scene()
        c.vie.secouer(1f)
        assertTrue("la neige reste sur les arbres", c.carte.nombreDeDeneiges > 20)
        assertTrue("pas de paquets", c.s.nombre(Genre.PAQUET) > 15)
        assertTrue("pas de poudre", c.s.nombre(Genre.FLOCON) > 10)
        c.passer(5f)
        assertTrue("la neige revient trop vite", c.carte.nombreDeDeneiges > 20)
        c.passer(6f)
        assertEquals("la neige n'est pas revenue", 0, c.carte.nombreDeDeneiges)
    }

    /** La ville haute : ses arbres répondent, et rien ne pousse sur ses toits. */
    @Test
    fun laVilleHauteRepondAussi() {
        leJour(4)
        val c = scene(36)
        c.vie.secouer(1f)
        assertTrue("les arbres de la vallée ne lâchent rien", c.s.nombre(Genre.PETALE) > 10)
        c.s.poses().forEach { (x, y) ->
            assertTrue("une fleur sur la ville", !c.carte.surLaVille(x, y, 0f))
            assertTrue("une fleur sur l'eau", !c.carte.surLEau(x, y, 0f))
        }
        c.passer(20f)
        leJour(1)
        c.vie.secouer(1f)
        assertTrue("la neige reste sur les arbres", c.carte.nombreDeDeneiges > 10)
        c.passer(11f)
        assertEquals("la neige n'est pas revenue", 0, c.carte.nombreDeDeneiges)
    }

    /** On penche le téléphone, et les feuilles partent du même côté que la buse. */
    @Test
    fun lesFeuillesSuiventLeVent() {
        leJour(10)
        val c = scene()
        fun milieu(roulis: Float): Double {
            c.passer(20f)
            c.vie.roulis = roulis
            c.passer(1f)
            c.vie.temps = 100f
            c.vie.secouer(1f)
            c.passer(5f)
            return c.s.poses().map { it.first }.average()
        }
        val gauche = milieu(0.42f)
        val droite = milieu(-0.42f)
        assertTrue("le vent n'emporte pas les feuilles : $gauche, $droite", droite > gauche + 60)
    }

    /** Partout, en toute saison, sous une grêle de coups. */
    @Test
    fun rienNeSePoseSurUnNomEtToutSeCalme() {
        // Un seul écran pour les douze cas : la suite entière tourne dans une
        // JVM déjà presque pleine. De jour : à l'heure vraie, ce test échouait
        // le soir, quand l'été n'a plus d'aigrettes.
        leJour(1)
        val c = scene()
        for (mois in intArrayOf(1, 4, 7, 10)) {
            leJour(mois)
            for (niveau in intArrayOf(9, 21, 33, 36)) {
                aller(niveau)
                repeat(12) { c.vie.secouer(1f); c.passer(0.3f) }
                val total = Genre.values().sumOf { c.s.nombre(it) }
                assertTrue("mois $mois, niveau $niveau : $total envols", total in 1..Secousse.PLAFOND)
                repeat(6) {
                    c.passer(0.5f)
                    c.s.poses().forEach { (x, y) ->
                        assertTrue("posé sur un nom, mois $mois", !c.carte.poseSurLaCarte(x, y))
                    }
                }
                c.passer(20f)
                assertTrue("mois $mois, niveau $niveau : rien ne se calme", c.s.calme)
            }
        }
    }

    @Test
    fun animationsCoupeesRienNeBouge() {
        leJour(1)
        Settings.Global.putFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        try {
            val c = scene()
            c.vie.secouer(1f)
            assertTrue("la secousse répond", c.s.calme)
            assertEquals(0, c.carte.nombreDeDeneiges)
        } finally {
            Settings.Global.putFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }
    }

    @Test
    fun planches() {
        val dossier = dossier ?: return
        File(dossier, "secousse").mkdirs()
        for ((mois, nom) in listOf(4 to "printemps", 7 to "ete", 10 to "automne", 1 to "hiver")) {
            for (heure in intArrayOf(12, 23)) {
                leJour(mois, heure = heure)
              for ((niveau, lieu) in listOf(10 to "", 36 to "stad_")) {
                val c = scene(niveau)
                for ((k, attente) in floatArrayOf(0f, 0.8f, 0.8f, 2.4f, 8f).withIndex()) {
                    if (k == 1) c.vie.secouer(1f)
                    c.passer(attente)
                    val b = Bitmap.createBitmap(c.racine.width, c.racine.height, Bitmap.Config.ARGB_8888)
                    c.racine.draw(Canvas(b))
                    val quand = if (heure == 12) "jour" else "nuit"
                    File(dossier, "secousse/$lieu${nom}_${quand}_$k.png")
                        .outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
                }
              }
            }
        }
    }
}
