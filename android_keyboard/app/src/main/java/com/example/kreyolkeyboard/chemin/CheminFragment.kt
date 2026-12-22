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
import com.example.kreyolkeyboard.carnet.Pochette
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
    private var defilement: ScrollView? = null
    private var tvTotal: TextView? = null
    private var tvTitreNiveau: TextView? = null
    private var tvObjectif: TextView? = null
    private var tvMeilleur: TextView? = null
    private var bouton: Button? = null

    /** Le niveau dont la fiche est montrée ; par défaut, celui où l'on en est. */
    private var selection = 0

    private val vert = Color.parseColor("#00695C")
    private val orange = Color.parseColor("#E65100")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val ctx = requireContext()
        val d = resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        selection = savedInstanceState?.getInt(SELECTION) ?: Chemin.actuel(ctx)

        val colonne = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.FOND))
        }

        // L'en-tête : le titre et le total, comme le compteur d'un jeu.
        colonne.addView(LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(vert)
            setPadding(dp(16f), dp(12f), dp(16f), dp(12f))
            addView(TextView(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                text = "🗺️ " + getString(R.string.chemin_titre)
                textSize = 19f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
            })
            tvTotal = TextView(ctx).apply {
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
            }
            addView(tvTotal)
        })

        vue = VueChemin(ctx).apply {
            surNiveau = { numero -> choisir(numero) }
        }
        defilement = ScrollView(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            isVerticalScrollBarEnabled = false
            addView(vue)
        }
        colonne.addView(defilement)

        // La fiche du niveau, toujours visible sous la route.
        colonne.addView(LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16f), dp(12f), dp(16f), dp(14f))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadii = floatArrayOf(18f * d, 18f * d, 18f * d, 18f * d, 0f, 0f, 0f, 0f)
            }
            elevation = 8f * d
            tvTitreNiveau = TextView(ctx).apply {
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(orange)
                letterSpacing = 0.04f
            }
            addView(tvTitreNiveau)
            tvObjectif = TextView(ctx).apply {
                textSize = 15f
                setTextColor(Color.parseColor("#333333"))
                setPadding(0, dp(4f), 0, 0)
                setLineSpacing(0f, 1.15f)
            }
            addView(tvObjectif)
            tvMeilleur = TextView(ctx).apply {
                textSize = 13f
                setTextColor(Color.parseColor("#6D4C41"))
                setPadding(0, dp(4f), 0, 0)
            }
            addView(tvMeilleur)
            bouton = Button(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(10f) }
                isAllCaps = false
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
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
        majTout()
        feter()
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
        val y = v.centreY(numero - 1)
        s.scrollTo(0, (y - s.height / 2f).toInt().coerceAtLeast(0))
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
            },
            pourSouffler = getString(R.string.chemin_pour_souffler)
        )
        majFiche()
    }

    private fun majFiche() {
        val ctx = context ?: return
        val niveau = Chemin.niveau(selection) ?: return
        val ouvert = Chemin.ouvert(ctx, niveau.numero)
        val etoiles = Chemin.etoiles(ctx, niveau.numero)
        tvTitreNiveau?.text = getString(R.string.chemin_niveau, niveau.numero, niveau.jeu.nom).uppercase() +
            if (niveau.pourSouffler) "  ·  " + getString(R.string.chemin_pour_souffler) else ""
        val titreTheme = niveau.theme?.let { ThemesDuChemin.titre(ctx, it) }
        tvObjectif?.text = when {
            !ouvert -> getString(R.string.chemin_ferme, niveau.numero - 1)
            titreTheme != null && niveau.jeu.aDesDifficultes -> getString(
                R.string.chemin_objectif_theme, Chemin.OBJECTIF, titreTheme, getString(libellePalier(niveau.palier))
            )
            titreTheme != null -> getString(R.string.chemin_objectif_theme_simple, Chemin.OBJECTIF, titreTheme)
            niveau.jeu.aDesDifficultes -> getString(R.string.chemin_objectif, getString(libellePalier(niveau.palier)))
            else -> getString(R.string.chemin_objectif_simple)
        }
        tvMeilleur?.apply {
            visibility = if (etoiles > 0) View.VISIBLE else View.GONE
            text = getString(R.string.etoiles_meilleur, Etoiles.texte(etoiles))
        }
        bouton?.apply {
            isEnabled = ouvert
            text = getString(if (etoiles > 0) R.string.chemin_rejouer else R.string.chemin_jouer)
            background = GradientDrawable().apply {
                cornerRadius = 24f * resources.displayMetrics.density
                setColor(if (ouvert) orange else Color.parseColor("#BDBDBD"))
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
        defilement = null
        tvTotal = null
        tvTitreNiveau = null
        tvObjectif = null
        tvMeilleur = null
        bouton = null
    }

    private companion object {
        const val SELECTION = "selection"
    }
}
