package com.example.kreyolkeyboard.chemin

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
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
 * Redessinée avec lui le lendemain : la maquette d'origine montre l'ancienne ville.
 *
 * Ce qu'il a fait corriger, et qu'il faut garder :
 * - **tout est d'aplomb** : le pont, le rocher et les maisons ;
 * - **une seule ligne** ([bord]) porte la crête, le mur, le parapet et le
 *   chemin de la Corniche, qui ne peut donc pas s'écarter de son rempart ;
 * - **un seul angle de vue** : le Bock, le pont et le rempart descendent tout
 *   droit, d'à peu près la même hauteur, et se rejoignent au pied comme au
 *   sommet. Le rempart part en biais depuis le pont : longé à la verticale,
 *   il ne montrerait pas son mur et le chemin aurait l'air d'un toboggan ;
 * - **le pont porte une rue** qui entre droit en ville, et la Corniche s'en
 *   détache après lui. Rien d'autre que l'herbe et la ruine sur le Bock ;
 * - **les arches sont des passages** : la voûte sombre, le jour au fond ;
 * - **les maisons suivent des rues**, et non des rangées empilées ;
 * - **la matière des décors de cartes, sans leur carton découpé** : le grès, la
 *   roche et l'ardoise se posent pièce par pièce, mais ni tranche de papier ni
 *   plan qui glisse, qui trahiraient le reste de la carte du voyage.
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
    private val serre = ((251f + decalage - route(GELLE_FRA) - 39f) / 84f).coerceIn(0.6f, 1f)

    private fun bx(x: Float) = if (x < 251f) 251f + (x - 251f) * serre else x

    /** Le bord du plateau, du haut de la carte au bout de la Corniche. */
    private val bord: FloatArray
    private val plateau: FloatArray
    private val bock: FloatArray
    /** Le bord, à partir du pont : c'est là que commence la Corniche. */
    private val corniche: FloatArray

    init {
        val points = mutableListOf(
            266f, -40f, 259f, 20f, 253f, 60f, 251f, 84f, 253f, 103f, 266f, 119f, 281f, 147f, 292f, 184f,
            302f, 222f, 312f, 260f, 324f, 297f, 342f, 330f, 368f, 357f, 398f, 372f, 432f, 378f
        )
        var x = 470f
        while (x < droite + 90f) { points += x; points += 379f; x += 60f }
        bord = lisse(points.toFloatArray(), false)
        plateau = bord + floatArrayOf(bord[bord.size - 2], -40f)
        corniche = bord.toList().chunked(2).filter { it[1] > 104f }.flatten().toFloatArray()
        bock = lisse(
            floatArrayOf(
                226f, 88f, 214f, 82f, 203f, 84f, 192f, 79f, 180f, 86f, 169f, 92f, 171f, 103f,
                179f, 112f, 190f, 118f, 201f, 117f, 212f, 111f, 223f, 104.5f, 229f, 97f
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
    private lateinit var arbre: (Float, Float, Float, Int) -> Unit
    private var nuit = false
    private var neige = 0f
    private val ete get() = neige < 0.08f

    // ---- Ce que le doigt peut toucher

    /**
     * Un édifice tel qu'il est peint : son emprise, ses fenêtres et ses
     * clochers, en dp de la carte. Une maison n'a pas de clocher.
     */
    internal class Edifice {
        val emprise = RectF()
        val fenetres = ArrayList<RectF>()
        val clochers = ArrayList<Pair<Float, Float>>()
        var aDesCloches = false
        /** La cathédrale, qu'on reconnaît parmi les monuments à cloches. */
        var estLaCathedrale = false
    }

    private var releve: ArrayList<Edifice>? = null
    private var ensemble: Edifice? = null

    /**
     * Les édifices, du fond vers l'avant. Ils se relèvent en peignant une fois
     * la ville dans le vide, au premier doigt posé : c'est le dessin qui dit
     * où sont les fenêtres, et rien n'est à tenir à jour à côté de lui.
     */
    internal val edifices: List<Edifice> by lazy(LazyThreadSafetyMode.NONE) {
        val liste = ArrayList<Edifice>()
        releve = liste
        dessiner(Canvas(android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ARGB_8888)), false, 10f) { _, _, _, _ -> }
        releve = null
        // Une fenêtre que cache la maison d'en face ne s'allume pas à travers elle.
        liste.forEachIndexed { i, e ->
            e.fenetres.removeAll { f ->
                (i + 1 until liste.size).any { liste[it].emprise.contains(f.centerX(), f.centerY()) }
            }
        }
        liste
    }

    @Suppress("DEPRECATION") // Sûr ici : ce canevas-là est un bitmap, jamais l'écran.
    private fun placer(g: Float, h: Float, dr: Float, b: Float) = RectF(g, h, dr, b).also { c.matrix.mapRect(it) }

    /** Ouvre un édifice, sauf dans un [monument], où tout n'en fait qu'un. */
    private fun relever(g: Float, h: Float, dr: Float, b: Float) {
        val liste = releve ?: return
        val e = ensemble ?: Edifice().also { liste += it }
        e.emprise.union(placer(g, h, dr, b))
    }

    /** Un monument : plusieurs corps et leurs tours, qui répondent ensemble. */
    private inline fun monument(cloches: Boolean, dessin: () -> Unit) {
        releve?.let { liste -> ensemble = Edifice().also { it.aDesCloches = cloches; liste += it } }
        dessin()
        ensemble = null
    }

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
            if (dans(plateau, v, y - HAUT) || dans(bock, v, y - HAUT)) return true
            // Devant la falaise, le houppier cacherait le mur et son chemin.
            if (dans(plateau, v + r, y - HAUT * .5f)) return true
            if (v > bx(222f) - r - 6f && v < 262f && y > 84f && y < 172f) return true
            if (v > bx(196f) - 46f && v < bx(196f) + 46f && y > 20f && y < 84f) return true
        }
        val a = abbaye()
        if (abs(x - a) < 34f + r * 0.3f && y > 312f && y < 374f) return true
        // Une maison isolée garde son pré : un arbre à son pied la porterait.
        if (isolees.any { (_, px, py) -> abs(x - px) < 13f + r * 1.25f && y > py - 27f - r && y < py + 5f + r * 1.25f }) return true
        // Le hameau a les arbres de ses jardins, et le quai reste ouvert sur l'eau.
        if (quartierDuGrund.pre.any { (px, py) -> hypot(x - px, y - py) < PRE + r }) return true
        return quartierDuGrund.pieds.any { (px, py) -> abs(x - px) < 9f + r && y > py - 27f && y < py + 9f + r * .6f }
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
        arbre = touffe
        val clair: ColorFilter? = if (nuit) Nuit.filtre else null
        plein.colorFilter = clair
        trait.colorFilter = clair
        // En bas : l'abbaye, le Grund et quelques maisons dans la vallée.
        val x = abbaye()
        // Un peu plus petite là où la rivière et le jalon se rapprochent.
        val taille = ((route(NEIMENSTER) - 27f - eauEn(345f) - 6f) / 62f).coerceIn(0.6f, 1f)
        c.save()
        c.scale(taille, taille, x, 352f)
        halo(x, 338f, 34f)
        monument(true) {
            bati(x, 352f, 42f, 13f, 13f, 0xFFF0DFC2.toInt(), 0xFF5A6672.toInt(), 71, 2, 9, 3, false)
            tour(x - 21f, 352f, 7f, 22f, 28f, 0xFFF0DFC2.toInt())
        }
        c.restore()
        leGrund()
        vallee()
        // En haut.
        c.save()
        c.translate(decalage, 0f)
        masse(plateau, if (ete) 0xFFC9D3B4.toInt() else 0xFFE6E5DF.toInt())
        masse(bock, if (ete) 0xFFA9C48F.toInt() else 0xFFDCDFD5.toInt())
        roche(bord, 910, 12f)
        roche(bock.copyOfRange(100, 232), 930, 0f)
        casemates()
        verdure()
        rues(rues, true)
        pont()
        ruine()
        laCorniche()
        gardeCorps()
        place()
        quartier.forEach { it.dessin() }
        for (i in TILLEULS.indices step 2) touffe(TILLEULS[i], TILLEULS[i + 1], 4.6f, i)
        noms(corps)
        c.restore()
    }

    /** Une masse de grès : ses lits du pied à la crête, puis son dessus. */
    private fun masse(forme: FloatArray, dessus: Int) {
        fun poser(de: Float) {
            c.save(); c.translate(0f, de); ligne(forme); p.close(); c.drawPath(p, plein); c.restore()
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

    /** Dessine à plat, x le long du bord et y vers le pied du mur. */
    private inline fun aPlat(x: Float, y: Float, tx: Float, ty: Float, dessin: () -> Unit) {
        c.save()
        c.concat(Matrix().apply { setValues(floatArrayOf(tx, 0f, x, ty, 1f, y, 0f, 0f, 1f)) })
        dessin()
        c.restore()
    }

    /** Ce qui est taillé dans le mur. Là où il se voit par la tranche, rien n'y tient droit. */
    private inline fun surMur(q: FloatArray, pas: Float, dessin: () -> Unit) =
        lelong(q, pas) { x, y, tx, ty, _ -> if (abs(tx) >= .42f) aPlat(x, y, tx, ty, dessin) }

    /**
     * La roche : des pans irréguliers, sous [mur] dp de pierre appareillée.
     * Ce qui regarde de côté est plus sombre : c'est ce qui fait tourner le mur.
     */
    private fun roche(q: FloatArray, graine: Int, mur: Float) = lelong(q, 5f) { x, y, tx, ty, k ->
        if (tx >= .12f) aPlat(x, y, tx, ty) {
            val pied = HAUT + .5f
            var b = mur
            var j = 0
            while (b < pied) {
                val bas = min(pied, b + 4f + alea(k * 7 + j, graine) * 5f)
                val d = (alea(k * 5 + j, graine + 1) - .5f) * 3f
                teinte(PIERRES[(alea(k * 3 + j, graine + 2) * 6.99f).toInt()])
                poly(-3.2f, b - 1f, 3f + d * .3f, b - 1f, 3.2f, bas, -2.8f + d * .4f, bas)
                teinte(0xFF4B4A48.toInt(), .28f)
                poly(1.4f + d * .4f, b, 3f + d * .3f, b - 1f, 3.2f, bas, .6f + d, bas)
                if (alea(k * 11 + j, graine + 3) > .55f) { teinte(0xFF4B4A48.toInt(), .4f); rect(-2.8f, bas - .8f, 5.4f, .8f) }
                b = bas
                j++
            }
            for (rang in 0 until (mur / 3f).toInt()) for (e in 0..1) {
                teinte(ASSISES[(alea(k * 26 + rang * 4 + e, graine + 4) * 3.99f).toInt()])
                rect(-2.5f + e * 2.5f + (rang % 2) * 1.1f, rang * 3f, 2.4f, 2.6f)
            }
            val ombre = .34f * (1f - tx / .75f)
            if (ombre > 0f) { teinte(0xFF3B4250.toInt(), ombre); rect(-3.2f, -1f, 6.4f, HAUT + 2f) }
        }
    }

    /** Les ouvertures des casemates, dans le rocher du Bock. */
    private fun casemates() = surMur(bock.copyOfRange(124, 208), 11f) {
        teinte(0xFF4A3F33.toInt())
        baie(0f, 13f, 2f, 17f)
        if (nuit) lumiere(0f, 14.5f, .9f)
    }

    /** Le lierre et les buissons, accrochés au rocher et à son pied. */
    private fun verdure() {
        lelong(bord, 11f) { x, y, _, _, k ->
            val a = alea(k, 870)
            if (a >= .25f && x >= 264f && y > 90f) {
                val pied = a > .6f
                arbre(x, y + HAUT * if (pied) 1.02f else .62f, if (pied) 4f + alea(k, 871) * 4f else 2.6f + alea(k, 871) * 1.6f, k % 20)
            }
        }
        for (i in BUISSONS.indices step 3) arbre(bx(BUISSONS[i]), BUISSONS[i + 1], BUISSONS[i + 2], i)
    }

    /** Le pont du Château, en grès rouge, entre le Bock et la ville. */
    private fun pont() {
        val a = bx(222f); val b = 254f; val m = (a + b) / 2; val k = (b - a) / 32f
        val h = PONT + 6f; val pied = 142f
        teinte(if (ete) 0xFFC2D0AC.toInt() else 0xFFE2E1DA.toInt()); c.drawOval(a - 3f, pied - 6f, b + 3f, pied + 8f, plein)
        teinte(0xFF2E3540.toInt(), .2f); poly(a, pied - 1f, b, pied - 1f, b - 4f, pied + 5f, a - 3f, pied + 5f)
        teinte(0xFFA4604F.toInt()); rect(a, h, b - a, pied - h)
        // Le grès, en assises décalées, chaque bloc de sa teinte.
        for (rang in 0 until 12) for (j in 0..6) {
            val g = a + (j * 5.4f - if (rang % 2 == 0) 0f else 2.7f) * k
            val de = max(a, g + .3f); val jusque = min(b, g + 5.1f * k)
            val haut = h + rang * 3.1f
            if (jusque <= de) continue
            teinte(GRES[(alea(rang * 9 + j, 890) * 3.99f).toInt()])
            rect(de, haut + .25f, jusque - de, min(2.6f, pied - haut - .25f))
        }
        teinte(0xFF5A2E26.toInt(), .28f); rect(a, h, 1.6f, pied - h); rect(b - 1.6f, h, 1.6f, pied - h)
        for (e in floatArrayOf(-9.6f, 0f, 9.6f)) arche(m + e * k, h + 7f, 2.9f * k, h + 13f, false)
        for (e in floatArrayOf(-7.6f, 7.6f)) arche(m + e * k, h + 24f, 5f * k, pied, true)
        teinte(0xFF3B1F1A.toInt(), .25f); rect(a, h, b - a, 2f)
        teinte(0xFFC68471.toInt()); rect(a, h + 15f, b - a, 1f)
    }

    /**
     * Une arche est un passage : la voûte est noire au cintre, plus douce vers
     * le sol, et [perce] laisse voir l'autre bout, plus petit, où il fait jour.
     */
    private fun arche(x: Float, y: Float, r: Float, bas: Float, perce: Boolean) {
        teinte(0xFFD39A88.toInt()); baie(x, y, r + 1.1f, bas)
        // Les claveaux : un joint entre chaque pierre du cintre.
        for (j in 1..6) {
            val t = Math.PI.toFloat() * (1f + j / 7f)
            tracer(
                floatArrayOf(x + cos(t) * r, y + sin(t) * r, x + cos(t) * (r + 1.1f), y + sin(t) * (r + 1.1f)),
                0xFF9A5B4C.toInt(), .35f
            )
        }
        plein.color = Color.BLACK
        plein.shader = LinearGradient(
            0f, y - r, 0f, bas,
            intArrayOf(0xFF2B2326.toInt(), 0xFF453A3A.toInt(), if (perce) 0xFF6C6A5C.toInt() else 0xFF5A4540.toInt()),
            floatArrayOf(0f, .55f, 1f), Shader.TileMode.CLAMP
        )
        baie(x, y, r, bas)
        if (perce) {
            val jour = if (ete) 0xFFB4CB9C.toInt() else 0xFFD3D2C6.toInt()
            plein.shader = LinearGradient(0f, y, 0f, bas - 5f, (jour and 0xFFFFFF) or (0x8C shl 24), jour, Shader.TileMode.CLAMP)
            baie(x, y + 2.6f, r * .54f, bas - 5f)
        }
        plein.shader = null
        if (!perce) return
        teinte(0xFF2B2326.toInt(), .28f)
        poly(x - r * .54f, bas - 5f, x + r * .54f, bas - 5f, x + r, bas, x - r, bas)
    }

    /** Les murets du pont, entre quatre piliers où la pierre prend le relais du grès rouge. */
    private fun gardeCorps() {
        val a = bx(222f)
        for ((y, h) in arrayOf(PONT - 7f to 2.4f, PONT + 3.2f to 3.6f)) {
            teinte(0xFFB9705D.toInt()); rect(a, y, 254f - a, h)
            teinte(0xFFDDA593.toInt()); rect(a, y, 254f - a, 1.1f)
        }
        for (y in floatArrayOf(PONT - 5f, PONT + 6.8f)) for (x in floatArrayOf(a, 254f)) {
            teinte(0xFFA79D8D.toInt()); rect(x - 1.9f, y - 5f, 3.8f, 5.4f)
            teinte(0xFF8D8376.toInt()); rect(x + .7f, y - 5f, 1.2f, 5.4f)
            teinte(0xFFECE6DB.toInt()); rect(x - 2.4f, y - 6.4f, 4.8f, 1.9f)
        }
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

    /** La Corniche : ses arcades, sa promenade pavée sur la crête, son parapet. */
    private fun laCorniche() {
        surMur(corniche, 15f) {
            teinte(0xFFE2DACC.toInt()); baie(0f, 7f, 3.3f, 13f)
            teinte(0xFF6B6257.toInt()); baie(0f, 7f, 2.4f, 13f)
        }
        val a = bx(222f)
        val rue = lisse(
            floatArrayOf(a, PONT - .4f, (a + 254f) / 2, PONT - .4f, 254f, PONT - .4f, 270f, 99.6f, 284f, 101.6f), false
        )
        tracer(rue.copyOf(rue.size - 6), BORDURE, 11f)
        tracer(promenade, 0xFF8F877B.toInt(), LARGE + 1.4f, Paint.Cap.ROUND)
        tracer(promenade, 0xFFB5AB9C.toInt(), LARGE, Paint.Cap.ROUND)
        val paves = if (ete) PAVES_ETE else PAVES_HIVER
        lelong(promenade, 2.3f) { x, y, tx, ty, k ->
            c.save(); c.translate(x, y); c.rotate(angle(tx, ty))
            for (j in 0..1) {
                teinte(paves[(alea(k * 5 + j, 881) * 3.99f).toInt()])
                rect(-.95f + j * .5f, (j - 1) * LARGE / 2 + .18f, 1.9f, LARGE / 2 - .36f)
            }
            c.restore()
        }
        tracer(rue, if (ete) RUE_ETE else RUE_HIVER, 9.6f)
        semerLesPaves(rue)
        // Le muret du plateau, en amont du pont.
        tracer(amont, 0xFF857D72.toInt(), 2.4f); tracer(amont, 0xFFE4DCCF.toInt(), 1.5f)
        couronnement(corniche)
        lelong(corniche, 24f) { x, y, _, _, _ ->
            if (y > 345f) {
                teinte(0xFF857D72.toInt()); c.drawCircle(x, y + .5f, 3.1f, plein)
                teinte(0xFFECE6DB.toInt()); c.drawCircle(x, y, 2.6f, plein)
            }
        }
        if (nuit) lelong(promenade, 38f) { x, y, _, _, k -> if (k > 0) lumiere(x, y, 1.3f) }
    }

    private fun angle(tx: Float, ty: Float) = Math.toDegrees(atan2(ty, tx).toDouble()).toFloat()

    /** Des rues pavées : leurs bordures d'abord, pour que les carrefours restent ouverts. */
    private fun rues(voies: List<FloatArray>, lanternes: Boolean) {
        for (q in voies) tracer(q, BORDURE, 11f, Paint.Cap.ROUND)
        for (q in voies) tracer(q, if (ete) RUE_ETE else RUE_HIVER, 9.6f, Paint.Cap.ROUND)
        for (q in voies) semerLesPaves(q)
        if (nuit) for (q in voies) {
            // La rue du pont a déjà ses lanternes : la Corniche et la grand-rue.
            if (!lanternes || q !== voies[0]) lelong(q, 34f) { x, y, _, _, _ -> lumiere(x, y, 1f) }
        }
    }

    private fun semerLesPaves(q: FloatArray) = lelong(q, 3.4f) { x, y, tx, ty, k ->
        val d = (alea(k, 860) - .5f) * 7f
        teinte(0xFFA79D8D.toInt(), .38f); rect(x + ty * d - .8f, y - tx * d - .4f, 1.7f, .8f)
    }

    /** La nuit, un monument est éclairé d'en bas. */
    private fun halo(x: Float, y: Float, r: Float) {
        if (!nuit) return
        feu.color = Color.BLACK
        feu.shader = RadialGradient(
            x, y, r, (Nuit.lampe and 0xFFFFFF) or (0x6B shl 24), Nuit.lampe and 0xFFFFFF, Shader.TileMode.CLAMP
        )
        c.drawCircle(x, y, r, feu)
        feu.shader = null
    }

    /** La place d'Armes : ses terrasses et son kiosque à musique. */
    private fun place() {
        teinte(if (ete) 0xFFEFE4D2.toInt() else 0xFFF1EEE8.toInt())
        c.drawRoundRect(290f, 30f, 372f, 84f, 3f, 3f, plein)
        // De grandes dalles en quinconce, à peine d'un autre ton : un
        // quadrillage de traits se lisait comme un grillage.
        for (rang in 0 until 9) for (j in 0..7) {
            val de = max(291f, 285f + j * 12f + (rang % 2) * 6f); val a = min(371f, 296.6f + j * 12f + (rang % 2) * 6f)
            if (a <= de) continue
            teinte(0xFFB9A98F.toInt(), .05f + .13f * alea(rang * 8 + j, 895)); rect(de, 30.6f + rang * 5.9f, a - de, 5.5f)
        }
        // Le tour de la place, et le rond de pavés où se pose le kiosque.
        trait.color = 0xFFCDBFA8.toInt(); trait.strokeWidth = 1.2f
        c.drawRoundRect(290.6f, 30.6f, 371.4f, 83.4f, 3f, 3f, trait)
        teinte(if (ete) 0xFFE3D5BE.toInt() else 0xFFE7E2D8.toInt()); c.drawOval(315f, 55.5f, 347f, 73.5f, plein)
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

    /** Ce qui est debout se dessine du fond vers l'avant, par le pied. */
    private class Debout(val pied: Float, val dessin: () -> Unit)

    /** Le hameau du bord de l'eau. [pre] : les disques dont se fait son sol, en [sol]. */
    private class Grund(
        val debout: List<Debout>, val pieds: List<Pair<Float, Float>>, val quai: FloatArray,
        val rues: List<FloatArray>, val pre: List<Pair<Float, Float>>, val sol: Path
    )

    /** Le bord droit de ce qui se voit, moins un souffle. */
    private val vu = droite - 16f
    /** Jusqu'où vont les rues et leurs maisons. */
    private val bout = max(430f, droite + 20f)
    /** La cathédrale se serre sur un petit écran, pour garder ses trois flèches. */
    private val nef = ((vu - 327f) / 70f).coerceIn(0.6f, 1.06f)
    private val xNef = 325f + 36f * nef

    private val amont = bord.toList().chunked(2).filter { it[1] < 90f }.flatten().toFloatArray()
    /** La promenade, à l'intérieur du parapet. Elle part de la rue du pont. */
    private val promenade: FloatArray = run {
        val q = ArrayList<Float>().apply { add(256f); add(100f) }
        lelong(corniche, 2f) { x, y, tx, ty, k ->
            if (k >= 3 && (k - 3) % 4 == 0) { q += x + ty * LARGE; q += y - tx * LARGE }
        }
        lisse(q.toFloatArray(), false)
    }

    private val rues = listOf(
        floatArrayOf(266f, 99.4f, 284f, 101.6f, 300f, 104f),
        floatArrayOf(276f, 33f, 285f, 32f, 290f, 90f, 300f, 104f, 340f, 100f, bout, 97f),
        floatArrayOf(296f, 104f, 301f, 150f, 340f, 156f, bout, 153f),
        floatArrayOf(312f, 206f, 360f, 201f, bout, 199f),
        floatArrayOf(330f, 286f, bout, 287f),
        floatArrayOf(350f, 325f, 384f, 336f, bout, 339f)
    ).map { lisse(it, false) }

    /** Les monuments, les rues de maisons et les arbres de la ville haute. */
    private val quartier: List<Debout> = ArrayList<Debout>().apply {
        val rang = Rang(this, 50)
        fun monument(x: Float, y: Float, e: Float, cloches: Boolean = true, dessin: () -> Unit) {
            add(Debout(y) { c.save(); c.scale(e, e, x, y); monument(cloches, dessin); c.restore() })
        }
        fun cour(x: Float, y: Float, r: Float, k: Int) {
            if (dans(plateau, x - 6f, y + 2f)) add(Debout(y) { arbre(x, y - r * .6f, r, k % 12) })
        }
        // Autour de la Plëss.
        rang.file(floatArrayOf(262f, 25f, 288f, 25f))
        rang.file(floatArrayOf(270f, 2f, bout, 1f))
        add(Debout(27f) { bati(331f, 27f, 54f, 15f, 11f, 0xFFEFE6D7.toInt(), ARDOISES[0], 21, 2, 11, 5, false) })
        rang.file(floatArrayOf(364f, 26f, bout, 25f))
        rang.file(floatArrayOf(262f, 58f, 285f, 57f)); rang.file(floatArrayOf(262f, 86f, 281f, 85f))
        rang.file(floatArrayOf(380f, 56f, bout, 54f)); rang.file(floatArrayOf(380f, 89f, bout, 87f))
        // La rue du palais.
        rang.file(floatArrayOf(378f, 124f, bout, 122f)); rang.file(floatArrayOf(378f, 147f, bout, 145f))
        add(Debout(146f) { halo(PALAIS, 134f, 42f) })
        monument(PALAIS, 147f, 1.1f, false) { palais(PALAIS, 147f) }
        // Saint-Michel, et son clocher à bulbe.
        add(Debout(195f) { halo(322f, 184f, 26f) })
        monument(320f, 196f, 1.2f) {
            bati(325f, 196f, 22f, 10f, 10f, 0xFFEFE6D7.toInt(), ARDOISES[0], 61, 1, 4, 0, false)
            tour(314f, 197f, 6.4f, 20f, 9f, 0xFFEFE6D7.toInt(), bulbe = true)
        }
        rang.file(floatArrayOf(348f, 193f, bout, 190f))
        // La cathédrale, dégagée sur son parvis.
        add(Debout(272f) { halo(xNef, 258f, 52f * nef) })
        monument(xNef, 273f, nef) { ensemble?.estLaCathedrale = true; cathedrale(xNef, 273f) }
        var x = 340f
        while (x < bout) { cour(x, 218f + alea(x.toInt(), 884) * 3f, 4.4f + alea(x.toInt(), 885) * .7f, x.toInt()); x += 16f }
        // Sur une tablette, la ville continue à droite de la cathédrale.
        if (bout > 450f) {
            rang.file(floatArrayOf(420f, 246f, bout, 244f)); rang.file(floatArrayOf(420f, 275f, bout, 276f))
        } else for (k in 0..1) cour(xNef + 35f * nef + 2f + k * 6f, 268f - k * 10f, 4.6f, 5 + k)
        // Les arbres de la promenade.
        lelong(corniche, 12f) { px, py, tx, ty, k ->
            if (py > 124f) cour(px + ty * 12.5f, py - tx * 12.5f + 3f, 4.1f + alea(k, 883) * .9f, k)
        }
        // Les maisons de la Corniche tournent avec le rempart.
        rang.file(floatArrayOf(348f, 311f, 372f, 316f, bout, 319f))
        rang.file(floatArrayOf(364f, 341f, 384f, 353f, 408f, 358f, bout, 359f))
        // Au pied du pont, les buissons cachent les raccords.
        add(Debout(145f) { arbre(bx(222f), 144f, 3.8f, 3) })
        add(Debout(146.4f) { arbre(bx(228f), 145.5f, 2.6f, 7) })
        add(Debout(146.5f) { arbre(255f, 145f, 3.4f, 5) })
        sortBy { it.pied }
    }

    /**
     * Le Grund : un quai pavé le long de l'Alzette, ses maisons tournées vers
     * l'eau, puis un second rang derrière les jardins. Une rue monte entre les deux.
     */
    private val quartierDuGrund: Grund by lazy(LazyThreadSafetyMode.NONE) {
        val debout = ArrayList<Debout>()
        val pieds = ArrayList<Pair<Float, Float>>()
        val rang = Rang(debout, 400)
        val rive = FloatArray(14) { eauEn(400f + it * 12f) + 9f }
        fun rive(y: Float): Float {
            val t = ((y - 400f) / 12f).coerceIn(0f, 12.99f); val i = t.toInt()
            return rive[i] + (rive[i + 1] - rive[i]) * (t - i)
        }
        fun ligne(q: List<Pair<Float, Float>>) = q.flatMap { listOf(it.first, it.second) }.toFloatArray()
        // Là où l'Alzette se couche, sur une tablette, le second rang s'écarte d'autant.
        val pente = (1..13).maxOf { rive[it] - rive[it - 1] } / 12f
        val jardin = 22f + max(44f, pente * 38f)
        // Le quai garde la même largeur de berge, que l'Alzette descende ou se couche.
        fun berge(y: Float) = rive(y) - 9f + max(16f, 14f * hypot(1f, (rive(y + 6f) - rive(y - 6f)) / 12f))
        val bord = (0..12).map { 418f + it * 11.5f }.map { berge(it) to it }
            .filter { (x, y) -> x + 52f < route(y) }
        val quai = bord.map { (x, y) -> x + 8.5f to y }
        // La rue part du quai, à mi-hauteur, et monte vers le chemin.
        val (rx, ry) = quai[quai.size / 2]
        val fin = min(rx + jardin + 20f, route(ry - 12f) - 42f)
        fun rue(x: Float) = ry - 12f * ((x - rx) / (fin - rx)).coerceIn(0f, 1f)
        // Ni sur la route, ni sous un nom de lieu, ni dans l'eau, ni en travers de la rue.
        fun libre(x: Float, y: Float, l: Float): Boolean {
            val marge = l / 2 + if (y > 482f) 50f else 34f
            return !(y < 426f && x + l / 2 + 5f > route(NEIMENSTER) - 38f) &&
                x + marge < route(y) && x + marge < route(y - 26f) &&
                !(y > rue(x) - 3f && y < rue(x) + 19f) &&
                !touche(x - l / 2, y - 4f, 5f) && !touche(x - l / 2, y - 24f, 5f)
        }
        rang.file(ligne(quai.map { (x, y) -> x + 14f to y - 3f }), 12f, pieds, ::libre)
        rang.file(ligne((0..12).map { 418f + it * 11.5f }.map { rive(it) + jardin to it - 6f }), 11f, pieds, ::libre)
        val montee = (0..6).map { rx + (fin - rx) * it / 6f }.map { it to rue(it) }
        val rues = listOf(ligne(quai), ligne(montee)).map { lisse(it, false) }

        // Le sol : des disques qui se fondent autour des maisons et de la rue.
        val pre = ArrayList<Pair<Float, Float>>(); val sol = Path()
        var y = 392f
        while (y < 580f) {
            var x = 20f
            while (x < route(y) - 39f) {
                val loin = (y < 412f && x + 12f > route(NEIMENSTER) - 40f) || (y in 496f..540f && x + 54f > route(y))
                val pres = pieds.any { (px, py) -> hypot(px - x, (py - 6f - y) * 1.1f) < 24f } ||
                    montee.any { (px, py) -> hypot(px - x, py - y) < 14f } ||
                    (y in 424f..548f && x > berge(y) + 8f && x < rive(y) + jardin)
                if (!loin && pres && !touche(x, y, PRE + 1f)) {
                    pre += x to y; sol.addCircle(x, y, PRE, Path.Direction.CW)
                }
                x += 5f
            }
            y += 5f
        }
        // Les arbres des jardins, à l'écart des portes et de la rue.
        val arbres = ArrayList<Triple<Float, Float, Float>>()
        for ((k, lieu) in pre.withIndex()) {
            val (x, pied) = lieu
            val r = 3.4f + alea(k, 899) * 2.2f
            if (alea(k, 898) > .3f || arbres.any { hypot(it.first - x, it.second - pied) < 14f }) continue
            if (pieds.any { (px, py) -> abs(px - x) < 9f + r && pied > py - 25f && pied < py + 6f + r * 1.6f }) continue
            if (rues.any { q -> (q.indices step 2).any { hypot(q[it] - x, q[it + 1] - pied + r * .5f) < 7f + r } }) continue
            arbres += Triple(x, pied, r)
            debout += Debout(pied) { arbre(x, pied - r * .6f, r, SOMBRES[k % SOMBRES.size]) }
        }
        Grund(debout.sortedBy { it.pied }, pieds, lisse(ligne(bord), false), rues, pre, sol)
    }

    private fun leGrund() {
        val g = quartierDuGrund
        teinte(if (ete) 0xFFC9D3B4.toInt() else 0xFFE6E5DF.toInt()); c.drawPath(g.sol, plein)
        rues(g.rues, false)
        // Le mur du quai tombe d'aplomb vers l'eau, sous ses pierres de couronnement.
        c.save(); c.translate(0f, 2.4f); tracer(g.quai, 0xFF857D72.toInt(), 3.2f); c.restore()
        couronnement(g.quai)
        g.debout.forEach { it.dessin() }
    }

    /** Un parapet vu de dessus : des pierres de couronnement, chacune avec son joint. */
    private fun couronnement(q: FloatArray) {
        tracer(q, 0xFF857D72.toInt(), 3.2f)
        lelong(q, 4f) { x, y, tx, ty, k ->
            c.save(); c.translate(x, y); c.rotate(angle(tx, ty))
            teinte(COURONNE[(alea(k, 882) * 2.99f).toInt()]); rect(-1.8f, -1.3f, 3.6f, 2.3f)
            c.restore()
        }
    }

    /** Pose des maisons d'aplomb dont les pieds suivent une ligne. [num] : la graine de la première. */
    private inner class Rang(private val dans: MutableList<Debout>, private var num: Int) {
        private var dernier = -1

        fun file(
            ligne: FloatArray, h: Float = 12f, poses: MutableList<Pair<Float, Float>>? = null,
            libre: (Float, Float, Float) -> Boolean = { _, _, _ -> true }
        ) {
            val px = ArrayList<Float>(); val py = ArrayList<Float>()
            lelong(lisse(ligne, false), .6f) { x, y, _, _, _ -> px += x; py += y }
            var x = px[0]; var y = py[0]; var i = 0
            while (true) {
                val k = num++
                val l = 11f + alea(k, 830) * 6f
                while (i < px.size && px[i] < x + l / 2 && py[i] < y + 17f) i++
                if (i >= px.size) return
                val mx = px[i]; val my = py[i]
                // Des façades claires, et une couleur de loin en loin, jamais deux fois la même de suite.
                val vif = alea(k, 835) > .72f
                val choix = if (vif) VIFS else CALMES
                var n = (alea(k, 834) * (choix.size - .01f)).toInt()
                if (choix[n] == dernier) n = (n + 1) % choix.size
                val mur = choix[n]
                dernier = mur
                if (libre(mx, my, l)) {
                    poses?.add(mx to my)
                    val haut = h + alea(k, 832) * 5f; val toit = 8f + alea(k, 833) * 4f
                    val ardoise = ARDOISES[(alea(k, 836) * 3.99f).toInt()]
                    dans += Debout(my) { logis(mx, my, l, haut, toit, mur, ardoise, k) }
                }
                x = mx + l / 2 + .2f; y = my
                while (i < px.size && px[i] < x && py[i] < y + 17f) i++
            }
        }
    }

    /** Une maison : son pignon sur la rue, deux pans ou un brisis ; une porte, un flanc dans l'ombre. */
    private fun logis(x: Float, y: Float, l: Float, h: Float, toit: Float, mur: Int, ardoise: Int, k: Int) {
        val a = x - l / 2; val b = x + l / 2; val t = y - h; val f = t - toit
        val sorte = alea(k, 850)
        relever(a, f, b, y)
        teinte(0xFF2E3540.toInt(), .16f)
        poly(a + 1f, y + 1.6f, b + 1f, y + 1.6f, b + 5f, y - 2f, b + 5f, t - toit * .3f, b, f)
        teinte(mur); rect(a, t, l, h)
        teinte(0xFF2E3540.toInt(), .1f); rect(b - 1.6f, t, 1.6f, h)
        teinte(0xFF8D8981.toInt(), .5f); rect(a, y - 1.6f, l, 1.6f)
        val baies = max(2, (l / 4.4f).toInt()); val etages = max(2, (h / 5.6f).toInt())
        val porte = (alea(k, 851) * (baies - .01f)).toInt()
        for (i in 0 until etages) for (j in 0 until baies) {
            val fx = a + l * (j + .5f) / baies; val fy = t + 4.4f + i * (h - 2.2f) / etages
            if (i == etages - 1 && j == porte) { teinte(PORTES[k % 4]); rect(fx - 1.1f, y - 4f, 2.2f, 4f) } else {
                teinte(Color.WHITE, .55f); rect(fx - 1.3f, fy - 3.2f, 2.6f, 3.7f)
                fenetre(fx, fy, 1.7f, 2.7f, k)
            }
        }
        if (sorte < .26f) {
            teinte(mur); poly(a, t + .3f, x, t - toit * .95f, b, t + .3f)
            fenetre(x, t - toit * .22f, 1.7f, 2.6f, k + 5)
            tracer(floatArrayOf(a - .6f, t + .4f, x, f, b + .6f, t + .4f), if (ete) ardoise else NEIGE, 2f, Paint.Cap.ROUND)
            if (!ete) tracer(floatArrayOf(a - .2f, t + 1.5f, x, f + 1.5f, b + .2f, t + 1.5f), ardoise, .7f)
        } else {
            val r = if (sorte < .6f) .8f else 2.2f
            teinte(ardoise); poly(a - 1f, t + .6f, b + 1f, t + .6f, b + 1f - r, f, a - 1f + r, f)
            teinte(Color.WHITE, .13f)
            poly(a - 1f + r * .5f, t - toit * .55f, b + 1f - r * .5f, t - toit * .55f, b + 1f - r, f, a - 1f + r, f)
            if (!ete) {
                teinte(NEIGE, min(.88f, neige))
                p.rewind(); p.moveTo(a - 1f + r, f); p.lineTo(b + 1f - r, f)
                for (j in 0..6) p.lineTo(b + 1f - (l + 2f) * j / 6f, t - toit * (.34f + .24f * alea(k * 9 + j, 821)))
                p.close(); c.drawPath(p, plein)
            }
            val lucarnes = if (l > 14f) 2 else 1
            for (j in 0 until lucarnes) {
                val lx = a + l * (j + .5f) / lucarnes; val ly = t - toit * .1f
                teinte(0xFFF4F0EA.toInt()); rect(lx - 1.4f, ly - 2.8f, 2.8f, 2.8f)
                fenetre(lx, ly - .2f, 1.4f, 1.9f, k + j)
                teinte(0xFF48545F.toInt()); poly(lx - 2.1f, ly - 2.5f, lx, ly - 4.5f, lx + 2.1f, ly - 2.5f)
            }
        }
        if (alea(k, 822) > .5f) {
            teinte(0xFFA7705C.toInt()); rect(b - l * .28f, f - 2.2f, 2f, 3.6f)
            if (!ete) { teinte(NEIGE); rect(b - l * .28f - .2f, f - 2.8f, 2.4f, .9f) }
        }
    }

    private fun fenetre(x: Float, y: Float, l: Float, h: Float, k: Int) {
        releve?.let { (ensemble ?: it.last()).fenetres += placer(x - l / 2, y - h, x + l / 2, y) }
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
        relever(a, y - h - toit, b, y)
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
        if (!cheminee) {
            // Un monument : l'ardoise en rangs, et les pierres d'angle.
            teinte(0xFF2E3A46.toInt(), .2f)
            var rang = t - 1.6f
            while (rang > f + 1f) { rect(a - .4f + (t - rang) / (t - f) * r, rang, l + .8f - 2 * r * (t - rang) / (t - f), .45f); rang -= 2f }
            if (ete) { rang = f - 2f; while (rang > t - toit + 1f) { rect(a + r * .7f, rang, l - 1.4f * r, .4f); rang -= 2f } }
            var haut = y - 2.6f
            var j = 0
            while (haut > t + 1.6f) {
                val large = if (j++ % 2 == 0) 2.2f else 1.4f
                teinte(0xFFFBF6EA.toInt(), .75f); rect(a, haut, large, 1.9f); rect(b - large, haut, large, 1.9f)
                haut -= 2.3f
            }
        }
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
        relever(x - m, t - fleche, x + m, y)
        ensemble?.clochers?.add(placer(x, t + 3f, x, t + 3f).let { it.left to it.top })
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

    /** Quelques maisons isolées sous la ville, à l'écart de la route et de l'eau. */
    private fun vallee() = isolees.forEach { (k, x, y) ->
        bati(x, y, 15f + k % 7, 12f, 10f, ENDUITS[k % 7], ARDOISES[k % 4], 90 + k, 0, 0, 1, true)
    }

    /** Leur rang dans [BOURG], puis le milieu et le pied de leur façade, en dp. */
    val isolees: List<Triple<Int, Float, Float>> = (0 until BOURG.size / 2)
        .map { Triple(it, BOURG[2 * it] * largeur, BOURG[2 * it + 1]) }
        .filter { (_, x, y) -> !touche(x, y - 8f, 13f) && abs(route(y) - x) >= 46f && abs(route(y - 20f) - x) >= 46f }

    // ---- Les noms, et le drapeau

    private fun noms(corps: Float) {
        nom.textSize = corps
        ecrire("Plëss", 331f, 93f)
        ecrire("Palais", PALAIS, 158f)
        ecrire("Kathedral", min(xNef + 2f, droite - 15f - nom.measureText("Kathedral") / 2), 285f)
        ecrire("Bock", bx(200f), 70f)
        c.save()
        c.translate(284f, 268f)
        c.rotate(75f)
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
        val x = PALAIS + decalage
        pinceau.color = 0xFF6E6558.toInt()
        canvas.drawRect(x - .45f, 99f, x + .45f, 113f, pinceau)
        for (j in 0..2) {
            pinceau.color = DRAPEAU[j]
            p.rewind()
            for (i in 0..13) {
                val k = if (i < 7) i else 13 - i
                val px = x + .4f + k * 2f
                val py = 99.4f + j * 2.5f + (if (i < 7) 0f else 2.55f) + sin(temps * 3f - k * .8f) * k * .14f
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
        /** La hauteur de la falaise, celle du pont à peu de chose près. */
        private const val HAUT = 38f
        private const val PALAIS = 340f
        /** La largeur de la promenade, et son écart au parapet. */
        private const val LARGE = 4.6f
        /** Le milieu du tablier du pont du Château. */
        private const val PONT = 99f
        /** Les hauteurs des jalons voisins. */
        private const val GELLE_FRA = 76f
        private const val NEIMENSTER = 344f

        private val TILLEULS = floatArrayOf(
            295f, 40f, 295f, 55f, 295f, 70f, 367f, 40f, 367f, 55f, 367f, 70f, 298f, 83f, 364f, 83f
        )
        /** Part de la largeur, puis hauteur. */
        private val BOURG = floatArrayOf(
            .07f, 30f, .06f, 150f, .11f, 176f, .07f, 262f, .07f, 560f, .07f, 640f, .13f, 664f, .2f, 636f,
            .83f, 480f, .8f, 505f, .87f, 540f, .82f, 560f, .88f, 655f, .84f, 700f
        )
        /** Les houppiers les plus sombres : les clairs se perdent sur le vert du sol. */
        private val SOMBRES = intArrayOf(5, 11)
        /** Le rayon des disques qui font le sol du hameau, en dp. */
        private const val PRE = 11f
        private const val OMBRE = 0xFF3F2E14.toInt()
        private const val OR = 0xFFD9AE3C.toInt()
        private val DRAPEAU = intArrayOf(0xFFED2939.toInt(), 0xFFFFFFFF.toInt(), 0xFF00A1DE.toInt())
        private const val NEIGE = 0xFFFBFAF7.toInt()
        private const val BORDURE = 0xFFB7AE9F.toInt()
        private const val RUE_ETE = 0xFFEDE5D8.toInt()
        private const val RUE_HIVER = 0xFFF4F1EB.toInt()
        private val PAVES_ETE = intArrayOf(0xFFDAD1C4.toInt(), 0xFFCEC4B6.toInt(), 0xFFE3DBCF.toInt(), 0xFFC6BDB1.toInt())
        private val PAVES_HIVER = intArrayOf(0xFFE8E4DC.toInt(), 0xFFDDD8CF.toInt(), 0xFFEFECE6.toInt(), 0xFFD5CFC5.toInt())
        private val COURONNE = intArrayOf(0xFFE4DCCF.toInt(), 0xFFD8CFC1.toInt(), 0xFFECE6DB.toInt())
        private val ASSISES = intArrayOf(0xFFDCD3C4.toInt(), 0xFFD0C6B6.toInt(), 0xFFC6BCAC.toInt(), 0xFFD8D1C6.toInt())
        private val PIERRES = intArrayOf(
            0xFFD6CCBC.toInt(), 0xFFC9BEAD.toInt(), 0xFFBBB0A0.toInt(), 0xFFCFC7BA.toInt(),
            0xFFAEA496.toInt(), 0xFFC2B8A4.toInt(), 0xFFA9AA93.toInt()
        )
        private val GRES = intArrayOf(0xFFA96552.toInt(), 0xFF9F5B4B.toInt(), 0xFFB26E5A.toInt(), 0xFFA4604F.toInt())
        private val PORTES = intArrayOf(0xFF6B4A36.toInt(), 0xFF3F5A4C.toInt(), 0xFF7A3B36.toInt(), 0xFF46566B.toInt())
        /** Les façades du centre : la plupart claires, quelques-unes de couleur. */
        private val CALMES = intArrayOf(
            0xFFF1ECE3.toInt(), 0xFFE8DFD0.toInt(), 0xFFE3DDD6.toInt(), 0xFFEDE3D3.toInt(), 0xFFDDD8D0.toInt(), 0xFFF4F0EA.toInt()
        )
        private val VIFS = intArrayOf(
            0xFFE2C3B4.toInt(), 0xFFDDBE8C.toInt(), 0xFFC7D0C4.toInt(), 0xFFC98F76.toInt(), 0xFFC6D0D5.toInt()
        )
        /** Au pied du Bock : x, y, rayon. */
        private val BUISSONS = floatArrayOf(172f, 138f, 5f, 183f, 146f, 4f, 196f, 157f, 4.4f, 210f, 151f, 3.6f, 212f, 90f, 3f)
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

        /** Un point tous les [pas] le long de [q], avec le sens de la ligne et son rang. */
        private inline fun lelong(
            q: FloatArray, pas: Float, dessin: (Float, Float, Float, Float, Int) -> Unit
        ) {
            var r = pas / 2
            var rang = 0
            for (i in 2 until q.size step 2) {
                val dx = q[i] - q[i - 2]; val dy = q[i + 1] - q[i - 1]
                val l = hypot(dx, dy)
                while (r < l) {
                    dessin(q[i - 2] + dx * r / l, q[i - 1] + dy * r / l, dx / l, dy / l, rang++)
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
