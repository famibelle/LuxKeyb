package com.example.kreyolkeyboard.chemin

import android.graphics.Color
import java.util.Calendar

/**
 * Les quatre saisons sur la carte du voyage.
 *
 * **Une saison ne se pose pas au filtre.** La nuit, oui : elle assombrit tout
 * sans choisir, et un seul [android.graphics.ColorMatrixColorFilter] suffit.
 * Une rouille passée de la même façon sur toute la végétation donne une tenue
 * de camouflage : en automne un arbre vire, celui d'à côté pas encore, et le
 * résineux ne vire jamais. La saison change donc **les couleurs**, houppier
 * par houppier, et la nuit reste le filtre. Les deux se composent sans se
 * gêner, dans cet ordre.
 *
 * **La bascule se fait en fondu, pas d'un coup.** Le 1er mars, la forêt ne
 * verdit pas dans la nuit. Les quatre saisons sont des ancrages posés au 15
 * janvier, au 15 avril, au 15 juillet et au 15 octobre, et toute couleur est
 * l'interpolation des deux ancrages qui encadrent le jour, comme [Nuit]
 * interpole déjà entre deux mois de sa table du soleil. La carte change donc
 * sans que personne ne la voie changer.
 *
 * L'horloge est celle de [Nuit], et il n'y en a qu'une : une planche de
 * relecture qui pose l'heure pose du même coup la saison. Le découpage en
 * quatre saisons nommées, lui, est celui du carnet
 * ([com.example.kreyolkeyboard.carnet.Saison]) et [Calendrier] le lit de là.
 */
internal object Saisons {

    /** La jeune pousse du printemps, jaune avant d'être verte. */
    private val POUSSE = Color.parseColor("#DCEBA6")

    /** Les arbres en fleur : cerisier, pommier, et l'entre-deux. */
    private val FLEURS = intArrayOf(
        Color.parseColor("#FBF3EE"), Color.parseColor("#EFBFCD"), Color.parseColor("#F7DFE5")
    )

    /** Les trois façons de virer en automne, plus celle de ne pas virer. */
    private val OR = Color.parseColor("#E8B93F")
    private val CUIVRE = Color.parseColor("#CE8534")
    private val ROUILLE = Color.parseColor("#AE5330")

    /** L'hiver : le résineux qui reste, et la charpente nue des autres. */
    private val RESINEUX = Color.parseColor("#3C5E49")
    private val BOIS_NU = Color.parseColor("#9D9380")

    /** Le tapis du sous-bois, feuilles tombées puis sol gelé. */
    private val TAPIS = Color.parseColor("#A5703A")
    private val GEL = Color.parseColor("#B8B4A8")

    /** Le papier des régions, teinté par la saison. */
    private val HERBE = Color.parseColor("#E6F0D4")
    private val CHAUME = Color.parseColor("#EADCC0")
    private val NEIGE = Color.parseColor("#F6F4F0")

    /**
     * La neige ne tombe pas partout pareil : l'Éislek et le Minett
     * blanchissent avant la Musel. Un degré par région, dans l'ordre de
     * [Chemin.Monde].
     */
    private val NEIGE_PAR_REGION = floatArrayOf(0.82f, 0.92f, 1f, 0.66f, 1f, 0.78f)

    /**
     * Où l'on en est dans l'année : 0 au 15 janvier, 3 au 15 avril, 6 au 15
     * juillet, 9 au 15 octobre, et la boucle se referme à 12.
     *
     * Gardé d'une trame à l'autre : une carte dessine quarante houppiers, et
     * demander l'heure quarante fois par image pour une valeur qui bouge au
     * rythme des saisons n'aurait aucun sens. [rafraichir] est appelé une
     * fois par trame, au début du dessin.
     */
    private var rangCourant = Float.NaN

    /** À appeler au début de chaque trame : relit la date une fois. */
    fun rafraichir() {
        val c = Nuit.maintenant()
        val r = c.get(Calendar.MONTH) + (c.get(Calendar.DAY_OF_MONTH) - 15) / 30.4f
        rangCourant = ((r % 12f) + 12f) % 12f
    }

    private fun rang(): Float {
        if (rangCourant.isNaN()) rafraichir()
        return rangCourant
    }

    /**
     * La couleur du jour, entre les quatre couleurs d'ancrage données dans
     * l'ordre de l'année : hiver, printemps, été, automne.
     */
    fun melange(wanter: Int, freijoer: Int, summer: Int, hierscht: Int): Int {
        val u = rang() / 3f
        val i = u.toInt() % 4
        val f = u - u.toInt()
        val quatre = intArrayOf(wanter, freijoer, summer, hierscht)
        return fondu(quatre[i], quatre[(i + 1) % 4], f)
    }

    /** Combien d'hiver il y a aujourd'hui : 1 au 15 janvier, 0 au 15 avril. */
    fun hiver(): Float {
        val u = rang() / 3f
        var ecart = kotlin.math.abs(u)
        if (ecart > 2f) ecart = 4f - ecart
        return (1f - ecart).coerceAtLeast(0f)
    }

    /** Combien de printemps il y a aujourd'hui : 1 au 15 avril, 0 au 15 janvier et au 15 juillet. */
    fun printemps(): Float = (1f - kotlin.math.abs(rang() / 3f - 1f)).coerceAtLeast(0f)

    /**
     * Un houppier en fleur, pour qui l'est au printemps : le blanc du cerisier
     * ou le rose du pommier, selon [graine]. [couleur] est celle qu'il aurait
     * sans cela, et la floraison y monte puis s'y fond avec les jours.
     */
    fun floraison(couleur: Int, graine: Float): Int = fondu(
        couleur, FLEURS[(graine * FLEURS.size).toInt().coerceIn(0, FLEURS.size - 1)], printemps() * 0.92f
    )

    /** Combien de neige sur la région d'indice [region], de 0 à 1. */
    fun neige(region: Int): Float =
        hiver() * NEIGE_PAR_REGION[region.coerceIn(0, NEIGE_PAR_REGION.size - 1)]

    /**
     * Un vert d'été devenu la couleur du jour, pour **un** houppier.
     *
     * [graine] est le tirage stable du houppier : c'est lui qui décide si
     * celui-ci vire à l'or, au cuivre ou à la rouille, s'il résiste encore, et
     * si l'hiver le trouve résineux ou nu. Deux houppiers voisins ne reçoivent
     * donc pas la même couleur d'automne, et c'est tout le sujet.
     */
    fun feuillage(ete: Int, graine: Float): Int {
        val printemps = fondu(ete, POUSSE, 0.42f)
        val vire = when {
            graine < 0.20f -> ete
            graine < 0.46f -> OR
            graine < 0.74f -> CUIVRE
            else -> ROUILLE
        }
        val automne = fondu(ete, vire, 0.80f)
        val hiver =
            if (graine < 0.22f) fondu(ete, RESINEUX, 0.72f) else fondu(ete, BOIS_NU, 0.78f)
        return melange(hiver, printemps, ete, automne)
    }

    /** Le dessous du couvert : feuilles tombées en automne, sol gelé l'hiver. */
    fun litDeForet(ete: Int): Int = melange(
        fondu(ete, GEL, 0.72f), fondu(ete, POUSSE, 0.30f), ete, fondu(ete, TAPIS, 0.58f)
    )

    /** Le papier d'une région, de l'herbe neuve au blanc d'hiver. */
    fun sol(ete: Int): Int = melange(
        fondu(ete, NEIGE, 0.80f), fondu(ete, HERBE, 0.35f), ete, fondu(ete, CHAUME, 0.50f)
    )

    /** Deux couleurs mélangées, [t] de 0 (la première) à 1 (la seconde). */
    private fun fondu(a: Int, b: Int, t: Float): Int {
        val u = t.coerceIn(0f, 1f)
        return Color.rgb(
            (Color.red(a) + (Color.red(b) - Color.red(a)) * u).toInt(),
            (Color.green(a) + (Color.green(b) - Color.green(a)) * u).toInt(),
            (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * u).toInt()
        )
    }
}
