package com.example.kreyolkeyboard.gamification

import android.content.Context
import kotlin.random.Random

/**
 * Le tirage du mot du jour : un mot courant que l'utilisateur n'a pas encore
 * écrit.
 *
 * Jusqu'ici le tirage était uniforme sur tout le dictionnaire. Mesuré sur
 * l'actif livré, 33 097 des 42 097 formes sont au-delà du rang 9 000 : **79 %
 * des jours sortaient un mot que personne n'écrit**, du genre
 * `mpower-satellittekommunikatiounssystem`. Tant que le mot du jour n'était
 * qu'une curiosité à lire, cela se défendait. Dès qu'on en fait quelque chose
 * à écrire, il faut qu'il soit écrivable.
 *
 * Quatre choix portent le reste :
 *
 * - **Les bandes sont celles de la rareté du carnet** (`Rarete.pourRang`,
 *   seuils 3 000 / 6 500 / 9 000). L'appli n'a qu'une seule hiérarchie de
 *   fréquence ; en inventer une deuxième ici ferait deux échelles qui se
 *   contrediraient, comme les deux échelles de niveaux d'avant la 10.19.0.
 * - **Une bande s'épuise avant que la suivante s'ouvre.** Le mot du jour suit
 *   donc la progression de celui qui écrit, du courant vers le rare, sans
 *   qu'aucun palier ne soit annoncé ni qu'aucun réglage soit à toucher. Celui
 *   qui n'a encore rien écrit reçoit les mots les plus utiles ; celui qui a
 *   déjà écrit les trois mille premiers reçoit les suivants.
 * - **Le mot est figé pour la journée**, et la graine de date n'y suffit plus.
 *   Elle suffisait quand la réserve était tout le dictionnaire ; maintenant la
 *   réserve change à l'instant précis où l'utilisateur écrit le mot du jour,
 *   et le même tirage rendrait un autre mot à la réouverture de l'appli, le
 *   jour même. Ce qui est tiré est donc retenu.
 * - **Il est retenu dans un fichier de préférences à lui**, que la sauvegarde
 *   Android n'emporte pas : `backup_rules.xml` et `data_extraction_rules.xml`
 *   n'incluent que `kreyol_clavier_prefs` et `lux_keyboard_prefs`. Ce mot est
 *   déduit de ce qui a été tapé, c'est donc une trace de frappe : elle reste
 *   sur l'appareil, comme la référence de [com.example.kreyolkeyboard.carnet.PreuveDeFrappe].
 *
 * [choisir] ne dépend pas d'Android et se teste tel quel ; [duJour] n'ajoute
 * que la mémoire du jour.
 */
object MotDuJour {

    /**
     * La fin de chaque bande de rang, dans l'ordre où on les épuise : les
     * communes, les peu communes, les rares. Au-delà, le tirage rend `null` et
     * l'appelant retombe sur l'ancien, celui de tout le dictionnaire : avoir
     * écrit les neuf mille premiers mots est un exploit, pas une impasse.
     */
    val BANDES = intArrayOf(3000, 6500, 9000)

    /**
     * Le nom gravé en or sur sa pochette, à la place de celui du jeu imprimé
     * (choisi par le propriétaire le 2026-12-14).
     *
     * Il est formé comme les noms des jeux, et sa liaison `Dages-` est celle
     * que le LOD emploie dans `Dagesuerdnung`, l'ordre du jour ; `Dag` et
     * `Wuert` y sont attestés tous les deux. **Le composé, lui, ne l'est
     * pas : il a été écrit ici et attend la relecture d'une locutrice.** Dix
     * signes, comme [com.example.kreyolkeyboard.carnet.Dechirure.TITRE], donc
     * il tient dans la largeur du sachet.
     */
    const val TITRE_POCHETTE = "Dageswuert"

    private const val PREFS = "lux_mot_du_jour"
    private const val CLE_DATE = "date"
    private const val CLE_MOT = "mot"
    private const val CLE_OUVERTE = "ouverte"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /**
     * Le mot à proposer parmi [formes], **données par rang croissant**, en
     * écartant celles de [ecrits] (comparées en minuscules, comme les clés du
     * fichier d'usage) et tout ce que [proposable] refuse.
     *
     * Rend `null` si toutes les bandes sont épuisées, ou si [formes] est vide :
     * un dictionnaire illisible ne doit pas faire disparaître la carte du mot
     * du jour, seulement la faire retomber sur son ancien tirage.
     */
    fun choisir(
        formes: List<String>,
        ecrits: Set<String>,
        proposable: (String) -> Boolean,
        graine: Long
    ): String? {
        var debut = 0
        for (fin in BANDES) {
            if (debut >= formes.size) break
            val reserve = ArrayList<String>()
            for (i in debut until minOf(fin, formes.size)) {
                val forme = formes[i]
                if (forme.lowercase() !in ecrits && proposable(forme)) reserve.add(forme)
            }
            if (reserve.isNotEmpty()) return reserve[Random(graine).nextInt(reserve.size)]
            debut = fin
        }
        return null
    }

    /**
     * Vrai si la pochette du mot retenu a déjà été déchirée.
     *
     * Tant qu'elle ne l'est pas, l'accueil montre la pochette et non le mot :
     * c'est en l'ouvrant qu'on le découvre.
     */
    fun estOuverte(context: Context): Boolean =
        prefs(context).getBoolean(CLE_OUVERTE, false)

    /** Note que la pochette du mot retenu vient d'être ouverte. */
    fun marquerOuverte(context: Context) {
        prefs(context).edit().putBoolean(CLE_OUVERTE, true).apply()
    }

    /**
     * Faut-il tirer un mot neuf ?
     *
     * **Une pochette non ouverte attend**, même plusieurs jours : c'est la
     * règle de l'Adventskalenner, où une case oubliée attend l'Épiphanie. Rien
     * ne se perd et rien ne compte les jours de suite. Le jour ne fait donc
     * avancer le mot que s'il a été ouvert.
     */
    fun faudraTirer(dateRetenue: String?, aujourdHui: String, ouverte: Boolean): Boolean =
        dateRetenue == null || (ouverte && dateRetenue != aujourdHui)

    /**
     * Le mot du jour de [date] (`yyyy-MM-dd`) : celui déjà retenu tant que sa
     * pochette attend ou que le jour n'a pas tourné, sinon un nouveau tirage,
     * retenu au passage avec sa pochette scellée.
     *
     * Lit et écrit des préférences, donc **hors du fil principal**, comme tout
     * ce que lit la carte de l'accueil.
     */
    fun duJour(
        context: Context,
        date: String,
        formes: List<String>,
        ecrits: Set<String>,
        proposable: (String) -> Boolean
    ): String? {
        val prefs = prefs(context)
        val retenu = prefs.getString(CLE_MOT, null)?.takeIf { it.isNotEmpty() }
        val aTirer = faudraTirer(
            prefs.getString(CLE_DATE, null)?.takeIf { retenu != null },
            date,
            prefs.getBoolean(CLE_OUVERTE, false)
        )
        if (!aTirer && retenu != null) return retenu
        val mot = choisir(formes, ecrits, proposable, date.hashCode().toLong()) ?: return retenu
        prefs.edit()
            .putString(CLE_DATE, date)
            .putString(CLE_MOT, mot)
            .putBoolean(CLE_OUVERTE, false)
            .apply()
        return mot
    }
}
