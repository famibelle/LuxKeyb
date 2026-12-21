package com.example.kreyolkeyboard.carnet

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.zuelen.Compteur
import com.example.kreyolkeyboard.zuelen.CompteurView

/**
 * Le bilan de fin de partie, commun aux jeux qui en ont un (Wuertmix,
 * Wuertriet, Wuertlück, Zuelwuert) : le score roule sur les molettes du
 * compteur de Zuelwuert, puis les mots de la partie tombent un à un avec leur
 * traduction.
 *
 * Il vient **après** la pochette, qui a déjà montré les cartes : le bilan ne
 * les recompte pas, il redonne les mots à lire une dernière fois, ce que la
 * partie a appris. C'est du décor (`GAMIFICATION-CARNET.md` §10) : tout est
 * décidé avant que rien ne bouge, aucun chiffre ne monte pour rien, et sous
 * animations réduites tout est posé d'un coup.
 *
 * Les textes prennent les couleurs du thème du dialogue (clair ou sombre) ;
 * seules les étiquettes des mots gardent leur jaune, lisible sur les deux.
 *
 * « Rejouer » reste, à gauche et en second : c'est le joueur qui choisit de
 * continuer, rien ne relance la partie à sa place.
 */
object BilanPartie {

    /** Un mot de la partie, et ce qu'il veut dire (ou rien). */
    data class Mot(val forme: String, val glose: String?)

    /** L'écart entre deux mots qui tombent. */
    const val PAS = 140L

    /** La durée de la chute d'un mot. */
    const val CHUTE = 320L

    private val FOND_MOT = Color.parseColor("#FFE082")
    private val ENCRE_MOT = Color.parseColor("#4E342E")
    private val GRIS = Color.parseColor("#546E7A")

    /**
     * Quand le mot de rang [rang] commence à tomber : une fois le compteur
     * arrêté sur [score] (aucun délai sans compteur), puis un mot tous les
     * [PAS].
     */
    fun departDuMot(score: Int?, rang: Int): Long =
        (score?.let { Compteur.duree(it) } ?: 0L) + rang * PAS

    /**
     * Ouvre le bilan. [score] sur [sur] roule au compteur (rien si [score]
     * est nul) ; [message] dit ce que le score veut dire ; [mots] tombent
     * dessous, dans l'ordre de la partie.
     */
    fun montrer(
        context: Context,
        titre: String,
        message: String,
        score: Int?,
        sur: Int?,
        mots: List<Mot>,
        etoiles: Int? = null,
        record: Boolean = false,
        rejouer: () -> Unit
    ): AlertDialog {
        val anime = !Pochette.animationsReduites(context)
        val constructeur = AlertDialog.Builder(context)
        // Le contexte du dialogue porte son thème, clair ou sombre : le texte
        // en prend les couleurs.
        val vue = contenu(constructeur.context, message, score, sur, mots, anime, etoiles)
        val dialogue = constructeur
            .setTitle(titre)
            .setView(vue)
            .setPositiveButton(context.getString(R.string.fermer), null)
            .setNegativeButton(context.getString(R.string.sa_rejouer)) { _, _ -> rejouer() }
            .show()
        faireSonner(vue, score, etoiles, record, anime)
        return dialogue
    }

    /**
     * Les sons du bilan (60.0.0) : une note par étoile, au moment où elle
     * s'allume, puis le grand moment s'il y a un record. Rien sans étoile.
     * En animations réduites, les étoiles sont déjà là : les notes suivent
     * l'ouverture, plus serrées.
     */
    private fun faireSonner(vue: View, score: Int?, etoiles: Int?, record: Boolean, anime: Boolean) {
        val instants = instantsDesEtoiles(score, etoiles ?: 0, anime)
        instants.forEachIndexed { i, t -> Sensations.jouer(vue, Sensations.Geste.ETOILE, i.toFloat(), delai = t) }
        if (record && instants.isNotEmpty()) {
            Sensations.jouer(vue, Sensations.Geste.GRAND_MOMENT, delai = instants.last() + 350L)
        }
    }

    /**
     * Quand chaque étoile pleine sonne, en millisecondes après l'ouverture :
     * au sommet de son rebond quand elle s'anime, sinon tout de suite après
     * l'ouverture. Public pour les tests.
     */
    fun instantsDesEtoiles(score: Int?, etoiles: Int, anime: Boolean): List<Long> =
        (0 until etoiles.coerceIn(0, 3)).map { i ->
            if (anime) (score?.let { Compteur.duree(it) } ?: 0L) + i * 260L + 180L
            else 150L + i * 200L
        }

    /** Le contenu du bilan, à part pour être capturé sans fenêtre. */
    fun contenu(
        context: Context,
        message: String,
        score: Int?,
        sur: Int?,
        mots: List<Mot>,
        anime: Boolean,
        etoiles: Int? = null
    ): View {
        val d = context.resources.displayMetrics.density
        val principale = couleurDuTheme(context, android.R.attr.textColorPrimary, Color.parseColor("#37474F"))
        val secondaire = couleurDuTheme(context, android.R.attr.textColorSecondary, GRIS)
        val colonne = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((24 * d).toInt(), (8 * d).toInt(), (24 * d).toInt(), (8 * d).toInt())
        }

        // Les étoiles, au-dessus du score : elles s'allument une à une quand
        // le compteur s'arrête. Voir [com.example.kreyolkeyboard.recompense.Etoiles].
        if (etoiles != null) {
            val rang = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                contentDescription = context.resources.getQuantityString(
                    R.plurals.etoiles_description, etoiles, etoiles
                )
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            }
            repeat(3) { i ->
                val pleine = i < etoiles
                val etoile = TextView(context).apply {
                    text = "★"
                    textSize = if (i == 1) 50f else 40f
                    setTextColor(Color.parseColor(if (pleine) "#FFC107" else "#CFD8DC"))
                    setShadowLayer(0.1f, 0f, 3 * d, Color.parseColor(if (pleine) "#E65100" else "#B0BEC5"))
                    setPadding((4 * d).toInt(), 0, (4 * d).toInt(), 0)
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                }
                rang.addView(etoile)
                if (anime && pleine) {
                    etoile.scaleX = 0f
                    etoile.scaleY = 0f
                    etoile.animate()
                        .setStartDelay((score?.let { Compteur.duree(it) } ?: 0L) + i * 260L)
                        .scaleX(1f).scaleY(1f)
                        .setDuration(300)
                        .setInterpolator(OvershootInterpolator(3f))
                }
            }
            colonne.addView(rang)
        }

        if (score != null) {
            val ligne = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            val compteur = CompteurView(context)
            if (anime) compteur.rouler(score) else compteur.montrer(score)
            ligne.addView(compteur)
            if (sur != null) ligne.addView(TextView(context).apply {
                text = " / $sur"
                textSize = 28f
                setTypeface(null, Typeface.BOLD)
                setTextColor(secondaire)
            })
            colonne.addView(ligne, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = (12 * d).toInt() })
        }

        colonne.addView(TextView(context).apply {
            text = message
            textSize = 16f
            setTextColor(principale)
            setLineSpacing(0f, 1.15f)
        })

        if (mots.isNotEmpty()) {
            colonne.addView(TextView(context).apply {
                text = context.getString(R.string.bilan_mots_de_la_partie)
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(secondaire)
                letterSpacing = 0.04f
                setPadding(0, (18 * d).toInt(), 0, (8 * d).toInt())
            })
            mots.forEachIndexed { rang, mot ->
                val ligne = ligneDuMot(context, mot, secondaire)
                colonne.addView(ligne, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = (6 * d).toInt() })
                if (anime) {
                    ligne.alpha = 0f
                    ligne.translationY = -24 * d
                    ligne.animate()
                        .setStartDelay(departDuMot(score, rang))
                        .alpha(1f).translationY(0f)
                        .setDuration(CHUTE)
                        .setInterpolator(OvershootInterpolator(2f))
                }
            }
        }
        return ScrollView(context).apply { addView(colonne) }
    }

    private fun couleurDuTheme(context: Context, attribut: Int, sinon: Int): Int {
        val a = context.obtainStyledAttributes(intArrayOf(attribut))
        return try { a.getColor(0, sinon) } finally { a.recycle() }
    }

    private fun ligneDuMot(context: Context, mot: Mot, encreGlose: Int): View {
        val d = context.resources.displayMetrics.density
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            contentDescription = listOfNotNull(mot.forme, mot.glose).joinToString(", ")
            addView(TextView(context).apply {
                text = mot.forme
                textSize = 18f
                setTypeface(null, Typeface.BOLD)
                setTextColor(ENCRE_MOT)
                setPadding((10 * d).toInt(), (4 * d).toInt(), (10 * d).toInt(), (4 * d).toInt())
                background = GradientDrawable().apply {
                    cornerRadius = 6 * d
                    setColor(FOND_MOT)
                }
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            })
            if (!mot.glose.isNullOrBlank()) addView(TextView(context).apply {
                text = mot.glose
                textSize = 14f
                setTypeface(null, Typeface.ITALIC)
                setTextColor(encreGlose)
                setPadding((10 * d).toInt(), 0, 0, 0)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            })
        }
    }
}
