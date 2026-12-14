package com.example.kreyolkeyboard.carnet

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import com.example.kreyolkeyboard.R
import kotlin.math.abs
import kotlin.math.max

/**
 * La pochette scellée d'une carte en papier, qu'on déchire du doigt avant
 * de voir ses cartes.
 *
 * Repris de l'ouverture des paquets de Kyara : scanner le code d'une carte
 * imprimée est un geste du monde réel, et l'arrivée de la carte méritait un
 * geste aussi, plutôt qu'un simple message. On glisse le doigt le long des
 * pointillés ; la bande du haut se détache à mesure, puis s'envole, et la
 * pochette ordinaire ([Booster]) prend le relais.
 *
 * Un simple appui déchire tout seul (pour qui ne glisse pas, ou ne le peut
 * pas), et avec les animations réduites la pochette s'ouvre sans attendre.
 *
 * **Depuis le 2026-12-13 elle précède aussi chaque partie gagnée** (demande du
 * propriétaire) : [Pochette.ouvrir] la pose avant [Booster], pour les sept
 * jeux. La carte d'accueil, elle, passe directement par [Booster] : elle est
 * offerte, pas gagnée. Le geste n'est donc plus réservé au monde réel ; ce
 * qu'il garde, c'est qu'on ne reçoit pas sa récompense, on l'ouvre.
 */
@SuppressLint("ViewConstructor")
class Dechirure(
    context: Context,
    private val nombre: Int,
    private val animations: Boolean,
    /** Le palier le plus haut de la pochette : la couleur de la lumière qui monte (idée 22). */
    private val meilleure: Rarete = Rarete.COMMUN,
    /**
     * Le nom gravé en or sur le sachet. Celui du jeu imprimé par défaut ; la
     * pochette du mot du jour porte le sien, voir [TITRE].
     */
    private val titre: String = TITRE,
    private val surOuverte: () -> Unit
) : View(context) {

    private val d = resources.displayMetrics.density
    /**
     * La couleur du sachet@: le rouge du drapeau (`#ED2939`, celui des puces
     * de suggestion). Les dos de cartes qu'il montre gardent, eux, la
     * couleur du jeu dont ils viennent.
     */
    private val couleur = SACHET

    /** Part déchirée, de 0 à 1 ; elle ne revient jamais en arrière. */
    var avance = 0f
        internal set(v) {
            field = v.coerceIn(0f, 1f)
            invalidate()
        }

    /**
     * Envol de la bande, de 0 à 1, une fois la déchirure finie : elle part
     * en haut à droite, opaque, et sort de l'écran. Elle s'effaçait en route,
     * ce qu'un morceau de papier ne fait pas (propriétaire, 2026-12-13).
     */
    private var envol = 0f
    private var finie = false

    private val corps = RectF()
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val texte = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val pointilles = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f * d
        color = 0xCCFFFFFF.toInt()
        pathEffect = DashPathEffect(floatArrayOf(7f * d, 6f * d), 0f)
    }
    /**
     * La lueur qui court sur les pointillés : idée 19 de
     * `IDEES-A-EXPLORER.md`, reprise de Kyara. Elle montre où glisser sans
     * rien à lire, part du bout de la déchirure et file jusqu'au bord, puis
     * repart après un temps de repos. Elle se tait tant que le doigt est
     * posé (il sait déjà où aller) et n'existe pas avec les animations
     * réduites. Un dégradé centré sur l'origine, déplacé par le canevas : rien
     * à allouer à chaque image.
     */
    private val lueur = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = android.graphics.RadialGradient(
            0f, 0f, RAYON_LUEUR * d,
            intArrayOf(0xFFFFFFFF.toInt(), 0x99FFFFFF.toInt(), 0x00FFFFFF),
            floatArrayOf(0f, 0.28f, 1f),
            android.graphics.Shader.TileMode.CLAMP
        )
    }
    private val origineLueur = android.os.SystemClock.uptimeMillis()
    private var doigtPose = false
    /** Pour les captures : la position de la lueur dans sa course, de 0 à 1. */
    internal var phaseFigee: Float? = null

    private val consigne = context.getString(R.string.dechirer_consigne)
    private val compte = context.resources.getQuantityString(R.plurals.dechirer_cartes, nombre, nombre)

    init {
        isClickable = true
        contentDescription = consigne
        setBackgroundColor(0xE6101418.toInt())
        if (!animations) post { finir() }
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        val lw = w * 0.62f
        val lh = lw * 1.42f
        corps.set((w - lw) / 2f, (h - lh) / 2f - 20f * d, (w + lw) / 2f, (h + lh) / 2f - 20f * d)
    }

    /** La hauteur de la ligne de déchirure, à 15 % du haut de la pochette. */
    private val ligne get() = corps.top + corps.height() * 0.15f

    /**
     * L'heure de l'animation, en millisecondes depuis la pose : l'horloge, ou
     * [instantFige] pour les captures.
     */
    private fun instant(): Long = instantFige ?: (android.os.SystemClock.uptimeMillis() - origineLueur)

    /**
     * La pochette est un sachet plastifié (propriétaire, 2026-12-14, d'après
     * un sachet de cartes du commerce) : dégradé vif, deux éclats spéculaires
     * nets, soudures larges et cannelées en haut et en bas, fente de
     * suspension percée dans celle du haut, bandeau de tête et éventail de
     * dos de cartes. Elle était en papier kraft jusque là.
     *
     * Deux choses sont voulues : les pointillés restent, alors qu'un vrai
     * sachet plastique n'en a pas, parce que c'est eux qui enseignent le
     * geste ; et la couleur est le rouge du drapeau, celui des puces de
     * suggestion, pas le vert des sachets du commerce. On reprend les codes
     * du genre, jamais l'habillage d'une marque.
     */
    /** Pour les captures : l'heure de l'animation, figée. */
    internal var instantFige: Long? = null

    /**
     * La pochette qui respire : idée 20 de `IDEES-A-EXPLORER.md`, reprise de
     * Kyara. Au repos, elle flotte de quelques points et penche d'un degré, et
     * son reflet glisse : un objet qu'on tient, pas une image. Elle se tient
     * immobile dès que le doigt la touche ou que la déchirure commence, et
     * toujours avec les animations réduites.
     */
    private fun respirer(c: Canvas) {
        if (!animations || finie || doigtPose || avance > 0f) { reflet = 0f; return }
        val t = instant() / 1000.0
        val flotte = kotlin.math.sin(2 * Math.PI * t / 3.2).toFloat()
        val penche = kotlin.math.sin(2 * Math.PI * t / 4.6).toFloat()
        c.translate(0f, flotte * 4f * d)
        c.rotate(penche * 1.2f, corps.centerX(), corps.bottom)
        reflet = kotlin.math.sin(2 * Math.PI * t / 5.4).toFloat() * 0.18f
    }

    /**
     * La déchirure qui brille : idée 21 de `IDEES-A-EXPLORER.md`, d'après la
     * déchirure de Kyara vue image par image. La partie déjà ouverte laisse
     * passer une lumière blanche, comme venue de l'intérieur, et un point plus
     * vif suit le bout de la déchirure, c'est-à-dire le doigt.
     */
    private fun lumiere(c: Canvas, coupe: Float) {
        if (avance <= 0f || envol >= 1f) return
        val force = 1f - envol
        val epais = 5f * d
        paintLumiere.shader = LinearGradient(
            0f, ligne - epais, 0f, ligne + epais,
            intArrayOf(0x00FFFFFF, 0xEEFFFFFF.toInt(), 0x00FFFFFF), null, Shader.TileMode.CLAMP
        )
        paintLumiere.alpha = (255 * force).toInt()
        c.drawRect(corps.left + 2f * d, ligne - epais, coupe, ligne + epais, paintLumiere)
        if (!finie) {
            c.save()
            c.translate(coupe, ligne)
            lueur.alpha = 255
            c.scale(1.3f, 1.3f)
            c.drawCircle(0f, 0f, RAYON_LUEUR * d, lueur)
            c.restore()
        }
    }
    private val paintLumiere = Paint(Paint.ANTI_ALIAS_FLAG)

    /** Un éclat de papier qui vole quand la bande part : voir [creerEclats]. */
    private class Eclat(
        val x: Float, val y: Float, val vx: Float, val vy: Float,
        val angle: Float, val tourne: Float, val taille: Float, val couleur: Int
    )
    private val eclats = ArrayList<Eclat>()
    private val cheminEclat = Path()

    /**
     * Des dizaines d'éclats triangulaires, aux couleurs de la pochette et
     * blancs, jaillissent le long de la ligne vers le haut puis retombent
     * pendant l'envol de la bande, comme chez Kyara.
     */
    private fun creerEclats(graine: Long) {
        eclats.clear()
        val r = java.util.Random(graine)
        val teintes = intArrayOf(couleur, eclaircir(couleur, 0.3f), Color.WHITE, 0xFFFFE082.toInt())
        repeat(NOMBRE_ECLATS) {
            eclats += Eclat(
                x = corps.left + r.nextFloat() * corps.width(),
                y = ligne + (r.nextFloat() - 0.5f) * 6f * d,
                vx = (r.nextFloat() - 0.5f) * corps.width() * 1.1f,
                vy = -(0.5f + r.nextFloat() * 0.9f) * corps.height(),
                angle = r.nextFloat() * 360f,
                tourne = (r.nextFloat() - 0.5f) * 900f,
                taille = (4f + r.nextFloat() * 6f) * d,
                couleur = teintes[r.nextInt(teintes.size)]
            )
        }
    }

    private fun dessinerEclats(c: Canvas) {
        if (eclats.isEmpty() || envol <= 0f || envol >= 1f) return
        val t = envol * DUREE_ENVOL / 1000f
        val g = corps.height() * 3.2f
        val alpha = (255 * (1f - envol * envol)).toInt()
        for (e in eclats) {
            val x = e.x + e.vx * t
            val y = e.y + e.vy * t + 0.5f * g * t * t
            c.save()
            c.translate(x, y)
            c.rotate(e.angle + e.tourne * t)
            cheminEclat.reset()
            cheminEclat.moveTo(0f, -e.taille)
            cheminEclat.lineTo(e.taille * 0.8f, e.taille * 0.6f)
            cheminEclat.lineTo(-e.taille * 0.7f, e.taille * 0.5f)
            cheminEclat.close()
            paintLumiere.shader = null
            paintLumiere.color = e.couleur
            paintLumiere.alpha = alpha
            c.drawPath(cheminEclat, paintLumiere)
            c.restore()
        }
    }

    /** Pour les captures : pose la déchirure à un instant donné. */
    internal fun figer(avance: Float, envol: Float, sortie: Float = 0f) {
        this.avance = avance
        if (envol > 0f) {
            finie = true
            if (eclats.isEmpty()) creerEclats(7L)
        }
        this.envol = envol
        this.sortie = sortie
        invalidate()
    }

    /** La sortie des cartes, de 0 à 1, une fois la bande partie : voir [colonne] et [dosSortant]. */
    private var sortie = 0f
    private val paintColonne = Paint(Paint.ANTI_ALIAS_FLAG)

    /**
     * Les cartes qui sortent de la pochette : idée 22 de `IDEES-A-EXPLORER.md`,
     * d'après Kyara vue image par image. Dès que la bande part, une colonne de
     * lumière monte de l'ouverture, à la couleur du palier le plus haut de la
     * pochette, comme [HaloRarete] le fait sur le dos : la lumière annonce la
     * meilleure carte avant qu'on la voie. Puis le dos de la première carte
     * sort, bordé de la même lueur, et la pochette glisse vers le bas en
     * s'effaçant ; [Booster] prend alors le relais.
     *
     * La carte reste **derrière** le corps du début à la fin : c'est la
     * pochette qu'on retire, la carte ne la traverse pas. Elle passait devant
     * à mi-course, quand le corps commençait à tomber, et le tiers encore
     * dedans surgissait d'un coup par-dessus (remarqué par le propriétaire,
     * 2026-12-13).
     */
    private fun colonne(c: Canvas) {
        if (sortie <= 0f) return
        val teinte = if (meilleure == Rarete.COMMUN) Color.WHITE else meilleure.couleur
        // La colonne : elle monte vite, tient, puis s'éteint à la fin.
        val monte = (sortie / 0.25f).coerceIn(0f, 1f)
        val eteint = 1f - ((sortie - 0.8f) / 0.2f).coerceIn(0f, 1f)
        val demi = corps.width() * 0.42f
        val haut = ligne - (ligne + 0f) * monte
        val a = (200 * monte * eteint).toInt()
        paintColonne.shader = LinearGradient(
            0f, ligne, 0f, haut,
            intArrayOf(Color.argb(a, Color.red(teinte), Color.green(teinte), Color.blue(teinte)),
                Color.argb(a / 3, Color.red(teinte), Color.green(teinte), Color.blue(teinte)), 0),
            floatArrayOf(0f, 0.6f, 1f), Shader.TileMode.CLAMP
        )
        c.drawRect(corps.centerX() - demi, haut, corps.centerX() + demi, ligne, paintColonne)
        // Le cœur plus clair de la colonne.
        paintColonne.shader = LinearGradient(
            0f, ligne, 0f, haut, Color.argb(a, 255, 255, 255), 0, Shader.TileMode.CLAMP
        )
        c.drawRect(corps.centerX() - demi * 0.35f, haut, corps.centerX() + demi * 0.35f, ligne, paintColonne)
        paintColonne.shader = null
    }

    /**
     * Le dos de la première carte, qui monte de l'intérieur : voir [colonne].
     *
     * Elle part juste sous l'ouverture : elle tient alors tout entière dans
     * le corps (1,17 largeur de pochette de haut, pour 1,21 sous la ligne).
     * Elle partait à 15 % de sa hauteur plus bas, et son bas dépassait sous
     * le bord dentelé, ce qui la faisait passer derrière la pochette au lieu
     * d'en sortir. Le dessin est en plus coupé au-dessus du bord : les dents
     * du serti ne laissent rien voir.
     */
    private fun dosSortant(c: Canvas) {
        if (sortie <= 0f) return
        val teinte = if (meilleure == Rarete.COMMUN) Color.WHITE else meilleure.couleur
        val k = ((sortie - 0.1f) / 0.4f).coerceIn(0f, 1f)
        val leve = 1f - (1f - k) * (1f - k) * (1f - k)
        val l = corps.width() * 0.8f
        val h = l * Ornement.HAUTEUR / Ornement.LARGEUR
        val dessus = ligne + h * 0.02f - leve * h * 0.67f
        c.save()
        c.clipRect(0f, 0f, width.toFloat(), corps.bottom - 8f * d)
        c.translate(corps.centerX() - l / 2f, dessus)
        // La lueur du palier autour du dos.
        for (i in 3 downTo 1) {
            paintColonne.style = Paint.Style.STROKE
            paintColonne.strokeWidth = i * 5f * d
            paintColonne.color = teinte
            paintColonne.alpha = (70 / i) * (255 * leve).toInt() / 255
            c.drawRoundRect(0f, 0f, l, h, 14f * d, 14f * d, paintColonne)
        }
        paintColonne.style = Paint.Style.FILL
        paintDos.alpha = 255
        c.drawBitmap(dosPret(l), 0f, 0f, paintDos)
        c.restore()
    }

    /**
     * L'image suivante du repos, demandée sur la seule zone du sachet.
     *
     * Une pochette est une vue plein écran posée par-dessus le carnet, et
     * redemander toute la vue oblige le téléphone à recomposer tout l'écran,
     * le carnet et ses cartes compris, à chaque battement. Sur le A21s, le
     * dessin ne coûte plus que 3,5 ms sur le fil principal mais la carte
     * graphique en passait 50 par image à refaire ce qu'on ne voit même pas
     * bouger. La zone demandée tient compte du flottement (quelques points)
     * et du tangage (1,2 degré autour du bas du sachet, soit jusqu'à 3 % de
     * sa hauteur en haut).
     */
    private fun relancer() {
        if (corps.isEmpty) { postInvalidateOnAnimation(); return }
        val m = corps.height() * 0.04f + 10f * d
        postInvalidateOnAnimation(
            (corps.left - m).toInt(), (corps.top - m).toInt(),
            (corps.right + m).toInt(), (corps.bottom + m).toInt()
        )
    }

    /** Le décalage du reflet métallisé, de -0,18 à 0,18 : voir [respirer]. */
    private var reflet = 0f

    override fun onDraw(c: Canvas) {
        if (corps.isEmpty) return
        c.save()
        respirer(c)
        // Les cartes qui sortent, derrière le corps qui les cache encore.
        val chute = ((sortie - 0.5f) / 0.5f).coerceIn(0f, 1f)
        colonne(c)
        dosSortant(c)
        // Le corps : tout ce qui est sous la ligne. Il reste en place pendant
        // que la carte sort, puis tombe, lâché : il part lentement, accélère
        // comme un objet qui chute, pivote un peu comme un sachet vide qui
        // n'est pas rigide, et sort par le bas de l'écran. Opaque jusqu'au
        // bout : il s'effaçait au milieu de l'écran, ce qui se lisait comme un
        // effet et non comme un objet (propriétaire, 2026-12-13). En tombant,
        // il découvre le bas de la carte, qui reste derrière lui : on a tiré
        // la carte, le sachet vide est tombé. Voir [colonne].
        if (chute < 1f) {
            c.save()
            val g = chute * chute
            // De quoi faire passer le bord du haut, coins pivotés compris,
            // sous le bas de la vue.
            val course = height - ligne + corps.width() * 0.25f
            c.translate(-g * corps.width() * 0.06f, g * course)
            c.rotate(-9f * g, corps.centerX(), (ligne + corps.bottom) / 2f)
            p.alpha = 255
            dessinerPochette(c, ligne, corps.bottom, 255)
            c.restore()
        }

        // La bande du haut : la partie déchirée se soulève autour du bout de la
        // déchirure, le reste tient encore.
        val coupe = corps.left + corps.width() * avance
        if (avance < 1f) {
            c.save()
            c.clipRect(coupe, corps.top - 2f * d, corps.right + 2f * d, ligne + 6f * d)
            dessinerPochette(c, corps.top, ligne, 255)
            c.restore()
        }
        if (avance > 0f) {
            c.save()
            // Assez loin pour sortir par le haut ou par la droite, quelle que
            // soit la taille de l'écran : la vue entière en largeur, et la
            // hauteur de la ligne plus celle de la bande en hauteur.
            c.translate(envol * width, -envol * (ligne + corps.height() * 0.3f))
            c.rotate(-10f * avance - 40f * envol, coupe, ligne)
            c.clipRect(corps.left - 2f * d, corps.top - 2f * d, coupe, ligne + 6f * d)
            dessinerPochette(c, corps.top, ligne, 255)
            c.restore()
        }
        // La lumière de l'ouverture et les éclats : idée 21.
        lumiere(c, coupe)
        dessinerEclats(c)
        // Les pointillés qui restent à déchirer.
        if (avance < 1f) {
            val debut = max(coupe, corps.left + 6f * d)
            val fin = corps.right - 6f * d
            c.drawLine(debut, ligne, fin, ligne, pointilles)
            if (animations && !finie && !doigtPose && fin > debut) {
                // 70 % de la période à courir, le reste au repos : un rythme
                // qui appelle le geste sans clignoter.
                val phase = phaseFigee ?: ((instant() % PERIODE_LUEUR) / PERIODE_LUEUR.toFloat() / 0.7f)
                if (phase < 1f) {
                    // Doux au départ et à l'arrivée.
                    val k = phase * phase * (3f - 2f * phase)
                    c.save()
                    c.translate(debut + (fin - debut) * k, ligne)
                    lueur.alpha = (255 * kotlin.math.sin(Math.PI * phase).toFloat().coerceIn(0f, 1f)).toInt()
                    c.drawCircle(0f, 0f, RAYON_LUEUR * d, lueur)
                    c.restore()
                }
                if (phaseFigee == null && instantFige == null) relancer()
            }
        }
        c.restore()
        // La consigne, sous la pochette.
        if (!finie) {
            texte.color = Color.WHITE
            texte.textSize = 15f * d
            texte.typeface = Typeface.DEFAULT
            texte.alpha = 230
            lignes(consigne, width * 0.8f).forEachIndexed { i, l ->
                c.drawText(l, width / 2f, corps.bottom + (36f + 20f * i) * d, texte)
            }
        }
    }

    /** Coupe la consigne en lignes qui tiennent dans [largeur]. */
    private fun lignes(t: String, largeur: Float): List<String> {
        val res = mutableListOf<String>()
        var cour = ""
        t.split(' ').forEach { m ->
            val essai = if (cour.isEmpty()) m else "$cour $m"
            if (texte.measureText(essai) > largeur && cour.isNotEmpty()) { res += cour; cour = m } else cour = essai
        }
        if (cour.isNotEmpty()) res += cour
        return res
    }

    /** Dessine la pochette entière, découpée entre [haut] et [bas]. */
    private fun dessinerPochette(c: Canvas, haut: Float, bas: Float, alpha: Int) {
        c.save()
        // Le bord de la bande et du corps : une déchirure en dents de scie le
        // long de la partie déjà ouverte.
        val chemin = Path()
        val dent = 4f * d
        val coupe = corps.left + corps.width() * avance
        val bord = { y: Float, depuisHaut: Boolean ->
            var x = corps.left
            var i = 0
            while (x < coupe) {
                chemin.lineTo(x, y + if (i % 2 == 0) 0f else if (depuisHaut) dent else -dent)
                x += dent * 1.6f; i++
            }
            chemin.lineTo(coupe, y)
        }
        if (haut == corps.top) {
            // La bande : sertie en haut, déchirée en bas.
            chemin.moveTo(corps.left, haut)
            serti(chemin, haut, corps.left, corps.right)
            chemin.lineTo(corps.right, bas)
            chemin.lineTo(coupe, bas)
            val pts = mutableListOf<Pair<Float, Float>>()
            var x = coupe; var i = 0
            while (x > corps.left) {
                pts += x to bas + if (i % 2 == 0) 0f else dent
                x -= dent * 1.6f; i++
            }
            pts.forEach { (px, py) -> chemin.lineTo(px, py) }
            chemin.lineTo(corps.left, bas)
            chemin.close()
        } else {
            // Le corps : déchiré en haut, serti en bas.
            chemin.moveTo(corps.left, haut)
            bord(haut, true)
            chemin.lineTo(corps.right, haut)
            chemin.lineTo(corps.right, bas)
            serti(chemin, bas, corps.right, corps.left)
            chemin.close()
        }
        // Le contour est **rempli**, jamais découpé : `Canvas.clipPath` coûte
        // environ 22 ms par appel sur un téléphone d'entrée de gamme (A21s,
        // mesuré le 2026-12-14), quelle que soit la forme, parce que la carte
        // graphique ne sait découper nativement qu'un rectangle et doit
        // fabriquer un masque pour tout le reste. Deux appels par image, soit
        // 45 ms, et le sachet plafonnait à vingt-deux images par seconde même
        // une fois les dos gravés mis en mémoire (voir [dosPret]). Les trois
        // couches qui couvraient tout le corps sont donc peintes dans le
        // contour lui-même, ce qui donne exactement la même image.
        //
        // Reste un découpage **rectangulaire**, lui gratuit : il ne sert pas
        // à denteler mais à séparer les deux moitiés du sachet, puisque la
        // bande du haut et le corps sont dessinés par deux appels qui posent
        // chacun, sans le savoir, les soudures, l'œillet et le bandeau de
        // l'autre. Sans lui, le haut du sachet restait en place pendant que
        // la bande s'envolait.
        // Au ras de [haut] : la soudure du haut descend jusqu'aux pointillés,
        // et elle débordait sous la ligne de déchirure dès qu'on laissait un
        // point de marge au corps.
        c.clipRect(corps.left - 4f * d, haut, corps.right + 4f * d, bas + dent)
        val fond = couleur
        p.shader = LinearGradient(
            corps.left, corps.top, corps.right, corps.bottom,
            intArrayOf(eclaircir(fond, 0.25f), fond, assombrir(fond, 0.35f)),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
        p.alpha = alpha
        c.drawPath(chemin, p)
        // Le reflet métallisé, en biais. Sur le sachet plastifié il est plus
        // franc et doublé d'un second éclat étroit : c'est ce qui distingue
        // au premier regard un film brillant d'un papier.
        p.shader = LinearGradient(
            corps.left, corps.top, corps.right, corps.top + corps.width(),
            intArrayOf(0x00FFFFFF, 0x66FFFFFF, 0x00FFFFFF),
            floatArrayOf(0.3f + reflet, 0.45f + reflet, 0.6f + reflet), Shader.TileMode.CLAMP
        )
        p.alpha = alpha
        c.drawPath(chemin, p)
        run {
            p.shader = LinearGradient(
                corps.left, corps.top, corps.right, corps.top + corps.width(),
                intArrayOf(0x00FFFFFF, 0x99FFFFFF.toInt(), 0x00FFFFFF),
                floatArrayOf(0.62f + reflet, 0.655f + reflet, 0.69f + reflet), Shader.TileMode.CLAMP
            )
            p.alpha = alpha
            c.drawPath(chemin, p)
        }
        p.shader = null
        soudure(c, corps.top, true, alpha)
        soudure(c, corps.bottom, false, alpha)
        oeillet(c, alpha)
        // L'emblème et le nom.
        texte.alpha = alpha
        texte.color = Color.WHITE
        texte.alpha = alpha
        texte.typeface = Typeface.DEFAULT
        eventail(c, alpha)
        bandeauDeTete(c, alpha)
        texte.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        texte.textSize = corps.width() * 0.13f
        texte.color = 0xFFFFE082.toInt()
        texte.alpha = alpha
        c.drawText(titre, corps.centerX(), corps.top + corps.height() * 0.30f, texte)
        texte.typeface = Typeface.DEFAULT_BOLD
        texte.textSize = corps.width() * 0.075f
        texte.color = Color.WHITE
        texte.alpha = alpha
        c.drawText(compte.uppercase(), corps.centerX(), corps.bottom - corps.height() * 0.12f, texte)
        c.restore()
    }

    /**
     * La bande de soudure : le ruban écrasé par la presse, juste à l'intérieur
     * de la denture, avec ses fines cannelures verticales. C'est la pièce qui
     * dit « sachet scellé » avant même qu'on lise le titre.
     */
    private fun soudure(c: Canvas, y: Float, versLeBas: Boolean, alpha: Int) {
        // Le bas d'un sachet est serti plus large que le haut : c'est par là
        // qu'il a été rempli puis refermé.
        // En haut, la soudure descend jusqu'aux pointillés (propriétaire,
        // 2026-12-14) : c'est tout le rabat qu'on arrache d'un coup, et la
        // ligne de déchirure se lit comme le bas du serti plutôt que comme
        // un trait posé au milieu du sachet.
        val h = if (versLeBas) ligne - corps.top else 19f * d
        val de = if (versLeBas) y else y - h
        p.shader = null
        p.color = eclaircir(couleur, 0.22f)
        p.alpha = alpha
        // Le bord extérieur est denté comme celui du sachet : c'est le
        // découpage du contour qui s'en chargeait avant (voir
        // [dessinerPochette]), il est maintenant dans la forme même.
        val bande = Path()
        if (versLeBas) {
            bande.moveTo(corps.left, de)
            serti(bande, de, corps.left, corps.right)
            bande.lineTo(corps.right, de + h)
            bande.lineTo(corps.left, de + h)
        } else {
            bande.moveTo(corps.left, de)
            bande.lineTo(corps.right, de)
            bande.lineTo(corps.right, de + h)
            serti(bande, de + h, corps.right, corps.left)
        }
        bande.close()
        c.drawPath(bande, p)
        // Les cannelures de la presse : des stries fines, alternées, où la
        // lumière s'accroche. C'est ce qui fait lire « serti » plutôt que
        // « bande de couleur ».
        var x = corps.left + 2f * d
        var i = 0
        // Du côté denté, chacune s'arrête où la dent s'arrête : c'est le
        // découpage du contour qui le faisait, au pixel près, avant qu'on
        // s'en passe. Les dents vont par deux pas de 3 points, pointe en
        // dehors sur les pas pairs, creux de 4 points sur les impairs : on
        // reprend la même rampe au milieu de la cannelure.
        val profondeur = { xc: Float ->
            val u = (((xc - corps.left) / (3f * d)) % 2f + 2f) % 2f
            4f * d * (if (u <= 1f) u else 2f - u)
        }
        while (x < corps.right) {
            p.color = if (i % 2 == 0) Color.WHITE else Color.BLACK
            p.alpha = alpha * (if (i % 2 == 0) 58 else 40) / 255
            val creux = profondeur(x + 0.75f * d)
            val y1 = de + if (versLeBas) creux else 1.5f * d
            val y2 = de + h - if (versLeBas) 1.5f * d else creux
            c.drawRect(x, y1, x + 1.5f * d, y2, p)
            x += 3.4f * d; i++
        }
        // Les deux filets du pli : un trait sombre côté corps, un trait clair
        // juste à côté, qui donnent l'épaisseur du rabat.
        val pli = if (versLeBas) de + h else de
        p.color = Color.BLACK
        p.alpha = alpha * 90 / 255
        c.drawRect(corps.left, pli - 1.2f * d, corps.right, pli, p)
        p.color = Color.WHITE
        p.alpha = alpha * 80 / 255
        c.drawRect(corps.left, pli, corps.right, pli + 1.2f * d, p)
        p.alpha = alpha
    }

    /**
     * L'œillet de suspension, percé dans la soudure du haut : il laisse voir
     * ce qu'il y a derrière la pochette, comme un vrai trou. Il est dessiné,
     * pas découpé (un `CLEAR` traverserait aussi le voile et montrerait le
     * carnet en pleine lumière).
     */
    private fun oeillet(c: Canvas, alpha: Int) {
        val x = corps.centerX()
        // Au milieu de la soudure du haut, qui va du bord aux pointillés.
        val y = (corps.top + ligne) / 2f
        // La fente de suspension telle qu'elle est percée sur les sachets du
        // commerce : un simple oblong aux bouts ronds. Essayée en trou de
        // serrure (une fente coiffée d'un rond), elle se lisait comme une
        // paire de lunettes à cette taille.
        val l = 32f * d
        val h = 10f * d
        val trou = Path().apply {
            addRoundRect(x - l / 2f, y - h / 2f, x + l / 2f, y + h / 2f, h / 2f, h / 2f, Path.Direction.CW)
        }
        p.shader = null
        p.color = 0xFF0B0F14.toInt()
        p.alpha = alpha * 225 / 255
        c.drawPath(trou, p)
        // Le bourrelet du poinçon, dessous@: la découpe a de l'épaisseur.
        c.save()
        c.translate(0f, 1.3f * d)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1.3f * d
        p.color = Color.WHITE
        p.alpha = alpha * 85 / 255
        c.drawPath(trou, p)
        c.restore()
        p.style = Paint.Style.FILL
        p.alpha = alpha
    }

    /**
     * Le bandeau de tête : la bande de couleur sur laquelle le titre se pose,
     * et la pastille du nombre de cartes à sa droite, comme sur les sachets
     * du commerce où le contenu est annoncé en haut.
     */
    private fun bandeauDeTete(c: Canvas, alpha: Int) {
        val y = corps.top + corps.height() * 0.30f
        val h = corps.width() * 0.20f
        p.shader = null
        // Teinté, pas opaque : le brillant du sachet passe dessous, sinon le
        // bandeau se lit comme une étiquette collée par dessus.
        p.color = 0xFF101418.toInt()
        p.alpha = alpha * 150 / 255
        c.drawRect(corps.left, y - h * 0.74f, corps.right, y + h * 0.26f, p)
        p.color = eclaircir(couleur, 0.35f)
        p.alpha = alpha * 220 / 255
        c.drawRect(corps.left, y + h * 0.26f, corps.right, y + h * 0.33f, p)
        p.alpha = alpha
    }

    /**
     * L'éventail de dos de cartes, à la place de l'emblème seul : trois cartes
     * posées en bouquet, celle du milieu bien droite. C'est ce que montrent
     * tous les sachets de cartes : ce qu'il y a dedans.
     */
    private fun eventail(c: Canvas, alpha: Int) {
        val l = corps.width() * 0.40f
        val bmp = dosPret(l)
        val h = bmp.height.toFloat()
        val cx = corps.centerX()
        val cy = corps.centerY() + corps.height() * 0.07f
        paintDos.alpha = alpha
        for ((angle, ecart) in listOf(-13f to -0.26f, 13f to 0.26f, 0f to 0f)) {
            c.save()
            c.translate(cx + l * ecart, cy)
            c.rotate(angle)
            c.translate(-l / 2f, -h / 2f)
            c.drawBitmap(bmp, 0f, 0f, paintDos)
            c.restore()
        }
    }

    /**
     * Un dos gravé à la taille demandée, rendu une seule fois.
     *
     * [CadreOrne.dosOrne] est le dessin le plus cher de l'appli : trois
     * rosaces guillochées, une différence de chemins, la ferronnerie des
     * quatre angles, quarante perles et deux textes sur arc. Mesuré à 24 ms
     * à la taille de l'éventail (Skia en logiciel, 2026-12-14). Le sachet le
     * redessinait **trois fois par image** pendant qu'il respire, et une
     * quatrième, plus grande, pendant que la carte sort : une image coûtait
     * 116 ms au repos, si bien que le flottement avançait cinq fois par
     * seconde au lieu de soixante. Filmé par le propriétaire sur un Redmi,
     * le sachet tenait la même position cinq images de film d'affilée, puis
     * sautait d'un coup.
     *
     * Rien là-dedans ne change d'une image à l'autre : ni la rareté, ni le
     * jeu, ni la taille. On le rend donc une fois dans une image en mémoire,
     * qu'il suffit ensuite de poser. Les deux tailles demandées pèsent
     * ensemble moins de deux mégaoctets, rendues quand le sachet entre en
     * scène et rendues à la mémoire quand il en sort.
     */
    private fun dosPret(largeur: Float): Bitmap {
        val l = largeur.toInt().coerceAtLeast(1)
        dosEnBoite[l]?.let { return it }
        val h = (l * Ornement.HAUTEUR / Ornement.LARGEUR).toInt().coerceAtLeast(1)
        val bmp = Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888)
        val toile = Canvas(bmp)
        toile.scale(l / Ornement.LARGEUR, h / Ornement.HAUTEUR)
        Ornement.dosOrne(
            toile, meilleure, JeuCarte.PAPIER.couleur,
            JeuCarte.PAPIER.nom.uppercase(), JeuCarte.PAPIER.emoji
        )
        dosEnBoite[l] = bmp
        return bmp
    }

    private val dosEnBoite = HashMap<Int, Bitmap>()
    private val paintDos = Paint(Paint.FILTER_BITMAP_FLAG)

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        dosEnBoite.values.forEach { it.recycle() }
        dosEnBoite.clear()
    }

    /** Le bord serti d'un sachet : de petites dents régulières. */
    private fun serti(chemin: Path, y: Float, de: Float, a: Float) {
        val pas = 6f * d
        val sens = if (a > de) 1f else -1f
        val haut = y == corps.top
        var x = de
        var i = 0
        while ((a - x) * sens > 0f) {
            chemin.lineTo(x, y + (if (i % 2 == 0) 0f else 4f * d) * (if (haut) 1f else -1f))
            x += pas / 2f * sens; i++
        }
        chemin.lineTo(a, y)
    }

    private var departX = 0f
    private var departY = 0f
    private var avanceDepart = 0f
    private var glisse = false
    private val seuil = ViewConfiguration.get(context).scaledTouchSlop

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if (finie) return true
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                departX = ev.x; departY = ev.y; avanceDepart = avance; glisse = false
                doigtPose = true
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = ev.x - departX
                if (!glisse && abs(dx) > seuil) glisse = true
                if (glisse) {
                    val avant = avance
                    avance = max(avance, avanceDepart + abs(dx) / (corps.width() * 0.9f))
                    // Un petit cran sous le doigt tous les cinquièmes, et son
                    // grain : le film se tend à mesure que la fente s'allonge
                    // (voir [Sensations.Geste.DECHIRURE]). Passe par
                    // [Sensations] et non par `performHapticFeedback`, qui
                    // ignorait le réglage « Vibration » de l'appli.
                    if ((avant * 5).toInt() != (avance * 5).toInt()) {
                        Sensations.jouer(this, Sensations.Geste.DECHIRURE, avance)
                    }
                    if (avance >= 1f) finir()
                }
            }
            MotionEvent.ACTION_CANCEL -> { doigtPose = false; invalidate() }
            MotionEvent.ACTION_UP -> {
                doigtPose = false
                invalidate()
                if (!glisse) performClick()
                else if (avance > 0.6f) finir()
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        if (!finie) finir()
        return true
    }

    /** Achève la déchirure, fait s'envoler la bande, puis passe la main. */
    private fun finir() {
        if (finie) return
        finie = true
        if (!animations) {
            retirer()
            return
        }
        // Le rabat part, et ses éclats retombent derrière lui.
        Sensations.jouer(this, Sensations.Geste.RABAT)
        Sensations.jouer(this, Sensations.Geste.ECLATS, delai = 120L)
        val reste = 1f - avance
        ValueAnimator.ofFloat(avance, 1f).apply {
            duration = (300 * reste).toLong().coerceAtLeast(1L)
            addUpdateListener { avance = it.animatedValue as Float }
            doOnEnd {
                creerEclats(System.nanoTime())
                ValueAnimator.ofFloat(0f, 1f).apply {
                    duration = DUREE_ENVOL
                    interpolator = AccelerateInterpolator()
                    addUpdateListener { envol = it.animatedValue as Float; invalidate() }
                    doOnEnd {
                        ValueAnimator.ofFloat(0f, 1f).apply {
                            duration = DUREE_SORTIE
                            interpolator = android.view.animation.LinearInterpolator()
                            addUpdateListener { sortie = it.animatedValue as Float; invalidate() }
                            doOnEnd { retirer() }
                            start()
                        }
                    }
                    start()
                }
            }
            start()
        }
    }

    private fun retirer() {
        (parent as? ViewGroup)?.removeView(this)
        surOuverte()
    }

    private fun ValueAnimator.doOnEnd(f: () -> Unit) = addListener(object : android.animation.AnimatorListenerAdapter() {
        override fun onAnimationEnd(animation: android.animation.Animator) = f()
    })

    companion object {
        /** La période de la lueur des pointillés, repos compris, en millisecondes. */
        const val PERIODE_LUEUR = 1800L
        /** L'envol de la bande et la chute des éclats, en millisecondes. */
        const val DUREE_ENVOL = 550L
        private const val NOMBRE_ECLATS = 48
        /** La sortie des cartes et la chute de la pochette, en millisecondes. */
        const val DUREE_SORTIE = 1100L

        /** Le rayon de la lueur, en dp. */
        const val RAYON_LUEUR = 14f

        /**
         * Le nom gravé sur la pochette ordinaire, celle que les parties
         * ouvrent : la marque du jeu imprimé. Il n'est pas traduit, comme les
         * noms des sept jeux. Dix signes : au-delà, le titre vient buter sur
         * le serti, puisqu'il est écrit à 13 % de la largeur du sachet sans
         * être mesuré.
         */
        /**
         * La couleur du sachet : le rouge du drapeau
         * (`#ED2939`, celui des puces de suggestion), et non le vert d'un
         * sachet du commerce. On reprend la matière, pas la marque.
         */
        private const val SACHET = 0xFFED2939.toInt()

        const val TITRE = "Wuertduell"

        /** Pose la pochette scellée sur [hote], qui s'ouvre dans [surOuverte]. */
        fun poser(
            hote: ViewGroup, nombre: Int, animations: Boolean,
            meilleure: Rarete = Rarete.COMMUN, titre: String = TITRE,
            surOuverte: () -> Unit
        ): Dechirure =
            Dechirure(hote.context, nombre, animations, meilleure, titre, surOuverte).also {
                hote.addView(it, ViewGroup.LayoutParams(-1, -1))
                // Voir [FigerOrientation] : une rotation pendant la déchirure
                // recréait l'activité et emportait la pochette avant qu'elle
                // ait rendu ses cartes. Le verrou est rendu au détachement.
                FigerOrientation.tantQue(it)
            }

    }
}
