package com.example.kreyolkeyboard.chemin

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * La ville haute de Luxembourg, dans la dernière région du voyage : le
 * palais, la place d'Armes (« Plëss »), la cathédrale, le Bock et son pont de
 * grès, la Corniche sur son rempart ; en bas, l'abbaye de Neimënster et le
 * Grund. Demandée et validée sur maquette par le propriétaire le 1er janvier
 * 2027 (`maquette/voyage/ville.js`, même dossier que la direction artistique).
 *
 * Ce qu'il a fait corriger, et qu'il faut garder :
 * - **tout est d'aplomb** : le pont, le rocher et les rangées de maisons ;
 * - **une seule ligne** ([bord]) porte la crête, le mur, le parapet et le
 *   chemin de la Corniche, qui ne peut donc pas s'écarter de son rempart.
 *
 * Tout se compte en dp, depuis le haut de la carte. La ville garde sa taille
 * sur tous les écrans : elle se décale pour que son rempart reste à la même
 * part de la largeur, et ses rangées vont jusqu'au bord droit, coupées sur un
 * petit téléphone, allongées sur une tablette.
 *
 * Elle est peinte dans sa propre couche, gardée en texture ([VueChemin]) :
 * cent maisons et leurs fenêtres ne se refont pas à chaque image.
 *
 * @param largeur la largeur de la carte, en dp
 * @param route l'abscisse de la route à une hauteur, en dp
 * @param eauEn celle de l'Alzette au pied du Grund, en dp
 * @param touche un rond posé là mordrait-il sur l'eau ? en dp
 */
internal class VilleHaute(
    private val largeur: Float,
    private val route: (Float) -> Float,
    private val eauEn: (Float) -> Float,
    private val touche: (Float, Float, Float) -> Boolean
) {
    /** De combien la ville entière est poussée vers la droite. */
    val decalage = (largeur - 411f) * 0.63f
    /** Le bord droit de l'écran, vu de la ville. */
    private val droite = largeur - decalage + 13f
    /** Le Bock se resserre sur un petit écran, pour laisser lire « Gëlle Fra ». */
    private val serre = ((251f + decalage - route(GELLE_FRA) - 39f) / 78f).coerceIn(0.6f, 1f)

    private fun bx(x: Float) = if (x < 251f) 251f + (x - 251f) * serre else x

    /** Le bord du plateau, du haut de la carte au bout de la Corniche. */
    private val bord: FloatArray
    private val plateau: FloatArray
    private val bock: FloatArray
    /** Le bord, à partir du pont : c'est là que commence la Corniche. */
    private val corniche: FloatArray

    init {
        val points = mutableListOf(
            266f, -40f, 259f, 20f, 253f, 60f, 251f, 86f, 251f, 108f, 255f, 138f, 262f, 172f, 270f, 210f,
            277f, 255f, 287f, 305f, 307f, 348f, 340f, 380f, 378f, 396f, 424f, 402f
        )
        var x = 470f
        while (x < droite + 90f) { points += x; points += 403f; x += 60f }
        bord = lisse(points.toFloatArray(), false)
        plateau = bord + floatArrayOf(bord[bord.size - 2], -40f)
        corniche = bord.toList().chunked(2).filter { it[1] > 104f }.flatten().toFloatArray()
        bock = lisse(
            floatArrayOf(
                224f, 86f, 205f, 80f, 185f, 84f, 173f, 96f, 179f, 110f, 202f, 118f, 224f, 117f, 226f, 102f
            ).also { for (i in it.indices step 2) it[i] = bx(it[i]) }, true
        )
    }

    private val plein = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
    }
    /** Ce qui éclaire, hors du clair de lune. */
    private val feu = Paint(Paint.ANTI_ALIAS_FLAG)
    private val nom = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        strokeJoin = Paint.Join.ROUND
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD_ITALIC)
    }
    private val p = Path()
    private lateinit var c: Canvas
    private var nuit = false
    private var neige = 0f
    private val ete get() = neige < 0.08f

    // ---- Les outils

    private fun teinte(couleur: Int, opacite: Float = 1f) {
        plein.color = couleur
        if (opacite < 1f) plein.alpha = (opacite * 255).toInt()
    }

    private fun rect(x: Float, y: Float, l: Float, h: Float) = c.drawRect(x, y, x + l, y + h, plein)

    private fun poly(vararg q: Float) {
        p.rewind()
        p.moveTo(q[0], q[1])
        for (i in 2 until q.size step 2) p.lineTo(q[i], q[i + 1])
        p.close()
        c.drawPath(p, plein)
    }

    /** Une baie en plein cintre : le centre de son arc, son rayon, son pied. */
    private fun baie(x: Float, y: Float, r: Float, pied: Float) {
        p.rewind()
        p.addArc(x - r, y - r, x + r, y + r, 180f, 180f)
        p.lineTo(x + r, pied)
        p.lineTo(x - r, pied)
        p.close()
        c.drawPath(p, plein)
    }

    private fun ligne(q: FloatArray) = p.apply {
        rewind()
        moveTo(q[0], q[1])
        for (i in 2 until q.size step 2) lineTo(q[i], q[i + 1])
    }

    private fun tracer(q: FloatArray, couleur: Int, epaisseur: Float, bout: Paint.Cap = Paint.Cap.BUTT) {
        trait.color = couleur
        trait.strokeWidth = epaisseur
        trait.strokeCap = bout
        c.drawPath(ligne(q), trait)
    }

    private fun lumiere(x: Float, y: Float, r: Float) {
        feu.color = Nuit.lampe
        feu.alpha = 26; c.drawCircle(x, y, r * 4.6f, feu)
        feu.alpha = 54; c.drawCircle(x, y, r * 2.6f, feu)
        feu.alpha = 255; c.drawCircle(x, y, r, feu)
    }

    // ---- Ce que la carte demande pour planter ses arbres autour

    /** Un houppier posé là mordrait-il sur la ville, son rocher ou le Grund ? En dp de la carte. */
    fun occupe(x: Float, y: Float, r: Float): Boolean {
        val v = x - decalage
        if (y < 440f) {
            if (dans(plateau, v, y + 3f) || dans(bock, v, y + 3f)) return true
            if (dans(plateau, v - HAUT * PENTE, y - HAUT) || dans(bock, v, y - HAUT)) return true
            if (v > bx(222f) - r - 6f && v < 258f && y > 84f && y < 172f) return true
            if (v > bx(196f) - 46f && v < bx(196f) + 46f && y > 20f && y < 84f) return true
        }
        val a = abbaye()
        if (abs(x - a) < 34f + r * 0.3f && y > 312f && y < 374f) return true
        return GRUND.any { base ->
            y > base - 30f && y < base + 12f && debutDuGrund(base).let { x > it - 8f && x < finDuGrund(base) + 8f }
        }
    }

    // ---- La peinture

    /**
     * @param touffe peint un arbre de la carte : x, y, rayon (dp), et sa graine
     * @param corps la taille des noms, en dp
     */
    fun dessiner(
        canvas: Canvas, nuit: Boolean, corps: Float, touffe: (Float, Float, Float, Int) -> Unit
    ) {
        c = canvas
        this.nuit = nuit
        neige = Saisons.neige(REGION)
        val clair: ColorFilter? = if (nuit) Nuit.filtre else null
        plein.colorFilter = clair
        trait.colorFilter = clair
        // En bas : l'abbaye, le Grund et quelques maisons dans la vallée.
        val x = abbaye()
        // Un peu plus petite là où la rivière et le jalon se rapprochent.
        val taille = ((route(NEIMENSTER) - 27f - eauEn(345f) - 6f) / 62f).coerceIn(0.6f, 1f)
        c.save()
        c.scale(taille, taille, x, 352f)
        bati(x, 352f, 42f, 12f, 12f, 0xFFE9DFCE.toInt(), 0xFF5A6672.toInt(), 71, 2, 9, 3, false)
        tour(x - 21f, 352f, 7f, 21f, 27f, 0xFFE9DFCE.toInt())
        c.restore()
        for (base in GRUND) rangee(base, debutDuGrund(base), finDuGrund(base), 13f, 10f, (base * 3).toInt(), ferme = true)
        vallee()
        // En haut.
        c.save()
        c.translate(decalage, 0f)
        masse(plateau, if (ete) 0xFFDED6CB.toInt() else 0xFFE4E0DA.toInt(), PENTE)
        masse(bock, if (ete) 0xFFAFC79A.toInt() else 0xFFD5D8CC.toInt(), 0f)
        casemates()
        pont()
        ruine()
        laCorniche()
        place()
        quartier()
        for (i in TILLEULS.indices step 2) touffe(TILLEULS[i], TILLEULS[i + 1], 4.6f, i)
        noms(corps)
        c.restore()
    }

    /** Une masse de grès : ses lits du pied à la crête, puis son dessus. */
    private fun masse(forme: FloatArray, dessus: Int, pente: Float) {
        fun poser(de: Float) {
            c.save(); c.translate(de * pente, de); ligne(forme); p.close(); c.drawPath(p, plein); c.restore()
        }
        teinte(OMBRE, .13f)
        c.save(); c.translate(-4f, 4f); poser(HAUT); c.restore()
        var de = HAUT
        while (de > 0f) {
            val k = de / HAUT
            teinte(
                if (k > .88f) 0xFF8C8069.toInt() else if (de.toInt() % 6 == 0) 0xFFA39479.toInt()
                else LITS[(k * 2.99f).toInt()]
            )
            poser(de)
            de -= .5f
        }
        teinte(dessus)
        poser(0f)
    }

    /**
     * Ce qui est taillé dans le mur se dessine à plat, x le long du bord et y
     * vers le pied. Là où le mur se voit par la tranche, rien n'y tient droit.
     */
    private fun surMur(q: FloatArray, pas: Float, pente: Float, dessin: () -> Unit) =
        lelong(q, pas) { x, y, tx, ty ->
            if (abs(tx) < .42f) return@lelong
            c.save()
            c.concat(Matrix().apply { setValues(floatArrayOf(tx, pente, x, ty, 1f, y, 0f, 0f, 1f)) })
            dessin()
            c.restore()
        }

    /** Les ouvertures des casemates, dans le rocher du Bock. */
    private fun casemates() = surMur(bock.copyOfRange(68, 116), 10f, 0f) {
        teinte(0xFF4A3F33.toInt())
        baie(0f, 13f, 2f, 17f)
        if (nuit) lumiere(0f, 14.5f, .9f)
    }

    /** Le pont du Château, en grès rouge, entre le Bock et la ville. */
    private fun pont() {
        val a = bx(222f); val b = 254f; val m = (a + b) / 2; val k = (b - a) / 32f
        val h = PONT + 6f; val pied = 142f
        teinte(OMBRE, .15f); rect(a - 2f, pied - 1f, b - a + 2f, 4f)
        teinte(0xFFA4604F.toInt()); rect(a, h, b - a, pied - h)
        teinte(0xFF8A4D3F.toInt()); rect(a, h, 1.6f, pied - h); rect(b - 1.6f, h, 1.6f, pied - h)
        fun arche(x: Float, y: Float, r: Float, bas: Float) {
            teinte(0xFFC68471.toInt()); baie(x, y, r + 1.1f, bas)
            teinte(0xFF4B2F29.toInt()); baie(x, y, r, bas)
        }
        for (e in floatArrayOf(-9.6f, 0f, 9.6f)) arche(m + e * k, h + 7f, 2.9f * k, h + 13f)
        for (e in floatArrayOf(-7.6f, 7.6f)) arche(m + e * k, h + 24f, 5f * k, pied)
        teinte(0xFFC68471.toInt()); rect(a, h + 15f, b - a, 1f)
    }

    /** L'« Huelen Zant », la tour ruinée du Bock. */
    private fun ruine() {
        c.save()
        c.translate(bx(188f) - 180f, -13f)
        teinte(OMBRE, .15f); rect(176f, 108f, 14f, 8f)
        teinte(0xFFB5A78E.toInt())
        poly(175f, 113f, 175f, 97f, 178f, 93f, 180f, 99f, 183f, 95f, 186f, 103f, 186f, 113f)
        teinte(0xFF96876E.toInt()); poly(182f, 113f, 182f, 97f, 183f, 95f, 186f, 103f, 186f, 113f)
        teinte(0xFF4A3F33.toInt()); baie(178.5f, 103.5f, 1.5f, 107f)
        c.restore()
    }

    /** La Corniche : ses arcades, son chemin sur la crête, son parapet. */
    private fun laCorniche() {
        surMur(corniche, 9f, PENTE) {
            teinte(0xFF857660.toInt()); baie(0f, 10f, 2.9f, 22f)
            teinte(0xFF5F5342.toInt(), .5f); rect(-2.9f, 10f, 1.3f, 12f)
        }
        // Un seul chemin : il sort du Bock, passe le pont et tourne sur le rempart.
        val dedans = ArrayList<Float>()
        lelong(corniche, 3f) { x, y, tx, ty -> dedans += x + ty * 6.4f; dedans += y - tx * 6.4f }
        val chemin = lisse(
            floatArrayOf(
                bx(203f), PONT + 4f, bx(214f), PONT + 1f, bx(236f), PONT, 250f, PONT, 256.5f, PONT + 4f,
                dedans[4], dedans[5]
            ), false
        ) + dedans.drop(6).toFloatArray()
        tracer(chemin, 0xFFB09F86.toInt(), 11.4f, Paint.Cap.ROUND)
        tracer(chemin, 0xFFF3EADB.toInt(), 9.4f, Paint.Cap.ROUND)
        c.save(); c.translate(0f, .9f); tracer(corniche, 0xFF8C7D67.toInt(), 3f); c.restore()
        tracer(corniche, 0xFFE2D6C1.toInt(), 2.4f)
        // Les bancs de la promenade, ou ses lanternes la nuit.
        lelong(dedans.toFloatArray(), 27f) { x, y, tx, ty ->
            if (nuit) lumiere(x, y, 1.5f) else {
                c.save()
                c.translate(x + ty * 2.6f, y - tx * 2.6f)
                c.rotate(Math.toDegrees(atan2(ty, tx).toDouble()).toFloat())
                teinte(0xFF8A5A34.toInt()); rect(-2.6f, -.8f, 5.2f, 1.6f)
                c.restore()
            }
        }
        // Les garde-corps du pont, par-dessus le chemin.
        val a = bx(222f)
        teinte(0xFFB9705D.toInt()); rect(a + 2f, PONT - 7.2f, 249f - a, 2.2f); rect(a, PONT + 4.4f, 252f - a, 2.8f)
        teinte(0xFFD39A88.toInt()); rect(a, PONT + 4.4f, 252f - a, .9f)
    }

    /** La place d'Armes : ses terrasses et son kiosque à musique. */
    private fun place() {
        teinte(if (ete) 0xFFEFE4D2.toInt() else 0xFFF1EEE8.toInt())
        c.drawRoundRect(290f, 30f, 372f, 84f, 3f, 3f, plein)
        teinte(0xFFB9A98F.toInt(), .4f)
        for (k in 1..13) rect(290f + k * 6f, 30f, .6f, 54f)
        for (k in 1..8) rect(290f, 30f + k * 6f, 82f, .6f)
        for (k in 0 until 10) {
            // L'hiver, une terrasse sur deux est rentrée.
            if (!ete && k % 2 == 1) continue
            val x = 307f + (k % 5) * 11.6f
            val y = if (k < 5) 43f else 77f
            teinte(OMBRE, .15f); c.drawCircle(x + 1f, y + 1.8f, 3.1f, plein)
            teinte(DRAPEAU[k % 3]); c.drawCircle(x, y, 3.1f, plein)
            teinte(Color.WHITE, .35f); c.drawArc(x - 3.1f, y - 3.1f, x + 3.1f, y + 3.1f, -149f, 69f, true, plein)
            teinte(0xFF6E6558.toInt()); c.drawCircle(x, y, .6f, plein)
        }
        val x = 331f; val y = 64f
        teinte(OMBRE, .16f); c.drawOval(x - 9f, y - 2f, x + 13f, y + 8f, plein)
        teinte(0xFFD6C9B4.toInt()); c.drawOval(x - 10f, y - 3.4f, x + 10f, y + 5.4f, plein)
        teinte(0xFFF6F1E6.toInt())
        for (e in floatArrayOf(-8.4f, -4.4f, 0f, 4.4f, 8.4f)) rect(x + e - .6f, y - if (abs(e) < 5f) 6f else 8f, 1.2f, 9f)
        teinte(0xFF5E8A7D.toInt())
        p.rewind(); p.moveTo(x - 11f, y - 7f); p.quadTo(x, y - 2.5f, x + 11f, y - 7f)
        p.lineTo(x + 1.4f, y - 15f); p.lineTo(x - 1.4f, y - 15f); p.close(); c.drawPath(p, plein)
        teinte(Color.WHITE, .25f); poly(x - 11f, y - 7f, x - 1.4f, y - 15f, x - 2f, y - 5f)
        teinte(OR); c.drawCircle(x, y - 16f, 1.2f, plein)
        if (nuit) lumiere(x, y - 3f, 2f)
    }

    /** Les rangées et les monuments, du fond vers l'avant. */
    private fun quartier() {
        rue(2f, droite)
        rue(26f, 288f)
        bati(331f, 27f, 54f, 15f, 11f, 0xFFE4D9C6.toInt(), ARDOISES[0], 21, 2, 11, 5, false)
        rangee(27f, 360f, droite, 13f, 10f, 60)
        rue(54f, 286f); rangee(56f, 376f, droite, 13f, 10f, 70)
        rue(82f, 286f); rangee(84f, 376f, droite, 13f, 10f, 80)
        rue(110f, 297f); rangee(112f, 360f, droite, 13f, 10f, 90)
        rue(138f, 300f); rangee(141f, 362f, droite, 13f, 10f, 100)
        palais(331f, 142f)
        rue(184f, droite)
        // Saint-Michel, et son clocher à bulbe.
        bati(303f, 212f, 24f, 11f, 11f, 0xFFE8DCCB.toInt(), ARDOISES[0], 61, 1, 4, 0, false)
        tour(292f, 213f, 6.4f, 20f, 9f, 0xFFE8DCCB.toInt(), bulbe = true)
        rangee(213f, 372f, droite, 12f, 10f, 110)
        rangee(239f, 374f, droite, 12f, 10f, 120)
        cathedrale(334f, 262f)
        rangee(264f, 374f, droite, 12f, 10f, 130)
        rue(301f, droite); rue(327f, droite); rue(352f, droite)
    }

    /** Une rangée de la ville haute, calée sur le rempart sans le toucher. */
    private fun rue(y: Float, fin: Float) =
        rangee(y, max(bordEn(y), bordEn(y - 22f)) + if (y > 100f) 17f else 6f, fin, 13f, 10f, y.toInt())

    private fun bordEn(y: Float): Float {
        for (i in bord.indices step 2) if (bord[i + 1] >= y) return bord[i]
        return bord[bord.size - 2]
    }

    /**
     * Des maisons mitoyennes, toutes sur la même ligne. [ferme] : la rangée
     * est libre des deux bouts et s'arrête sur une maison entière.
     */
    private fun rangee(y: Float, de: Float, a: Float, h: Float, toit: Float, graine: Int, ferme: Boolean = false) {
        var x = de
        var k = graine
        while (x < a - 8f) {
            var l = 12f + alea(k, 830) * 8f
            if (a - x - l < 9f) { if (ferme && a - x > 22f) l = (a - x) / 2 else l = a - x }
            if (!ferme && x + l > largeur + 20f) l = min(l, 20f)
            bati(
                x + l / 2, y, l, h + alea(k, 832) * 4f, toit + alea(k, 833) * 2f,
                ENDUITS[k % 7], ARDOISES[k % 4], k, 0, 0, if (l > 15f) 2 else if (l > 12f) 1 else 0, true
            )
            x += l + .4f
            k++
        }
    }

    private fun fenetre(x: Float, y: Float, l: Float, h: Float, k: Int) {
        if (nuit && alea((k * 7 + x * 3 + y).toInt(), 820) > .38f) {
            feu.color = Nuit.lampe
            c.drawRect(x - l / 2, y - h, x + l / 2, y, feu)
        } else { teinte(0xFF4F5F6B.toInt()); rect(x - l / 2, y - h, l, h) }
    }

    /** Un bâtiment posé par le milieu et le pied de sa façade, sous son toit d'ardoise. */
    private fun bati(
        x: Float, y: Float, l: Float, h: Float, toit: Float, mur: Int, ardoise: Int, k: Int,
        etages: Int, baies: Int, lucarnes: Int, cheminee: Boolean
    ) {
        val a = x - l / 2; val b = x + l / 2
        teinte(OMBRE, .14f)
        poly(a + 1f, y + 1.5f, b + 1f, y + 1.5f, b + 4f, y - 1f, b + 4f, y - h - toit * .5f, b, y - h - toit)
        teinte(mur); rect(a, y - h, l, h)
        teinte(OMBRE, .13f); rect(a, y - h, l, 1.6f)
        teinte(0xFF6E6558.toInt(), .3f); rect(a, y - 1.4f, l, 1.4f)
        val e = if (etages == 0) max(1, (h / 6f).toInt()) else etages
        val n = if (baies == 0) max(1, (l / 5f).toInt()) else baies
        if (etages >= 0) for (i in 0 until e) for (j in 0 until n) {
            fenetre(a + l * (j + .5f) / n, y - h + 2.7f + (i + .62f) * (h - 2.4f) / e, 1.9f, 2.9f, k)
        }
        // Le brisis, puis le terrasson, plus clair : il regarde le ciel.
        val t = y - h; val f = t - toit * .58f; val r = min(4f, l * .12f)
        teinte(ardoise); poly(a - 1f, t + .6f, b + 1f, t + .6f, b + 1f - r, f, a - 1f + r, f)
        poly(a - 1f + r, f, b + 1f - r, f, b - r * .4f, t - toit, a + r * .4f, t - toit)
        teinte(Color.WHITE, .12f); c.drawPath(p, plein)
        if (!ete) { teinte(0xFFFBFAF7.toInt(), min(.9f, neige)); c.drawPath(p, plein) }
        teinte(Color.WHITE, .17f); rect(a - 1f + r, f - .5f, l + 2f - 2 * r, 1f)
        if (!ete) {
            // La neige descend un peu sur le brisis, en festons.
            teinte(0xFFFBFAF7.toInt(), min(.9f, neige))
            p.rewind(); p.moveTo(a - 1f + r, f - .3f); p.lineTo(b + 1f - r, f - .3f)
            for (j in 0..6) p.lineTo(
                b + 1f - r - (l + 2f - 2 * r) * j / 6f, f + toit * (.1f + .16f * alea(k * 9 + j, 821))
            )
            p.close(); c.drawPath(p, plein)
        }
        for (j in 0 until lucarnes) {
            val lx = a + l * (j + .5f) / lucarnes; val ly = t - toit * .12f
            teinte(mur); rect(lx - 1.5f, ly - 2.8f, 3f, 2.8f)
            fenetre(lx, ly - .2f, 1.4f, 1.9f, k + j)
            teinte(0xFF48545F.toInt()); poly(lx - 2.3f, ly - 2.6f, lx, ly - 4.8f, lx + 2.3f, ly - 2.6f)
        }
        if (cheminee && alea(k, 822) > .45f) {
            teinte(0xFFA36A55.toInt()); rect(b - l * .28f, t - toit - 2.4f, 2.2f, 4f)
        }
    }

    /** Une tour et sa flèche d'ardoise, ou son bulbe. */
    private fun tour(x: Float, y: Float, l: Float, h: Float, fleche: Float, mur: Int, bulbe: Boolean = false) {
        val t = y - h; val m = l / 2
        teinte(OMBRE, .14f); rect(x + m, t, 2.6f, h)
        teinte(mur); rect(x - m, t, l, h)
        teinte(OMBRE, .13f); rect(x + l * .16f, t, l * .34f, h)
        fenetre(x, t + 6f, l * .3f, 3.6f, x.toInt())
        teinte(0xFF4E5A66.toInt())
        if (bulbe) {
            p.rewind(); p.moveTo(x - m - .8f, t)
            p.cubicTo(x - l, t - 6f, x - .8f, t - 7f, x - 1.2f, t - 9f)
            p.cubicTo(x - 3.6f, t - 12f, x - .6f, t - 13f, x, t - 9f - fleche)
            p.cubicTo(x + .6f, t - 13f, x + 3.6f, t - 12f, x + 1.2f, t - 9f)
            p.cubicTo(x + .8f, t - 7f, x + l, t - 6f, x + m + .8f, t)
            p.close(); c.drawPath(p, plein)
        } else {
            poly(x - m - .9f, t + .4f, x, t - fleche, x + m + .9f, t + .4f)
            teinte(Color.WHITE, .2f); poly(x - m - .9f, t + .4f, x, t - fleche, x - l * .08f, t + .4f)
        }
        val s = t - fleche - if (bulbe) 9f else 0f
        teinte(OR); c.drawCircle(x, s, .95f, plein); rect(x - .3f, s - 3.4f, .6f, 3.4f)
    }

    /** Le palais grand-ducal : ses tourelles, son avant-corps, ses guérites. */
    private fun palais(x: Float, y: Float) {
        val mur = 0xFFDCC39B.toInt(); val toit = 0xFF56626E.toInt()
        bati(x, y, 50f, 20f, 13f, mur, toit, 31, 3, 9, 4, false)
        teinte(0xFFF3E6CC.toInt()); rect(x - 25f, y - 14f, 50f, .9f); rect(x - 25f, y - 7.8f, 50f, .9f)
        teinte(0xFFE8D3AE.toInt()); rect(x - 6f, y - 23f, 12f, 23f)
        teinte(toit); poly(x - 7.2f, y - 22.6f, x, y - 31f, x + 7.2f, y - 22.6f)
        for (e in -3..3 step 3) { fenetre(x + e, y - 16f, 1.7f, 3.8f, 32 + e); fenetre(x + e, y - 9.4f, 1.7f, 3.6f, 36 + e) }
        teinte(0xFF5B3B2A.toInt()); baie(x, y - 4f, 2f, y)
        teinte(0xFFFBF6EA.toInt()); rect(x - 6.6f, y - 8.6f, 13.2f, 1.3f)
        for (s in intArrayOf(-1, 1)) {
            tour(x + s * 24.5f, y + .6f, 7.4f, 24f, 16f, mur)
            for (k in 0..2) { teinte(DRAPEAU[k]); rect(x + s * 10f - 1.4f, y - 2.6f + k * 1.3f, 2.8f, 1.3f) }
        }
    }

    /** La cathédrale : son long toit, ses vitraux, ses trois flèches. */
    private fun cathedrale(x: Float, y: Float) {
        val mur = 0xFFDFD9CE.toInt()
        tour(x + 21f, y - 15f, 6f, 15f, 27f, mur)
        tour(x + 30f, y - 11f, 6f, 15f, 27f, mur)
        bati(x, y, 62f, 16f, 20f, mur, 0xFF5A6672.toInt(), 41, -1, 0, 0, false)
        for (k in 0 until 8) {
            val v = x - 24f + k * 7.2f
            val jour = plein.colorFilter
            if (nuit) plein.colorFilter = null
            teinte(if (nuit) Nuit.lampe else VITRAUX[k % 3]); baie(v, y - 10f, 1.7f, y - 3f)
            plein.colorFilter = jour
            teinte(0xFFC9C1B3.toInt()); rect(v + 2.8f, y - 14f, 1.5f, 14f)
        }
        tour(x - 26f, y + 1f, 8.4f, 25f, 32f, mur)
    }

    // ---- La vallée

    /** L'abbaye tient entre la rivière et le jalon de Neimënster. */
    fun abbaye() = (eauEn(345f) + 6f + route(NEIMENSTER) - 27f) / 2f + 2f

    private fun debutDuGrund(y: Float) = max(eauEn(y), eauEn(y - 24f)) + 20f
    private fun finDuGrund(y: Float): Float {
        // Ni sur la route, ni sous le nom du Breedewee.
        val libre = min(route(y), route(y - 24f)) - if (y > 485f) 50f else 34f
        return min(libre, debutDuGrund(y) + (largeur * .3f).coerceAtMost(260f))
    }

    /** Quelques maisons isolées sous la ville, à l'écart de la route et de l'eau. */
    private fun vallee() {
        for (k in 0 until BOURG.size / 2) {
            val x = BOURG[2 * k] * largeur; val y = BOURG[2 * k + 1]
            if (touche(x, y - 8f, 13f) || abs(route(y) - x) < 46f || abs(route(y - 20f) - x) < 46f) continue
            bati(x, y, 15f + k % 7, 12f, 10f, ENDUITS[k % 7], ARDOISES[k % 4], 90 + k, 0, 0, 1, true)
        }
    }

    // ---- Les noms, et le drapeau

    private fun noms(corps: Float) {
        nom.textSize = corps
        ecrire("Plëss", 331f, 94f)
        ecrire("Palais", 331f, 154f)
        ecrire("Kathedral", 334f, 274f)
        ecrire("Bock", bx(200f), 70f)
        c.save()
        c.translate(256f, 262f)
        c.rotate(80f)
        ecrire("Corniche", 0f, 0f)
        c.restore()
    }

    private fun ecrire(mot: String, x: Float, y: Float) {
        nom.style = Paint.Style.STROKE
        nom.strokeWidth = 3.4f
        nom.color = if (nuit) Nuit.papier else 0xFFFBF8F3.toInt()
        c.drawText(mot, x, y, nom)
        nom.style = Paint.Style.FILL
        nom.color = if (nuit) Nuit.encre else 0xFF3A2F22.toInt()
        c.drawText(mot, x, y, nom)
    }

    /**
     * Le drapeau du palais, qui flotte : peint par la couche animée, avec les
     * pinceaux de celle-ci. [canvas] est en dp de la carte.
     */
    fun drapeau(canvas: Canvas, temps: Float, pinceau: Paint) {
        val x = 331f + decalage
        pinceau.color = 0xFF6E6558.toInt()
        canvas.drawRect(x - .45f, 96f, x + .45f, 111f, pinceau)
        for (j in 0..2) {
            pinceau.color = DRAPEAU[j]
            p.rewind()
            for (i in 0..13) {
                val k = if (i < 7) i else 13 - i
                val px = x + .4f + k * 2f
                val py = 96.4f + j * 2.5f + (if (i < 7) 0f else 2.55f) + sin(temps * 3f - k * .8f) * k * .14f
                if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
            }
            p.close()
            canvas.drawPath(p, pinceau)
        }
    }

    companion object {
        /** Jusqu'où descend la ville, Grund et vallée compris, en dp. */
        const val PROFONDEUR = 720f
        private const val REGION = 5
        /** La hauteur de la falaise, et de combien elle part vers la gauche en descendant. */
        private const val HAUT = 32f
        private const val PENTE = -.34f
        /** Le milieu du tablier du pont du Château. */
        private const val PONT = 99f
        /** Les hauteurs des jalons voisins. */
        private const val GELLE_FRA = 76f
        private const val NEIMENSTER = 344f

        private val GRUND = floatArrayOf(425f, 453f, 481f, 509f, 538f)
        private val TILLEULS = floatArrayOf(
            295f, 40f, 295f, 55f, 295f, 70f, 367f, 40f, 367f, 55f, 367f, 70f, 309f, 81f, 353f, 81f
        )
        /** Part de la largeur, puis hauteur. */
        private val BOURG = floatArrayOf(
            .07f, 30f, .06f, 150f, .11f, 176f, .07f, 262f, .07f, 560f, .07f, 640f, .13f, 664f, .2f, 636f,
            .83f, 480f, .8f, 505f, .87f, 540f, .82f, 560f, .88f, 655f, .84f, 700f
        )
        private const val OMBRE = 0xFF3F2E14.toInt()
        private const val OR = 0xFFD9AE3C.toInt()
        private val DRAPEAU = intArrayOf(0xFFED2939.toInt(), 0xFFFFFFFF.toInt(), 0xFF00A1DE.toInt())
        private val VITRAUX = intArrayOf(0xFF47618A.toInt(), 0xFF7A4F72.toInt(), 0xFF3F7480.toInt())
        private val LITS = intArrayOf(0xFFCDC0A8.toInt(), 0xFFC4B69C.toInt(), 0xFFBCAD92.toInt())
        private val ARDOISES = intArrayOf(
            0xFF5F6B78.toInt(), 0xFF6C7784.toInt(), 0xFF566370.toInt(), 0xFF76808A.toInt()
        )
        /** Les enduits du pays, sans dominante jaune. */
        private val ENDUITS = intArrayOf(
            0xFFE9E3DA.toInt(), 0xFFDDBFB4.toInt(), 0xFFC9D2D6.toInt(), 0xFFE6D3B3.toInt(),
            0xFFC98F76.toInt(), 0xFFC3CDBB.toInt(), 0xFFEFEAE2.toInt()
        )

        /** Un tirage toujours le même pour un couple donné, comme dans [VueChemin]. */
        fun alea(i: Int, k: Int): Float {
            var h = (i * 73856093) xor (k * 19349663)
            h = h xor (h ushr 13)
            h *= 1274126177
            h = h xor (h ushr 16)
            return (h and 0xFFFF) / 65535f
        }

        /** Une ligne adoucie (Catmull-Rom) qui passe par les points x, y, x, y… */
        private fun lisse(q: FloatArray, ferme: Boolean): FloatArray {
            val n = q.size / 2
            fun lire(i: Int, axe: Int) = q[2 * (if (ferme) (i + n) % n else i.coerceIn(0, n - 1)) + axe]
            val s = ArrayList<Float>()
            for (i in 0 until if (ferme) n else n - 1) for (k in 0 until 10) {
                val u = k / 10f
                for (axe in 0..1) {
                    val a = lire(i - 1, axe); val b = lire(i, axe)
                    val e = lire(i + 1, axe); val f = lire(i + 2, axe)
                    s += .5f * (2 * b + (e - a) * u + (2 * a - 5 * b + 4 * e - f) * u * u +
                        (3 * b - a - 3 * e + f) * u * u * u)
                }
            }
            if (!ferme) { s += q[2 * n - 2]; s += q[2 * n - 1] }
            return s.toFloatArray()
        }

        /** Un point tous les [pas] le long de [q], avec le sens de la ligne. */
        private inline fun lelong(
            q: FloatArray, pas: Float, dessin: (Float, Float, Float, Float) -> Unit
        ) {
            var r = pas / 2
            for (i in 2 until q.size step 2) {
                val dx = q[i] - q[i - 2]; val dy = q[i + 1] - q[i - 1]
                val l = hypot(dx, dy)
                while (r < l) {
                    dessin(q[i - 2] + dx * r / l, q[i - 1] + dy * r / l, dx / l, dy / l)
                    r += pas
                }
                r -= l
            }
        }

        /** Le point est-il dans la forme ? */
        private fun dans(q: FloatArray, x: Float, y: Float): Boolean {
            var dedans = false
            var j = q.size - 2
            for (i in q.indices step 2) {
                if ((q[i + 1] > y) != (q[j + 1] > y) &&
                    x < (q[j] - q[i]) * (y - q[i + 1]) / (q[j + 1] - q[i + 1]) + q[i]
                ) dedans = !dedans
                j = i
            }
            return dedans
        }
    }
}
