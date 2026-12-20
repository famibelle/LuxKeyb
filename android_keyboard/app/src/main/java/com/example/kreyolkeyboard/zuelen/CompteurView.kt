package com.example.kreyolkeyboard.zuelen

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.TypedValue
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.floor

/**
 * Le compteur mécanique de Zuelwuert (voir [Compteur]) : une roue sombre par
 * chiffre, aux chiffres blancs, ombrée en haut et en bas comme un cylindre.
 *
 * Trois états : le nombre immobile ([montrer]), le nombre qui roule depuis 0
 * ([rouler], l'unité s'arrêtant la première), et le point d'interrogation du niveau difficile ([cacher]),
 * qui tient sur une seule roue.
 */
class CompteurView(context: Context) : View(context) {

    private val d = context.resources.displayMetrics.density

    private val chiffres = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
        color = Color.WHITE
        textSize = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP, 34f, context.resources.displayMetrics
        )
    }
    private val roue = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COULEUR_ROUE }
    private val ombre = Paint(Paint.ANTI_ALIAS_FLAG)

    private val largeurRoue = chiffres.measureText("0") + 12 * d
    private val hauteurRoue = (chiffres.descent() - chiffres.ascent()) + 8 * d
    private val ecart = 4 * d

    private var nombre = 0
    /** Le temps écoulé depuis le départ du compteur, en ms. */
    private var temps = 0f
    private var inconnu = false
    private var animateur: ValueAnimator? = null

    /** Le nombre, immobile. */
    fun montrer(n: Int) {
        arreter()
        inconnu = false
        nombre = n
        temps = Compteur.duree(n).toFloat()
        contentDescription = n.toString()
        requestLayout()
        invalidate()
    }

    /** Le point d'interrogation : le résultat du calcul reste à trouver. */
    fun cacher() {
        arreter()
        inconnu = true
        contentDescription = "?"
        requestLayout()
        invalidate()
    }

    /**
     * Roule de 0 jusqu'à [n] : la roue des unités s'arrête la première, à
     * [Compteur.DUREE_ROUE], puis chaque roue vers la gauche, comme le
     * nombre se dit en luxembourgeois. Le ralenti de chaque roue est dans
     * [Compteur.position].
     */
    fun rouler(n: Int) {
        montrer(n)
        val duree = Compteur.duree(n)
        temps = 0f
        animateur = ValueAnimator.ofFloat(0f, duree.toFloat()).apply {
            duration = duree
            interpolator = LinearInterpolator()
            addUpdateListener {
                temps = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun arreter() {
        animateur?.cancel()
        animateur = null
    }

    override fun onDetachedFromWindow() {
        arreter()
        super.onDetachedFromWindow()
    }

    private fun nombreDeRoues() = if (inconnu) 1 else Compteur.roues(nombre)

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val n = nombreDeRoues()
        setMeasuredDimension(
            (n * largeurRoue + (n - 1) * ecart).toInt() + 1,
            hauteurRoue.toInt() + 1
        )
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // L'ombre du cylindre : sombre en haut et en bas, claire au milieu.
        ombre.shader = LinearGradient(
            0f, 0f, 0f, hauteurRoue,
            intArrayOf(OMBRE, Color.TRANSPARENT, Color.TRANSPARENT, OMBRE),
            floatArrayOf(0f, 0.28f, 0.72f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val n = nombreDeRoues()
        val milieu = hauteurRoue / 2f - (chiffres.descent() + chiffres.ascent()) / 2f
        for (i in 0 until n) {
            val gauche = i * (largeurRoue + ecart)
            val cadre = RectF(gauche, 0f, gauche + largeurRoue, hauteurRoue)
            canvas.drawRoundRect(cadre, 6 * d, 6 * d, roue)
            canvas.save()
            canvas.clipRect(cadre)
            val x = cadre.centerX()
            if (inconnu) {
                canvas.drawText("?", x, milieu, chiffres)
            } else {
                // La roue de gauche porte le chiffre le plus fort.
                val position = Compteur.position(nombre, n - 1 - i, temps)
                val fraction = position - floor(position)
                val actuel = Compteur.chiffre(position)
                // Le chiffre courant monte et sort par le haut, le suivant
                // entre par le bas.
                canvas.drawText(actuel.toString(), x, milieu - fraction * hauteurRoue, chiffres)
                if (fraction > 0f) {
                    canvas.drawText(
                        ((actuel + 1) % 10).toString(), x, milieu + (1f - fraction) * hauteurRoue, chiffres
                    )
                }
            }
            canvas.drawRect(cadre, ombre)
            canvas.restore()
        }
    }

    private companion object {
        val COULEUR_ROUE = Color.parseColor("#37474F")
        val OMBRE = Color.parseColor("#73000000")
    }
}
