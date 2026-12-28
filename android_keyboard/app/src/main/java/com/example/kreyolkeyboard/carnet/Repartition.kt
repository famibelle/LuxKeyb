package com.example.kreyolkeyboard.carnet

import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import kotlin.random.Random

/**
 * À qui un mot s'adresse, du plus élémentaire au plus rare. [A1] et [A2] sont
 * les mots des manuels tels que le LOD les marque ; les autres se rangent par
 * leur rang, aux bornes de Kräizwuert et de Wuertplaz.
 */
enum class Tranche {
    A1, A2, COURANT, RARE, TRES_RARE;

    companion object {
        fun de(mot: Vivier.Mot): Tranche = when {
            mot.niveau == 0 -> A1
            mot.niveau == 1 -> A2
            mot.rang < Rarete.SEUIL_COMMUN -> COURANT
            mot.rang < Rarete.SEUIL_RARE -> RARE
            else -> TRES_RARE
        }
    }
}

/**
 * Les mots de chaque niveau (81.1.0), en pour cent : la répartition choisie
 * par le propriétaire pour Kräizwuert et Wuertplaz (79.0.0), que Wuertmix,
 * Wuertsich et Wuertriet tirent ici à chaque partie.
 *
 * | | A1 | A2 | courants | rares |
 * |---|---|---|---|---|
 * | Facile | 80 | 20 | 0 | 0 |
 * | Normal | 20 | 50 | 30 | 0 |
 * | Difficile | 10 | 20 | 40 | 30 |
 *
 * Les très rares comptent parmi les rares ; un jeu qui n'en veut pas ne les
 * met pas dans ses candidats.
 */
object Repartition {

    private val PARTS = mapOf(
        CrosswordDifficulty.FACILE to listOf(80, 20, 0, 0),
        CrosswordDifficulty.NORMALE to listOf(20, 50, 30, 0),
        CrosswordDifficulty.DIFFICILE to listOf(10, 20, 40, 30)
    )

    private val TRANCHES = listOf(Tranche.A1, Tranche.A2, Tranche.COURANT, Tranche.RARE)

    /**
     * Les tranches de [n] mots. Un compte rond tombe juste (dix mots en Facile :
     * huit et deux) ; sinon un départ au hasard répartit le reste, et la part
     * se retrouve au fil des parties, même d'un seul mot.
     */
    fun places(niveau: CrosswordDifficulty, n: Int, hasard: Random = Random.Default): List<Tranche> {
        if (n <= 0) return emptyList()
        val parts = PARTS.getValue(niveau)
        val depart = hasard.nextDouble()
        return List(n) { i ->
            val point = (i + depart) * 100.0 / n
            var cumul = 0
            TRANCHES[parts.indexOfFirst { cumul += it; point < cumul }.takeIf { it >= 0 } ?: parts.indexOfLast { it > 0 }]
        }
    }

    /**
     * [n] mots de [candidats] selon [niveau], mélangés. Un mot de
     * [prioritaires] (ceux qui manquent au carnet) prend une place de sa
     * tranche s'il en reste une : il ne change donc jamais la difficulté. Un
     * essentiel hors du vivier (« wat ») compte parmi les premiers mots.
     *
     * Une tranche épuisée laisse sa place à la plus proche, la plus facile
     * d'abord.
     */
    fun tirer(
        niveau: CrosswordDifficulty,
        n: Int,
        candidats: List<Vivier.Mot>,
        prioritaires: List<String> = emptyList(),
        hasard: Random = Random.Default
    ): List<String> {
        val places = places(niveau, n, hasard).toMutableList()
        val tranches = candidats.associate { it.forme to Tranche.de(it) }
        val tires = LinkedHashMap<String, String>()
        for (mot in prioritaires) {
            val tranche = if (tranches[mot] == Tranche.A2) Tranche.A2 else Tranche.A1
            if (mot.lowercase() !in tires && places.remove(tranche)) tires[mot.lowercase()] = mot
        }
        val reserves = candidats.groupBy { minOf(Tranche.de(it), Tranche.RARE) }
            .mapValues { (_, mots) -> ArrayDeque(mots.map { it.forme }.shuffled(hasard)) }
        for (place in places) {
            val ordre = TRANCHES.sortedWith(compareBy({ kotlin.math.abs(it.ordinal - place.ordinal) }, { it.ordinal }))
            for (tranche in ordre) {
                val reserve = reserves[tranche] ?: continue
                while (reserve.isNotEmpty() && reserve.first().lowercase() in tires) reserve.removeFirst()
                val mot = reserve.removeFirstOrNull() ?: continue
                tires[mot.lowercase()] = mot
                break
            }
        }
        return tires.values.shuffled(hasard)
    }
}
