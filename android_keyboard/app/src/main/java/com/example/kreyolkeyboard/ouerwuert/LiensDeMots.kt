package com.example.kreyolkeyboard.ouerwuert

import android.content.Context
import android.util.Log
import org.json.JSONObject

/** Des mots de la phrase et ceux de sa traduction qui se répondent, par leur rang. */
data class Lien(val mots: Set<Int>, val traduits: Set<Int>)

/** Le mot que le joueur a touché, dans la phrase ou dans sa traduction. */
data class MotTouche(val dansLaPhrase: Boolean, val rang: Int)

/** Un mot de la traduction avec sa ponctuation, et s'il touche le mot d'avant (« l' » puis « armoire »). */
data class Morceau(val texte: String, val mot: String, val colle: Boolean)

/**
 * Quel mot de la traduction répond à quel mot de la phrase.
 *
 * Les liens sont écrits à la main dans `Dictionnaires/ouerwuert_liens_*.tsv`
 * et livrés par `generate_ouerwuert_liens.py` : « 156.1 » relie trois mots de
 * la phrase (« hunn … am léifsten ») à un seul (« préfère »). Un mot absent
 * des liens n'a pas d'équivalent direct.
 */
object LiensDeMots {

    private const val TAG = "LiensDeMots"
    private const val ACTIF = "luxemburgish_ouerwuert_liens.json"

    /** Les mêmes découpages que le générateur : « l'armoire » fait deux mots, « peux-tu » un seul. */
    private val JETON_FR = Regex("\\p{L}+['’]|[\\p{L}\\p{N}]+(?:-[\\p{L}\\p{N}]+)*")

    /** Ailleurs qu'en français, l'apostrophe est dans le mot : « can't », « boss's ». */
    private val JETON = Regex("[\\p{L}\\p{N}]+(?:[-'’][\\p{L}\\p{N}]+)*")

    /** La langue, puis le son de la phrase, puis ses liens. Vide si l'actif manque : le jeu s'en passe. */
    fun charger(context: Context): Map<String, Map<String, String>> = try {
        val langues = JSONObject(context.assets.open(ACTIF).bufferedReader().use { it.readText() }).getJSONObject("liens")
        langues.keys().asSequence().associateWith { langue ->
            val codes = langues.getJSONObject(langue)
            codes.keys().asSequence().associateWith { codes.getString(it) }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Liens illisibles", e)
        emptyMap()
    }

    /** Les liens de [code], ou rien s'ils ne vont pas avec une phrase de [mots] et [traduits] mots. */
    fun lire(code: String, mots: Int, traduits: Int): List<Lien> {
        val liens = code.split(' ').filter { it.isNotEmpty() }.map { groupe ->
            val (a, b) = groupe.split('.').map { rangs -> rangs.map { Character.digit(it, 36) }.toSet() }
            Lien(a, b)
        }
        return if (liens.all { l -> l.mots.all { it in 0 until mots } && l.traduits.all { it in 0 until traduits } }) liens
            else emptyList()
    }

    /** Les mots de [texte], écrit en [langue] (« fr », « de », « en »). */
    fun morceaux(texte: String, langue: String): List<Morceau> {
        val jetons = (if (langue == "fr") JETON_FR else JETON).findAll(texte).toList()
        // Un guillemet ou une parenthèse qui s'ouvre va avec le mot qui suit.
        val debuts = jetons.mapIndexed { i, j ->
            if (i == 0) return@mapIndexed 0
            val finAvant = jetons[i - 1].range.last + 1
            val entre = texte.substring(finAvant, j.range.first)
            finAvant + (entre.indexOfFirst { it in "«“„(" }.takeIf { it >= 0 } ?: (entre.indexOfLast { it.isWhitespace() } + 1))
        }
        return jetons.mapIndexed { i, j ->
            val brut = texte.substring(debuts[i], debuts.getOrElse(i + 1) { texte.length })
            Morceau(brut.trimEnd(), j.value, colle = i > 0 && !texte[debuts[i] - 1].isWhitespace())
        }
    }

    /** Ce qui s'éclaire quand on touche [touche] : ses équivalents, ou rien s'il n'en a pas. */
    fun lien(liens: List<Lien>, touche: MotTouche): Lien? =
        liens.firstOrNull { touche.rang in if (touche.dansLaPhrase) it.mots else it.traduits }

    /** Les mots de [rangs] à la suite, « … » là où d'autres les séparent : « hunn … am léifsten ». */
    fun citer(mots: List<String>, rangs: Set<Int>): String {
        val ordre = rangs.sorted()
        return ordre.withIndex().joinToString("") { (n, r) ->
            val avant = ordre.getOrNull(n - 1)
            val lien = when {
                avant == null -> ""
                r != avant + 1 -> " … "
                mots[avant].last() in "'’" -> ""
                else -> " "
            }
            lien + mots[r]
        }
    }
}
