package com.example.kreyolkeyboard.fuedem

import android.content.Context
import android.util.Log
import com.example.kreyolkeyboard.AccentTolerantMatcher
import com.example.kreyolkeyboard.MotsEcartes
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.carnet.Rarete
import com.example.kreyolkeyboard.carnet.Vivier
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import org.json.JSONArray
import kotlin.random.Random

/**
 * « Fuedem » : des lettres en rond, qu'on relie d'un trait pour écrire les mots
 * cachés. `Fuedem`, « fil », est au dictionnaire livré.
 *
 * Aucun actif préparé hors du téléphone : une roue se déduit du dictionnaire et
 * de la table de gloses, et ne peut donc jamais être en retard sur eux.
 * Kräizwuert et Wuertplaz, eux, ont des croisements à résoudre.
 *
 * Une **forme** est un mot tel que le dictionnaire l'écrit (« Haus », « sat ») :
 * c'est elle qu'on affiche et qu'on verse au carnet. Les lettres de la roue et
 * les tracés sont en minuscules : la majuscule des noms ne se trace pas.
 */

/**
 * À qui un mot s'adresse, du plus élémentaire au plus rare. [A1] et [A2] sont
 * les mots des manuels tels que le LOD les marque ; les autres se rangent par
 * leur rang, aux bornes de Kräizwuert et de Wuertplaz.
 */
enum class Tranche {
    A1, A2, COURANT, RARE, TRES_RARE;

    companion object {
        fun de(mot: Vivier.Mot): Tranche = when {
            mot.niveau == 0 -> A1
            mot.niveau == 1 -> A2
            mot.rang < Rarete.SEUIL_COMMUN -> COURANT
            mot.rang < Rarete.SEUIL_RARE -> RARE
            else -> TRES_RARE
        }
    }
}

/** Un mot jouable, sa fréquence dans le corpus et sa [tranche]. */
data class MotJouable(val forme: String, val frequence: Int, val tranche: Tranche = Tranche.COURANT)

/**
 * Une roue : ses [lettres] en minuscules (celles de [mot], le plus long), les
 * [cibles] à trouver, de la plus courte à la plus longue, et les mots [enPlus]
 * que ses lettres écrivent aussi sans être demandés.
 */
data class Roue(
    val mot: String,
    val lettres: List<Char>,
    val cibles: List<String>,
    val enPlus: Set<String>
)

object FuedemData {

    private const val TAG = "FuedemData"
    private const val DICTIONNAIRE = "luxemburgish_dict.json"
    const val LONGUEUR_MIN = 3
    const val LONGUEUR_MAX = 7

    /**
     * Ce que change la difficulté : la taille de la roue, le nombre de mots,
     * et leur [Tranche] (80.0.0). Jusque-là c'était la fréquence du corpus qui
     * choisissait, et 44 % des mots demandés en Facile étaient rares ou très
     * rares : un mot peut être fréquent dans la presse et inconnu d'un débutant.
     *
     * [tete] est la tranche la plus rare admise pour le mot de tête. [ordre]
     * dit dans quel ordre les autres mots sont pris, un groupe après l'autre,
     * au hasard dans un groupe ; une tranche absente n'est jamais demandée.
     * Les mots écartés restent acceptés, en plus.
     *
     * Pas de pourcentages comme dans Kräizwuert : tous les mots doivent
     * s'écrire avec les mêmes lettres. Facile admet six lettres parce que cinq
     * ne donnaient que 28 roues (`FuedemTest` redonne les comptes).
     */
    enum class Reglage(val lettres: IntRange, val mots: Int, val tete: Tranche, val ordre: List<Set<Tranche>>) {
        FACILE(5..6, 4, Tranche.A2, listOf(setOf(Tranche.A1), setOf(Tranche.A2), setOf(Tranche.COURANT))),
        NORMALE(6..7, 5, Tranche.COURANT, listOf(setOf(Tranche.A2, Tranche.COURANT), setOf(Tranche.A1))),
        DIFFICILE(7..7, 6, Tranche.RARE, listOf(setOf(Tranche.A1, Tranche.A2, Tranche.COURANT, Tranche.RARE)));

        /** Le mot peut-il être le mot de tête de ce niveau ? */
        fun admetEnTete(mot: MotJouable) = mot.forme.length in lettres && mot.tranche <= tete

        /** Le groupe de [ordre] où tombe [mot], ou -1 s'il ne se demande pas. */
        fun groupe(mot: MotJouable) = ordre.indexOfFirst { mot.tranche in it }

        companion object {
            fun pour(d: CrosswordDifficulty): Reglage = values()[d.ordinal]
        }
    }

    /**
     * Des mots courants dont la glose livrée, dans une langue au moins, porte
     * aussi un sens grossier (« Sak » : « sac, poches, couilles »). Ce jeu
     * affiche le sens **avant** le mot : ils ne s'y demandent pas. Ils restent
     * au dictionnaire et dans les autres jeux, contrairement à [MotsEcartes].
     */
    private val GLOSES_GROSSIERES = setOf(
        "fuer", "geess", "glidd", "hënner", "idiot", "jeep", "knascht", "kou",
        "mutsch", "peenis", "sak", "sau", "sauerei", "scheed", "schwanz",
        "topert", "tut", "vull", "wutz"
    )

    private var reserveCache: List<MotJouable>? = null
    private var langueCache: String? = null

    /** Les derniers mots de tête, pour ne pas revoir la même roue aussitôt. */
    private val recentes = ArrayDeque<String>()

    /**
     * Les mots jouables, du plus fréquent au plus rare : ceux du [Vivier] (des
     * noms, verbes, adjectifs et adverbes du LOD, sans leurs flexions) dont la
     * glose, dans la langue de l'écran, apprend quelque chose.
     *
     * De deux formes que la seule majuscule sépare (« Iessen » et « iessen »),
     * la plus élémentaire reste, puis la plus fréquente : un même tracé ne peut
     * pas valoir deux mots.
     *
     * Lit deux actifs et la table des gloses : **hors du fil principal**.
     */
    @Synchronized
    fun reserve(context: Context): List<MotJouable> {
        val langue = context.getString(R.string.langue_traductions)
        reserveCache?.takeIf { langue == langueCache }?.let { return it }
        return try {
            TranslationDictionary.charger(context)
            val brut = context.assets.open(DICTIONNAIRE).bufferedReader().use { it.readText() }
            val table = JSONArray(brut)
            val frequences = HashMap<String, Int>(table.length() * 2)
            for (i in 0 until table.length()) table.getJSONArray(i).let { frequences[it.getString(0)] = it.getInt(1) }
            Vivier.mots(context).asSequence()
                .mapNotNull { m -> frequences[m.forme]?.let { MotJouable(m.forme, it, Tranche.de(m)) } }
                .filter { it.forme.length in LONGUEUR_MIN..LONGUEUR_MAX && it.forme.all(Char::isLetter) }
                // Un sigle (« ADS ») ne s'écrit pas lettre à lettre.
                .filter { it.forme.drop(1).none(Char::isUpperCase) }
                .filter { it.forme.lowercase() !in GLOSES_GROSSIERES && !MotsEcartes.estGrossier(it.forme) }
                .filter { TranslationDictionary.estProposable(context, it.forme) }
                .filter { !TranslationDictionary.traduire(context, it.forme).isNullOrBlank() }
                .sortedWith(compareBy<MotJouable> { it.tranche }.thenByDescending { it.frequence })
                .distinctBy { it.forme.lowercase() }
                .sortedByDescending { it.frequence }
                .toList()
                .also { reserveCache = it; langueCache = langue }
        } catch (e: Exception) {
            Log.e(TAG, "Dictionnaire illisible : ${e.message}", e)
            emptyList()
        }
    }

    /**
     * Vrai si [mot] s'écrit avec [lettres], chacune ne servant qu'une fois. La
     * majuscule ne compte pas ; ä, ë, é, ö et ü sont des lettres à part entière.
     */
    fun sEcritAvec(mot: String, lettres: String): Boolean {
        val reste = lettres.lowercase().toMutableList()
        return mot.lowercase().all { reste.remove(it) }
    }

    /**
     * La roue du mot de tête [mot], ou `null` si ses lettres n'écrivent pas
     * assez de mots. Deux mots que seul un accent ou une majuscule sépare ne
     * sont jamais demandés ensemble : on ne saurait lequel la grille attend.
     */
    fun composer(reserve: List<MotJouable>, mot: String, reglage: Reglage, hasard: Random): Roue? {
        val possibles = reserve.filter { !it.forme.equals(mot, ignoreCase = true) && sEcritAvec(it.forme, mot) }
        val vus = hashSetOf(AccentTolerantMatcher.normalize(mot))
        val demandables = possibles.filter { reglage.groupe(it) >= 0 }
            .sortedWith(compareBy<MotJouable> { reglage.groupe(it) }.thenByDescending { it.frequence })
            .filter { vus.add(AccentTolerantMatcher.normalize(it.forme)) }
        val voulus = reglage.mots - 1
        if (demandables.size < voulus) return null
        // Mélangés puis rangés par groupe : le tri garde l'ordre du hasard.
        val choisis = demandables.shuffled(hasard).sortedBy { reglage.groupe(it) }.take(voulus).map { it.forme }
        val cibles = (choisis + mot).sortedWith(compareBy({ it.length }, { it.lowercase() }))
        val prises = cibles.mapTo(HashSet()) { it.lowercase() }
        return Roue(
            mot = mot,
            lettres = melanger(mot.lowercase().toList(), hasard),
            cibles = cibles,
            enPlus = possibles.map { it.forme }.filterTo(LinkedHashSet()) { prises.add(it.lowercase()) }
        )
    }

    /** Une roue au hasard, ou `null` si la réserve est vide. Hors du fil principal, voir [reserve]. */
    @Synchronized
    fun tirer(context: Context, difficulte: CrosswordDifficulty, hasard: Random = Random.Default): Roue? {
        val reglage = Reglage.pour(difficulte)
        val reserve = reserve(context)
        val roue = reserve
            .filter { reglage.admetEnTete(it) && it.forme !in recentes }
            .shuffled(hasard).asSequence()
            .mapNotNull { composer(reserve, it.forme, reglage, hasard) }.firstOrNull() ?: return null
        recentes.addLast(roue.mot)
        if (recentes.size > 20) recentes.removeFirst()
        return roue
    }

    /** Les [lettres] dans un autre ordre, qui n'est pas celui de départ. */
    fun melanger(lettres: List<Char>, hasard: Random = Random.Default): List<Char> {
        repeat(10) { lettres.shuffled(hasard).let { if (it != lettres) return it } }
        return lettres
    }
}

/** La partie, sans rien d'Android : ce qui est trouvé, donné, et ce que vaut un tracé. */
class FuedemSession(val roue: Roue) {

    /** Ce que vaut un tracé. */
    enum class Verdict { TROUVE, DEJA_TROUVE, EN_PLUS, DEJA_EN_PLUS, INCONNU }

    /** Les lettres dans l'ordre où la roue les montre ; « Mélanger » le change. */
    var ordre: List<Char> = roue.lettres
        private set

    /** Tracé en minuscules → forme du dictionnaire. Les cibles l'emportent. */
    private val formes = (roue.enPlus + roue.cibles).associateBy { it.lowercase() }

    private val donnees = HashMap<String, Int>()
    private val _trouves = LinkedHashSet<String>()
    private val _montres = LinkedHashSet<String>()
    private val _enPlus = LinkedHashSet<String>()

    /** Les mots reliés par le joueur, dans l'ordre, tels que le dictionnaire les écrit. */
    val trouves: Set<String> get() = _trouves
    /** Les mots que les indices ont écrits en entier : montrés, pas trouvés. */
    val montres: Set<String> get() = _montres
    /** Les mots justes que la grille ne demandait pas. */
    val enPlus: Set<String> get() = _enPlus

    var indices = 0
        private set

    val finie: Boolean get() = _trouves.size + _montres.size == roue.cibles.size

    fun resolu(mot: String): Boolean = mot in _trouves || mot in _montres

    /** Combien de lettres de [mot] les indices ont écrites. */
    fun lettresDonnees(mot: String): Int = donnees[mot] ?: 0

    /** Le mot du dictionnaire que [trace] écrit, ou `null` si la roue ne le connaît pas. */
    fun forme(trace: String): String? = formes[trace.lowercase()]

    /** Vrai si [trace] écrit un mot demandé qui manque encore. */
    fun attendu(trace: String): Boolean = forme(trace)?.let { it in roue.cibles && !resolu(it) } == true

    fun essayer(trace: String): Verdict {
        val forme = forme(trace) ?: return Verdict.INCONNU
        return when {
            forme !in roue.cibles -> if (_enPlus.add(forme)) Verdict.EN_PLUS else Verdict.DEJA_EN_PLUS
            resolu(forme) -> Verdict.DEJA_TROUVE
            else -> { _trouves.add(forme); Verdict.TROUVE }
        }
    }

    /**
     * Écrit la lettre suivante de [mot]. La dernière le résout, mais il est
     * alors montré et non trouvé : il ne donnera pas de carte.
     */
    fun donnerUneLettre(mot: String): Boolean {
        if (mot !in roue.cibles || resolu(mot)) return false
        val n = lettresDonnees(mot) + 1
        donnees[mot] = n
        indices++
        if (n >= mot.length) _montres.add(mot)
        return true
    }

    fun melanger(hasard: Random = Random.Default) {
        ordre = FuedemData.melanger(ordre, hasard)
    }
}
