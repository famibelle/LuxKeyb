package com.example.kreyolkeyboard.chemin

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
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
 * ([VueChemin.xDuChemin], [VueChemin.eaux]) au lieu de refaire ses calculs
 * pour leur compte.
 *
 * **Tout n'est pas par-dessus** : ce qui vit sur l'eau se peint sous les
 * arbres et les ponts, le tram sous les jalons, dans deux couches minces
 * glissées dans la carte ([VueChemin.empiler]). Cette vue-ci tient l'horloge
 * de toutes et ne dessine elle-même que ce qui vole, la fumée, les feuilles
 * et les cachettes.
 *
 * **Une animation par région, et chacune dit son endroit** : les buses qui
 * planent au-dessus du Guttland, l'écume du Schéissendëmpel dans le
 * Mëllerdall, le bateau du Stauséi et le trop-plein de son barrage en Éislek,
 * la péniche sur la Moselle, la fumée de Belval au Minett, le tram sur la
 * Rout Bréck dans la ville. Rien n'est décoratif : si l'on retire le nom du
 * lieu, ce qui bouge le dit encore.
 *
 * **La secousse** (geste de la boule à neige, le même que sur la carte
 * ouverte du carnet) lève les oiseaux, fait courir l'eau un instant plus vite,
 * et fait tomber des arbres ce que la saison y a mis ([Secousse]).
 *
 * Rien ne bouge si les animations du système sont coupées : la couche se
 * dessine alors une fois, à l'arrêt, et ne redemande pas d'image.
 */
internal class VieDuChemin(context: Context) : View(context) {

    /** La carte sous la couche, qui donne la géométrie. */
    var carte: VueChemin? = null

    /** Les deux couches glissées dans la carte : l'eau vive, puis le tram. */
    var couches: List<View> = emptyList()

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

    /** Le temps de l'eau : il court plus vite un instant après une secousse. */
    private var course = 0f

    /**
     * La nuit ([Nuit]) : les buses dorment, des vers luisants s'allument dans
     * l'herbe, la lune court sur l'eau, et ce qui travaille la nuit garde ses
     * lumières (le tram, le haut fourneau, la péniche).
     */
    var nuit = false
        set(valeur) { if (field != valeur) { field = valeur; invalidate(); couches.forEach { it.invalidate() } } }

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
    private val vieDeLEau = VieDeLEau(resources.displayMetrics.density)
    private val point = FloatArray(4)

    private val cabine = Color.parseColor("#FAFAFA")
    private val rouge = Color.parseColor("#ED2939")
    private val fumee = Color.parseColor("#B9B2A8")
    private val braise = intArrayOf(
        Color.parseColor("#FFD54A"), Color.parseColor("#FF9A1F"), Color.parseColor("#F0601A"), Color.parseColor("#C93A1E")
    )
    private val acier = Color.parseColor("#7A6A5C")

    /** Ce que la secousse fait tomber des arbres, selon la saison. */
    internal val secousse = Secousse(d, volants)

    /** Ce que la secousse fait prendre de hauteur : [elan], sans son à-coup. */
    private var envol = 0f

    private val vent = Vent()

    internal val tram = Tram(d).apply {
        surDemiTour = { if (tramEnVue()) Tact.jouer(this@VieDuChemin, Tact.Motif.DEMI_TOUR) }
    }

    private fun tramEnVue(): Boolean {
        val carte = carte ?: return false
        return tram.ou(carte.rails, point) && yALEcran(point[1]) in 0f..height.toFloat()
    }

    /** Ce qu'il reste de houle sur la Moselle, et l'âge de la dernière gerbe du haut fourneau. */
    private var houle = 0f
    private var gerbe = Float.MAX_VALUE

    /**
     * L'inclinaison du téléphone, telle que la donne `Posture` : négative
     * quand le bord droit descend. Une planche la pose sans capteur.
     */
    internal var roulis = 0f

    private val buses = Array(2) { VolDeLaBuse(d) }
    private val presences = Presences(1 + 3 + 2 + 4 + 9)

    /** La place à laisser autour d'un nom, selon qui vole. */
    private val prisPourUneBuse = Occupe { x, y ->
        carte?.poseSurLaCarte(x, y, VolDeLaBuse.MARGE * d) ?: false
    }

    // ---- Ce qu'on tient

    /** Ce que le doigt tient : une bête ou un bateau s'arrête, et son horloge prend du retard. */
    private var tenu: Rencontres.Objet? = null
    private val retards = FloatArray(Rencontres.Objet.values().size)
    private fun heure(o: Rencontres.Objet) = temps - retards[o.ordinal]

    /** Les bêtes de la dernière image, pour savoir laquelle est sous le doigt. */
    private val vusX = FloatArray(96)
    private val vusY = FloatArray(96)
    private val vusQui = IntArray(96)
    private var vus = 0

    private fun voir(o: Rencontres.Objet, k: Int, x: Float, y: Float, clarte: Float) {
        if (clarte < .4f || vus == vusX.size) return
        vusX[vus] = x; vusY[vus] = y; vusQui[vus] = o.ordinal * 100 + k; vus++
    }

    /** La bête la plus proche du doigt, à sa portée, ou -1. */
    private fun sousLeDoigt(x: Float, y: Float, portee: Float, de: Rencontres.Objet? = null): Int {
        var lequel = -1
        var pres = portee
        for (i in 0 until vus) {
            if (de != null && vusQui[i] / 100 != de.ordinal) continue
            val loin = kotlin.math.hypot(vusX[i] - x, vusY[i] - y)
            if (loin < pres) { pres = loin; lequel = i }
        }
        return lequel
    }

    /** Une bête de cette espèce, parmi celles qu'on voit : les tests y posent le doigt. */
    internal fun enVue(o: Rencontres.Objet): Pair<Float, Float>? =
        (0 until vus).filter { vusQui[it] / 100 == o.ordinal }
            .map { vusX[it] to vusY[it] }.firstOrNull { yALEcran(it.second) in height * .3f..height * .7f && it.first in 40f * d..width - 40f * d }

    /** La bête que le doigt mène : elle quitte sa route pour lui, et y revient ensuite. */
    private var menee = -1
    private var ecartX = 0f
    private var ecartY = 0f
    private var butX = 0f
    private var butY = 0f
    private var origineX = 0f
    private var origineY = 0f
    private var appelX = Float.NaN
    private var appelY = Float.NaN

    private fun menee(o: Rencontres.Objet, k: Int) = menee == o.ordinal * 100 + k

    /** Le doigt tient [o] : il s'arrête là. */
    internal fun retenir(o: Rencontres.Objet, x: Float, y: Float) {
        tenu = o
        tram.retenu = o == Rencontres.Objet.TRAM
        val i = sousLeDoigt(x, y, Float.MAX_VALUE, o)
        if (i < 0) return
        if (menee != vusQui[i]) { menee = vusQui[i]; ecartX = 0f; ecartY = 0f }
        origineX = vusX[i] - ecartX
        origineY = vusY[i] - ecartY
        butX = ecartX
        butY = ecartY
    }

    /** Le doigt glisse en tenant une bête ou un bateau : il le suit. */
    internal fun mener(x: Float, y: Float) {
        appelX = x
        appelY = y
        butX = x - origineX
        butY = y - 14f * d - origineY
    }

    internal fun relacher() {
        tenu = null
        tram.retenu = false
        appelX = Float.NaN
        butX = 0f
        butY = 0f
    }

    private fun suivreLeDoigt(dt: Float) {
        val carte = carte ?: return
        tenu?.let { o ->
            retards[o.ordinal] += dt
            if (!appelX.isNaN() && (o == Rencontres.Objet.PENICHE || o == Rencontres.Objet.BATEAU)) {
                val saut = vieDeLEau.versLeDoigt(carte.eaux, o == Rencontres.Objet.PENICHE, appelX, appelY)
                retards[o.ordinal] -= (saut * 3f * dt).coerceIn(-dt * 9f, dt * 9f)
            }
        }
        if (menee < 0) return
        val pas = (dt * if (tenu != null) 9f else 2.5f).coerceAtMost(1f)
        ecartX += (butX - ecartX) * pas
        ecartY += (butY - ecartY) * pas
        if (tenu == null && abs(ecartX) + abs(ecartY) < d) { menee = -1; ecartX = 0f; ecartY = 0f }
    }

    /** La péniche bat pavillon, le bateau porte sa bouée : reçus une fois, gardés pour de bon. */
    internal var pavois = false
    internal var bouee = false

    // ---- Le temps qui passe

    /** [dt] secondes de plus : le temps, l'eau, le vent, et ce que la secousse a levé. */
    internal fun avancer(dt: Float) {
        temps += dt
        course += dt * (1f + elan * 3.5f)
        elan = (elan - dt * 0.9f).coerceAtLeast(0f)
        envol += (elan - envol) * (dt * 8f).coerceAtMost(1f)
        vent.avancer(roulis, dt)
        suivreLeDoigt(dt)
        houle = (houle - dt * .25f).coerceAtLeast(0f)
        if (gerbe < DUREE_GERBE) gerbe += dt
        vieDeLEau.avancer(dt)
        touchers.avancer(dt)
        apparitions.avancer(dt)
        carte?.let { tram.avancer(dt, vent.souffle, it.rails.longueur) }
        carte?.let { secousse.avancer(dt, it, vent.souffle) }
    }

    /**
     * La clarté de l'animal [qui] : 1 en vol, 0 derrière un nom, et un court
     * fondu entre les deux. [libre] dit s'il est visible tant de secondes
     * avant ou après maintenant. Animations coupées, pas de demi-mesure : un
     * animal à moitié effacé sur une carte immobile a l'air d'un défaut.
     */
    private inline fun clarte(qui: Int, fondu: Float, libre: (Float) -> Boolean): Float =
        if (reduites) (if (libre(0f)) 1f else 0f)
        else presences.suivre(qui, Presences.clarte(fondu, libre), temps)

    override fun onDraw(canvas: Canvas) {
        val carte = carte ?: return
        val anime = !reduites && isShown
        if (anime) {
            val maintenant = System.nanoTime()
            val dt = if (instantPrecedent == 0L) 0f
                else ((maintenant - instantPrecedent) / 1e9f).coerceAtMost(0.05f)
            instantPrecedent = maintenant
            avancer(dt)
        } else instantPrecedent = 0L

        val haut = defilement().toFloat() - cale
        val bas = haut + height
        canvas.save()
        canvas.translate(0f, -haut)
        vus = 0
        clairDeLune(nuit)
        secousse.dessinerAuSol(canvas, pinceau, trait)
        for (ordinal in 0 until 6) {
            val (hautRegion, basRegion) = carte.bornesDeLaRegion(ordinal)
            if (basRegion < haut || hautRegion > bas) continue
            if (ordinal == 4) cheminee(canvas, carte)
            // Les animaux du jour dorment la nuit, et les vers luisants
            // prennent leur place. Pas sur les trottoirs de la ville :
            // elle a ses fenêtres et son tram.
            if (!nuit) faune(canvas, carte, ordinal, haut, bas)
            if (nuit && ordinal != 5 && Calendrier.vole(Calendrier.Animal.VER_LUISANT)) {
                versLuisants(canvas, carte, ordinal, haut, bas)
            }
        }
        clairDeLune(nuit, Nuit.filtreDuCiel)
        apparitions.dessiner(canvas, nuit)
        secousse.dessinerEnLAir(canvas, pinceau, trait, carte)
        touchers.dessinerEnLAir(canvas, carte, vent.derive)
        clairDeLune(false)
        // Les cachettes brillent de leur propre lumière, à toute heure.
        cachettes(canvas, carte, haut, bas)
        canvas.restore()
        // Les grues sont dans le ciel, pas sur la carte : elles ne défilent
        // pas avec elle.
        grues(canvas, carte, haut)

        if (anime) {
            postInvalidateOnAnimation()
            couches.forEach { it.postInvalidateOnAnimation() }
        }
    }

    /** L'eau vive, dans sa couche : entre le lit des rivières et la forêt. */
    fun peindreLEau(canvas: Canvas) {
        val carte = carte ?: return
        val haut = defilement().toFloat() - cale
        vieDeLEau.dessiner(canvas, carte.eaux, temps, course, nuit, haut, haut + height, vent.derive, houle,
            heure(Rencontres.Objet.PENICHE), heure(Rencontres.Objet.BATEAU))
        // Ici et non par-dessus la carte : ils passent sous les ponts avec leur bateau.
        if (pavois && vieDeLEau.peniche) apparitions.poserSeule(canvas, Apparitions.Sorte.FANION, vieDeLEau.xPeniche, vieDeLEau.yPeniche, nuit)
        if (bouee && vieDeLEau.bateau) apparitions.poserSeule(canvas, Apparitions.Sorte.BOUEE, vieDeLEau.xBateau, vieDeLEau.yBateau, nuit)
        touchers.dessinerSurLEau(canvas, carte, nuit)
    }

    /** Le tram, dans la sienne, sous les jalons et leurs noms ; le drapeau du palais, et ce que le doigt éveille. */
    fun peindreLeTram(canvas: Canvas) {
        val carte = carte ?: return
        val haut = defilement().toFloat() - cale
        touchers.dessinerSurTerre(canvas, carte)
        val (hautRegion, basRegion) = carte.bornesDeLaRegion(5)
        if (basRegion < haut || hautRegion > haut + height) return
        clairDeLune(nuit)
        canvas.save()
        canvas.scale(d, d)
        carte.ville.drapeau(canvas, temps, pinceau)
        canvas.restore()
        tram.dessiner(canvas, carte.rails, nuit)
        clairDeLune(false)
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
    private val cale: Float
        get() = carte?.let { it.top + ((it.parent as? View)?.top ?: 0) }?.toFloat() ?: 0f

    /** Pose ou retire le clair de lune sur les pinceaux de la couche. */
    private fun clairDeLune(pose: Boolean, filtre: ColorFilter = Nuit.filtre) {
        val f = if (pose) filtre else null
        pinceau.colorFilter = f
        trait.colorFilter = f
    }

    /**
     * Les vers luisants : cinq par jalon, dans l'herbe du bord du sentier.
     *
     * Chez nous, c'est la femelle qui brille, et elle ne vole pas : elle
     * allume son dernier anneau au pied d'un talus et attend, une heure ou
     * deux. Les nôtres ne traversent donc pas la clairière, ils respirent sur
     * place. La secousse les allume sans les faire bouger : la lumière court
     * de l'un à l'autre en remontant le sentier, et ceux qu'on ne voyait pas
     * se montrent un instant.
     */
    private fun versLuisants(
        canvas: Canvas, carte: VueChemin, ordinal: Int, haut: Float, bas: Float
    ) {
        val pas = carte.hauteurDuPas
        for (i in ordinal * Chemin.PAR_MONDE until (ordinal + 1) * Chemin.PAR_MONDE) {
            if (i >= Chemin.NIVEAUX.size) break
            val cy = carte.centreY(i)
            if (cy < haut - pas || cy > bas + pas) continue
            for (k in 0 until if (secousse.vagueEnCours) 11 else 5) {
                val graine = fixe(i, 1920 + k)
                val y = cy - pas * (0.12f + 0.72f * fixe(i, 1930 + k)) +
                    Volants.errance(temps * 0.5f, graine + 0.37f) * 6f * d
                val cote = if (k % 2 == 0) 1f else -1f
                val x = carte.xDuChemin(y) + cote * (26f + 46f * fixe(i, 1940 + k)) * d +
                    Volants.errance(temps * 0.6f, graine) * 8f * d
                val qui = (i * 11 + k) % 100
                val tenue = menee(Rencontres.Objet.LUCIOLE, qui)
                if (x < 12f * d || x > width - 12f * d) continue
                if (carte.poseSurLaCarte(x, y, 6f * d)) continue
                // Un ver luisant ne brille pas sur l'eau : il est dans
                // l'herbe du talus.
                if (carte.surLEau(x, y, 6f * d)) continue
                // Une lueur qui monte, tient longtemps, puis s'éteint : une
                // quinzaine de secondes, et chacun à son heure.
                val periode = 11f + 6f * fixe(i, 1950 + k)
                val repos = if (k >= 5) 0f else Volants.pulsation(((temps / periode) + graine) % 1f) *
                    (0.78f + 0.22f * sin((temps * 0.9f + graine * 6.28f).toDouble()).toFloat())
                val lueur = if (tenue) 1f else maxOf(repos, secousse.vague((bas - y) / (bas - haut)))
                val px = if (tenue) x + ecartX else x
                val py = if (tenue) y + ecartY else y
                volants.verLuisant(canvas, px, py, lueur)
                voir(Rencontres.Objet.LUCIOLE, qui, px, py, lueur + .15f)
            }
        }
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
     * région. C'est `poseSurLaCarte` qui le dit, et c'est la même règle que
     * pour les vers luisants. La buse plonge avant d'y arriver
     * ([VolDeLaBuse]) ; les autres s'effacent en un quart de seconde et
     * reviennent de même ([Presences]) : aucun ne s'éteint d'un coup.
     *
     * Le téléphone penché, l'air part de ce côté ([Vent]) : la buse se couche
     * et son cercle dérive, l'hirondelle et le machaon cèdent un peu. Le
     * martin-pêcheur tient sa rivière, la demoiselle sa rive.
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
     * ne passe non plus sur un nom de lieu : l'oiseau s'efface un instant,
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
            fun fx(t: Float): Float {
                val recul = rang * 20f * d + Volants.errance(t * 0.7f, k * 0.31f) * 5f * d
                val ecart = aile * rang * 23f * d + Volants.errance(t * 0.6f, k * 0.53f) * 4f * d
                return teteX + dx * (t - temps) / 22f - avantX * recul - avantY * ecart
            }
            fun fy(t: Float): Float {
                val recul = rang * 20f * d + Volants.errance(t * 0.7f, k * 0.31f) * 5f * d
                val ecart = aile * rang * 23f * d + Volants.errance(t * 0.6f, k * 0.53f) * 4f * d
                return teteY + dy * (t - temps) / 22f - avantY * recul + avantX * ecart
            }
            val x = fx(temps)
            val y = fy(temps)
            if (x < -40f * d || x > width + 40f * d) continue
            val clarte = clarte(GRUES + k, FONDU) { dt ->
                !carte.poseSurLaCarte(fx(temps + dt), fy(temps + dt) + haut, 8f * d)
            }
            volants.voiler(canvas, x, y, clarte) {
                volants.grue(canvas, x, y, cap, temps, k * 0.42f)
            }
        }
    }

    /**
     * Le martin-pêcheur du Mëllerdall : il file au ras de l'eau, droit,
     * d'un bout de la région à l'autre, puis disparaît une dizaine de
     * secondes sur une branche. C'est ainsi qu'on le voit pour de vrai :
     * un trait bleu, et plus rien.
     */
    private fun martinPecheur(canvas: Canvas, carte: VueChemin, haut: Float, bas: Float) {
        val cycle = heure(Rencontres.Objet.MARTIN) % 13f
        val tenue = menee(Rencontres.Objet.MARTIN, 0)
        if (cycle > TRAVERSEE) return
        val fil = carte.eaux.fils.getValue(1)
        val clarte = if (tenue) 1f else clarte(AISVULL, 0.14f) { dt ->
            // Il sort d'un arbre et rentre dans un autre : les deux bouts de
            // sa course s'effacent comme le reste.
            val quand = cycle + dt
            if (quand < 0f || quand > TRAVERSEE) false
            else {
                fil.lire(quand / TRAVERSEE * fil.longueur, 0f, point)
                !carte.poseSurLaCarte(point[0] - envol * 14f * d, point[1], 6f * d)
            }
        }
        fil.lire(cycle / TRAVERSEE * fil.longueur, 0f, point)
        val x = point[0] - envol * 14f * d + if (tenue) ecartX else 0f
        val y = point[1] + if (tenue) ecartY else 0f
        if (y < haut - 30f * d || y > bas + 30f * d) return
        voir(Rencontres.Objet.MARTIN, 0, x, y, clarte)
        volants.voiler(canvas, x, y, clarte) {
            volants.martinPecheur(canvas, x, y, Volants.cap(point[2], point[3]), temps)
        }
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
            val fil = carte.eaux.fils.getValue(2)
            val s = fil.distanceAuPlusPres(carte.xDuChemin(base), base)
            fil.lire(s, cote * (carte.eaux.demiLargeur(2, s) + (12f + 7f * k) * d), point)
            val rive = point[0]
            val hauteur = point[1]
            fun fx(t: Float) = rive + Volants.errance(t * 1.7f, k * 0.37f) * 11f * d
            fun fy(t: Float) = hauteur + Volants.errance(t * 2.1f, k * 0.71f + 0.3f) * 9f * d -
                envol * 22f * d
            val h = heure(Rencontres.Objet.DEMOISELLE)
            val tenue = menee(Rencontres.Objet.DEMOISELLE, k)
            val x = fx(h) + if (tenue) ecartX else 0f
            val y = fy(h) + if (tenue) ecartY else 0f
            val clarte = if (tenue) 1f else clarte(JOFFER + k, FONDU) { dt ->
                !carte.poseSurLaCarte(fx(h + dt), fy(h + dt), 8f * d)
            }
            val avant = h - 0.09f
            voir(Rencontres.Objet.DEMOISELLE, k, x, y, clarte)
            volants.voiler(canvas, x, y, clarte) {
                volants.demoiselle(canvas, x, y, Volants.cap(fx(h) - fx(avant), fy(h) - fy(avant)), temps)
            }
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
            fun fx(t: Float) = ancre + Volants.errance(t * 0.5f, k * 0.43f) * 30f * d + brise(t - heure(Rencontres.Objet.PAPILLON), 14f)
            fun fy(t: Float) = base + Volants.errance(t * 0.62f, k * 0.43f + 0.5f) * 22f * d +
                sin((t * 2.2f + k).toDouble()).toFloat() * 6f * d - envol * 26f * d
            val h = heure(Rencontres.Objet.PAPILLON)
            val tenue = menee(Rencontres.Objet.PAPILLON, k)
            val x = fx(h) + if (tenue) ecartX else 0f
            val y = fy(h) + if (tenue) ecartY else 0f
            val clarte = if (tenue) 1f else clarte(PAIPERLEK + k, FONDU) { dt ->
                dansLeCiel(carte, fx(h + dt), fy(h + dt), 8f * d)
            }
            val avant = h - 0.1f
            voir(Rencontres.Objet.PAPILLON, k, x, y, clarte)
            volants.voiler(canvas, x, y, clarte) {
                volants.machaon(canvas, x, y, Volants.cap(fx(h) - fx(avant), fy(h) - fy(avant)), temps)
            }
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
            fun fx(t: Float) = cx + sin((t * vitesse + phase).toDouble()).toFloat() * pas * 0.42f +
                brise(t - heure(Rencontres.Objet.HIRONDELLE), 10f)
            fun fy(t: Float) = cy + sin((t * vitesse * 2f + phase).toDouble()).toFloat() * pas * 0.26f -
                envol * 30f * d
            val h = heure(Rencontres.Objet.HIRONDELLE)
            val tenue = menee(Rencontres.Objet.HIRONDELLE, ordinal * 2 + k)
            val x = fx(h) + if (tenue) ecartX else 0f
            val y = fy(h) + if (tenue) ecartY else 0f
            val clarte = if (tenue) 1f else clarte(SCHMUEWEL + (ordinal - 4) * 2 + k, FONDU) { dt ->
                dansLeCiel(carte, fx(h + dt), fy(h + dt), 9f * d)
            }
            val avant = h - 0.07f
            val apres = h + 0.07f
            val capAvant = Volants.cap(fx(h) - fx(avant), fy(h) - fy(avant))
            val capApres = Volants.cap(fx(apres) - fx(h), fy(apres) - fy(h))
            // Le roulis suit le virage : ce que le cap gagne en un dixième de
            // seconde, posé entre -1 et 1.
            val virage = ((capApres - capAvant) % 360f + 540f) % 360f - 180f
            voir(Rencontres.Objet.HIRONDELLE, ordinal * 2 + k, x, y, clarte)
            volants.voiler(canvas, x, y, clarte) {
                volants.hirondelle(
                    canvas, x, y, capAvant, (virage / 20f).coerceIn(-1f, 1f), temps
                )
            }
        }
    }

    /** Ni sur un nom, ni à moitié hors de l'écran. */
    private fun dansLeCiel(carte: VueChemin, x: Float, y: Float, marge: Float): Boolean =
        x >= 14f * d && x <= width - 14f * d && !carte.poseSurLaCarte(x, y, marge)

    /** Ce que le vent prendra [dans] tant de secondes à un animal léger, [force] dp au plus. */
    private fun brise(dans: Float, force: Float): Float =
        (vent.derive + vent.vitesse * dans) * force * d

    /**
     * Les buses du Guttland : deux rapaces qui tournent lentement au-dessus
     * des champs. La secousse les fait monter et battre des ailes, le vent
     * déplace leur cercle, et un nom sur leur route les fait plonger.
     */
    private fun buses(canvas: Canvas, carte: VueChemin, haut: Float, bas: Float) {
        val pas = carte.hauteurDuPas
        for (k in 0 until 2) {
            val centreYv = carte.centreY(2 + k * 2)
            if (centreYv < haut - pas || centreYv > bas + pas) continue
            val rayon = pas * (0.30f + k * 0.08f)
            val centreXv = carte.xDuChemin(centreYv)
            val buse = buses[k]
            buse.cercle(centreXv, centreYv, rayon * 1.5f, rayon, 0.22f + k * 0.05f, k * 2.4f)
            if (reduites) buse.figer(temps, prisPourUneBuse)
            else {
                // Le vent l'emporte moins loin quand le bord de l'écran est
                // près : elle sortirait de la carte.
                val cote = if (vent.derive > 0f) width - centreXv else centreXv
                val place = (cote - rayon * 1.5f - 22f * d).coerceIn(0f, VolDeLaBuse.DERIVE * d)
                buse.avancer(
                    heure(Rencontres.Objet.BUSE), vent.derive * place, vent.vitesse * place, envol * pas * 0.35f,
                    prisPourUneBuse
                )
            }
            // Elle se couche du côté où l'air part : en travers de sa route,
            // c'est l'aile de ce côté-là qui descend.
            val roulis = -sin(Math.toRadians(buse.cap.toDouble())).toFloat() *
                vent.souffle * (1f - buse.pli)
            val tenue = menee(Rencontres.Objet.BUSE, k)
            val x = buse.x + if (tenue) ecartX else 0f
            val y = buse.y + if (tenue) ecartY else 0f
            voir(Rencontres.Objet.BUSE, k, x, y, buse.opacite)
            volants.voiler(canvas, x, y, buse.opacite) {
                volants.buse(
                    canvas, x, y, buse.cap, temps, maxOf(elan, buse.coup),
                    roulis, buse.pli, buse.altitude
                )
            }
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
            // Penché, le téléphone couche le panache, d'autant plus qu'il est haut.
            val y = yPied - 23f * d - avance * carte.hauteurDuPas * (0.5f - 0.2f * abs(vent.derive))
            val x = xPied + sin((avance * 3.6f + k).toDouble()).toFloat() * 9f * d * avance +
                vent.derive * avance * avance * 46f * d
            pinceau.alpha = ((1f - avance * 0.9f) * (if (nuit) 90 else 185)).toInt().coerceIn(0, 255)
            canvas.drawCircle(x, y, (3.5f + avance * 10f) * d, pinceau)
        }
        pinceau.alpha = 255
        if (gerbe < DUREE_GERBE) etincelles(canvas, xPied, yPied - 22f * d)
    }

    /**
     * La coulée : une gerbe qui jaillit du gueulard, retombe et s'éteint, du
     * blanc au rouge. Rien n'est gardé, tout se lit dans l'âge de la gerbe.
     */
    private fun etincelles(canvas: Canvas, x0: Float, y0: Float) {
        feu.style = Paint.Style.FILL
        val eclat = (1f - gerbe / .9f).coerceIn(0f, 1f)
        feu.color = braise[1]
        feu.alpha = (90 * eclat).toInt()
        canvas.drawCircle(x0, y0, (10f + 8f * eclat) * d, feu)
        for (k in 0 until 34) {
            val age = gerbe - .9f * fixe(k, 2001)
            val vie = .7f + .7f * fixe(k, 2002)
            if (age < 0f || age > vie) continue
            val angle = (fixe(k, 2003) - .5f) * 1.9f
            val v = (46f + 44f * fixe(k, 2004)) * d
            val vx = sin(angle) * v + vent.derive * 30f * d
            val vy = -kotlin.math.cos(angle) * v
            val x = x0 + vx * age
            val y = y0 + vy * age + 52f * d * age * age
            val f = age / vie
            feu.color = braise[(f * braise.size).toInt().coerceAtMost(braise.size - 1)]
            feu.alpha = (255 * (1f - f * f)).toInt()
            feu.strokeWidth = (2f - f) * d
            feu.strokeCap = Paint.Cap.ROUND
            canvas.drawLine(x, y, x - vx * .05f, y - (vy + 104f * d * age) * .05f, feu)
        }
        feu.alpha = 255
    }

    // ---- Le doigt sur ce qui vit

    internal val touchers = Touchers(d)

    /** Le doigt est-il sur la chute du Schéissendëmpel ? */
    internal fun sousLaChute(x: Float, y: Float) = carte?.let { vieDeLEau.surLaChute(it.eaux, x, y) } ?: false

    /**
     * Un toucher bref sur la planche, hors des jalons, qui passent d'abord
     * ([VueChemin.surLaPlanche]). Ce qui bouge répond avant ce qui ne bouge
     * pas, et la forêt en dernier, parce qu'elle est partout.
     */
    internal fun toucherEn(x: Float, y: Float) {
        surToucher?.invoke()
        val carte = carte ?: return
        if (reduites) return
        val pied = carte.centreY(24) - carte.hauteurDuPas * 0.06f
        val motif = when {
            tram.sous(carte.rails, x, y, 16f * d) -> { tram.toucher(); Tact.Motif.TRAM }
            vieDeLEau.surLaPeniche(x, y) -> { vieDeLEau.corner(true); Tact.Motif.CORNE }
            vieDeLEau.surLeBateau(x, y) -> { vieDeLEau.corner(false); Tact.Motif.CORNE }
            abs(carte.xDuChemin(pied) + carte.hauteurDuPas * 0.32f - x) < 20f * d &&
                y > pied - 34f * d && y < pied + 14f * d -> { gerbe = 0f; Tact.Motif.FOURNEAU }
            sousLaChute(x, y) -> { vieDeLEau.gonfler(); Tact.Motif.CASCADE }
            touchers.edifice(carte, x, y) || touchers.eau(carte, x, y) -> touchers.motif
            else -> touchers.foret(carte, x, y, nuit)?.let { secousse.effleurer(it, carte, temps); touchers.motif }
        }
        motif?.let { Tact.jouer(this, it) }
        invalidate()
    }

    /** Un toucher bref sur la carte, où qu'il tombe. */
    var surToucher: (() -> Unit)? = null

    /** Ce qui se tient sous le doigt et répond à l'appui long ([Rencontres]), ou rien. */
    internal fun aTenir(x: Float, y: Float): Rencontres.Objet? {
        val carte = carte ?: return null
        return when {
            tram.sous(carte.rails, x, y, 20f * d) -> Rencontres.Objet.TRAM
            sousLeDoigt(x, y, 28f * d) >= 0 -> Rencontres.Objet.values()[vusQui[sousLeDoigt(x, y, 28f * d)] / 100]
            vieDeLEau.surLaPeniche(x, y) -> Rencontres.Objet.PENICHE
            vieDeLEau.surLeBateau(x, y) -> Rencontres.Objet.BATEAU
            sousLaChute(x, y) -> Rencontres.Objet.CASCADE
            abs(pointDuFourneau.x - x) < 20f * d && y > pointDuFourneau.y - 34f * d && y < pointDuFourneau.y + 14f * d ->
                Rencontres.Objet.HEICHUEWEN
            touchers.edificeSous(carte, x, y) != null ->
                if (touchers.edificeSous(carte, x, y)!!.estLaCathedrale) Rencontres.Objet.TUERM else Rencontres.Objet.MAISON
            carte.surLEau(x, y, -2f * d) -> Rencontres.Objet.EAU
            touchers.arbreSous(carte, x, y) != null -> Rencontres.Objet.ARBRE
            else -> null
        }
    }

    private val pointDuFourneau: android.graphics.PointF
        get() {
            val carte = carte ?: return android.graphics.PointF()
            val pied = carte.centreY(24) - carte.hauteurDuPas * 0.06f
            return android.graphics.PointF(carte.xDuChemin(pied) + carte.hauteurDuPas * 0.32f, pied)
        }

    /** D'où part ce que l'objet fait paraître : le faîte de la cathédrale, le pied du fourneau, la cime, ou l'eau. */
    internal fun ancre(o: Rencontres.Objet, x: Float, y: Float): Pair<Float, Float> {
        val carte = carte ?: return x to y
        return when (o) {
            Rencontres.Objet.TUERM, Rencontres.Objet.MAISON -> touchers.edificeSous(carte, x, y)
                ?.let { it.emprise.centerX() * d to (it.emprise.top + 4f) * d } ?: (x to y)
            Rencontres.Objet.HEICHUEWEN -> pointDuFourneau.let { it.x to it.y + 6f * d }
            Rencontres.Objet.ARBRE -> touchers.arbreSous(carte, x, y)?.let { it.x to it.y } ?: (x to y)
            Rencontres.Objet.PENICHE -> if (vieDeLEau.peniche) vieDeLEau.xPeniche to vieDeLEau.yPeniche else x to y
            Rencontres.Objet.BATEAU -> if (vieDeLEau.bateau) vieDeLEau.xBateau to vieDeLEau.yBateau else x to y
            Rencontres.Objet.CASCADE -> {
                carte.eaux.fils.getValue(1).lire(carte.eaux.cascade + 10f * d, 0f, point)
                point[0] to point[1]
            }
            Rencontres.Objet.TRAM, Rencontres.Objet.EAU -> x to y
            else -> sousLeDoigt(x, y, Float.MAX_VALUE, o).let { if (it < 0) x to y else vusX[it] to vusY[it] }
        }
    }

    /**
     * Où poser ce que [o] laisse derrière lui : au plus près de (x, y), sans
     * rien cacher de la route, des jalons, des noms ni des rails.
     */
    internal fun placeLibre(o: Rencontres.Objet, x: Float, y: Float): Pair<Float, Float> {
        val carte = carte ?: return x to y
        val dansLEau = o == Rencontres.Objet.DEMOISELLE
        for (tour in 0..7) for (k in 0 until if (tour == 0) 1 else 12) {
            val a = k * Math.PI.toFloat() / 6f
            val px = x + cos(a) * tour * 13f * d
            val py = y + sin(a) * tour * 13f * d
            if (px < 26f * d || px > width - 26f * d || carte.poseSurLaCarte(px, py - 8f * d, 24f * d)) continue
            if (carte.surLesRails(px, py, 14f * d) || touchers.edificeSous(carte, px, py) != null) continue
            if (if (dansLEau) carte.surLEau(px, py, -2f * d) else !carte.surLEau(px, py, 5f * d)) return px to py
        }
        return x to y
    }

    internal val apparitions = Apparitions(d)

    /** La gerbe du haut fourneau, si la précédente est retombée. */
    internal fun rallumer() { if (gerbe > .8f) gerbe = 0f }

    /** La péniche ou le bateau corne, et l'eau se soulève un peu. */
    internal fun corner(peniche: Boolean) { vieDeLEau.corner(peniche); houle = 1f }

    /** La chute gonfle. */
    internal fun gonfler() = vieDeLEau.gonfler()

    /** Ce point de la carte, dans le cadre : ce qui se pose par-dessus en a besoin. */
    internal fun yALEcran(y: Float): Float = y - defilement() + cale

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
                Trouvailles.Pose.EAU -> surLeFil(carte, region, y) ?: continue
                Trouvailles.Pose.CHEMIN -> carte.xDuChemin(y) + c.cote * carte.rayonDuJeton * 1.9f
                // Une rivière peut passer par là : la cachette se pose alors
                // un peu plus près ou un peu plus loin, mais dans les arbres.
                Trouvailles.Pose.FORET -> floatArrayOf(0.26f, 0.21f, 0.31f, 0.17f, 0.36f)
                    .map { carte.xDuChemin(y) + c.cote * width * it }
                    .firstOrNull { !carte.surLEau(it, y, 8f * d) && !carte.surLesRails(it, y, 8f * d) && it in width * 0.09f..width * 0.91f }
                    ?: continue
            }
            if (x < width * 0.09f || x > width * 0.91f) continue
            if (surUnJeton(carte, region, x, y)) continue
            posees[c.id] = android.graphics.PointF(x, y)
        }
        poseesMesureesEn = carte.height
    }

    /**
     * Où la rivière de [region] passe à la hauteur [y] ; si une boucle l'y
     * fait passer plusieurs fois, là où elle est le plus loin de la route.
     */
    private fun surLeFil(carte: VueChemin, region: Int, y: Float): Float? {
        val fil = carte.eaux.fils[region] ?: return null
        val route = carte.xDuChemin(y)
        return (0 until fil.taille)
            .filter { abs(fil.y(it) - y) <= 2f * d && fil.x(it) in width * 0.09f..width * 0.91f }
            .maxByOrNull { abs(fil.x(it) - route) }?.let { fil.x(it) }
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

    /**
     * Un coup sec sur le téléphone : les oiseaux montent, l'eau court, et les
     * arbres qu'on a sous les yeux lâchent ce que la saison y a mis.
     */
    fun secouer(force: Float) {
        if (reduites) return
        val carte = carte ?: return
        elan = maxOf(elan, force)
        houle = maxOf(houle, .5f + force / 2f)
        if (gerbe > 1.5f) gerbe = 0f
        val haut = defilement().toFloat() - cale
        secousse.secouer(force, carte, haut, haut + height, nuit, temps)
        Tact.jouer(this, Tact.Motif.SECOUSSE)
        invalidate()
    }

    /** Un tirage qui ne dépend pas de l'instant : ce qui reste en place le garde d'une image à l'autre. */
    private fun fixe(i: Int, j: Int): Float {
        var h = (i * 73856093) xor (j * 19349663)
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

    /**
     * Le vent ne se lève que sous les yeux : l'inclinaison s'écoute quand la
     * carte est à l'écran, et le capteur se tait dès qu'on la quitte.
     */
    private val posture = com.example.kreyolkeyboard.carnet.Posture(this, 0.5f)
    private var girouette: SensorManager? = null

    private val ecouteDuVent = object : SensorEventListener {
        override fun onSensorChanged(e: SensorEvent) {
            posture.echantillon(e.values)
            roulis = posture.roulis
        }

        override fun onAccuracyChanged(capteur: Sensor?, precision: Int) = Unit
    }

    fun leverLeVent() {
        if (reduites || girouette != null) return
        val m = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return
        val capteur = m.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: m.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return
        m.registerListener(ecouteDuVent, capteur, SensorManager.SENSOR_DELAY_UI)
        girouette = m
    }

    fun coucherLeVent() {
        girouette?.unregisterListener(ecouteDuVent)
        girouette = null
        posture.oublier()
        roulis = 0f
    }

    override fun onDetachedFromWindow() {
        coucherLeVent()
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

        /** Le temps que met un animal à s'effacer devant un nom, en secondes. */
        const val FONDU = 0.25f

        /** La descente du martin-pêcheur, en secondes. */
        const val TRAVERSEE = 4.6f

        /** Une gerbe du haut fourneau, en secondes. */
        const val DUREE_GERBE = 2.4f

        /** La place de chacun dans [presences]. */
        const val AISVULL = 0
        const val JOFFER = 1
        const val PAIPERLEK = 4
        const val SCHMUEWEL = 6
        const val GRUES = 10
    }
}
