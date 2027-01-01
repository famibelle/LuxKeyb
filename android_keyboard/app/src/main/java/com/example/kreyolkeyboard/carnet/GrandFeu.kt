package com.example.kreyolkeyboard.carnet

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.sin

/**
 * Le grand feu du Buergbrennen : un bûcher de bois surmonté de sa croix, des
 * flammes qui partent du bois, et quelques personnes autour.
 *
 * Un seul dessin pour tout le monde : [Habillage] le fige dans le décor des
 * vignettes, du partage et de l'impression, [Brasier] l'anime sur la carte
 * ouverte. Jusqu'au 2027-01-01 le feu n'était que des flammes sur un ovale
 * noir, posées sur la ligne d'horizon : elles brûlaient sur les toits et les
 * ponts, hautes comme un immeuble, et se lisaient comme un incendie.
 *
 * Tout est dans la boîte du paysage (100 × 66), l'origine au pied du bûcher :
 * à l'appelant de placer et de mettre à l'échelle. Une instance par rendu :
 * les vignettes se peignent sur plusieurs fils.
 */
internal class GrandFeu(nuit: Boolean) {

    /**
     * Où brûle le feu d'un lieu : le pied du bûcher dans la boîte du paysage,
     * et sa taille (plus petite au loin). [seul] : le lieu n'a pas de place
     * pour un feu (grotte, sous-bois, porte, foire) ; il brûle hors du cadre,
     * on n'en voit que la lueur et des braises.
     */
    class Place(val x: Float, val y: Float, val taille: Float = 1f, val lueurSeule: Boolean = false)

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trace = Path()
    /** En plein jour, un halo additif plus fort blanchirait le ciel. */
    private val lueur = if (nuit) 0.5f else 0.34f

    private val halo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(0f, 0f, 1f, 0xFFFF9C38.toInt(), 0x00FF5A14, Shader.TileMode.CLAMP)
        xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD)
    }
    private val feuDerriere = LinearGradient(0f, 0f, 0f, -14f,
        intArrayOf(0xFFFFC22E.toInt(), 0xFFFF8A14.toInt(), 0xFFE8481A.toInt(), 0x00D8300A),
        floatArrayOf(0f, 0.4f, 0.75f, 1f), Shader.TileMode.CLAMP)
    private val feuDevant = LinearGradient(0f, 0f, 0f, -8f,
        intArrayOf(0xFFFFF6A8.toInt(), 0xFFFFD23C.toInt(), 0x00FF9A14),
        floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)

    /** La lueur, sous tout le reste. [pouls] autour de 1. */
    fun lueur(c: Canvas, pouls: Float, rayon: Float = 19f) {
        halo.alpha = (255f * (lueur * pouls).coerceIn(0f, 1f)).toInt()
        c.save()
        c.scale(rayon, rayon)
        c.drawRect(-1f, -1.2f, 1f, 0.8f, halo)
        c.restore()
    }

    /**
     * Le feu à l'instant [temps], en secondes. [ardeur] de 0 à 1 le grandit,
     * [vent] de -1 à 1 le couche.
     */
    fun peindre(c: Canvas, temps: Float, ardeur: Float = 0f, vent: Float = 0f) {
        p.shader = null
        p.style = Paint.Style.FILL
        p.color = 0x59201410
        c.drawOval(-6f, -0.7f, 6f, 1f, p)

        langues(c, DERRIERE, feuDerriere, temps, ardeur, vent)
        // La croix de la tradition, habillée de paille et prise dans les
        // flammes : nue et plus haute qu'elles, on ne voyait qu'elle. Puis les
        // bûches, chacune en papier : la tranche de kraft déborde du bois.
        for (kraft in booleanArrayOf(true, false)) {
            baton(c, 0f, -1f, 0f, -8.2f, 1f, kraft, PAILLE)
            baton(c, -1.5f, -6.9f, 1.5f, -6.9f, 1f, kraft, PAILLE)
        }
        for (i in BUCHES.indices step 5) {
            val bois = if (i % 2 == 0) 0xFF6B4226.toInt() else 0xFF55331F.toInt()
            for (kraft in booleanArrayOf(true, false))
                baton(c, BUCHES[i], BUCHES[i + 1], BUCHES[i + 2], BUCHES[i + 3], BUCHES[i + 4], kraft, bois)
        }
        langues(c, DEVANT, feuDevant, temps, ardeur, vent)

        for (i in GENS.indices step 2) personne(c, GENS[i], GENS[i + 1])
    }

    /** Les langues de [forme] : x du pied, demi-largeur, hauteur, phase. */
    private fun langues(c: Canvas, forme: FloatArray, feu: Shader, temps: Float, ardeur: Float, vent: Float) {
        p.style = Paint.Style.FILL
        p.color = 0xFF000000.toInt()
        p.shader = feu
        c.save()
        c.scale(1f, 1f + 0.4f * ardeur)
        for (i in forme.indices step 4) {
            val x = forme[i]
            val l = forme[i + 1]
            val phase = forme[i + 3]
            // Deux ondes sans rapport simple : la hauteur ne bat pas la mesure.
            val h = forme[i + 2] * (1f + 0.14f * sin(temps * 5.1f + phase) + 0.09f * sin(temps * 8.7f + phase * 2.3f))
            // Le ventre puis la pointe, un temps plus tard : l'onde monte.
            val ventre = l * (0.3f * sin(temps * 4.3f + phase) + vent * 0.5f)
            val pointe = l * (0.9f * sin(temps * 4.3f + phase - 1.3f) + vent * 2f)
            trace.rewind()
            trace.moveTo(x - l * 0.7f, 0f)
            trace.cubicTo(x - l * 1.5f, -h * 0.35f, x - l * 0.3f + ventre, -h * 0.55f, x + pointe, -h)
            trace.cubicTo(x + l * 0.5f + ventre, -h * 0.55f, x + l * 1.5f, -h * 0.35f, x + l * 0.7f, 0f)
            trace.close()
            c.drawPath(trace, p)
        }
        c.restore()
        p.shader = null
    }

    private fun baton(c: Canvas, x0: Float, y0: Float, x1: Float, y1: Float, large: Float, kraft: Boolean, bois: Int) {
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        p.strokeWidth = if (kraft) large + 0.35f else large
        p.color = if (kraft) 0xFFC89A62.toInt() else bois
        c.drawLine(x0, y0, x1, y1, p)
        p.style = Paint.Style.FILL
    }

    /** Une silhouette de dos, de [h] unités de haut, tournée vers le feu. */
    private fun personne(c: Canvas, x: Float, h: Float) {
        p.color = 0xFF2B2030.toInt()
        trace.rewind()
        trace.moveTo(x - h * 0.2f, 0.9f)
        trace.lineTo(x - h * 0.23f, 0.9f - h * 0.55f)
        trace.quadTo(x, 0.9f - h * 0.95f, x + h * 0.23f, 0.9f - h * 0.55f)
        trace.lineTo(x + h * 0.2f, 0.9f)
        trace.close()
        c.drawPath(trace, p)
        c.drawOval(x - h * 0.14f, 0.9f - h, x + h * 0.14f, 0.9f - h * 0.7f, p)
    }

    /** Quelques braises à leur place, pour une image figée. */
    fun braisesFigees(c: Canvas, alea: Paysages.Alea, lueurSeule: Boolean) {
        p.shader = null
        p.style = Paint.Style.FILL
        repeat(14) {
            val x = if (lueurSeule) alea() * 16f else (alea() - 0.5f) * 9f
            val y = -4f - alea() * 14f
            p.color = if (it % 3 == 0) 0xE6FFF176.toInt() else 0xE6FFA726.toInt()
            c.drawCircle(x, y, 0.14f + alea() * 0.18f, p)
        }
    }

    companion object {
        /** L'instant des images figées : des langues toutes différentes. */
        const val INSTANT_FIGE = 1.7f

        private const val PAILLE = 0xFF9A6A2C.toInt()

        private val DERRIERE = floatArrayOf(
            -3.3f, 1.4f, 6.6f, 0.4f, 3.3f, 1.4f, 6.2f, 1.3f, -1.7f, 1.7f, 9.6f, 2.1f, 1.8f, 1.7f, 9f, 5.2f, 0f, 2f, 11.6f, 3.7f)
        private val DEVANT = floatArrayOf(
            -2.3f, 1f, 4.2f, 1.1f, 0.2f, 1.2f, 6.2f, 4.4f, 2.4f, 0.9f, 3.8f, 2.6f)
        /** Les bûches, du fond vers l'avant : pied, tête, épaisseur. */
        private val BUCHES = floatArrayOf(
            -3.2f, 0f, 0.8f, -5.6f, 0.8f,
            3.2f, 0f, -0.8f, -5.6f, 0.8f,
            -4.3f, 0.1f, 0.2f, -4.6f, 0.85f,
            4.3f, 0.1f, -0.2f, -4.6f, 0.85f,
            -3.6f, 0.3f, 3.4f, 0f, 0.9f)
        /** Les gens : x et taille. Un groupe de chaque côté, un enfant dans chacun. */
        private val GENS = floatArrayOf(-8.4f, 2.5f, -7f, 1.6f, 6.9f, 2.4f, 8.2f, 2.6f, 9.5f, 1.7f)

        private val HORS_CADRE = Place(1f, 56f, lueurSeule = true)

        /**
         * Là où l'on ferait vraiment un feu : un pré, une berge, une place,
         * jamais un toit, un pont ou un rocher. À l'œil, sur
         * `planche_feu_lieux.png` ; le bord compte, le dessin du mot couvre
         * le milieu (17 à 83) et la vignette rogne six unités de chaque côté.
         */
        fun place(lieu: Lieu): Place = when (lieu) {
            Lieu.ROUT_BRECK -> Place(85f, 50f)
            Lieu.VEIANEN -> Place(84f, 50f, 0.8f)
            Lieu.ESCH_SAUER -> Place(13f, 58f)
            Lieu.MUSEL -> Place(13f, 30f, 0.65f)
            Lieu.NEIMENSTER -> Place(14f, 54f, 0.9f)
            Lieu.GELLE_FRA -> Place(14f, 57f, 0.9f)
            Lieu.STAD -> Place(14f, 60f)
            Lieu.PAFENDALL -> Place(87f, 52f, 0.9f)
            Lieu.ANSEBUERG -> Place(14f, 58f)
            Lieu.BELVAL -> Place(14f, 59f)
            Lieu.NEI_BRECK -> Place(14f, 60f)
            Lieu.OURDALL -> Place(80f, 60f, 0.9f)
            Lieu.STAUSEI -> Place(14f, 60f)
            Lieu.CONZEFENN -> Place(86f, 58f)
            Lieu.HAFF_REIMECH -> Place(14f, 60f)
            Lieu.NAPOLEONSGAART -> Place(16f, 52f)
            Lieu.PEITRUSDALL -> Place(14f, 58f)
            Lieu.DUMONGSHAFF -> Place(14f, 60f)
            Lieu.FOUER, Lieu.MELLERDALL, Lieu.BREEDEWEE, Lieu.BAERDREF, Lieu.FELSMILLEN, Lieu.HOHLLAY,
            Lieu.KALLEKTUFFQUELL, Lieu.WOLLEFSSCHLUCHT, Lieu.PRIEDEGTSTULL -> HORS_CADRE
        }
    }
}
