package com.example.kreyolkeyboard.chemin

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.carnet.Booster
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.CarnetFragment
import com.example.kreyolkeyboard.carnet.CarteCarnet
import com.example.kreyolkeyboard.carnet.Dechirure
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.carnet.Pochette
import com.example.kreyolkeyboard.carnet.Series
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.carnet.Etapes
import com.example.kreyolkeyboard.applicatifDansLaLangue
import com.example.kreyolkeyboard.carnet.Sensations
import com.example.kreyolkeyboard.crossword.Fanfare
import com.example.kreyolkeyboard.recompense.BonusSurprise
import com.example.kreyolkeyboard.recompense.Etoiles

/**
 * « Mon voyage » : le chemin des niveaux, ouvert depuis le hub des jeux.
 *
 * En haut le total d'étoiles, au milieu la route qui défile, en bas la fiche
 * du niveau choisi avec son objectif et « Jouer ». « Jouer » lance le jeu du
 * niveau à sa difficulté ; au retour, le hub rouvre le chemin.
 */
class CheminFragment : Fragment() {

    private var vue: VueChemin? = null
    private var vie: VieDuChemin? = null
    private var defilement: ScrollView? = null
    private var tvTotal: TextView? = null

    /**
     * Le compte des trouvailles, à gauche des étoiles.
     *
     * Il **n'existe pas tant qu'on n'a rien trouvé** : une ligne « 0 / 6 »
     * annoncerait les cachettes, et elles ne s'annoncent pas. Après la
     * première, savoir qu'il y en a six est ce qui donne envie de regarder
     * les cinq autres régions.
     */
    private var tvTrouvailles: TextView? = null
    private var tvTitreNiveau: TextView? = null
    private var tvObjectif: TextView? = null
    private var tvMeilleur: TextView? = null
    private var bouton: Button? = null
    private var tvNomJeu: TextView? = null
    /** Le cadre de la vignette : elle se redessine à chaque niveau choisi. */
    private var cadreVignette: android.widget.FrameLayout? = null

    /** Le niveau dont la fiche est montrée ; par défaut, celui où l'on en est. */
    private var selection = 0

    private val vert = Color.parseColor("#00695C")
    private val orange = Color.parseColor("#AD5600")

    /** Le rouge du drapeau : l'action, ici comme sur le reste de l'appli. */
    private val rouge = Color.parseColor("#ED2939")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val ctx = requireContext()
        val d = resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        selection = savedInstanceState?.getInt(SELECTION) ?: Chemin.actuel(ctx)

        val colonne = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.FOND))
        }

        // L'en-tête : le chevron de sortie, le titre sur le carton, et le
        // total d'étoiles dans sa pastille (74.7.0). Le bandeau vert pris du
        // compteur d'un jeu faisait une deuxième barre sous celle du retour.
        colonne.addView(LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8f), dp(10f), dp(16f), dp(8f))
            addView(TextView(ctx).apply {
                text = "\u2039"
                textSize = 26f
                setTextColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE))
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(dp(44f), dp(44f))
                setOnClickListener {
                    (parentFragment as? SettingsActivity.GamesFragment)?.fermerLeJeu()
                }
            })
            addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(TextView(ctx).apply {
                    text = getString(R.string.chemin_titre)
                    textSize = 22f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE))
                })
                // Ce que la carte raconte, sous son titre : un pays traversé,
                // et non une liste de niveaux.
                addView(TextView(ctx).apply {
                    text = getString(R.string.chemin_sous_titre)
                    textSize = 13f
                    setTextColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE_ATTENUEE))
                })
            })
            tvTrouvailles = TextView(ctx).apply {
                textSize = 12f
                setTextColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE_ATTENUEE))
                gravity = Gravity.CENTER_HORIZONTAL
                visibility = View.GONE
            }
            tvTotal = TextView(ctx).apply {
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE))
                background = com.example.kreyolkeyboard.Matiere.pilule(ctx, com.example.kreyolkeyboard.Matiere.PAPIER, 20f)
                setPadding(dp(14f), dp(6f), dp(14f), dp(6f))
            }
            // Les étoiles et, dessous, le compte des trouvailles : à côté
            // d'elles il prenait la largeur qui manque au sous-titre, qui
            // passait alors sur deux lignes.
            addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                addView(tvTotal, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ))
                addView(tvTrouvailles, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(3f) })
            })
        })

        vue = VueChemin(ctx).apply {
            surNiveau = { numero -> choisir(numero) }
        }
        // La route, dans sa carte aux coins ronds : à fleur d'écran, le pays
        // touchait la barre d'état et la fiche du niveau.
        defilement = ScrollView(ctx).apply {
            layoutParams = android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT
            )
            isVerticalScrollBarEnabled = false
            addView(vue)
        }
        // Ce qui bouge est posé par-dessus, dans la même fenêtre : la carte
        // elle-même ne se redessine pas pour faire avancer une péniche.
        vie = VieDuChemin(ctx).apply {
            carte = vue
            trouvailles = Trouvailles.trouvees(ctx)
            surTrouvaille = { cachette -> ramasser(cachette) }
            defilement = { this@CheminFragment.defilement?.scrollY ?: 0 }
            layoutParams = android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        // Animations coupées, la couche ne se redessine pas d'elle-même : il
        // faut la prévenir quand la carte glisse sous elle.
        defilement?.viewTreeObserver?.addOnScrollChangedListener { vie?.invalidate() }
        colonne.addView(android.widget.FrameLayout(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ).apply { setMargins(dp(12f), 0, dp(12f), dp(12f)) }
            clipToOutline = true
            background = GradientDrawable().apply {
                cornerRadius = 16f * d
                setColor(Color.parseColor("#E9EFE3"))
            }
            addView(defilement)
            addView(vie)
        })

        // La fiche du niveau, toujours visible sous la route.
        colonne.addView(LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14f), dp(12f), dp(14f), dp(14f))
            background = GradientDrawable().apply {
                setColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.PAPIER))
                cornerRadii = floatArrayOf(18f * d, 18f * d, 18f * d, 18f * d, 0f, 0f, 0f, 0f)
            }
            elevation = 8f * d
            // La vignette du jeu du niveau, à gauche : on voit à quoi on va
            // jouer avant d'appuyer.
            addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                cadreVignette = android.widget.FrameLayout(ctx).apply {
                    layoutParams = LinearLayout.LayoutParams(dp(104f), LinearLayout.LayoutParams.WRAP_CONTENT)
                        .apply { marginEnd = dp(12f) }
                }
                addView(cadreVignette)
                addView(LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    tvTitreNiveau = TextView(ctx).apply {
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(orange)
                letterSpacing = 0.04f
            }
                    addView(tvTitreNiveau)
                    tvNomJeu = TextView(ctx).apply {
                        textSize = 21f
                        // Un nom de lieu ne se coupe pas en deux :
                        // « Schéissendëmpel » tient en se rapetissant.
                        maxLines = 1
                        androidx.core.widget.TextViewCompat
                            .setAutoSizeTextTypeUniformWithConfiguration(
                                this, 15, 21, 1, android.util.TypedValue.COMPLEX_UNIT_SP
                            )
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE))
                    }
                    addView(tvNomJeu)
                    tvObjectif = TextView(ctx).apply {
                        textSize = 15f
                        setTextColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE_ATTENUEE))
                        setPadding(0, dp(2f), 0, 0)
                        setLineSpacing(0f, 1.15f)
                    }
                    addView(tvObjectif)
                })
                tvMeilleur = TextView(ctx).apply {
                    textSize = 17f
                    setTextColor(Color.parseColor("#C8A020"))
                    setPadding(dp(6f), 0, 0, 0)
                }
                addView(tvMeilleur)
            })
            bouton = Button(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(10f) }
                isAllCaps = false
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                stateListAnimator = null
                setOnClickListener { jouer() }
            }
            addView(bouton)
            addView(TextView(ctx).apply {
                text = getString(R.string.chemin_regle) + " " + getString(R.string.chemin_regle_theme)
                textSize = 11f
                setTextColor(Color.parseColor("#757575"))
                setPadding(0, dp(8f), 0, 0)
                setLineSpacing(0f, 1.15f)
            })
        })

        majTout()
        // Le niveau choisi au milieu de l'écran, une fois la route mesurée.
        defilement?.post { centrerSur(selection) }
        return colonne
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SELECTION, selection)
    }

    override fun onResume() {
        super.onResume()
        context?.let { vie?.trouvailles = Trouvailles.trouvees(it) }
        majTout()
        feter()
    }

    /**
     * Une cachette vient d'être touchée : la carte est versée au carnet et
     * sort d'un sachet, comme toute carte gagnée ailleurs.
     *
     * La cachette est marquée **avant** la cérémonie, et l'éclat s'éteint
     * tout de suite : la trouvaille est à usage unique (propriétaire,
     * 2026-12-26), et un second doigt pendant que le sachet s'ouvre ne doit
     * pas pouvoir la rendre deux fois.
     */
    private fun ramasser(cachette: Trouvailles.Cachette) {
        val ctx = context?.applicationContext ?: return
        if (!Trouvailles.marquer(ctx, cachette.id)) return
        vie?.trouvailles = Trouvailles.trouvees(ctx)
        majTout()
        vue?.let { Sensations.jouer(it, Sensations.Geste.GRAND_MOMENT) }
        val langue = ctx.applicatifDansLaLangue()
        Thread {
            val neuve = Carnet.ajouter(langue, cachette.mot, JeuCarte.VOYAGE)
            TranslationDictionary.charger(langue)
            TranslationDictionary.chargerExemples(langue)
            Carnet.preparer(langue)
            val carte = Carnet.cartes(langue).firstOrNull { it.forme == cachette.mot }
            val contenu = carte?.let { CarteCarnet.contenu(langue, it) }
            val avancees = if (neuve && carte != null)
                runCatching { Series.avanceesPar(langue, listOf(carte)) }.getOrDefault(emptyMap())
            else emptyMap()
            val completees = if (neuve && carte != null) Series.aFeter(langue, listOf(carte)) else emptyList()
            val etape = if (neuve) Etapes.aFeter(langue, Carnet.cartes(langue).size) else null
            val suite = Runnable {
                if (!isAdded || contenu == null) return@Runnable
                val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return@Runnable
                val anime = !Pochette.animationsReduites(langue)
                Dechirure.poser(hote, 1, anime, contenu.rarete, TITRE_SACHET, JeuCarte.VOYAGE) {
                    Booster.ouvrir(
                        hote = hote,
                        jeu = JeuCarte.VOYAGE,
                        contenus = listOf(contenu),
                        nouvelles = if (neuve) setOf(cachette.mot) else emptySet(),
                        animations = anime,
                        seriesCompletees = completees,
                        seriesAvancees = avancees,
                        etape = etape,
                        surCarnet = {
                            activity?.let { CarnetFragment().show(it.supportFragmentManager, "carnet") }
                        },
                        surFin = {}
                    )
                }
            }
            activity?.runOnUiThread(suite)
        }.start()
    }

    /**
     * Au retour d'une partie, fête ce qu'elle a fait gagner au chemin
     * (67.0.0) : une note par étoile gagnée, puis un palier pour un niveau
     * franchi, ou un grand moment pour une région qui s'ouvre, avec sa
     * pastille. Rien si la partie n'a rien amélioré.
     */
    private fun feter() {
        val ctx = context ?: return
        val gain = Chemin.prendreGain(ctx) ?: return
        val v = vue ?: return
        selection = Chemin.actuel(ctx)
        majTout()
        defilement?.post { centrerSur(gain.numero) }
        var t = 250L
        for (rang in gain.avant until gain.apres) {
            Sensations.jouer(v, Sensations.Geste.ETOILE, rang.toFloat(), delai = t)
            t += 220L
        }
        when {
            gain.ouvreUneRegion -> Sensations.jouer(v, Sensations.Geste.GRAND_MOMENT, delai = t + 130L)
            gain.franchi -> Sensations.jouer(v, Sensations.Geste.PALIER, delai = t + 130L)
        }
        val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
        val ancre = defilement ?: return
        val anime = !Pochette.animationsReduites(ctx)
        val region = gain.region
        v.post {
            if (!isAdded) return@post
            Fanfare.retirer(pastille)
            pastille = if (region != null) Fanfare.afficher(
                hote, ancre, getString(R.string.chemin_nouvelle_region), region.nom,
                BonusSurprise.STYLE, anime, 0.4f, tenue = 1_600L
            ) else Fanfare.afficher(
                hote, ancre, getString(R.string.chemin_niveau_reussi, gain.numero), Etoiles.texte(gain.apres),
                CheminEnJeu.STYLE, anime, 0.4f
            )
        }
    }

    /** La pastille du dernier gain, à retirer si l'écran s'en va avant elle. */
    private var pastille: View? = null

    private fun centrerSur(numero: Int) {
        val v = vue ?: return
        val s = defilement ?: return
        s.scrollTo(0, v.defilementVers(numero, s.height))
    }

    private fun choisir(numero: Int) {
        // Toucher un niveau est un effleurement (67.0.0).
        vue?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
        selection = numero
        majTout()
    }

    private fun majTout() {
        val ctx = context ?: return
        val niveaux = Chemin.NIVEAUX
        tvTotal?.text = "★ " + Chemin.total(ctx)
        val (trouvees, cachees) = Trouvailles.compte(ctx)
        tvTrouvailles?.apply {
            visibility = if (trouvees > 0) View.VISIBLE else View.GONE
            text = "\uD83D\uDDFA\uFE0F $trouvees/$cachees"
            contentDescription = getString(R.string.chemin_trouvailles, trouvees, cachees)
        }
        vue?.etat = VueChemin.Etat(
            etoiles = IntArray(niveaux.size) { Chemin.etoiles(ctx, it + 1) },
            ouverts = BooleanArray(niveaux.size) { Chemin.ouvert(ctx, it + 1) },
            actuel = Chemin.actuel(ctx),
            selection = selection,
            panneaux = Chemin.Monde.values().map { monde ->
                val nom = monde.nom.uppercase()
                if (Chemin.mondeOuvert(ctx, monde)) getString(
                    R.string.chemin_monde, nom, Chemin.totalDuMonde(ctx, monde), Chemin.PAR_MONDE * Chemin.etoilesMax
                ) else getString(R.string.chemin_monde_ferme, nom, monde.ordinal * Chemin.PAR_MONDE)
            }
        )
        majFiche()
    }

    private fun majFiche() {
        val ctx = context ?: return
        val niveau = Chemin.niveau(selection) ?: return
        val ouvert = Chemin.ouvert(ctx, niveau.numero)
        val etoiles = Chemin.etoiles(ctx, niveau.numero)
        // Le rang en surtitre, le nom du jeu en titre, sa vignette à gauche.
        tvTitreNiveau?.text = getString(
            R.string.chemin_etape_region, niveau.numero, niveau.monde.nom
        ).uppercase() +
            if (niveau.pourSouffler) "  ·  " + getString(R.string.chemin_pour_souffler) else ""
        tvNomJeu?.text = niveau.lieu
        cadreVignette?.apply {
            removeAllViews()
            val scene = com.example.kreyolkeyboard.VignetteJeu.scenePour(niveau.jeu.nom)
            val jeu = com.example.kreyolkeyboard.carnet.JeuCarte.JEUX
                .firstOrNull { it.nom == niveau.jeu.nom }
            visibility = if (scene == null || jeu == null) View.GONE else View.VISIBLE
            if (scene != null && jeu != null) {
                addView(com.example.kreyolkeyboard.VignetteJeu(ctx, niveau.jeu.nom, scene, jeu.couleur))
            }
        }
        val titreTheme = niveau.theme?.let { ThemesDuChemin.titre(ctx, it) }
        // Le jeu ouvre la ligne de l'objectif : le titre, lui, est le lieu.
        val objectif = when {
            !ouvert -> getString(R.string.chemin_ferme, niveau.numero - 1)
            titreTheme != null && niveau.jeu.aDesDifficultes -> getString(
                R.string.chemin_objectif_theme, Chemin.OBJECTIF, titreTheme, getString(libellePalier(niveau.palier))
            )
            titreTheme != null -> getString(R.string.chemin_objectif_theme_simple, Chemin.OBJECTIF, titreTheme)
            niveau.jeu.aDesDifficultes -> getString(R.string.chemin_objectif, getString(libellePalier(niveau.palier)))
            else -> getString(R.string.chemin_objectif_simple)
        }
        tvObjectif?.text = if (ouvert) niveau.jeu.nom + "  ·  " + objectif else objectif
        // Les trois étoiles du niveau, gagnées ou non : on voit ce qu'il reste
        // à prendre avant de jouer, comme sur la bande de l'aperçu.
        tvMeilleur?.text = "★".repeat(etoiles) + "☆".repeat(Chemin.etoilesMax - etoiles)
        bouton?.apply {
            isEnabled = ouvert
            text = getString(if (etoiles > 0) R.string.chemin_rejouer else R.string.chemin_jouer)
            background = GradientDrawable().apply {
                cornerRadius = 24f * resources.displayMetrics.density
                setColor(if (ouvert) rouge else Color.parseColor("#BDBDBD"))
            }
        }
    }

    private fun libellePalier(palier: Chemin.Palier) = when (palier) {
        Chemin.Palier.FACILE -> R.string.niveau_facile
        Chemin.Palier.NORMALE -> R.string.niveau_normal
        Chemin.Palier.DIFFICILE -> R.string.niveau_difficile
    }

    private fun jouer() {
        val ctx = context ?: return
        val niveau = Chemin.niveau(selection) ?: return
        if (!Chemin.ouvert(ctx, niveau.numero)) return
        Chemin.lancer(ctx, niveau.numero)
        (parentFragment as? SettingsActivity.GamesFragment)?.jouerDepuisLeChemin(niveau.jeu.nom)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Fanfare.retirer(pastille)
        pastille = null
        vue = null
        vie = null
        defilement = null
        tvTotal = null
        tvTrouvailles = null
        tvTitreNiveau = null
        tvObjectif = null
        tvMeilleur = null
        bouton = null
    }

    private companion object {
        const val SELECTION = "selection"

        /**
         * Le titre du sachet d'une trouvaille : « Schatz », trésor, attesté
         * au LOD. Les titres de sachet restent en luxembourgeois dans toutes
         * les langues, comme « Dageswuert » et « Wuertduell ».
         */
        const val TITRE_SACHET = "Schatz"
    }
}
