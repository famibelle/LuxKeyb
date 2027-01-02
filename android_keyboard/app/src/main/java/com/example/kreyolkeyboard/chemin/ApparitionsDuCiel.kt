package com.example.kreyolkeyboard.chemin

import android.graphics.Color
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/* Ce qui paraît près de la buse, du martin-pêcheur, de la demoiselle et du machaon. */

// ---- La buse

/** Deux oreilles derrière la haie ; il a vu la buse, et il file. */
internal fun Croquis.lievre(t: Float, f: Float) {
    val fuite = rampe(t, 3.2f, 4.6f); val leve = rampe(t, .4f, 1f)
    val saut = abs(sin(fuite * PI.toFloat() * 3f)) * 7f
    en(34f * fuite, 9f - 7f * leve - saut) {
        fond(hex("#A9825A"), f); ovale(0f, -4f, if (fuite > 0f) 5.6f else 3.6f, 3.4f); ovale(2.6f, -9f, 2.6f, 2.4f)
        val o = if (fuite > 0f) -40f else sin(t * 4f) * 7f
        for (k in 0..1) en(1.6f + k * 1.8f, -10.6f, o + k * 9f) { fond(hex("#A9825A"), f); ovale(0f, -4f, 1.2f, 4.2f); fond(hex("#F0C7B4"), f); ovale(0f, -4f, .6f, 3.2f) }
        fond(Color.BLACK, f); ovale(3.6f, -9.4f, .55f, .6f); fond(Color.WHITE, f); ovale(-4.4f, -4.6f, 1.6f, 1.5f); ovale(4.6f, -8f, .9f, .8f)
    }
    for (k in 0 until 7) { fond(if (k % 2 == 0) hex("#4E7A38") else hex("#5E8F45"), f); ovale(-12f + k * 3.6f, 6.6f - 1.4f * (k % 3), 4f, 4.2f) }
}

/** L'avion écrit dans le ciel : « Moien ». */
internal fun Croquis.avion(t: Float, f: Float) {
    val u = t / 7f; val px = -46f + 100f * u; val py = -26f - 6f * sin(u * 5f)
    plume(Color.WHITE, 2.6f, f * .5f); ligne(px - 64f, py + 1f, px - 48f, py)
    fond(hex("#FFF8E4"), f); forme.rewind()
    for (k in 0..8) { val x = px - 15f - k * 4f; val y = py - 4.4f + sin(t * 5f - k * .7f) * 1.3f; if (k == 0) forme.moveTo(x, y) else forme.lineTo(x, y) }
    for (k in 8 downTo 0) { val x = px - 15f - k * 4f; forme.lineTo(x, py + 4.4f + sin(t * 5f - k * .7f) * 1.3f) }
    forme.close(); c.drawPath(forme, plein); plume(hex("#37404A"), .5f, f); c.drawPath(forme, trait); ligne(px - 9f, py, px - 15f, py)
    plein.textSize = 7.4f; plein.isFakeBoldText = true; plein.textAlign = android.graphics.Paint.Align.CENTER
    fond(hex("#C62828"), f); c.drawText("MOIEN", px - 31f, py + 2.6f + sin(t * 5f - 3f) * 1f, plein)
    en(px, py, -4f) {
        fond(hex("#ED2939"), f); ovale(0f, 0f, 9f, 2.7f); poly(-8.4f, -.6f, -11f, -6f, -6.4f, -2f); fond(hex("#B71C1C"), f); poly(-2.6f, .6f, 3f, .6f, .4f, 5.6f, -3.4f, 5.6f); poly(-2f, -2.4f, 3f, -2.4f, 1f, -5f, -2.4f, -5f)
        fond(hex("#DDF0F8"), f); ovale(4f, -1.4f, 2f, 1.2f); plume(hex("#37404A"), .9f, f * .7f); val h = 4f * sin(t * 40f); ligne(9.4f, -h, 9.4f, h)
    }
}

/** Le nuage prend des formes : un nuage, un mouton, un cœur. */
internal fun Croquis.nuage(t: Float, f: Float) {
    en(-10f + 4f * t, -26f) {
        for (couche in 0..1) {
            fond(if (couche == 0) hex("#9DB2C2") else Color.WHITE, f); val d = if (couche == 0) .9f else 0f
            ovale(-10f, 1f, 8f + d, 5.6f + d); ovale(0f, -3.6f, 9f + d, 8f + d); ovale(10f, 0f, 8f + d, 6f + d); ovale(1f, 2.6f, 13f + d, 4.4f + d)
        }
        // Il ferme les yeux et souffle.
        plume(hex("#7C93A5"), .9f, f); val s = rampe(t, 1.6f, 2f) * (1f - rampe(t, 4f, 4.4f))
        courbe(-3.4f, -3f, -2f, -1.6f - .8f * s, -.6f, -3f); courbe(3.4f, -3f, 4.8f, -1.6f - .8f * s, 6.2f, -3f)
        fond(hex("#F7B6C6"), f * .8f); ovale(-4f, 0f, 1.7f, 1f); ovale(7f, 0f, 1.7f, 1f); fond(hex("#7C93A5"), f); ovale(1.6f, .6f, .9f + .5f * s, .6f + 1f * s)
        if (s > 0f) for (k in 0..2) { val u = (t * 1.2f + k / 3f) % 1f; plume(Color.WHITE, 1.2f, s * f * (1f - u)); courbe(4f + 20f * u, 3f + k * 2f, 9f + 20f * u, 1f + k * 2f, 14f + 20f * u, 4f + k * 2f) }
    }
}

/** La buse n'est plus seule : il fait un grand tour et crache son feu. */
internal fun Croquis.dragon(t: Float, f: Float) {
    val u = t / 8f; val px = -38f + 76f * u; val py = -24f + 12f * cos(u * 2f * PI.toFloat()); val b = sin(t * 5.6f)
    en(px, py, 10f * sin(u * 6f)) {
        plume(hex("#3C8C5A"), 3.4f, f); forme.rewind(); forme.moveTo(-7f, 1f); forme.cubicTo(-14f, 6f, -18f, -4f, -25f, 1f + 2f * b); c.drawPath(forme, trait)
        fond(hex("#C8452E"), f); poly(-24f, -1f + 2f * b, -30f, 1.6f + 2f * b, -24f, 4f + 2f * b)
        fond(hex("#8E2F22"), f); poly(-4f, -2f, -11f, -14f - 7f * b, -2f, -11f - 6f * b, 3f, -13f - 6f * b, 5f, -2f)
        fond(hex("#3C8C5A"), f); ovale(0f, 0f, 9f, 4.6f); plume(hex("#3C8C5A"), 4f, f); courbe(6f, -1f, 11f, -3f, 12f, -8f)
        fond(hex("#F0D78A"), f); ovale(1f, 2f, 6.4f, 2.4f); fond(hex("#3C8C5A"), f); ovale(-4f, 4.4f, 1.6f, 2.2f); ovale(4.4f, 4.4f, 1.6f, 2.2f)
        ovale(13.6f, -9f, 4.6f, 3.2f); ovale(17f, -8.2f, 2.8f, 2f); fond(hex("#F0D78A"), f); poly(10.4f, -11f, 7.4f, -15.6f, 12.4f, -12f); poly(12.6f, -11.6f, 11.4f, -16.4f, 14.6f, -12f)
        fond(Color.WHITE, f); ovale(14.6f, -10f, 1.2f, 1.2f); fond(Color.BLACK, f); ovale(15f, -9.9f, .6f, .8f)
        fond(hex("#C8452E"), f); for (k in 0..3) poly(-6f + k * 3.4f, -3.6f, -4.6f + k * 3.4f, -7f, -3f + k * 3.4f, -3.8f)
        fond(hex("#C8452E"), f); poly(-4f, -2f, -14f, -10f - 9f * b, -5f, -8f - 7f * b, 0f, -11f - 8f * b, 3f, -2f)
        val feu = sin(rampe(t % 2.7f, 1.1f, 2.3f) * PI.toFloat())
        if (feu > 0f) { plein.colorFilter = null; for (k in 0 until 9) { val v = (t * 2f + k / 9f) % 1f; fond(if (v < .35f) hex("#FFE27A") else if (v < .7f) hex("#FF9A1F") else hex("#E4472B"), f * feu * (1f - v * .7f)); ovale(20f + 18f * v, -7f + 3f * v + 4f * (tirer(k, 71) - .5f) * v, 1.4f + 3f * v, 1.2f + 2.4f * v) } }
    }
}

/** Elle est tombée du ciel ; qui la ramasse ? */
internal fun Croquis.penne(t: Float) {
    en(0f, 0f, -38f + 5f * sin(t * 1.3f)) {
        fond(hex("#8C6B4A")); forme.rewind(); forme.moveTo(0f, 0f); forme.cubicTo(-5f, -5f, -4f, -12f, 0f, -16f); forme.cubicTo(4f, -12f, 4f, -5f, 0f, 0f); c.drawPath(forme, plein)
        fond(hex("#E9DCC4")); for (k in 0..2) poly(-3f, -5f - k * 3.3f, 3f, -5.8f - k * 3.3f, 2.8f, -7f - k * 3.3f, -3f, -6.2f - k * 3.3f)
        plume(hex("#4A3526"), .7f); ligne(0f, 3.4f, 0f, -15f)
    }
}

// ---- Le martin-pêcheur

private fun Croquis.petitBleu(f: Float, bec: Boolean) {
    fond(hex("#E2813A"), f); ovale(0f, 0f, 3.6f, 2.6f); fond(hex("#1E88C7"), f); ovale(-1f, -1.2f, 3.8f, 2f); ovale(3.4f, -2.6f, 2.4f, 2f); poly(-4f, -1.6f, -8f, -.4f, -4f, .6f)
    fond(Color.WHITE, f); ovale(2.8f, -1.2f, 1f, .7f); fond(Color.BLACK, f); ovale(4.2f, -3f, .45f, .45f); if (bec) poly(5.4f, -3.2f, 11f, -2f, 5.4f, -1.8f)
}

/** Il pique, l'eau se referme, et il ressort avec le poisson. */
internal fun Croquis.plongeon(t: Float, f: Float) {
    val descend = rampe(t, .3f, .9f); val remonte = rampe(t, 1.9f, 3.1f)
    if (t < .9f) en(-16f + 16f * descend, -30f + 32f * descend * descend, 40f + 42f * descend, 1.3f) { petitBleu(f, true) }
    gerbe(0f, 2f, t - .9f, 30f); gerbe(0f, 2f, t - 1.9f, 22f)
    if (t > 1.9f) en(17f * remonte, 2f - 24f * remonte, -40f * (1f - remonte), 1.3f) {
        petitBleu(f, true); fond(hex("#9DB2C2"), f); en(10.6f, -2f, 90f + sin(t * 20f) * 16f) { ovale(0f, 0f, 3.6f, 1.4f); poly(3f, 0f, 5.6f, -1.6f, 5.6f, 1.6f) }
        // Il se pose, et l'avale.
        val b = sin(t * 22f) * (1f - rampe(t, 3.1f, 3.4f)); fond(hex("#1568A0"), f); poly(-2f, -2f, -4f, -2f - 7f * b, 1.6f, -2f)
    }
    for (k in 0..1) { val r = (t - 1.1f - k * .5f) / 1.6f; if (r > 0f && r < 1f) { plume(Color.WHITE, 1f, 1f - r); boite.set(-17f * r, 2f - 5f * r, 17f * r, 2f + 5f * r); c.drawOval(boite, trait) } }
}

/** Personne ne sait d'où elles viennent. */
internal fun Croquis.bulles(t: Float, f: Float) {
    for (k in 0 until 11) {
        val u = (t - k * .32f) / 2.9f; if (u <= 0f || u >= 1f) continue
        val r = 2.4f + 3.4f * tirer(k, 72); val px = -15f + 30f * tirer(k, 73) + sin(t * 2f + k) * 3f; val py = 4f - 44f * u
        if (u > .93f) { plume(hex("#7FB6D6"), .9f, f); for (q in 0..5) { val a = q * PI.toFloat() / 3f; ligne(px + cos(a) * r, py + sin(a) * r, px + cos(a) * (r + 2f), py + sin(a) * (r + 2f)) }; continue }
        fond(hex("#CDE9F7"), f * .35f); ovale(px, py, r, r); plume(hex("#5C9DC4"), .9f, f); boite.set(px - r, py - r, px + r, py + r); c.drawOval(boite, trait)
        plume(hex("#F48FB1"), .9f, f * .9f); boite.inset(.9f, .9f); c.drawArc(boite, 20f, 70f, false, trait); plume(hex("#F7C948"), .9f, f * .8f); c.drawArc(boite, 100f, 40f, false, trait)
        fond(Color.WHITE, f); ovale(px - r * .4f, py - r * .45f, r * .24f, r * .17f)
    }
}

/** Il s'est perdu de très loin, et il a trouvé des fleurs. */
internal fun Croquis.colibri(t: Float, f: Float) {
    for (k in 0..2) { val x = -14f + k * 14f; plume(hex("#4E7A38"), 1.1f, f); ligne(x, 0f, x, -9f - 2f * (k % 2)); val n = rampe(t, .2f * k, .6f + .2f * k); fond(intArrayOf(hex("#E91E63"), hex("#FF7043"), hex("#AB47BC"))[k], f); for (q in 0..4) { val a = q * 2f * PI.toFloat() / 5f; ovale(x + cos(a) * 2.4f * n, -11f - 2f * (k % 2) + sin(a) * 2.4f * n, 2f * n, 2f * n) }; fond(hex("#F7C948"), f); ovale(x, -11f - 2f * (k % 2), 1.4f, 1.4f) }
    // D'une fleur à l'autre, par bonds, et du sur-place devant chacune.
    val e = (t - .8f).coerceAtLeast(0f) / 2f; val n = e.toInt().coerceAtMost(2); val v = rampe(e - n, .72f, 1f).let { if (n == 2) 0f else it }
    en(-22f + 14f * (n + v), -17f - 6f * sin(v * PI.toFloat()) + sin(t * 5f) * .7f, -12f) {
        fond(hex("#1FA87A"), f); ovale(0f, 0f, 3.8f, 2.4f); ovale(3.4f, -2f, 2f, 1.8f); poly(-3f, 0f, -8f, 2.4f, -3.4f, 2f); fond(hex("#E5395A"), f); ovale(3.2f, -.6f, 1.5f, 1f)
        plume(hex("#37404A"), .6f, f); ligne(5f, -2f, 10f, -1f); fond(Color.BLACK, f); ovale(4f, -2.4f, .4f, .4f)
        for (q in 0..4) { fond(hex("#9BE8D0"), f * .38f); en(-.4f, -1.6f, -60f + q * 24f) { ovale(0f, -5f, 1.3f, 5f) } }
    }
}

/** Sa branche au-dessus de l'eau : il y revient toujours. */
internal fun Croquis.perchoir(t: Float) {
    plume(hex("#6B4E33"), 1.8f); ligne(-9f, 4f, -4f, -5f); courbe(-6f, -2f, 1f, -6f, 9f, -5f); plume(hex("#6B4E33"), 1f); ligne(4f, -5.4f, 7f, -9f); fond(hex("#6FA04B")); ovale(7.6f, -9.8f, 2f, 1f); ovale(9.8f, -5.6f, 2f, 1f)
    val p = if (t % 5f > 4.5f) 14f else 0f
    en(1f, -8.6f, p, .85f) { petitBleu(1f, true) }
}

// ---- La demoiselle

/** Elle tisse, rayon par rayon, puis descend voir. */
internal fun Croquis.araignee(t: Float, f: Float) {
    en(0f, -17f) {
        val n = (rampe(t, 0f, 1f) * 8).toInt(); plume(hex("#6E7F8A"), .9f, f)
        for (k in 0 until n) { val a = k * PI.toFloat() / 4f; ligne(0f, 0f, cos(a) * 15f, sin(a) * 15f) }
        val s = rampe(t, 1f, 3f) * 32f
        for (k in 0 until s.toInt()) { val r = 3.4f + (k / 8) * 3.4f; val a = k * PI.toFloat() / 4f; val b = a + PI.toFloat() / 4f; courbe(cos(a) * r, sin(a) * r, cos(a + .39f) * r * .84f, sin(a + .39f) * r * .84f, cos(b) * r, sin(b) * r) }
        plume(Color.WHITE, .4f, f * .9f); for (k in 0 until n) { val a = k * PI.toFloat() / 4f; ligne(0f, 0f, cos(a) * 15f, sin(a) * 15f) }
        val desc = 13f * rampe(t, 3.2f, 4.2f); val a = s * PI.toFloat() / 4f; val r = if (s >= 32f) 0f else 3.4f + (s.toInt() / 8) * 3.4f
        val px = cos(a) * r; val py = sin(a) * r + desc + (if (desc > 12f) sin(t * 3f) else 0f)
        if (desc > 0f) { plume(hex("#6E7F8A"), .6f, f); ligne(0f, 0f, px, py) }
        plume(hex("#2B2420"), .8f, f); for (q in 0..3) for (w in -1..1 step 2) { val h = -2.4f + q * 1.6f + sin(t * 9f + q) * .4f; courbe(px, py, px + w * 3.4f, py + h - 1.6f, px + w * 4.8f, py + h + 1.4f) }
        fond(hex("#2B2420"), f); ovale(px, py, 2.6f, 2.4f); ovale(px, py + 2.4f, 1.6f, 1.4f); fond(Color.WHITE, f); ovale(px - .6f, py + 2.6f, .5f, .5f); ovale(px + .6f, py + 2.6f, .5f, .5f)
    }
}

/** La même allure, en plus gros. */
internal fun Croquis.helicoptere(t: Float, f: Float) {
    val px = -32f + 32f * rampe(t, 0f, 2f) + 40f * rampe(t, 4.2f, 6f)
    en(px, -20f + sin(t * 2.4f) * 2f, if (t < 2f || t > 4.2f) 9f else 0f) {
        fond(hex("#1E88C7"), f); poly(-5f, -2f, -18f, -1.4f, -18f, .6f, -5f, 2f); poly(-16f, -1f, -20f, -6f, -18f, .6f)
        fond(hex("#F7C948"), f); ovale(0f, 0f, 8f, 5f); fond(hex("#DDF0F8"), f); boite.set(-1f, -4f, 7f, 3f); c.drawArc(boite, -90f, 180f, true, plein)
        plume(hex("#37404A"), .9f, f); ligne(-5f, 7f, 6f, 7f); ligne(-2.4f, 4.4f, -3f, 7f); ligne(3f, 4.4f, 3.6f, 7f); ligne(0f, -5f, 0f, -8f)
        val r = 14f * abs(cos(t * 26f)); plume(hex("#37404A"), 1.2f, f * .8f); ligne(-r, -8f, r, -8f); fond(hex("#90A4AE"), f * .25f); ovale(0f, -8f, 14f, 1.6f)
        en(-19f, -3.6f, t * 900f) { ligne(-2.6f, 0f, 2.6f, 0f) }
        // Au bout du fil, une lettre pour qui le regarde.
        if (t > 2f && t < 4.4f) { val l = 11f * rampe(t, 2f, 2.8f); plume(hex("#6B7680"), .5f, f); ligne(0f, 5f, 0f, 5f + l); fond(Color.WHITE, f); rect(-3.4f, 5f + l, 6.8f, 4.6f); plume(hex("#C62828"), .6f, f); ligne(-3.4f, 5f + l, 0f, 7.6f + l); ligne(3.4f, 5f + l, 0f, 7.6f + l) }
    }
}

/** À y regarder de près, ce n'était pas une libellule. */
internal fun Croquis.fee(t: Float, f: Float) {
    val px = sin(t * 1.1f) * 13f; val py = -17f + sin(t * 2.2f) * 5f
    for (k in 0 until 20) { val a = k * .09f; val q = t - a; if (q < 0f) continue; val e = 1f - k / 20f; plein.colorFilter = null; fond(if (k % 2 == 0) hex("#FFD34E") else hex("#F8BBD0"), f * e); ovale(sin(q * 1.1f) * 13f + 5f * (tirer(k, 74) - .5f), -14f + sin(q * 2.2f) * 5f + k * .7f, 1f * e + .3f, 1f * e + .3f) }
    en(px, py, cos(t * 1.1f) * 12f) {
        for (s in -1..1 step 2) { val b = 24f + 16f * sin(t * 24f); fond(hex("#8ED1E8"), f * .7f); en(s * 1f, -2f, s * b) { ovale(s * 5.6f, -2.4f, 6f, 2.4f); ovale(s * 4.4f, 2.4f, 4.4f, 1.8f) } }
        fond(hex("#EC6EA0"), f); poly(-1.5f, -3f, 1.5f, -3f, 4.2f, 5f, -4.2f, 5f); plume(hex("#F0C7A0"), 1f, f); ligne(-1.3f, 5f, -1.5f, 9f); ligne(1.3f, 5f, 1.5f, 9f); ligne(-1.4f, -2f, -4f, 1f)
        fond(hex("#F7C948"), f); ovale(0f, -5.6f, 2.9f, 2.9f); ovale(0f, -8.6f, 1.4f, 1.2f); fond(hex("#F0C7A0"), f); ovale(0f, -5.1f, 2.2f, 2.2f); fond(Color.BLACK, f); ovale(-.8f, -5.2f, .35f, .45f); ovale(.8f, -5.2f, .35f, .45f)
        plume(hex("#F0C7A0"), 1f, f); val b = -5f + 3f * sin(t * 3f); ligne(1.4f, -2f, 4.4f, b + 1f); plume(hex("#8A5A2B"), .7f, f); ligne(4.4f, b + 1f, 7f, b - 3f)
        plein.colorFilter = null; fond(hex("#FFE27A"), f * .5f); ovale(7.3f, b - 3.6f, 3f, 3f); fond(Color.WHITE, f); ovale(7.3f, b - 3.6f, 1.2f, 1.2f)
    }
}

/** Il s'ouvre et se ferme doucement, et il reste. */
internal fun Croquis.nenuphar(t: Float) {
    fond(hex("#3F7D4A")); ovale(-5f, 1.4f, 6f, 2.4f); ovale(6f, .6f, 5f, 2f); fond(hex("#57985F")); ovale(-5f, 1f, 4.6f, 1.6f)
    val o = .75f + .25f * sin(t * .6f)
    for (k in -3..3) en(0f, 0f, k * 24f * o) { fond(if (k % 2 == 0) hex("#F8BBD0") else hex("#F48FB1")); ovale(0f, -4.6f, 1.6f, 4f) }
    for (k in -1..1) en(0f, 0f, k * 22f * o) { fond(hex("#FDE7EE")); ovale(0f, -3.6f, 1.5f, 3.2f) }
    fond(hex("#F7C948")); ovale(0f, -1.6f, 1.7f, 1.3f)
}

// ---- Le machaon

/** La chenille mange, s'endort dans son cocon, et s'envole. */
internal fun Croquis.chenille(t: Float, f: Float) {
    plume(hex("#6B4E33"), 1.5f, f); courbe(-16f, -2f, 0f, -5f, 16f, -3f); fond(hex("#6FA04B"), f)
    val m = (t * 3f).toInt().coerceAtMost(7); en(9f, -4f, -20f) { ovale(3f, -2f, 6f, 3.2f) }
    fond(hex("#DDE8CF"), f); if (t < 2.4f) for (k in 0 until m) ovale(4.6f + k * 1.1f, -9.4f + .7f * k, 1.1f, 1f)
    if (t < 2.4f) for (k in 0..5) {
        val x = -11f + 5f * rampe(t, 0f, 2f) + k * 2.9f; val h = 2.2f * abs(sin(t * 5f - k * .8f))
        fond(if (k % 2 == 0) hex("#8BC34A") else hex("#F7C948"), f); ovale(x, -6.6f - h, 2.2f, 2.3f)
        if (k == 5) { fond(Color.BLACK, f); ovale(x + .9f, -7.4f - h, .5f, .5f); plume(Color.BLACK, .5f, f); ligne(x, -8.6f - h, x - .6f, -11f - h); ligne(x + .8f, -8.6f - h, x + 1.6f, -11f - h) }
    } else if (t < 4.6f) en(0f, -4f, sin(t * (if (t > 3.6f) 26f else 3f)) * 6f) { val n = rampe(t, 2.4f, 2.9f); fond(hex("#9C8A4C"), f); ovale(0f, 5.4f, 2.8f * n, 5.4f * n); plume(hex("#C9B77A"), .7f, f); for (k in 0..3) ligne(-2.2f * n, 2.4f + k * 2f, 2.2f * n, 3.2f + k * 2f) }
    else { val u = rampe(t, 4.6f, 7f); papillon(sin(u * 7f) * 9f, 1f - 34f * u, .5f + .8f * rampe(t, 4.6f, 5.4f), t, hex("#F7B733"), f) }
}

private fun Croquis.papillon(px: Float, py: Float, e: Float, t: Float, teinte: Int, f: Float) = en(px, py, sin(t * 2f + px) * 14f, e) {
    val o = .35f + .65f * abs(sin(t * 8f + py * .1f))
    for (s in -1..1 step 2) { fond(hex("#2B2420"), f); ovale(s * 4f * o, -2.6f, 4f * o, 3.8f); ovale(s * 3f * o, 2.8f, 3f * o, 2.8f); fond(teinte, f); ovale(s * 4f * o, -2.6f, 3.1f * o, 3f); ovale(s * 3f * o, 2.8f, 2.2f * o, 2f); fond(Color.WHITE, f * .8f); ovale(s * 4.6f * o, -3.6f, .9f * o, .9f) }
    fond(hex("#2B2420"), f); ovale(0f, 0f, .8f, 3.6f); plume(hex("#2B2420"), .5f, f); ligne(0f, -3f, -1.8f, -6.4f); ligne(0f, -3f, 1.8f, -6.4f)
}

/** Elle fait ses boucles, le pointillé derrière elle. */
internal fun Croquis.abeille(t: Float, f: Float) {
    fun x(q: Float) = -24f + 9f * q + sin(q * 3f) * 7f
    fun y(q: Float) = -15f - cos(q * 3f) * 7f
    for (k in 1..16) { val q = t - k * .12f; if (q < 0f) break; fond(hex("#6B4E33"), f * (1f - k / 17f)); ovale(x(q), y(q), .7f, .7f) }
    en(x(t), y(t), sin(t * 3f) * 14f) {
        for (s in 0..1) { fond(hex("#DCEFF8"), f * .85f); en(-.6f + s * 2f, -3f, -24f + s * 42f + 18f * sin(t * 46f)) { ovale(0f, -3.4f, 2f, 3.8f) } }
        fond(hex("#F7B733"), f); ovale(0f, 0f, 5.4f, 3.8f); forme.rewind(); forme.addOval(-5.4f, -3.8f, 5.4f, 3.8f, android.graphics.Path.Direction.CW); c.save(); c.clipPath(forme); fond(hex("#2B2420"), f); rect(-3.2f, -4f, 1.9f, 8f); rect(.4f, -4f, 1.9f, 8f); c.restore()
        fond(hex("#2B2420"), f); ovale(5f, -.4f, 2f, 2f); poly(-5f, -.8f, -7.6f, 0f, -5f, .8f); fond(Color.WHITE, f); ovale(5.6f, -.9f, .7f, .8f); plume(hex("#2B2420"), .5f, f); ligne(5.6f, -2f, 7f, -4.4f)
    }
}

/** Le pré tout entier fleurit d'un coup. */
internal fun Croquis.fleurs(t: Float, f: Float) {
    val b = intArrayOf(hex("#E91E63"), hex("#F7C948"), hex("#7E57C2"), hex("#FF7043"), Color.WHITE)
    for (k in 0 until 17) {
        val px = -26f + 52f * tirer(k, 75); val py = -9f + 17f * (k / 16f); val n = rampe(t, .2f + .12f * k, .9f + .12f * k); if (n <= 0f) continue
        val h = (7f + 5f * tirer(k, 76)) * n
        en(px, py, sin(t * 1.6f + k) * 5f) {
            plume(hex("#4E7A38"), 1f, f); ligne(0f, 0f, 0f, -h); val r = 1.9f * n; fond(hex("#5D4037"), f * .25f); for (q in 0..4) { val a = q * 2f * PI.toFloat() / 5f; ovale(cos(a) * r, -h + sin(a) * r, r + .4f, r + .4f) }
            fond(b[k % 5], f); for (q in 0..4) { val a = q * 2f * PI.toFloat() / 5f; ovale(cos(a) * r, -h + sin(a) * r, r, r) }; fond(if (k % 5 == 1) hex("#8A5A2B") else hex("#FFD34E"), f); ovale(0f, -h, 1.2f * n, 1.2f * n)
        }
    }
}

/** Ils arrivent de partout, de toutes les couleurs, et montent en tournant. */
internal fun Croquis.essaim(t: Float, f: Float) {
    val b = intArrayOf(hex("#F7B733"), hex("#4FA3E0"), hex("#EC6EA0"), hex("#FF7043"), hex("#9CCC65"), hex("#AB7BE0"))
    for (k in 0 until 18) {
        val u = rampe(t, .08f * k, 6.4f + .08f * k); if (u <= 0f || u >= 1f) continue
        val a = k * 2.4f + u * 5f; val r = 40f * (1f - u) + 6f + 10f * u
        papillon(cos(a) * r, 4f - 48f * u + sin(a) * r * .5f, .55f + .4f * tirer(k, 77), t + k, b[k % 6], f * sin(u * PI.toFloat()) * 2f)
    }
}

/** Une rose, pour le papillon qui passe. */
internal fun Croquis.rose(t: Float) {
    c.save(); c.rotate(sin(t * 1.2f) * 4f); plume(hex("#3F7D4A"), 1.2f); ligne(0f, 0f, 0f, -9f); fond(hex("#57985F")); ovale(2.4f, -3.6f, 2.3f, 1.1f); ovale(-2.4f, -5.4f, 2.2f, 1f)
    fond(hex("#B5173F")); ovale(0f, -12f, 4.2f, 4f); fond(hex("#DB2F58")); ovale(-1.4f, -12f, 2.6f, 3.2f); ovale(1.6f, -12.4f, 2.4f, 2.9f); plume(hex("#8E0F30"), .7f); boite.set(-1.8f, -14.4f, 1.8f, -10.8f); c.drawArc(boite, 0f, 270f, false, trait); courbe(-3f, -12f, 0f, -8.4f, 3f, -12f); c.restore()
}
