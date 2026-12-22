package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.example.kreyolkeyboard.table.TableDeJeu

/**
 * La matière de l'application compagnon (74.0.0) : le carton de la coque, le
 * papier des cartes, le bois des jetons. C'est l'équivalent, pour les écrans,
 * de ce que [TableDeJeu] est aux plateaux de jeu depuis la 68.0.0, et les
 * jetons de couleur en viennent : une seule source, sinon l'accueil et les
 * jeux dériveraient l'un de l'autre.
 *
 * Elle existe parce que les pages « faisaient formulaire à remplir » : un fond
 * gris, des cartes blanches carrées, un bandeau bleu vif, des rangées de texte.
 * Ici une page est un objet posé sur une table : un carton autour, du papier
 * dessus, du bois pour ce qu'on gagne, du creux pour ce qui attend.
 *
 * Les contrastes sont mesurés avec `contraste.py` (skill design-application)
 * et cités à chaque couleur qui porte du texte.
 */
object Matiere {

    /** Le carton de la coque, sous les cartes. L'encre y fait 13,74:1. */
    const val FOND = "#EDE6DA"

    /** Le papier d'une carte, posé sur le carton. L'encre y fait 16,09:1. */
    const val PAPIER = TableDeJeu.PAPIER

    /** Le fond de ce qui attend : une place vide, une pastille de compte. */
    const val CREUX = TableDeJeu.CREUX

    /** Le filet qui borde le papier. */
    const val FILET = TableDeJeu.FILET

    /** L'encre courante : 13,74:1 sur le carton, 16,09:1 sur le papier. */
    const val ENCRE = TableDeJeu.ENCRE

    /** Le texte secondaire : 5,15:1 sur le carton, 6,03:1 sur le papier. */
    const val ENCRE_ATTENUEE = TableDeJeu.ENCRE_ATTENUEE

    /** Ce qui est gravé plutôt qu'écrit : 6,71:1 sur le carton. */
    const val GRAVEE = TableDeJeu.GRAVEE

    const val BOIS_CLAIR = TableDeJeu.BOIS_CLAIR
    const val BOIS = TableDeJeu.BOIS
    const val BOIS_BORD = TableDeJeu.BOIS_BORD

    /** Le bois foncé de l'onglet actif. Le blanc y fait 13,82:1. */
    const val ENCRE_BOIS = TableDeJeu.ENCRE_BOIS

    fun dp(ctx: Context, v: Float): Int = TableDeJeu.dp(ctx, v)

    fun couleur(hexa: String): Int = Color.parseColor(hexa)

    /**
     * Une feuille de papier posée sur le carton : fond clair, filet, coins
     * arrondis. C'est la carte de base de tous les écrans de l'appli.
     */
    fun papier(ctx: Context, rayon: Float = 16f, fond: String = PAPIER): Drawable =
        GradientDrawable().apply {
            cornerRadius = dp(ctx, rayon).toFloat()
            setColor(couleur(fond))
            setStroke(dp(ctx, 1f), couleur(FILET))
        }

    /** Une place vide, creusée dans le carton : [TableDeJeu.creux]. */
    fun creux(ctx: Context, rayon: Float = 10f): Drawable = TableDeJeu.creux(ctx, rayon)

    /**
     * Un jeton ou une plaque de bois : le bord inférieur plus sombre donne
     * l'épaisseur. Sert aux médailles, aux jalons du voyage, aux plaques.
     */
    fun bois(ctx: Context, rayon: Float = 12f): Drawable =
        TableDeJeu.tuile(ctx, couleur(BOIS), couleur(BOIS_BORD), rayon = rayon)

    /**
     * Une pilule pleine : le seul bouton d'action d'un écran. Le rouge du
     * drapeau par défaut, qui ne porte que des mots courts en gras.
     */
    fun pilule(ctx: Context, fond: String, rayon: Float = 24f): Drawable =
        GradientDrawable().apply {
            cornerRadius = dp(ctx, rayon).toFloat()
            setColor(couleur(fond))
        }

    /**
     * Le surtitre d'une section : capitales espacées, encre atténuée. Il
     * remplace les titres à emoji (« 🌟 Mots à Découvrir »), qui faisaient
     * autant de rubriques concurrentes.
     */
    fun surtitre(ctx: Context, texte: String): TextView = TextView(ctx).apply {
        text = texte.uppercase()
        textSize = 12f
        letterSpacing = 0.1f
        setTypeface(null, Typeface.BOLD)
        setTextColor(couleur(ENCRE_ATTENUEE))
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(ctx, 8f) }
    }

    /**
     * La colonne d'un écran : le carton en fond, les marges de lecture. À
     * utiliser à la place d'un `setBackgroundColor("#F5F5F5")` à la main.
     */
    fun coque(vue: View, marge: Float = 16f) {
        val ctx = vue.context
        vue.setBackgroundColor(couleur(FOND))
        val m = dp(ctx, marge)
        vue.setPadding(m, m, m, m)
    }

    /** Une carte de papier prête à recevoir du contenu. */
    fun carte(ctx: Context, rembourrage: Float = 16f): LinearLayout = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        background = papier(ctx)
        val r = dp(ctx, rembourrage)
        setPadding(r, r, r, r)
        gravity = Gravity.START
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(ctx, 12f) }
    }
}
