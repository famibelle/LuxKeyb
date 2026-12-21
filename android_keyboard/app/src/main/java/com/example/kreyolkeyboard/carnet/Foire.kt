package com.example.kreyolkeyboard.carnet

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * La foire autour du dos de la carte, pendant l'attente qui précède le
 * retournement : une jauge de fête foraine dont le palet monte jusqu'à la
 * rareté de la carte. Le chenillard d'ampoules qui l'accompagnait est parti en
 * 60.0.0 : décor, pas mécanique.
 *
 * C'est du **décor** (`GAMIFICATION-CARNET.md` §10) : la rareté est tirée
 * avant que la pochette s'ouvre. La jauge la montre, elle ne la décide pas ; son
 * palet monte en ralentissant et **ne dépasse jamais** le palier de la carte,
 * puis ne redescend pas : pas de palet qui frôle l'étoile et retombe. Elle
 * s'efface au retournement ; sous animations réduites, la pochette arrive
 * face visible et elle n'apparaît pas.
 *
 * Tout ce qui décide est ici, sans vue, pour être testé.
 */
object Foire {

    /** Le palier de la jauge pour [rarete], du bas (0, commune) au haut. */
    fun palier(rarete: Rarete): Int = rarete.ordinal

    /** Le nombre de paliers de la jauge. */
    val PALIERS = Rarete.values().size

    /**
     * La hauteur du palet, de 0 (en bas) à 1 (en haut), à la [progression]
     * (0 à 1) de sa montée vers [rarete]. Elle ralentit, ne dépasse jamais le
     * palier et ne redescend pas.
     */
    fun hauteur(rarete: Rarete, progression: Float): Float {
        val p = progression.coerceIn(0f, 1f)
        val ralenti = 1f - (1f - p) * (1f - p)
        return ralenti * cible(rarete)
    }

    /** La hauteur du palier de [rarete], de 0 à 1. */
    fun cible(rarete: Rarete): Float = palier(rarete).toFloat() / (PALIERS - 1)

    /** Le cadre de [cible] tel qu'il se voit, translation comprise. */
    internal fun cadre(cible: View): RectF {
        val l = cible.left + cible.translationX
        val t = cible.top + cible.translationY
        return RectF(l, t, l + cible.width, t + cible.height)
    }
}

/**
 * La jauge de foire, à droite de [cible], ou dessous faute de place : quatre paliers (● ◆ ★ ✦, aux
 * couleurs des raretés) et un palet qui monte jusqu'à celui de [rarete].
 * Une cloche en haut ; elle ne sonne que pour une très rare.
 */
class Jauge(context: Context, private val cible: View, private val rarete: Rarete) : View(context) {

    private val d = resources.displayMetrics.density
    private val tube = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val bord = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3 * d
        color = Color.parseColor("#4E342E")
    }
    private val symbole = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
        textSize = 14 * d
    }
    private val palet = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rarete.couleur }
    private val anneau = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * d
        color = Color.WHITE
    }
    private val cloche = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFC107") }
    private val brun = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#4E342E") }

    /** La montée du palet, de 0 à 1 ; posée à la main par les tests. */
    internal var progression = 0f

    /** Le balancement de la cloche, de 0 à 1. */
    private var sonnerie = 0f

    init {
        isClickable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    /** Fait monter le palet en [duree] ms, puis sonne la cloche d'une très rare. */
    fun monter(duree: Long) {
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = max(1L, duree)
            interpolator = LinearInterpolator()
            addUpdateListener {
                progression = it.animatedValue as Float
                invalidate()
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    if (rarete == Rarete.TRES_RARE) sonner()
                }
            })
            start()
        }
    }

    private fun sonner() {
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 380L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                sonnerie = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    /** S'efface en [duree] ms puis se retire. */
    fun effacer(duree: Long = 220L) {
        animate().alpha(0f).setDuration(duree).withEndAction {
            (parent as? android.view.ViewGroup)?.removeView(this)
        }.start()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (cible.width == 0) return
        val r = Foire.cadre(cible)
        val largeur = 26 * d
        val aDroite = width - r.right
        val dessous = height - r.bottom
        // Debout à droite du dos quand il y a la place (tablette, écran
        // large) ; sinon couchée sous lui, la cloche au bout à droite : sur un
        // téléphone de 360 dp, le cadre ne laisse que 50 dp sur le côté.
        val debout = aDroite >= largeur + 30 * d
        if (!debout && dessous < largeur + 24 * d) return

        // Le tube, d'un bout (le palier commun) à l'autre (le très rare).
        val tubeR: RectF
        val depart: Float
        val arrivee: Float
        val axe: Float
        if (debout) {
            axe = r.right + min(aDroite / 2f, 11 * d + 14 * d + largeur / 2f)
            val haut = r.top + r.height() * 0.16f
            val bas = r.bottom - r.height() * 0.06f
            tubeR = RectF(axe - largeur / 2f, haut, axe + largeur / 2f, bas)
            depart = bas - largeur / 2f - 4 * d
            arrivee = haut + largeur / 2f + 4 * d
        } else {
            axe = r.bottom + 14 * d + largeur / 2f
            val gauche = r.left + r.width() * 0.10f
            val droite = r.right - r.width() * 0.18f
            tubeR = RectF(gauche, axe - largeur / 2f, droite, axe + largeur / 2f)
            depart = gauche + largeur / 2f + 4 * d
            arrivee = droite - largeur / 2f - 4 * d
        }
        canvas.drawRoundRect(tubeR, largeur / 2f, largeur / 2f, tube)
        fun le(h: Float) = depart + (arrivee - depart) * h
        fun ecrire(texte: String, t: Float) {
            val dy = -(symbole.descent() + symbole.ascent()) / 2f
            if (debout) canvas.drawText(texte, axe, t + dy, symbole)
            else canvas.drawText(texte, t, axe + dy, symbole)
        }

        Rarete.values().forEach { r2 ->
            symbole.color = r2.couleur
            ecrire(r2.symbole, le(Foire.cible(r2)))
        }

        // Le palet.
        val t = le(Foire.hauteur(rarete, progression))
        val demi = largeur / 2f - 3 * d
        val p = if (debout) RectF(axe - demi, t - 9 * d, axe + demi, t + 9 * d)
        else RectF(t - 9 * d, axe - demi, t + 9 * d, axe + demi)
        canvas.drawRoundRect(p, 9 * d, 9 * d, palet)
        canvas.drawRoundRect(p, 9 * d, 9 * d, anneau)
        // Le symbole du palier, en blanc sur le palet, une fois arrivé.
        if (progression >= 1f) {
            symbole.color = Color.WHITE
            ecrire(rarete.symbole, t)
        }
        canvas.drawRoundRect(tubeR, largeur / 2f, largeur / 2f, bord)

        // La cloche au bout du très rare, qui se balance quand il l'atteint.
        canvas.save()
        // Couchée, la cloche se pend juste après le bout du tube, droite.
        if (debout) canvas.translate(axe, tubeR.top) else canvas.translate(tubeR.right + 16 * d, axe + 9 * d)
        val angle = if (sonnerie > 0f) sin(sonnerie * 6 * Math.PI).toFloat() * 18f * (1f - sonnerie) else 0f
        canvas.rotate(angle, 0f, -16 * d)
        canvas.drawArc(RectF(-10 * d, -18 * d, 10 * d, -2 * d), 180f, 180f, true, cloche)
        canvas.drawRect(-12 * d, -4 * d, 12 * d, -1 * d, brun)
        canvas.restore()
    }
}
