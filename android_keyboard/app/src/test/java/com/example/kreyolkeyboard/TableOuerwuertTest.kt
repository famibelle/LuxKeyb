package com.example.kreyolkeyboard

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.chemin.Chemin
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.recompense.Etoiles
import com.example.kreyolkeyboard.ouerwuert.LiensDeMots
import com.example.kreyolkeyboard.ouerwuert.OuerwuertData
import com.example.kreyolkeyboard.ouerwuert.MotTouche
import com.example.kreyolkeyboard.ouerwuert.Phrase
import com.example.kreyolkeyboard.table.BoutonQuiSeRemplit
import com.example.kreyolkeyboard.ouerwuert.OuerwuertFragment
import org.junit.After
import org.junit.Assert.*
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
import org.robolectric.shadows.ShadowNetworkCapabilities
import java.io.File
import java.time.Duration

/**
 * Ouerwuert sur la table, joué en touchant les vraies tuiles dans la vraie
 * activité. Avec `-Pplanche=<dossier>`, il garde les images.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TableOuerwuertTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it, "ouerwuert") }
    private val looper = shadowOf(Looper.getMainLooper())
    private val ctx: Context get() = RuntimeEnvironment.getApplication()
    private lateinit var controleur: ActivityController<SettingsActivity>
    private val activite: SettingsActivity get() = controleur.get()
    private lateinit var fragment: OuerwuertFragment
    private val memoire get() = appeler("getMemoire") as OuerwuertFragment.Partie

    @Before
    fun preparer() {
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear().commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        Carnet.vider(ctx)
    }

    @After
    fun fin() {
        controleur.pause().stop().destroy()
        attendre(100)
    }

    private fun ouvrir(reseau: Boolean = true) {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        // Le réseau simulé ne dit pas, de lui-même, qu'il mène à Internet.
        val capacites = ShadowNetworkCapabilities.newInstance()
        shadowOf(capacites).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, capacites)
        if (!reseau) couperLeReseau()
        controleur = Robolectric.buildActivity(SettingsActivity::class.java).setup().windowFocusChanged(true)
        fragment = OuerwuertFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "ouerwuert").commitNow()
        attendreLaPartie()
    }

    private fun couperLeReseau() {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        shadowOf(cm).setActiveNetworkInfo(null)
    }

    /** La partie se tire sur un autre fil : on lui laisse le temps, le vrai. */
    private fun attendreLaPartie() {
        val limite = System.currentTimeMillis() + 60_000
        do { attendre(32); Thread.sleep(10) } while (memoire.enAttente && System.currentTimeMillis() < limite)
        assertFalse("la partie n'est pas arrivée", memoire.enAttente)
        attendre(300)
    }

    private fun attendre(ms: Long) = looper.idleFor(Duration.ofMillis(ms))

    private fun appeler(methode: String, vararg arguments: Any?): Any? =
        OuerwuertFragment::class.java.declaredMethods
            .first { it.name == methode && it.parameterTypes.size == arguments.size }
            .apply { isAccessible = true }.invoke(fragment, *arguments)

    @Suppress("UNCHECKED_CAST")
    private fun <T> champ(nom: String): T =
        OuerwuertFragment::class.java.getDeclaredField(nom).apply { isAccessible = true }.get(fragment) as T

    private fun texte(nom: String) = champ<TextView>(nom).text.toString()
    private fun enfants(nom: String) = champ<ViewGroup>(nom).let { g -> (0 until g.childCount).map { g.getChildAt(it) } }

    private fun capturer(image: String, v: View = fragment.requireView()) {
        if (dossier == null) return
        attendre(1_500)
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        Canvas(b).apply { drawColor(Color.WHITE) }.let { v.draw(it) }
        dossier.mkdirs()
        File(dossier, "$image.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun poserLesPhrases(n: Int = 10) {
        val une = Phrase(
            listOf("mir", "schwätzen", "haut", "iwwer", "deng", "nei", "Aarbecht"), ".", "schwätzen",
            mapOf("fr" to "Aujourd'hui, nous parlons de ton nouveau travail.", "en" to "x", "de" to "x"),
            "00000000000000000000000000000000", listOf(4, 1, 6, 0, 3, 5, 2)
        )
        memoire.enAttente = false
        appeler("commencer", List(n) { une.copy() })
        attendre(100)
    }

    /** Touche la tuile qui porte [mot]. */
    private fun toucher(mot: String) {
        enfants("choix").first { it.visibility == View.VISIBLE && (it as Button).text == mot }.performClick()
        attendre(50)
    }

    private fun tuile(groupe: String, mot: String) =
        enfants(groupe).first { it.visibility == View.VISIBLE && (it as? Button)?.text == mot }

    private fun centre(v: View) = IntArray(2).also { v.getLocationOnScreen(it) }
        .let { it[0] + v.width / 2f to it[1] + v.height / 2f }

    /** Glisse [v] jusqu'au point [vers] ; [avant] regarde l'écran avant de lâcher. */
    private fun glisser(v: View, vers: Pair<Float, Float>, avant: () -> Unit = {}) {
        val (x, y) = centre(v)
        fun geste(action: Int, rx: Float, ry: Float) {
            // Comme le système : le geste entre par la fenêtre.
            val e = MotionEvent.obtain(0, 0, action, rx, ry, 0)
            activite.window.decorView.dispatchTouchEvent(e)
            e.recycle()
        }
        geste(MotionEvent.ACTION_DOWN, x, y)
        geste(MotionEvent.ACTION_MOVE, (x + vers.first) / 2, (y + vers.second) / 2)
        geste(MotionEvent.ACTION_MOVE, vers.first, vers.second)
        avant()
        geste(MotionEvent.ACTION_UP, vers.first, vers.second)
        attendre(400)
    }

    /** Un mot va où on le lâche, change de case, s'échange, et revient. */
    @Test
    fun onGlisseUnMotDansLaCaseVoulue() {
        ouvrir(); poserLesPhrases()
        glisser(tuile("choix", "iwwer"), centre(enfants("ligne")[3])) {
            assertNotNull("la case visée se montre", enfants("ligne")[3].foreground)
            capturer("D_glisser")
        }
        assertEquals(3, memoire.chantier!!.posees.indexOf(3))
        glisser(tuile("choix", "haut"), centre(enfants("ligne")[0]))
        glisser(tuile("ligne", "haut"), centre(enfants("ligne")[3]))
        assertEquals("échangés", listOf(3, null, null, 2, null, null, null), memoire.chantier!!.posees)
        // Lâché à côté, rien ne bouge ; lâché parmi les tuiles, il y retourne.
        glisser(tuile("ligne", "iwwer"), centre(champ("btnEcouter")))
        assertEquals(listOf(3, null, null, 2, null, null, null), memoire.chantier!!.posees)
        assertEquals(0f, tuile("ligne", "iwwer").translationY, 0f)
        glisser(tuile("ligne", "iwwer"), centre(champ("choix"))) { capturer("E_rendre") }
        assertEquals(listOf(null, null, null, 2, null, null, null), memoire.chantier!!.posees)
        assertEquals(6, enfants("choix").count { it.visibility == View.VISIBLE })
        // Toute la phrase au doigt, d'un trait.
        glisser(tuile("ligne", "haut"), centre(enfants("ligne")[2]))
        memoire.chantier!!.phrase.mots.forEachIndexed { i, mot ->
            if (i != 2) glisser(tuile("choix", mot), centre(enfants("ligne")[i]))
        }
        assertEquals(1, memoire.score)
    }

    /** Sur un réseau lent, le bouton se remplit ; un autre toucher ne relance rien. */
    @Test
    fun leBoutonMontreLeChargementDuSon() {
        ouvrir(); poserLesPhrases()
        val bouton = champ<Button>("btnEcouter")
        val hauteur = bouton.height
        appeler("suivreLeChargement", 0f)
        val niveau = { champ<android.graphics.drawable.ClipDrawable>("remplissage").level }
        assertEquals("🔊 Chargement…", bouton.text.toString())
        assertTrue("un filet dès le toucher", niveau() in 1..1_000)
        appeler("suivreLeChargement", 0.6f); attendre(300)
        assertEquals(6_000, niveau())
        assertEquals("rien ne saute", hauteur, bouton.height)
        capturer("F_chargement")
        val essai = champ<Int>("essaiSon")
        bouton.performClick(); attendre(50)
        assertEquals(essai, champ<Int>("essaiSon"))
        appeler("couperLeSon")
        assertEquals("🔊 Écouter la phrase", bouton.text.toString())
    }

    private fun laVoixCommence() { memoire.ecoutee = true; appeler("peindreLeSon"); attendre(600) }

    private fun jouerJuste() = memoire.chantier!!.phrase.mots.forEach { toucher(it) }

    @Test
    fun onEcouteOnRangeOnCorrige() {
        ouvrir(); poserLesPhrases()
        assertEquals("🔊 Écouter la phrase", texte("btnEcouter"))
        assertEquals(View.GONE, champ<View>("panneauTraduction").visibility)
        assertEquals("sept places et le point", 8, enfants("ligne").size)
        capturer("1_debut")
        assertTrue("48 dp au moins", enfants("choix").all { it.height >= 96 && it.width >= 96 })

        toucher("mir"); toucher("haut")
        assertEquals("la place de la tuile reste vide", 7, enfants("choix").size)
        assertEquals(5, enfants("choix").count { it.visibility == View.VISIBLE })
        memoire.ecoutee = true; appeler("peindreLeSon")
        assertEquals("🔊 Réécouter la phrase", texte("btnEcouter"))
        capturer("2_en_cours")

        listOf("schwätzen", "iwwer", "deng", "nei", "Aarbecht").forEach { toucher(it) }
        assertEquals("Presque : les mots en orange ne sont pas à leur place.", texte("tvMessage").replace('\u00a0', ' '))
        assertEquals(setOf(1, 2), memoire.chantier!!.malPlacees)
        assertEquals(0, Carnet.taille(ctx))
        capturer("3_presque")

        enfants("ligne")[1].performClick(); enfants("ligne")[2].performClick()
        attendre(50)
        toucher("schwätzen"); toucher("haut")
        assertEquals("Bravo, c'est la bonne phrase !", texte("tvMessage").replace('\u00a0', ' '))
        assertEquals("la majuscule revient", "Mir", (enfants("ligne")[0] as Button).text)
        assertEquals(View.VISIBLE, champ<View>("panneauTraduction").visibility)
        assertEquals("après une faute, pas de point", 0, memoire.score)
        assertEquals("une carte tout de même", setOf(JeuCarte.OUERWUERT), Carnet.carte(ctx, "schwätzen")!!.jeux)
        assertEquals("Phrase suivante", texte("btnSuite"))
        capturer("4_juste")
        champ<View>("btnSuite").performClick()
        attendre(100)
        assertEquals(1, memoire.rang)
        assertFalse(memoire.ecoutee)
    }

    @Test
    fun sansReseauLaTraductionRemplaceLaVoix() {
        ouvrir(reseau = false); poserLesPhrases()
        assertEquals(View.GONE, champ<View>("btnEcouter").visibility)
        assertEquals(View.VISIBLE, champ<View>("panneauTraduction").visibility)
        assertEquals("Remettez les mots dans l'ordre, d'après la traduction.", texte("tvConsigne"))
        capturer("5_sans_reseau")
        jouerJuste()
        assertEquals(1, memoire.score)
    }

    /** Un niveau du voyage se joue et se gagne sans connexion, avec ses vraies phrases. */
    @Test
    fun unNiveauDuVoyageSeGagneSansReseau() {
        val niveau = Chemin.NIVEAUX.first {
            it.jeu == Chemin.JeuDuChemin.OUERWUERT && it.palier == Chemin.Palier.NORMALE
        }
        ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit().clear()
            .putInt("n_${niveau.numero - 1}", 1).commit()
        Chemin.lancer(ctx, niveau.numero)
        ouvrir(reseau = false)
        assertEquals(CrosswordDifficulty.NORMALE, memoire.difficulte)
        assertEquals(View.GONE, champ<View>("btnEcouter").visibility)
        repeat(memoire.phrases.size) { jouerJuste(); champ<View>("btnSuite").performClick(); attendre(50) }
        assertTrue(memoire.finie)
        assertEquals(3, Chemin.etoiles(ctx, niveau.numero))
        Chemin.quitter(ctx)
    }

    /** Le son ne vient pas au toucher : la phrase reste jouable, sans rien perdre. */
    @Test
    fun unSonQuiNeVientPasLaisseLaTraduction() {
        ouvrir(); poserLesPhrases()
        toucher("mir")
        couperLeReseau()
        champ<View>("btnEcouter").performClick()
        attendre(100)
        assertEquals(View.GONE, champ<View>("btnEcouter").visibility)
        assertEquals(View.VISIBLE, champ<View>("panneauTraduction").visibility)
        assertFalse(memoire.ecoutee)
        assertEquals(6, enfants("choix").count { it.visibility == View.VISIBLE })
    }

    /** Sa vignette du hub et son emblème sur une carte. */
    @Test
    fun ilASaPlaceParmiLesJeux() {
        ouvrir()
        assertEquals(JeuCarte.JEUX.size, JeuCarte.JEUX.mapNotNull { VignetteJeu.scenePour(it.nom) }.toSet().size)
        val l = 656
        val v = VignetteJeu(activite, "Ouerwuert", VignetteJeu.scenePour("Ouerwuert")!!, JeuCarte.OUERWUERT.couleur)
        v.measure(View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY), 0)
        v.layout(0, 0, l, v.measuredHeight)
        capturer("9_vignette", v)
    }

    /** Tablette couchée : la phrase à gauche, les tuiles à droite. */
    @Test
    @Config(qualifiers = "fr-w1280dp-h800dp-land-mdpi")
    fun surTablette() {
        ouvrir(); poserLesPhrases()
        toucher("mir")
        fun x(nom: String) = IntArray(2).also { champ<View>(nom).getLocationInWindow(it) }[0]
        assertTrue(x("choix") > x("ligne") + champ<View>("ligne").width)
        glisser(tuile("choix", "deng"), centre(enfants("ligne")[4]))
        assertEquals("d'une colonne à l'autre", 4, memoire.chantier!!.posees[4])
        capturer("A_tablette")
    }

    @Test
    fun uneRotationGardeLaPhraseEnCours() {
        ouvrir(); poserLesPhrases()
        toucher("mir"); toucher("nei")
        activite.supportFragmentManager.apply {
            beginTransaction().detach(fragment).commitNow()
            beginTransaction().attach(fragment).commitNow()
        }
        attendre(300)
        assertEquals(listOf("mir", "nei"), enfants("ligne").filterIsInstance<Button>().map { it.text.toString() })
        assertEquals(5, enfants("choix").count { it.visibility == View.VISIBLE })
    }

    @Test
    fun unePartieSansFauteDonneTroisEtoilesEtUneCarteEnPlus() {
        ouvrir(); poserLesPhrases(5)
        repeat(5) {
            jouerJuste()
            if (it < 4) { champ<View>("btnSuite").performClick(); attendre(50) }
        }
        assertEquals(5, memoire.score)
        assertEquals("la jauge pleine donne une carte", 2, memoire.gagnes.size)
        capturer("6_jauge_pleine")
        champ<View>("btnSuite").performClick()
        assertTrue(memoire.finie)
        assertEquals(3, Etoiles.record(ctx, "sazmix_FACILE"))
        // 1 + 2 + 2 + 3 + 3, puis 5 du bouquet.
        assertEquals(16, memoire.combo.points)
        appeler("montrerLeBilan")
        attendre(4_000)
        assertTrue((ShadowDialog.getLatestDialog() as AlertDialog).isShowing)
    }

    /** Neuf mots, avec les vraies phrases : tout tient dans la largeur. */
    @Test
    fun leNiveauDifficileTient() {
        ouvrir()
        memoire.difficulte = CrosswordDifficulty.DIFFICILE
        appeler("nouvellePartie")
        attendreLaPartie()
        assertEquals(10, memoire.phrases.size)
        memoire.phrases.indices.forEach { i ->
            memoire.rang = i
            appeler("ouvrirLaPhrase")
            attendre(100)
            assertTrue("les mots attendent la voix", enfants("choix").all { (it as Button).text == "?" })
            laVoixCommence()
            assertEquals("neuf mots et l'intrus", 10, enfants("choix").size)
            (enfants("choix") + enfants("ligne")).forEach {
                assertTrue("déborde : ${memoire.phrases[i].mots}", it.left >= 0 && it.right <= (it.parent as View).width)
            }
        }
        capturer("7_difficile")
        jouerJuste()
        capturer("8_difficile_juste")
    }

    /** Après trois essais ratés, la phrase s'affiche : ni carte ni point, et on avance. */
    @Test
    fun troisEssaisRatesMontrentLaPhrase() {
        ouvrir(); poserLesPhrases(2)
        listOf("mir", "haut", "schwätzen", "iwwer", "deng", "nei", "Aarbecht").forEach { toucher(it) }
        repeat(2) {
            assertEquals(View.VISIBLE, champ<View>("btnPasser").visibility)
            enfants("ligne")[1].performClick(); enfants("ligne")[2].performClick()
            attendre(50)
            toucher("haut"); toucher("schwätzen")
        }
        assertEquals("Voici la phrase, dans l'ordre.", texte("tvMessage"))
        assertEquals(listOf("Mir", "schwätzen", "haut", "iwwer", "deng", "nei", "Aarbecht"),
            enfants("ligne").filterIsInstance<Button>().map { it.text.toString() })
        assertEquals(View.VISIBLE, champ<View>("panneauTraduction").visibility)
        assertEquals(View.GONE, champ<View>("btnPasser").visibility)
        assertEquals(0, Carnet.taille(ctx))
        capturer("C_montree")
        champ<View>("btnSuite").performClick(); attendre(100)
        assertEquals(1, memoire.rang)
    }

    /** « Passer » : la série s'arrête, la phrase suivante se joue, et le bilan compte juste. */
    @Test
    fun passerUnePhrase() {
        ouvrir(); poserLesPhrases(3)
        jouerJuste()
        assertEquals(View.GONE, champ<View>("btnPasser").visibility)
        champ<View>("btnSuite").performClick(); attendre(50)
        toucher("mir")
        capturer("B_passer")
        assertTrue("48 dp au moins", champ<View>("btnPasser").height >= 96)
        repeat(2) {
            champ<View>("btnPasser").performClick(); attendre(50)
            assertTrue(memoire.chantier!!.montree)
            assertEquals(0, memoire.combo.serie)
            champ<View>("btnSuite").performClick(); attendre(50)
        }
        assertTrue(memoire.finie)
        assertEquals(1, memoire.score)
        assertEquals(setOf("schwätzen"), memoire.gagnes)
        assertEquals(0, Etoiles.record(ctx, "sazmix_FACILE"))
        appeler("montrerLeBilan"); attendre(4_000)
        fun textes(v: View): List<String> = (v as? TextView)?.let { listOf(it.text.toString()) }
            ?: (v as? ViewGroup)?.let { g -> (0 until g.childCount).flatMap { textes(g.getChildAt(it)) } }.orEmpty()
        val lus = textes((ShadowDialog.getLatestDialog() as AlertDialog).window!!.decorView).map { it.replace('\u00a0', ' ') }
        assertTrue("$lus", "Du premier coup : 1. Reconstituées : 1 sur 3." in lus)
    }

    /** Toutes les phrases passées : la partie finit quand même, sans carte. */
    @Test
    fun toutPasserFinitLaPartie() {
        ouvrir(); poserLesPhrases(2)
        repeat(2) { champ<View>("btnPasser").performClick(); champ<View>("btnSuite").performClick(); attendre(50) }
        assertTrue(memoire.finie)
        attendre(2_000)
        assertEquals(0, Carnet.taille(ctx))
        assertTrue((ShadowDialog.getLatestDialog() as AlertDialog).isShowing)
    }

    /** Facile : les mots se lisent tout de suite, et la traduction s'affiche sans rien coûter. */
    @Test
    fun enFacileLaTraductionSeDemande() {
        ouvrir(); poserLesPhrases()
        assertEquals(View.VISIBLE, champ<View>("btnTraduction").visibility)
        assertTrue("48 dp au moins", champ<View>("btnTraduction").height >= 96)
        capturer("P_facile")
        champ<View>("btnTraduction").performClick(); attendre(50)
        assertEquals(View.VISIBLE, champ<View>("panneauTraduction").visibility)
        assertEquals(View.GONE, champ<View>("btnTraduction").visibility)
        capturer("Q_facile_traduction")
        jouerJuste()
        assertEquals(1, memoire.score)
        champ<View>("btnSuite").performClick(); attendre(50)
        assertEquals("à redemander", View.GONE, champ<View>("panneauTraduction").visibility)
    }

    /** Normal : rien à lire avant d'avoir écouté, et rien ne se recache ensuite. */
    @Test
    fun enNormalLesMotsAttendentLaVoix() {
        ouvrir(); memoire.difficulte = CrosswordDifficulty.NORMALE; poserLesPhrases()
        appeler("marquerLeNiveau")
        assertEquals(View.GONE, champ<View>("btnTraduction").visibility)
        val dos = enfants("choix")
        assertEquals(7, dos.size)
        assertEquals("leur largeur ne dit rien", 1, dos.map { it.width }.toSet().size)
        capturer("R_normal_cache")
        dos[0].performClick(); attendre(50)
        assertEquals("rien ne se pose", 0, memoire.chantier!!.posees.count { it != null })
        assertEquals("Touchez d'abord 🔊 pour écouter la phrase.", texte("tvMessage"))
        laVoixCommence()
        assertEquals("", texte("tvMessage"))
        assertEquals(1f, enfants("choix").last().scaleX, 0f)
        capturer("S_normal_montre")
        toucher("mir")
        appeler("couperLeSon"); memoire.ecoutee = false; appeler("peindre")
        assertEquals("vus une fois, ils restent", 6, enfants("choix").count { it.visibility == View.VISIBLE && (it as Button).text != "?" })
    }

    /** « Passer » marche aussi avant d'avoir écouté. */
    @Test
    fun onPasseUnePhraseSansLEcouter() {
        ouvrir(); memoire.difficulte = CrosswordDifficulty.NORMALE; poserLesPhrases()
        champ<View>("btnPasser").performClick(); attendre(50)
        assertEquals("Mir", (enfants("ligne")[0] as Button).text)
        champ<View>("btnSuite").performClick(); attendre(50)
        assertEquals("la suivante se cache", "?", (enfants("choix")[0] as Button).text)
    }

    /** Le son ne vient pas, ou le réseau tombe : les mots se montrent, avec la traduction. */
    @Test
    fun sansVoixLesMotsSeMontrent() {
        ouvrir(); memoire.difficulte = CrosswordDifficulty.NORMALE; poserLesPhrases()
        couperLeReseau()
        champ<View>("btnEcouter").performClick(); attendre(600)
        assertEquals(View.VISIBLE, champ<View>("panneauTraduction").visibility)
        jouerJuste()
        assertEquals(1, memoire.score)
    }

    /** Difficile : l'intrus se pose, se signale, et se remplace. */
    @Test
    fun enDifficileUnMotEstEnTrop() {
        ouvrir(); memoire.difficulte = CrosswordDifficulty.DIFFICILE; poserLesPhrases()
        memoire.phrases = memoire.phrases.map { it.copy(intrus = "Kaffi", melange = listOf(4, 1, 7, 6, 0, 3, 5, 2)) }
        appeler("marquerLeNiveau"); appeler("ouvrirLaPhrase"); attendre(100)
        assertEquals(8, enfants("choix").size)
        laVoixCommence()
        assertEquals("Écoutez la phrase, puis remettez ses mots dans l'ordre. Un mot est en trop : laissez-le de côté.",
            texte("tvConsigne").replace('\u00a0', ' '))
        capturer("T_difficile")
        listOf("mir", "schwätzen", "haut", "iwwer", "deng", "nei", "Kaffi").forEach { toucher(it) }
        assertEquals(setOf(6), memoire.chantier!!.malPlacees)
        capturer("U_difficile_presque")
        glisser(tuile("choix", "Aarbecht"), centre(enfants("ligne")[6]))
        assertTrue(memoire.chantier!!.juste)
        assertEquals("après une faute", 0, memoire.score)
    }

    /** « haut » répond à « Aujourd'hui », deux mots au découpage ; « de » n'a pas d'équivalent. */
    private fun poserDesPhrasesReliees(n: Int = 3) {
        val fr = "Aujourd'hui, nous parlons de ton nouveau travail."
        val une = Phrase(
            listOf("mir", "schwätzen", "haut", "iwwer", "deng", "nei", "Aarbecht"), ".", "schwätzen", mapOf("fr" to fr),
            "0".repeat(32), listOf(4, 1, 6, 0, 3, 5, 2),
            mapOf("fr" to LiensDeMots.lire("2.01 0.2 1.3 4.5 5.6 6.7", 7, LiensDeMots.morceaux(fr, "fr").size))
        )
        memoire.enAttente = false
        appeler("commencer", List(n) { une.copy() })
        attendre(100)
    }

    @Suppress("UNCHECKED_CAST")
    private fun traduits() = appeler("vuesTraduites") as List<TextView>
    private fun allumes() = enfants("ligne").filter { it.isSelected }.map { (it as Button).text.toString() } to
        traduits().filter { it.isSelected }.map { it.text.toString() }
    private fun message() = texte("tvMessage").replace('\u00a0', ' ')
    private val fond get() = champ<BoutonQuiSeRemplit>("fondSuite")

    /** Un mot touché, d'un côté ou de l'autre, éclaire son équivalent. */
    @Test
    fun lesMotsSeRepondent() {
        ouvrir(); poserDesPhrasesReliees()
        jouerJuste()
        assertEquals("Bravo, c'est la bonne phrase !\nTouchez un mot pour voir son équivalent.", message())
        assertEquals(View.GONE, champ<View>("tvTraduction").visibility)
        capturer("G_reliee")
        val haut = tuile("ligne", "haut")
        haut.performClick()
        assertEquals(listOf("haut") to listOf("Aujourd'", "hui,"), allumes())
        assertEquals("haut = Aujourd'hui\nTouchez un autre mot pour comparer.", message())
        capturer("H_mot_luxembourgeois")
        traduits().first { it.text == "travail." }.performClick()
        assertEquals(listOf("Aarbecht") to listOf("travail."), allumes())
        capturer("I_mot_francais")
        tuile("ligne", "iwwer").performClick()
        assertEquals(listOf("iwwer") to emptyList<String>(), allumes())
        assertEquals("iwwer\nPas d'équivalent direct dans cette phrase.", message())
        capturer("J_sans_equivalent")
        traduits().first { it.text == "de" }.performClick()
        assertEquals(emptyList<String>() to listOf("de"), allumes())
        // Retoucher le même mot l'éteint.
        traduits().first { it.text == "de" }.performClick()
        assertEquals(emptyList<String>() to emptyList<String>(), allumes())
        assertSame("les tuiles ne se refont pas sous le doigt", haut, tuile("ligne", "haut"))
    }

    /** « Ech hunn de Goût vum Schof net gär », telle qu'elle est livrée, dans la langue du téléphone. */
    private fun toucherUnePhraseLivree(image: String) {
        ouvrir()
        val p = OuerwuertData.charger(ctx).first { it.son == "47ca51e545d18f64b16ad6847f0885f6" }
        memoire.enAttente = false
        appeler("commencer", List(2) { p.copy(melange = p.mots.indices.reversed().toList()) })
        attendre(100)
        jouerJuste()
        tuile("ligne", "gär").performClick()
        capturer(image)
    }

    @Test
    @Config(qualifiers = "en-w360dp-h800dp-xhdpi")
    fun lesMotsSeRepondentEnAnglais() {
        toucherUnePhraseLivree("M_anglais")
        assertEquals(listOf("hunn", "gär") to listOf("like"), allumes())
        assertEquals("hunn … gär = like\nTap another word to compare.", message())
        tuile("ligne", "net").performClick()
        assertEquals(listOf("net") to listOf("don’t"), allumes())
    }

    @Test
    @Config(qualifiers = "de-w360dp-h800dp-xhdpi")
    fun lesMotsSeRepondentEnAllemand() {
        toucherUnePhraseLivree("N_allemand")
        assertEquals(listOf("hunn", "Goût", "gär") to listOf("schmeckt"), allumes())
    }

    /** Avant la réponse, la traduction affichée sans réseau ne relie rien. */
    @Test
    fun avantLaReponseRienNeSeRelie() {
        ouvrir(reseau = false); poserDesPhrasesReliees()
        assertEquals(View.VISIBLE, champ<View>("tvTraduction").visibility)
        assertEquals(0, champ<ViewGroup>("motsTraduits").childCount)
        attendre(25_000)
        assertEquals("rien ne part sans la réponse", 0, memoire.rang)
    }

    @Test
    fun laPhraseSuivanteArriveSeule() {
        ouvrir(); poserDesPhrasesReliees(2)
        jouerJuste()
        // La goutte tombe d'abord : ses images avancent l'horloge du test, et fausseraient le compte.
        attendre(3_000)
        appeler("relancerLeCompte")
        attendre(5_000)
        assertEquals(0.25f, fond.part, 0.06f)
        attendre(9_000)
        // Regarder un mot rend ses vingt secondes à la phrase.
        tuile("ligne", "haut").performClick()
        assertEquals(0f, fond.part, 0f)
        attendre(12_500)
        capturer("L_compte")
        // Les règles ouvertes, le compte attend.
        controleur.windowFocusChanged(false)
        val arretees = memoire.secondes
        attendre(30_000)
        assertEquals(arretees, memoire.secondes)
        assertEquals(0, memoire.rang)
        controleur.windowFocusChanged(true)
        attendre((20 - arretees) * 1_000L + 300)
        assertEquals(1, memoire.rang)
        assertNull(memoire.touche)
        assertEquals(0, memoire.secondes)
        // La dernière ouvre les cartes : elle attend le joueur.
        jouerJuste()
        attendre(30_000)
        assertEquals(1, memoire.rang)
        assertFalse(memoire.finie)
        assertEquals(0f, fond.part, 0f)
    }

    /** L'écran quitté, le compte s'arrête ; une rotation garde le mot touché et les secondes. */
    @Test
    fun leCompteAttendLeRetour() {
        ouvrir(); poserDesPhrasesReliees()
        jouerJuste()
        tuile("ligne", "haut").performClick()
        attendre(6_500)
        controleur.pause(); attendre(40_000)
        assertEquals(0, memoire.rang)
        assertEquals(6, memoire.secondes)
        controleur.resume()
        activite.supportFragmentManager.apply {
            beginTransaction().detach(fragment).commitNow()
            beginTransaction().attach(fragment).commitNow()
        }
        attendre(300)
        assertEquals(MotTouche(true, 2), memoire.touche)
        assertEquals(listOf("haut") to listOf("Aujourd'", "hui,"), allumes())
        assertEquals(6, memoire.secondes)
        attendre(14_500)
        assertEquals(1, memoire.rang)
    }

    /** Une phrase montrée reste en bois, et ses mots se touchent aussi. */
    @Test
    @Config(fontScale = 2f)
    fun unePhrasePasseeSeTouche() {
        ouvrir(); poserDesPhrasesReliees()
        champ<View>("btnPasser").performClick(); attendre(50)
        tuile("ligne", "haut").performClick()
        assertEquals(listOf("haut") to listOf("Aujourd'", "hui,"), allumes())
        attendre(4_000)
        traduits().forEach { assertTrue(it.text.toString(), it.width > 0 && it.right <= (it.parent as View).width) }
        capturer("K_passee_grande_police")
    }
}
