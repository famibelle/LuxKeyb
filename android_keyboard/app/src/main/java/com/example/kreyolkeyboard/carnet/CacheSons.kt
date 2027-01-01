package com.example.kreyolkeyboard.carnet

import android.content.Context
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Les enregistrements du LOD déjà écoutés, gardés sur le téléphone pour se
 * réécouter sans connexion (le 🔊 du mot et celui des phrases d'exemple).
 *
 * Le premier toucher télécharge le son depuis lod.lu, puis le lit depuis le
 * fichier ; les suivants le lisent directement, réseau ou pas. Rien n'est
 * envoyé de plus que l'adresse du son, sans cookie ni modèle du téléphone
 * ([AGENT]) : voir la section 🔊 de la politique de confidentialité.
 *
 * La place est bornée : [PLAFOND] octets au plus (en moyenne 22 Ko
 * pour un mot et 32 Ko pour une phrase, mesurés le 2027-01-01). Au-delà, les sons écoutés le moins
 * récemment partent les premiers : une lecture remet la date du fichier à
 * maintenant. Le dossier est dans `cacheDir`, qu'Android peut aussi vider
 * s'il manque de place, et que « Vider le cache » des réglages efface.
 *
 * Licences : les enregistrements ne sont pas livrés dans l'appli ; seul le
 * téléphone de celui qui les a écoutés les garde, comme le cache d'un
 * navigateur.
 */
object CacheSons {

    /** 10 Mo : de quoi garder environ 450 mots, ou 300 phrases. */
    const val PLAFOND = 10L * 1024 * 1024

    /** Un son plus lourd n'est pas un enregistrement du LOD : on le refuse. */
    const val TAILLE_MAX_SON = 2L * 1024 * 1024

    /** Le seul nom que reçoit lod.lu : celui de l'appli, sans le téléphone. */
    const val AGENT = "LuxKeyb"

    private const val DOSSIER = "sons_lod"
    private const val DELAI_MS = 10_000

    fun dossier(ctx: Context) = File(ctx.cacheDir, DOSSIER)

    /**
     * Le nom du fichier d'une adresse de lod.lu : le chemin après l'hôte,
     * réduit aux lettres et chiffres (`examples_AAC_2f_2fc8…_m4a`). Deux
     * adresses différentes du LOD donnent deux noms différents.
     */
    fun nom(adresse: String): String =
        adresse.substringAfter("://").substringAfter('/')
            .replace(Regex("[^A-Za-z0-9]"), "_")
            .takeLast(120)

    /** Le fichier de [adresse] s'il est déjà là, rafraîchi comme récent. */
    fun present(ctx: Context, adresse: String): File? {
        val f = File(dossier(ctx), nom(adresse))
        if (!f.isFile || f.length() == 0L) return null
        f.setLastModified(System.currentTimeMillis())
        return f
    }

    /** Vrai si [adresse] se lit sans réseau. Ne touche pas à la date. */
    fun connu(ctx: Context, adresse: String): Boolean =
        File(dossier(ctx), nom(adresse)).let { it.isFile && it.length() > 0L }

    /**
     * Télécharge [adresse] dans le cache, puis fait de la place. À appeler
     * hors du fil principal. Rend le fichier, ou null si le son n'a pas pu
     * être récupéré (pas de réseau, erreur du serveur, fichier trop lourd).
     *
     * [progres] reçoit la part déjà venue, de 0 à 1, sur le fil appelant. Il
     * n'est pas appelé si le serveur n'annonce pas la taille du fichier.
     */
    fun telecharger(ctx: Context, adresse: String, progres: (Float) -> Unit = {}): File? {
        val dir = dossier(ctx).apply { mkdirs() }
        val f = File(dir, nom(adresse))
        val tmp = File(dir, f.name + ".part")
        return try {
            val cnx = URL(adresse).openConnection() as HttpURLConnection
            cnx.connectTimeout = DELAI_MS
            cnx.readTimeout = DELAI_MS
            // Par défaut, Android annonce sa version et le modèle du
            // téléphone (« Dalvik/2.1.0 (Linux; U; Android 12; SM-A217F…) ») :
            // la politique de confidentialité promet que lod.lu ne le reçoit pas.
            cnx.setRequestProperty("User-Agent", AGENT)
            try {
                if (cnx.responseCode != HttpURLConnection.HTTP_OK) return null
                val attendu = cnx.contentLength
                cnx.inputStream.use { entree ->
                    tmp.outputStream().use { sortie ->
                        val tampon = ByteArray(16 * 1024)
                        var total = 0L
                        while (true) {
                            val n = entree.read(tampon)
                            if (n < 0) break
                            total += n
                            if (total > TAILLE_MAX_SON) return null
                            sortie.write(tampon, 0, n)
                            if (attendu > 0) progres((total.toFloat() / attendu).coerceAtMost(1f))
                        }
                    }
                }
            } finally {
                cnx.disconnect()
            }
            if (tmp.length() == 0L || !tmp.renameTo(f)) return null
            f.setLastModified(System.currentTimeMillis())
            elaguer(dir, PLAFOND, garder = f)
            f
        } catch (e: Exception) {
            null
        } finally {
            tmp.delete()
        }
    }

    /**
     * Supprime les fichiers les moins récents de [dir] jusqu'à ce que le
     * total tienne dans [plafond] octets. [garder], le son qu'on va lire,
     * n'est jamais supprimé. Rend le nombre de fichiers supprimés.
     */
    fun elaguer(dir: File, plafond: Long, garder: File? = null): Int {
        val fichiers = dir.listFiles()?.filter { it.isFile } ?: return 0
        var total = fichiers.sumOf { it.length() }
        var supprimes = 0
        for (f in fichiers.sortedBy { it.lastModified() }) {
            if (total <= plafond) break
            if (f == garder) continue
            val taille = f.length()
            if (f.delete()) {
                total -= taille
                supprimes++
            }
        }
        return supprimes
    }
}
