package com.example.kreyolkeyboard.magazine

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * Le magazine *Wuertschatz* dans l'application : les numéros parus, leur
 * téléchargement et leur lecture hors ligne.
 *
 * **Ce qu'on télécharge, c'est l'EPUB du site, tel quel.** Ce n'est pas un
 * choix d'économie, c'est ce qui rend la lecture confortable : les pages d'un
 * EPUB sont du vrai HTML, avec leur texte et leurs dessins, si bien que le
 * lecteur peut les refaire à la largeur de l'écran ([LecteurMagazine]). Un
 * numéro en images pèserait presque le double et donnerait du texte figé.
 *
 * Le fichier descend dans `filesDir/magazine/<id>.epub`, que les deux fichiers
 * de règles de sauvegarde laissent sur le téléphone : seules les préférences
 * partent au nuage, donc un numéro ne voyage pas d'un appareil à l'autre. Il
 * se reprend sur le site en un toucher.
 *
 * Le téléphone ne contacte le site **que** quand on demande un numéro, jamais
 * en arrière-plan, et la requête n'emporte rien, pas même un identifiant. La
 * dictée reste le seul autre moment où l'application parle au réseau.
 *
 * La liste et les couvertures (94 Ko) sont dans l'APK, écrites par
 * `magazine/asset_appli.py` d'après ce qui est publié dans `docs/magazine/` ;
 * `magazine/fabriquer.py --site` l'appelle, car une liste tenue à la main
 * vieillirait au premier numéro suivant.
 */
object Magazine {

    private const val TAG = "Magazine"
    private const val LISTE = "magazine.json"
    private const val DELAI_CONNEXION_MS = 15_000
    private const val DELAI_LECTURE_MS = 20_000

    /** Un numéro paru. [id] est à la fois le dossier du magazine et le nom du fichier. */
    data class Numero(
        val id: String,
        val niveau: String,
        val titre: String,
        val numero: String,
        val resume: String,
        val pages: Int,
        val octets: Long
    ) {
        /** « n° 1 · 16 pages · 4,4 Mo », la ligne sous le titre. */
        fun sousTitre(): String =
            listOf(numero, "$pages pages", enMo(octets))
                .filter { it.isNotEmpty() }.joinToString(" · ")

        /** Ce que lit TalkBack : le niveau y est, car le jeton qui le porte est un dessin. */
        fun annonce(): String = "$titre, $niveau, ${sousTitre()}"
    }

    private var liste: List<Numero>? = null
    private var site: String = "https://famibelle.github.io/LuxKeyb/"

    /**
     * Les numéros, des enfants au B1, dans l'ordre de l'actif. Lu une fois ;
     * à appeler hors du fil principal la première fois.
     */
    @Synchronized
    fun numeros(ctx: Context): List<Numero> {
        liste?.let { return it }
        val lus = ArrayList<Numero>()
        try {
            val racine = JSONObject(
                ctx.assets.open(LISTE).bufferedReader().use { it.readText() }
            )
            site = racine.optString("site", site)
            val tableau = racine.getJSONArray("numeros")
            for (i in 0 until tableau.length()) {
                val o = tableau.getJSONObject(i)
                lus += Numero(
                    id = o.getString("id"),
                    niveau = o.getString("niveau"),
                    titre = o.getString("titre"),
                    numero = o.optString("numero"),
                    resume = o.optString("resume"),
                    pages = o.getInt("pages"),
                    octets = o.optLong("octets")
                )
            }
        } catch (e: Exception) {
            // Un actif absent ou tronqué laisse l'écran vide et dit pourquoi,
            // plutôt que de faire tomber l'accueil.
            Log.e(TAG, "liste des numéros illisible", e)
        }
        liste = lus
        return lus
    }

    /** La couverture en vignette, ou `null` si l'actif manque. */
    fun couverture(ctx: Context, n: Numero): Bitmap? = try {
        ctx.assets.open("magazine/${n.id}.webp").use { BitmapFactory.decodeStream(it) }
    } catch (e: Exception) {
        Log.e(TAG, "couverture absente : ${n.id}", e)
        null
    }

    /** L'EPUB sur le site, le même fichier que celui qu'on y télécharge. */
    fun adresseEpub(n: Numero): String = "${site}magazine/wuertschatz-${n.id}.epub"

    /** Le PDF, pour qui veut imprimer le numéro. */
    fun adressePdf(n: Numero): String = "${site}magazine/wuertschatz-${n.id}.pdf"

    /** Le fichier du numéro sur le téléphone, qu'il soit là ou non. */
    fun fichier(ctx: Context, n: Numero): File =
        File(File(ctx.filesDir, "magazine"), "${n.id}.epub")

    fun estTelecharge(ctx: Context, n: Numero): Boolean = fichier(ctx, n).length() > 0

    /** Ce que les numéros gardés occupent sur le téléphone, en octets. */
    fun poidsGarde(ctx: Context): Long =
        File(ctx.filesDir, "magazine").listFiles()?.sumOf { it.length() } ?: 0L

    /** « 4,4 Mo », pour une ligne de la liste. */
    fun enMo(octets: Long): String =
        if (octets <= 0) "" else String.format(Locale.FRANCE, "%.1f Mo", octets / 1048576.0)

    /** Efface un numéro du téléphone. Le site le garde, il se reprend. */
    fun effacer(ctx: Context, n: Numero): Boolean = fichier(ctx, n).delete()

    /**
     * Télécharge le numéro en appelant [avance] avec les octets reçus et le
     * total annoncé. À lancer sur un fil : la méthode bloque.
     *
     * Le fichier descend dans un `.part` renommé une fois complet, sinon une
     * coupure de réseau laisserait une archive tronquée que [estTelecharge]
     * compterait comme bonne et que le lecteur ouvrirait sur une page blanche.
     */
    fun telecharger(ctx: Context, n: Numero, avance: (Long, Long) -> Unit): Boolean {
        val cible = fichier(ctx, n)
        val dossier = cible.parentFile
        if (dossier != null && !dossier.exists() && !dossier.mkdirs()) {
            Log.e(TAG, "dossier impossible : ${dossier.path}")
            return false
        }
        val part = File(cible.path + ".part")
        val co = (URL(adresseEpub(n)).openConnection() as HttpURLConnection).apply {
            connectTimeout = DELAI_CONNEXION_MS
            readTimeout = DELAI_LECTURE_MS
            instanceFollowRedirects = true
        }
        return try {
            if (co.responseCode != HttpURLConnection.HTTP_OK) {
                Log.e(TAG, "${n.id} : HTTP ${co.responseCode}")
                return false
            }
            val total = if (co.contentLength > 0) co.contentLength.toLong() else n.octets
            var recus = 0L
            co.inputStream.use { entree ->
                part.outputStream().use { sortie ->
                    val tampon = ByteArray(32 * 1024)
                    while (true) {
                        val lus = entree.read(tampon)
                        if (lus < 0) break
                        sortie.write(tampon, 0, lus)
                        recus += lus
                        avance(recus, total)
                    }
                }
            }
            if (part.length() <= 0 || !part.renameTo(cible)) {
                part.delete()
                false
            } else true
        } catch (e: Exception) {
            Log.e(TAG, "${n.id} non téléchargé", e)
            part.delete()
            false
        } finally {
            co.disconnect()
        }
    }

    // ------------------------------------------------------------- lecture

    /**
     * Les mêmes préférences que celles du lecteur ([LecteurMagazine]), qui y
     * écrit la page où l'on s'arrête. Elles restent sur le téléphone : c'est
     * une trace de lecture, et les règles de sauvegarde n'emportent au nuage
     * que les réglages du clavier.
     */
    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences("magazine_prefs", Context.MODE_PRIVATE)

    /** Un numéro commencé, et l'index de la page où on s'est arrêté. */
    data class Lecture(val numero: Numero, val page: Int) {
        /** La page telle qu'on la compte en lisant : la première est la 1. */
        fun pageLue(): Int = page + 1

        /** Lu jusqu'au bout : il n'y a plus rien à reprendre. */
        fun finie(): Boolean = page >= numero.pages - 1

        /** De 0 à 1, pour la barre de l'accueil. */
        fun avance(): Float =
            if (numero.pages <= 1) 1f else (page.toFloat() / (numero.pages - 1)).coerceIn(0f, 1f)
    }

    /** L'index de la page retenue, 0 pour un numéro jamais ouvert. */
    fun pageRetenue(ctx: Context, n: Numero): Int =
        prefs(ctx).getInt("page_${n.id}", 0).coerceIn(0, maxOf(0, n.pages - 1))

    /** Un numéro déjà ouvert au moins une fois. */
    fun estOuvert(ctx: Context, n: Numero): Boolean = prefs(ctx).contains("page_${n.id}")

    /**
     * Le dernier numéro ouvert et où on en est, ou `null` si l'on n'a encore
     * rien lu. À appeler hors du fil principal : [numeros] lit un actif.
     */
    fun derniereLecture(ctx: Context): Lecture? {
        val id = prefs(ctx).getString(DERNIER, null) ?: return null
        val n = numeros(ctx).firstOrNull { it.id == id } ?: return null
        return Lecture(n, pageRetenue(ctx, n))
    }

    /** Retient la page, et le numéro comme étant celui qu'on lit en ce moment. */
    fun noterLecture(ctx: Context, n: Numero, page: Int) {
        prefs(ctx).edit().putInt("page_${n.id}", page).putString(DERNIER, n.id).apply()
    }

    private const val DERNIER = "dernier_numero"

    /** Le niveau par lequel un adulte commence, faute de mieux savoir. */
    const val NIVEAU_DEPART = "A1"

    /**
     * Le numéro que l'accueil met en avant quand aucune lecture n'est en
     * cours. Pure, pour être jugée sans téléphone (`MagazineAccueilTest`).
     *
     * Nous publions quatre séries en parallèle (enfants, A1, A2, B1), là où
     * un magazine ordinaire sort un numéro par mois : « le dernier paru » ne
     * veut donc rien dire ici, et il faut choisir un niveau. La règle :
     *
     * - quelqu'un qui a déjà lu reste dans sa série, sur le premier numéro
     *   qu'il n'a pas ouvert, sinon sur le sien ;
     * - personne n'ayant rien lu se voit proposer le [NIVEAU_DEPART], le
     *   niveau d'entrée des adultes, l'application visant les seize ans et
     *   plus. La ligne « Tous les numéros » dessous rattrape en un toucher
     *   celui qui lit avec un enfant ou qui vise plus haut.
     */
    internal fun misEnAvant(tous: List<Numero>, dernierLu: String?, ouverts: Set<String>): Numero? {
        if (tous.isEmpty()) return null
        val lu = dernierLu?.let { id -> tous.firstOrNull { it.id == id } }
        if (lu != null) {
            return tous.firstOrNull { it.niveau == lu.niveau && it.id !in ouverts } ?: lu
        }
        return tous.firstOrNull { it.niveau == NIVEAU_DEPART } ?: tous.first()
    }

    /** [misEnAvant], avec ce que le téléphone sait. */
    fun misEnAvant(ctx: Context): Numero? {
        val tous = numeros(ctx)
        return misEnAvant(
            tous,
            prefs(ctx).getString(DERNIER, null),
            tous.filter { estOuvert(ctx, it) }.map { it.id }.toSet()
        )
    }

    /**
     * Ouvre une adresse dans le navigateur. `NEW_TASK` parce que l'écran est
     * un dialogue : sans lui, la page s'ouvrirait dans la pile de
     * l'application et le retour ramènerait sur un écran vide.
     */
    fun ouvrir(ctx: Context, adresse: String): Boolean = try {
        ctx.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(adresse))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        true
    } catch (e: Exception) {
        Log.e(TAG, "aucun navigateur pour $adresse", e)
        false
    }
}
