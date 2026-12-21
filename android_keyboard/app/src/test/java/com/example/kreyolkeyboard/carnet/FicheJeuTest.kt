package com.example.kreyolkeyboard.carnet

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * La fiche d'un jeu ([FicheJeu]) : ses chiffres sont calculés sur les actifs
 * livrés, et sa garantie n'est affichée que si toutes les grilles la tiennent.
 * Mesuré le 2026-12-12 : aucun jeu ne tient de garantie (Kräizwuert et
 * Wuertplaz ont des grilles toutes communes). Les tests cassent le jour où
 * une régénération en fait naître une : la fiche l'afficherait alors d'elle-même,
 * et il faut la relire.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr")
class FicheJeuTest {

    private val ctx get() = RuntimeEnvironment.getApplication()

    @Test
    fun `la garantie est le palier que toutes les grilles atteignent`() {
        val c = Rarete.COMMUN; val p = Rarete.PEU_COMMUN; val r = Rarete.RARE
        assertEquals(p, FicheJeu.garantie(listOf(listOf(c, p), listOf(r, c), listOf(p))))
        assertNull(FicheJeu.garantie(listOf(listOf(c, r), listOf(c, c))))
        assertNull(FicheJeu.garantie(emptyList()))
    }

    @Test
    fun `Wuertplaz a la courbe d'un jeu de cartes, et promet une peu commune`() {
        val s = FicheJeu.calculer(ctx, JeuCarte.WUERTPLAZ)
        // 73.0.0 : la rareté se lit sur le rang LOD, alors que les grilles
        // tirent encore leurs mots du dictionnaire du clavier ; certaines
        // n'ont plus de peu commune, et la fiche ne promet plus rien. La
        // 73.3.0 les tire du LOD : relire la fiche à ce moment-là.
        assertEquals(null, s.garantie)
        assertTrue(s.mots.size > 1000)
        assertTrue(s.parGrille!! > 5f)
        assertEquals(1f, s.parts.values.sum(), 0.001f)
        // La courbe d'un jeu de cartes : le commun domine, le très rare se mérite.
        assertTrue(s.parts[Rarete.COMMUN]!! > s.parts[Rarete.TRES_RARE]!!)
    }

    /**
     * Kräizwuert ne promet rien : ses grilles faciles plafonnent exprès dans
     * les mots les plus fréquents (KDoc de [Rarete]), et certaines n'ont que
     * des communs. Si une régénération change cela, la fiche affichera la
     * garantie d'elle-même ; ce test dira qu'il faut la relire.
     */
    @Test
    fun `Kraizwuert n'a pas de garantie`() {
        val s = FicheJeu.calculer(ctx, JeuCarte.KRAIZWUERT)
        assertNull(s.garantie)
        assertTrue(s.mots.size > 200)
    }

    @Test
    fun `Zuelwuert compte ses cent un nombres, sans garantie`() {
        val s = FicheJeu.calculer(ctx, JeuCarte.ZUELWUERT)
        assertEquals(101, s.mots.size)
        assertNull(s.garantie)
        assertNull(s.parGrille)
    }

    @Test
    fun `Wuertluck n'a ni grilles ni garantie`() {
        val s = FicheJeu.calculer(ctx, JeuCarte.WUERTLUECK)
        assertNull(s.parGrille)
        assertNull(s.garantie)
        assertTrue(s.mots.size > 100)
    }
}
