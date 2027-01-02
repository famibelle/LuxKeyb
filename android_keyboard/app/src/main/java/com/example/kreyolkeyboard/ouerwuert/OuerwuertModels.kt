package com.example.kreyolkeyboard.ouerwuert

import android.content.Context
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.cloze.ClozeData
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import kotlin.random.Random

/**
 * Une phrase à remettre dans l'ordre.
 *
 * Elle vient des phrases de Wuertlück : vraies, traduites, et enregistrées
 * par le LOD. Le jeu n'ajoute donc aucune donnée à l'appli.
 */
data class Phrase(
    /** Les mots dans l'ordre, le premier sans la majuscule qui le trahirait. */
    val mots: List<String>,
    /** Le signe qui la ferme : il reste écrit, il ne se place pas. */
    val fin: String,
    /** Le mot que la phrase illustre : c'est lui qui devient une carte. */
    val reponse: String,
    val traductions: Map<String, String>,
    /** L'enregistrement de la phrase sur lod.lu. */
    val son: String,
    /** L'ordre des tuiles sur la table. */
    val melange: List<Int> = mots.indices.toList(),
    /** Les mots qui se répondent, par langue de traduction. Une langue peut manquer. */
    val liens: Map<String, List<Lien>> = emptyMap(),
    /** En difficile, un mot venu d'une autre phrase, à ne pas poser. */
    val intrus: String? = null
) {
    /** Les mots sur la table : ceux de la phrase, puis l'intrus. */
    val tuiles: List<String> get() = mots + listOfNotNull(intrus)

    val niveau: CrosswordDifficulty get() = when {
        mots.size <= 7 -> CrosswordDifficulty.FACILE
        mots.size == 8 -> CrosswordDifficulty.NORMALE
        else -> CrosswordDifficulty.DIFFICILE
    }

    /** La traduction dans la langue [voulue], sinon en français : la langue et le texte. */
    fun traduction(voulue: String): Pair<String, String>? =
        listOf(voulue, "fr").firstOrNull { !traductions[it].isNullOrBlank() }?.let { it to traductions.getValue(it) }
}

object OuerwuertData {

    const val PHRASES_PAR_PARTIE = 10
    private val LONGUEURS = 5..9

    /** Des mots, puis un signe : une virgule au milieu dirait où va son mot. */
    private val FORME = Regex("([\\p{L}'’\\- ]+)([.!?])")

    /** Les contractions que le dictionnaire n'a pas comme articles ; jamais des noms. */
    private val CONTRACTIONS = setOf("Am", "Nom", "Beim", "Vum", "Zum", "Um", "Fum")

    /**
     * Le premier mot tel qu'il s'écrirait au milieu de la phrase : « Deng »
     * devient « deng », « Salz » reste « Salz ». `null` si le dictionnaire ne
     * tranche pas : mieux vaut une phrase de moins qu'un nom sans majuscule.
     */
    fun sansMajuscule(mot: String, connu: (String) -> Boolean): String? {
        val bas = mot.replaceFirstChar { it.lowercaseChar() }
        return when {
            mot.startsWith("D'") || mot.startsWith("D’") || mot in CONTRACTIONS -> bas
            bas == mot -> mot
            connu(bas) && !connu(mot) -> bas
            connu(mot) && !connu(bas) -> mot
            else -> null
        }
    }

    /** La phrase de [q], ou `null` si elle ne se prête pas au jeu. */
    fun phrase(q: ClozeQuestion, connu: (String) -> Boolean): Phrase? {
        val son = q.son ?: return null
        val (corps, fin) = FORME.matchEntire(q.completed.trim())?.destructured ?: return null
        val mots = corps.trim().split(Regex(" +"))
        if (mots.size !in LONGUEURS || q.traductions["fr"].isNullOrBlank()) return null
        val premier = sansMajuscule(mots[0], connu) ?: return null
        return Phrase(listOf(premier) + mots.drop(1), fin, q.answer, q.traductions, son)
    }

    private var toutes: List<Phrase>? = null

    /** Toutes les phrases du jeu. Lit des actifs : hors du fil principal. */
    @Synchronized
    fun charger(context: Context): List<Phrase> = toutes ?: run {
        val codes = LiensDeMots.charger(context)
        ClozeData.loadQuestions(context)
            .mapNotNull { q -> phrase(q) { TranslationDictionary.articleLod(context, it) != null } }
            .distinctBy { it.mots }
            .map { relier(it, codes) }
            .also { toutes = it }
    }

    private fun relier(p: Phrase, codes: Map<String, Map<String, String>>) = p.copy(
        liens = codes.mapNotNull { (langue, parSon) ->
            val code = parSon[p.son] ?: return@mapNotNull null
            val texte = p.traductions[langue] ?: return@mapNotNull null
            langue to LiensDeMots.lire(code, p.mots.size, LiensDeMots.morceaux(texte, langue).size)
        }.toMap()
    )

    /**
     * Une partie : au hasard, celles qui [sEntendent] d'abord. Avec un réseau
     * elles s'entendent toutes ; sans, ce sont celles déjà gardées.
     */
    fun tirer(
        phrases: List<Phrase>,
        niveau: CrosswordDifficulty,
        hasard: Random = Random.Default,
        sEntendent: (Phrase) -> Boolean = { true }
    ): List<Phrase> = phrases.filter { it.niveau == niveau }.shuffled(hasard)
        .sortedByDescending(sEntendent)
        .take(PHRASES_PAR_PARTIE)
        .shuffled(hasard)
        .map { p ->
            val jouee = if (niveau == CrosswordDifficulty.DIFFICILE) p.copy(intrus = intrus(p, phrases, hasard)) else p
            jouee.copy(melange = melanger(jouee.tuiles, hasard))
        }

    /**
     * Un mot d'une autre phrase, pour [p]. Ni un mot court, ni un mot qui
     * commence comme l'un des siens : « mer » pour « mir » ou « grouss » pour
     * « grousse » iraient aussi bien, et sans réseau rien ne trancherait.
     */
    fun intrus(p: Phrase, phrases: List<Phrase>, hasard: Random): String? {
        fun debut(mot: String) = mot.lowercase().substringAfter('\'').substringAfter('’').take(3)
        val siens = p.mots.map(::debut).toSet()
        return phrases.shuffled(hasard).asSequence().flatMap { it.mots.shuffled(hasard) }
            .firstOrNull { it.length >= 4 && debut(it) !in siens }
    }

    /** Un ordre des tuiles qui n'est pas déjà la phrase. */
    fun melanger(mots: List<String>, hasard: Random): List<Int> {
        var ordre: List<Int>
        do ordre = mots.indices.shuffled(hasard) while (ordre.map { mots[it] } == mots)
        return ordre
    }
}

/** La phrase en train de se reconstruire. Sans vue, pour être testée. */
class Chantier(val phrase: Phrase) {

    /** La tuile posée dans chaque case, ou `null`. */
    private val cases = arrayOfNulls<Int>(phrase.mots.size)

    /** Les cases vues fausses à la dernière vérification, tant qu'on n'y touche pas. */
    private val fausses = mutableSetOf<Int>()

    /** Le nombre de fois où la phrase complète était fausse. */
    private var erreurs = 0

    /** Vrai dès qu'une phrase complète était fausse. */
    val ratee: Boolean get() = erreurs > 0

    /** La phrase s'est affichée d'elle-même : après [ESSAIS] erreurs, ou parce qu'on l'a passée. */
    var montree = false
        private set

    val posees: List<Int?> get() = cases.toList()
    val malPlacees: Set<Int> get() = fausses
    val pleine: Boolean get() = cases.none { it == null }

    /** Deux mots identiques se valent : on compare les mots, pas les tuiles. */
    val juste: Boolean get() = cases.indices.all { estJuste(it) }

    private fun estJuste(i: Int) = cases[i]?.let { phrase.tuiles[it] } == phrase.mots[i]

    /** Pose [tuile] dans la première case libre. Rend la case, ou -1. */
    fun poser(tuile: Int): Int {
        val libre = cases.indexOfFirst { it == null }
        if (libre < 0 || tuile in cases) return -1
        cases[libre] = tuile
        verifier()
        return libre
    }

    /**
     * Pose [tuile] dans la [case] choisie, qu'elle vienne de la table ou
     * d'une autre case. Le mot qui s'y trouvait prend la place laissée, ou
     * retourne sur la table. Rend `false` si rien n'a bougé.
     */
    fun poserDans(tuile: Int, case: Int): Boolean {
        if (juste || tuile !in phrase.tuiles.indices || case !in cases.indices || cases[case] == tuile) return false
        val origine = cases.indexOf(tuile)
        val etaitPleine = pleine
        val avant = fausses.size
        if (origine >= 0) cases[origine] = cases[case]
        cases[case] = tuile
        fausses -= setOf(origine, case)
        // Dans une phrase pleine, chaque échange la vérifie : celui qui range
        // un mot de plus n'est pas un essai raté, sinon corriger deux paires
        // de mots coûterait deux essais.
        verifier { !etaitPleine || fausses.size >= avant }
        return true
    }

    /** Une phrase pleine se vérifie seule ; [compte] dit si une faute est un essai de plus. */
    private fun verifier(compte: () -> Boolean = { true }) {
        if (!pleine) return
        fausses.clear()
        fausses += cases.indices.filterNot { estJuste(it) }
        if (fausses.isNotEmpty() && compte() && ++erreurs >= ESSAIS) montrer()
    }

    /** Range les mots à la place du joueur. Rien si la phrase est déjà juste. */
    fun montrer() {
        if (juste) return
        montree = true
        fausses.clear()
        cases.indices.forEach { cases[it] = it }
    }

    /** Reprend la tuile de la case [i]. Rien une fois la phrase juste. */
    fun reprendre(i: Int): Boolean {
        if (juste || cases[i] == null) return false
        cases[i] = null
        fausses -= i
        return true
    }

    companion object {
        /** Les essais avant que la phrase ne s'affiche. */
        const val ESSAIS = 3
    }
}
