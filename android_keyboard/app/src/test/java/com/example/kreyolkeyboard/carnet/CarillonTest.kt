package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.media.AudioManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.io.RandomAccessFile

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CarillonTest {

    @Test
    fun discretEtNonVide() {
        val pcm = Carillon.echantillons()
        val crete = pcm.maxOf { kotlin.math.abs(it.toInt()) }
        assertTrue("le carillon doit s'entendre", crete > 3000)
        assertTrue("le carillon doit rester discret", crete < Short.MAX_VALUE * 0.25)
        assertTrue("moins d'une seconde", pcm.size < 44_100)
        assertTrue("finit dans le silence", kotlin.math.abs(pcm.last().toInt()) < 50)
        // Avec -Pplanche, une copie à écouter.
        System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { ecrireWav(File(it, "05_carillon.wav"), pcm) }
    }

    @Test
    fun muetEnSilencieuxEtEnVibreur() {
        val ctx = RuntimeEnvironment.getApplication()
        val audio = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 5, 0)
        audio.ringerMode = AudioManager.RINGER_MODE_NORMAL
        assertTrue(Carillon.permis(ctx))
        audio.ringerMode = AudioManager.RINGER_MODE_SILENT
        assertFalse(Carillon.permis(ctx))
        audio.ringerMode = AudioManager.RINGER_MODE_VIBRATE
        assertFalse(Carillon.permis(ctx))
        audio.ringerMode = AudioManager.RINGER_MODE_NORMAL
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0)
        assertFalse(Carillon.permis(ctx))
    }

    private fun ecrireWav(f: File, pcm: ShortArray) {
        f.parentFile?.mkdirs()
        RandomAccessFile(f, "rw").use { r ->
            r.setLength(0)
            fun le32(v: Int) { r.write(byteArrayOf(v.toByte(), (v shr 8).toByte(), (v shr 16).toByte(), (v shr 24).toByte())) }
            fun le16(v: Int) { r.write(byteArrayOf(v.toByte(), (v shr 8).toByte())) }
            r.writeBytes("RIFF"); le32(36 + pcm.size * 2); r.writeBytes("WAVEfmt ")
            le32(16); le16(1); le16(1); le32(44_100); le32(44_100 * 2); le16(2); le16(16)
            r.writeBytes("data"); le32(pcm.size * 2)
            val b = ByteArray(pcm.size * 2)
            pcm.forEachIndexed { i, s -> b[2 * i] = s.toByte(); b[2 * i + 1] = (s.toInt() shr 8).toByte() }
            r.write(b)
        }
    }
}
