package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.util.Log

/**
 * Les mots des jeux, tirés du seul LOD (73.0.0).
 *
 * `luxemburgish_vivier.json` les range du plus élémentaire au plus rare : les
 * mots du manuel A1 de l'INLL, puis de l'A2, puis tous les autres, les plus
 * illustrés d'exemples d'abord (voir `Dictionnaires/generate_vivier_lod.py`).
 * Ne sont admis que des noms, verbes, adjectifs et adverbes d'un seul tenant,
 * glosés en français et illustrés d'au moins une phrase. Chaque jeu y prend
 * ses mots et y applique ses propres filtres (longueur, glose instructive
 * dans la langue de l'écran, mots écartés) ; le mot du jour y tire ses bandes.
 *
 * Le clavier, lui, garde son dictionnaire de corpus : prédire ce que les gens
 * écrivent n'est pas enseigner des mots.
 *
 * Lu une fois, **hors du fil principal**, par un balayage ligne à ligne :
 * l'actif écrit une paire par ligne, et 22 000 `JSONArray` pour quatre champs
 * chacun ne servent à rien.
 */
object Vivier {

    private const val ACTIF = "luxemburgish_vivier.json"
    private const val TAG = "Vivier"

    /**
     * Un mot du vivier. [niveau] : 0 pour A1, 1 pour A2, 2 pour les autres.
     * [rang] : sa place dans la table `rangs`, celle qui fait la rareté des
     * cartes ([Rarete.pourRang]).
     */
    data class Mot(val forme: String, val nature: Char, val niveau: Int, val exemples: Int, val rang: Int = Int.MAX_VALUE)

    @Volatile
    private var mots: List<Mot>? = null

    /** Les mots, du plus élémentaire au plus rare. Vide si l'actif est illisible. */
    fun mots(context: Context): List<Mot> {
        mots?.let { return it }
        synchronized(this) {
            mots?.let { return it }
            val lus = try {
                context.assets.open(ACTIF).bufferedReader().use { lire(it.readText()) }
            } catch (e: Exception) {
                Log.e(TAG, "Vivier illisible : ${e.message}", e)
                emptyList()
            }
            mots = lus
            return lus
        }
    }

    /** Les seules formes, dans le même ordre. */
    fun formes(context: Context): List<String> = mots(context).map { it.forme }

    /**
     * Les mots de la section `mots`, une paire `["forme","n",0,12]` par ligne.
     * Visible pour les tests.
     */
    internal fun lire(texte: String): List<Mot> {
        val debut = texte.indexOf("\"mots\":")
        if (debut < 0) return emptyList()
        val fin = texte.indexOf("\"rangs\":", debut).let { if (it < 0) texte.length else it }
        val resultat = ArrayList<Mot>(24_000)
        var i = debut + 7
        while (i < fin) {
            val ouvre = texte.indexOf("[\"", i)
            if (ouvre < 0 || ouvre >= fin) break
            val ferme = texte.indexOf(']', ouvre)
            if (ferme < 0) break
            // ["hunn","v",0,40]
            val champs = texte.substring(ouvre + 1, ferme).split(',')
            i = ferme + 1
            if (champs.size < 4) continue
            val forme = champs[0].trim('"')
            val nature = champs[1].trim('"').firstOrNull() ?: continue
            val niveau = champs[2].toIntOrNull() ?: continue
            val exemples = champs[3].toIntOrNull() ?: continue
            if (forme.isNotEmpty()) resultat.add(Mot(forme, nature, niveau, exemples))
        }
        // Le rang de chaque mot, dans la table qui suit : une paire
        // `["Haus",906]` par ligne.
        val rangs = HashMap<String, Int>(resultat.size * 2)
        val formes = resultat.mapTo(HashSet()) { it.forme }
        var j = fin + 8
        while (j < texte.length && rangs.size < formes.size) {
            val ouvre = texte.indexOf("[\"", j)
            if (ouvre < 0) break
            val ferme = texte.indexOf('"', ouvre + 2)
            val crochet = texte.indexOf(']', ferme)
            if (ferme < 0 || crochet < 0) break
            j = crochet + 1
            val forme = texte.substring(ouvre + 2, ferme)
            if (forme in formes) texte.substring(ferme + 2, crochet).trim().toIntOrNull()?.let { rangs.putIfAbsent(forme, it) }
        }
        return resultat.map { m -> rangs[m.forme]?.let { m.copy(rang = it) } ?: m }
    }
}
