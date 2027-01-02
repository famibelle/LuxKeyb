package com.example.kreyolkeyboard.chemin

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Ce que le doigt éveille sur la planche (demandes du propriétaire,
 * 2027-01-02) : l'eau qui frémit et le poisson qui saute, les arbres qui
 * frissonnent et l'oiseau qui s'en envole, les fenêtres qui s'allument, les
 * cloches.
 *
 * **La surprise est rare** : le poisson et l'oiseau ne viennent qu'une fois sur
 * trois, sauf au premier doigt, qui doit donner envie du second.
 *
 * Chaque chose se peint dans sa couche : l'eau sous les ponts, pour qu'aucun
 * poisson ne saute par-dessus ; la terre sous les jalons ; l'oiseau en l'air.
 * Rien ne se redessine quand rien n'a été touché.
 */
internal class Touchers(private val d: Float) {

    private enum class Poisson { AUCUN, TRUITE, GROS }

    private class Rond(
        val x: Float, val y: Float, val poisson: Poisson, val bulles: Boolean,
        /** D'où il sort et où il retombe. */
        val x0: Float, val y0: Float, val x1: Float, val y1: Float
    ) { var age = 0f }

    private class Frisson(val arbre: VueChemin.Houppier, val retard: Float, val teinte: Int)
    private class Bosquet(val frissons: List<Frisson>, val yeux: VueChemin.Houppier?) { var age = 0f }
    private class Oiseau(val x: Float, val y: Float, val sens: Float) { var age = 0f; var clarte = 1f }
    private class Veillee(val edifice: VilleHaute.Edifice) { var age = 0f }

    private val ronds = ArrayList<Rond>()
    private val bosquets = ArrayList<Bosquet>()
    private val oiseaux = ArrayList<Oiseau>()
    private val veillees = ArrayList<Veillee>()

    private var poissons = 0
    private var envolees = 0

    private val plein = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val forme = Path()
    private val boite = RectF()
    private val p = FloatArray(4)
    private val q = FloatArray(4)

    private val dosDeTruite = Color.parseColor("#6E6B45")
    private val dosDuGros = Color.parseColor("#56685F")
    private val ventre = Color.parseColor("#E9EDEA")
    private val doree = Color.parseColor("#FFD27A")
    private val bronze = Color.parseColor("#C98A1E")
    private val plume = Color.parseColor("#A9806B")
    private val aile = Color.parseColor("#3D4650")
    private val miroir = Color.parseColor("#5D9BD0")

    // ---- Ce que les tests regardent

    val calme: Boolean get() = ronds.isEmpty() && bosquets.isEmpty() && oiseaux.isEmpty() && veillees.isEmpty()
    val nombreDeSauts: Int get() = ronds.count { it.poisson != Poisson.AUCUN }
    val nombreDOiseaux: Int get() = oiseaux.size

    /** La première fois toujours, puis une fois sur trois. */
    private fun surprise(rang: Int, graine: Int) = rang == 0 || tirer(rang, graine) < .34f

    private fun tirer(i: Int, j: Int): Float {
        var h = (i * 73856093) xor (j * 19349663)
        h = h xor (h ushr 13)
        h *= 1274126177
        h = h xor (h ushr 16)
        return (h and 0xFFFF) / 65535f
    }

    fun avancer(dt: Float) {
        if (calme) return
        ronds.forEach { it.age += dt }
        ronds.removeAll { it.age > VIE_DU_ROND }
        bosquets.forEach { it.age += dt }
        bosquets.removeAll { it.age > if (it.yeux != null) VIE_DES_YEUX else VIE_DU_FRISSON }
        oiseaux.forEach { it.age += dt }
        oiseaux.removeAll { it.age > VOL }
        veillees.forEach { it.age += dt }
        veillees.removeAll { it.age > VEILLEE }
    }

    // ---- Le doigt

    /** Ce que le dernier doigt a éveillé, pour la main. */
    var motif = Tact.Motif.EAU
        private set

    /** Le doigt est-il dans l'eau ? Alors elle frémit, et parfois un poisson saute. */
    fun eau(carte: VueChemin, x: Float, y: Float): Boolean {
        // Un fil d'eau est plus étroit qu'un doigt : on cherche l'eau tout près.
        val fil = carte.eaux.fils.values.minByOrNull { it.ecart(x, y) } ?: return false
        var px = x
        var py = y
        if (!carte.surLEau(x, y, -3f * d)) {
            if (fil.ecart(x, y) > 14f * d) return false
            fil.lire(fil.distanceAuPlusPres(x, y), 0f, p)
            px = p[0]; py = p[1]
        }
        if (ronds.size >= 6) ronds.removeAt(0)
        val riviere = carte.eaux.fils.entries.firstOrNull { it.value.ecart(px, py) < 60f * d }
        val large = riviere != null && (riviere.key == 3 || riviere.value.ecart(px, py) > carte.eaux.largeurDe(riviere.key) / 2)
        val saute = riviere != null && surprise(poissons++, 3001)
        var x0 = px - 9f * d
        var y0 = py
        var x1 = px + 9f * d
        var y1 = py
        if (riviere != null && !(large && riviere.key == 2)) {
            // Dans une rivière, il saute dans le sens du courant : il retombe dans l'eau.
            val s = riviere.value.distanceAuPlusPres(px, py)
            val elan = if (large) 13f else 9f
            riviere.value.lire(s - elan * d, 0f, p)
            riviere.value.lire(s + elan * d, 0f, q)
            x0 = p[0]; y0 = p[1]; x1 = q[0]; y1 = q[1]
        }
        motif = if (saute) Tact.Motif.POISSON else Tact.Motif.EAU
        ronds += Rond(
            px, py, if (!saute) Poisson.AUCUN else if (large) Poisson.GROS else Poisson.TRUITE,
            riviere == null, x0, y0, x1, y1
        )
        return true
    }

    /** Le doigt sur un édifice : ses fenêtres s'allument une à une, ou ses cloches sonnent. */
    fun edifice(carte: VueChemin, x: Float, y: Float): Boolean {
        val e = edificeSous(carte, x, y) ?: return false
        motif = if (e.aDesCloches) Tact.Motif.CLOCHES else Tact.Motif.MAISON
        if (veillees.none { it.edifice === e }) veillees += Veillee(e)
        return true
    }

    fun edificeSous(carte: VueChemin, x: Float, y: Float): VilleHaute.Edifice? {
        if (y > VilleHaute.PROFONDEUR * d) return null
        val px = x / d
        val py = y / d
        val marge = 5f
        return carte.ville.edifices.lastOrNull { it.emprise.contains(px, py) }
            ?: carte.ville.edifices.lastOrNull {
                px > it.emprise.left - marge && px < it.emprise.right + marge &&
                    py > it.emprise.top - marge && py < it.emprise.bottom + marge
            }
    }

    /** L'arbre sous ce point : le dernier peint est celui qu'on voit. */
    fun arbreSous(carte: VueChemin, x: Float, y: Float): VueChemin.Houppier? =
        carte.houppiers(y - 40f * d, y + 40f * d).lastOrNull { hypot(it.x - x, it.y - y) < it.r * 1.15f }

    /** Toutes les cloches de la ville, comme si on les avait touchées. */
    fun sonner(carte: VueChemin) {
        for (e in carte.ville.edifices) if (e.aDesCloches && veillees.none { it.edifice === e }) veillees += Veillee(e)
    }

    /**
     * Le doigt sur un arbre : lui et ses voisins frissonnent, de proche en
     * proche. Rend ceux qui perdent quelque chose, ou rien s'il n'y a pas
     * d'arbre là.
     */
    fun foret(carte: VueChemin, x: Float, y: Float, nuit: Boolean): List<VueChemin.Houppier>? {
        val autour = carte.houppiers(y - 70f * d, y + 70f * d)
            .map { it to hypot(it.x - x, it.y - y) }.filter { it.second < 62f * d }
        // Le dernier peint est celui qu'on voit.
        val vise = autour.lastOrNull { it.second < it.first.r * 1.15f }?.first ?: return null
        val libres = autour.filter { !carte.poseSurLaCarte(it.first.x, it.first.y, it.first.r * .7f) }
        var yeux: VueChemin.Houppier? = null
        if (surprise(envolees++, 3002)) {
            if (nuit) yeux = vise.takeIf { !carte.poseSurLaCarte(it.x, it.y, 6f * d) }
            else oiseaux += Oiseau(vise.x, vise.y, if (vise.x < carte.width / 2f) 1f else -1f)
        }
        motif = Tact.Motif.FORET
        if (bosquets.size >= 4) bosquets.removeAt(0)
        bosquets += Bosquet(
            libres.map { Frisson(it.first, it.second / (150f * d), eclaircie(it.first.teinte)) }, yeux
        )
        return autour.filter { it.second < 34f * d }.map { it.first }
    }

    private fun eclaircie(c: Int): Int = Color.rgb(
        Color.red(c) + (255 - Color.red(c)) * 3 / 10, Color.green(c) + (255 - Color.green(c)) * 3 / 10,
        Color.blue(c) + (255 - Color.blue(c)) * 3 / 10
    )

    // ---- Dans l'eau

    fun dessinerSurLEau(canvas: Canvas, carte: VueChemin, nuit: Boolean) {
        for (o in ronds) {
            val saut = o.poisson != Poisson.AUCUN
            for (k in 0 until 3) onde(canvas, carte, o.x, o.y, o.age - k * .28f, nuit)
            if (o.bulles) bulles(canvas, o, nuit)
            if (!saut) continue
            val u = (o.age - .25f) / SAUT
            gouttes(canvas, o.x0, o.y0, o.age - .25f, nuit)
            gouttes(canvas, o.x1, o.y1, o.age - .25f - SAUT, nuit)
            for (k in 0 until 2) onde(canvas, carte, o.x1, o.y1, o.age - .25f - SAUT - k * .25f, nuit)
            if (u > 0f && u < 1f) poisson(canvas, o, u, nuit)
        }
    }

    private fun clair(nuit: Boolean) = if (nuit) Nuit.lune else Color.WHITE

    /** Un rond qui s'élargit, et qui s'arrête à la rive. */
    private fun onde(canvas: Canvas, carte: VueChemin, x: Float, y: Float, age: Float, nuit: Boolean) {
        val u = age / 1.3f
        if (u <= 0f || u >= 1f) return
        val rx = (3f + 15f * u) * d
        val ry = rx * .8f
        trait.color = clair(nuit)
        trait.alpha = ((1f - u) * (if (nuit) 150 else 225)).toInt()
        trait.strokeWidth = (1.7f - .7f * u) * d
        var ax = x + rx
        var ay = y
        var dedans = carte.surLEau(ax, ay, -3f * d)
        for (k in 1..20) {
            val a = k * PI.toFloat() / 10f
            val bx = x + cos(a) * rx
            val by = y + sin(a) * ry
            val la = carte.surLEau(bx, by, -3f * d)
            if (dedans && la) canvas.drawLine(ax, ay, bx, by, trait)
            ax = bx; ay = by; dedans = la
        }
    }

    private fun bulles(canvas: Canvas, o: Rond, nuit: Boolean) {
        trait.color = clair(nuit)
        trait.strokeWidth = .9f * d
        for (k in 0 until 5) {
            val u = (o.age - .2f - k * .17f) / .8f
            if (u <= 0f || u >= 1f) continue
            trait.alpha = ((1f - u) * 220).toInt()
            canvas.drawCircle(
                o.x + (tirer(k, 3010) - .5f) * 12f * d, o.y + (tirer(k, 3011) - .5f) * 7f * d - 3f * u * d,
                (1f + 1.4f * u) * d, trait
            )
        }
    }

    private fun gouttes(canvas: Canvas, x: Float, y: Float, age: Float, nuit: Boolean) {
        if (age <= 0f || age > .5f) return
        plein.colorFilter = null
        plein.color = clair(nuit)
        plein.alpha = ((1f - age / .5f) * (if (nuit) 170 else 240)).toInt()
        for (k in 0 until 7) {
            val a = (k / 6f - .5f) * 2.2f
            val v = (34f + 20f * tirer(k, 3020)) * d
            canvas.drawCircle(
                x + sin(a) * v * age, y - cos(a) * v * age + 110f * d * age * age, 1.3f * d, plein
            )
        }
    }

    /** Le saut, [u] de 0 à 1 : il monte, se plie et replonge la tête la première. */
    private fun poisson(canvas: Canvas, o: Rond, u: Float, nuit: Boolean) {
        val gros = o.poisson == Poisson.GROS
        val haut = (if (gros) 19f else 14f) * d
        val dx = o.x1 - o.x0
        val dy = o.y1 - o.y0
        val x = o.x0 + dx * u
        val y = o.y0 + dy * u - 4f * haut * u * (1f - u)
        val long = (if (gros) 7.4f else 5.2f) * d
        canvas.save()
        canvas.translate(x, y)
        // Dans une rivière verticale, il saute quand même un peu de profil.
        val cote = if (dx < 0f) -1f else 1f
        val vx = if (abs(dx) < 7f * d) cote * 7f * d else dx
        canvas.rotate(Math.toDegrees(atan2((dy * .4f - 4f * haut * (1f - 2f * u)).toDouble(), vx.toDouble())).toFloat())
        if (cote < 0f) canvas.scale(1f, -1f)
        canvas.scale(long, long)
        plein.colorFilter = if (nuit) Nuit.filtre else null
        plein.color = if (gros) dosDuGros else dosDeTruite
        plein.alpha = 255
        val bat = sin(u * 22f) * .22f
        // Le corps, tête en avant, et la queue qui bat.
        forme.rewind()
        forme.moveTo(1f, 0f)
        forme.cubicTo(.6f, -.52f, -.35f, -.46f, -.78f, bat * .4f - .07f)
        forme.lineTo(-1.25f, bat - .4f); forme.lineTo(-1.1f, bat); forme.lineTo(-1.25f, bat + .4f)
        forme.lineTo(-.78f, bat * .4f + .07f)
        forme.cubicTo(-.35f, .44f, .6f, .46f, 1f, 0f)
        forme.close()
        canvas.drawPath(forme, plein)
        plein.color = ventre
        forme.rewind()
        forme.moveTo(.93f, .05f); forme.cubicTo(.5f, .1f, -.3f, .08f, -.74f, bat * .4f + .04f)
        forme.cubicTo(-.3f, .42f, .55f, .42f, .93f, .05f); forme.close()
        canvas.drawPath(forme, plein)
        plein.color = Color.parseColor("#22282B")
        canvas.drawCircle(.66f, -.09f, .09f, plein)
        // L'éclat d'argent, un instant, au plus haut.
        plein.colorFilter = null
        plein.color = clair(nuit)
        plein.alpha = (200 * sin(PI.toFloat() * u)).toInt()
        canvas.drawOval(-.3f, -.26f, .42f, -.1f, plein)
        canvas.restore()
        plein.alpha = 255
    }

    // ---- Sur la terre

    fun dessinerSurTerre(canvas: Canvas, carte: VueChemin) {
        for (b in bosquets) {
            plein.colorFilter = if (carte.nuit) Nuit.filtre else null
            for (f in b.frissons) {
                val t = b.age - f.retard
                if (t <= 0f || t > 1.1f) continue
                val force = (1f - t / 1.1f)
                val h = f.arbre
                val x = h.x + sin(t * 24f) * 2.6f * force * d
                val y = h.y - h.r * .15f + cos(t * 19f) * 1.2f * force * d
                val r = h.r * .66f
                plein.color = f.teinte
                plein.alpha = (175 * force * (t / .08f).coerceAtMost(1f)).toInt()
                canvas.drawOval(x - r * 1.15f, y - r * .9f, x + r * 1.15f, y + r * .9f, plein)
            }
            b.yeux?.let { yeux(canvas, it, b.age) }
        }
        plein.colorFilter = null
        for (v in veillees) if (v.edifice.aDesCloches) cloches(canvas, v) else fenetres(canvas, v)
        plein.alpha = 255
    }

    /** Deux yeux dans le noir, qui clignent deux fois et se referment. */
    private fun yeux(canvas: Canvas, h: VueChemin.Houppier, age: Float) {
        val t = age - .5f
        if (t <= 0f) return
        fun clin(a: Float) = (abs(t - a) / .1f).coerceIn(0f, 1f)
        val ouvert = (t / .2f).coerceIn(0f, 1f) * ((2.5f - t) / .2f).coerceIn(0f, 1f) * clin(.9f) * clin(1.25f)
        if (ouvert < .05f) return
        plein.colorFilter = null
        for (c in -1..1 step 2) {
            val x = h.x + c * 2.9f * d
            plein.color = doree
            plein.alpha = 50
            canvas.drawCircle(x, h.y, 4f * d, plein)
            plein.alpha = 255
            canvas.drawOval(x - 1.9f * d, h.y - 1.9f * d * ouvert, x + 1.9f * d, h.y + 1.9f * d * ouvert, plein)
            plein.color = Color.BLACK
            canvas.drawOval(x - .8f * d, h.y - d * ouvert, x + .8f * d, h.y + d * ouvert, plein)
        }
    }

    private fun fenetres(canvas: Canvas, v: Veillee) {
        val n = v.edifice.fenetres.size.coerceAtLeast(1)
        v.edifice.fenetres.forEachIndexed { k, f ->
            // Chacune à son heure, et dans le désordre, comme on rentre chez soi.
            val t = v.age - .9f * ((k * 7) % n) / n
            val e = (t / .12f).coerceIn(0f, 1f) * ((VEILLEE - .2f - v.age) / .5f).coerceIn(0f, 1f)
            if (e <= 0f) return@forEachIndexed
            val x = f.centerX() * d
            val y = f.centerY() * d
            plein.color = doree
            plein.alpha = (70 * e).toInt()
            canvas.drawCircle(x, y, 3.4f * d, plein)
            plein.alpha = (255 * e).toInt()
            canvas.drawRect((f.left - .25f) * d, (f.top - .25f) * d, (f.right + .25f) * d, (f.bottom + .25f) * d, plein)
        }
    }

    /** Les cloches : trois coups, dont les ondes s'ouvrent de part et d'autre des clochers. */
    private fun cloches(canvas: Canvas, v: Veillee) {
        v.edifice.clochers.forEachIndexed { k, (x, y) ->
            for (coup in 0 until 3) {
                val u = (v.age - coup * .8f - k * .22f) / 1f
                if (u <= 0f || u >= 1f) continue
                trait.color = bronze
                trait.alpha = (235 * (1f - u)).toInt()
                trait.strokeWidth = 1.5f * d
                val r = (5f + 13f * u) * d
                boite.set(x * d - r, y * d - r, x * d + r, y * d + r)
                canvas.drawArc(boite, -38f, 76f, false, trait)
                canvas.drawArc(boite, 142f, 76f, false, trait)
            }
        }
    }

    // ---- En l'air

    /** Le geai qui part de la cime : trois coups d'aile, et il file de biais, de plus en plus haut. */
    fun dessinerEnLAir(canvas: Canvas, carte: VueChemin, vent: Float) {
        for (o in oiseaux) {
            val u = o.age / VOL
            fun fx(t: Float) = o.x + (o.sens * (26f * t + 150f * t * t) + vent * 40f * t) * d
            fun fy(t: Float) = o.y - (60f * t + 120f * t * t - 14f * sin(t * 9f)) * d
            val x = fx(u)
            val y = fy(u)
            // Il s'efface derrière un nom ou un jalon, sans s'éteindre d'un coup.
            o.clarte += ((if (carte.poseSurLaCarte(x, y, 5f * d)) 0f else 1f) - o.clarte) * .25f
            val a = (o.clarte * ((1f - u) / .15f).coerceIn(0f, 1f) * 255).toInt()
            if (a < 8) continue
            val e = (4.6f + 3.4f * u) * d
            // Son ombre s'écarte de lui à mesure qu'il monte.
            plein.colorFilter = null
            plein.color = Color.BLACK
            plein.alpha = a / 8
            canvas.drawOval(
                x + 14f * u * d - e * .8f, y + (6f + 34f * u) * d - e * .5f,
                x + 14f * u * d + e * .8f, y + (6f + 34f * u) * d + e * .5f, plein
            )
            canvas.save()
            canvas.translate(x, y)
            canvas.rotate(Volants.cap(fx(u + .02f) - x, fy(u + .02f) - y))
            canvas.scale(e, e)
            geai(canvas, sin(o.age * 21f), a)
            canvas.restore()
        }
        plein.alpha = 255
    }

    /** Un geai vu d'en haut, le bec vers le haut ; [battement] de -1 à 1. */
    private fun geai(canvas: Canvas, battement: Float, alpha: Int) {
        val ouvre = .72f + .28f * battement
        for (c in -1..1 step 2) {
            plein.color = aile
            plein.alpha = alpha
            forme.rewind()
            forme.moveTo(c * .2f, -.45f)
            forme.quadTo(c * 1.1f * ouvre, -.75f, c * 1.75f * ouvre, -.05f)
            forme.quadTo(c * 1.2f * ouvre, .35f, c * .2f, .4f)
            forme.close()
            canvas.drawPath(forme, plein)
            // Le miroir bleu de l'aile, à quoi on le reconnaît.
            plein.color = miroir
            plein.alpha = alpha
            forme.rewind()
            forme.moveTo(c * .75f * ouvre, -.58f); forme.lineTo(c * 1.25f * ouvre, -.42f)
            forme.lineTo(c * 1.1f * ouvre, -.15f); forme.lineTo(c * .7f * ouvre, -.25f); forme.close()
            canvas.drawPath(forme, plein)
        }
        plein.color = aile
        plein.alpha = alpha
        forme.rewind()
        forme.moveTo(-.14f, .5f); forme.lineTo(-.32f, 1.45f); forme.lineTo(.32f, 1.45f); forme.lineTo(.14f, .5f); forme.close()
        canvas.drawPath(forme, plein)
        plein.color = plume
        plein.alpha = alpha
        canvas.drawOval(-.3f, -.8f, .3f, .8f, plein)
        canvas.drawCircle(0f, -.85f, .27f, plein)
    }

    companion object {
        private const val VIE_DU_ROND = 2.6f
        private const val SAUT = .85f
        private const val VIE_DU_FRISSON = 1.7f
        private const val VIE_DES_YEUX = 3.1f
        private const val VOL = 2.4f
        private const val VEILLEE = 4f
    }
}
