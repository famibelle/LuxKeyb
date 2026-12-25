package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.View

/**
 * Le sachet scellé, en petit, posé dans une carte d'écran (75.11.0).
 *
 * La carte du mot du jour annonçait sa pochette en mots : « Un mot vous
 * attend », sur un aplat brun. Or le sachet est déjà dessiné dans
 * l'application, c'est lui qu'on déchire après une partie comme pour le mot
 * du jour, et le montrer dit en une image ce qu'une ligne disait mal. Idée
 * reprise de l'accueil de KreyolKeyb (sa 27.20.0), réécrite ici : là-bas le
 * sachet est en madras, ici c'est un film plastique rouge.
 *
 * **C'est une vignette, pas une miniature de [Dechirure]** : le vrai sachet
 * rend huit images, un éventail de dos de cartes gravés et une lumière qui
 * suit le téléphone, soit plus de cent millisecondes par passage (voir
 * `carnet/CLAUDE.md`, « Never draw `CadreOrne.dosOrne` inside an animation »).
 * Une carte d'accueil se redessine à chaque défilement de la colonne : on
 * garde donc les seuls signes qui se lisent à 96 dp, et rien qui s'anime.
 *
 * Ce qu'on garde, dans l'ordre de lecture : le film rouge du drapeau
 * ([Dechirure.SACHET], jamais une autre teinte), la soudure du haut avec ses
 * stries et sa fente de suspension, la ligne de déchirure en pointillés, le
 * titre, et la soudure du bas. Les proportions sont celles de la maquette
 * (un sachet de 280 × 420, la déchirure à 10 % du haut, la soudure du bas à
 * 24/420 du bas), si bien que la vignette et la pochette qui s'ouvre
 * au-dessus d'elle ont le même visage.
 */
class VignetteSachet(
    context: Context,
    /** Le nom du jeu, en haut, comme sur le sachet : « Dageswuert ». */
    private val titre: String
) : View(context) {

    private val d = resources.displayMetrics.density
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val t = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val police: Typeface by lazy {
        runCatching { Typeface.createFromAsset(context.assets, "fonts/sachet_titre.ttf") }
            .getOrDefault(Typeface.DEFAULT_BOLD)
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        /** L'unité de la maquette : un point d'un sachet de 280 de large. */
        val k = w / 280f
        fun x(u: Float) = u * k
        fun y(v: Float) = v / 420f * h
        val ligne = h * 0.10f
        val basSoudure = h - y(24f)
        val rond = x(10f)
        val contour = Path().apply { addRoundRect(RectF(0f, 0f, w, h), rond, rond, Path.Direction.CW) }

        c.save()
        c.clipPath(contour)

        // 1. Le film : le même dégradé en biais que la face du vrai sachet.
        p.shader = LinearGradient(
            0f, 0f, w * 0.35f, h,
            intArrayOf(eclaircir(Dechirure.SACHET, 0.14f), Dechirure.SACHET, assombrir(Dechirure.SACHET, 0.22f)),
            floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP
        )
        c.drawRect(0f, 0f, w, h, p)
        p.shader = null

        // 2. Les deux soudures : métal en haut, voile sombre en bas.
        p.shader = LinearGradient(
            0f, 0f, 0f, ligne,
            intArrayOf(0xFFC9CFD3.toInt(), 0xFF7E878C.toInt(), 0xFF9AA3A9.toInt(), 0xFF5D666B.toInt()),
            floatArrayOf(0f, 0.45f, 0.7f, 1f), Shader.TileMode.CLAMP
        )
        c.drawRect(0f, 0f, w, ligne, p)
        p.shader = null
        p.color = Color.argb(46, 120, 0, 10)
        c.drawRect(0f, basSoudure, w, h, p)
        stries(c, w, k, x(4f), ligne - x(3f), true)
        stries(c, w, k, basSoudure + x(3f), h - x(3f), false)

        // 3. La fente de suspension, au milieu de la soudure du haut.
        val fente = Path().apply {
            val l = x(32f); val e = x(10f)
            addRoundRect(w / 2f - l / 2f, ligne / 2f - e / 2f, w / 2f + l / 2f, ligne / 2f + e / 2f, e / 2f, e / 2f, Path.Direction.CW)
        }
        p.color = 0xFF0B0F14.toInt()
        c.drawPath(fente, p)

        // 4. La ligne de déchirure. C'est elle qui dit le geste : elle reste,
        //    comme sur le sachet, bien qu'un film de plastique n'en ait pas.
        p.color = Color.argb(205, 255, 255, 255)
        var px = x(6f)
        while (px < w - x(6f)) {
            c.drawRect(px, ligne, minOf(px + x(7f), w - x(6f)), ligne + x(2.4f), p)
            px += x(13f)
        }

        // 5. L'éventail de dos de cartes, ce que le sachet contient. Trois
        //    rectangles bleu nuit et leur liseré : à cette taille la gravure
        //    de [CadreOrne.dosOrne] ne se verrait pas et coûterait 24 ms.
        val cx = w / 2f
        val cy = y(245f)
        val lc = x(88f)
        val hc = lc * 1.4f
        for ((angle, ecart) in listOf(-15f to -x(38f), 15f to x(38f), 0f to 0f)) {
            c.save()
            c.translate(cx + ecart, cy)
            c.rotate(angle)
            val dos = RectF(-lc / 2f, -hc / 2f, lc / 2f, hc / 2f)
            p.color = Color.argb(70, 0, 0, 0)
            c.drawRoundRect(RectF(dos.left + x(2f), dos.top + x(3f), dos.right + x(2f), dos.bottom + x(3f)), x(4f), x(4f), p)
            p.color = BLEU_NUIT
            c.drawRoundRect(dos, x(4f), x(4f), p)
            p.style = Paint.Style.STROKE
            p.strokeWidth = x(1.6f)
            p.color = Color.argb(150, 255, 214, 130)
            c.drawRoundRect(RectF(dos.left + x(4f), dos.top + x(4f), dos.right - x(4f), dos.bottom - x(4f)), x(3f), x(3f), p)
            p.style = Paint.Style.FILL
            c.restore()
        }

        // 6. Le bandeau du bas, comme sur le sachet : une assise sombre entre
        //    deux filets clairs.
        p.color = Color.argb(140, 26, 26, 26)
        c.drawRect(0f, y(358f), w, y(388f), p)
        p.color = Color.argb(230, 255, 255, 255)
        c.drawRect(0f, y(358f), w, y(358f) + x(1f), p)
        c.drawRect(0f, y(388f) - x(1f), w, y(388f), p)

        // 7. Le titre, blanc cerné de sombre comme sur le sachet.
        t.typeface = police
        t.textSize = x(31f)
        val utile = w - x(24f)
        val mesure = t.measureText(titre)
        if (mesure > utile) t.textSize = t.textSize * utile / mesure
        val base = y(115f)
        t.style = Paint.Style.STROKE
        t.strokeJoin = Paint.Join.ROUND
        t.strokeWidth = x(6f)
        t.color = 0xFF1A1A1A.toInt()
        c.drawText(titre, w / 2f, base, t)
        t.style = Paint.Style.FILL
        t.color = Color.WHITE
        c.drawText(titre, w / 2f, base, t)

        c.restore()

        // 8. Le liséré, pour que le sachet se détache du papier de la carte.
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1f * d
        p.color = 0x33000000
        c.drawRoundRect(RectF(0.5f * d, 0.5f * d, w - 0.5f * d, h - 0.5f * d), rond, rond, p)
        p.style = Paint.Style.FILL
    }

    /** Les stries d'une soudure : un trait clair, un trait sombre, comme sur le sachet. */
    private fun stries(c: Canvas, w: Float, k: Float, a: Float, b: Float, haut: Boolean) {
        if (b <= a) return
        var sx = 2f * k
        while (sx < w - k) {
            p.color = Color.argb(36, 255, 255, 255)
            c.drawRect(sx, a, sx + 1.5f * k, b, p)
            p.color = if (haut) Color.argb(115, 30, 36, 40) else Color.argb(89, 40, 0, 0)
            c.drawRect(sx + 1.5f * k, a, sx + 3f * k, b, p)
            sx += 3f * k
        }
    }

    private fun eclaircir(couleur: Int, part: Float) = melanger(couleur, Color.WHITE, part)

    private fun assombrir(couleur: Int, part: Float) = melanger(couleur, Color.BLACK, part)

    private companion object {
        /** Le dos des cartes, le bleu nuit du drapeau. */
        const val BLEU_NUIT = 0xFF003876.toInt()
    }

    private fun melanger(a: Int, b: Int, part: Float) = Color.rgb(
        (Color.red(a) + (Color.red(b) - Color.red(a)) * part).toInt(),
        (Color.green(a) + (Color.green(b) - Color.green(a)) * part).toInt(),
        (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * part).toInt()
    )
}
