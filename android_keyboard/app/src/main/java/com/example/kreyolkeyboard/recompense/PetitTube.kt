package com.example.kreyolkeyboard.recompense

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import androidx.core.graphics.ColorUtils
import com.example.kreyolkeyboard.carnet.Pochette
import com.example.kreyolkeyboard.carnet.Rarete
import kotlin.math.sin

/**
 * La jauge des cartes rares en petit : un tube de verre debout, coiffé d'une
 * boule au signe de la carte à venir (★ ou ✦).
 *
 * Dans l'en-tête de chaque jeu, pour que le joueur sache où il en est pendant
 * sa partie, et au bilan. Elle se tient à jour toute seule tant qu'elle est à
 * l'écran, et la toucher explique comment elle se remplit. La grande, celle
 * qui éclate, est [com.example.kreyolkeyboard.carnet.SceneJauge].
 *
 * Pendant la partie, [JaugeEnJeu] la conduit : [promettre] montre en clair ce
 * que la partie rapportera, [recevoir] prend la goutte d'un mot qui ne change
 * pas le niveau, [retenir] garde la jauge pleine jusqu'à la pochette. Au bilan, [poser] et [verser] la conduisent point par point.
 */
class PetitTube(context: Context) : View(context) {

    private var etat = JaugeRare.etat(context)
    /** Le niveau dessiné, de 0 à [JaugeRare.SEUIL] ; il rejoint celui de la jauge en montant. */
    internal var niveau = etat.rempli.toFloat()
        private set
    private var montee: ValueAnimator? = null

    /** Un trait tous les [graduation] points ; 0 : aucun. */
    var graduation = 0
        set(valeur) { field = valeur; invalidate() }

    /** Le niveau promis par la partie en cours, en clair au-dessus du vrai ; 0 : rien de promis. */
    internal var promis = 0f
        private set
    private var promesse: ValueAnimator? = null
    /** Le nombre de cartes données quand la jauge a été retenue, ou `null`. */
    private var retenue: Int? = null
    /** La partie est comptée, mais sa dernière goutte vole encore : le niveau l'attend. */
    private var attend = false
    /** Vrai au bilan : le tube suit son appelant, plus la jauge. */
    private var conduit = false

    // Ce qui bouge dans le tube : la vague et les bulles, la goutte qui tombe.
    private var remous: ValueAnimator? = null
    private var chute: ValueAnimator? = null
    /** Ce que fera la goutte qui tombe, une fois au fond. */
    private var auFond: (() -> Unit)? = null
    private var force = 0f
    private var instant = 0f
    private var goutte: Float? = null
    private val onde = Path()
    private val pointille = DashPathEffect(floatArrayOf(3.6f, 2.4f), 0f)
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val forme = RectF()
    private val dedans = Path()

    // Gardé dans un champ : les préférences ne tiennent leur témoin que par une référence faible.
    private val temoin = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> relire(true) }

    init {
        isClickable = true
        isFocusable = true
        contentDescription = JaugeRare.texteNu(context, etat)
        setOnClickListener { JaugeRare.expliquer(context) }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        JaugeRare.prefs(context).registerOnSharedPreferenceChangeListener(temoin)
        relire(false)
    }

    override fun onDetachedFromWindow() {
        JaugeRare.prefs(context).unregisterOnSharedPreferenceChangeListener(temoin)
        montee?.cancel()
        promesse?.cancel()
        remous?.cancel()
        chute?.cancel()
        animate().cancel()
        super.onDetachedFromWindow()
    }

    /** La couleur de la carte à venir, celle du liquide et des gouttes. */
    val couleur: Int get() = etat.palier.couleur

    /**
     * Montre en clair que la partie rapportera [points] si elle se finit ; 0
     * retire la promesse. Le vrai niveau ne bouge pas.
     */
    fun promettre(points: Int, anime: Boolean) {
        val cible = if (points <= 0) 0f else (etat.rempli + points).coerceAtMost(JaugeRare.SEUIL).toFloat()
        promesse?.cancel()
        if (!anime || cible == 0f || Pochette.animationsReduites(context)) {
            promis = cible
            invalidate()
            return
        }
        val depart = maxOf(promis, niveau)
        tomber(depart) {
            promesse = monter(depart, cible) { promis = it }
        }
    }

    /**
     * Une goutte arrive sans rien ajouter à la promesse : elle tombe, le
     * liquide remue. [verser] : la partie est comptée, le vrai niveau monte.
     */
    fun recevoir(verser: Boolean = false) {
        tomber(maxOf(promis, niveau)) {
            if (verser && attend) {
                attend = false
                relire(true)
            }
        }
    }

    /**
     * La partie se finit : la jauge garde son tube même si la carte due est
     * donnée entre-temps. Sans cela, la pochette se prépare en fond et le tube
     * repart du fond avant qu'on l'ait vu plein. [attendre] : une goutte vole
     * encore, le niveau montera quand elle tombera ([recevoir]).
     */
    fun retenir(attendre: Boolean = false) {
        retenue = etat.donnees
        attend = attendre
    }

    /** La pochette est refermée : la jauge dit de nouveau où elle en est, sans bouger. */
    fun relacher() {
        retenue = null
        attend = false
        relire(false)
    }

    /** Au bilan : montre [e] sans bouger. À partir de là, le tube ne suit plus la jauge tout seul. */
    fun poser(e: JaugeRare.Etat) {
        conduit = true
        montee?.cancel()
        etat = e
        niveau = e.rempli.toFloat()
        contentDescription = JaugeRare.texteNu(context, e)
        invalidate()
    }

    /** Au bilan : la goutte est arrivée, elle tombe dans le tube, qui monte jusqu'à [e]. */
    fun verser(e: JaugeRare.Etat, fin: () -> Unit) {
        conduit = true
        if (e.donnees != etat.donnees) niveau = 0f
        etat = e
        contentDescription = JaugeRare.texteNu(context, e)
        tomber(niveau) {
            montee = monter(niveau, e.rempli.toFloat(), fin) { niveau = it }
        }
    }

    private fun monter(de: Float, a: Float, fin: () -> Unit = {}, pas: (Float) -> Unit): ValueAnimator =
        ValueAnimator.ofFloat(de, a).apply {
            duration = 620L
            interpolator = DecelerateInterpolator()
            addUpdateListener { pas(it.animatedValue as Float); invalidate() }
            alaFin(fin)
            start()
        }

    /** La goutte entre par la boule et tombe jusqu'à [surface] ; le tube saute et le liquide remue. */
    private fun tomber(surface: Float, fin: () -> Unit) {
        // Deux gouttes coup sur coup : ce que la première apportait n'est pas perdu.
        chute?.cancel()
        auFond?.also { auFond = null }?.invoke()
        auFond = fin
        pivotX = width / 2f
        pivotY = height.toFloat()
        animate().cancel()
        animate().scaleX(SAUT).scaleY(SAUT).setDuration(110).setInterpolator(null).withEndAction {
            animate().scaleX(1f).scaleY(1f).setDuration(240).setInterpolator(OvershootInterpolator(3f)).start()
        }.start()
        chute = ValueAnimator.ofFloat(38f, hauteur(surface)).apply {
            duration = 170L
            interpolator = AccelerateInterpolator()
            addUpdateListener { goutte = it.animatedValue as Float; invalidate() }
            alaFin {
                goutte = null
                remuer(1f)
                auFond?.also { auFond = null }?.invoke()
            }
            start()
        }
    }

    private fun remuer(elan: Float) {
        remous?.cancel()
        remous = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = REMOUS
            interpolator = LinearInterpolator()
            addUpdateListener {
                instant = it.animatedValue as Float
                force = elan * (1 - instant) * (1 - instant)
                invalidate()
            }
            start()
        }
    }

    /** [fin], quand l'animation va à son terme ; rien si elle est coupée en route. */
    private fun ValueAnimator.alaFin(fin: () -> Unit) = addListener(object : AnimatorListenerAdapter() {
        private var coupee = false
        override fun onAnimationCancel(animation: Animator) { coupee = true }
        override fun onAnimationEnd(animation: Animator) { if (!coupee) fin() }
    })

    private fun hauteur(n: Float) = 90f - 52f * n / JaugeRare.SEUIL

    /** La jauge telle que le tube la montre : retenue, elle reste celle d'avant la carte donnée. */
    private fun etatVu(): JaugeRare.Etat {
        val e = JaugeRare.etat(context)
        return retenue?.takeIf { e.donnees > it }?.let { e.copy(donnees = it) } ?: e
    }

    private fun relire(anime: Boolean) {
        if (conduit || attend) return
        val avant = etat
        etat = etatVu()
        contentDescription = JaugeRare.texteNu(context, etat)
        val cible = etat.rempli.toFloat()
        // Une carte donnée : la jauge repart du fond, elle ne se vide pas sous les yeux.
        if (etat.donnees != avant.donnees) niveau = 0f
        montee?.cancel()
        if (!anime || niveau == cible || Pochette.animationsReduites(context)) {
            niveau = cible
            invalidate()
            return
        }
        montee = ValueAnimator.ofFloat(niveau, cible).apply {
            duration = 900L
            interpolator = DecelerateInterpolator()
            addUpdateListener { niveau = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        // Dessiné dans un cadre de 64 × 100, posé au milieu de la vue.
        val e = minOf(width / 64f, height / 100f)
        canvas.save()
        canvas.translate((width - 64 * e) / 2, (height - 100 * e) / 2)
        canvas.scale(e, e)
        val metal = if (etat.palier == Rarete.TRES_RARE) OR else ARGENT
        val pleine = etat.prete && niveau >= JaugeRare.SEUIL
        if (pleine) {
            val lueur = ColorUtils.blendARGB(couleur, Color.WHITE, .3f)
            p.shader = RadialGradient(32f, 20f, 32f, ColorUtils.setAlphaComponent(lueur, 170), ColorUtils.setAlphaComponent(lueur, 0), Shader.TileMode.CLAMP)
            canvas.drawCircle(32f, 20f, 32f, p)
            p.shader = null
        }
        // Le verre, puis ce qu'il contient.
        forme.set(21f, 36f, 43f, 92f)
        p.color = Color.WHITE
        canvas.drawRoundRect(forme, 9f, 9f, p)
        dedans.rewind()
        dedans.addRoundRect(forme, 9f, 9f, Path.Direction.CW)
        val y = hauteur(niveau)
        val haut = hauteur(maxOf(niveau, promis))
        canvas.save()
        canvas.clipPath(dedans)
        if (promis > niveau) {
            // Promis, pas encore gagné : plus clair, et sous un trait pointillé.
            p.color = ColorUtils.blendARGB(couleur, Color.WHITE, .58f)
            liquide(canvas, haut)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 2f
            p.color = couleur
            p.pathEffect = pointille
            canvas.drawLine(21f, haut + 1, 43f, haut + 1, p)
            p.pathEffect = null
            p.style = Paint.Style.FILL
        }
        if (niveau > 0f) {
            p.color = couleur
            liquide(canvas, y)
            p.color = 0x59FFFFFF
            canvas.drawRect(25f, y + 2 * force, 28.5f, 92f, p)
        }
        if (force > 0f) {
            p.color = 0xD9FFFFFF.toInt()
            for (i in 0 until 3) {
                val yb = 88f + i * 7 - instant * (52f + 9 * i)
                if (yb > haut + 2) canvas.drawCircle(27f + i * 5, yb, 1.5f + .6f * (i % 2), p)
            }
        }
        goutte?.let {
            p.color = couleur
            canvas.drawOval(29f, it - 4.4f, 35f, it + 4.4f, p)
        }
        canvas.restore()
        if (graduation > 0) for (i in graduation until JaugeRare.SEUIL step graduation) {
            val grand = i % 3 == 0
            p.color = if (niveau >= i) 0xE6FFFFFF.toInt() else VERRE
            p.strokeWidth = if (grand) 1.8f else 1f
            canvas.drawLine(if (grand) 35f else 38f, hauteur(i.toFloat()), 42f, hauteur(i.toFloat()), p)
        }
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2.6f
        p.color = VERRE
        canvas.drawRoundRect(forme, 9f, 9f, p)
        // La boule du sommet, celle qui éclatera.
        p.style = Paint.Style.FILL
        p.color = if (pleine) couleur else Color.WHITE
        canvas.drawCircle(32f, 19f, 16f, p)
        p.style = Paint.Style.STROKE
        p.color = VERRE
        canvas.drawCircle(32f, 19f, 16f, p)
        p.style = Paint.Style.FILL
        p.color = if (pleine) Color.WHITE else couleur
        p.typeface = Typeface.DEFAULT_BOLD
        p.textAlign = Paint.Align.CENTER
        p.textSize = 23f
        canvas.drawText(etat.palier.symbole, 32f, 19f - (p.ascent() + p.descent()) / 2, p)
        // Le collier et le socle.
        p.shader = LinearGradient(12f, 0f, 52f, 0f, metal, floatArrayOf(0f, .35f, 1f), Shader.TileMode.CLAMP)
        p.color = Color.WHITE
        canvas.drawRoundRect(18f, 33f, 46f, 39f, 3f, 3f, p)
        canvas.drawRoundRect(12f, 89f, 52f, 98f, 3f, 3f, p)
        p.shader = null
        canvas.restore()
    }

    /** Le liquide jusqu'à [y], sa surface en vague tant qu'il remue. */
    private fun liquide(canvas: Canvas, y: Float) {
        if (force <= 0f) {
            canvas.drawRect(21f, y, 43f, 92f, p)
            return
        }
        onde.rewind()
        onde.moveTo(21f, 92f)
        for (x in 21..43) onde.lineTo(x.toFloat(), y + sin(x * .42f + instant * 20f) * force * 3.2f)
        onde.lineTo(43f, 92f)
        onde.close()
        canvas.drawPath(onde, p)
    }

    companion object {
        /** Assez pour se voir, sans sortir de l'écran au-dessus de l'en-tête. */
        private const val SAUT = 1.12f
        private const val REMOUS = 1_400L

        /** Les métaux des cadres de cartes : argent pour une rare, or pour une très rare. */
        internal val ARGENT = intArrayOf(0xFF6F7780.toInt(), 0xFFF4F7FA.toInt(), 0xFF8A929B.toInt())
        internal val OR = intArrayOf(0xFF8A5A12.toInt(), 0xFFFFE9A0.toInt(), 0xFFB07A1E.toInt())
        private const val VERRE = 0xFF78848E.toInt()
    }
}
