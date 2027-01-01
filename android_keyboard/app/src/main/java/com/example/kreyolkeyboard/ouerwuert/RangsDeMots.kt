package com.example.kreyolkeyboard.ouerwuert

import android.content.Context
import android.view.View
import android.view.ViewGroup

/** Des mots à la suite, qui passent à la ligne comme dans un texte. */
class RangsDeMots(context: Context, private val ecart: Int, private val centre: Boolean) : ViewGroup(context) {

    init {
        // Un mot qu'on glisse sort de sa rangée.
        clipChildren = false
    }

    private fun rangs(largeur: Int): List<List<View>> {
        val rangs = mutableListOf<MutableList<View>>()
        var x = 0
        for (i in 0 until childCount) {
            val v = getChildAt(i)
            if (rangs.isEmpty() || x + ecart + v.measuredWidth > largeur) {
                rangs += mutableListOf(v)
                x = v.measuredWidth
            } else {
                rangs.last() += v
                x += ecart + v.measuredWidth
            }
        }
        return rangs
    }

    override fun onMeasure(largeurSpec: Int, hauteurSpec: Int) {
        val largeur = MeasureSpec.getSize(largeurSpec)
        for (i in 0 until childCount) measureChild(
            getChildAt(i),
            MeasureSpec.makeMeasureSpec(largeur, MeasureSpec.AT_MOST),
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        )
        val r = rangs(largeur)
        val hauteur = r.sumOf { rang -> rang.maxOf { it.measuredHeight } } + ecart * (r.size - 1).coerceAtLeast(0)
        setMeasuredDimension(largeur, maxOf(hauteur, suggestedMinimumHeight))
    }

    override fun onLayout(change: Boolean, g: Int, h: Int, d: Int, b: Int) {
        var y = 0
        for (rang in rangs(d - g)) {
            val haut = rang.maxOf { it.measuredHeight }
            val large = rang.sumOf { it.measuredWidth } + ecart * (rang.size - 1)
            var x = if (centre) (d - g - large) / 2 else 0
            for (v in rang) {
                val vy = y + (haut - v.measuredHeight) / 2
                // `left` vaut aussi en droite à gauche : le luxembourgeois se lit de gauche à droite.
                v.layout(x, vy, x + v.measuredWidth, vy + v.measuredHeight)
                x += v.measuredWidth + ecart
            }
            y += haut + ecart
        }
    }
}
