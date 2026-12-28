package com.example.kreyolkeyboard.table

import android.content.Context
import android.widget.Button
import android.widget.LinearLayout
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.recompense.Etoiles

/**
 * « Facile, Normal, Difficile » en tête d'un jeu (81.1.0) : la même barre dans
 * tous les jeux, avec le meilleur résultat de chaque niveau en étoiles.
 */
object BarreDeNiveaux {

    fun creer(ctx: Context, choisir: (CrosswordDifficulty) -> Unit): LinearLayout =
        TableDeJeu.segments(ctx).apply {
            CrosswordDifficulty.values().forEach { niveau ->
                addView(TableDeJeu.segment(ctx).apply {
                    setText(niveau.label)
                    tag = niveau
                    setOnClickListener { choisir(niveau) }
                })
            }
        }

    /**
     * Marque [actif] de [couleur]. [prefixe] est celui des étoiles du jeu
     * (« wuertmix »), ou `null` pour un jeu sans étoiles.
     */
    fun marquer(barre: LinearLayout, actif: CrosswordDifficulty, couleur: Int, prefixe: String?) {
        for (i in 0 until barre.childCount) (barre.getChildAt(i) as Button).let { bouton ->
            val niveau = bouton.tag as CrosswordDifficulty
            TableDeJeu.marquerSegment(bouton, niveau == actif, couleur)
            bouton.isSelected = niveau == actif
            val record = prefixe?.let { Etoiles.record(barre.context, cle(it, niveau)) } ?: 0
            bouton.text = barre.context.getString(niveau.label) + if (record > 0) " " + Etoiles.texte(record) else ""
        }
    }

    /** La clé des étoiles d'un jeu à un niveau, celle que lisent la jauge et le chemin. */
    fun cle(prefixe: String, niveau: CrosswordDifficulty) = prefixe + "_" + niveau.name
}
