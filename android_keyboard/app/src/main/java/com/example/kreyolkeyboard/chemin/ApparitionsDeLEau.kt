package com.example.kreyolkeyboard.chemin

import android.graphics.Color
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/*
 * Ce qui paraît près de la péniche, du bateau et de la cascade. Le pied de
 * chaque dessin est en (0, 0), en dp ; [t] est l'âge, [f] le fondu.
 */

// ---- La péniche

/** Il sort sur le pont et salue à grands bras. */
internal fun Croquis.matelot(t: Float, f: Float) {
    val sorti = rampe(t, .2f, .8f)
    en(0f, 4f * (1f - sorti)) {
        fond(hex("#F5F3EC"), f); rond(-3f, -11f, 6f, 9f, 2f)
        plume(hex("#2F5D8C"), .9f, f); for (k in 0..2) ligne(-2.6f, -9f + k * 2.3f, 2.6f, -9f + k * 2.3f)
        fond(hex("#2B3F5C"), f); rect(-2.8f, -3.4f, 5.6f, 3.6f)
        val s = sin(t * 7f) * 22f
        plume(hex("#F5F3EC"), 1.8f, f)
        ligne(-2.6f, -10f, -6.4f, -6f)
        en(2.6f, -10f, s) { ligne(0f, 0f, 3.6f, -6f); fond(hex("#E9B98F"), f); ovale(4f, -6.8f, 1.3f, 1.3f) }
        fond(hex("#E9B98F"), f); ovale(0f, -13.6f, 2.7f, 2.9f)
        fond(hex("#8A5A2B"), f); ovale(0f, -12f, 2f, 1.5f)
        fond(hex("#E9B98F"), f); ovale(0f, -13f, 1.9f, 1.3f)
        fond(Color.BLACK, f); ovale(-1f, -13.8f, .35f, .4f); ovale(1f, -13.8f, .35f, .4f)
        fond(Color.WHITE, f); rond(-3.2f, -17.4f, 6.4f, 2.6f, 1.2f)
        fond(hex("#2F5D8C"), f); rect(-3f, -15.6f, 6f, .9f)
        fond(hex("#ED2939"), f); ovale(0f, -17.7f, .9f, .8f)
    }
}

/** On vit à bord : la lessive sèche entre deux mâts. */
internal fun Croquis.linge(t: Float, f: Float) {
    plume(hex("#6B4E33"), 1.4f, f); ligne(-17f, 0f, -17f, -19f); ligne(17f, 0f, 17f, -19f)
    plume(hex("#7A8690"), .7f, f); courbe(-17f, -18.4f, 0f, -14.6f, 17f, -18.4f)
    val v = sin(t * 3.2f)
    fun pend(k: Int): Float = -17.6f + 1.9f * (1f - abs(k - 2) / 2.4f)
    en(-12.4f, pend(0), v * 7f) { fond(hex("#ED2939"), f); rect(-2.4f, 0f, 4.8f, 6f); rect(-4f, 0f, 8f, 2.2f) }
    en(-6f, pend(1), v * 5f) { fond(hex("#FFFFFF"), f); rect(-2.6f, 0f, 5.2f, 3f); fond(hex("#F48FB1"), f); for (k in 0..2) ovale(-1.6f + k * 1.6f, 1.4f, .5f, .5f) }
    en(0f, pend(2), v * 8f) { fond(hex("#00A1DE"), f); rect(-2.4f, 0f, 2f, 7.4f); rect(.4f, 0f, 2f, 7.4f); rect(-2.4f, 0f, 4.8f, 2f) }
    en(6f, pend(3), v * 10f) { fond(hex("#F7C948"), f); rect(-1f, 0f, 2f, 4f); rond(-1f, 3f, 3.6f, 2f, 1f) }
    en(9.4f, pend(3), v * 9f) { fond(hex("#F7C948"), f); rect(-1f, 0f, 2f, 4f); rond(-1f, 3f, 3.6f, 2f, 1f) }
    en(13.4f, pend(4), v * 6f) { fond(hex("#7CB342"), f); rect(-2f, 0f, 4f, 5.4f); rect(-3.4f, 0f, 6.8f, 1.9f) }
}

internal fun Croquis.mouettes(t: Float, f: Float) {
    for (k in 0 until 5) {
        val a = t * (.8f + .1f * k) + k * 1.3f
        val px = cos(a) * (22f + 5f * (k % 3)); val py = -24f + sin(a) * 11f - 4f * (k % 2)
        val b = sin(t * 6f + k * 2f)
        // Blanche, cernée : sur l'eau comme sur l'herbe elle se détache.
        oiseau(px, py, 1.5f, b, hex("#5E7482"), f); trait.strokeWidth = 2.6f; c.drawPath(forme, trait)
        plume(Color.WHITE, 1.5f, f); c.drawPath(forme, trait)
        fond(Color.WHITE, f); ovale(px, py + .3f, 1.1f, 2f)
        fond(hex("#F2A52B"), f); ovale(px, py - 1.9f, .5f, .7f)
    }
}

/** Une vraie vague, qui enfle, se recourbe et s'effondre. */
internal fun Croquis.vague(t: Float, f: Float) {
    val h = 15f * sin(rampe(t, .2f, 3.6f) * PI.toFloat())
    val px = -14f + 9f * t
    fond(hex("#3E86B4"), f)
    forme.rewind(); forme.moveTo(px - 18f, 3f)
    forme.cubicTo(px - 8f, 2f, px - 6f, -h, px + 3f, -h)
    forme.cubicTo(px + 9f, -h, px + 10f, -h * .5f, px + 6.5f, -h * .42f)
    forme.cubicTo(px + 6f, -h * .7f, px + 1f, -h * .6f, px + 4f, 3f); forme.close()
    c.drawPath(forme, plein)
    plume(Color.WHITE, 1.6f, f)
    forme.rewind(); forme.moveTo(px - 9f, -h * .4f); forme.cubicTo(px - 6f, -h * .8f, px - 3f, -h, px + 3f, -h); forme.cubicTo(px + 9f, -h, px + 10f, -h * .5f, px + 6.5f, -h * .42f)
    c.drawPath(forme, trait)
    for (k in 0 until 9) { fond(Color.WHITE, f * .9f); ovale(px + 7f + 4f * tirer(k, 41) - 2f, -h * .42f + (t * 8f + k * 2f) % 7f, .9f, .9f) }
    plume(Color.WHITE, 1f, f * .8f); ligne(px - 16f, 3f, px + 10f, 3f)
}

/** Dans la Moselle ! Le dos, le jet, puis la queue. */
internal fun Croquis.baleine(t: Float, f: Float) {
    val dos = sin(rampe(t, .2f, 4.4f) * PI.toFloat())
    val queue = sin(rampe(t, 4.2f, 7f) * PI.toFloat())
    c.save(); c.clipRect(-40f, -60f, 40f, 2f)
    en(-3f, 12f - 13f * dos) {
        fond(hex("#3F5F7A"), f)
        forme.rewind(); forme.moveTo(-19f, 4f); forme.cubicTo(-17f, -9f, 4f, -13f, 15f, -6f); forme.cubicTo(20f, -3f, 20f, 3f, 18f, 6f); forme.close(); c.drawPath(forme, plein)
        fond(hex("#DCE7EC"), f); forme.rewind(); forme.moveTo(2f, 6f); forme.cubicTo(8f, .6f, 15f, 1f, 19f, 1f); forme.lineTo(18f, 6f); forme.close(); c.drawPath(forme, plein)
        fond(Color.WHITE, f); ovale(11.6f, -2f, 1.3f, 1.3f); fond(Color.BLACK, f); ovale(11.9f, -1.9f, .7f, .7f)
    }
    if (dos > .5f && t > 1f && t < 3.6f) for (k in 0 until 16) {
        val u = (t * 1.5f + k / 16f) % 1f; val cote = if (k % 2 == 0) 1f else -1f
        fond(hex("#8EC5E2"), 1.2f * (1f - u)); ovale(3f + cote * 9f * u * (.4f + .6f * tirer(k, 42)), -13f - 15f * u + 17f * u * u, 1.3f, 1.6f)
    }
    if (queue > 0f) en(-6f, 14f - 16f * queue, sin(t * 4f) * 7f) {
        fond(hex("#3F5F7A"), f)
        forme.rewind(); forme.moveTo(-2f, 6f); forme.lineTo(-1.2f, -7f); forme.cubicTo(-4f, -12f, -10f, -12f, -12f, -14f); forme.cubicTo(-8f, -17f, -2f, -15f, 0f, -11f)
        forme.cubicTo(2f, -15f, 8f, -17f, 12f, -14f); forme.cubicTo(10f, -12f, 4f, -12f, 1.2f, -7f); forme.lineTo(2f, 6f); forme.close(); c.drawPath(forme, plein)
    }
    c.restore()
    plume(Color.WHITE, 1.1f, f * .9f); for (k in 0..1) ligne(-20f + k * 4f, 2f + k * 2.4f, 18f - k * 5f, 2f + k * 2.4f)
}

/** Le grand pavois : la péniche le garde pour de bon. */
internal fun Croquis.fanion(t: Float) {
    plume(hex("#5E4327"), 1f); ligne(0f, 0f, 0f, -15f)
    fond(hex("#F7C948")); ovale(0f, -15.4f, 1f, 1f)
    val v = sin(t * 3f)
    val b = intArrayOf(hex("#ED2939"), Color.WHITE, hex("#00A1DE"))
    for (k in 0..2) {
        fond(b[k]); forme.rewind(); val y = -14.6f + k * 2.3f
        forme.moveTo(0f, y); forme.cubicTo(3f, y - 1.4f * v, 6f, y + 1.4f * v, 10f, y - .7f * v)
        forme.lineTo(10f, y + 2.4f - .7f * v); forme.cubicTo(6f, y + 2.4f + 1.4f * v, 3f, y + 2.4f - 1.4f * v, 0f, y + 2.4f); forme.close(); c.drawPath(forme, plein)
    }
}

// ---- Le bateau

/** Ça mord : la canne plie, et la truite finit par sortir. */
internal fun Croquis.pecheur(t: Float, f: Float) {
    fond(hex("#4C6B45"), f); rond(-3f, -9f, 6f, 9f, 2f)
    fond(hex("#E9B98F"), f); ovale(0f, -11.6f, 2.5f, 2.6f)
    fond(hex("#D9B25F"), f); ovale(0f, -13.2f, 5f, 1.3f); rond(-2.7f, -16f, 5.4f, 3f, 1.4f)
    val plie = .35f + .65f * rampe(t, 1f, 1.6f) * (1f - rampe(t, 3.2f, 3.6f))
    val bx = 15f; val by = -19f + 9f * plie + sin(t * 18f) * .7f * plie
    plume(hex("#8A5A2B"), 1.1f, f); courbe(2f, -6f, 9f, -19f, bx, by)
    val sortie = rampe(t, 3.2f, 3.9f)
    val fy = by + 17f - 7f * sortie
    plume(hex("#55626B"), .5f, f); ligne(bx, by, bx, fy)
    if (sortie > 0f) en(bx, fy, 75f + sin(t * 17f) * 20f) {
        fond(hex("#7C7A4E"), f); ovale(4.4f, 0f, 4.4f, 1.9f); poly(8f, 0f, 11.4f, -2.2f, 11.4f, 2.2f)
        fond(hex("#F2B5A0"), f); ovale(4.6f, .5f, 3f, .6f); fond(Color.BLACK, f); ovale(1.6f, -.5f, .4f, .4f)
    } else { fond(hex("#ED2939"), f); ovale(bx, fy, 1.2f, 1.2f) }
    gerbe(bx, by + 17f, t - 3.2f, 24f)
}

/** Une bouteille à la mer ; le papier en sort et se déroule. */
internal fun Croquis.bouteille(t: Float, f: Float) {
    val px = -14f + 14f * rampe(t, 0f, 2.2f)
    plume(Color.WHITE, .9f, f * .8f); ligne(px - 8f, 2.4f, px + 8f, 2.4f)
    en(px, sin(t * 2.4f) * 1.2f, -24f + sin(t * 1.9f) * 8f) {
        fond(hex("#4E9A6B"), f * .85f); rond(-7f, -2.8f, 10f, 5.6f, 2.2f); rect(2f, -1.3f, 5f, 2.6f)
        fond(hex("#F6ECCB"), f * (1f - rampe(t, 2.4f, 2.8f))); rond(-5.6f, -1.3f, 7f, 2.6f, 1f)
        fond(hex("#B98A52"), f); rect(6.4f, -1.1f, 2f, 2.2f)
        plume(Color.WHITE, .7f, f * .7f); ligne(-5f, -1.7f, 0f, -1.7f)
    }
    val o = rampe(t, 2.4f, 3.3f)
    if (o > 0f) en(px, -8f - 9f * o) {
        fond(hex("#F6ECCB"), f); rect(-8f * o, -6f, 16f * o, 11f)
        fond(hex("#E2D2A2"), f); rond(-8f * o - 1f, -6.6f, 2f, 12.2f, 1f); rond(8f * o - 1f, -6.6f, 2f, 12.2f, 1f)
        if (o >= 1f) {
            plume(hex("#8C6B4A"), .8f, f); for (k in 0..4) ligne(-6f + k * 2.2f, 2f - 1.3f * (k % 2), -5f + k * 2.2f, 1.6f - 1.3f * (k % 2))
            plume(hex("#D32F2F"), 1.2f, f); ligne(4.2f, -2.6f, 6.6f, -.4f); ligne(6.6f, -2.6f, 4.2f, -.4f)
        }
    }
}

internal fun Croquis.bouee(t: Float) {
    // Accrochée au flanc : au milieu, elle cacherait le bateau.
    en(5f, 3f + sin(t * 1.6f) * .3f, e = .55f) {
        plume(Color.WHITE, 2.6f); boite.set(-4f, -4f, 4f, 4f); c.drawOval(boite, trait)
        plume(hex("#ED2939"), 2.6f); trait.strokeCap = android.graphics.Paint.Cap.BUTT
        for (k in 0..3) c.drawArc(boite, k * 90f - 18f, 36f, false, trait)
        trait.strokeCap = android.graphics.Paint.Cap.ROUND
        plume(hex("#8C7A55"), .5f); boite.set(-5.8f, -5.8f, 5.8f, 5.8f); c.drawOval(boite, trait)
    }
}

/** La voile se hisse, et le vent la gonfle. */
internal fun Croquis.voile(t: Float, f: Float) {
    val h = 24f * rampe(t, .3f, 1.7f); val g = 7f * rampe(t, 1.5f, 2.3f) + sin(t * 4f) * .8f
    plume(hex("#6B4E33"), 1.3f, f); ligne(0f, 0f, 0f, -27f)
    fond(hex("#FFFDF5"), f); forme.rewind(); forme.moveTo(.8f, -1.6f); forme.lineTo(.8f, -1.6f - h); forme.quadTo(4f + g, -h * .55f, 12f, -1.6f); forme.close(); c.drawPath(forme, plein)
    plume(hex("#B9B09A"), .6f, f); c.drawPath(forme, trait)
    c.save(); c.clipPath(forme); fond(hex("#ED2939"), f); rect(0f, -h * .55f, 20f, 3f); fond(hex("#00A1DE"), f); rect(0f, -h * .55f + 5f, 20f, 3f); c.restore()
    fond(hex("#F3EAD3"), f); forme.rewind(); forme.moveTo(-.8f, -3f); forme.lineTo(-.8f, -1.6f - h * .82f); forme.quadTo(-2f + g * .4f, -h * .4f, -8f, -3f); forme.close(); c.drawPath(forme, plein)
}

/** Il sort du lac, regarde autour de lui, sourit, et replonge. */
internal fun Croquis.monstre(t: Float, f: Float) {
    val s = rampe(t, .3f, 1.6f) * (1f - rampe(t, 6.2f, 7.3f)); val g = sin(t * 1.3f) * 3f
    c.save(); c.clipRect(-50f, -60f, 50f, 2f)
    fond(hex("#4F8F5B"), f)
    for (k in 0..2) { val o = sin(t * 2f - k) * 1.5f; ovale(-9f - k * 9f, 7f - 8f * s + o + k * 1.2f, 5f - k * .7f, 7f - k) }
    en(0f, 32f * (1f - s)) {
        plume(hex("#4F8F5B"), 6f, f); forme.rewind(); forme.moveTo(0f, 6f); forme.cubicTo(8f, -6f, -5f, -14f, 3f + g, -24f); c.drawPath(forme, trait)
        fond(hex("#35693F"), f); for (k in 0..3) poly(-3.4f + k * .1f, -2f - k * 5f, -6.6f, -4.4f - k * 5f, -3f, -6f - k * 5f)
        en(3f + g, -25f) {
            fond(hex("#4F8F5B"), f); ovale(2.6f, 0f, 7f, 4.4f); ovale(-1f, -3.4f, 3.4f, 3.2f)
            poly(-3.4f, -5f, -3.8f, -10f, -1f, -6.4f); poly(0f, -6f, 1.2f, -10.4f, 2.2f, -5.4f)
            fond(Color.WHITE, f); ovale(.4f, -3.4f, 1.9f, 2f); fond(Color.BLACK, f); ovale(.9f + g * .2f, -3.2f, .9f, if (t % 2.3f < .14f) .2f else 1.1f)
            plume(hex("#24482C"), .9f, f); courbe(2f, 1.8f, 6f, 3.4f, 8.6f, .6f)
            fond(hex("#24482C"), f); ovale(8f, -1.6f, .5f, .5f)
            fond(hex("#F48FB1"), f * .7f); ovale(3.4f, .6f, 1.3f, .9f)
        }
    }
    c.restore()
    plume(Color.WHITE, 1.1f, f * .9f); for (k in 0..2) ligne(-9f - k * 9f - 6f, 2f, -9f - k * 9f + 5f, 2f); ligne(-5f, 2f, 7f, 2f)
}

// ---- La cascade

/** Un gros caillou dévale et fait plouf ; l'eau retombe de haut. */
internal fun Croquis.pierre(t: Float, f: Float) {
    val u = rampe(t, .3f, 1.3f)
    if (u < 1f) en(-15f + 15f * u, -34f + 36f * u * u - 6f * sin(u * PI.toFloat() * 3f).coerceAtLeast(0f) * (1f - u), u * 500f) {
        fond(hex("#6F7478"), f); poly(-6f, -2f, -3f, -6f, 3f, -5.4f, 6.4f, -.6f, 4f, 5f, -3f, 5.4f)
        fond(hex("#989DA0"), f); poly(-4f, -2f, -2f, -4.6f, 2.4f, -4f, 1f, -1f)
    }
    gerbe(0f, 2f, t - 1.3f, 46f); gerbe(0f, 2f, t - 1.5f, 30f); gerbe(0f, 2f, t - 1.9f, 15f)
    for (k in 0..2) { val r = (t - 1.6f - k * .4f) / 1.8f; if (r > 0f && r < 1f) { plume(Color.WHITE, 1.1f, 1f - r); boite.set(-22f * r, -8f * r + 2f, 22f * r, 8f * r + 2f); c.drawOval(boite, trait) } }
}

/** Derrière le rideau d'eau, un coffre ; il s'ouvre. */
internal fun Croquis.tresor(t: Float, f: Float) {
    val o = rampe(t, 1.2f, 1.8f)
    if (o > 0f) for (k in 0 until 9) {
        val a = -PI.toFloat() * (k + .5f) / 9f
        fond(hex("#FFE082"), .3f * o * f * (.7f + .3f * sin(t * 5f + k)))
        poly(0f, -8f, cos(a - .1f) * 27f, -8f + sin(a - .1f) * 27f, cos(a + .1f) * 27f, -8f + sin(a + .1f) * 27f)
    }
    fond(hex("#FFC531"), f); if (o > 0f) for (k in 0 until 9) ovale(-6f + k * 1.5f, -8.4f - 1.5f * sin(k / 8f * PI.toFloat()) - .5f * (k % 2), 1.7f, 1.3f)
    if (o > .5f) { fond(hex("#E5395A"), f); poly(-2.4f, -11f, 0f, -13f, 2.4f, -11f, 0f, -8f); fond(Color.WHITE, f * .8f); poly(-1.2f, -11f, 0f, -12f, .2f, -10.6f) }
    fond(hex("#8A5A2B"), f); rect(-8.6f, -8f, 17.2f, 8f)
    en(0f, -8f) {
        // Le couvercle bascule : ouvert, on n'en voit plus que la tranche.
        fond(hex("#9C6A36"), f); c.scale(1f, 1f - .8f * o)
        if (o < 1f) { boite.set(-8.6f, -5.6f, 8.6f, 5.6f); c.drawArc(boite, 180f, 180f, true, plein) }
    }
    fond(hex("#E0B040"), f); rect(-8.6f, -8.6f, 17.2f, 1.5f); rect(-6f, -8f, 1.6f, 8f); rect(4.4f, -8f, 1.6f, 8f)
    rond(-1.6f, -8f, 3.2f, 3.8f, .8f); fond(hex("#3B2A17"), f); ovale(0f, -6.2f, .6f, .9f)
}

/** Elle s'est installée sur une pierre : elle y reste, gonfle et cligne. */
internal fun Croquis.grenouille(t: Float) {
    fond(hex("#8B9094")); ovale(0f, .6f, 7f, 2.4f); fond(hex("#A9AEB1")); ovale(-1f, 0f, 5f, 1.4f)
    // De temps en temps, un bond.
    val u = (t % 6f - 4.6f) / .8f; val h = if (u in 0f..1f) 9f * 4f * u * (1f - u) else 0f
    en(0f, -h) {
        fond(hex("#4E8F3A")); ovale(-4.2f, -1.6f, 2.4f, 1.9f); ovale(4.2f, -1.6f, 2.4f, 1.9f)
        fond(hex("#66AE4B")); ovale(0f, -3.2f, 4.4f, 3.4f); ovale(-2.2f, -6.4f, 1.7f, 1.7f); ovale(2.2f, -6.4f, 1.7f, 1.7f)
        fond(hex("#E6F2C4")); ovale(0f, -1.7f, 2.8f + .5f * sin(t * 5f), 1.9f)
        fond(Color.WHITE); ovale(-2.2f, -6.6f, 1.1f, 1.1f); ovale(2.2f, -6.6f, 1.1f, 1.1f)
        fond(Color.BLACK); val o = if (t % 3.1f < .13f) .12f else .65f; ovale(-2.2f, -6.6f, .6f, o); ovale(2.2f, -6.6f, .6f, o)
        plume(hex("#2F5E22"), .6f); courbe(-2.6f, -4.2f, 0f, -2.8f, 2.6f, -4.2f)
    }
}

/** Le gel descend en pointes, qui s'allongent et tintent. */
internal fun Croquis.stalactites(t: Float, f: Float) {
    for (k in 0 until 9) {
        val px = -16f + k * 4f; val l = (8f + 13f * tirer(k, 43)) * rampe(t, .1f * k, 1.6f + .1f * k)
        fond(hex("#7FB4D4"), f); poly(px - 2.3f, -22f, px + 2.3f, -22f, px + .2f, -21.6f + l)
        fond(hex("#E3F4FC"), f); poly(px - 1.5f, -22f, px + .8f, -22f, px, -23.4f + l)
    }
    fond(hex("#F4FBFF"), f); rond(-19f, -25f, 38f, 4f, 2f)
    for (k in 0 until 4) { val e = sin((t * .9f + k * .25f) % 1f * PI.toFloat()); val x = -14f + k * 9f; plume(Color.WHITE, 1f, e * f); ligne(x - 3f * e, -14f, x + 3f * e, -14f); ligne(x, -14f - 3f * e, x, -14f + 3f * e) }
}

internal fun Croquis.arcEnCiel(t: Float, f: Float) {
    val b = intArrayOf(hex("#E4574C"), hex("#F29B38"), hex("#F4D84E"), hex("#62B567"), hex("#4F97D1"), hex("#8A6BBE"))
    val a = 180f * rampe(t, .2f, 1.8f)
    trait.strokeCap = android.graphics.Paint.Cap.BUTT
    for (k in b.indices) { val r = 28f - k * 2.4f; plume(b[k], 2.6f, f * .92f); boite.set(-r, -r + 2f, r, r + 2f); c.drawArc(boite, 180f, a, false, trait) }
    trait.strokeCap = android.graphics.Paint.Cap.ROUND
}

internal fun Croquis.brouillard(t: Float, f: Float) {
    for (k in 0 until 13) {
        val px = -24f + 48f * tirer(k, 44) + sin(t * .7f + k) * 7f; val py = -22f + 25f * tirer(k, 45)
        fond(hex("#EEF2F4"), f * .34f); ovale(px, py, 15f, 6f)
        fond(Color.WHITE, f * .26f); ovale(px + 3f, py - 1f, 9f, 3.6f)
    }
}

/** Un rocher gris ; une lueur ; et c'était un prince. */
internal fun Croquis.prince(t: Float, f: Float) {
    val m = rampe(t, 2.2f, 3f)
    if (m < 1f) {
        val s = if (t > 1.2f) sin(t * 38f) * .7f else 0f
        fond(hex("#777C80"), f * (1f - m)); poly(-7f + s, 0f, -8f + s, -9f, -4f + s, -18f, 3f + s, -19f, 7f + s, -11f, 7.6f + s, 0f)
        fond(hex("#9DA2A5"), f * (1f - m)); poly(-4f + s, -9f, -2f + s, -15f, 2f + s, -16f, 3f + s, -8f)
    }
    if (m > 0f) {
        fond(hex("#8E2B4A"), f * m); poly(-3f, -13f, 3f, -13f, 7f, 0f, -7f, 0f)
        fond(hex("#2F5D8C"), f * m); rond(-3f, -13f, 6f, 10f, 1.6f)
        fond(hex("#F7C948"), f * m); rect(-3f, -7f, 6f, 1.1f)
        plume(hex("#2B3F5C"), 1.9f, f * m); ligne(-1.4f, -3f, -1.4f, 0f); ligne(1.4f, -3f, 1.4f, 0f)
        fond(hex("#8A5A2B"), f * m); ovale(0f, -16.4f, 3.2f, 3.2f); fond(hex("#F0C7A0"), f * m); ovale(0f, -15.8f, 2.6f, 2.7f)
        fond(Color.BLACK, f * m); ovale(-1f, -16f, .4f, .5f); ovale(1f, -16f, .4f, .5f)
        plume(hex("#A04040"), .5f, f * m); courbe(-1f, -14.6f, 0f, -14f, 1f, -14.6f)
        fond(hex("#FFC531"), f * m); poly(-3f, -18f, -3.6f, -22.4f, -1.5f, -20.4f, 0f, -23.4f, 1.5f, -20.4f, 3.6f, -22.4f, 3f, -18f)
        plume(hex("#2F5D8C"), 1.5f, f * m); val b = 6f * rampe(t, 3.6f, 4f); ligne(2.8f, -12f, 6.4f, -8f - b)
    }
    if (t > 1.8f) for (k in 0 until 12) {
        val u = (t - 1.8f) / 1.8f; if (u >= 1f) break
        val a = k * PI.toFloat() / 6f + u * 2f; val e = sin(u * PI.toFloat())
        plume(hex("#FFD34E"), 1.5f, e); val r = 6f + 15f * u; ligne(cos(a) * r, -10f + sin(a) * r, cos(a) * (r + 4f), -10f + sin(a) * (r + 4f))
    }
}
