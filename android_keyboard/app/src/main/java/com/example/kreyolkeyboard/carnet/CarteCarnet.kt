package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.StringRes
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.zuelen.ZuelenSpeller
import java.util.Locale

/**
 * Tout ce qu'une carte affiche, rassemblé une fois.
 *
 * Le mot montré est **celui que le joueur a rencontré**, pas le représentant
 * de sa famille : il a posé « gefrote », c'est « gefrote » qu'il a gagné.
 * La glose et la phrase d'exemple, elles, viennent de la fiche du représentant
 * — c'est là que le dictionnaire les range, et c'est le bon sens pour toute la
 * famille.
 */
data class ContenuCarte(
    val carte: CarteMot,
    val rarete: Rarete,
    val rang: Int?,
    val glose: String,
    val autresFormes: List<String>,
    val exemple: String?,
    /**
     * Où est, dans [exemple], le mot que le LOD y illustre. Vide quand la
     * carte écrit sa propre phrase ou quand elle ne vient pas du LOD.
     */
    val vedettesExemple: List<IntRange> = emptyList(),
    val blason: Blasonnement = Blasonnement.AUCUN,
    /** La traduction officielle du ZLS de [exemple], ou `null` s'il n'y en a pas. */
    val traductionExemple: String? = null,
    /** La catégorie du LOD (« Nom féminin », « Verbe »), en ressource, ou `null`. */
    @StringRes val categorie: Int? = null,
    /** Le joueur a écrit ce mot au clavier : la carte porte la plume. */
    val plume: Boolean = false,
    /**
     * Le mot de base dont la carte est une forme (« Hond » pour « Hënn »,
     * « froen » pour « gefrot »), ou `null` si elle est elle-même le mot de
     * base. C'est le représentant de sa famille au dictionnaire, celui qui
     * lui prête déjà sa glose ; les familles n'y rangent que les formes
     * fléchies d'un même article, jamais les dérivés ni les composés. Voir
     * l'idée 1 de `IDEES-CARTES.md` et [CarteCarnet.stade].
     */
    val base: String? = null
)

/**
 * Le rendu d'une carte du carnet.
 *
 * **Pas d'emoji, et une image seulement là où elle est juste.** Le vocabulaire
 * des jeux est très abstrait : mesuré sur les 1 690 substantifs glosés du
 * carnet, 1 504 têtes de glose distinctes, soit 1,12 mot par dessin. Une
 * bibliothèque d'images ne peut donc pas couvrir la collection, et l'argument
 * qui tenait ici — « un jeu où quelques cartes portent une image et les autres
 * rien du tout se lit comme inachevé » — a été résolu autrement : *toutes* les
 * cartes reçoivent un sujet génératif, le tracé de leur mot, et le dessin est
 * un **surcroît** qui en distingue trois sur cent. Rien n'est inachevé, parce
 * que rien n'est vide ; l'enluminure est une propriété collectionnable de plus,
 * indépendante de la rareté. Voir [Blason] et [Meubles].
 *
 * ## La carte est une carte à jouer, et son ornement monte avec la rareté
 *
 * La disposition suit celle d'une carte de collection, et elle est **fixe** :
 * gemme de coût en débord sur l'angle de l'ouverture, illustration en haut,
 * **plaque du nom en travers du milieu**, agrafe sertie dessous, pastille de
 * nature, panneau de texte, puis un bas de carte qui rassemble ce que le
 * carnet sait de la partie : deux écus, la pastille de provenance et la ligne
 * de série. Rien
 * ne descend quand une phrase du LOD prend trois lignes — c'est ce qui permet
 * de lire une grille de cartes sans en lire aucune.
 *
 * Le mot a mis du temps à trouver sa place. Il a d'abord été une étiquette de
 * métal dans le bandeau du haut, ce qui en faisait la légende de la carte ;
 * il en est le **sujet**. Au milieu, sur une plaque qui mord sur
 * l'illustration, il redevient ce que le joueur a gagné, et tout ce qui
 * l'entoure redevient ce que c'était — une description. Et comme c'est la
 * pièce que l'œil trouve en premier, c'est elle qui porte l'échelle de
 * rareté la plus franche : sa matière, du bois à l'or. Les emplacements sont dans
 * [Ornement] et le tracé dans [CarteOrnee] ; ce fichier ne fait plus que
 * choisir *quoi* poser dans chaque case.
 *
 * Le cadre, lui, s'enrichit palier par palier : étain nu, bronze à rivets,
 * argent à volutes et arche, or à clef de voûte et étincelles. Voir
 * [Ornement] pour la liste exacte de ce que chaque palier ajoute, et pour ce
 * que cette échelle a coûté.
 *
 * ## Ce que la rareté a le droit de dire
 *
 * La règle a **changé**, et il faut le dire franchement. Elle disait : la
 * teinte appartient au mot, donc la rareté ne peut pas prendre une couleur de
 * plus, seulement une matière. Elle dit maintenant : la teinte appartient au
 * mot **à l'intérieur du cadre** — la face et la gemme de coût —, et le métal
 * du cadre appartient au palier.
 *
 * Ce qui autorise les deux à cohabiter, c'est que le métal *encadre* au lieu
 * de recouvrir : quatre valeurs de métal contre trois cent soixante teintes de
 * face, et c'est toujours la face et l'illustration qui remplissent l'œil.
 * Le corollaire d'origine tient toujours, et il porte même plus qu'avant : les
 * communes sont **volontairement nues**. Un palier ne se voit que par
 * contraste, et enrichir les rares sans garder les communes sobres n'aurait
 * déplacé que la moitié de l'écart.
 */
object CarteCarnet {

    private const val ENCRE = 0xFF1B1610.toInt()
    private const val ENCRE_DOUCE = 0xFF4A4234.toInt()
    private const val ENCRE_PALE = 0xFF7A7160.toInt()

    /** Le corps des étiquettes de type, et le plancher où il cesse de céder. */
    private const val TYPE_CORPS = 11f
    private const val TYPE_CORPS_MIN = 9f

    /**
     * D'où vient la carte et depuis quand, en une phrase : « Gagnée le
     * 3 novembre 2026 dans Wuertplaz ».
     *
     * Le carnet gardait les deux depuis longtemps ([CarteMot.premiereFois],
     * [CarteMot.origine]), mais ne les disait qu'en images : le médaillon de
     * provenance et la saison du décor ([Souvenir]). Écrites, elles font de
     * chaque carte un petit souvenir, et c'est ce qu'un joueur relit le plus
     * volontiers d'une collection (idée 1 de « Ce qu'on peut reprendre de
     * Kyara », `IDEES-A-EXPLORER.md`).
     *
     * Le jeu dit est le **premier**, celui qui a fait entrer la carte au
     * carnet : les suivants ne l'ont que revue. La date suit la langue de
     * l'interface (« 3 novembre 2026 », « 3. November 2026 »,
     * « November 3, 2026 »).
     *
     * `null` pour une carte sans date de capture : celle qu'on montre à qui
     * ne la possède pas, comme la Fierkelsmaart avant son impression.
     */
    fun provenance(context: Context, carte: CarteMot): String? {
        if (carte.premiereFois <= 0L) return null
        val langue = androidx.core.os.ConfigurationCompat
            .getLocales(context.resources.configuration)[0] ?: Locale.getDefault()
        val date = java.text.SimpleDateFormat(
            android.text.format.DateFormat.getBestDateTimePattern(langue, "dMMMMy"),
            langue
        ).format(java.util.Date(carte.premiereFois))
        return when (val jeu = carte.origine) {
            JeuCarte.ACCUEIL -> context.getString(R.string.carte_provenance_accueil, date)
            JeuCarte.CADEAU -> context.getString(R.string.carte_provenance_cadeau, date)
            JeuCarte.PAPIER -> context.getString(R.string.carte_provenance_papier, date)
            JeuCarte.AVENT -> context.getString(R.string.carte_provenance_avent, date)
            JeuCarte.MOT_DU_JOUR -> context.getString(R.string.carte_provenance_mot_du_jour, date)
            JeuCarte.SURPRISE -> context.getString(R.string.carte_provenance_surprise, date)
            JeuCarte.VOYAGE -> context.getString(R.string.carte_provenance_voyage, date)
            else -> context.getString(R.string.carte_provenance_jeu, date, jeu.libelle(context))
        }
    }

    fun contenu(context: Context, carte: CarteMot): ContenuCarte {
        // Un numéral n'a pas de fiche au dictionnaire : sa leçon est sa
        // décomposition, qui est exactement ce que Zuelwuert enseigne.
        carte.nombre?.let { valeur ->
            return avecLieu(context, carte, carte.forme, CartesPapier.corriger(ContenuCarte(
                carte = carte,
                rarete = Rarete.pourNombre(valeur),
                rang = null,
                glose = context.getString(R.string.carte_glose_nombre, valeur),
                autresFormes = emptyList(),
                exemple = ZuelenSpeller.decomposition(valeur)?.texte(context),
                // Un numéral n'est pas au classement — il n'est dans aucune
                // grille — mais son champ ne fait aucun doute : c'est une
                // mesure. Les cartes de Zuelwuert forment donc une famille de
                // couleur, au lieu du semis aléatoire qu'elles étaient.
                blason = Blasonnement(champ = Champ.TEMPS, nature = Nature.AUTRE, chiffres = valeur.toString()),
                plume = PreuveDeFrappe.aLaPlume(context, carte.forme)
            )))
        }
        val fiche = TranslationDictionary.fiche(context, carte.forme)
        val exemple = TranslationDictionary.exemplesTraduits(context, fiche).firstOrNull()
        return avecLieu(context, carte, fiche.mot, CartesPapier.corriger(CarteFierkelsmaart.corriger(context, CarteAccueil.corriger(context, ContenuCarte(
            carte = carte,
            rarete = Carnet.rarete(context, carte),
            rang = Carnet.rang(context, carte.forme),
            glose = fiche.glose,
            autresFormes = (listOf(fiche.mot) + fiche.formes)
                .distinct()
                .filter { it != carte.forme },
            exemple = exemple?.phrase,
            vedettesExemple = exemple?.vedettes.orEmpty(),
            // Le blason se lit sur le représentant, comme la glose : le joueur
            // a gagné « Männer », c'est le rangement de « Mann » qui vaut. La
            // fiche est déjà là, donc cela ne coûte pas une recherche de plus.
            blason = Armorial.pour(context, fiche.mot, carte.forme),
            traductionExemple = exemple?.traduction,
            categorie = TranslationDictionary.categorie(context, fiche.mot),
            plume = PreuveDeFrappe.aLaPlume(context, carte.forme),
            // « Lafen » et « lafen » sont le même mot : seule une autre
            // écriture fait une forme.
            base = fiche.mot.takeIf { it.isNotEmpty() && !it.equals(carte.forme, ignoreCase = true) }
        )))))
    }

    /** Ce que dit l'onglet du haut de la carte : voir [stade]. */
    /**
     * Le numéro de la carte sur le total du carnet, « 005/213 » : idée 6 de
     * `IDEES-CARTES.md`, le « 019/103 » des jeux de cartes. Le carnet n'a pas
     * d'édition fermée, le total est donc celui des cartes trouvées et grandit
     * avec elles (propriétaire, 2026-12-24). La carte imprimée a le sien, le
     * total de sa boîte ([ImpressionCarte.numeroEdition]). Une carte qui n'est
     * pas au carnet (un aperçu, une carte de base pas encore trouvée) garde
     * son numéro seul.
     */
    private fun serie(context: Context, c: ContenuCarte, impression: Boolean): String = if (impression) {
        ImpressionCarte.numeroEdition(c.carte.forme, c.carte.nombre, CartesPapier.ensembles(context))
            ?.let { "${ImpressionCarte.JEU} · " + context.getString(R.string.carte_serie, ImpressionCarte.numeroImprime(it)) }
            ?: ImpressionCarte.JEU
    } else context.getString(R.string.carte_serie, numero(context, c.carte))

    fun numero(context: Context, carte: CarteMot): String {
        val n = "%03d".format(Locale.ROOT, carte.numero)
        val total = Carnet.taille(context)
        return if (carte.numero in 1..total) "$n/" + "%03d".format(Locale.ROOT, total) else n
    }

    /**
     * Le crédit du décor, idée 5 de `IDEES-CARTES.md` : le lieu du paysage
     * (« Veianen »), et l'auteur de la silhouette quand elle vient d'une
     * banque d'images ([MeublesDomaine.AUTEURS]). Rien pour l'auteur des
     * chiffres d'un nombre, du porcelet du Fierkelsmaart, des huit meubles
     * dessinés ici, ni du tracé du mot quand il n'a pas de meuble : ils sont
     * de l'appli. Dans la fiche, pas sur la carte, dont le pied est plein
     * (propriétaire, 2026-12-24).
     */
    fun creditDecor(context: Context, c: ContenuCarte): String {
        val decor = context.getString(R.string.fiche_credit_decor, Lieu.de(c.blason).nom)
        val auteur = c.blason.meuble
            ?.takeIf { c.blason.chiffres == null && !CarteFierkelsmaart.est(c.carte.forme) }
            ?.let { MeublesDomaine.AUTEURS[it] }
            ?: return decor
        return decor + " · " + context.getString(R.string.fiche_credit_silhouette, auteur.first, auteur.second)
    }

    enum class Stade { MOT, FORME }

    /**
     * Le mot de base ou une de ses formes : l'onglet du haut de la carte
     * (idée 1 de `IDEES-CARTES.md`). Les cartes à collectionner le disent par
     * « Base » et « Niveau 1 », et c'est ce qui fait comprendre sans lire la
     * règle qu'une autre carte est à trouver : ici, la famille du mot.
     *
     * `null` pour un nombre, qui n'a pas de famille au dictionnaire, et pour
     * la Fierkelsmaart, qui n'est pas un mot du dictionnaire.
     */
    fun stade(c: ContenuCarte): Stade? = when {
        c.carte.nombre != null || CarteFierkelsmaart.est(c.carte.forme) -> null
        c.base != null -> Stade.FORME
        else -> Stade.MOT
    }

    /**
     * Le lieu de la carte, s'il ne lui est pas imposé (le Breedewee des
     * cartes imprimées) : le premier de son champ pour une carte gagnée
     * avant la deuxième vague de lieux, le tirage de la 39.0.0 pour une carte
     * gagnée avant la grille de 9 × 3, sinon celui que son [mot] tire parmi
     * les trois lieux du champ (voir [Lieu.pour], [Carnet.basculeDesLieux]).
     */
    private fun avecLieu(context: Context, carte: CarteMot, mot: String, c: ContenuCarte): ContenuCarte {
        if (c.blason.lieu != null) return c
        val lieu = when {
            carte.premiereFois < Carnet.basculeDesLieux(context) -> Lieu.de(c.blason.champ)
            carte.premiereFois < Carnet.basculeDeLaGrille(context) -> Lieu.pour39(c.blason.champ, mot, c.rarete)
            else -> Lieu.pour(c.blason.champ, mot, c.rarete)
        }
        return c.copy(blason = c.blason.copy(lieu = lieu))
    }

    /**
     * La vignette de la grille du carnet : le cadre, l'illustration, le mot.
     *
     * Elle ne porte **pas** le texte de la carte ouverte, et c'est délibéré :
     * à 160 dp, un panneau de glose, une phrase et une ligne de série
     * deviendraient six lignes de quatre pixels que personne ne lit, tout en
     * écrasant l'ornement qui, lui, se lit encore très bien à cette taille.
     * Une très rare se reconnaît à sa dorure, pas à une pastille.
     *
     * Ce qui reste, c'est le strict nécessaire pour choisir quelle carte
     * ouvrir : le mot, son sens en une ligne coupée, et le ou les jeux qui
     * l'ont donnée. La barre de Leitner est peinte sur le cadre.
     */
    fun vignette(context: Context, c: ContenuCarte, cote: Int): View {
        val carte = CarteOrnee(
            context, c.carte.forme, c.rarete, vignette = true, blason = c.blason,
            souvenir = Souvenir.de(c.carte.premiereFois)
        )
            .avecBoite(c.carte.boite)
            .avecPlume(c.plume)
            .avecBrillant(c.carte.brillant)

        carte.posee(
            ligne(context, c.carte.forme, taille = 18f, couleur = ENCRE, gras = true),
            Ornement.NOM_VIGNETTE
        )

        // L'emoji du jeu plutôt que son nom : à cette taille, un nom de jeu
        // prendrait toute la ligne et chasserait le sens, qui est ce que la
        // carte apprend.
        val provenance = c.carte.jeux.joinToString("") { it.emoji }
        carte.posee(
            ligne(
                context,
                "$provenance ${c.glose.ifEmpty { "—" }}",
                taille = 11.5f, couleur = ENCRE_DOUCE, gras = false
            ),
            Ornement.GLOSE_VIGNETTE
        )
        return carte
    }

    /**
     * La carte entière, telle qu'on la regarde quand on l'a choisie.
     *
     * L'ordre est celui d'une carte de collection, et chaque case dit une
     * chose que le carnet connaissait déjà :
     *
     * - la **gemme de coût**, c'est la longueur du mot — le seul chiffre qui
     *   mesure un effort réel ;
     * - la **pastille de nature**, sous la plaque, dit ce qu'est le mot. Elle
     *   nommait « Substantif · Wuertsich » d'un seul trait avec la provenance,
     *   et le point médian laissait deviner lequel des deux mots disait quoi.
     *   Le libellé est celui du LOD — « Nom féminin », « Verbe », genre
     *   compris — et retombe sur [Blasonnement.nature] pour les mots qu'il
     *   ignore, puis sur « Mot », plutôt que de rester vide ;
     * - le **médaillon de provenance**, entre les écus, dit la partie qui a
     *   donné la carte : l'emblème du jeu sur un émail de sa couleur, « gagné
     *   à » et son nom en légende. C'est une mention d'inventaire, comme le
     *   numéro de la ligne juste dessous. Il est tracé par la carte
     *   elle-même (voir [Ornement.dessinerMedaillon]), pas posé comme une vue.
     *   Le corps de l'étiquette de nature s'ajuste : voir [corpsDeLEtiquette] ;
     * - les deux **écus** comptent les rencontres et la boîte de révision ;
     * - la **ligne de série** situe la carte dans la collection : son numéro
     *   d'entrée et le rang de fréquence qui a décidé de sa rareté. Le jour
     *   de la capture n'y est plus : il ne se lit que par sa saison, au
     *   poinçon gravé juste après le numéro (voir [Ornement.dessinerSaison]).
     */
    /**
     * Calcule sur le fil appelant, un fil de fond, ce que la carte complète
     * de [c] calculerait à sa première image : son métal, ses rayons et son
     * paysage, à la largeur [largeurPx]. Le lecteur s'en sert pour les deux
     * cartes voisines, si bien qu'on feuillette sans attendre.
     *
     * Le paysage est celui que le lecteur montrera : en plans de théâtre
     * ([CarteOrnee.avecAmbiance]), sauf animations coupées. Jusqu'au
     * 2026-11-02 c'était le lieu à plat, que la carte ouverte ne montre pas :
     * la voisine recalculait ses plans au glissé.
     */
    fun preparer(context: Context, c: ContenuCarte, largeurPx: Int) {
        if (largeurPx <= 0) return
        Ornement.metal(context, c.rarete, largeurPx, vignette = false)
        Ornement.rayons(c.rarete, largeurPx, vignette = false)
        Motif(c.carte.forme, c.rarete, Ornement.FENETRE, c.blason, Souvenir.de(c.carte.premiereFois))
            .apply {
                profondeur = !Pochette.animationsReduites(context)
                cortegeVivant = profondeur
            }
            .rendreIci(largeurPx / Ornement.LARGEUR)
        // En dernier : la carte s'ouvre sans lui s'il le faut.
        FondDuLieu.image(
            Lieu.de(c.blason), c.blason.champ, c.rarete, Ornement.teinteDe(c.carte.forme, c.blason.champ), largeurPx
        )
    }

    /**
     * Demande le paysage de la vignette de [c], au côté [cote] : voir
     * `CarnetFragment.chargerEnFond`. [pret] est appelé quand il est en cache.
     */
    fun preparerVignette(c: ContenuCarte, cote: Int, pret: () -> Unit) {
        Motif(c.carte.forme, c.rarete, Ornement.FENETRE_VIGNETTE, c.blason, Souvenir.de(c.carte.premiereFois))
            .demanderLieu(cote / Ornement.LARGEUR, pret)
    }

    /**
     * [impression] : la carte du jeu de cartes imprimé (voir [ImpressionCarte]).
     * Elle garde tout le dessin de l'appli et perd ce qui n'a de sens que dans
     * un carnet : le médaillon de provenance, la saison, le sceau, la plume, le
     * numéro d'entrée. Ses écus disent le coût et le type, qui servent au jeu.
     * Elle perd aussi l'onglet de stade, la ligne « Forme de » et le médaillon
     * de la carte de base : ils racontent la collection, pas la partie.
     *
     * [surBase] : ouvrir la carte du mot de base quand on touche son
     * médaillon. `null` là où la carte n'est qu'une image (pochette, partage) :
     * le médaillon se lit sans s'ouvrir.
     */
    fun complete(
        context: Context, c: ContenuCarte, impression: Boolean = false,
        surBase: ((CarteMot) -> Unit)? = null
    ): View {
        val jeu = c.carte.origine
        val metal = Ornement.metal(c.rarete)
        val souvenir = if (impression) null else Souvenir.de(c.carte.premiereFois)
        val carte = CarteOrnee(
            context, c.carte.forme, c.rarete, vignette = false, blason = c.blason,
            jeu = if (impression) null else jeu,
            // Un numéral n'a pas de rang : son palier lit l'orthographe.
            intensite = if (c.carte.nombre != null) Rarete.intensitePourPalier(c.rarete)
            else Rarete.intensitePourRang(c.rang),
            souvenir = souvenir
        ).avecBoite(if (impression) 0 else c.carte.boite) // pour le sceau d'une carte apprise
            .avecPlume(c.plume && !impression)
            .avecBrillant(c.carte.brillant && !impression)
        if (impression) {
            carte.ecus = context.getString(R.string.carte_ecu_cout) to context.getString(R.string.carte_ecu_type)
            carte.paquetImprime = ImpressionCarte.paquet(
                c.carte.forme, c.carte.nombre, CartesPapier.ensembles(context), CartesPapier.paquets(context)
            )
        }

        carte.posee(
            ligne(context, "${c.carte.forme.length}", taille = 25f, couleur = Color.WHITE, gras = true),
            Ornement.GEMME
        )

        // Le mot de base ou une de ses formes (idée 1 de `IDEES-CARTES.md`).
        val stade = if (impression) null else stade(c)
        val base = if (stade == CarteCarnet.Stade.FORME) c.base else null
        val carteDeBase = base?.let { Carnet.carte(context, it) }
        carte.avecStade(
            // Rien pour un mot de base : « MOT » redisait la pastille de nature
            // (propriétaire, 2026-12-28). Seule la forme annonce une autre carte.
            if (stade == CarteCarnet.Stade.FORME) context.getString(R.string.carte_stade_forme) else null,
            base?.let { b ->
                // La vignette du médaillon est celle de la carte de base : son
                // palier, son lieu et sa saison si le joueur l'a ; sinon celle
                // qu'elle aurait, en gris.
                val vue = contenu(context, carteDeBase ?: CarteMot(b, 0L, 0, 0))
                CarteOrnee.Base(
                    vue.carte.forme, carteDeBase != null, vue.rarete, vue.blason,
                    carteDeBase?.let { Souvenir.de(it.premiereFois) }
                )
            }
        )
        if (base != null) carte.posee(
            View(context).apply {
                contentDescription = context.getString(
                    if (carteDeBase != null) R.string.carte_base_ouvrir else R.string.carte_base_absente,
                    carteDeBase?.forme ?: base
                )
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
                if (carteDeBase != null && surBase != null) {
                    isClickable = true
                    setOnClickListener {
                        Sensations.jouer(it, Sensations.Geste.FEUILLETAGE)
                        surBase(carteDeBase)
                    }
                }
            },
            Ornement.MEDAILLON_BASE
        )
        // Le nom prend toute la plaque, sans rattrapage : elle est centrée sur
        // l'axe de la carte, comme la clef de voûte, l'agrafe et le joyau de
        // rareté. C'est le décalage de 19 unités de l'ancienne plaque du haut
        // qui demandait un emplacement calculé.
        // La police monte avec la rareté, comme la matière de la plaque : voir
        // [PolicesCarnet].
        // Gravé dans la plaque, pas imprimé dessus : voir [MotGrave].
        // Une forme dit de quel mot elle vient, sous son nom, dans la plaque :
        // le nom remonte de 5 unités et perd 8 % de corps pour lui laisser la
        // bande du bas, entre les rivets. Les jambages d'un « g » s'arrêtent
        // ainsi 5 unités au-dessus des capitales de la ligne.
        val plaque = Ornement.PLAQUE
        carte.posee(
            MotGrave(context, c.carte.forme, Ornement.support(c.rarete)).apply {
                setTypeface(PolicesCarnet.pour(context, c.rarete), Typeface.NORMAL)
                tag = floatArrayOf(21f * PolicesCarnet.echelle(c.rarete) * (if (base != null) 0.92f else 1f), 0f)
            },
            if (base != null) RectF(plaque.left, plaque.top - 2f, plaque.right, plaque.bottom - 10f) else plaque
        )
        if (base != null) carte.posee(
            ligne(context, "", taille = 8f, couleur = ENCRE_DOUCE, gras = false).apply {
                val texte = context.getString(R.string.carte_forme_de, base)
                val ou = texte.lastIndexOf(base)
                text = android.text.SpannableString(texte).apply {
                    // « Forme de : » en italique, le mot de base droit et gras.
                    if (ou < 0) setSpan(android.text.style.StyleSpan(Typeface.ITALIC), 0, texte.length, 0)
                    else {
                        if (ou > 0) setSpan(android.text.style.StyleSpan(Typeface.ITALIC), 0, ou, 0)
                        setSpan(android.text.style.StyleSpan(Typeface.BOLD), ou, ou + base.length, 0)
                        if (ou + base.length < texte.length) {
                            setSpan(android.text.style.StyleSpan(Typeface.ITALIC), ou + base.length, texte.length, 0)
                        }
                    }
                }
            },
            RectF(plaque.left + 30f, plaque.bottom - 13f, plaque.right - 30f, plaque.bottom - 1.5f)
        )

        // La catégorie du LOD d'abord : c'est lui qui porte le genre, que le
        // carnet ne pouvait pas deviner. Un mot qu'il ignore (« RTL »,
        // « Bettel ») retombe sur [Blasonnement.nature], qui connaît la
        // majuscule du substantif et la finale du verbe — « gesicht » était un
        // mot sans nature, c'est un verbe —, et « Mot » ferme la liste plutôt
        // que de laisser une pastille vide.
        val categorie = when {
            c.carte.nombre != null -> R.string.cat_nombre
            c.categorie != null -> c.categorie
            c.blason.nature == Nature.NOM -> R.string.cat_nom
            c.blason.nature == Nature.VERBE -> R.string.cat_verbe
            else -> R.string.cat_mot
        }
        val nature = context.getString(abrege(categorie))
        val vueNature = ligne(context, nature, TYPE_CORPS, ENCRE, gras = true)
        vueNature.tag = floatArrayOf(corpsDeLEtiquette(vueNature), 0f)
        carte.posee(vueNature, Ornement.NATURE_TEXTE)
        // La provenance n'est pas une vue : c'est le médaillon, tracé par la
        // carte elle-même à partir du jeu. Une vue vide le double pour les
        // lecteurs d'écran, qui ne lisent pas une légende dessinée.
        if (!impression) carte.posee(
            View(context).apply {
                contentDescription = context.getString(R.string.carte_gagne_a, jeu.libelle(context))
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            },
            Ornement.PROVENANCE
        )
        // Le brillant est tracé sur toute la carte : une vue vide le dit.
        if (c.carte.brillant && !impression) carte.posee(
            View(context).apply {
                contentDescription = context.getString(R.string.carte_brillante)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            },
            Ornement.GEMME
        )
        // Le poinçon de saison est gravé, lui aussi : une vue vide le dit. Il
        // suit le numéro de série, posé plus bas : voir [Ornement.poinconApres].
        val serie = serie(context, c, impression)
        carte.poinconX = Ornement.poinconApres(
            // Mesuré à cent et ramené à 7,5 : à sept pixels et demi, la
            // police arrondit ses avances et la mesure sort trop courte.
            Ornement.serieG(c.rarete).left + Paint().apply {
                textSize = 100f
                typeface = Typeface.DEFAULT_BOLD
            }.measureText(serie) * 0.075f
        )
        souvenir?.let {
            carte.posee(
                View(context).apply {
                    contentDescription = context.getString(R.string.carte_saison, it.nom)
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
                },
                Ornement.saison(c.rarete, carte.poinconX)
            )
        }

        // Les écus mordent sur le bas du panneau (375 contre 378) : le texte
        // s'arrête au-dessus, sinon sa dernière ligne passe sous « VUES ».
        carte.posee(
            panneau(context, c, if (impression) ImpressionCarte.pouvoir(context, c) else null),
            RectF(
                Ornement.PANNEAU_TEXTE.left, Ornement.PANNEAU_TEXTE.top,
                Ornement.PANNEAU_TEXTE.right, Ornement.ECU_G.top - 3f
            )
        )

        if (impression) {
            // Le coût et le type en émaux sertis, de même hauteur (voir
            // [PictoCout], [PictoType]) : en texte brun, à 15 unités, ils se
            // lisaient mais restaient plats sur l'or ciselé, et le rond du
            // coût était deux fois plus petit que le triangle du type.
            val cout = ImpressionCarte.cout(c)
            carte.posee(
                PictoCout(context, cout, metal.trait).apply {
                    contentDescription = context.getString(R.string.carte_ecu_cout) + " $cout"
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
                },
                Ornement.ECU_G_IMPRIME_TEXTE
            )
            // Le type en pictogramme (voir [PictoType]) ; seul « Mot », qui
            // n'a pas de rôle au jeu, reste écrit.
            val type = ImpressionCarte.type(categorie)
            val picto = PictoType.pour(type)
            val texteType = context.getString(type).uppercase(Locale.getDefault())
            carte.posee(
                if (picto != null) PictoType(context, picto, metal.trait).apply {
                    contentDescription = context.getString(type)
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
                } else ligne(context, texteType, taille = tailleEcu(texteType, 15f), couleur = metal.trait, gras = true),
                Ornement.ECU_D_IMPRIME_TEXTE
            )
            // L'index du coin, sous la Force : le type et le coût en petit, là
            // où ils restent visibles quand la carte est tenue en éventail
            // (voir [IndexJeu]). Les lecteurs d'écran ont déjà les écus.
            carte.posee(
                IndexJeu(context, picto, cout, metal, c.rarete.ordinal).apply {
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                },
                IndexJeu.CADRE
            )
        } else {
            // VUES gravé, NIVEAU en jauge des six casiers (voir [JaugeNiveau]).
            carte.posee(ChiffreGrave(context, "${c.carte.rencontres}", metal), Ornement.ECU_G_TEXTE)
            val niveau = if (c.carte.acquise) JaugeNiveau.CASES else c.carte.boite
            carte.posee(
                JaugeNiveau(context, niveau, metal.trait).apply {
                    contentDescription = context.getString(R.string.carte_ecu_niveau) + " $niveau / ${JaugeNiveau.CASES}"
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
                },
                Ornement.ECU_D_TEXTE
            )
        }

        // Le corps de 7,5 est imposé par la bande, qui vit maintenant dans la
        // marge : voir [Ornement.SERIE_G]. C'est celui des libellés d'écu.
        // Le jeu n'y figure plus : le médaillon le dit déjà, par son emblème
        // et son nom. La date non plus : c'est une donnée technique, la carte
        // n'en montre que la saison, sur son cachet (propriétaire, 2026-10-11).
        // Sur papier, le numéro est celui de la carte dans sa boîte, avec le
        // total de la boîte ([ImpressionCarte.numeroEdition]) :
        // « Wuertduell · n° 008/052 ». Une carte hors collection ne porte que
        // le nom du jeu.
        carte.posee(
            ligne(context, serie, taille = 7.5f, couleur = metal.trait, gras = true, ou = Gravity.START),
            Ornement.serieG(c.rarete)
        )
        // Le palier en toutes lettres avant le rang : « 9769ᵉ » seul ne disait
        // pas ce qu'il valait, et la rareté ne se lisait qu'au code des
        // bordures et des heures.
        // L'ultra rare n'a pas de rang qui vaille : le mot a été ajouté à la
        // main au dictionnaire. Elle montre son édition à la place.
        val rang = if (CarteFierkelsmaart.est(c.carte.forme)) CarteFierkelsmaart.EDITION
            else c.rang?.let { context.getString(R.string.carte_rang, it + 1) }
            ?: context.getString(R.string.carte_hors_corpus)
        val palier = if (CarteFierkelsmaart.est(c.carte.forme)) context.getString(R.string.rarete_ultra_rare)
            else context.getString(c.rarete.libelle)
        // Sur papier, la rareté se dit en étoiles, de ★ (commun) à ★★★★ (très
        // rare), ★★★★★ pour l'ultra rare : ● ◆ ★ ✦ ne se comprennent que si
        // on les a appris, alors qu'un enfant de 6 ans sait qu'avec plus
        // d'étoiles, c'est plus rare (propriétaire, 2026-10-27).
        // La rareté est une jauge de cinq étoiles calée à droite
        // ([EtoilesRarete]), le mot du palier juste avant : les symboles
        // ● ◆ ★ ✦ ne se comprenaient pas sans les avoir appris (propriétaire,
        // 2026-10-27, d'abord sur la carte imprimée). L'appli garde le rang
        // après le palier. Pas sur papier : il ne dit rien à un enfant, et il
        // vient des fréquences d'un corpus sous licence non commerciale, dont
        // le jeu vendu ne doit pas dépendre (skill imprimeur). L'ultra rare
        // garde son édition.
        val ultra = CarteFierkelsmaart.est(c.carte.forme)
        val bande = Ornement.serieD(c.rarete)
        val jauge = RectF(bande.right - EtoilesRarete.PLACES * EtoilesRarete.PAS, bande.top, bande.right, bande.bottom)
        carte.posee(
            EtoilesRarete(context, if (ultra) 5 else c.rarete.ordinal + 1, metal.trait).apply {
                contentDescription = palier
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            },
            jauge
        )
        carte.posee(
            ligne(
                context,
                if (ultra || !impression) "$palier · $rang" else palier,
                taille = 7.5f, couleur = metal.trait, gras = true, ou = Gravity.END
            ),
            RectF(bande.left, bande.top, jauge.left - 2.5f, bande.bottom)
        )
        return carte
    }

    /**
     * Les trois genres composés, à la longueur d'une capsule.
     *
     * « Nom masculin ou féminin » demande 145 unités là où la pastille en
     * offre 77 : même descendu au plancher, le libellé y serait coupé. Aucune
     * autre des dix-huit catégories du LOD n'en approche.
     */
    @StringRes
    private fun abrege(@StringRes nature: Int): Int = TranslationDictionary.categorieCourte(nature)

    /**
     * Le corps de l'étiquette de nature : onze, et moins si elle déborde.
     *
     * Elle avait une sœur, « gagné à Kräizwuert », avec qui elle partageait
     * son corps pour ne pas se lire comme une erreur de mise en page ; la
     * provenance est passée en légende de médaillon et le corps n'a plus à
     * s'accorder avec personne. Il descend encore en marge de sûreté (92
     * unités pour « Nom masculin », qui en demande 80), et le plancher
     * garantit qu'un libellé du LOD plus long ne rendra pas la ligne
     * illisible ; les trois plus longs sont abrégés en amont, par [abrege].
     */
    private fun corpsDeLEtiquette(vue: TextView): Float {
        // Le pinceau de la vue elle-même, et non un neuf : les tailles sont
        // en unités de carte, donc la largeur mesurée l'est aussi.
        val large = android.text.TextPaint(vue.paint)
            .apply { textSize = TYPE_CORPS }
            .measureText(vue.text.toString())
        val boite = Ornement.NATURE_TEXTE.width()
        val corps = if (large > boite) TYPE_CORPS * boite / large else TYPE_CORPS
        return corps.coerceAtLeast(TYPE_CORPS_MIN)
    }

    /**
     * La taille d'un texte d'écu imprimé, en unités de carte : [max], ou moins
     * si le texte ne tient pas dans [Ornement.ECU_IMPRIME_LARGEUR_TEXTE]
     * (« SUBSTANTIV », « ADJECTIF »). Mesurée dans la police grasse du
     * `TextView`, symboles de secours compris, à 100 unités pour ne pas
     * dépendre de l'arrondi des petites tailles.
     */
    private fun tailleEcu(texte: String, max: Float): Float {
        val largeur = Paint().apply { typeface = Typeface.DEFAULT_BOLD; textSize = 100f }
            .measureText(texte) * max / 100f
        return if (largeur <= Ornement.ECU_IMPRIME_LARGEUR_TEXTE) max
        else max * Ornement.ECU_IMPRIME_LARGEUR_TEXTE / largeur
    }

    /**
     * Le panneau de texte : le sens, la phrase du LOD, la famille.
     *
     * C'est la boîte de texte d'une carte à jouer, et c'est le cœur de
     * celle-ci : sur une carte de jeu ce cadre dit ce que la carte *fait*, ici
     * il dit ce que le mot *veut dire*. Les trois lignes se coupent plutôt que
     * de déborder — la carte a une taille fixe, et une glose à rallonge ne
     * peut pas pousser les écus hors du cadre.
     */
    private fun panneau(context: Context, c: ContenuCarte, pouvoir: String? = null): View =
        PanneauTexte(context).apply {
            orientation = LinearLayout.VERTICAL
            // Un texte court se centre plutôt que de laisser une bande vide en bas.
            gravity = Gravity.CENTER_VERTICAL

            // La traduction de la phrase n'existe que si le ZLS l'a publiée ;
            // sinon rien ne la remplace, pas même une mention.
            val traduction = c.traductionExemple?.takeIf { c.exemple != null }

            // Le panneau a une hauteur fixe, déjà remplie par la glose sur deux
            // lignes, la phrase et la famille. Quand la traduction s'ajoute, la
            // glose se contente d'une ligne et la famille cède sa place : la
            // phrase traduite dit le sens mieux qu'une seconde ligne de glose,
            // et la famille reste lisible dans la fiche du Wierderbuch.
            addView(bloc(context, c.glose.ifEmpty { context.getString(R.string.carte_sens_inconnu) }, 15f, ENCRE, 0f).apply {
                setTypeface(null, Typeface.BOLD)
                maxLines = if (traduction != null || pouvoir != null) 1 else 2
            })

            // Une carte spéciale du jeu imprimé : son pouvoir vient sous le
            // sens, avant la phrase. Le texte de règle d'abord, le texte
            // d'ambiance ensuite, comme sur toute carte de jeu ; et si le
            // panneau déborde, c'est la phrase qui tombe, pas le pouvoir.
            // 14 unités, 7,6 pt sur la carte de 84 mm : à 9,5 (5 pt), un
            // enfant ne le lisait pas.
            if (pouvoir != null) addView(bloc(context, pouvoir, 14f, ENCRE, 3f).apply { maxLines = 2 })

            c.exemple?.let { phrase ->
                // La décomposition d'un numéral est une explication, pas une
                // citation : elle ne prend pas les guillemets. Espaces
                // insécables à l'intérieur, sinon le « » » fermant part seul
                // à la ligne.
                val texte = if (c.carte.nombre != null) phrase else context.getString(R.string.citation, phrase)
                // Le mot de la carte en gras dans sa phrase : c'est lui qu'on
                // vient voir à l'œuvre, et sur la carte imprimée un enfant le
                // retrouve sans relire la ligne. Toute la famille est mise en
                // gras, pas la seule forme affichée — voir [TranslationDictionary.enGras].
                val illustree = TranslationDictionary.enGras(
                    texte, c.exemple, c.vedettesExemple, c.autresFormes + c.carte.forme)
                addView(bloc(context, illustree, 12f, ENCRE_DOUCE, 2f).apply {
                    setTypeface(null, Typeface.ITALIC)
                    maxLines = 2
                })
            }

            if (pouvoir != null) {
                // Le pouvoir est déjà posé, sous le sens : il prend la place
                // de la traduction et de la famille.
            } else if (traduction != null) {
                // Trois unités d'air : collée à la phrase, la traduction se
                // lisait comme sa troisième ligne.
                //
                // Le mot français ressort comme le luxembourgeois au-dessus,
                // quand la traduction l'emploie — voir
                // [TranslationDictionary.glosEnGras] pour ce « quand ».
                val dite = TranslationDictionary.glosEnGras(traduction, c.glose)
                addView(bloc(context, dite, 9f, ENCRE_PALE, 3f).apply { maxLines = 2 })
            } else if (c.autresFormes.isNotEmpty()) {
                addView(
                    bloc(
                        context,
                        context.getString(R.string.carte_meme_famille, c.autresFormes.take(6).joinToString(", ")),
                        10.5f, ENCRE_PALE, 3f
                    ).apply { maxLines = 1 }
                )
            }
        }

    /**
     * Une ligne posée dans une case : centrée, sur une seule ligne, coupée.
     *
     * La taille est exprimée **en unités de carte** et voyage dans le `tag` ;
     * c'est [CarteOrnee] qui la convertit en pixels une fois qu'il connaît sa
     * largeur réelle. Sans ça, la même carte serait illisible en vignette ou
     * ridicule en grand.
     */
    private fun ligne(
        context: Context,
        contenu: String,
        taille: Float,
        couleur: Int,
        gras: Boolean,
        ou: Int = Gravity.CENTER
    ): TextView = TextView(context).apply {
        text = contenu
        setTextColor(couleur)
        if (gras) setTypeface(null, Typeface.BOLD)
        gravity = ou or Gravity.CENTER_VERTICAL
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        includeFontPadding = false
        tag = floatArrayOf(taille, 0f)
    }

    /**
     * Le panneau retire ses dernières lignes quand elles ne tiennent pas.
     *
     * Un `LinearLayout` écrase le dernier enfant dans la place restante, qui
     * se retrouve coupé à mi-hauteur. La hauteur réelle d'une ligne dépend de
     * la police du téléphone : mieux vaut perdre la famille (ou la traduction)
     * entière qu'en montrer une demi-ligne.
     */
    private class PanneauTexte(context: Context) : LinearLayout(context) {
        override fun onMeasure(largeurSpec: Int, hauteurSpec: Int) {
            val plafond = MeasureSpec.getSize(hauteurSpec)
            val largeur = MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(largeurSpec), MeasureSpec.EXACTLY)
            val libre = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
            var total = 0
            var deborde = false
            for (i in 0 until childCount) {
                val vue = getChildAt(i)
                if (vue.visibility == GONE) continue
                vue.measure(largeur, libre)
                if (deborde || (i > 0 && total + vue.measuredHeight > plafond)) {
                    deborde = true
                    vue.visibility = GONE
                } else {
                    total += vue.measuredHeight
                }
            }
            super.onMeasure(largeurSpec, hauteurSpec)
        }
    }

    /** Une ligne du panneau de texte : elle, a le droit de revenir à la ligne. */
    private fun bloc(
        context: Context,
        contenu: CharSequence,
        taille: Float,
        couleur: Int,
        margeHaute: Float
    ): TextView = TextView(context).apply {
        text = contenu
        setTextColor(couleur)
        setLineSpacing(0f, 1.12f)
        ellipsize = TextUtils.TruncateAt.END
        includeFontPadding = false
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        tag = floatArrayOf(taille, margeHaute)
    }
}
