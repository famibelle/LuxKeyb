package com.example.kreyolkeyboard.recompense

import android.content.Context

/**
 * Les étoiles d'une manche, de 0 à 3, et le bouquet final.
 *
 * Les étoiles ne mesurent que les **bonnes réponses** : la moitié pour une,
 * huit sur dix pour deux, le sans-faute pour trois. Ni le hasard des bonus,
 * ni la vitesse n'y entrent. Le meilleur résultat est gardé par jeu et par
 * difficulté, et s'affiche sur le bouton de la difficulté : rejouer pour la
 * troisième étoile, c'est revoir ses mots.
 *
 * Le bouquet final reprend une idée des jeux de bonbons : ce qui reste à la
 * fin se change en récompense. Ici, la série en cours à la dernière question
 * rapporte un point par bonne réponse d'affilée.
 */
object Etoiles {

    const val MAX = 3

    fun pour(score: Int, total: Int): Int = when {
        total <= 0 -> 0
        score >= total -> 3
        score * 10 >= total * 8 -> 2
        score * 2 >= total -> 1
        else -> 0
    }

    /** « ★★☆ » : les étoiles gagnées pleines, les autres vides. */
    fun texte(etoiles: Int): String = "★".repeat(etoiles.coerceIn(0, MAX)) + "☆".repeat(MAX - etoiles.coerceIn(0, MAX))

    /** Les points du bouquet final : un par bonne réponse de la série en cours. */
    fun bouquet(serie: Int): Int = serie.coerceAtLeast(0)

    private const val PREFS = "etoiles"

    /** Le meilleur nombre d'étoiles gardé pour [cle] (un jeu et une difficulté). */
    fun record(context: Context, cle: String): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(cle, 0)

    /** Garde [etoiles] si c'est mieux que le record ; rend vrai si c'est un nouveau record. */
    fun noter(context: Context, cle: String, etoiles: Int): Boolean {
        // Le chemin des niveaux garde les siennes, même sans record du jeu.
        com.example.kreyolkeyboard.chemin.Chemin.surEtoiles(context, cle, etoiles)
        // Une partie finie passe ici une fois, et une seule : la jauge des
        // cartes rares compte toutes les parties, pas seulement les records.
        JaugeRare.ajouter(context, JaugeRare.pointsPour(cle, etoiles))
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (etoiles <= prefs.getInt(cle, 0)) return false
        prefs.edit().putInt(cle, etoiles).apply()
        return true
    }

    /**
     * Un jeu reçoit ses niveaux (Wuertmix, 81.1.0) : son record d'avant, gagné
     * sans niveau, passe à [nouvelle]. Une seule fois.
     */
    fun reprendre(context: Context, ancienne: String, nouvelle: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.contains(ancienne)) return
        val garde = maxOf(prefs.getInt(ancienne, 0), prefs.getInt(nouvelle, 0))
        prefs.edit().putInt(nouvelle, garde).remove(ancienne).apply()
    }

    /**
     * Les étoiles d'un mot trouvé en [essais] (Wuertriet) : trois en 3 essais
     * ou moins, deux en 4 ou 5, une au dernier ; aucune s'il est manqué.
     */
    fun pourEssais(essais: Int, trouve: Boolean): Int = when {
        !trouve || essais <= 0 -> 0
        essais <= 3 -> 3
        essais <= 5 -> 2
        else -> 1
    }

    /** Une série d'une partie à l'autre : sa longueur, et si elle bat le record. */
    data class Serie(val longueur: Int, val record: Int, val nouveauRecord: Boolean)

    /** La série en cours pour [cle], sans rien changer. */
    fun serie(context: Context, cle: String): Serie {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return Serie(prefs.getInt(cle + "_serie", 0), prefs.getInt(cle + "_serie_record", 0), false)
    }

    /**
     * Note une partie : un mot trouvé allonge la série, un mot manqué la
     * remet à zéro. Le temps qui passe n'y touche jamais : rien ne punit
     * l'absence (GAMIFICATION-CARNET.md §10).
     */
    fun noterSerie(context: Context, cle: String, trouve: Boolean): Serie {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val longueur = if (trouve) prefs.getInt(cle + "_serie", 0) + 1 else 0
        val ancien = prefs.getInt(cle + "_serie_record", 0)
        val nouveau = longueur > ancien
        prefs.edit().putInt(cle + "_serie", longueur).putInt(cle + "_serie_record", maxOf(ancien, longueur)).apply()
        return Serie(longueur, maxOf(ancien, longueur), nouveau)
    }

    /**
     * Les étoiles d'une grille de Kräizwuert, selon les mots remplis de
     * travers au moins une fois : aucun pour trois, un ou deux pour deux,
     * davantage pour une. Une grille finie en donne toujours au moins une.
     */
    fun pourFautes(motsRates: Int): Int = when {
        motsRates <= 0 -> 3
        motsRates <= 2 -> 2
        else -> 1
    }
}
