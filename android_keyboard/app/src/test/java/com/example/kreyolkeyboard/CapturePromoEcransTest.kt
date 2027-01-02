package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import com.example.kreyolkeyboard.carnet.Booster
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.CarteCarnet
import com.example.kreyolkeyboard.carnet.Dechirure
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.chemin.CheminFragment
import com.example.kreyolkeyboard.chemin.Nuit
import com.example.kreyolkeyboard.chemin.Saisons
import com.example.kreyolkeyboard.chemin.VueChemin
import com.example.kreyolkeyboard.fuedem.FuedemFragment
import com.example.kreyolkeyboard.fuedem.FuedemSession
import com.example.kreyolkeyboard.fuedem.Roue
import com.example.kreyolkeyboard.fuedem.RoueDeLettres
import com.example.kreyolkeyboard.ouerwuert.OuerwuertData
import com.example.kreyolkeyboard.ouerwuert.OuerwuertFragment
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowChoreographer
import java.io.File
import java.time.Duration
import java.util.Calendar

/**
 * Les autres écrans de la vidéo de promotion, rendus par le vrai code : le
 * clavier et ses propositions, un trait de Fuedem, la pochette, sa carte et
 * le voyage aux quatre saisons. Voir `LuxKeybPlayStore/graphics/video/README.md`.
 *
 * ./gradlew :app:testDebugUnitTest --tests '*CapturePromo*' -Pplanche=<dossier> -PplancheCarnet
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CapturePromoEcransTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val looper = shadowOf(Looper.getMainLooper())
    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    @Before
    fun preparer() {
        assumeTrue(dossier != null && System.getProperty("planche.carnet") != null)
        System.getProperty("planche.langue")?.let { RuntimeEnvironment.setQualifiers("+$it") }
        ShadowChoreographer.setPaused(true)
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16))
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true)
            .putBoolean(VisiteGuidee.VISITE_APPLICATION, true).commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
    }

    @After
    fun rendreLHeure() {
        Nuit.maintenant = { Calendar.getInstance() }
        Saisons.rafraichir()
    }

    private fun attendre(ms: Long) = repeat(((ms + 15) / 16).toInt()) { looper.idleFor(Duration.ofMillis(16)) }

    /** Attend un vrai fil d'arrière-plan, sans dépasser une minute. */
    private fun jusqua(quoi: String, vrai: () -> Boolean) {
        val fin = System.currentTimeMillis() + 60_000
        while (!vrai() && System.currentTimeMillis() < fin) { attendre(16); Thread.sleep(10) }
        assertTrue(quoi, vrai())
    }

    private fun capturer(v: View, nom: String, fond: Int = Color.WHITE) {
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        Canvas(b).apply { drawColor(fond) }.let { v.draw(it) }
        val f = File(dossier, "ecrans/$nom.jpg").apply { parentFile!!.mkdirs() }
        f.outputStream().use { b.compress(Bitmap.CompressFormat.JPEG, 96, it) }
        b.recycle()
    }

    private fun vues(v: View): List<View> =
        listOf(v) + ((v as? ViewGroup)?.let { g -> (0 until g.childCount).flatMap { vues(g.getChildAt(it)) } }.orEmpty())

    private fun toucher(v: View, action: Int, x: Float, y: Float, debut: Long) {
        val e = MotionEvent.obtain(debut, SystemClock.uptimeMillis(), action, x, y, 0)
        v.dispatchTouchEvent(e)
        e.recycle()
    }

    // ------------------------------------------------------------ le clavier

    @Test
    fun clavier() {
        // Un téléphone en ligne : sans réseau, le micro est barré.
        val cm = ctx.getSystemService(android.net.ConnectivityManager::class.java)
        val capacites = org.robolectric.shadows.ShadowNetworkCapabilities.newInstance()
        shadowOf(capacites).addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork!!, capacites)
        val service = Robolectric.buildService(KreyolInputMethodServiceRefactored::class.java).create().get()
        jusqua("le moteur est chargé") {
            KreyolInputMethodServiceRefactored::class.java.getDeclaredField("isInitialized")
                .apply { isAccessible = true }.getBoolean(service)
        }
        attendre(500)
        val activite = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val d = activite.resources.displayMetrics.density
        fun dp(v: Int) = (v * d).toInt()
        fun rond(couleur: Int, r: Float) = GradientDrawable().apply { setColor(couleur); cornerRadius = r * d }

        // Une conversation toute simple, qui n'imite aucune messagerie.
        val ecran = LinearLayout(activite).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.WHITE) }
        val fil = FrameLayout(activite).apply { setPadding(dp(14), dp(14), dp(14), dp(14)) }
        fil.addView(TextView(activite).apply {
            text = "Wou bass du?"
            textSize = 18f
            setTextColor(0xFF1C2430.toInt())
            background = rond(0xFFE9EDF2.toInt(), 20f)
            setPadding(dp(16), dp(10), dp(16), dp(10))
        }, FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM or Gravity.START))
        ecran.addView(fil, LinearLayout.LayoutParams(-1, 0, 1f))
        val champ = EditText(activite).apply {
            textSize = 18f
            setTextColor(0xFF1C2430.toInt())
            background = rond(0xFFF1F4F8.toInt(), 24f)
            setPadding(dp(18), dp(12), dp(18), dp(12))
            isSingleLine = true
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or
                android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
        }
        ecran.addView(champ, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(12), 0, dp(12), dp(12)) })

        val info = EditorInfo()
        val connexion = champ.onCreateInputConnection(info)
        info.packageName = "promo"
        for (nom in listOf("mInputConnection", "mStartedInputConnection")) {
            InputMethodService::class.java.getDeclaredField(nom).apply { isAccessible = true }.set(service, connexion)
        }
        InputMethodService::class.java.getDeclaredField("mInputEditorInfo")
            .apply { isAccessible = true }.set(service, info)
        val clavier = service.onCreateInputView()!!
        ecran.addView(clavier, LinearLayout.LayoutParams(-1, -2))
        activite.setContentView(ecran)
        champ.requestFocus()
        service.onStartInput(info, false)
        service.onStartInputView(info, false)
        attendre(600)

        val journal = StringBuilder()
        var n = 0
        var selection = 0
        fun photo(doigt: View?) {
            // Le thème des vrais téléphones n'écrit pas les boutons en capitales ;
            // celui du banc de rendu, si.
            vues(clavier).filterIsInstance<android.widget.Button>().forEach { it.isAllCaps = false }
            attendre(32)
            val o = IntArray(2)
            doigt?.getLocationInWindow(o)
            val e = IntArray(2).also { ecran.getLocationInWindow(it) }
            val x = if (doigt == null) -1 else o[0] - e[0] + doigt.width / 2
            val y = if (doigt == null) -1 else o[1] - e[1] + doigt.height / 2
            journal.append("$n $x $y touche ${champ.text}\n")
            capturer(ecran, "clavier_%02d".format(n++))
        }
        fun touche(cle: String): View = vues(clavier).first { it.tag == cle && it.isShown && it.width > 0 }
        fun appuyer(v: View) {
            val t = SystemClock.uptimeMillis()
            toucher(v, MotionEvent.ACTION_DOWN, v.width / 2f, v.height / 2f, t)
            attendre(48)
            toucher(v, MotionEvent.ACTION_UP, v.width / 2f, v.height / 2f, t)
            looper.idle()
            val s = champ.selectionStart
            service.onUpdateSelection(selection, selection, s, s, -1, -1)
            selection = s
            // Les propositions se calculent sur un autre fil.
            repeat(12) { attendre(48); Thread.sleep(12) }
        }
        /** Le mot est-il proposé, et entier à l'écran ? */
        fun puce(mot: String): View? = vues(clavier).filterIsInstance<TextView>().firstOrNull {
            val r = android.graphics.Rect()
            it.isShown && it.tag == null && it.text.toString() == mot && it.getGlobalVisibleRect(r) && r.width() == it.width
        }
        // On tape comme on doit s'en servir : le mot est touché dès qu'il est
        // proposé, parfois avant sa première lettre.
        val phrase = "Ech sinn op der Schueberfouer"
        photo(null)
        for (mot in phrase.split(" ")) {
            var ecrit = 0
            while (true) {
                val p = puce(mot)
                if (p != null) {
                    val o = IntArray(2).also { p.getLocationInWindow(it) }
                    val e = IntArray(2).also { ecran.getLocationInWindow(it) }
                    val x = o[0] - e[0] + p.width / 2
                    val y = o[1] - e[1] + p.height / 2
                    appuyer(p)
                    photo(null)
                    // Le doigt se voit sur la puce, donc sur l'image d'avant.
                    journal.setLength(journal.trimEnd().lastIndexOf('\n') + 1)
                    journal.append("${n - 1} $x $y puce ${champ.text}\n")
                    break
                }
                assertTrue("« $mot » n'est jamais proposé", ecrit < mot.length)
                val v = touche(mot[ecrit++].lowercase())
                appuyer(v)
                photo(v)
            }
        }
        assertEquals(phrase, champ.text.toString().trim())
        File(dossier, "ecrans/clavier.txt").writeText(journal.toString())
    }

    // -------------------------------------------------------------- Fuedem

    /** « Sand » tracé d'un doigt, une image tous les trentièmes de seconde. */
    @Test
    fun fuedem() {
        Carnet.vider(ctx)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val fragment = FuedemFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "fuedem").commitNow()
        val classe = FuedemFragment::class.java
        val memoire = classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }
            .invoke(fragment) as FuedemFragment.Partie
        jusqua("la roue arrive") { !memoire.enAttente }
        memoire.session = FuedemSession(
            Roue("Strand", "tsdnar".toList(), listOf("Rad", "sat", "Sand", "Strand"), setOf("Stand"))
        )
        memoire.choisi = "Sand"
        classe.declaredMethods.first { it.name == "installer" && it.parameterTypes.isEmpty() }
            .apply { isAccessible = true }.invoke(fragment)
        attendre(500)
        val roue = classe.getDeclaredField("roue").apply { isAccessible = true }.get(fragment) as RoueDeLettres
        val decor = activite.window.decorView
        val rangs = "sand".map { memoire.session!!.ordre.indexOf(it) }
        // Le doigt file droit d'une lettre à l'autre ; s'il en frôle une
        // autre, il fait le tour par l'intérieur de la roue.
        val points = rangs.map { roue.xDe(it) to roue.yDe(it) }
        val origine = IntArray(2).also { roue.getLocationInWindow(it) }
        val journal = StringBuilder()
        var n = 0
        fun photo(x: Float, y: Float, pose: Boolean) {
            journal.append("$n ${(origine[0] + x).toInt()} ${(origine[1] + y).toInt()} ${if (pose) 1 else 0}\n")
            capturer(decor, "fuedem_%03d".format(n++))
            attendre(33)
        }
        val (x0, y0) = points[0]
        repeat(6) { photo(x0, y0, false) }
        val debut = SystemClock.uptimeMillis()
        toucher(roue, MotionEvent.ACTION_DOWN, x0, y0, debut)
        repeat(5) { photo(x0, y0, true) }
        val cx = roue.width / 2f
        val cy = roue.height / 2f
        points.zipWithNext().forEach { (a, b) ->
            for (k in 1..12) {
                val u = k / 12f
                val s = u * u * (3 - 2 * u)
                val creux = 0.5f * 4 * s * (1 - s)
                val x = (a.first + (b.first - a.first) * s).let { it + (cx - it) * creux }
                val y = (a.second + (b.second - a.second) * s).let { it + (cy - it) * creux }
                toucher(roue, MotionEvent.ACTION_MOVE, x, y, debut)
                photo(x, y, true)
            }
        }
        val (x1, y1) = points.last()
        toucher(roue, MotionEvent.ACTION_UP, x1, y1, debut)
        assertEquals(setOf("Sand"), memoire.session!!.trouves)
        repeat(45) { photo(x1, y1, false) }
        File(dossier, "ecrans/fuedem.txt").writeText(journal.toString())
    }

    // ------------------------------------------------- la pochette et sa carte

    /** Le sachet de Wuertmix : la lampe, le doigt, la déchirure, le dos qui sort. */
    @Test
    @Config(qualifiers = "fr-w411dp-h923dp-xhdpi")
    fun pochette() {
        val p = Dechirure(
            ctx, 3, true, com.example.kreyolkeyboard.carnet.Rarete.TRES_RARE,
            JeuCarte.WUERTMIX.nom, JeuCarte.WUERTMIX, Dechirure.NOM_PARTIE
        ) {}
        p.measure(View.MeasureSpec.makeMeasureSpec(822, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1846, View.MeasureSpec.EXACTLY))
        p.layout(0, 0, 822, 1846)
        p.phaseFigee = 2f
        var n = 0
        fun photo() = capturer(p, "sachet_%03d".format(n++), Color.BLACK)
        for (i in 0 until 30) {
            val a = 2 * Math.PI * i / 42
            p.instantFige = i * 33L
            p.incliner(0.5f * kotlin.math.sin(a).toFloat(), 0.25f * kotlin.math.sin(a).toFloat())
            photo()
        }
        // Les durées sont celles de l'application (550 ms d'envol, 1,1 s de sortie).
        for (i in 1..27) { p.figer(i / 27f, 0f); photo() }
        for (i in 1..16) { p.figer(1f, i / 16f); photo() }
        for (i in 1..30) { p.figer(1f, 1f, i / 33f); photo() }
    }

    /**
     * Ce qu'une partie de plus apporte : la jauge pleine éclate, la carte en
     * sort, se retourne, puis penche sous le doigt, telle que le [Booster] la
     * joue quand la jauge devait la carte.
     */
    @Test
    @Config(qualifiers = "fr-w411dp-h923dp-xhdpi")
    fun jauge() {
        TranslationDictionary.charger(ctx)
        TranslationDictionary.chargerExemples(ctx)
        Carnet.vider(ctx)
        for (mot in listOf("Famill", "Delfin")) Carnet.ajouter(ctx, mot, JeuCarte.WUERTMIX)
        val cartes = Carnet.cartes(ctx).associate { it.forme to CarteCarnet.contenu(ctx, it) }
        val activite = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val decor = activite.window.decorView
        Booster.ouvrir(
            activite.findViewById(android.R.id.content), JeuCarte.WUERTMIX, listOf(cartes.getValue("Famill")),
            cartes.keys, animations = true, surprise = cartes.getValue("Delfin"),
            palierGagne = com.example.kreyolkeyboard.carnet.Rarete.TRES_RARE,
            surRejouer = {}, surCarnet = {}, surFin = {}
        )!!.performClick()      // « Famill » est vue, la jauge prend la suite
        var n = 0
        fun photo() {
            attendre(33)
            Thread.sleep(15)
            capturer(decor, "jauge_%03d".format(n++), Color.BLACK)
        }
        repeat(260) { photo() }
        // Le doigt va lentement à droite, à gauche, puis revient au centre.
        val debut = SystemClock.uptimeMillis()
        val y = decor.height * 0.5f
        toucher(decor, MotionEvent.ACTION_DOWN, 411f, y, debut)
        attendre(64)
        for (i in 1..75) {
            val a = 2 * Math.PI * i / 75
            // Deux pas de doigt par image : trop vif, le geste feuillette.
            for (demi in listOf(-0.5, 0.0)) {
                val b = a + demi * 2 * Math.PI / 75
                toucher(decor, MotionEvent.ACTION_MOVE, 411f + 270f * kotlin.math.sin(b).toFloat(), y, debut)
            }
            photo()
        }
    }

    // ----------------------------------------------------------- Ouerwuert

    /**
     * Les trois derniers mots d'une phrase glissés à leur place, puis un mot
     * touché qui éclaire sa traduction. Une image tous les trentièmes de
     * seconde ; aucun son n'est demandé au réseau.
     */
    @Test
    fun ouerwuert() {
        val cm = ctx.getSystemService(android.net.ConnectivityManager::class.java)
        val capacites = org.robolectric.shadows.ShadowNetworkCapabilities.newInstance()
        shadowOf(capacites).addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork!!, capacites)
        Carnet.vider(ctx)
        val controleur = Robolectric.buildActivity(SettingsActivity::class.java).setup()
        val activite = controleur.get()
        attendre(64)
        controleur.windowFocusChanged(true)
        val fragment = OuerwuertFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "ouerwuert").commitNow()
        val classe = OuerwuertFragment::class.java
        fun appeler(nom: String, vararg x: Any?): Any? = classe.declaredMethods
            .first { it.name == nom && it.parameterTypes.size == x.size }.apply { isAccessible = true }.invoke(fragment, *x)
        fun groupe(nom: String) = (classe.getDeclaredField(nom).apply { isAccessible = true }.get(fragment) as ViewGroup)
            .let { g -> (0 until g.childCount).map { g.getChildAt(it) } }
        val memoire = appeler("getMemoire") as OuerwuertFragment.Partie
        jusqua("la partie arrive") { !memoire.enAttente && memoire.chantier != null }
        val phrase = OuerwuertData.charger(ctx)
            .first { it.mots.joinToString(" ") == "am Hierscht falen d'Blieder vun de Beem" }
            .copy(melange = listOf(4, 1, 6, 0, 3, 5, 2))
        appeler("commencer", listOf(phrase) + memoire.phrases.drop(1))
        memoire.ecoutee = true
        appeler("peindreLeSon")
        attendre(800)
        fun tuile(mot: String) = groupe("choix").first { it.visibility == View.VISIBLE && (it as TextView).text.toString() == mot }
        val decor = activite.window.decorView
        fun centre(v: View) = IntArray(2).also { v.getLocationInWindow(it) }
            .let { it[0] + v.width / 2f to it[1] + v.height / 2f }
        phrase.mots.take(4).forEach { tuile(it).performClick(); attendre(100) }
        attendre(1_500)

        val journal = StringBuilder()
        var n = 0
        fun photo(p: Pair<Float, Float>, pose: Boolean) {
            journal.append("$n ${p.first.toInt()} ${p.second.toInt()} ${if (pose) 1 else 0}\n")
            capturer(decor, "ouerwuert_%03d".format(n++))
            attendre(33)
        }
        var doigt = centre(tuile(phrase.mots[4]))
        repeat(5) { photo(doigt, false) }
        for (case in 4..6) {
            attendre(33)        // la phrase reprend ses places après le mot posé
            val depart = centre(tuile(phrase.mots[case]))
            val arrivee = centre(groupe("ligne")[case])
            val venu = doigt
            if (case > 4) for (k in 1..5) {
                val u = k / 5f
                photo(venu.first + (depart.first - venu.first) * u to venu.second + (depart.second - venu.second) * u, false)
            }
            val debut = SystemClock.uptimeMillis()
            toucher(decor, MotionEvent.ACTION_DOWN, depart.first, depart.second, debut)
            photo(depart, true)
            for (k in 1..11) {
                val u = k / 11f
                val s = u * u * (3 - 2 * u)
                doigt = depart.first + (arrivee.first - depart.first) * s to depart.second + (arrivee.second - depart.second) * s
                toucher(decor, MotionEvent.ACTION_MOVE, doigt.first, doigt.second, debut)
                photo(doigt, true)
            }
            toucher(decor, MotionEvent.ACTION_UP, arrivee.first, arrivee.second, debut)
        }
        assertTrue("la phrase est trouvée", memoire.chantier!!.juste)
        repeat(30) { photo(doigt, false) }
        // Un mot touché, son équivalent s'éclaire dans la traduction.
        val mot = groupe("ligne")[3]
        val vise = centre(mot)
        for (k in 1..8) photo(doigt.first + (vise.first - doigt.first) * k / 8f to doigt.second + (vise.second - doigt.second) * k / 8f, false)
        repeat(3) { photo(vise, true) }
        mot.performClick()
        repeat(40) { photo(vise, it < 3) }
        File(dossier, "ecrans/ouerwuert.txt").writeText(journal.toString())
    }

    // ------------------------------------------------------------- le voyage

    /**
     * La carte entière du voyage, aux quatre saisons, avant le départ (`_0`) et
     * tout le chemin fait (`_1`), en bandes de 1500 px, et la place de la route.
     * `promo_voyage/rendre.py` en fait la scène de la vidéo.
     */
    @Test
    fun voyage() {
        val d = File(dossier, "voyage").apply { mkdirs() }
        for ((saison, mois) in listOf(4, 7, 10, 1).withIndex()) for (fini in listOf(false, true)) {
            Nuit.maintenant = {
                Calendar.getInstance().apply { set(2027, mois - 1, 15, 10, 0, 0); set(Calendar.MILLISECOND, 0) }
            }
            Saisons.rafraichir()
            val prefs = ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit().clear()
            if (fini) for (i in 1..36) prefs.putInt("n_$i", if (i % 5 == 3) 2 else 3)
            prefs.commit()
            val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
            val fragment = CheminFragment()
            activite.supportFragmentManager.beginTransaction()
                .add(android.R.id.content, fragment, "chemin").commitNow()
            attendre(640)
            val vue = CheminFragment::class.java.getDeclaredField("vue")
                .apply { isAccessible = true }.get(fragment) as VueChemin
            // Le sol, l'eau, la forêt et la ville sont des couches posées sous les jalons.
            val carte = vue.parent as View
            val place = StringBuilder()
            for (i in 0 until 36) place.append("niveau ${vue.centreX(i)} ${vue.centreY(i)}\n")
            for (y in 0 until vue.height step 12) place.append("route ${vue.xDuChemin(y.toFloat())} $y\n")
            File(d, "place.txt").writeText(place.toString())
            for ((bande, haut) in (0 until vue.height step 1500).withIndex()) {
                val b = Bitmap.createBitmap(vue.width, minOf(1500, vue.height - haut), Bitmap.Config.ARGB_8888)
                Canvas(b).apply { translate(0f, -haut.toFloat()) }.let { carte.draw(it) }
                File(d, "saison${saison}_${if (fini) 1 else 0}_%02d.png".format(bande)).outputStream()
                    .use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
                b.recycle()
            }
        }
    }
}
