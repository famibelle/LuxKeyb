package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Essentiels
import com.example.kreyolkeyboard.carnet.Vivier
import com.example.kreyolkeyboard.wordsearch.WordSearchGenerator
import com.example.kreyolkeyboard.wordsearch.WordSearchThemes
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Wuertsich tire ses mots dans le vivier du LOD (73.1.0), après les
 * essentiels qui manquent au carnet, et plus dans le
 * dictionnaire du clavier : pas de nom de lieu, pas de forme conjuguée rare,
 * et une grille qui cache des mots qu'on apprend.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr")
class WuertsichVivierTest {

    private val ctx get() = RuntimeEnvironment.getApplication()

    @Test
    fun lesMotsAChercherViennentDuVivier() {
        val vivier = Vivier.formes(ctx).toHashSet()
        val mots = WordSearchThemes.getThemeWords("", ctx)
        assertTrue("trop peu de mots pour Wuertsich : ${mots.size}", mots.size >= 3000)
        val etrangers = mots.filterNot { it in vivier }
        assertTrue("hors du vivier : ${etrangers.take(10)}", etrangers.isEmpty())
        assertTrue(mots.all { it.length in 3..8 })
        // Ce qui sortait du dictionnaire du clavier et n'a rien à faire dans
        // un jeu de vocabulaire.
        listOf("Esch", "RTL", "Bettel").forEach { assertTrue("$it ne doit plus sortir", it !in mots) }
    }

    @Test
    fun uneGrilleNeCacheQueDesMotsDuVivier() {
        // Les essentiels du propriétaire passent devant : ils ont leur propre
        // liste (« wat », « Moien ») et n'ont pas à être dans le vivier.
        val vivier = (Vivier.formes(ctx) + Essentiels.manquants(ctx)).mapTo(HashSet()) { it.lowercase() }
        repeat(20) {
            val grille = WordSearchGenerator.generatePuzzle(ctx, "")
            val etrangers = grille.words.map { it.canonical }.filterNot { it.lowercase() in vivier }
            assertTrue("hors du vivier : $etrangers", etrangers.isEmpty())
        }
    }
}
