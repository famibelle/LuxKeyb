package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.util.Log
import org.json.JSONObject

/**
 * La carte d'identité d'un mot et ses tables de flexion, pour la fiche en
 * page entière ([FicheComplete]) : idées 26 et 28 de `IDEES-A-EXPLORER.md`.
 *
 * L'actif `luxemburgish_identite.json` est produit par
 * `Dictionnaires/generate_identite.py` à partir des fichiers ouverts du LOD
 * (ZLS, CC0) : rien n'est demandé à lod.lu quand on ouvre une fiche, qui
 * marche donc sans réseau et ne dit à personne quel mot on regarde.
 *
 * Rangé par identifiant d'article (« HAUS1 »), celui que
 * `TranslationDictionary.articleLod` donne pour un mot. Chargé au premier
 * appel seulement, hors du fil principal : seule la fiche en page entière
 * s'en sert.
 */
object IdentiteMot {

    private const val ASSET = "luxemburgish_identite.json"
    private const val TAG = "IdentiteMot"

    /** Les langues des traductions de l'actif, dans l'ordre où il les range. */
    val LANGUES = listOf("fr", "de", "en", "pt")

    /** Un temps du verbe : sa clé dans l'actif et ses six personnes. */
    class Temps(val cle: String, val formes: List<String>)

    class Verbe(
        val participe: String,
        val auxiliaire: String,
        /** Dans l'ordre de l'onglet ; sans les temps que le verbe n'a pas. */
        val temps: List<Temps>
    )

    /** Une ligne de déclinaison : le genre (m, f, ne, p), nominatif et datif. */
    class Ligne(val genre: String, val nominatif: String, val datif: String)

    class Adjectif(val comparatif: String?, val superlatif: String?, val lignes: List<Ligne>)

    class Identite(
        val prononciation: String?,
        /** « A1 » ou « A2 » : le manuel « Schwätzt Dir Lëtzebuergesch? ». */
        val niveau: String?,
        val pluriel: String?,
        /** sans_pluriel, sans_singulier ou surtout_pluriel, quand il n'y a pas de pluriel. */
        val nombre: String?,
        /** Langue → première traduction du premier sens. */
        val traductions: Map<String, String>,
        val verbe: Verbe?,
        val adjectif: Adjectif?,
        /** Les synonymes qui peuvent devenir des cartes, huit au plus. */
        val synonymes: List<String> = emptyList(),
        /** Les mots apparentés (« voir aussi » du LOD : variante, féminin, dérivé). */
        val apparentes: List<String> = emptyList()
    )

    /**
     * L'ordre de l'onglet Conjugaison. Le conditionnel se montre une fois :
     * la forme simple (« ech géing ») quand le LOD la donne, sinon la
     * périphrase (« ech géif goen »), voir [lire].
     */
    private val ORDRE_TEMPS = listOf("pres", "prt", "pc", "pqp", "cond", "condp", "imp")

    private var articles: JSONObject? = null
    private var charge = false

    @Synchronized
    private fun charger(context: Context): JSONObject? {
        if (charge) return articles
        charge = true
        articles = try {
            val texte = context.assets.open(ASSET).bufferedReader().use { it.readText() }
            JSONObject(texte).getJSONObject("articles")
        } catch (e: Exception) {
            // Sans l'actif, la fiche perd son tableau et son onglet : rien d'autre.
            Log.e(TAG, "Actif $ASSET illisible: ${e.message}", e)
            null
        }
        return articles
    }

    /** L'identité de l'article [idLod], ou `null` si l'actif ne le connaît pas. */
    fun lire(context: Context, idLod: String): Identite? {
        val o = charger(context)?.optJSONObject(idLod) ?: return null
        val traductions = o.optString("t").takeIf { it.isNotEmpty() }?.split("|")
            ?.mapIndexedNotNull { i, t -> LANGUES.getOrNull(i)?.takeIf { t.isNotBlank() }?.let { it to t } }
            ?.toMap() ?: emptyMap()
        return Identite(
            prononciation = o.optString("i").ifEmpty { null },
            niveau = o.optString("n").ifEmpty { null },
            pluriel = o.optString("pl").ifEmpty { null },
            nombre = o.optString("nb").ifEmpty { null },
            traductions = traductions,
            verbe = o.optJSONObject("v")?.let { verbe(it) },
            adjectif = o.optJSONObject("a")?.let { adjectif(it) },
            synonymes = o.optString("sy").split("|").filter { it.isNotEmpty() },
            apparentes = o.optString("va").split("|").filter { it.isNotEmpty() }
        )
    }

    private fun verbe(v: JSONObject): Verbe {
        val participe = v.optString("pp")
        val infinitif = v.optString("inf")
        fun formes(cle: String): List<String>? = v.optString(cle).takeIf { it.isNotEmpty() }
            ?.split("|")
            ?.map { developper(it, participe, infinitif) }
        val temps = ORDRE_TEMPS.mapNotNull { cle ->
            val f = when (cle) {
                "cond" -> formes("cond") ?: formes("condg")
                else -> formes(cle)
            }
            f?.let { Temps(cle, it) }
        }
        return Verbe(participe, v.optString("aux"), temps)
    }

    /** Le contraire de `compacter` dans le générateur : « ass ~ » → « ass gaangen ». */
    internal fun developper(forme: String, participe: String, infinitif: String): String = when {
        forme.endsWith("~") -> forme.dropLast(1) + participe
        forme.endsWith("^") -> forme.dropLast(1) + infinitif
        else -> forme
    }

    private fun adjectif(a: JSONObject): Adjectif {
        val lignes = listOf("m", "f", "ne", "p").mapNotNull { g ->
            val cases = a.optString(g).takeIf { it.isNotEmpty() }?.split("|") ?: return@mapNotNull null
            Ligne(g, cases.getOrElse(0) { "" }, cases.getOrElse(1) { "" })
        }
        return Adjectif(a.optString("c").ifEmpty { null }, a.optString("s").ifEmpty { null }, lignes)
    }
}
