package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.media.AudioManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertEquals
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

    /** Idée 24 : plus la carte est rare, plus le son est long et fort ; le souffle reste en dessous. */
    @Test
    fun uneEchelleParPalier() {
        fun crete(p: ShortArray) = p.maxOf { kotlin.math.abs(it.toInt()) }
        val sons = Rarete.values().map { Carillon.echantillons(it) }
        for (i in 1 until sons.size) {
            assertTrue("palier ${Rarete.values()[i]} plus fort", crete(sons[i]) > crete(sons[i - 1]))
            assertTrue("palier ${Rarete.values()[i]} plus long", sons[i].size >= sons[i - 1].size)
        }
        val souffle = Carillon.souffle()
        assertTrue("le souffle sous le commun", crete(souffle) < crete(sons[0]))
        assertTrue("le souffle est bref", souffle.size < 44_100 / 5)
        for (p in sons + listOf(souffle)) assertTrue("finit dans le silence", kotlin.math.abs(p.last().toInt()) < 50)
        System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { d ->
            Rarete.values().forEachIndexed { i, r -> ecrireWav(File(d, "24_${i + 1}_${r.name.lowercase()}.wav"), sons[i]) }
            ecrireWav(File(d, "24_0_souffle.wav"), souffle)
        }
    }

    /**
     * L'habillage de la 46.1.0 : chaque geste a un son, et le son existe
     * vraiment. Le piège qu'il garde : un filtre mal réglé rend une suite de
     * zéros, et le geste devient muet sans que rien n'échoue.
     */
    @Test
    fun chaqueGesteAUnSon() {
        fun crete(p: ShortArray) = p.maxOf { kotlin.math.abs(it.toInt()) }
        for (g in Sensations.Geste.values()) {
            val parametre = when (g) {
                Sensations.Geste.FILM_DECHIRE -> 0.6f
                Sensations.Geste.FROISSEMENT -> 1f
                Sensations.Geste.MONTEE -> 450f
                else -> 0f
            }
            // Un geste muet n'a pas de son. Une grille bouclée doit alors se
            // sentir ; seules les erreurs n'ont rien du tout (60.0.0).
            if (g.muet) {
                if (g in ERREURS) assertEquals("$g ne vibre pas", 0f, g.vibration, 0f)
                else assertTrue("$g est muet, donc il doit vibrer", g.vibration > 0f)
                continue
            }
            val pcm = Sensations.son(g, parametre)!!
            assertTrue("$g doit s'entendre", crete(pcm) > 600)
            assertTrue("$g doit rester discret", crete(pcm) < Short.MAX_VALUE * 0.25)
            assertTrue("$g finit dans le silence", kotlin.math.abs(pcm.last().toInt()) < 60)
            val ms = pcm.size * 1000 / 44_100
            val plafond = if (g == Sensations.Geste.SERIE || g == Sensations.Geste.MONTEE ||
                g == Sensations.Geste.FIN_SESSION || g == Sensations.Geste.GRAND_MOMENT) 1300 else 400
            assertTrue("$g ne dépasse pas $plafond ms (mesuré $ms)", ms <= plafond)
        }
    }

    /**
     * La hiérarchie des volumes, qui est tout l'habillage : le retournement
     * est le son le plus fréquent, donc le plus discret ; une série complétée
     * est le seul événement, donc le plus fort. Un réglage qui inverserait
     * cet ordre s'entendrait comme une appli qui fait du bruit.
     */
    @Test
    fun uneHierarchieDesVolumes() {
        fun crete(g: Sensations.Geste, p: Float = 0f) =
            Sensations.son(g, p)!!.maxOf { kotlin.math.abs(it.toInt()) }
        val retournement = crete(Sensations.Geste.RETOURNEMENT)
        // Les sons du film sont tirés au hasard à chaque fois : on compare
        // leur plus forte bouffée sur dix tirages, c'est-à-dire leur volume.
        fun fort(son: (Long) -> ShortArray) = (1L..10L).maxOf { g -> son(g).maxOf { kotlin.math.abs(it.toInt()) } }
        val dechirure = fort { Carillon.dechirure(0.6f, it) }
        assertTrue("le retournement sous le film qui se déchire", retournement < dechirure)
        assertTrue("le froissement sous le film qui se déchire",
            fort { Carillon.froissement(1f, it) } < dechirure)
        assertTrue("la déchirure sous le rabat", dechirure < crete(Sensations.Geste.RABAT))
        assertTrue("le doigt qui appuie sous le rabat",
            fort { Carillon.coupSourd(it) } < crete(Sensations.Geste.RABAT))
        assertTrue("le rabat sous la révision",
            crete(Sensations.Geste.RABAT) < crete(Sensations.Geste.REVISION_SU))
        assertTrue("une série complétée au-dessus du carillon d'une très rare",
            crete(Sensations.Geste.SERIE) > Carillon.echantillons().maxOf { kotlin.math.abs(it.toInt()) })
        // « Pas su » ne sonne plus du tout (60.0.0) : le son ne reproche rien
        // à celui qui révise.
        assertNull("« pas su » est muet", Sensations.son(Sensations.Geste.REVISION_MANQUE))
        // Les jeux se jouent dix minutes : leurs sons passent sous ceux du
        // carnet, et la lettre posée est le son le plus discret de l'appli.
        assertTrue("la lettre d'un jeu sous le retournement d'une carte",
            crete(Sensations.Geste.LETTRE) < retournement)
        assertTrue("le mot trouvé sous le carillon d'une très rare",
            crete(Sensations.Geste.MOT_TROUVE) <
                Carillon.echantillons().maxOf { kotlin.math.abs(it.toInt()) })
        // Le carnet et les jeux ne récompensent pas d'un même son : l'un fête
        // la mémoire, l'autre la trouvaille.
        assertFalse("« mot trouvé » et « je savais » doivent se distinguer",
            Sensations.son(Sensations.Geste.MOT_TROUVE)!!
                .contentEquals(Sensations.son(Sensations.Geste.REVISION_SU)!!))
        // Avec -Pplanche, une copie de chaque son à écouter.
        System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { d ->
            Sensations.Geste.values().filterNot { it.muet }.forEachIndexed { i, g ->
                val parametre = when (g) {
                    Sensations.Geste.FILM_DECHIRE -> 0.6f
                    Sensations.Geste.FROISSEMENT -> 1f
                    Sensations.Geste.MONTEE -> 450f
                    else -> 0f
                }
                ecrireWav(File(d, "46_%02d_%s.wav".format(i + 1, g.name.lowercase())),
                    Sensations.son(g, parametre)!!)
            }
        }
    }

    /**
     * La déchirure se tend : à mesure que la fente avance, le film se
     * déchire plus aigu (plus de passages par zéro là où il sonne) et un peu
     * plus fort. Une bouffée reste brève : le doigt s'arrête, le son aussi.
     */
    @Test
    fun laDechirureSeTend() {
        fun aigu(p: ShortArray): Double {
            val seuil = p.maxOf { kotlin.math.abs(it.toInt()) } / 10
            var actifs = 0; var passages = 0
            for (k in 1 until p.size) {
                if (kotlin.math.abs(p[k].toInt()) < seuil) continue
                actifs++
                if ((p[k] >= 0) != (p[k - 1] >= 0)) passages++
            }
            return passages.toDouble() / actifs.coerceAtLeast(1)
        }
        val debut = (1L..10L).map { Carillon.dechirure(0f, it) }
        val fin = (1L..10L).map { Carillon.dechirure(1f, it) }
        assertTrue("le film se tend", fin.sumOf { aigu(it) } > debut.sumOf { aigu(it) })
        fun crete(p: ShortArray) = p.maxOf { kotlin.math.abs(it.toInt()) }
        assertTrue("la fin s'entend un peu plus", fin.maxOf { crete(it) } > debut.maxOf { crete(it) })
        assertEquals("une bouffée dure ${Carillon.BOUFFEE_MS} ms", 44_100 * Carillon.BOUFFEE_MS / 1000, debut[0].size)
    }

    /**
     * Le froissement suit le doigt (idée 19) : plus de clics pour un doigt
     * rapide que pour un doigt lent, jamais deux fois le même, et la bouffée
     * finit dans le silence, pour que deux bouffées s'enchaînent sans
     * pulsation.
     */
    @Test
    fun leFroissementSuitLeDoigt() {
        fun energie(p: ShortArray) = p.sumOf { it.toDouble() * it }
        val lent = (1L..10L).sumOf { energie(Carillon.froissement(0.1f, it)) }
        val rapide = (1L..10L).sumOf { energie(Carillon.froissement(1f, it)) }
        assertTrue("un doigt rapide froisse plus", rapide > lent * 2)
        assertFalse("deux froissements ne sont pas identiques",
            Carillon.froissement(1f, 1L).contentEquals(Carillon.froissement(1f, 2L)))
        for (g in 1L..10L) {
            val p = Carillon.froissement(1f, g)
            val fin = p.takeLast(44).maxOf { kotlin.math.abs(it.toInt()) }
            assertTrue("la bouffée $g finit dans le silence ($fin)", fin < 60)
        }
    }

    /**
     * Le sachet bout à bout, tel qu'il s'entendra : les cinq crans de la
     * déchirure, le rabat, les éclats, puis la montée qui mène au carillon
     * d'une très rare. Écrit seulement avec `-Pplanche`, pour juger la suite
     * à l'oreille plutôt que son par son ; les durées sont celles du code.
     */
    @Test
    fun laSuiteDuSachet() {
        val d = System.getProperty("planche")?.takeIf { it.isNotBlank() } ?: return
        val total = 44_100 * 52 / 10
        val piste = ShortArray(total)
        fun poser(pcm: ShortArray, departMs: Int) {
            val depart = 44_100 * departMs / 1000
            for (k in pcm.indices) {
                val i = depart + k
                if (i >= total) break
                piste[i] = (piste[i] + pcm[k]).coerceIn(-32_767, 32_767).toShort()
            }
        }
        // Le doigt se pose, froisse un peu le sachet, puis déchire en un peu
        // plus d'une seconde : une bouffée de film tous les 165 ms, comme
        // [Dechirure] les relance.
        val pas = Carillon.BOUFFEE_MS - 15
        poser(Carillon.coupSourd(5L), 80)
        listOf(0.5f, 0.9f, 1f, 0.6f).forEachIndexed { i, v -> poser(Carillon.froissement(v, 40L + i), 260 + i * pas) }
        for (i in 0 until 7) poser(Carillon.dechirure(i / 6f, 20L + i), 950 + i * pas)
        poser(Carillon.rabat(), 2_130)
        poser(Carillon.eclats(3L), 2_250)
        // La carte se retourne : claquement, montée, puis le carillon.
        poser(Carillon.retournement(), 3_050)
        poser(Carillon.montee(1_000), 3_050)
        poser(Carillon.echantillons(Rarete.TRES_RARE), 4_050)
        ecrireWav(File(d, "46_00_suite_du_sachet.wav"), piste)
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
    /**
     * L'échelle de la 60.0.0 : chaque cran s'entend plus que le précédent,
     * et le grand moment d'un jeu reste sous la série complétée, le seul
     * événement de la collection.
     */
    @Test
    fun quatreCransQuiMontent() {
        fun crete(g: Sensations.Geste) = Sensations.son(g)!!.maxOf { kotlin.math.abs(it.toInt()) }
        val crans = listOf(
            Sensations.Geste.LETTRE, Sensations.Geste.MOT_TROUVE,
            Sensations.Geste.PALIER, Sensations.Geste.GRAND_MOMENT
        )
        assertEquals(listOf(1, 2, 3, 4), crans.map { it.cran })
        for (i in 1 until crans.size) {
            assertTrue("${crans[i]} plus fort que ${crans[i - 1]}", crete(crans[i]) > crete(crans[i - 1]))
            assertTrue("${crans[i]} vibre plus que ${crans[i - 1]}", crans[i].vibration > crans[i - 1].vibration)
        }
        assertTrue("le grand moment sous la série", crete(Sensations.Geste.GRAND_MOMENT) < crete(Sensations.Geste.SERIE))
        assertTrue("la série vibre plus que le grand moment",
            Sensations.Geste.SERIE.vibration > Sensations.Geste.GRAND_MOMENT.vibration)
        // Les étoiles montent : do, mi, sol, et chacune s'entend.
        val etoiles = (0..2).map { Sensations.son(Sensations.Geste.ETOILE, it.toFloat())!! }
        assertEquals(3, etoiles.map { it.toList() }.toSet().size)
        etoiles.forEach { assertTrue(it.maxOf { v -> kotlin.math.abs(v.toInt()) } > 600) }
    }

    /** Une erreur ne se fait ni entendre ni sentir, où qu'elle soit (60.0.0). */
    @Test
    fun uneErreurNeFaitRien() {
        for (g in ERREURS) {
            assertTrue("$g est muet", g.muet)
            assertNull("$g n'a pas de son", Sensations.son(g))
            assertEquals("$g ne vibre pas", 0f, g.vibration, 0f)
            assertEquals("$g n'a pas de cran", 0, g.cran)
        }
    }

    @Test
    fun leCranLePlusHautLEmporte() {
        assertEquals(Sensations.Geste.GRAND_MOMENT, Sensations.plusFort(Sensations.Geste.MOT_TROUVE, Sensations.Geste.GRAND_MOMENT))
        assertEquals(Sensations.Geste.GRAND_MOMENT, Sensations.plusFort(Sensations.Geste.GRAND_MOMENT, Sensations.Geste.PALIER))
        assertEquals(Sensations.Geste.PALIER, Sensations.plusFort(Sensations.Geste.MOT_TROUVE, Sensations.Geste.PALIER))
        assertEquals(Sensations.Geste.MOT_TROUVE, Sensations.plusFort(Sensations.Geste.ESSAI_RATE, Sensations.Geste.MOT_TROUVE))
    }

    /** Deux paliers à moins d'une demi-seconde : le second se tait. */
    @Test
    fun pasDeRafale() {
        Sensations.oublierRafale()
        assertFalse(Sensations.rafale(10_000L))
        assertTrue(Sensations.rafale(10_000L + Sensations.ECART_RAFALE - 1))
        assertFalse(Sensations.rafale(10_000L + Sensations.ECART_RAFALE))
        Sensations.oublierRafale()
    }

    private companion object {
        val ERREURS = setOf(Sensations.Geste.ESSAI_RATE, Sensations.Geste.REVISION_MANQUE)
    }
}
