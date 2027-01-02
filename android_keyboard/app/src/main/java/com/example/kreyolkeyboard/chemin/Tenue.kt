package com.example.kreyolkeyboard.chemin

import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.FicheComplete
import com.example.kreyolkeyboard.carnet.Pochette
import com.example.kreyolkeyboard.carnet.Sensations
import com.example.kreyolkeyboard.carnet.SonDuMot

/**
 * L'appui long, de bout en bout : l'objet qu'on tient, la scène qu'il joue,
 * la [Pancarte] qui s'ouvre près de lui, et la carte qui tombe parfois.
 *
 * L'objet reste en place tant que sa pancarte est ouverte. Elle se ferme
 * d'elle-même après le temps de la lire, compté à partir du doigt levé, ou
 * dès qu'on touche ailleurs.
 */
internal class Tenue(
    private val cadre: FrameLayout,
    private val carte: VueChemin,
    private val vie: VieDuChemin,
    /** Ce qui reste visible de la carte, entre le haut de l'écran et la fiche. */
    private val libre: () -> IntRange,
    private val offrir: (String) -> Unit
) {
    private val ctx = cadre.context
    private val d = ctx.resources.displayMetrics.density
    private val enLb = ctx.getString(R.string.code_langue) == "lb"

    internal var pancarte: Pancarte? = null
        private set
    private var presse = false
    private var conduite = false

    /** Une carte gagnée, remise quand la pancarte se ferme. */
    private var gagnee: String? = null

    private val fermer = Runnable { ranger() }

    /** Pour les tests et les films : la scène imposée, au lieu de la suivante. */
    internal var scenario: (() -> Rencontres.Rencontre)? = null

    init {
        carte.surTenir = ::tenir
        carte.surGlisser = ::glisser
        carte.surLacher = ::lacher
        vie.surToucher = ::ranger
        vie.tram.fanion = Rencontres.marque(ctx, Rencontres.Objet.TRAM)
    }

    private fun tenir(o: Rencontres.Objet, x: Float, y: Float) {
        ranger()
        presse = true
        val r = scenario?.invoke() ?: Rencontres.suivante(ctx, o)
        gagnee = if (scenario != null) null else Rencontres.carte(ctx, o, r) { Carnet.contient(ctx, it) }
        vie.tram.retenu = true
        Tact.jouer(cadre, Tact.Motif.ETIQUETTE)
        val p = Pancarte(ctx, vie.nuit)
        pancarte = p
        montrer(p, o, r.scene, x, y)
        cadre.addView(p, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            marginStart = (14f * d).toInt(); marginEnd = (14f * d).toInt()
        })
        // Au-dessus de ce qu'on tient, là où le doigt ne la cache pas ; dessous faute de place.
        val objet = vie.yALEcran(y)
        fun poser() {
            val place = libre()
            val dessus = objet - 46f * d - p.height
            p.translationY = (if (dessus >= place.first) dessus else objet + 46f * d)
                .coerceIn(place.first.toFloat(), (place.last - p.height).coerceAtLeast(place.first).toFloat())
        }
        p.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> poser() }
        if (!Pochette.animationsReduites(ctx)) {
            p.alpha = 0f
            p.animate().alpha(1f).setDuration(140L).start()
        }
        vie.invalidate()
    }

    private fun sens(r: Int?) = if (enLb || r == null) null else ctx.getString(r)
    private fun Pancarte.dire(l: Paroles.Ligne) = dire(l.lb, sens(l.sens))

    private fun montrer(p: Pancarte, o: Rencontres.Objet, scene: Rencontres.Scene, x: Float, y: Float) {
        val dit = Paroles.de(o)
        fun question(q: Paroles.Question) {
            p.dire(q.lb, sens(q.sens))
            p.proposer(q.choix.toList().shuffled(), q.choix.first(), ::reussi)
        }
        fun epeler(mot: String, lettres: String) = p.epeler(mot, melees(lettres, mot),
            { Sensations.jouer(cadre, Sensations.Geste.LETTRE) }, ::reussi)
        when (scene) {
            Rencontres.Scene.MOT -> p.dire(dit.mot)
            Rencontres.Scene.PHRASE -> p.dire(dit.phrase)
            Rencontres.Scene.ARTICLE -> question(dit.article)
            Rencontres.Scene.VISITE -> { p.dire(dit.visite); jouer(Tram.Spectacle.RETARDATAIRE) }
            Rencontres.Scene.ECOUTE -> ecouter(p, dit)
            Rencontres.Scene.VOISIN -> p.dire(dit.voisin)
            Rencontres.Scene.TROU -> question(dit.trou)
            Rencontres.Scene.SAVOIR -> p.dire(dit.savoir)
            Rencontres.Scene.IMPREVU -> { p.dire(dit.imprevu); jouer(Tram.Spectacle.CHAT) }
            Rencontres.Scene.MARQUE -> { p.dire(dit.marque); vie.tram.fanion = true }
            Rencontres.Scene.LETTRES -> { p.dire("", sens(dit.mot.sens)); epeler(dit.lettres, dit.lettres) }
            Rencontres.Scene.MOMENT -> when {
                vie.nuit -> { p.dire(dit.nuit); jouer(Tram.Spectacle.LUMIERES) }
                Saisons.neige(Chemin.Monde.STAD.ordinal) > .1f -> { p.dire(dit.hiver); jouer(Tram.Spectacle.NEIGE) }
                else -> { p.dire(dit.jour); jouer(Tram.Spectacle.REFLET) }
            }
            Rencontres.Scene.REPONSE -> {
                // Le tram sonne, et toute la ville haute lui répond.
                p.dire(dit.reponse)
                vie.tram.toucher()
                Tact.jouer(cadre, Tact.Motif.TRAM)
                cadre.postDelayed({
                    if (pancarte === p) { vie.touchers.sonner(carte); Tact.jouer(cadre, Tact.Motif.CLOCHES) }
                }, 700L)
            }
            Rencontres.Scene.DEVINETTE -> question(dit.devinette)
            Rencontres.Scene.MOT_RARE -> p.dire(dit.motRare)
            Rencontres.Scene.CONDUITE -> {
                p.dire("←  ${dit.image}  →", null)
                conduite = true
                glisser(x, y)
            }
            Rencontres.Scene.HISTOIRE -> raconter(p, dit.histoire, 0)
            Rencontres.Scene.SANS_AIDE -> { p.dire("", dit.image); epeler(dit.lettres, dit.lettres + dit.leurres) }
            Rencontres.Scene.MERVEILLE -> { p.dire(dit.merveille); vie.tram.redevenirAncien() }
            Rencontres.Scene.SOUVENIR -> p.dire(dit.mot)
        }
    }

    private fun jouer(s: Tram.Spectacle) {
        if (!Pochette.animationsReduites(ctx)) vie.tram.jouer(s)
    }

    /** Les lettres mêlées, jamais déjà dans l'ordre. */
    private fun melees(lettres: String, mot: String): List<Char> {
        var l = lettres.toList().shuffled()
        if (l.joinToString("").startsWith(mot)) l = l.drop(1) + l.first()
        return l
    }

    private fun raconter(p: Pancarte, histoire: List<Paroles.Ligne>, rang: Int) {
        p.dire(histoire[rang])
        if (rang + 1 < histoire.size) p.agir("›", ctx.getString(R.string.chemin_continuer)) {
            raconter(p, histoire, rang + 1)
            compter()
        }
    }

    /** Le mot dit par le LOD, s'il est au téléphone ou qu'il y a un réseau ; sinon, une phrase de plus. */
    private fun ecouter(p: Pancarte, dit: Paroles) {
        p.dire(dit.mot)
        val app = ctx.applicationContext
        Thread {
            val article = runCatching { SonDuMot.article(app, dit.son) }.getOrNull()
            cadre.post {
                if (pancarte !== p) return@post
                if (article == null || !FicheComplete.motAudible(ctx, article)) { p.dire(dit.secours); return@post }
                p.agir("🔊", ctx.getString(R.string.fiche_ecouter)) { b ->
                    FicheComplete.jouerMot(ctx, article, b)
                    compter()
                }
                p.boutons.last().performClick()
            }
        }.start()
    }

    private fun reussi() {
        Sensations.jouer(cadre, Sensations.Geste.MOT_TROUVE)
        cadre.removeCallbacks(fermer)
        cadre.postDelayed(fermer, 1_600L)
    }

    private fun glisser(x: Float, y: Float) {
        if (conduite) vie.tram.cible = vie.tram.placeDe(carte.rails, x, y)
    }

    private fun lacher() {
        presse = false
        conduite = false
        vie.tram.cible = null
        compter()
    }

    /** Le temps de lire, doigt levé. */
    private fun compter() {
        cadre.removeCallbacks(fermer)
        val p = pancarte ?: return
        if (presse) return
        cadre.postDelayed(fermer, if (p.attend) 25_000L else 2_600L + 55L * p.mot.length)
    }

    /** Ferme la pancarte, et remet la carte gagnée. */
    fun ranger() {
        cadre.removeCallbacks(fermer)
        val p = pancarte ?: return
        pancarte = null
        conduite = false
        vie.tram.cible = null
        vie.tram.retenu = false
        cadre.removeView(p)
        gagnee?.let { gagnee = null; offrir(it) }
    }

    /** L'écran s'en va : rien ne doit rester ouvert, et une carte gagnée ne se perd pas. */
    fun quitter() {
        val mot = gagnee
        gagnee = null
        ranger()
        if (mot != null) {
            val app = ctx.applicationContext
            Thread { Carnet.ajouter(app, mot, com.example.kreyolkeyboard.carnet.JeuCarte.VOYAGE) }.start()
        }
    }

    internal val vue: View? get() = pancarte
}
