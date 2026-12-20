package com.example.kreyolkeyboard.recompense

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.example.kreyolkeyboard.crossword.Fanfare
import com.example.kreyolkeyboard.recompense.BonusSurprise.Lot

/**
 * Le rouleau du bonus surprise : une baraque de foire brune, une rangée
 * d'ampoules, une fenêtre de trois cases où défilent les lots, puis le titre
 * et ce qui est gagné. Voir [QuasiGain] pour ce que le rouleau montre.
 *
 * Mêmes règles que [Fanfare] : il se pose sur l'écran du jeu et s'en va de
 * lui-même ; un appui le fait partir tout de suite (« Passer » dès le premier
 * instant) ; en animations réduites, il s'affiche arrêté. Aucun son de plus.
 */
object RouleauBonus {

    private const val ENTREE = 200L
    private const val ROULE = 1_250L
    private const val TENUE = 1_600L
    private const val SORTIE = 260L
    private const val TENUE_FIXE = 2_200L

    /** Les mots des cases, dans la langue de l'interface. */
    data class Libelles(val brillant: String, val carte: String, val double: String) {
        fun de(lot: Lot) = when (lot) {
            Lot.BRILLANT -> brillant
            Lot.CARTE -> carte
            Lot.DOUBLE -> double
        }
    }

    /**
     * Pose le rouleau au centre de [ancre], dans [hote], et le fait tourner
     * jusqu'à [lot]. [titre] et [gain] s'affichent dessous quand il s'arrête.
     * Rend la vue, pour que l'écran puisse la retirer avec [Fanfare.retirer].
     */
    fun montrer(
        hote: ViewGroup,
        ancre: View,
        lot: Lot,
        libelles: Libelles,
        titre: String,
        gain: String,
        anime: Boolean,
        hauteur: Float = 0.5f
    ): View {
        val ctx = hote.context
        val d = ctx.resources.displayMetrics.density
        val brun = Color.parseColor("#4E342E")
        val or = Color.parseColor("#FFD54F")
        val caseH = (40 * d).toInt()
        val largeur = (250 * d).toInt()

        val baraque = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding((12 * d).toInt(), (10 * d).toInt(), (12 * d).toInt(), (12 * d).toInt())
            background = GradientDrawable().apply {
                cornerRadius = 18 * d
                setColor(brun)
                setStroke((3 * d).toInt(), or)
            }
            elevation = 12 * d
            alpha = 0f
            isClickable = true
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        baraque.setOnClickListener { Fanfare.retirer(baraque) }

        // Les ampoules, une sur deux allumée : le décor de la Schueberfouer.
        val ampoules = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        repeat(9) { i ->
            ampoules.addView(View(ctx).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(if (i % 2 == 0) or else Color.parseColor("#8D6E63"))
                }
            }, LinearLayout.LayoutParams((9 * d).toInt(), (9 * d).toInt()).apply {
                setMargins((5 * d).toInt(), 0, (5 * d).toInt(), (8 * d).toInt())
            })
        }
        baraque.addView(ampoules)

        // La fenêtre : trois cases, celle du milieu cerclée d'orange.
        val fenetre = FrameLayout(ctx).apply {
            background = GradientDrawable().apply {
                cornerRadius = 10 * d
                setColor(Color.parseColor("#EFEBE9"))
            }
            clipChildren = true
            clipToOutline = true
            outlineProvider = android.view.ViewOutlineProvider.BACKGROUND
        }
        val bande = QuasiGain.bande(lot)
        val arret = QuasiGain.arret(lot)
        val colonne = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        bande.forEachIndexed { i, l ->
            colonne.addView(TextView(ctx).apply {
                text = libelles.de(l)
                gravity = Gravity.CENTER
                textSize = if (i == arret) 19f else 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor(if (i == arret) "#4E342E" else "#8D6E63"))
            }, LinearLayout.LayoutParams(largeur - (24 * d).toInt(), caseH))
        }
        fenetre.addView(colonne, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, caseH * bande.size
        ))
        fenetre.addView(View(ctx).apply {
            background = GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                setStroke((3 * d).toInt(), Color.parseColor("#AD5600"))
            }
        }, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, caseH).apply {
            topMargin = caseH
        })
        baraque.addView(fenetre, LinearLayout.LayoutParams(largeur - (24 * d).toInt(), caseH * 3))

        val vueTitre = TextView(ctx).apply {
            text = titre
            textSize = 26f
            setTypeface(null, Typeface.BOLD)
            setTextColor(or)
            gravity = Gravity.CENTER
            setPadding(0, (8 * d).toInt(), 0, 0)
        }
        val vueGain = TextView(ctx).apply {
            text = gain
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        baraque.addView(vueTitre)
        baraque.addView(vueGain)

        hote.addView(
            baraque,
            FrameLayout.LayoutParams(largeur, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.START)
        )
        hote.announceForAccessibility("$titre $gain")

        // La case d'arrêt au milieu de la fenêtre.
        val fin = -(arret - 1) * caseH.toFloat()
        baraque.post {
            if (baraque.parent == null) return@post
            val h = IntArray(2).also { hote.getLocationInWindow(it) }
            val a = IntArray(2).also { ancre.getLocationInWindow(it) }
            baraque.x = (a[0] - h[0]) + (ancre.width - baraque.width) / 2f
            baraque.y = (a[1] - h[1]) + ancre.height * hauteur - baraque.height / 2f
            if (!anime) {
                colonne.translationY = fin
                baraque.alpha = 1f
                baraque.postDelayed({ Fanfare.retirer(baraque) }, TENUE_FIXE)
                return@post
            }
            colonne.translationY = 0f
            vueTitre.alpha = 0f
            vueGain.alpha = 0f
            baraque.animate().alpha(1f).setDuration(ENTREE).withEndAction {
                colonne.animate()
                    .translationY(fin)
                    .setDuration(ROULE)
                    .setInterpolator(DecelerateInterpolator(2.2f))
                    .withEndAction {
                        vueTitre.scaleX = 0.6f; vueTitre.scaleY = 0.6f
                        vueTitre.animate().alpha(1f).scaleX(1f).scaleY(1f)
                            .setDuration(220).setInterpolator(OvershootInterpolator(2.5f))
                        vueGain.animate().alpha(1f).setStartDelay(120).setDuration(200)
                        baraque.postDelayed({
                            baraque.animate().alpha(0f).setDuration(SORTIE)
                                .withEndAction { Fanfare.retirer(baraque) }
                        }, TENUE)
                    }
            }
        }
        return baraque
    }
}
