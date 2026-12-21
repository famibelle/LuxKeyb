package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.carnet.Pochette
import com.example.kreyolkeyboard.crossword.Fanfare

/**
 * Ce que Wuertlück et Wuertmix montrent d'un niveau à thème du chemin : une
 * ligne « 🗺️ Niveau 6 · Famille : 1 / 3 » sous les chances du bonus, et une
 * pastille « Objectif atteint ! » au mot qui le remplit. Hors du chemin, la
 * ligne reste cachée et rien ne change dans le jeu.
 */
object CheminEnJeu {

    /** Le vert du chemin, sur une pastille bordée de vert tendre. */
    val STYLE = Fanfare.Style(
        titre = 0xFFFFFFFF.toInt(),
        sousTitre = 0xFFE0F2F1.toInt(),
        fond = 0xFF00695C.toInt(),
        bord = 0xFFA5D6A7.toInt(),
        italique = false
    )

    fun ligne(ctx: Context): TextView = TextView(ctx).apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = 12 }
        textSize = 13f
        setTypeface(null, Typeface.BOLD)
        gravity = Gravity.CENTER
        setTextColor(Color.parseColor("#00695C"))
        visibility = View.GONE
    }

    private fun texte(ctx: Context, a: Chemin.Avancee): String =
        ctx.getString(R.string.chemin_en_jeu, a.niveau, a.titre, minOf(a.trouves, a.objectif), a.objectif) +
            if (a.atteint) "  ✓" else ""

    fun majLigne(tv: TextView?, prefixe: String) {
        tv ?: return
        val a = Chemin.avancee(tv.context, prefixe)
        tv.visibility = if (a == null) View.GONE else View.VISIBLE
        if (a != null) tv.text = texte(tv.context, a)
    }

    /**
     * Un mot trouvé : la ligne avance, et si ce mot remplit l'objectif, rend
     * de quoi poser la pastille (hôte, ancre, hauteur), sinon `null`.
     */
    fun apresMot(tv: TextView?, prefixe: String, forme: String): ((ViewGroup, View, Float) -> View)? {
        val ctx = tv?.context ?: return null
        val a = Chemin.motTrouve(ctx, prefixe, forme) ?: return null
        tv.visibility = View.VISIBLE
        tv.text = texte(ctx, a)
        if (a.trouves != a.objectif) return null
        return { hote, ancre, hauteur ->
            Fanfare.afficher(
                hote, ancre, ctx.getString(R.string.chemin_objectif_atteint),
                ctx.getString(R.string.chemin_objectif_mots, a.objectif, a.titre),
                STYLE, !Pochette.animationsReduites(ctx), hauteur
            )
        }
    }
}
