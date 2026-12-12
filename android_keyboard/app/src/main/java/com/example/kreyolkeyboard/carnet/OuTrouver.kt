package com.example.kreyolkeyboard.carnet

import android.content.Context
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.chassecroise.ChasseCroiseData
import com.example.kreyolkeyboard.cloze.ClozeData
import com.example.kreyolkeyboard.crossword.CrosswordData

/**
 * Où trouver la carte qui manque à un emplacement de série. Idée 20 de
 * `IDEES-A-EXPLORER.md` : Kyara montre en silhouette les cartes qu'on n'a pas,
 * le carnet aussi ; il ne disait pas où aller les chercher.
 *
 * Ne dit que ce que le code sait : le jeu qui donne les nombres, le jeu d'une
 * case de la série des jeux, et, pour un mot précis (les pages des
 * essentiels et des niveaux), les grilles et les phrases qui le contiennent
 * vraiment. Les jeux qui tirent leurs mots au hasard ne sont pas promis.
 *
 * Lit les grilles et les phrases des jeux : **hors du fil principal**.
 */
object OuTrouver {

    fun texte(context: Context, serie: Serie, cle: String): String = when (serie) {
        Serie.NOMBRES -> context.getString(R.string.ou_trouver_nombre, cle)
        Serie.JEUX -> context.getString(
            R.string.ou_trouver_jeu, JeuCarte.parId(cle)?.libelle(context) ?: cle
        )
        Serie.ENLUMINURES -> context.getString(R.string.ou_trouver_dessin)
        Serie.PAYSAGES -> Series.paysageDe(cle)?.let { (lieu, rarete) ->
            context.getString(
                R.string.ou_trouver_paysage, lieu.nom, heure(context, rarete),
                context.getString(rarete.libelle)
            )
        } ?: context.getString(R.string.ou_trouver_dessin)
        Serie.ESSENTIELS, Serie.NIVEAU_A1, Serie.NIVEAU_A2 -> mot(context, cle)
    }

    /** Les grilles et les phrases où le mot [forme] se gagne, comptées. */
    private fun mot(context: Context, forme: String): String {
        val lignes = lignesMot(context, forme)
        return if (lignes.isEmpty()) context.getString(R.string.ou_trouver_aucun)
        else (listOf(context.getString(R.string.ou_trouver_dans)) + lignes.map { "•  $it" }).joinToString("\n")
    }

    /**
     * Ce qu'un jeu contient d'un mot : [n] grilles ou phrases sur les
     * [total] du jeu. Idée 27 de `IDEES-A-EXPLORER.md` : la « chance par
     * booster » de Kyara, en vrai, puisque nos grilles sont fixes.
     */
    data class Compte(val jeu: JeuCarte, val n: Int, val total: Int, val phrases: Boolean)

    /** Les jeux qui contiennent le mot [forme], avec leurs comptes ; vide s'il n'y en a aucun. */
    internal fun comptesMot(context: Context, forme: String): List<Compte> {
        val kraizwuert = runCatching {
            CrosswordData.loadGrids(context).let { g -> g.count { it.words.any { w -> w.canonical == forme } } to g.size }
        }.getOrDefault(0 to 0)
        val wuertplaz = runCatching {
            ChasseCroiseData.loadGrids(context).let { g -> g.count { it.words.any { w -> w.canonical == forme } } to g.size }
        }.getOrDefault(0 to 0)
        val wuertlueck = runCatching {
            ClozeData.loadQuestions(context).let { q -> q.count { it.answer == forme } to q.size }
        }.getOrDefault(0 to 0)
        return listOf(
            Compte(JeuCarte.KRAIZWUERT, kraizwuert.first, kraizwuert.second, false),
            Compte(JeuCarte.WUERTPLAZ, wuertplaz.first, wuertplaz.second, false),
            Compte(JeuCarte.WUERTLUECK, wuertlueck.first, wuertlueck.second, true)
        ).filter { it.n > 0 }
    }

    /** La ligne d'un compte : « 🧩 Kräizwuert : 2 grilles ». */
    internal fun ligne(context: Context, c: Compte): String {
        val res = context.resources
        return "${c.jeu.emoji} " + if (c.phrases) res.getQuantityString(R.plurals.ou_trouver_phrases, c.n, c.n)
        else res.getQuantityString(R.plurals.ou_trouver_grilles, c.n, c.jeu.libelle(context), c.n)
    }

    /** Une ligne par jeu qui contient le mot (« 🔤 Kräizwuert : 2 grilles »), vide s'il n'y en a aucun. */
    internal fun lignesMot(context: Context, forme: String): List<String> =
        comptesMot(context, forme).map { ligne(context, it) }

    private fun heure(context: Context, r: Rarete): String = context.getString(
        when (r) {
            Rarete.COMMUN -> R.string.heure_0
            Rarete.PEU_COMMUN -> R.string.heure_1
            Rarete.RARE -> R.string.heure_2
            Rarete.TRES_RARE -> R.string.heure_3
        }
    )
}
