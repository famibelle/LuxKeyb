package com.example.kreyolkeyboard.ouerwuert

import android.content.Context
import com.example.kreyolkeyboard.carnet.CacheSons
import com.example.kreyolkeyboard.carnet.FicheComplete
import com.example.kreyolkeyboard.cloze.ClozeData
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import com.example.kreyolkeyboard.stt.ReseauDictee
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.random.Random

/** Une phrase à entendre puis à reconstruire, et le mot dont elle donne la carte. */
data class PhraseEntendue(
    val texte: String,
    val mot: String,
    /** La place de [mot] dans [texte]. */
    val placeDuMot: IntRange,
    val son: String,
    val traductions: Map<String, String>
) {
    val mots: List<String> = OuerwuertData.decouper(texte)

    /** La traduction dans la langue [voulue], sinon en français, ou `null`. */
    fun traduction(voulue: String): String? =
        listOf(voulue, "fr").firstNotNullOfOrNull { l -> traductions[l]?.takeIf { it.isNotBlank() } }
}

/**
 * Une phrase sur la table : ses tuiles mélangées, et les places où on les pose.
 *
 * Un essai raté ne renvoie que les tuiles mal placées : les autres sont
 * **tenues**, si bien que chaque nouvelle écoute porte sur ce qui reste à
 * entendre. Au troisième essai raté, la phrase se montre et l'on avance.
 */
class PhraseAPoser(val phrase: PhraseEntendue, hasard: Random = Random.Default) {

    enum class Verdict { JUSTE, A_REPRENDRE, MONTREE }

    val mots: List<String> = phrase.mots

    /** Les tuiles dans l'ordre où elles sont présentées. */
    val tuiles: List<String> = melanger(mots, hasard)

    /** La tuile posée à chaque place, -1 si elle est vide. */
    private val places = IntArray(mots.size) { -1 }
    private val tenues = BooleanArray(mots.size)

    var entendue = false
    var essais = 0
        private set
    var verdict: Verdict? = null
        private set

    val resolue: Boolean get() = verdict == Verdict.JUSTE || verdict == Verdict.MONTREE
    val complete: Boolean get() = places.none { it < 0 }

    fun tuileEn(place: Int): Int? = places[place].takeIf { it >= 0 }
    fun tenue(place: Int): Boolean = tenues[place]
    fun posee(tuile: Int): Boolean = tuile in places

    /** Pose [tuile] à la première place libre ; faux si le geste n'a pas lieu d'être. */
    fun poser(tuile: Int): Boolean {
        val libre = places.indexOfFirst { it < 0 }
        if (!entendue || resolue || libre < 0 || posee(tuile)) return false
        places[libre] = tuile
        return true
    }

    /** Reprend la tuile de [place], sauf si elle est déjà reconnue juste. */
    fun reprendre(place: Int): Boolean {
        if (resolue || tenues[place] || places[place] < 0) return false
        places[place] = -1
        return true
    }

    /** Juge la phrase complète. Deux tuiles du même mot se valent. */
    fun verifier(): Verdict? {
        if (!complete || resolue) return null
        essais++
        val justes = mots.indices.filter { tuiles[places[it]].equals(mots[it], ignoreCase = true) }
        verdict = when {
            justes.size == mots.size -> Verdict.JUSTE
            essais >= ESSAIS -> Verdict.MONTREE
            else -> Verdict.A_REPRENDRE
        }
        if (verdict == Verdict.A_REPRENDRE) mots.indices.forEach {
            tenues[it] = it in justes
            if (!tenues[it]) places[it] = -1
        }
        return verdict
    }

    /** Combien de mots sont reconnus à leur place. */
    val nombreTenues: Int get() = tenues.count { it }

    /** 3 points du premier coup, 2 au deuxième essai, 1 au troisième, 0 si la phrase s'est montrée. */
    val points: Int get() = if (verdict == Verdict.JUSTE) ESSAIS + 1 - essais else 0

    companion object {
        const val ESSAIS = 3
        const val POINTS_MAX = ESSAIS

        /** [mots] dans un autre ordre que le leur. */
        fun melanger(mots: List<String>, hasard: Random): List<String> {
            if (mots.map { it.lowercase() }.distinct().size < 2) return mots
            while (true) mots.shuffled(hasard).let { if (it != mots) return it }
        }
    }
}

/**
 * Les phrases d'Ouerwuert : celles de Wuertlück qui ont un enregistrement et
 * se retiennent à l'oreille, [MOTS] mots.
 *
 * Les sons d'une manche se chargent tous **avant** la première phrase, puis
 * elle se joue sans réseau. Un son qui n'arrive pas est remplacé par une
 * phrase déjà gardée sur le téléphone ([CacheSons]).
 */
object OuerwuertData {

    val MOTS = 4..8
    const val PHRASES = 10

    /** En dessous, ce n'est plus une partie : le jeu ne se propose pas. */
    const val MINIMUM = 5

    private const val EN_MEME_TEMPS = 4
    private const val DELAI_MAX_S = 30L

    /** Remplacé par les tests, qui n'ont pas de réseau. */
    internal var telecharger: (Context, String) -> Boolean = { ctx, adresse ->
        CacheSons.present(ctx, adresse) != null || CacheSons.telecharger(ctx, adresse) != null
    }

    /** Les mots de [phrase] sans leur ponctuation ; « D'Stëmm » reste une seule tuile. */
    fun decouper(phrase: String): List<String> = phrase.split(Regex("\\s+"))
        .map { mot -> mot.trim { !it.isLetterOrDigit() && it != '\'' && it != '’' } }
        .filter { mot -> mot.any { it.isLetterOrDigit() } }

    private fun depuis(q: ClozeQuestion): PhraseEntendue? = q.son?.let { son ->
        PhraseEntendue(
            q.completed, q.answer, q.before.length until q.before.length + q.answer.length, son, q.traductions
        ).takeIf { it.mots.size in MOTS }
    }

    /** Toutes les phrases jouables. Lit l'actif au premier appel. */
    fun phrases(context: Context): List<PhraseEntendue> = ClozeData.loadQuestions(context).mapNotNull { depuis(it) }

    /**
     * Le jeu peut-il se jouer maintenant ? Avec un réseau, oui ; sans, si assez
     * de phrases ont déjà été entendues. L'actif ne se lit que dans ce cas.
     */
    fun jouable(context: Context): Boolean {
        if (ReseauDictee(context) {}.disponible()) return true
        val gardes = CacheSons.dossier(context).list()?.size ?: 0
        return gardes >= MINIMUM && phrases(context).count { FicheComplete.phraseGardee(context, it.son) } >= MINIMUM
    }

    /**
     * Tire une manche et charge ses sons. **Hors du fil principal.** Rend une
     * liste vide si moins de [MINIMUM] phrases peuvent s'entendre.
     */
    fun preparer(context: Context, hasard: Random = Random.Default): List<PhraseEntendue> {
        val toutes = phrases(context).shuffled(hasard)
        val chargees = if (ReseauDictee(context) {}.disponible()) charger(context, toutes.take(PHRASES)) else emptyList()
        val gardees = if (chargees.size >= PHRASES) emptyList()
            else toutes.filter { it !in chargees && FicheComplete.phraseGardee(context, it.son) }
        val manche = (chargees + gardees).take(PHRASES)
        return if (manche.size >= MINIMUM) manche else emptyList()
    }

    private fun charger(context: Context, voulues: List<PhraseEntendue>): List<PhraseEntendue> {
        val fils = Executors.newFixedThreadPool(EN_MEME_TEMPS)
        return try {
            val taches = voulues.map { p -> java.util.concurrent.Callable { telecharger(context, FicheComplete.adresseSonExemple(p.son)) } }
            val resultats = fils.invokeAll(taches, DELAI_MAX_S, TimeUnit.SECONDS)
            voulues.filterIndexed { i, _ -> !resultats[i].isCancelled && runCatching { resultats[i].get() }.getOrDefault(false) }
        } finally {
            fils.shutdownNow()
        }
    }
}
