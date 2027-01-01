package com.example.kreyolkeyboard.chemin

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Les petits animaux volants de la carte du chemin, reconnaissables à leur
 * seule silhouette.
 *
 * L'oiseau d'avant était deux traits en accent circonflexe : cela fait un
 * oiseau en général, donc aucun oiseau en particulier. Chez KreyolKeyb, le
 * colibri dessiné de la même manière passait pour une mouche et le
 * propriétaire l'a dit (leur `1b2db8b3`, 27.38.0) ; ici chacun se reconnaît
 * sans son nom :
 *
 * - le **Bussar**, la buse variable qui tourne au-dessus des champs du
 *   Guttland : ailes larges aux rémiges écartées en doigts, queue courte en
 *   éventail, petite tête. C'est l'oiseau que tout le monde voit tourner
 *   au-dessus d'une autoroute du pays ;
 * - l'**Äisvull**, le martin-pêcheur qui descend la rivière en flèche, dix
 *   centimètres au-dessus de l'eau : bec droit aussi long que la tête, corps
 *   trapu, ailes courtes et rondes qui vrombissent, et la raie bleue du dos
 *   qu'on ne voit que de dessus, c'est-à-dire d'ici ;
 * - la **Schmuewel**, l'hirondelle rustique des prés et des villages : ailes
 *   en faucille, queue profondément fourchue, et le virage sur l'aile qui
 *   n'appartient qu'à elle ;
 * - la **Waasserjoffer**, la demoiselle des eaux calmes : quatre ailes en
 *   croix, longue abdomen métallique, et la bande sombre des ailes du mâle.
 *   Elle volette comme un papillon, là où une libellule file droit ;
 * - le **Päiperlek**, le machaon des friches et des coteaux : ailes jaunes
 *   bordées de noir, queue d'hirondelle à l'aile arrière et son ocelle rouge ;
 * - le **Gehaansfénkelchen**, le ver luisant, qui n'est qu'une lueur : c'est
 *   tout ce qu'on en voit la nuit.
 *
 * Les six noms sont ceux du LOD, à la lettre.
 *
 * **Les insectes sont grossis.** À l'échelle de la buse, une demoiselle de six
 * centimètres ferait un point et demi. Chacun garde en revanche ses
 * proportions propres : le corps de la demoiselle est quatre fois plus long
 * que large, et la queue du machaon reste au bout de son aile arrière.
 *
 * Un liseré de papier cerne les animaux du jour : sur une forêt de trois verts,
 * une silhouette sombre sans contour s'y perd.
 *
 * Rien n'est alloué pendant le dessin : les tracés sont faits une fois.
 */
internal class Volants(private val d: Float) {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val lisere = Color.parseColor("#FFFDF6")
    private val ombre = Color.parseColor("#26000000")

    /**
     * Dessine un animal à [clarte], de 0 (effacé) à 1. Le voile prend la
     * silhouette entière, liseré compris : l'opacité posée couleur par couleur
     * laisserait voir le papier sous les plumes.
     */
    inline fun voiler(
        canvas: Canvas, x: Float, y: Float, clarte: Float, dessin: () -> Unit
    ) {
        if (clarte <= 0.01f) return
        if (clarte >= 0.99f) {
            dessin()
            return
        }
        val r = 46f * densite
        canvas.saveLayerAlpha(x - r, y - r, x + r, y + r, (clarte * 255).toInt())
        dessin()
        canvas.restore()
    }

    /** La densité, pour [voiler]. */
    val densite: Float get() = d

    // ------------------------------------------------------------ la buse

    private val buseDos = Color.parseColor("#6E5B44")
    private val buseClair = Color.parseColor("#9A866A")
    private val buseRemiges = Color.parseColor("#4A3C2C")

    /** Le corps, tête en avant (+X), queue en arrière. L'unité est le point. */
    private val buseCorps = Path().apply {
        moveTo(6.2f, 0f)
        cubicTo(6.2f, -1.5f, 4f, -2f, 1.6f, -1.9f)
        cubicTo(-1.6f, -1.8f, -4f, -1.5f, -5.2f, -1.1f)
        lineTo(-5.2f, 1.1f)
        cubicTo(-4f, 1.5f, -1.6f, 1.8f, 1.6f, 1.9f)
        cubicTo(4f, 2f, 6.2f, 1.5f, 6.2f, 0f)
        close()
    }

    /** La queue en éventail, courte et arrondie : c'est une buse, pas un milan. */
    private val buseQueue = Path().apply {
        moveTo(-4.6f, -2.2f)
        lineTo(-11.4f, -4.6f)
        quadTo(-13.2f, 0f, -11.4f, 4.6f)
        lineTo(-4.6f, 2.2f)
        close()
    }

    /**
     * Une aile, l'épaule à l'origine et le bout vers +Y, découpée en quatre
     * rémiges : c'est à ces doigts qu'on reconnaît un rapace qui plane, et
     * c'est ce que le trait en accent ne disait pas.
     */
    private val buseAile = Path().apply {
        moveTo(3.6f, 2.4f)
        cubicTo(3.2f, 8f, 2.4f, 13f, 1.4f, 16.6f)
        // Le bout : quatre doigts courts, c'est tout ce qu'on en voit.
        lineTo(0.2f, 19.8f)
        lineTo(-1f, 17.4f)
        lineTo(-2.1f, 19.9f)
        lineTo(-3.1f, 17.2f)
        lineTo(-4.3f, 19.2f)
        lineTo(-5.1f, 16.6f)
        lineTo(-6.6f, 18f)
        cubicTo(-6f, 11f, -4f, 5.5f, -2.4f, 2.6f)
        close()
    }

    /**
     * Une buse, le corps en ([x], [y]) et la tête vers [angle]. Quand elle
     * plane, elle ne bat presque pas des ailes : elle tourne, et c'est son vol.
     * [coup] de 0 à 1 lui fait donner de vrais battements, à la secousse et
     * quand elle remonte.
     *
     * [roulis], de -1 à 1, la couche sur l'aile : vue d'en haut, l'aile basse
     * est la plus loin, donc la plus courte. [pli] serre les ailes le long du
     * corps, et [altitude] l'éloigne de nous, de 1 à sa hauteur de vol à 0
     * dans les arbres.
     */
    fun buse(
        canvas: Canvas, x: Float, y: Float, angle: Float, t: Float, coup: Float,
        roulis: Float = 0f, pli: Float = 0f, altitude: Float = 1f
    ) {
        // L'ombre est au sol, pas sous l'aile : plus la buse est haute, plus
        // son ombre est loin d'elle. C'est elle qui dit qu'on la voit plonger,
        // et non une image qui rétrécit.
        canvas.save()
        canvas.translate(x + 7f * d * altitude, y + 15f * d * altitude)
        canvas.rotate(angle)
        val sol = d * BUSE * (LOIN + (0.72f - LOIN) * altitude)
        canvas.scale(sol, sol)
        p.style = Paint.Style.FILL
        p.color = ombre
        canvas.drawOval(-4.5f - 2f * pli, -17f + 12f * pli, 3.5f, 17f - 12f * pli, p)
        canvas.drawOval(-12f, -2.6f, 6f, 2.6f, p)
        canvas.restore()

        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(angle)
        val taille = d * BUSE * (LOIN + (1f - LOIN) * altitude)
        canvas.scale(taille, taille)
        val battue = (if (coup > 0.02f) sin(t * 13f) * coup * 16f else sin(t * 1.3f) * 1.6f) *
            (1f - pli)
        for (cote in floatArrayOf(1f, -1f)) {
            canvas.save()
            canvas.scale(1f, cote * (1f - cote * roulis * 0.42f))
            canvas.rotate(battue + pli * 62f)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 2.2f
            p.color = lisere
            canvas.drawPath(buseAile, p)
            p.style = Paint.Style.FILL
            p.color = buseDos
            canvas.drawPath(buseAile, p)
            // Le dessus de l'aile : clair au bras, sombre aux rémiges. Les deux
            // bandes suivent la forme de l'aile, qui les découpe.
            // Le bout de l'aile est sombre : les rémiges du bout le sont
            // chez toutes les buses, et l'aile y gagne sa longueur.
            canvas.save()
            canvas.clipPath(buseAile)
            p.color = buseRemiges
            canvas.drawRect(-8f, 16.8f, 5f, 21f, p)
            canvas.restore()
            canvas.restore()
        }
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2.2f
        p.color = lisere
        canvas.drawPath(buseQueue, p)
        canvas.drawPath(buseCorps, p)
        p.style = Paint.Style.FILL
        p.color = buseClair
        canvas.drawPath(buseQueue, p)
        p.color = buseDos
        canvas.drawPath(buseCorps, p)
        // Les barres sombres de la queue, qu'on voit d'en bas comme d'en haut.
        canvas.save()
        canvas.clipPath(buseQueue)
        p.color = buseRemiges
        canvas.drawRect(-13.4f, -6f, -12f, 6f, p)
        canvas.drawRect(-9.6f, -6f, -8.8f, 6f, p)
        canvas.restore()
        p.color = buseRemiges
        canvas.drawCircle(5.4f, 0f, 1.6f, p)
        canvas.restore()
    }

    // -------------------------------------------------- le martin-pêcheur

    private val aisDos = Color.parseColor("#2A9FD4")
    private val aisRaie = Color.parseColor("#54D4F4")
    private val aisTete = Color.parseColor("#1C7CA6")
    private val aisJoue = Color.parseColor("#C96A38")
    private val aisBec = Color.parseColor("#1F2529")

    private val aisCorps = Path().apply {
        moveTo(7.4f, 0f)
        cubicTo(7.4f, -3f, 4f, -4.2f, 1f, -4f)
        cubicTo(-3f, -3.6f, -6f, -2.2f, -7.6f, -0.9f)
        lineTo(-7.6f, 0.9f)
        cubicTo(-6f, 2.2f, -3f, 3.6f, 1f, 4f)
        cubicTo(4f, 4.2f, 7.4f, 3f, 7.4f, 0f)
        close()
    }

    /** Le bec : droit, pointu, aussi long que la tête. On ne voit que lui. */
    private val aisBecTrace = Path().apply {
        moveTo(6.6f, -1.2f)
        lineTo(15.2f, -0.2f)
        lineTo(15.2f, 0.2f)
        lineTo(6.6f, 1.2f)
        close()
    }

    /** Une aile courte et ronde, l'épaule à l'origine, le bout vers +Y. */
    private val aisAile = Path().apply {
        moveTo(2.2f, 1.6f)
        cubicTo(0.8f, 5.2f, -1.8f, 8.6f, -4.4f, 9.8f)
        cubicTo(-5.6f, 8f, -4.8f, 4.2f, -2.4f, 1.8f)
        close()
    }

    /**
     * Le martin-pêcheur, le corps en ([x], [y]), la tête vers [angle]. Ses
     * ailes battent vite et ensemble : à cette taille, on en voit la montée
     * et la descente, pas chaque battement.
     */
    fun martinPecheur(canvas: Canvas, x: Float, y: Float, angle: Float, t: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(angle)
        canvas.scale(d * AISVULL, d * AISVULL)
        p.style = Paint.Style.FILL
        p.color = ombre
        canvas.drawOval(-7f, 9f, 6f, 13f, p)
        val battue = 0.3f + 0.7f * abs(sin(t * 22f))
        for (cote in floatArrayOf(1f, -1f)) {
            canvas.save()
            canvas.scale(1f, cote * battue)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 2f / battue
            p.color = lisere
            canvas.drawPath(aisAile, p)
            p.style = Paint.Style.FILL
            p.color = aisTete
            canvas.drawPath(aisAile, p)
            canvas.restore()
        }
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2.2f
        p.color = lisere
        canvas.drawPath(aisCorps, p)
        canvas.drawPath(aisBecTrace, p)
        p.style = Paint.Style.FILL
        p.color = aisDos
        canvas.drawPath(aisCorps, p)
        // La raie du dos : le bleu électrique qu'on ne voit que d'en haut.
        p.color = aisRaie
        canvas.drawRect(-7f, -1.2f, 4f, 1.2f, p)
        p.color = aisTete
        canvas.drawOval(1.6f, -4.1f, 7.4f, 4.1f, p)
        p.color = aisJoue
        canvas.drawCircle(3.4f, 3f, 1.5f, p)
        canvas.drawCircle(3.4f, -3f, 1.5f, p)
        p.color = lisere
        canvas.drawCircle(1.6f, 3.2f, 1f, p)
        canvas.drawCircle(1.6f, -3.2f, 1f, p)
        p.color = aisBec
        canvas.drawPath(aisBecTrace, p)
        canvas.drawCircle(5.8f, -1.9f, 0.9f, p)
        canvas.drawCircle(5.8f, 1.9f, 0.9f, p)
        canvas.restore()
    }

    // ------------------------------------------------------- l'hirondelle

    private val schmuewelDos = Color.parseColor("#2B3A5E")
    private val schmuewelLustre = Color.parseColor("#4C6396")
    private val schmuewelGorge = Color.parseColor("#B5553A")

    private val schmuewelCorps = Path().apply {
        moveTo(5.4f, 0f)
        cubicTo(5.4f, -2.2f, 3f, -2.8f, 0.6f, -2.6f)
        cubicTo(-2.4f, -2.4f, -5f, -1.6f, -6.2f, -0.8f)
        lineTo(-6.2f, 0.8f)
        cubicTo(-5f, 1.6f, -2.4f, 2.4f, 0.6f, 2.6f)
        cubicTo(3f, 2.8f, 5.4f, 2.2f, 5.4f, 0f)
        close()
    }

    /** La queue, fourchue jusqu'au corps : deux filets et rien entre eux. */
    private val schmuewelQueue = Path().apply {
        moveTo(-5.2f, -1.8f)
        lineTo(-11.6f, -6.4f)
        lineTo(-10.2f, -3.4f)
        lineTo(-6f, 0f)
        lineTo(-10.2f, 3.4f)
        lineTo(-11.6f, 6.4f)
        lineTo(-5.2f, 1.8f)
        close()
    }

    /** L'aile en faucille : étroite, courbée, et son bord de fuite creusé. */
    private val schmuewelAile = Path().apply {
        moveTo(2.6f, 1.6f)
        cubicTo(1.4f, 6f, -1.4f, 11.2f, -5.4f, 15.6f)
        cubicTo(-7.4f, 17f, -8.6f, 16f, -7.6f, 14.2f)
        cubicTo(-5.2f, 9.6f, -3f, 5f, -1.6f, 1.8f)
        close()
    }

    /**
     * L'hirondelle, le corps en ([x], [y]), la tête vers [angle], posée sur
     * l'aile de [roulis] (-1 à 1) : c'est le virage qui la fait reconnaître
     * de loin, bien plus que la vitesse.
     */
    fun hirondelle(canvas: Canvas, x: Float, y: Float, angle: Float, roulis: Float, t: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(angle)
        canvas.scale(d * SCHMUEWEL, d * SCHMUEWEL)
        p.style = Paint.Style.FILL
        p.color = ombre
        canvas.drawOval(-8f, 14f, 6f, 18f, p)
        val battue = sin(t * 11f) * 0.4f
        for (cote in floatArrayOf(1f, -1f)) {
            canvas.save()
            // Le roulis raccourcit l'aile haute et allonge l'autre.
            canvas.scale(1f, cote * (1f - cote * roulis * 0.45f))
            canvas.rotate(cote * battue * 14f)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 2f
            p.color = lisere
            canvas.drawPath(schmuewelAile, p)
            p.style = Paint.Style.FILL
            p.color = schmuewelDos
            canvas.drawPath(schmuewelAile, p)
            canvas.restore()
        }
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2f
        p.color = lisere
        canvas.drawPath(schmuewelQueue, p)
        canvas.drawPath(schmuewelCorps, p)
        p.style = Paint.Style.FILL
        p.color = schmuewelDos
        canvas.drawPath(schmuewelQueue, p)
        canvas.drawPath(schmuewelCorps, p)
        p.color = schmuewelLustre
        canvas.drawRect(-4f, -1.4f, 2f, 1.4f, p)
        p.color = schmuewelGorge
        canvas.drawCircle(4.8f, 0f, 1.1f, p)
        canvas.restore()
    }

    // ------------------------------------------------------ la demoiselle

    private val jofferCorps = Color.parseColor("#1E8E78")
    private val jofferSheen = Color.parseColor("#3FC9AC")
    private val jofferTete = Color.parseColor("#123F38")
    private val jofferAile = Color.parseColor("#CFE9F2")
    private val jofferBande = Color.parseColor("#2B4A86")

    /** Une aile, l'attache à l'origine, étendue vers +Y. */
    private val jofferAileTrace = Path().apply {
        moveTo(0f, -0.5f)
        cubicTo(3.6f, -1.6f, 9f, -2f, 12.2f, -0.8f)
        cubicTo(12.8f, 0.6f, 8.2f, 1.6f, 0f, 0.6f)
        close()
    }

    /**
     * La demoiselle, le thorax en ([x], [y]), la tête vers [angle]. Les
     * quatre ailes battent ensemble et largement : c'est ce qui la sépare
     * d'une libellule, qui les tient à plat et file droit.
     */
    fun demoiselle(canvas: Canvas, x: Float, y: Float, angle: Float, t: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(angle)
        canvas.scale(d * JOFFER, d * JOFFER)
        p.style = Paint.Style.FILL
        p.color = ombre
        canvas.drawOval(-19f, 7f, 4f, 10f, p)
        val battue = 0.26f + 0.74f * abs(sin(t * 16f))
        // Les quatre ailes : l'avant un peu relevée, l'arrière un peu
        // écartée, sinon les deux paires se lisent comme une seule aile.
        for (cote in floatArrayOf(1f, -1f)) for (paire in 0 until 2) {
            canvas.save()
            canvas.translate(if (paire == 0) 3.4f else -5.6f, 0f)
            canvas.scale(1f, cote * battue)
            canvas.rotate(if (paire == 0) -15f else 14f)
            p.style = Paint.Style.FILL
            p.color = jofferAile
            p.alpha = 170
            canvas.drawPath(jofferAileTrace, p)
            // La bande sombre des ailes du mâle, sur leur moitié extérieure.
            canvas.save()
            canvas.clipPath(jofferAileTrace)
            p.color = jofferBande
            p.alpha = 160
            canvas.drawRect(7.4f, -3f, 13f, 3f, p)
            canvas.restore()
            p.alpha = 255
            p.style = Paint.Style.STROKE
            p.strokeWidth = 0.55f / battue
            p.color = jofferTete
            canvas.drawPath(jofferAileTrace, p)
            canvas.restore()
        }
        p.style = Paint.Style.FILL
        // Le liseré, puis l'abdomen long et fin, et ses anneaux clairs.
        p.color = lisere
        canvas.drawRoundRect(-20.4f, -1.4f, 0.6f, 1.4f, 1.4f, 1.4f, p)
        canvas.drawOval(-1.8f, -2.8f, 4.4f, 2.8f, p)
        p.color = jofferCorps
        canvas.drawRoundRect(-19.8f, -0.85f, 0.4f, 0.85f, 0.85f, 0.85f, p)
        canvas.drawOval(-1.4f, -2.2f, 4f, 2.2f, p)
        p.color = jofferSheen
        for (k in 0 until 5) canvas.drawRect(-6.4f - k * 3.2f, -0.85f, -5.8f - k * 3.2f, 0.85f, p)
        p.color = jofferTete
        canvas.drawCircle(3.4f, 1.4f, 1.3f, p)
        canvas.drawCircle(3.4f, -1.4f, 1.3f, p)
        canvas.restore()
    }

    // --------------------------------------------------------- le machaon

    private val paiperlekAile = Color.parseColor("#F4DE79")
    private val paiperlekBord = Color.parseColor("#272319")
    private val paiperlekBleu = Color.parseColor("#4A7FBE")
    private val paiperlekOcelle = Color.parseColor("#C8452F")

    private val paiperlekAvant = Path().apply {
        moveTo(1.8f, 0.8f)
        cubicTo(5f, 3.4f, 6.8f, 7.6f, 6f, 11.6f)
        cubicTo(2.6f, 12.4f, -0.6f, 10.4f, -2f, 7f)
        close()
    }

    private val paiperlekArriere = Path().apply {
        moveTo(-1.8f, 0.8f)
        cubicTo(-3f, 4.6f, -5.2f, 8f, -7.8f, 9.6f)
        lineTo(-12.2f, 8.6f)
        lineTo(-8.8f, 6.4f)
        cubicTo(-7.4f, 4.2f, -6f, 1.8f, -5f, 0.8f)
        close()
    }

    /**
     * Le machaon, le corps en ([x], [y]), la tête vers [angle]. Ses ailes
     * s'ouvrent et se ferment : vues d'en haut, elles paraissent se replier
     * vers le corps, et c'est à ce battement lent qu'on le suit des yeux.
     */
    fun machaon(canvas: Canvas, x: Float, y: Float, angle: Float, t: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(angle)
        canvas.scale(d * PAIPERLEK, d * PAIPERLEK)
        p.style = Paint.Style.FILL
        p.color = ombre
        canvas.drawOval(-10f, 9f, 6f, 12f, p)
        val ouverture = 0.34f + 0.66f * abs(cos(t * 4.4f))
        for (cote in floatArrayOf(1f, -1f)) {
            canvas.save()
            canvas.scale(1f, cote * ouverture)
            for (aile in arrayOf(paiperlekArriere, paiperlekAvant)) {
                p.style = Paint.Style.FILL
                p.color = paiperlekAile
                canvas.drawPath(aile, p)
            }
            // Le bord noir et les deux nervures : à cette taille, douze
            // nervures se rejoindraient en un seul aplat.
            canvas.save()
            canvas.clipPath(paiperlekAvant)
            p.color = paiperlekBord
            canvas.drawRect(-3f, 9.6f, 8f, 13f, p)
            canvas.restore()
            canvas.save()
            canvas.clipPath(paiperlekArriere)
            p.color = paiperlekBleu
            canvas.drawRect(-13f, 6.4f, -4f, 8.4f, p)
            p.color = paiperlekOcelle
            canvas.drawCircle(-9.6f, 7.4f, 1.3f, p)
            canvas.restore()
            p.style = Paint.Style.STROKE
            p.strokeWidth = 0.7f / ouverture
            p.color = paiperlekBord
            canvas.drawPath(paiperlekAvant, p)
            canvas.drawPath(paiperlekArriere, p)
            canvas.drawLine(1f, 1.4f, 3.6f, 9.6f, p)
            canvas.restore()
        }
        p.style = Paint.Style.FILL
        p.color = paiperlekBord
        canvas.drawRoundRect(-5.4f, -0.75f, 3f, 0.75f, 0.75f, 0.75f, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 0.5f
        canvas.drawLine(2.6f, -0.4f, 5.6f, -2.8f, p)
        canvas.drawLine(2.6f, 0.4f, 5.6f, 2.8f, p)
        canvas.restore()
    }

    // --------------------------------------------------- le ver luisant

    private val lueur = Color.parseColor("#C6FF8A")
    private val coeur = Color.parseColor("#F2FFDC")

    /**
     * Un ver luisant, [eclat] de 0 à 1. Éteint, il ne se dessine pas : dans
     * le noir on ne voit pas l'animal, on voit sa lumière.
     *
     * Chez nous, c'est la femelle qui brille, et elle ne vole pas : elle
     * allume son dernier anneau dans l'herbe, le long d'un talus, et attend.
     * C'est pourquoi les nôtres se tiennent bas et bougent à peine, là où les
     * lucioles des Antilles traversent la clairière.
     */
    // -------------------------------------------------- la grue cendrée

    private val grueCorps = Color.parseColor("#A7B0B8")
    private val grueRemiges = Color.parseColor("#4C555E")
    private val grueBec = Color.parseColor("#2F3338")

    /**
     * Une aile longue, étroite et **en flèche vers l'arrière** : c'est elle
     * qui sépare l'oiseau de l'avion. Ailes perpendiculaires au corps, cou
     * droit devant et pattes droites derrière font une croix, et une croix
     * dans le ciel ne se lit pas comme un animal.
     *
     * L'épaule à l'origine, le bout vers +Y.
     */
    private val grueAile = Path().apply {
        moveTo(3.4f, 2f)
        cubicTo(2.2f, 10f, 0.6f, 19f, -1.4f, 27.4f)
        lineTo(-5.4f, 26.2f)
        cubicTo(-4.4f, 18f, -3.2f, 9f, -2.8f, 2.2f)
        close()
    }

    /** Le corps, de la queue pointue à l'épaule. Le cou se dessine après. */
    private val grueCorps2 = Path().apply {
        moveTo(6.5f, 0f)
        cubicTo(6.5f, -1.9f, 3.5f, -2.3f, 0f, -2.1f)
        lineTo(-11f, -0.9f)
        lineTo(-11f, 0.9f)
        lineTo(0f, 2.1f)
        cubicTo(3.5f, 2.3f, 6.5f, 1.9f, 6.5f, 0f)
        close()
    }

    /**
     * Une grue cendrée vue d'en haut, le corps en ([x], [y]), la tête vers
     * [angle], le battement décalé par [phase] : dans une volée, le coup
     * d'aile court d'un oiseau à l'autre, il ne part pas ensemble.
     *
     * Ce qui la fait reconnaître n'est ni sa taille ni sa couleur, qu'on ne
     * voit pas à cette hauteur : c'est la croix très allongée qu'elle fait,
     * cou tendu devant et pattes droites derrière, sur des ailes longues et
     * étroites. Une buse est deux fois plus large que longue ; une grue, non.
     */
    fun grue(canvas: Canvas, x: Float, y: Float, angle: Float, t: Float, phase: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(angle)
        canvas.scale(d * KRANECH, d * KRANECH)
        // Le coup d'aile d'une grue est ample et lent, remonté sec.
        val battue = sin((t * 4.6f + phase).toDouble()).toFloat() * 15f
        // Une grue qui passe est une silhouette, pas un oiseau : à cette
        // hauteur on ne voit ni son gris, ni son cou rayé, ni le bout noir de
        // ses ailes. Peinte en détail, elle devient un modèle réduit d'avion,
        // et c'est exactement ce qu'elle était avant d'être aplatie.
        p.color = grueRemiges
        p.alpha = 222
        // Les pattes, tendues loin derrière et serrées au point de n'en
        // faire qu'une : deux traits parallèles, à cette taille, font une
        // poutre d'avion.
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1.5f
        canvas.drawLine(-9f, 0f, -22f, 0f, p)
        for (cote in floatArrayOf(1f, -1f)) {
            canvas.save()
            canvas.scale(1f, cote)
            canvas.rotate(battue)
            p.style = Paint.Style.FILL
            canvas.drawPath(grueAile, p)
            canvas.restore()
        }
        p.style = Paint.Style.FILL
        canvas.drawPath(grueCorps2, p)
        // Le cou tendu, puis le bec : le tiers de la longueur de la grue.
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1.9f
        canvas.drawLine(5f, 0f, 16.4f, 0f, p)
        p.strokeWidth = 1f
        canvas.drawLine(16f, 0f, 21f, 0f, p)
        p.alpha = 255
        canvas.restore()
    }

    fun verLuisant(canvas: Canvas, x: Float, y: Float, eclat: Float) {
        if (eclat <= 0.02f) return
        p.style = Paint.Style.FILL
        p.color = lueur
        for (k in 0 until 4) {
            p.alpha = (eclat * (20 + k * 18)).toInt()
            canvas.drawCircle(x, y, (9.5f - k * 2.2f) * d, p)
        }
        p.color = coeur
        p.alpha = (eclat * 255).toInt()
        canvas.drawCircle(x, y, 1.5f * d, p)
        p.alpha = 255
    }

    companion object {
        /** L'échelle de chaque animal : la buse fait trente-six points d'envergure. */
        const val BUSE = 1.05f
        const val AISVULL = 1.0f
        const val SCHMUEWEL = 0.92f
        const val JOFFER = 0.82f
        const val PAIPERLEK = 0.92f
        /** La taille d'une buse au ras des arbres, pour 1 à sa hauteur de vol. */
        const val LOIN = 0.35f
        /** La grue vole haut : elle est dessinée plus petite qu'elle n'est. */
        const val KRANECH = 0.54f

        /** L'angle, en degrés, de ([dx], [dy]) sur l'écran. */
        fun angle(dx: Float, dy: Float): Float =
            Math.toDegrees(atan2(dy, dx).toDouble()).toFloat()

        /**
         * La rotation à donner à un animal pour qu'il aille vers
         * ([dx], [dy]).
         *
         * Tous sont dessinés **la tête vers les x croissants**, l'axe que
         * mesure [angle] : il n'y a donc pas de quart de tour à ajouter, et
         * un animal qui en reçoit un vole de travers. `CapDesVolantsTest` le
         * vérifie sur le bec du martin-pêcheur ; un animal nouveau se dessine
         * dans le même sens, sans quoi ce test le refuse.
         */
        fun cap(dx: Float, dy: Float): Float = angle(dx, dy)

        /** De [a] vers [b] par le plus court chemin. */
        fun tourner(a: Float, b: Float, u: Float): Float {
            val ecart = ((b - a) % 360f + 540f) % 360f - 180f
            return a + ecart * u
        }

        /** L'éclat d'un ver luisant : une montée douce, une longue tenue, le noir. */
        fun pulsation(phase: Float): Float = when {
            phase < 0.18f -> phase / 0.18f
            phase < 0.72f -> 1f
            phase < 0.92f -> 1f - (phase - 0.72f) / 0.2f
            else -> 0f
        }

        /** Un point qui erre lentement autour de l'origine, entre -1 et 1. */
        fun errance(t: Float, graine: Float): Float =
            sin(t * 0.31f + graine * 6.28f) * 0.6f + cos(t * 0.17f + graine * 17f) * 0.4f

        /** Le lissé d'un déplacement : départ et arrivée sans à-coup. */
        fun lisser(u: Float): Float = u * u * (3f - 2f * u)
    }
}
