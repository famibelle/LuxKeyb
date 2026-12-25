package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.magazine.Magazine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Le choix du numéro que la carte de l'accueil met en avant, et l'avancée de
 * lecture qu'elle dessine.
 *
 * Ce choix n'a pas d'équivalent dans un magazine ordinaire : nous publions
 * quatre séries en parallèle (enfants, A1, A2, B1), donc « le dernier paru »
 * ne désigne rien. La règle se juge ici, hors téléphone, parce qu'à l'écran
 * une erreur ne se voit pas : la carte montre un numéro, il est simplement
 * mauvais, et c'est celui des enfants qu'un lecteur B1 verrait tous les jours.
 */
class MagazineAccueilTest {

    private fun n(id: String, niveau: String, pages: Int = 16) =
        Magazine.Numero(id, niveau, "Titre de $id", "n° 1", "", pages, 1_000_000)

    private val tous = listOf(
        n("n01", "Enfants"), n("a1-n01", "A1"), n("a2-n01", "A2"), n("b1-n01", "B1")
    )

    @Test
    fun sansRienDeLuLeNiveauDeDepartEstPropose() {
        assertEquals("a1-n01", Magazine.misEnAvant(tous, null, emptySet())?.id)
    }

    @Test
    fun unLecteurResteDansSaSerie() {
        // Le B1 lu et fini : on ne lui propose pas les enfants pour autant.
        val n = Magazine.misEnAvant(tous, "b1-n01", setOf("b1-n01"))
        assertEquals("B1", n?.niveau)
    }

    @Test
    fun laSuiteDeSaSeriePasseAvantLeNumeroDejaLu() {
        val avecSuite = tous + n("a2-n02", "A2")
        val n = Magazine.misEnAvant(avecSuite, "a2-n01", setOf("a2-n01"))
        assertEquals("a2-n02", n?.id)
    }

    @Test
    fun sansNiveauDeDepartLePremierDeLaListe() {
        val sansA1 = tous.filter { it.niveau != Magazine.NIVEAU_DEPART }
        assertEquals("n01", Magazine.misEnAvant(sansA1, null, emptySet())?.id)
    }

    @Test
    fun aucunNumeroAucuneCarte() {
        assertNull(Magazine.misEnAvant(emptyList(), null, emptySet()))
    }

    @Test
    fun laPageSeCompteCommeOnLaLit() {
        // Le lecteur retient un index ; la carte annonce une page.
        val lecture = Magazine.Lecture(tous[1], 6)
        assertEquals(7, lecture.pageLue())
        assertTrue(!lecture.finie())
        assertEquals(0.4f, lecture.avance(), 0.01f)
    }

    @Test
    fun unNumeroLuJusquAuBoutNeSeReprendPlus() {
        val lecture = Magazine.Lecture(tous[1], 15)
        assertTrue(lecture.finie())
        assertEquals(1f, lecture.avance(), 0.001f)
    }
}
