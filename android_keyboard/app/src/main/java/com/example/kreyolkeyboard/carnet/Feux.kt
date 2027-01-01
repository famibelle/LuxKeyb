package com.example.kreyolkeyboard.carnet

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Le feu d'artifice de la Fête nationale, aux couleurs du drapeau, et celui du
 * Nouvel An, en or et blanc ([nouvelAn]).
 *
 * Jusqu'au 1er janvier 2027, trois gerbes étaient peintes dans le décor et ne
 * bougeaient jamais ; les vrais feux animés, trop petits, se perdaient dessus.
 * Ici un seul dessin sert aux deux : [Paysages.rendu] le fige sur les
 * vignettes, le partage et l'impression, [FeuxVivants] l'anime.
 *
 * Les fusées montent et éclatent **derrière** le lieu : on les peint sur le
 * ciel, puis le premier plan (le lieu seul, découpé) par-dessus. Le soir et la
 * nuit, c'est de la lumière, et elle éclaire le paysage ; de jour, où une
 * lumière ne se verrait pas, des traits de couleur pleine. Un lieu sans ciel
 * (une grotte, une gorge) n'a pas de fusées : le feu se devine à sa lueur sur
 * la roche, et des confettis aux mêmes couleurs tombent.
 *
 * La place de chaque étincelle se calcule depuis l'âge de sa fusée, sans rien
 * garder d'une image à l'autre. Tout est dans la boîte du paysage (100 × 66).
 */
internal class Feux(private val nuit: Boolean, private val nouvelAn: Boolean = false) {

    private val couronnes = if (nouvelAn) intArrayOf(OR, BLANC, OR) else intArrayOf(ROUGE, BLANC, BLEU)

    /** [COURONNES] : trois cercles, le drapeau à la Fête nationale, or et blanc au Nouvel An. */
    enum class Sorte { COURONNES, PIVOINE, SAULE }

    /** Une fusée, lancée à l'instant [depart], qui éclate en ([x], [y]) sur [rayon] unités. */
    class Fusee(val depart: Float, val x: Float, val y: Float, val rayon: Float,
                val sorte: Sorte, val ton: Int, val graine: Int) {
        val vie: Float get() = if (sorte == Sorte.SAULE) 2.9f else 2f
        fun finie(temps: Float) = temps - depart > MONTEE + vie
    }

    /** Où éclater. [ouvert] : le lieu laisse du ciel, et passe devant les feux. */
    class Ciel(val places: List<FloatArray>, val ouvert: Boolean)

    private val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val lumiere = PorterDuffXfermode(PorterDuff.Mode.ADD)
    private val halos = IntArray(TONS.size) { it }.map {
        RadialGradient(0f, 0f, 1f, TONS[it], TONS[it] and 0xFFFFFF, Shader.TileMode.CLAMP)
    }
    private val points = FloatArray(4 * ETINCELLES)

    /**
     * Les [fusees] à l'instant [temps], puis [devant], le lieu découpé, posé
     * dans [boite]. ([basX], [basY]) est le vrai bas, où retombent les
     * étincelles. Sans ciel, des confettis, qui ont glissé de ([glisseX], [glisseY]).
     */
    fun peindre(c: Canvas, ciel: Ciel, devant: Bitmap?, boite: RectF, temps: Float, fusees: List<Fusee>,
                basX: Float = 0f, basY: Float = 1f, glisseX: Float = 0f, glisseY: Float = 0f) {
        if (ciel.ouvert) lesFusees(c, devant, boite, temps, fusees, basX, basY)
        for (f in fusees) eclairer(c, f, temps - f.depart - MONTEE, if (ciel.ouvert) 1f else 1.7f)
        if (!ciel.ouvert) confettis(c, boite, temps, glisseX, glisseY)
        p.shader = null
        p.xfermode = null
        p.style = Paint.Style.FILL
        p.alpha = 255
    }

    private fun lesFusees(c: Canvas, devant: Bitmap?, boite: RectF, temps: Float, fusees: List<Fusee>,
                          basX: Float, basY: Float) {
        for (f in fusees) {
            val age = temps - f.depart
            if (age < 0f) continue
            if (age < MONTEE) monter(c, f, age) else eclater(c, f, age - MONTEE, basX, basY)
        }
        p.shader = null
        p.xfermode = null
        if (devant != null) {
            p.color = 0xFF000000.toInt()
            c.drawBitmap(devant, null, boite, p)
        }
    }

    private fun confettis(c: Canvas, boite: RectF, temps: Float, glisseX: Float, glisseY: Float) {
        p.shader = null
        p.xfermode = null
        p.style = Paint.Style.FILL
        val l = boite.right - boite.left + 6f
        val h = boite.bottom - boite.top + 6f
        for (i in 0 until CONFETTIS) {
            val vite = 0.6f + 0.4f * tirage(i + 200)
            val x = boite.left - 3f + (tirage(i) * l + glisseX * vite + 2f * sin(temps * (0.7f + tirage(i + 50)) + i)).mod(l)
            val y = boite.top - 3f + (tirage(i + 100) * h + glisseY * vite).mod(h)
            // Le papier tourne sur lui-même : sa largeur bat, sa face s'assombrit.
            val face = cos(temps * (2f + 2f * tirage(i + 150)) + i)
            c.save()
            c.translate(x, y)
            c.rotate(i * 47f + temps * 40f * (tirage(i + 300) - 0.5f))
            p.color = if (face > 0f) TONS[couronnes[i % 3]] else OMBRES[couronnes[i % 3]]
            val demi = 0.9f * vite * (0.2f + 0.8f * kotlin.math.abs(face))
            c.drawRect(-demi, -0.6f * vite, demi, 0.6f * vite, p)
            c.restore()
        }
    }

    /** La fusée qui monte, vite puis lentement, et sa traînée d'or. */
    private fun monter(c: Canvas, f: Fusee, age: Float) {
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.shader = null
        p.xfermode = if (nuit) lumiere else null
        for (j in 3 downTo 0) {
            val a = hauteurDe(f, age - j * 0.05f)
            val b = hauteurDe(f, age - (j + 1) * 0.05f)
            p.strokeWidth = 0.75f - j * 0.13f
            p.color = TONS[OR]
            p.alpha = 255 - j * 60
            c.drawLine(pente(f, a), a, pente(f, b), b, p)
        }
    }

    private fun hauteurDe(f: Fusee, age: Float): Float {
        val t = 1f - (age / MONTEE).coerceIn(0f, 1f)
        return f.y + (66f - f.y) * t * t
    }

    /** Les fusées partent du milieu et s'ouvrent en éventail. */
    private fun pente(f: Fusee, y: Float) = f.x + (50f - f.x) * 0.22f * (y - f.y) / (66f - f.y)

    private fun eclater(c: Canvas, f: Fusee, age: Float, basX: Float, basY: Float) {
        if (age > f.vie) return
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        when (f.sorte) {
            Sorte.COURONNES -> {
                gerbe(c, f, age, 26, 1f, couronnes[0], basX, basY, couronne = true)
                gerbe(c, f, age, 20, 0.68f, couronnes[1], basX, basY, couronne = true)
                gerbe(c, f, age, 13, 0.36f, couronnes[2], basX, basY, couronne = true)
            }
            Sorte.PIVOINE -> gerbe(c, f, age, ETINCELLES, 1f, f.ton, basX, basY, couronne = false)
            Sorte.SAULE -> gerbe(c, f, age, 34, 1f, OR, basX, basY, couronne = false)
        }
        if (age < 0.3f) {
            val l = 1f - age / 0.3f
            p.style = Paint.Style.FILL
            p.xfermode = if (nuit) lumiere else null
            halo(c, f, f.ton, f.rayon * 0.55f, 0.85f * l)
        }
    }

    /** [n] étincelles, chacune avec sa traînée : toutes d'un trait, morceau de traînée par morceau. */
    private fun gerbe(c: Canvas, f: Fusee, age: Float, n: Int, part: Float, ton: Int,
                      basX: Float, basY: Float, couronne: Boolean) {
        val saule = f.sorte == Sorte.SAULE
        val frein = if (saule) 1.7f else 2.9f
        val pas = if (saule) 0.17f else 0.12f
        val morceaux = if (saule) 6 else 4
        val reste = 1f - age / f.vie
        val force = min(1f, reste * 2.1f)
        p.shader = null
        // La couleur se pose et ne s'ajoute pas : sur un ciel bleu, le rouge
        // ajouté virait au rose et l'or au blanc.
        p.xfermode = null
        for (j in morceaux - 1 downTo 0) {
            val t0 = age - j * pas
            if (t0 <= 0f) continue
            val t1 = (t0 - pas).coerceAtLeast(0f)
            val e0 = 1f - exp(-frein * t0); val e1 = 1f - exp(-frein * t1)
            val g0 = PESANTEUR / frein * (t0 - e0 / frein); val g1 = PESANTEUR / frein * (t1 - e1 / frein)
            var m = 0
            for (i in 0 until n) {
                val a = (if (couronne) i * TOUR / n else i * ANGLE_D_OR) + f.graine
                // Une boule vue de face : plus d'étincelles près du bord, pas un disque plein.
                val z = 1f - (i + 0.5f) / n
                val r = f.rayon * part * (if (couronne) 0.97f + 0.06f * (i % 2) else sqrt(1f - z * z * 0.96f) * (0.9f + 0.1f * tirage(i + f.graine)))
                val dx = cos(a) * r; val dy = sin(a) * r
                points[m++] = f.x + dx * e0 + basX * g0
                points[m++] = f.y + dy * e0 + basY * g0
                points[m++] = f.x + dx * e1 + basX * g1
                points[m++] = f.y + dy * e1 + basY * g1
            }
            val queue = 1f - j / morceaux.toFloat()
            val large = (0.25f + 0.5f * queue) * (0.55f + 0.45f * force)
            // À la fin, les étincelles crépitent : une sur deux, tour à tour.
            val scintille = if (reste < 0.45f) 0.7f + 0.3f * sin(age * 34f + f.graine) else 1f
            val l = force * queue * scintille
            if (nuit) {
                trait(c, m, TONS[ton], large * 2.6f, 0.16f * l)
                trait(c, m, TONS[ton], large, l)
                if (j == 0) trait(c, m, 0xFFFFFFFF.toInt(), large * 0.45f, 0.7f * l)
            } else {
                // De jour, un bord foncé : le blanc et l'or se lisent sur un ciel pâle.
                trait(c, m, BORDS[ton], large * 1.75f, 0.55f * l)
                trait(c, m, TONS[ton], large * 1.15f, l)
            }
        }
    }

    private fun trait(c: Canvas, m: Int, couleur: Int, large: Float, alpha: Float) {
        p.color = couleur
        p.alpha = (255 * alpha).toInt().coerceIn(0, 255)
        p.strokeWidth = large
        c.drawLines(points, 0, m, p)
    }

    /** La lueur d'une gerbe sur tout le paysage. Elle monte et s'éteint sans à-coup : jamais un flash. */
    private fun eclairer(c: Canvas, f: Fusee, age: Float, force: Float) {
        if (!nuit || age <= 0f || age > 1.8f) return
        val l = min(1f, age / 0.18f) * exp(-age * 2f)
        p.style = Paint.Style.FILL
        p.xfermode = lumiere
        halo(c, f, f.ton, 62f, 0.26f * l * force)
    }

    private fun halo(c: Canvas, f: Fusee, ton: Int, rayon: Float, alpha: Float) {
        c.save()
        c.translate(f.x, f.y)
        c.scale(rayon, rayon)
        p.shader = halos[ton]
        p.alpha = (255 * alpha).toInt().coerceIn(0, 255)
        c.drawRect(-1f, -1f, 1f, 1f, p)
        c.restore()
        p.shader = null
    }

    companion object {
        /** Le temps qu'une fusée met à monter. */
        const val MONTEE = 0.9f
        private const val PESANTEUR = 15f
        private const val ETINCELLES = 48
        private const val TOUR = 2f * PI.toFloat()
        private const val ANGLE_D_OR = 2.399963f

        const val ROUGE = 0
        const val BLANC = 1
        const val BLEU = 2
        const val OR = 3
        private val TONS = intArrayOf(0xFFED2939.toInt(), 0xFFFFFFFF.toInt(), 0xFF00A1DE.toInt(), 0xFFFFC233.toInt())
        private val BORDS = intArrayOf(0xFF8E1220.toInt(), 0xFF5B7A99.toInt(), 0xFF00577A.toInt(), 0xFF9A5A00.toInt())
        /** Le dos des confettis : les mêmes tons, à l'ombre. */
        private val OMBRES = intArrayOf(0xFFB81C2C.toInt(), 0xFFCBD5E0.toInt(), 0xFF0079AB.toInt(), 0xFFC98A10.toInt())
        private const val CONFETTIS = 44

        private fun tirage(i: Int): Float = (sin(i * 127.1f + 3.7f) * 437.585f).mod(1f)

        private val PARTOUT = listOf(floatArrayOf(20f, 17f), floatArrayOf(80f, 18f), floatArrayOf(50f, 9f),
            floatArrayOf(33f, 12f), floatArrayOf(67f, 13f))

        /**
         * Les meilleurs coins de ciel d'un lieu, du plus dégagé au moins
         * dégagé, lus sur son découpage [devant] : loin des toits et des
         * arbres, et de préférence pas derrière le dessin du mot, au milieu.
         */
        fun ciel(devant: Bitmap?, boite: RectF): Ciel {
            if (devant == null) return Ciel(PARTOUT, ouvert = false)
            val l = 50; val h = 33
            val petit = Bitmap.createScaledBitmap(devant, l, h, true)
            val px = IntArray(l * h)
            petit.getPixels(px, 0, l, 0, 0, l, h)
            if (petit !== devant) petit.recycle()
            val essais = ArrayList<FloatArray>()
            var y = 9f
            while (y <= 27f) {
                var x = boite.left + 10f
                while (x <= boite.right - 10f) {
                    var libre = 0f; var n = 0
                    for (j in 0 until h) for (i in 0 until l) {
                        val dx = boite.left + (i + 0.5f) / l * (boite.right - boite.left) - x
                        val dy = boite.top + (j + 0.5f) / h * (boite.bottom - boite.top) - y
                        if (dx * dx + dy * dy > 169f) continue
                        n++
                        libre += 1f - (px[j * l + i] ushr 24) / 255f
                    }
                    val mx = (x - 50f) / 26f; val my = (y - 36f) / 25f
                    val derriere = (1f - (mx * mx + my * my)).coerceIn(0f, 1f)
                    essais += floatArrayOf(x, y, libre / n * (1f - 0.6f * derriere))
                    x += 4f
                }
                y += 3f
            }
            val places = ArrayList<FloatArray>()
            for (e in essais.sortedByDescending { it[2] }) {
                if (e[2] < (if (places.isEmpty()) 0.3f else 0.4f) || places.size == 5) break
                if (places.all { (it[0] - e[0]) * (it[0] - e[0]) + (it[1] - e[1]) * (it[1] - e[1]) > 260f }) places += e
            }
            return if (places.isEmpty()) Ciel(PARTOUT, ouvert = false) else Ciel(places, ouvert = true)
        }

        /** L'instant des images figées, pour les fusées de [bouquetFige]. */
        const val INSTANT_FIGE = 10f

        /** Trois gerbes ouvertes, à des âges différents, et une fusée qui monte. */
        fun bouquetFige(ciel: Ciel, nouvelAn: Boolean): List<Fusee> {
            val sortes = arrayOf(Sorte.COURONNES to BLANC, Sorte.PIVOINE to (if (nouvelAn) BLANC else ROUGE), Sorte.SAULE to OR)
            val ages = floatArrayOf(0.75f, 0.6f, 1.15f)
            return ciel.places.take(3).mapIndexed { i, e ->
                Fusee(INSTANT_FIGE - MONTEE - ages[i], e[0], e[1], 19f - 2f * i, sortes[i].first, sortes[i].second, 3 + i)
            } + ciel.places.drop(3).take(1).map { Fusee(INSTANT_FIGE - 0.6f, it[0], it[1], 16f, Sorte.PIVOINE, if (nouvelAn) OR else BLEU, 9) }
        }
    }
}
