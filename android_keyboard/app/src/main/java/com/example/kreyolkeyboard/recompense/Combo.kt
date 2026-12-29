package com.example.kreyolkeyboard.recompense

/**
 * Le combo dans la partie : la deuxième mécanique de récompense de
 * `GAMIFICATION-CARNET.md` §10.
 *
 * Chaque bonne réponse d'affilée remplit une encoche de la jauge. À
 * [SEUIL_X2] d'affilée, une réponse vaut deux points ; à [SEUIL_X3], trois.
 * Toutes les [ENCOCHES] bonnes réponses d'affilée, la jauge est pleine et
 * donne une carte en plus ; elle repart à vide en gardant son multiplicateur.
 * Une erreur remet le combo à zéro et ne retire rien : ni point, ni carte.
 *
 * Rien n'est tiré au hasard : le combo récompense des mots trouvés, rien
 * d'autre. Tout ce qui décide est ici, sans vue, pour être testé ; ce qui se
 * voit est dans [JaugeCombo]. Le combo est commun à tous les jeux ;
 * Wuertlück est le premier à l'utiliser.
 */
object Combo {

    const val ENCOCHES = 5
    const val SEUIL_X2 = 2
    const val SEUIL_X3 = 4

    /** Le multiplicateur d'une réponse qui porte la série à [serie]. */
    fun multiplicateur(serie: Int): Int = when {
        serie >= SEUIL_X3 -> 3
        serie >= SEUIL_X2 -> 2
        else -> 1
    }

    /** Les encoches pleines après [serie] bonnes réponses d'affilée, de 0 à [ENCOCHES]. */
    fun encochesPleines(serie: Int): Int =
        if (serie <= 0) 0 else (serie - 1) % ENCOCHES + 1

    /** Vrai quand la réponse qui porte la série à [serie] remplit la jauge. */
    fun jaugePleine(serie: Int): Boolean = serie > 0 && serie % ENCOCHES == 0

    /**
     * Vrai quand la réponse qui porte la série à [serie] fait passer le
     * multiplicateur à ×2 ou à ×3 : un palier, qui s'entend (60.0.0).
     */
    fun palierAtteint(serie: Int): Boolean = serie == SEUIL_X2 || serie == SEUIL_X3

    /**
     * L'état du combo d'une partie : la série en cours et les points gagnés.
     * Immuable, pour survivre tel quel à une rotation.
     */
    data class Etat(val serie: Int = 0, val points: Int = 0) {
        val multiplicateur: Int get() = multiplicateur(serie)
        val encoches: Int get() = encochesPleines(serie)

        /** Les points de la réponse qui vient d'être comptée, comptés une seconde fois. */
        fun doubler(): Etat = if (serie <= 0) this else copy(points = points + multiplicateur)

        /**
         * L'état après un mot trouvé en ayant écouté la phrase : un point,
         * quelle que soit la série, qui ne monte ni ne retombe.
         */
        fun apresEcoute(): Etat = copy(points = points + 1)

        /** L'état après une réponse. Une erreur ne remet que la série à zéro. */
        fun apres(juste: Boolean): Etat =
            if (!juste) copy(serie = 0)
            else (serie + 1).let { s -> Etat(s, points + multiplicateur(s)) }
    }

    /** Les points d'une partie sans faute de [reponses] questions. */
    fun pointsMaximum(reponses: Int): Int = (1..reponses).sumOf { multiplicateur(it) }

    /**
     * La carte en plus, prise parmi les autres mots de la question qui vient
     * de remplir la jauge : le joueur les a lus, ce sont de vrais mots
     * luxembourgeois, et la pochette les lui montre avec leur sens.
     *
     * On préfère un mot qu'il n'a pas encore dans son carnet, puis un mot
     * qui a une glose (une carte sans traduction apprend moins). Dans l'ordre
     * des propositions, pour que le choix soit reproductible. `null` s'il
     * n'y a pas d'autre mot, ou qu'ils sont tous déjà pris dans la partie.
     */
    fun carteEnPlus(
        propositions: List<String>,
        reponse: String,
        dejaGagnes: Collection<String>,
        dansLeCarnet: (String) -> Boolean,
        glose: (String) -> Boolean
    ): String? {
        val candidats = propositions
            .filter { it.isNotBlank() && it != reponse && it !in dejaGagnes }
            .distinct()
        return candidats.minByOrNull { forme ->
            (if (dansLeCarnet(forme)) 2 else 0) + (if (glose(forme)) 0 else 1)
        }
    }
}
