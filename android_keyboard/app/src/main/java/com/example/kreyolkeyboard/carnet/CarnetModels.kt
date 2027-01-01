package com.example.kreyolkeyboard.carnet

import com.example.kreyolkeyboard.R
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import android.content.Context
import android.graphics.Color
import android.util.Log
import com.example.kreyolkeyboard.zuelen.ZuelenSpeller
import com.example.kreyolkeyboard.recompense.JaugeRare
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Les huit jeux, du point de vue du carnet.
 *
 * Une carte porte **le ou les jeux où elle a été gagnée**, et c'est la seule
 * chose que le carnet sait de sa provenance. L'identifiant court est ce qui
 * part dans les préférences : le nom d'énumération peut changer, le stockage
 * non.
 *
 * Les couleurs reprennent, à l'unité près, celles des cartes du hub : un
 * joueur doit reconnaître d'où vient une carte avant d'avoir lu son étiquette.
 */
enum class JeuCarte(
    val id: String,
    val nom: String,
    val emoji: String,
    val couleur: Int
) {
    WUERTSICH("ws", "Wuertsich", "🎲", 0xFF9C27B0.toInt()),
    WUERTMIX("wm", "Wuertmix", "🔤", 0xFF1976D2.toInt()),
    WUERTRIET("wr", "Wuertriet", "🟩", 0xFF4CAF50.toInt()),
    WUERTLUECK("wl", "Wuertlück", "📝", 0xFFFF8C00.toInt()),
    ZUELWUERT("zw", "Zuelwuert", "🔢", 0xFF00897B.toInt()),
    KRAIZWUERT("kw", "Kräizwuert", "🧩", 0xFFC2185B.toInt()),
    WUERTPLAZ("wp", "Wuertplaz", "🔡", 0xFF00796B.toInt()),

    /** Pas un jeu : la provenance de la carte offerte à la fin de l'installation. */
    ACCUEIL("ac", "Bienvenue", "👋", 0xFFED2939.toInt()),

    /** Pas un jeu : une carte cédée par un autre téléphone. Voir [Cession]. */
    CADEAU("cd", "Cadeau", "🎁", 0xFFB8860B.toInt()),

    /** Pas un jeu : une carte du jeu imprimé, versée par son code. Voir [CartesPapier]. */
    PAPIER("pp", "Papier", "🃏", 0xFF6D4C41.toInt()),

    /** Pas un jeu : une case du calendrier de l'Avent. Voir [AdventsKalenner]. */
    AVENT("ak", "Adventskalenner", "🎄", 0xFFB71C1C.toInt()),

    /**
     * Pas un jeu : la pochette du mot du jour, ouverte depuis l'accueil. Voir
     * [com.example.kreyolkeyboard.gamification.MotDuJour]. Sa couleur est
     * l'orange que le mot du jour porte déjà sur l'accueil.
     */
    MOT_DU_JOUR("mj", "Mot du jour", "🌅", 0xFFAD5600.toInt()),

    /**
     * Pas un jeu : la carte de plus glissée au fond de la pochette d'une
     * partie, sur un mot que le jeu n'a pas montré. Voir [Surprise].
     *
     * Elle a sa provenance à elle, et non celle du jeu, parce que la fiche
     * d'un jeu compte les mots qu'il peut faire gagner : y verser un mot
     * venu d'ailleurs rendrait ce compte faux. L'indigo n'est porté par
     * aucun autre jeu ni par le carnet, et le blanc s'y lit à 8,98:1.
     */
    SURPRISE("sp", "Surprise", "✨", 0xFF303F9F.toInt()),

    /**
     * Pas un jeu : une carte cachée sur la carte du voyage, que personne
     * n'annonce. Voir [com.example.kreyolkeyboard.chemin.Trouvailles].
     *
     * Elle a sa provenance à elle pour la même raison que [SURPRISE] : la
     * fiche d'un jeu compte les mots qu'il peut faire gagner, et six mots
     * ramassés ailleurs y seraient faux. Le vert mousse n'est porté par
     * aucun autre jeu, et le blanc s'y lit à 5,84:1.
     */
    VOYAGE("vy", "Voyage", "🗺️", 0xFF4E6E2E.toInt()),

    /**
     * Un vrai jeu, le huitième, rangé en fin de liste parce qu'il est venu
     * après les provenances ci-dessus : les cartes gagnées stockent les
     * identifiants, et l'ordre de cette liste est celui des compteurs. Le
     * blanc se lit à 7,24:1 sur son ardoise.
     */
    FUEDEM("fu", "Fuedem", "🧵", 0xFF455A64.toInt()),

    /**
     * Ouerwuert (« mot de l'oreille »), une phrase écoutée à remettre dans
     * l'ordre. À la fin pour la même raison ; « sm » vient de Sazmix, son
     * premier nom, et reste celui des cartes déjà gagnées. Le blanc se lit à 5,66:1 sur son olive.
     */
    OUERWUERT("sm", "Ouerwuert", "🎧", 0xFF6D6A00.toInt());

    /**
     * Le nom affiché. Les neuf jeux gardent leur nom luxembourgeois dans toutes
     * les langues ; la bienvenue et le cadeau, qui ne sont pas des jeux, se
     * traduisent.
     */
    fun libelle(context: Context): String = when (this) {
        ACCUEIL -> context.getString(R.string.jeu_accueil)
        CADEAU -> context.getString(R.string.jeu_cadeau)
        PAPIER -> context.getString(R.string.jeu_papier)
        MOT_DU_JOUR -> context.getString(R.string.jeu_mot_du_jour)
        SURPRISE -> context.getString(R.string.jeu_surprise)
        VOYAGE -> context.getString(R.string.jeu_voyage)
        else -> nom
    }

    /**
     * La couleur du jeu quand elle porte du texte : écrite sur blanc, ou sous
     * un libellé blanc. C'est [couleur] pour tous, sauf les deux trop clairs
     * pour cela (2,78:1 et 2,33:1 contre le blanc), qui prennent la version
     * foncée de [com.example.kreyolkeyboard.Encres], la même que dans le hub.
     * Le décor des cartes et des pochettes garde [couleur].
     */
    val encre: Int get() = when (this) {
        WUERTRIET -> 0xFF2E7D32.toInt()
        WUERTLUECK -> 0xFFAD5600.toInt()
        else -> couleur
    }

    companion object {
        private val PAR_ID = values().associateBy { it.id }
        fun parId(id: String): JeuCarte? = PAR_ID[id]

        /** Les neuf vrais jeux, dans l'ordre du hub : tout compteur de jeux part d'ici. */
        val JEUX: List<JeuCarte> = values().filter { it !in setOf(ACCUEIL, CADEAU, PAPIER, AVENT, MOT_DU_JOUR, SURPRISE, VOYAGE) }
    }
}

/**
 * Le carnet : les mots que le joueur a gagnés, et de quoi en faire des cartes
 * à collectionner.
 *
 * Il est né dans Wuertplaz, seul jeu où l'on croise un mot **avant** d'en
 * connaître le sens, et où la traduction est la récompense du verrouillage.
 * Mais ce que le carnet répare — une récompense qui disparaît avec la grille —
 * n'avait rien de propre à ce jeu : les six autres apprenaient tout autant et
 * ne gardaient rien. Le carnet est donc **commun aux sept**, et une carte sait
 * d'où elle vient.
 *
 * Quatre choix qui portent le reste :
 *
 * - **Il ne fait que grandir, et il survit à l'application.** Une collection
 *   qui repart de zéro à chaque partie n'est pas une collection. Le stockage
 *   est un `SharedPreferences`, domaine que `backup_rules.xml` et
 *   `data_extraction_rules.xml` incluent tous les deux : le carnet est donc
 *   sauvegardé dans le nuage et transféré d'un téléphone à l'autre. Ce sont
 *   des mots de dictionnaire, déjà passés par [com.example.kreyolkeyboard.MotsEcartes]
 *   au chargement des grilles — rien de personnel n'y entre, contrairement au
 *   fichier d'usage de la gamification, qui vit dans `filesDir` et reste
 *   délibérément hors sauvegarde.
 * - **La rareté est le rang du mot dans le LOD, pas une invention.** Depuis la
 *   73.0.0, les jeux tirent leurs mots du seul LOD, et `luxemburgish_vivier.json`
 *   range ses articles du plus élémentaire au plus rare : les mots du manuel
 *   A1, puis de l'A2, puis les autres, les plus illustrés d'exemples d'abord
 *   (voir `Dictionnaires/generate_vivier_lod.py`). Le rang d'une forme est
 *   celui de son article. Poser des « points de vie » sur une vraie langue
 *   apprendrait quelque chose de faux ; un rang vérifiable dans le
 *   dictionnaire de référence est exactement la mécanique qu'on cherchait.
 *   Jusqu'à la 72, ce rang était la fréquence du dictionnaire du clavier. Les
 *   numéraux de Zuelwuert se lisent autrement — voir [Rarete.pourNombre].
 * - **Les rangs sont lus à l'ouverture du carnet, jamais pendant la partie.**
 *   Et par un balayage du texte brut plutôt qu'un `JSONArray` : la table fait
 *   45 000 formes, dont l'arbre complet ferait 90 000 objets pour les
 *   quelques dizaines de rangs dont le carnet a besoin. C'est le même piège
 *   que celui documenté pour le dictionnaire français.
 * - **Un mot gagné dans deux jeux reste une carte.** Ce sont les mêmes mots :
 *   en faire deux cartes doublerait la collection sans rien lui apprendre. Le
 *   deuxième jeu s'ajoute à la carte, et le compteur de rencontres monte.
 */
object Carnet {

    /**
     * La couleur du carnet.
     *
     * Il en fallait une qui ne soit celle d'aucun des sept jeux : le carnet
     * n'appartient plus à Wuertplaz, dont il portait le vert-bleu, et le
     * reprendre laisserait croire que la collection est encore la sienne.
     */
    const val COULEUR = 0xFF5E35B1.toInt()

    private const val PREFS = "carnet_cartes"
    private const val PREFS_HERITE = "wuertplaz_carnet"
    private const val CLE_CARTES = "cartes"
    /** Le vivier du LOD (73.0.0) : ses `rangs` font la rareté. */
    private const val ASSET_RANGS = "luxemburgish_vivier.json"
    private const val TAG = "Carnet"

    /** Ordre de capture. La liste ne perd jamais d'entrée. */
    private var cartes: MutableList<CarteMot> = ArrayList()
    private var parForme: MutableMap<String, Int> = HashMap()
    private var charge = false

    /** Rangs de fréquence des seules formes du carnet, lus à la demande. */
    private var rangs: Map<String, Int> = emptyMap()
    private var rangsPour: Int = -1

    @Synchronized
    fun charger(context: Context) {
        if (charge) return
        charge = true
        try {
            chargerCartes(context)
        } finally {
            basculeDesLieux(context)
            basculeDeLaGrille(context)
        }
    }

    private fun chargerCartes(context: Context) {
        try {
            val brut = lireBrut(context) ?: return
            val tableau = JSONArray(brut)
            for (i in 0 until tableau.length()) {
                val o = tableau.getJSONObject(i)
                val forme = o.optString("m")
                if (forme.isEmpty()) continue
                parForme[forme] = cartes.size
                cartes.add(
                    CarteMot(
                        forme = forme,
                        premiereFois = o.optLong("d"),
                        rencontres = o.optInt("n", 1),
                        // Stocké depuis la cession : retirer une carte ne doit
                        // pas renuméroter les suivantes. Absent, c'est le rang,
                        // qui est exactement le numéro qu'elle affichait.
                        numero = o.optInt("k", cartes.size + 1),
                        jeux = lireJeux(o.optString("g")),
                        nombre = if (o.has("v")) o.optInt("v") else null,
                        boite = o.optInt("b", 0),
                        jourEcheance = o.optInt("j", Widderhuelen.JAMAIS_PLANIFIEE),
                        brillant = o.optBoolean("s", false)
                    )
                )
            }
            Log.d(TAG, "${cartes.size} cartes chargées")
        } catch (e: Exception) {
            // Un carnet illisible ne doit pas empêcher de jouer : on repart
            // d'un carnet vide, que la première capture réécrira.
            Log.e(TAG, "Carnet illisible: ${e.message}", e)
            cartes = ArrayList()
            parForme = HashMap()
        }
    }

    /**
     * Le contenu stocké, en reprenant au besoin celui du carnet d'avant.
     *
     * Les premières versions ne connaissaient que Wuertplaz et rangeaient tout
     * dans `wuertplaz_carnet`. Le nom était juste tant que le carnet l'était ;
     * il ne l'est plus. La reprise est faite **une fois**, à la première
     * lecture, et l'ancien domaine est effacé derrière elle — une collection
     * ne doit pas se retrouver en double si un jour quelqu'un relit l'ancien
     * nom.
     */
    private fun lireBrut(context: Context): String? {
        val prefs = prefs(context)
        prefs.getString(CLE_CARTES, null)?.let { return it }

        val ancien = context.getSharedPreferences(PREFS_HERITE, Context.MODE_PRIVATE)
        val herite = ancien.getString(CLE_CARTES, null) ?: return null
        Log.d(TAG, "Reprise du carnet Wuertplaz")
        prefs.edit().putString(CLE_CARTES, herite).apply()
        ancien.edit().remove(CLE_CARTES).apply()
        return herite
    }

    /**
     * Les jeux d'une carte stockée.
     *
     * Vide veut dire « carte d'avant la généralisation » : elle ne pouvait
     * venir que de Wuertplaz, le seul jeu qui alimentait alors le carnet.
     */
    private fun lireJeux(brut: String): Set<JeuCarte> {
        if (brut.isEmpty()) return setOf(JeuCarte.WUERTPLAZ)
        val jeux = brut.split(',').mapNotNull { JeuCarte.parId(it) }
        return if (jeux.isEmpty()) setOf(JeuCarte.WUERTPLAZ) else LinkedHashSet(jeux)
    }

    /**
     * Enregistre une rencontre. Retourne vrai si la carte est neuve.
     *
     * Une forme déjà là n'est pas dupliquée : son compteur monte, le jeu
     * s'ajoute à sa provenance, et c'est ce qui permet de dire « nouveau » ou
     * « revu » au bilan de fin de partie.
     *
     * [nombre] n'est rempli que par Zuelwuert : c'est la valeur du numéral, la
     * seule chose qui permette de lire sa rareté, puisque le corpus ne contient
     * pas les composés.
     */
    @Synchronized
    fun ajouter(
        context: Context,
        forme: String,
        jeu: JeuCarte,
        nombre: Int? = null
    ): Boolean {
        charger(context)
        if (forme.isBlank()) return false
        val existant = parForme[forme]
        if (existant != null) {
            val c = cartes[existant]
            cartes[existant] = c.copy(
                rencontres = c.rencontres + 1,
                jeux = if (jeu in c.jeux) c.jeux else LinkedHashSet(c.jeux).apply { add(jeu) },
                nombre = c.nombre ?: nombre
            )
            enregistrer(context)
            return false
        }
        parForme[forme] = cartes.size
        cartes.add(
            CarteMot(
                forme = forme,
                premiereFois = System.currentTimeMillis(),
                rencontres = 1,
                numero = (cartes.maxOfOrNull { it.numero } ?: 0) + 1,
                jeux = setOf(jeu),
                nombre = nombre
            )
        )
        enregistrer(context)
        return true
    }

    @Synchronized
    fun cartes(context: Context): List<CarteMot> {
        charger(context)
        return ArrayList(cartes)
    }

    @Synchronized
    fun taille(context: Context): Int {
        charger(context)
        return cartes.size
    }

    @Synchronized
    fun contient(context: Context, forme: String): Boolean {
        charger(context)
        return forme in parForme
    }

    /**
     * La carte de [forme], ou `null` si le carnet ne l'a pas. Une autre casse
     * vaut la même carte : le dictionnaire range « lafen », le jeu a pu donner
     * « Lafen » en tête de grille.
     */
    @Synchronized
    fun carte(context: Context, forme: String): CarteMot? {
        charger(context)
        return parForme[forme]?.let { cartes.getOrNull(it) }
            ?: cartes.firstOrNull { it.forme.equals(forme, ignoreCase = true) }
    }

    /** Les valeurs des numéraux au carnet : ce que Zuelwuert n'a plus à tirer en priorité. */
    @Synchronized
    fun nombres(context: Context): Set<Int> {
        charger(context)
        return cartes.mapNotNullTo(HashSet()) { it.nombre }
    }

    /** Les jeux dont au moins une carte est au carnet, dans l'ordre du hub. */
    @Synchronized
    fun jeuxRepresentes(context: Context): List<JeuCarte> {
        charger(context)
        val vus = cartes.flatMapTo(HashSet()) { it.jeux }
        return JeuCarte.JEUX.filter { it in vus }
    }

    /**
     * Donne une échéance aux cartes qu'aucune session n'a encore planifiées,
     * en les étalant sur les jours suivants.
     *
     * Appelée à l'ouverture de la révision, donc aussi bien pour la reprise
     * d'un carnet existant que pour les cartes gagnées depuis la dernière
     * session : dans les deux cas le problème est le même, un paquet de cartes
     * qui deviendraient toutes dues le même jour. Voir
     * [Widderhuelen.echeanceDEtalement].
     *
     * Retourne le nombre de cartes planifiées, zéro si rien n'a bougé (le cas
     * courant, qui n'écrit alors pas les préférences).
     */
    @Synchronized
    fun planifier(context: Context, aujourdHui: Int = Widderhuelen.aujourdHui()): Int {
        charger(context)
        var position = 0
        cartes.forEachIndexed { i, c ->
            if (c.jourEcheance == Widderhuelen.JAMAIS_PLANIFIEE) {
                cartes[i] = c.copy(
                    jourEcheance = Widderhuelen.echeanceDEtalement(aujourdHui, position)
                )
                position++
            }
        }
        if (position > 0) enregistrer(context)
        return position
    }

    /** La file de la prochaine session : au plus [Widderhuelen.PLAFOND_SESSION] cartes. */
    @Synchronized
    fun file(context: Context, aujourdHui: Int = Widderhuelen.aujourdHui()): List<CarteMot> {
        charger(context)
        return Widderhuelen.file(cartes, aujourdHui)
    }

    /**
     * Combien de cartes la prochaine session proposerait.
     *
     * C'est la taille de la file, donc un nombre **plafonné** : la bannière du
     * hub annonce ce que la session contient, jamais l'arriéré. Se lit dans les
     * préférences seules, sans toucher aux actifs, ce que la bannière exige.
     */
    @Synchronized
    fun aRevoir(context: Context, aujourdHui: Int = Widderhuelen.aujourdHui()): Int =
        file(context, aujourdHui).size

    /**
     * Enregistre le résultat d'une carte révisée.
     *
     * [reussi] à faux ramène la carte en boîte 0 ; la session, elle, se charge
     * de la repasser avant la fin, sans quoi on quitterait sur un échec jamais
     * rejoué.
     *
     * Rend vrai quand la carte vient de passer « acquise » : c'est le
     * jackpot de maîtrise (GAMIFICATION-CARNET.md §10), la plus grosse
     * récompense, réservée à ce qui fait le plus progresser.
     */
    @Synchronized
    fun noter(
        context: Context,
        forme: String,
        verdict: Verdict,
        aujourdHui: Int = Widderhuelen.aujourdHui()
    ): Boolean {
        charger(context)
        val index = parForme[forme] ?: return false
        val c = cartes[index]
        val boite = Widderhuelen.apresVerdict(c.boite, verdict)
        cartes[index] = c.copy(
            boite = boite,
            jourEcheance = Widderhuelen.echeance(aujourdHui, boite)
        )
        enregistrer(context)
        HistoriqueRevision.noter(context, forme, HistoriqueRevision.Pas(aujourdHui, c.boite, boite))
        return c.boite < Widderhuelen.BOITE_ACQUISE && boite >= Widderhuelen.BOITE_ACQUISE
    }

    /**
     * Le jackpot de maîtrise : [forme] vient d'être acquise, sa carte devient
     * brillante. Rend vrai si elle l'est devenue maintenant. Elle fait aussi
     * avancer la jauge des cartes rares.
     */
    fun recompenserLaMaitrise(context: Context, forme: String): Boolean {
        JaugeRare.ajouter(context, JaugeRare.POINTS_MAITRISE)
        return faireBriller(context, forme)
    }

    /**
     * Rareté d'une carte.
     *
     * Un numéral de Zuelwuert se lit sur sa valeur, tout le reste sur le rang
     * de fréquence de sa forme. Les rangs sont chargés à la première demande et
     * remis en cache tant que le carnet ne grandit pas — ouvrir le carnet ne
     * relit donc l'actif qu'une fois.
     */
    @Synchronized
    fun rarete(context: Context, carte: CarteMot): Rarete {
        carte.nombre?.let { return Rarete.pourNombre(it) }
        if (CarteFierkelsmaart.est(carte.forme)) return Rarete.TRES_RARE
        assurerRangs(context)
        return Rarete.pourRang(rangs[carte.forme])
    }

    /**
     * Les paliers que le carnet possède déjà, sans compter les formes [sauf] :
     * celles que la pochette en cours vient d'y verser. C'est ce qui dit si
     * une rare est la **première** (voir [Booster.premieres]).
     */
    @Synchronized
    fun paliersPossedes(context: Context, sauf: Set<String>): Set<Rarete> {
        assurerRangs(context)
        return cartes.filter { it.forme !in sauf }.mapTo(HashSet()) { rarete(context, it) }
    }

    /**
     * Les rangs de fréquence de [formes], qu'elles soient au carnet ou non :
     * [rang] ne connaît que celles du carnet. Une lecture complète du
     * dictionnaire : **hors du fil principal**. Voir [FicheJeu].
     */
    fun rangsDe(context: Context, formes: Set<String>): Map<String, Int> = lireRangs(context, formes).rangs

    @Synchronized
    fun rang(context: Context, forme: String): Int? {
        assurerRangs(context)
        return rangs[forme]
    }

    /**
     * Pose la finition brillante sur la carte de [forme], gagnée par un
     * bonus surprise. Rend faux si la carte n'est pas au carnet ou brille
     * déjà : le bonus se reporte alors ailleurs.
     */
    @Synchronized
    fun faireBriller(context: Context, forme: String): Boolean {
        charger(context)
        val i = parForme[forme] ?: return false
        val c = cartes[i]
        if (c.brillant) return false
        cartes[i] = c.copy(brillant = true)
        enregistrer(context)
        return true
    }

    /**
     * Retire une carte du carnet : elle a été cédée à un autre téléphone.
     *
     * Le carnet ne faisait que grandir ; la cession, décidée par le
     * propriétaire le 2026-10-10, est la seule façon d'en sortir. Les numéros
     * des autres cartes ne bougent pas, puisqu'ils sont stockés. Voir
     * `CESSION-CARTES.md`. Rend vrai si la carte était là.
     */
    @Synchronized
    fun retirer(context: Context, forme: String): Boolean {
        charger(context)
        val index = parForme[forme] ?: return false
        cartes.removeAt(index)
        parForme = HashMap<String, Int>().apply {
            cartes.forEachIndexed { i, c -> put(c.forme, i) }
        }
        // Le cache des rangs se reconnaît à la taille du carnet : un retrait
        // suivi d'un gain la rendrait identique pour un autre jeu de formes.
        rangsPour = -1
        enregistrer(context)
        HistoriqueRevision.oublier(context, forme)
        return true
    }

    private const val CLE_BASCULE = "bascule_lieux"
    private const val CLE_BASCULE_GRILLE = "bascule_grille_lieux"
    private val bascules = HashMap<String, Long>()

    /**
     * L'instant où ce carnet a connu la deuxième vague de lieux (2026-11-13),
     * noté une fois pour toutes à la première lecture : une carte gagnée
     * avant garde le premier lieu de son champ, celle gagnée après est
     * répartie entre les lieux du champ ([Lieu.pour]). Ainsi aucune carte
     * déjà vue ne change de paysage. Un carnet vide n'a rien à garder : sa
     * bascule est à zéro. Rangée avec les cartes, elle les suit dans une
     * sauvegarde.
     */
    fun basculeDesLieux(context: Context): Long = bascule(context, CLE_BASCULE)

    /**
     * L'instant où ce carnet a connu la grille de 9 × 3 (2026-11-14), noté
     * comme [basculeDesLieux] : une carte gagnée entre les deux bascules
     * garde le tirage de la 39.0.0 ([Lieu.pour39]). Les deux sont notées au
     * chargement du carnet, avant toute nouvelle carte : notée plus tard,
     * à la première carte affichée, une bascule ferait passer pour anciennes
     * les cartes gagnées entre-temps.
     */
    fun basculeDeLaGrille(context: Context): Long = bascule(context, CLE_BASCULE_GRILLE)

    @Synchronized
    private fun bascule(context: Context, cle: String): Long {
        bascules[cle]?.let { return it }
        charger(context)
        val p = prefs(context)
        var b = p.getLong(cle, -1L)
        if (b < 0) {
            b = if (cartes.isEmpty()) 0L else System.currentTimeMillis()
            p.edit().putLong(cle, b).apply()
        }
        bascules[cle] = b
        return b
    }

    /** Remet le carnet à zéro. N'existe que pour les tests et le débogage. */
    @Synchronized
    fun vider(context: Context) {
        cartes = ArrayList()
        parForme = HashMap()
        rangs = emptyMap()
        rangsPour = -1
        charge = true
        prefs(context).edit().remove(CLE_CARTES).apply()
        context.getSharedPreferences(PREFS_HERITE, Context.MODE_PRIVATE)
            .edit().remove(CLE_CARTES).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun enregistrer(context: Context) {
        val tableau = JSONArray()
        cartes.forEach {
            val o = JSONObject()
                .put("m", it.forme)
                .put("d", it.premiereFois)
                .put("n", it.rencontres)
                .put("g", it.jeux.joinToString(",") { j -> j.id })
                .put("k", it.numero)
            it.nombre?.let { v -> o.put("v", v) }
            // La révision n'écrit que ces deux entiers, et c'est ce qui tient
            // la promesse de [PreuveDeFrappe] : une échéance repoussée parce
            // que le mot a été écrit au clavier est indiscernable d'une
            // échéance repoussée par une carte réussie. Aucun compteur de
            // frappe n'entre dans un domaine sauvegardé.
            if (it.boite != 0) o.put("b", it.boite)
            if (it.jourEcheance != Widderhuelen.JAMAIS_PLANIFIEE) o.put("j", it.jourEcheance)
            if (it.brillant) o.put("s", true)
            tableau.put(o)
        }
        prefs(context).edit().putString(CLE_CARTES, tableau.toString()).apply()
    }

    /**
     * Lit les rangs et répare au passage la casse des anciennes cartes de
     * Wuertriet. Lit le dictionnaire : **hors du fil principal**, avant de
     * lister les cartes, pour que l'écran montre déjà le carnet réparé.
     */
    @Synchronized
    fun preparer(context: Context) = assurerRangs(context)

    private fun assurerRangs(context: Context) {
        charger(context)
        if (rangsPour == cartes.size) return
        if (cartes.isEmpty()) {
            rangsPour = 0
            rangs = emptyMap()
            return
        }
        val formes = cartes.filter { it.nombre == null }.mapTo(HashSet()) { it.forme }
        val lecture = lireRangs(context, formes, suspectesDeCasse(cartes))
        if (lecture.canoniques.isNotEmpty()) {
            val reparees = fusionnerCasse(cartes) { lecture.canoniques[it] }
            if (reparees.size != cartes.size || reparees.zip(cartes).any { (a, b) -> a.forme != b.forme }) {
                Log.d(TAG, "Casse réparée : ${cartes.size} → ${reparees.size} cartes")
                cartes = ArrayList(reparees)
                parForme = HashMap<String, Int>().apply {
                    cartes.forEachIndexed { i, c -> put(c.forme, i) }
                }
                enregistrer(context)
            }
        }
        rangsPour = cartes.size
        rangs = lecture.rangs
    }

    /**
     * Les cartes que Wuertriet a pu verser en minuscules avant la 35.0.1.
     *
     * Le jeu se jouait en minuscules et versait « affer » là où les six autres
     * versent « Affer » : deux cartes pour un mot, la seconde sans rang, donc
     * affichée parmi les plus rares. Une carte cédée a pu emporter le défaut
     * sur un autre téléphone, d'où le cadeau. Ce ne sont que des suspectes :
     * « kënne » est en minuscules parce que c'est un verbe, et seul le
     * dictionnaire peut trancher — voir [fusionnerCasse].
     */
    internal fun suspectesDeCasse(cartes: List<CarteMot>): Set<String> =
        cartes.filter { c ->
            c.nombre == null && c.forme == c.forme.lowercase() &&
                (JeuCarte.WUERTRIET in c.jeux || JeuCarte.CADEAU in c.jeux)
        }.mapTo(HashSet()) { it.forme }

    /**
     * Rend à leur forme du dictionnaire les cartes versées en minuscules, en
     * fusionnant celles qui existaient déjà sous cette forme.
     *
     * [canonique] donne, pour une forme absente telle quelle du dictionnaire,
     * celle qui y figure (« affer » → « Affer »), et `null` pour toute autre :
     * un vrai mot en minuscules (« froen » à côté de « Froen ») n'est jamais
     * touché.
     *
     * La carte fusionnée garde la place et le numéro de la plus ancienne, la
     * première rencontre, la somme des rencontres, les jeux des deux dans
     * l'ordre où ils l'ont donnée, et la révision la plus avancée : un joueur
     * ne doit rien perdre de ce qu'il a fait sur l'une ou l'autre.
     */
    internal fun fusionnerCasse(
        cartes: List<CarteMot>,
        canonique: (String) -> String?
    ): List<CarteMot> {
        val renommees = cartes.map { c ->
            if (c.nombre != null) c else canonique(c.forme)?.let { c.copy(forme = it) } ?: c
        }
        val parForme = LinkedHashMap<String, CarteMot>()
        renommees.sortedBy { it.numero }.forEach { c ->
            parForme[c.forme] = parForme[c.forme]?.let { ancienne ->
                val avancee = if (c.boite > ancienne.boite) c else ancienne
                ancienne.copy(
                    premiereFois = minOf(ancienne.premiereFois, c.premiereFois),
                    rencontres = ancienne.rencontres + c.rencontres,
                    jeux = LinkedHashSet(ancienne.jeux).apply { addAll(c.jeux) },
                    nombre = ancienne.nombre ?: c.nombre,
                    boite = avancee.boite,
                    jourEcheance = avancee.jourEcheance
                )
            } ?: c
        }
        // L'ordre de capture d'origine, celui de la liste stockée.
        val gardees = parForme.values.associateBy { it.numero }
        return renommees.mapNotNull { c -> gardees[c.numero]?.takeIf { it.forme == c.forme } }
    }

    private class LectureDico(val rangs: Map<String, Int>, val canoniques: Map<String, String>)

    /**
     * Le rang de chaque forme demandée, dans la table `rangs` du vivier LOD.
     *
     * La table est une suite de paires `["Haus",906]`, une par ligne, triée
     * par rang croissant : on la balaye une fois en relevant la chaîne et le
     * nombre de chaque paire, sans construire le moindre objet JSON — voir la
     * note de classe. Les formes du LOD ne contiennent ni guillemet ni
     * contre-oblique, la lecture est donc sûre telle quelle.
     *
     * Le même balayage relève la forme du vivier des [suspectes] de
     * [suspectesDeCasse] qu'il ne connaît pas telles quelles, avec son rang :
     * la réparation ne coûte donc aucune lecture de plus.
     */
    private fun lireRangs(
        context: Context,
        formes: Set<String>,
        suspectes: Set<String> = emptySet()
    ): LectureDico {
        if (formes.isEmpty()) return LectureDico(emptyMap(), emptyMap())
        return try {
            val texte = BufferedReader(
                InputStreamReader(context.assets.open(ASSET_RANGS))
            ).use { it.readText() }

            val trouves = HashMap<String, Int>(formes.size)
            val enMajuscule = HashMap<String, String>()
            val debut = texte.indexOf("\"rangs\"")
            var i = if (debut < 0) texte.length else debut + 8
            val n = texte.length
            while (i < n && (suspectes.isNotEmpty() || trouves.size < formes.size)) {
                // Une paire : '[', la forme entre guillemets, ',', le rang, ']'.
                val crochet = texte.indexOf('[', i)
                if (crochet < 0) break
                val ouvre = texte.indexOf('"', crochet)
                if (ouvre < 0) break
                val ferme = texte.indexOf('"', ouvre + 1)
                if (ferme < 0) break
                val fin = texte.indexOf(']', ferme)
                if (fin < 0) break
                val forme = texte.substring(ouvre + 1, ferme)
                val rang = texte.substring(ferme + 2, fin).trim().toIntOrNull()
                i = fin + 1
                if (rang == null) continue
                if (forme in formes) trouves.putIfAbsent(forme, rang)
                if (suspectes.isNotEmpty()) {
                    val minuscule = forme.lowercase()
                    // La mieux rangée l'emporte : la table est triée.
                    if (minuscule != forme && minuscule in suspectes && minuscule !in enMajuscule) {
                        enMajuscule[minuscule] = forme
                        trouves.putIfAbsent(forme, rang)
                    }
                }
            }
            // Une suspecte que le dictionnaire connaît telle quelle est un vrai mot.
            val canoniques = enMajuscule.filterKeys { it !in trouves }
            LectureDico(trouves, canoniques)
        } catch (e: Exception) {
            // Sans rangs, tout est « commun » : le carnet reste consultable,
            // il perd seulement sa hiérarchie.
            Log.e(TAG, "Rangs illisibles: ${e.message}", e)
            LectureDico(emptyMap(), emptyMap())
        }
    }
}

/**
 * Une carte du carnet.
 *
 * [numero] est l'ordre de capture, celui qu'affiche le pied de carte — la
 * collection se raconte dans l'ordre où on l'a faite, pas dans celui du
 * dictionnaire. [jeux] garde les jeux où la carte a été gagnée, dans l'ordre
 * où ils l'ont donnée : le premier est celui qui l'a fait entrer au carnet.
 * [nombre] n'est rempli que pour les numéraux de Zuelwuert.
 */
data class CarteMot(
    val forme: String,
    val premiereFois: Long,
    val rencontres: Int,
    val numero: Int,
    val jeux: Set<JeuCarte> = setOf(JeuCarte.WUERTPLAZ),
    val nombre: Int? = null,
    val boite: Int = 0,
    val jourEcheance: Int = Widderhuelen.JAMAIS_PLANIFIEE,
    /**
     * La finition brillante, gagnée par un bonus surprise
     * (`recompense/BonusSurprise.kt`). Elle ne touche pas à la rareté, qui
     * reste la fréquence du mot : c'est un reflet de plus, rien d'autre.
     */
    val brillant: Boolean = false
) {
    /** Le jeu qui a fait entrer la carte au carnet. */
    val origine: JeuCarte get() = jeux.firstOrNull() ?: JeuCarte.WUERTPLAZ

    /** La carte a franchi toutes les boîtes : elle ne revient plus. */
    val acquise: Boolean get() = boite >= Widderhuelen.BOITE_ACQUISE
}

/**
 * Les quatre paliers de rareté, lus sur le rang de fréquence.
 *
 * Les seuils sont **mesurés, pas choisis au jugé**. Sur les 1 963 formes que
 * portent les 300 grilles de Wuertplaz, 3 000 / 6 500 / 9 000 donnent
 * 37 / 34 / 20 / 8 % — la courbe d'un jeu de cartes, où le commun domine et où
 * la dernière catégorie se mérite. Les mêmes seuils appliqués au vivier de
 * Kräizwuert donnent 58 / 21 / 13 / 6 %, ce qui est cohérent : ses grilles
 * faciles plafonnent volontairement dans les mots les plus fréquents.
 *
 * Un rang inconnu (forme absente du dictionnaire de fréquences) est traité
 * comme le plus rare : c'est la lecture juste, une forme que le corpus ne
 * connaît pas est plus rare que tout ce qu'il connaît.
 */
enum class Rarete(
    @StringRes val libelle: Int,
    val symbole: String,
    val couleur: Int,
    /** « 5 très rares » : la légende du compte en tête du carnet. */
    @PluralsRes val compte: Int
) {
    COMMUN(R.string.rarete_commun, "●", 0xFF78909C.toInt(), R.plurals.rarete_compte_commun),
    PEU_COMMUN(R.string.rarete_peu_commun, "◆", 0xFF43A047.toInt(), R.plurals.rarete_compte_peu_commun),
    RARE(R.string.rarete_rare, "★", 0xFF1E88E5.toInt(), R.plurals.rarete_compte_rare),
    TRES_RARE(R.string.rarete_tres_rare, "✦", 0xFF8E24AA.toInt(), R.plurals.rarete_compte_tres_rare);

    /**
     * Le symbole, répété autant de fois que le palier est haut.
     *
     * La couleur seule ne suffit pas à séparer les paliers : le vert de
     * *Peu commun* et le bleu-gris de *Commun* se confondent en deutéranopie,
     * et une vignette de 160 dp ne laisse pas la place à un libellé. Compter
     * des symboles, en revanche, se fait sans couleur — c'est la convention
     * de tous les jeux de cartes, et elle ne coûte que trois caractères.
     */
    val insigne: String get() = symbole.repeat(ordinal + 1)

    /**
     * Le palier a-t-il droit aux marques réservées aux cartes rares ?
     *
     * Un seul endroit décide, parce que ces marques — le coin, le double
     * filet, le halo, l'éclat — doivent toutes apparaître au même palier :
     * une carte qui gagne le coin mais pas le halo se lit comme un bug.
     */
    val distinguee: Boolean get() = this == RARE || this == TRES_RARE

    companion object {
        const val SEUIL_COMMUN = 3000
        const val SEUIL_PEU_COMMUN = 6500
        const val SEUIL_RARE = 9000

        /**
         * L'intensité de la gemme d'un mot, de 0 (fréquent) à 1 (rare).
         *
         * Le palier est discret, quatre valeurs, alors que le rang est continu :
         * le plus haut palier va du 9 000ᵉ mot aux hors-corpus, et seul le petit
         * numéro du bas de carte distingue le 9 000ᵉ du 30 000ᵉ. La gemme
         * comble ce trou sans rien inventer : la teinte reste celle du champ
         * du mot, et seuls la saturation et l'éclat suivent le rang.
         *
         * La courbe est **monotone à travers les paliers** : un mot à 8 999 n'est
         * jamais plus vif qu'un mot à 9 000, sinon la gemme contredirait le
         * métal. Elle est affine par morceaux, avec un nœud à chaque seuil, donc
         * un palier occupe toujours la même plage de vivacité. Au-delà de 30 000
         * et hors corpus, la gemme est à son maximum.
         */
        fun intensitePourRang(rang: Int?): Float {
            if (rang == null) return 1f
            for (i in 1 until NOEUDS_RANG.size) {
                if (rang < NOEUDS_RANG[i]) {
                    val t = (rang - NOEUDS_RANG[i - 1]).toFloat() / (NOEUDS_RANG[i] - NOEUDS_RANG[i - 1])
                    return NOEUDS_INTENSITE[i - 1] + t * (NOEUDS_INTENSITE[i] - NOEUDS_INTENSITE[i - 1])
                }
            }
            return 1f
        }

        /**
         * L'intensité d'un numéral, qui n'a pas de rang : la moyenne de son
         * palier, lu sur la même échelle que [intensitePourRang].
         */
        fun intensitePourPalier(rarete: Rarete): Float = when (rarete) {
            COMMUN -> 0.15f
            PEU_COMMUN -> 0.42f
            RARE -> 0.65f
            TRES_RARE -> 0.9f
        }

        private val NOEUDS_RANG = intArrayOf(0, SEUIL_COMMUN, SEUIL_PEU_COMMUN, SEUIL_RARE, 30_000)
        private val NOEUDS_INTENSITE = floatArrayOf(0f, 0.30f, 0.55f, 0.75f, 1f)

        fun pourRang(rang: Int?): Rarete = when {
            rang == null -> TRES_RARE
            rang < SEUIL_COMMUN -> COMMUN
            rang < SEUIL_PEU_COMMUN -> PEU_COMMUN
            rang < SEUIL_RARE -> RARE
            else -> TRES_RARE
        }

        /**
         * La rareté d'un numéral, lue sur **ce que son orthographe demande**.
         *
         * Le rang de fréquence ne dit rien ici : mesuré sur l'actif livré, 86
         * des 101 nombres de 0 à 100 sont absents du corpus, et les quinze
         * présents sautent de `zwee` (rang 105) à `fofzeg` (36 954) sans rien
         * entre les deux. Appliquer [pourRang] rendrait « très rares » cinq
         * cartes sur six et viderait le palier de son sens, dans le seul jeu
         * où toutes les cartes se ressemblent déjà.
         *
         * La graduation suit donc les règles que [ZuelenSpeller] décrit, et qui
         * sont exactement ce que Zuelwuert enseigne :
         *
         * - **Commun** : 0 à 19 et `honnert` — formes isolées, rien à composer.
         * - **Peu commun** : les dizaines rondes, une forme et pas de liaison.
         * - **Rare** : les composés dont le n de liaison se maintient
         *   (`eenanzwanzeg`), la lecture qu'on devine.
         * - **Très rare** : les composés où la règle d'Eifel fait tomber le n
         *   (`sechsafofzeg`), celle qu'on n'invente pas.
         *
         * Hors de [0, ZuelenSpeller.MAXIMUM] on ne sait rien, et on retombe sur
         * le repli commun à tout le carnet : le plus rare.
         */
        fun pourNombre(valeur: Int): Rarete {
            if (valeur !in 0..ZuelenSpeller.MAXIMUM) return TRES_RARE
            if (valeur < 20 || valeur == ZuelenSpeller.MAXIMUM) return COMMUN
            if (valeur % 10 == 0) return PEU_COMMUN
            val dizaine = ZuelenSpeller.enLettres(valeur - valeur % 10)
            return if (ZuelenSpeller.liaison(dizaine) == "an") RARE else TRES_RARE
        }
    }
}

/**
 * Une couleur ramenée vers le blanc.
 *
 * Les dégradés du carnet — le dos d'une carte, le cadre d'une très rare, le
 * halo qui la précède — se fabriquent tous à partir d'une seule couleur, celle
 * du jeu ou celle du palier. Les deux fonctions ci-dessous sont ce qui en tire
 * une famille : la même teinte, une fois levée, une fois posée.
 */
internal fun eclaircir(couleur: Int, part: Float): Int = Color.rgb(
    (Color.red(couleur) + (255 - Color.red(couleur)) * part).toInt(),
    (Color.green(couleur) + (255 - Color.green(couleur)) * part).toInt(),
    (Color.blue(couleur) + (255 - Color.blue(couleur)) * part).toInt()
)

/** Une couleur ramenée vers le noir. Voir [eclaircir]. */
internal fun assombrir(couleur: Int, part: Float): Int = Color.rgb(
    (Color.red(couleur) * (1 - part)).toInt(),
    (Color.green(couleur) * (1 - part)).toInt(),
    (Color.blue(couleur) * (1 - part)).toInt()
)
