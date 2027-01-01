package com.example.kreyolkeyboard.carnet

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.ComposeShader
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Le Buergbrennen : un cortège de lampions traverse le décor d'hiver, et le
 * printemps apparaît sur son chemin.
 *
 * La fête chasse l'hiver ; ce sont les gens qui le font. Il n'y a volontairement
 * ni feu ni bûcher (propriétaire, 2027-01-01) : l'appli s'adresse aussi à des
 * enfants, et un bûcher n'est pas une idée à leur donner.
 *
 * Un seul dessin : [Paysages.rendu] le fige à mi-chemin sur les vignettes, le
 * partage et l'impression, [CortegeVivant] l'anime sur la carte ouverte.
 *
 * Là où l'eau va d'un bord à l'autre ([surLEau]), le cortège traverse en
 * bateau, et ce sont des fleurs flottantes qui le suivent.
 *
 * Tout est dans la boîte du paysage (100 × 66), que l'appelant a posée sur son
 * canevas. Une instance par rendu : les vignettes se peignent sur plusieurs fils.
 */
internal class Cortege(private val nuit: Boolean, lieu: Lieu? = null) {

    private val enBateau = lieu != null && surLEau(lieu)

    /** L'eau libre, là où une rive entre dans le chemin des barques : elles en sortent comme d'une coulisse. */
    private val eauLibre: Path? = if (lieu != Lieu.ESCH_SAUER) null else Path().apply {
        // Le bord du buisson, puis la ligne d'eau de la grève : celle de
        // `eschSauer`, 37.5 + (x + 2) × 0.85.
        moveTo(9f, -4f); lineTo(9f, 46.9f); lineTo(36.2f, 70f); lineTo(110f, 70f); lineTo(110f, -4f); close()
    }

    /** Où l'on en est. [chemin] : l'abscisse du premier marcheur, qui ne fait que croître. */
    class Instant(
        val temps: Float, val chemin: Float,
        /** De 0 à 1, l'élan d'une secousse. */
        val elan: Float = 0f,
        /** Le vrai bas, vers la droite de la carte, de -1 à 1 : les lampions pendent vers lui. */
        val penche: Float = 0f
    )

    private val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val trace = Path()
    private val lumiere = Paint(Paint.ANTI_ALIAS_FLAG).apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD) }

    private val halos = Array(TONS.size / 2) { RadialGradient(0f, 0f, 1f, TONS[2 * it], TONS[2 * it] and 0xFFFFFF, Shader.TileMode.CLAMP) }
    private val papiers = Array(TONS.size / 2) {
        RadialGradient(0f, 0f, 1.15f, intArrayOf(0xFFFFFBE0.toInt(), TONS[2 * it + 1], TONS[2 * it]),
            floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP)
    }

    private var printempsPose: Bitmap? = null
    private var tuile: BitmapShader? = null

    /**
     * Le cortège à l'[instant]. [printemps] : le même lieu au printemps, à
     * poser dans [boite] (la fenêtre, dans la boîte du paysage) derrière le
     * premier marcheur ; sans lui, tout se joue sur le décor d'hiver.
     */
    fun peindre(c: Canvas, printemps: Bitmap?, boite: RectF, instant: Instant) {
        val front = instant.chemin - RETARD
        if (printemps != null) reveler(c, printemps, boite, front)
        flotter(c, instant, front)
        if (eauLibre != null) {
            c.save()
            c.clipPath(eauLibre)
        }
        for (i in 0 until FLEURS) {
            val x = 2f + i * 96f / (FLEURS - 1) + tirage(i) * 2f
            val pousse = ((front - x) / POUSSE).coerceIn(0f, 1f)
            if (pousse <= 0f) continue
            if (enBateau) fleurFlottante(c, x, 61.3f + tirage(i + 7) * 3.4f, lisse(pousse), i, instant.temps)
            else perceNeige(c, x, 61f + tirage(i + 7) * 2.4f, (6f + tirage(i + 3) * 2.6f) * lisse(pousse),
                lisse((pousse - 0.45f) / 0.55f),
                (0.05f + 0.25f * instant.elan) * sin(instant.temps * 2.2f + i * 0.9f))
        }
        if (enBateau) {
            for (b in 0 until MARCHEURS / PAR_BATEAU) bateau(c, b, instant)
            if (eauLibre != null) c.restore()
            return
        }
        for (i in 0 until MARCHEURS) {
            var x = instant.chemin - i * ECART
            // Sorti à droite, chacun revient par la gauche à son rang.
            if (x > 110f) x = (x + 30f) % TOUR - 30f
            if (x > -7f && x < 107f) {
                // Le pas : les jambes se croisent, le corps monte et descend un peu.
                val pas = sin(instant.temps * 5.5f + i * 1.9f)
                marcheur(c, x, 60.5f + (i % 2) * 0.6f - abs(pas) * 0.2f, i, pas, instant)
            }
        }
    }

    /** Le printemps à gauche de [front], en fondu sur [FONDU] unités. */
    private fun reveler(c: Canvas, printemps: Bitmap, boite: RectF, front: Float) {
        if (front <= boite.left) return
        if (front - FONDU >= boite.right) {
            p.shader = null
            p.color = 0xFF000000.toInt()
            c.drawBitmap(printemps, null, boite, p)
            return
        }
        if (printempsPose !== printemps) {
            printempsPose = printemps
            tuile = BitmapShader(printemps, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
                setLocalMatrix(Matrix().apply {
                    setScale(boite.width() / printemps.width, boite.height() / printemps.height)
                    postTranslate(boite.left, boite.top)
                })
            }
        }
        // Un peu de biais : la lumière gagne le sol avant le ciel. Refait à
        // chaque trame, le temps de la traversée : un dégradé déplacé dans un
        // ComposeShader n'est pas relu par les vieux Android.
        val masque = LinearGradient(front - FONDU, 60f, front, 60f + FONDU * 0.35f,
            0xFF000000.toInt(), 0, Shader.TileMode.CLAMP)
        p.color = 0xFF000000.toInt()
        p.shader = ComposeShader(tuile!!, masque, PorterDuff.Mode.DST_IN)
        c.drawRect(boite, p)
        p.shader = null
    }

    /** Les derniers flocons devant le cortège, les pétales derrière lui. */
    private fun flotter(c: Canvas, instant: Instant, front: Float) {
        p.shader = null
        p.style = Paint.Style.FILL
        val t = instant.temps
        for (i in 0 until 20) {
            val x = (tirage(i + 50) * 104f + sin(t * 1.2f + i) * 1.2f).mod(100f)
            val a = ((x - front) / 8f).coerceIn(0f, 1f)
            if (a <= 0f) continue
            p.color = 0xFFFFFDF2.toInt()
            p.alpha = (230 * a).toInt()
            c.drawCircle(x, (tirage(i + 90) * 70f + (3f + tirage(i) * 4f) * t) % 68f, 0.16f + tirage(i + 20) * 0.2f, p)
        }
        for (i in 0 until 16) {
            val x = (tirage(i + 200) * 110f + t * 3f + sin(t * 1.6f + i) * 2f) % 106f - 3f
            val a = ((front - 6f - x) / 10f).coerceIn(0f, 1f)
            if (a <= 0f) continue
            val y = (tirage(i + 300) * 70f + t * (3f + tirage(i) * 2f) - instant.elan * 9f * tirage(i + 9)).mod(70f)
            p.color = if (i % 3 == 0) 0xFFFFFFFF.toInt() else 0xFFFF9EC8.toInt()
            p.alpha = (230 * a).toInt()
            c.save()
            c.translate(x, y)
            c.rotate((t * 1.5f + i) * DEGRES)
            c.drawOval(-0.75f, -0.42f, 0.75f, 0.42f, p)
            c.restore()
        }
    }

    /** Une perce-neige de [haut] unités, sa fleur ouverte à [ouverte], penchée de [angle]. */
    private fun perceNeige(c: Canvas, x: Float, sol: Float, haut: Float, ouverte: Float, angle: Float) {
        c.save()
        c.translate(x, sol)
        c.rotate(angle * DEGRES)
        p.style = Paint.Style.FILL
        p.color = 0xFF4F9A48.toInt()
        trace.rewind()
        for (m in COTES) {
            trace.moveTo(0f, 0f)
            trace.quadTo(m * 1.1f, -haut * 0.3f, m * 1.5f, -haut * 0.62f)
            trace.quadTo(m * 0.3f, -haut * 0.35f, 0f, 0f)
        }
        c.drawPath(trace, p)
        trait(0xFF3F7D3A.toInt(), 0.4f)
        trace.rewind()
        trace.moveTo(0f, 0f)
        trace.quadTo(-0.3f, -haut * 0.7f, 0.3f, -haut)
        trace.quadTo(1.2f, -haut * 1.08f, 1.5f, -haut * 0.86f)
        c.drawPath(trace, p)
        if (ouverte > 0f) {
            c.translate(1.5f, -haut * 0.86f)
            c.scale(ouverte, ouverte)
            p.style = Paint.Style.FILL
            p.color = 0xFF5AA84F.toInt()
            c.drawOval(-0.42f, -0.4f, 0.42f, 0.6f, p)
            for (a in PETALES) {
                c.save()
                c.rotate(a)
                trace.rewind()
                trace.moveTo(0f, 0.3f)
                trace.quadTo(-0.95f, 1.5f, 0f, 2.5f)
                trace.quadTo(0.95f, 1.5f, 0f, 0.3f)
                p.style = Paint.Style.FILL
                p.color = 0xFFFFFEF6.toInt()
                c.drawPath(trace, p)
                trait(KRAFT_CLAIR, 0.14f)
                c.drawPath(trace, p)
                c.restore()
            }
        }
        c.restore()
        p.style = Paint.Style.FILL
    }

    private fun trait(couleur: Int, large: Float) {
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = large
        p.color = couleur
    }

    /**
     * Le bateau [b] et ses [PAR_BATEAU] passagers : une barque de bois en
     * papier, qui tangue à peine, et les lumières des lampions dans l'eau.
     */
    private fun bateau(c: Canvas, b: Int, instant: Instant) {
        var x = instant.chemin - b * ECART_BATEAUX
        if (x > 140f) x = (x + 20f) % 160f - 20f
        val arriere = x - (PAR_BATEAU - 1) * BANC - 5f
        val avant = x + 8f
        if (arriere > 104f || avant < -4f) return
        for (k in 0 until PAR_BATEAU) {
            val i = b * PAR_BATEAU + k
            c.save()
            c.translate(x - k * BANC + TAILLES[i] * 0.5f, LIGNE_D_EAU + 2.2f)
            c.scale(4.2f, 1.5f)
            lumiere.shader = halos[i % halos.size]
            lumiere.alpha = (255 * ((if (nuit) 0.6f else 0.28f) * (1f + 0.5f * instant.elan))).toInt().coerceAtMost(255)
            c.drawRect(-1f, -1f, 1f, 1f, lumiere)
            c.restore()
        }
        c.save()
        val milieu = (arriere + avant) / 2f
        c.rotate((0.9f + 2.2f * instant.elan) * sin(instant.temps * 1.5f + b * 2f), milieu, LIGNE_D_EAU)
        c.translate(0f, 0.25f * sin(instant.temps * 1.9f + b))
        for (k in 0 until PAR_BATEAU) marcheur(c, x - k * BANC, LIGNE_D_EAU, b * PAR_BATEAU + k, 0f, instant)
        // La coque devant les jambes, l'étrave relevée.
        val bord = LIGNE_D_EAU - 2.2f
        trace.rewind()
        trace.moveTo(arriere, bord - 0.5f)
        trace.quadTo(milieu, bord + 0.9f, avant, bord - 1.2f)
        trace.quadTo(avant - 1.6f, LIGNE_D_EAU + 0.9f, avant - 5f, LIGNE_D_EAU + 1.2f)
        trace.lineTo(arriere + 2.4f, LIGNE_D_EAU + 1.2f)
        trace.quadTo(arriere + 0.5f, LIGNE_D_EAU + 0.6f, arriere, bord - 0.5f)
        trace.close()
        p.style = Paint.Style.FILL
        p.color = if (b % 2 == 0) 0xFF8A4B2A.toInt() else 0xFF2F6A78.toInt()
        c.drawPath(trace, p)
        trait(KRAFT_CLAIR, 0.3f)
        c.drawPath(trace, p)
        trait(0x66FFF2D8, 0.35f)
        trace.rewind()
        trace.moveTo(arriere + 1.2f, bord + 1f)
        trace.quadTo(milieu, bord + 2.2f, avant - 2f, bord + 0.5f)
        c.drawPath(trace, p)
        c.restore()
        // L'eau que la coque pousse.
        trait(0xB3FFFFFF.toInt(), 0.28f)
        c.drawLine(arriere - 5f, LIGNE_D_EAU + 1.3f, arriere + 1f, LIGNE_D_EAU + 1.1f, p)
        c.drawLine(arriere + 4f, LIGNE_D_EAU + 1.9f, avant - 9f, LIGNE_D_EAU + 1.9f, p)
        c.drawLine(avant - 5f, LIGNE_D_EAU + 1.2f, avant + 1f, LIGNE_D_EAU + 1.5f, p)
        p.style = Paint.Style.FILL
    }

    /** Une fleur de cerisier tombée sur l'eau, vue de biais, qui monte et descend. */
    private fun fleurFlottante(c: Canvas, x: Float, y: Float, taille: Float, i: Int, temps: Float) {
        c.save()
        c.translate(x, y + 0.2f * sin(temps * 1.7f + i))
        c.scale(taille, taille * 0.5f)
        p.style = Paint.Style.FILL
        for (k in 0 until 5) {
            val a = (k * 0.4f + i) * PI.toFloat()
            p.color = if (i % 3 == 0) 0xFFFFFFFF.toInt() else 0xFFFF9EC8.toInt()
            c.drawCircle(cos(a) * 0.75f, sin(a) * 0.75f, 0.62f, p)
        }
        p.color = 0xFFF4B62A.toInt()
        c.drawCircle(0f, 0f, 0.4f, p)
        c.restore()
    }

    /** Le marcheur [i], manteau, bonnet et écharpe en papier, son lampion au bout d'un bâton. [pas] : de -1 à 1, l'écart des jambes. */
    private fun marcheur(c: Canvas, x: Float, y: Float, i: Int, pas: Float, instant: Instant) {
        val h = TAILLES[i]
        val ton = i % halos.size
        val manteau = MANTEAUX[i % MANTEAUX.size]

        trait(0xFF33241F.toInt(), h * 0.1f)
        for (m in COTES) c.drawLine(x, y - h * 0.3f, x + (if (enBateau) 0.5f else pas) * m * h * 0.13f, y, p)

        trace.rewind()
        trace.moveTo(x - h * 0.19f, y - h * 0.2f)
        trace.quadTo(x - h * 0.17f, y - h * 0.68f, x, y - h * 0.72f)
        trace.quadTo(x + h * 0.17f, y - h * 0.68f, x + h * 0.19f, y - h * 0.2f)
        trace.close()
        p.style = Paint.Style.FILL
        p.color = manteau
        c.drawPath(trace, p)
        trait(KRAFT_CLAIR, 0.18f)
        c.drawPath(trace, p)

        p.style = Paint.Style.FILL
        p.color = PEAUX[i % PEAUX.size]
        c.drawCircle(x, y - h * 0.84f, h * 0.135f, p)
        p.color = TONS[2 * ((i + 2) % halos.size)]
        c.drawArc(x - h * 0.15f, y - h * 1.02f, x + h * 0.15f, y - h * 0.72f, 180f, 180f, true, p)
        c.drawCircle(x, y - h * 1.03f, h * 0.045f, p)
        c.drawRect(x - h * 0.13f, y - h * 0.74f, x + h * 0.13f, y - h * 0.66f, p)

        val bx = x + h * 0.5f
        val by = y - h * 1.12f
        trait(manteau, h * 0.1f)
        c.drawLine(x + h * 0.05f, y - h * 0.58f, x + h * 0.25f, y - h * 0.62f, p)
        trait(0xFF6B4226.toInt(), 0.25f)
        c.drawLine(x + h * 0.2f, y - h * 0.5f, bx, by, p)

        val balance = (0.14f + 0.5f * instant.elan) * sin(instant.temps * 3.4f + i * 1.3f) - instant.penche * 0.8f
        lampion(c, bx, by, ton, etoile = i % 3 == 1, balance, instant.elan)
    }

    /** Un lampion de papier éclairé de l'intérieur, pendu en ([x], [y]). Pas de flamme. */
    private fun lampion(c: Canvas, x: Float, y: Float, ton: Int, etoile: Boolean, angle: Float, elan: Float) {
        val r = if (etoile) 1.75f else 1.95f
        c.save()
        c.translate(x, y)
        c.rotate(angle * DEGRES)
        trait(FER, 0.16f)
        c.drawLine(0f, 0f, 0f, 1f, p)
        c.translate(0f, 1f + r)
        c.save()
        val portee = r * (if (nuit) 4.2f else 3f) * (1f + 0.35f * elan)
        c.scale(portee, portee)
        lumiere.shader = halos[ton]
        lumiere.alpha = (255 * ((if (nuit) 0.55f else 0.3f) * (1f + 0.6f * elan))).toInt().coerceAtMost(255)
        c.drawRect(-1f, -1f, 1f, 1f, lumiere)
        c.restore()
        c.scale(r, r)
        trace.rewind()
        if (etoile) for (k in 0 until 10) {
            val a = (-0.5f + k / 5f) * PI.toFloat()
            val b = if (k % 2 == 0) 1.25f else 0.58f
            if (k == 0) trace.moveTo(cos(a) * b, sin(a) * b) else trace.lineTo(cos(a) * b, sin(a) * b)
        } else trace.addOval(-1f, -1f, 1f, 1f, Path.Direction.CW)
        trace.close()
        p.style = Paint.Style.FILL
        p.color = 0xFF000000.toInt()
        p.shader = papiers[ton]
        c.drawPath(trace, p)
        p.shader = null
        trait(KRAFT_CLAIR, 0.1f)
        c.drawPath(trace, p)
        if (!etoile) {
            trait(0x595A2814, 0.07f)
            c.drawOval(-0.45f, -1f, 0.45f, 1f, p)
            p.style = Paint.Style.FILL
            p.color = FER
            c.drawRect(-0.4f, -1.08f, 0.4f, -0.92f, p)
            c.drawRect(-0.35f, 0.94f, 0.35f, 1.08f, p)
        }
        c.restore()
        p.style = Paint.Style.FILL
    }

    companion object {
        /** Les images figées : à mi-chemin, l'hiver devant, le printemps derrière. */
        val FIGE = Instant(temps = 1.7f, chemin = 69f)

        /** Là où est le premier marcheur quand la carte s'ouvre, et son pas, en unités par seconde. */
        const val DEPART = 18f
        const val PAS = 5f

        /** Le premier marcheur ouvre la voie, le printemps le suit de peu. */
        private const val RETARD = 3f
        private const val FONDU = 16f
        /** La distance que fait le cortège pendant qu'une fleur pousse. */
        private const val POUSSE = 9f
        private const val FLEURS = 17
        private const val MARCHEURS = 6
        private const val ECART = 12f
        private const val TOUR = 145f
        private const val PAR_BATEAU = 3
        /** D'un passager à l'autre, et d'une étrave à l'autre. */
        private const val BANC = 8f
        private const val ECART_BATEAUX = 38f
        private const val LIGNE_D_EAU = 60.5f
        private const val DEGRES = 180f / PI.toFloat()

        private const val KRAFT_CLAIR = 0xFFC89A62.toInt()
        private const val FER = 0xFF4A3020.toInt()
        private val COTES = floatArrayOf(-1f, 1f)
        private val PETALES = floatArrayOf(-24f, 24f, 0f)
        /** Des grands et des petits. */
        private val TAILLES = floatArrayOf(8.6f, 6.1f, 8.3f, 6.4f, 5.8f, 8.8f)
        private val MANTEAUX = intArrayOf(0xFF7C3B3B.toInt(), 0xFF2F4A66.toInt(), 0xFF4D6B45.toInt(), 0xFF6B4A72.toInt(), 0xFF8A5A2C.toInt())
        private val PEAUX = intArrayOf(0xFFE9B98F.toInt(), 0xFF9A6240.toInt(), 0xFFF0C8A4.toInt(), 0xFFC88E62.toInt())
        /** Les papiers des lampions : le bord, puis la face éclairée. */
        private val TONS = intArrayOf(
            0xFFE8433A.toInt(), 0xFFFF8A5C.toInt(), 0xFFF4B62A.toInt(), 0xFFFFE08A.toInt(),
            0xFF2F8FD0.toInt(), 0xFF8FD4FF.toInt(), 0xFF46A552.toInt(), 0xFFA6EC9C.toInt(),
            0xFFD4569A.toInt(), 0xFFFFA9D6.toInt(), 0xFFF07D22.toInt(), 0xFFFFC07A.toInt())

        /** Un tirage fixe dans [0, 1[ : le même cortège sur toutes les cartes. */
        private fun tirage(i: Int): Float = (sin(i * 127.1f + 3.7f) * 437.585f).mod(1f)

        private fun lisse(v: Float): Float = v.coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }

        /**
         * Les lieux où l'eau prend toute la largeur au premier plan, sans rive
         * où marcher, et sans rien qui barre la route d'une barque. Les autres
         * lieux d'eau ont un quai ou une berge devant ; l'Ourdall, que sa
         * passerelle traverse, en reçoit une pour la fête ([Paysages.dessiner]).
         */
        fun surLEau(lieu: Lieu): Boolean = when (lieu) {
            Lieu.MELLERDALL, Lieu.ESCH_SAUER, Lieu.HAFF_REIMECH -> true
            else -> false
        }

        /** La fenêtre de [l] × [h] dans la boîte du paysage, selon son [cadrage] ([Paysages.cadrage]). */
        fun boite(cadrage: FloatArray, l: Float, h: Float) = RectF(
            -cadrage[1] / cadrage[0], -cadrage[2] / cadrage[0],
            (l - cadrage[1]) / cadrage[0], (h - cadrage[2]) / cadrage[0])
    }
}
