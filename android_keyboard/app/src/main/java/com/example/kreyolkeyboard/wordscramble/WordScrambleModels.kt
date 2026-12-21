package com.example.kreyolkeyboard.wordscramble

import android.content.Context
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.carnet.Essentiels
import com.example.kreyolkeyboard.carnet.Vivier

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
    
    private var cachedWords: List<String>? = null
    
    /**
     * Les mots du vivier du LOD (73.4.0) jouables à [difficulty], traduits
     * dans la langue de l'écran.
     *
     * Le mot est caché : sa traduction est l'indice qui rend la partie
     * jouable autrement qu'en essayant les permutations. Un mot sans glose ne
     * peut donc pas être proposé.
     *
     * Deux critères font la difficulté. La longueur, comme avant : plus de
     * lettres, plus de permutations. Le rang du LOD, comme Kräizwuert : en
     * Facile les mots des manuels A1 et A2, en Normal les mots communs (les
     * 3 000 premiers), en Difficile jusqu'aux rares (9 000). Un mot très rare
     * ne se reconnaît pas dans le désordre de ses lettres.
     */
    fun loadWords(
        context: Context,
        difficulty: ScrambleDifficulty,
        /** Les mots d'un thème à faire passer devant (chemin des niveaux), ou `null`. */
        theme: List<String>? = null
    ): List<String> {
        val mots = cachedWords ?: Vivier.mots(context).filter { admis(it) }.map { it.forme }.also {
            if (it.isNotEmpty()) cachedWords = it
        }
        if (mots.isEmpty()) {
            // Actif illisible : quelques mots plutôt qu'une partie vide.
            return listOf("Haus", "Kaffi", "Schoul", "Waasser", "kleng", "grouss", "spillen", "lafen")
        }
        val duNiveau = niveaux(context)
        return pickPlayable(context, mots.filter { duNiveau[it]?.let { n -> n <= difficulty.ordinal } == true }, difficulty, theme)
    }

    /** Un mot du vivier entre-t-il dans un des trois niveaux de Wuertmix ? */
    private fun admis(m: Vivier.Mot) = m.niveau <= 1 || m.rang < SEUIL_DIFFICILE

    /**
     * Le plus facile des niveaux où un mot du vivier peut sortir, par son rang
     * (0 Facile, 1 Normal, 2 Difficile). La longueur se vérifie à part.
     */
    private fun niveaux(context: Context): Map<String, Int> =
        niveauxEnCache ?: Vivier.mots(context).filter { admis(it) }.associate { m ->
            m.forme to when {
                m.niveau <= 1 -> 0
                m.rang < SEUIL_NORMAL -> 1
                else -> 2
            }
        }.also { niveauxEnCache = it }

    private var niveauxEnCache: Map<String, Int>? = null
    private const val SEUIL_NORMAL = 3000
    private const val SEUIL_DIFFICILE = 9000

    /**
     * Dix mots de la bonne longueur et traduits. Le repli de
     * [TranslationDictionary.filtrerMotsTraduits] garde le jeu jouable si la
     * table des gloses manque : la partie se joue alors sans indice.
     */
    private fun pickPlayable(
        context: Context,
        words: List<String>,
        difficulty: ScrambleDifficulty,
        theme: List<String>? = null
    ): List<String> {
        // Un niveau à thème du chemin : jusqu'à cinq mots du thème d'abord.
        val duTheme = theme?.let { t ->
            TranslationDictionary.filtrerMotsTraduits(
                context, t.filter { !Essentiels.estExpression(it) && isValidForDifficulty(it, difficulty) }
            ).shuffled().take(com.example.kreyolkeyboard.chemin.Chemin.DANS_LA_MANCHE)
        }.orEmpty()
        if (duTheme.isNotEmpty()) {
            val reste = TranslationDictionary.filtrerMotsTraduits(context, filterByDifficulty(words, difficulty))
                .filterNot { it in duTheme }.shuffled().take(10 - duTheme.size)
            return (duTheme + reste).shuffled()
        }
        val candidates = filterByDifficulty(words, difficulty)
        // Les essentiels qui manquent au carnet passent devant : une
        // expression (c'est le seul jeu qui les donne) et deux mots au plus.
        val manquants = Essentiels.manquants(context).filter { Essentiels.pourWuertmix(it, difficulty.ordinal) }
        val prioritaires = manquants.filter { Essentiels.estExpression(it) }.take(1) +
            manquants.filterNot { Essentiels.estExpression(it) }.take(2)
        val reste = TranslationDictionary.filtrerMotsTraduits(context, candidates)
            .filterNot { it in prioritaires }
            .shuffled()
            .take(10 - prioritaires.size)
        return (prioritaires + reste).shuffled()
    }
    
    private fun isValidForDifficulty(word: String, difficulty: ScrambleDifficulty): Boolean {
        return when (difficulty) {
            ScrambleDifficulty.EASY -> word.length in 4..5
            ScrambleDifficulty.NORMAL -> word.length in 5..7
            ScrambleDifficulty.HARD -> word.length in 7..10
        }
    }
    
    private fun filterByDifficulty(words: List<String>, difficulty: ScrambleDifficulty): List<String> {
        return words.filter { isValidForDifficulty(it, difficulty) }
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
