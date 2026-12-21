package com.example.kreyolkeyboard.wuertriet

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.util.TypedValue
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import kotlin.math.floor

/**
 * Une case de Wuertriet qui tourne comme un rouleau de foire (voir
 * [Rouleaux]) : la [bande] défile vers le haut, ralentit, s'arrête sur sa
 * dernière lettre, puis la case prend sa [couleur] avec un petit rebond.
 *
 * Pendant qu'elle tourne, la case est une tuile blanche aux lettres
 * foncées : c'est la couleur qui donne la réponse, elle ne vient qu'à
 * l'arrêt, avec l'[encre] de la lettre et sa [marque] dans le coin.
 */
class RouleauView(
    context: Context,
    private val bande: List<Char>,
    private val couleur: Int,
    private val encre: Int,
    private val marque: String? = null
) : View(context) {

    private val densite = context.resources.displayMetrics.density

    /** La tuile : un bord inférieur plus foncé sous le dessus, coins arrondis (68.0.0). */
    private val fond = Paint(Paint.ANTI_ALIAS_FLAG)
    private val coin = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 10f, context.resources.displayMetrics)
    }
    private val cadre = android.graphics.RectF()

    private val pinceau = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
        textSize = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP, 24f, context.resources.displayMetrics
        )
    }

    /** La position dans la bande, en lettres : 0 au départ, la dernière à l'arrêt. */
    private var position = 0f
    private var arrete = false
    private var animateur: ValueAnimator? = null

    init {
        contentDescription = bande.lastOrNull()?.uppercaseChar()?.toString()
    }

    /**
     * Fait tourner le rouleau pendant [duree] ms, puis appelle [surArret].
     * [surArret] est appelé une seule fois, aussi quand [finir] coupe court.
     */
    fun lancer(duree: Long, surArret: () -> Unit) {
        animateur?.cancel()
        arrete = false
        position = 0f
        animateur = ValueAnimator.ofFloat(0f, (bande.size - 1).toFloat()).apply {
            this.duration = duree
            interpolator = DecelerateInterpolator(1.6f)
            addUpdateListener {
                position = it.animatedValue as Float
                invalidate()
            }
            addListener(object : AnimatorListenerAdapter() {
                // Un rouleau annulé (la vue quitte l'écran, une nouvelle partie
                // commence) passe aussi par onAnimationEnd : il ne doit pas
                // annoncer d'arrêt, sinon la fin d'une partie abandonnée
                // tomberait sur la suivante.
                private var annule = false

                override fun onAnimationCancel(animation: Animator) {
                    annule = true
                }

                override fun onAnimationEnd(animation: Animator) {
                    if (annule) return
                    animateur = null
                    arreter(rebond = true)
                    surArret()
                }
            })
            start()
        }
    }

    /** Arrête le rouleau tout de suite sur sa dernière lettre (toucher la rangée). */
    fun finir() {
        animateur?.end()
    }

    private fun arreter(rebond: Boolean) {
        arrete = true
        position = (bande.size - 1).toFloat()
        invalidate()
        if (rebond) {
            scaleX = 1.12f
            scaleY = 1.12f
            animate().scaleX(1f).scaleY(1f).setDuration(220)
                .setInterpolator(OvershootInterpolator(3f))
        }
    }

    override fun onDetachedFromWindow() {
        animateur?.cancel()
        animateur = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val l = width.toFloat()
        val h = height.toFloat()
        val r = 8f * densite
        val dessus = if (arrete) couleur else COULEUR_TOURNE
        fond.color = com.example.kreyolkeyboard.table.TableDeJeu.ombre(dessus)
        cadre.set(0f, 0f, l, h)
        canvas.drawRoundRect(cadre, r, r, fond)
        fond.color = dessus
        cadre.set(0f, 0f, l, h - 3f * densite)
        canvas.drawRoundRect(cadre, r, r, fond)
        if (bande.isEmpty()) return

        pinceau.color = if (arrete) encre else COULEUR_LETTRE
        if (arrete && marque != null) {
            coin.color = encre
            canvas.drawText(marque, l - 9f * densite, 13f * densite, coin)
        }
        val milieu = (h - 3f * densite) / 2f - (pinceau.descent() + pinceau.ascent()) / 2f
        // Arrêté, le rouleau montre sa dernière lettre, bien droite, quoi que
        // dise la position.
        val p = if (arrete) (bande.size - 1).toFloat() else position
        val rang = floor(p).toInt().coerceIn(0, bande.size - 1)
        val fraction = (p - rang).coerceIn(0f, 1f)

        canvas.save()
        canvas.clipRect(0f, 0f, l, h - 3f * densite)
        // La lettre courante monte et sort par le haut, la suivante entre par
        // le bas : le défilement d'un rouleau vu de face.
        canvas.drawText(bande[rang].uppercaseChar().toString(), l / 2f, milieu - fraction * h, pinceau)
        if (fraction > 0f && rang + 1 < bande.size) {
            canvas.drawText(
                bande[rang + 1].uppercaseChar().toString(), l / 2f, milieu + (1f - fraction) * h, pinceau
            )
        }
        canvas.restore()
    }

    private companion object {
        val COULEUR_TOURNE = Color.WHITE
        val COULEUR_LETTRE = Color.parseColor("#1C1C1C")
    }
}
