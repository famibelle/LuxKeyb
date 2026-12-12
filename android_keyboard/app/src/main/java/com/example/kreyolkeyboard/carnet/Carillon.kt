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
