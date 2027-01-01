package com.example.kreyolkeyboard.chemin

import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import java.util.Calendar

/**
 * La nuit sur la carte du chemin, à l'heure du téléphone (demande du
 * propriétaire, 2026-12-28).
 *
 * **Au Luxembourg, une heure fixe serait fausse.** Le soleil se couche vers
 * 16 h 35 à la mi-décembre et vers 21 h 40 à la mi-juin : cinq heures
 * d'écart. L'idée vient de KreyolKeyb (leur `1b2db8b3`, 27.38.0), où la nuit
 * tombe à 18 h 30 toute l'année parce que la Guadeloupe, elle, ne bouge que
 * d'une heure et quart ; ici il faut une table.
 *
 * Elle tient en douze lignes : le crépuscule civil à Luxembourg-Ville
 * (49,61 N, 6,13 E) le 15 de chaque mois, calculé une fois pour toutes, et la
 * ligne droite entre deux 15. Ni position demandée, ni réseau : le pays tient
 * dans 80 km, et un quart d'heure d'erreur au bout du pays ne se voit pas sur
 * une carte qui s'assombrit.
 *
 * **Le crépuscule civil et non le coucher** : la carte s'éteint quand il fait
 * vraiment sombre, une demi-heure à trois quarts d'heure après le soleil, et
 * se rallume de même avant son lever. Pour mémoire, le soleil lui-même se
 * couche à 17 h 02 à la mi-janvier et à 20 h 44 à la mi-juin, heure d'hiver.
 *
 * La table est en **heure d'hiver** (UTC+1) ; l'heure d'été du téléphone s'y
 * ajoute au moment de la lecture. C'est bien l'heure du téléphone qui décide,
 * et non celle du pays : la carte doit s'assombrir quand il fait nuit chez la
 * personne qui la regarde.
 */
internal object Nuit {

    /** La fin du crépuscule civil du matin, le 15 du mois, en minutes (UTC+1). */
    private val LEVER = intArrayOf(
        470, 433, 378, 311, 253, 224, 243, 290, 338, 384, 431, 467
    )

    /** Sa tombée du soir, de même : 17 h 39 en janvier, 21 h 28 en juin. */
    private val TOMBEE = intArrayOf(
        1059, 1106, 1151, 1201, 1251, 1288, 1280, 1231, 1163, 1099, 1049, 1033
    )

    /** L'horloge, remplaçable par les tests. */
    var maintenant: () -> Calendar = { Calendar.getInstance() }

    private fun minute(c: Calendar) = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)

    /** L'heure d'été du téléphone, en minutes : la table est en heure d'hiver. */
    private fun ete(c: Calendar) = c.get(Calendar.DST_OFFSET) / 60_000

    /**
     * La valeur du jour, prise dans [table] : celle du mois au 15, et la ligne
     * droite entre deux 15. Le mois vaut 30,4 jours, ce qui suffit largement :
     * d'un mois au suivant, la tombée ne bouge que de trois quarts d'heure au
     * plus, en mars et en septembre.
     */
    private fun duJour(table: IntArray, c: Calendar): Int {
        val rang = (c.get(Calendar.MONTH) + (c.get(Calendar.DAY_OF_MONTH) - 15) / 30.4f + 12f) % 12f
        val mois = rang.toInt() % 12
        val part = rang - rang.toInt()
        return Math.round(table[mois] + (table[(mois + 1) % 12] - table[mois]) * part)
    }

    /** Le petit jour, en minutes depuis minuit, heure du téléphone. */
    fun lever(c: Calendar = maintenant()): Int = duJour(LEVER, c) + ete(c)

    /** La tombée de la nuit, de même. */
    fun tombee(c: Calendar = maintenant()): Int = duJour(TOMBEE, c) + ete(c)

    fun ilFaitNuit(c: Calendar = maintenant()): Boolean =
        minute(c).let { it >= tombee(c) || it < lever(c) }

    /** Combien de millisecondes avant que la nuit tombe ou se lève. */
    fun avantLaBascule(c: Calendar = maintenant()): Long {
        val m = minute(c)
        val lever = lever(c)
        val tombee = tombee(c)
        val borne = when {
            m < lever -> lever
            m < tombee -> tombee
            else -> lever + 24 * 60
        }
        return (borne - m) * 60_000L - c.get(Calendar.SECOND) * 1000L - c.get(Calendar.MILLISECOND)
    }

    /**
     * Le clair de lune : les couleurs du jour à demi éteintes, puis tirées
     * vers le bleu.
     *
     * Un filtre posé sur les pinceaux, et non une seconde palette : la carte
     * a six papiers, dix-huit verts, deux terres, quatre toits et autant
     * d'eaux, et une couleur ajoutée plus tard aurait manqué sa jumelle de
     * nuit sans que rien ne le dise. Il ne coûte pas de calque : sur une
     * couleur unie, il se réduit à une autre couleur unie. Aucun décalage
     * dans la matrice, donc le noir des ombres reste noir.
     *
     * « Nuit claire » (choix du propriétaire sur maquette, 2027-01-01) : à
     * 0,26 / 0,39 / 0,49, la première version était trop sombre, et la neige,
     * l'eau et la forêt s'y confondaient.
     */
    val filtre = ColorMatrixColorFilter(
        ColorMatrix().apply {
            setSaturation(0.72f)
            postConcat(ColorMatrix().apply { setScale(0.45f, 0.56f, 0.68f, 1f) })
        }
    )

    /**
     * Le même clair de lune, moins profond, pour ce qui s'envole : pétales,
     * feuilles et flocons sont au-dessus des arbres, donc en pleine lune.
     * Sous [filtre], une volée de nuit ne se voyait pas.
     */
    val filtreDuCiel = ColorMatrixColorFilter(
        ColorMatrix().apply {
            setSaturation(0.8f)
            postConcat(ColorMatrix().apply { setScale(0.58f, 0.68f, 0.82f, 1f) })
        }
    )

    /** Le papier des étiquettes et leur encre : clair sur sombre, la nuit. */
    val papier = Color.parseColor("#1B2A38")
    val encre = Color.parseColor("#F3EBD8")
    val encreAttenuee = Color.parseColor("#AEB8BF")
    /** Le vert du gain, éclairci : celui du jour s'éteint sur le papier de nuit. */
    val vert = Color.parseColor("#6FD39A")
    /** Le fond derrière la carte, vu à ses deux bouts. */
    val fond = Color.parseColor("#1F2F3C")
    /** Une lampe de maison, une lanterne, une fenêtre : la même lumière chaude. */
    val lampe = Color.parseColor("#FFD27A")
    val lune = Color.parseColor("#E6EEF5")
    /** Un jalon fermé la nuit : éteint, mais son cadenas se lit encore. */
    val creux = Color.parseColor("#7C8790")
    /** Une étoile gagnée : l'or du jour, éclairci pour la nuit. */
    val etoile = Color.parseColor("#F2C94C")
    /** Une étoile encore à prendre : la grise du jour disparaîtrait. */
    val etoileVide = Color.parseColor("#B9B2A4")
}
