package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

/**
 * Le carillon d'une très rare. Idée 5 de `IDEES-A-EXPLORER.md` : chez Kyara,
 * une carte épique s'entend avant de se voir.
 *
 * Quatre notes de clochette montantes (mi, sol dièse, si, mi : un accord
 * majeur), moins d'une seconde, à faible volume. Synthétisé ici plutôt que
 * lu dans un fichier : l'appli n'a aucun son, et quelques lignes de calcul
 * valent mieux qu'un enregistrement dont il faudrait vérifier la licence.
 *
 * **Muet dès que le téléphone l'est** : en silencieux ou en vibreur, rien.
 * Un son qui part dans un bus ou une salle de classe gâcherait la carte qu'il
 * devait fêter. Seulement à la découverte d'une très rare, jamais en revenant
 * sur une carte déjà vue.
 */
object Carillon {

    private const val FREQUENCE = 44_100

    /** Le volume de crête, sur 1 : discret, en dessous des sons du système. */
    private const val VOLUME = 0.22f

    private val NOTES = floatArrayOf(1318.5f, 1661.2f, 1975.5f, 2637.0f)
    private const val ECART_MS = 95
    private const val DUREE_MS = 950

    /** Le téléphone sonne-t-il ? Ni silencieux, ni vibreur, ni volume à zéro. */
    fun permis(context: Context): Boolean {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return audio.ringerMode == AudioManager.RINGER_MODE_NORMAL &&
            audio.getStreamVolume(AudioManager.STREAM_MUSIC) > 0
    }

    /**
     * Les échantillons du carillon, en 16 bits mono. Public pour les tests,
     * qui l'écoutent sans haut-parleur.
     */
    fun echantillons(): ShortArray {
        val n = FREQUENCE * DUREE_MS / 1000
        val sortie = FloatArray(n)
        NOTES.forEachIndexed { i, f ->
            val debut = FREQUENCE * ECART_MS * i / 1000
            for (k in debut until n) {
                val t = (k - debut).toFloat() / FREQUENCE
                // Une clochette : la fondamentale, un partiel inharmonique
                // plus bref, une attaque de 4 ms pour ne pas claquer.
                val attaque = (t / 0.004f).coerceAtMost(1f)
                val corps = sin(2 * PI * f * t).toFloat() * exp(-t * 5.5f) +
                    0.35f * sin(2 * PI * f * 2.76f * t).toFloat() * exp(-t * 11f)
                sortie[k] += attaque * corps * (if (i == NOTES.lastIndex) 1f else 0.8f)
            }
        }
        val crete = sortie.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1e-6f)
        val gain = VOLUME / crete
        // Un fondu de sortie sur les 60 dernières millisecondes.
        val fondu = FREQUENCE * 60 / 1000
        return ShortArray(n) { k ->
            val fin = ((n - k).toFloat() / fondu).coerceAtMost(1f)
            (sortie[k] * gain * fin * Short.MAX_VALUE).toInt().toShort()
        }
    }

    /**
     * Une échelle de sons par palier : idée 24 de `IDEES-A-EXPLORER.md`,
     * d'après la piste son de l'ouverture d'un paquet de Kyara (analysée, pas
     * reprise). Plus la carte est rare, plus le son est haut, long et fort, et
     * Kyara n'utilise que des intervalles simples : on en garde le principe,
     * jamais l'enregistrement.
     *
     * - commun : une seule note (do 5), brève et faible ;
     * - peu commun : deux notes à la quinte (ré 5 et la 5) ;
     * - rare : une étincelle aiguë, puis une quinte plus haute (sol 5 et ré 6)
     *   qui résonne ;
     * - très rare : le carillon, l'accord majeur montant de [NOTES].
     */
    fun echantillons(rarete: Rarete): ShortArray = when (rarete) {
        Rarete.COMMUN -> synthetiser(listOf(Note(523.25f, 0, 1f)), dureeMs = 220, volume = 0.07f, amorti = 14f)
        Rarete.PEU_COMMUN -> synthetiser(
            listOf(Note(587.33f, 0, 1f), Note(880f, 0, 0.8f)), dureeMs = 360, volume = 0.11f, amorti = 9f
        )
        Rarete.RARE -> synthetiser(
            // L'étincelle : trois notes très aiguës, très brèves, puis la quinte.
            listOf(
                Note(3135.96f, 0, 0.35f, amorti = 40f), Note(3951.07f, 35, 0.35f, amorti = 40f),
                Note(4698.63f, 70, 0.3f, amorti = 40f),
                Note(783.99f, 130, 1f), Note(1174.66f, 130, 0.8f)
            ),
            dureeMs = 950, volume = 0.17f, amorti = 4.5f
        )
        Rarete.TRES_RARE -> echantillons()
    }

    /** Une note de clochette : sa fréquence, son départ, sa force, et son amorti propre. */
    private class Note(val frequence: Float, val departMs: Int, val force: Float, val amorti: Float? = null)

    private fun synthetiser(notes: List<Note>, dureeMs: Int, volume: Float, amorti: Float): ShortArray {
        val n = FREQUENCE * dureeMs / 1000
        val sortie = FloatArray(n)
        for (note in notes) {
            val debut = FREQUENCE * note.departMs / 1000
            val a = note.amorti ?: amorti
            for (k in debut until n) {
                val t = (k - debut).toFloat() / FREQUENCE
                val attaque = (t / 0.004f).coerceAtMost(1f)
                val corps = sin(2 * PI * note.frequence * t).toFloat() * exp(-t * a) +
                    0.3f * sin(2 * PI * note.frequence * 2.76f * t).toFloat() * exp(-t * a * 2f)
                sortie[k] += attaque * corps * note.force
            }
        }
        return normaliser(sortie, volume)
    }

    /**
     * Un bruit filtré, la matière « film » de l'habillage sonore : tout ce
     * qu'on froisse, déchire ou fait glisser en sort. Un passe-bande à deux
     * pôles sur du bruit blanc, dont le centre peut glisser de [centreDebut]
     * à [centreFin] pendant le son : un balayage vers l'aigu s'entend comme
     * une matière qui se tend, vers le grave comme une matière qui retombe.
     *
     * [graine] fixe le bruit : un son tiré au hasard à chaque fois sonne
     * différemment d'une fois sur l'autre, ce qu'on entend tout de suite
     * comme un défaut sur un geste répété. Seuls les éclats en changent, et
     * c'est voulu.
     */
    private fun bruit(
        dureeMs: Int,
        centreDebut: Float,
        centreFin: Float = centreDebut,
        q: Double = 1.2,
        volume: Float,
        graine: Long = 11L,
        enveloppe: (Float) -> Float = { sin(PI * it).toFloat() }
    ): ShortArray {
        val n = FREQUENCE * dureeMs / 1000
        val r = java.util.Random(graine)
        val sortie = FloatArray(n)
        var x1 = 0.0; var x2 = 0.0; var y1 = 0.0; var y2 = 0.0
        for (k in 0 until n) {
            val t = k.toFloat() / n
            val centre = centreDebut + (centreFin - centreDebut) * t
            val w = 2 * PI * centre / FREQUENCE
            val alpha = kotlin.math.sin(w) / (2 * q)
            val b0 = alpha; val a0 = 1 + alpha
            val a1 = -2 * kotlin.math.cos(w); val a2 = 1 - alpha
            val x = r.nextGaussian()
            val y = (b0 * x - b0 * x2 - a1 * y1 - a2 * y2) / a0
            x2 = x1; x1 = x; y2 = y1; y1 = y
            sortie[k] = y.toFloat() * enveloppe(t)
        }
        return normaliser(sortie, volume)
    }

    /**
     * Le souffle d'une carte qu'on fait passer : un bruit doux autour de
     * 2 kHz, 0,15 s, bien en dessous des sons de révélation (environ 12 dB).
     */
    fun souffle(): ShortArray {
        val n = FREQUENCE * 150 / 1000
        val r = java.util.Random(11L)
        val sortie = FloatArray(n)
        // Un passe-bande à deux pôles centré sur 2 kHz, sur un bruit blanc.
        val w = 2 * PI * 2000.0 / FREQUENCE
        val q = 1.2
        val alpha = kotlin.math.sin(w) / (2 * q)
        val b0 = alpha; val a0 = 1 + alpha; val a1 = -2 * kotlin.math.cos(w); val a2 = 1 - alpha
        var x1 = 0.0; var x2 = 0.0; var y1 = 0.0; var y2 = 0.0
        for (k in 0 until n) {
            val x = r.nextGaussian()
            val y = (b0 * x - b0 * x2 - a1 * y1 - a2 * y2) / a0
            x2 = x1; x1 = x; y2 = y1; y1 = y
            val t = k.toFloat() / n
            // Monte puis retombe : un passage, pas un claquement.
            val enveloppe = kotlin.math.sin(PI * t).toFloat()
            sortie[k] = y.toFloat() * enveloppe
        }
        return normaliser(sortie, 0.05f)
    }

    // ---------------------------------------------------------------------
    // L'habillage du sachet et de la carte (46.1.0). Trois matières, et
    // rien d'autre : le film (bruit filtré), le métal (la clochette de
    // [synthetiser]) et l'air (le souffle). Chaque son a sa vibration
    // jumelle dans [Sensations] : c'est là, et nulle part ailleurs, que les
    // deux sont mis d'accord.
    // ---------------------------------------------------------------------

    // ---------------------------------------------------------------------
    // Le film du sachet, d'après l'enregistrement du propriétaire
    // (IDEES-POCHETTE.md, section E, idées 19, 20 et 22). Un froissement n'est
    // pas un souffle : ce sont des clics très brefs, larges, dont le nombre
    // et l'irrégularité font le bruit. Réglé le 2026-12-22 sur les mesures de
    // l'enregistrement (46 clics par seconde pour une main rapide, écart
    // médian 15 ms, clics de 2 ms, le corps entre 1 et 2 kHz), présenté sur
    // une planche d'écoute, puis intégré à la demande du propriétaire.
    //
    // Contrairement aux autres sons, ceux-ci sont tirés au hasard à chaque
    // fois : un froissement qui se répète à l'identique s'entend tout de
    // suite.
    // ---------------------------------------------------------------------

    /** La durée d'une bouffée de film : [Dechirure] en relance une tant que le doigt bouge. */
    const val BOUFFEE_MS = 180

    /** Ce qu'il faut laisser libre à la fin d'une bouffée pour que le dernier clic s'éteigne dedans. */
    private const val QUEUE_CLIC_MS = 14

    /**
     * Un clic de film ajouté dans [sortie] à partir de l'échantillon
     * [depart] : une impulsion de bruit qui tombe à -20 dB en [dureeMs],
     * passée dans un passe-bande large centré sur [centre]. Sa crête vaut
     * [force].
     */
    private fun clic(
        sortie: FloatArray, depart: Int, r: java.util.Random,
        centre: Float, dureeMs: Float, force: Float, q: Double = 1.4
    ) {
        val n = (FREQUENCE * dureeMs / 1000).toInt().coerceAtLeast(4)
        val queue = FREQUENCE * 3 / 1000
        val tau = dureeMs / 1000f / 2.3f
        val w = 2 * PI * centre / FREQUENCE
        val alpha = kotlin.math.sin(w) / (2 * q)
        val b0 = alpha; val a0 = 1 + alpha
        val a1 = -2 * kotlin.math.cos(w); val a2 = 1 - alpha
        var x1 = 0.0; var x2 = 0.0; var y1 = 0.0; var y2 = 0.0
        val tampon = FloatArray(n + queue)
        var crete = 1e-9f
        for (k in tampon.indices) {
            val t = k.toFloat() / FREQUENCE
            var env = exp(-t / tau)
            if (k >= n) env *= 1f - (k - n).toFloat() / queue
            val x = r.nextGaussian() * env
            val y = (b0 * x - b0 * x2 - a1 * y1 - a2 * y2) / a0
            x2 = x1; x1 = x; y2 = y1; y1 = y
            tampon[k] = y.toFloat()
            crete = maxOf(crete, kotlin.math.abs(tampon[k]))
        }
        for (k in tampon.indices) {
            val i = depart + k
            if (i >= sortie.size) break
            sortie[i] += tampon[k] / crete * force
        }
    }

    /** Le centre d'un clic : la plupart vers 1,1 à 1,5 kHz, de 0,6 à 5 kHz. */
    private fun centreFilm(r: java.util.Random): Float =
        (1150.0 * exp(0.45 * r.nextGaussian())).toFloat().coerceIn(600f, 5000f)

    /** 0,6 à 2 ms jusqu'à -20 dB le plus souvent, quelques-uns jusqu'à 10 ms. */
    private fun dureeClic(r: java.util.Random): Float =
        if (r.nextFloat() < 0.05f) 6f + 4f * r.nextFloat() else 0.6f + 1.4f * r.nextFloat()

    /** Un écart tiré selon une loi exponentielle de taux [taux] par seconde, jamais sous 6 ms. */
    private fun ecart(r: java.util.Random, taux: Double): Double =
        maxOf(0.006, -kotlin.math.ln(1.0 - r.nextDouble()) / taux)

    /**
     * Une bouffée sans fondu ni normalisation : un clic seul reste faible, et
     * deux bouffées qui s'enchaînent ne s'entendent pas comme une pulsation.
     * La crête ne dépasse jamais [volume] et rien ne coupe un clic : la
     * dernière place est laissée libre ([QUEUE_CLIC_MS]).
     */
    private fun bouffee(sortie: FloatArray, volume: Float): ShortArray {
        val crete = sortie.maxOf { kotlin.math.abs(it) }
        val gain = volume / maxOf(1f, crete)
        return ShortArray(sortie.size) { k -> (sortie[k] * gain * Short.MAX_VALUE).toInt().toShort() }
    }

    /**
     * Le froissement sous le doigt (idée 19) : une bouffée de [BOUFFEE_MS],
     * dont le nombre de clics suit la [vitesse] du doigt, de 0 à 1 : environ
     * 8 par seconde pour un doigt lent, 46 pour un doigt rapide. Un doigt
     * rapide frotte : un clic sur trois est plus aigu (4 à 5 kHz) et les
     * écarts se resserrent. Volume 0,04 : il accompagne, sous le film qui se
     * déchire.
     */
    fun froissement(vitesse: Float, graine: Long = System.nanoTime()): ShortArray {
        val v = vitesse.coerceIn(0f, 1f)
        val r = java.util.Random(graine)
        val sortie = FloatArray(FREQUENCE * BOUFFEE_MS / 1000)
        val fin = (BOUFFEE_MS - QUEUE_CLIC_MS) / 1000.0
        // Le premier clic tombe tout de suite : le doigt vient de bouger.
        var t = r.nextDouble() * 0.01
        var i = 0
        while (t < fin) {
            val frotte = v > 0.7f && r.nextFloat() < 0.6f
            val aigu = frotte && i % 3 == 0
            val centre = if (aigu) 4000f + 1000f * r.nextFloat() else centreFilm(r)
            clic(sortie, (t * FREQUENCE).toInt(), r, centre, dureeClic(r), 0.4f + 0.6f * r.nextFloat(), if (aigu) 1.5 else 1.4)
            i++
            t += ecart(r, (8.0 + 30.0 * v) * if (frotte) 1.5 else 1.0)
        }
        return bouffee(sortie, 0.04f)
    }

    /**
     * Le film qui se déchire (idée 22, version continue choisie par le
     * propriétaire le 2026-12-22) : une bouffée de [BOUFFEE_MS] de clics
     * serrés, 25 à 40 par seconde, dont le centre monte de 1,5 à 2,4 kHz avec
     * l'[avance] de la fente : le film se tend. Remplace le grain de 12 ms
     * joué à chaque cinquième, plus aigu et trop rare pour un film.
     */
    fun dechirure(avance: Float, graine: Long = System.nanoTime()): ShortArray {
        val a = avance.coerceIn(0f, 1f)
        val r = java.util.Random(graine)
        val sortie = FloatArray(FREQUENCE * BOUFFEE_MS / 1000)
        val fin = (BOUFFEE_MS - QUEUE_CLIC_MS) / 1000.0
        var t = r.nextDouble() * 0.01
        while (t < fin) {
            val centre = ((1500f + 900f * a) * exp(0.35 * r.nextGaussian()).toFloat()).coerceIn(1000f, 6000f)
            clic(sortie, (t * FREQUENCE).toInt(), r, centre, 0.8f + 1.7f * r.nextFloat(), 0.45f + 0.55f * r.nextFloat())
            t += ecart(r, 25.0 + 15.0 * a)
        }
        return bouffee(sortie, 0.05f + 0.02f * a)
    }

    /**
     * Le doigt qui appuie sur le sachet (idée 20) : deux chocs graves, la
     * seconde 6 à 9 ms après la première et plus faible, puis le film qui
     * cède en deux ou trois clics. Sur un petit haut-parleur, le grave passe
     * mal : ce sont alors les clics qui portent le geste.
     */
    fun coupSourd(graine: Long = System.nanoTime()): ShortArray {
        val r = java.util.Random(graine)
        val sortie = FloatArray(FREQUENCE * 160 / 1000)
        val f = 90.0 + 50.0 * r.nextDouble()
        // Le souffle grave qui fait un choc plutôt qu'une note.
        val w = 2 * PI * 180.0 / FREQUENCE
        val alpha = kotlin.math.sin(w) / (2 * 0.7)
        val b0 = alpha; val a0 = 1 + alpha
        val a1 = -2 * kotlin.math.cos(w); val a2 = 1 - alpha
        for ((decalage, force) in listOf(0.0 to 1f, (0.006 + 0.003 * r.nextDouble()) to 0.7f)) {
            val depart = (decalage * FREQUENCE).toInt()
            var x1 = 0.0; var x2 = 0.0; var y1 = 0.0; var y2 = 0.0
            for (k in 0 until FREQUENCE * 45 / 1000) {
                val t = k.toDouble() / FREQUENCE
                val x = r.nextGaussian() * exp(-t / 0.006)
                val y = (b0 * x - b0 * x2 - a1 * y1 - a2 * y2) / a0
                x2 = x1; x1 = x; y2 = y1; y1 = y
                val i = depart + k
                if (i >= sortie.size) break
                sortie[i] += force * (kotlin.math.sin(2 * PI * f * t) * exp(-t / 0.010) + 0.5 * y).toFloat()
            }
        }
        val pic = sortie.maxOf { kotlin.math.abs(it) }
        repeat(2 + r.nextInt(2)) { k ->
            val t = 0.02 + 0.012 * k + 0.01 * r.nextDouble()
            clic(sortie, (t * FREQUENCE).toInt(), r, centreFilm(r), dureeClic(r).coerceAtMost(3f), pic * (0.25f + 0.2f * r.nextFloat()))
        }
        return normaliser(sortie, 0.06f)
    }

    /**
     * Le rabat qui part : un souffle plus clair que celui du feuilletage, qui
     * balaie vers l'aigu puis se tait. C'est la fin du geste, donc le seul
     * bruit de film qui a le droit de s'entendre vraiment.
     */
    fun rabat(): ShortArray = bruit(
        dureeMs = 170, centreDebut = 1500f, centreFin = 4200f, q = 0.8, volume = 0.09f,
        enveloppe = { t -> (t * 4f).coerceAtMost(1f) * exp(-t * 2.2f) }
    )

    /**
     * Les éclats qui retombent : quatre clics de film brefs et clairs, tirés
     * au hasard dans le temps et dans la hauteur. Ils étaient quatre petites
     * notes pures, des tintements ; le propriétaire a choisi le 2026-12-22 la
     * même matière que le reste du sachet. Ils changent d'une fois sur
     * l'autre, parce que des confettis qui retombent toujours pareil ne sont
     * plus des confettis.
     */
    fun eclats(graine: Long = System.nanoTime()): ShortArray {
        val r = java.util.Random(graine)
        val sortie = FloatArray(FREQUENCE * 280 / 1000)
        repeat(4) {
            val depart = (r.nextFloat() * 0.2f * FREQUENCE).toInt()
            clic(sortie, depart, r, 2600f + 2600f * r.nextFloat(), 1.5f + 2.5f * r.nextFloat(), 0.5f + 0.5f * r.nextFloat(), q = 0.7)
        }
        return normaliser(sortie, 0.05f)
    }

    /**
     * La montée d'air qui précède le carillon d'une carte qui se découvre.
     * Jusqu'ici la clochette arrivait sans préparation : le souffle monte
     * pendant le retournement et s'éteint quand elle entre, de sorte que les
     * deux s'entendent comme une seule phrase. [dureeMs] est la durée du
     * retournement, donnée par l'appelant.
     */
    fun montee(dureeMs: Int): ShortArray = bruit(
        dureeMs = dureeMs.coerceIn(200, 1200), centreDebut = 600f, centreFin = 2600f,
        q = 1.6, volume = 0.06f,
        enveloppe = { t -> t * t * (1f - (t - 0.85f).coerceAtLeast(0f) / 0.15f).coerceIn(0f, 1f) }
    )

    /**
     * La carte qu'on retourne : un claquement sec et mat, vingt-huit
     * millisecondes. C'est le son le plus fréquent de l'appli, donc le plus
     * discret de tous : au moindre doute de volume, c'est lui qu'on baisse.
     */
    fun retournement(): ShortArray = bruit(
        dureeMs = 28, centreDebut = 1300f, centreFin = 900f, q = 1.1, volume = 0.045f,
        enveloppe = { t -> exp(-t * 6f) }
    )

    /**
     * L'effeuillage d'un casier : sept grains étalés et légèrement montants.
     * Même matière que la déchirure, beaucoup plus doux : on ouvre un paquet
     * de cartes, on ne l'ouvre pas en force.
     */
    fun eventail(): ShortArray {
        val n = FREQUENCE * 190 / 1000
        val sortie = FloatArray(n)
        val r = java.util.Random(23L)
        repeat(7) { i ->
            val depart = (i * n * 0.12f).toInt()
            val f = 1800f + i * 180f
            for (k in depart until minOf(n, depart + FREQUENCE * 20 / 1000)) {
                val t = (k - depart).toFloat() / FREQUENCE
                sortie[k] += (r.nextGaussian().toFloat() * 0.4f +
                    sin(2 * PI * f * t).toFloat()) * exp(-t * 70f)
            }
        }
        return normaliser(sortie, 0.05f)
    }

    /**
     * « Je savais » : deux notes qui montent à la quinte, très basses en
     * volume. « Pas su » n'a plus aucun son depuis la 60.0.0 : celui qui
     * révise se trompe la moitié du temps par construction, et rien ne doit
     * le lui reprocher.
     */
    fun reussite(): ShortArray = synthetiser(
        listOf(Note(587.33f, 0, 1f), Note(880f, 90, 0.9f)),
        dureeMs = 380, volume = 0.10f, amorti = 8f
    )


    /** La fin d'une session de révision : trois notes qui se résolvent. */
    fun finSession(): ShortArray = synthetiser(
        listOf(Note(523.25f, 0, 1f), Note(659.26f, 110, 0.95f), Note(783.99f, 220, 0.9f)),
        dureeMs = 900, volume = 0.13f, amorti = 5f
    )

    /**
     * La petite porte de l'Adventskalenner : un coup de bois, c'est-à-dire un
     * grain court et une note basse amortie. Une fois par case, et seulement
     * en décembre : ce son ne s'use pas.
     */
    fun porte(): ShortArray {
        val n = FREQUENCE * 220 / 1000
        val sortie = FloatArray(n)
        val r = java.util.Random(5L)
        for (k in 0 until n) {
            val t = k.toFloat() / FREQUENCE
            val bois = sin(2 * PI * 196f * t).toFloat() * exp(-t * 22f) +
                0.35f * sin(2 * PI * 441f * t).toFloat() * exp(-t * 34f)
            val coup = if (k < FREQUENCE * 14 / 1000)
                r.nextGaussian().toFloat() * exp(-t * 180f) * 0.8f else 0f
            sortie[k] = bois + coup
        }
        return normaliser(sortie, 0.09f)
    }

    /**
     * Une série complétée : le seul son qui a le droit de durer, parce que
     * c'est le seul vrai événement de la collection. Le carillon des très
     * rares, prolongé d'une quinte en dessous qui tient sous les quatre notes.
     */
    fun serie(): ShortArray = synthetiser(
        listOf(
            Note(329.63f, 0, 0.9f, amorti = 2.2f),
            Note(1318.5f, 0, 1f), Note(1661.2f, 110, 0.95f),
            Note(1975.5f, 220, 0.9f), Note(2637.0f, 330, 0.85f)
        ),
        dureeMs = 1250, volume = 0.24f, amorti = 3.4f
    )

    /**
     * Une lettre posée, traversée ou tapée dans un jeu : plus court et plus
     * mat que le retournement d'une carte, parce qu'une partie en compte des
     * centaines quand une carte ne se retourne qu'une fois. C'est le son le
     * plus discret de l'appli.
     */
    fun tic(): ShortArray = bruit(
        dureeMs = 18, centreDebut = 2200f, centreFin = 1600f, q = 1.0, volume = 0.035f,
        enveloppe = { t -> exp(-t * 7f) }
    )

    /**
     * Un mot trouvé dans un jeu : deux notes qui montent à la quarte. Parentes
     * de celles de la révision ([reussite]) sans être les mêmes : le carnet et
     * les jeux doivent se distinguer à l'oreille, l'un récompense la mémoire,
     * l'autre la trouvaille.
     *
     * [transposition] monte les deux notes d'autant de demi-tons (70.6.0) :
     * dans une série de bonnes réponses, chaque mot sonne un cran plus haut
     * que le précédent, et l'oreille entend la série grandir. Bornée à
     * [TRANSPOSITION_MAX], une octave moins une quinte : au-delà, le mot
     * trouvé deviendrait plus aigu que le palier.
     */
    fun motTrouve(transposition: Int = 0): ShortArray {
        val f = 2.0.pow(transposition.coerceIn(0, TRANSPOSITION_MAX) / 12.0).toFloat()
        return synthetiser(
            listOf(Note(659.26f * f, 0, 1f), Note(987.77f * f, 80, 0.9f)),
            dureeMs = 340, volume = 0.10f, amorti = 9f
        )
    }

    /**
     * Un indice (70.9.0) : do, ré, mi, fa, sol glissés en un cinquième de
     * seconde, puis un scintillement aigu (si et ré deux octaves plus haut),
     * le tout dans les 400 ms des sons de jeu,
     * sur le modèle du jeu de référence de `SENSATIONS-DE-JEU.md`. Plus doux
     * que le mot trouvé : il ne fête rien.
     */
    fun indice(): ShortArray = synthetiser(
        listOf(
            Note(523.25f, 0, 0.7f), Note(587.33f, 40, 0.7f), Note(659.25f, 80, 0.75f),
            Note(698.46f, 120, 0.75f), Note(783.99f, 160, 0.8f),
            Note(1975.53f, 200, 0.5f, amorti = 18f), Note(2349.32f, 230, 0.45f, amorti = 18f)
        ),
        dureeMs = 400, volume = 0.08f, amorti = 16f
    )

    /** Le plus haut que monte le mot trouvé d'une série : sept demi-tons, une quinte. */
    const val TRANSPOSITION_MAX = 7

    /**
     * Le palier d'un jeu (60.0.0) : trois notes qui montent en accord parfait
     * (sol, si, ré), au-dessus du mot trouvé et sous le grand moment. On
     * l'entend quand le combo passe à ×2 ou à ×3, quand un joker se gagne,
     * quand l'objectif du chemin est atteint.
     */
    fun palier(): ShortArray = synthetiser(
        listOf(Note(783.99f, 0, 1f), Note(987.77f, 65, 0.95f), Note(1174.66f, 130, 0.9f)),
        dureeMs = 400, volume = 0.13f, amorti = 7f
    )

    /**
     * Le grand moment d'un jeu (60.0.0), celui de la pastille bordée d'or :
     * une étincelle, puis l'accord de do qui monte sur une quinte grave qui
     * tient. Plus bref et plus doux que la série complétée, qui reste le seul
     * événement de la collection.
     */
    fun grandMoment(): ShortArray = synthetiser(
        listOf(
            Note(4186.01f, 0, 0.3f, amorti = 38f), Note(5274.04f, 30, 0.3f, amorti = 38f),
            Note(261.63f, 60, 0.7f, amorti = 3f),
            Note(1046.5f, 60, 1f), Note(1318.51f, 140, 0.95f),
            Note(1567.98f, 220, 0.9f), Note(2093.0f, 300, 0.85f)
        ),
        dureeMs = 1000, volume = 0.18f, amorti = 4.2f
    )

    /**
     * Une étoile qui s'allume au bilan (60.0.0) : une note de clochette, do,
     * mi puis sol selon son [rang] (0 à 2). Trois étoiles font l'accord.
     */
    fun etoile(rang: Int): ShortArray {
        val notes = floatArrayOf(1046.5f, 1318.51f, 1567.98f)
        val r = rang.coerceIn(0, notes.lastIndex)
        return synthetiser(listOf(Note(notes[r], 0, 1f)), dureeMs = 300, volume = 0.10f + 0.01f * r, amorti = 10f)
    }

    /**
     * Une lettre bien placée de Wuertriet (71.5.0) : une note brève de la
     * gamme pentatonique de do, do ré mi sol la selon son [rang] (0 à 4).
     * Pas de demi-ton : cinq justes d'affilée font une phrase, jamais une
     * dissonance.
     */
    fun noteJuste(rang: Int): ShortArray {
        val notes = floatArrayOf(1046.5f, 1174.66f, 1318.51f, 1567.98f, 1760.0f)
        val r = rang.coerceIn(0, notes.lastIndex)
        return synthetiser(listOf(Note(notes[r], 0, 1f)), dureeMs = 220, volume = 0.07f, amorti = 12f)
    }

    /** Joue [pcm] si le téléphone sonne. Ne bloque pas. */
    fun jouerEchantillons(context: Context, pcm: () -> ShortArray) = lire(context, pcm)

    private fun normaliser(sortie: FloatArray, volume: Float): ShortArray {
        val n = sortie.size
        val crete = sortie.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1e-6f)
        val gain = volume / crete
        val fondu = (FREQUENCE * 40 / 1000).coerceAtMost(n)
        return ShortArray(n) { k ->
            val fin = ((n - k).toFloat() / fondu).coerceAtMost(1f)
            (sortie[k] * gain * fin * Short.MAX_VALUE).toInt().toShort()
        }
    }

    /** Joue le son du palier [rarete], si le téléphone sonne. Ne bloque pas. */
    fun jouer(context: Context, rarete: Rarete) = lire(context) { echantillons(rarete) }

    /** Joue le souffle d'une carte qu'on fait passer, si le téléphone sonne. */
    fun jouerSouffle(context: Context) = lire(context) { souffle() }

    /** Joue le carillon, si le téléphone sonne. Ne bloque pas. */
    fun jouer(context: Context) = jouer(context, Rarete.TRES_RARE)

    private fun lire(context: Context, fabrique: () -> ShortArray) {
        if (!permis(context)) return
        Thread {
            try {
                val pcm = fabrique()
                val piste = AudioTrack(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                    AudioFormat.Builder()
                        .setSampleRate(FREQUENCE)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                    pcm.size * 2,
                    AudioTrack.MODE_STATIC,
                    AudioManager.AUDIO_SESSION_ID_GENERATE
                )
                piste.write(pcm, 0, pcm.size)
                piste.play()
                val ms = pcm.size * 1000L / FREQUENCE
                Handler(Looper.getMainLooper()).postDelayed({ runCatching { piste.release() } }, ms + 300L)
            } catch (e: Exception) {
                // Pas de son plutôt qu'une pochette qui plante.
                android.util.Log.w("Carillon", "Carillon impossible", e)
            }
        }.start()
    }
}
