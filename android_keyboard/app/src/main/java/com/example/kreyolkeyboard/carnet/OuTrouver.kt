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

    /** Une ligne par jeu qui contient le mot (« 🔤 Kräizwuert : 2 grilles »), vide s'il n'y en a aucun. */
    internal fun lignesMot(context: Context, forme: String): List<String> {
        val res = context.resources
        val kraizwuert = runCatching {
            CrosswordData.loadGrids(context).count { g -> g.words.any { it.canonical == forme } }
        }.getOrDefault(0)
        val wuertplaz = runCatching {
            ChasseCroiseData.loadGrids(context).count { g -> g.words.any { it.canonical == forme } }
        }.getOrDefault(0)
        val wuertlueck = runCatching {
            ClozeData.loadQuestions(context).count { it.answer == forme }
        }.getOrDefault(0)
        return listOfNotNull(
            kraizwuert.takeIf { it > 0 }?.let {
                "${JeuCarte.KRAIZWUERT.emoji} " + res.getQuantityString(R.plurals.ou_trouver_grilles, it, JeuCarte.KRAIZWUERT.libelle(context), it)
            },
            wuertplaz.takeIf { it > 0 }?.let {
                "${JeuCarte.WUERTPLAZ.emoji} " + res.getQuantityString(R.plurals.ou_trouver_grilles, it, JeuCarte.WUERTPLAZ.libelle(context), it)
            },
            wuertlueck.takeIf { it > 0 }?.let {
                "${JeuCarte.WUERTLUECK.emoji} " + res.getQuantityString(R.plurals.ou_trouver_phrases, it, it)
            }
        )
    }

    private fun heure(context: Context, r: Rarete): String = context.getString(
        when (r) {
            Rarete.COMMUN -> R.string.heure_0
            Rarete.PEU_COMMUN -> R.string.heure_1
            Rarete.RARE -> R.string.heure_2
            Rarete.TRES_RARE -> R.string.heure_3
        }
    )
}
