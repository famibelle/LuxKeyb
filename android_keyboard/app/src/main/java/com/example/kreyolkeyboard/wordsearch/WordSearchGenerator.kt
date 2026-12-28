package com.example.kreyolkeyboard.wordsearch

import android.content.Context
import com.example.kreyolkeyboard.carnet.Essentiels
import com.example.kreyolkeyboard.carnet.Repartition
import com.example.kreyolkeyboard.carnet.Vivier
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import kotlin.random.Random

/**
 * Générateur de grilles de mots mêlés créoles
 */
object WordSearchGenerator {
    
    private val random = Random.Default
    // Les mots sont posés en majuscules dans la grille : les diacritiques
    // luxembourgeoises doivent donc figurer aussi dans les lettres de
    // remplissage, sinon un Ä ou un Ë isolé désignerait à coup sûr un mot à
    // trouver.
    private val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZÄËÉÖÜ"
    
    fun generatePuzzle(
        context: Context,
        theme: String,
        difficulty: WordSearchDifficulty = WordSearchDifficulty.NORMAL
    ): WordSearchPuzzle {
        val cote = difficulty.cote
        // Un mot n'occupe jamais toute une ligne.
        val traduits = WordSearchThemes.getThemeWords(theme, context).filter { it.length < cote }.toHashSet()
        val candidats = Vivier.mots(context).filter { it.forme in traduits }
        // Les essentiels qui manquent au carnet d'abord : deux au plus, pour
        // que la grille reste une partie et non une leçon. Voir [Essentiels].
        val prioritaires = Essentiels.manquantsPour(context, 2) { it.length < cote && Essentiels.pourWuertsich(it) }
        val mots = Repartition.tirer(
            CrosswordDifficulty.values()[difficulty.ordinal], difficulty.mots, candidats, prioritaires, random
        ).ifEmpty { traduits.shuffled(random).take(difficulty.mots) }

        // Les mots longs se posent d'abord, et une grille où l'un d'eux n'a
        // pas trouvé sa place se recommence.
        var grid: Array<CharArray>
        var places: List<WordSearchWord>
        var essais = 0
        do {
            grid = Array(cote) { CharArray(cote) { ' ' } }
            places = placeWordsInGrid(grid, mots.sortedByDescending { it.length }, difficulty)
        } while (places.size < mots.size && ++essais < 20)
        // La liste garde l'ordre du tirage, pas celui des longueurs.
        places = places.sortedBy { mots.indexOf(it.canonical) }

        fillEmptySpaces(grid)

        return WordSearchPuzzle(
            theme = theme,
            grid = grid,
            words = places,
            gridSize = cote,
            difficulty = difficulty
        )
    }

    private fun placeWordsInGrid(
        grid: Array<CharArray>, 
        words: List<String>, 
        difficulty: WordSearchDifficulty
    ): List<WordSearchWord> {
        
        val placedWords = mutableListOf<WordSearchWord>()
        val gridSize = grid.size
        
        // Déterminer les directions possibles selon la difficulté
        val allowedDirections = difficulty.directions
        
        for (word in words) {
            var placed = false
            var attempts = 0
            val maxAttempts = 100
            
            while (!placed && attempts < maxAttempts) {
                val direction = allowedDirections.random(random)
                val position = generateRandomPosition(gridSize, word.length, direction)
                
                if (canPlaceWord(grid, word, position.first, position.second, direction)) {
                    placeWord(grid, word, position.first, position.second, direction)
                    placedWords.add(WordSearchWord(
                        word = word.uppercase(),
                        canonical = word,
                        startRow = position.first,
                        startCol = position.second,
                        direction = direction
                    ))
                    placed = true
                }
                attempts++
            }
        }
        
        return placedWords
    }
    
    private fun generateRandomPosition(
        gridSize: Int, 
        wordLength: Int, 
        direction: WordDirection
    ): Pair<Int, Int> {
        
        return when (direction) {
            WordDirection.HORIZONTAL, WordDirection.HORIZONTAL_REVERSE -> {
                Pair(
                    random.nextInt(gridSize),
                    random.nextInt(gridSize - wordLength + 1)
                )
            }
            WordDirection.VERTICAL, WordDirection.VERTICAL_REVERSE -> {
                Pair(
                    random.nextInt(gridSize - wordLength + 1),
                    random.nextInt(gridSize)
                )
            }
            WordDirection.DIAGONAL_DOWN_RIGHT, WordDirection.DIAGONAL_UP_LEFT -> {
                Pair(
                    random.nextInt(gridSize - wordLength + 1),
                    random.nextInt(gridSize - wordLength + 1)
                )
            }
            WordDirection.DIAGONAL_DOWN_LEFT, WordDirection.DIAGONAL_UP_RIGHT -> {
                Pair(
                    random.nextInt(gridSize - wordLength + 1),
                    random.nextInt(wordLength - 1, gridSize)
                )
            }
        }
    }
    
    private fun canPlaceWord(
        grid: Array<CharArray>, 
        word: String, 
        startRow: Int, 
        startCol: Int, 
        direction: WordDirection
    ): Boolean {
        
        val deltas = getDirectionDeltas(direction)
        val deltaRow = deltas.first
        val deltaCol = deltas.second
        
        for (i in word.indices) {
            val row = startRow + i * deltaRow
            val col = startCol + i * deltaCol
            
            // Vérifier les limites
            if (row < 0 || row >= grid.size || col < 0 || col >= grid[0].size) {
                return false
            }
            
            // Vérifier si la case est libre ou contient déjà la même lettre
            val currentChar = grid[row][col]
            val wordChar = word[i].uppercaseChar()
            
            if (currentChar != ' ' && currentChar != wordChar) {
                return false
            }
        }
        
        return true
    }
    
    private fun placeWord(
        grid: Array<CharArray>, 
        word: String, 
        startRow: Int, 
        startCol: Int, 
        direction: WordDirection
    ) {
        val deltas = getDirectionDeltas(direction)
        val deltaRow = deltas.first
        val deltaCol = deltas.second
        
        for (i in word.indices) {
            val row = startRow + i * deltaRow
            val col = startCol + i * deltaCol
            grid[row][col] = word[i].uppercaseChar()
        }
    }
    
    private fun getDirectionDeltas(direction: WordDirection): Pair<Int, Int> {
        return when (direction) {
            WordDirection.HORIZONTAL -> Pair(0, 1)
            WordDirection.VERTICAL -> Pair(1, 0)
            WordDirection.DIAGONAL_DOWN_RIGHT -> Pair(1, 1)
            WordDirection.DIAGONAL_DOWN_LEFT -> Pair(1, -1)
            WordDirection.HORIZONTAL_REVERSE -> Pair(0, -1)
            WordDirection.VERTICAL_REVERSE -> Pair(-1, 0)
            WordDirection.DIAGONAL_UP_RIGHT -> Pair(-1, 1)
            WordDirection.DIAGONAL_UP_LEFT -> Pair(-1, -1)
        }
    }
    
    private fun fillEmptySpaces(grid: Array<CharArray>) {
        for (i in grid.indices) {
            for (j in grid[i].indices) {
                if (grid[i][j] == ' ') {
                    grid[i][j] = ALPHABET.random(random)
                }
            }
        }
    }
}