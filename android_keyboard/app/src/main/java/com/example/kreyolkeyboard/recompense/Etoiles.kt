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
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (etoiles <= prefs.getInt(cle, 0)) return false
        prefs.edit().putInt(cle, etoiles).apply()
        return true
    }
}
