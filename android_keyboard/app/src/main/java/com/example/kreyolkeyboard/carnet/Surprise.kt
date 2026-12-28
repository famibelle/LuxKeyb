package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.util.Log
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.gamification.MotDuJour
import com.example.kreyolkeyboard.recompense.JaugeRare
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.random.Random

/**
 * La carte de plus, glissée au fond de la pochette d'une partie.
 *
 * Le défaut qu'elle répare, relevé par le propriétaire le 2026-12-22 : la
 * pochette ne contient **que les mots que le jeu vient de montrer**. Tout
 * l'appareil de suspense — le sachet scellé, la déchirure, le dos qui
 * s'allume avant une rare, l'annonce du palier, le carillon qui monte — est
 * donc dépensé sur un contenu connu d'avance. Le pire cas est la grille
 * rejouée : aucune carte neuve, et la cérémonie défile pour rien.
 *
 * Une carte, une seule, la dernière, dont le mot n'était pas dans la manche.
 * Elle ne s'ajoute qu'à une pochette qui contient déjà quelque chose : un
 * paquet vide reste vide, sinon la surprise devient le lot de consolation de
 * celui qui n'a rien trouvé.
 *
 * **Cinq choses portent le reste.**
 *
 * - **Une cascade de trois réserves, pas un tirage dans le tas.** D'abord un
 *   synonyme ou un apparenté d'un des mots gagnés : la surprise a une raison,
 *   elle enseigne, et celui qui enchaîne les manches récolte le voisinage de
 *   ce qu'il travaille. Sinon un mot qui manque à une page de série déjà
 *   commencée. Sinon, en dernier recours, les bandes de fréquence du mot du
 *   jour ([MotDuJour.choisir]) : sur les 42 097 formes livrées, 33 097 sont
 *   au-delà du rang 9 000, donc un tirage vraiment uniforme sortirait quatre
 *   mots illisibles sur cinq.
 * - **Une carte rare se mérite** (81.0.0) : quand la jauge
 *   [com.example.kreyolkeyboard.recompense.JaugeRare] est pleine, les mêmes
 *   réserves ne proposent que des mots du palier dû ([choisirDuPalier]).
 * - **La rareté ne se tire pas** (`GAMIFICATION-CARNET.md` § 10). Elle reste
 *   le rang du mot. Le hasard ne choisit que le mot dans une réserve, jamais
 *   son palier : choisir une bande au sort serait tirer une rareté.
 * - **Elle est systématique, donc il n'y a aucune chance à afficher.** Les
 *   bonus de [com.example.kreyolkeyboard.recompense.BonusSurprise] doivent
 *   montrer leurs chances parce qu'ils sont tirés ; celle-ci arrive toujours.
 * - **Elle a sa propre provenance** ([JeuCarte.SURPRISE]), et pas celle du
 *   jeu : la fiche d'un jeu promet « Voir les 412 mots de Wuertplaz », et y
 *   compter des mots que Wuertplaz ne contient pas rendrait ce chiffre faux.
 *   Pas [JeuCarte.CADEAU] non plus, qui veut déjà dire « reçue de
 *   quelqu'un ».
 *
 * [choisir] ne dépend pas d'Android et se teste tel quel.
 */
object Surprise {

    private const val TAG = "Surprise"

    private val prechauffee = AtomicBoolean(false)

    /**
     * Charge en fond ce dont [ajouter] aura besoin, dès l'ouverture d'un jeu
     * ([Pochette.bouton], posé par les sept).
     *
     * La table d'identité pèse 2,7 Mo et n'était lue que par la fiche en page
     * entière. La lire à la fin de la partie retarderait le sachet d'autant,
     * juste après le dernier mot trouvé, c'est-à-dire au pire moment. Une
     * partie dure dix minutes : la lire à son ouverture ne coûte rien.
     */
    fun prechauffer(context: Context) {
        if (!prechauffee.compareAndSet(false, true)) return
        val ctx = context.applicationContext
        Thread {
            runCatching {
                TranslationDictionary.charger(ctx)
                Vivier.formes(ctx)
                IdentiteMot.lire(ctx, "HAUS1")
            }.onFailure { Log.w(TAG, "Préchauffage : ${it.message}") }
        }.apply { isDaemon = true; priority = Thread.MIN_PRIORITY }.start()
    }

    /**
     * Le mot de la carte de plus, ou `null` si aucune réserve n'a rien à
     * donner.
     *
     * [voisins] sont les synonymes et apparentés des mots gagnés, dans
     * l'ordre du gain ; [manquants] les mots absents d'une page de série
     * commencée ; [vivier] toutes les formes **par rang croissant**.
     * [possedees] sont les formes du carnet, en minuscules.
     *
     * La première réserve non vide l'emporte ; le hasard ne joue qu'à
     * l'intérieur d'une réserve.
     */
    fun choisir(
        voisins: List<String>,
        manquants: List<String>,
        vivier: List<String>,
        possedees: Set<String>,
        proposable: (String) -> Boolean,
        graine: Long
    ): String? {
        for (reserve in listOf(voisins, manquants)) {
            val libres = reserve.asSequence()
                .distinct()
                .filter { convient(it) && it.lowercase() !in possedees && proposable(it) }
                .toList()
            if (libres.isNotEmpty()) return libres[Random(graine).nextInt(libres.size)]
        }
        // Les bandes du mot du jour : les communes d'abord, et une bande ne
        // s'ouvre que lorsque la précédente est épuisée. La surprise suit
        // donc la progression du joueur, du courant vers le rare, sans
        // qu'aucun palier soit annoncé.
        return MotDuJour.choisir(vivier.filter { convient(it) }, possedees, proposable, graine)
    }

    /** Les mots du palier les plus courants, parmi lesquels la dernière réserve choisit. */
    private const val PREMIERS_DU_PALIER = 300

    /** Les cartes du carnet dont on regarde les voisins, au plus. */
    private const val CARTES_SONDEES = 40

    /**
     * Le mot d'une carte due par la jauge : la première des [reserves] qui a
     * un mot de [palier], sinon les plus courants de ce palier dans [vivier].
     * `null` si le carnet les a tous.
     *
     * Un mot sans [rangs] n'est jamais pris : le carnet le dirait très rare
     * faute de le connaître.
     */
    fun choisirDuPalier(
        palier: Rarete,
        reserves: List<List<String>>,
        vivier: List<String>,
        rangs: Map<String, Int>,
        possedees: Set<String>,
        proposable: (String) -> Boolean,
        graine: Long
    ): String? {
        fun libre(forme: String) = rangs[forme]?.let { Rarete.pourRang(it) == palier } == true &&
            convient(forme) && forme.lowercase() !in possedees && proposable(forme)
        for (reserve in reserves) {
            val libres = reserve.distinct().filter(::libre)
            if (libres.isNotEmpty()) return libres[Random(graine).nextInt(libres.size)]
        }
        val premiers = vivier.asSequence()
            .filter { f -> rangs[f]?.let { Rarete.pourRang(it) == palier } == true }
            .sortedBy { rangs.getValue(it) }
            .filter(::libre).take(PREMIERS_DU_PALIER).toList()
        return if (premiers.isEmpty()) null else premiers[Random(graine).nextInt(premiers.size)]
    }

    /** La carte versée, et son [palier] quand la jauge la devait. */
    data class Tiree(val carte: CarteMot, val palier: Rarete?)

    /**
     * Une locution ne fait pas une carte de surprise : les onze expressions
     * des essentiels (« Wéi geet et? ») n'ont ni rang ni fiche, et la carte
     * les afficherait « très rare » faute de les trouver dans le corpus.
     */
    private fun convient(forme: String) = forme.isNotBlank() && ' ' !in forme && '-' !in forme

    /**
     * Tire la carte de plus pour une pochette qui vient de verser [gagnees],
     * la verse au carnet et la rend. `null` si rien ne convient.
     *
     * Appelée sur le fil de fond de [Pochette], après que le jeu a versé ses
     * propres cartes : les mots de la manche sont donc déjà dans le carnet,
     * et ne peuvent pas être tirés deux fois.
     */
    fun ajouter(
        context: Context,
        gagnees: List<String>,
        graine: Long = System.currentTimeMillis()
    ): Tiree? {
        val possedees = Carnet.cartes(context).mapTo(HashSet()) { it.forme.lowercase() }
        val palier = JaugeRare.carteDue(context)
        val due = palier?.let {
            runCatching { duPalier(context, it, gagnees, possedees, graine) }
                .onFailure { e -> Log.w(TAG, "Carte due : ${e.message}") }.getOrNull()
        }
        // Le palier épuisé, ou illisible : la carte ordinaire, et la jauge attend.
        val forme = due ?: runCatching {
            choisir(
                voisins = voisins(context, gagnees),
                manquants = manquants(context, possedees),
                vivier = Vivier.formes(context),
                possedees = possedees,
                proposable = { TranslationDictionary.estProposable(context, it) },
                graine = graine
            )
        }.onFailure { Log.w(TAG, "Tirage impossible : ${it.message}") }.getOrNull() ?: return null
        if (!Carnet.ajouter(context, forme, JeuCarte.SURPRISE)) return null
        if (due != null) JaugeRare.carteDonnee(context)
        return Carnet.cartes(context).lastOrNull { it.forme == forme }?.let { Tiree(it, palier.takeIf { due != null }) }
    }

    /**
     * Des voisins des mots gagnés aux plus courants du palier, en passant par
     * les voisins de ce que le carnet contient déjà : un débutant reçoit ainsi
     * un mot rare qui se rattache à un mot qu'il connaît.
     */
    private fun duPalier(
        context: Context, palier: Rarete, gagnees: List<String>, possedees: Set<String>, graine: Long
    ): String? {
        val mots = Vivier.mots(context)
        val connues = Carnet.cartes(context).map { it.forme }.shuffled(Random(graine)).take(CARTES_SONDEES)
        return choisirDuPalier(
            palier,
            reserves = listOf(voisins(context, gagnees), manquants(context, possedees), voisins(context, connues)),
            vivier = mots.map { it.forme },
            rangs = mots.filter { it.rang != Int.MAX_VALUE }.associate { it.forme to it.rang },
            possedees = possedees,
            proposable = { TranslationDictionary.estProposable(context, it) },
            graine = graine
        )
    }

    /** Les synonymes et les apparentés des mots gagnés, dans l'ordre du gain. */
    private fun voisins(context: Context, gagnees: List<String>): List<String> =
        gagnees.flatMap { forme ->
            val article = TranslationDictionary.articleLod(context, forme) ?: return@flatMap emptyList()
            val identite = IdentiteMot.lire(context, article) ?: return@flatMap emptyList()
            identite.synonymes + identite.apparentes
        }

    /**
     * Les mots qui manquent à une page **déjà commencée** : celui qui n'a
     * encore aucun mot d'un thème ne reçoit pas sa première carte par
     * surprise, il la gagne. Ce sont les seules séries dont la case vide est
     * un mot ; celles des paysages et des meubles ont pour case une clé de
     * décor, que plusieurs mots remplissent.
     */
    private fun manquants(context: Context, possedees: Set<String>): List<String> =
        Essentiels.listes(context)
            .flatMap { it.themes }
            .filter { theme -> theme.mots.any { it.lowercase() in possedees } }
            .flatMap { theme -> theme.mots.filter { it.lowercase() !in possedees } }
}
