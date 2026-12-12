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

    /** Joue le carillon, si le téléphone sonne. Ne bloque pas. */
    fun jouer(context: Context) {
        if (!permis(context)) return
        Thread {
            try {
                val pcm = echantillons()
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
                Handler(Looper.getMainLooper()).postDelayed({ runCatching { piste.release() } }, DUREE_MS + 300L)
            } catch (e: Exception) {
                // Pas de son plutôt qu'une pochette qui plante.
                android.util.Log.w("Carillon", "Carillon impossible", e)
            }
        }.start()
    }
}
