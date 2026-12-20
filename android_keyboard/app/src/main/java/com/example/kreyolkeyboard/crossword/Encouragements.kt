package com.example.kreyolkeyboard.crossword

import com.example.kreyolkeyboard.R

/**
 * Les encouragements de Kräizwuert : un mot luxembourgeois qui jaillit
 * au-dessus de la grille quand les mots s'enchaînent, et la récapitulation de
 * fin de grille.
 *
 * C'est du **décor**, au sens de `GAMIFICATION-CARNET.md` §10 : le cri suit
 * ce que le joueur vient de trouver, il ne tire rien au hasard et ne change
 * rien à ce qui est gagné. Il apprend aussi quelque chose : les cris sont le
 * vocabulaire de l'éloge en luxembourgeois, et leur sens s'affiche en petit
 * les [GLOSES_MONTREES] premières fois.
 *
 * Tout ce qui décide est ici, sans vue, pour être testé ; ce qui se voit est
 * dans [Fanfare].
 */
object Encouragements {

    /**
     * Un cri. [mot] reste en luxembourgeois dans toutes les langues : c'est
     * lui qu'on apprend. [glose] est son sens dans la langue de l'interface
     * (en français pour l'interface luxembourgeoise, comme toutes les gloses).
     * Les couleurs sont foncées pour se lire sur la pastille blanche.
     */
    enum class Cri(val mot: String, val couleur: String, val glose: Int) {
        GUTT("Gutt!", "#2E7D32", R.string.cri_gutt),
        SUPER("Super!", "#1565C0", R.string.cri_super),
        WONNERBAR("Wonnerbar!", "#C2185B", R.string.cri_wonnerbar),
        FANTASTESCH("Fantastesch!", "#AD5600", R.string.cri_fantastesch),
        GUTT_GEMAACH("Gutt gemaach!", "#2E7D32", R.string.cri_gutt_gemaach),
        PERFEKT("Perfekt!", "#6A1B9A", R.string.cri_perfekt),
    }

    /** Un mot de cette longueur ou plus vaut un cran de plus. */
    const val LONG = 8

    /** Le sens du cri s'affiche ses trois premières fois, puis plus. */
    const val GLOSES_MONTREES = 3

    /** Les préférences où l'on compte combien de fois chaque cri a été vu. */
    const val PREFS = "encouragements"

    /**
     * Le cri qui suit un ou plusieurs mots trouvés d'une même frappe, ou
     * `null` s'il n'y a rien à crier.
     *
     * [serie] compte les mots trouvés d'affilée, ceux-ci compris, depuis la
     * dernière faute : un premier mot ne crie donc rien, le deuxième dit
     * « Gutt! », et ainsi de suite jusqu'à « Fantastesch! ». Un mot long, ou
     * deux mots bouclés par une seule lettre (un croisement), valent un cran
     * de plus : c'est là que l'effort a été le plus grand.
     */
    fun apresMots(serie: Int, trouves: Int, plusLong: Int): Cri? {
        if (trouves <= 0) return null
        var niveau = serie - 1
        if (trouves >= 2 || plusLong >= LONG) niveau += 1
        return when {
            niveau <= 0 -> null
            niveau == 1 -> Cri.GUTT
            niveau == 2 -> Cri.SUPER
            niveau == 3 -> Cri.WONNERBAR
            else -> Cri.FANTASTESCH
        }
    }

    /**
     * Le cri de la grille finie. « Perfekt! » se mérite : aucun mot rempli
     * de travers de toute la grille. Sinon, la grille est quand même fêtée.
     */
    fun finDeGrille(sansFaute: Boolean): Cri =
        if (sansFaute) Cri.PERFEKT else Cri.GUTT_GEMAACH

    /**
     * L'ordre de la récapitulation : celui des définitions, horizontaux
     * d'abord à numéro égal, comme le joueur les lit sous la grille.
     */
    fun ordreRecapitulation(grille: CrosswordGrid): List<Int> =
        grille.words.indices.sortedWith(
            compareBy({ grille.numeros[it] }, { !grille.words[it].across })
        )

    /** La récapitulation entière vise ce temps, quel que soit le nombre de mots. */
    const val RECAP_TOTAL = 6_000L
    const val PAS_MIN = 450L
    const val PAS_MAX = 650L

    /**
     * Le temps passé sur chaque mot de la récapitulation : assez pour lire
     * le mot et son sens, sans dépasser [RECAP_TOTAL] sur une grande grille.
     */
    fun pas(mots: Int): Long =
        if (mots <= 0) PAS_MAX else (RECAP_TOTAL / mots).coerceIn(PAS_MIN, PAS_MAX)
}
