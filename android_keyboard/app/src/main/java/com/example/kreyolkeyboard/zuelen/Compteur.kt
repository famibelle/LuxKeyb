package com.example.kreyolkeyboard.zuelen

import kotlin.math.floor
import kotlin.math.max

/**
 * Le compteur mécanique de Zuelwuert : le nombre de la question roule sur des
 * roues chiffrées, comme un compteur kilométrique, de 0 jusqu'à lui. Puis la
 * bonne graphie tombe en dessous, et quand la règle d'Eifel fait tomber le
 * « n » de la liaison, on le voit tomber comme une plaquette.
 *
 * C'est du **décor** (`GAMIFICATION-CARNET.md` §10) : le compteur s'arrête
 * toujours sur le nombre que le jeu a posé, il ne compte rien au hasard. Au
 * niveau difficile, il ne roule qu'une fois la réponse donnée : il ne livre
 * pas le résultat du calcul avant le joueur.
 *
 * Tout ce qui décide est ici, sans vue, pour être testé ; ce qui se voit est
 * dans [CompteurView].
 */
object Compteur {

    /** Le temps que met le compteur à rouler jusqu'au nombre. */
    const val DUREE = 650L

    /** Le nombre de roues : une par chiffre du nombre, une au moins. */
    fun roues(nombre: Int): Int = max(1, nombre.coerceAtLeast(0).toString().length)

    /**
     * La position de la roue de rang [rang] (0 : les unités) quand le
     * compteur affiche [valeur], en continu.
     *
     * Comme sur un vrai compteur, une roue ne tourne que pendant que celle de
     * droite passe de 9 à 0 : à 19,5 les unités sont entre 9 et 0, et les
     * dizaines entre 1 et 2, au même rythme. La partie entière, modulo 10,
     * est le chiffre affiché ; la partie décimale, l'avancée vers le suivant.
     */
    fun position(valeur: Float, rang: Int): Float {
        var p = 1f
        repeat(rang) { p *= 10f }
        val entier = floor(valeur / p)
        val reste = valeur - entier * p
        val retenue = max(0f, reste - (p - 1f))
        return entier + retenue
    }

    /** Le chiffre que montre une roue à la [position] donnée. */
    fun chiffre(position: Float): Int = (floor(position).toInt() % 10 + 10) % 10

    /**
     * Le mot à faire tomber, découpé pour la plaquette : [avant] la plaquette,
     * la plaquette elle-même (le « n » qui tombe, ou rien), et [apres].
     *
     * La plaquette n'existe que pour un composé dont la liaison est « a » :
     * `sechsafofzeg` se montre d'abord `sechsa` + `n` + `fofzeg`, puis le n
     * tombe. `sechsandrësseg` garde son n : rien ne tombe.
     */
    data class Morceaux(val avant: String, val plaquette: String, val apres: String) {
        val mot: String get() = avant + apres
    }

    fun morceaux(nombre: Int): Morceaux {
        val mot = ZuelenSpeller.enLettres(nombre)
        if (nombre !in 21..99 || nombre % 10 == 0) return Morceaux(mot, "", "")
        val dizaine = ZuelenSpeller.enLettres((nombre / 10) * 10)
        if (ZuelenSpeller.liaison(dizaine) != "a") return Morceaux(mot, "", "")
        return Morceaux(mot.dropLast(dizaine.length), "n", dizaine)
    }
}
