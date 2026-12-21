package com.example.kreyolkeyboard.chemin

import android.content.Context
import com.example.kreyolkeyboard.carnet.Essentiels

/**
 * Les thèmes des objectifs du chemin (« 3 mots du thème Famille »).
 *
 * Ce sont les thèmes des essentiels et des manuels A1 et A2, déjà traduits
 * dans les actifs : les pages numérotées d'un même thème (`repas_1`,
 * `repas_2`…) se fondent en un seul, et deux paires de thèmes voisins aussi
 * ([ALIAS]). Seuls Wuertlück et Wuertmix en reçoivent : ils tirent leurs mots
 * dans une grande réserve, alors que les grilles de Kräizwuert et de
 * Wuertplaz, faites d'avance, n'ont presque jamais trois mots d'un même thème.
 * `CheminThemesAssetTest` vérifie que chaque niveau à thème a de quoi se jouer.
 */
object ThemesDuChemin {

    /** Les thèmes qui en rassemblent d'autres sous un même titre. */
    private val ALIAS = mapOf(
        "sante" to listOf("sante", "corps"),
        "calendrier" to listOf("calendrier", "mois")
    )

    private val NUMERO = Regex("_\\d+$")
    private val NUMERO_TITRE = Regex("\\s+\\d+$")

    private fun base(id: String) = id.replace(NUMERO, "")

    /** Les mots du thème [id], dans leur forme du carnet, sans `Context` pour les tests. */
    fun formesDans(listes: List<Essentiels.Donnees>, id: String): List<String> {
        val bases = ALIAS[id] ?: listOf(id)
        return listes.flatMap { it.themes }.filter { base(it.id) in bases }.flatMap { it.mots }.distinct()
    }

    /** Le titre du thème [id] dans la langue [langue], sans le numéro de page. */
    fun titreDans(listes: List<Essentiels.Donnees>, id: String, langue: String): String =
        listes.flatMap { it.themes }.firstOrNull { base(it.id) == id }
            ?.titre(langue)?.replace(NUMERO_TITRE, "") ?: id

    fun formes(ctx: Context, id: String): List<String> = formesDans(Essentiels.listes(ctx), id)

    /** Les mots du thème en minuscules, pour reconnaître une réponse. */
    fun mots(ctx: Context, id: String): Set<String> = formes(ctx, id).mapTo(HashSet()) { it.lowercase() }

    fun titre(ctx: Context, id: String): String = titreDans(Essentiels.listes(ctx), id, Essentiels.langue(ctx))
}
