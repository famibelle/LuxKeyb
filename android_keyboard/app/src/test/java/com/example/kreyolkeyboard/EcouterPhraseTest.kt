package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.ConnectivityManager
import android.os.Looper
import android.view.View
import android.widget.Button
import com.example.kreyolkeyboard.carnet.CacheSons
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.FicheComplete
import com.example.kreyolkeyboard.cloze.ClozeDifficulty
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import com.example.kreyolkeyboard.recompense.Combo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowMediaPlayer
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.time.Duration

/**
 * Le 🔊 de Wuertlück : écouter la phrase pendant qu'on cherche ramène le mot
 * à 1 point ; après la réponse, l'écoute est libre ; et une écoute qui n'a pas
 * eu lieu, faute de réseau, ne coûte rien.
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EcouterPhraseTest {

    private val classe = SettingsActivity.ClozeFragment::class.java
    private val looper = shadowOf(Looper.getMainLooper())
    private val son = "d3b86cb6edf30f131536a26c3f228bc4"
    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private val question = ClozeQuestion(
        "Dee Klenge kënnt ëmmer bei mech schmieren, fir e Stéck ___ ze kréien.", "Schockela",
        listOf("Kamillentéi", "Schockela", "Buedem", "Aarbechter"), ClozeDifficulty.FACILE, "LOD",
        mapOf("fr" to "Le petit vient toujours me flatter pour avoir un morceau de chocolat."), son
    )

    /** Ne tire jamais de bonus surprise. */
    private class Rien : kotlin.random.Random() {
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = until - 1
    }

    private fun <T> champ(f: SettingsActivity.ClozeFragment, nom: String): T {
        @Suppress("UNCHECKED_CAST")
        return classe.getDeclaredField(nom).apply { isAccessible = true }.get(f) as T
    }

    private fun memoire(f: SettingsActivity.ClozeFragment) =
        classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }.invoke(f) as SettingsActivity.ClozeFragment.Partie

    private fun rendre(f: SettingsActivity.ClozeFragment) {
        classe.getDeclaredMethod("renderQuestion").apply { isAccessible = true }.invoke(f)
        looper.idleFor(Duration.ofMillis(100))
    }

    private fun ouvrir(connecte: Boolean, garde: Boolean, q: ClozeQuestion = question): SettingsActivity.ClozeFragment {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        Carnet.vider(ctx)
        KeyboardPreferences.setSonsCartes(ctx, false)
        val cm = ctx.getSystemService(ConnectivityManager::class.java)
        if (connecte) shadowOf(cm.getNetworkCapabilities(cm.activeNetwork))
            .addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
        else shadowOf(cm).setDefaultNetworkActive(false).also { shadowOf(cm).setActiveNetworkInfo(null) }
        CacheSons.dossier(ctx).deleteRecursively()
        if (garde) {
            val f = File(CacheSons.dossier(ctx).apply { mkdirs() }, CacheSons.nom(FicheComplete.adresseSonExemple(son)))
            f.writeBytes(ByteArray(100))
            ShadowMediaPlayer.addMediaInfo(DataSource.toDataSource(f.path), ShadowMediaPlayer.MediaInfo(3_000, 10))
        }
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val f = SettingsActivity.ClozeFragment()
        f.hasard = Rien()
        activite.supportFragmentManager.beginTransaction().add(android.R.id.content, f, "wuertlueck").commitNow()
        looper.idleFor(Duration.ofMillis(1_500))
        memoire(f).round = listOf(q, q.copy())
        rendre(f)
        return f
    }

    private fun aide(f: SettingsActivity.ClozeFragment) = champ<Button>(f, "btnEcouter")
    private fun libre(f: SettingsActivity.ClozeFragment) = champ<Button>(f, "btnEcouterPause")

    private fun toucher(b: Button) { b.performClick(); looper.idleFor(Duration.ofMillis(200)) }

    private fun repondre(f: SettingsActivity.ClozeFragment, mot: String = "Schockela") {
        classe.getDeclaredMethod("onOptionChosen", Int::class.javaPrimitiveType).apply { isAccessible = true }
            .invoke(f, question.options.indexOf(mot))
        looper.idleFor(Duration.ofMillis(900))
    }

    private fun capturer(f: SettingsActivity.ClozeFragment, nom: String) {
        if (dossier == null || System.getProperty("planche.carnet") == null) return
        val v = f.requireActivity().window.decorView
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "ecouter").mkdirs()
        File(dossier, "ecouter/$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun ecouterRameneLeMotAUnPointEtGardeLaSerie() {
        val f = ouvrir(connecte = true, garde = true)
        memoire(f).combo = Combo.Etat(serie = 4, points = 8)
        rendre(f)
        assertTrue(aide(f).text.toString(), aide(f).text.contains("le mot vaudra"))
        assertEquals("le 🔊 libre attend la réponse", View.GONE, libre(f).visibility)
        capturer(f, "0_prix")
        toucher(aide(f))
        assertTrue(memoire(f).ecoute)
        assertTrue(aide(f).text.contains("Réécouter"))
        toucher(aide(f))
        capturer(f, "1_ecoutee")
        repondre(f)
        // Sans l'écoute : 5e d'affilée, 3 points, et la jauge pleine donnait une carte.
        assertEquals(Combo.Etat(serie = 4, points = 9), memoire(f).combo)
        assertEquals(1, memoire(f).score)
        assertEquals("la carte du mot, et elle seule", listOf("Schockela"), memoire(f).gagnes)
        assertFalse("un mot de 9 lettres ne donne pas le joker", memoire(f).joker)
        assertEquals(View.GONE, aide(f).visibility)
        assertEquals(View.VISIBLE, libre(f).visibility)
        capturer(f, "2_apres")
    }

    @Test
    fun apresLaReponseLEcouteEstLibreEtArreteLeTemps() {
        val f = ouvrir(connecte = true, garde = true)
        repondre(f)
        val points = memoire(f).combo
        assertFalse(memoire(f).tempsArrete)
        toucher(libre(f))
        assertTrue(memoire(f).tempsArrete)
        assertFalse(memoire(f).ecoute)
        assertEquals(points, memoire(f).combo)
        looper.idleFor(Duration.ofSeconds(30))
        assertEquals("la phrase attend", 0, memoire(f).questionIndex)
    }

    @Test
    fun sansReseauLeBoutonLeDitEtNeCouteRien() {
        val f = ouvrir(connecte = false, garde = false)
        assertTrue(aide(f).text.toString(), aide(f).text.contains("connexion nécessaire"))
        capturer(f, "3_hors_ligne")
        toucher(aide(f))
        assertFalse(memoire(f).ecoute)
        repondre(f)
        assertEquals(1, memoire(f).combo.serie)
        capturer(f, "4_hors_ligne_apres")
    }

    @Test
    fun unePhraseDejaEcouteeSeReecouteSansReseau() {
        val f = ouvrir(connecte = false, garde = true)
        assertTrue(aide(f).text.contains("le mot vaudra"))
        toucher(aide(f))
        assertTrue(memoire(f).ecoute)
    }

    @Test
    fun leBoutonSuitLeReseauQuiRevient() {
        val f = ouvrir(connecte = false, garde = false)
        val cm = shadowOf(f.requireContext().getSystemService(ConnectivityManager::class.java))
        cm.networkCallbacks.forEach { it.onAvailable(org.robolectric.shadows.ShadowNetwork.newInstance(7)) }
        looper.idle()
        assertTrue(aide(f).text.contains("le mot vaudra"))
        cm.networkCallbacks.forEach { it.onLost(org.robolectric.shadows.ShadowNetwork.newInstance(7)) }
        looper.idle()
        assertTrue(aide(f).text.contains("connexion nécessaire"))
    }

    @Test
    fun apresUnEssaiRateIlNYAPlusRienAPayerEtLaPhraseSuivanteRepartANeuf() {
        val f = ouvrir(connecte = true, garde = true)
        repondre(f, "Buedem")
        assertEquals("🔊 Écouter la phrase", aide(f).text.toString())
        toucher(aide(f))
        memoire(f).questionIndex = 1
        rendre(f)
        assertFalse(memoire(f).ecoute)
        assertTrue(aide(f).text.contains("le mot vaudra"))
    }

    @Test
    fun unePhraseSansEnregistrementNAPasDeBouton() {
        val f = ouvrir(connecte = true, garde = false, q = question.copy(son = null))
        assertEquals(View.GONE, aide(f).visibility)
        repondre(f)
        assertEquals(View.GONE, libre(f).visibility)
    }

    @Test
    fun presqueToutesLesPhrasesLivreesOntUnSon() {
        val questions = com.example.kreyolkeyboard.cloze.ClozeData.loadQuestions(RuntimeEnvironment.getApplication())
        val sons = questions.mapNotNull { it.son }
        assertTrue("${sons.size} / ${questions.size}", sons.size >= questions.size * 0.95)
        sons.forEach { assertTrue(it, it.matches(Regex("[0-9a-f]{32}"))) }
    }
}
