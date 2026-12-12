package com.example.kreyolkeyboard.carnet

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * L'identité et les tables de flexion lues dans `luxemburgish_identite.json`
 * (généré par `Dictionnaires/generate_identite.py`), sur trois articles du LOD
 * vérifiés à la main sur lod.lu : un nom, un verbe, un adjectif.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class IdentiteMotTest {

    private val ctx get() = RuntimeEnvironment.getApplication()

    @Test
    fun `Haus a son pluriel, sa prononciation et ses traductions`() {
        val haus = IdentiteMot.lire(ctx, "HAUS1")!!
        assertEquals("Haiser", haus.pluriel)
        assertEquals("hæːʊs", haus.prononciation)
        assertEquals("house", haus.traductions["en"])
        assertEquals("casa", haus.traductions["pt"])
        assertNull(haus.verbe)
    }

    @Test
    fun `goen se conjugue, temps composés redéveloppés`() {
        val goen = IdentiteMot.lire(ctx, "GOEN1")!!.verbe!!
        assertEquals("sinn", goen.auxiliaire)
        val temps = goen.temps.associate { it.cle to it.formes }
        assertEquals(listOf("ginn", "gees", "geet", "ginn", "gitt", "ginn"), temps["pres"])
        assertEquals("ass gaangen / gaang", temps["pc"]!![2])
        assertEquals("géing", temps["cond"]!![0])
        assertEquals(listOf("géi!", "gitt!"), temps["imp"])
        assertEquals(listOf("pres", "prt", "pc", "pqp", "cond", "condp", "imp"), goen.temps.map { it.cle })
    }

    @Test
    fun `sans conditionnel simple, la périphrase avec géif`() {
        val reenen = IdentiteMot.lire(ctx, "REENEN1")!!.verbe!!
        val cond = reenen.temps.first { it.cle == "cond" }.formes
        assertEquals("géif / géing reenen", cond[2])
        assertTrue("seule la troisième personne", cond[0].isEmpty())
    }

    @Test
    fun `gënschteg a comparatif, superlatif et déclinaison`() {
        val a = IdentiteMot.lire(ctx, "GENSCHTEG1")!!.adjectif!!
        assertEquals("méi gënschteg", a.comparatif)
        assertEquals("am gënschtegsten", a.superlatif)
        assertEquals(listOf("m", "f", "ne", "p"), a.lignes.map { it.genre })
        assertEquals("gënschtegen", a.lignes.first().nominatif)
    }

    @Test
    fun `un identifiant inconnu ne casse rien`() {
        assertNull(IdentiteMot.lire(ctx, "N_EXISTE_PAS1"))
        assertNotNull(IdentiteMot.lire(ctx, "KAZ1"))
    }

    @Test
    fun `goen a ses synonymes et ses mots apparentes`() {
        val goen = IdentiteMot.lire(ctx, "GOEN1")!!
        assertTrue(goen.synonymes.toString(), "passen" in goen.synonymes)
        assertTrue(goen.apparentes.toString(), "agoen" in goen.apparentes)
        assertTrue(goen.synonymes.size <= 8 && goen.apparentes.size <= 8)
    }

    @Test
    fun `l'enregistrement d'un article se lit sur lod-lu`() {
        assertEquals("https://lod.lu/uploads/AAC/haus1.m4a", FicheComplete.adresseSon("HAUS1"))
    }
}
