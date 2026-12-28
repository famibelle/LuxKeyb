package com.example.kreyolkeyboard.table

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.Typeface
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.recompense.PetitTube

/**
 * La table de jeu commune (68.0.0) : ce qui fait qu'un plateau ressemble à
 * un jeu et non à un formulaire. Un papier chaud autour, un tapis teinté de
 * la couleur du jeu sous le plateau, des cases vides **creusées** (la même
 * ombre intérieure que la barre de suggestions du clavier, voir
 * `CuvetteSuggestions`) et des lettres posées **en relief**, un seul bouton
 * plein par écran, les règles derrière un « ? ».
 *
 * Les contrastes sont mesurés avec `contraste.py` (skill
 * design-application) et cités à chaque couleur qui porte du texte.
 */
object TableDeJeu {

    /** Le papier autour du tapis. L'encre atténuée y fait 6,03:1. */
    const val PAPIER = "#FBF8F3"

    /** Le fond d'une case creusée. Une lettre gravée `#4E4E4E` y fait 6,57:1. */
    const val CREUX = "#E9E4DA"

    /** Le filet du papier : bord des puces, piste de la barre de progression. */
    const val FILET = "#E7E1D6"

    const val ENCRE = "#1C1C1C"

    /** Le texte secondaire : 6,03:1 sur le papier, ≥ 5,65:1 sur les tapis. */
    const val ENCRE_ATTENUEE = "#5F5F5F"

    /** La lettre donnée d'avance, gravée dans sa case : 6,57:1 sur le creux. */
    const val GRAVEE = "#4E4E4E"

    /** Le bois des tuiles qu'on déplace (Wuertmix) ; l'encre brune y fait 8,02:1. */
    const val BOIS_CLAIR = "#F3D9A4"
    const val BOIS = "#E6C07B"
    const val BOIS_BORD = "#B8894A"
    const val ENCRE_BOIS = "#3E2723"

    fun dp(ctx: Context, v: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, ctx.resources.displayMetrics).toInt()

    /** [couleur] posée à [part] sur du blanc : la teinte pâle d'un tapis. */
    fun teinte(couleur: Int, part: Float = 0.08f): Int {
        fun m(c: Int) = (255 + (c - 255) * part).toInt().coerceIn(0, 255)
        return Color.rgb(m(Color.red(couleur)), m(Color.green(couleur)), m(Color.blue(couleur)))
    }

    /** [couleur] assombrie de [part] : le bord inférieur d'une tuile. */
    fun ombre(couleur: Int, part: Float = 0.28f): Int {
        fun m(c: Int) = (c * (1f - part)).toInt().coerceIn(0, 255)
        return Color.rgb(m(Color.red(couleur)), m(Color.green(couleur)), m(Color.blue(couleur)))
    }

    /**
     * Le tapis sous le plateau : une carte arrondie teintée de la couleur du
     * jeu, légèrement posée sur le papier. On reconnaît le jeu à sa table.
     */
    fun poserTapis(vue: View, couleurJeu: Int) {
        val ctx = vue.context
        vue.background = GradientDrawable().apply {
            cornerRadius = dp(ctx, 16f).toFloat()
            setColor(teinte(couleurJeu))
        }
        vue.elevation = dp(ctx, 2f).toFloat()
        vue.setPadding(dp(ctx, 12f), dp(ctx, 14f), dp(ctx, 12f), dp(ctx, 14f))
    }

    /**
     * Une case vide, creusée : le fond [CREUX] et une ombre intérieure en
     * haut, comme la cuvette des suggestions du clavier.
     */
    fun creux(ctx: Context, rayon: Float = 8f): Drawable {
        val r = dp(ctx, rayon).toFloat()
        val fond = GradientDrawable().apply { cornerRadius = r; setColor(Color.parseColor(CREUX)) }
        val ombre = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.argb(56, 0, 0, 0), Color.argb(0, 0, 0, 0))
        ).apply { cornerRadii = floatArrayOf(r, r, r, r, 0f, 0f, 0f, 0f) }
        return LayerDrawable(arrayOf(fond, ombre)).apply {
            setLayerInset(1, 0, 0, 0, 0)
            setLayerGravity(1, Gravity.TOP or Gravity.FILL_HORIZONTAL)
            setLayerHeight(1, dp(ctx, 6f))
        }
    }

    /**
     * Une tuile en relief : le [fond] posé sur un bord inférieur plus
     * foncé, comme une pièce qu'on peut prendre. [contour], s'il est donné,
     * cerne la tuile (la lettre qu'on est en train d'écrire).
     */
    fun tuile(
        ctx: Context,
        fond: Int,
        bord: Int = ombre(fond),
        contour: Int? = null,
        rayon: Float = 8f,
        degrade: Int? = null
    ): Drawable {
        val r = dp(ctx, rayon).toFloat()
        val dessous = GradientDrawable().apply { cornerRadius = r; setColor(bord) }
        val dessus = (if (degrade != null) GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(degrade, fond)
        ) else GradientDrawable().apply { setColor(fond) }).apply {
            cornerRadius = r
            if (contour != null) setStroke(dp(ctx, 1.5f), contour)
        }
        return LayerDrawable(arrayOf(dessous, dessus)).apply {
            setLayerInset(1, 0, 0, 0, dp(ctx, 3f))
        }
    }

    /** Une tuile de bois, qu'on déplace (Wuertmix). */
    fun bois(ctx: Context): Drawable = tuile(
        ctx, Color.parseColor(BOIS), Color.parseColor(BOIS_BORD), degrade = Color.parseColor(BOIS_CLAIR)
    )

    /** Le libellé d'un bouton plein, sans l'emoji de tête : il se fondrait dans l'aplat. */
    fun sansEmoji(texte: String): String = texte.dropWhile { !it.isLetterOrDigit() }.trim()

    /**
     * Le seul bouton plein de l'écran : une pilule de la couleur du jeu,
     * texte blanc, sans majuscules forcées. Désactivé, il pâlit et son texte
     * reste lisible (6,03:1 de l'encre atténuée sur le filet).
     */
    fun boutonPlein(ctx: Context, texte: String, couleur: Int): Button = Button(ctx).apply {
        text = sansEmoji(texte)
        isAllCaps = false
        textSize = 16f
        setTypeface(null, Typeface.BOLD)
        stateListAnimator = null
        minHeight = dp(ctx, 48f)
        background = GradientDrawable().apply {
            cornerRadius = dp(ctx, 24f).toFloat()
            color = ColorStateList(
                arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()),
                intArrayOf(Color.parseColor(FILET), couleur)
            )
        }
        setTextColor(
            ColorStateList(
                arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()),
                intArrayOf(Color.parseColor(ENCRE_ATTENUEE), Color.WHITE)
            )
        )
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 48f)
        )
    }

    /** Une action secondaire : pilule blanche cernée de [couleur], texte de [couleur]. */
    fun boutonContour(ctx: Context, texte: String, couleur: Int): Button = Button(ctx).apply {
        text = texte
        isAllCaps = false
        textSize = 14f
        setTypeface(null, Typeface.BOLD)
        stateListAnimator = null
        minHeight = dp(ctx, 48f)
        minimumHeight = dp(ctx, 48f)
        setPadding(dp(ctx, 8f), 0, dp(ctx, 8f), 0)
        background = GradientDrawable().apply {
            cornerRadius = dp(ctx, 24f).toFloat()
            setColor(Color.WHITE)
            setStroke(dp(ctx, 1.5f), couleur)
        }
        setTextColor(couleur)
    }

    /** Les chances du bonus, toujours visibles mais en une seule puce. */
    fun puceChance(ctx: Context, texte: String): TextView = TextView(ctx).apply {
        text = texte
        textSize = 12f
        setTextColor(Color.parseColor(ENCRE_ATTENUEE))
        setPadding(dp(ctx, 10f), dp(ctx, 4f), dp(ctx, 10f), dp(ctx, 4f))
        background = GradientDrawable().apply {
            cornerRadius = dp(ctx, 12f).toFloat()
            setColor(Color.WHITE)
            setStroke(dp(ctx, 1f), Color.parseColor(FILET))
        }
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(ctx, 10f) }
    }

    /**
     * Une icône ronde de l'en-tête : un cercle blanc de 36 dp, cerné du
     * filet, dans une cible de 48 dp. [description] la dit à TalkBack.
     */
    private fun icone(ctx: Context, dessin: Int, description: String, action: () -> Unit): View =
        ImageView(ctx).apply {
            setImageResource(dessin)
            setColorFilter(Color.parseColor(ENCRE_ATTENUEE), PorterDuff.Mode.SRC_IN)
            val marge = dp(ctx, 6f)
            val creuse = dp(ctx, 7f)
            background = android.graphics.drawable.InsetDrawable(
                GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.WHITE)
                    setStroke(dp(ctx, 1.5f), Color.parseColor(FILET))
                },
                marge
            )
            // Après le fond : un InsetDrawable impose sa marge comme rembourrage.
            setPadding(marge + creuse, marge + creuse, marge + creuse, marge + creuse)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = description
            layoutParams = LinearLayout.LayoutParams(dp(ctx, 48f), dp(ctx, 48f))
            setOnClickListener { action() }
        }

    /**
     * Le nom du jeu, en entier : sur un écran étroit il perd son emoji, puis
     * quelques points de taille, plutôt que de finir en « Wu… ».
     */
    private class TitreDeJeu(ctx: Context, private val entier: String) : androidx.appcompat.widget.AppCompatTextView(ctx) {
        private val nu = sansEmoji(entier)

        init {
            text = entier
            textSize = 20f
        }

        override fun onMeasure(largeurVoulue: Int, hauteurVoulue: Int) {
            val place = MeasureSpec.getSize(largeurVoulue) - paddingLeft - paddingRight
            if (MeasureSpec.getMode(largeurVoulue) != MeasureSpec.UNSPECIFIED && place > 0) {
                val essais = listOf(entier to 20f) + (20 downTo 12).map { nu to it.toFloat() }
                val (mot, taille) = essais.firstOrNull { (m, t) ->
                    textSize = t
                    kotlin.math.ceil(paint.measureText(m)) <= place
                } ?: essais.last()
                textSize = taille
                if (text.toString() != mot) text = mot
            }
            super.onMeasure(largeurVoulue, hauteurVoulue)
        }
    }

    /**
     * L'en-tête commun : l'emoji et le nom du jeu dans sa couleur (20 sp
     * gras, texte large), la petite jauge des cartes rares (81.2.0), la puce
     * du carnet, puis « ? » pour les règles et
     * ↻ pour une nouvelle partie.
     */
    fun enTete(
        ctx: Context,
        nom: String,
        encre: Int,
        carnet: View,
        regles: () -> Unit,
        nouvelle: () -> Unit,
        retour: (() -> Unit)? = null
    ): LinearLayout = LinearLayout(ctx).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        )
        // Le chevron de sortie, depuis la 74.4.0 : une partie occupe tout
        // l'écran, barre des destinations comprise, et c'est par lui qu'on
        // revient. Il tient dans l'en-tête du jeu plutôt que dans une barre
        // au-dessus : deux barres l'une sur l'autre mangeaient la table.
        retour?.let {
            addView(icone(ctx, R.drawable.ic_retour, sansEmoji(ctx.getString(R.string.sa_tous_les_jeux)), it),
                LinearLayout.LayoutParams(dp(ctx, 48f), dp(ctx, 48f)).apply { marginEnd = dp(ctx, 2f) })
        }
        addView(TitreDeJeu(ctx, nom).apply {
            setTypeface(null, Typeface.BOLD)
            setTextColor(encre)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        addView(PetitTube(ctx), LinearLayout.LayoutParams(dp(ctx, 32f), dp(ctx, 48f)).apply { marginEnd = dp(ctx, 4f) })
        (carnet.parent as? ViewGroup)?.removeView(carnet)
        addView(carnet, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { marginEnd = dp(ctx, 4f) })
        addView(icone(ctx, R.drawable.ic_regles, sansEmoji(ctx.getString(R.string.sa_regles_du_jeu)), regles))
        addView(icone(ctx, R.drawable.ic_nouvelle_partie, sansEmoji(ctx.getString(R.string.sa_nouvelle_partie)), nouvelle))
    }

    /**
     * La barre de progression fine, dans la couleur du jeu, sur la piste du
     * filet. Garde l'API de `ProgressBar` (`max`, `progress`).
     */
    fun barre(ctx: Context, couleur: Int): ProgressBar =
        ProgressBar(ctx, null, android.R.attr.progressBarStyleHorizontal).apply {
            val r = dp(ctx, 3f).toFloat()
            val piste = GradientDrawable().apply { cornerRadius = r; setColor(Color.parseColor(FILET)) }
            val plein = ClipDrawable(
                GradientDrawable().apply { cornerRadius = r; setColor(couleur) },
                Gravity.START, ClipDrawable.HORIZONTAL
            )
            progressDrawable = LayerDrawable(arrayOf(piste, plein)).apply {
                setId(0, android.R.id.background)
                setId(1, android.R.id.progress)
            }
            layoutParams = LinearLayout.LayoutParams(0, dp(ctx, 6f), 1f).apply {
                marginStart = dp(ctx, 10f); marginEnd = dp(ctx, 10f)
            }
        }

    /** La ligne sous l'en-tête : [gauche], la [barre] (ou les [Perles]), [droite]. */
    fun ligneProgression(ctx: Context, gauche: View, barre: View, droite: View): LinearLayout =
        LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(ctx, 2f); bottomMargin = dp(ctx, 8f) }
            addView(gauche)
            addView(barre)
            addView(droite)
        }

    /** L'état d'une tuile de bois sur la table : voir [peindreTuile]. */
    enum class EtatTuile { LIBRE, ETEINTE, VIDE }

    /**
     * Une tuile de bois qu'on prend et qu'on pose (Wuertlück, 70.5.0) : 60 dp
     * de haut, mot gras 18 sp en encre de bois (8,02:1 sur le bois, 10,05:1
     * sur son reflet clair), qui rétrécit jusqu'à 13 sp pour un mot long
     * plutôt que de se couper.
     */
    fun tuileBois(ctx: Context): Button = Button(ctx).apply {
        textSize = 18f
        setTypeface(null, Typeface.BOLD)
        isAllCaps = false
        maxLines = 1
        stateListAnimator = null
        minHeight = dp(ctx, 60f)
        minimumHeight = dp(ctx, 60f)
        androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
            this, 12, 18, 1, TypedValue.COMPLEX_UNIT_SP
        )
        peindreTuile(this, EtatTuile.LIBRE)
    }

    /**
     * [LIBRE] : la tuile de bois en relief ; [ETEINTE] : un creux, le mot en
     * encre atténuée (5,04:1 sur le creux), pour un essai qui n'est pas entré ;
     * [VIDE] : le creux seul, la place d'une tuile que le joker a retirée.
     */
    fun peindreTuile(bouton: Button, etat: EtatTuile) {
        val ctx = bouton.context
        when (etat) {
            EtatTuile.LIBRE -> {
                bouton.background = bois(ctx)
                bouton.setTextColor(Color.parseColor(ENCRE_BOIS))
            }
            EtatTuile.ETEINTE -> {
                bouton.background = creux(ctx, 10f)
                bouton.setTextColor(Color.parseColor(ENCRE_ATTENUEE))
            }
            EtatTuile.VIDE -> {
                bouton.background = creux(ctx, 10f)
                bouton.setTextColor(Color.TRANSPARENT)
            }
        }
        bouton.isEnabled = etat == EtatTuile.LIBRE
        bouton.setPadding(dp(ctx, 6f), dp(ctx, 6f), dp(ctx, 6f), dp(ctx, 9f))
    }

    /** Le bord d'une tuile blanche : un beige qui la détache du tapis. */
    const val BORD_BLANC = "#E0D9CC"

    /**
     * Une proposition de questionnaire (Wuertlück, Zuelwuert), 52 dp de haut
     * au moins, texte gras 16 sp. Sa couleur se pose avec [proposition].
     */
    fun boutonProposition(ctx: Context): Button = Button(ctx).apply {
        textSize = 16f
        setTypeface(null, Typeface.BOLD)
        isAllCaps = false
        stateListAnimator = null
        minHeight = dp(ctx, 52f)
        minimumHeight = dp(ctx, 52f)
        proposition(this)
    }

    /**
     * Pose une proposition sur la table : sans [plein], une tuile blanche à
     * encre noire qu'on peut toucher ; [eteinte], un creux à encre atténuée
     * (6,57:1) ; sinon une tuile pleine de [plein] à texte blanc (juste,
     * faux, l'offre du jeu).
     */
    fun proposition(bouton: Button, plein: Int? = null, eteinte: Boolean = false) {
        val ctx = bouton.context
        when {
            eteinte -> {
                bouton.background = creux(ctx)
                bouton.setTextColor(Color.parseColor(ENCRE_ATTENUEE))
            }
            plein == null -> {
                bouton.background = tuile(ctx, Color.WHITE, Color.parseColor(BORD_BLANC))
                bouton.setTextColor(Color.parseColor(ENCRE))
            }
            else -> {
                bouton.background = tuile(ctx, plein)
                bouton.setTextColor(Color.WHITE)
            }
        }
        // Le fond remet le rembourrage à zéro : on le repose après,
        // 3 dp de plus en bas pour le bord de la tuile.
        bouton.setPadding(dp(ctx, 16f), dp(ctx, 10f), dp(ctx, 16f), dp(ctx, 13f))
    }

    /**
     * Le joker : une pilule en contour, de [couleur] quand on le tient,
     * grise sinon ; elle dit toujours comment le gagner.
     */
    fun boutonJoker(ctx: Context): Button = Button(ctx).apply {
        textSize = 13f
        isAllCaps = false
        setTypeface(null, Typeface.BOLD)
        stateListAnimator = null
        minHeight = dp(ctx, 48f)
        minimumHeight = dp(ctx, 48f)
    }

    fun peindreJoker(bouton: Button, tenu: Boolean, couleur: Int) {
        val ctx = bouton.context
        bouton.background = GradientDrawable().apply {
            cornerRadius = dp(ctx, 24f).toFloat()
            setColor(Color.WHITE)
            setStroke(dp(ctx, if (tenu) 1.5f else 1f), if (tenu) couleur else Color.parseColor(FILET))
        }
        bouton.setTextColor(if (tenu) couleur else Color.parseColor(ENCRE_ATTENUEE))
        bouton.setPadding(dp(ctx, 12f), dp(ctx, 6f), dp(ctx, 12f), dp(ctx, 6f))
    }

    /**
     * Le choix de la difficulté : une pilule blanche à segments. Les
     * segments ([segment]) font 42 dp, la pilule 48 dp avec son liseré.
     */
    fun segments(ctx: Context): LinearLayout = LinearLayout(ctx).apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(ctx, 4f); bottomMargin = dp(ctx, 10f) }
        orientation = LinearLayout.HORIZONTAL
        setPadding(dp(ctx, 3f), dp(ctx, 3f), dp(ctx, 3f), dp(ctx, 3f))
        background = GradientDrawable().apply {
            cornerRadius = dp(ctx, 24f).toFloat()
            setColor(Color.WHITE)
            setStroke(dp(ctx, 1f), Color.parseColor(FILET))
        }
    }

    fun segment(ctx: Context): Button = Button(ctx).apply {
        layoutParams = LinearLayout.LayoutParams(0, dp(ctx, 42f), 1f)
        textSize = 13f
        isAllCaps = false
        maxLines = 1
        stateListAnimator = null
        minHeight = 0
        minimumHeight = 0
        minWidth = 0
        minimumWidth = 0
        setPadding(dp(ctx, 4f), 0, dp(ctx, 4f), 0)
    }

    /** Le segment actif : pilule de [couleur], texte blanc ; les autres, encre atténuée sur blanc. */
    fun marquerSegment(bouton: Button, actif: Boolean, couleur: Int) {
        bouton.background = if (actif) GradientDrawable().apply {
            cornerRadius = dp(bouton.context, 21f).toFloat()
            setColor(couleur)
        } else null
        bouton.setTextColor(if (actif) Color.WHITE else Color.parseColor(ENCRE_ATTENUEE))
        bouton.setTypeface(null, if (actif) Typeface.BOLD else Typeface.NORMAL)
    }

    /** La carte blanche posée sur le tapis : la phrase de Wuertlück, l'opération de Zuelwuert. */
    fun carte(vue: View) {
        val ctx = vue.context
        vue.background = GradientDrawable().apply {
            cornerRadius = dp(ctx, 12f).toFloat()
            setColor(Color.WHITE)
            setStroke(dp(ctx, 1f), Color.parseColor(FILET))
        }
        vue.elevation = dp(ctx, 1f).toFloat()
    }

    /** Les règles, derrière le « ? » : une fenêtre qu'on lit et qu'on ferme. */
    fun montrerRegles(ctx: Context, texte: CharSequence) {
        android.app.AlertDialog.Builder(ctx)
            .setTitle(sansEmoji(ctx.getString(R.string.sa_regles_du_jeu)))
            .setMessage(texte)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }
}
