package com.example.kreyolkeyboard.recompense

import kotlin.random.Random

/**
 * « Encore un coup » : la relance de fin de partie (`GAMIFICATION-CARNET.md`
 * §10). Quand une manche finit avec une question manquée, le joueur peut
 * répondre à un mot de son carnet (ceux qui sont à revoir d'abord) ; s'il a
 * juste, il rejoue la question manquée et gagne sa carte. Une seule fois par
 * manche. Faux, rien n'est perdu : on va au bilan comme avant.
 *
 * La relance se gagne donc par un mot revu, jamais par un appui à vide, et
 * le score de la manche ne change pas : la question rattrapée donne sa carte,
 * pas un point.
 */
object EncoreUnCoup {

    /** Les étapes d'une manche, pour reprendre au bon endroit après une rotation. */
    enum class Etape { MANCHE, OFFRE, REVISION, RATTRAPAGE }

    const val PROPOSITIONS = 4

    fun offert(manquees: Int, dejaJoue: Boolean): Boolean = manquees > 0 && !dejaJoue

    /**
     * Le mot à réviser : le premier de [aRevoir] (la file des révisions),
     * sinon le premier de [carnet], qui a une glose et n'est pas dans
     * [exclus] (les mots de la manche, que le joueur vient de voir).
     */
    fun motARevoir(
        aRevoir: List<String>,
        carnet: List<String>,
        exclus: Set<String>,
        glose: (String) -> String?
    ): String? = (aRevoir + carnet).firstOrNull { it !in exclus && !glose(it).isNullOrBlank() }

    /**
     * La glose telle qu'on la propose : son premier sens seulement.
     * « dégâts, dégât » devient « dégâts » ; une parenthèse reste.
     */
    fun sens(glose: String): String = glose.substringBefore(", ").trim()

    /**
     * Les [n] sens proposés : le [juste] et des leurres tirés de [leurres],
     * tous différents, dans un ordre mélangé par [hasard]. Moins de [n] s'il
     * n'y a pas assez de leurres distincts.
     */
    fun propositions(juste: String, leurres: List<String>, hasard: Random, n: Int = PROPOSITIONS): List<String> {
        val autres = leurres.map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals(juste, ignoreCase = true) }
            .distinctBy { it.lowercase() }
            .shuffled(hasard)
            .take(n - 1)
        return (autres + juste).shuffled(hasard)
    }
}
