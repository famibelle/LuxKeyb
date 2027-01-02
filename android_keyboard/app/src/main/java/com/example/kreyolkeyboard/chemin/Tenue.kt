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
import kotlin.math.hypot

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
    private val langue = ctx.getString(R.string.code_langue)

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
        vie.pavois = Rencontres.marque(ctx, Rencontres.Objet.PENICHE)
        vie.bouee = Rencontres.marque(ctx, Rencontres.Objet.BATEAU)
        carte.post { poserLesMarques() }
    }

    /** Ce que la planche garde des rencontres passées, là où on l'a reçu. */
    private fun poserLesMarques() {
        for (o in Rencontres.Objet.values()) {
            val s = sortes(o)?.marque ?: continue
            val (fx, fy) = Rencontres.placeDeLaMarque(ctx, o) ?: continue
            vie.apparitions.marques[s] = fx * carte.width to fy * carte.height
        }
        vie.invalidate()
    }

    /** Ce que chaque objet fait paraître, scène par scène. Le tram a les siennes ([Tram.Spectacle]). */
    private class Sortes(
        val visite: Apparitions.Sorte, val imprevu: Apparitions.Sorte, val marque: Apparitions.Sorte,
        val nuit: Apparitions.Sorte, val hiver: Apparitions.Sorte, val jour: Apparitions.Sorte,
        val reponse: Apparitions.Sorte, val merveille: Apparitions.Sorte
    )

    private fun sortes(o: Rencontres.Objet): Sortes? = when (o) {
        Rencontres.Objet.TRAM -> null
        Rencontres.Objet.EAU -> Sortes(
            Apparitions.Sorte.HERON, Apparitions.Sorte.BOTTE, Apparitions.Sorte.CANARD, Apparitions.Sorte.LUNE,
            Apparitions.Sorte.GLACE, Apparitions.Sorte.SOLEIL, Apparitions.Sorte.PLUIE, Apparitions.Sorte.CASTOR
        )
        Rencontres.Objet.ARBRE -> Sortes(
            Apparitions.Sorte.ECUREUIL, Apparitions.Sorte.RENARD, Apparitions.Sorte.NID, Apparitions.Sorte.CHOUETTE,
            Apparitions.Sorte.NEIGE, Apparitions.Sorte.OMBRE, Apparitions.Sorte.VENT, Apparitions.Sorte.ENVOL
        )
        Rencontres.Objet.TUERM -> Sortes(
            Apparitions.Sorte.PIGEONS, Apparitions.Sorte.BALLON, Apparitions.Sorte.ETOILE, Apparitions.Sorte.LUMIERE,
            Apparitions.Sorte.NEIGE, Apparitions.Sorte.SOLEIL, Apparitions.Sorte.MUSIQUE, Apparitions.Sorte.ARTIFICE
        )
        Rencontres.Objet.HEICHUEWEN -> Sortes(
            Apparitions.Sorte.OUVRIER, Apparitions.Sorte.COEUR, Apparitions.Sorte.FLEUR, Apparitions.Sorte.CHALEUR,
            Apparitions.Sorte.NEIGE, Apparitions.Sorte.SOLEIL, Apparitions.Sorte.ECLAIR, Apparitions.Sorte.VAPEUR
        )
        Rencontres.Objet.PENICHE -> Sortes(
            Apparitions.Sorte.MATELOT, Apparitions.Sorte.LINGE, Apparitions.Sorte.FANION, Apparitions.Sorte.LUMIERE,
            Apparitions.Sorte.NEIGE, Apparitions.Sorte.MOUETTES, Apparitions.Sorte.VAGUE, Apparitions.Sorte.BALEINE
        )
        Rencontres.Objet.BATEAU -> Sortes(
            Apparitions.Sorte.PECHEUR, Apparitions.Sorte.BOUTEILLE, Apparitions.Sorte.BOUEE, Apparitions.Sorte.LUNE,
            Apparitions.Sorte.GLACE, Apparitions.Sorte.SOLEIL, Apparitions.Sorte.VOILE, Apparitions.Sorte.MONSTRE
        )
        Rencontres.Objet.CASCADE -> Sortes(
            Apparitions.Sorte.PIERRE, Apparitions.Sorte.TRESOR, Apparitions.Sorte.GRENOUILLE, Apparitions.Sorte.LUNE,
            Apparitions.Sorte.STALACTITES, Apparitions.Sorte.ARC_EN_CIEL, Apparitions.Sorte.BROUILLARD, Apparitions.Sorte.PRINCE
        )
        Rencontres.Objet.MAISON -> Sortes(
            Apparitions.Sorte.CHAT, Apparitions.Sorte.FANTOME, Apparitions.Sorte.CIGOGNE, Apparitions.Sorte.LUMIERE,
            Apparitions.Sorte.BONHOMME, Apparitions.Sorte.SOLEIL, Apparitions.Sorte.GATEAU, Apparitions.Sorte.MAISON_VOLANTE
        )
        Rencontres.Objet.BUSE -> Sortes(
            Apparitions.Sorte.LIEVRE, Apparitions.Sorte.AVION, Apparitions.Sorte.PLUME, Apparitions.Sorte.LUNE,
            Apparitions.Sorte.NEIGE, Apparitions.Sorte.NUAGE, Apparitions.Sorte.VENT, Apparitions.Sorte.DRAGON
        )
        Rencontres.Objet.MARTIN -> Sortes(
            Apparitions.Sorte.PLONGEON, Apparitions.Sorte.BULLES, Apparitions.Sorte.PERCHOIR, Apparitions.Sorte.LUNE,
            Apparitions.Sorte.GLACE, Apparitions.Sorte.SOLEIL, Apparitions.Sorte.MUSIQUE, Apparitions.Sorte.COLIBRI
        )
        Rencontres.Objet.DEMOISELLE -> Sortes(
            Apparitions.Sorte.ARAIGNEE, Apparitions.Sorte.HELICOPTERE, Apparitions.Sorte.NENUPHAR, Apparitions.Sorte.LUNE,
            Apparitions.Sorte.GLACE, Apparitions.Sorte.SOLEIL, Apparitions.Sorte.VENT, Apparitions.Sorte.FEE
        )
        Rencontres.Objet.PAPILLON -> Sortes(
            Apparitions.Sorte.CHENILLE, Apparitions.Sorte.ABEILLE, Apparitions.Sorte.ROSE, Apparitions.Sorte.LUNE,
            Apparitions.Sorte.NEIGE, Apparitions.Sorte.SOLEIL, Apparitions.Sorte.FLEURS, Apparitions.Sorte.ESSAIM
        )
        Rencontres.Objet.HIRONDELLE -> Sortes(
            Apparitions.Sorte.AUTO, Apparitions.Sorte.PARAPLUIE, Apparitions.Sorte.FIL, Apparitions.Sorte.LUNE,
            Apparitions.Sorte.NEIGE, Apparitions.Sorte.NUAGE, Apparitions.Sorte.PLUIE, Apparitions.Sorte.MONDE
        )
        Rencontres.Objet.LUCIOLE -> Sortes(
            Apparitions.Sorte.HERISSON, Apparitions.Sorte.CHAUVE_SOURIS, Apparitions.Sorte.LANTERNE, Apparitions.Sorte.FILANTE,
            Apparitions.Sorte.NEIGE, Apparitions.Sorte.SOLEIL, Apparitions.Sorte.LUMIERE, Apparitions.Sorte.MOUTONS
        )
    }

    private var tenu = Rencontres.Objet.TRAM
    private var ancreX = 0f
    private var ancreY = 0f
    private var traceX = 0f
    private var traceY = 0f

    private val anime get() = !Pochette.animationsReduites(ctx)

    /** Fait paraître [s] près de ce qu'on tient, ou joue [tram] si c'est lui. */
    private fun paraitre(s: Apparitions.Sorte?, tram: Tram.Spectacle?) {
        if (!anime) return
        if (s != null) vie.apparitions.paraitre(s, ancreX, ancreY) else if (tram != null) vie.tram.jouer(tram)
    }

    private fun tenir(o: Rencontres.Objet, x: Float, y: Float) {
        ranger()
        presse = true
        val r = scenario?.invoke() ?: Rencontres.suivante(ctx, o)
        gagnee = if (scenario != null) null else Rencontres.carte(ctx, o, r) { Carnet.contient(ctx, it) }
        tenu = o
        vie.ancre(o, x, y).let { ancreX = it.first; ancreY = it.second }
        vie.retenir(o, x, y)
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
        // Une apparition prend la place du dessus : la pancarte passe alors dessous.
        val tram = o == Rencontres.Objet.TRAM
        val objet = vie.yALEcran(if (tram) y else ancreY)
        fun poser() {
            val place = libre()
            val dessus = objet - 46f * d - p.height
            val dessous = (if (tram) objet else maxOf(objet, vie.yALEcran(y))) + 46f * d
            p.translationY = (if (if (tram) dessus >= place.first else dessous + p.height > place.last) dessus else dessous)
                .coerceIn(place.first.toFloat(), (place.last - p.height).coerceAtLeast(place.first).toFloat())
        }
        p.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> poser() }
        if (!Pochette.animationsReduites(ctx)) {
            p.alpha = 0f
            p.animate().alpha(1f).setDuration(140L).start()
        }
        vie.invalidate()
    }

    private fun Pancarte.dire(l: Paroles.Ligne) = dire(l.lb, l.en(langue))

    private fun montrer(p: Pancarte, o: Rencontres.Objet, scene: Rencontres.Scene, x: Float, y: Float) {
        val dit = Paroles.de(o)
        val s = sortes(o)
        fun question(q: Paroles.Question) {
            p.dire(q.enonce)
            p.proposer(q.choix.toList().shuffled(), q.choix.first(), ::reussi)
        }
        fun epeler(mot: String, lettres: String) = p.epeler(mot, melees(lettres, mot),
            { Sensations.jouer(cadre, Sensations.Geste.LETTRE) }, ::reussi)
        when (scene) {
            Rencontres.Scene.MOT -> p.dire(dit.mot)
            Rencontres.Scene.PHRASE -> p.dire(dit.phrase)
            Rencontres.Scene.ARTICLE -> question(dit.article)
            Rencontres.Scene.VISITE -> { p.dire(dit.visite); paraitre(s?.visite, Tram.Spectacle.RETARDATAIRE) }
            Rencontres.Scene.ECOUTE -> ecouter(p, dit)
            Rencontres.Scene.VOISIN -> p.dire(dit.voisin)
            Rencontres.Scene.TROU -> question(dit.trou)
            Rencontres.Scene.SAVOIR -> p.dire(dit.savoir)
            Rencontres.Scene.IMPREVU -> { p.dire(dit.imprevu); paraitre(s?.imprevu, Tram.Spectacle.CHAT) }
            Rencontres.Scene.MARQUE -> {
                p.dire(dit.marque)
                when (o) {
                    Rencontres.Objet.TRAM -> vie.tram.fanion = true
                    Rencontres.Objet.PENICHE -> vie.pavois = true
                    Rencontres.Objet.BATEAU -> vie.bouee = true
                    else -> {
                        val (mx, my) = when (o) {
                            Rencontres.Objet.EAU, Rencontres.Objet.ARBRE, Rencontres.Objet.TUERM, Rencontres.Objet.MAISON -> ancreX to ancreY
                            // Au pied du fourneau, la fleur pousse à côté, non devant.
                            Rencontres.Objet.HEICHUEWEN -> ancreX + 17f * d to ancreY
                            Rencontres.Objet.CASCADE -> vie.placeLibre(o, ancreX + 24f * d, ancreY + 12f * d)
                            else -> vie.placeLibre(o, ancreX, ancreY + 22f * d)
                        }
                        Rencontres.marquer(ctx, o, mx / carte.width, my / carte.height)
                        vie.apparitions.marques[s!!.marque] = mx to my
                    }
                }
            }
            Rencontres.Scene.LETTRES -> { p.dire("", dit.lettres.en(langue)); epeler(dit.lettres.lb, dit.lettres.lb) }
            Rencontres.Scene.MOMENT -> when {
                vie.nuit -> { p.dire(dit.nuit); paraitre(s?.nuit, Tram.Spectacle.LUMIERES) }
                Saisons.hiver() > .1f -> { p.dire(dit.hiver); paraitre(s?.hiver, Tram.Spectacle.NEIGE) }
                else -> { p.dire(dit.jour); paraitre(s?.jour, Tram.Spectacle.REFLET) }
            }
            Rencontres.Scene.REPONSE -> {
                // Le tram sonne, et toute la ville haute lui répond.
                p.dire(dit.reponse)
                if (s != null) { paraitre(s.reponse, null); repondre(o); return }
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
                traceX = -1e6f
                glisser(x, y)
            }
            Rencontres.Scene.HISTOIRE -> raconter(p, dit.histoire, 0)
            Rencontres.Scene.SANS_AIDE -> { p.dire("", dit.enigme); epeler(dit.lettres.lb, dit.lettres.lb + dit.leurres) }
            Rencontres.Scene.MERVEILLE -> {
                p.dire(dit.merveille)
                if (s == null) vie.tram.redevenirAncien() else paraitre(s.merveille, null)
            }
            Rencontres.Scene.SOUVENIR -> p.dire(dit.mot)
        }
    }

    /** Le monde autour répond à ce qu'on tient. */
    private fun repondre(o: Rencontres.Objet) {
        when (o) {
            Rencontres.Objet.EAU -> for (k in -2..2) cadre.postDelayed(
                { if (pancarte != null) vie.touchers.eau(carte, ancreX + k * 9f * d, ancreY) }, 500L + (k + 2) * 350L
            )
            Rencontres.Objet.ARBRE -> { vie.touchers.foret(carte, ancreX, ancreY, vie.nuit); Tact.jouer(cadre, Tact.Motif.FORET) }
            Rencontres.Objet.TUERM -> { vie.touchers.sonner(carte); Tact.jouer(cadre, Tact.Motif.CLOCHES) }
            Rencontres.Objet.HEICHUEWEN -> { vie.rallumer(); Tact.jouer(cadre, Tact.Motif.FOURNEAU) }
            Rencontres.Objet.PENICHE -> { vie.corner(true); Tact.jouer(cadre, Tact.Motif.CORNE) }
            Rencontres.Objet.BATEAU -> { vie.corner(false); Tact.jouer(cadre, Tact.Motif.CORNE) }
            Rencontres.Objet.CASCADE -> { vie.gonfler(); Tact.jouer(cadre, Tact.Motif.CASCADE) }
            Rencontres.Objet.MAISON -> { vie.touchers.edifice(carte, ancreX, ancreY + 4f * d); Tact.jouer(cadre, Tact.Motif.MAISON) }
            Rencontres.Objet.LUCIOLE -> Tact.jouer(cadre, Tact.Motif.LUEUR)
            Rencontres.Objet.BUSE, Rencontres.Objet.MARTIN, Rencontres.Objet.DEMOISELLE,
            Rencontres.Objet.PAPILLON, Rencontres.Objet.HIRONDELLE -> Tact.jouer(cadre, Tact.Motif.AILES)
            Rencontres.Objet.TRAM -> Unit
        }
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
        if (!conduite) return
        if (tenu == Rencontres.Objet.TRAM) { vie.tram.cible = vie.tram.placeDe(carte.rails, x, y); return }
        when (tenu) {
            Rencontres.Objet.EAU, Rencontres.Objet.ARBRE, Rencontres.Objet.TUERM, Rencontres.Objet.HEICHUEWEN,
            Rencontres.Objet.CASCADE, Rencontres.Objet.MAISON -> Unit
            // Bêtes et bateaux suivent le doigt.
            else -> vie.mener(x, y)
        }
        // Le doigt trace : à chaque pas, la chose qu'il frôle répond.
        if (hypot(x - traceX, y - traceY) < 22f * d) return
        traceX = x
        traceY = y
        when (tenu) {
            Rencontres.Objet.EAU -> vie.touchers.eau(carte, x, y)
            Rencontres.Objet.ARBRE -> vie.touchers.foret(carte, x, y, vie.nuit)
            Rencontres.Objet.TUERM -> vie.touchers.sonner(carte)
            Rencontres.Objet.HEICHUEWEN -> vie.rallumer()
            Rencontres.Objet.CASCADE -> { vie.gonfler(); vie.touchers.eau(carte, x, y) }
            Rencontres.Objet.MAISON -> vie.touchers.edifice(carte, x, y)
            else -> Unit
        }
        Tact.jouer(cadre, when (tenu) {
            Rencontres.Objet.EAU, Rencontres.Objet.PENICHE, Rencontres.Objet.BATEAU, Rencontres.Objet.CASCADE -> Tact.Motif.EAU
            else -> Tact.Motif.MAISON
        })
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
        vie.relacher()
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
