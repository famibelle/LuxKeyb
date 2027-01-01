package com.example.kreyolkeyboard.chemin

import android.graphics.Path
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** Un pont : où la route franchit l'eau, et dans quel sens va la route. */
internal class Pont(val x: Float, val y: Float, val versX: Float, val versY: Float)

/**
 * Le cours d'une rivière, de l'amont vers l'aval, en points régulièrement
 * espacés : on y lit une position **à une distance parcourue**.
 *
 * C'est ce qui manquait à l'eau d'avant, qui n'était qu'une abscisse par
 * hauteur d'écran : tout ce qui vivait dessus avançait à hauteur constante,
 * donc s'étirait et filait dès que la rivière partait de côté, et aucune
 * rivière ne pouvait faire de boucle (remarques du propriétaire, 2027-01-01).
 */
internal class Fil(
    private val xs: FloatArray, private val ys: FloatArray,
    private val maille: Float, val ponts: List<Pont>
) {
    val taille: Int get() = xs.size
    val longueur: Float = (xs.size - 1) * maille

    fun x(i: Int) = xs[i]
    fun y(i: Int) = ys[i]

    /**
     * Le point à la distance [s], écarté de [lateral] vers la rive, posé dans
     * [sortie] : x, y, puis le sens du courant (deux composantes, de norme 1).
     */
    fun lire(s: Float, lateral: Float, sortie: FloatArray) {
        val v = (s / maille).coerceIn(0f, xs.size - 1.001f)
        val i = v.toInt()
        val f = v - i
        val p = max(0, i - 2)
        val n = min(xs.size - 1, i + 3)
        val dx = xs[n] - xs[p]
        val dy = ys[n] - ys[p]
        val l = hypot(dx, dy).coerceAtLeast(0.001f)
        sortie[2] = dx / l
        sortie[3] = dy / l
        sortie[0] = xs[i] + (xs[i + 1] - xs[i]) * f - sortie[3] * lateral
        sortie[1] = ys[i] + (ys[i + 1] - ys[i]) * f + sortie[2] * lateral
    }

    /**
     * Cherché à grands pas, puis de près : la route, la forêt et les vers
     * luisants le demandent souvent.
     */
    private fun indiceProche(x: Float, y: Float): Int {
        val large = chercher(x, y, 0, xs.size - 1, 8)
        return chercher(x, y, max(0, large - 8), min(xs.size - 1, large + 8), 1)
    }

    private fun chercher(x: Float, y: Float, de: Int, a: Int, saut: Int): Int {
        var trouve = de
        var moindre = Float.MAX_VALUE
        for (i in de..a step saut) {
            val dx = xs[i] - x
            val dy = ys[i] - y
            val e = dx * dx + dy * dy
            if (e < moindre) { moindre = e; trouve = i }
        }
        return trouve
    }

    /** À quelle distance du départ passe-t-on au plus près de ([x], [y]) ? */
    fun distanceAuPlusPres(x: Float, y: Float): Float = indiceProche(x, y) * maille

    /** De combien ([x], [y]) est-il écarté du fil de l'eau ? */
    fun ecart(x: Float, y: Float): Float = indiceProche(x, y).let { hypot(xs[it] - x, ys[it] - y) }

    companion object {
        /** Un tracé quelconque, rééchantillonné tous les [maille] pixels. */
        fun tendre(px: List<Float>, py: List<Float>, maille: Float, ponts: List<Pont> = emptyList()): Fil {
            val xs = ArrayList<Float>()
            val ys = ArrayList<Float>()
            xs.add(px[0]); ys.add(py[0])
            var reste = maille
            for (i in 1 until px.size) {
                var ax = px[i - 1]
                var ay = py[i - 1]
                var l = hypot(px[i] - ax, py[i] - ay)
                while (l >= reste) {
                    ax += (px[i] - ax) * reste / l
                    ay += (py[i] - ay) * reste / l
                    l = hypot(px[i] - ax, py[i] - ay)
                    xs.add(ax); ys.add(ay)
                    reste = maille
                }
                reste -= l
            }
            return Fil(xs.toFloatArray(), ys.toFloatArray(), maille, ponts)
        }
    }
}

/** Un barrage : où son mur ferme la rivière, et la retenue derrière lui. */
internal class Retenue(val mur: Float, val longueur: Float, val rayon: Float)

/**
 * Les eaux du pays, et les neuf ponts.
 *
 * **Chaque pont est d'équerre** (demande du propriétaire, 2027-01-01 : « le
 * pont doit être perpendiculaire à la rivière, si besoin tu peux accentuer le
 * coude »). La route ne bouge pas : c'est l'eau qui tourne. Une rivière est
 * donnée par des nœuds, et un nœud peut être un pont ; il se pose alors sur la
 * route, et le courant y passe exactement en travers, quelle que soit la
 * largeur de l'écran.
 *
 * Le Minett n'a pas de rivière : il a l'étang de sa mine.
 *
 * @param largeur la largeur de la carte, en pixels
 * @param hauteurDe la hauteur d'un rang de niveau (3,5 : entre le quatrième et le cinquième)
 * @param route où passe la route à une hauteur donnée
 */
internal class Eaux(
    private val largeur: Float, private val hauteur: Float, private val d: Float, private val pas: Float,
    private val hauteurDe: (Float) -> Float, private val route: (Float) -> Float
) {
    private class Noeud(val x: Float, val rang: Float, val pont: Boolean = false)

    private infix fun Double.a(rang: Double) = Noeud(toFloat(), rang.toFloat())
    private fun pont(rang: Double) = Noeud(0f, rang.toFloat(), true)

    /** Chaque rivière par l'ordinal de sa région. */
    val fils: Map<Int, Fil> = mapOf(
        // L'Eisch, et son pont entre Ansebuerg et Useldeng.
        0 to tracer(
            1.2 a 5.35, .93 a 5.0, .70 a 4.3, .76 a 3.5, .80 a 2.95, pont(2.45),
            .40 a 2.0, .42 a 1.3, .27 a .6, .10 a .1, -.2 a -.25
        ),
        // L'Ernz, qui boucle autour du Wollefsschlucht.
        1 to tracer(
            1.2 a 11.42, .97 a 11.38, .76 a 11.12, .60 a 10.72, pont(10.4), .12 a 10.18,
            .07 a 9.7, .11 a 9.2, .25 a 8.98, pont(9.37), .62 a 9.62, .82 a 9.4,
            .92 a 8.8, .90 a 7.9, .91 a 7.1, 1.2 a 6.5
        ),
        // La Sûre, sous le Stauséi, puis l'Our.
        2 to tracer(
            1.2 a 17.35, .95 a 17.25, .78 a 16.8, .70 a 16.1, .74 a 15.4, .70 a 14.82, pont(14.45),
            .37 a 14.05, .27 a 13.5, .36 a 12.85, pont(12.5), .80 a 12.22, .86 a 11.9,
            1.0 a 11.62, 1.2 a 11.52
        ),
        3 to moselle(),
        // L'Alzette, sous les ponts de la ville. Elle vient du haut de la
        // carte et se resserre au pied du rocher de la [VilleHaute].
        5 to tracer(
            .60 a 36.1, .53 a 35.58, pont(35.37), .13 a 35.2, .08 a 34.8, .14 a 34.45, pont(34.35),
            .47 a 34.3, .575 a 34.02, .53 a 33.72, pont(33.45), .22 a 33.05, .16 a 32.4, .33 a 31.7,
            .38 a 31.0, pont(ROUT_BRECK), .80 a 30.2, .92 a 29.85, 1.2 a 29.6
        )
    )

    /** Le Stauséi derrière Esch-Sauer, puis le barrage de l'Our à Veianen. */
    val retenues: List<Retenue> = fils.getValue(2).let { sure ->
        listOf(
            Retenue(sure.distanceAuPlusPres(.70f * largeur, hauteurDe(14.85f)), 236f * d, 46f * d),
            Retenue(sure.distanceAuPlusPres(.86f * largeur, hauteurDe(11.9f)), 44f * d, 21f * d)
        )
    }

    /** Le seuil du Schéissendëmpel, à découvert et loin du nom du lieu. */
    val cascade: Float = fils.getValue(1).distanceAuPlusPres(.70f * largeur, hauteurDe(10.97f))

    fun largeurDe(region: Int): Float = (LARGEURS[region] ?: 0f) * d

    /** Le haut et le bas de la bande d'une région. */
    fun haut(region: Int) = if (region == 5) 0f else hauteurDe(region * 6 + 5.5f)
    fun bas(region: Int) = if (region == 0) hauteur else hauteurDe(region * 6 - .5f)

    private fun tracer(vararg noeuds: Noeud): Fil {
        val n = noeuds.size
        val x = FloatArray(n)
        val y = FloatArray(n)
        val tx = FloatArray(n)
        val ty = FloatArray(n)
        val ponts = ArrayList<Pont>()
        for ((i, noeud) in noeuds.withIndex()) {
            y[i] = hauteurDe(noeud.rang)
            x[i] = if (noeud.pont) route(y[i]) else noeud.x * largeur
        }
        for ((i, noeud) in noeuds.withIndex()) {
            val a = max(0, i - 1)
            val b = min(n - 1, i + 1)
            val l = hypot(x[b] - x[a], y[b] - y[a])
            tx[i] = (x[b] - x[a]) / l
            ty[i] = (y[b] - y[a]) / l
            if (!noeud.pont) continue
            // Le courant prend la perpendiculaire de la route, dans le sens où il allait déjà.
            val dx = route(y[i] - 4f * d) - route(y[i] + 4f * d)
            val m = hypot(dx, 8f * d)
            val rx = dx / m
            val ry = -8f * d / m
            ponts.add(Pont(x[i], y[i], rx, ry))
            val sens = if (-ry * tx[i] + rx * ty[i] < 0f) -1f else 1f
            tx[i] = -ry * sens
            ty[i] = rx * sens
        }
        // Une courbe d'Hermite d'un nœud au suivant.
        val px = ArrayList<Float>()
        val py = ArrayList<Float>()
        for (i in 0 until n - 1) {
            val m = hypot(x[i + 1] - x[i], y[i + 1] - y[i])
            for (k in 0 until 40) {
                val t = k / 40f
                val t2 = t * t
                val t3 = t2 * t
                val a = 2 * t3 - 3 * t2 + 1
                val b = (t3 - 2 * t2 + t) * m
                val c = -2 * t3 + 3 * t2
                val e = (t3 - t2) * m
                px.add(a * x[i] + b * tx[i] + c * x[i + 1] + e * tx[i + 1])
                py.add(a * y[i] + b * ty[i] + c * y[i + 1] + e * ty[i + 1])
            }
        }
        return Fil.tendre(px, py, 2f * d, ponts)
    }

    /**
     * La Moselle garde son cours : un fleuve large qui ondule à peine, et qui
     * sort par la droite aux deux bouts. Ses deux sorties sont arrondies.
     */
    private fun moselle(): Fil {
        val haut = hauteurDe(23.5f)
        val bas = hauteurDe(17.5f)
        val px = ArrayList<Float>()
        val py = ArrayList<Float>()
        var y = haut + d
        while (y < bas) {
            var x = largeur * (.84f + .07f * sin((bas - y) / pas / 5f * 6.2832f + 2.6f))
            val k = min((bas - y) / (.9f * pas), (y - haut) / (.9f * pas)).coerceIn(0f, 1f)
            x += (1.22f * largeur - x) * (1f - k) * (1f - k)
            px.add(x); py.add(y)
            y += 2f * d
        }
        fun lisser(l: List<Float>) = l.indices.map { i ->
            l.subList(max(0, i - 14), min(l.size, i + 15)).average().toFloat()
        }
        return Fil.tendre(lisser(px), lisser(py), 2f * d)
    }

    /**
     * La demi-largeur d'un lac, à la part [t] de sa longueur comptée depuis
     * son mur : large au pied, fine là où la vallée se referme.
     */
    fun demiRetenue(r: Retenue, t: Float): Float {
        val fin = largeurDe(2) / 2f
        if (t < 0f || t > 1f) return fin
        val queue = if (t > .75f) 1f - ((t - .75f) * 4f).let { it * it } * .9f else 1f
        return fin + (r.rayon - fin) * sqrt(1f - t) * (1f - .25f * t) * (.82f + .18f * min(1f, t * 8f)) * queue
    }

    /** La demi-largeur de l'eau à la distance [s], lacs et vasque compris. */
    fun demiLargeur(region: Int, s: Float): Float {
        var l = largeurDe(region) / 2f
        if (region == 2) for (r in retenues) {
            val t = (r.mur - s) / r.longueur
            if (t in 0f..1f) l = max(l, demiRetenue(r, t))
        }
        if (region == 1) {
            val t = (s - cascade) / (46f * d)
            if (t in 0f..1f) l += 11f * d * sin(t * PI.toFloat())
        }
        return l
    }

    private val lu = FloatArray(4)

    /** Le contour de l'eau entre deux distances, rives écartées de [plus]. */
    fun nappe(region: Int, de: Float, a: Float, plus: Float): Path {
        val fil = fils.getValue(region)
        val contour = Path()
        val n = ((a - de) / (2f * d)).toInt()
        for (k in 0..n) {
            val s = de + (a - de) * k / n
            fil.lire(s, demiLargeur(region, s) + plus, lu)
            if (k == 0) contour.moveTo(lu[0], lu[1]) else contour.lineTo(lu[0], lu[1])
        }
        for (k in n downTo 0) {
            val s = de + (a - de) * k / n
            fil.lire(s, -demiLargeur(region, s) - plus, lu)
            contour.lineTo(lu[0], lu[1])
        }
        contour.close()
        return contour
    }

    /** Un rond de rayon [r] posé en ([x], [y]) toucherait-il une rivière ou un lac de barrage ? */
    fun touche(x: Float, y: Float, r: Float): Boolean {
        for ((region, fil) in fils) {
            if (y < haut(region) - 60f * d || y > bas(region) + 60f * d) continue
            val s = fil.distanceAuPlusPres(x, y)
            fil.lire(s, 0f, lu)
            val ecart = hypot(lu[0] - x, lu[1] - y)
            // La chute se voit de loin : rien ne pousse devant elle.
            if (region == 1 && abs(s - cascade - 8f * d) < 26f * d && ecart < r * 1.25f + 30f * d) return true
            if (ecart < r * 1.12f + 3f * d + demiLargeur(region, s)) return true
        }
        return false
    }

    companion object {
        /** Le rang du pont que traverse le tram. */
        const val ROUT_BRECK = 30.5
        private val LARGEURS = mapOf(0 to 7f, 1 to 8f, 2 to 14f, 3 to 22f, 5 to 11f)
    }
}
