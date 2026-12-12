package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.util.Log
import androidx.annotation.StringRes
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.zuelen.ZuelenSpeller
import org.json.JSONObject

/**
 * Les séries du carnet : des pages d'album **finies**, à emplacements vides.
 *
 * C'est ce qui manquait à la collection : on accumulait sans jamais rien
 * terminer, et une collection sans emplacement vide n'a pas de « encore
 * trois ». Voir `GAMIFICATION-CARNET.md` à la racine du dépôt.
 *
 * Sept séries, toutes connues d'avance et **prouvées complétables** :
 *
 * - [NOMBRES] : les cent un nombres de 0 à 100, ceux que Zuelwuert sait
 *   écrire (de 35.0.0 à 36.x, seulement les dix-huit produits composés des
 *   tables). Les 29 nombres simples ne sortent qu'en Facile. `SeriesTest`
 *   rejoue des manches pour le vérifier ;
 * - [ENLUMINURES] : les dessins dont un mot sort d'un jeu dans les quatre
 *   langues de glose, lus dans `luxemburgish_series.json`
 *   (`Dictionnaires/generate_series.py`, qui fait la preuve) ;
 * - [JEUX] : une carte de chacun des sept jeux ;
 * - [PAYSAGES] : chaque lieu des cartes à chacune de ses heures, en grille
 *   de 9 × 3 : trois lieux par champ (et pour la ville des mots sans champ),
 *   le premier aux quatre raretés, les deux autres sans la nuit (voir
 *   [Lieu.pour]), 90 cases. Les grilles de Wuertplaz suffisent à la
 *   remplir dans les quatre langues de glose : `SeriesPaysagesAssetTest`
 *   compte, case par case, les mots qui y mènent ;
 * - [ESSENTIELS] : le vocabulaire de base, une page par thème (voir
 *   [Essentiels]). Les jeux font passer devant les mots qui y manquent, et
 *   `EssentielsAssetTest` vérifie que chacun a un jeu qui le donne ;
 * - [NIVEAU_A1] et [NIVEAU_A2] : le vocabulaire des manuels A1 et A2 de
 *   l'INLL, tel que le LOD le marque, en pages comme les essentiels
 *   (`NiveauxAssetTest`).
 *
 * Deux règles, qui valent pour toutes :
 *
 * - **Une série compte des emplacements, pas des cartes.** Le dessin du
 *   téléphone est porté par `Handy`, `Telefon` et `Smartphone` : gagner l'un
 *   remplit l'emplacement, les deux autres n'en ouvrent pas de nouveaux.
 * - **Un emplacement vide est un indice, jamais la réponse** : le nombre en
 *   chiffres, la silhouette du dessin, l'emblème du jeu, le lieu en grisé, le
 *   sens d'un essentiel. Jamais le mot.
 *
 * Le calcul ([avancement]) n'a pas de `Context`, pour être testé sur la JVM
 * comme [Widderhuelen].
 */
enum class Serie(val id: String, @StringRes val titre: Int) {
    /**
     * `nombres_101` et non plus `nombres` : la série a grandi de 18 à 101
     * emplacements après la 36.x, et un joueur qui avait fini les dix-huit porte
     * déjà `nombres` dans ses séries fêtées. Garder l'identifiant lui volerait
     * la fête des cent un.
     */
    /**
     * En tête : c'est la page la plus visuelle du carnet, et la seule dont
     * chaque case vide montre déjà un morceau de l'image.
     */
    PAYSAGES("paysages", R.string.serie_paysages),

    /**
     * Le vocabulaire de base, une page par thème : voir [Essentiels]. Juste
     * après les paysages, parce que c'est la page qu'un débutant doit trouver.
     */
    ESSENTIELS("essentiels", R.string.serie_essentiels),

    /** Le vocabulaire du niveau A1, en pages : voir [Essentiels.niveau]. */
    NIVEAU_A1("niveau_a1", R.string.serie_niveau_a1),

    /** Le vocabulaire du niveau A2, juste après le A1 : voir [Essentiels.niveau]. */
    NIVEAU_A2("niveau_a2", R.string.serie_niveau_a2),
    NOMBRES("nombres_101", R.string.serie_nombres),
    ENLUMINURES("enluminures", R.string.serie_enluminures),
    JEUX("jeux", R.string.serie_jeux);

    /** Une série en plusieurs pages, une par thème, lues dans [Essentiels.pages]. */
    val parPages: Boolean get() = this == ESSENTIELS || this == NIVEAU_A1 || this == NIVEAU_A2

    /** Le titre de la fête d'une page : « Les essentiels · %s ». */
    @get:StringRes
    val titrePage: Int get() = when (this) {
        NIVEAU_A1 -> R.string.serie_niveau_a1_theme
        NIVEAU_A2 -> R.string.serie_niveau_a2_theme
        else -> R.string.serie_essentiels_theme
    }
}

/**
 * Un emplacement de série. [cle] est la valeur du numéral, le nom du dessin ou
 * l'identifiant du jeu ; [cartes] celles qui le remplissent, dans l'ordre de
 * capture, vide tant qu'il attend.
 */
data class Emplacement<C>(val cle: String, val cartes: List<C>) {
    val rempli: Boolean get() = cartes.isNotEmpty()
}

data class Avancement<C>(
    val serie: Serie,
    val emplacements: List<Emplacement<C>>,
    /** Le thème d'une page (essentiels, niveau) ; `null` pour les autres séries. */
    val theme: Essentiels.Theme? = null
) {
    val remplis: Int get() = emplacements.count { it.rempli }
    val total: Int get() = emplacements.size
    val complete: Boolean get() = total > 0 && remplis == total

    /** Le titre de la page : le thème pour les essentiels, le nom de la série sinon. */
    fun titre(context: Context): String =
        theme?.titre(Essentiels.langue(context)) ?: context.getString(serie.titre)

    /** Le titre complet, pour la fête : « Les essentiels · Famille ». */
    fun titreComplet(context: Context): String = theme?.let {
        context.getString(serie.titrePage, it.titre(Essentiels.langue(context)))
    } ?: context.getString(serie.titre)

    /** L'identifiant qui marque la série comme fêtée, un par thème pour les essentiels. */
    val idFete: String get() = theme?.let { "${serie.id}:${it.id}" } ?: serie.id
}

object Series {

    private const val TAG = "Series"
    private const val ACTIF = "luxemburgish_series.json"

    /**
     * Les cent un nombres que `ZuelenData.newRound` peut tirer, de 0 à 100 :
     * tous en Facile, les composés seulement en Normal et en Difficile.
     * `SeriesTest` vérifie que les manches les tirent tous, et rien d'autre.
     */
    val NOMBRES: List<Int> = (0..ZuelenSpeller.MAXIMUM).toList()

    /**
     * Les quatre-vingt-dix cases de l'album des paysages, rangées champ par
     * champ et lieu par lieu, du matin à la nuit : le premier lieu de chaque
     * champ aux quatre heures, les deux autres sans la nuit
     * ([Lieu.ALBUM_SANS_NUIT]).
     */
    val PAYSAGES: List<String> = Lieu.ALBUM.flatMap { l ->
        Rarete.values().filter { r -> r != Rarete.TRES_RARE || l !in Lieu.ALBUM_SANS_NUIT }.map { r -> cleDePaysage(l, r) }
    }

    fun cleDePaysage(lieu: Lieu, rarete: Rarete): String = "${lieu.name}:${rarete.ordinal}"

    /** Le lieu et l'heure d'une case, ou `null` pour une clef inconnue. */
    fun paysageDe(cle: String): Pair<Lieu, Rarete>? {
        val (l, r) = cle.split(':').takeIf { it.size == 2 } ?: return null
        val lieu = Lieu.values().firstOrNull { it.name == l } ?: return null
        val rarete = r.toIntOrNull()?.let { Rarete.values().getOrNull(it) } ?: return null
        return lieu to rarete
    }

    /**
     * Les rangées d'une page de série, [colonnes] cases par rangée.
     *
     * L'album des paysages se range **une rangée par lieu**, du matin à la
     * nuit, chaque case sous la colonne de son heure : un lieu sans nuit
     * ([Lieu.ALBUM_SANS_NUIT]) laisse sa quatrième place vide (`null`). Sans
     * cela, les lieux de trois cases glissaient d'une rangée à l'autre et la
     * grille de 9 × 3 ne se lisait plus. Sur un écran à huit colonnes, deux
     * lieux par rangée. Les autres séries se coupent simplement en rangées.
     */
    fun <C> rangees(serie: Serie, emplacements: List<Emplacement<C>>, colonnes: Int): List<List<Emplacement<C>?>> {
        if (serie != Serie.PAYSAGES) return emplacements.chunked(colonnes)
        val heures = Rarete.values().size
        val lieux = emplacements.groupBy { paysageDe(it.cle)?.first }.values.map { cases ->
            val ligne = arrayOfNulls<Emplacement<C>>(heures)
            cases.forEach { e -> paysageDe(e.cle)?.let { ligne[it.second.ordinal] = e } }
            ligne.toList()
        }
        return lieux.chunked((colonnes / heures).coerceAtLeast(1)).map { it.flatten() }
    }

    /**
     * La case d'une carte : le lieu de son champ, à l'heure de sa rareté.
     *
     * Le lieu que la carte montre, sauf pour une carte venue du jeu imprimé :
     * elle montre le Breedewee mais remplit toujours la case du premier lieu
     * de son champ. Scanner une carte en papier n'a pas à faire perdre une
     * case gagnée. Le Breedewee est aussi un lieu de la ville depuis la
     * grille de 9 × 3 : c'est la provenance qui les distingue, comme dans
     * [CartesPapier.corriger].
     */
    fun paysage(contenu: ContenuCarte): String {
        val imprime = contenu.blason.lieu == Lieu.BREEDEWEE && JeuCarte.PAPIER in contenu.carte.jeux
        val lieu = contenu.blason.lieu?.takeUnless { imprime } ?: Lieu.de(contenu.blason.champ)
        return cleDePaysage(lieu, contenu.rarete)
    }

    @Volatile
    private var enluminures: List<String>? = null

    /**
     * Les dessins de la série des enluminures. Un actif illisible donne une
     * série vide, que le carnet n'affiche pas : mieux vaut une série absente
     * qu'une série fausse.
     */
    fun enluminures(context: Context): List<String> {
        enluminures?.let { return it }
        val lus = try {
            val racine = JSONObject(
                context.assets.open(ACTIF).bufferedReader().use { it.readText() }
            )
            val tableau = racine.getJSONArray("enluminures")
            List(tableau.length()) { tableau.getString(it) }
        } catch (e: Exception) {
            Log.e(TAG, "Séries illisibles: ${e.message}", e)
            emptyList()
        }
        enluminures = lus
        return lus
    }

    /**
     * L'avancement d'une série sur une collection.
     *
     * [carte], [meuble], [paysage] disent comment lire une carte, ce qui garde le calcul
     * indépendant de [ContenuCarte] et de ses actifs : les tests passent des
     * cartes nues.
     */
    fun <C> avancement(
        serie: Serie,
        collection: List<C>,
        carte: (C) -> CarteMot,
        meuble: (C) -> String?,
        enluminures: List<String>,
        paysage: (C) -> String? = { null },
        /** Les mots d'une page, quand [serie] est en pages ([Serie.parPages]). */
        essentiels: List<String> = emptyList()
    ): Avancement<C> {
        val ordonnees = collection.sortedBy { carte(it).numero }
        val emplacements = when (serie) {
            Serie.NOMBRES -> NOMBRES.map { n ->
                Emplacement("$n", ordonnees.filter { carte(it).nombre == n })
            }
            Serie.ENLUMINURES -> enluminures.map { m ->
                Emplacement(m, ordonnees.filter { meuble(it) == m })
            }
            Serie.JEUX -> JeuCarte.JEUX.map { jeu ->
                Emplacement(jeu.id, ordonnees.filter { jeu in carte(it).jeux })
            }
            Serie.PAYSAGES -> {
                val cles = ordonnees.map { paysage(it) }
                PAYSAGES.map { k -> Emplacement(k, ordonnees.filterIndexed { i, _ -> cles[i] == k }) }
            }
            // La forme exacte : la carte « mee » (mais) ne remplit pas la case
            // « Mee » (mai).
            Serie.ESSENTIELS, Serie.NIVEAU_A1, Serie.NIVEAU_A2 -> essentiels.map { m ->
                Emplacement(m, ordonnees.filter { carte(it).forme == m })
            }
        }
        return Avancement(serie, emplacements)
    }

    /**
     * Les séries que les cartes [neuves] viennent de compléter, et qui n'ont
     * encore jamais été fêtées. Les marque comme fêtées.
     *
     * Une série ne se complète qu'en gagnant une carte neuve, puisque le carnet
     * ne fait que grandir : on ne recalcule donc que les séries qu'une neuve
     * peut concerner. La marque garantit le « une seule fois » même si une
     * pochette se rejoue. Elle vit dans un fichier de préférences à part, que
     * les règles de sauvegarde n'incluent pas, et ne contient que des
     * identifiants de séries.
     *
     * Lit la fiche de chaque carte pour les enluminures : **hors du fil
     * principal**, comme l'assemblage de la pochette qui l'appelle.
     */
    fun aFeter(context: Context, neuves: Collection<CarteMot>): List<String> {
        if (neuves.isEmpty()) return emptyList()
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val fetees = prefs.getStringSet(CLE_FETEES, emptySet()).orEmpty()
        val dessins = enluminures(context)
        val meubles = HashMap<String, String?>()
        fun meuble(c: CarteMot): String? = if (c.nombre != null) null else meubles.getOrPut(c.forme) {
            val fiche = TranslationDictionary.fiche(context, c.forme)
            Armorial.pour(context, fiche.mot, c.forme).meuble
        }
        // Le paysage passe par le contenu complet de la carte, celui que la
        // grille affiche : un numéral y reçoit son champ, une carte d'accueil
        // sa correction, et la case cochée est bien celle qu'on voit.
        val paysages = HashMap<String, String>()
        fun paysage(c: CarteMot): String = paysages.getOrPut(c.forme) {
            Series.paysage(CarteCarnet.contenu(context, c))
        }

        val concernees = Serie.values().filter { s ->
            s.id !in fetees && when (s) {
                Serie.NOMBRES -> neuves.any { it.nombre in NOMBRES }
                Serie.JEUX, Serie.PAYSAGES -> true
                Serie.ENLUMINURES -> dessins.isNotEmpty() && neuves.any { meuble(it) in dessins }
                Serie.ESSENTIELS, Serie.NIVEAU_A1, Serie.NIVEAU_A2 -> false     // page par page, ci-dessous
            }
        }
        // Les séries en pages se fêtent thème par thème : seulement ceux où
        // une carte neuve vient de tomber.
        val formesNeuves = neuves.mapTo(HashSet()) { it.forme }
        val themes = Serie.values().filter { it.parPages }.flatMap { s ->
            Essentiels.pages(context, s).themes.filter { t ->
                "${s.id}:${t.id}" !in fetees && t.mots.any { it in formesNeuves }
            }.map { s to it }
        }
        if (concernees.isEmpty() && themes.isEmpty()) return emptyList()

        val collection = Carnet.cartes(context)
        val completes = concernees.map { s ->
            val paysageDe: (CarteMot) -> String? = if (s == Serie.PAYSAGES) { c -> paysage(c) } else { _ -> null }
            avancement(s, collection, { it }, { meuble(it) }, dessins, paysageDe)
        }.filter { it.complete } + themes.map { (s, t) ->
            avancement(s, collection, { it }, { null }, dessins, essentiels = t.mots).copy(theme = t)
        }.filter { it.complete }
        if (completes.isNotEmpty()) {
            prefs.edit().putStringSet(CLE_FETEES, fetees + completes.map { it.idFete }).apply()
        }
        return completes.map { it.titreComplet(context) }
    }

    /**
     * Pour chaque carte de [neuves] qui remplit un emplacement encore vide
     * d'une série, la ligne que la pochette affiche sur elle :
     * « Les nombres · 17/101 ». Idée 2 de `IDEES-A-EXPLORER.md`, reprise de
     * Kyara, qui annonce la série avant la carte.
     *
     * Le carnet fêtait la série complète ([aFeter]) ; rien ne disait qu'on
     * s'en approchait, alors que c'est le moment le plus excitant d'une
     * collection. Une carte qui touche plusieurs séries n'en montre qu'une :
     * la plus avancée, celle qui parle le plus.
     *
     * Ne marque rien comme fêté. À appeler **hors du fil principal**, comme
     * [aFeter] : les enluminures lisent la fiche de chaque carte.
     */
    fun avanceesPar(context: Context, neuves: Collection<CarteMot>): Map<String, String> {
        if (neuves.isEmpty()) return emptyMap()
        val dessins = enluminures(context)
        val meubles = HashMap<String, String?>()
        fun meuble(c: CarteMot): String? = if (c.nombre != null) null else meubles.getOrPut(c.forme) {
            val fiche = TranslationDictionary.fiche(context, c.forme)
            Armorial.pour(context, fiche.mot, c.forme).meuble
        }
        val paysages = HashMap<String, String>()
        fun paysage(c: CarteMot): String = paysages.getOrPut(c.forme) {
            Series.paysage(CarteCarnet.contenu(context, c))
        }
        val formesNeuves = neuves.mapTo(HashSet()) { it.forme }
        val collection = Carnet.cartes(context)

        val concernees = Serie.values().filter { s ->
            when (s) {
                Serie.NOMBRES -> neuves.any { it.nombre in NOMBRES }
                Serie.JEUX, Serie.PAYSAGES -> true
                Serie.ENLUMINURES -> dessins.isNotEmpty() && neuves.any { meuble(it) in dessins }
                Serie.ESSENTIELS, Serie.NIVEAU_A1, Serie.NIVEAU_A2 -> false
            }
        }
        val avancements = concernees.map { s ->
            val paysageDe: (CarteMot) -> String? = if (s == Serie.PAYSAGES) { c -> paysage(c) } else { _ -> null }
            avancement(s, collection, { it }, { meuble(it) }, dessins, paysageDe)
        } + Serie.values().filter { it.parPages }.flatMap { s ->
            Essentiels.pages(context, s).themes.filter { t -> t.mots.any { it in formesNeuves } }.map { t ->
                avancement(s, collection, { it }, { null }, dessins, essentiels = t.mots).copy(theme = t)
            }
        }

        val lignes = HashMap<String, Pair<Float, String>>()
        for (a in avancements) {
            if (a.total == 0) continue
            val part = a.remplis.toFloat() / a.total
            for (e in a.emplacements) {
                // La carte qui a ouvert l'emplacement, pas une suivante qui
                // n'y ajoute qu'un compteur.
                val premiere = e.cartes.firstOrNull() ?: continue
                if (premiere.forme !in formesNeuves) continue
                val ligne = "${a.titre(context)} · ${a.remplis}/${a.total}"
                val deja = lignes[premiere.forme]
                if (deja == null || part > deja.first) lignes[premiere.forme] = part to ligne
            }
        }
        return lignes.mapValues { it.value.second }
    }

    private const val PREFS = "carnet_series"
    private const val CLE_FETEES = "fetees"

    /** Combien de séries (ou pages) ont déjà été fêtées complètes : voir [aFeter]. */
    fun nombreFetees(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet(CLE_FETEES, emptySet()).orEmpty().size

    /** Le numéro du jour, à l'heure du téléphone : remplaçable par les tests. */
    internal var aujourdhui: () -> Long = {
        val t = System.currentTimeMillis()
        (t + java.util.TimeZone.getDefault().getOffset(t)) / 86_400_000L
    }

    /**
     * Le thème du jour : une série encore à compléter, la même toute la
     * journée, une autre le lendemain. Repris des thèmes quotidiens de Kyara,
     * sans récompense ni compte des jours : c'est une suggestion, pas un devoir.
     * `null` quand tout est complet.
     */
    fun <C> duJour(toutes: List<Avancement<C>>, jour: Long = aujourdhui()): Avancement<C>? {
        val restantes = toutes.filter { !it.complete && it.total > 0 }
        // Une page vide de quarante cases décourage plus qu'elle ne propose :
        // d'abord les séries commencées et à portée, sinon les commencées,
        // sinon toutes.
        val ouvertes = sequenceOf<(Avancement<C>) -> Boolean>(
            { it.remplis > 0 && it.total - it.remplis <= 30 },
            { it.remplis > 0 },
            { true }
        ).map { f -> restantes.filter(f) }.firstOrNull { it.isNotEmpty() }
            ?.sortedBy { it.idFete } ?: return null
        return ouvertes[kotlin.random.Random(jour).nextInt(ouvertes.size)]
    }

    /** Les séries d'une collection de cartes déjà assemblées. */
    fun toutes(context: Context, contenus: List<ContenuCarte>): List<Avancement<ContenuCarte>> {
        val dessins = enluminures(context)
        return Serie.values()
            .filter { it != Serie.ENLUMINURES || dessins.isNotEmpty() }
            .flatMap { s ->
                if (s.parPages) {
                    // Une page par thème ; un actif illisible n'en donne aucune.
                    Essentiels.pages(context, s).themes.map { t ->
                        avancement(s, contenus, { c -> c.carte }, { null }, dessins, essentiels = t.mots).copy(theme = t)
                    }
                } else listOf(
                    avancement(s, contenus, { c -> c.carte }, { c -> c.blason.meuble }, dessins, { c -> paysage(c) })
                )
            }
    }
}

/**
 * Les étapes de la collection : la 10ᵉ carte, la 25ᵉ, la 50ᵉ…
 *
 * Une série fête un emplacement rempli ; rien ne fêtait le carnet lui-même, et
 * la centième carte arrivait comme la quatre-vingt-dix-neuvième. Les paliers
 * s'espacent avec la taille : au début une étape vient vite, plus tard elle se
 * mérite.
 *
 * Chaque palier se fête **une fois**, à la pochette qui le franchit. La marque
 * vit à côté des séries fêtées, dans un fichier que la sauvegarde n'emporte
 * pas, et ne contient qu'un nombre. Un carnet qui a déjà dépassé plusieurs
 * paliers à la mise à jour n'est fêté qu'une fois, pour le plus haut.
 */
object Etapes {

    val PALIERS = listOf(10, 25, 50, 100, 250, 500, 1000, 2000)

    private const val PREFS = "carnet_series"
    private const val CLE = "etape"

    /** Le plus haut palier que [taille] atteint au-delà de [deja], ou `null`. */
    fun franchi(taille: Int, deja: Int): Int? = PALIERS.lastOrNull { it in (deja + 1)..taille }

    /** Le palier à fêter pour un carnet de [taille] cartes, marqué comme fêté. */
    fun aFeter(context: Context, taille: Int): Int? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val palier = franchi(taille, prefs.getInt(CLE, 0)) ?: return null
        prefs.edit().putInt(CLE, palier).apply()
        return palier
    }
}
