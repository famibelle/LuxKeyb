package com.example.kreyolkeyboard.wordscramble

import android.content.Context
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.carnet.Essentiels
import com.example.kreyolkeyboard.carnet.Repartition
import com.example.kreyolkeyboard.carnet.Tranche
import com.example.kreyolkeyboard.carnet.Vivier
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty

/**
 * Modèles de données pour le jeu de mots mélangés
 */

data class ScrambledWord(
    val originalWord: String,
    val scrambledLetters: List<Char>,
    val currentAnswer: List<Char?>,
    val hintsUsed: Int = 0
)

data class WordScrambleGame(
    val words: List<String>,
    val currentWordIndex: Int = 0,
    val score: Int = 0,
    val timePerWord: Int = 30, // secondes
    val difficulty: ScrambleDifficulty = ScrambleDifficulty.NORMAL
)

enum class ScrambleDifficulty {
    EASY,    // 4-5 lettres, 45 secondes
    NORMAL,  // 5-7 lettres, 30 secondes
    HARD     // 7-10 lettres, 20 secondes
}

/**
 * Chargement des mots créoles depuis le dictionnaire
 */
object WordScrambleData {
    
    private var cachedWords: List<Vivier.Mot>? = null
    
    /**
     * Les mots du vivier du LOD (73.4.0) jouables à [difficulty], traduits
     * dans la langue de l'écran.
     *
     * Le mot est caché : sa traduction est l'indice qui rend la partie
     * jouable autrement qu'en essayant les permutations. Un mot sans glose ne
     * peut donc pas être proposé.
     *
     * Deux critères font la difficulté. La longueur, comme avant : plus de
     * lettres, plus de permutations. Les mots, depuis la 81.1.0, selon la
     * [Repartition] commune : surtout les manuels en Facile, jusqu'aux rares
     * en Difficile.
     */
    fun loadWords(
        context: Context,
        difficulty: ScrambleDifficulty,
        /** Les mots d'un thème à faire passer devant (chemin des niveaux), ou `null`. */
        theme: List<String>? = null
    ): List<String> {
        val mots = cachedWords ?: Vivier.mots(context).filter { admis(it) }.also {
            if (it.isNotEmpty()) cachedWords = it
        }
        if (mots.isEmpty()) {
            // Actif illisible : quelques mots plutôt qu'une partie vide.
            return listOf("Haus", "Kaffi", "Schoul", "Waasser", "kleng", "grouss", "spillen", "lafen")
        }
        // Un niveau à thème du chemin : jusqu'à cinq mots du thème d'abord.
        val duTheme = theme?.let { t ->
            TranslationDictionary.filtrerMotsTraduits(
                context, t.filter { !Essentiels.estExpression(it) && isValidForDifficulty(it, difficulty) }
            ).shuffled().take(com.example.kreyolkeyboard.chemin.Chemin.DANS_LA_MANCHE)
        }.orEmpty()
        val traduits = TranslationDictionary.filtrerMotsTraduits(
            context, mots.map { it.forme }.filter { isValidForDifficulty(it, difficulty) && it !in duTheme }
        ).toHashSet()
        // Les essentiels qui manquent au carnet passent devant : une
        // expression (c'est le seul jeu qui les donne) et deux mots au plus,
        // chacun à une place de sa tranche ([Repartition.tirer]).
        val manquants = if (duTheme.isNotEmpty()) emptyList()
        else Essentiels.manquants(context).filter { Essentiels.pourWuertmix(it, difficulty.ordinal) }
        val prioritaires = manquants.filter { Essentiels.estExpression(it) }.take(1) +
            manquants.filterNot { Essentiels.estExpression(it) }.take(2)
        val reste = Repartition.tirer(
            CrosswordDifficulty.values()[difficulty.ordinal], MOTS - duTheme.size,
            mots.filter { it.forme in traduits }, prioritaires.shuffled()
        )
        return (duTheme + reste).shuffled()
    }

    /** Un mot du vivier entre-t-il dans Wuertmix ? Un très rare ne se reconnaît pas dans le désordre de ses lettres. */
    private fun admis(m: Vivier.Mot) = Tranche.de(m) != Tranche.TRES_RARE

    /** Les mots d'une manche. */
    private const val MOTS = 10

    private fun isValidForDifficulty(word: String, difficulty: ScrambleDifficulty): Boolean {
        return when (difficulty) {
            ScrambleDifficulty.EASY -> word.length in 4..5
            ScrambleDifficulty.NORMAL -> word.length in 5..7
            ScrambleDifficulty.HARD -> word.length in 7..10
        }
    }
    
    fun getTimeForDifficulty(difficulty: ScrambleDifficulty): Int {
        return when (difficulty) {
            ScrambleDifficulty.EASY -> 45
            ScrambleDifficulty.NORMAL -> 30
            ScrambleDifficulty.HARD -> 20
        }
    }
    
    /**
     * Mélange les lettres d'un mot
     */
    fun scrambleWord(word: String): List<Char> {
        var scrambled = word.toList().shuffled()
        // S'assurer que le mot mélangé est différent de l'original
        var attempts = 0
        while (scrambled.joinToString("") == word && attempts < 10) {
            scrambled = word.toList().shuffled()
            attempts++
        }
        return scrambled
    }
}
