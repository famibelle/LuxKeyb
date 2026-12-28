package com.example.kreyolkeyboard.wordsearch

import android.content.Context
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.carnet.Vivier

/**
 * Classes de données pour le système de mots mêlés
 */

data class WordSearchPuzzle(
    val theme: String,
    val grid: Array<CharArray>,
    val words: List<WordSearchWord>,
    val gridSize: Int,
    val difficulty: WordSearchDifficulty
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as WordSearchPuzzle

        if (theme != other.theme) return false
        if (!grid.contentDeepEquals(other.grid)) return false
        if (words != other.words) return false
        if (gridSize != other.gridSize) return false
        if (difficulty != other.difficulty) return false

        return true
    }

    override fun hashCode(): Int {
        var result = theme.hashCode()
        result = 31 * result + grid.contentDeepHashCode()
        result = 31 * result + words.hashCode()
        result = 31 * result + gridSize
        result = 31 * result + difficulty.hashCode()
        return result
    }
}

/**
 * Un mot posé dans la grille.
 *
 * [word] est la graphie de la grille, donc **en capitales** : c'est elle qu'on
 * compare au tracé du joueur. [canonical] garde la forme du dictionnaire, avec
 * ses minuscules et sa majuscule de substantif — c'est elle qui sert à
 * traduire le mot et à en faire une carte du carnet, les deux tables du LOD
 * étant indexées sur la graphie réelle et non sur son cri.
 */
data class WordSearchWord(
    val word: String,
    val canonical: String = word,
    val startRow: Int,
    val startCol: Int,
    val direction: WordDirection,
    var isFound: Boolean = false
) {
    /** Les cases du mot dans une grille de côté [cote], de la première lettre à la dernière. */
    fun cases(cote: Int): List<Int> {
        val (dl, dc) = when (direction) {
            WordDirection.HORIZONTAL -> 0 to 1
            WordDirection.VERTICAL -> 1 to 0
            WordDirection.DIAGONAL_DOWN_RIGHT -> 1 to 1
            WordDirection.DIAGONAL_DOWN_LEFT -> 1 to -1
            WordDirection.HORIZONTAL_REVERSE -> 0 to -1
            WordDirection.VERTICAL_REVERSE -> -1 to 0
            WordDirection.DIAGONAL_UP_RIGHT -> -1 to 1
            WordDirection.DIAGONAL_UP_LEFT -> -1 to -1
        }
        return word.indices.map { (startRow + dl * it) * cote + startCol + dc * it }
    }
}

enum class WordDirection {
    HORIZONTAL,
    VERTICAL,
    DIAGONAL_DOWN_RIGHT,
    DIAGONAL_DOWN_LEFT,
    HORIZONTAL_REVERSE,
    VERTICAL_REVERSE,
    DIAGONAL_UP_RIGHT,
    DIAGONAL_UP_LEFT
}

/**
 * Les trois niveaux (81.1.0) : le côté de la grille, le nombre de mots et leurs
 * directions. Neuf cases au plus : à dix, une case ferait moins de 27 dp sur un
 * petit téléphone, trop peu pour un doigt.
 */
enum class WordSearchDifficulty(val cote: Int, val mots: Int, val directions: List<WordDirection>) {
    EASY(6, 4, listOf(WordDirection.HORIZONTAL, WordDirection.VERTICAL)),
    NORMAL(8, 5, EASY.directions + listOf(WordDirection.DIAGONAL_DOWN_RIGHT, WordDirection.DIAGONAL_DOWN_LEFT)),
    HARD(9, 7, NORMAL.directions + listOf(WordDirection.HORIZONTAL_REVERSE, WordDirection.VERTICAL_REVERSE))
}

/**
 * Les mots de Wuertsich, pris dans le vivier du LOD (73.1.0).
 */
object WordSearchThemes {

    /**
     * Les mots du vivier ([com.example.kreyolkeyboard.carnet.Vivier]) de 3 à
     * 8 lettres dont on connaît la traduction dans la langue de l'écran.
     *
     * Jusqu'à la 73.0.0, Wuertsich tirait dans tout le dictionnaire du
     * clavier : 79 % de ses formes sont au-delà du rang 9 000, et la grille
     * cachait surtout des noms de lieux, des formes conjuguées rares et des
     * mots que personne n'apprend. Le vivier ne garde que des noms, verbes,
     * adjectifs et adverbes du LOD, glosés et illustrés d'un exemple. Depuis
     * la 81.1.0, [WordSearchGenerator] y tire selon le niveau
     * ([com.example.kreyolkeyboard.carnet.Repartition]).
     *
     * Le filtre par la traduction n'est pas cosmétique : la grille affiche la
     * glose à côté de chaque mot à trouver, et un mot sans glose y laisserait
     * un trou.
     */
    fun getThemeWords(theme: String, context: Context): List<String> {
        val mots = Vivier.formes(context).filter { it.length in 3..8 }
        if (mots.isEmpty()) {
            // Actif illisible : quelques mots plutôt qu'une grille vide.
            return listOf("Haus", "Kaffi", "Schoul", "Waasser", "kleng", "grouss", "spillen", "lafen")
        }
        return TranslationDictionary.filtrerMotsTraduits(context, mots).shuffled()
    }
}
