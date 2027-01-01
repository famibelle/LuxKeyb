package com.example.kreyolkeyboard.table

import android.content.Context
import android.view.View
import android.view.ViewGroup

/**
 * Des tuiles de largeurs différentes posées à la suite, centrées, et qui
 * passent à la ligne quand la place manque (Ouerwuert).
 */
class Flux(context: Context, private val ecart: Int) : ViewGroup(context) {

    init { clipChildren = false; clipToPadding = false }

    private val visibles get() = (0 until childCount).map { getChildAt(it) }.filter { it.visibility != View.GONE }

    /** Les enfants par rangée, pour une place de [place] pixels. */
    private fun rangees(place: Int): List<List<View>> {
        val rangees = ArrayList<MutableList<View>>()
        var reste = 0
        visibles.forEach { v ->
            val l = v.measuredWidth
            if (rangees.isEmpty() || reste < l + ecart) {
                rangees.add(mutableListOf(v)); reste = place - l
            } else {
                rangees.last().add(v); reste -= l + ecart
            }
        }
        return rangees
    }

    override fun onMeasure(largeurVoulue: Int, hauteurVoulue: Int) {
        val largeur = MeasureSpec.getSize(largeurVoulue)
        val place = (largeur - paddingLeft - paddingRight).coerceAtLeast(0)
        visibles.forEach {
            val h = it.layoutParams.height
            it.measure(
                if (it.layoutParams.width > 0) MeasureSpec.makeMeasureSpec(it.layoutParams.width, MeasureSpec.EXACTLY)
                else MeasureSpec.makeMeasureSpec(place, MeasureSpec.AT_MOST),
                if (h > 0) MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY)
                else MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
            )
        }
        val r = rangees(place)
        val haut = r.sumOf { rang -> rang.maxOf { it.measuredHeight } } + ecart * (r.size - 1).coerceAtLeast(0)
        setMeasuredDimension(largeur, (haut + paddingTop + paddingBottom).coerceAtLeast(suggestedMinimumHeight))
    }

    override fun onLayout(change: Boolean, g: Int, t: Int, d: Int, b: Int) {
        val place = d - g - paddingLeft - paddingRight
        val r = rangees(place)
        val haut = r.sumOf { rang -> rang.maxOf { it.measuredHeight } } + ecart * (r.size - 1).coerceAtLeast(0)
        var y = paddingTop + ((b - t - paddingTop - paddingBottom - haut) / 2).coerceAtLeast(0)
        r.forEach { rang ->
            val h = rang.maxOf { it.measuredHeight }
            var x = paddingLeft + (place - rang.sumOf { it.measuredWidth } - ecart * (rang.size - 1)) / 2
            rang.forEach { v ->
                v.layout(x, y, x + v.measuredWidth, y + v.measuredHeight)
                x += v.measuredWidth + ecart
            }
            y += h + ecart
        }
    }
}
