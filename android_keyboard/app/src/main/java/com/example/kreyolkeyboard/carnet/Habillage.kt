package com.example.kreyolkeyboard.carnet

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * La saison posée sur un paysage déjà peint : « la carte se souvient du jour
 * où on l'a gagnée » (propriétaire, 2026-10-11).
 *
 * Deux passes, reprises de la maquette validée (artefact « Cartes à
 * collectionner ») :
 *
 * - **le fond** change la matière du lieu, pixel par pixel : l'hiver
 *   désature et blanchit la végétation puis pose la neige sur les crêtes et
 *   les toits ; le printemps verdit et sème des fleurs ; l'été réchauffe ;
 *   l'automne roussit le feuillage par taches ;
 * - **le dessus** passe devant : flocons, pétales, oiseaux, brume et
 *   feuilles, puis la fête du jour s'il y en a une (feu d'artifice, fanions
 *   aux couleurs du drapeau, guirlandes de la Fouer, lumières du marché de
 *   Noël, feu du Buergbrennen).
 *
 * ## La végétation se reconnaît à la palette de l'heure
 *
 * Le paysage n'a pas de calque « arbres » : un vert se reconnaît à sa
 * distance aux segments de couleur que l'heure emploie pour la colline et le
 * premier plan. Un simple seuil de teinte ne marchait pas : l'après-midi peint
 * ses collines en ocre et le soir en violet, la végétation n'y est plus verte.
 *
 * ## Les mesures
 *
 * La maquette travaillait sur 480 pixels de large, soit 4,8 pixels par unité
 * de la boîte 100 × 66. Toutes les tailles sont reprises de là et mises à
 * l'échelle par [u] ; les tirages au sort ont une graine fixe par lieu, heure
 * et souvenir, si bien que deux cartes du même hiver partagent leur rendu.
 */
internal object Habillage {

    private const val SEUIL_MASQUE = 100
    const val PIXELS_MAQUETTE_PAR_UNITE = 4.8f
    private const val BITS_TABLE = 13
    private const val TABLE = 1 shl BITS_TABLE

    /**
     * Habille [b], le lieu déjà posé sur son ciel. [calque] est le même lieu
     * seul, sur fond transparent : là où son alpha est plein, il y a une
     * colline, un toit, une berge, et c'est ce qui pose la neige sur les
     * crêtes sans fleurir le ciel.
     *
     * [foyer] : pour la carte ouverte du Buergbrennen, dont le feu vit (voir
     * [Brasier]). Il reçoit la place du bûcher, en parts de la largeur et de
     * la hauteur, et les flammes ne sont pas peintes. Sans lui, elles le sont.
     */
    fun appliquer(b: Bitmap, calque: Bitmap, lieu: Lieu, heure: Heure, s: Souvenir, k: FloatArray,
                  releve: Bitmap? = null, foyer: FloatArray? = null) {
        val w = b.width
        val h = b.height
        val u = k[0] / PIXELS_MAQUETTE_PAR_UNITE
        val mk = IntArray(w * h)
        calque.getPixels(mk, 0, w, 0, 0, w, h)
        val px = IntArray(w * h)
        b.getPixels(px, 0, w, 0, 0, w, h)
        val graine = lieu.ordinal * 1009 + s.saison.ordinal * 101 + ((s.fete?.ordinal ?: -1) + 1) * 13 + heure.rang
        val alea = Paysages.Alea(graine)
        val fleurs = fond(px, mk, w, h, u, heure, s.saison, alea, lire(releve, w, h))
        b.setPixels(px, 0, w, 0, 0, w, h)
        val c = Canvas(b)
        dessus(c, w.toFloat(), h.toFloat(), u, heure, s.saison, alea, fleurs)
        s.fete?.let { fete(c, w, h, u, heure, it, mk, alea, lieu, foyer) }
    }

    /**
     * La même chose sur les calques de [Paysages.plans], chacun avec
     * son propre masque et sa propre échelle ([ks]).
     *
     * La matière change plan par plan, et les fleurs du printemps restent sur
     * le plan qui les porte. La neige se pose sur le haut de chaque plan, si
     * bien que les toits du milieu en prennent aussi quand ils passent devant
     * une colline. Ce qui flotte (flocons, pétales, feuilles, oiseaux) va sur
     * le calque proche, par-dessus tout, comme sur le rendu à plat. Jamais de
     * fête ici : voir [Paysages.plans].
     *
     * Un masque `null` dit que le calque ne porte aucun objet : le ciel, que
     * l'hiver pâlit et que l'été réchauffe, sans neige ni fleurs.
     */
    fun appliquerPlans(
        couches: Array<Bitmap>, masques: Array<Bitmap?>, lieu: Lieu, heure: Heure, s: Souvenir, ks: Array<FloatArray>,
        releves: Array<Bitmap?> = arrayOfNulls(couches.size),
        /** Rempli l'hiver : la neige des crêtes de chaque calque, à part (voir [fond]). */
        neiges: Array<Bitmap?>? = null
    ) {
        val graine = lieu.ordinal * 1009 + s.saison.ordinal * 101 + heure.rang
        val alea = Paysages.Alea(graine)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        fun unite(i: Int) = ks[i][0] / PIXELS_MAQUETTE_PAR_UNITE
        fun passe(i: Int): FloatArray {
            val b = couches[i]
            val w = b.width
            val h = b.height
            val mk = IntArray(w * h)
            masques[i]?.getPixels(mk, 0, w, 0, 0, w, h)
            val px = IntArray(w * h)
            b.getPixels(px, 0, w, 0, 0, w, h)
            val aPart = neiges != null && s.saison == Saison.WANTER && masques[i] != null
            val neige = if (aPart) ByteArray(w * h) else null
            val fleurs = fond(px, mk, w, h, unite(i), heure, s.saison, alea, lire(releves[i], w, h), neige)
            b.setPixels(px, 0, w, 0, 0, w, h)
            if (neige != null) neiges!![i] = Bitmap.createBitmap(w, h, Bitmap.Config.ALPHA_8).also { nb ->
                val ligne = nb.rowBytes
                val octets = if (ligne == w) neige else ByteArray(ligne * h).also { o ->
                    for (y in 0 until h) System.arraycopy(neige, y * w, o, y * ligne, w)
                }
                nb.copyPixelsFromBuffer(java.nio.ByteBuffer.wrap(octets))
            }
            return fleurs
        }
        if (s.saison == Saison.SUMMER || s.saison == Saison.HIERSCHT) {
            // L'été et l'automne ne tirent aucun hasard dans [fond] : leurs
            // calques y passent de front, pour le même résultat. Sur une carte
            // ouverte d'automne, cette passe prenait 80 à 190 ms d'affilée
            // (Galaxy A21s, 2026-11-22). Le printemps (les fleurs) et l'hiver
            // (la neige) gardent l'ordre : chaque calque y reprend le tirage
            // où le précédent l'a laissé.
            val fleurs = arrayOfNulls<FloatArray>(couches.size)
            Paysages.deFront(*Array(couches.size) { i -> { fleurs[i] = passe(i) } })
            for (i in couches.indices) fleurir(Canvas(couches[i]), p, unite(i), alea, fleurs[i]!!)
        } else for (i in couches.indices) {
            fleurir(Canvas(couches[i]), p, unite(i), alea, passe(i))
        }
        val devant = couches.last()
        // Sans les oiseaux : sur la carte en plans, ils volent (voir Ambiance).
        dessus(Canvas(devant), devant.width.toFloat(), devant.height.toFloat(), ks.last()[0] / PIXELS_MAQUETTE_PAR_UNITE,
            heure, s.saison, alea, FloatArray(0), oiseaux = false)
    }

    private fun objet(mk: IntArray, i: Int) = (mk[i] ushr 24) > SEUIL_MASQUE

    /**
     * Les deux rampes de l'automne, de la valeur la plus sombre à la plus
     * claire, par pas égaux : un pixel de végétation prend la couleur de sa
     * valeur, rousse ou dorée selon la zone. Tons voisins de ceux des
     * branches et des herbes d'automne de [Paysages] (`feuilles`, `tonsDuPied`).
     */
    private const val RAMPE = 6

    /** L'alpha qu'une pièce d'herbe pose sur le relevé (voir `Peintre.herbe`). */
    const val HERBE_RELEVE = 0xA0
    private val ROUX = floatArrayOf(
        42f, 22f, 14f, 104f, 44f, 22f, 162f, 70f, 30f, 206f, 112f, 42f, 234f, 168f, 72f, 248f, 214f, 140f)
    private val OR = floatArrayOf(
        46f, 30f, 14f, 112f, 68f, 24f, 176f, 112f, 36f, 218f, 160f, 52f, 238f, 200f, 92f, 250f, 232f, 160f)
    /** L'herbe passée des prés, de l'olive sombre à la paille. */
    private val HERBE = floatArrayOf(
        40f, 38f, 20f, 92f, 86f, 38f, 146f, 132f, 58f, 186f, 168f, 80f, 214f, 198f, 112f, 238f, 228f, 162f)

    /** Les pixels d'un relevé de la végétation, ou `null`. */
    private fun lire(releve: Bitmap?, w: Int, h: Int): IntArray? {
        if (releve == null || releve.width != w || releve.height != h) return null
        val v = IntArray(w * h)
        releve.getPixels(v, 0, w, 0, 0, w, h)
        return v
    }

    /**
     * Vrai si la couleur [col] est de la végétation pour l'heure [P] : à
     * moins de 30 d'un des trois segments de couleur que l'heure emploie pour
     * les collines, le premier plan et les mousses.
     *
     * C'est le test que [fond] fait pixel par pixel quand il n'a pas de
     * relevé ; [Paysages] le fait une fois par pièce, sur la couleur qu'elle
     * reçoit avant la gouache, pour dresser le relevé de la végétation.
     */
    fun vegetal(col: Int, P: Heure): Boolean {
        val sg = segments(P)
        return pres(sg, r(col).toFloat(), g(col).toFloat(), bl(col).toFloat())
    }

    private fun segments(P: Heure): FloatArray {
        val sg = FloatArray(18)
        intArrayOf(
            P.milieu, P.pres, P.loin, P.milieu,
            Heure.melange(P.milieu, 0xFF6F8F3E.toInt(), 0.35f), Heure.melange(P.milieu, 0xFF4F7D3A.toInt(), 0.35f)
        ).forEachIndexed { j, col ->
            sg[j * 3] = r(col).toFloat(); sg[j * 3 + 1] = g(col).toFloat(); sg[j * 3 + 2] = bl(col).toFloat()
        }
        return sg
    }

    private fun pres(sg: FloatArray, rr: Float, gg: Float, bb: Float): Boolean {
        for (o in 0 until 18 step 6) {
            val ux = sg[o + 3] - sg[o]; val uy = sg[o + 4] - sg[o + 1]; val uz = sg[o + 5] - sg[o + 2]
            val uu = (ux * ux + uy * uy + uz * uz).takeIf { it > 0f } ?: 1f
            val t = (((rr - sg[o]) * ux + (gg - sg[o + 1]) * uy + (bb - sg[o + 2]) * uz) / uu).coerceIn(0f, 1f)
            val dx = sg[o] + ux * t - rr; val dy = sg[o + 1] + uy * t - gg; val dz = sg[o + 2] + uz * t - bb
            if (dx * dx + dy * dy + dz * dz < 900f) return true
        }
        return false
    }

    // ------------------------------------------------------------ le fond

    /**
     * [releve] : la végétation pièce par pièce, dressée par [Paysages] pendant
     * qu'il peint (alpha plein : végétation). Sans lui, la végétation se
     * reconnaît pixel par pixel à sa couleur, ce qui ne marche plus sur un
     * carton peint à la gouache : les coups de pinceau éclaircissent et
     * assombrissent les collines hors des segments de la palette (relevé du
     * 2026-11-02 sur l'émulateur, la neige et la rouille ne tombaient plus
     * que par plaques), et le soir et la nuit des pierres et des façades
     * tombaient dedans.
     */
    private fun fond(
        px: IntArray, mk: IntArray, w: Int, h: Int, u: Float,
        P: Heure, saison: Saison, alea: Paysages.Alea, releve: IntArray? = null,
        /**
         * L'hiver, où poser la neige des crêtes au lieu de la peindre : 255
         * sous la neige, pour que la carte ouverte la pose à part et la fasse
         * tomber à la secousse ([Paysages.Neige]).
         */
        neige: ByteArray? = null
    ): FloatArray {
        val nuit = if (P.nuit) 0.55f else 1f
        val sg = segments(P)
        fun calculer(rr: Float, gg: Float, bb: Float): Boolean = pres(sg, rr, gg, bb)
        // Le paysage est fait d'aplats : quelques centaines de couleurs pour des
        // dizaines de milliers de pixels. La réponse se garde par couleur, dans
        // une table à adressage ouvert, sans objet par pixel.
        val cles = IntArray(TABLE)
        val reponses = BooleanArray(TABLE)
        var remplies = 0
        fun vegetalTable(c: Int): Boolean {
            val cle = (c and 0xFFFFFF) or 0x1000000
            var h = (cle * -0x61C88647) ushr (32 - BITS_TABLE)
            while (true) {
                val k = cles[h]
                if (k == cle) return reponses[h]
                if (k == 0) {
                    val v = calculer(r(c).toFloat(), g(c).toFloat(), bl(c).toFloat())
                    if (remplies < TABLE * 3 / 4) { cles[h] = cle; reponses[h] = v; remplies++ }
                    return v
                }
                h = (h + 1) and (TABLE - 1)
            }
        }
        // Les aplats se suivent : le pixel précédent répond souvent sans table.
        var derniere = 0
        var derniereReponse = false
        fun vegetalPixel(c: Int): Boolean {
            if (c == derniere && derniere != 0) return derniereReponse
            derniere = c
            derniereReponse = vegetalTable(c)
            return derniereReponse
        }
        fun vegetal(i: Int): Boolean = if (releve != null) (releve[i] ushr 24) > 127 else vegetalPixel(px[i])
        // L'herbe est posée sur le relevé à mi-opacité ([HERBE_RELEVE]) : elle
        // reste de la végétation pour toutes les saisons.
        fun herbeux(i: Int): Boolean = releve != null && (releve[i] ushr 24) < 215
        // L'automne garde la valeur de chaque pixel et n'en change que la
        // teinte : l'ombre d'une feuille devient brune, son milieu roux, son
        // bord au soleil doré. Le dessin (feuilles, bosses, coups de
        // pinceau) reste donc lisible. L'automne d'avant mélangeait le vert,
        // à moitié, avec quatre roux tirés par taches de deux unités et
        // demie, plus larges qu'une feuille et sans rapport avec elle : du
        // vert, de l'olive, de l'orange et du rouge mêlés, une « tenue de
        // camouflage » (propriétaire, 2026-11-22, sur la charmille
        // d'Ansebuerg, puis sur toutes les cartes).
        // Le soir et la nuit, la palette est déjà orange : rouiller d'autant
        // par-dessus donnait un incendie où plus rien ne se lisait (carte
        // `Kuch`, Mëllerdall du soir, jugée en main sur un A21s le
        // 2026-11-15). L'automne y va donc à force réduite.
        val forceAutomne = when (P.rang) { 0, 1 -> 0.76f; 2 -> 0.58f; else -> 0.5f }
        // Le roux et l'or se partagent la scène en grands dégradés de vingt
        // unités, bien plus larges qu'un arbre : tout roux, le coteau
        // n'était plus qu'un aplat orange. Des zones restées vertes ont été
        // essayées : de près, elles refaisaient des taches de camouflage.
        val tache = max(24f, 96f * u)
        val grilleX = ((w - 1) / tache).toInt() + 2
        val grilleY = ((h - 1) / tache).toInt() + 2
        val bruit17 = if (saison == Saison.HIERSCHT) noeuds(grilleX, grilleY, 17) else FloatArray(0)
        // Le printemps et l'automne ne touchent que la végétation : le reste
        // du paysage, ciel compris, se saute sans rien recalculer.
        val vegetationSeule = saison == Saison.FREIJOER || saison == Saison.HIERSCHT
        // La position dans la grille du bruit ne dépend que de la colonne d'un
        // côté, de la rangée de l'autre : elle se calcule une fois par colonne
        // et une fois par rangée, plus deux fois par pixel.
        val automne = saison == Saison.HIERSCHT
        val colonne0 = IntArray(if (automne) w else 0) { (it / tache).toInt() }
        val colonneF = FloatArray(if (automne) w else 0) { val gx = it / tache; lisse(gx - gx.toInt()) }
        // La densité des fleurs se règle sur la surface : sans cela, un rendu
        // deux fois plus grand en porterait quatre fois plus, deux fois plus gros.
        val probaFleur = 0.009f / (u * u).coerceAtLeast(0.25f)
        val fleurs = ArrayList<Float>()
        // L'hiver et l'été ne dépendent que de la couleur (et, l'hiver, de la
        // végétation) : la teinte se calcule une fois par couleur et se garde
        // dans une seconde table, comme `vegetal`. L'hiver passait les deux
        // tiers de son habillage à refaire ce calcul pixel par pixel (Galaxy
        // A21s, 2026-10-19). Le résultat est le même au bit près.
        fun teinte(c: Int, veg: Boolean): Int {
            var rr = r(c).toFloat(); var gg = g(c).toFloat(); var bb = bl(c).toFloat()
            if (saison == Saison.WANTER) {
                val m = (rr + gg + bb) / 3f
                rr = m + (rr - m) * 0.65f; gg = m + (gg - m) * 0.65f; bb = m + (bb - m) * 0.65f + 10f
                if (veg) {
                    val t = 0.62f * nuit
                    rr += (238f - rr) * t; gg += (243f - gg) * t; bb += (250f - bb) * t
                }
            } else {
                rr += 9f; gg += 3f; bb -= 8f
            }
            return (canal(rr) shl 16) or (canal(gg) shl 8) or canal(bb)
        }
        val parCouleur = saison == Saison.WANTER || saison == Saison.SUMMER
        val clesTeintes = IntArray(if (parCouleur) TABLE else 0)
        val teintes = IntArray(if (parCouleur) TABLE else 0)
        var teintesRemplies = 0
        fun teinteGardee(c: Int, veg: Boolean): Int {
            val cle = (c and 0xFFFFFF) or (if (veg) 0x2000000 else 0x1000000)
            var h = (cle * -0x61C88647) ushr (32 - BITS_TABLE)
            while (true) {
                val k = clesTeintes[h]
                if (k == cle) return teintes[h]
                if (k == 0) {
                    val v = teinte(c, veg)
                    if (teintesRemplies < TABLE * 3 / 4) { clesTeintes[h] = cle; teintes[h] = v; teintesRemplies++ }
                    return v
                }
                h = (h + 1) and (TABLE - 1)
            }
        }
        if (parCouleur) {
            // L'été ne regarde pas la végétation : inutile de la chercher.
            val avecVeg = saison == Saison.WANTER
            // Les aplats se suivent : le pixel précédent répond souvent sans table.
            var avantC = 0; var avantVeg = false; var avantT = -1
            for (i in 0 until w * h) {
                val c = px[i]
                val veg = avecVeg && objet(mk, i) && vegetal(i)
                val t = if (avantT >= 0 && c == avantC && veg == avantVeg) avantT else teinteGardee(c, veg)
                avantC = c; avantVeg = veg; avantT = t
                px[i] = (c and 0xFF000000.toInt()) or t
            }
        } else for (y in 0 until h) {
            val rangee0 = if (automne) (y / tache).toInt() * grilleX else 0
            val rangeeF = if (automne) { val gy = y / tache; lisse(gy - gy.toInt()) } else 0f
            for (x in 0 until w) {
                val i = y * w + x
                val c = px[i]
                val veg = objet(mk, i) && vegetal(i)
                if (vegetationSeule && !veg) continue
                var rr = r(c).toFloat(); var gg = g(c).toFloat(); var bb = bl(c).toFloat()
                when (saison) {
                    Saison.FREIJOER -> if (veg) {
                        gg *= 1.07f
                        if (alea() < probaFleur) { fleurs.add(x.toFloat()); fleurs.add(y.toFloat()) }
                    }
                    Saison.HIERSCHT -> if (veg) {
                        val zone = bruitCase(bruit17, grilleX, rangee0 + colonne0[x], colonneF[x], rangeeF)
                        val dore = lisse(((zone - 0.25f) / 0.5f).coerceIn(0f, 1f))
                        // L'herbe (prés, pelouses), marquée comme telle par le
                        // lieu, passe à l'olive et à la paille ; le reste
                        // (arbres, haies, buissons) roussit. Peints tous deux
                        // en roux, les prés de Rout Bréck sortaient orange vif
                        // comme les arbres. La couleur ne peut pas les
                        // départager : ils partagent le même vert.
                        val pre = if (herbeux(i)) 1f else 0f
                        val v = ((0.3f * rr + 0.59f * gg + 0.11f * bb) / 255f).coerceIn(0f, 1f) * (RAMPE - 1)
                        val k = min(v.toInt(), RAMPE - 2)
                        val f = v - k
                        val j = k * 3
                        for (cnl in 0 until 3) {
                            val roux = ROUX[j + cnl] + (ROUX[j + 3 + cnl] - ROUX[j + cnl]) * f
                            val or = OR[j + cnl] + (OR[j + 3 + cnl] - OR[j + cnl]) * f
                            val herbe = HERBE[j + cnl] + (HERBE[j + 3 + cnl] - HERBE[j + cnl]) * f
                            val arbre = roux + (or - roux) * dore
                            val cible = arbre + (herbe - arbre) * pre
                            when (cnl) {
                                0 -> rr += (cible - rr) * forceAutomne
                                1 -> gg += (cible - gg) * forceAutomne
                                else -> bb += (cible - bb) * forceAutomne
                            }
                        }
                    }
                    else -> {}
                }
                px[i] = (c and 0xFF000000.toInt()) or (canal(rr) shl 16) or (canal(gg) shl 8) or canal(bb)
            }
        }
        // La neige se pose sur les crêtes et les toits : là où un objet
        // commence, sous le ciel.
        if (saison == Saison.WANTER) {
            val blanc = if (P.nuit) 0xFFBECCE4.toInt() else 0xFFFAFCFF.toInt()
            for (x in 0 until w) {
                // Une couche qui s'est accumulée : épaisse, bombée en ondes
                // douces le long de la crête, pas un liseré de colonne en colonne.
                val xm = x / u.coerceAtLeast(0.1f)
                val ep = max(1, (u * (7.5f + 2.8f * sin(xm / 6.5f) + 1.6f * sin(xm / 2.4f + 1.3f) + 0.6f * alea())).roundToInt())
                var avant = false
                for (y in 1 until h) {
                    val a = objet(mk, y * w + x)
                    if (a && !avant) {
                        for (k in 0 until min(ep, h - y)) {
                            val j = (y + k) * w + x
                            if (!objet(mk, j)) break
                            if (neige != null) neige[j] = 0xFF.toByte() else px[j] = blanc
                        }
                    }
                    avant = a
                }
            }
        }
        return fleurs.toFloatArray()
    }

    // ------------------------------------------------------------ le dessus

    private fun dessus(
        c: Canvas, W: Float, H: Float, u: Float, P: Heure, saison: Saison,
        alea: Paysages.Alea, fleurs: FloatArray, oiseaux: Boolean = true
    ) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        when (saison) {
            Saison.WANTER -> {
                p.shader = LinearGradient(
                    0f, H * 0.86f, 0f, H, 0x00FFFFFF,
                    if (P.nuit) argb(0.75f, 200, 212, 236) else argb(0.9f, 255, 255, 255), Shader.TileMode.CLAMP
                )
                c.drawRect(0f, H * 0.86f, W, H, p)
                p.shader = null
                repeat(90) {
                    val o = 0.55f + alea() * 0.45f
                    val x = alea() * W; val y = alea() * H; val rr = (0.7f + alea() * 1.8f) * u
                    p.color = argb(o, 255, 255, 255)
                    c.drawCircle(x, y, rr, p)
                }
            }
            Saison.FREIJOER -> {
                fleurir(c, p, u, alea, fleurs)
                p.color = argb(0.85f, 0xFF, 0xB8, 0xD6)
                repeat(22) { ellipse(c, p, alea() * W, alea() * H * 0.8f, 2.6f * u, 1.3f * u, alea() * PI.toFloat()) }
            }
            Saison.SUMMER -> if (oiseaux) {
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.3f * u
                p.strokeCap = Paint.Cap.ROUND
                p.color = if (P.nuit) argb(0.6f, 255, 255, 255) else argb(0.7f, 30, 26, 30)
                repeat(6) {
                    val x = W * (0.12f + alea() * 0.5f); val y = H * (0.08f + alea() * 0.22f); val t = (3f + alea() * 3f) * u
                    val oiseau = Path()
                    oiseau.moveTo(x - t, y - t * 0.5f)
                    oiseau.quadTo(x - t * 0.4f, y - t * 0.7f, x, y)
                    oiseau.quadTo(x + t * 0.4f, y - t * 0.7f, x + t, y - t * 0.5f)
                    c.drawPath(oiseau, p)
                }
            }
            Saison.HIERSCHT -> {
                p.shader = LinearGradient(
                    0f, H * 0.55f, 0f, H * 0.8f,
                    intArrayOf(0x00FFFFFF, argb(if (P.nuit) 0.1f else 0.22f, 255, 250, 240), 0x00FFFFFF),
                    floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP
                )
                c.drawRect(0f, H * 0.55f, W, H * 0.8f, p)
                p.shader = null
                val tons = intArrayOf(0xE2862F, 0xC9452B, 0xF2B544, 0xA85A2A)
                for (k in 0 until 26) {
                    p.color = (0xEB shl 24) or tons[k % 4]
                    ellipse(c, p, alea() * W, alea() * H * 0.85f, 3.4f * u, 1.7f * u, alea() * PI.toFloat())
                }
            }
        }
    }

    /** Les fleurs que [fond] a semées, aux pixels qu'il a retenus. */
    private fun fleurir(c: Canvas, p: Paint, u: Float, alea: Paysages.Alea, fleurs: FloatArray) {
        var i = 0
        while (i < fleurs.size) {
            p.color = if (alea() < 0.7f) argb(0.95f, 0xFF, 0x9E, 0xC8) else argb(0.95f, 255, 255, 255)
            c.drawCircle(fleurs[i], fleurs[i + 1], (2f + alea() * 1.8f) * u, p)
            i += 2
        }
    }

    // ------------------------------------------------------------ les fêtes

    private fun fete(c: Canvas, w: Int, h: Int, u: Float, P: Heure, f: Fete, mk: IntArray, alea: Paysages.Alea,
                     lieu: Lieu, foyer: FloatArray?) {
        val W = w.toFloat()
        val H = h.toFloat()
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val soir = P.rang >= 2
        when (f) {
            Fete.NEIJOERSCHDAG -> feuDArtifice(c, W, H, u, alea, true)
            Fete.NATIONALFEIERDAG -> {
                if (soir) feuDArtifice(c, W, H, u, alea, true)
                val drapeau = intArrayOf(0xFFED2939.toInt(), 0xFFFFFFFF.toInt(), 0xFF00A1DE.toInt())
                chainette(c, p, W, u, H * 0.07f, 14f * u) { x, y, j -> fanion(c, p, x, y, 6f * u, 14f * u, drapeau[j % 3]) }
            }
            Fete.SCHUEBERFOUER -> {
                val coul = intArrayOf(0xFFD6453A.toInt(), 0xFFE9B02F.toInt(), 0xFF2F9C95.toInt(),
                    0xFF5A6FD1.toInt(), 0xFFD4569A.toInt(), 0xFF3F9A4F.toInt())
                chainette(c, p, W, u, H * 0.06f, 16f * u) { x, y, j -> fanion(c, p, x, y, 6f * u, 13f * u, coul[j % 6]) }
            }
            Fete.CHRESCHTMAART -> for ((y0, fl) in arrayOf(0.06f to 12f, 0.16f to 18f)) {
                chainette(c, p, W, u, H * y0, fl * u) { x, y, _ ->
                    val r = 9f * u
                    p.xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD)
                    p.shader = RadialGradient(x, y + 3f * u, r,
                        argb(0.95f, 255, 214, 120), argb(0f, 255, 180, 60), Shader.TileMode.CLAMP)
                    c.drawRect(x - r, y - 6f * u, x + r, y + 12f * u, p)
                    p.shader = null
                    p.xfermode = null
                    p.color = 0xFFFFE7A8.toInt()
                    c.drawCircle(x, y + 3f * u, 1.8f * u, p)
                }
            }
            Fete.BUERGBRENNEN -> buergbrennen(c, p, w, h, u, P, mk, alea, lieu, foyer)
        }
    }

    /** Un fanion triangulaire, pointe en bas. */
    private fun fanion(c: Canvas, p: Paint, x: Float, y: Float, demi: Float, haut: Float, col: Int) {
        p.style = Paint.Style.FILL
        p.color = col
        val t = Path()
        t.moveTo(x - demi, y); t.lineTo(x + demi, y); t.lineTo(x, y + haut); t.close()
        c.drawPath(t, p)
    }

    /** Une cordelette tendue d'un bord à l'autre, et ce qu'on y accroche tous les 22 pixels de maquette. */
    private fun chainette(c: Canvas, p: Paint, W: Float, u: Float, y0: Float, fleche: Float,
                          dessin: (Float, Float, Int) -> Unit) {
        val corde = Path()
        corde.moveTo(-10f * u, y0)
        corde.quadTo(W / 2f, y0 + fleche * 2f, W + 10f * u, y0)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1.4f * u
        p.color = argb(0.75f, 30, 24, 20)
        c.drawPath(corde, p)
        p.style = Paint.Style.FILL
        val pas = 22f * u
        var x = 4f * u
        while (x < W) {
            val t = (x + 10f * u) / (W + 20f * u)
            val y = (1 - t) * (1 - t) * y0 + 2 * (1 - t) * t * (y0 + fleche * 2f) + t * t * y0
            dessin(x, y, (x / pas).roundToInt())
            x += pas
        }
    }

    private fun feuDArtifice(c: Canvas, W: Float, H: Float, u: Float, alea: Paysages.Alea, fort: Boolean) {
        val couleurs = intArrayOf(0xFF5A7A, 0xFFD45A, 0x7AE0FF, 0xB98CFF, 0x8CFFB0, 0xFFFFFF)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD)
        val gerbes = arrayOf(floatArrayOf(0.22f, 0.2f, 44f), floatArrayOf(0.55f, 0.12f, 56f), floatArrayOf(0.82f, 0.24f, 38f))
        gerbes.forEachIndexed { j, (fx, fy, rayon) ->
            val cx = fx * W; val cy = fy * H; val R = rayon * u
            val col = couleurs[(j * 2 + 1) % couleurs.size]
            val opaque = (0xFF shl 24) or col
            val a = (if (fort) 0.9f else 0.5f)
            for (k in 0 until 28) {
                val ang = k / 28f * PI.toFloat() * 2f + alea() * 0.1f
                val r = R * (0.75f + alea() * 0.3f)
                val ex = cx + cos(ang) * r; val ey = cy + sin(ang) * r
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.3f * u
                p.color = 0xFF000000.toInt()
                p.alpha = (a * 255f).roundToInt()
                p.shader = LinearGradient(cx, cy, ex, ey, 0x00FFFFFF, opaque, Shader.TileMode.CLAMP)
                c.drawLine(cx + cos(ang) * r * 0.25f, cy + sin(ang) * r * 0.25f, ex, ey, p)
                p.shader = null
                p.style = Paint.Style.FILL
                p.color = opaque
                p.alpha = (a * 255f).roundToInt()
                c.drawCircle(ex, ey + 2f * u, 1.6f * u, p)
            }
            p.color = 0xFF000000.toInt()
            p.alpha = ((if (fort) 0.25f else 0.12f) * 255f).roundToInt()
            p.shader = RadialGradient(cx, cy, R * 1.2f, opaque, 0x00000000, Shader.TileMode.CLAMP)
            c.drawRect(cx - R * 1.3f, cy - R * 1.3f, cx + R * 1.3f, cy + R * 1.3f, p)
            p.shader = null
        }
    }

    /**
     * Le pied du feu vivant là où le lieu couvre la fenêtre jusqu'en haut
     * (falaises, sous-bois, porte) : sans crête sous le ciel, le bûcher se
     * posait au bord haut et le feu brûlait hors de la fenêtre. En parts de
     * la largeur et de la hauteur, à l'œil sur `planche_feu_lieux.png`. Les
     * images figées ont toujours ce défaut.
     */
    private val BUCHERS_AU_SOL = mapOf(
        Lieu.MELLERDALL to floatArrayOf(0.11f, 0.67f),
        Lieu.BREEDEWEE to floatArrayOf(0.13f, 0.92f),
        Lieu.BAERDREF to floatArrayOf(0.14f, 0.91f),
        Lieu.FELSMILLEN to floatArrayOf(0.14f, 0.83f),
        Lieu.HOHLLAY to floatArrayOf(0.14f, 0.84f),
        Lieu.WOLLEFSSCHLUCHT to floatArrayOf(0.14f, 0.89f)
    )
    private val BUCHER_AU_SOL = floatArrayOf(0.14f, 0.86f)

    /** Le grand feu du premier dimanche de carême, sur la ligne d'horizon, à gauche. */
    private fun buergbrennen(c: Canvas, p: Paint, w: Int, h: Int, u: Float, P: Heure, mk: IntArray, alea: Paysages.Alea,
                             lieu: Lieu, foyer: FloatArray?) {
        val W = w.toFloat(); val H = h.toFloat()
        // Le feu se pose sur l'horizon du tiers gauche, au point le plus bas de
        // la ligne de crête sans descendre sous les trois quarts : un feu
        // posé à une abscisse fixe tombait au Mëllerdall sur le haut d'un
        // rocher, et flottait devant la paroi une fois abaissé.
        var xi = (W * 0.16f).roundToInt().coerceIn(0, w - 1)
        var y0 = -1f
        val pas = max(1, w / 120)
        var x = (W * 0.08f).toInt()
        while (x < (W * 0.42f).toInt()) {
            var y = 0
            while (y < h && !objet(mk, y * w + x)) y++
            if (y < H * 0.75f && y > y0) { y0 = y.toFloat(); xi = x }
            x += pas
        }
        if (y0 < 0f) y0 = H * 0.5f
        // En plein jour le halo additif blanchit un ciel déjà clair : il ne
        // garde sa force que le soir et la nuit.
        val lueur = if (P.rang >= 2) 1f else 0.45f
        val x0 = xi.toFloat()
        p.xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD)
        p.style = Paint.Style.FILL
        p.shader = LinearGradient(0f, H, 0f, 0f, argb(0.22f * lueur, 255, 120, 40), argb(0f, 255, 120, 40), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, W, H, p)
        if (foyer != null) {
            // Le feu vient vivant par-dessus : seule reste la lueur du sol.
            val auSol = if (y0 < H * 0.05f) BUCHERS_AU_SOL[lieu] ?: BUCHER_AU_SOL else null
            foyer[0] = auSol?.get(0) ?: (x0 / W)
            foyer[1] = auSol?.get(1) ?: (y0 / H)
            p.shader = null
            p.xfermode = null
            return
        }
        p.shader = RadialGradient(x0, y0 - 20f * u, 120f * u, argb(0.75f * lueur, 255, 170, 60), argb(0f, 255, 90, 20), Shader.TileMode.CLAMP)
        c.drawRect(x0 - 130f * u, y0 - 150f * u, x0 + 130f * u, y0 + 110f * u, p)
        // Les flammes en mélange normal : additives, elles viraient au blanc
        // sur un ciel de matin et le feu disparaissait.
        p.xfermode = null
        for (k in 0 until 7) {
            val dx = (k - 3) * 7f * u
            val hh = (42f + alea() * 38f) * u
            p.shader = LinearGradient(0f, y0, 0f, y0 - hh,
                intArrayOf(0xFFFFF2B0.toInt(), 0xFFFF9A2A.toInt(), argb(0f, 220, 40, 10)),
                floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
            val flamme = Path()
            flamme.moveTo(x0 + dx - 10f * u, y0)
            flamme.quadTo(x0 + dx - 6f * u, y0 - hh * 0.6f, x0 + dx + (alea() * 4f - 2f) * u, y0 - hh)
            flamme.quadTo(x0 + dx + 6f * u, y0 - hh * 0.6f, x0 + dx + 10f * u, y0)
            c.drawPath(flamme, p)
        }
        p.shader = null
        // Le bûcher, sombre, sous les flammes.
        p.color = 0xFF3A2A20.toInt()
        ellipse(c, p, x0, y0 + 1.5f * u, 14f * u, 4f * u, 0f)
        p.color = argb(0.9f, 255, 210, 120)
        repeat(30) {
            val x = x0 + (alea() - 0.5f) * 50f * u
            val y = y0 - 20f * u - alea() * 70f * u
            c.drawCircle(x, y, (0.6f + alea()) * u, p)
        }
        p.xfermode = null
    }

    // ------------------------------------------------------------ outils

    private fun ellipse(c: Canvas, p: Paint, x: Float, y: Float, rx: Float, ry: Float, angle: Float) {
        c.save()
        c.translate(x, y)
        c.rotate(Math.toDegrees(angle.toDouble()).toFloat())
        // Sans RectF partagé : les vignettes se rendent sur deux fils à la fois.
        c.drawOval(-rx, -ry, rx, ry, p)
        c.restore()
    }

    /** La valeur du bruit de graine [graine] au nœud entier (i, j). */
    private fun noeud(i: Int, j: Int, graine: Int) =
        (melanger((i + graine) * 73856093 xor (j + 31) * 19349663) % 1024).toFloat() / 1023f

    /** Les nœuds d'une grille de [nx] × [ny], rangée par rangée, pour [bruitCase]. */
    private fun noeuds(nx: Int, ny: Int, graine: Int) =
        FloatArray(nx * ny) { noeud(it % nx, it / nx, graine) }

    /**
     * Un bruit de valeur lissé, de 0 à 1 : un tirage par nœud d'une grille
     * entière, interpolé entre les quatre nœuds voisins. C'est ce qui fait des
     * taches de feuillage plutôt qu'une mosaïque. Les nœuds sont tirés
     * d'avance par [noeuds] ; la case [o] (son nœud en haut à gauche) et les
     * poids lissés [fx], [fy] se calculent par colonne et par rangée.
     */
    private fun bruitCase(grille: FloatArray, nx: Int, o: Int, fx: Float, fy: Float): Float {
        val haut = grille[o] + (grille[o + 1] - grille[o]) * fx
        val bas = grille[o + nx] + (grille[o + nx + 1] - grille[o + nx]) * fx
        return haut + (bas - haut) * fy
    }

    private fun lisse(t: Float) = t * t * (3f - 2f * t)

    /**
     * Brasse un entier : les bits bas d'un produit par une constante impaire
     * varient linéairement, et un modulo dessinait des hachures en diagonale.
     */
    private fun melanger(v: Int): Long {
        var h = v
        h = h xor (h ushr 16)
        h *= 0x45D9F3B
        h = h xor (h ushr 16)
        h *= 0x45D9F3B
        h = h xor (h ushr 16)
        return h.toLong() and 0xFFFFFFFFL
    }

    private fun r(c: Int) = (c shr 16) and 0xFF
    private fun g(c: Int) = (c shr 8) and 0xFF
    private fun bl(c: Int) = c and 0xFF
    private fun canal(v: Float) = v.roundToInt().coerceIn(0, 255)
    private fun argb(a: Float, r: Int, g: Int, b: Int) =
        ((a * 255f).roundToInt().coerceIn(0, 255) shl 24) or (r shl 16) or (g shl 8) or b
}
