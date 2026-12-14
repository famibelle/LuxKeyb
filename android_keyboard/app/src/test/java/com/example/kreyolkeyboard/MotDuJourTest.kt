package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.gamification.MotDuJour
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Le tirage du mot du jour.
 *
 * Ce qu'il faut tenir : il ne propose jamais un mot déjà écrit, il n'ouvre la
 * bande suivante qu'une fois la précédente épuisée, et il rend le même mot
 * toute la journée. Un tirage qui repartirait dans tout le dictionnaire
 * redonnerait les 79 % de formes au-delà du rang 9 000, c'est-à-dire des mots
 * que personne ne peut écrire dans un message.
 */
class MotDuJourTest {

    /** Autant de formes que la dernière bande en demande, par rang croissant. */
    private val formes = List(MotDuJour.BANDES.last()) { "Mot$it" }

    private val toutProposable: (String) -> Boolean = { true }

    private fun rang(mot: String) = mot.removePrefix("Mot").toInt()

    @Test
    fun `sans rien d'ecrit, le mot vient des communes`() {
        val mot = MotDuJour.choisir(formes, emptySet(), toutProposable, 1234)
        assertNotNull(mot)
        assertTrue("rang ${rang(mot!!)}", rang(mot) < MotDuJour.BANDES[0])
    }

    @Test
    fun `les communes ecrites, la bande suivante s'ouvre`() {
        val ecrits = (0 until MotDuJour.BANDES[0]).mapTo(HashSet()) { "mot$it" }
        val mot = MotDuJour.choisir(formes, ecrits, toutProposable, 1234)!!
        assertTrue("rang ${rang(mot)}", rang(mot) in MotDuJour.BANDES[0] until MotDuJour.BANDES[1])
    }

    @Test
    fun `deux bandes ecrites, on passe aux rares`() {
        val ecrits = (0 until MotDuJour.BANDES[1]).mapTo(HashSet()) { "mot$it" }
        val mot = MotDuJour.choisir(formes, ecrits, toutProposable, 1234)!!
        assertTrue("rang ${rang(mot)}", rang(mot) in MotDuJour.BANDES[1] until MotDuJour.BANDES[2])
    }

    @Test
    fun `tout ecrit, plus rien a proposer`() {
        val ecrits = formes.mapTo(HashSet()) { it.lowercase() }
        assertNull(MotDuJour.choisir(formes, ecrits, toutProposable, 1234))
    }

    @Test
    fun `la casse du mot ecrit ne le sauve pas`() {
        // Les clés du fichier d'usage sont en minuscules, les formes du
        // dictionnaire portent leur majuscule : la comparaison doit plier.
        val ecrits = (0 until MotDuJour.BANDES[0]).mapTo(HashSet()) { "mot$it" }
        val mot = MotDuJour.choisir(formes, ecrits, toutProposable, 7)!!
        assertTrue(mot.lowercase() !in ecrits)
    }

    @Test
    fun `un mot que l'appli ne propose pas n'est jamais tire`() {
        // estProposable écarte les gloses inutiles, les noms propres et les
        // mots mis à l'écart : ici, tout sauf une seule forme.
        val elu = formes[42]
        val mot = MotDuJour.choisir(formes, emptySet(), { it == elu }, 99)
        assertEquals(elu, mot)
    }

    @Test
    fun `rien de proposable, rien de tire`() {
        assertNull(MotDuJour.choisir(formes, emptySet(), { false }, 1234))
    }

    @Test
    fun `la meme graine rend le meme mot`() {
        val graine = "2026-12-14".hashCode().toLong()
        assertEquals(
            MotDuJour.choisir(formes, emptySet(), toutProposable, graine),
            MotDuJour.choisir(formes, emptySet(), toutProposable, graine)
        )
    }

    @Test
    fun `deux jours de suite ne donnent pas le meme mot`() {
        val hier = MotDuJour.choisir(formes, emptySet(), toutProposable, "2026-12-13".hashCode().toLong())
        val aujourdhui = MotDuJour.choisir(formes, emptySet(), toutProposable, "2026-12-14".hashCode().toLong())
        assertTrue(hier != aujourdhui)
    }

    @Test
    fun `un dictionnaire illisible ne fait pas tomber le tirage`() {
        assertNull(MotDuJour.choisir(emptyList(), emptySet(), toutProposable, 1234))
    }

    @Test
    fun `les bandes sont celles de la rarete du carnet`() {
        // Une deuxième hiérarchie de fréquence se contredirait avec celle des
        // cartes : voir Rarete.SEUIL_COMMUN et les suivants.
        assertEquals(listOf(3000, 6500, 9000), MotDuJour.BANDES.toList())
    }

    @Test
    fun `une pochette non ouverte attend, meme plusieurs jours`() {
        // Règle de l'Adventskalenner : une case oubliée attend, rien ne se
        // perd, aucun jour de suite n'est compté.
        assertTrue(MotDuJour.faudraTirer(null, "2026-12-14", false))
        assertTrue(
            "ouverte hier : le jour fait avancer le mot",
            MotDuJour.faudraTirer("2026-12-13", "2026-12-14", true)
        )
        assertTrue(
            "non ouverte depuis une semaine : elle attend encore",
            !MotDuJour.faudraTirer("2026-12-07", "2026-12-14", false)
        )
        assertTrue(
            "ouverte aujourd'hui : pas de deuxième pochette dans la journée",
            !MotDuJour.faudraTirer("2026-12-14", "2026-12-14", true)
        )
    }
}
