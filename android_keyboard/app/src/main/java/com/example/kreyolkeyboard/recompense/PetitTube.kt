package com.example.kreyolkeyboard.recompense

import android.animation.ValueAnimator
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.graphics.ColorUtils
import com.example.kreyolkeyboard.carnet.Pochette
import com.example.kreyolkeyboard.carnet.Rarete

/**
 * La jauge des cartes rares en petit : un tube de verre debout, coiffé d'une
 * boule au signe de la carte à venir (★ ou ✦).
 *
 * Dans l'en-tête de chaque jeu, pour que le joueur sache où il en est pendant
 * sa partie, et au bilan. Elle se tient à jour toute seule tant qu'elle est à
 * l'écran, et la toucher explique comment elle se remplit. La grande, celle
 * qui éclate, est [com.example.kreyolkeyboard.carnet.SceneJauge].
 */
class PetitTube(context: Context) : View(context) {

    private var etat = JaugeRare.etat(context)
    /** Le niveau dessiné, de 0 à [JaugeRare.SEUIL] ; il rejoint celui de la jauge en montant. */
    private var niveau = etat.rempli.toFloat()
    private var montee: ValueAnimator? = null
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
        super.onDetachedFromWindow()
    }

    private fun relire(anime: Boolean) {
        val avant = etat
        etat = JaugeRare.etat(context)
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
        val couleur = etat.palier.couleur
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
        val y = 90f - 52f * niveau / JaugeRare.SEUIL
        if (niveau > 0f) {
            canvas.save()
            canvas.clipPath(dedans)
            p.color = couleur
            canvas.drawRect(21f, y, 43f, 92f, p)
            p.color = 0x59FFFFFF
            canvas.drawRect(25f, y, 28.5f, 92f, p)
            canvas.restore()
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

    companion object {
        /** Les métaux des cadres de cartes : argent pour une rare, or pour une très rare. */
        internal val ARGENT = intArrayOf(0xFF6F7780.toInt(), 0xFFF4F7FA.toInt(), 0xFF8A929B.toInt())
        internal val OR = intArrayOf(0xFF8A5A12.toInt(), 0xFFFFE9A0.toInt(), 0xFFB07A1E.toInt())
        private const val VERRE = 0xFF78848E.toInt()
    }
}
