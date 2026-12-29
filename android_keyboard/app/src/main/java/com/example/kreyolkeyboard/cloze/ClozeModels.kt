package com.example.kreyolkeyboard.cloze

import com.example.kreyolkeyboard.R
import androidx.annotation.StringRes
import android.content.Context
import android.util.Log
import com.example.kreyolkeyboard.MotsEcartes
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Modèles de données pour le jeu « Wuertlück » : un exemple du LOD dont un
 * mot a été retiré, et quatre propositions.
 *
 * L'actif `luxemburgish_cloze.json` est produit par
 * `Dictionnaires/generate_cloze.py` (depuis la 73.6.0) : le mot masqué est le
 * mot de l'article, et les leurres des mots du vivier de même nature et de
 * même genre. Rien n'est recalculé ici : ce fichier ne fait que lire, tirer au
 * sort et mélanger.
 */

enum class ClozeDifficulty(val level: Int, @StringRes val label: Int) {
    FACILE(1, R.string.niveau_facile),
    NORMALE(2, R.string.niveau_normal),
    DIFFICILE(3, R.string.niveau_difficile);

    companion object {
        fun fromLevel(level: Int): ClozeDifficulty =
            values().firstOrNull { it.level == level } ?: NORMALE
    }
}

/**
 * Une question. `sentence` porte le marqueur [ClozeData.MARKER] à l'emplacement
 * du trou ; `options` contient la réponse et ses trois leurres, déjà mélangés.
 */
data class ClozeQuestion(
    val sentence: String,
    val answer: String,
    val options: List<String>,
    val difficulty: ClozeDifficulty,
    val source: String,
    /** La phrase entière traduite par le ZLS, par langue (« fr », « de », « en »). */
    val traductions: Map<String, String> = emptyMap(),
    /** L'identifiant de l'enregistrement de la phrase sur lod.lu, ou `null` (3 phrases sur 1 600). */
    val son: String? = null
) {
    /** Texte avant le trou, tel qu'il doit être affiché. */
    val before: String get() = sentence.substringBefore(ClozeData.MARKER)

    /** Texte après le trou. */
    val after: String get() = sentence.substringAfter(ClozeData.MARKER)

    /** La phrase telle que son auteur l'a écrite, trou comblé. */
    val completed: String get() = sentence.replace(ClozeData.MARKER, answer)

    /** La langue où la phrase se montre traduite : [voulue], sinon le français, ou `null`. */
    fun langueDeTraduction(voulue: String): String? =
        listOf(voulue, "fr").firstOrNull { !traductions[it].isNullOrBlank() }
}

object ClozeData {

    /** Marqueur du trou dans les phrases livrées. Même valeur côté Python. */
    const val MARKER = "___"

    /** Nombre de questions d'une manche. */
    const val QUESTIONS_PER_ROUND = 10

    private const val ASSET = "luxemburgish_cloze.json"
    private const val TAG = "ClozeData"

    private var cachedQuestions: List<ClozeQuestion>? = null
    private var cachedAttribution: String? = null

    /**
     * Charge et met en cache toutes les questions livrées.
     *
     * Aucun repli sur un jeu de secours codé en dur, contrairement aux autres
     * jeux : dix phrases écrites à la main donneraient une partie jouable, donc
     * un actif manquant passerait inaperçu jusqu'en production. Ici la liste
     * revient vide et l'écran le dit.
     */
    fun loadQuestions(context: Context): List<ClozeQuestion> {
        cachedQuestions?.let { return it }

        val questions = try {
            val contenu = BufferedReader(
                InputStreamReader(context.assets.open(ASSET))
            ).use { it.readText() }

            val racine = JSONObject(contenu)
            val sources = racine.optJSONArray("sources")
            cachedAttribution = if (sources == null) "" else
                (0 until sources.length()).joinToString("\n") { sources.getString(it) }

            val items = racine.getJSONArray("items")
            val liste = ArrayList<ClozeQuestion>(items.length())
            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                val phrase = item.getString("s")
                val reponse = item.getString("a")
                // Une phrase sans marqueur afficherait une question sans trou :
                // mieux vaut la sauter que la montrer telle quelle.
                if (!phrase.contains(MARKER)) continue

                val leurres = item.getJSONArray("d")
                val propositions = ArrayList<String>(leurres.length() + 1)
                propositions.add(reponse)
                for (j in 0 until leurres.length()) {
                    propositions.add(leurres.getString(j))
                }

                // Le générateur écarte déjà les exemples qui portent un mot
                // écarté ; le filtre reste ici pour qu'un mot ajouté à
                // MotsEcartes s'applique sans régénérer l'actif.
                if (MotsEcartes.phraseEcartee(phrase) ||
                    propositions.any { MotsEcartes.estEcarte(it) }
                ) continue

                liste.add(
                    ClozeQuestion(
                        sentence = phrase,
                        answer = reponse,
                        options = propositions,
                        difficulty = ClozeDifficulty.fromLevel(item.optInt("l", 2)),
                        source = item.optString("src", ""),
                        traductions = item.optJSONObject("t")?.let { t ->
                            t.keys().asSequence().associateWith { t.getString(it) }
                        }.orEmpty(),
                        son = item.optString("son", "").ifEmpty { null }
                    )
                )
            }
            liste
        } catch (e: Exception) {
            Log.e(TAG, "Actif $ASSET illisible: ${e.message}", e)
            emptyList()
        }

        cachedQuestions = questions
        Log.d(TAG, "${questions.size} questions chargées")
        return questions
    }

    /**
     * Tire une manche de [QUESTIONS_PER_ROUND] questions de la difficulté
     * demandée, propositions mélangées.
     *
     * Le mélange se fait ici et non à la génération : l'ordre du fichier place
     * toujours la réponse en premier, et le figer signifierait qu'un joueur
     * revoyant une phrase retrouve la bonne case au même endroit.
     */
    fun newRound(
        context: Context,
        difficulty: ClozeDifficulty,
        /** Les mots d'un thème à faire passer devant (chemin des niveaux), ou `null`. */
        theme: Collection<String>? = null
    ): List<ClozeQuestion> {
        val disponibles = loadQuestions(context).filter { it.difficulty == difficulty }
        if (disponibles.isEmpty()) return emptyList()
        return choisir(disponibles, theme).map { it.copy(options = it.options.shuffled()) }
    }

    /**
     * La manche : au hasard, avec au plus
     * [com.example.kreyolkeyboard.chemin.Chemin.DANS_LA_MANCHE] questions dont
     * la réponse est du [theme], mêlées aux autres.
     */
    fun choisir(disponibles: List<ClozeQuestion>, theme: Collection<String>?): List<ClozeQuestion> {
        val melange = disponibles.shuffled()
        if (theme == null) return melange.take(QUESTIONS_PER_ROUND)
        val mots = theme.mapTo(HashSet()) { it.lowercase() }
        val (dans, hors) = melange.partition { it.answer.lowercase() in mots }
        val pris = dans.take(com.example.kreyolkeyboard.chemin.Chemin.DANS_LA_MANCHE)
        return (pris + hors.take(QUESTIONS_PER_ROUND - pris.size)).shuffled()
    }

    /** Combien de questions sont livrées pour chaque difficulté. */
    fun countByDifficulty(context: Context): Map<ClozeDifficulty, Int> =
        loadQuestions(context).groupingBy { it.difficulty }.eachCount()

    /**
     * Crédits des corpus, tels qu'ils voyagent dans l'actif lui-même.
     *
     * Les phrases sont des exemples du LOD, leurs traductions viennent du
     * corpus du ZLS (CC0 tous les deux). Le jeu affiche ce texte ; ne pas le
     * retirer de l'écran.
     */
    fun attribution(context: Context): String {
        loadQuestions(context)
        return cachedAttribution ?: ""
    }
}
