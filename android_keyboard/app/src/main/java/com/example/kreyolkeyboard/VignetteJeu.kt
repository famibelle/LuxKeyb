package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View

/**
 * La vignette peinte d'un jeu : une petite scène du jeu sur un aplat de sa
 * couleur, et son nom sur une plaque de bois sombre.
 *
 * Les cartes du hub portaient un emoji de 40 sp au-dessus de leur titre.
 * Un emoji est dessiné par la police du téléphone : il change d'un appareil à
 * l'autre, il ne dit pas de quoi le jeu a l'air, et des emoji alignés font
 * une liste d'icônes, pas une étagère de jeux. La vignette montre une grille
 * de Wuertriet, les lettres de bois de Wuertmix, la phrase à trou de
 * Wuertlück : on reconnaît le jeu avant d'avoir lu son nom.
 *
 * Tout est dessiné dans un repère de référence de 476 × 196, celui des
 * maquettes, puis mis à l'échelle de la vue : la vignette est nette à toutes
 * les densités et ne coûte aucune image dans l'APK.
 *
 * La plaque reprend le bois de [TableDeJeu] : blanc sur `ENCRE_BOIS`, 13,82:1.
 */
class VignetteJeu(
    context: Context,
    private val nom: String,
    private val scene: Scene,
    private val fond: Int
) : View(context) {

    enum class Scene { LEITNER, WUERTSICH, WUERTMIX, WUERTRIET, WUERTLUECK, ZUELWUERT, KRAIZWUERT, WUERTPLAZ, FUEDEM, OUERWUERT }

    companion object {
        private const val REF_L = 476f
        private const val REF_H = 196f

        /** La scène d'un jeu, par son nom ; `null` si le jeu n'en a pas. */
        fun scenePour(nom: String): Scene? = when (nom) {
            "Boîte de Leitner" -> Scene.LEITNER
            "Wuertsich" -> Scene.WUERTSICH
            "Wuertmix" -> Scene.WUERTMIX
            "Wuertriet" -> Scene.WUERTRIET
            "Wuertlück" -> Scene.WUERTLUECK
            "Zuelwuert" -> Scene.ZUELWUERT
            "Kräizwuert" -> Scene.KRAIZWUERT
            "Wuertplaz" -> Scene.WUERTPLAZ
            "Fuedem" -> Scene.FUEDEM
            "Ouerwuert" -> Scene.OUERWUERT
            else -> null
        }
    }

    private val d = context.resources.displayMetrics.density
    private val hauteurPlaque = 40f * d

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val texte = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    private val bois = Color.parseColor(Matiere.BOIS)
    private val boisBord = Color.parseColor(Matiere.BOIS_BORD)
    private val encreBois = Color.parseColor(Matiere.ENCRE_BOIS)
    private val cadre = Path()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val l = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(l, (l * REF_H / REF_L + hauteurPlaque).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        val l = width.toFloat()
        val hScene = l * REF_H / REF_L
        val rayon = 16f * d

        cadre.reset()
        cadre.addRoundRect(RectF(0f, 0f, l, height.toFloat()), rayon, rayon, Path.Direction.CW)
        canvas.save()
        canvas.clipPath(cadre)

        // La plaque d'abord : elle porte le nom, et la scène se pose dessus.
        p.color = encreBois
        canvas.drawRect(0f, 0f, l, height.toFloat(), p)

        canvas.save()
        canvas.translate(0f, 0f)
        canvas.scale(l / REF_L, hScene / REF_H)
        p.color = fond
        canvas.drawRect(0f, 0f, REF_L, REF_H, p)
        when (scene) {
            Scene.LEITNER -> leitner(canvas)
            Scene.WUERTSICH -> wuertsich(canvas)
            Scene.WUERTMIX -> wuertmix(canvas)
            Scene.WUERTRIET -> wuertriet(canvas)
            Scene.WUERTLUECK -> wuertlueck(canvas)
            Scene.ZUELWUERT -> zuelwuert(canvas)
            Scene.KRAIZWUERT -> kraizwuert(canvas)
            Scene.WUERTPLAZ -> wuertplaz(canvas)
            Scene.FUEDEM -> fuedem(canvas)
            Scene.OUERWUERT -> ouerwuert(canvas)
        }
        canvas.restore()

        // Le nom, sur la plaque, réduit jusqu'à tenir : « Boîte de Leitner »
        // est deux fois plus long que « Wuertmix ».
        texte.color = Color.WHITE
        var taille = 16f * d
        texte.textSize = taille
        while (taille > 10f * d && texte.measureText(nom) > l - 20f * d) {
            taille -= 1f * d
            texte.textSize = taille
        }
        val milieu = hScene + hauteurPlaque / 2f
        canvas.drawText(nom, l / 2f, milieu - (texte.descent() + texte.ascent()) / 2f, texte)
        canvas.restore()
    }

    // --- les scènes, dans le repère 476 × 196 -------------------------

    private fun rect(c: Canvas, x: Float, y: Float, x2: Float, y2: Float, r: Float, couleur: Int) {
        p.style = Paint.Style.FILL
        p.color = couleur
        c.drawRoundRect(x, y, x2, y2, r, r, p)
    }

    private fun contour(c: Canvas, x: Float, y: Float, x2: Float, y2: Float, r: Float, couleur: Int, ep: Float) {
        p.style = Paint.Style.STROKE
        p.strokeWidth = ep
        p.color = couleur
        c.drawRoundRect(x, y, x2, y2, r, r, p)
        p.style = Paint.Style.FILL
    }

    private fun lettre(c: Canvas, s: String, x: Float, y: Float, taille: Float, couleur: Int) {
        texte.textSize = taille
        texte.color = couleur
        c.drawText(s, x, y - (texte.descent() + texte.ascent()) / 2f, texte)
    }

    /** Trois fiches posées en éventail : les cartes de la boîte. */
    private fun leitner(c: Canvas) {
        for ((dx, dy) in listOf(-70f to 10f, 0f to -6f, 70f to 4f)) {
            val cx = REF_L / 2 + dx
            val cy = REF_H / 2 + dy
            rect(c, cx - 52, cy - 58, cx + 52, cy + 58, 8f, Color.parseColor("#F6EEE0"))
            contour(c, cx - 52, cy - 58, cx + 52, cy + 58, 8f, Color.parseColor("#5C2E0C"), 4f)
            p.color = boisBord
            c.drawRect(cx - 30, cy - 23, cx + 30, cy - 17, p)
            p.color = Color.parseColor("#D8C5AE")
            c.drawRect(cx - 30, cy + 1, cx + 12, cy + 7, p)
        }
    }

    /** La grille de Wuertsich, un mot surligné dedans. */
    private fun wuertsich(c: Canvas) {
        val cote = 58f
        val ox = (REF_L - 6 * cote) / 2
        val oy = 12f
        for (r in 0 until 3) for (col in 0 until 6) {
            val x = ox + col * cote
            val y = oy + r * cote
            rect(c, x + 3, y + 3, x + cote - 3, y + cote - 3, 5f, Color.parseColor("#F3E6F7"))
        }
        rect(c, ox + 6, oy + cote + 6, ox + 5 * cote - 6, oy + 2 * cote - 6, 26f, Color.parseColor("#FFD08A"))
        "HAUS".forEachIndexed { i, l ->
            lettre(c, l.toString(), ox + i * cote + cote, oy + cote + cote / 2, 30f, Color.parseColor("#7A1C8C"))
        }
    }

    /** Les lettres de bois de Wuertmix, en désordre. */
    private fun wuertmix(c: Canvas) {
        val lettres = listOf(
            Triple("Ë", -120f, 6f) to -9f, Triple("L", -40f, -10f) to 5f,
            Triple("E", 40f, 8f) to -5f, Triple("L", 120f, -4f) to 8f
        )
        for ((t, angle) in lettres) {
            val (s, dx, dy) = t
            c.save()
            c.rotate(angle, REF_L / 2 + dx, REF_H / 2 + dy)
            val cx = REF_L / 2 + dx
            val cy = REF_H / 2 + dy
            rect(c, cx - 46, cy - 36, cx + 46, cy + 56, 12f, boisBord)
            rect(c, cx - 46, cy - 44, cx + 46, cy + 48, 12f, bois)
            lettre(c, s, cx, cy, 52f, encreBois)
            c.restore()
        }
    }

    /** Les cases vertes et jaunes de Wuertriet. */
    private fun wuertriet(c: Canvas) {
        val cote = 58f
        for (r in 0 until 3) for (col in 0 until 5) {
            val x = REF_L / 2 - 2.5f * cote + col * cote
            val y = 24f + r * cote
            // Une grille lisible plutôt qu'un semis : deux lettres bien
            // placées en haut, trois mal placées en dessous, la dernière
            // ligne encore vide. C'est une partie en cours, pas un motif.
            val couleur = when {
                r == 0 && (col == 2 || col == 4) -> Color.parseColor("#2E7D32")
                r == 1 && col % 2 == 0 -> Color.parseColor("#F0C020")
                else -> Color.parseColor("#EAF4EA")
            }
            rect(c, x + 4, y + 4, x + cote - 4, y + cote - 4, 6f, couleur)
        }
    }

    /** La phrase à trou, et le mot qui va dedans. */
    private fun wuertlueck(c: Canvas) {
        p.color = Color.parseColor("#FFF0DB")
        c.drawRect(40f, 50f, 150f, 62f, p)
        rect(c, 170f, 34f, 300f, 78f, 8f, Color.parseColor("#C86A00"))
        p.color = Color.parseColor("#FFF0DB")
        c.drawRect(320f, 50f, REF_L - 40, 62f, p)
        val cx = REF_L / 2
        rect(c, cx - 66, REF_H - 96, cx + 66, REF_H - 24, 12f, boisBord)
        rect(c, cx - 66, REF_H - 104, cx + 66, REF_H - 32, 12f, bois)
        lettre(c, "mat", cx, REF_H - 68, 40f, encreBois)
    }

    /** Deux chiffres, et le nombre écrit en toutes lettres. */
    private fun zuelwuert(c: Canvas) {
        "47".forEachIndexed { i, ch ->
            val cx = REF_L / 2 - 70 + i * 140
            rect(c, cx - 58, 30f, cx + 58, REF_H - 56, 10f, Color.parseColor("#0B3C36"))
            rect(c, cx - 50, 38f, cx + 50, REF_H - 64, 8f, Color.parseColor("#F4EFE4"))
            lettre(c, ch.toString(), cx, (REF_H - 26) / 2, 72f, Color.parseColor("#1C1C1C"))
        }
        lettre(c, "siwenavéierzeg", REF_L / 2, REF_H - 30, 26f, Color.parseColor("#DFF1EE"))
    }

    /** La croix de Kräizwuert, un mot écrit dedans. */
    private fun kraizwuert(c: Canvas) {
        val cote = 46f
        val ox = REF_L / 2 - 3 * cote
        val oy = 22f
        val pleins = setOf(0 to 1, 1 to 0, 1 to 1, 1 to 2, 1 to 3, 1 to 4, 2 to 1, 3 to 1, 0 to 4, 2 to 4, 3 to 4)
        for (r in 0 until 4) for (col in 0 until 6) if ((r to col) in pleins) {
            rect(c, ox + col * cote + 3, oy + r * cote + 3,
                ox + col * cote + cote - 3, oy + r * cote + cote - 3, 4f, Color.parseColor("#FBF3F6"))
        }
        listOf(0 to "H", 1 to "A", 2 to "U", 3 to "S").forEach { (col, l) ->
            lettre(c, l, ox + col * cote + cote / 2, oy + cote + cote / 2, 30f, Color.parseColor("#8E0E40"))
        }
    }

    /** La grille vide de Wuertplaz, et le mot à caser. */
    private fun wuertplaz(c: Canvas) {
        val cote = 44f
        val ox = 40f
        val oy = 30f
        for (r in 0 until 4) for (col in 0 until 5) {
            rect(c, ox + col * cote + 3, oy + r * cote + 3,
                ox + col * cote + cote - 3, oy + r * cote + cote - 3, 5f,
                if (col < 3) Color.parseColor("#E7F2F0") else Color.parseColor("#B9D8D3"))
        }
        c.save()
        c.rotate(-6f, REF_L - 130, REF_H - 70)
        rect(c, REF_L - 250, REF_H - 100, REF_L - 20, REF_H - 32, 12f, boisBord)
        rect(c, REF_L - 250, REF_H - 108, REF_L - 20, REF_H - 40, 12f, bois)
        lettre(c, "WAASSER", REF_L - 135, REF_H - 74, 34f, encreBois)
        c.restore()
    }

    /** Ouerwuert : un haut-parleur, ses ondes, et les mots qui en sortent. */
    private fun ouerwuert(c: Canvas) {
        p.color = Color.WHITE
        c.drawRect(30f, 70f, 62f, 126f, p)
        c.drawPath(Path().apply { moveTo(62f, 70f); lineTo(108f, 34f); lineTo(108f, 162f); lineTo(62f, 126f); close() }, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 11f
        p.strokeCap = Paint.Cap.ROUND
        for (r in listOf(36f, 64f)) c.drawArc(RectF(112f - r, 98f - r, 112f + r, 98f + r), -46f, 92f, false, p)
        p.style = Paint.Style.FILL
        p.strokeCap = Paint.Cap.BUTT
        for ((mot, x, y) in listOf(Triple("Ech", 200f, 24f), Triple("héieren", 262f, 76f), Triple("Iech", 322f, 128f))) {
            val l = 30f + mot.length * 20f
            p.color = boisBord
            c.drawRoundRect(x, y + 5, x + l, y + 47, 9f, 9f, p)
            p.color = bois
            c.drawRoundRect(x, y, x + l, y + 42, 9f, 9f, p)
            lettre(c, mot, x + l / 2, y + 21, 30f, encreBois)
        }
    }

    /** L'ardoise de Fuedem : des lettres de bois, et le fil qui les relie. */
    private fun fuedem(c: Canvas) {
        val lettres = listOf(
            Triple("M", 86f, 128f), Triple("O", 162f, 54f), Triple("I", 238f, 134f),
            Triple("E", 314f, 54f), Triple("N", 390f, 128f)
        )
        p.color = boisBord
        c.drawOval(22f, 6f, REF_L - 22, REF_H - 6, p)
        p.color = Color.parseColor("#353F46")
        c.drawOval(32f, 14f, REF_L - 32, REF_H - 14, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 14f
        p.strokeJoin = Paint.Join.ROUND
        p.color = Color.parseColor("#FFC24B")
        val fil = Path()
        lettres.forEachIndexed { i, (_, x, y) -> if (i == 0) fil.moveTo(x, y) else fil.lineTo(x, y) }
        c.drawPath(fil, p)
        p.style = Paint.Style.FILL
        for ((s, x, y) in lettres) {
            p.color = boisBord
            c.drawCircle(x, y + 5, 33f, p)
            p.color = bois
            c.drawCircle(x, y, 33f, p)
            lettre(c, s, x, y, 40f, encreBois)
        }
    }
}
