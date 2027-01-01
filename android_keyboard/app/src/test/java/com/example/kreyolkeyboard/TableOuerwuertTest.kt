package com.example.kreyolkeyboard

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.AudioManager
import android.net.ConnectivityManager
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import com.example.kreyolkeyboard.carnet.CacheSons
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.FicheComplete
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.ouerwuert.OuerwuertData
import com.example.kreyolkeyboard.ouerwuert.OuerwuertFragment
import com.example.kreyolkeyboard.ouerwuert.PhraseEntendue
import com.example.kreyolkeyboard.recompense.Etoiles
import com.example.kreyolkeyboard.table.Flux
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import org.robolectric.shadows.ShadowMediaPlayer
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.time.Duration
import java.util.Collections

/**
 * Ouerwuert joué dans la vraie activité, sans réseau réel : le chargement des
 * sons est remplacé. Avec `-Pplanche=<dossier>`, il garde les images.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TableOuerwuertTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it, "ouerwuert") }
    private val looper = shadowOf(Looper.getMainLooper())
    private val ctx: Context get() = RuntimeEnvironment.getApplication()
    private lateinit var controleur: ActivityController<SettingsActivity>
    private lateinit var fragment: OuerwuertFragment
    private val vraiChargement = OuerwuertData.telecharger
    private val demandes = Collections.synchronizedList(mutableListOf<String>())

    private val memoire get() = OuerwuertFragment::class.java.getDeclaredMethod("getMemoire")
        .apply { isAccessible = true }.invoke(fragment) as OuerwuertFragment.Partie

    @Suppress("UNCHECKED_CAST")
    private fun <T> champ(nom: String): T =
        OuerwuertFragment::class.java.getDeclaredField(nom).apply { isAccessible = true }.get(fragment) as T

    private val consigne get() = champ<TextView>("consigne").text.toString()
    private val suite get() = champ<Button>("btnSuite")
    private val ecouter get() = champ<View>("btnEcouter")
    private val plateau get() = champ<Flux>("plateau")
    private val reponse get() = champ<Flux>("reponse")

    @Before
    fun preparer() {
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear().commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        ctx.getSystemService(AudioManager::class.java).setStreamVolume(AudioManager.STREAM_MUSIC, 5, 0)
        Carnet.vider(ctx)
        CacheSons.dossier(ctx).deleteRecursively()
        OuerwuertData.telecharger = { c, adresse -> demandes.add(adresse); garder(c, adresse); true }
    }

    @After
    fun fin() {
        OuerwuertData.telecharger = vraiChargement
        if (::controleur.isInitialized) controleur.pause().stop().destroy()
        attendre(100)
    }

    private fun garder(c: Context, adresse: String) {
        val f = File(CacheSons.dossier(c).apply { mkdirs() }, CacheSons.nom(adresse))
        f.writeBytes(ByteArray(100))
        ShadowMediaPlayer.addMediaInfo(DataSource.toDataSource(f.path), ShadowMediaPlayer.MediaInfo(2_000, 10))
    }

    private fun reseau(present: Boolean) {
        val cm = ctx.getSystemService(ConnectivityManager::class.java)
        if (present) shadowOf(cm.getNetworkCapabilities(cm.activeNetwork))
            .addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
        else { shadowOf(cm).setDefaultNetworkActive(false); shadowOf(cm).setActiveNetworkInfo(null) }
    }

    private fun attendre(ms: Long) = looper.idleFor(Duration.ofMillis(ms))

    private fun ouvrir(connecte: Boolean = true) {
        reseau(connecte)
        controleur = Robolectric.buildActivity(SettingsActivity::class.java).setup()
        fragment = OuerwuertFragment()
        controleur.get().supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "ouerwuert").commitNow()
        attendreLaManche()
    }

    private fun attendreLaManche() {
        attendre(50)
        val limite = System.currentTimeMillis() + 60_000
        while (memoire.enAttente && System.currentTimeMillis() < limite) { Thread.sleep(10); attendre(20) }
        assertFalse("la manche n'est pas arrivée", memoire.enAttente)
        attendre(300)
    }

    /** Une manche connue, pour les images et les gestes. */
    private fun poser(vararg textes: Triple<String, String, String>) {
        val phrases = textes.mapIndexed { i, (texte, mot, fr) ->
            val debut = texte.indexOf(mot)
            val son = "%032x".format(i + 1)
            garder(ctx, FicheComplete.adresseSonExemple(son))
            PhraseEntendue(texte, mot, debut until debut + mot.length, son, mapOf("fr" to fr))
        }
        OuerwuertFragment::class.java.getDeclaredMethod("commencer", List::class.java)
            .apply { isAccessible = true }.invoke(fragment, phrases)
        attendre(300)
    }

    private val schockela = Triple("Kann ech nach e Stéck Meloun kréien, wannechgelift?", "Meloun",
        "Est-ce que je peux encore avoir un morceau de melon, s'il vous plaît ?")
    private val courte = Triple("Eis Katz schléift am Gaart.", "Gaart", "Notre chat dort dans le jardin.")

    private fun entendre() { ecouter.performClick(); attendre(300) }

    private fun toucher(mot: String) {
        val p = memoire.courante!!
        plateau.getChildAt(p.tuiles.indices.first { p.tuiles[it] == mot && !p.posee(it) }).performClick()
        attendre(50)
    }

    private fun repondre(vararg mots: String) { mots.forEach { toucher(it) }; suite.performClick(); attendre(200) }

    private fun capturer(nom: String, v: View = controleur.get().window.decorView) {
        if (dossier == null || v.width == 0) return
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        dossier.mkdirs()
        File(dossier, "$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun tous(v: View): List<View> =
        listOf(v) + ((v as? ViewGroup)?.let { g -> (0 until g.childCount).flatMap { tous(g.getChildAt(it)) } } ?: emptyList())

    @Test
    fun laMancheChargeDixSonsPuisSeJoueSansReseau() {
        ouvrir()
        assertEquals(10, memoire.manche.size)
        assertEquals(10, demandes.distinct().size)
        assertTrue(demandes.all { it.startsWith("https://lod.lu/uploads/examples/AAC/") })
        reseau(false)
        entendre()
        assertTrue(memoire.courante!!.entendue)
        assertEquals("rien de plus n'est demandé", 10, demandes.size)
    }

    @Test
    fun lesMotsSontRetournesTantQuOnNARienEntendu() {
        ouvrir(); poser(schockela)
        assertTrue(consigne, consigne.contains("Touchez pour écouter"))
        val tuile = plateau.getChildAt(0) as Button
        assertFalse(tuile.isEnabled)
        assertEquals(android.graphics.Color.TRANSPARENT, tuile.currentTextColor)
        assertFalse(suite.isEnabled)
        capturer("0_avant")
        entendre()
        assertTrue((plateau.getChildAt(0) as Button).isEnabled)
        capturer("1_entendue")
        toucher("Kann"); toucher("ech"); toucher("Stéck")
        capturer("2_en_cours")
        (reponse.getChildAt(2) as Button).performClick(); attendre(50)
        assertEquals(null, memoire.courante!!.tuileEn(2))
    }

    @Test
    fun telephoneMuetOnNeRetournePasLesMots() {
        ouvrir(); poser(courte)
        ctx.getSystemService(AudioManager::class.java).setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0)
        entendre()
        assertFalse(memoire.courante!!.entendue)
        assertTrue(consigne, consigne.contains("volume"))
        ctx.getSystemService(AudioManager::class.java).setStreamVolume(AudioManager.STREAM_MUSIC, 5, 0)
        entendre()
        assertTrue(memoire.courante!!.entendue)
    }

    @Test
    fun unePartieEntiere() {
        ouvrir(); poser(schockela, courte)
        entendre()
        repondre("Kann", "ech", "nach", "e", "Meloun", "Stéck", "kréien", "wannechgelift")
        assertTrue(consigne, consigne.contains("6 mots sont à leur place"))
        assertEquals("rien au carnet tant que la phrase n'est pas juste", 0, Carnet.taille(ctx))
        capturer("3_presque")
        repondre("Stéck", "Meloun")
        assertEquals("✓ Phrase reconstruite\u00a0: 2 points", consigne)
        assertEquals(setOf(JeuCarte.OUERWUERT), Carnet.cartes(ctx).single { it.forme == "Meloun" }.jeux)
        capturer("4_juste")
        assertEquals("Phrase suivante", suite.text.toString())
        suite.performClick(); attendre(200)
        assertEquals(1, memoire.rang)
        assertFalse("la phrase suivante se découvre à l'oreille", memoire.courante!!.entendue)
        entendre()
        repondre("Eis", "Katz", "schléift", "am", "Gaart")
        assertEquals(5, memoire.points)
        capturer("5_premier_coup")
        suite.performClick()
        assertEquals("5 points sur 6 : deux étoiles", 2, memoire.etoiles)
        assertEquals(2, Etoiles.record(ctx, OuerwuertFragment.CLE_ETOILES))
        OuerwuertFragment::class.java.getDeclaredMethod("montrerLeBilan").apply { isAccessible = true }.invoke(fragment)
        attendre(4_000)
        val bilan = ShadowDialog.getLatestDialog() as AlertDialog
        val textes = tous(bilan.window!!.decorView).filterIsInstance<TextView>().map { it.text.toString() }
        assertTrue("$textes", "1 phrase sur 2 juste du premier coup." in textes)
        val v = bilan.window!!.decorView
        v.measure(View.MeasureSpec.makeMeasureSpec(656, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(1440, View.MeasureSpec.AT_MOST))
        v.layout(0, 0, v.measuredWidth, v.measuredHeight)
        capturer("6_bilan", v)
    }

    @Test
    fun laRotationGardeLaPhraseEnCours() {
        ouvrir(); poser(courte)
        entendre(); toucher("Katz")
        controleur.get().supportFragmentManager.apply {
            beginTransaction().detach(fragment).commitNow()
            beginTransaction().attach(fragment).commitNow()
        }
        attendre(300)
        assertTrue(memoire.courante!!.entendue)
        assertEquals("Katz", (reponse.getChildAt(0) as Button).text.toString())
    }

    /** Hors connexion, il faut assez de phrases déjà entendues ; sinon on le dit, et l'on peut réessayer. */
    @Test
    fun horsConnexion() {
        ouvrir(connecte = false)
        assertTrue(memoire.panne)
        assertTrue(demandes.isEmpty())
        assertEquals("Réessayer", suite.text.toString())
        capturer("7_sans_connexion")
        assertFalse(OuerwuertData.jouable(ctx))
        OuerwuertData.phrases(ctx).take(6).forEach { garder(ctx, FicheComplete.adresseSonExemple(it.son)) }
        assertTrue(OuerwuertData.jouable(ctx))
        suite.performClick()
        attendreLaManche()
        assertEquals(6, memoire.manche.size)
        assertTrue(demandes.isEmpty())
    }

    @Test
    fun unSonQuiNArrivePasEstRemplace() {
        OuerwuertData.phrases(ctx).take(40).forEach { garder(ctx, FicheComplete.adresseSonExemple(it.son)) }
        var n = 0
        OuerwuertData.telecharger = { c, a -> synchronized(demandes) { n++ < 3 }.also { if (it) garder(c, a) } }
        ouvrir()
        assertEquals(10, memoire.manche.size)
        assertTrue(memoire.manche.all { FicheComplete.phraseGardee(ctx, it.phrase.son) })
    }

    /** Le hub montre Ouerwuert, le retire sans réseau, et le remet quand le réseau revient. */
    @Test
    fun leHubSuitLeReseau() {
        reseau(true)
        controleur = Robolectric.buildActivity(SettingsActivity::class.java).setup()
        val hub = SettingsActivity.GamesFragment()
        controleur.get().supportFragmentManager.beginTransaction().replace(android.R.id.content, hub, "hub").commitNow()
        attendre(500)
        fun vignettes() = tous(hub.requireView()).filterIsInstance<VignetteJeu>().size
        assertEquals(10, vignettes())
        val defilant = tous(hub.requireView()).first { it is android.widget.ScrollView } as ViewGroup
        capturer("8_hub", defilant.getChildAt(0))
        val cm = ctx.getSystemService(ConnectivityManager::class.java)
        val rappels = shadowOf(cm).networkCallbacks.toList()
        val capacites = shadowOf(cm.getNetworkCapabilities(cm.activeNetwork))
        capacites.removeCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
        rappels.forEach { it.onLost(org.robolectric.shadows.ShadowNetwork.newInstance(7)) }
        attendre(100)
        assertEquals(9, vignettes())
        capacites.addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
        rappels.forEach { it.onAvailable(org.robolectric.shadows.ShadowNetwork.newInstance(7)) }
        attendre(100)
        assertEquals(10, vignettes())
    }

    @Test
    @Config(qualifiers = "de-w360dp-h800dp-xhdpi", fontScale = 2f)
    fun enAllemandEtEnGrandePolice() {
        ouvrir(); poser(schockela)
        entendre()
        toucher("Kann")
        capturer("9_grande_police")
        val fin = plateau.width - plateau.paddingRight
        (0 until plateau.childCount).map { plateau.getChildAt(it) }.forEach {
            assertTrue("une tuile dépasse", it.left >= 0 && it.right <= fin + 1)
            assertEquals("un mot est coupé", 0, (it as Button).layout.getEllipsisCount(0))
        }
    }
}
