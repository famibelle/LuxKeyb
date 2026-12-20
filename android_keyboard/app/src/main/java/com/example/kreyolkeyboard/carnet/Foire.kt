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
 * retournement : un chenillard d'ampoules, et une jauge de fête foraine dont
 * le palet monte jusqu'à la rareté de la carte.
 *
 * C'est du **décor** (`GAMIFICATION-CARNET.md` §10) : la rareté est tirée
 * avant que la pochette s'ouvre. La jauge la montre, elle ne la décide pas ; son
 * palet monte en ralentissant et **ne dépasse jamais** le palier de la carte,
 * puis ne redescend pas : pas de palet qui frôle l'étoile et retombe. Les deux
 * s'effacent au retournement ; sous animations réduites, la pochette arrive
 * face visible et ils n'apparaissent pas.
 *
 * Tout ce qui décide est ici, sans vue, pour être testé.
 */
object Foire {

    /** La durée d'un état du chenillard : une ampoule sur deux, puis l'autre. */
    const val BATTEMENT = 160L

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

    /** L'ampoule de rang [rang] est-elle allumée à l'instant [ms] ? */
    fun allumee(rang: Int, ms: Long): Boolean = ((ms / BATTEMENT) + rang) % 2 == 0L

    /** Le cadre de [cible] tel qu'il se voit, translation comprise. */
    internal fun cadre(cible: View): RectF {
        val l = cible.left + cible.translationX
        val t = cible.top + cible.translationY
        return RectF(l, t, l + cible.width, t + cible.height)
    }
}

/**
 * Le chenillard : des ampoules autour de [cible], une sur deux allumée, qui
 * échangent à chaque [Foire.BATTEMENT]. Posé dans le même parent que [cible],
 * sur toute sa surface.
 */
class Chenillard(context: Context, private val cible: View) : View(context) {

    private val d = resources.displayMetrics.density
    private val allumee = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD54F") }
    private val lueur = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#55FFC107") }
    private val eteinte = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#8D6E63") }
    private val socle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#4E342E")
        style = Paint.Style.STROKE
    }
    private var animateur: ValueAnimator? = null
    private var depart = 0L

    /** L'instant affiché, en ms depuis l'allumage ; posé à la main par les tests. */
    internal var instant = 0L

    init {
        isClickable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    /** Allume le chenillard ; il tourne jusqu'à [eteindre]. */
    fun allumer() {
        depart = System.currentTimeMillis()
        animateur?.cancel()
        animateur = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1000L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                instant = System.currentTimeMillis() - depart
                invalidate()
            }
            start()
        }
    }

    /** S'efface en [duree] ms puis s'arrête. */
    fun eteindre(duree: Long = 220L) {
        animate().alpha(0f).setDuration(duree).withEndAction {
            animateur?.cancel()
            animateur = null
            (parent as? android.view.ViewGroup)?.removeView(this)
        }.start()
    }

    override fun onDetachedFromWindow() {
        animateur?.cancel()
        animateur = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (cible.width == 0) return
        val r = Foire.cadre(cible)
        val marge = 11 * d
        r.inset(-marge, -marge)
        // Le socle sombre où sont vissées les ampoules : un cadre, pas un
        // fond, pour laisser voir le halo derrière la carte.
        val epaisseur = 14 * d
        val milieu = RectF(r).apply { inset(epaisseur / 2, epaisseur / 2) }
        socle.strokeWidth = epaisseur
        canvas.drawRoundRect(milieu, 8 * d, 8 * d, socle)
        val rayon = 4.2f * d
        val pas = 17 * d
        var rang = 0
        fun ampoule(x: Float, y: Float) {
            if (Foire.allumee(rang, instant)) {
                canvas.drawCircle(x, y, rayon * 2f, lueur)
                canvas.drawCircle(x, y, rayon, allumee)
            } else canvas.drawCircle(x, y, rayon, eteinte)
            rang++
        }
        fun cote(x0: Float, y0: Float, x1: Float, y1: Float) {
            val longueur = kotlin.math.hypot(x1 - x0, y1 - y0)
            val n = max(1, (longueur / pas).toInt())
            for (i in 0 until n) {
                val f = i.toFloat() / n
                ampoule(x0 + (x1 - x0) * f, y0 + (y1 - y0) * f)
            }
        }
        cote(milieu.left, milieu.top, milieu.right, milieu.top)
        cote(milieu.right, milieu.top, milieu.right, milieu.bottom)
        cote(milieu.right, milieu.bottom, milieu.left, milieu.bottom)
        cote(milieu.left, milieu.bottom, milieu.left, milieu.top)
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
