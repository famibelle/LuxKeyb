package com.example.kreyolkeyboard.chemin

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/** Ce point de la carte est-il pris (un jalon, un nom de lieu, un panneau) ? */
internal fun interface Occupe {
    fun en(x: Float, y: Float): Boolean
}

/**
 * Le vent de la carte : on penche le téléphone, et l'air part de ce côté.
 *
 * Ce n'est pas une commande. Personne ne pilote une buse : c'est l'air qui
 * change, et chaque animal y répond à sa façon. D'où deux valeurs, de -1
 * (vers la gauche) à 1 (vers la droite) : [souffle], que l'aile sent tout de
 * suite, et [derive], qui emporte le vol avec l'inertie d'un corps. Sans cet
 * écart, l'oiseau suit la main comme une bille.
 */
internal class Vent {

    var souffle = 0f
        private set
    var derive = 0f
        private set

    /** La vitesse de la dérive, par seconde : ce que le cap doit savoir. */
    var vitesse = 0f
        private set

    /**
     * [roulis] est celui de `Posture` : le sinus de l'inclinaison, négatif
     * quand le bord droit du téléphone descend.
     */
    fun avancer(roulis: Float, dt: Float) {
        if (dt <= 0f) return
        val cible = cible(roulis)
        souffle += (cible - souffle) * (1f - exp(-dt / TEMPS_DE_L_AILE))
        // Un ressort amorti juste ce qu'il faut : il part sans à-coup,
        // arrive en moins de deux secondes et ne dépasse pas.
        vitesse += ((cible - derive) * RAIDEUR * RAIDEUR - 2f * RAIDEUR * vitesse) * dt
        derive += vitesse * dt
    }

    companion object {
        private const val TEMPS_DE_L_AILE = 0.12f
        private const val RAIDEUR = 2.7f

        /** Trois degrés : le tremblement d'une main qui lit. */
        private const val REPOS = 0.05f

        /** Vingt-cinq degrés : avant que l'écran ne songe à pivoter. */
        private const val PLEIN = 0.42f

        fun cible(roulis: Float): Float {
            val force = ((abs(roulis) - REPOS) / (PLEIN - REPOS)).coerceIn(0f, 1f)
            return if (roulis < 0f) force else -force
        }
    }
}

/**
 * Qui est visible, et combien.
 *
 * Un animal qui arrive sur un nom de lieu ne s'éteint plus d'une image à
 * l'autre : il s'efface juste avant et revient juste après. Son vol est connu
 * d'avance, [clarte] regarde donc un peu plus loin que l'instant. Reste ce qui
 * ne se prévoit pas, une secousse ou un coup de pouce sur la carte : là, c'est
 * [suivre] qui empêche la coupure, en bornant la vitesse du changement.
 */
internal class Presences(combien: Int) {

    private val valeurs = FloatArray(combien)
    private val vues = FloatArray(combien) { Float.NaN }

    fun suivre(qui: Int, cible: Float, temps: Float): Float {
        val dt = temps - vues[qui]
        vues[qui] = temps
        // Perdu de vue depuis un moment, ou jamais vu : il n'y a rien à
        // raccorder, et une planche qui pose son heure trouve la bonne valeur.
        if (!(dt > 0f && dt < OUBLI)) valeurs[qui] = cible
        else {
            val pas = dt / SECOURS
            valeurs[qui] += (cible - valeurs[qui]).coerceIn(-pas, pas)
        }
        return valeurs[qui]
    }

    companion object {
        /** Au-delà, l'animal n'était plus à l'écran. */
        const val OUBLI = 0.3f
        /** Plus court que le plus court des fondus, qu'il ne doit pas retarder. */
        const val SECOURS = 0.12f

        /**
         * De 0 (caché) à 1 (bien visible) : la distance, en temps, au premier
         * instant caché, avant ou après, rapportée à la durée du [fondu].
         */
        inline fun clarte(fondu: Float, libre: (Float) -> Boolean): Float {
            if (!libre(0f)) return 0f
            for (i in 1..CRANS) {
                val ecart = fondu * i / CRANS
                if (!libre(ecart) || !libre(-ecart)) return (i - 0.5f) / CRANS
            }
            return 1f
        }

        const val CRANS = 8
    }
}

/**
 * Le vol d'une buse : elle tourne, et quand son cercle la mène sur un nom de
 * lieu, **elle plonge**.
 *
 * La carte se regarde d'en haut. Un oiseau qui pique s'éloigne donc de nous :
 * il serre les ailes, rapetisse en accélérant, son ombre le rejoint, et la
 * forêt le prend. Il en ressort petit, à grands coups d'aile, et remonte à sa
 * hauteur. C'est un comportement, et non un effet : avant, la buse s'éteignait
 * en plein ciel d'une image à l'autre.
 *
 * Le piqué part **à l'approche** de la zone prise, et non à une heure fixe :
 * le vent et la secousse déplacent le cercle, et rien ne dit d'avance où il
 * croisera un nom.
 */
internal class VolDeLaBuse(private val d: Float) {

    enum class Temps { PLANE, PIQUE, CACHEE, REMONTE, EFFACEE }

    var etat = Temps.PLANE
        private set
    private var depuis = 0f
    private var vue = Float.NaN
    private var ventDuPique = 0f
    private var vitesseDuPique = 0f

    /** La route suivie, en radians, et le cap voulu, que [cap] rejoint. */
    private var tangente = 0f
    private var capVoulu = 0f

    var x = 0f
        private set
    var y = 0f
        private set
    var cap = 0f
        private set

    /** De 1, à sa hauteur, à 0, dans les arbres. */
    var altitude = 1f
        private set

    /** Les ailes, de 0 (étendues) à 1 (serrées contre le corps). */
    var pli = 0f
        private set

    /** Les battements : 0 quand elle plane. */
    var coup = 0f
        private set
    var opacite = 1f
        private set

    // Le cercle, et ce qui le déplace : posés à chaque image.
    private var cx = 0f
    private var cy = 0f
    private var rx = 0f
    private var ry = 0f
    private var allure = 1f
    private var phase = 0f
    private var ecart = 0f
    private var vitesseDuVent = 0f
    private var montee = 0f

    fun cercle(cx: Float, cy: Float, rx: Float, ry: Float, allure: Float, phase: Float) {
        this.cx = cx
        this.cy = cy
        this.rx = rx
        this.ry = ry
        this.allure = allure
        this.phase = phase
    }

    private fun xA(t: Float) = cx + cos(t * allure + phase) * rx
    private fun yA(t: Float) = cy + sin(t * allure + phase) * ry - montee

    /**
     * Amène la buse à l'instant [t]. [derive] est le déplacement du cercle par
     * le vent, [vitesse] celle de ce déplacement, [montee] ce que la secousse
     * lui fait prendre.
     *
     * Perdue de vue (la carte a défilé, une planche a posé son heure), elle
     * rejoue ses dix dernières secondes : la même heure rend la même scène.
     */
    fun avancer(t: Float, derive: Float, vitesse: Float, montee: Float, occupe: Occupe) {
        val dt = t - vue
        vue = t
        this.montee = montee
        if (dt >= 0f && dt < Presences.OUBLI) {
            pas(t, dt, derive, vitesse, occupe)
            return
        }
        var s = t - REPRISE
        placer(s, derive, vitesse)
        cap = capVoulu
        changer(if (occupe.en(x, y)) Temps.CACHEE else Temps.PLANE)
        while (s < t) {
            val saut = minOf(0.05f, t - s)
            s += saut
            pas(s, saut, derive, vitesse, occupe)
        }
    }

    /** Animations coupées : elle est là, à sa hauteur, ou elle n'y est pas. */
    fun figer(t: Float, occupe: Occupe) {
        montee = 0f
        placer(t, 0f, 0f)
        cap = capVoulu
        altitude = 1f
        pli = 0f
        coup = 0f
        opacite = if (occupe.en(x, y)) 0f else 1f
    }

    private fun changer(vers: Temps) {
        etat = vers
        depuis = 0f
    }

    private fun placer(t: Float, derive: Float, vitesse: Float) {
        ecart = derive
        vitesseDuVent = vitesse
        x = xA(t) + derive
        y = yA(t)
        // La tangente du cercle : elle regarde là où elle va. Du vent, elle ne
        // prend que ce qui la pousse de côté : contre elle, il la ferait
        // pivoter sur place.
        val dx = -sin(t * allure + phase) * rx
        val dy = cos(t * allure + phase) * ry
        tangente = atan2(dy, dx)
        val allant = kotlin.math.sqrt(dx * dx + dy * dy) * allure
        val travers = -sin(tangente) * vitesse * 0.6f
        capVoulu = Math.toDegrees((tangente + atan2(travers, allant)).toDouble()).toFloat()
    }

    private fun pas(t: Float, dt: Float, derive: Float, vitesse: Float, occupe: Occupe) {
        depuis += dt
        if (etat == Temps.PIQUE) {
            // Lancée, elle ne sent plus le vent : il ne lui reste que l'élan
            // qu'il lui avait donné, et qui s'use.
            ventDuPique += vitesseDuPique * dt
            vitesseDuPique *= exp(-dt / ERRE)
            placer(t, ventDuPique, vitesseDuPique)
        } else placer(t, derive, vitesse)
        // Un oiseau de cette taille vire, il ne pivote pas.
        val aVirer = Volants.tourner(0f, capVoulu - cap, 1f) * (1f - exp(-dt / 0.3f))
        cap = if (etat == Temps.CACHEE) capVoulu
            else cap + aVirer.coerceIn(-VIRAGE * dt, VIRAGE * dt)
        when (etat) {
            Temps.PLANE -> {
                altitude = 1f
                pli = 0f
                coup = 0f
                opacite = 1f
                if (occupe.en(x, y)) changer(Temps.EFFACEE)
                else if (elleArrive(t, occupe)) {
                    ventDuPique = derive
                    vitesseDuPique = vitesse
                    changer(Temps.PIQUE)
                }
            }
            Temps.PIQUE -> {
                val u = (depuis / PIQUE).coerceAtMost(1f)
                pli = Volants.lisser((u / 0.34f).coerceAtMost(1f))
                altitude = 1f - chute(u)
                opacite = 1f - ((u - 0.84f) / 0.16f).coerceIn(0f, 1f)
                coup = 0f
                val elan = ELAN * d * chute(u)
                x += cos(tangente) * elan
                y += sin(tangente) * elan
                if (u >= 1f) changer(Temps.CACHEE)
            }
            Temps.CACHEE -> {
                opacite = 0f
                altitude = 0f
                // Elle ne ressort que si la place est libre pour un moment :
                // remonter pour replonger aussitôt ferait un clignotement.
                if (depuis > 0.7f && degagee(t, occupe)) changer(Temps.REMONTE)
            }
            Temps.REMONTE -> {
                val u = (depuis / REMONTE).coerceAtMost(1f)
                altitude = Volants.lisser(u)
                pli = 0.5f * (1f - Volants.lisser((u / 0.25f).coerceAtMost(1f)))
                coup = (1f - u) * (1f - u * u)
                opacite = (u / 0.18f).coerceAtMost(1f)
                // Le vent ou la secousse l'ont poussée où il ne faut pas.
                if (occupe.en(x, y)) changer(Temps.EFFACEE)
                else if (u >= 1f) changer(Temps.PLANE)
            }
            // Le secours : poussée sans prévenir sur un nom, elle n'a plus le
            // temps de plonger. Elle s'efface, sans coupure.
            Temps.EFFACEE -> {
                opacite = (opacite - dt / Presences.SECOURS).coerceAtLeast(0f)
                if (opacite <= 0f) changer(Temps.CACHEE)
            }
        }
    }

    /** La chute, de 0 à 1 : elle hésite, puis elle accélère. */
    private fun chute(u: Float): Float {
        val v = ((u - 0.15f) / 0.72f).coerceIn(0f, 1f)
        return v * v
    }

    /** Un piqué lancé maintenant finirait-il juste au bord d'une zone prise ? */
    private fun elleArrive(t: Float, occupe: Occupe): Boolean {
        for (i in 1..6) {
            val u = i / 6f
            val q = t + PIQUE * u
            val a = q * allure + phase
            val dx = -sin(a) * rx
            val dy = cos(a) * ry
            val n = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
            // Un peu plus loin que l'élan du piqué : le bord, pas dedans.
            val devant = (ELAN * chute(u) + BORD * u) * d
            val pousse = ecart + vitesseDuVent * ERRE * (1f - exp(-PIQUE * u / ERRE))
            if (occupe.en(xA(q) + pousse + dx / n * devant, yA(q) + dy / n * devant)) return true
        }
        return false
    }

    private fun degagee(t: Float, occupe: Occupe): Boolean {
        for (i in 0..16) {
            val q = t + LIBRE * i / 16f
            if (occupe.en(xA(q) + ecart, yA(q))) return false
        }
        return true
    }

    companion object {
        /** La durée du piqué et celle de la remontée, en secondes. */
        const val PIQUE = 1f
        const val REMONTE = 1.5f

        /** Le temps libre qu'il lui faut devant elle pour ressortir. */
        private const val LIBRE = 4.5f

        /** Ce que le piqué lui fait gagner en avant, et la marge gardée, en dp. */
        private const val ELAN = 12f
        private const val BORD = 5f

        private const val REPRISE = 10f

        /** Le temps que met l'élan du vent à s'user, en secondes. */
        private const val ERRE = 0.3f

        /** Le virage le plus serré, en degrés par seconde. */
        private const val VIRAGE = 90f

        /** Jusqu'où le vent emporte son cercle, en dp : une envergure. */
        const val DERIVE = 35f

        /** La place qu'elle prend autour de son centre, en dp. */
        const val MARGE = 10f
    }
}
