package com.example.kreyolkeyboard.table

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.widget.Button

/**
 * Le fond d'un bouton plein qui se remplit de gauche à droite, avec les
 * secondes qui restent : quand il est plein, l'écran avance seul. Le blanc y
 * fait 5,66:1 sur la couleur du jeu, et davantage sur la part foncée.
 */
class BoutonQuiSeRemplit(private val bouton: Button, private val couleur: Int) : Drawable() {

    private val densite = bouton.resources.displayMetrics.density
    private val peinture = Paint(Paint.ANTI_ALIAS_FLAG)
    private val chiffres = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.RIGHT
        textSize = bouton.textSize * 14f / 16f
    }
    private val forme = Path()

    private var ecoulees = 0
    private var total = 0

    /** [total] à zéro : un bouton plein ordinaire. */
    fun montrer(ecoulees: Int, total: Int) {
        if (this.ecoulees == ecoulees && this.total == total) return
        this.ecoulees = ecoulees
        this.total = total
        invalidateSelf()
    }

    /** La part remplie, de 0 à 1. */
    val part: Float get() = if (total == 0) 0f else (ecoulees.toFloat() / total).coerceIn(0f, 1f)

    override fun draw(canvas: Canvas) {
        val b = bounds
        val rayon = b.height() / 2f
        forme.rewind()
        forme.addRoundRect(
            b.left.toFloat(), b.top.toFloat(), b.right.toFloat(), b.bottom.toFloat(), rayon, rayon, Path.Direction.CW
        )
        peinture.color = couleur
        canvas.drawPath(forme, peinture)
        if (total == 0) return
        if (ecoulees > 0) {
            val x = b.left + b.width() * part
            canvas.save()
            canvas.clipPath(forme)
            peinture.color = TableDeJeu.ombre(couleur, 0.47f)
            canvas.drawRect(b.left.toFloat(), b.top.toFloat(), x, b.bottom.toFloat(), peinture)
            peinture.color = Color.parseColor(TableDeJeu.BOIS)
            canvas.drawRect(x - 3 * densite, b.top.toFloat(), x, b.bottom.toFloat(), peinture)
            canvas.restore()
        }
        // Avec une très grande police, le libellé garde toute la place.
        val texte = "${total - ecoulees} s"
        val marge = 20 * densite
        val libre = (b.width() - bouton.paint.measureText(bouton.text.toString())) / 2f
        if (chiffres.measureText(texte) + marge + 8 * densite <= libre) {
            canvas.drawText(texte, b.right - marge, b.exactCenterY() - (chiffres.ascent() + chiffres.descent()) / 2f, chiffres)
        }
    }

    override fun setAlpha(alpha: Int) { peinture.alpha = alpha }
    override fun setColorFilter(filtre: ColorFilter?) { peinture.colorFilter = filtre }
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
