package com.example.kreyolkeyboard.carnet

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File

/**
 * Le cache des sons déjà écoutés ([CacheSons]) : un son revient sans réseau,
 * et la place prise ne dépasse jamais le plafond.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CacheSonsTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun fichier(dir: File, nom: String, octets: Int, date: Long) =
        File(dir, nom).apply { writeBytes(ByteArray(octets)); setLastModified(date) }

    @Test
    fun deuxAdressesDonnentDeuxNoms() {
        val mot = CacheSons.nom(FicheComplete.adresseSon("GENSCHTEG1"))
        val phrase = CacheSons.nom(FicheComplete.adresseSonExemple("2fc80317fab9d58144f8eb0ca5a9d587"))
        assertEquals("uploads_AAC_genschteg1_m4a", mot)
        assertEquals("uploads_examples_AAC_2f_2fc80317fab9d58144f8eb0ca5a9d587_m4a", phrase)
        assertNotEquals(mot, phrase)
        assertTrue(Regex("[A-Za-z0-9_]+").matches(phrase))
    }

    @Test
    fun elaguerGardeLesPlusRecents() {
        val dir = tmp.newFolder()
        val vieux = fichier(dir, "a", 400, 1_000_000L)
        val moyen = fichier(dir, "b", 400, 2_000_000L)
        val recent = fichier(dir, "c", 400, 3_000_000L)
        assertEquals(1, CacheSons.elaguer(dir, 1000))
        assertFalse(vieux.exists())
        assertTrue(moyen.exists())
        assertTrue(recent.exists())
        assertTrue(dir.listFiles()!!.sumOf { it.length() } <= 1000)
    }

    @Test
    fun elaguerNeSupprimeJamaisLeSonALire() {
        val dir = tmp.newFolder()
        val aLire = fichier(dir, "a", 600, 1_000_000L)
        val autre = fichier(dir, "b", 600, 2_000_000L)
        CacheSons.elaguer(dir, 1000, garder = aLire)
        assertTrue(aLire.exists())
        assertFalse(autre.exists())
    }

    @Test
    fun sousLePlafondRienNePart() {
        val dir = tmp.newFolder()
        repeat(5) { fichier(dir, "s$it", 100, 1_000_000L + it) }
        assertEquals(0, CacheSons.elaguer(dir, 1000))
        assertEquals(5, dir.listFiles()!!.size)
    }

    @Test
    fun leTresGrandCacheTientDansLePlafond() {
        val dir = tmp.newFolder()
        // 700 sons de 40 Ko : 28 Mo, au-dessus des 20 Mo.
        repeat(700) { fichier(dir, "s$it", 40 * 1024, 1_000_000L + it * 1000L) }
        CacheSons.elaguer(dir, CacheSons.PLAFOND)
        val reste = dir.listFiles()!!
        assertTrue(reste.sumOf { it.length() } <= CacheSons.PLAFOND)
        // Les plus récents restent.
        assertTrue(File(dir, "s699").exists())
        assertFalse(File(dir, "s0").exists())
    }

    @Test
    fun unSonDejaEcouteRevientEtRedevientRecent() {
        val ctx = RuntimeEnvironment.getApplication()
        val adresse = FicheComplete.adresseSonExemple("2fc80317fab9d58144f8eb0ca5a9d587")
        assertNull(CacheSons.present(ctx, adresse))
        assertFalse(CacheSons.connu(ctx, adresse))
        val dir = CacheSons.dossier(ctx).apply { mkdirs() }
        val f = fichier(dir, CacheSons.nom(adresse), 38_761, 1_000_000L)
        assertTrue(CacheSons.connu(ctx, adresse))
        assertNotNull(CacheSons.present(ctx, adresse))
        assertTrue(f.lastModified() > 1_000_000L)
    }
}
