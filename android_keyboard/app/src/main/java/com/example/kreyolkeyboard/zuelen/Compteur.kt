package com.example.kreyolkeyboard.zuelen

import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * Le compteur mécanique de Zuelwuert : le nombre de la question roule sur des
 * roues chiffrées, puis la bonne graphie tombe en dessous, et quand la règle
 * d'Eifel fait tomber le « n » de la liaison, on le voit tomber comme une
 * plaquette.
 *
 * Les roues s'arrêtent **dans l'ordre où le luxembourgeois dit le nombre** :
 * l'unité d'abord, la dizaine ensuite (`fënnefafofzeg`, « cinq et
 * cinquante »). Chaque roue a son propre arrêt, et le morceau du mot qui lui
 * répond tombe quand elle s'arrête.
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

    /** Le temps que met la roue des unités à s'arrêter. */
    const val DUREE_ROUE = 650L

    /** Le temps entre l'arrêt d'une roue et celui de la roue à sa gauche. */
    const val ECART = 400L

    /** Le nombre de roues : une par chiffre du nombre, une au moins. */
    fun roues(nombre: Int): Int = max(1, nombre.coerceAtLeast(0).toString().length)

    /** Le moment où s'arrête la roue de rang [rang] (0 : les unités). */
    fun arret(rang: Int): Long = DUREE_ROUE + rang * ECART

    /** Le temps que met tout le compteur à s'arrêter sur [nombre]. */
    fun duree(nombre: Int): Long = arret(roues(nombre) - 1)

    /** Le chiffre de rang [rang] de [nombre] (0 : les unités). */
    fun chiffreDe(nombre: Int, rang: Int): Int {
        var n = nombre.coerceAtLeast(0)
        repeat(rang) { n /= 10 }
        return n % 10
    }

    /** Le temps que met chaque roue à freiner avant de s'arrêter. */
    const val FREIN = 400L

    /**
     * La position de la roue de rang [rang], [temps] ms après le départ, en
     * continu : la partie entière, modulo 10, est le chiffre affiché ; la
     * partie décimale, l'avancée vers le suivant.
     *
     * Chaque roue fait autant de tours complets que son rang plus un, tourne
     * à vitesse constante puis freine pendant [FREIN] ms jusqu'à son chiffre,
     * à [arret]. La roue des dizaines tourne donc encore à plein quand
     * l'unité se fixe, et ne commence à freiner qu'à ce moment-là : on voit
     * l'unité arrêtée, puis la dizaine.
     */
    fun position(nombre: Int, rang: Int, temps: Float): Float {
        val fin = 10f * (rang + 1) + chiffreDe(nombre, rang)
        val total = arret(rang).toFloat()
        val frein = min(FREIN.toFloat(), total)
        val vitesse = fin / (total - frein / 2f)
        val t = temps.coerceIn(0f, total)
        if (t <= total - frein) return vitesse * t
        val reste = total - t
        return fin - vitesse * reste * reste / (2f * frein)
    }

    /** Le chiffre que montre une roue à la [position] donnée. */
    fun chiffre(position: Float): Int = (floor(position).toInt() % 10 + 10) % 10

    /**
     * Le mot à faire tomber, découpé comme il se dit : [avant] (l'unité et
     * sa liaison, qui tombe quand la roue des unités s'arrête), la
     * plaquette (le « n » qui tombe, ou rien), et [apres] (la dizaine, qui
     * tombe quand sa roue s'arrête).
     *
     * `sechsafofzeg` se montre d'abord `sechsa` + `n` + `fofzeg`, puis le n
     * tombe. `sechsandrësseg` se coupe en `sechsan` + `drësseg` et garde son
     * n. Un nombre qui n'est pas un composé tombe d'un bloc, dans [avant].
     */
    data class Morceaux(val avant: String, val plaquette: String, val apres: String) {
        val mot: String get() = avant + apres
    }

    fun morceaux(nombre: Int): Morceaux {
        val mot = ZuelenSpeller.enLettres(nombre)
        if (nombre !in 21..99 || nombre % 10 == 0) return Morceaux(mot, "", "")
        val dizaine = ZuelenSpeller.enLettres((nombre / 10) * 10)
        if (!mot.endsWith(dizaine)) return Morceaux(mot, "", "")
        val tombe = ZuelenSpeller.liaison(dizaine) == "a"
        return Morceaux(mot.dropLast(dizaine.length), if (tombe) "n" else "", dizaine)
    }
}
