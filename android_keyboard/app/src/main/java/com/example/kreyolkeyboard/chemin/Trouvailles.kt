package com.example.kreyolkeyboard.chemin

import android.content.Context

/**
 * Les cartes cachées sur la carte du voyage.
 *
 * Six mots sont posés sur le pays, un par région, et **rien ne les signale**.
 * Pas de bouton, pas de libellé, aucune ligne d'aide, aucune mention dans la
 * visite guidée : on ne les voit qu'en regardant la carte, et c'est tout
 * l'objet. Une cachette fait un éclat d'une demi-seconde toutes les huit
 * secondes ([VieDuChemin.trouvailles]) ; qui défile vite ne verra jamais rien,
 * qui s'arrête finira par voir.
 *
 * Quatre choses portent le reste.
 *
 * - **Le mot est celui de l'endroit.** `Séi` est dans la retenue du Stauséi,
 *   `Wäin` dans un rang de vigne de la Moselle, `Stol` au pied du haut
 *   fourneau de Belval, `Bréck` sous la Rout Bréck, `Fiels` dans les rochers
 *   du Mëllerdall, `Buerg` dans les bois d'Ansebuerg. Une carte ramassée
 *   n'importe où n'apprendrait rien de plus qu'un tirage au sort.
 * - **Une cachette vidée reste vide** (propriétaire, 2026-12-26). Ce qui est
 *   trouvé l'est une fois, et l'éclat s'éteint pour de bon. La liste des
 *   trouvées vit dans les préférences `chemin`, à côté des étoiles, donc hors
 *   de la sauvegarde Google comme tout le reste de la progression.
 * - **La carte est une vraie carte du carnet**, versée par `Carnet.ajouter`
 *   avec sa provenance à elle
 *   ([com.example.kreyolkeyboard.carnet.JeuCarte.VOYAGE]) : elle entre dans
 *   les six boîtes de révision, elle compte pour les séries et pour les
 *   paliers, et la fiche d'un jeu ne la compte pas.
 * - **Les six mots sont vérifiés dans les assets livrés** : chacun a une
 *   fréquence dans `luxemburgish_dict.json`, une glose et au moins une phrase
 *   d'exemple du LOD, sans quoi la carte serait muette. `TrouvaillesAssetTest`
 *   le relit à chaque build, et vérifie aussi qu'aucun n'est écarté par
 *   [com.example.kreyolkeyboard.MotsEcartes].
 */
internal object Trouvailles {

    /** Où la cachette se pose sur la carte, et donc comment on la trouve. */
    enum class Pose {
        /** Sur la rivière de la région : il faut regarder l'eau. */
        EAU,

        /** Au bord de la route, sous le passage. */
        CHEMIN,

        /** Au large, dans les arbres ou la vigne. */
        FORET
    }

    /**
     * Une cachette. [ecart] est le décalage le long de la route, en pas de
     * jalon, compté vers le bas de l'écran ; [cote] dit de quel côté de la
     * route pour [Pose.CHEMIN] et [Pose.FORET].
     */
    data class Cachette(
        val id: String,
        val niveau: Int,
        val mot: String,
        val pose: Pose,
        val ecart: Float,
        val cote: Int = 1
    )

    val CACHETTES: List<Cachette> = listOf(
        Cachette("buerg", 2, "Buerg", Pose.FORET, 0.42f, -1),
        Cachette("fiels", 8, "Fiels", Pose.FORET, -0.38f, 1),
        Cachette("sei", 15, "Séi", Pose.EAU, -0.45f),
        Cachette("wain", 20, "Wäin", Pose.FORET, 0.46f, -1),
        Cachette("stol", 24, "Stol", Pose.CHEMIN, 0.30f, 1),
        Cachette("breck", 30, "Bréck", Pose.EAU, -0.30f)
    )

    private const val PREFS = "chemin"
    private const val CLE = "trouvailles"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Les cachettes déjà vidées. */
    fun trouvees(ctx: Context): Set<String> =
        prefs(ctx).getStringSet(CLE, emptySet()) ?: emptySet()

    /** Vide une cachette, pour de bon. Rend `false` si elle l'était déjà. */
    fun marquer(ctx: Context, id: String): Boolean {
        val deja = trouvees(ctx)
        if (id in deja) return false
        prefs(ctx).edit().putStringSet(CLE, deja + id).apply()
        return true
    }

    /** Combien sont trouvées, sur combien. */
    fun compte(ctx: Context): Pair<Int, Int> =
        trouvees(ctx).count { id -> CACHETTES.any { it.id == id } } to CACHETTES.size
}
