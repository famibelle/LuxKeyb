package com.example.kreyolkeyboard.chemin

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/**
 * La trousse à dessin des [Apparitions] : deux pinceaux, un tracé, et de quoi
 * poser un ovale ou une ligne en un mot. Tout est réutilisé d'une image à
 * l'autre ; les dessins eux-mêmes sont rangés par milieu, dans
 * `ApparitionsDeLEau.kt`, `ApparitionsDeLaMaison.kt` et `ApparitionsDuCiel.kt`.
 */
internal open class Croquis {

    val plein = Paint(Paint.ANTI_ALIAS_FLAG)
    val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    val forme = Path()
    val boite = RectF()
    lateinit var c: Canvas

    private val teintes = HashMap<String, Int>()

    fun hex(h: String): Int = teintes.getOrPut(h) { Color.parseColor(h) }
    fun fond(couleur: Int, alpha: Float = 1f) { plein.color = couleur; plein.alpha = (alpha.coerceIn(0f, 1f) * 255).toInt() }
    fun plume(couleur: Int, large: Float, alpha: Float = 1f) {
        trait.color = couleur; trait.strokeWidth = large; trait.alpha = (alpha.coerceIn(0f, 1f) * 255).toInt()
    }
    fun ovale(x: Float, y: Float, rx: Float, ry: Float) { boite.set(x - rx, y - ry, x + rx, y + ry); c.drawOval(boite, plein) }
    fun rect(x: Float, y: Float, l: Float, h: Float) = c.drawRect(x, y, x + l, y + h, plein)
    fun rond(x: Float, y: Float, l: Float, h: Float, r: Float) { boite.set(x, y, x + l, y + h); c.drawRoundRect(boite, r, r, plein) }
    fun ligne(ax: Float, ay: Float, bx: Float, by: Float) = c.drawLine(ax, ay, bx, by, trait)
    fun courbe(ax: Float, ay: Float, mx: Float, my: Float, bx: Float, by: Float) {
        forme.rewind(); forme.moveTo(ax, ay); forme.quadTo(mx, my, bx, by); c.drawPath(forme, trait)
    }
    fun poly(vararg q: Float) {
        forme.rewind(); forme.moveTo(q[0], q[1])
        for (i in 2 until q.size step 2) forme.lineTo(q[i], q[i + 1])
        forme.close(); c.drawPath(forme, plein)
    }
    /** Dessine ailleurs : ce qui suit se pose en ([x], [y]), tourné de [angle], à l'échelle [e]. */
    inline fun en(x: Float, y: Float, angle: Float = 0f, e: Float = 1f, miroir: Boolean = false, dessin: () -> Unit) {
        c.save(); c.translate(x, y); c.rotate(angle); c.scale(if (miroir) -e else e, e); dessin(); c.restore()
    }
    fun rampe(t: Float, de: Float, a: Float) = ((t - de) / (a - de)).coerceIn(0f, 1f)
    fun tirer(i: Int, j: Int): Float {
        var h = (i * 73856093) xor (j * 19349663)
        h = h xor (h ushr 13); h *= 1274126177; h = h xor (h ushr 16)
        return (h and 0xFFFF) / 65535f
    }

    /** Un oiseau de loin : deux ailes qui battent. */
    fun oiseau(px: Float, py: Float, e: Float, bat: Float, couleur: Int, alpha: Float) {
        plume(couleur, 1.5f, alpha)
        forme.rewind()
        forme.moveTo(px - 4.4f * e, py - 2.6f * bat * e); forme.quadTo(px - 2f * e, py - 1.8f * e, px, py)
        forme.quadTo(px + 2f * e, py - 1.8f * e, px + 4.4f * e, py - 2.6f * bat * e)
        c.drawPath(forme, trait)
    }

    /** Une gerbe d'eau partie de (x, y) il y a [age] secondes. */
    fun gerbe(x: Float, y: Float, age: Float, force: Float) {
        if (age <= 0f || age > 1.1f) return
        for (k in 0 until 14) {
            val a = (k / 13f - .5f) * 2.4f
            val v = force * (.7f + .5f * tirer(k, 31))
            fond(hex("#7FB6D6"), (1f - age) * 1.3f)
            ovale(x + kotlin.math.sin(a) * v * age, y - kotlin.math.cos(a) * v * age + 42f * age * age, 1.3f, 1.6f)
            fond(Color.WHITE, (1f - age) * 1.2f)
            ovale(x + kotlin.math.sin(a) * v * age - .3f, y - kotlin.math.cos(a) * v * age + 42f * age * age - .4f, .7f, .8f)
        }
        plume(Color.WHITE, 1f, 1f - age)
        boite.set(x - 4f - 14f * age, y - 1.6f - 5f * age, x + 4f + 14f * age, y + 1.6f + 5f * age); c.drawOval(boite, trait)
    }
}
