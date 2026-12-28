package com.example.kreyolkeyboard.recompense

import android.app.AlertDialog
import android.content.Context
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.carnet.Rarete
import com.example.kreyolkeyboard.carnet.Widderhuelen
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty

/**
 * La jauge des cartes rares (81.0.0), demandée par le propriétaire : « un
 * joueur assidu qui ne joue que sur des niveaux faciles peut malgré tout
 * gagner des cartes rares et très rares ».
 *
 * Chaque partie rapporte des points selon ses étoiles et son niveau, chaque
 * mot acquis en révision aussi. Tous les [SEUIL] points, la carte surprise de
 * la pochette suivante est rare ; une fois sur [TRES_RARE_TOUTES_LES], elle
 * est très rare.
 *
 * - **Le palier ne se tire pas** (`GAMIFICATION-CARNET.md` § 10) : il est dû,
 *   et connu d'avance. Le hasard ne choisit que le mot.
 * - **La jauge ne redescend jamais** et ne compte pas les jours : une absence
 *   ne coûte rien.
 * - **[PLAFOND_DU_JOUR] points par jour au plus**, pour que revenir souvent
 *   compte plus qu'une seule longue journée.
 *
 * Sa mémoire est un fichier à elle, que la sauvegarde Android n'emporte pas
 * (`BackupRulesTest`) : c'est de la progression, elle reste sur l'appareil.
 */
object JaugeRare {

    const val SEUIL = 12
    const val TRES_RARE_TOUTES_LES = 4
    const val PLAFOND_DU_JOUR = 15
    const val POINTS_MAITRISE = 2

    private const val PREFS = "jauge_rare"
    private const val CLE_POINTS = "points"
    private const val CLE_DONNEES = "donnees"
    private const val CLE_JOUR = "jour"
    private const val CLE_POINTS_DU_JOUR = "points_du_jour"

    /** Où en est la jauge : les points gagnés en tout, et les cartes déjà données. */
    data class Etat(val points: Int, val donnees: Int, val duJour: Int = 0) {
        /** Le palier de la prochaine carte. */
        val palier: Rarete
            get() = if ((donnees + 1) % TRES_RARE_TOUTES_LES == 0) Rarete.TRES_RARE else Rarete.RARE

        /** Les points qui manquent ; 0 quand la carte attend sa pochette. */
        val manque: Int get() = ((donnees + 1) * SEUIL - points).coerceAtLeast(0)
        val prete: Boolean get() = manque == 0

        /** Le remplissage, de 0 à [SEUIL]. */
        val rempli: Int get() = SEUIL - manque.coerceAtMost(SEUIL)
        val journeePleine: Boolean get() = duJour >= PLAFOND_DU_JOUR
    }

    /**
     * Les points d'une partie : un par étoile, un de plus en Normal, le double
     * en Difficile. [cle] est celle de [Etoiles.noter], qui finit par le
     * niveau.
     */
    fun pointsPour(cle: String, etoiles: Int): Int = when {
        etoiles <= 0 -> 0
        cle.endsWith("_DIFFICILE") -> etoiles * 2
        cle.endsWith("_NORMALE") -> etoiles + 1
        else -> etoiles
    }

    /** Une grille de Wuertsich, jeu sans étoiles : 1 point en Facile, 2 en Normal, 3 en Difficile. */
    fun pointsDeGrille(niveau: CrosswordDifficulty): Int = niveau.ordinal + 1

    internal fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun etat(context: Context, jour: Int = Widderhuelen.aujourdHui()): Etat {
        val p = prefs(context)
        return Etat(
            p.getInt(CLE_POINTS, 0), p.getInt(CLE_DONNEES, 0),
            if (p.getInt(CLE_JOUR, Int.MIN_VALUE) == jour) p.getInt(CLE_POINTS_DU_JOUR, 0) else 0
        )
    }

    /** Verse [points], dans la limite du jour ; rend ce qui a vraiment été compté. */
    @Synchronized
    fun ajouter(context: Context, points: Int, jour: Int = Widderhuelen.aujourdHui()): Int {
        val e = etat(context, jour)
        val comptes = points.coerceIn(0, (PLAFOND_DU_JOUR - e.duJour).coerceAtLeast(0))
        if (comptes > 0) prefs(context).edit()
            .putInt(CLE_POINTS, e.points + comptes)
            .putInt(CLE_JOUR, jour)
            .putInt(CLE_POINTS_DU_JOUR, e.duJour + comptes)
            .apply()
        return comptes
    }

    /** Le palier de la carte due, ou `null` tant que la jauge n'est pas pleine. */
    fun carteDue(context: Context): Rarete? = etat(context).let { if (it.prete) it.palier else null }

    /** La carte due vient d'être versée au carnet : la jauge repart, avec ses points en trop. */
    @Synchronized
    fun carteDonnee(context: Context) {
        val p = prefs(context)
        p.edit().putInt(CLE_DONNEES, p.getInt(CLE_DONNEES, 0) + 1).apply()
    }

    /** « 💎 Encore 3 points avant une carte rare », ou la carte qui attend. */
    fun texte(context: Context, etat: Etat = etat(context)): String {
        val tres = etat.palier == Rarete.TRES_RARE
        return if (etat.prete) context.getString(if (tres) R.string.jauge_tres_rare_prete else R.string.jauge_rare_prete)
        else context.resources.getQuantityString(
            if (tres) R.plurals.jauge_tres_rare_encore else R.plurals.jauge_rare_encore, etat.manque, etat.manque
        )
    }

    /** Le même texte sans le 💎, là où le [PetitTube] dessine déjà la jauge. */
    fun texteNu(context: Context, etat: Etat = etat(context)): String = texte(context, etat).removePrefix("💎").trim()

    /** Comment la jauge se remplit, au toucher de sa ligne. */
    fun expliquer(context: Context) {
        AlertDialog.Builder(context)
            .setTitle(R.string.jauge_titre)
            .setMessage(
                texte(context) + "\n\n" +
                    context.getString(R.string.jauge_regle, SEUIL, TRES_RARE_TOUTES_LES, PLAFOND_DU_JOUR) + "\n\n" +
                    context.getString(R.string.jauge_du_jour, etat(context).duJour, PLAFOND_DU_JOUR)
            )
            .setPositiveButton(R.string.fermer, null)
            .show()
    }
}
