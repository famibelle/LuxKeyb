package com.example.kreyolkeyboard.table

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View

/**
 * La pile des phrases lues pendant la manche de Wuertlück (77.1.0) : des
 * cartes blanches qui s'empilent, une de plus par phrase, quatre dessinées au
 * plus. Le nombre s'écrit à côté ; la pile ne fait que le montrer.
 */
class PileDePhrases(ctx: Context) : View(ctx) {

    private val dp = resources.displayMetrics.density
    private val pinceau = Paint(Paint.ANTI_ALIAS_FLAG)
    private val boite = RectF()

    var phrases = 0
        set(valeur) { field = valeur; invalidate() }

    init { importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO }

    override fun onDraw(canvas: Canvas) {
        val n = phrases.coerceIn(0, CARTES_MAX)
        val l = 28 * dp
        val h = 32 * dp
        for (i in n - 1 downTo 0) {
            val x = dp + i * 4 * dp
            val y = height - h - dp - i * 3 * dp
            boite.set(x, y, x + l, y + h)
            pinceau.style = Paint.Style.FILL
            pinceau.color = if (i == 0) Color.WHITE else Color.parseColor(TableDeJeu.CREUX)
            canvas.drawRoundRect(boite, 4 * dp, 4 * dp, pinceau)
            pinceau.style = Paint.Style.STROKE
            pinceau.strokeWidth = 1.5f * dp
            pinceau.color = Color.parseColor(TableDeJeu.BOIS_BORD)
            canvas.drawRoundRect(boite, 4 * dp, 4 * dp, pinceau)
            if (i == 0) for (ligne in 0..2) {
                val yl = y + (9 + ligne * 7) * dp
                canvas.drawLine(x + 6 * dp, yl, x + l - (if (ligne == 2) 12 else 6) * dp, yl, pinceau)
            }
        }
    }

    companion object { const val CARTES_MAX = 4 }
}
