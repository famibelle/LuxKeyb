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
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

/**
 * Ce qui vit **sur l'eau** : le courant, les rides du Stauséi et son bateau,
 * le trop-plein du barrage, la chute du Schéissendëmpel, la péniche.
 *
 * Peint entre le sol et la forêt ([VieDuChemin.coucheDeLEau]), et non
 * par-dessus la carte : l'eau passe sous les arbres et sous les ponts, et ce
 * qui bouge dessus aussi. Tout y avance **le long du fil** ([Fil]), à la
 * distance parcourue : rien ne s'étire ni ne sort du lit dans un coude
 * (remarques du propriétaire, 2027-01-01).
 *
 * Rien n'est tiré au hasard à l'image : au même temps, la même scène.
 */
internal class VieDeLEau(private val d: Float) {

    private val pinceau = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val forme = Path()
    private val boite = RectF()

    private var nuit = false
    private var haut = 0f
    private var bas = 0f
    private var vent = 0f
    private var houle = 0f

    // Où sont les bateaux, et depuis quand ils ont corné.
    var xPeniche = PARTI
        private set
    var yPeniche = PARTI
        private set
    var xBateau = PARTI
        private set
    var yBateau = PARTI
        private set

    /** La péniche et le bateau sont-ils en vue ? */
    val peniche: Boolean get() = xPeniche != PARTI
    val bateau: Boolean get() = xBateau != PARTI

    // Le lac où tourne le bateau, pour savoir où un doigt l'appelle.
    private var lac: Retenue? = null
    private var tour = 0f
    private var corneDeLaPeniche = Float.MAX_VALUE
    private var corneDuBateau = Float.MAX_VALUE

    fun avancer(dt: Float) {
        if (corneDeLaPeniche < CORNE) corneDeLaPeniche += dt
        if (corneDuBateau < CORNE) corneDuBateau += dt
        if (crue < CRUE) crue += dt
    }

    /** La chute du Schéissendëmpel gonfle un instant, et le soleil y met un arc-en-ciel. */
    fun gonfler() { if (crue >= CRUE) crue = 0f }
    private var crue = Float.MAX_VALUE

    fun surLaChute(eaux: Eaux, x: Float, y: Float): Boolean {
        eaux.fils.getValue(1).lire(eaux.cascade + 10f * d, 0f, lu)
        return hypot(x - lu[0], y - lu[1]) < 28f * d
    }

    fun surLaPeniche(x: Float, y: Float) = abs(x - xPeniche) < 20f * d && abs(y - yPeniche) < 30f * d
    fun surLeBateau(x: Float, y: Float) = hypot(x - xBateau, y - yBateau) < 22f * d

    /** Un coup de corne : une bouffée de vapeur, et l'eau qui en frémit. */
    fun corner(peniche: Boolean) { if (peniche) corneDeLaPeniche = 0f else corneDuBateau = 0f }

    /** La vapeur de la corne, en repère de la carte : elle part avec le vent. */
    private fun vapeur(canvas: Canvas, x: Float, y: Float, age: Float) {
        for (k in 0 until 5) {
            val a = (age - k * .16f) / 1.3f
            if (a <= 0f || a >= 1f) continue
            canvas.drawCircle(
                x + (sin(k * 2.3f) * 3f * a + vent * 16f * a) * d, y - (4f + 20f * a) * d,
                (2.4f + 6f * a) * d, chose(blanc, (1f - a) * .95f)
            )
        }
    }

    // De quoi lire le fil sans rien allouer à l'image.
    private val p = FloatArray(4)
    private val q = FloatArray(4)
    private val lu = FloatArray(4)
    private val bords = FloatArray(36)

    private val ecume = Color.parseColor("#F4FAFC")
    private val ecumeDeNuit = Color.parseColor("#B9CCDD")
    private val veine = Color.parseColor("#8DB9D1")
    private val ombreDansLEau = Color.parseColor("#24424F")
    private val blanc = Color.parseColor("#F7F4EC")
    private val vitre = Color.parseColor("#31505F")
    private val toile = Color.parseColor("#D8CFC0")
    private val coque = Color.parseColor("#33414D")
    private val liston = Color.parseColor("#B23A3A")
    private val fondDeCale = Color.parseColor("#4A3A30")
    private val panneau = Color.parseColor("#A9793F")
    private val panneauClair = Color.parseColor("#CFA063")
    private val treuil = Color.parseColor("#D9D4C8")
    private val arcEnCiel = intArrayOf(
        Color.parseColor("#E4574C"), Color.parseColor("#F29B38"), Color.parseColor("#F4D84E"),
        Color.parseColor("#62B567"), Color.parseColor("#4F97D1"), Color.parseColor("#8A6BBE")
    )
    private val pavillon = intArrayOf(
        Color.parseColor("#ED2939"), Color.WHITE, Color.parseColor("#00A1DE")
    )

    /**
     * Peint ce qui se voit entre [haut] et [bas].
     *
     * [temps] est celui des bateaux ; [course] celui de l'eau, qui va plus
     * vite un instant quand on secoue le téléphone. Le [vent] (de -1 à 1)
     * pousse les bateaux et les couche ; la [houle] (de 0 à 1) les fait tanguer.
     */
    fun dessiner(
        canvas: Canvas, eaux: Eaux, temps: Float, course: Float, nuit: Boolean, haut: Float, bas: Float,
        vent: Float = 0f, houle: Float = 0f, heureDeLaPeniche: Float = temps, heureDuBateau: Float = temps
    ) {
        xPeniche = PARTI; yPeniche = PARTI; xBateau = PARTI; yBateau = PARTI
        this.vent = vent
        this.houle = houle
        this.nuit = nuit
        this.haut = haut
        this.bas = bas
        for (region in eaux.fils.keys) {
            if (eaux.bas(region) < haut - 60f * d || eaux.haut(region) > bas + 60f * d) continue
            courant(canvas, eaux, region, course)
            when (region) {
                1 -> cascade(canvas, eaux, course)
                2 -> barrages(canvas, eaux, temps, course, heureDuBateau)
                3 -> peniche(canvas, eaux, temps, heureDeLaPeniche)
            }
        }
    }

    // ---- Les pinceaux : les choses passent sous le clair de lune, la lumière non

    private fun chose(couleur: Int, opacite: Float = 1f): Paint = pinceau.apply {
        colorFilter = if (nuit) Nuit.filtre else null
        color = couleur
        alpha = octet(opacite)
    }

    /** L'éclat de l'eau : le soleil le jour, la lune la nuit, plus douce. */
    private fun eclat(opacite: Float): Paint = pinceau.apply {
        colorFilter = null
        color = if (nuit) Nuit.lune else Color.WHITE
        alpha = octet(if (nuit) opacite * .62f else opacite)
    }

    private fun mousse(opacite: Float): Paint = pinceau.apply {
        colorFilter = null
        color = if (nuit) ecumeDeNuit else ecume
        alpha = octet(if (nuit) opacite * .85f else opacite)
    }

    private fun octet(opacite: Float) = (opacite * 255f).toInt().coerceIn(0, 255)

    private fun feu(canvas: Canvas, x: Float, y: Float, r: Float, couleur: Int) {
        pinceau.colorFilter = null
        pinceau.color = couleur
        pinceau.alpha = 26
        canvas.drawCircle(x, y, r * 4.6f, pinceau)
        pinceau.alpha = 54
        canvas.drawCircle(x, y, r * 2.6f, pinceau)
        pinceau.alpha = 255
        canvas.drawCircle(x, y, r, pinceau)
    }

    private fun alea(i: Int, k: Int): Float {
        var h = (i * 73856093) xor (k * 19349663)
        h = h xor (h ushr 13)
        h *= 1274126177
        h = h xor (h ushr 16)
        return (h and 0xFFFF) / 65535f
    }

    private fun visible(y: Float, marge: Float = 40f) = y > haut - marge * d && y < bas + marge * d

    // ---- Le courant

    /**
     * Des filets clairs, effilés aux deux bouts, qui naissent, suivent le
     * cours et s'éteignent. Le milieu va plus vite que les rives, et ils ne
     * renaissent pas au même endroit : l'œil ne lit ni file ni tiret.
     */
    private fun courant(canvas: Canvas, eaux: Eaux, region: Int, course: Float) {
        val fil = eaux.fils.getValue(region)
        val largeur = eaux.largeurDe(region)
        val fleuve = region == 3
        val n = (fil.longueur / ((if (fleuve) 15f else 20f) * d)).toInt()
        for (k in 0 until n) {
            val cote = alea(k, 700 + region) * 2f - 1f
            val vitesse = (if (fleuve) 13f else 19f) * d * (1f - .55f * cote * cote)
            val vie = 3.2f + alea(k, 710 + region) * 2.6f
            val c = course / vie + alea(k, 720 + region)
            val tour = floor(c)
            val age = c - tour
            val s = (k + alea(k * 31 + tour.toInt(), 730 + region)) / n * fil.longueur +
                (age - .5f) * vie * vitesse
            fil.lire(s, 0f, p)
            if (!visible(p[1])) continue
            // Un lac ne court pas, et la chute a son écume.
            if (region == 2 && eaux.retenues.any {
                    s > it.mur - it.longueur * .93f - 26f * d && s < it.mur + 9f * d
                }) continue
            if (region == 1 && abs(s - eaux.cascade - 12f * d) < 34f * d) continue
            val force = sin(PI.toFloat() * age).coerceAtLeast(0f).pow(1.3f) * .85f
            filet(
                canvas, fil, s, cote * largeur * .36f,
                (9f + alea(k, 740 + region) * 15f) * d, .9f * d + largeur * .035f, force
            )
        }
    }

    private fun filet(
        canvas: Canvas, fil: Fil, s: Float, lateral: Float, longueur: Float, epais: Float, force: Float
    ) {
        for (k in 0..8) {
            val f = k / 8f
            fil.lire(s + longueur * f, lateral, p)
            val l = epais / 2f * sin(PI.toFloat() * f)
            bords[k * 4] = p[0] - p[3] * l
            bords[k * 4 + 1] = p[1] + p[2] * l
            bords[k * 4 + 2] = p[0] + p[3] * l
            bords[k * 4 + 3] = p[1] - p[2] * l
        }
        forme.rewind()
        forme.moveTo(bords[0], bords[1])
        for (k in 1..8) forme.lineTo(bords[k * 4], bords[k * 4 + 1])
        for (k in 8 downTo 0) forme.lineTo(bords[k * 4 + 2], bords[k * 4 + 3])
        forme.close()
        canvas.drawPath(forme, eclat(force))
    }

    // ---- Le Stauséi et le barrage de l'Our

    private fun barrages(canvas: Canvas, eaux: Eaux, temps: Float, course: Float, heure: Float) {
        val fil = eaux.fils.getValue(2)
        eaux.retenues.forEachIndexed { j, r -> rides(canvas, eaux, fil, r, j, temps) }
        val stausei = eaux.retenues[0]
        if (nuit) refletDeLune(canvas, fil, stausei, temps)
        else promenade(canvas, eaux, fil, stausei, temps, heure)
        // Le trop-plein, au pied du mur, qui part avec la rivière.
        for (k in 0 until 9) {
            val a = (course * .45f + k / 9f) % 1f
            fil.lire(stausei.mur + (9f + a * 30f) * d, (alea(k, 770) - .5f) * 11f * d, p)
            canvas.drawCircle(p[0], p[1], (2.5f - a * 1.5f) * d, mousse((1f - a) * .85f))
        }
    }

    /** Un lac ne coule pas : des rides y naissent et s'y effacent sur place. */
    private fun rides(canvas: Canvas, eaux: Eaux, fil: Fil, r: Retenue, j: Int, temps: Float) {
        for (k in 0 until if (j == 0) 26 else 4) {
            val c = temps / (3.5f + alea(k, 760) * 3f) + alea(k, 761)
            val tour = floor(c).toInt()
            val age = c - tour
            val t = .06f + .8f * alea(k * 17 + tour, 762 + j)
            val demi = eaux.demiRetenue(r, t) - 8f * d
            if (demi < 3f * d) continue
            fil.lire(r.mur - t * r.longueur, 0f, p)
            val x = p[0] - p[3] * demi * (alea(k * 13 + tour, 763) * 1.7f - .85f)
            val y = p[1] + p[2] * demi * (alea(k * 13 + tour, 764) * 1.7f - .85f)
            if (!visible(y)) continue
            val l = (3f + alea(k, 765) * 5f) * d
            forme.rewind()
            forme.moveTo(x - l, y)
            forme.quadTo(x, y - 1.6f * d, x + l, y)
            val e = eclat(sin(PI.toFloat() * age) * .6f)
            trait.color = e.color
            trait.strokeWidth = 1.1f * d
            canvas.drawPath(forme, trait)
        }
    }

    /** La lune dans le lac : une colonne de traits couchés qui tremblent. */
    private fun refletDeLune(canvas: Canvas, fil: Fil, r: Retenue, temps: Float) {
        fil.lire(r.mur - r.longueur * .42f, 0f, p)
        pinceau.colorFilter = null
        pinceau.color = Nuit.lune
        for (k in 0 until 9) {
            val l = (9f - abs(k - 3) * 1.25f) * (.8f + .2f * sin(temps * 1.3f + k * 1.9f)) * d
            val x = p[0] + (6f + sin(temps * .9f + k * 1.3f) * 1.3f) * d
            val y = p[1] + (-18f + k * 4.4f) * d
            pinceau.alpha = octet((.8f - k * .07f) * .9f)
            boite.set(x - l, y, x + l, y + 1.8f * d)
            canvas.drawOval(boite, pinceau)
        }
    }

    /**
     * Le bateau de promenade du Stauséi. Il fait une boucle dans la retenue
     * et vire de bord, au lieu de reculer au bout de sa course ; la nuit, il
     * est rentré au ponton.
     */
    private fun surLeLac(eaux: Eaux, fil: Fil, r: Retenue, a: Float, sortie: FloatArray) {
        val t = .42f - .24f * cos(a)
        val large = eaux.demiRetenue(r, t) - 9f * d
        // Le vent le pousse de côté, sans jamais l'échouer.
        fil.lire(r.mur - t * r.longueur, 0f, sortie)
        val lateral = large * (.55f * sin(a) - .35f * vent * sortie[3])
        fil.lire(r.mur - t * r.longueur, lateral, sortie)
    }

    /**
     * De combien de secondes il faut avancer ou reculer la péniche, ou le
     * bateau, pour qu'il vienne vers ce point. Il reste ainsi sur son eau :
     * le doigt l'appelle, il ne le porte pas.
     */
    fun versLeDoigt(eaux: Eaux, peniche: Boolean, x: Float, y: Float): Float {
        if (peniche) {
            if (!this.peniche) return 0f
            val fil = eaux.fils.getValue(3)
            // Jamais jusqu'au bord, où elle sortirait de l'écran.
            val but = fil.distanceAuPlusPres(x, y).coerceIn(40f * d, fil.longueur - 40f * d)
            return (but - fil.distanceAuPlusPres(xPeniche, yPeniche)) / (15f * d)
        }
        val r = lac ?: return 0f
        if (!bateau) return 0f
        val fil = eaux.fils.getValue(2)
        var mieux = 0f
        var pres = Float.MAX_VALUE
        for (k in -12..12) {
            surLeLac(eaux, fil, r, tour + k * .26f, lu)
            val loin = hypot(lu[0] - x, lu[1] - y)
            if (loin < pres - .5f) { pres = loin; mieux = k * .26f }
        }
        return mieux / .11f
    }

    private fun promenade(canvas: Canvas, eaux: Eaux, fil: Fil, r: Retenue, temps: Float, heure: Float) {
        fun en(a: Float, sortie: FloatArray) = surLeLac(eaux, fil, r, a, sortie)
        lac = r
        val a = heure * .11f
        tour = a
        en(a, p)
        if (!visible(p[1])) return
        sillage(canvas, 7f, .7f, 4f) { recul, sortie -> en(a - recul * .016f, sortie) }
        en(a, p)
        en(a + .03f, q)
        xBateau = p[0]
        yBateau = p[1]
        if (corneDuBateau < CORNE) for (k in 0 until 3) {
            val age = (corneDuBateau - k * .35f) / 1.5f
            if (age <= 0f || age >= 1f) continue
            trait.color = eclat((1f - age) * .8f).color
            trait.strokeWidth = 1.2f * d
            canvas.drawCircle(xBateau, yBateau, (8f + 12f * age) * d, trait)
        }
        val cap = cap(q[0] - p[0], q[1] - p[1])
        canvas.save()
        canvas.translate(p[0], p[1])
        canvas.rotate(cap + tangage(temps, 8f) + vent * 7f)
        giter(canvas, cap)
        ombre(canvas, 3.8f, 9f)
        carene(3.8f, 9f, 0f, 0f)
        canvas.drawPath(forme, chose(blanc))
        bloc(canvas, -2.5f, -3f, 2.5f, 6f, 1.2f, vitre)
        bloc(canvas, -1.9f, -2.2f, 1.9f, -.6f, .6f, toile)
        canvas.restore()
        if (corneDuBateau < CORNE) vapeur(canvas, xBateau, yBateau, corneDuBateau)
    }

    /** Ce que la houle fait balancer un bateau, en degrés. */
    private fun tangage(temps: Float, force: Float) = sin(temps * 5.2f) * houle * force

    /** La gîte : vu d'en haut, un bateau couché est plus étroit, et il penche du côté du vent. */
    private fun giter(canvas: Canvas, cap: Float) {
        val travers = vent * cos(Math.toRadians(cap.toDouble())).toFloat()
        canvas.translate(travers * 1.2f * d, 0f)
        canvas.scale(1f - .2f * abs(travers), 1f)
    }

    // ---- La péniche

    /**
     * La péniche de la Moselle : une étrave en pointe, cinq cales fermées de
     * panneaux de bois, la timonerie vitrée et le pavillon à l'arrière. Posée
     * sur le fleuve par ses deux bouts, elle en prend la courbe.
     */
    private fun peniche(canvas: Canvas, eaux: Eaux, temps: Float, heure: Float) {
        val fil = eaux.fils.getValue(3)
        val demi = 23f
        val s = (heure * 15f * d + fil.longueur * .33f) % (fil.longueur + 90f * d) - 45f * d
        // Aux deux bouts, elle est encore hors de l'écran : elle n'y paraît
        // pas, sans quoi elle se poserait sur place en attendant d'entrer.
        if (s < demi * d || s > fil.longueur - demi * d) return
        // Le vent la pousse vers une rive, sans la sortir du chenal.
        fil.lire(s, 0f, p)
        val derive = -vent * p[3] * 3.4f * d
        fil.lire(s + demi * d, derive, p)
        fil.lire(s - demi * d, derive, q)
        if (!visible(p[1], 90f)) return
        val x = (p[0] + q[0]) / 2f
        val y = (p[1] + q[1]) / 2f
        xPeniche = x
        yPeniche = y
        val cap = cap(p[0] - q[0], p[1] - q[1])
        if (houle > 0f) vagues(canvas, fil, s, temps)
        if (corneDeLaPeniche < CORNE) for (k in 0 until 3) for (bout in -1..1 step 2) {
            val age = (corneDeLaPeniche - k * .35f) / 1.5f
            if (age > 0f && age < 1f) vague(canvas, fil, s + bout * (demi + 2f + 26f * age) * d, bout * 3f, (1f - age) * .9f)
        }
        sillage(canvas, demi - 3f, .85f, 5.5f) { recul, sortie -> fil.lire(s - recul * d, derive, sortie) }
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(cap + tangage(temps, 3.4f) + vent * 4f)
        giter(canvas, cap)
        ombre(canvas, 5.6f, demi)
        carene(5.6f, demi, 0f, 0f)
        canvas.drawPath(forme, chose(coque))
        carene(5.6f, demi, 1f, 0f)
        canvas.drawPath(forme, chose(liston))
        carene(5.6f, demi, 1.9f, .4f)
        canvas.drawPath(forme, chose(fondDeCale))
        for (k in 0 until 5) {
            val h = -12f + k * 4.9f
            bloc(canvas, -3.1f, h, 3.1f, h + 4.1f, 0f, panneau)
            bloc(canvas, -3.1f, h, 3.1f, h + 1.2f, 0f, panneauClair)
            bloc(canvas, -.35f, h, .35f, h + 4.1f, 0f, panneauClair)
        }
        canvas.drawCircle(0f, -15.6f * d, 1.1f * d, chose(treuil))
        bloc(canvas, -3.5f, 13.6f, 3.5f, 20.6f, 1f, blanc)
        bloc(canvas, -3f, 14.1f, 3f, 15.9f, .5f, vitre)
        bloc(canvas, -2.6f, 17f, 2.6f, 19.6f, 0f, toile)
        val flotte = sin(temps * 3f) * .5f
        for (k in 0 until 3) {
            val g = -2.2f + k * 1.5f + flotte * .2f
            val h = 21.4f + flotte * k * .3f
            bloc(canvas, g, h, g + 1.5f, h + 3.4f, 0f, pavillon[k])
        }
        // Elle navigue de nuit : le feu de mât, la timonerie et le feu de poupe.
        if (nuit) {
            feu(canvas, 0f, -18f * d, 1.1f * d, Nuit.lune)
            pinceau.color = Nuit.lampe
            pinceau.alpha = 217
            canvas.drawRect(-2.8f * d, 14.3f * d, 2.8f * d, 15.7f * d, pinceau)
            feu(canvas, 0f, 19f * d, d, Nuit.lampe)
        }
        canvas.restore()
        // La corne est sur la timonerie, à la poupe.
        if (corneDeLaPeniche < CORNE) vapeur(canvas, x + (q[0] - x) * .7f, y + (q[1] - y) * .7f, corneDeLaPeniche)
    }

    /** Les vagues que la secousse lève sur la Moselle, autour de la péniche. */
    private fun vagues(canvas: Canvas, fil: Fil, s: Float, temps: Float) {
        for (k in -9..9) {
            val age = (temps * .9f + alea(k + 20, 790)) % 1f
            vague(canvas, fil, s + (k * 13f + age * 9f) * d, 3.4f, houle * sin(PI.toFloat() * age))
        }
    }

    /** Une crête en travers du fleuve, à la distance [s] : bombée de [bombe] dp, d'une rive à l'autre ou presque. */
    private fun vague(canvas: Canvas, fil: Fil, s: Float, bombe: Float, force: Float) {
        if (s < 0f || s > fil.longueur) return
        fil.lire(s, 0f, lu)
        if (!visible(lu[1])) return
        val demi = 8.4f * d
        val nx = -lu[3] * demi
        val ny = lu[2] * demi
        forme.rewind()
        forme.moveTo(lu[0] - nx, lu[1] - ny)
        forme.quadTo(lu[0] + lu[2] * bombe * 2f * d, lu[1] + lu[3] * bombe * 2f * d, lu[0] + nx, lu[1] + ny)
        trait.color = eclat(force.coerceIn(0f, 1f) * .85f).color
        trait.strokeWidth = 1.6f * d
        canvas.drawPath(forme, trait)
    }

    /** L'angle qui tourne l'étrave, dessinée vers le haut, dans le sens donné. */
    private fun cap(dx: Float, dy: Float) = Math.toDegrees(atan2(dx.toDouble(), -dy.toDouble())).toFloat()

    private fun bloc(
        canvas: Canvas, g: Float, h: Float, dr: Float, b: Float, rayon: Float, couleur: Int
    ) {
        boite.set(g * d, h * d, dr * d, b * d)
        canvas.drawRoundRect(boite, rayon * d, rayon * d, chose(couleur))
    }

    private fun ombre(canvas: Canvas, large: Float, long: Float) {
        carene(large, long, -.6f, 1.8f)
        canvas.drawPath(forme, chose(ombreDansLEau, .28f))
    }

    /**
     * Une coque vue d'en haut, l'étrave vers le haut : en pointe devant,
     * carrée derrière. [large] et [long] sont ses demi-mesures en dp, [retrait]
     * ce qu'on en rentre pour peindre l'intérieur, [bas] de combien on la descend.
     */
    private fun carene(large: Float, long: Float, retrait: Float, bas: Float) {
        val l = large * d
        val m = retrait * d
        val y = bas * d
        val proue = -long * d
        val poupe = long * d - m + y
        val coin = 2f * d
        forme.rewind()
        forme.moveTo(0f, proue + m * 1.6f + y)
        forme.cubicTo(l * .75f - m, proue + l * 1.1f + y, l - m, proue + l * 1.9f + y, l - m, proue + l * 2.8f + y)
        forme.lineTo(l - m, poupe - coin)
        forme.quadTo(l - m, poupe, l - coin - m, poupe)
        forme.lineTo(-l + coin + m, poupe)
        forme.quadTo(-l + m, poupe, -l + m, poupe - coin)
        forme.lineTo(-l + m, proue + l * 2.8f + y)
        forme.cubicTo(-l + m, proue + l * 1.9f + y, -l * .75f + m, proue + l * 1.1f + y, 0f, proue + m * 1.6f + y)
        forme.close()
    }

    /**
     * Le sillage : deux lignes qui s'ouvrent en V sur le chemin que le bateau
     * vient de faire, et non trois barres collées à sa poupe. [en] donne sa
     * position d'il y a tant de dp.
     */
    private inline fun sillage(
        canvas: Canvas, demi: Float, force: Float, ouvre: Float, en: (Float, FloatArray) -> Unit
    ) {
        trait.strokeWidth = 1.3f * d
        // Bouts coupés : ronds, ils se recouvrent et font un pointillé.
        trait.strokeCap = Paint.Cap.BUTT
        for (k in 0 until 11) {
            en(demi + k * 2.6f, p)
            en(demi + (k + 1) * 2.6f, q)
            val dx = p[0] - q[0]
            val dy = p[1] - q[1]
            val l = hypot(dx, dy).coerceAtLeast(.001f)
            val pres = (2f + k / 11f * ouvre) * d
            val loin = (2f + (k + 1) / 11f * ouvre) * d
            trait.color = eclat((1f - k / 11f) * force).color
            for (c in -1..1 step 2) {
                val nx = -dy / l * c
                val ny = dx / l * c
                canvas.drawLine(p[0] + nx * pres, p[1] + ny * pres, q[0] + nx * loin, q[1] + ny * loin, trait)
            }
        }
        trait.strokeCap = Paint.Cap.ROUND
    }

    // ---- Le Schéissendëmpel

    /**
     * La chute : trois filets sautent le seuil entre les blocs de grès, en
     * travers du courant, l'écume roule dans la vasque et s'en va avec l'eau.
     */
    private fun cascade(canvas: Canvas, eaux: Eaux, course: Float) {
        val fil = eaux.fils.getValue(1)
        val s = eaux.cascade
        fil.lire(s, 0f, p)
        if (!visible(p[1], 90f)) return
        for (j in 0 until 3) {
            val lateral = (j - 1) * 9.6f
            val large = when (j) { 0 -> 5f; 1 -> 3.6f; else -> 4.6f }
            for (k in 0..6) {
                fil.lire(s + (-4f + k * 3.4f) * d, lateral * (1f - k * .03f) * d, p)
                val l = large / 2f * (1f + k * .09f) * d
                bords[k * 4] = p[0] - p[3] * l
                bords[k * 4 + 1] = p[1] + p[2] * l
                bords[k * 4 + 2] = p[0] + p[3] * l
                bords[k * 4 + 3] = p[1] - p[2] * l
            }
            forme.rewind()
            forme.moveTo(bords[0], bords[1])
            for (k in 1..6) forme.lineTo(bords[k * 4], bords[k * 4 + 1])
            for (k in 6 downTo 0) forme.lineTo(bords[k * 4 + 2], bords[k * 4 + 3])
            forme.close()
            canvas.drawPath(forme, mousse(.9f))
            // Les veines bleues qui dévalent dans le blanc.
            trait.strokeWidth = d
            for (k in 0 until 3) {
                val a = (course * 1.5f + k / 3f + j * .21f) % 1f
                fil.lire(s + (-3f + a * 19f) * d, (lateral + (k - 1) * .9f) * d, p)
                fil.lire(s + (3f + a * 19f) * d, (lateral + (k - 1) * .9f) * d, q)
                trait.color = veine
                trait.alpha = octet(.75f * sin(PI.toFloat() * a))
                trait.colorFilter = if (nuit) Nuit.filtre else null
                canvas.drawLine(p[0], p[1], q[0], q[1], trait)
            }
            trait.colorFilter = null
        }
        val plus = if (crue < CRUE) sin(PI.toFloat() * crue / CRUE) else 0f
        for (k in 0 until 13) {
            val gonfle = .6f + .4f * sin(course * 2.3f + k * 1.9f)
            fil.lire(s + (18f + (k % 3) * 2.6f) * d, (k / 12f - .5f) * 25f * d, p)
            canvas.drawCircle(p[0], p[1], (1.6f + 1.5f * gonfle + 2.2f * plus) * d, mousse(.55f + .4f * gonfle))
        }
        if (plus > 0f) {
            for (k in 0 until 16) {
                val a = (course * .9f + k / 16f) % 1f
                fil.lire(s + (14f + 10f * a) * d, (k / 15f - .5f) * 34f * d, p)
                canvas.drawCircle(p[0], p[1] - sin(PI.toFloat() * a) * 15f * d, 1.5f * d, mousse(plus * (1f - a * .6f)))
            }
            // La nuit, il n'y a pas de soleil pour le faire.
            if (!nuit) {
                fil.lire(s + 12f * d, 0f, p)
                trait.strokeWidth = 2f * d
                for (k in arcEnCiel.indices) {
                    val r = (34f - k * 2f) * d
                    boite.set(p[0] - r, p[1] - r, p[0] + r, p[1] + r)
                    trait.color = arcEnCiel[k]
                    trait.alpha = octet(plus * .62f)
                    canvas.drawArc(boite, 198f, 144f, false, trait)
                }
            }
        }
        for (k in 0 until 7) {
            val a = (course * .3f + k / 7f) % 1f
            fil.lire(s + (24f + a * 34f) * d, (alea(k, 780) - .5f) * 17f * (1f - a * .7f) * d, p)
            canvas.drawCircle(p[0], p[1], (1.5f - a * .7f) * d, mousse((1f - a) * .7f))
        }
    }

    private companion object {
        /** Un bateau qu'on ne voit pas. */
        const val PARTI = -9999f

        /** Un coup de corne, en secondes. */
        const val CORNE = 2.3f

        /** La chute qui gonfle, en secondes. */
        const val CRUE = 3.6f
    }
}
