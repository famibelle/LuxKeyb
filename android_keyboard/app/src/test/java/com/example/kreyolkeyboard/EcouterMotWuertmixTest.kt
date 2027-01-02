package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.ConnectivityManager
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.widget.Button
import com.example.kreyolkeyboard.carnet.CacheSons
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.FicheComplete
import com.example.kreyolkeyboard.carnet.SonDuMot
import com.example.kreyolkeyboard.recompense.Combo
import com.example.kreyolkeyboard.table.Perles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
import org.robolectric.shadows.ShadowMediaPlayer
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.time.Duration

/**
 * Le 🔊 de Wuertmix : écouter le mot qu'on cherche le ramène à 50 points et à
 * 1 point de combo, série gardée ; trouvé, il s'écoute librement ; et une
 * écoute qui n'a pas eu lieu ne coûte rien.
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EcouterMotWuertmixTest {

    private val classe = SettingsActivity.WordScrambleFragment::class.java
    private val looper = shadowOf(Looper.getMainLooper())
    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private lateinit var activite: ActivityController<SettingsActivity>
    private lateinit var f: SettingsActivity.WordScrambleFragment

    /** Ne tire jamais de bonus surprise. */
    private class Rien : kotlin.random.Random() {
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = until - 1
    }

    private fun appeler(nom: String): Any? =
        classe.getDeclaredMethod(nom).apply { isAccessible = true }.invoke(f)

    private val memoire get() = appeler("getMemoire") as SettingsActivity.WordScrambleFragment.Partie
    private val bouton get() = classe.getDeclaredField("btnEcouter").apply { isAccessible = true }.get(f) as Button

    /**
     * Avance de [ms] exactement : `idleFor` déborde quand une animation
     * tourne, et le mot suivant arriverait trop tôt (voir TableWuertmixTest).
     */
    private fun attendre(ms: Long) {
        val fin = SystemClock.uptimeMillis() + ms
        var garde = 0
        while (garde++ < 20_000) {
            val prochaine = looper.nextScheduledTaskTime.toMillis()
            if (prochaine == 0L || prochaine > fin) break
            looper.runOneTask()
        }
        val reste = fin - SystemClock.uptimeMillis()
        if (reste > 0) org.robolectric.shadows.ShadowSystemClock.advanceBy(Duration.ofMillis(reste))
    }

    /** Charge le mot en cours ; son article se cherche dans un autre fil. */
    private fun charger() {
        appeler("loadNextWord")
        repeat(20) { Thread.sleep(10); looper.idle() }
    }

    private fun ouvrir(connecte: Boolean, garde: Boolean, vararg mots: String = arrayOf("Haus", "Kaffi", "Schoul")) {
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
            val son = File(
                CacheSons.dossier(ctx).apply { mkdirs() },
                CacheSons.nom(FicheComplete.adresseSon(SonDuMot.article(ctx, "Haus")!!))
            )
            son.writeBytes(ByteArray(100))
            ShadowMediaPlayer.addMediaInfo(DataSource.toDataSource(son.path), ShadowMediaPlayer.MediaInfo(1_000, 10))
        }
        activite = Robolectric.buildActivity(SettingsActivity::class.java).setup()
        f = SettingsActivity.WordScrambleFragment()
        f.hasard = Rien()
        activite.get().supportFragmentManager.beginTransaction().add(android.R.id.content, f, "wuertmix").commitNow()
        attendre(1_500)
        memoire.gameWords = mots.toList()
        memoire.currentWordIndex = 0
        charger()
    }

    private fun toucher() { bouton.performClick(); attendre(200) }

    private fun trouver() {
        val m = memoire
        m.currentWord.forEachIndexed { i, c -> m.currentAnswer[i] = c }
        appeler("validateAnswer")
        attendre(200)
    }

    private fun capturer(nom: String) {
        if (dossier == null || System.getProperty("planche.carnet") == null) return
        val v = activite.get().window.decorView
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "ecouter-wuertmix").mkdirs()
        File(dossier, "ecouter-wuertmix/$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun ecouterCouteLaMoitieEtGardeLaSerie() {
        ouvrir(connecte = true, garde = true)
        memoire.combo = Combo.Etat(serie = 4, points = 8)
        assertEquals(View.VISIBLE, bouton.visibility)
        assertEquals("🔊 -50 pts", bouton.text.toString())
        capturer("0_prix")
        toucher()
        assertTrue(memoire.ecoute)
        assertEquals("rien ne part avant que le mot soit trouvé", 0, memoire.score)
        assertEquals("🔊", bouton.text.toString())
        toucher()
        capturer("1_ecoute")
        trouver()
        assertEquals(50, memoire.score)
        assertEquals(Combo.Etat(serie = 4, points = 9), memoire.combo)
        assertEquals(Perles.Etat.APRES_ESSAI, memoire.perles[0])
        assertEquals("la carte est gagnée", listOf("Haus"), memoire.gagnes)
        capturer("2_trouve")
        // Le mot suivant repart à neuf, au plein tarif.
        attendre(4_000)
        assertEquals(1, memoire.currentWordIndex)
        assertFalse(memoire.ecoute)
        trouver()
        assertEquals(150, memoire.score)
    }

    @Test
    fun trouveLEcouteEstLibreEtRetardeLeSuivant() {
        ouvrir(connecte = true, garde = true)
        trouver()
        assertEquals("🔊", bouton.text.toString())
        attendre(1_600)
        toucher()
        attendre(1_000)
        assertEquals("le mot attend la fin de l'écoute", 0, memoire.currentWordIndex)
        assertFalse(memoire.ecoute)
        assertEquals(100, memoire.score)
        attendre(2_000)
        assertEquals("puis le suivant vient seul", 1, memoire.currentWordIndex)
    }

    @Test
    fun uneEcouteQuiEchoueNeCouteRien() {
        ouvrir(connecte = true, garde = true)
        // Le réseau tombe et le son a quitté le téléphone, le bouton encore là.
        val ctx = RuntimeEnvironment.getApplication()
        CacheSons.dossier(ctx).deleteRecursively()
        shadowOf(ctx.getSystemService(ConnectivityManager::class.java)).setActiveNetworkInfo(null)
        toucher()
        assertFalse(memoire.ecoute)
        trouver()
        assertEquals(100, memoire.score)
        // Trouvé, l'échec ne bloque pas la suite.
        toucher()
        attendre(4_000)
        assertEquals(1, memoire.currentWordIndex)
    }

    @Test
    fun sansReseauSeulUnMotDejaEcouteAUnBouton() {
        ouvrir(connecte = false, garde = true)
        assertEquals(View.VISIBLE, bouton.visibility)
        memoire.currentWordIndex = 1
        charger()
        assertEquals(View.GONE, bouton.visibility)
    }

    @Test
    fun uneExpressionNAPasDeBouton() {
        ouvrir(connecte = true, garde = false, "Gudden Owend", "Haus")
        assertEquals(View.GONE, bouton.visibility)
        capturer("3_expression")
    }

    @Test
    fun auRetourDansLAppliLeMotTrouveReprendSonCours() {
        ouvrir(connecte = true, garde = true)
        trouver()
        activite.pause()
        attendre(10_000)
        assertEquals(0, memoire.currentWordIndex)
        activite.resume()
        attendre(4_000)
        assertEquals(1, memoire.currentWordIndex)
    }
}
