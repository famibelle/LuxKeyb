package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import kotlin.math.exp

/**
 * Ce qui ne bouge pas sur le sachet de [Dechirure], rendu une fois en images.
 *
 * Mis en place le 2026-12-22 d'après la maquette `maquettes/sachet-et-cartes.html`,
 * validée par le propriétaire (« exactement ce que j'avais en tête »), qui
 * réunit les idées de `IDEES-POCHETTE.md`. Ici les parties fixes :
 *
 * - le film rouge, ses **rayons** derrière l'éventail (idée 12) et ses **bords
 *   irisés** blanc et bleu ciel (idée 11) ;
 * - le **château** du théâtre de papier, plan du fond (idée 13) ; les collines
 *   de devant ont leur propre image ([devant]) parce qu'elles glissent ;
 * - l'**ombrage en cylindre** et la taille pincée (idée 6) ;
 * - les **six étages de lecture** (idée 14) et le **bandeau bas** avec sa
 *   pastille et ses coins (idée 16), dans [textes], qu'on repose par-dessus
 *   le voile (idée 17) ;
 * - les **plis et le grain** du film (idée 3), que [Dechirure] n'allume que
 *   sous la lumière ;
 * - l'**ombre portée**, floutée une fois (idée 8).
 *
 * Tout est rendu quand le sachet prend sa taille, dans des images un peu plus
 * grandes que lui ([marge]) pour que les plans puissent glisser, et rendu à la
 * mémoire quand il quitte l'écran : rien ne se recalcule à chaque image. Le
 * contour pincé est **peint dedans** une fois pour toutes, sur un canevas
 * logiciel, où un découpage ne coûte rien ; à l'écran on ne découpe jamais
 * autrement qu'en rectangle (voir [Dechirure.dessinerPochette]).
 *
 * Les coordonnées viennent de la maquette, dessinée pour un sachet de
 * 280 × 420 : [x] et [y] les ramènent à la taille réelle.
 */
internal class FaceSachet(
    private val context: Context,
    /** Le nom du jeu, en haut : « Wuertplaz », « Wuertduell », « Dageswuert ». */
    private val titre: String,
    /** Le nom de la pochette, en grand et en or : « Gewonnen! » ; rien s'il n'y en a pas. */
    private val nom: String?,
    /** Le type de pochette en petites capitales : le palier garanti ; rien pour une pochette de communes. */
    private val type: String?,
    private val nombre: Int,
    /** Le pictogramme du jeu d'origine, dans le coin (idée 15) ; rien s'il n'y en a pas. */
    private val picto: String?,
    private val couleur: Int
) {
    var largeur = 0f; private set
    var hauteur = 0f; private set
    /** L'unité de la maquette : un point d'un sachet de 280 de large. */
    var k = 0f; private set
    /** Ce que les images débordent du sachet de chaque côté, pour le glissement des plans. */
    var marge = 0f; private set

    /** Le film, les rayons et les bords irisés. */
    var face: Bitmap? = null; private set
    /** Le plan du fond : les collines bleu nuit et le château, qui glissent peu. */
    var fond: Bitmap? = null; private set
    /** Les collines de papier de devant, qui glissent plus que l'éventail. */
    var devant: Bitmap? = null; private set
    /** L'ombrage en cylindre et les deux soudures, avec leurs stries au repos. */
    var ombrage: Bitmap? = null; private set
    /** Les stries des soudures en pleine lumière, que [Dechirure] n'allume que sous la lampe (idée 4). */
    var stries: Bitmap? = null; private set
    /** Les textes, les bandeaux, la pastille et le repère du jeu : ce que le voile ne doit pas effacer. */
    var textes: Bitmap? = null; private set
    /** Les plis et le grain du film, en blanc. */
    var plis: Bitmap? = null; private set
    /** L'ombre portée, déjà floutée ; voir [margeOmbre]. */
    var ombre: Bitmap? = null; private set
    var margeOmbre = 0f; private set

    /** Les bandes irisées, dans le repère du sachet, pour leur reflet (idée 11). */
    val bandes = Path()

    /** Le centre de l'éventail, dans le repère du sachet. */
    val eventailX get() = largeur / 2f
    val eventailY get() = y(196f)

    fun x(u: Float) = u * k
    fun y(v: Float) = v / 420f * hauteur

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val police: Typeface by lazy {
        runCatching { Typeface.createFromAsset(context.assets, "fonts/sachet_titre.ttf") }
            .getOrDefault(Typeface.DEFAULT_BOLD)
    }

    /**
     * Rend les images pour un sachet de [l] × [h]. [contour] est le sachet entier,
     * serti et pincé, dans son propre repère ; [ligne] la ligne de déchirure et
     * [basSoudure] le haut de la soudure du bas, depuis le haut du sachet.
     */
    fun preparer(l: Float, h: Float, contour: Path, ligne: Float, basSoudure: Float) {
        liberer()
        largeur = l; hauteur = h; k = l / 280f; marge = x(14f)
        face = image { c -> dessinerFace(c, contour, ligne, basSoudure) }
        fond = image { c -> dessinerChateau(c) }
        devant = image { c -> dessinerDevant(c) }
        ombrage = image { c ->
            dessinerOmbrage(c, contour, ligne, basSoudure)
            c.clipPath(contour)
            dessinerSoudures(c, ligne, basSoudure, false)
        }
        stries = image { c -> c.clipPath(contour); dessinerSoudures(c, ligne, basSoudure, true) }
        textes = image { c -> c.clipPath(contour); dessinerTextes(c, basSoudure) }
        plis = image { c -> dessinerPlis(c, ligne, basSoudure) }
        dessinerOmbre()
    }

    fun liberer() {
        listOf(face, fond, devant, ombrage, stries, textes, plis, ombre).forEach { it?.recycle() }
        face = null; fond = null; devant = null; ombrage = null; stries = null
        textes = null; plis = null; ombre = null
        bandes.reset()
    }

    private fun image(dessin: (Canvas) -> Unit): Bitmap {
        val b = Bitmap.createBitmap(
            (largeur + 2 * marge).toInt().coerceAtLeast(1),
            (hauteur + 2 * marge).toInt().coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        val c = Canvas(b)
        c.translate(marge, marge)
        dessin(c)
        return b
    }

    private fun dessinerFace(c: Canvas, contour: Path, ligne: Float, basSoudure: Float) {
        p.color = Color.BLACK
        p.shader = LinearGradient(
            0f, 0f, largeur * 0.35f, hauteur,
            intArrayOf(eclaircir(couleur, 0.14f), couleur, assombrir(couleur, 0.22f)),
            floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP
        )
        c.drawRect(-marge, -marge, largeur + marge, hauteur + marge, p)
        // Les rayons derrière l'éventail (idée 12) : clairs une fois sur deux,
        // ils s'éteignent vers les bords. Ils s'éclairent d'eux-mêmes sous le voile.
        val rayons = Path()
        val r = x(420f)
        val n = 22
        for (i in 0 until n) {
            val a0 = i * 360f / n
            rayons.moveTo(eventailX, eventailY)
            rayons.arcTo(RectF(eventailX - r, eventailY - r, eventailX + r, eventailY + r), a0, 180f / n)
            rayons.close()
        }
        p.shader = RadialGradient(
            eventailX, eventailY, x(260f),
            intArrayOf(Color.argb(140, 255, 150, 150), Color.argb(0, 255, 120, 120)), null, Shader.TileMode.CLAMP
        )
        c.drawPath(rayons, p)
        p.shader = null
        // Les bords irisés aux couleurs du drapeau (idée 11) : une bande blanche
        // et une bleu ciel, en quart de cercle, depuis le coin en haut à gauche
        // et le coin en bas à droite. Coupe franche : pas de dégradé du rouge au bleu.
        val haut = 0f to ligne
        val bas = largeur to basSoudure
        fun arc(cx: Float, cy: Float, r0: Float, r1: Float, depart: Float): Path {
            val a = Path()
            a.arcTo(RectF(cx - r1, cy - r1, cx + r1, cy + r1), depart, 90f, true)
            a.arcTo(RectF(cx - r0, cy - r0, cx + r0, cy + r0), depart + 90f, -90f)
            a.close()
            a.op(contour, Path.Op.INTERSECT)
            return a
        }
        val blanches = listOf(
            arc(haut.first - x(20f), haut.second, x(66f), x(73f), 0f),
            arc(bas.first + x(20f), bas.second, x(66f), x(73f), 180f)
        )
        val bleues = listOf(
            arc(haut.first - x(20f), haut.second, x(77f), x(83f), 0f),
            arc(bas.first + x(20f), bas.second, x(77f), x(83f), 180f)
        )
        p.color = Color.WHITE
        blanches.forEach { c.drawPath(it, p); bandes.addPath(it) }
        p.color = BLEU_CIEL
        bleues.forEach { c.drawPath(it, p); bandes.addPath(it) }
    }

    /**
     * Le plan du fond : des collines bleu nuit et un château sur la plus haute,
     * à droite, là où l'éventail le laisse voir (idée 13). Un château fort, pas
     * un monument précis : il dit « Luxembourg » sans copier une photo.
     */
    private fun dessinerChateau(c: Canvas) {
        p.color = BLEU_NUIT
        val collines = Path().apply {
            moveTo(x(-20f), y(222f))
            cubicTo(x(10f), y(200f), x(40f), y(196f), x(70f), y(212f))
            cubicTo(x(120f), y(236f), x(170f), y(190f), x(214f), y(166f))
            cubicTo(x(250f), y(150f), x(280f), y(160f), x(310f), y(176f))
            lineTo(x(310f), y(290f)); lineTo(x(-20f), y(290f)); close()
        }
        c.drawPath(collines, p)
        val cx = x(246f)
        val base = y(168f)
        // Le corps du château, ses trois tours et leurs créneaux, en unités de la maquette.
        fun bloc(l: Float, t: Float, w: Float, h: Float) = c.drawRect(cx + x(l), base + x(t), cx + x(l + w), base + x(t + h), p)
        bloc(-34f, -34f, 68f, 36f); bloc(-44f, -56f, 20f, 58f); bloc(20f, -48f, 18f, 50f); bloc(-8f, -70f, 16f, 40f)
        for (i in 0 until 3) { bloc(-44f + i * 7f, -62f, 4f, 7f); bloc(20f + i * 6.5f, -54f, 4f, 7f) }
        bloc(-8f, -76f, 4f, 7f); bloc(4f, -76f, 4f, 7f)
        p.color = 0xFFFFD54F.toInt()
        listOf(-36f to -44f, 26f to -36f, -3f to -58f, -18f to -20f, 6f to -20f).forEach { (a, b) -> bloc(a, b, 3.5f, 5f) }
    }

    /** Le plan de devant : des collines de papier blanc, découpées, qui passent devant le bas de l'éventail. */
    private fun dessinerDevant(c: Canvas) {
        val bord = Path().apply {
            moveTo(x(-20f), y(272f))
            cubicTo(x(40f), y(236f), x(90f), y(252f), x(140f), y(262f))
            cubicTo(x(190f), y(272f), x(230f), y(240f), x(300f), y(256f))
        }
        val colline = Path(bord).apply {
            lineTo(x(300f), y(296f))
            cubicTo(x(220f), y(304f), x(120f), y(290f), x(-20f), y(300f))
            close()
        }
        p.color = PAPIER
        p.setShadowLayer(x(6f), 0f, -x(2f), Color.argb(90, 60, 0, 0))
        c.drawPath(colline, p)
        p.clearShadowLayer()
        // Le bord découpé laisse voir l'épaisseur du carton.
        p.style = Paint.Style.STROKE
        p.strokeWidth = x(1f)
        p.color = Color.argb(204, 190, 160, 120)
        c.drawPath(bord, p)
        p.style = Paint.Style.FILL
        // Quelques herbes de papier.
        p.color = 0xFFE9DFC9.toInt()
        for (i in 0 until 9) {
            val gx = x(14f + i * 31f)
            val gy = y(278f) + x((i % 3) * 4f)
            val herbe = Path().apply {
                moveTo(gx, gy); lineTo(gx + x(4f), gy - x(12f + (i % 2) * 5f)); lineTo(gx + x(8f), gy); close()
            }
            c.drawPath(herbe, p)
        }
    }

    /** L'ombrage en cylindre et la taille pincée (idée 6) : le sachet est bombé, pas plat. */
    private fun dessinerOmbrage(c: Canvas, contour: Path, ligne: Float, basSoudure: Float) {
        p.color = Color.BLACK
        p.shader = LinearGradient(
            0f, 0f, largeur, 0f,
            intArrayOf(
                Color.argb(87, 40, 0, 0), Color.argb(20, 40, 0, 0), Color.argb(26, 255, 255, 255),
                Color.argb(0, 0, 0, 0), Color.argb(31, 40, 0, 0), Color.argb(97, 40, 0, 0)
            ),
            floatArrayOf(0f, 0.1f, 0.3f, 0.55f, 0.88f, 1f), Shader.TileMode.CLAMP
        )
        c.drawRect(-marge, ligne, largeur + marge, basSoudure, p)
        p.shader = LinearGradient(0f, ligne, 0f, ligne + x(22f), Color.argb(64, 40, 0, 0), 0, Shader.TileMode.CLAMP)
        c.drawRect(-marge, ligne, largeur + marge, ligne + x(22f), p)
        p.shader = LinearGradient(0f, basSoudure - x(22f), 0f, basSoudure, 0, Color.argb(71, 40, 0, 0), Shader.TileMode.CLAMP)
        c.drawRect(-marge, basSoudure - x(22f), largeur + marge, basSoudure, p)
        p.shader = null
        // Le liseré clair le long des bords.
        p.style = Paint.Style.STROKE
        p.strokeWidth = x(1.2f)
        p.color = Color.argb(77, 255, 255, 255)
        c.drawPath(contour, p)
        p.style = Paint.Style.FILL
    }

    /**
     * Les six étages de lecture (idée 14) et le bandeau bas (idée 16).
     *
     * Chaque texte est mesuré et réduit s'il ne tient pas : les noms des jeux
     * vont de dix à quinze signes, et le palier en luxembourgeois peut en
     * compter vingt-huit.
     */
    private fun dessinerTextes(c: Canvas, basSoudure: Float) {
        val t = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        val utile = largeur - x(28f)
        fun ajuster(taille: Float, texte: String, place: Float = utile) {
            t.textSize = taille
            val w = t.measureText(texte)
            if (w > place) t.textSize = taille * place / w
        }
        fun contourne(texte: String, cx: Float, by: Float, epaisseur: Float, remplissage: Paint.() -> Unit, filet: Float = 0f) {
            t.style = Paint.Style.STROKE
            t.strokeJoin = Paint.Join.ROUND
            t.strokeWidth = epaisseur
            t.color = ENCRE
            t.shader = null
            c.drawText(texte, cx, by, t)
            if (filet > 0f) {
                t.strokeWidth = filet
                t.color = Color.WHITE
                c.drawText(texte, cx, by, t)
            }
            t.style = Paint.Style.FILL
            t.remplissage()
            c.drawText(texte, cx, by, t)
            t.shader = null
        }
        // 1. Le jeu.
        t.typeface = police
        ajuster(x(31f), titre)
        contourne(titre, largeur / 2f, y(76f), x(6f), { color = Color.WHITE })
        // 2. Ce que c'est.
        p.color = Color.argb(140, 26, 26, 26)
        c.drawRect(-marge, y(85f), largeur + marge, y(102f), p)
        p.color = Color.argb(217, 255, 255, 255)
        c.drawRect(-marge, y(85f), largeur + marge, y(85f) + x(0.8f), p)
        c.drawRect(-marge, y(102f) - x(0.8f), largeur + marge, y(102f), p)
        t.typeface = Typeface.DEFAULT_BOLD
        t.letterSpacing = 0.27f
        ajuster(x(9.5f), BANDEAU)
        t.color = Color.WHITE
        c.drawText(BANDEAU, largeur / 2f, y(96.8f), t)
        t.letterSpacing = 0f
        // 3. Le décor : dans [face] et [devant].
        // 4. Le nom de la pochette, en or, avec un filet blanc, un contour sombre et une ombre.
        if (nom != null) {
            t.typeface = police
            ajuster(x(41f), nom)
            t.style = Paint.Style.STROKE
            t.strokeJoin = Paint.Join.ROUND
            t.strokeWidth = x(8f)
            t.color = ENCRE
            t.setShadowLayer(x(2f), 0f, x(3f), Color.argb(128, 40, 0, 0))
            c.drawText(nom, largeur / 2f, y(327f), t)
            t.clearShadowLayer()
            val or = LinearGradient(0f, y(327f) - t.textSize * 0.75f, 0f, y(327f), OR_CLAIR, OR, Shader.TileMode.CLAMP)
            contourne(nom, largeur / 2f, y(327f), x(8f), { shader = or }, x(2.6f))
        }
        // 5. Le type de pochette.
        if (type != null) {
            t.typeface = Typeface.DEFAULT_BOLD
            t.letterSpacing = 0.27f
            ajuster(x(11f), type)
            contourne(type, largeur / 2f, y(347f), x(3.4f), { color = Color.WHITE })
            t.letterSpacing = 0f
        }
        // 6. Le bandeau bas, ses coins et la pastille du nombre (idée 16).
        val y0 = y(358f)
        val y1 = y(388f)
        p.color = Color.argb(140, 26, 26, 26)
        c.drawRect(-marge, y0, largeur + marge, y1, p)
        p.color = Color.argb(230, 255, 255, 255)
        c.drawRect(-marge, y0, largeur + marge, y0 + x(1f), p)
        c.drawRect(-marge, y1 - x(1f), largeur + marge, y1, p)
        p.color = assombrir(couleur, 0.15f)
        c.drawPath(Path().apply { moveTo(-marge, y(346f)); lineTo(x(42f), basSoudure); lineTo(-marge, basSoudure); close() }, p)
        c.drawPath(Path().apply { moveTo(largeur + marge, y(346f)); lineTo(largeur - x(42f), basSoudure); lineTo(largeur + marge, basSoudure); close() }, p)
        // Le médaillon d'édition, ton sur ton, dans le coin de droite.
        val mx = largeur - x(14f)
        val my = y(381f)
        p.color = Color.argb(140, 150, 10, 25)
        c.drawCircle(mx, my, x(8.5f), p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = x(0.8f)
        p.color = Color.argb(230, 150, 10, 25)
        c.drawCircle(mx, my, x(6f), p)
        for (i in 0 until 8) {
            val a = i * Math.PI / 4
            val co = kotlin.math.cos(a).toFloat()
            val si = kotlin.math.sin(a).toFloat()
            c.drawLine(mx + co * x(2f), my + si * x(2f), mx + co * x(4.6f), my + si * x(4.6f), p)
        }
        p.style = Paint.Style.FILL
        // La pastille : le chiffre se lit sans lire le mot.
        val chiffre = nombre.toString()
        val mot = if (nombre == 1) "Kaart" else "Kaarten"
        t.typeface = Typeface.DEFAULT_BOLD
        t.textSize = x(15f)
        val largeurMot = t.measureText(mot)
        val r = x(11.5f)
        val ensemble = 2 * r + x(7f) + largeurMot
        val px = largeur / 2f - ensemble / 2f + r
        val py = (y0 + y1) / 2f
        p.color = couleur
        c.drawCircle(px, py, r, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = x(2.2f)
        p.color = Color.WHITE
        c.drawCircle(px, py, r, p)
        p.style = Paint.Style.FILL
        t.typeface = police
        t.textSize = x(if (chiffre.length > 1) 13f else 16f)
        t.color = Color.WHITE
        c.drawText(chiffre, px, py + t.textSize * 0.35f, t)
        t.typeface = Typeface.DEFAULT_BOLD
        t.textSize = x(15f)
        t.textAlign = Paint.Align.LEFT
        c.drawText(mot, px + r + x(7f), py + x(5.3f), t)
        t.textAlign = Paint.Align.CENTER
        // Le repère du jeu d'origine, dans le coin de la soudure (idée 15) :
        // son pictogramme, celui des cartes du hub, sur une pastille sombre.
        if (picto != null) {
            p.color = Color.argb(217, 26, 26, 26)
            c.drawRoundRect(largeur - x(44f), x(7f), largeur - x(12f), x(27f), x(5f), x(5f), p)
            t.typeface = Typeface.DEFAULT
            t.textSize = x(13f)
            t.color = Color.WHITE
            c.drawText(picto, largeur - x(28f), x(22f), t)
        }
    }

    /**
     * Les deux soudures (idée 4). En haut, de l'acier brossé, du bord jusqu'aux
     * pointillés ; en bas, le film écrasé, teinté. Deux rangs de stries
     * claires et sombres, et un pli qui ondule à peine. Avec [allumees], les
     * seules stries claires, à pleine force, chacune un peu différente de sa
     * voisine : [Dechirure] les montre sous la lampe seulement, si bien
     * qu'elles s'allument une à une quand la lumière passe.
     */
    private fun dessinerSoudures(c: Canvas, ligne: Float, basSoudure: Float, allumees: Boolean) {
        for (haut in listOf(true, false)) {
            val y0 = if (haut) -marge else basSoudure
            val y1 = if (haut) ligne else hauteur + marge
            if (!allumees) {
                // Opaque : le pinceau garde sinon la transparence du dernier trait.
                p.color = Color.BLACK
                if (haut) {
                    p.shader = LinearGradient(
                        0f, 0f, 0f, ligne,
                        intArrayOf(0xFFC9CFD3.toInt(), 0xFF7E878C.toInt(), 0xFF9AA3A9.toInt(), 0xFF5D666B.toInt()),
                        floatArrayOf(0f, 0.45f, 0.7f, 1f), Shader.TileMode.CLAMP
                    )
                } else p.color = Color.argb(46, 120, 0, 10)
                c.drawRect(-marge, y0, largeur + marge, y1, p)
                p.shader = null
            }
            val ya = (if (haut) 0f else basSoudure) + x(5f)
            val yb = (if (haut) ligne else hauteur) - x(4f)
            val milieu = (ya + yb) / 2f
            for ((a, b) in listOf(ya to milieu - x(1f), milieu + x(1f) to yb)) {
                var sx = x(2f)
                var i = 0
                while (sx < largeur - x(1f)) {
                    if (allumees) {
                        p.color = Color.argb((255 * (0.7f + 0.3f * kotlin.math.sin(i * 1.7f + a / k))).toInt(), 255, 255, 255)
                        c.drawRect(sx, a, sx + x(1.5f), b, p)
                    } else {
                        p.color = Color.argb(36, 255, 255, 255)
                        c.drawRect(sx, a, sx + x(1.5f), b, p)
                        p.color = if (haut) Color.argb(115, 30, 36, 40) else Color.argb(89, 40, 0, 0)
                        c.drawRect(sx + x(1.5f), a, sx + x(3f), b, p)
                    }
                    sx += x(3f); i++
                }
            }
            if (allumees) continue
            // Les deux filets du pli, qui ondulent à peine : un film, pas une règle.
            val yf = if (haut) ligne else basSoudure
            p.style = Paint.Style.STROKE
            p.strokeWidth = x(1f)
            for ((dy, teinte) in listOf(0f to Color.argb(191, 255, 255, 255), 1.4f to Color.argb(115, 60, 0, 0))) {
                val pli = Path()
                var px = 0f
                while (px <= largeur + x(4f)) {
                    val u = px / k
                    val py = yf + x(dy) + x(0.6f * kotlin.math.sin(u * 0.23f) + 0.3f * kotlin.math.sin(u * 0.071f + 1f))
                    if (px == 0f) pli.moveTo(px, py) else pli.lineTo(px, py)
                    px += x(4f)
                }
                p.color = teinte
                c.drawPath(pli, p)
            }
            p.style = Paint.Style.FILL
        }
    }

    /** Les plis et le grain du film (idée 3), tirés au sort avec une graine fixe : la même pochette, les mêmes plis. */
    private fun dessinerPlis(c: Canvas, ligne: Float, basSoudure: Float) {
        val r = java.util.Random(7L)
        var gx = x(1f)
        while (gx < largeur) {
            p.color = Color.argb((26 + r.nextFloat() * 36).toInt(), 255, 255, 255)
            c.drawRect(gx, ligne, gx + x(0.5f), basSoudure, p)
            gx += x(2f + r.nextFloat() * 1.4f)
        }
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        repeat(11) {
            val x0 = x(20f) + r.nextFloat() * (largeur - x(40f))
            val y0 = y(50f) + r.nextFloat() * (hauteur - y(110f))
            val l = x(22f + r.nextFloat() * 40f)
            val a = -0.9 + r.nextFloat() * 1.8
            val x1 = x0 + kotlin.math.cos(a).toFloat() * l
            val y1 = y0 + kotlin.math.sin(a).toFloat() * l
            val cx = (x0 + x1) / 2f + (r.nextFloat() - 0.5f) * x(14f)
            val cy = (y0 + y1) / 2f + (r.nextFloat() - 0.5f) * x(14f)
            val pli = Path().apply { moveTo(x0, y0); quadTo(cx, cy, x1, y1) }
            p.color = Color.argb(90, 90, 0, 0)
            p.strokeWidth = x(1.4f)
            c.save(); c.translate(x(1f), x(1f)); c.drawPath(pli, p); c.restore()
            p.color = Color.argb(242, 255, 255, 255)
            p.strokeWidth = x(0.8f + r.nextFloat() * 0.7f)
            c.drawPath(pli, p)
        }
        p.style = Paint.Style.FILL
        p.strokeCap = Paint.Cap.BUTT
    }

    /** L'ombre portée (idée 8), un rectangle arrondi flouté une seule fois. */
    private fun dessinerOmbre() {
        margeOmbre = x(40f)
        val b = Bitmap.createBitmap(
            (largeur + 2 * margeOmbre).toInt().coerceAtLeast(1),
            (hauteur + 2 * margeOmbre).toInt().coerceAtLeast(1),
            Bitmap.Config.ALPHA_8
        )
        val c = Canvas(b)
        val o = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(107, 0, 0, 0)
            maskFilter = BlurMaskFilter(x(13f), BlurMaskFilter.Blur.NORMAL)
        }
        c.drawRoundRect(
            margeOmbre + x(4f), margeOmbre + x(4f), margeOmbre + largeur - x(4f), margeOmbre + hauteur,
            x(14f), x(14f), o
        )
        ombre = b
    }

    /**
     * La taille pincée sous les soudures (idée 6) : de combien le bord rentre à
     * la hauteur [y], depuis le haut du sachet. Rien dans les soudures.
     */
    fun retrait(y: Float, ligne: Float, basSoudure: Float): Float {
        if (y < ligne || y > basSoudure) return 0f
        val s = x(8f)
        val a = (y - ligne) / s
        val b = (y - basSoudure) / s
        return x(3.2f) * (exp(-a * a) + exp(-b * b))
    }

    companion object {
        const val BANDEAU = "KAARTE FIR ZE SAMMELEN"
        private const val BLEU_CIEL = 0xFF00A1DE.toInt()
        private const val BLEU_NUIT = 0xFF003876.toInt()
        private const val ENCRE = 0xFF1A1A1A.toInt()
        private const val PAPIER = 0xFFFBF6EA.toInt()
        private const val OR_CLAIR = 0xFFFFE082.toInt()
        private const val OR = 0xFFFFB300.toInt()
    }
}
