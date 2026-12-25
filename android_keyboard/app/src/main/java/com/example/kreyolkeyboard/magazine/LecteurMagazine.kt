package com.example.kreyolkeyboard.magazine

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.util.Log
import android.view.Gravity
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView
import java.io.ByteArrayInputStream
import java.util.zip.ZipFile

/**
 * La lecture d'un numéro, page par page, dans une WebView.
 *
 * **Le magazine est écrit une seule fois, en A4.** Montrer cette page entière
 * sur un téléphone donne un texte de l'ordre de 9 sp : on ne lit pas, on
 * zoome. La page est donc refaite ici à la largeur de l'écran, bloc par bloc,
 * par `magazine/telephone-page.js` : chaque bloc de texte est repris seul et
 * remis à la largeur de l'écran, si bien qu'il garde sa taille absolue et se
 * replie, ce qui le ramène autour de 18 sp ; ce qui ne peut pas se replier
 * (une scène dessinée, une grille) devient une vue, c'est-à-dire la page
 * cadrée sur ce morceau, à l'échelle et toujours en vectoriel.
 *
 * **C'est le même fichier que celui qui fabrique les pages du site** : les
 * règles de mise en page vivent à un seul endroit, et ce qu'on voit ici est ce
 * que le site montrerait.
 *
 * Trois choses sont structurantes :
 *
 * - **L'EPUB est servi depuis son zip, sans être déballé** : une archive de
 *   4 Mo déballée en ferait autant de plus sur le téléphone, pour rien. Les
 *   requêtes de la WebView sont interceptées et lues dans le zip.
 * - **Les pages viennent du dos de l'EPUB** (`<spine>`), jamais d'un nom
 *   deviné : un numéro qui n'aurait pas seize pages, ou qui les nommerait
 *   autrement, se lirait quand même.
 * - **`useWideViewPort = false`** : une page d'EPUB en pages fixes annonce
 *   `<meta viewport width=794>`, et la WebView la rendrait à cette largeur,
 *   donc en tout petit. Sans cette ligne, rien de ce qui précède ne sert.
 *
 * Mesuré sur un Redmi, WebView d'Android : refaire la page coûte 7 à 10 ms,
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
         * où chaque élément se trouve, le dos dit dans quel ordre on les lit.
         */
        internal fun pagesDuDos(opf: String, dossier: String): List<String> {
            val manifeste = Regex("""<item\s[^>]*?id="([^"]+)"[^>]*?href="([^"]+)"""")
                .findAll(opf).associate { it.groupValues[1] to it.groupValues[2] }
            return Regex("""<itemref\s[^>]*?idref="([^"]+)"""")
                .findAll(opf).mapNotNull { manifeste[it.groupValues[1]] }
                .map { if (dossier.isEmpty()) it else "$dossier/$it" }
                .toList()
        }
    }

    private val vue = WebView(contexte)
    private val barreHaut: LinearLayout by lazy { getChildAt(0) as LinearLayout }
    private val titrePage = TextView(contexte)
    private var zip: ZipFile? = null
    private var pages: List<String> = emptyList()
    private var page = 0
    private val miseEnPage: String by lazy {
        contexte.assets.open("magazine/telephone-page.js").bufferedReader().use { it.readText() }
    }

    init {
        orientation = VERTICAL
        setBackgroundColor(Color.WHITE)
        addView(barreDuHaut())
        addView(vue, LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f))
        addView(barreDuBas())
        preparerLaVue()
        ouvrirLeNumero()
    }

    // ------------------------------------------------------------------ vues

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun barreDuHaut() = LinearLayout(context).apply {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setBackgroundColor(Color.parseColor("#003876"))
        setPadding(dp(12), dp(10), dp(8), dp(10))
        addView(TextView(context).apply {
            text = numero.titre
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
            setPadding(dp(16), 0, dp(8), 0)
            minWidth = dp(48)
            minHeight = dp(48)
            gravity = Gravity.CENTER
            isClickable = true
            contentDescription = context.getString(android.R.string.cancel)
            setOnClickListener { quandOnFerme() }
        })
    }

    private fun barreDuBas() = LinearLayout(context).apply {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setBackgroundColor(Color.parseColor("#EDE6DA"))
        addView(fleche("‹") { allerA(page - 1) })
        addView(titrePage.apply {
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#1C1C1C"))
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        })
        addView(fleche("›") { allerA(page + 1) })
    }

    private fun fleche(signe: String, action: () -> Unit) = TextView(context).apply {
        text = signe
        textSize = 26f
        gravity = Gravity.CENTER
        minWidth = dp(56)
        minHeight = dp(48)
        setTextColor(Color.parseColor("#003876"))
        isClickable = true
        setOnClickListener { action() }
    }

    private fun preparerLaVue() {
        vue.settings.javaScriptEnabled = true
        // Sans cette ligne, le <meta viewport width=794> des pages fixes de
        // l'EPUB est obéi et tout s'affiche à la largeur d'un A4.
        vue.settings.useWideViewPort = false
        vue.settings.loadWithOverviewMode = false
        vue.settings.builtInZoomControls = true
        vue.settings.displayZoomControls = false
        vue.settings.allowFileAccess = false
        vue.settings.allowContentAccess = false
        vue.setBackgroundColor(Color.WHITE)
        vue.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                v: WebView, requete: WebResourceRequest
            ): WebResourceResponse? = servir(requete.url.host, requete.url.path)

            override fun onPageFinished(v: WebView, url: String) {
                // La page arrive en A4 ; on la refait avant de la montrer,
                // sinon on voit le magazine en tout petit pendant un éclair.
                v.evaluateJavascript(
                    miseEnPage + "\n;(function(){try{" +
                        "Telephone.mettreEnPage(1,Telephone.largeurEcranMM());" +
                        "Telephone.repli();" +
                        "}catch(e){console.log('mise en page : '+e)}})();"
                ) { vue.animate().alpha(1f).setDuration(120).start() }
            }
        }
    }

    /** Sert un fichier du zip, ou `null` pour laisser la WebView se débrouiller. */
    private fun servir(hote: String?, chemin: String?): WebResourceResponse? {
        if (hote != HOTE || chemin == null) return null
        val interne = chemin.trimStart('/')
        if (interne == "telephone-page.js") return null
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
            titrePage.text = context.getString(
                com.example.kreyolkeyboard.R.string.mag_illisible
            )
            return
        }
        allerA(derniereLue())
    }

    private fun derniereLue(): Int = context
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getInt("page_${numero.id}", 0)
        .coerceIn(0, pages.size - 1)

    private fun retenirLaPage() = context
        .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit().putInt("page_${numero.id}", page).apply()

    /** Va à la page demandée, en restant dans le numéro. */
    fun allerA(voulue: Int) {
        if (pages.isEmpty()) return
        val cible = voulue.coerceIn(0, pages.size - 1)
        page = cible
        retenirLaPage()
        titrePage.text = context.getString(
            com.example.kreyolkeyboard.R.string.mag_page_sur, cible + 1, pages.size
        )
        vue.alpha = 0f
        vue.scrollTo(0, 0)
        vue.loadUrl("https://$HOTE/${pages[cible]}")
    }

    /** Écarte la barre du haut de la barre d'état, quand elle devient le premier élément. */
    fun ecarterDuHaut(hauteur: Int) {
        barreHaut.setPadding(
            barreHaut.paddingLeft, barreHaut.paddingTop + hauteur,
            barreHaut.paddingRight, barreHaut.paddingBottom
        )
    }

    /** Le retour fait reculer d'une page, et ne ferme qu'à la première. */
    fun reculer(): Boolean {
        if (page <= 0) return false
        allerA(page - 1)
        return true
    }

    fun liberer() {
        vue.stopLoading()
        vue.destroy()
        try { zip?.close() } catch (e: Exception) { Log.w(TAG, "zip déjà fermé", e) }
        zip = null
    }
}
