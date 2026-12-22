package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import com.example.kreyolkeyboard.carnet.Carnet

/**
 * Trois cartes en éventail, au trait : le picto du carnet.
 *
 * La bannière du carnet portait l'emoji 📔, un carnet à spirale dessiné par
 * la police du téléphone, qui ne ressemble pas à ce que l'on gagne. Ici, ce
 * sont trois cartes, dans le violet du carnet, dessinées comme les cartes
 * elles-mêmes : un cadre, un trait pour le mot.
 */
class PictoCartes(context: Context) : View(context) {

    private val d = context.resources.displayMetrics.density
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f * d
        color = Carnet.COULEUR
    }
    private val fond = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EDE6F8")
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension((44 * d).toInt(), (44 * d).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        val l = 20f * d
        val h = 28f * d
        // De la dernière à la première, pour que celle de devant recouvre.
        for ((i, decalage) in listOf(2, 1, 0).withIndex()) {
            val x = 4f * d + decalage * 5f * d
            val y = (height - h) / 2f - decalage * 1.5f * d
            canvas.save()
            canvas.rotate(-6f + decalage * 6f, x + l / 2, y + h / 2)
            canvas.drawRoundRect(x, y, x + l, y + h, 3f * d, 3f * d, fond)
            canvas.drawRoundRect(x, y, x + l, y + h, 3f * d, 3f * d, trait)
            if (i == 2) canvas.drawLine(x + 4f * d, y + h / 2, x + l - 4f * d, y + h / 2, trait)
            canvas.restore()
        }
    }
}
