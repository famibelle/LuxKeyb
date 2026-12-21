package com.example.kreyolkeyboard.recompense

import kotlin.random.Random

/**
 * Le joker de Wuertlück : il retire deux mauvaises réponses d'une question.
 * Il se gagne, jamais au hasard : par un mot long trouvé, ou par trois bonnes
 * réponses d'affilée. On n'en tient qu'un à la fois, et il ne dure que la
 * partie (rien ne se perd à ne pas revenir, GAMIFICATION-CARNET.md §10).
 */
object Joker {
    /** Un mot de cette longueur, trouvé, rapporte le joker. */
    const val MOT_LONG = 9
    /** Toutes les N bonnes réponses d'affilée rapportent le joker. */
    const val SERIE = 3
    /** Les mauvaises réponses que le joker retire. */
    const val RETIREES = 2

    /**
     * La bonne réponse [mot], qui porte la série à [serie], rapporte-t-elle
     * le joker ? Jamais quand on en tient déjà un, ni quand le joker vient
     * de servir à cette question.
     */
    fun gagne(serie: Int, mot: String, tenu: Boolean, utiliseIci: Boolean): Boolean =
        !tenu && !utiliseIci && serie > 0 && (serie % SERIE == 0 || mot.length >= MOT_LONG)

    /**
     * La version de Zuelwuert : seule la série compte. Presque tous les
     * nombres écrits en lettres ont 9 lettres ou plus, le mot long y
     * donnerait le joker à chaque réponse.
     */
    fun gagneParLaSerie(serie: Int, tenu: Boolean, utiliseIci: Boolean): Boolean =
        !tenu && !utiliseIci && serie > 0 && serie % SERIE == 0

    /** Ce qui l'a fait gagner, pour le dire : le mot long passe avant la série. */
    fun parMotLong(mot: String) = mot.length >= MOT_LONG

    /**
     * Les positions de [RETIREES] mauvaises réponses parmi [propositions],
     * tirées par [hasard] ; jamais la bonne.
     */
    fun retirer(propositions: List<String>, reponse: String, hasard: Random): List<Int> {
        val fausses = propositions.indices.filter { propositions[it] != reponse }.toMutableList()
        val choisies = mutableListOf<Int>()
        repeat(minOf(RETIREES, fausses.size)) {
            choisies += fausses.removeAt(hasard.nextInt(fausses.size))
        }
        return choisies.sorted()
    }
}
