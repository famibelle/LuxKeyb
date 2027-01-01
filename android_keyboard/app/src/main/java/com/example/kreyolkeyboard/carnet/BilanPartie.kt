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
import com.example.kreyolkeyboard.recompense.JaugeRare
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
        /** Les cases de chiffres sous le score (70.7.0) ; aucune par défaut. */
        cases: List<Case> = emptyList(),
        /** La pastille « Nouveau record » près des étoiles (70.7.0). */
        badgeRecord: Boolean = false,
        /** Une pluie de confettis quand les étoiles se sont allumées (70.7.0). */
        confettis: Boolean = false,
        /** Le bouton « Relire les phrases » et ce qu'il ouvre (70.7.0). */
        relire: (() -> Unit)? = null,
        /**
         * Le libellé du bouton « Relire » et sa couleur sur un dialogue clair
         * puis sombre (71.1.0) ; par défaut, les phrases et l'orange de Wuertlück.
         */
        relireTexte: String? = null,
        relireCouleurs: Pair<Int, Int>? = null,
        /**
         * Ce que la partie a versé dans la jauge des cartes rares : elle
         * monte alors sous les yeux, une goutte par point, et passe sous les
         * cases de chiffres. Sans lui, la ligne dit seulement où elle en est.
         */
        gain: JaugeRare.Gain? = null,
        /** Le nom du niveau, à côté du point qu'il ajoute. */
        gainNiveau: String? = null,
        rejouer: () -> Unit
    ): AlertDialog {
        val anime = !Pochette.animationsReduites(context)
        val constructeur = AlertDialog.Builder(context)
        // Le contexte du dialogue porte son thème, clair ou sombre : le texte
        // en prend les couleurs.
        val vue = contenu(
            constructeur.context, message, score, sur, mots, anime, etoiles,
            cases = cases, badgeRecord = badgeRecord && record, relire = relire,
            relireTexte = relireTexte, relireCouleurs = relireCouleurs,
            gain = gain, gainNiveau = gainNiveau
        )
        val dialogue = constructeur
            .setTitle(titre)
            .setView(vue)
            .setPositiveButton(context.getString(R.string.fermer), null)
            .setNegativeButton(context.getString(R.string.sa_rejouer)) { _, _ -> rejouer() }
            .show()
        faireSonner(vue, score, etoiles, record, anime)
        if (confettis && anime) lancerConfettis(dialogue, vue, score, etoiles ?: 0)
        if (gain != null && anime) remplirLaJauge(dialogue, vue, score, etoiles ?: 0)
        return dialogue
    }

    /** Une case de chiffres du bilan : la valeur en grand, son nom dessous. */
    data class Case(val valeur: String, val libelle: String)

    /** Les couleurs des confettis : le drapeau, l'or, le vert des mots trouvés. */
    private val CONFETTIS = intArrayOf(
        Color.parseColor("#ED2939"), Color.parseColor("#00A1DE"), Color.parseColor("#FFC107"),
        Color.parseColor("#2E7D32"), Color.parseColor("#FF8C00"), Color.WHITE
    )

    /**
     * La pluie de confettis (70.7.0) : deux gerbes qui jaillissent des
     * étoiles quand la dernière s'est allumée, dans la carte du bilan. Elle
     * ne cache rien longtemps (moins de deux secondes) et ne fait aucun son
     * de plus : les étoiles et le record ont déjà les leurs.
     */
    private fun lancerConfettis(dialogue: AlertDialog, vue: View, score: Int?, etoiles: Int) {
        val instant = (instantsDesEtoiles(score, etoiles, anime = true).lastOrNull()
            ?: (score?.let { Compteur.duree(it) } ?: 0L)) + 120L
        vue.postDelayed({
            val hote = dialogue.window?.decorView?.findViewById<android.view.ViewGroup>(android.R.id.content)
            if (!dialogue.isShowing || hote == null || !vue.isAttachedToWindow) return@postDelayed
            val ou = IntArray(2).also { vue.getLocationInWindow(it) }
            val d = vue.resources.displayMetrics.density
            val y = ou[1] + 40 * d
            for ((k, x) in listOf(ou[0] + vue.width * 0.3f, ou[0] + vue.width * 0.7f).withIndex()) {
                com.example.kreyolkeyboard.table.Gerbe.lancer(
                    hote, x, y, CONFETTIS, nombre = 36, vitesse = 1.25f, montee = 0.85f,
                    pesanteur = 0.75f, duree = 1_700L, graine = 21 + k
                )
            }
        }, instant)
    }

    /** Les gouttes partent quand la dernière étoile s'est posée et que les confettis retombent. */
    private fun remplirLaJauge(dialogue: AlertDialog, vue: View, score: Int?, etoiles: Int) {
        val instant = (instantsDesEtoiles(score, etoiles, anime = true).lastOrNull() ?: 0L) + 700L
        vue.postDelayed({
            val hote = dialogue.window?.decorView?.findViewById<android.view.ViewGroup>(android.R.id.content)
            if (!dialogue.isShowing || hote == null || !vue.isAttachedToWindow) return@postDelayed
            val rang = vue.findViewWithTag<android.view.ViewGroup>(RANG_ETOILES)
            vue.findViewWithTag<JaugeDuBilan>(JaugeDuBilan.TAG)
                ?.jouer(hote, rang?.let { r -> (0 until r.childCount).map { r.getChildAt(it) } }.orEmpty())
        }, instant)
    }

    private const val RANG_ETOILES = "rang_etoiles"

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
        etoiles: Int? = null,
        cases: List<Case> = emptyList(),
        badgeRecord: Boolean = false,
        relire: (() -> Unit)? = null,
        relireTexte: String? = null,
        relireCouleurs: Pair<Int, Int>? = null,
        gain: JaugeRare.Gain? = null,
        gainNiveau: String? = null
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
                tag = RANG_ETOILES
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
            if (badgeRecord) colonne.addView(pastilleRecord(context, anime, score, etoiles), LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = (2 * d).toInt(); bottomMargin = (6 * d).toInt() })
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

        if (cases.isNotEmpty()) {
            val rangee = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
            cases.forEachIndexed { i, c ->
                rangee.addView(caseDeChiffre(context, c, principale, secondaire), LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                ).apply { if (i > 0) leftMargin = (8 * d).toInt() })
            }
            colonne.addView(rangee, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = (14 * d).toInt() })
            if (anime) {
                rangee.alpha = 0f
                rangee.translationY = 12 * d
                rangee.animate().setStartDelay(score?.let { Compteur.duree(it) } ?: 0L)
                    .alpha(1f).translationY(0f).setDuration(280)
            }
        }

        // Sous les chiffres et non tout en bas : les gouttes se suivent sans faire défiler.
        if (gain != null) colonne.addView(
            JaugeDuBilan(context, gain, gainNiveau, principale, sombre(principale), anime), LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = (14 * d).toInt() }
        )

        colonne.addView(TextView(context).apply {
            text = message
            textSize = 16f
            setTextColor(principale)
            setLineSpacing(0f, 1.15f)
        })

        if (relire != null) {
            // L'orange du jeu sur un dialogue clair (5,11:1), un orange pâle
            // sur un dialogue sombre (5,81:1 sur #424242), mesurés.
            val orange = relireCouleurs?.let { if (sombre(principale)) it.second else it.first }
                ?: Color.parseColor(if (sombre(principale)) "#FFB74D" else com.example.kreyolkeyboard.Encres.ORANGE)
            colonne.addView(TextView(context).apply {
                text = relireTexte ?: context.getString(R.string.bilan_relire)
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(orange)
                gravity = Gravity.CENTER
                minHeight = (48 * d).toInt()
                setPadding((18 * d).toInt(), (8 * d).toInt(), (18 * d).toInt(), (8 * d).toInt())
                background = GradientDrawable().apply {
                    cornerRadius = 24 * d
                    setStroke((2 * d).toInt(), orange)
                }
                isClickable = true
                isFocusable = true
                setOnClickListener { relire() }
            }, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = (14 * d).toInt() })
        }

        if (gain == null) colonne.addView(ligneDeLaJauge(context, principale), LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = (14 * d).toInt() })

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

    /**
     * La jauge des cartes rares (81.0.0) : ce qui manque avant la prochaine,
     * et le petit tube de l'en-tête, en un peu plus grand (81.2.0). La toucher
     * explique comment elle se remplit.
     */
    private fun ligneDeLaJauge(context: Context, principale: Int): View {
        val d = context.resources.displayMetrics.density
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding((12 * d).toInt(), (8 * d).toInt(), (12 * d).toInt(), (8 * d).toInt())
            background = GradientDrawable().apply {
                cornerRadius = 12 * d
                setColor(androidx.core.graphics.ColorUtils.setAlphaComponent(principale, 0x14))
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { JaugeRare.expliquer(context) }
            addView(com.example.kreyolkeyboard.recompense.PetitTube(context).apply {
                // La ligne entière se touche et se lit : le tube n'y ajoute rien.
                isClickable = false
                isFocusable = false
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams((38 * d).toInt(), (58 * d).toInt()).apply { marginEnd = (10 * d).toInt() })
            addView(TextView(context).apply {
                text = JaugeRare.texteNu(context)
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
                setTextColor(principale)
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
    }

    /**
     * Une case de chiffres : un fond teinté de la couleur du texte, la valeur
     * en 24 sp gras et son nom en 12 sp. Lue d'un seul tenant par TalkBack.
     */
    private fun caseDeChiffre(context: Context, c: Case, principale: Int, secondaire: Int): View {
        val d = context.resources.displayMetrics.density
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding((6 * d).toInt(), (10 * d).toInt(), (6 * d).toInt(), (10 * d).toInt())
            background = GradientDrawable().apply {
                cornerRadius = 12 * d
                setColor(androidx.core.graphics.ColorUtils.setAlphaComponent(principale, 0x14))
            }
            contentDescription = "${c.valeur} ${c.libelle}"
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            addView(TextView(context).apply {
                text = c.valeur
                // « 10 / 10 » ne tient pas en 24 sp dans un tiers de dialogue
                // (71.2.0) : la valeur rétrécit plutôt que d'être rognée.
                textSize = if (c.valeur.length > 5) 19f else 24f
                setTypeface(null, Typeface.BOLD)
                setTextColor(principale)
                gravity = Gravity.CENTER
                maxLines = 1
                androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                    this, 12, if (c.valeur.length > 5) 19 else 24, 1, android.util.TypedValue.COMPLEX_UNIT_SP
                )
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            })
            addView(TextView(context).apply {
                text = c.libelle
                textSize = 12f
                setTextColor(secondaire)
                gravity = Gravity.CENTER
                maxLines = 2
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            })
        }
    }

    /**
     * La pastille « Nouveau record » sous les étoiles : or, encre brune
     * (8,02:1 sur `#E6C07B`, mesuré). Elle saute quand la dernière étoile
     * s'est allumée.
     */
    private fun pastilleRecord(context: Context, anime: Boolean, score: Int?, etoiles: Int): View {
        val d = context.resources.displayMetrics.density
        return TextView(context).apply {
            text = context.getString(R.string.bilan_nouveau_record)
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#3E2723"))
            setPadding((14 * d).toInt(), (4 * d).toInt(), (14 * d).toInt(), (5 * d).toInt())
            background = GradientDrawable().apply {
                cornerRadius = 16 * d
                setColor(Color.parseColor("#E6C07B"))
                setStroke((2 * d).toInt(), Color.parseColor("#FFC107"))
            }
            if (anime) {
                scaleX = 0f
                scaleY = 0f
                animate().setStartDelay((instantsDesEtoiles(score, etoiles, true).lastOrNull() ?: 0L) + 200L)
                    .scaleX(1f).scaleY(1f).setDuration(320).setInterpolator(OvershootInterpolator(3f))
            }
        }
    }

    /** Vrai quand [encre] est claire : le dialogue est sombre. */
    fun sombre(encre: Int): Boolean = androidx.core.graphics.ColorUtils.calculateLuminance(encre) > 0.5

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
