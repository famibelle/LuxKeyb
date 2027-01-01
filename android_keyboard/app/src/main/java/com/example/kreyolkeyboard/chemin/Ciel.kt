package com.example.kreyolkeyboard.chemin

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import com.example.kreyolkeyboard.carnet.Pochette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Le jour ou la nuit sur la carte du voyage : l'heure, ou le choix de qui
 * regarde.
 *
 * Toucher la lune fait le jour, toucher le soleil fait la nuit (demande du
 * propriétaire, 2027-01-01). **Le choix tient jusqu'à la prochaine bascule**
 * du vrai ciel, lever ou tombée, puis l'heure reprend la main : sans cela,
 * une lune touchée un soir laisserait la carte faire jour toutes les nuits
 * suivantes. Comme il n'y a que deux états, la carte ne change pas quand le
 * choix s'éteint : à cet instant, le vrai ciel vient de le rejoindre.
 */
internal object Ciel {

    private const val PREFS = "ciel_du_chemin"
    private const val NUIT = "nuit"
    private const val JUSQU_A = "jusqu_a"
    private const val UN_JOUR = 24 * 3_600_000L

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun ilFaitNuit(ctx: Context): Boolean {
        val p = prefs(ctx)
        val reste = p.getLong(JUSQU_A, 0L) - Nuit.maintenant().timeInMillis
        // Plus d'un jour d'avance : c'est l'horloge du téléphone qu'on a
        // reculée, pas un choix qui dure.
        return if (reste in 1..UN_JOUR) p.getBoolean(NUIT, false) else Nuit.ilFaitNuit()
    }

    /** Bascule, et rend l'heure où le choix s'éteindra, ou `null` s'il rejoint l'heure réelle. */
    fun basculer(ctx: Context): Long? {
        val voulue = !ilFaitNuit(ctx)
        if (voulue == Nuit.ilFaitNuit()) {
            prefs(ctx).edit().clear().apply()
            return null
        }
        val fin = Nuit.maintenant().timeInMillis + Nuit.avantLaBascule()
        prefs(ctx).edit().putBoolean(NUIT, voulue).putLong(JUSQU_A, fin).apply()
        return fin
    }

    /**
     * L'âge de la lune, de 0 (nouvelle) à 1 en passant par 0,5 (pleine).
     *
     * L'écart entre la lune et le soleil dans le ciel, avec ses quatre
     * premières inégalités (Meeus) : sans elles, l'icône se tromperait
     * jusqu'à une demi-journée. Ni réseau, ni table.
     */
    fun lune(instant: Long): Float {
        val t = (instant / 86_400_000.0 + 2440587.5 - 2451545.0) / 36525.0
        fun s(degres: Double) = sin(Math.toRadians(degres))
        val ecart = 297.8502 + 445267.1114 * t
        val soleil = 357.5291 + 35999.0503 * t
        val lune = 134.9634 + 477198.8676 * t
        val e = ecart + 6.289 * s(lune) - 2.1 * s(soleil) + 1.274 * s(2 * ecart - lune) + .658 * s(2 * ecart)
        return (((e / 360.0) % 1.0 + 1.0) % 1.0).toFloat()
    }
}

/**
 * La pastille du ciel : la lune du soir la nuit, le soleil le jour, au même
 * endroit. On comprend en la voyant pourquoi la carte est sombre, et un
 * appui la remplace par l'autre.
 */
internal class PastilleDuCiel(context: Context) : View(context) {

    private val d = resources.displayMetrics.density
    private val fond = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val rond = Path()
    private val eclairee = Path()
    private var mouvement: ValueAnimator? = null

    /** 1 : la lune tient la pastille ; 0 : le soleil. */
    private var part = 0f
    private var posee = false

    var nuit = false
        private set

    fun poser(nuit: Boolean, anime: Boolean) {
        val change = posee && nuit != this.nuit
        this.nuit = nuit
        posee = true
        val but = if (nuit) 1f else 0f
        mouvement?.cancel()
        if (!change || !anime || Pochette.animationsReduites(context)) {
            part = but
            invalidate()
            return
        }
        mouvement = ValueAnimator.ofFloat(part, but).apply {
            duration = 650L
            addUpdateListener { part = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        mouvement?.end()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = height / 2f
        rond.rewind()
        rond.addCircle(cx, cy, minOf(cx, cy), Path.Direction.CW)
        canvas.save()
        canvas.clipPath(rond)
        // L'un se couche par le haut pendant que l'autre se lève du bas.
        if (part > 0f) {
            canvas.save()
            canvas.translate(cx, cy - (1f - part) * height)
            lune(canvas, 15f * d)
            canvas.restore()
        }
        if (part < 1f) {
            canvas.save()
            canvas.translate(cx, cy + part * height)
            canvas.rotate(-120f * part)
            soleil(canvas)
            canvas.restore()
        }
        canvas.restore()
    }

    private fun lune(canvas: Canvas, r: Float) {
        fond.color = Color.parseColor("#3B4F63")
        canvas.drawCircle(0f, 0f, r, fond)
        // La part au soleil : un demi-disque, et le terminateur, une demi-ellipse
        // qui s'y ajoute ou s'en retranche. À droite quand la lune croît.
        val age = Ciel.lune(Nuit.maintenant().timeInMillis)
        val cosinus = cos(age * 2f * PI.toFloat())
        val cote = if (age < .5f) 1f else -1f
        eclairee.rewind()
        for (k in 0..24) {
            val a = -PI.toFloat() / 2f + PI.toFloat() * k / 24f
            val x = cote * cos(a) * r
            if (k == 0) eclairee.moveTo(x, sin(a) * r) else eclairee.lineTo(x, sin(a) * r)
        }
        for (k in 24 downTo 0) {
            val a = -PI.toFloat() / 2f + PI.toFloat() * k / 24f
            eclairee.lineTo(cote * cos(a) * r * cosinus, sin(a) * r)
        }
        eclairee.close()
        fond.color = Color.parseColor("#F4ECD2")
        canvas.drawPath(eclairee, fond)
        // Les mers, à peine.
        fond.color = Color.parseColor("#61B9AD8C")
        canvas.drawCircle(-5f * d, -5f * d, 2.6f * d, fond)
        canvas.drawCircle(4f * d, 3f * d, 3.2f * d, fond)
        canvas.drawCircle(-3f * d, 7f * d, 1.8f * d, fond)
        canvas.drawCircle(5f * d, -7f * d, 1.6f * d, fond)
        trait.color = Color.parseColor("#8DA0B2")
        trait.strokeWidth = 1f * d
        canvas.drawCircle(0f, 0f, r, trait)
    }

    private fun soleil(canvas: Canvas) {
        trait.color = Color.parseColor("#C77700")
        trait.strokeWidth = 2.8f * d
        for (k in 0 until 8) {
            canvas.drawLine(0f, -16.5f * d, 0f, -12.5f * d, trait)
            canvas.rotate(45f)
        }
        fond.color = Color.parseColor("#FFB81C")
        canvas.drawCircle(0f, 0f, 9f * d, fond)
        trait.strokeWidth = 1.6f * d
        canvas.drawCircle(0f, 0f, 9f * d, trait)
    }
}
