package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import com.example.kreyolkeyboard.carnet.Essentiels
import androidx.annotation.StringRes
import android.util.Log
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Glose française des mots luxembourgeois, pour les jeux.
 *
 * L'actif `luxemburgish_translations.json` est produit par
 * `Dictionnaires/generate_translations.py` à partir du Lëtzebuerger Online
 * Dictionnaire (LOD, Zenter fir d'Lëtzebuerger Sprooch, CC0). Rien n'est
 * traduit ici : ce fichier ne fait que lire et chercher.
 *
 * Le clavier lui-même ne s'en sert pas — un dictionnaire de traduction n'a
 * rien à faire dans le service de saisie, où il coûterait 2,7 Mo de mémoire à
 * chaque ouverture du clavier pour un usage nul. Il n'est chargé que par
 * l'écran des jeux et l'onglet Wierderbuch.
 *
 * La table glose deux populations : les 38 410 formes du dictionnaire de
 * fréquences, à hauteur de 20 604, et les 84 855 formes que le LOD apporte au
 * clavier par-dessus le corpus (`luxemburgish_lod_forms.json`), à hauteur de
 * 68 248. Ce qui reste sans glose est essentiellement des noms propres
 * (« Esch », « Bettel », « RTL ») que le LOD n'a aucune raison de gloser.
 *
 * Les jeux, eux, ne tirent que parmi les formes du **dictionnaire** qui sont
 * glosées — voir [filtrerMotsTraduits] : leur réserve n'a pas changé.
 */
object TranslationDictionary {

    private const val ASSET = "luxemburgish_translations.json"
    private const val ASSET_FAMILLES = "luxemburgish_familles.json"
    private const val ASSET_EXEMPLES = "luxemburgish_exemples.json"
    private const val ASSET_SONS_EXEMPLES = "luxemburgish_exemples_sons.tsv"
    private const val ASSET_LOD_IDS = "luxemburgish_lod_ids.json"
    private const val ASSET_CATEGORIES = "luxemburgish_categories.json"
    private const val TAG = "TranslationDictionary"

    /** Forme telle que livrée par le dictionnaire → glose française. */
    private var traductions: Map<String, String> = emptyMap()

    /**
     * Même table, clés en minuscules. Les jeux manipulent tantôt la casse
     * canonique du dictionnaire, tantôt une forme minuscule (Wuertriet) ou
     * majuscule (la grille de Wuertsich) : chercher deux fois coûte moins cher
     * que d'imposer une casse aux quatre jeux.
     */
    private var traductionsMinuscules: Map<String, String> = emptyMap()

    private var attribution: String = ""
    private var estCharge = false

    /**
     * La langue des gloses chargées : celle de l'interface, telle que la
     * ressource `langue_traductions` la résout (« fr », « de », « en », « pt » ;
     * l'interface luxembourgeoise glose en français, faute de dictionnaire
     * luxembourgeois-luxembourgeois). Passer par une ressource plutôt que par
     * `Locale.getDefault()` garantit que gloses et interface parlent toujours la
     * même langue, y compris quand le téléphone est dans une langue que l'app
     * ne traduit pas et qu'Android retombe sur l'anglais.
     */
    private var langueChargee: String? = null

    /**
     * Les traductions d'exemples dans une autre langue que le français, lues
     * dans l'actif de la langue ; `null` en français, où elles viennent de
     * luxemburgish_exemples.json. Voir [chargerExemples].
     */
    private var traductionsExemplesLangue: Map<String, List<String?>>? = null

    private fun langueDemandee(context: Context): String =
        context.getString(R.string.langue_traductions)

    private fun actifDe(langue: String): String =
        if (langue == "fr") ASSET else "luxemburgish_translations_$langue.json"

    /**
     * Index de recherche : une entrée par forme, avec ses deux versions pliées
     * (casse et accents retirés) déjà calculées.
     *
     * Il est construit au premier appel de [rechercher] et non au chargement.
     * Depuis que la table glose aussi les formes que le LOD apporte au clavier
     * (88 852 entrées contre 20 604), le construire d'office coûterait deux
     * repliages et une allocation par forme sur le fil principal, à l'ouverture
     * de l'onglet statistiques — qui, lui, ne cherche rien. Une recherche
     * parcourt ensuite l'index linéairement : c'est assez rapide pour un champ
     * de saisie débounçé, et cela évite d'entretenir deux tables inversées dont
     * l'une, côté français, aurait de toute façon dû être parcourue.
     */
    private class Entree(
        val forme: String,
        val glose: String,
        val formePliee: String,
        val glosePliee: String
    )

    private var index: List<Entree>? = null

    /**
     * Les familles du LOD : toutes les formes d'un même article, rattachées à
     * l'une d'entre elles.
     *
     * Le dictionnaire glose 88 852 formes pour 26 000 articles environ — 3,4
     * formes par mot. Sans regroupement, chercher « manger » remplit l'écran de
     * « iessen », « iesse », « giess », « ësst » : quarante lignes pour neuf
     * mots. Ces tables ramènent une entrée par mot, les autres formes passant
     * dans la fiche.
     *
     * Actif séparé, et chargé au premier appel de [rechercher] seulement : les
     * jeux et les statistiques n'ont que faire d'un mégaoctet de flexions.
     */
    private var representantDe: Map<String, String> = emptyMap()
    private var formesDe: Map<String, List<String>> = emptyMap()
    private var famillesChargees = false

    /**
     * Les phrases d'exemple du LOD, indexées par le mot que la fiche affiche.
     *
     * Une glose dit ce qu'un mot veut dire, jamais comment il s'emploie :
     * « Haus = maison » ne fait pas deviner « ech ginn heem ». Le ZLS écrit
     * ces phrases pour cela, et elles sont en CC0 comme le reste du LOD.
     *
     * Troisième actif chargé à part, et le plus tardif des trois : seule la
     * fiche d'un mot en montre, c'est-à-dire seulement après qu'on a touché un
     * résultat de recherche. Les jeux, le mot du jour et les mots à découvrir
     * n'en affichent aucune et n'ont pas à analyser 2,6 Mo pour cela.
     *
     * Le verrou lui est propre : synchroniser sur l'objet ferait attendre une
     * recherche pendant que le préchargement analyse le fichier, et le champ
     * de saisie se figerait le temps d'une frappe.
     */
    private var exemples: Map<String, List<String>> = emptyMap()

    /**
     * Traduction française de chaque phrase, alignée sur [exemples] : `null`
     * quand la phrase n'en a pas.
     *
     * Elles viennent du corpus de traduction du ZLS, et d'aucune autre source :
     * une phrase du LOD n'est traduite que si le ZLS l'a traduite telle
     * quelle. Deux cartes sur trois n'ont donc pas de traduction, et c'est
     * voulu — pas de traduction plutôt qu'une traduction approchée.
     */
    private var traductionsExemples: Map<String, List<String?>> = emptyMap()

    /**
     * Où se trouve, dans chaque phrase, le mot que le LOD y illustre. Aligné
     * sur [exemples], une liste vide quand la source ne le désigne pas.
     *
     * C'est le `<inflectedHeadword>` du LOD, celui que lod.lu met en gras sur
     * son site. Sans lui, la fiche et la carte en étaient réduites à
     * reconnaître les formes de la famille, et 8,5 % des phrases n'en
     * employaient aucune : « Ae » est illustré par « mir ass eng Méck an d'A
     * geflunn », et le LOD range cette graphie-là sous un autre article.
     */
    private var vedettesExemples: Map<String, List<List<IntRange>>> = emptyMap()
    private var exemplesCharges = false
    private val verrouExemples = Any()

    /**
     * Forme affichée → identifiant de l'article du LOD, pour le bouton « Voir
     * sur le dictionnaire officiel ».
     *
     * Chargé et verrouillé à part pour la même raison que les exemples : c'est
     * la fiche seule qui s'en sert, et l'onglet le précharge sur un fil de
     * fond pendant que l'on tape.
     */
    private var articlesLod: Map<String, String> = emptyMap()
    private var articlesCharges = false
    private val verrouArticles = Any()

    /**
     * Forme affichée → catégorie du LOD, code et genre (`"SUBST F"`, `"VRB"`),
     * pour la ligne de type des cartes du carnet. Lue dans l'article qui
     * fournit la glose, si bien que la catégorie dit toujours la nature du
     * sens affiché. Verrou propre, pour la même raison que les exemples.
     */
    private var categoriesLod: Map<String, String> = emptyMap()
    private var categoriesChargees = false
    private val verrouCategories = Any()

    /**
     * Formes pliées que l'application peut proposer d'elle-même, calculées une
     * fois au chargement.
     *
     * Le mot du jour ne teste que quelques mots, mais « Mots à découvrir »
     * parcourt les 37 734 clés du fichier d'usage à chaque ouverture de
     * l'onglet. Redécouper une glose sur des virgules et replier chaque
     * acception 37 734 fois, sur le fil principal, se voit à l'écran.
     */
    private var proposables: Set<String> = emptySet()

    @Synchronized
    fun charger(context: Context) {
        val langue = langueDemandee(context)
        if (estCharge && langue == langueChargee) return
        estCharge = true
        langueChargee = langue
        // Une autre langue que la précédente : la fiche doit relire ses
        // traductions d'exemples.
        synchronized(verrouExemples) { exemplesCharges = false }

        try {
            val contenu = try {
                BufferedReader(
                    InputStreamReader(context.assets.open(actifDe(langue)))
                ).use { it.readText() }
            } catch (e: java.io.IOException) {
                // Un actif de langue absent retombe sur le français plutôt que
                // de laisser les jeux sans aucune glose.
                Log.e(TAG, "Actif ${actifDe(langue)} absent, repli sur le français", e)
                BufferedReader(InputStreamReader(context.assets.open(ASSET))).use { it.readText() }
            }

            val racine = JSONObject(contenu)
            val table = racine.getJSONObject("translations")
            val exactes = HashMap<String, String>(table.length())
            val minuscules = HashMap<String, String>(table.length())

            val cles = table.keys()
            while (cles.hasNext()) {
                val forme = cles.next()
                val glose = table.getString(forme)
                exactes[forme] = glose
                // Premier arrivé, premier servi : le fichier est trié par
                // fréquence décroissante, donc en cas d'homographe séparé par
                // la casse (« Froen » / « froen ») c'est la forme la plus
                // courante qui sert de repli.
                // (putIfAbsent est API 24, minSdk vaut 21)
                val cle = forme.lowercase()
                if (!minuscules.containsKey(cle)) minuscules[cle] = glose
            }

            // Les sens des essentiels passent avant ceux de la table : « Mee »
            // est le mois de mai, « Moien » salue avant de dire le matin. Voir
            // [Essentiels] et Dictionnaires/generate_essentiels.py.
            // Puis ceux des niveaux, la liste prioritaire en dernier pour
            // qu'elle l'emporte.
            Essentiels.listes(context).asReversed().forEach { liste ->
                liste.gloses[langue]?.forEach { (forme, glose) ->
                    exactes[forme] = glose
                    val cle = forme.lowercase()
                    if (!minuscules.containsKey(cle)) minuscules[cle] = glose
                }
            }

            traductions = exactes
            traductionsMinuscules = minuscules
            index = null

            // Les noms propres, tels que le LOD les marque (`NP`), calculés à la
            // génération par `generate_translations.py:est_nom_propre_lod`.
            // Ils remplacent la règle « toutes les acceptions commencent par une
            // majuscule », qui ne valait qu'en français : l'allemand capitalise
            // tous ses noms et l'anglais ses jours et ses mois. Elle laissait
            // aussi les gentilés (« Fransous ») hors du tirage. Un actif sans la
            // liste ne retire rien : les jeux tirent alors aussi des toponymes,
            // ce que TranslationAssetTest interdit.
            // Les morceaux de locution (`fragments`) suivent le même chemin :
            // « vum » n'atteint le LOD que par « vum selwen » et se glosait
            // « de soi-même ». Voir generate_translations.py:est_fragment_lod.
            val nomsPropres = HashSet<String>()
            for (cle in listOf("noms_propres", "fragments")) {
                racine.optJSONArray(cle)?.let { liste ->
                    for (i in 0 until liste.length()) nomsPropres.add(liste.getString(i))
                }
            }

            // Chaque forme pliée une seule fois : les trois conditions la
            // repliaient chacune. Avec le pliage par tableau
            // d'AccentTolerantMatcher, 5,5 s → 1,9 s sur un Galaxy A21s
            // (2026-10-12), que le carnet attendait à son ouverture.
            val retenus = HashSet<String>()
            for ((forme, glose) in exactes) {
                if (forme in nomsPropres) continue
                val plie = AccentTolerantMatcher.normalize(forme)
                if (gloseInstructive(plie, glose) && !MotsEcartes.estEcartePlie(plie)) retenus.add(plie)
            }
            proposables = retenus

            traductionsExemplesLangue = racine.optJSONObject("exemples_traductions")?.let { t ->
                val lues = HashMap<String, List<String?>>(t.length())
                val mots = t.keys()
                while (mots.hasNext()) {
                    val mot = mots.next()
                    val liste = t.getJSONArray(mot)
                    lues[mot] = (0 until liste.length()).map { liste.getString(it).ifEmpty { null } }
                }
                lues
            } ?: if (langue == "fr") null else emptyMap()

            val sources = racine.optJSONArray("attribution")
            attribution = if (sources == null) "" else
                (0 until sources.length()).joinToString("\n") { sources.getString(it) }

            Log.d(TAG, "${exactes.size} traductions chargées")
        } catch (e: Exception) {
            // Une glose manquante dégrade l'affichage, elle ne casse aucun jeu :
            // les mots restent jouables, ils ne sont simplement plus traduits.
            Log.e(TAG, "Actif $ASSET illisible: ${e.message}", e)
            traductions = emptyMap()
            traductionsMinuscules = emptyMap()
            index = null
            proposables = emptySet()
        }
    }

    /**
     * L'index de recherche, construit au premier besoin. Voir [Entree] : seul
     * l'onglet Wierderbuch s'en sert, et il pèse quatre chaînes par forme.
     */
    @Synchronized
    private fun indexRecherche(): List<Entree> {
        index?.let { return it }
        val construit = traductions.map { (forme, glose) ->
            Entree(
                forme, glose,
                AccentTolerantMatcher.normalize(forme),
                AccentTolerantMatcher.normalize(glose)
            )
        }
        index = construit
        return construit
    }

    /**
     * Les familles de formes. Le fichier se lit sous son propre verrou, hors
     * de celui de l'objet : il ne dépend pas des traductions, et le lire en
     * tenant l'objet le faisait attendre la fin de [charger] (2026-10-12).
     */
    fun chargerFamilles(context: Context) {
        val (vers, depuis) = synchronized(verrouFamilles) {
            famillesLues ?: lireFamilles(context).also { famillesLues = it }
        }
        synchronized(this) {
            if (famillesChargees) return
            famillesChargees = true
            representantDe = vers
            formesDe = depuis
        }
    }

    private val verrouFamilles = Any()
    private var famillesLues: Pair<Map<String, String>, Map<String, List<String>>>? = null

    private fun lireFamilles(context: Context): Pair<Map<String, String>, Map<String, List<String>>> =
        try {
            val contenu = BufferedReader(
                InputStreamReader(context.assets.open(ASSET_FAMILLES))
            ).use { it.readText() }

            val table = JSONObject(contenu).getJSONObject("familles")
            val vers = HashMap<String, String>(table.length() * 5)
            val depuis = HashMap<String, List<String>>(table.length())

            val cles = table.keys()
            while (cles.hasNext()) {
                val representant = cles.next()
                val autres = table.getString(representant)
                    .split(" ").filter { it.isNotEmpty() }
                depuis[representant] = autres
                // Le représentant se désigne lui-même : la recherche peut
                // alors interroger la table sans distinguer les deux cas.
                vers[representant] = representant
                autres.forEach { vers[it] = representant }
            }
            Log.d(TAG, "${depuis.size} familles chargées (${vers.size} formes)")
            vers to depuis
        } catch (e: Exception) {
            // Sans familles la recherche fonctionne, elle répète simplement les
            // flexions comme avant : une dégradation, pas une panne.
            Log.e(TAG, "Actif $ASSET_FAMILLES illisible: ${e.message}", e)
            emptyMap<String, String>() to emptyMap()
        }

    /**
     * Charge les phrases d'exemple. Sans effet si elles le sont déjà.
     *
     * Publique parce que l'onglet Wierderbuch la lance sur un fil de fond dès
     * qu'il s'ouvre : l'analyse dure le temps d'un clignement, mais elle
     * tomberait sinon sur le premier mot touché, c'est-à-dire au moment précis
     * où la fiche doit s'afficher.
     */
    fun chargerExemples(context: Context) {
        // L'analyse du fichier, la plus longue, ne dépend pas des traductions :
        // elle se fait avant de les attendre. Les deux s'enchaînaient, et le
        // carnet attendait leur somme (2026-10-12, Galaxy A21s).
        if (!synchronized(verrouExemples) { exemplesCharges }) exemplesLus(context)
        charger(context)
        synchronized(verrouExemples) {
            if (exemplesCharges) return
            exemplesCharges = true
            val lecture = exemplesLus(context)
            exemples = lecture.phrases
            // Dans une autre langue, les phrases restent celles-ci (elles
            // sont choisies une fois, sur le français) et seules leurs
            // traductions viennent de l'actif de la langue. Les vedettes,
            // elles, désignent un mot de la phrase luxembourgeoise : elles ne
            // dépendent donc pas de la langue d'interface.
            traductionsExemples = traductionsExemplesLangue ?: lecture.traductions
            vedettesExemples = lecture.vedettes
            Log.d(TAG, "${lecture.phrases.size} mots illustrés, " +
                "${lecture.traductions.size} traduits, ${lecture.vedettes.size} avec vedette")
        }
    }

    /**
     * Les phrases de l'actif et leurs traductions françaises, lues une seule
     * fois. Le verrou est à part et ne prend aucun autre verrou : [charger]
     * tient celui de l'objet puis celui des exemples, et lire sous l'un des
     * deux en attendant l'autre bloquerait les deux fils.
     */
    private fun exemplesLus(context: Context): LectureExemples =
        synchronized(verrouLecture) {
            lectureExemples ?: lireExemples(context).also { lectureExemples = it }
        }

    private val verrouLecture = Any()
    private var lectureExemples: LectureExemples? = null

    /** Les trois tables de l'actif des exemples, alignées mot par mot. */
    private data class LectureExemples(
        val phrases: Map<String, List<String>>,
        val traductions: Map<String, List<String?>>,
        val vedettes: Map<String, List<List<IntRange>>>
    )

    private fun lireExemples(context: Context): LectureExemples =
        try {
            val contenu = BufferedReader(
                InputStreamReader(context.assets.open(ASSET_EXEMPLES))
            ).use { it.readText() }

            val racine = JSONObject(contenu)
            val table = racine.getJSONObject("exemples")
            val lues = HashMap<String, List<String>>(table.length())

            val cles = table.keys()
            while (cles.hasNext()) {
                val mot = cles.next()
                val phrases = table.getJSONArray(mot)
                lues[mot] = (0 until phrases.length()).map { phrases.getString(it) }
            }

            // Facultatives : un actif antérieur n'en porte pas, et les
            // phrases s'affichent alors seules, comme avant.
            val traduites = HashMap<String, List<String?>>()
            racine.optJSONObject("traductions")?.let { t ->
                val motsTraduits = t.keys()
                while (motsTraduits.hasNext()) {
                    val mot = motsTraduits.next()
                    val francais = t.getJSONArray(mot)
                    traduites[mot] = (0 until francais.length())
                        .map { francais.getString(it).ifEmpty { null } }
                }
            }
            // Facultatives elles aussi : un actif sans elles retombe sur la
            // reconnaissance des formes de la famille, comme avant.
            val vedettes = HashMap<String, List<List<IntRange>>>()
            racine.optJSONObject("vedettes")?.let { v ->
                val motsVedettes = v.keys()
                while (motsVedettes.hasNext()) {
                    val mot = motsVedettes.next()
                    val parPhrase = v.getJSONArray(mot)
                    vedettes[mot] = (0 until parPhrase.length()).map { rang ->
                        val bornes = parPhrase.getJSONArray(rang)
                        (0 until bornes.length()).map { i ->
                            val couple = bornes.getJSONArray(i)
                            couple.getInt(0) until couple.getInt(1)
                        }
                    }
                }
            }
            LectureExemples(lues, traduites, vedettes)
        } catch (e: Exception) {
            // Sans exemples la fiche garde son sens et ses formes : la
            // section disparaît, rien d'autre ne change.
            Log.e(TAG, "Actif $ASSET_EXEMPLES illisible: ${e.message}", e)
            LectureExemples(emptyMap(), emptyMap(), emptyMap())
        }

    /**
     * Charge la table des identifiants d'article. Sans effet si elle l'est
     * déjà.
     *
     * Préchargée avec les exemples, sur le même fil : elle ne sert qu'au
     * dernier geste de la fiche, mais l'analyser à ce moment-là ferait
     * attendre le navigateur.
     */
    fun chargerArticles(context: Context) {
        synchronized(verrouArticles) {
            if (articlesCharges) return
            articlesCharges = true

            try {
                val contenu = BufferedReader(
                    InputStreamReader(context.assets.open(ASSET_LOD_IDS))
                ).use { it.readText() }

                val table = JSONObject(contenu).getJSONObject("articles")
                val lues = HashMap<String, String>(table.length())

                val cles = table.keys()
                while (cles.hasNext()) {
                    val mot = cles.next()
                    lues[mot] = table.getString(mot)
                }

                articlesLod = lues
                Log.d(TAG, "${lues.size} articles du LOD indexés")
            } catch (e: Exception) {
                // Sans la table, le bouton retombe sur la recherche du LOD :
                // dégradé, pas cassé.
                Log.e(TAG, "Actif $ASSET_LOD_IDS illisible: ${e.message}", e)
                articlesLod = emptyMap()
            }
        }
    }

    /**
     * Identifiant de l'article du LOD qui a fourni la glose de [mot], ou
     * `null` si l'on ne le connaît pas.
     *
     * Sert à fabriquer `lod.lu/artikel/<id>`, la seule adresse de lod.lu qui
     * arrive sur l'article. Sa route de recherche, `/sich/<langue>/<mot>`,
     * n'est pas utilisable depuis l'extérieur : le composant qui la sert émet
     * sa requête sur un bus d'événements au moment où il se monte, et lors
     * d'une ouverture à froid — c'est-à-dire chaque fois qu'on y arrive par un
     * lien — l'écouteur n'existe pas encore. La recherche est perdue et la
     * page propose d'ajouter le mot au dictionnaire, même pour « Haus ».
     */
    fun articleLod(context: Context, mot: String): String? {
        chargerArticles(context)
        return articlesLod[mot]
    }

    /** Charge la table des catégories. Sans effet si elle l'est déjà. */
    fun chargerCategories(context: Context) {
        synchronized(verrouCategories) {
            if (categoriesChargees) return
            categoriesChargees = true

            try {
                val contenu = BufferedReader(
                    InputStreamReader(context.assets.open(ASSET_CATEGORIES))
                ).use { it.readText() }

                val table = JSONObject(contenu).getJSONObject("categories")
                val lues = HashMap<String, String>(table.length())
                val cles = table.keys()
                while (cles.hasNext()) {
                    val mot = cles.next()
                    lues[mot] = table.getString(mot)
                }
                categoriesLod = lues
            } catch (e: Exception) {
                // Sans la table, la carte retombe sur la majuscule du nom.
                Log.e(TAG, "Actif $ASSET_CATEGORIES illisible: ${e.message}", e)
                categoriesLod = emptyMap()
            }
        }
    }

    /**
     * Catégorie du [mot] affiché par une fiche (« Nom féminin », « Verbe »),
     * en ressource à traduire, ou `null` si le LOD ne la donne pas.
     */
    @StringRes
    fun categorie(context: Context, mot: String): Int? {
        Essentiels.listes(context).firstNotNullOfOrNull { it.categories[mot] }?.let { return libelleCategorie(it) }
        chargerCategories(context)
        return categoriesLod[mot]?.let { libelleCategorie(it) }
    }

    /**
     * Le libellé de [nature] à la longueur d'une ligne serrée : la pastille
     * de la carte, la ligne d'un résultat du Wierderbuch.
     *
     * Seuls les trois genres composés changent (« Nom m. ou f. ») : ils
     * touchent 284 mots sur 26 241, et ce sont les seuls libellés qui ne
     * tiennent pas à côté d'un mot. L'abréviation est celle des dictionnaires ;
     * [libelleCategorie] garde les libellés entiers pour qui a la place, la
     * fiche notamment.
     */
    @StringRes
    fun categorieCourte(@StringRes nature: Int): Int = when (nature) {
        R.string.cat_nom_mf -> R.string.cat_nom_mf_court
        R.string.cat_nom_mn -> R.string.cat_nom_mn_court
        R.string.cat_nom_fn -> R.string.cat_nom_fn_court
        else -> nature
    }

    /** `"SUBST F"` → « Nom féminin ». `null` pour un code inconnu. */
    @StringRes
    fun libelleCategorie(code: String): Int? {
        val parties = code.split(" ")
        return when (parties[0]) {
            "SUBST" -> when (parties.getOrNull(1)) {
                "F" -> R.string.cat_nom_f
                "M" -> R.string.cat_nom_m
                "N" -> R.string.cat_nom_n
                "MF" -> R.string.cat_nom_mf
                "MN" -> R.string.cat_nom_mn
                "FN" -> R.string.cat_nom_fn
                else -> R.string.cat_nom
            }
            "NP" -> R.string.cat_nom_propre
            "VRB" -> R.string.cat_verbe
            "ADJ" -> R.string.cat_adjectif
            "ADV" -> R.string.cat_adverbe
            "NB" -> R.string.cat_nombre
            "PRON" -> R.string.cat_pronom
            "PRONADV" -> R.string.cat_adverbe_pronominal
            "INTERJ" -> R.string.cat_interjection
            "PREP" -> R.string.cat_preposition
            "CONJ" -> R.string.cat_conjonction
            "VRBPART" -> R.string.cat_particule_verbale
            "PART" -> R.string.cat_particule
            "ART" -> R.string.cat_article
            // Pas un code du LOD : celui des expressions des essentiels.
            "EXPR" -> R.string.cat_expression
            else -> null
        }
    }

    /**
     * Phrases illustrant un résultat de recherche, au plus deux.
     *
     * Le filtre est celui de tout le reste de l'application, à une nuance
     * près : une phrase est écartée si elle contient une forme mise de côté
     * **autre que le mot cherché**. Chercher « Kierch » donne donc bien la
     * phrase du LOD qui l'emploie — c'est une réponse à une question posée,
     * pas une proposition — mais la fiche de « Mass » ne ramène pas la messe
     * par la bande.
     *
     * C'est [MotsEcartes.estEcarte] et non `phraseEcartee` : ces phrases sont
     * écrites par un dictionnaire pour illustrer un mot, pas tirées de
     * dépêches comme celles de Wuertlück. Écarter tout ce que touche un fait
     * divers priverait « Police » ou « Accident » de leur exemple, alors que
     * c'est justement l'emploi de ces mots-là qu'il s'agit de montrer.
     */
    fun exemples(context: Context, resultat: Resultat): List<String> =
        exemplesTraduits(context, resultat).map { it.phrase }

    /**
     * Les mêmes phrases que [exemples], chacune avec sa traduction française
     * quand le ZLS en a publié une. Le filtre de neutralité porte sur la
     * phrase luxembourgeoise ; sa traduction part ou reste avec elle.
     */
    fun exemplesTraduits(context: Context, resultat: Resultat): List<Exemple> {
        chargerExemples(context)
        val phrases = exemples[resultat.mot] ?: return emptyList()
        val traductions = traductionsExemples[resultat.mot]
        val vedettes = vedettesExemples[resultat.mot]
        val duMot = (resultat.formes + resultat.mot)
            .mapTo(HashSet()) { AccentTolerantMatcher.normalize(it) }
        return phrases.mapIndexedNotNull { rang, phrase ->
            val ecartee = decouperEnMots(phrase).any { mot ->
                AccentTolerantMatcher.normalize(mot) !in duMot &&
                    MotsEcartes.estEcarte(mot)
            }
            if (ecartee) null
            else Exemple(
                phrase,
                traductions?.getOrNull(rang),
                vedettes?.getOrNull(rang).orEmpty(),
                rang
            )
        }
    }

    /**
     * Une phrase d'exemple du LOD, sa traduction officielle s'il y en a une,
     * et l'emplacement du mot qu'elle illustre si la source le désigne.
     */
    data class Exemple(
        val phrase: String,
        val traduction: String?,
        val vedettes: List<IntRange> = emptyList(),
        /** Le rang de la phrase dans l'actif, qui aligne ses autres tables : voir [sonsExemples]. */
        val rang: Int = -1
    )

    /**
     * L'identifiant de l'enregistrement de chaque phrase d'exemple de [mot],
     * dans l'ordre de l'actif (`null` pour une phrase sans enregistrement) :
     * le nom du fichier que lod.lu sert pour elle. Voir
     * `Dictionnaires/generate_sons_exemples.py` ; l'appli ne range que ces
     * identifiants, le son se lit sur lod.lu au toucher de 🔊.
     *
     * L'actif (1,4 Mo) n'est lu qu'à la première fiche entière qui le
     * demande, sur le fil qui la prépare.
     */
    fun sonsExemples(context: Context, mot: String): List<String?> {
        val table = synchronized(verrouSons) {
            sons ?: lireSons(context).also { sons = it }
        }
        return table[mot]?.split('|')?.map { it.ifEmpty { null } } ?: emptyList()
    }

    private val verrouSons = Any()
    private var sons: Map<String, String>? = null

    private fun lireSons(context: Context): Map<String, String> = try {
        val table = HashMap<String, String>(32768)
        BufferedReader(InputStreamReader(context.assets.open(ASSET_SONS_EXEMPLES))).useLines { lignes ->
            lignes.forEach { l ->
                val tab = l.indexOf('\t')
                if (tab > 0) table[l.substring(0, tab)] = l.substring(tab + 1)
            }
        }
        table
    } catch (e: Exception) {
        // Sans l'actif, les phrases s'affichent sans 🔊, comme avant.
        Log.e(TAG, "Actif $ASSET_SONS_EXEMPLES illisible: ${e.message}", e)
        emptyMap()
    }

    /** Les mots d'une phrase, la ponctuation et les élisions retirées. */
    fun decouperEnMots(phrase: String): List<String> =
        phrase.split(Regex("[^\\p{L}]+")).filter { it.isNotEmpty() }

    /**
     * [texte] avec en gras le mot que la phrase illustre.
     *
     * Sert aux trois endroits qui montrent une phrase du LOD sous un mot : la
     * fiche du Wierderbuch, le panneau de la carte du carnet (qui est aussi
     * celui de la carte imprimée) et la bulle du dictionnaire de la visite
     * guidée. Le gras **s'ajoute** au style du `TextView` (un [StyleSpan]
     * compose avec lui), donc la phrase de la carte reste en italique et son
     * mot sort en gras italique.
     *
     * **La source désigne son mot, on ne le devine pas.** [vedettes] vient du
     * `<inflectedHeadword>` du LOD, c'est-à-dire exactement ce que lod.lu met
     * en gras. [texte] peut encadrer la phrase (les guillemets de la carte) :
     * les bornes sont comptées sur la phrase seule, d'où [phrase], qu'on y
     * retrouve pour les décaler.
     *
     * Sans vedette, repli sur les formes de la famille, qui était la règle
     * jusqu'au 2026-11-23 : c'est ce qui sert aux cartes qui écrivent leur
     * propre phrase (l'accueil, la Fierkelsmaart) et aux nombres de Zuelwuert,
     * qui ne viennent pas du LOD.
     */
    fun enGras(
        texte: CharSequence,
        phrase: String?,
        vedettes: List<IntRange>,
        formes: Collection<String>
    ): CharSequence {
        if (phrase == null || vedettes.isEmpty()) return enGras(texte, formes)
        val debutPhrase = texte.toString().indexOf(phrase)
        // La phrase est parfois posée dans un cadre (les guillemets de la
        // carte) : les bornes du LOD sont comptées sur elle seule.
        if (debutPhrase < 0) return enGras(texte, formes)
        val rendu = SpannableString(texte)
        for (vedette in vedettes) {
            val debut = debutPhrase + vedette.first
            val fin = debutPhrase + vedette.last + 1
            // Un actif désaccordé avec la phrase ne doit pas lever
            // d'exception au milieu d'une fiche : on laisse la phrase maigre.
            if (debut < 0 || fin > texte.length || debut >= fin) return enGras(texte, formes)
            rendu.setSpan(StyleSpan(Typeface.BOLD), debut, fin, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        return rendu
    }

    /**
     * [texte] avec en gras toutes les formes de [formes] qu'il emploie.
     *
     * Le repli, quand la source ne désigne pas son mot. On met en gras toute
     * forme de la famille, pas seulement celle qui est affichée : la phrase du
     * LOD emploie le mot fléchi (« eng Kolonie **Ameisen** » sous « Ameis »),
     * et chercher la seule forme affichée n'en surlignerait presque jamais
     * aucune.
     *
     * La comparaison passe par [AccentTolerantMatcher.normalize] des deux
     * côtés, donc la casse et les accents ne font pas rater un mot ; les
     * limites viennent de [decouperEnMots], si bien qu'une forme incluse dans
     * un autre mot (« A » dans « Aarbecht ») n'est pas grassée.
     */
    fun enGras(texte: CharSequence, formes: Collection<String>): CharSequence {
        val cherchees = formes.mapTo(HashSet()) { AccentTolerantMatcher.normalize(it) }
        val plat = texte.toString()
        val rendu = SpannableString(texte)
        var depuis = 0
        for (mot in decouperEnMots(plat)) {
            val debut = plat.indexOf(mot, depuis)
            if (debut < 0) continue
            depuis = debut + mot.length
            if (AccentTolerantMatcher.normalize(mot) in cherchees) {
                rendu.setSpan(StyleSpan(Typeface.BOLD), debut, depuis, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        return rendu
    }

    /**
     * [texte] avec en gras le mot français que [glose] donne pour sens.
     *
     * Le pendant français de [enGras], aux mêmes trois endroits : la carte du
     * carnet (donc la carte imprimée), la fiche du Wierderbuch et la bulle de
     * la visite. La phrase luxembourgeoise montre le mot à l'œuvre, la ligne
     * grise dessous dit ce qu'il veut dire : faire ressortir les deux relie
     * l'un à l'autre d'un coup d'œil, ce que la lecture seule demande de
     * reconstituer.
     *
     * **Ici la source ne désigne rien, et c'est tout le problème.** Le LOD
     * balise son mot dans sa phrase (`<inflectedHeadword>`, voir [enGras]),
     * mais la traduction vient du corpus du ZLS, publiée phrase entière, sans
     * correspondance mot à mot. Il faut donc retrouver la glose dans la
     * traduction, et cela ne réussit pas toujours : mesuré sur les 4 218
     * phrases traduites que portent les actifs, le gras se pose sur **66,2 %**
     * d'entre elles, s'abstient par ambiguïté sur 1,2 %, et ne trouve rien sur
     * 32,6 %. Ce dernier tiers n'est pas un défaut à corriger : la traduction
     * est fidèle à la phrase, pas au mot. « Gedanken » se glose « pensée » et
     * sa phrase dit « changer les idées » ; « Kutsch » se glose « landau » et
     * sa phrase dit « poussette » ; « Brennnessel » se glose « ortie » dans une
     * phrase imagée qui ne parle pas d'orties. Une ligne sans gras ne se
     * remarque pas ; un gras sur le mauvais mot, si. D'où trois règles :
     *
     * - **L'acception se retrouve entière ou pas du tout.** « gëftgréng » se
     *   glose « vert criard » et sa phrase dit « vert vif » : grasser le seul
     *   « vert » donnerait une moitié d'expression. Accepter les mots isolés
     *   d'une acception gagnait 4,8 points et produisait « en couche **très**
     *   fine » pour « très fin ».
     * - **Le pluriel passe**, un « s » de plus ou de moins sur un mot d'au
     *   moins quatre lettres : sans lui « chômeur » manquait « le nombre de
     *   chômeurs » et « ortie » manquait « tomber dans les orties ». Il vaut
     *   13 points à lui seul. On ne va pas plus loin : conjuguer les verbes
     *   français ici serait une grammaire de plus à tenir.
     * - **Deux acceptions trouvées dans la même phrase, on s'abstient.** La
     *   glose liste les sens d'un mot, pas d'une phrase, et rien ne dit lequel
     *   celle-ci emploie.
     *
     * Les parenthèses de la glose sont écartées : « tombé (au champ
     * d'honneur) » se cherche comme « tombé ».
     */
    fun glosEnGras(texte: CharSequence, glose: String?): CharSequence {
        val positions = placesDeLaGlose(texte.toString(), glose)
        if (positions.isEmpty()) return texte
        val rendu = SpannableString(texte)
        for (position in positions) {
            rendu.setSpan(
                StyleSpan(Typeface.BOLD), position.first, position.last + 1,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        return rendu
    }

    /**
     * Où mettre le gras dans [texte] pour [glose], vide s'il ne faut pas.
     *
     * La décision de [glosEnGras], séparée de la pose du style : les classes de
     * style d'Android n'existent pas dans la suite de tests, qui vérifie donc
     * ici ce qui se voit à l'écran là-bas.
     */
    fun placesDeLaGlose(texte: String, glose: String?): List<IntRange> {
        if (glose.isNullOrBlank()) return emptyList()
        val jetons = jetonsAvecPositions(texte)
        if (jetons.isEmpty()) return emptyList()
        val plies = jetons.map { AccentTolerantMatcher.normalize(texte.substring(it.first, it.last + 1)) }
        var retenues: List<IntRange>? = null
        for (acception in acceptions(glose)) {
            val cible = jetonsAvecPositions(acception)
                .map { AccentTolerantMatcher.normalize(acception.substring(it.first, it.last + 1)) }
            if (cible.isEmpty()) continue
            val trouvees = occurrences(plies, jetons, cible)
            if (trouvees.isEmpty()) continue
            // Un deuxième sens présent dans la même phrase : on ne tranche pas.
            if (retenues != null) return emptyList()
            retenues = trouvees
        }
        return retenues.orEmpty()
    }

    /** Les acceptions d'une glose, leurs précisions entre parenthèses retirées. */
    private fun acceptions(glose: String): List<String> = glose.split(',')
        .map { it.replace(Regex("\\([^)]*\\)"), " ").trim() }
        .filter { it.isNotEmpty() }

    /** Les mots de [texte] avec leur place, pour pouvoir y poser un style. */
    private fun jetonsAvecPositions(texte: String): List<IntRange> =
        Regex("\\p{L}+").findAll(texte).map { it.range }.toList()

    /** Où [cible], suite de mots pliés, se lit entière dans la phrase. */
    private fun occurrences(
        plies: List<String>,
        jetons: List<IntRange>,
        cible: List<String>
    ): List<IntRange> {
        if (cible.size > plies.size) return emptyList()
        val trouvees = mutableListOf<IntRange>()
        for (depart in 0..plies.size - cible.size) {
            if (cible.indices.all { memeMot(plies[depart + it], cible[it]) }) {
                trouvees.add(jetons[depart].first..jetons[depart + cible.size - 1].last)
            }
        }
        return trouvees
    }

    /** Deux mots pliés égaux, au pluriel français près. */
    private fun memeMot(mot: String, cible: String): Boolean = mot == cible ||
        (cible.length >= 4 && mot == cible + "s") ||
        (mot.length >= 4 && cible == mot + "s")

    /**
     * Un résultat de recherche : le mot, sa glose, et ses autres formes.
     *
     * [formes] est vide quand le mot n'a pas de famille — un nom propre, un
     * invariable, ou une forme que l'index du LOD ne rattache à rien.
     */
    data class Resultat(
        val mot: String,
        val glose: String,
        val formes: List<String> = emptyList()
    )

    /**
     * Cherche dans les deux sens : un mot luxembourgeois comme un mot français.
     *
     * L'utilisateur qui ouvre un dictionnaire ne sait pas toujours de quel côté
     * il se tient — il tape « maison » aussi souvent que « Haus ». Distinguer
     * les deux champs de saisie aurait demandé de lui poser la question ; les
     * deux sens partagent donc le même champ, et le classement fait le tri.
     *
     * Le sens de la requête est **déduit, pas demandé** : si un mot du
     * dictionnaire se glose exactement par ce qui est tapé, alors ce qui est
     * tapé est du français, et les mots dont c'est le sens passent devant.
     *
     * Cette passe préalable n'est pas un raffinement. Le luxembourgeois a
     * emprunté « Maison » au français — c'est une forme du dictionnaire à part
     * entière, glosée « maison médicale de garde, maison relais ». Une
     * recherche de « maison » la trouvait donc comme forme exacte, rang le plus
     * fort, et reléguait « Haus » derrière elle. Le même piège attend
     * « Accident », « Budget », « Service » : tous les emprunts, c'est-à-dire
     * précisément les mots qu'un francophone tape en premier.
     *
     * Cinq rangs ensuite, du plus sûr au plus lâche : la glose exacte (une
     * acception entière, pas un fragment) quand la requête est française, la
     * forme luxembourgeoise exacte, le préfixe luxembourgeois, la glose où la
     * requête **commence un mot**, puis la glose où elle n'est qu'un morceau.
     * À rang égal, le mot le plus court d'abord : c'est presque toujours le
     * lemme plutôt qu'un composé.
     *
     * Ce dernier rang était confondu avec le précédent, et c'est ce qui rendait
     * les mots courts inutilisables. Mesuré sur l'actif livré : « eau » donnait
     * 38 lignes sur 40 où le mot n'est qu'un fragment — « beaucoup »,
     * « nouveau », « de nouveau » ; « chat » en donnait 26, tous tirés de
     * « achat » et « châtaigne » (le repli des accents efface l'accent
     * circonflexe). Ces résultats ne sont pas écartés, seulement relégués : un
     * « maisonnette » reste trouvable, et une requête qui n'a que cela vaut
     * mieux qu'un écran vide.
     *
     * Les résultats sont enfin **regroupés par famille** : une ligne par mot du
     * LOD, portant le représentant, et non une ligne par flexion.
     */
    /**
     * Requête débarrassée de ce que le clavier ou le doigt ajoutent autour du
     * mot : espace posée après une suggestion, point, virgule, guillemets.
     * « Gromper . » cherchait « gromper . » et ne trouvait rien. L'intérieur
     * est gardé tel quel, espaces réduites à une : les gloses françaises en
     * ont (« pomme de terre », « tape-à-l'œil »).
     */
    internal fun nettoyerRequete(requete: String): String =
        requete.trim { !it.isLetterOrDigit() }.replace(Regex("\\s+"), " ")

    fun rechercher(context: Context, requete: String, maximum: Int = 40): List<Resultat> {
        charger(context)
        chargerFamilles(context)
        val pliee = AccentTolerantMatcher.normalize(nettoyerRequete(requete))
        if (pliee.isEmpty()) return emptyList()

        val index = indexRecherche()

        fun sensExact(entree: Entree) =
            entree.glosePliee.split(",").any { it.trim() == pliee }

        val requeteFrancaise = index.any { sensExact(it) }
        val rangFormeExacte = if (requeteFrancaise) 1 else 0

        val trouves = ArrayList<Pair<Int, Entree>>()
        for (entree in index) {
            // `parLaGlose` distingue « l'utilisateur a tapé ce mot » de
            // « l'application le propose » : le rang ne suffit pas, puisque 0
            // et 1 se confondent quand la requête n'est pas française.
            var parLaGlose = false
            val rang = when {
                // N'arrive que si la requête est française : sinon aucune glose
                // ne lui est exactement égale.
                sensExact(entree) -> { parLaGlose = true; 0 }
                entree.formePliee == pliee -> rangFormeExacte
                entree.formePliee.startsWith(pliee) -> 2
                debuteUnMot(entree.glosePliee, pliee) -> { parLaGlose = true; 3 }
                entree.glosePliee.contains(pliee) -> { parLaGlose = true; 4 }
                else -> continue
            }
            // Une grossièreté atteinte par son sens français est une
            // proposition de l'application — chercher « chat » sortait
            // « Fotz », glosé « chatte, salope ». Atteinte par sa forme, elle
            // reste : le dictionnaire répond à qui l'interroge. C'est la même
            // ligne que partout ailleurs, jamais proposé, toujours trouvable.
            if (parLaGlose && MotsEcartes.estGrossier(entree.forme)) continue
            trouves.add(rang to entree)
        }

        // Une entrée par famille, au meilleur rang qu'une de ses formes ait
        // atteint : chercher « Haiser » doit mener à « Haus » aussi sûrement
        // que chercher « Haus », et ne le montrer qu'une fois.
        val meilleurs = LinkedHashMap<String, Pair<Int, Entree>>()
        for ((rang, entree) in trouves) {
            val cle = representantDe[entree.forme] ?: entree.forme
            val actuel = meilleurs[cle]
            if (actuel == null || rang < actuel.first) meilleurs[cle] = rang to entree
        }

        return meilleurs.entries
            .sortedWith(compareBy({ it.value.first }, { it.key.length }, { it.key }))
            .take(maximum)
            .map { (representant, trouve) ->
                Resultat(
                    representant,
                    // La glose montrée est celle du représentant, pour qu'elle
                    // s'accorde au mot affiché ; celle de la forme trouvée ne
                    // sert que si le représentant n'est pas glosé.
                    traductions[representant] ?: trouve.second.glose,
                    formesDe[representant] ?: emptyList()
                )
            }
    }

    /**
     * La requête commence-t-elle un mot du texte ?
     *
     * Écrit à la main plutôt qu'avec une expression régulière : la boucle
     * tourne sur 88 852 gloses à chaque frappe, et compiler un motif par
     * recherche coûterait plus que la recherche elle-même. Un mot commence là
     * où le caractère précédent n'est pas une lettre — les deux textes sont
     * déjà repliés en minuscules sans accents.
     */
    private fun debuteUnMot(texte: String, motif: String): Boolean {
        var depuis = 0
        while (true) {
            val i = texte.indexOf(motif, depuis)
            if (i < 0) return false
            if (i == 0 || !texte[i - 1].isLetter()) return true
            depuis = i + 1
        }
    }

    /**
     * La fiche d'une forme donnée : sa glose, et les autres formes de sa
     * famille.
     *
     * C'est ce que [rechercher] fabrique pour chaque résultat, mais sans passer
     * par la recherche : le carnet connaît déjà la forme exacte, il lui manque
     * seulement de quoi la présenter.
     *
     * **La glose de la forme l'emporte sur celle de son représentant**, et
     * c'est l'inverse de ce que fait [rechercher]. La raison tient au sens de
     * lecture : la recherche affiche le représentant et doit donc le gloser
     * lui, tandis que le carnet affiche la forme rencontrée et doit donc
     * gloser celle-là. Prendre le représentant présentait le substantif
     * « Notze » (utilité) sous la glose du verbe « notzen » (profiter de) —
     * le même piège que « rout », rouge et non « se reposer ». Le repli sur le
     * représentant reste, pour les flexions que le LOD ne glose pas seules.
     *
     * [Resultat.mot] porte le représentant : c'est la clé sous laquelle les
     * phrases d'exemple sont rangées, donc ce qu'attend [exemples].
     */
    fun fiche(context: Context, mot: String): Resultat {
        charger(context)
        // Un homographe des essentiels (« Mee », mai) ne prend ni la famille
        // ni les phrases du mot qu'il n'est pas (« mee », mais).
        if (Essentiels.listes(context).any { mot in it.isoles }) {
            return Resultat(mot, traductions[mot] ?: "", emptyList())
        }
        chargerFamilles(context)
        val representant = representantDe[mot]
            ?: representantDe[mot.lowercase()]
            ?: mot
        val glose = traductions[mot]
            ?: traductionsMinuscules[mot.lowercase()]
            ?: traductions[representant]
            ?: ""
        return Resultat(representant, glose, formesDe[representant] ?: emptyList())
    }

    /** Glose française d'un mot, ou null s'il n'en a pas. */
    fun traduire(context: Context, mot: String): String? {
        charger(context)
        if (mot.isEmpty()) return null
        return traductions[mot] ?: traductionsMinuscules[mot.lowercase()]
    }

    /**
     * Glose prête à afficher à côté du mot, ou chaîne vide.
     * Le point médian sépare mieux que les parenthèses sur une seule ligne.
     */
    fun libelle(context: Context, mot: String, prefixe: String = "· "): String {
        val glose = traduire(context, mot) ?: return ""
        return "$prefixe$glose"
    }

    /**
     * Vrai si la glose apprend quelque chose, c'est-à-dire si au moins une de
     * ses acceptions diffère du mot lui-même.
     *
     * Le luxembourgeois emprunte massivement au français, si bien que 2 744 des
     * 88 852 formes glosées le sont par elles-mêmes : « Accident » → accident,
     * « Budget » → budget, « Ministère » → ministère. La glose est exacte, elle
     * n'est simplement d'aucun secours — et fait passer le jeu pour cassé. Même
     * chose pour les localités dont le nom ne se traduit pas (« Käerjeng »).
     *
     * La comparaison passe par [AccentTolerantMatcher.normalize], qui plie déjà
     * la casse et les accents pour le correcteur : sans cela « Enquête » →
     * « enquête » passerait au travers. Le mot arrive déjà plié, et la glose
     * se parcourt sans être découpée en liste : voir [proposables].
     */
    private fun gloseInstructive(motPlie: String, glose: String): Boolean {
        var debut = 0
        while (true) {
            val fin = glose.indexOf(',', debut).let { if (it < 0) glose.length else it }
            if (AccentTolerantMatcher.normalize(glose.substring(debut, fin).trim()) != motPlie) return true
            if (fin == glose.length) return false
            debut = fin + 1
        }
    }

    /**
     * Vrai si l'application peut proposer ce mot d'elle-même.
     *
     * Trois conditions, et c'est le point de passage unique du mot du jour,
     * des mots à découvrir et des trois jeux qui tirent un mot : la glose
     * apprend quelque chose (voir [gloseInstructive]), le mot n'est pas un nom
     * propre pour le LOD (la liste `noms_propres` de l'actif), et il n'est pas de ceux que
     * [MotsEcartes] tient à l'écart. Une glose absente laisse une ligne vide,
     * une glose égale au mot laisse une ligne inutile, et les deux se lisent de
     * la même façon — le mot n'est pas traduit.
     *
     * Le calcul est fait une fois pour toutes au chargement : voir
     * [proposables].
     */
    fun estProposable(context: Context, mot: String): Boolean {
        charger(context)
        return AccentTolerantMatcher.normalize(mot) in proposables
    }

    /**
     * Restreint une réserve de mots à ceux dont la traduction apprend quelque
     * chose. C'est ce qui alimente le tirage des trois jeux qui choisissent un
     * mot ; la table complète, elle, reste consultable — un mot glosé par
     * lui-même croisé ailleurs (une réponse de Wuertlück, par exemple) affiche
     * toujours sa glose.
     *
     * Le repli n'est pas décoratif : si une régénération du dictionnaire ou un
     * actif manquant vidait la table, filtrer rendrait les trois jeux
     * injouables sans le moindre message. En dessous de [minimum] mots on rend
     * donc la liste d'origine, non traduite mais jouable.
     */
    fun filtrerMotsTraduits(
        context: Context,
        mots: List<String>,
        minimum: Int = 50
    ): List<String> {
        charger(context)
        val traduits = mots.filter { estProposable(context, it) }
        return if (traduits.size >= minimum) traduits else mots
    }

    /** Crédits du LOD, tels qu'ils voyagent dans l'actif lui-même. */
    fun attribution(context: Context): String {
        charger(context)
        return attribution
    }
}

/**
 * Le contexte de l'application, mais dans la langue de l'interface.
 *
 * Les écrans qui chargent les gloses sur un fil de fond passent le contexte
 * de l'application plutôt que l'activité, pour que le fil ne la retienne pas.
 * Or ce contexte suit la langue du **téléphone** : il ignore la langue que
 * l'utilisateur a choisie pour l'appli (Paramètres › Applis › Langue), que
 * seules les activités reçoivent. Avec l'appli en allemand sur un téléphone en
 * anglais, la carte « Stad » disait « city, Luxembourg City » au milieu d'un
 * écran allemand, parce que [TranslationDictionary.langueDemandee] lisait
 * `langue_traductions` dans la mauvaise configuration.
 *
 * La langue de l'appli passe avant celle du téléphone, comme partout
 * ailleurs dans Android ; ce contexte garde la durée de vie de l'application
 * et prend la configuration de l'écran qui le demande.
 */
fun Context.applicatifDansLaLangue(): Context =
    applicationContext.createConfigurationContext(resources.configuration)
