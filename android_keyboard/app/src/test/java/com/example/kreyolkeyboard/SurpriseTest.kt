package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Surprise
import com.example.kreyolkeyboard.gamification.MotDuJour
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Le tirage de la carte de plus.
 *
 * Ce qu'il faut tenir : la cascade garde son ordre (le voisinage du mot
 * gagné, puis la case vide d'une page commencée, puis les bandes de
 * fréquence), une forme déjà au carnet n'est jamais tirée, et le dernier
 * recours reste **les bandes** et non le tas. Un tirage uniforme sur le
 * vivier rendrait quatre mots illisibles sur cinq.
 */
class SurpriseTest {

    /** Autant de formes que la dernière bande en demande, par rang croissant. */
    private val vivier = List(MotDuJour.BANDES.last()) { "Mot$it" }

    private val tout: (String) -> Boolean = { true }

    private fun tirer(
        voisins: List<String> = emptyList(),
        manquants: List<String> = emptyList(),
        possedees: Set<String> = emptySet(),
        proposable: (String) -> Boolean = tout,
        graine: Long = 7
    ) = Surprise.choisir(voisins, manquants, vivier, possedees, proposable, graine)

    @Test
    fun `le voisinage du mot gagne passe avant tout`() {
        assertEquals("Wunneng", tirer(voisins = listOf("Wunneng"), manquants = listOf("Mëllech")))
    }

    @Test
    fun `une page commencee passe avant les bandes`() {
        assertEquals("Mëllech", tirer(manquants = listOf("Mëllech")))
    }

    @Test
    fun `sans rien d'autre, la carte vient des communes`() {
        val mot = tirer()
        assertTrue("tirée hors de la première bande : $mot",
            mot!!.removePrefix("Mot").toInt() < MotDuJour.BANDES.first())
    }

    @Test
    fun `une forme deja au carnet n'est jamais tiree`() {
        // Le synonyme est possédé, la case vide aussi : la cascade descend
        // jusqu'aux bandes plutôt que de redonner une carte qu'on a.
        val mot = tirer(
            voisins = listOf("Wunneng"),
            manquants = listOf("Mëllech"),
            possedees = setOf("wunneng", "mëllech")
        )
        assertTrue(mot!!.startsWith("Mot"))
    }

    @Test
    fun `la casse ne fait pas passer un mot possede`() {
        // Le carnet est comparé en minuscules, comme les clés du fichier
        // d'usage : « Haus » possédé ne doit pas revenir par « haus ».
        assertEquals(null, Surprise.choisir(
            voisins = listOf("Haus"),
            manquants = emptyList(),
            vivier = emptyList(),
            possedees = setOf("haus"),
            proposable = tout,
            graine = 7
        ))
    }

    @Test
    fun `une locution ne fait pas une carte`() {
        // Les onze expressions des essentiels n'ont ni rang ni fiche : la
        // carte les afficherait « très rare » faute de les trouver.
        assertEquals(null, Surprise.choisir(
            voisins = listOf("Wéi geet et?"),
            manquants = listOf("gudden Owend"),
            vivier = emptyList(),
            possedees = emptySet(),
            proposable = tout,
            graine = 7
        ))
    }

    @Test
    fun `un mot ecarte n'est jamais tire`() {
        val mot = tirer(voisins = listOf("Kierch"), proposable = { it != "Kierch" })
        assertTrue(mot!!.startsWith("Mot"))
    }

    @Test
    fun `rien a donner rend null`() {
        assertNull(Surprise.choisir(
            voisins = emptyList(),
            manquants = emptyList(),
            vivier = emptyList(),
            possedees = emptySet(),
            proposable = tout,
            graine = 7
        ))
    }

    @Test
    fun `la meme graine rend la meme carte`() {
        val voisins = listOf("Wunneng", "Haus", "Duerf", "Stad")
        assertEquals(tirer(voisins = voisins, graine = 42), tirer(voisins = voisins, graine = 42))
    }
}
