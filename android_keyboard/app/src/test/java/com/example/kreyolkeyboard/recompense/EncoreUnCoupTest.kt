package com.example.kreyolkeyboard.recompense

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EncoreUnCoupTest {

    private val gloses = mapOf("Hond" to "chien", "Kaz" to "chat", "Haus" to "maison, bâtiment", "Bam" to "")

    @Test
    fun `offert une seule fois, et seulement apres une question manquee`() {
        assertTrue(EncoreUnCoup.offert(manquees = 1, dejaJoue = false))
        assertFalse(EncoreUnCoup.offert(manquees = 0, dejaJoue = false))
        assertFalse(EncoreUnCoup.offert(manquees = 2, dejaJoue = true))
    }

    @Test
    fun `le mot a revoir passe avant le reste du carnet`() {
        assertEquals("Kaz", EncoreUnCoup.motARevoir(listOf("Kaz"), listOf("Hond", "Kaz"), emptySet()) { gloses[it] })
        assertEquals("Hond", EncoreUnCoup.motARevoir(emptyList(), listOf("Hond", "Kaz"), emptySet()) { gloses[it] })
    }

    @Test
    fun `ni mot de la manche ni mot sans glose`() {
        assertEquals("Haus", EncoreUnCoup.motARevoir(listOf("Bam", "Hond"), listOf("Haus"), setOf("Hond")) { gloses[it] })
        assertNull(EncoreUnCoup.motARevoir(listOf("Bam"), listOf("Mond"), emptySet()) { gloses[it] })
    }

    @Test
    fun `le sens propose est le premier`() {
        assertEquals("maison", EncoreUnCoup.sens("maison, bâtiment"))
        assertEquals("taux (d'intérêt)", EncoreUnCoup.sens("taux (d'intérêt), taux"))
    }

    @Test
    fun `quatre sens differents dont le juste`() {
        val p = EncoreUnCoup.propositions("chien", listOf("chat", "Chien", "chat", "maison", "vie", "eau"), Random(1))
        assertEquals(4, p.size)
        assertTrue("chien" in p)
        assertEquals(4, p.map { it.lowercase() }.toSet().size)
    }

    @Test
    fun `trop peu de leurres donne moins de quatre sens`() {
        assertEquals(2, EncoreUnCoup.propositions("chien", listOf("chat", "chien"), Random(1)).size)
    }
}
