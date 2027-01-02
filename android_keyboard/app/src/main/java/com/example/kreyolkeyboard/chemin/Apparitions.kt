package com.example.kreyolkeyboard.chemin

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Path
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ce que l'appui long fait paraître près de ce qu'on tient ([Rencontres]) : un
 * héron au bord de l'eau, un écureuil dans l'arbre, un feu d'artifice
 * au-dessus de la cathédrale.
 *
 * Une seule apparition à la fois, au point touché. Seules les [marques]
 * restent : le canard, le nid, l'étoile et la fleur reçus une fois pour toutes.
 *
 * Tout se dessine debout, le pied en (0, 0), en dp, comme les maisons de la
 * carte. Rien ici n'est tiré au hasard à l'image.
 */
internal class Apparitions(private val d: Float) : Croquis() {

    enum class Sorte(val duree: Float) {
        // L'eau
        HERON(6f), BOTTE(5f), LUNE(5f), GLACE(6f), PLUIE(4.5f), CASTOR(7f),
        // L'arbre
        ECUREUIL(5.5f), RENARD(5f), CHOUETTE(5f), OMBRE(5f), VENT(3f), ENVOL(5f),
        // La cathédrale
        PIGEONS(6f), BALLON(8f), LUMIERE(5f), MUSIQUE(5f), ARTIFICE(7f),
        // Le haut fourneau
        OUVRIER(6f), COEUR(5f), CHALEUR(4.5f), ECLAIR(2.6f), VAPEUR(8f),
        // La péniche, le bateau, la cascade
        MATELOT(6f), LINGE(6f), MOUETTES(7f), VAGUE(4f), BALEINE(7.5f), PECHEUR(6f), BOUTEILLE(6.5f),
        VOILE(5.5f), MONSTRE(7.5f), PIERRE(4f), TRESOR(6f), STALACTITES(5.5f), ARC_EN_CIEL(5.5f),
        BROUILLARD(5.5f), PRINCE(7f),
        // La maison, l'hirondelle, le ver luisant
        CHAT(6.5f), FANTOME(6.5f), BONHOMME(7f), GATEAU(6f), MAISON_VOLANTE(8f), AUTO(6.5f),
        PARAPLUIE(5.5f), MONDE(8f), HERISSON(6f), CHAUVE_SOURIS(6.5f), FILANTE(5.5f), MOUTONS(8.5f),
        // La buse, le martin-pêcheur, la demoiselle, le machaon
        LIEVRE(5f), AVION(7f), NUAGE(6f), DRAGON(8f), PLONGEON(5f), BULLES(6.5f), COLIBRI(7.5f),
        ARAIGNEE(6.5f), HELICOPTERE(6.5f), FEE(8f), CHENILLE(7.2f), ABEILLE(6f), FLEURS(6f), ESSAIM(8f),
        // Partout
        NEIGE(6f), SOLEIL(4f),
        // Ce qui reste
        CANARD(0f), NID(0f), ETOILE(0f), FLEUR(0f),
        FANION(0f), BOUEE(0f), GRENOUILLE(0f), CIGOGNE(0f), PLUME(0f),
        PERCHOIR(0f), NENUPHAR(0f), ROSE(0f), FIL(0f), LANTERNE(0f)
    }

    private var sorte: Sorte? = null
    private var x = 0f
    private var y = 0f
    private var age = 0f
    private var temps = 0f

    /** Ce que la planche garde, et où. */
    val marques = LinkedHashMap<Sorte, Pair<Float, Float>>()

    val enCours: Sorte? get() = sorte

    fun paraitre(s: Sorte, x: Float, y: Float) { sorte = s; this.x = x; this.y = y; age = 0f }

    fun avancer(dt: Float) {
        temps += dt
        val s = sorte ?: return
        age += dt
        if (age > s.duree) sorte = null
    }

    // ---- Le dessin

    fun dessiner(canvas: Canvas, nuit: Boolean) {
        if (sorte == null && marques.isEmpty()) return
        c = canvas
        for ((s, ou) in marques) poser(s, ou.first, ou.second, temps, nuit)
        sorte?.let { poser(it, x, y, age, nuit) }
    }

    /** Une marque qui voyage avec sa chose, peinte dans la couche de celle-ci. */
    fun poserSeule(canvas: Canvas, s: Sorte, x: Float, y: Float, nuit: Boolean) { c = canvas; poser(s, x, y, temps, nuit) }

    private fun poser(s: Sorte, x: Float, y: Float, t: Float, nuit: Boolean) {
        plein.colorFilter = if (nuit && s !in LUMINEUSES) Nuit.filtre else null
        trait.colorFilter = plein.colorFilter
        c.save()
        c.translate(x, y)
        val e = d * if (s in GRANDES) 1.15f else 1.6f
        c.scale(e, e)
        val f = if (s.duree == 0f) 1f else (rampe(t, 0f, .35f) * rampe(s.duree - t, 0f, .5f))
        when (s) {
            Sorte.HERON -> heron(t, f)
            Sorte.BOTTE -> botte(t, f)
            Sorte.LUNE -> lune(t, f)
            Sorte.GLACE -> glace(t, f)
            Sorte.PLUIE -> pluie(t, f)
            Sorte.CASTOR -> castor(t, f)
            Sorte.ECUREUIL -> ecureuil(t, f)
            Sorte.RENARD -> renard(t)
            Sorte.CHOUETTE -> chouette(t, f)
            Sorte.OMBRE -> ombre(t, f)
            Sorte.VENT -> vent(t)
            Sorte.ENVOL -> envol(t)
            Sorte.PIGEONS -> pigeons(t, f)
            Sorte.BALLON -> ballon(t, f)
            Sorte.LUMIERE -> lumiere(t, f)
            Sorte.MUSIQUE -> musique(t)
            Sorte.ARTIFICE -> artifice(t)
            Sorte.OUVRIER -> ouvrier(t, f)
            Sorte.COEUR -> coeur(t)
            Sorte.CHALEUR -> chaleur(t, f)
            Sorte.ECLAIR -> eclair(t)
            Sorte.VAPEUR -> vapeur(t, f)
            Sorte.NEIGE -> neige(t, f)
            Sorte.SOLEIL -> soleil(t, f)
            Sorte.CANARD -> canard(t)
            Sorte.NID -> nid(t)
            Sorte.ETOILE -> etoile(t)
            Sorte.FLEUR -> fleur(t)
            Sorte.MATELOT -> matelot(t, f)
            Sorte.LINGE -> linge(t, f)
            Sorte.MOUETTES -> mouettes(t, f)
            Sorte.VAGUE -> vague(t, f)
            Sorte.BALEINE -> baleine(t, f)
            Sorte.PECHEUR -> pecheur(t, f)
            Sorte.BOUTEILLE -> bouteille(t, f)
            Sorte.VOILE -> voile(t, f)
            Sorte.MONSTRE -> monstre(t, f)
            Sorte.PIERRE -> pierre(t, f)
            Sorte.TRESOR -> tresor(t, f)
            Sorte.STALACTITES -> stalactites(t, f)
            Sorte.ARC_EN_CIEL -> arcEnCiel(t, f)
            Sorte.BROUILLARD -> brouillard(t, f)
            Sorte.PRINCE -> prince(t, f)
            Sorte.CHAT -> chat(t, f)
            Sorte.FANTOME -> fantome(t, f)
            Sorte.BONHOMME -> bonhomme(t, f)
            Sorte.GATEAU -> gateau(t, f)
            Sorte.MAISON_VOLANTE -> maisonVolante(t, f)
            Sorte.AUTO -> auto(t, f)
            Sorte.PARAPLUIE -> parapluie(t, f)
            Sorte.MONDE -> monde(t, f)
            Sorte.HERISSON -> herisson(t, f)
            Sorte.CHAUVE_SOURIS -> chauveSouris(t, f)
            Sorte.FILANTE -> filante(t, f)
            Sorte.MOUTONS -> moutons(t, f)
            Sorte.LIEVRE -> lievre(t, f)
            Sorte.AVION -> avion(t, f)
            Sorte.NUAGE -> nuage(t, f)
            Sorte.DRAGON -> dragon(t, f)
            Sorte.PLONGEON -> plongeon(t, f)
            Sorte.BULLES -> bulles(t, f)
            Sorte.COLIBRI -> colibri(t, f)
            Sorte.ARAIGNEE -> araignee(t, f)
            Sorte.HELICOPTERE -> helicoptere(t, f)
            Sorte.FEE -> fee(t, f)
            Sorte.CHENILLE -> chenille(t, f)
            Sorte.ABEILLE -> abeille(t, f)
            Sorte.FLEURS -> fleurs(t, f)
            Sorte.ESSAIM -> essaim(t, f)
            Sorte.FANION -> fanion(t)
            Sorte.BOUEE -> bouee(t)
            Sorte.GRENOUILLE -> grenouille(t)
            Sorte.CIGOGNE -> cigogne(t)
            Sorte.PLUME -> penne(t)
            Sorte.PERCHOIR -> perchoir(t)
            Sorte.NENUPHAR -> nenuphar(t)
            Sorte.ROSE -> rose(t)
            Sorte.FIL -> fil(t)
            Sorte.LANTERNE -> lanterne(t, nuit)
        }
        c.restore()
    }

    // ---- L'eau

    /** Il guette sans bouger, pique d'un coup, et relève la tête, un poisson au bec. */
    private fun heron(t: Float, f: Float) {
        val pique = rampe(t, 2.2f, 2.4f) * (1f - rampe(t, 2.6f, 3.1f))
        val pris = t > 2.5f && t < 4.4f
        plume(hex("#8C7A55"), .9f, f)
        ligne(-1.2f, 0f, -1f, -9f); ligne(1.6f, 0f, 1.2f, -9f)
        fond(hex("#8FA3B3"), f)
        ovale(0f, -12f, 6f, 3.8f)
        fond(hex("#5F7384"), f)
        poly(-1f, -14f, -8.5f, -9f, -2f, -9.5f)
        val tx = 6f + 5f * pique
        val ty = -23f + 20f * pique
        plume(hex("#DDE4E8"), 2f, f)
        forme.rewind(); forme.moveTo(4f, -13f)
        forme.cubicTo(9f - 2f * pique, -15f, 1f + 9f * pique, -19f + 9f * pique, tx, ty)
        c.drawPath(forme, trait)
        fond(hex("#DDE4E8"), f); ovale(tx, ty, 2f, 1.6f)
        plume(hex("#2C3640"), 1f, f); ligne(tx - 1f, ty - 1f, tx - 5f, ty - .2f)
        plume(hex("#E0A030"), 1.2f, f); ligne(tx + 1.6f, ty, tx + 6.6f, ty + 1f + 2f * pique)
        if (pris) {
            fond(hex("#C7D4DA"), f)
            val bat = sin(t * 20f) * .8f
            ovale(tx + 7f, ty + 2f, 1.3f, 2.6f); poly(tx + 7f, ty + 4f, tx + 5.6f + bat, ty + 6.4f, tx + 8.4f + bat, ty + 6.4f)
        }
    }

    /** On croyait tenir un poisson : c'est une vieille botte, au bout d'une ligne. */
    private fun botte(t: Float, f: Float) {
        val h = 22f * rampe(t, .3f, 1.6f) + 3f * sin(t * 2f)
        c.save(); c.translate(0f, -h)
        c.rotate(sin(t * 2.4f) * 9f, 0f, -22f)
        plume(hex("#6B7680"), .7f, f); ligne(0f, -40f, 0f, -13f)
        fond(hex("#4E6B4A"), f)
        poly(-3.4f, -13f, 3f, -13f, 3f, -4f, 8.4f, -2.6f, 8.8f, .6f, -3.4f, .6f)
        fond(hex("#34482F"), f); rect(-3.6f, .2f, 12.6f, 1.6f); rect(-3.8f, -14f, 7.2f, 2f)
        c.restore()
        // L'eau qui s'en vide.
        for (k in 0 until 6) {
            val u = (t * 1.3f + k / 6f) % 1f
            fond(hex("#BFE3F5"), f * (1f - u)); ovale(-2f + 7f * tirer(k, 1), -h + 2f + u * h, .8f, 1.3f)
        }
    }

    private fun lune(t: Float, f: Float) {
        // Un reflet, pas un astre : il se défait en rubans sur l'eau.
        fond(Nuit.lune, .22f * f); ovale(0f, 0f, 13f, 8f)
        for (k in -4..4) {
            val l = 8.6f * kotlin.math.sqrt(1f - (k / 4.6f) * (k / 4.6f))
            plume(Nuit.lune, 1.25f, f * .95f)
            val g = sin(t * 2.2f + k * 1.1f) * 1.6f
            ligne(-l + g, k * 1.7f, l + g, k * 1.7f)
        }
    }

    private fun glace(t: Float, f: Float) {
        val r = 15f * rampe(t, 0f, 1.4f)
        fond(hex("#EAF6FC"), .9f * f); ovale(0f, 0f, r, r * .55f)
        plume(Color.WHITE, .9f, f)
        // Une lame y signe deux boucles.
        forme.rewind()
        val n = (rampe(t, 1.2f, 4.2f) * 60).toInt()
        for (i in 0..n) {
            val a = i / 60f * 2f * PI.toFloat()
            val px = 9f * sin(a); val py = 3.6f * sin(2f * a)
            if (i == 0) forme.moveTo(px, py) else forme.lineTo(px, py)
        }
        plume(hex("#8DB9CF"), .8f, f); c.drawPath(forme, trait)
    }

    private fun pluie(t: Float, f: Float) {
        fond(hex("#8E9AA6"), .9f * f)
        ovale(-6f, -40f, 7f, 5f); ovale(2f, -43f, 8f, 6.4f); ovale(9f, -39f, 6f, 4.6f)
        for (k in 0 until 14) {
            val u = (t * 1.5f + tirer(k, 2)) % 1f
            val px = -12f + 25f * tirer(k, 3)
            plume(hex("#9CC7E4"), .9f, f * .9f)
            ligne(px, -35f + 35f * u, px - .8f, -31f + 35f * u)
        }
    }

    /** Il passe, sa branche aux dents, le nez seul hors de l'eau. */
    private fun castor(t: Float, f: Float) {
        val px = -30f + 60f * t / 7f
        for (k in 1..3) {
            plume(Color.WHITE, .8f, f * (.75f - .2f * k))
            ligne(px - 8f - k * 5f, -1f - k * 1.6f, px - 4f - k * 4f, 0f); ligne(px - 8f - k * 5f, 2f + k * 1.6f, px - 4f - k * 4f, 1f)
        }
        fond(hex("#7B5234"), f); ovale(px, 0f, 7f, 3.2f); ovale(px + 7f, -1.4f, 3.4f, 2.8f); ovale(px + 5.4f, -3.9f, 1f, 1f)
        fond(hex("#4A3020"), f); ovale(px - 9.5f, .6f, 4.4f, 1.7f); ovale(px + 10f, -1.2f, .9f, .7f); ovale(px + 7.8f, -2.3f, .55f, .55f)
        plume(hex("#5E4327"), 1.3f, f); ligne(px + 9f, -6f, px + 10f, 6f)
        fond(hex("#6FA04B"), f)
        for (k in 0..3) ovale(px + 9.4f + (k % 2) * 2.4f, -8f + k * 1.3f - 1f, 2f, 1f)
    }

    // ---- L'arbre

    /** Il monte par à-coups, s'assied à la cime et y grignote. */
    private fun ecureuil(t: Float, f: Float) {
        val monte = rampe(t, .2f, 2f)
        val saut = kotlin.math.floor(monte * 4f) / 4f + rampe(monte * 4f % 1f, .3f, 1f) / 4f
        val cote = if ((monte * 4f).toInt() % 2 == 0) 1f else -1f
        val assis = t > 2f
        c.save()
        c.translate(if (assis) 0f else cote * 3f * (1f - monte), 8f - 24f * saut.coerceAtMost(1f))
        if (!assis) c.scale(cote, 1f)
        fond(hex("#B5531F"), f)
        forme.rewind(); forme.moveTo(-2f, 0f)
        val q = sin(t * 7f) * .8f
        forme.cubicTo(-9f, -1f, -9f + q, -12f, -4f + q, -12f); forme.cubicTo(-6.4f, -8f, -3f, -5f, -1f, -2f); forme.close()
        c.drawPath(forme, plein)
        fond(hex("#C8642A"), f); ovale(0f, -3.4f, 2.9f, 3.8f); ovale(2f, -8f, 2.3f, 2f)
        poly(.8f, -9.4f, 1f, -12.4f, 2.4f, -9.8f)
        fond(hex("#F4E3CC"), f); ovale(1.2f, -3f, 1.4f, 2.5f)
        fond(hex("#22201E"), f); ovale(2.8f, -8.4f, .5f, .5f)
        if (assis) { fond(hex("#8A5A2B"), f); ovale(3.6f, -5.6f + sin(t * 16f) * .35f, 1.3f, 1f) }
        c.restore()
    }

    /** Un museau, deux oreilles : il regarde à gauche, à droite, et disparaît. */
    private fun renard(t: Float) {
        val sorti = rampe(t, .2f, .8f) * (1f - rampe(t, 4.3f, 4.8f))
        c.save()
        c.clipRect(-20f, -30f, 20f, 9f)
        c.translate(sin(t * 1.7f) * 1.6f, 9f + 12f * (1f - sorti))
        fond(hex("#D2691E"))
        poly(-6.6f, -9f, -6f, -17f, -1.4f, -12.6f); poly(6.6f, -9f, 6f, -17f, 1.4f, -12.6f)
        poly(-7f, -10f, 0f, -13.6f, 7f, -10f, 0f, 0f)
        fond(hex("#FBF3E8")); poly(-6.8f, -9.4f, -1f, -6.4f, 0f, 0f); poly(6.8f, -9.4f, 1f, -6.4f, 0f, 0f)
        fond(hex("#22201E"))
        val cligne = if (t % 1.9f < .12f) .15f else .8f
        ovale(-2.6f, -8.2f, .8f, cligne); ovale(2.6f, -8.2f, .8f, cligne); ovale(0f, -.8f, 1.2f, 1f)
        c.restore()
    }

    private fun chouette(t: Float, f: Float) {
        plume(hex("#6B4E33"), 1.6f, f); ligne(-9f, 0f, 9f, -1f)
        // Elle tourne la tête, tout le corps immobile.
        fond(hex("#9A7B5A"), f); ovale(0f, -6f, 4.6f, 6f)
        fond(hex("#7C6045"), f); ovale(-4f, -5.4f, 1.6f, 4.6f); ovale(4f, -5.4f, 1.6f, 4.6f)
        val g = sin(t * 1.3f) * 1.5f
        fond(hex("#A98A66"), f); ovale(g * .3f, -12f, 4.8f, 4f)
        fond(hex("#F0E2C8"), f); ovale(-1.9f + g, -12f, 2.1f, 2.4f); ovale(1.9f + g, -12f, 2.1f, 2.4f)
        val o = if (t % 2.2f < .14f) .15f else 1.15f
        plein.colorFilter = null
        fond(hex("#FFC531"), f); ovale(-1.9f + g, -12f, 1.25f, o); ovale(1.9f + g, -12f, 1.25f, o)
        fond(Color.BLACK, f); ovale(-1.9f + g, -12f, .6f, o * .6f); ovale(1.9f + g, -12f, .6f, o * .6f)
        fond(hex("#D8A13A"), f); poly(g - .7f, -11f, g + .7f, -11f, g, -9.4f)
    }

    /** L'ombre de l'arbre tourne avec le soleil : une journée en cinq secondes. */
    private fun ombre(t: Float, f: Float) {
        val a = -1.1f + 2.2f * t / 5f
        fond(hex("#2E4A2A"), .34f * f)
        c.save(); c.rotate(Math.toDegrees(a.toDouble()).toFloat()); ovale(0f, 15f, 7f, 15f + 6f * abs(a)); c.restore()
        fond(hex("#FFD34E"), f); val sx = -sin(a) * -30f; val sy = -cos(a) * 30f
        ovale(sx, sy, 3.6f, 3.6f)
        plume(hex("#FFD34E"), 1f, f)
        for (k in 0 until 8) { val b = k * PI.toFloat() / 4f + t; ligne(sx + cos(b) * 5f, sy + sin(b) * 5f, sx + cos(b) * 7f, sy + sin(b) * 7f) }
    }

    private fun vent(t: Float) {
        for (k in 0 until 16) {
            val u = t / 3f * 1.5f - .5f * tirer(k, 5)
            if (u <= 0f || u >= 1f) continue
            val px = -50f + 110f * u
            val py = -26f + 34f * tirer(k, 6) + sin(u * 9f + k) * 5f
            c.save(); c.translate(px, py); c.rotate(u * 500f + k * 40f)
            fond(intArrayOf(hex("#8DB255"), hex("#C9B23F"), hex("#6E9440"))[k % 3], sin(u * PI.toFloat()) * 1.2f)
            ovale(0f, 0f, 2.3f, 1.1f)
            c.restore()
        }
        for (k in 0..2) {
            val u = rampe(t, .2f * k, 1.6f + .4f * k)
            if (u <= 0f || u >= 1f) continue
            plume(Color.WHITE, 1f, .8f * sin(u * PI.toFloat()))
            val px = -46f + 92f * u; val py = -18f + k * 11f
            forme.rewind(); forme.moveTo(px - 16f, py); forme.quadTo(px - 4f, py - 4f, px + 6f, py); forme.quadTo(px + 12f, py + 3f, px + 9f, py - 3f)
            c.drawPath(forme, trait)
        }
    }

    /** Ce n'étaient pas des feuilles : l'arbre entier s'envole. */
    private fun envol(t: Float) {
        for (k in 0 until 26) {
            val r = tirer(k, 7); val depart = .15f + .9f * tirer(k, 8)
            val px0 = -13f + 26f * r; val py0 = -12f + 20f * tirer(k, 9)
            val u = (t - depart) / 3.6f
            if (u >= 1f) continue
            val v = u.coerceAtLeast(0f)
            val a = -PI.toFloat() / 2f + (r - .5f) * 2.1f
            oiseau(
                px0 + cos(a) * 95f * v * v + 30f * v, py0 + sin(a) * 110f * v,
                .8f + .5f * tirer(k, 10), if (u <= 0f) .2f else sin(t * 17f + k * 2f), hex("#4B5A2F"), rampe(1f - v, 0f, .25f) * rampe(t, 0f, .2f)
            )
        }
    }

    // ---- La cathédrale

    private fun pigeons(t: Float, f: Float) {
        for (k in 0 until 6) {
            val a = t * (1f + .12f * k) + k * 1.05f
            oiseau(cos(a) * (24f + 4f * (k % 3)), -34f + sin(a) * 9f - 3f * (k % 2), 1f, sin(t * 9f + k), hex("#5C6A78"), f)
        }
    }

    private fun ballon(t: Float, f: Float) {
        val px = -26f + 52f * t / 8f; val py = -22f - 30f * sin(t / 8f * PI.toFloat() * .8f)
        c.save(); c.translate(px, py); c.rotate(sin(t * 1.2f) * 3f)
        val bandes = intArrayOf(hex("#ED2939"), Color.WHITE, hex("#00A1DE"))
        forme.rewind(); forme.addOval(-9f, -20f, 9f, -1f, Path.Direction.CW); forme.moveTo(-6.6f, -5f); forme.lineTo(6.6f, -5f); forme.lineTo(2.2f, 3f); forme.lineTo(-2.2f, 3f); forme.close()
        fond(bandes[0], f); c.drawPath(forme, plein)
        c.save(); c.clipPath(forme)
        fond(bandes[1], f); ovale(0f, -9f, 5.6f, 14f)
        fond(bandes[2], f); ovale(0f, -9f, 2.2f, 14f)
        c.restore()
        plume(hex("#6B4E33"), .6f, f); ligne(-2f, 3f, -1.6f, 7f); ligne(2f, 3f, 1.6f, 7f)
        fond(hex("#8A5A2B"), f); rect(-2.2f, 7f, 4.4f, 3.2f)
        // Le brûleur souffle de temps en temps.
        if (t % 2f < .5f) { plein.colorFilter = null; fond(hex("#FFB02E"), f); poly(-1f, 5f, 1f, 5f, 0f, 1.4f) }
        c.restore()
    }

    private fun lumiere(t: Float, f: Float) {
        for (k in 0 until 7) {
            val e = f * (.55f + .45f * sin(t * 2f + k * 1.9f))
            val px = -18f + 6f * k; val py = -2f - 9f * sin(k / 6f * PI.toFloat())
            fond(Nuit.lampe, .28f * e); ovale(px, py, 5f, 5f)
            fond(Nuit.lampe, e); ovale(px, py, 1.5f, 1.5f)
        }
    }

    private fun musique(t: Float) {
        for (k in 0 until 7) {
            val u = (t - k * .5f) / 2.2f
            if (u <= 0f || u >= 1f) continue
            val px = (if (k % 2 == 0) -1 else 1) * (4f + 16f * u) + sin(u * 8f + k) * 3f
            val py = -6f - 40f * u
            val a = sin(u * PI.toFloat()) * 1.3f
            val coul = intArrayOf(hex("#5E35B1"), hex("#C2185B"), hex("#00695C"))[k % 3]
            fond(coul, a); ovale(px, py, 2f, 1.5f)
            plume(coul, 1f, a); ligne(px + 1.7f, py, px + 1.7f, py - 7f); ligne(px + 1.7f, py - 7f, px + 4.4f, py - 5.2f)
        }
    }

    private fun artifice(t: Float) {
        // Le ciel s'assombrit un peu : un feu d'artifice en plein jour ne se verrait pas.
        val soir = rampe(t, 0f, .5f) * rampe(7f - t, 0f, .8f)
        for (r in 1..5) { fond(hex("#1B2140"), .17f * soir); ovale(0f, -46f, 22f + r * 9f, 16f + r * 7f) }
        for (k in 0 until 11) {
            val t0 = .3f + k * .44f
            val monte = rampe(t, t0, t0 + .55f)
            if (monte <= 0f) continue
            val px = -34f + 68f * tirer(k, 11); val py = -30f - 30f * tirer(k, 12)
            val coul = intArrayOf(hex("#FF5A5F"), hex("#FFD34E"), hex("#5AC8FA"), hex("#FFFFFF"), hex("#9BE58A"))[k % 5]
            if (monte < 1f) {
                plume(hex("#FFE9B0"), 1.1f, .9f); ligne(px * monte, py * monte + 5f, px * monte, py * monte)
                continue
            }
            val u = (t - t0 - .55f) / 1.5f
            if (u >= 1f) continue
            val r = 17f * (1f - (1f - u) * (1f - u))
            for (i in 0 until 14) {
                val a = i * 2f * PI.toFloat() / 14f + k
                val ex = px + cos(a) * r; val ey = py + sin(a) * r + 9f * u * u
                // Un cerne sombre : le blanc et le jaune se voient aussi en plein jour.
                plume(hex("#1B2140"), 3.2f, .5f * (1f - u)); ligne(px + cos(a) * r * .45f, py + sin(a) * r * .6f + 7f * u * u, ex, ey)
                plume(coul, 1.9f, 1.5f * (1f - u)); ligne(px + cos(a) * r * .45f, py + sin(a) * r * .6f + 7f * u * u, ex, ey)
            }
        }
    }

    // ---- Le haut fourneau

    private fun ouvrier(t: Float, f: Float) {
        val px = -20f + 30f * rampe(t, 0f, 3.4f)
        val marche = t < 3.4f
        val p = if (marche) sin(t * 8f) * 2.2f else 0f
        plume(hex("#3B4A63"), 1.8f, f); ligne(px, -5f, px - p, 0f); ligne(px, -5f, px + p, 0f)
        fond(hex("#4F6A94"), f); boite.set(px - 2.5f, -12f, px + 2.5f, -4.6f); c.drawRoundRect(boite, 1.6f, 1.6f, plein)
        plume(hex("#4F6A94"), 1.5f, f)
        // Arrivé, il salue du casque.
        val salut = rampe(t, 3.6f, 4f) * (1f - rampe(t, 5f, 5.4f))
        ligne(px + 1.8f, -11f, px + 4f + salut, -7f - 10f * salut); ligne(px - 1.8f, -11f, px - 3.4f - p * .4f, -6.6f)
        fond(hex("#E9B98F"), f); ovale(px, -14.4f, 2.2f, 2.4f)
        c.save(); c.translate(px + 4.6f * salut, -15f - 4f * salut)
        fond(hex("#F2B705"), f); boite.set(-3f, -3.4f, 3f, 2.6f); c.drawArc(boite, 180f, 180f, true, plein); rect(-3.5f, -.6f, 7f, 1f)
        c.restore()
    }

    private fun coeur(t: Float) {
        for (k in 0..2) {
            val u = (t - k * 1f) / 3f
            if (u <= 0f || u >= 1f) continue
            val e = 2.6f + 7f * u
            c.save(); c.translate(sin(u * 5f + k) * 4f, -20f - 22f * u); c.scale(e, e)
            fond(hex("#E5738A"), sin(u * PI.toFloat()) * 1.1f)
            forme.rewind(); forme.moveTo(0f, .9f)
            forme.cubicTo(-1.5f, -.1f, -.9f, -1.2f, 0f, -.45f); forme.cubicTo(.9f, -1.2f, 1.5f, -.1f, 0f, .9f)
            c.drawPath(forme, plein)
            c.restore()
        }
    }

    private fun chaleur(t: Float, f: Float) {
        fond(hex("#FF8A1F"), (.24f + .08f * sin(t * 6f)) * f); ovale(0f, -8f, 20f, 17f)
        fond(hex("#FFD34E"), .28f * f); ovale(0f, -6f, 11f, 10f)
        for (k in -2..2) {
            plume(hex("#FFB347"), 1.2f, f * .9f)
            forme.rewind()
            for (i in 0..8) { val h = -16f - i * 2.6f; val px = k * 6f + sin(i * .9f - t * 5f + k) * 1.8f; if (i == 0) forme.moveTo(px, h) else forme.lineTo(px, h) }
            c.drawPath(forme, trait)
        }
    }

    private fun eclair(t: Float) {
        fond(hex("#6E7885"), rampe(t, 0f, .3f) * rampe(2.6f - t, 0f, .5f))
        ovale(-7f, -52f, 9f, 6f); ovale(4f, -55f, 10f, 7.4f); ovale(12f, -51f, 7f, 5f)
        val coup = (t > .5f && t < .72f) || (t > .9f && t < 1.3f)
        if (!coup) return
        fond(hex("#FFF3B0"), .35f); ovale(0f, -30f, 22f, 28f)
        fond(hex("#FFD21F")); poly(3f, -48f, -6f, -32f, -.6f, -32f, -4f, -20f, 7f, -37f, 1.4f, -37f, 6f, -48f)
    }

    /** La locomotive d'autrefois longe le haut fourneau et s'en va dans sa vapeur. */
    private fun vapeur(t: Float, f: Float) {
        // Elle sort de derrière le fourneau : plus tôt, elle passerait sur le jalon.
        val px = -6f + 84f * t / 8f
        for (k in 0 until 9) {
            val u = (t * .9f + k / 9f) % 1f
            fond(hex("#E8E6E1"), f * .85f * (1f - u)); ovale(px + 9f - 30f * u, -15f - 20f * u, 2f + 6f * u, 1.8f + 4.6f * u)
        }
        fond(hex("#2B3A33"), f); boite.set(px - 6f, -9f, px + 11f, -2.6f); c.drawRoundRect(boite, 2f, 2f, plein)
        rect(px - 13f, -13f, 8f, 10.4f); rect(px + 7.4f, -14f, 2.8f, 6f); rect(px + 6.8f, -15f, 4f, 1.4f)
        fond(hex("#F3D58A"), f); rect(px - 11f, -11f, 4f, 3.6f)
        fond(hex("#A83232"), f); rect(px - 14f, -3.2f, 27f, 1.4f); poly(px + 11f, -3f, px + 15f, 0f, px + 11f, 0f)
        for (w in floatArrayOf(-10f, -3f, 3f, 9f)) {
            val r = if (w == -3f || w == 3f) 2.6f else 2f
            fond(hex("#1E2422"), f); ovale(px + w, -r + .4f, r, r)
            plume(hex("#C7CBC8"), .6f, f); val a = px / r
            ligne(px + w - cos(a) * r * .8f, -r + .4f - sin(a) * r * .8f, px + w + cos(a) * r * .8f, -r + .4f + sin(a) * r * .8f)
        }
        // Un wagon de minerai la suit.
        fond(hex("#6B4A3A"), f); poly(px - 30f, -9f, px - 16f, -9f, px - 17.6f, -2.6f, px - 28.4f, -2.6f)
        fond(hex("#9A4B2B"), f); ovale(px - 23f, -9f, 6f, 2.4f)
        fond(hex("#1E2422"), f); ovale(px - 27f, -1.5f, 1.9f, 1.9f); ovale(px - 19f, -1.5f, 1.9f, 1.9f)
    }

    // ---- Partout

    private fun neige(t: Float, f: Float) {
        for (k in 0 until 26) {
            val u = (t * (.24f + .14f * tirer(k, 13)) + tirer(k, 14)) % 1f
            val px = -24f + 48f * tirer(k, 15) + sin(t * 1.6f + k) * 2.4f
            val r = 1f + .9f * tirer(k, 16); val a = f * sin(u * PI.toFloat()) * 1.4f
            // Un fond gris-bleu : blanc sur blanc, le flocon se perdrait l'hiver.
            fond(hex("#8FA7B8"), a * .5f); ovale(px + .4f, -46f + 50f * u + .5f, r + .3f, r + .3f)
            fond(Color.WHITE, a); ovale(px, -46f + 50f * u, r, r)
        }
    }

    private fun soleil(t: Float, f: Float) {
        for (k in 0 until 9) {
            val e = sin((t * 1.1f + tirer(k, 17)) % 1f * PI.toFloat()) * f
            val px = -17f + 34f * tirer(k, 18); val py = -18f + 22f * tirer(k, 19); val r = 2f + 4f * e
            plume(hex("#FFC83D"), 1.9f, e * .9f); ligne(px - r, py, px + r, py); ligne(px, py - r, px, py + r)
            plume(Color.WHITE, .8f, e); ligne(px - r * .8f, py, px + r * .8f, py); ligne(px, py - r * .8f, px, py + r * .8f)
        }
    }

    // ---- Ce qui reste

    private fun canard(t: Float) {
        val px = sin(t * .35f) * 7f; val sens = if (cos(t * .35f) >= 0f) 1f else -1f
        c.save(); c.translate(px, sin(t * 2f) * .4f); c.scale(sens, 1f)
        plume(Color.WHITE, .7f, .7f); ligne(-9f, 1.6f, -5f, .8f); ligne(-9f, -.6f, -5f, .2f)
        fond(hex("#9C8B78")); ovale(0f, -1.6f, 5f, 2.7f); poly(-4f, -2.6f, -7f, -4.4f, -4.4f, -.4f)
        fond(hex("#6E5B4A")); ovale(3.2f, -3f, 1.6f, 2f)
        fond(hex("#1F6B4A")); ovale(4.4f, -5.6f, 2f, 1.9f)
        fond(Color.WHITE); rect(2.9f, -4.1f, 2.6f, .7f)
        fond(hex("#E5B32A")); poly(6.1f, -5.8f, 9f, -5f, 6.1f, -4.6f)
        fond(Color.BLACK); ovale(5f, -6.1f, .4f, .4f)
        c.restore()
    }

    private fun nid(t: Float) {
        for (k in -1..1) {
            val crie = sin(t * 5f + k * 2f) > .2f && t % 7f < 3f
            fond(hex("#8C6B4A")); ovale(k * 2.8f, -4f - (if (crie) 1.2f else 0f), 1.5f, 1.6f)
            fond(hex("#F2A52B")); if (crie) poly(k * 2.8f - .9f, -5.8f, k * 2.8f + .9f, -5.8f, k * 2.8f, -4.2f)
        }
        fond(hex("#6B4E33")); boite.set(-6f, -7f, 6f, 1.6f); c.drawArc(boite, 0f, 180f, true, plein)
        plume(hex("#A07B4F"), .8f); ligne(-5.6f, -2.2f, 5.4f, -1.4f); ligne(-5f, -.6f, 4.8f, -2f); ligne(-3.6f, .8f, 3.8f, -.2f)
    }

    private fun etoile(t: Float) {
        plein.colorFilter = null
        val e = .8f + .2f * sin(t * 2f)
        fond(hex("#FFD34E"), .3f * e); ovale(0f, 0f, 6.4f, 6.4f)
        forme.rewind()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) 4.4f else 1.9f; val a = -PI.toFloat() / 2f + i * PI.toFloat() / 5f
            if (i == 0) forme.moveTo(cos(a) * r, sin(a) * r) else forme.lineTo(cos(a) * r, sin(a) * r)
        }
        forme.close(); fond(hex("#F7B500")); c.drawPath(forme, plein)
    }

    private fun fleur(t: Float) {
        c.save(); c.rotate(sin(t * 1.4f) * 5f)
        plume(hex("#4E7A38"), 1.1f); ligne(0f, 0f, 0f, -8f)
        fond(hex("#5E8F45")); ovale(2.2f, -3f, 2.2f, 1f)
        fond(hex("#E2574C"))
        for (k in 0 until 5) { val a = k * 2f * PI.toFloat() / 5f - PI.toFloat() / 2f; ovale(cos(a) * 2.3f, -10f + sin(a) * 2.3f, 1.9f, 1.9f) }
        fond(hex("#F7C948")); ovale(0f, -10f, 1.5f, 1.5f)
        c.restore()
    }

    private companion object {
        /** Ce qui occupe déjà le ciel, ou court d'un bord à l'autre ; le reste grandit, pour se voir sous un doigt. */
        val GRANDES = setOf(Sorte.BALLON, Sorte.ARTIFICE, Sorte.PIGEONS, Sorte.VAPEUR, Sorte.ENVOL, Sorte.VENT, Sorte.PLUIE, Sorte.NEIGE, Sorte.ETOILE, Sorte.ECLAIR,
            Sorte.MOUETTES, Sorte.AVION, Sorte.DRAGON, Sorte.ESSAIM, Sorte.NUAGE, Sorte.MAISON_VOLANTE, Sorte.FILANTE, Sorte.FANION)

        val LUMINEUSES = setOf(
            Sorte.LUNE, Sorte.LUMIERE, Sorte.ARTIFICE, Sorte.CHALEUR, Sorte.ECLAIR, Sorte.ETOILE, Sorte.SOLEIL, Sorte.MUSIQUE,
            Sorte.FILANTE, Sorte.FANTOME, Sorte.MOUTONS
        )
    }
}
