package com.example.kreyolkeyboard.recompense

import com.example.kreyolkeyboard.recompense.BonusSurprise.Lot

/**
 * Le quasi-gain : la quatrième mécanique de récompense de
 * `GAMIFICATION-CARNET.md` §10, choisie par le propriétaire avec ses
 * garde-fous.
 *
 * Le rouleau ne tourne **que quand un bonus est gagné**, jamais sur une
 * réponse sans lot : il ne montre pas de perte. Il défile dans l'ordre
 * [CYCLE] et s'arrête sur le lot que le tirage a donné ; le lot qui
 * l'aurait suivi reste visible juste dessous. Pour les points doublés, le
 * lot le plus fréquent, c'est le brillant : « le brillant était juste à
 * côté ». Le dessin ne change rien au tirage, il le montre.
 *
 * La relance qui suit se gagne par un mot : le bouton « Relancer : un nouveau
 * mot » ouvre la question suivante, et c'est la bonne réponse suivante qui
 * retente sa chance, aux chances affichées.
 */
object QuasiGain {

    /** L'ordre des cases du rouleau : après les points doublés vient le brillant. */
    val CYCLE = listOf(Lot.CARTE, Lot.DOUBLE, Lot.BRILLANT)

    /** Combien de tours complets le rouleau fait avant de s'arrêter. */
    const val TOURS = 3

    /** Le lot meilleur montré juste à côté de [lot], ou `null` : le brillant n'a pas de voisin meilleur. */
    fun voisin(lot: Lot): Lot? = if (lot == Lot.DOUBLE) Lot.BRILLANT else null

    /** La position d'arrêt de [lot] dans [bande]. */
    fun arret(lot: Lot, tours: Int = TOURS): Int = tours * CYCLE.size + CYCLE.indexOf(lot)

    /** Les cases du rouleau, assez pour [tours] tours et la case qui suit l'arrêt. */
    fun bande(lot: Lot, tours: Int = TOURS): List<Lot> =
        (0..arret(lot, tours) + 1).map { CYCLE[it % CYCLE.size] }
}
