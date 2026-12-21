package com.example.kreyolkeyboard.recompense

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import com.example.kreyolkeyboard.Encres
import com.example.kreyolkeyboard.R

/**
 * Ce qui se voit du [Combo] : cinq encoches qui se remplissent, le
 * multiplicateur dans une pastille ronde, les points de la partie, et la
 * ligne de la carte en plus quand la jauge est pleine.
 *
 * Règles de `GAMIFICATION-CARNET.md` §10 : une erreur vide la jauge sans
 * secousse ni son, rien ne punit ; en animations réduites, l'état final
 * s'affiche directement. La jauge n'est pas cliquable : elle ne fait que
 * montrer ce que les mots trouvés ont rapporté.
 */
class JaugeCombo(context: Context, private val couleur: Int = Color.parseColor(Encres.ORANGE)) :
    LinearLayout(context) {

    private val d = resources.displayMetrics.density
    private val titre: TextView
    private val points: TextView
    private val encoches = mutableListOf<View>()
    private val pastille: TextView
    private val ligneCarte: TextView
    private var affiche: Combo.Etat? = null

    /** Le compte des points : là où s'envolent ceux d'un mot trouvé (70.6.0). */
    val vuePoints: View get() = points

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding((14 * d).toInt(), (10 * d).toInt(), (12 * d).toInt(), (10 * d).toInt())
        background = GradientDrawable().apply {
            cornerRadius = 14 * d
            setColor(Color.WHITE)
        }
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES

        val colonne = LinearLayout(context).apply {
            orientation = VERTICAL
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
        }
        val ligneTitre = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        titre = TextView(context).apply {
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
            textSize = 12f
            letterSpacing = 0.06f
            setTypeface(null, Typeface.BOLD)
            setTextColor(couleur)
            isAllCaps = true
        }
        points = TextView(context).apply {
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#5D4037"))
        }
        ligneTitre.addView(titre)
        ligneTitre.addView(points)
        colonne.addView(ligneTitre)

        val rangee = LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
                .apply { topMargin = (6 * d).toInt() }
        }
        repeat(Combo.ENCOCHES) { i ->
            val encoche = View(context).apply {
                layoutParams = LayoutParams(0, (16 * d).toInt(), 1f).apply {
                    if (i > 0) leftMargin = (5 * d).toInt()
                }
            }
            encoches += encoche
            rangee.addView(encoche)
        }
        colonne.addView(rangee)

        ligneCarte = TextView(context).apply {
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
                .apply { topMargin = (6 * d).toInt() }
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(couleur)
            visibility = View.GONE
        }
        colonne.addView(ligneCarte)
        addView(colonne)

        pastille = TextView(context).apply {
            layoutParams = LayoutParams((54 * d).toInt(), (54 * d).toInt())
                .apply { leftMargin = (12 * d).toInt() }
            gravity = Gravity.CENTER
            textSize = 21f
            setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD))
            setTextColor(Color.WHITE)
            includeFontPadding = false
        }
        addView(pastille)

        montrer(Combo.Etat(), anime = false)
    }

    /**
     * Affiche [etat]. [annonces] sont les lignes à montrer sous les encoches,
     * déjà rédigées : la carte en plus de la jauge pleine, un bonus surprise.
     * [anime] fait sauter l'encoche qui vient de se remplir et la pastille
     * quand le multiplicateur monte.
     */
    fun montrer(etat: Combo.Etat, anime: Boolean, annonces: List<String> = emptyList()) {
        val avant = affiche
        affiche = etat
        // Une seule bonne réponse n'est pas encore une série.
        titre.text = if (etat.serie < Combo.SEUIL_X2) {
            context.getString(R.string.combo_titre)
        } else {
            context.getString(R.string.combo_titre) + " · " +
                resources.getQuantityString(R.plurals.combo_serie, etat.serie, etat.serie)
        }
        points.text = resources.getQuantityString(R.plurals.combo_points, etat.points, etat.points)

        val pleines = etat.encoches
        encoches.forEachIndexed { i, encoche ->
            encoche.animate().cancel()
            encoche.scaleX = 1f
            encoche.scaleY = 1f
            encoche.background = GradientDrawable().apply {
                cornerRadius = 8 * d
                if (i < pleines) {
                    orientation = GradientDrawable.Orientation.TOP_BOTTOM
                    colors = intArrayOf(Color.parseColor("#FFB74D"), Color.parseColor("#E65100"))
                    setStroke((2 * d).toInt(), Color.parseColor("#BF360C"))
                } else {
                    setColor(Color.parseColor("#ECEFF1"))
                    setStroke((2 * d).toInt(), Color.parseColor("#CFD8DC"))
                }
            }
        }

        val mult = etat.multiplicateur
        pastille.text = "×$mult"
        pastille.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(if (etat.serie > 0) couleur else Color.parseColor("#BDBDBD"))
            setStroke((4 * d).toInt(), Color.parseColor(if (etat.serie > 0) "#FFD54F" else "#E0E0E0"))
        }

        if (annonces.isNotEmpty()) {
            ligneCarte.text = annonces.joinToString("\n")
            ligneCarte.visibility = View.VISIBLE
        } else {
            ligneCarte.visibility = View.GONE
        }

        contentDescription = (listOf(titre.text, points.text, "×$mult") + annonces).joinToString(", ")
        if (annonces.isNotEmpty()) announceForAccessibility(ligneCarte.text)

        if (!anime || avant == null || etat.serie <= avant.serie) return
        if (etat.serie > 0) {
            val toutes = Combo.jaugePleine(etat.serie)
            if (toutes) {
                encoches.forEachIndexed { i, e -> sauter(e, i * 50L, 1.3f) }
            } else {
                encoches.getOrNull(pleines - 1)?.let { sauter(it, 0L, 1.35f) }
            }
        }
        if (mult > avant.multiplicateur) sauter(pastille, 80L, 1.3f)
    }

    private fun sauter(vue: View, delai: Long, echelle: Float) {
        vue.scaleX = 1f
        vue.scaleY = 1f
        vue.animate()
            .setStartDelay(delai)
            .scaleX(echelle).scaleY(echelle)
            .setDuration(110)
            .setInterpolator(null)
            .withEndAction {
                vue.animate().setStartDelay(0).scaleX(1f).scaleY(1f)
                    .setDuration(180).setInterpolator(OvershootInterpolator(3f))
            }
    }
}
