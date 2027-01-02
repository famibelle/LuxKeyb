package com.example.kreyolkeyboard

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.CarnetFragment
import com.example.kreyolkeyboard.carnet.CarteCarnet
import com.example.kreyolkeyboard.carnet.ContenuCarte
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.carnet.Widderhuelen
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Robolectric
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowChoreographer
import org.robolectric.shadows.ShadowDialog
import java.io.File
import java.time.Duration
import java.util.TimeZone

/**
 * Les écrans de l'application que montre la fiche Play, téléphone et tablette,
 * dans les cinq langues, dessinés par le vrai code. Chaque image porte le nom
 * de la capture qu'elle remplace dans `LuxKeybPlayStore/graphics/`. Sans la
 * barre d'état du téléphone, que Robolectric ne dessine pas.
 *
 * Une langue à la fois (fr-FR, lb, de-DE, en-US, pt-PT) : toutes ensemble, la
 * mémoire du banc ne suffit pas.
 *
 * ./gradlew :app:testDebugUnitTest --tests '*CaptureFiche*' -Pplanche=<dossier> -PplancheCarnet -PplancheLangue=fr-FR
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-420dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureFicheTest(private val langue: String) {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun langues() = (System.getProperty("planche.langue")?.let { listOf(it) } ?: listOf("fr-FR", "lb", "de-DE", "en-US", "pt-PT"))
            .map { arrayOf<Any>(it) }

        private const val TABLETTE = "fr-w1280dp-h800dp-land-xhdpi"
        private const val HAUT = 0
        private const val SPILLER = 1
        private const val WIERDERBUCH = 2

        /** Les cartes de chaque casier, du premier à « acquis ». */
        private val CASIERS = listOf(
            "Haus Brout Mound Blumm Hond Kaz Kuch Bam Sonn Kaffi",
            "Waasser Duerf Stad Schoul Buch Fënster Dier Dësch Stull Gaart Bësch",
            "Musel Kand Mamm Papp Frënd Artist Musek Bild Schlass",
            "Bréck Zuch Auto Vugel Fësch Äppel",
            "Mëllech Kéis Zopp Wäin Béier",
            "Bréif Auer Lut",
            "Bierg Hand"
        )
    }

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val looper = shadowOf(Looper.getMainLooper())
    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    @Before
    fun preparer() {
        assumeTrue(dossier != null && System.getProperty("planche.carnet") != null)
        RuntimeEnvironment.setQualifiers("+" + langue.substringBefore('-'))
        ShadowChoreographer.setPaused(true)
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16))
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true)
            .putBoolean(VisiteGuidee.VISITE_APPLICATION, true).commit()
        // Un appareil en ligne : sans réseau, le micro et « Écouter » sont éteints.
        val cm = ctx.getSystemService(android.net.ConnectivityManager::class.java)
        val capacites = org.robolectric.shadows.ShadowNetworkCapabilities.newInstance()
        shadowOf(capacites).addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork!!, capacites)
        remplirLeCarnet()
    }

    /** 46 cartes gagnées au fil de l'année, réparties dans les casiers, dont 12 à revoir. */
    private fun remplirLeCarnet() {
        val jeux = listOf("ws", "wm", "wr", "wl", "zw", "kw", "wp")
        val jourMs = 86_400_000L
        val maintenant = System.currentTimeMillis()
        val aujourdhui = Widderhuelen.jour(maintenant, TimeZone.getDefault().getOffset(maintenant))
        val cartes = JSONArray()
        CASIERS.forEachIndexed { boite, mots ->
            for (mot in mots.split(" ")) {
                val i = cartes.length()
                cartes.put(
                    JSONObject().put("m", mot).put("d", maintenant - (46 - i) * 8 * jourMs)
                        .put("n", 1 + i % 6).put("g", jeux[i % jeux.size]).put("k", i + 1)
                        .put("b", boite).put("j", aujourdhui + if (i < 12) 0 else 2 + i % 3)
                )
            }
        }
        Carnet.vider(ctx)
        ctx.getSharedPreferences("carnet_cartes", Context.MODE_PRIVATE).edit()
            .putString("cartes", cartes.toString()).commit()
        Carnet::class.java.getDeclaredField("charge").apply { isAccessible = true }.setBoolean(Carnet, false)
        assertTrue("le carnet se lit", Carnet.cartes(ctx).size == 46)
    }

    private fun attendre(images: Int = 60) = repeat(images) {
        looper.idleFor(Duration.ofMillis(64))
        Thread.sleep(25)
    }

    private fun ouvrir(onglet: Int, jeu: String? = null): SettingsActivity {
        val intent = Intent(ctx, SettingsActivity::class.java).putExtra(SettingsActivity.EXTRA_OPEN_TAB, onglet)
        val controleur = Robolectric.buildActivity(SettingsActivity::class.java, intent)
        controleur.get().jeuDemande = jeu
        val activite = controleur.setup().get()
        attendre()
        return activite
    }

    private fun ecrire(appareil: String, nom: String, image: Bitmap) {
        File(dossier, "$appareil/$langue/$nom.png").apply { parentFile!!.mkdirs() }.outputStream()
            .use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
        image.recycle()
    }

    private fun capturer(appareil: String, nom: String, ecran: View, dialogue: Dialog? = null) {
        val image = Bitmap.createBitmap(ecran.width, ecran.height, Bitmap.Config.ARGB_8888)
        val toile = Canvas(image)
        ecran.draw(toile)
        dialogue?.window?.decorView?.let {
            if (it.height < ecran.height) toile.drawColor(Color.argb(153, 0, 0, 0))
            toile.translate((ecran.width - it.width) / 2f, (ecran.height - it.height).toFloat())
            it.draw(toile)
        }
        ecrire(appareil, nom, image)
    }

    private fun chercher(activite: SettingsActivity, saisie: String, mot: String) {
        val champ = activite.findViewById<EditText>(R.id.recherche_wierderbuch)
        champ.setText(saisie)
        champ.setSelection(saisie.length)
        attendre()
        val fragment = activite.supportFragmentManager.fragments
            .filterIsInstance<SettingsActivity.DictionaryFragment>().first()
        SettingsActivity.DictionaryFragment::class.java.getDeclaredMethod(
            "ouvrirFiche", SettingsActivity::class.java, TranslationDictionary.Resultat::class.java
        ).apply { isAccessible = true }.invoke(fragment, activite, TranslationDictionary.fiche(activite, mot))
        attendre()
    }

    // ---------------------------------------------------------- le téléphone

    @Test
    fun spiller() = capturer("telephone", "02-jeux-onglet-spiller", ouvrir(SPILLER).window.decorView)

    @Test
    fun installation() {
        // Activé, pas encore choisi : la deuxième étape est ouverte.
        val imm = ctx.getSystemService(InputMethodManager::class.java)
        shadowOf(imm).setEnabledInputMethodInfoList(listOf(InputMethodInfo(
            ctx.packageName, "com.example.kreyolkeyboard.KreyolInputMethodServiceRefactored", "LuxKeyb", null
        )))
        Settings.Secure.putString(ctx.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD, "autre/.Clavier")
        Carnet.vider(ctx)
        capturer("telephone", "01-installation-onglet-demarrage", ouvrir(HAUT).window.decorView)
    }

    @Test
    fun wierderbuch() {
        val activite = ouvrir(WIERDERBUCH)
        chercher(activite, "Gromperekichelchen", "Gromperekichelchen")
        capturer("telephone", "06-wierderbuch-fiche-gromperekichelchen", activite.window.decorView,
            ShadowDialog.getLatestDialog())
    }

    @Test
    fun carte() {
        val activite = ouvrir(SPILLER)
        val carnet = CarnetFragment()
        carnet.show(activite.supportFragmentManager, "carnet")
        attendre(120)
        val contenus = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }
        val artist = contenus.first { it.carte.forme == "Artist" }
        CarnetFragment::class.java.getDeclaredMethod("montrerCarte", ContenuCarte::class.java, List::class.java)
            .apply { isAccessible = true }.invoke(carnet, artist, contenus)
        attendre(120)
        capturer("telephone", "07-carnet-carte-artist", activite.window.decorView, carnet.dialog)
    }

    // ----------------------------------------------------------- la tablette

    private fun jeu(nom: String, sortie: String) {
        capturer("tablette", sortie, ouvrir(SPILLER, nom).window.decorView)
    }

    @Test
    @Config(qualifiers = TABLETTE)
    fun tabletteWierderbuch() {
        val activite = ouvrir(WIERDERBUCH)
        chercher(activite, "haus", "Haus")
        capturer("tablette", "02-wierderbuch-liste-et-fiche", activite.window.decorView)
    }

    @Test
    @Config(qualifiers = TABLETTE)
    fun tabletteKraizwuert() {
        jeu("Kräizwuert", "03-jeu-kraizwuert")
    }

    @Test
    @Config(qualifiers = TABLETTE)
    fun tabletteWuertplaz() {
        jeu("Wuertplaz", "04-jeu-wuertplaz")
    }

    @Test
    @Config(qualifiers = TABLETTE)
    fun tabletteWuertsich() {
        jeu("Wuertsich", "05-jeu-wuertsich")
    }

    @Test
    @Config(qualifiers = TABLETTE)
    fun tabletteBoite() = jeu("Boîte de Leitner", "06-boite-de-leitner")

    /** Le vrai clavier sous le vrai Wierderbuch, tassé comme Android le fait. */
    @Test
    @Config(qualifiers = TABLETTE)
    fun tabletteClavier() {
        val service = Robolectric.buildService(KreyolInputMethodServiceRefactored::class.java).create().get()
        attendre(120)
        val activite = ouvrir(WIERDERBUCH)
        chercher(activite, "Schueb", "Schueberfouer")
        val champ = activite.findViewById<EditText>(R.id.recherche_wierderbuch)
        val info = EditorInfo()
        val connexion = champ.onCreateInputConnection(info)
        info.packageName = "fiche"
        for (nom in listOf("mInputConnection", "mStartedInputConnection")) {
            InputMethodService::class.java.getDeclaredField(nom).apply { isAccessible = true }.set(service, connexion)
        }
        InputMethodService::class.java.getDeclaredField("mInputEditorInfo").apply { isAccessible = true }.set(service, info)
        val clavier = service.onCreateInputView()!!
        service.onStartInput(info, false)
        service.onStartInputView(info, false)
        service.onUpdateSelection(0, 0, 6, 6, -1, -1)
        val ecran = activite.window.decorView
        val (l, h) = ecran.width to ecran.height
        fun poser(v: View, hauteur: Int, mode: Int) {
            v.measure(View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(hauteur, mode))
            v.layout(0, 0, l, v.measuredHeight)
        }
        repeat(4) { attendre(20); poser(clavier, h, View.MeasureSpec.AT_MOST) }
        fun boutons(v: View) {
            if (v is Button) v.isAllCaps = false
            if (v is ViewGroup) for (i in 0 until v.childCount) boutons(v.getChildAt(i))
        }
        boutons(clavier)
        poser(clavier, h, View.MeasureSpec.AT_MOST)
        poser(ecran, h - clavier.height, View.MeasureSpec.EXACTLY)
        val image = Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888)
        val toile = Canvas(image).apply { drawColor(Color.WHITE) }
        ecran.draw(toile)
        toile.translate(0f, ecran.height.toFloat())
        clavier.draw(toile)
        ecrire("tablette", "01-clavier-suggestions", image)
    }
}
