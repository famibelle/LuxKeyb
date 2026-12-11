package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import org.json.JSONArray
import org.json.JSONObject
import java.security.SecureRandom

/**
 * Céder une carte de la main à la main, par **un** code QR, comme on paie un
 * commerçant.
 *
 * Le donneur touche « Céder » : la carte quitte aussitôt son carnet, et son
 * téléphone affiche une **remise**, qui porte la carte et un jeton tiré au
 * hasard. L'autre personne touche « Recevoir », vise le code, et la carte
 * entre dans son carnet. Rien ne passe par Internet.
 *
 * Version 3, après la 42.1.1 (décision du propriétaire, 2026-12-11) : la
 * version 2 demandait deux codes, la demande du receveur puis la remise du
 * donneur, pour qu'une carte ne puisse aller qu'à un seul téléphone. Une
 * testeuse a trouvé l'échange laborieux, les deux téléphones affichant chacun
 * un code. Un seul code se scanne comme partout ailleurs ; le prix est qu'un
 * même code visé par plusieurs téléphones donne une carte à chacun, ce que le
 * propriétaire accepte, comme pour les cartes en papier. Le jeton empêche
 * seulement qu'un même téléphone reçoive deux fois la même remise.
 *
 * La carte part avant d'être scannée : le donneur garde la remise, hors de
 * son carnet, jusqu'à ce qu'il dise qu'elle est arrivée ([remisesEnAttente]).
 * Voir `CESSION-CARTES.md` à la racine du dépôt.
 *
 * La partie texte ([remise], [lireRemise], [estAncienneVersion]) n'a pas de
 * `Context`, pour être testée sur la JVM.
 */
object Cession {

    private const val PREFIXE = "LUXKEYB"
    private const val VERSION = "3"

    /** Une remise jamais confirmée reste trente jours sous « À remettre », puis s'oublie. */
    const val VIE_REMISE_S = 30 * 24 * 3600L

    data class Remise(val jeton: String, val forme: String, val nombre: Int?, val depuis: Long = 0L)

    private val alea = SecureRandom()

    fun nouveauJeton(): String = buildString {
        repeat(8) { append("%02x".format(alea.nextInt(256))) }
    }

    // ---------------------------------------------------------- les textes

    /** Le texte du code de remise. La forme vient en dernier : rien ne l'empêche de contenir « : ». */
    fun remise(r: Remise): String =
        listOf(PREFIXE, "C", VERSION, r.jeton, r.nombre?.toString() ?: "", r.forme).joinToString(":")

    /**
     * Une remise lue sur un code, ou `null` si ce n'en est pas une ou si elle
     * est mal formée. Une remise de la version 2 se lit aussi : elle a la même
     * forme, et ne demande plus d'avoir fait une demande.
     */
    fun lireRemise(texte: String): Remise? {
        val parts = texte.trim().split(":", limit = 6)
        if (parts.size != 6 || parts[0] != PREFIXE || parts[1] != "C" || parts[2] !in VERSIONS_LUES) return null
        val jeton = parts[3].takeIf { estJeton(it) } ?: return null
        val nombre = if (parts[4].isEmpty()) null else parts[4].toIntOrNull() ?: return null
        val forme = parts[5].takeIf { it.isNotBlank() && it.length <= 64 } ?: return null
        return Remise(jeton, forme, nombre)
    }

    private val VERSIONS_LUES = setOf("2", VERSION)

    /**
     * Vrai pour un code d'une version qui échange autrement : l'offre et la
     * réception de la version 1, la demande de la version 2. L'autre
     * téléphone doit être mis à jour, et il faut le lui dire plutôt que « ce
     * n'est pas une carte ».
     */
    fun estAncienneVersion(texte: String): Boolean {
        val t = texte.trim()
        return t.startsWith("$PREFIXE:O:1:") || t.startsWith("$PREFIXE:R:1:") || t.startsWith("$PREFIXE:D:2:")
    }

    private fun estJeton(s: String) = s.length == 16 && s.all { it in '0'..'9' || it in 'a'..'f' }

    // ---------------------------------------------------------- le receveur

    private const val PREFS = "carnet_cession"
    private const val CLE_RECUS = "recus"
    private const val CLE_REMISES = "remises"
    /** Assez pour qu'un même code ne s'importe pas deux fois, sans grossir sans fin. */
    private const val MEMOIRE_RECUS = 200

    /** Note la remise [jeton] comme reçue : le même code ne s'importera plus sur ce téléphone. */
    fun noterRecue(context: Context, jeton: String) {
        val recus = lire(context, CLE_RECUS).split(",").filter { it.isNotEmpty() }
        ecrire(context, CLE_RECUS, (recus + jeton).takeLast(MEMOIRE_RECUS).joinToString(","))
    }

    fun dejaRecue(context: Context, jeton: String): Boolean = jeton in lire(context, CLE_RECUS).split(",")

    // ---------------------------------------------------------- le donneur

    /**
     * Les cartes cédées dont le donneur n'a pas encore dit qu'elles étaient
     * arrivées, les plus anciennes d'abord. Elles ne sont plus dans son carnet ;
     * il garde seulement de quoi remontrer leur code.
     */
    fun remisesEnAttente(context: Context, maintenant: Long = secondes()): List<Remise> =
        remisesValides(lire(context, CLE_REMISES), maintenant)

    fun ajouterRemise(context: Context, r: Remise) {
        val toutes = remisesEnAttente(context, r.depuis).filter { it.jeton != r.jeton } + r
        ecrire(context, CLE_REMISES, encoderRemises(toutes))
    }

    fun oublierRemise(context: Context, jeton: String) {
        ecrire(context, CLE_REMISES, encoderRemises(remisesEnAttente(context).filter { it.jeton != jeton }))
    }

    internal fun encoderRemises(remises: List<Remise>): String = JSONArray().apply {
        remises.forEach { r ->
            put(JSONObject().put("j", r.jeton).put("m", r.forme).put("t", r.depuis).apply {
                r.nombre?.let { put("v", it) }
            })
        }
    }.toString()

    internal fun remisesValides(brut: String, maintenant: Long): List<Remise> = try {
        val t = JSONArray(brut.ifEmpty { "[]" })
        (0 until t.length()).mapNotNull { i ->
            val o = t.getJSONObject(i)
            val r = Remise(
                o.optString("j"), o.optString("m"),
                if (o.has("v")) o.optInt("v") else null, o.optLong("t")
            )
            r.takeIf { estJeton(it.jeton) && it.forme.isNotEmpty() && maintenant - it.depuis <= VIE_REMISE_S }
        }
    } catch (e: Exception) {
        emptyList()
    }

    private fun secondes() = System.currentTimeMillis() / 1000

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private fun lire(context: Context, cle: String) = prefs(context).getString(cle, "").orEmpty()
    private fun ecrire(context: Context, cle: String, valeur: String) {
        // commit et non apply : la carte vient de quitter le carnet, sa remise
        // doit être sur le disque avant qu'on montre quoi que ce soit.
        prefs(context).edit().putString(cle, valeur).commit()
    }

    // ---------------------------------------------------------- le dessin

    /** Le code QR de [texte], en noir sur blanc, [cote] pixels de côté. */
    fun codeQR(texte: String, cote: Int): Bitmap {
        val matrice = QRCodeWriter().encode(
            texte, BarcodeFormat.QR_CODE, cote, cote,
            mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to 2,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
        )
        val pixels = IntArray(matrice.width * matrice.height) { i ->
            if (matrice.get(i % matrice.width, i / matrice.width)) Color.BLACK else Color.WHITE
        }
        return Bitmap.createBitmap(pixels, matrice.width, matrice.height, Bitmap.Config.ARGB_8888)
    }
}
