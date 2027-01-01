package com.example.kreyolkeyboard.chemin

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.View
import com.example.kreyolkeyboard.carnet.Pochette
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Ce qui bouge sur la carte du voyage : une couche posée par-dessus
 * [VueChemin], qui ne redessine qu'elle-même.
 *
 * C'est tout l'intérêt de la séparer : la carte fait plus de quatre mille
 * points de haut, avec sa forêt, ses rivières et ses trente-six jalons, et la
 * redemander soixante fois par seconde pour faire avancer une péniche serait
 * payer la forêt entière à chaque image. Ici ne vivent qu'une poignée de
 * silhouettes, qui demandent à la carte où passent la route et l'eau
 * ([VueChemin.xDuChemin], [VueChemin.xDeLaRiviere]) au lieu de refaire ses
 * calculs pour leur compte.
 *
 * **Une animation par région, et chacune dit son endroit** : les buses qui
 * planent au-dessus du Guttland, l'écume du Schéissendëmpel dans le
 * Mëllerdall, le bateau du Stauséi et le trop-plein de son barrage en Éislek,
 * la péniche sur la Moselle, la fumée de Belval au Minett, le tram sur la
 * Rout Bréck dans la ville. Rien n'est décoratif : si l'on retire le nom du
 * lieu, ce qui bouge le dit encore.
 *
 * **La secousse** (geste de la boule à neige, le même que sur la carte
 * ouverte du carnet) lève les oiseaux, emporte une volée de feuilles et fait
 * courir l'eau un instant plus vite.
 *
 * Rien ne bouge si les animations du système sont coupées : la couche se
 * dessine alors une fois, à l'arrêt, et ne redemande pas d'image.
 */
internal class VieDuChemin(context: Context) : View(context) {

    /** La carte sous la couche, qui donne la géométrie. */
    var carte: VueChemin? = null

    /** De combien la carte est remontée dans sa fenêtre. */
    var defilement: () -> Int = { 0 }

    /**
     * Le temps, en secondes. Tout en dépend et rien n'est tiré au hasard à
     * l'image : une planche de relecture pose ce temps et retrouve
     * exactement la même scène.
     */
    var temps = 0f

    private val d = resources.displayMetrics.density
    private var instantPrecedent = 0L

    /** Ce qui reste de la dernière secousse, de 1 à 0. */
    private var elan = 0f

    /**
     * La nuit ([Nuit]) : les buses dorment, des vers luisants s'allument dans
     * l'herbe, la lune court sur l'eau, et ce qui travaille la nuit garde ses
     * lumières (le tram, le haut fourneau, la péniche).
     */
    var nuit = false
        set(valeur) { if (field != valeur) { field = valeur; invalidate() } }

    /** Les cachettes déjà vidées : elles ne brillent plus. */
    var trouvailles: Set<String> = emptySet()
        set(valeur) { field = valeur; invalidate() }

    /** Appelé quand le doigt tombe sur une cachette encore pleine. */
    var surTrouvaille: ((Trouvailles.Cachette) -> Unit)? = null

    private val reduites = Pochette.animationsReduites(context)

    private val pinceau = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    /** Ce qui éclaire : jamais sous le clair de lune. */
    private val feu = Paint(Paint.ANTI_ALIAS_FLAG)
    private val volants = Volants(resources.displayMetrics.density)

    private val eauVive = Color.parseColor("#E7F3F8")
    private val ecume = Color.parseColor("#F4FAFC")
    private val coque = Color.parseColor("#5D4037")
    private val pont = Color.parseColor("#D8CFC0")
    private val cabine = Color.parseColor("#FAFAFA")
    private val rouge = Color.parseColor("#ED2939")
    private val fumee = Color.parseColor("#B9B2A8")
    private val acier = Color.parseColor("#7A6A5C")
    private val feuille = intArrayOf(
        Color.parseColor("#C8A24B"), Color.parseColor("#B2793A"), Color.parseColor("#8FA85E")
    )

    /** Une feuille emportée par la secousse. */
    private class Feuille(
        var x: Float, var y: Float, var vx: Float, var vy: Float,
        val tour: Float, val taille: Float, val teinte: Int
    ) {
        var vie = 1f
    }

    private val feuilles = ArrayList<Feuille>()

    // ---- Le temps qui passe

    override fun onDraw(canvas: Canvas) {
        val carte = carte ?: return
        val anime = !reduites && isShown
        if (anime) {
            val maintenant = System.nanoTime()
            val dt = if (instantPrecedent == 0L) 0f
                else ((maintenant - instantPrecedent) / 1e9f).coerceAtMost(0.05f)
            instantPrecedent = maintenant
            temps += dt
            elan = (elan - dt * 0.9f).coerceAtLeast(0f)
            avancerLesFeuilles(dt)
        } else instantPrecedent = 0L

        val haut = defilement().toFloat() - cale
        val bas = haut + height
        canvas.save()
        canvas.translate(0f, -haut)
        clairDeLune(nuit)
        for (ordinal in 0 until 6) {
            val (hautRegion, basRegion) = carte.bornesDeLaRegion(ordinal)
            if (basRegion < haut || hautRegion > bas) continue
            scintillement(canvas, carte, ordinal, haut, bas)
            when (ordinal) {
                // Le reste travaille aussi la nuit ; le bateau de promenade
                // du Stauséi, lui, est rentré au ponton.
                1 -> cascade(canvas, carte)
                2 -> lacEtBarrage(canvas, carte)
                3 -> peniche(canvas, carte)
                4 -> cheminee(canvas, carte)
                5 -> tram(canvas, carte)
            }
            // Les animaux du jour dorment la nuit, et les vers luisants
            // prennent leur place. Pas sur les trottoirs de la ville :
            // elle a ses fenêtres et son tram.
            if (!nuit) faune(canvas, carte, ordinal, haut, bas)
            if (nuit && ordinal != 5 && Calendrier.vole(Calendrier.Animal.VER_LUISANT)) {
                versLuisants(canvas, carte, ordinal, haut, bas)
            }
        }
        feuilles.forEach { dessinerFeuille(canvas, it) }
        clairDeLune(false)
        // Les cachettes brillent de leur propre lumière, à toute heure.
        cachettes(canvas, carte, haut, bas)
        canvas.restore()
        // Les grues sont dans le ciel, pas sur la carte : elles ne défilent
        // pas avec elle.
        grues(canvas, carte, haut)

        if (anime) postInvalidateOnAnimation()
    }

    /** Une petite lumière chaude et son halo, hors du clair de lune. */
    private fun lumiere(canvas: Canvas, x: Float, y: Float, r: Float, couleur: Int = Nuit.lampe) {
        feu.style = Paint.Style.FILL
        feu.color = couleur
        feu.alpha = 26
        canvas.drawCircle(x, y, r * 4.6f, feu)
        feu.alpha = 54
        canvas.drawCircle(x, y, r * 2.6f, feu)
        feu.alpha = 255
        canvas.drawCircle(x, y, r, feu)
    }

    /**
     * Ce qui cale la couche sur la carte.
     *
     * La carte est dans un `ScrollView` qui lui met 58 dp de marge en haut :
     * son contenu descend donc d'autant, tandis que cette couche-ci est
     * posée à plat sur le cadre. Sans cette cale, tout ce qui bouge était
     * 58 dp trop haut, ce qui ne se voyait pas sur une rivière verticale,
     * mais mettait les vers luisants dans l'eau et sur les noms de lieux.
     */
    private val cale: Float get() = (carte?.top ?: 0).toFloat()

    /** Pose ou retire le clair de lune sur les pinceaux de la couche. */
    private fun clairDeLune(pose: Boolean) {
        val f = if (pose) Nuit.filtre else null
        pinceau.colorFilter = f
        trait.colorFilter = f
    }

    /**
     * Les vers luisants : cinq par jalon, dans l'herbe du bord du sentier.
     *
     * Chez nous, c'est la femelle qui brille, et elle ne vole pas : elle
     * allume son dernier anneau au pied d'un talus et attend, une heure ou
     * deux. Les nôtres ne traversent donc pas la clairière, ils respirent sur
     * place. La secousse les allume tous d'un coup.
     */
    private fun versLuisants(
        canvas: Canvas, carte: VueChemin, ordinal: Int, haut: Float, bas: Float
    ) {
        val pas = carte.hauteurDuPas
        for (i in ordinal * Chemin.PAR_MONDE until (ordinal + 1) * Chemin.PAR_MONDE) {
            if (i >= Chemin.NIVEAUX.size) break
            val cy = carte.centreY(i)
            if (cy < haut - pas || cy > bas + pas) continue
            for (k in 0 until 5) {
                val graine = alea(i, 1920 + k)
                val y = cy - pas * (0.12f + 0.72f * alea(i, 1930 + k)) +
                    Volants.errance(temps * 0.5f, graine + 0.37f) * 6f * d - elan * 16f * d
                val cote = if (k % 2 == 0) 1f else -1f
                val x = carte.xDuChemin(y) + cote * (26f + 46f * alea(i, 1940 + k)) * d +
                    Volants.errance(temps * 0.6f, graine) * 8f * d
                if (x < 12f * d || x > width - 12f * d) continue
                if (carte.poseSurLaCarte(x, y)) continue
                // Un ver luisant ne brille pas sur l'eau : il est dans
                // l'herbe du talus.
                val riviere = carte.xDeLaRiviere(ordinal, y)
                if (riviere != null &&
                    kotlin.math.abs(x - riviere) < carte.largeurDeLaRiviere(ordinal) * 0.7f + 6f * d
                ) continue
                // Une lueur qui monte, tient longtemps, puis s'éteint : une
                // quinzaine de secondes, et chacun à son heure.
                val periode = 11f + 6f * alea(i, 1950 + k)
                val eclat = Volants.pulsation(((temps / periode) + graine) % 1f) *
                    (0.78f + 0.22f * sin((temps * 0.9f + graine * 6.28f).toDouble()).toFloat())
                volants.verLuisant(canvas, x, y, maxOf(eclat, elan))
            }
        }
    }

    // ---- L'eau

    /**
     * Le courant : de courts éclats clairs qui descendent la rivière. Ils ne
     * sont semés que sur la portion visible, et toujours aux mêmes endroits
     * du cours, de sorte que le défilement ne les fasse pas sauter.
     */
    private fun scintillement(canvas: Canvas, carte: VueChemin, ordinal: Int, haut: Float, bas: Float) {
        val largeur = carte.largeurDeLaRiviere(ordinal)
        if (largeur <= 0f) return
        val (hautRegion, basRegion) = carte.bornesDeLaRegion(ordinal)
        val pas = carte.hauteurDuPas
        val vitesse = pas * (0.26f + elan * 0.9f)
        val ecart = pas * 0.42f
        val debut = maxOf(hautRegion, haut - ecart)
        val fin = minOf(basRegion, bas + ecart)
        // Le rang du premier éclat sous le haut de la fenêtre : l'éclat n
        // descend de `vitesse`, donc son ordonnée ne dépend que de n et du
        // temps, jamais de la fenêtre.
        var n = Math.floor(((debut + temps * vitesse) / ecart).toDouble()).toInt()
        // La nuit, c'est la lune qui court sur l'eau : les mêmes éclats, plus
        // clairs et hors du clair de lune, puisqu'ils en sont la cause.
        val p = if (nuit) feu else trait
        if (nuit) {
            p.style = Paint.Style.STROKE
            p.strokeCap = Paint.Cap.ROUND
        }
        p.color = if (nuit) Nuit.lune else eauVive
        p.strokeWidth = largeur * 0.26f
        while (true) {
            val y = n * ecart - temps * vitesse
            if (y > fin) break
            n++
            if (y < debut) continue
            val x = carte.xDeLaRiviere(ordinal, y) ?: continue
            val x2 = carte.xDeLaRiviere(ordinal, y + 9f * d) ?: continue
            val cote = if (n % 2 == 0) 0.18f else -0.16f
            // Sous un panneau de région, l'eau ne bouge pas : le panneau
            // paraîtrait trembler.
            if (carte.poseSurLaCarte(x + largeur * cote, y)) continue
            // La lune se pose moins fort que le soleil ne frappe : à 190 les
            // éclats faisaient des tirets de marquage au sol sur la Moselle.
            p.alpha = ((if (nuit) 135 else 150) * ondulation(y)).toInt().coerceIn(0, 255)
            canvas.drawLine(
                x + largeur * cote, y, x2 + largeur * cote, y + 9f * d, p
            )
        }
        p.alpha = 255
        // `feu` sert ailleurs à remplir : il repart comme il est venu.
        if (nuit) p.style = Paint.Style.FILL
    }

    /** Une pulsation lente, pour qu'un éclat naisse et s'éteigne. */
    private fun ondulation(y: Float): Float =
        0.45f + 0.55f * sin((y * 0.013f + temps * 2.1f).toDouble()).toFloat() * 0.5f + 0.27f

    /**
     * L'écume du Schéissendëmpel, la cascade du Mëllerdall : trois nappes
     * blanches qui se gonflent tour à tour sur l'Ernz, et les gouttes qui
     * partent avec le courant.
     */
    private fun cascade(canvas: Canvas, carte: VueChemin) {
        val y = cascadeDeLErnz(carte) ?: return
        val x = carte.xDeLaRiviere(1, y) ?: return
        val largeur = carte.largeurDeLaRiviere(1)
        // Le seuil de la chute, puis l'écume qui bouillonne dessous.
        pinceau.color = ecume
        pinceau.alpha = 235
        canvas.drawRoundRect(
            RectF(x - largeur * 0.95f, y - 4f * d, x + largeur * 0.95f, y + 0.5f * d),
            2f * d, 2f * d, pinceau
        )
        for (k in 0 until 3) {
            val phase = temps * 1.7f + k * 2.1f
            val gonfle = 0.6f + 0.4f * sin(phase.toDouble()).toFloat()
            pinceau.alpha = (120 + 110 * gonfle).toInt().coerceIn(0, 255)
            canvas.drawOval(
                RectF(
                    x - largeur * (0.8f + 0.5f * gonfle), y + k * 6f * d + 2f * d,
                    x + largeur * (0.8f + 0.5f * gonfle), y + k * 6f * d + 7f * d
                ), pinceau
            )
        }
        // Les gouttes, emportées vers l'aval.
        for (k in 0 until 5) {
            val avance = ((temps * 0.5f + k * 0.2f) % 1f)
            val yg = y + avance * carte.hauteurDuPas * 0.5f
            val xg = carte.xDeLaRiviere(1, yg) ?: continue
            val dx = ((k % 3) - 1) * largeur * 0.22f
            if (surUnJeton(carte, 1, xg + dx, yg)) continue
            pinceau.alpha = ((1f - avance) * 190).toInt().coerceIn(0, 255)
            canvas.drawCircle(xg + dx, yg, (1.4f + k % 2) * d, pinceau)
        }
        pinceau.alpha = 255
    }

    private var cascadeConnue = 0f
    private var cascadeMesureeEn = 0

    /**
     * Où poser l'écume : sur l'Ernz, au plus loin de la route, dans les
     * parages du Schéissendëmpel. Prendre la hauteur du jalon lui-même
     * mettrait la cascade sur son numéro, là où la rivière passe derrière.
     */
    private fun cascadeDeLErnz(carte: VueChemin): Float? {
        if (cascadeMesureeEn == carte.height && cascadeConnue != 0f) return cascadeConnue
        val centre = carte.centreY(11)
        val pas = carte.hauteurDuPas
        // Le bon endroit est dégagé du jalon, et encore à l'écran : au bord
        // d'une région la rivière sort par le côté, et son abscisse part
        // alors très loin de la carte.
        var distance = Float.MAX_VALUE
        var trouve = 0f
        var k = 0
        while (k <= 80) {
            val y = centre - pas * 1.1f + pas * 2.2f * k / 80f
            k++
            val riviere = carte.xDeLaRiviere(1, y) ?: continue
            if (riviere < width * 0.12f || riviere > width * 0.88f) continue
            if (abs(carte.xDuChemin(y) - riviere) < carte.rayonDuJeton * 1.5f) continue
            val loin = abs(y - centre)
            if (loin < distance) { distance = loin; trouve = y }
        }
        cascadeMesureeEn = carte.height
        cascadeConnue = trouve
        return trouve
    }

    /**
     * Le Stauséi : le bateau de promenade qui va d'une rive à l'autre, son
     * sillage derrière lui, et le trop-plein qui bouillonne au pied du mur.
     */
    private fun lacEtBarrage(canvas: Canvas, carte: VueChemin) {
        val (yMur, longueur) = carte.barrageDeLaRegion(2) ?: return
        // Le bateau de promenade remonte la retenue et redescend, sans jamais
        // toucher le mur ; la nuit, il est rentré au ponton.
        if (nuit) {
            tropPlein(canvas, carte, yMur)
            return
        }
        val va = (sin((temps * 0.17f).toDouble()).toFloat() + 1f) / 2f
        val y = yMur - longueur * (0.18f + 0.6f * va)
        val x = carte.xDeLaRiviere(2, y) ?: return
        val devant = carte.xDeLaRiviere(2, y - 6f * d) ?: x
        // Le repère tourné a son +y vers l'aval ; le bateau remonte tant que
        // sa vitesse est positive, c'est-à-dire tant que le cosinus l'est, et
        // sa poupe est alors du côté de l'aval.
        val amont = cos((temps * 0.17f).toDouble()).toFloat() > 0f
        val poupe = if (amont) 1f else -1f
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(Math.toDegrees(kotlin.math.atan2((x - devant).toDouble(), 6.0 * d)).toFloat())
        sillage(canvas, 7f * d, poupe)
        pinceau.color = pont
        canvas.drawRoundRect(RectF(-3.5f * d, -7f * d, 3.5f * d, 7f * d), 3f * d, 3f * d, pinceau)
        pinceau.color = cabine
        canvas.drawRoundRect(
            RectF(-2.2f * d, -2.5f * d + poupe * 1.6f * d, 2.2f * d, 2.5f * d + poupe * 1.6f * d),
            1.2f * d, 1.2f * d, pinceau
        )
        canvas.restore()

        tropPlein(canvas, carte, yMur)
    }

    /** Le trop-plein du barrage : des bouillons qui descendent sous le mur. */
    private fun tropPlein(canvas: Canvas, carte: VueChemin, yMur: Float) {
        pinceau.color = ecume
        for (k in 0 until 6) {
            val avance = ((temps * 0.6f + k * 0.17f) % 1f)
            val yb = yMur + 6f * d + avance * carte.hauteurDuPas * 0.35f
            val xb = carte.xDeLaRiviere(2, yb) ?: continue
            val dx = (((k * 7) % 5) - 2) * 2.4f * d
            if (surUnJeton(carte, 2, xb + dx, yb)) continue
            pinceau.alpha = ((1f - avance) * 210).toInt().coerceIn(0, 255)
            canvas.drawCircle(xb + dx, yb, (2.6f - avance * 1.4f) * d, pinceau)
        }
        pinceau.alpha = 255
    }

    /** La péniche de la Moselle, qui descend le fleuve sans se presser. */
    private fun peniche(canvas: Canvas, carte: VueChemin) {
        val (hautRegion, basRegion) = carte.bornesDeLaRegion(3)
        val course = basRegion - hautRegion
        if (course <= 0f) return
        val y = hautRegion + ((temps * carte.hauteurDuPas * 0.12f) % course)
        val x = carte.xDeLaRiviere(3, y) ?: return
        val devant = carte.xDeLaRiviere(3, y + 10f * d) ?: x
        canvas.save()
        canvas.translate(x, y)
        // Le repère tourné a son +y vers l'aval, c'est-à-dire vers l'avant :
        // la timonerie va donc derrière, et le sillage derrière elle.
        canvas.rotate(Math.toDegrees(kotlin.math.atan2((devant - x).toDouble(), 10.0 * d)).toFloat())
        sillage(canvas, 17f * d, -1f)
        pinceau.color = coque
        canvas.drawRoundRect(RectF(-5f * d, -17f * d, 5f * d, 17f * d), 4f * d, 4f * d, pinceau)
        pinceau.color = pont
        canvas.drawRect(-3.4f * d, -8f * d, 3.4f * d, 12f * d, pinceau)
        pinceau.color = cabine
        canvas.drawRoundRect(RectF(-3f * d, -15f * d, 3f * d, -9f * d), 1.4f * d, 1.4f * d, pinceau)
        // Une péniche navigue de nuit, feu de mât allumé : c'est à ce point
        // blanc qui descend le fleuve qu'on la suit.
        if (nuit) {
            lumiere(canvas, 0f, -12f * d, 1.4f * d, Nuit.lune)
            lumiere(canvas, 0f, 15f * d, 1.2f * d)
        }
        canvas.restore()
    }

    /**
     * Le remous que laisse une étrave, dessiné dans le repère déjà tourné du
     * bateau : [arriere] est la demi-longueur de la coque, [sens] dit de quel
     * côté est la poupe.
     */
    private fun sillage(canvas: Canvas, arriere: Float, sens: Float) {
        trait.color = ecume
        trait.strokeWidth = 1.6f * d
        for (k in 1..3) {
            val recul = arriere + k * 6f * d
            val ouvert = (1.8f + k * 1.7f) * d
            trait.alpha = (130 - k * 30).coerceIn(0, 255)
            canvas.drawLine(-ouvert, sens * recul, ouvert, sens * recul, trait)
        }
        trait.alpha = 255
    }

    // ---- Les animaux du jour

    /**
     * Une espèce par région, chacune de chez nous, chacune dans son milieu
     * et avec le vol de son espèce : la buse (*Bussar*) qui tourne au-dessus
     * des champs du Guttland, le martin-pêcheur (*Äisvull*) qui descend la
     * rivière du Mëllerdall en ligne droite puis s'absente, la demoiselle
     * (*Waasserjoffer*) qui fait du sur-place au bord du Stauséi, le machaon
     * (*Päiperlek*) qui monte et descend sur les coteaux de la Moselle,
     * l'hirondelle (*Schmuewel*) qui sabre l'air au-dessus de la friche du
     * Minett et des toits de la ville.
     *
     * Aucune ne passe sur un jalon, sur un nom de lieu ni sur un panneau de
     * région : elle disparaît derrière, comme un oiseau derrière une
     * pancarte. C'est `poseSurLaCarte` qui le dit, et c'est la même règle
     * que pour les vers luisants et pour l'eau qui scintille.
     */
    private fun faune(canvas: Canvas, carte: VueChemin, ordinal: Int, haut: Float, bas: Float) {
        when (ordinal) {
            0 -> buses(canvas, carte, haut, bas)
            1 -> martinPecheur(canvas, carte, haut, bas)
            2 -> if (Calendrier.vole(Calendrier.Animal.JOFFER)) {
                demoiselles(canvas, carte, haut, bas)
            }
            3 -> if (Calendrier.vole(Calendrier.Animal.PAIPERLEK)) {
                machaons(canvas, carte, haut, bas)
            }
            4, 5 -> if (Calendrier.vole(Calendrier.Animal.SCHMUEWEL)) {
                hirondelles(canvas, carte, ordinal, haut, bas)
            }
        }
    }

    /**
     * La volée de grues de l'automne : elle entre par le haut à droite,
     * traverse en biais et s'en va par le bas à gauche, en vingt-deux
     * secondes, puis plus rien pendant deux minutes.
     *
     * Elle passe **dans le ciel** : elle ne suit pas le défilement de la
     * carte, parce qu'on ne fait pas défiler le ciel en faisant glisser le
     * sol. C'est aussi pour cela qu'elle est dessinée hors du repère de la
     * carte, et le seul animal dans ce cas.
     *
     * De jour seulement : les grues migrent aussi de nuit, mais une volée
     * grise sur une carte éteinte n'est plus une volée, c'est une tache. Rien
     * ne passe non plus sur un nom de lieu : l'oiseau disparaît derrière,
     * comme derrière un nuage, et la formation se referme aussitôt.
     */
    private fun grues(canvas: Canvas, carte: VueChemin, haut: Float) {
        if (nuit || !Calendrier.vole(Calendrier.Animal.KRANECH)) return
        val cycle = temps % 120f
        if (cycle > 22f) return
        val u = cycle / 22f
        val teteX = width * (1.22f - 1.62f * u)
        val teteY = height * (-0.12f + 0.92f * u)
        val dx = -1.62f * width
        val dy = 0.92f * height
        val cap = Volants.cap(dx, dy)
        // Le repère de la formation : le long du vol, et de travers.
        val norme = kotlin.math.sqrt(dx * dx + dy * dy)
        val avantX = dx / norme
        val avantY = dy / norme
        for (k in 0 until 9) {
            val rang = (k + 1) / 2
            val aile = if (k % 2 == 0) 1f else -1f
            // Chacun un peu en arrière et sur le côté de celui qui précède,
            // avec le flottement qui empêche le V d'être un dessin.
            // Le V est largement ouvert, presque cinquante degrés de
            // demi-angle : plus serré, la formation se lit comme une file.
            val recul = rang * 20f * d + Volants.errance(temps * 0.7f, k * 0.31f) * 5f * d
            val ecart = aile * rang * 23f * d + Volants.errance(temps * 0.6f, k * 0.53f) * 4f * d
            val x = teteX - avantX * recul - avantY * ecart
            val y = teteY - avantY * recul + avantX * ecart
            if (x < -40f * d || x > width + 40f * d) continue
            if (carte.poseSurLaCarte(x, y + haut)) continue
            volants.grue(canvas, x, y, cap, temps, k * 0.42f)
        }
    }

    /**
     * Le martin-pêcheur du Mëllerdall : il file au ras de l'eau, droit,
     * d'un bout de la région à l'autre, puis disparaît une dizaine de
     * secondes sur une branche. C'est ainsi qu'on le voit pour de vrai :
     * un trait bleu, et plus rien.
     */
    private fun martinPecheur(canvas: Canvas, carte: VueChemin, haut: Float, bas: Float) {
        val cycle = temps % 13f
        if (cycle > 4.6f) return
        val (hautRegion, basRegion) = carte.bornesDeLaRegion(1)
        val y = hautRegion + (cycle / 4.6f) * (basRegion - hautRegion)
        if (y < haut - 30f * d || y > bas + 30f * d) return
        val x = (carte.xDeLaRiviere(1, y) ?: return) - elan * 14f * d
        val suivant = carte.xDeLaRiviere(1, y + 12f * d) ?: x
        if (carte.poseSurLaCarte(x, y)) return
        volants.martinPecheur(canvas, x, y, Volants.cap(suivant - x, 12f * d), temps)
    }

    /**
     * Les demoiselles du Stauséi : trois, au bord de l'eau, qui tiennent
     * leur place en l'air et se déplacent par à-coups. Elles ne s'éloignent
     * jamais de la rive, parce qu'une demoiselle ne s'en éloigne pas.
     */
    private fun demoiselles(canvas: Canvas, carte: VueChemin, haut: Float, bas: Float) {
        val pas = carte.hauteurDuPas
        for (k in 0 until 3) {
            val i = 12 + k * 2
            if (i >= Chemin.NIVEAUX.size) break
            val base = carte.centreY(i) - pas * 0.34f
            if (base < haut - pas || base > bas + pas) continue
            val cote = if (k % 2 == 0) 1f else -1f
            fun fy(t: Float) = base + Volants.errance(t * 2.1f, k * 0.71f + 0.3f) * 9f * d -
                elan * 22f * d
            fun fx(t: Float): Float {
                val riviere = carte.xDeLaRiviere(2, fy(t)) ?: return Float.NaN
                return riviere + cote * (carte.largeurDeLaRiviere(2) * 0.5f + (12f + 7f * k) * d) +
                    Volants.errance(t * 1.7f, k * 0.37f) * 11f * d
            }
            val x = fx(temps)
            val y = fy(temps)
            if (x.isNaN() || carte.poseSurLaCarte(x, y)) continue
            val avant = temps - 0.09f
            val ax = fx(avant)
            if (ax.isNaN()) continue
            volants.demoiselle(canvas, x, y, Volants.cap(x - ax, y - fy(avant)), temps)
        }
    }

    /**
     * Les machaons des coteaux de la Moselle : ils montent et descendent
     * plus qu'ils n'avancent, et c'est ce balancement qu'on reconnaît de
     * loin. Ils restent du côté des vignes, pas au-dessus du fleuve.
     */
    private fun machaons(canvas: Canvas, carte: VueChemin, haut: Float, bas: Float) {
        val pas = carte.hauteurDuPas
        for (k in 0 until 2) {
            val i = 19 + k * 3
            if (i >= Chemin.NIVEAUX.size) break
            val base = carte.centreY(i) - pas * 0.2f
            if (base < haut - pas || base > bas + pas) continue
            val cote = if (k % 2 == 0) -1f else 1f
            val ancre = carte.xDuChemin(base) + cote * pas * 0.33f
            fun fx(t: Float) = ancre + Volants.errance(t * 0.5f, k * 0.43f) * 30f * d
            fun fy(t: Float) = base + Volants.errance(t * 0.62f, k * 0.43f + 0.5f) * 22f * d +
                sin((t * 2.2f + k).toDouble()).toFloat() * 6f * d - elan * 26f * d
            val x = fx(temps)
            val y = fy(temps)
            if (x < 14f * d || x > width - 14f * d || carte.poseSurLaCarte(x, y)) continue
            val avant = temps - 0.1f
            volants.machaon(canvas, x, y, Volants.cap(x - fx(avant), y - fy(avant)), temps)
        }
    }

    /**
     * Les hirondelles : au-dessus de la friche du Minett et des toits de la
     * ville, deux grands huit rapides. Le virage les met sur l'aile, et
     * c'est à cela qu'on les reconnaît bien avant la queue fourchue.
     */
    private fun hirondelles(
        canvas: Canvas, carte: VueChemin, ordinal: Int, haut: Float, bas: Float
    ) {
        val pas = carte.hauteurDuPas
        for (k in 0 until 2) {
            val i = ordinal * Chemin.PAR_MONDE + 1 + k * 3
            if (i >= Chemin.NIVEAUX.size) break
            val cy = carte.centreY(i) - pas * 0.1f
            if (cy < haut - pas || cy > bas + pas) continue
            val cx = carte.xDuChemin(cy)
            val phase = k * 2.1f + ordinal * 0.7f
            val vitesse = 1.05f + k * 0.12f
            fun fx(t: Float) = cx + sin((t * vitesse + phase).toDouble()).toFloat() * pas * 0.42f
            fun fy(t: Float) = cy + sin((t * vitesse * 2f + phase).toDouble()).toFloat() * pas * 0.26f -
                elan * 30f * d
            val x = fx(temps)
            val y = fy(temps)
            if (x < 14f * d || x > width - 14f * d || carte.poseSurLaCarte(x, y)) continue
            val avant = temps - 0.07f
            val apres = temps + 0.07f
            val capAvant = Volants.cap(x - fx(avant), y - fy(avant))
            val capApres = Volants.cap(fx(apres) - x, fy(apres) - y)
            // Le roulis suit le virage : ce que le cap gagne en un dixième de
            // seconde, posé entre -1 et 1.
            val virage = ((capApres - capAvant) % 360f + 540f) % 360f - 180f
            volants.hirondelle(canvas, x, y, capAvant, (virage / 20f).coerceIn(-1f, 1f), temps)
        }
    }

    /**
     * Les buses du Guttland : deux rapaces qui tournent lentement au-dessus
     * des champs. La secousse les fait monter et battre des ailes.
     */
    private fun buses(canvas: Canvas, carte: VueChemin, haut: Float, bas: Float) {
        val pas = carte.hauteurDuPas
        for (k in 0 until 2) {
            val tour = temps * (0.22f + k * 0.05f) + k * 2.4f
            val centreYv = carte.centreY(2 + k * 2)
            if (centreYv < haut - pas || centreYv > bas + pas) continue
            val rayon = pas * (0.30f + k * 0.08f)
            val x = carte.xDuChemin(centreYv) + cos(tour.toDouble()).toFloat() * rayon * 1.5f
            val y = centreYv + sin(tour.toDouble()).toFloat() * rayon - elan * pas * 0.35f
            if (carte.poseSurLaCarte(x, y)) continue
            // La tangente du cercle : elle regarde là où elle va.
            val cap = Volants.cap(
                -sin(tour.toDouble()).toFloat() * 1.5f, cos(tour.toDouble()).toFloat()
            )
            volants.buse(canvas, x, y, cap, temps, elan)
        }
    }

    /**
     * Belval : le haut fourneau et son panache, qui monte et se défait. La
     * cheminée est dessinée aussi, sans quoi la fumée n'a pas d'origine et
     * passe pour des nuages posés à côté de la route.
     */
    private fun cheminee(canvas: Canvas, carte: VueChemin) {
        val yPied = carte.centreY(24) - carte.hauteurDuPas * 0.06f
        val xPied = carte.xDuChemin(yPied) + carte.hauteurDuPas * 0.32f
        // Le haut fourneau : un corps trapu, son gueulard et sa cheminée.
        pinceau.color = acier
        val corps = Path()
        corps.moveTo(xPied - 9f * d, yPied + 6f * d)
        corps.lineTo(xPied - 6f * d, yPied - 10f * d)
        corps.lineTo(xPied + 6f * d, yPied - 10f * d)
        corps.lineTo(xPied + 9f * d, yPied + 6f * d)
        corps.close()
        canvas.drawPath(corps, pinceau)
        canvas.drawRect(xPied - 7.5f * d, yPied - 13f * d, xPied + 7.5f * d, yPied - 9f * d, pinceau)
        canvas.drawRect(xPied - 3f * d, yPied - 22f * d, xPied + 3f * d, yPied - 12f * d, pinceau)
        // La nuit, le haut fourneau est éclairé : c'est ainsi qu'on voit
        // Belval depuis l'autoroute, et la fumée, elle, ne se voit plus.
        if (nuit) {
            lumiere(canvas, xPied - 11f * d, yPied + 5f * d, 1.6f * d)
            lumiere(canvas, xPied + 11f * d, yPied + 5f * d, 1.6f * d)
            feu.color = Nuit.lampe
            feu.alpha = 38
            canvas.drawRect(
                xPied - 9f * d, yPied - 22f * d, xPied + 9f * d, yPied + 6f * d, feu
            )
            feu.alpha = 255
        }
        pinceau.color = fumee
        for (k in 0 until 7) {
            val avance = ((temps * 0.2f + k / 7f) % 1f)
            val y = yPied - 23f * d - avance * carte.hauteurDuPas * 0.5f
            val x = xPied + sin((avance * 3.6f + k).toDouble()).toFloat() * 9f * d * avance
            pinceau.alpha = ((1f - avance * 0.9f) * (if (nuit) 90 else 185)).toInt().coerceIn(0, 255)
            canvas.drawCircle(x, y, (3.5f + avance * 10f) * d, pinceau)
        }
        pinceau.alpha = 255
    }

    /**
     * Le tram sur la Rout Bréck : il traverse le pont, s'arrête un instant
     * de l'autre côté, et repart. Il suit la route elle-même, puisque c'est
     * là que le pont est posé.
     */
    private fun tram(canvas: Canvas, carte: VueChemin) {
        val pas = carte.hauteurDuPas
        val centre = pontDeLaRoutBreck(carte) ?: return
        // Un aller-retour en vingt-deux secondes, deux arrêts compris.
        val cycle = (temps % 22f) / 22f
        val va = when {
            cycle < 0.4f -> cycle / 0.4f
            cycle < 0.5f -> 1f
            cycle < 0.9f -> 1f - (cycle - 0.5f) / 0.4f
            else -> 0f
        }
        val amplitude = pas * 0.42f
        val y = centre + amplitude - 2f * amplitude * va
        // Un jalon est posé sur la carte, pas sur la voie : le tram s'efface
        // en passant dessous plutôt que de masquer son numéro.
        var plusProche = Float.MAX_VALUE
        for (i in 30..35) plusProche = minOf(plusProche, abs(y - carte.centreY(i)))
        val visible = ((plusProche - carte.rayonDuJeton * 0.8f) / (carte.rayonDuJeton * 0.9f))
            .coerceIn(0f, 1f)
        if (visible <= 0.02f) return
        val x = carte.xDuChemin(y)
        val devant = carte.xDuChemin(y - 8f * d)
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(Math.toDegrees(kotlin.math.atan2((x - devant).toDouble(), 8.0 * d)).toFloat())
        val opacite = (visible * 255).toInt()
        pinceau.color = cabine
        pinceau.alpha = opacite
        canvas.drawRoundRect(RectF(-4f * d, -11f * d, 4f * d, 11f * d), 2.6f * d, 2.6f * d, pinceau)
        pinceau.color = rouge
        pinceau.alpha = opacite
        canvas.drawRect(-4f * d, -1.6f * d, 4f * d, 1.6f * d, pinceau)
        pinceau.color = Color.parseColor("#9E9E9E")
        pinceau.alpha = opacite
        canvas.drawRect(-2.8f * d, -9f * d, 2.8f * d, -6.6f * d, pinceau)
        canvas.drawRect(-2.8f * d, 6.6f * d, 2.8f * d, 9f * d, pinceau)
        pinceau.alpha = 255
        // Le tram roule jusqu'à minuit passé : ses fenêtres sont allumées, et
        // c'est tout ce qu'on en voit d'en haut.
        if (nuit) {
            feu.style = Paint.Style.FILL
            feu.color = Nuit.lampe
            feu.alpha = (opacite * 0.9f).toInt()
            canvas.drawRect(-3.2f * d, -9.4f * d, 3.2f * d, -6.2f * d, feu)
            canvas.drawRect(-3.2f * d, 6.2f * d, 3.2f * d, 9.4f * d, feu)
            feu.alpha = (opacite * 0.35f).toInt()
            canvas.drawRoundRect(RectF(-5f * d, -12f * d, 5f * d, 12f * d), 3f * d, 3f * d, feu)
            feu.alpha = 255
        }
        canvas.restore()
    }

    private var pontConnu = 0f
    private var pontMesureEn = 0

    /**
     * Où la route franchit l'Alzette : c'est là que le tram traverse, et nulle
     * part ailleurs. La carte ne dit pas où elle a posé ses ponts, mais le
     * croisement se retrouve en comparant les deux tracés, une fois pour
     * toutes tant que la carte garde sa taille.
     */
    private fun pontDeLaRoutBreck(carte: VueChemin): Float? {
        if (pontMesureEn == carte.height && pontConnu != 0f) return pontConnu
        val pas = carte.hauteurDuPas
        val (hautRegion, basRegion) = carte.bornesDeLaRegion(5)
        // Le pont est là où la route passe d'une rive à l'autre, donc là où
        // l'écart entre les deux tracés change de signe. Chercher le moment
        // où ils sont *proches* ne marche pas : près du bord d'une région,
        // la rivière sort par le côté et franchit la route d'un seul coup.
        //
        // La ville en compte plusieurs : on garde celui de la Rout Bréck,
        // c'est-à-dire le plus proche de son jalon, parce que c'est ce
        // pont-là que le tram traverse.
        var trouve = 0f
        var degagement = Float.MAX_VALUE
        var precedent = 0f
        val pasDeMesure = pas / 40f
        var y = hautRegion
        while (y <= basRegion) {
            val riviere = carte.xDeLaRiviere(5, y)
            if (riviere != null) {
                val ecart = carte.xDuChemin(y) - riviere
                if (precedent != 0f && (ecart > 0f) != (precedent > 0f)) {
                    val distance = abs(y - carte.centreY(30))
                    if (distance < degagement) { degagement = distance; trouve = y }
                }
                precedent = ecart
            }
            y += pasDeMesure
        }
        if (trouve == 0f) return null
        pontMesureEn = carte.height
        pontConnu = trouve
        return trouve
    }

    /**
     * Un jalon est posé par-dessus la carte : une goutte qui lui tombe
     * dessus se lit comme une tache sur le numéro, pas comme de l'eau.
     */
    private fun surUnJeton(carte: VueChemin, region: Int, x: Float, y: Float): Boolean {
        val r = carte.rayonDuJeton * 1.1f
        for (i in region * Chemin.PAR_MONDE until (region + 1) * Chemin.PAR_MONDE) {
            val cy = carte.centreY(i)
            if (abs(cy - y) > r) continue
            val dx = carte.centreX(i) - x
            if (dx * dx + (cy - y) * (cy - y) < r * r) return true
        }
        return false
    }

    // ---- Les cachettes

    private val or = Color.parseColor("#F2D479")
    private val orVif = Color.parseColor("#FFF6DC")
    private val posees = HashMap<String, android.graphics.PointF>()
    private var poseesMesureesEn = 0

    /**
     * Où tombe une cachette. Calculé une fois pour toutes tant que la carte
     * garde sa taille : la géométrie n'en dépend que d'elle.
     *
     * Une cachette qui tomberait sur un jalon, ou hors de l'écran là où une
     * rivière sort par le côté, n'est pas posée du tout : mieux vaut cinq
     * cartes trouvables que six dont une invisible.
     */
    private fun poser(carte: VueChemin) {
        if (poseesMesureesEn == carte.height && posees.isNotEmpty()) return
        posees.clear()
        val pas = carte.hauteurDuPas
        for (c in Trouvailles.CACHETTES) {
            val y = carte.centreY(c.niveau) + c.ecart * pas
            val region = c.niveau / Chemin.PAR_MONDE
            val x = when (c.pose) {
                Trouvailles.Pose.EAU -> carte.xDeLaRiviere(region, y) ?: continue
                Trouvailles.Pose.CHEMIN -> carte.xDuChemin(y) + c.cote * carte.rayonDuJeton * 1.9f
                Trouvailles.Pose.FORET -> carte.xDuChemin(y) + c.cote * width * 0.26f
            }
            if (x < width * 0.09f || x > width * 0.91f) continue
            if (surUnJeton(carte, region, x, y)) continue
            posees[c.id] = android.graphics.PointF(x, y)
        }
        poseesMesureesEn = carte.height
    }

    /**
     * L'éclat d'une cachette : une demi-seconde toutes les huit, décalée d'une
     * cachette à l'autre. Animations coupées, il reste allumé faiblement,
     * sinon la carte deviendrait introuvable sur ces appareils-là.
     */
    private fun cachettes(canvas: Canvas, carte: VueChemin, haut: Float, bas: Float) {
        poser(carte)
        for ((i, c) in Trouvailles.CACHETTES.withIndex()) {
            if (c.id in trouvailles) continue
            val p = posees[c.id] ?: continue
            if (p.y < haut - 40f * d || p.y > bas + 40f * d) continue
            val force = if (reduites) 0.3f else {
                val phase = (temps + i * 1.37f) % 8f
                if (phase > 0.62f) continue
                sin((phase / 0.62f * Math.PI)).toFloat()
            }
            eclat(canvas, p.x, p.y, force)
        }
    }

    /** Quatre branches et un halo : un reflet, pas une icône. */
    private fun eclat(canvas: Canvas, x: Float, y: Float, force: Float) {
        val r = (4f + 3.5f * force) * d
        pinceau.color = or
        pinceau.alpha = (70 * force).toInt().coerceIn(0, 255)
        canvas.drawCircle(x, y, r * 1.6f, pinceau)
        pinceau.color = orVif
        pinceau.alpha = (235 * force).toInt().coerceIn(0, 255)
        val branche = Path().apply {
            moveTo(x, y - r)
            quadTo(x + r * 0.17f, y - r * 0.17f, x + r, y)
            quadTo(x + r * 0.17f, y + r * 0.17f, x, y + r)
            quadTo(x - r * 0.17f, y + r * 0.17f, x - r, y)
            quadTo(x - r * 0.17f, y - r * 0.17f, x, y - r)
            close()
        }
        canvas.drawPath(branche, pinceau)
        pinceau.alpha = 255
    }

    // ---- La secousse

    private fun avancerLesFeuilles(dt: Float) {
        if (feuilles.isEmpty()) return
        val it = feuilles.iterator()
        while (it.hasNext()) {
            val f = it.next()
            f.x += f.vx * dt
            f.y += f.vy * dt
            f.vx *= (1f - dt * 1.1f)
            f.vy = f.vy * (1f - dt * 1.1f) + 26f * d * dt
            f.vie -= dt * 0.45f
            if (f.vie <= 0f) it.remove()
        }
    }

    private fun dessinerFeuille(canvas: Canvas, f: Feuille) {
        pinceau.color = f.teinte
        pinceau.alpha = (f.vie.coerceIn(0f, 1f) * 220).toInt()
        canvas.save()
        canvas.translate(f.x, f.y)
        canvas.rotate((f.tour + temps * 220f) % 360f)
        canvas.drawOval(
            RectF(-f.taille, -f.taille * 0.45f, f.taille, f.taille * 0.45f), pinceau
        )
        canvas.restore()
        pinceau.alpha = 255
    }

    /**
     * Un coup sec sur le téléphone : les oiseaux montent, l'eau court, et une
     * volée de feuilles traverse ce qu'on a sous les yeux.
     */
    fun secouer(force: Float) {
        if (reduites) return
        elan = maxOf(elan, force)
        val haut = defilement().toFloat() - cale
        val n = (14 + force * 14).toInt()
        repeat(n) { k ->
            val a = alea(k, feuilles.size)
            val b = alea(k + 31, feuilles.size)
            feuilles.add(
                Feuille(
                    x = a * width,
                    y = haut + b * height,
                    vx = (alea(k + 7, feuilles.size) - 0.5f) * 420f * d * force,
                    vy = -(60f + alea(k + 13, feuilles.size) * 220f) * d * force,
                    tour = alea(k + 19, feuilles.size) * 360f,
                    taille = (4f + alea(k + 23, feuilles.size) * 4f) * d,
                    teinte = feuille[k % feuille.size]
                )
            )
        }
        if (feuilles.size > 64) feuilles.subList(0, feuilles.size - 64).clear()
        invalidate()
    }

    private fun alea(i: Int, j: Int): Float {
        var h = (i * 73856093) xor (j * 19349663) xor (temps.toRawBits())
        h = h xor (h ushr 13)
        h *= 1274126177
        h = h xor (h ushr 16)
        return (h and 0xFFFF) / 65535f
    }

    // ---- Le capteur

    private var capteurs: SensorManager? = null
    private var derniereSecousse = 0L

    private val ecoute = object : SensorEventListener {
        override fun onSensorChanged(e: SensorEvent) {
            val v = e.values
            val m = sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2])
            if (m < SEUIL_SECOUSSE) return
            val maintenant = android.os.SystemClock.uptimeMillis()
            if (maintenant - derniereSecousse < 300L) return
            derniereSecousse = maintenant
            secouer(((m - SEUIL_SECOUSSE) / 20f).coerceIn(0.3f, 1f))
        }

        override fun onAccuracyChanged(capteur: Sensor?, precision: Int) = Unit
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (reduites || capteurs != null) return
        val m = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return
        // L'accélération sans la pesanteur : un téléphone simplement incliné
        // ne doit pas se lire comme un coup sec.
        val capteur = m.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION) ?: return
        m.registerListener(ecoute, capteur, SensorManager.SENSOR_DELAY_GAME)
        capteurs = m
    }

    override fun onDetachedFromWindow() {
        capteurs?.unregisterListener(ecoute)
        capteurs = null
        super.onDetachedFromWindow()
    }

    private var viseeEnCours: Trouvailles.Cachette? = null
    private var viseeDepart = 0f

    /**
     * Le doigt sur une cachette.
     *
     * La couche est posée **par-dessus** le défilement : lui prendre le geste
     * à chaque contact bloquerait la carte entière. On ne le prend donc que
     * dans le disque d'une cachette encore pleine, et un glissement l'annule,
     * pour qu'un départ de défilement malheureux ne donne pas une carte.
     */
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: android.view.MotionEvent): Boolean {
        val carte = carte ?: return false
        when (event.actionMasked) {
            android.view.MotionEvent.ACTION_DOWN -> {
                val y = event.y + defilement() - cale
                val portee = 26f * d
                val visee = Trouvailles.CACHETTES.firstOrNull { c ->
                    c.id !in trouvailles && posees[c.id]?.let { p ->
                        abs(p.x - event.x) < portee && abs(p.y - y) < portee
                    } == true
                } ?: return false
                viseeEnCours = visee
                viseeDepart = event.y
                return true
            }
            android.view.MotionEvent.ACTION_MOVE ->
                if (abs(event.y - viseeDepart) > 16f * d) viseeEnCours = null
            android.view.MotionEvent.ACTION_UP -> {
                val visee = viseeEnCours ?: return false
                viseeEnCours = null
                surTrouvaille?.invoke(visee)
                return true
            }
            android.view.MotionEvent.ACTION_CANCEL -> viseeEnCours = null
        }
        return viseeEnCours != null
    }

    private companion object {
        /** Le même seuil que la carte ouverte du carnet. */
        const val SEUIL_SECOUSSE = 12f
    }
}
