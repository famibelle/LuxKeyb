package com.example.kreyolkeyboard.carnet

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import android.util.LruCache
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Le lieu de la carte, en fond de sa moitié basse, dans la seule teinte de la
 * face (propriétaire, 2026-12-28 : le fond uni autour du texte était vide).
 *
 * Il se voit autour du panneau de texte, jamais dessous : le panneau garde son
 * fond uni, sans quoi la glose se lit moins bien. Son dessin monte avec la
 * rareté, comme le métal du cadre :
 *
 * - *commun* : des aplats très pâles ;
 * - *peu commun* : la gouache et son grain ;
 * - *rare* : la gouache, ses contours gravés dans la même teinte ;
 * - *très rare* : la gouache, ses contours à l'or.
 *
 * Carte ouverte, image partagée et carte imprimée (propriétaire, 2026-12-28) :
 * seule une vignette n'a pas la place.
 */
object FondDuLieu {

    /** Où il se peint, en unités de carte : de sous la plaque au pied de la face. */
    val ZONE = RectF(12f, 216f, 288f, 430f)

    /**
     * Au-delà, un fond pâle ne gagne rien et pèse en mémoire. Sur papier, où
     * la carte fait 57 mm de large, c'est encore 345 points par pouce.
     */
    private const val ECHELLE_MAX = 2.6f

    /**
     * Ce qu'on garde du lieu : [zoom] à partir de la taille qui couvre [ZONE],
     * puis [x] et [y], de 0 (bord gauche, haut) à 1 (bord droit, bas).
     */
    class Cadre(val x: Float = 0.5f, val zoom: Float = 1f, val y: Float = 0.5f)

    /**
     * Le panneau cache le milieu : chaque lieu est décalé pour que ce qui le
     * fait reconnaître tombe sur un flanc ou sous la plaque.
     */
    private val CADRES: Map<Lieu, Cadre> = mapOf(
        Lieu.ROUT_BRECK to Cadre(0.0f),
        Lieu.VEIANEN to Cadre(0.37f),
        Lieu.ESCH_SAUER to Cadre(1.0f),
        Lieu.MUSEL to Cadre(0.55f),
        Lieu.NEIMENSTER to Cadre(0.5f),
        Lieu.GELLE_FRA to Cadre(0.53f),
        Lieu.FOUER to Cadre(0.3f),
        Lieu.MELLERDALL to Cadre(0.34f, 1.25f),
        Lieu.STAD to Cadre(0.3f),
        Lieu.BREEDEWEE to Cadre(0.5f),
        Lieu.PAFENDALL to Cadre(0.6f),
        Lieu.ANSEBUERG to Cadre(0.46f, 1.5f, 0.75f),
        Lieu.BELVAL to Cadre(0.37f),
        Lieu.BAERDREF to Cadre(0.5f),
        Lieu.NEI_BRECK to Cadre(0.3f),
        Lieu.FELSMILLEN to Cadre(0.5f),
        Lieu.OURDALL to Cadre(1.0f),
        Lieu.STAUSEI to Cadre(0.5f),
        Lieu.CONZEFENN to Cadre(0.6f),
        Lieu.HAFF_REIMECH to Cadre(0.75f),
        Lieu.HOHLLAY to Cadre(0.1f),
        Lieu.NAPOLEONSGAART to Cadre(0.0f),
        Lieu.KALLEKTUFFQUELL to Cadre(0.7f),
        Lieu.PEITRUSDALL to Cadre(0.49f, 1.5f, 0.15f),
        Lieu.WOLLEFSSCHLUCHT to Cadre(0.0f),
        Lieu.PRIEDEGTSTULL to Cadre(0.3f),
        Lieu.DUMONGSHAFF to Cadre(0.1f),
    )

    fun cadre(lieu: Lieu): Cadre = CADRES[lieu] ?: Cadre()

    private val SATURATION = floatArrayOf(0.22f, 0.38f, 0.44f, 0.50f)
    private val VALEUR = floatArrayOf(0.85f, 0.72f, 0.66f, 0.60f)
    private const val OR = 0xC8922A

    /** Une carte ouverte et ses deux voisines, à moins d'un mégaoctet et demi chacune. */
    private val CACHE = object : LruCache<String, Bitmap>(6 * 1024 * 1024) {
        override fun sizeOf(cle: String, valeur: Bitmap): Int = valeur.byteCount
    }

    /**
     * Le fond, prêt à poser sur [ZONE], ou `null` si la mémoire manque : la
     * carte garde alors sa face unie. [teinte] est celle de la face.
     */
    fun image(lieu: Lieu, champ: Champ?, rarete: Rarete, teinte: Float, largeurPx: Int): Bitmap? {
        if (largeurPx <= 0) return null
        enCache(lieu, champ, rarete, teinte, largeurPx)?.let { return it }
        val cle = cle(lieu, champ, rarete, teinte, largeurPx)
        return try {
            rendre(lieu, champ, rarete, teinte, min(largeurPx / Ornement.LARGEUR, ECHELLE_MAX))
                ?.also { CACHE.put(cle, it) }
        } catch (e: OutOfMemoryError) {
            null
        }
    }

    /** Le fond s'il est déjà prêt, sans rien calculer. */
    fun enCache(lieu: Lieu, champ: Champ?, rarete: Rarete, teinte: Float, largeurPx: Int): Bitmap? =
        CACHE.get(cle(lieu, champ, rarete, teinte, largeurPx))

    private fun cle(lieu: Lieu, champ: Champ?, rarete: Rarete, teinte: Float, largeurPx: Int) =
        "${lieu.ordinal}_${champ?.ordinal}_${rarete.ordinal}_${teinte}_$largeurPx"

    /** La force du fond [ms] après son arrivée sur une carte déjà ouverte. */
    fun opacite(ms: Long): Float {
        val t = (ms / FONDU_MS).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    private const val FONDU_MS = 350f

    private fun rendre(lieu: Lieu, champ: Champ?, rarete: Rarete, teinte: Float, u: Float): Bitmap? {
        val palier = rarete.ordinal
        val l = (ZONE.width() * u).toInt()
        val h = (ZONE.height() * u).toInt()
        val plat = if (palier != 1) pixels(lieu, champ, l, h, Paysages.Facture.VIGNETTE) ?: return null else null
        val peint = if (palier == 0) plat!! else pixels(lieu, champ, l, h, Paysages.Facture.GOUACHE) ?: return null
        // Les contours se lisent sur les aplats : le grain de la gouache en ferait partout.
        val encre = if (palier == 3) OR else ton(teinte, 0.55f, 0.45f) and 0xFFFFFF
        val traits = if (palier >= 2) graver(plat!!, l, h, encre) else null
        teinter(peint, ton(teinte, SATURATION[palier], VALEUR[palier]), ton(teinte, 0.06f, 1f))

        val image = Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(image)
        c.scale(u, u)
        c.translate(-ZONE.left, -ZONE.top)
        val bord = 12f + palier * 2f
        c.clipPath(Path().apply {
            addRoundRect(
                RectF(bord, bord, Ornement.LARGEUR - bord, Ornement.HAUTEUR - bord), 11f, 11f, Path.Direction.CW
            )
        })
        val p = Paint(Paint.FILTER_BITMAP_FLAG)
        p.alpha = 225
        poser(c, peint, l, h, p)
        if (traits != null) {
            // Pas de contours au pied : dans l'herbe et les pavés, ils grouillent.
            val calque = c.saveLayer(ZONE, null)
            p.alpha = if (palier == 3) 225 else 110
            poser(c, traits, l, h, p)
            fondre(c, 375f, 400f, Color.BLACK, 0)
            c.restoreToCount(calque)
        }
        // Il naît sous la plaque, sans bord franc de chaque côté d'elle.
        fondre(c, ZONE.top, ZONE.top + 24f, 0, Color.BLACK)
        return image
    }

    private fun poser(c: Canvas, pixels: IntArray, l: Int, h: Int, p: Paint) {
        val b = Bitmap.createBitmap(pixels, l, h, Bitmap.Config.ARGB_8888)
        c.drawBitmap(b, null, ZONE, p)
        b.recycle()
    }

    private fun fondre(c: Canvas, de: Float, a: Float, debut: Int, fin: Int) {
        c.drawRect(ZONE, Paint().apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
            shader = LinearGradient(0f, de, 0f, a, debut, fin, Shader.TileMode.CLAMP)
        })
    }

    /**
     * Le lieu au matin, l'heure la plus lisible une fois ramenée à une teinte,
     * cadré par [cadre]. Sans saison : le fond d'une carte ne change pas.
     */
    private fun pixels(lieu: Lieu, champ: Champ?, l: Int, h: Int, facture: Paysages.Facture): IntArray? {
        val k = cadre(lieu)
        val e = max(l / Paysages.LARGEUR, h / Paysages.HAUTEUR) * k.zoom
        val lp = (Paysages.LARGEUR * e).toInt().coerceAtLeast(l)
        val hp = (Paysages.HAUTEUR * e).toInt().coerceAtLeast(h)
        val source = Paysages.rendreHorsCache(lieu, Heure.de(Rarete.COMMUN, champ?.hue), lp, hp, facture) ?: return null
        val px = IntArray(l * h)
        source.getPixels(px, 0, l, ((lp - l) * k.x).toInt(), ((hp - h) * k.y).toInt(), l, h)
        source.recycle()
        return px
    }

    /**
     * Rejoue la clarté de [px] entre [sombre] et [clair]. Étirée entre ses
     * centiles 3 et 97 : un sous-bois et un ciel de vigne pèsent pareil.
     */
    private fun teinter(px: IntArray, sombre: Int, clair: Int) {
        val compte = IntArray(256)
        for (c in px) compte[clarte(c)]++
        val seuil = px.size * 3 / 100
        var bas = 0
        var n = compte[0]
        while (n < seuil && bas < 254) n += compte[++bas]
        var haut = 255
        n = compte[255]
        while (n < seuil && haut > bas + 1) n += compte[--haut]
        val table = IntArray(256) { i ->
            val t = ((i - bas) / (haut - bas).toFloat()).coerceIn(0f, 1f)
            fun m(a: Int, b: Int) = (a + (b - a) * t).toInt()
            Color.rgb(
                m(Color.red(sombre), Color.red(clair)),
                m(Color.green(sombre), Color.green(clair)),
                m(Color.blue(sombre), Color.blue(clair))
            )
        }
        for (i in px.indices) px[i] = table[clarte(px[i])]
    }

    private fun clarte(c: Int): Int = (Color.red(c) * 77 + Color.green(c) * 151 + Color.blue(c) * 28) shr 8

    /** Les contours de [px], à l'encre [encre] (sans alpha), sur du transparent. */
    private fun graver(px: IntArray, l: Int, h: Int, encre: Int): IntArray {
        val traits = IntArray(l * h)
        for (y in 1 until h - 1) for (x in 1 until l - 1) {
            val i = y * l + x
            val g = max(
                ecart(px[i + 1], px[i - 1], 16) + ecart(px[i + l], px[i - l], 16),
                max(
                    ecart(px[i + 1], px[i - 1], 8) + ecart(px[i + l], px[i - l], 8),
                    ecart(px[i + 1], px[i - 1], 0) + ecart(px[i + l], px[i - l], 0)
                )
            )
            traits[i] = encre or (((g - 14) * 5).coerceIn(0, 235) shl 24)
        }
        return traits
    }

    private fun ecart(a: Int, b: Int, d: Int): Int = abs(((a shr d) and 255) - ((b shr d) and 255))

    private fun ton(teinte: Float, s: Float, v: Float): Int = Color.HSVToColor(floatArrayOf(teinte, s, v))
}
