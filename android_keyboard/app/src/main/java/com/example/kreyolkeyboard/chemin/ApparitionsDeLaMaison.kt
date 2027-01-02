package com.example.kreyolkeyboard.chemin

import android.graphics.Color
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/* Ce qui paraît sur les toits et au bord de la route, près des maisons, des hirondelles et des vers luisants. */

// ---- La maison

/** Il arrive en équilibre sur le faîte, s'assied et bat de la queue. */
internal fun Croquis.chat(t: Float, f: Float) {
    val arrive = rampe(t, .1f, 1.8f); val assis = arrive >= 1f
    en(-17f + 17f * arrive, 0f) {
        val q = sin(t * 3f) * 3f
        if (!assis) {
            val p = sin(t * 12f) * 1.8f
            plume(hex("#3A3A42"), 1.7f, f); ligne(-4f, -4f, -4f + p, 0f); ligne(-3f, -4f, -3f - p, 0f); ligne(4f, -4f, 4f + p, 0f); ligne(5f, -4f, 5f - p, 0f)
            courbe(-5f, -6f, -9f, -8f, -8f + q * .3f, -13f)
            fond(hex("#3A3A42"), f); ovale(0f, -5.4f, 6f, 2.7f)
        } else {
            plume(hex("#3A3A42"), 1.7f, f); courbe(-3f, -1f, -9f, 0f, -9f, -5f + q)
            fond(hex("#3A3A42"), f); ovale(0f, -4.4f, 3.8f, 4.8f); ovale(3f, -2f, 1.4f, 2.4f)
        }
        val hx = if (assis) 1.6f else 7f; val hy = if (assis) -11f else -8.4f
        fond(hex("#3A3A42"), f); ovale(hx, hy, 3.3f, 2.9f); poly(hx - 3f, hy - 1f, hx - 2.8f, hy - 5.2f, hx - .4f, hy - 2.4f); poly(hx + 3f, hy - 1f, hx + 2.8f, hy - 5.2f, hx + .4f, hy - 2.4f)
        fond(hex("#F2E34C"), f); val o = if (t % 2.4f < .15f) .15f else .8f; ovale(hx - 1.2f, hy - .2f, .7f, o); ovale(hx + 1.2f, hy - .2f, .7f, o)
        fond(hex("#F48FB1"), f); ovale(hx, hy + 1f, .5f, .4f)
        // Il miaule.
        if (assis && t % 1.6f < .5f) { fond(hex("#D9536F"), f); ovale(hx, hy + 1.9f, .7f, .7f); plume(Color.WHITE, .8f, f); for (k in 0..1) { boite.set(hx + 3f + k * 2f, hy - 2f - k, hx + 6f + k * 2f, hy + 3f + k); c.drawArc(boite, -50f, 100f, false, trait) } }
    }
}

/** Il sort par la cheminée, fait peur à tout le monde, c'est-à-dire à personne. */
internal fun Croquis.fantome(t: Float, f: Float) {
    val monte = rampe(t, .2f, 2f); val px = sin(t * 1.7f) * 6f * monte
    en(px, -2f - 15f * monte + sin(t * 2.6f) * 1.5f, sin(t * 1.7f) * 6f, .3f + .9f * monte) {
        fond(hex("#9FB3C8"), f * .5f); fantomeForme(t, .9f)
        fond(hex("#FBFDFF"), f * .95f); fantomeForme(t, 0f)
        fond(hex("#2A2F3A"), f); ovale(-2.4f, -10.6f, 1f, 1.6f); ovale(2.4f, -10.6f, 1f, 1.6f)
        val b = if (t % 2f < .9f) 1.9f else .7f; ovale(0f, -6.6f, 1.4f, b)
        fond(hex("#F7B6C6"), f * .8f); ovale(-4.2f, -8f, 1.1f, .7f); ovale(4.2f, -8f, 1.1f, .7f)
    }
}

private fun Croquis.fantomeForme(t: Float, bord: Float) {
    forme.rewind(); forme.moveTo(-6.5f - bord, 0f); forme.cubicTo(-7f - bord, -19f - bord, 7f + bord, -19f - bord, 6.5f + bord, 0f)
    for (k in 0..3) { val x = 6.5f - k * 3.25f; val b = 2f + sin(t * 5f + k); forme.quadTo(x - .8f, b + bord, x - 1.6f, 0f); forme.quadTo(x - 2.4f, -b * .6f, x - 3.25f, 0f) }
    forme.close(); c.drawPath(forme, plein)
}

/** Les boules roulent, s'empilent, et on lui met son nez. */
internal fun Croquis.bonhomme(t: Float, f: Float) {
    fun boule(px: Float, py: Float, r: Float, t0: Float) {
        val u = rampe(t, t0, t0 + .7f); if (u <= 0f) return
        val x = px - 20f * (1f - u); val y = py - 5f * sin(u * PI.toFloat())
        fond(hex("#8FA7B8"), f); ovale(x, y, r + .5f, r + .5f); fond(Color.WHITE, f); ovale(x, y, r, r)
        fond(hex("#DCE8F0"), f); ovale(x + r * .3f, y + r * .4f, r * .55f, r * .45f)
    }
    boule(0f, -5f, 5.8f, .1f); boule(0f, -13f, 4.4f, .8f); boule(0f, -19.4f, 3.4f, 1.5f)
    val a = f * rampe(t, 2.3f, 2.6f)
    fond(hex("#F27A1A"), a); poly(0f, -19.6f, 5.4f, -18.8f, 0f, -18.2f)
    fond(Color.BLACK, a); ovale(-1.2f, -20.4f, .55f, .6f); ovale(1.3f, -20.4f, .55f, .6f); for (k in 0..2) ovale(0f, -14.8f + k * 2.2f, .5f, .5f)
    plume(hex("#6B4E33"), .9f, a); val s = sin(t * 5f) * 2.5f; ligne(-4f, -13.6f, -9.4f, -17f); ligne(4f, -13.6f, 9.4f, -17f + s); ligne(8f, -16f + s * .7f, 10.6f, -14.6f + s)
    fond(hex("#ED2939"), a); rond(-3.6f, -17.2f, 7.2f, 1.9f, .9f); rect(1.6f, -16.6f, 1.9f, 4.6f)
    val h = rampe(t, 2.6f, 3f); fond(hex("#2B2F36"), f * h); en(0f, -14f * (1f - h)) { rect(-4.4f, -23.2f, 8.8f, 1.2f); rect(-2.8f, -28f, 5.6f, 5f) }
}

/** Un gâteau, des bougies, on souffle. */
internal fun Croquis.gateau(t: Float, f: Float) {
    fond(hex("#DDE3E8"), f); ovale(0f, 0f, 12f, 2.2f)
    fond(hex("#F3C98B"), f); rond(-9f, -8f, 18f, 8f, 1.4f); fond(hex("#B9673E"), f); rect(-9f, -4.6f, 18f, 1.3f)
    fond(hex("#F7A8BE"), f); rond(-9.4f, -9.6f, 18.8f, 3.4f, 1.6f); for (k in 0..4) rond(-9f + k * 3.9f, -8f, 2.4f, 2.6f + 1.6f * (k % 2), 1.2f)
    fond(hex("#FFE28A"), f); rond(-5.4f, -15f, 10.8f, 6f, 1.4f); fond(Color.WHITE, f); rond(-5.8f, -16f, 11.6f, 2.8f, 1.4f)
    val souffle = rampe(t, 3.4f, 3.7f)
    for (k in -1..1) {
        fond(if (k == 0) hex("#00A1DE") else hex("#ED2939"), f); rect(k * 3.4f - .6f, -20.6f, 1.2f, 4.8f)
        if (souffle < 1f) { fond(hex("#FF9A1F"), f * (1f - souffle)); ovale(k * 3.4f + souffle * 2f, -22.4f, 1f, 1.9f + .3f * sin(t * 15f + k)); fond(hex("#FFF1A8"), f * (1f - souffle)); ovale(k * 3.4f + souffle * 2f, -22f, .5f, 1f) }
        else { val u = ((t - 3.7f) / 1.6f).coerceIn(0f, 1f); plume(hex("#AEB6BC"), .7f, f * (1f - u)); courbe(k * 3.4f, -21f, k * 3.4f + 3f * sin(t * 3f + k), -23f - 4f * u, k * 3.4f, -25f - 7f * u) }
    }
}

/** Trente ballons, et la maison quitte sa rue. */
internal fun Croquis.maisonVolante(t: Float, f: Float) {
    val h = 30f * sin(rampe(t, 1.2f, 7.6f) * PI.toFloat()); val g = sin(t * 1.4f) * (h * .12f)
    en(g, -h, sin(t * 1.4f) * h * .12f) {
        plume(hex("#6B7680"), .4f, f); for (k in 0 until 11) { val a = PI.toFloat() * (k + .5f) / 11f; ligne(0f, -17f, -cos(a) * 11f, -30f - sin(a) * 9f) }
        val b = intArrayOf(hex("#ED2939"), hex("#F7C948"), hex("#00A1DE"), hex("#66BB6A"), hex("#AB47BC"), hex("#FF8A3D"))
        for (k in 0 until 19) {
            val a = PI.toFloat() * tirer(k, 51); val r = 3f + 10f * tirer(k, 52); val n = rampe(t, .05f * k, .05f * k + .4f)
            val px = -cos(a) * r * 1.15f; val py = -33f - sin(a) * r * .9f + sin(t * 2f + k) * .5f
            fond(b[k % 6], f); ovale(px, py, 3.5f * n, 4.1f * n); fond(Color.WHITE, f * .55f); ovale(px - 1.1f, py - 1.5f, .8f * n, 1.1f * n)
        }
        fond(hex("#F4EFE4"), f); rect(-6f, -11f, 12f, 11f); fond(hex("#5A6470"), f); poly(-7.4f, -10.6f, 0f, -18.4f, 7.4f, -10.6f); rect(3f, -18f, 2.2f, 4.6f)
        fond(hex("#8A4B2B"), f); rond(-1.6f, -5.6f, 3.2f, 5.6f, .8f); fond(hex("#FFD27A"), f); rect(-4.9f, -8.8f, 2.6f, 2.8f); rect(2.3f, -8.8f, 2.6f, 2.8f)
        // Un peu de terre est partie avec elle.
        fond(hex("#7A5636"), f * rampe(h, 1f, 4f)); poly(-6f, 0f, 6f, 0f, 3f, 2.6f, 1f, 1.4f, -2f, 3.4f, -4f, 1.4f)
    }
}

/** Elle a fait son nid sur le toit. De temps en temps, elle claque du bec. */
internal fun Croquis.cigogne(t: Float) {
    fond(hex("#7A5B3A")); ovale(0f, -1f, 6.6f, 2.2f); plume(hex("#A4804F"), .7f); for (k in 0..4) ligne(-6.4f + k * 2f, -.2f - (k % 2), -2.4f + k * 2f, -2f + (k % 2))
    plume(hex("#D8452E"), .9f); ligne(-.6f, -2f, -.6f, -6f); ligne(1f, -2f, 1f, -6f)
    fond(Color.WHITE); ovale(0f, -8f, 4.6f, 2.9f); fond(hex("#2A2D33")); poly(-1f, -8.6f, -7f, -6.4f, -2f, -6f)
    val claque = t % 8f > 6.4f; val leve = if (claque) 1f else 0f
    plume(Color.WHITE, 1.8f); courbe(3.4f, -9f, 5f, -12f, 3.8f - 1.6f * leve, -15.4f)
    en(3.8f - 1.6f * leve, -15.8f, -70f * leve) {
        fond(Color.WHITE); ovale(0f, 0f, 1.8f, 1.6f); fond(Color.BLACK); ovale(.6f, -.3f, .4f, .4f)
        val o = if (claque) abs(sin(t * 24f)) * 1.2f else .1f
        plume(hex("#D8452E"), 1f); ligne(1.6f, 0f, 7.4f, .6f - o); ligne(1.6f, .3f, 7.4f, .9f + o)
    }
}

// ---- L'hirondelle

/** La voiture toute propre s'arrête ; c'était une erreur. */
internal fun Croquis.auto(t: Float, f: Float) {
    val px = -26f + 26f * rampe(t, 0f, 1.5f)
    en(px, 8f) {
        fond(hex("#2E7DB8"), f); rond(-11f, -7.4f, 22f, 6f, 2f); forme.rewind(); forme.moveTo(-7f, -7f); forme.lineTo(-4.6f, -12.4f); forme.lineTo(4f, -12.4f); forme.lineTo(7.4f, -7f); forme.close(); c.drawPath(forme, plein)
        fond(hex("#DDF0F8"), f); poly(-5.4f, -7.6f, -3.8f, -11.2f, -.5f, -11.2f, -.5f, -7.6f); poly(.5f, -7.6f, .5f, -11.2f, 3.4f, -11.2f, 5.8f, -7.6f)
        for (w in -1..1 step 2) { fond(hex("#22262B"), f); ovale(w * 6.4f, -1.4f, 2.5f, 2.5f); fond(hex("#C9CED2"), f); ovale(w * 6.4f, -1.4f, 1.1f, 1.1f) }
        fond(hex("#FFE28A"), f); ovale(10.4f, -5f, .9f, 1.1f)
        for (k in 0 until 8) {
            val t0 = 1.8f + k * .32f; val x = -5f + 11f * tirer(k, 53); val sol = if (abs(x) < 4.4f) -12.4f else -7.2f
            val u = rampe(t, t0, t0 + .5f); if (u <= 0f) continue
            fond(hex("#8B8F86"), f); if (u < 1f) { ovale(x, -46f + (46f + sol) * u * u, .9f, 1.6f); fond(Color.WHITE, f); ovale(x, -46f + (46f + sol) * u * u, .6f, 1.2f) }
            else { ovale(x, sol + .2f, 2.4f, 1.2f); fond(Color.WHITE, f); ovale(x, sol, 2f, .9f); ovale(x + .6f, sol + 1.6f * rampe(t, t0 + .5f, t0 + 1.6f), .7f, 1.5f) }
        }
    }
    for (k in 0..2) oiseau(-18f + k * 10f + 9f * sin(t * 1.5f + k), -40f - 4f * (k % 2), 1.1f, sin(t * 13f + k), hex("#2B3350"), f)
}

/** Retourné par le vent, il s'envole pour de bon. */
internal fun Croquis.parapluie(t: Float, f: Float) {
    val u = t / 5.5f
    en(-14f + 34f * u + sin(t * 2f) * 4f, 6f - 40f * u, sin(t * 2.3f) * 26f) {
        val b = intArrayOf(hex("#ED2939"), Color.WHITE, hex("#00A1DE"), Color.WHITE, hex("#ED2939"))
        plume(hex("#4A3020"), 1.1f, f); ligne(0f, -10f, 0f, 5f); boite.set(-3f, 3f, 0f, 7f); c.drawArc(boite, 0f, 180f, false, trait)
        forme.rewind(); forme.moveTo(-11f, -6f); forme.cubicTo(-10f, -19f, 10f, -19f, 11f, -6f)
        for (k in 0..4) { val x = 11f - k * 4.4f; forme.quadTo(x - 2.2f, -8.6f, x - 4.4f, -6f) }
        forme.close(); c.save(); c.clipPath(forme); for (k in 0..4) { fond(b[k], f); rect(-11f + k * 4.4f, -20f, 4.5f, 15f) }; c.restore()
        plume(hex("#37404A"), .6f, f); c.drawPath(forme, trait); ligne(0f, -15.8f, 0f, -18f)
    }
}

/** Le tour du monde d'une hirondelle. */
internal fun Croquis.monde(t: Float, f: Float) {
    val r = 13f * rampe(t, 0f, .8f); if (r < 1f) return
    en(0f, -18f, -18f) {
        val a = t * 1.1f; val devant = sin(a * 1.5f) > 0f
        fun vol() = en(cos(a * 1.5f) * 21f, sin(a * 1.5f) * 7f) { oiseau(0f, 0f, 1.25f, sin(t * 11f), hex("#22305C"), f); fond(hex("#22305C"), f); ovale(0f, 0f, 1f, 1.9f) }
        plume(Color.WHITE, .8f, f * .7f); boite.set(-21f, -7f, 21f, 7f); c.drawArc(boite, 180f, 180f, false, trait)
        if (!devant) vol()
        fond(hex("#2F7FBF"), f); ovale(0f, 0f, r, r)
        forme.rewind(); forme.addOval(-r, -r, r, r, android.graphics.Path.Direction.CW)
        c.save(); c.clipPath(forme); fond(hex("#6DB35A"), f)
        for (k in 0 until 6) { val x = ((k * 11f + t * 9f) % 66f) - 33f; ovale(x, -5f + 11f * tirer(k, 54), 5f + 3f * tirer(k, 55), 3f + 4f * tirer(k, 56)); ovale(x + 4f, 1f + 6f * tirer(k, 57), 3.4f, 3f) }
        fond(Color.WHITE, f); ovale(0f, -r, r * .6f, 2.2f); ovale(0f, r, r * .6f, 2.2f)
        fond(Color.WHITE, f * .2f); ovale(-4f, -5f, 7f, 5f); c.restore()
        plume(Color.WHITE, .8f, f * .7f); boite.set(-21f, -7f, 21f, 7f); c.drawArc(boite, 0f, 180f, false, trait)
        if (devant) vol()
    }
}

/** Un bout de fil, et toute la famille dessus. */
internal fun Croquis.fil(t: Float) {
    plume(hex("#6B4E33"), 1.5f); ligne(-13f, 0f, -13f, -12f); ligne(13f, 0f, 13f, -12f)
    plume(hex("#3A4148"), .7f); courbe(-13f, -11.4f, 0f, -8f, 13f, -11.4f)
    for (k in 0..3) {
        val x = -8f + k * 5.2f; val y = -10f + .5f * (1f - abs(k - 1.5f)); val s = if (t % 9f > 7.6f + k * .2f && t % 9f < 7.9f + k * .2f) 2.2f else 0f
        fond(hex("#22305C")); ovale(x, y - 2.2f - s, 1.5f, 2.5f); ovale(x, y - 5f - s, 1.4f, 1.3f); poly(x - .8f, y - .4f - s, x - 1.4f, y + 3.4f - s, x, y + .8f - s, x + 1.4f, y + 3.4f - s, x + .8f, y - .4f - s)
        fond(Color.WHITE); ovale(x, y - 1.8f - s, .9f, 1.7f); fond(hex("#C0503A")); ovale(x, y - 4.2f - s, .8f, .6f)
    }
}

// ---- Le ver luisant

/** Il trotte, s'arrête, se met en boule, et repart. */
internal fun Croquis.herisson(t: Float, f: Float) {
    val boule = rampe(t, 2.2f, 2.5f) * (1f - rampe(t, 3.6f, 3.9f)); val marche = boule == 0f
    val px = -18f + 9f * minOf(t, 2.2f) + 9f * (t - 3.9f).coerceAtLeast(0f)
    en(px, 0f) {
        if (marche) { plume(hex("#4A3526"), 1.3f, f); val p = sin(t * 16f) * 1.2f; ligne(-3f, -1.6f, -3f + p, 0f); ligne(0f, -1.6f, -p, 0f); ligne(3.4f, -1.6f, 3.4f + p, 0f) }
        fond(hex("#D9B48A"), f * (1f - boule)); ovale(5.4f, -2.8f, 3f, 2.2f); poly(7f, -4f, 10.6f, -2f, 7f, -1.2f)
        fond(Color.BLACK, f * (1f - boule)); ovale(10.4f, -2.1f, .7f, .7f); ovale(6.8f, -3.6f, .5f, .5f)
        fond(hex("#5C4433"), f); ovale(-.4f, -4.4f, 6.4f - boule, 4.2f + boule)
        plume(hex("#3A2A1E"), .9f, f)
        for (k in 0 until 15) { val a = PI.toFloat() * (.02f + k / 14f * (1f + boule)); val rx = 6f - boule; ligne(-.4f - cos(a) * rx * .8f, -4.4f - sin(a) * 3.6f, -.4f - cos(a) * (rx + 2.4f), -4.4f - sin(a) * (6.6f + boule)) }
        plume(hex("#C7A67E"), .6f, f); for (k in 0 until 7) { val a = PI.toFloat() * (.15f + k / 9f); ligne(-.4f - cos(a) * 3f, -4.4f - sin(a) * 2f, -.4f - cos(a) * 5f, -4.4f - sin(a) * 4.4f) }
    }
}

internal fun Croquis.chauveSouris(t: Float, f: Float) {
    for (k in 0..2) {
        val a = t * 1.5f + k * 2.1f; val b = sin(t * 15f + k * 2f)
        en(sin(a) * 23f, -20f + sin(a * 2f) * 10f, cos(a) * 16f, 1f - .2f * k) {
            fond(hex("#8E93B8"), f * .5f); aile(b, .7f); fond(hex("#23263A"), f); aile(b, 0f)
            ovale(0f, -1f, 1.7f, 2.9f); ovale(0f, -4f, 1.7f, 1.6f); poly(-1.6f, -4.4f, -1.5f, -7.2f, -.2f, -5.2f); poly(1.6f, -4.4f, 1.5f, -7.2f, .2f, -5.2f)
            fond(hex("#FFD34E"), f); ovale(-.7f, -4.1f, .35f, .35f); ovale(.7f, -4.1f, .35f, .35f)
        }
    }
}

private fun Croquis.aile(b: Float, bord: Float) {
    for (s in -1..1 step 2) poly(0f, -3f - bord, s * 5f, -6f - 3f * b - bord, s * (11f + bord), -2f - 5f * b, s * 8f, -.6f - 2f * b + bord, s * 6f, 1f - b + bord, s * 3.4f, .2f + bord, 0f, 1.6f + bord)
}

/** Une, deux, trois : il y a des soirs comme ça. */
internal fun Croquis.filante(t: Float, f: Float) {
    for (k in 0 until 7) {
        val u = (t - k * .62f) / .9f; if (u <= 0f || u >= 1f) continue
        val x0 = -4f + 34f * tirer(k, 58); val y0 = -52f + 14f * tirer(k, 59); val x = x0 - 42f * u; val y = y0 + 26f * u; val a = sin(u * PI.toFloat()) * f
        for (q in 0..3) { plume(hex("#FFE9A8"), 1.9f - q * .4f, a * (1f - q * .24f)); ligne(x + q * 4f, y - q * 2.5f, x + q * 4f + 4f, y - q * 2.5f - 2.5f) }
        fond(Color.WHITE, a * 1.4f); ovale(x, y, 1.6f, 1.6f); fond(hex("#FFE9A8"), a * .4f); ovale(x, y, 4f, 4f)
    }
    for (k in 0 until 14) { fond(Color.WHITE, f * (.5f + .5f * sin(t * 3f + k * 2f))); ovale(-32f + 64f * tirer(k, 60), -56f + 36f * tirer(k, 61), .8f, .8f) }
}

/** Un mouton, deux moutons, trois moutons... */
internal fun Croquis.moutons(t: Float, f: Float) {
    plume(hex("#C9A06A"), 1.5f, f); for (k in -1..1) ligne(k * 4f, 0f, k * 4f, -9f); ligne(-6f, -7f, 6f, -7f); ligne(-6f, -3.4f, 6f, -3.4f)
    for (k in 0 until 5) {
        val u = (t - .2f - k * 1.35f) / 2.4f; if (u <= 0f || u >= 1f) continue
        val px = -32f + 64f * u; val s = rampe(u, .28f, .72f); val h = 46f * s * (1f - s); val a = f * sin(u * PI.toFloat()) * 2f
        en(px, -h, (s - .5f) * 40f * (if (s > 0f && s < 1f) 1f else 0f)) {
            plume(hex("#3A3A42"), 1.2f, a); val p = if (h > 0f) 2f else sin(t * 14f) * 1.4f; ligne(-3f, -3f, -3f - p, 0f); ligne(3f, -3f, 3f + p, 0f)
            fond(hex("#FBFAF5"), a); ovale(0f, -5.4f, 5f, 3.6f); for (q in 0..5) { val b = q * PI.toFloat() / 3f; ovale(cos(b) * 4f, -5.4f + sin(b) * 2.6f, 2f, 1.8f) }
            fond(hex("#3A3A42"), a); ovale(5.8f, -6.8f, 2f, 1.6f); ovale(4.6f, -7.8f, 1.1f, .6f); fond(Color.WHITE, a); ovale(6.3f, -7.1f, .4f, .4f)
        }
        if (u > .45f) { plume(hex("#FFE9A8"), 1f, a); val n = k + 1; for (q in 0 until n) ligne(px - n + q * 2f, -h - 15f, px - n + q * 2f, -h - 12f) }
    }
}

/** Une petite lanterne reste accrochée là : les papillons de nuit la connaissent. */
internal fun Croquis.lanterne(t: Float, nuit: Boolean) {
    plume(hex("#4A4F55"), 1.3f); ligne(0f, 0f, 0f, -14f); courbe(0f, -14f, 0f, -17f, 4f, -16f)
    en(4f, -16f, sin(t * 1.7f) * 5f) {
        val clairDeLune = plein.colorFilter
        if (nuit) { plein.colorFilter = null; fond(Nuit.lampe, .2f + .04f * sin(t * 7f)); ovale(0f, 4f, 9f, 9f); fond(Nuit.lampe, .3f); ovale(0f, 4f, 5f, 5f); plein.colorFilter = clairDeLune }
        fond(hex("#4A4F55")); poly(-2.6f, 1.6f, 0f, -.4f, 2.6f, 1.6f); rect(-2.4f, 6.2f, 4.8f, 1f)
        if (nuit) plein.colorFilter = null
        fond(if (nuit) Nuit.lampe else hex("#F4E3B0")); rect(-1.9f, 1.6f, 3.8f, 4.6f)
        plein.colorFilter = clairDeLune
        plume(hex("#4A4F55"), .5f); ligne(-1.9f, 1.6f, -1.9f, 6.2f); ligne(1.9f, 1.6f, 1.9f, 6.2f); ligne(0f, 1.6f, 0f, 6.2f)
    }
    if (nuit) { val a = t * 2.3f; fond(hex("#E8E2D0")); ovale(4f + cos(a) * 6f, -12f + sin(a * 1.4f) * 4f, 1f, .7f) }
}
