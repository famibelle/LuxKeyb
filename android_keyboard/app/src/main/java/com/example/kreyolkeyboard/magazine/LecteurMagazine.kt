package com.example.kreyolkeyboard.magazine

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.util.Log
import android.view.Gravity
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.carnet.LibererOrientation
import java.io.ByteArrayInputStream
import java.util.zip.ZipFile
import kotlin.math.abs

/**
 * La lecture d'un numéro, dans une WebView, et deux façons de le lire selon
 * la façon dont le téléphone est tenu.
 *
 * **Debout, une page refaite pour l'écran.** Le magazine est écrit en A4 :
 * cette page entière sur un téléphone donne un texte de l'ordre de 9 sp, on
 * ne lit pas, on zoome. `magazine/telephone-page.js` la refait donc bloc par
 * bloc à la largeur de l'écran : le texte garde sa taille absolue et se
 * replie, ce qui le ramène autour de 18 sp ; ce qui ne peut pas se replier
 * (une scène dessinée, une grille) devient une vue, c'est-à-dire la page
 * cadrée sur ce morceau, à l'échelle et toujours en vectoriel. **C'est le
 * même fichier que celui qui fabrique les pages du site** : les règles
 * vivent à un seul endroit.
 *
 * **Couché, la double page telle qu'elle est dessinée.** On tourne son
 * téléphone comme on tourne un journal : les deux pages en vis-à-vis
 * s'affichent alors sans être refaites, mises à la taille de la fenêtre, et
 * le pincement sert à y entrer. L'appariement est celui du papier : la
 * couverture seule, puis les pages deux à deux, le dos seul. Sur un
 * téléphone couché la hauteur est courte et le texte petit : c'est le
 * pincement qui sauve la lecture, et c'est sur une tablette que ce mode
 * prend tout son sens.
 *
 * Le doigt fait le reste : **un glissement horizontal tourne la page**, mais
 * seulement tant qu'on n'a pas zoomé, sinon il déplacerait la page agrandie.
 *
 * Cinq choses sont structurantes :
 *
 * - **L'EPUB est servi depuis son zip, sans être déballé** : une archive de
 *   4 Mo déballée en ferait autant de plus sur le téléphone, pour rien.
 * - **Les pages viennent du dos de l'EPUB** (`<spine>`), jamais d'un nom
 *   deviné : un numéro qui n'aurait pas seize pages se lirait quand même.
 * - **La largeur de l'écran en millimètres se mesure** (`largeurEcranMM`) :
 *   une page d'EPUB en pages fixes annonce `<meta viewport width=794>` et la
 *   WebView l'obéit malgré `useWideViewPort`. Sans cette mesure, la page est
 *   bâtie à la largeur d'un A4 et montrée coupée au tiers.
 * - **L'écran a le droit de tourner tant que le lecteur est ouvert**
 *   ([LibererOrientation]), alors que le reste de l'application est tenu en
 *   portrait sur téléphone ; et l'activité ne se recrée pas sous lui, c'est
 *   le lecteur qui se remet à la nouvelle taille.
 * - **Chaque mode a ses propres WebView**, détruites et refaites au
 *   changement : `useWideViewPort` ne se change pas utilement sous une page
 *   déjà chargée.
 *
 * Mesuré sur un Redmi, WebView d'Android : refaire une page coûte 7 à 10 ms,
 * rattraper les blocs trop larges 15 ms.
 */
@SuppressLint("ViewConstructor", "SetJavaScriptEnabled")
class LecteurMagazine(
    contexte: Context,
    private val numero: Magazine.Numero,
    private val quandOnFerme: () -> Unit
) : LinearLayout(contexte) {

    companion object {
        private const val TAG = "LecteurMagazine"

        /**
         * L'origine des pages. Un faux domaine, jamais appelé : il sert à
         * reconnaître les requêtes à servir depuis le zip. `https` plutôt que
         * `file` pour que la WebView traite la page comme une page ordinaire,
         * avec une origine, et non comme un fichier local.
         */
        private const val HOTE = "magazine.luxkeyb"

        private const val PREFS = "magazine_prefs"

        /** Vitesse à partir de laquelle un glissement est une page tournée. */
        private const val VITESSE_PAGE = 600f

        private fun typeDe(chemin: String): String = when {
            chemin.endsWith(".xhtml") || chemin.endsWith(".html") -> "application/xhtml+xml"
            chemin.endsWith(".css") -> "text/css"
            chemin.endsWith(".js") -> "application/javascript"
            chemin.endsWith(".svg") -> "image/svg+xml"
            chemin.endsWith(".png") -> "image/png"
            chemin.endsWith(".jpg") || chemin.endsWith(".jpeg") -> "image/jpeg"
            chemin.endsWith(".webp") -> "image/webp"
            chemin.endsWith(".woff2") -> "font/woff2"
            chemin.endsWith(".ttf") -> "font/ttf"
            chemin.endsWith(".m4a") -> "audio/mp4"
            else -> "application/octet-stream"
        }

        /**
         * Les pages du numéro, dans l'ordre du dos de l'EPUB. Le manifeste dit
         * où chaque élément se trouve, le dos dans quel ordre on les lit.
         */
        internal fun pagesDuDos(opf: String, dossier: String): List<String> {
            val manifeste = Regex("""<item\s[^>]*?id="([^"]+)"[^>]*?href="([^"]+)"""")
                .findAll(opf).associate { it.groupValues[1] to it.groupValues[2] }
            return Regex("""<itemref\s[^>]*?idref="([^"]+)"""")
                .findAll(opf).mapNotNull { manifeste[it.groupValues[1]] }
                .map { if (dossier.isEmpty()) it else "$dossier/$it" }
                .toList()
        }

        /**
         * La double page qui contient [page], comme sur le papier : la
         * couverture seule à droite, puis les pages deux à deux, le dos seul.
         */
        internal fun doublePage(page: Int, total: Int): List<Int> = when {
            page <= 0 -> listOf(0)
            page >= total - 1 && total % 2 == 0 -> listOf(total - 1)
            else -> {
                val gauche = if (page % 2 == 1) page else page - 1
                if (gauche + 1 <= total - 1) listOf(gauche, gauche + 1) else listOf(gauche)
            }
        }
    }

    private val barreHaut = LinearLayout(contexte)
    private val corps = LinearLayout(contexte)
    private val titrePage = TextView(contexte)
    private val croixBasse = TextView(contexte)
    private val reglages = LinearLayout(contexte)
    private val mesureTexte = TextView(contexte)
    private val basculePage = TextView(contexte)
    private val vues = ArrayList<WebView>(2)
    /** Le côté de chaque vue dans la double page : « gauche », « droite », « seule ». */
    private val cotes = ArrayList<String>(2)

    private var zip: ZipFile? = null
    private var pages: List<String> = emptyList()
    private var page = 0
    private var double = false
    private var modeDesVues: Boolean? = null
    /** Vrai : la page telle qu'elle est imprimée. Faux : le texte refait pour l'écran. */
    private var pleinePage = false
    /** Le facteur que le lecteur a choisi, par-dessus la police du téléphone. */
    private var facteurTexte = 1f
    /** Vrai dès qu'une page est agrandie : le glissement ne tourne plus rien. */
    private var zoome = false

    private val miseEnPage: String by lazy {
        contexte.assets.open("magazine/telephone-page.js").bufferedReader().use { it.readText() }
    }

    private val gestes = GestureDetector(contexte, object : GestureDetector.SimpleOnGestureListener() {
        override fun onFling(
            depart: MotionEvent?, arrivee: MotionEvent, vitesseX: Float, vitesseY: Float
        ): Boolean {
            // Une page agrandie se déplace sous le doigt : on ne la tourne pas.
            if (zoome || abs(vitesseX) < VITESSE_PAGE) return false
            // Un glissement de lecture est vertical : il ne doit rien tourner.
            if (abs(vitesseX) < abs(vitesseY) * 1.4f) return false
            tourner(if (vitesseX < 0) 1 else -1)
            return true
        }
    })

    init {
        orientation = VERTICAL
        setBackgroundColor(Color.WHITE)
        double = context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        addView(construireBarreDuHaut())
        corps.orientation = HORIZONTAL
        addView(corps, LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f))
        addView(construirePanneau())
        val barreBas = construireBarreDuBas()
        addView(barreBas)
        // Le lecteur remplace le bandeau de la feuille : c'est lui, désormais,
        // qui s'écarte de la barre d'état et de la barre de navigation. Il le
        // refait à chaque rotation, ce qu'un écart copié une fois ne ferait pas.
        // Les encoches latérales sont déjà prises par la feuille qui nous
        // porte : les reprendre ici les compterait deux fois (142 px de blanc
        // sur le bord droit, mesurés).
        com.example.kreyolkeyboard.BordABord.appliquer(
            this, barreHaut, barreBas, lateraux = { emptyList() }
        )
        LibererOrientation.tantQue(this)
        lireLeConfort()
        direLeConfort()
        ouvrirLeNumero()
    }

    // ------------------------------------------------------------------ vues

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    /**
     * La taille du texte : celle du téléphone, multipliée par le choix du
     * lecteur. Un magazine qui ignore le réglage de police d'Android ne sert
     * pas celui qui l'a agrandi, et c'est lui qui en a besoin.
     */
    private fun echelleTexte() = resources.configuration.fontScale * facteurTexte

    /** Couché, les deux barres se font discrètes : la hauteur est comptée. */
    private fun serrees() = double

    private fun construireBarreDuHaut(): View = barreHaut.apply {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setBackgroundColor(Color.parseColor("#003876"))
        // Aucun rembourrage vertical sur la barre elle-même : couchée, elle
        // perd son contenu et ne doit plus être qu'une bande à la hauteur de
        // la barre d'état.
        setPadding(dp(12), 0, dp(8), 0)
        addView(TextView(context).apply {
            text = numero.titre
            setPadding(0, dp(10), 0, dp(10))
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        })
        addView(TextView(context).apply {
            text = "✕"
            textSize = 20f
            setTextColor(Color.WHITE)
            minWidth = dp(48)
            minHeight = dp(44)
            gravity = Gravity.CENTER
            isClickable = true
            setOnClickListener { quandOnFerme() }
        })
        ajusterLesBarres()
    }

    private fun construireBarreDuBas() = LinearLayout(context).apply {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setBackgroundColor(Color.parseColor("#EDE6DA"))
        addView(fleche("‹") { tourner(-1) })
        addView(titrePage.apply {
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#1C1C1C"))
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        })
        addView(fleche("›") { tourner(1) })
        addView(TextView(context).apply {
            text = "Aa"
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            minWidth = dp(56)
            minHeight = dp(44)
            setTextColor(Color.parseColor("#003876"))
            contentDescription = context.getString(R.string.mag_confort)
            isClickable = true
            setOnClickListener {
                reglages.visibility =
                    if (reglages.visibility == View.VISIBLE) View.GONE else View.VISIBLE
            }
        })
        addView(croixBasse.apply {
            text = "✕"
            textSize = 20f
            gravity = Gravity.CENTER
            minWidth = dp(48)
            minHeight = dp(44)
            setTextColor(Color.parseColor("#003876"))
            isClickable = true
            setOnClickListener { quandOnFerme() }
        })
    }

    /**
     * Le confort de lecture, en deux réglages et rien de plus : la taille du
     * texte, et le choix entre la page refaite pour l'écran et la page telle
     * qu'elle est imprimée. Replié par défaut : on vient lire, pas régler.
     */
    private fun construirePanneau() = reglages.apply {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        visibility = View.GONE
        setBackgroundColor(Color.parseColor("#F6F1E8"))
        setPadding(dp(12), dp(6), dp(12), dp(6))
        addView(bouton("A−") { changerLaTaille(-1) })
        addView(mesureTexte.apply {
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#1C1C1C"))
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        })
        addView(bouton("A+") { changerLaTaille(1) })
        addView(basculePage.apply {
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            minHeight = dp(44)
            setPadding(dp(10), 0, dp(4), 0)
            setTextColor(Color.parseColor("#003876"))
            isClickable = true
            setOnClickListener {
                pleinePage = !pleinePage
                retenirLeConfort()
                direLeConfort()
                allerA(page)
            }
        })
    }

    private fun bouton(signe: String, action: () -> Unit) = TextView(context).apply {
        text = signe
        textSize = 18f
        setTypeface(null, Typeface.BOLD)
        gravity = Gravity.CENTER
        minWidth = dp(48)
        minHeight = dp(44)
        setTextColor(Color.parseColor("#003876"))
        isClickable = true
        setOnClickListener { action() }
    }

    /** Cinq crans, du plus serré au plus grand : au-delà, la page n'est plus qu'un mot. */
    private fun changerLaTaille(sens: Int) {
        val crans = listOf(0.85f, 1f, 1.15f, 1.3f, 1.5f)
        val i = crans.indexOfFirst { it >= facteurTexte - 0.01f }.coerceAtLeast(0)
        val neuf = crans[(i + sens).coerceIn(0, crans.size - 1)]
        if (neuf == facteurTexte) return
        facteurTexte = neuf
        retenirLeConfort()
        direLeConfort()
        if (!pleinePage) allerA(page)
    }

    private fun direLeConfort() {
        mesureTexte.text = context.getString(
            R.string.mag_taille_texte, Math.round(facteurTexte * 100)
        )
        basculePage.text = context.getString(
            if (pleinePage) R.string.mag_texte_adapte else R.string.mag_page_entiere
        )
        mesureTexte.alpha = if (pleinePage) 0.4f else 1f
    }

    private fun fleche(signe: String, action: () -> Unit) = TextView(context).apply {
        text = signe
        textSize = 26f
        gravity = Gravity.CENTER
        minWidth = dp(56)
        minHeight = dp(44)
        setTextColor(Color.parseColor("#003876"))
        isClickable = true
        setOnClickListener { action() }
    }

    /**
     * Couché, le titre et la croix descendent dans la barre du bas : deux
     * barres mangeaient 300 px des 1080 de hauteur, et c'est la hauteur qui
     * manque. La barre du haut reste, vidée : elle porte encore l'écart de la
     * barre d'état, que personne d'autre ne tiendrait.
     */
    private fun ajusterLesBarres() {
        val couche = serrees()
        barreHaut.getChildAt(0)?.visibility = if (couche) View.GONE else View.VISIBLE
        barreHaut.getChildAt(1)?.visibility = if (couche) View.GONE else View.VISIBLE
        croixBasse.visibility = if (couche) View.VISIBLE else View.GONE
    }

    /**
     * Une WebView par page affichée. Debout, elle reçoit la mise en page
     * téléphone ; couchée, elle montre la page telle qu'elle est dessinée,
     * ramenée à la fenêtre, et le pincement sert à y entrer.
     */
    private fun nouvelleVue(rang: Int): WebView = WebView(context).apply {
        settings.javaScriptEnabled = true
        // Sans cette ligne, le <meta viewport width=794> des pages fixes de
        // l'EPUB est obéi et tout s'affiche à la largeur d'un A4. Les deux
        // modes mesurent eux-mêmes la fenêtre, dans telephone-page.js.
        settings.useWideViewPort = false
        settings.loadWithOverviewMode = false
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        setBackgroundColor(Color.WHITE)
        webViewClient = object : WebViewClient() {
            private var echelleDepart = 0f

            override fun shouldInterceptRequest(
                v: WebView, requete: WebResourceRequest
            ): WebResourceResponse? = servir(requete.url.host, requete.url.path)

            override fun onScaleChanged(v: WebView, avant: Float, apres: Float) {
                if (echelleDepart <= 0f) echelleDepart = apres
                zoome = apres > echelleDepart * 1.05f
            }

            override fun onPageFinished(v: WebView, url: String) {
                echelleDepart = 0f
                zoome = false
                // La page arrive en A4 : on la met en place avant de la
                // montrer, sinon on voit le magazine en tout petit pendant un
                // éclair.
                val pose = if (pleinePage) {
                    // La fenêtre est donnée en pixels CSS : la mesurer depuis
                    // la page donnerait l'ancien viewport, pas le nouveau.
                    val d = v.resources.displayMetrics.density
                    val cote = cotes.getOrElse(rang) { "seule" }
                    "Telephone.pageEntiere(${(v.width / d).toInt()}," +
                        "${(v.height / d).toInt()},'$cote');"
                } else {
                    "Telephone.mettreEnPage(1,Telephone.largeurEcranMM()," +
                        "${echelleTexte()});Telephone.repli();"
                }
                v.evaluateJavascript(
                    miseEnPage + "\n;(function(){try{" + pose +
                        "}catch(e){console.log('mise en page : '+e)}})();"
                ) { v.animate().alpha(1f).setDuration(120).start() }
            }
        }
    }

    /** Le glissement du doigt est écouté sans être volé aux pages. */
    override fun dispatchTouchEvent(evenement: MotionEvent): Boolean {
        gestes.onTouchEvent(evenement)
        return super.dispatchTouchEvent(evenement)
    }

    /**
     * L'activité ne se recrée pas sous le lecteur : c'est ici qu'on passe
     * d'une page à une double page, et inversement.
     */
    override fun onConfigurationChanged(nouvelle: Configuration) {
        super.onConfigurationChanged(nouvelle)
        val desormais = nouvelle.orientation == Configuration.ORIENTATION_LANDSCAPE
        if (desormais == double) return
        double = desormais
        ajusterLesBarres()
        allerA(page)
    }

    /** Sert un fichier du zip, ou `null` pour laisser la WebView se débrouiller. */
    private fun servir(hote: String?, chemin: String?): WebResourceResponse? {
        if (hote != HOTE || chemin == null) return null
        val interne = chemin.trimStart('/')
        val archive = zip ?: return null
        return try {
            val entree = archive.getEntry(interne) ?: return vide()
            WebResourceResponse(typeDe(interne), "utf-8", archive.getInputStream(entree))
        } catch (e: Exception) {
            Log.w(TAG, "fichier illisible : $interne", e)
            vide()
        }
    }

    private fun vide() = WebResourceResponse(
        "text/plain", "utf-8", ByteArrayInputStream(ByteArray(0))
    )

    // ----------------------------------------------------------------- pages

    private fun ouvrirLeNumero() {
        val fichier = Magazine.fichier(context, numero)
        try {
            val archive = ZipFile(fichier)
            zip = archive
            val racine = archive.entries().asSequence()
                .map { it.name }.firstOrNull { it.endsWith(".opf") }
                ?: throw IllegalStateException("pas de .opf")
            val opf = archive.getInputStream(archive.getEntry(racine))
                .bufferedReader().use { it.readText() }
            pages = pagesDuDos(opf, racine.substringBeforeLast('/', ""))
        } catch (e: Exception) {
            Log.e(TAG, "numéro illisible : ${numero.id}", e)
            pages = emptyList()
        }
        if (pages.isEmpty()) {
            titrePage.text = context.getString(R.string.mag_illisible)
            return
        }
        allerA(derniereLue())
    }

    private fun derniereLue(): Int = context
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getInt("page_${numero.id}", 0)
        .coerceIn(0, pages.size - 1)

    private fun lireLeConfort() {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        pleinePage = p.getBoolean("page_entiere", false)
        facteurTexte = p.getFloat("taille_texte", 1f).coerceIn(0.85f, 1.5f)
    }

    private fun retenirLeConfort() = context
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit().putBoolean("page_entiere", pleinePage)
        .putFloat("taille_texte", facteurTexte).apply()

    private fun retenirLaPage() = context
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit().putInt("page_${numero.id}", page).apply()

    /** Les pages montrées en ce moment : une debout, une ou deux couché. */
    private fun montrees(): List<Int> =
        if (double) doublePage(page, pages.size) else listOf(page)

    /** Va à la page demandée, en restant dans le numéro. */
    fun allerA(voulue: Int) {
        if (pages.isEmpty()) return
        page = voulue.coerceIn(0, pages.size - 1)
        retenirLaPage()
        val montrees = montrees()
        cotes.clear()
        if (montrees.size == 2) cotes.addAll(listOf("gauche", "droite")) else cotes.add("seule")
        val pagination = if (montrees.size == 2) {
            context.getString(
                R.string.mag_pages_sur, montrees[0] + 1, montrees[1] + 1, pages.size
            )
        } else {
            context.getString(R.string.mag_page_sur, montrees[0] + 1, pages.size)
        }
        titrePage.text = if (serrees()) "${numero.titre} · $pagination" else pagination
        // Les réglages d'une WebView ne se changent pas utilement sous une page
        // déjà chargée : on refait les vues quand le mode change. Tourner une
        // page, en revanche, les garde : en refaire une à chaque fois coûte
        // une centaine de millisecondes, et le doigt les sent.
        if (vues.size != montrees.size || modeDesVues != double) {
            for (v in vues) { v.stopLoading(); v.destroy() }
            vues.clear()
            corps.removeAllViews()
            repeat(montrees.size) { rang ->
                val v = nouvelleVue(rang)
                vues += v
                corps.addView(v, LayoutParams(0, LayoutParams.MATCH_PARENT, 1f))
            }
            modeDesVues = double
        }
        for ((i, n) in montrees.withIndex()) {
            vues[i].alpha = 0f
            vues[i].loadUrl("https://$HOTE/${pages[n]}")
        }
    }

    /** Tourne d'une page, ou d'une double page quand le téléphone est couché. */
    private fun tourner(sens: Int) {
        if (pages.isEmpty()) return
        val montrees = montrees()
        val suivante =
            if (sens > 0) montrees.last() + 1 else montrees.first() - 1
        if (suivante < 0 || suivante > pages.size - 1) return
        allerA(suivante)
    }

    /** Le retour fait reculer d'une page, et ne ferme qu'à la première. */
    fun reculer(): Boolean {
        if (montrees().first() <= 0) return false
        tourner(-1)
        return true
    }

    fun liberer() {
        for (v in vues) { v.stopLoading(); v.destroy() }
        vues.clear()
        try { zip?.close() } catch (e: Exception) { Log.w(TAG, "zip déjà fermé", e) }
        zip = null
    }
}
