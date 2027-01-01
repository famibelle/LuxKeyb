package com.example.kreyolkeyboard.chemin

import android.content.Context

/**
 * Le chemin des niveaux : une route à travers le pays, une région par monde.
 *
 * Chaque niveau est une partie d'un jeu qui donne des étoiles, à une
 * difficulté fixée. Une étoile ouvre le niveau suivant ; un niveau se rejoue
 * quand on veut, pour en gagner plus, et rejouer c'est revoir ses mots. Après
 * le niveau le plus difficile de chaque monde vient un niveau « pour
 * souffler », en facile.
 *
 * Le chemin ne propose qu'un ordre : en dehors de lui, les jeux restent tous
 * ouverts, à toutes les difficultés (GAMIFICATION-CARNET.md §10). Rien ne se
 * perd avec le temps, rien ne se tire au hasard.
 *
 * Les étoiles arrivent par [surEtoiles], appelé par
 * [com.example.kreyolkeyboard.recompense.Etoiles.noter] : chaque jeu note
 * déjà ses étoiles par une clé « jeu_DIFFICULTÉ » ; quand cette clé est celle
 * du niveau lancé depuis le chemin, le niveau les garde.
 */
object Chemin {

    /** Les régions, du premier monde au dernier. Leurs noms sont luxembourgeois dans toutes les langues. */
    enum class Monde(val nom: String, val couleurHaut: Long, val couleurBas: Long) {
        GUTTLAND("Guttland", 0xFFFFF8E1, 0xFFFFF3C4),
        MELLERDALL("Mëllerdall", 0xFFE8F5E9, 0xFFFFF8E1),
        EISLEK("Éislek", 0xFFE0F2F1, 0xFFE8F5E9),
        MUSEL("Musel", 0xFFE3F2FD, 0xFFE0F2F1),
        MINETT("Minett", 0xFFFBE9E7, 0xFFE3F2FD),
        STAD("Stad", 0xFFEDE7F6, 0xFFFBE9E7)
    }

    /**
     * Les six jalons de chaque région, dans l'ordre où on les traverse.
     *
     * Ce sont de vrais lieux du pays, nommés en luxembourgeois comme les
     * paysages du carnet, dont la moitié vient telle quelle ([Lieu] dans
     * `carnet/Paysages.kt`) : la carte du voyage et la fenêtre des cartes
     * parlent alors du même pays. Les autres sont des villes et des sites que
     * le carnet ne peint pas encore ; ils ne sont écrits qu'ici, et restent à
     * faire relire par quelqu'un qui parle la langue, comme ceux du carnet.
     *
     * Un jalon porte un nom, rien de plus : rien n'est promis sur place, et
     * aucun lieu n'a besoin d'être peint pour être traversé.
     */
    private val LIEUX: List<List<String>> = listOf(
        listOf("Miersch", "Huelmes", "Ansebuerg", "Useldeng", "Mamer", "Nouspelt"),
        listOf("Iechternach", "Bäerdref", "Hohllay", "Kallektuffquell", "Wollefsschlucht", "Schéissendëmpel"),
        listOf("Veianen", "Klierf", "Esch-Sauer", "Stauséi", "Ourdall", "Conzefenn"),
        listOf("Réimech", "Haff Réimech", "Gréiwemaacher", "Wuermeldeng", "Éinen", "Schengen"),
        listOf("Belval", "Esch-Uelzecht", "Déifferdeng", "Diddeleng", "Rëmeleng", "Ellergronn"),
        listOf("Rout Bréck", "Péitrusdall", "Breedewee", "Neimënster", "Pafendall", "Gëlle Fra")
    )

    /**
     * Un jeu du chemin : son nom (celui du hub) et le début de sa clé
     * d'étoiles. Wuertriet et Wuertsich n'y sont pas : le premier compte ses
     * étoiles au mot, le second n'en donne pas.
     */
    enum class JeuDuChemin(val nom: String, val prefixe: String) {
        WUERTLUECK("Wuertlück", "wuertlueck"),
        KRAIZWUERT("Kräizwuert", "kraizwuert"),
        ZUELWUERT("Zuelwuert", "zuelwuert"),
        WUERTPLAZ("Wuertplaz", "wuertplaz"),
        WUERTMIX("Wuertmix", "wuertmix"),
        // Le début de clé garde l'ancien nom du jeu, Sazmix.
        OUERWUERT("Ouerwuert", "sazmix")
    }

    /** Les difficultés, dans l'ordre des trois boutons de chaque jeu. */
    enum class Palier(val nomCle: String) { FACILE("FACILE"), NORMALE("NORMALE"), DIFFICILE("DIFFICILE") }

    data class Niveau(
        /** De 1 au dernier, dans l'ordre du chemin. */
        val numero: Int,
        val monde: Monde,
        /** Le lieu du pays où le jalon se pose, écrit sous son jeton. */
        val lieu: String,
        val jeu: JeuDuChemin,
        val palier: Palier,
        /** Le niveau facile qui suit le plus difficile de son monde. */
        val pourSouffler: Boolean,
        /** Le thème de l'objectif ([ThemesDuChemin]), pour Wuertlück et Wuertmix. */
        val theme: String? = null
    ) {
        /** La clé d'étoiles que le jeu note à la fin d'une partie de ce niveau. */
        val cle: String get() = jeu.prefixe + "_" + palier.nomCle
    }

    const val PAR_MONDE = 6

    /** Les étoiles d'un niveau, au plus. */
    const val etoilesMax = 3

    /** Le rang du niveau pour souffler dans son monde : juste après le plus difficile. */
    const val RANG_SOUFFLE = 4

    /**
     * Les paliers de chaque monde, rang par rang. La difficulté monte de monde
     * en monde ; le rang 3 est le sommet de chacun, le rang 4 la respiration.
     */
    private val PALIERS: List<List<Palier>> = run {
        val f = Palier.FACILE; val n = Palier.NORMALE; val d = Palier.DIFFICILE
        listOf(
            listOf(f, f, n, n, f, n),
            listOf(f, n, n, d, f, n),
            listOf(n, n, d, d, f, n),
            listOf(n, n, d, d, f, n),
            listOf(n, d, d, d, f, n),
            listOf(n, d, d, d, f, d)
        )
    }

    /**
     * Le jeu de chaque niveau, rang par rang, jamais deux fois le même de
     * suite. L'ordre est écrit et non tiré d'une rotation : il suit ce que
     * chaque jeu demande de savoir.
     *
     * Wuertplaz se joue sans connaître un mot : il ouvre la route. Ouerwuert,
     * des phrases à l'oreille, attend la deuxième région. Kräizwuert est le
     * seul où l'on écrit les mots de mémoire, accents compris : il n'arrive
     * que dans la quatrième, d'abord en facile, et ferme le voyage.
     */
    private val JEUX: List<List<JeuDuChemin>> = run {
        val l = JeuDuChemin.WUERTLUECK; val z = JeuDuChemin.ZUELWUERT
        val p = JeuDuChemin.WUERTPLAZ; val m = JeuDuChemin.WUERTMIX
        val o = JeuDuChemin.OUERWUERT; val k = JeuDuChemin.KRAIZWUERT
        listOf(
            listOf(l, p, z, p, m, l),
            listOf(o, p, m, l, z, o),
            listOf(m, l, o, z, p, m),
            listOf(o, z, p, m, k, o),
            listOf(p, m, l, o, z, k),
            listOf(l, o, z, p, m, k)
        )
    }

    /** Les mots à trouver dans le thème d'un niveau. */
    const val OBJECTIF = 3

    /** Combien de questions ou de mots d'une manche les jeux prennent dans le thème. */
    const val DANS_LA_MANCHE = 5

    /**
     * Le thème de chaque niveau de Wuertlück et de Wuertmix, choisi pour
     * avoir assez de mots à sa difficulté. Le premier niveau n'en a pas :
     * on commence simplement.
     */
    private val THEMES = mapOf(
        5 to "famille", 6 to "famille", 9 to "meteo", 10 to "metiers",
        13 to "repas", 14 to "loisirs", 18 to "loisirs", 22 to "sante",
        26 to "transports", 27 to "temps", 31 to "calendrier", 35 to "ecole"
    )

    val NIVEAUX: List<Niveau> = Monde.values().flatMapIndexed { m, monde ->
        (0 until PAR_MONDE).map { rang ->
            val i = m * PAR_MONDE + rang
            Niveau(
                numero = i + 1,
                monde = monde,
                lieu = LIEUX[m][rang],
                jeu = JEUX[m][rang],
                palier = PALIERS[m][rang],
                pourSouffler = rang == RANG_SOUFFLE,
                theme = THEMES[i + 1]
            )
        }
    }

    fun niveau(numero: Int): Niveau? = NIVEAUX.getOrNull(numero - 1)

    // ---- Ce qui est gardé : les étoiles de chaque niveau et le niveau lancé.

    private const val PREFS = "chemin"
    private const val EN_COURS = "en_cours"
    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun etoiles(ctx: Context, numero: Int): Int = prefs(ctx).getInt("n_$numero", 0)

    /** Les étoiles de tout le chemin, celles du compteur en tête. */
    fun total(ctx: Context): Int = NIVEAUX.sumOf { etoiles(ctx, it.numero) }

    fun totalDuMonde(ctx: Context, monde: Monde): Int =
        NIVEAUX.filter { it.monde == monde }.sumOf { etoiles(ctx, it.numero) }

    /** Ouvert : le premier niveau, et tout niveau dont le précédent a au moins une étoile. */
    fun ouvert(ctx: Context, numero: Int): Boolean =
        numero == 1 || (numero in 2..NIVEAUX.size && etoiles(ctx, numero - 1) > 0)

    fun mondeOuvert(ctx: Context, monde: Monde): Boolean =
        ouvert(ctx, monde.ordinal * PAR_MONDE + 1)

    /** Le niveau où l'on en est : le premier ouvert sans étoile, sinon le dernier. */
    fun actuel(ctx: Context): Int =
        NIVEAUX.firstOrNull { ouvert(ctx, it.numero) && etoiles(ctx, it.numero) == 0 }?.numero ?: NIVEAUX.size

    /** Le niveau lancé depuis le chemin, s'il y en a un en cours. */
    fun enCours(ctx: Context): Niveau? = niveau(prefs(ctx).getInt(EN_COURS, 0))

    /** Lance [numero] : les étoiles du jeu iront à ce niveau jusqu'à [quitter]. */
    fun lancer(ctx: Context, numero: Int) {
        if (niveau(numero) != null && ouvert(ctx, numero)) {
            prefs(ctx).edit().putInt(EN_COURS, numero).remove(TROUVES).apply()
        }
    }

    fun quitter(ctx: Context) {
        prefs(ctx).edit().remove(EN_COURS).remove(TROUVES).apply()
    }

    // ---- L'objectif à thème : les mots du thème trouvés dans la partie en cours.

    private const val TROUVES = "trouves"

    /** Le niveau en cours, s'il a un thème et que [prefixe] est son jeu. */
    private fun niveauAThemePour(ctx: Context, prefixe: String): Niveau? =
        enCours(ctx)?.takeIf { it.theme != null && it.jeu.prefixe == prefixe }

    /** Les mots du thème à faire passer devant dans la manche de [prefixe], ou `null`. */
    fun themeDemande(ctx: Context, prefixe: String): List<String>? =
        niveauAThemePour(ctx, prefixe)?.let { ThemesDuChemin.formes(ctx, it.theme!!) }

    /** Une partie commence : l'objectif repart de zéro. */
    fun nouvellePartie(ctx: Context) {
        prefs(ctx).edit().remove(TROUVES).apply()
    }

    /** L'avancée de l'objectif : trouvés, à trouver, et le titre du thème. */
    data class Avancee(val niveau: Int, val trouves: Int, val objectif: Int, val titre: String) {
        val atteint: Boolean get() = trouves >= objectif
    }

    fun avancee(ctx: Context, prefixe: String): Avancee? {
        val niveau = niveauAThemePour(ctx, prefixe) ?: return null
        val n = prefs(ctx).getStringSet(TROUVES, emptySet())!!.size
        return Avancee(niveau.numero, n, OBJECTIF, ThemesDuChemin.titre(ctx, niveau.theme!!))
    }

    /**
     * Un mot trouvé dans [prefixe]. S'il est du thème du niveau en cours et
     * pas encore compté, l'objectif avance. Rend l'avancée si elle a changé.
     */
    fun motTrouve(ctx: Context, prefixe: String, forme: String): Avancee? {
        val niveau = niveauAThemePour(ctx, prefixe) ?: return null
        val cle = forme.lowercase()
        if (cle !in ThemesDuChemin.mots(ctx, niveau.theme!!)) return null
        val deja = prefs(ctx).getStringSet(TROUVES, emptySet())!!
        if (cle in deja) return null
        prefs(ctx).edit().putStringSet(TROUVES, deja + cle).apply()
        return avancee(ctx, prefixe)
    }

    /**
     * La difficulté à ouvrir pour le jeu [prefixe], s'il est lancé depuis le
     * chemin : 1 facile, 2 normal, 3 difficile, comme les `level` des jeux.
     */
    fun difficulteDemandee(ctx: Context, prefixe: String): Int? =
        enCours(ctx)?.takeIf { it.jeu.prefixe == prefixe }?.let { it.palier.ordinal + 1 }

    /**
     * Les étoiles d'une partie, venues de `Etoiles.noter`. Gardées par le
     * niveau en cours si la clé est la sienne, et seulement si c'est mieux.
     * Rend vrai si le niveau a gagné des étoiles.
     */
    fun surEtoiles(ctx: Context, cle: String, etoiles: Int): Boolean {
        val niveau = enCours(ctx) ?: return false
        if (niveau.cle != cle) return false
        var gagnees = etoiles
        if (niveau.theme != null) {
            // Un niveau à thème se gagne par son objectif, qui vaut au moins
            // une étoile ; la partie suivante repart de zéro.
            val atteint = prefs(ctx).getStringSet(TROUVES, emptySet())!!.size >= OBJECTIF
            nouvellePartie(ctx)
            if (!atteint) return false
            gagnees = maxOf(1, etoiles)
        }
        val avant = etoiles(ctx, niveau.numero)
        if (gagnees <= avant) return false
        val apres = gagnees.coerceAtMost(3)
        prefs(ctx).edit()
            .putInt("n_${niveau.numero}", apres)
            .putString(GAIN, "${niveau.numero}:$avant:$apres")
            .apply()
        return true
    }

    private const val GAIN = "gain"

    /**
     * Ce qu'une partie a fait gagner au chemin, à fêter au retour (67.0.0) :
     * les étoiles du [numero] passées de [avant] à [apres].
     */
    data class Gain(val numero: Int, val avant: Int, val apres: Int) {
        /** Le niveau est franchi pour la première fois. */
        val franchi: Boolean get() = avant == 0 && apres > 0

        /** Le dernier niveau d'une région, franchi : la suivante s'ouvre. */
        val ouvreUneRegion: Boolean
            get() = franchi && numero % PAR_MONDE == 0 && numero < NIVEAUX.size

        /** La région qui s'ouvre, s'il y en a une. */
        val region: Monde? get() = if (ouvreUneRegion) Monde.values().getOrNull(numero / PAR_MONDE) else null
    }

    /** Le dernier gain, rendu une seule fois : il est effacé en le lisant. */
    fun prendreGain(ctx: Context): Gain? {
        val brut = prefs(ctx).getString(GAIN, null) ?: return null
        prefs(ctx).edit().remove(GAIN).apply()
        val (n, a, b) = brut.split(":").mapNotNull { it.toIntOrNull() }.takeIf { it.size == 3 } ?: return null
        return Gain(n, a, b)
    }
}
