package com.example.kreyolkeyboard.crossword

import com.example.kreyolkeyboard.R
import androidx.annotation.StringRes
import android.content.Context
import android.util.Log
import com.example.kreyolkeyboard.DispositionClavier
import com.example.kreyolkeyboard.KeyboardLayoutManager
import com.example.kreyolkeyboard.MotsEcartes
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Modèles de données pour le jeu « Kräizwuert » : une grille de mots croisés
 * numérotée, ses définitions en français, et les lettres que le joueur écrit.
 *
 * L'actif `luxemburgish_crossword.json` est produit par
 * `Dictionnaires/generate_crossword.py`, qui construit et valide les grilles
 * hors du téléphone. Rien n'est placé ici : ce fichier lit, numérote, et tient
 * le compte de ce qui a été écrit.
 *
 * C'est le seul jeu où le joueur **produit** l'orthographe. Les quatre autres
 * la lui montrent — grille de Wuertsich, lettres de Wuertmix, propositions de
 * Wuertlück et de Wuertriet. Ici la case est vide, accents compris : c'est le
 * but.
 */

enum class CrosswordDifficulty(val level: Int, @StringRes val label: Int) {
    FACILE(1, R.string.niveau_facile),
    NORMALE(2, R.string.niveau_normal),
    DIFFICILE(3, R.string.niveau_difficile);

    companion object {
        fun fromLevel(level: Int): CrosswordDifficulty =
            values().firstOrNull { it.level == level } ?: NORMALE
    }
}

/**
 * Un mot posé dans la grille.
 *
 * [answer] est ce qu'il faut écrire, en capitales et **accents compris** —
 * « GRÉNG », jamais « GRENG ». [canonical] est la forme telle que le
 * dictionnaire l'écrit (« gréng », « Haus ») : elle est montrée à la
 * validation, parce que la capitale de la grille efface justement la
 * majuscule des substantifs, qui est une règle du luxembourgeois et non une
 * convention typographique.
 */
data class CrosswordWord(
    val answer: String,
    val canonical: String,
    val clue: String,
    val row: Int,
    val col: Int,
    val across: Boolean
) {
    val length: Int get() = answer.length

    fun rowAt(index: Int): Int = if (across) row else row + index
    fun colAt(index: Int): Int = if (across) col + index else col

    /** Rang de la case dans le mot, ou -1 si le mot ne passe pas par là. */
    fun indexOf(r: Int, c: Int): Int {
        if (across) {
            if (r != row || c < col || c >= col + length) return -1
            return c - col
        }
        if (c != col || r < row || r >= row + length) return -1
        return r - row
    }

    /** Vrai si le substantif perd sa majuscule en passant dans la grille. */
    val enseigneUneMajuscule: Boolean
        get() = canonical.firstOrNull()?.isUpperCase() == true
}

/**
 * Une grille : ses dimensions, ses mots, et la numérotation qui les relie aux
 * définitions.
 *
 * La numérotation est **calculée ici et non livrée** : c'est la règle des mots
 * croisés depuis toujours — on numérote de gauche à droite et de haut en bas
 * les cases qui commencent un mot, et deux mots qui partent de la même case
 * portent le même numéro. La déduire coûte une boucle ; la transporter aurait
 * ajouté un champ à vérifier dans l'actif.
 */
class CrosswordGrid(
    val width: Int,
    val height: Int,
    val difficulty: CrosswordDifficulty,
    val words: List<CrosswordWord>
) {
    private fun cle(r: Int, c: Int) = r * width + c

    /** Numéro affiché dans le coin de chaque case qui commence un mot. */
    val numerosParCase: Map<Int, Int> = run {
        val departs = words
            .map { cle(it.row, it.col) }
            .distinct()
            .sorted()
        departs.withIndex().associate { (rang, case) -> case to rang + 1 }
    }

    /** Numéro de chaque mot, dans l'ordre de [words]. */
    val numeros: List<Int> = words.map { numerosParCase[cle(it.row, it.col)] ?: 0 }

    /** Lettre attendue dans une case, ou null si la case est noire. */
    private val solution: Map<Int, Char> = HashMap<Int, Char>().apply {
        for (mot in words) {
            for (i in 0 until mot.length) {
                put(cle(mot.rowAt(i), mot.colAt(i)), mot.answer[i])
            }
        }
    }

    fun solutionAt(r: Int, c: Int): Char? = solution[cle(r, c)]

    fun estCaseJouable(r: Int, c: Int): Boolean = solution.containsKey(cle(r, c))

    /** Les mots qui passent par une case, horizontal d'abord. */
    fun motsSur(r: Int, c: Int): List<Int> =
        words.indices.filter { words[it].indexOf(r, c) >= 0 }
            .sortedByDescending { words[it].across }

    /** Les mots dans l'ordre où les listes de définitions les présentent. */
    fun definitions(across: Boolean): List<Int> =
        words.indices.filter { words[it].across == across }
            .sortedBy { numeros[it] }
}

/**
 * L'état d'une partie : ce que le joueur a écrit, et où il en est.
 *
 * Séparé du fragment pour être vérifiable sans Android — c'est ici que se
 * décide ce qui compte comme juste, et une case qui se valide par erreur
 * apprendrait une faute.
 */
class CrosswordSession(val grid: CrosswordGrid) {

    private val lettres = HashMap<Int, Char>()
    private fun cle(r: Int, c: Int) = r * grid.width + c

    /** Mot sélectionné, et case courante à l'intérieur de ce mot. */
    var motSelectionne: Int = grid.words.indices.firstOrNull() ?: -1
        private set
    var caseSelectionnee: Int = 0
        private set

    fun lettreAt(r: Int, c: Int): Char? = lettres[cle(r, c)]

    /**
     * Sélectionne la case touchée. Toucher à nouveau une case déjà
     * sélectionnée fait passer à l'autre mot qui la traverse : c'est le geste
     * habituel des mots croisés sur écran, et il évite un bouton « sens ».
     */
    fun selectionner(r: Int, c: Int) {
        val candidats = grid.motsSur(r, c)
        if (candidats.isEmpty()) return
        val dejaLa = grid.words.getOrNull(motSelectionne)?.indexOf(r, c) ?: -1
        val choisi = if (dejaLa >= 0 && candidats.size > 1) {
            candidats.first { it != motSelectionne }
        } else {
            candidats.firstOrNull { it == motSelectionne } ?: candidats.first()
        }
        motSelectionne = choisi
        caseSelectionnee = grid.words[choisi].indexOf(r, c)
    }

    /** Sélectionne un mot entier, sur sa première case vide. */
    fun selectionnerMot(index: Int) {
        if (index !in grid.words.indices) return
        motSelectionne = index
        val mot = grid.words[index]
        caseSelectionnee = (0 until mot.length)
            .firstOrNull { lettreAt(mot.rowAt(it), mot.colAt(it)) == null } ?: 0
    }

    /**
     * Écrit une lettre dans la case courante et avance.
     *
     * L'avance saute les cases déjà remplies **du même mot** : quand un mot
     * vertical en a déjà donné deux lettres, s'arrêter dessus obligerait à
     * réécrire ce qui est acquis.
     */
    fun ecrire(lettre: Char) {
        val mot = grid.words.getOrNull(motSelectionne) ?: return
        if (caseSelectionnee !in 0 until mot.length) return
        lettres[cle(mot.rowAt(caseSelectionnee), mot.colAt(caseSelectionnee))] = lettre
        var suivante = caseSelectionnee + 1
        while (suivante < mot.length &&
            lettreAt(mot.rowAt(suivante), mot.colAt(suivante)) != null
        ) suivante++
        caseSelectionnee = if (suivante < mot.length) suivante else mot.length - 1
    }

    /**
     * Efface. La case courante si elle porte une lettre, sinon la précédente —
     * l'effacement recule, comme partout ailleurs.
     */
    fun effacer() {
        val mot = grid.words.getOrNull(motSelectionne) ?: return
        val courante = cle(mot.rowAt(caseSelectionnee), mot.colAt(caseSelectionnee))
        if (lettres.remove(courante) == null && caseSelectionnee > 0) {
            caseSelectionnee--
            lettres.remove(cle(mot.rowAt(caseSelectionnee), mot.colAt(caseSelectionnee)))
        }
    }

    /**
     * L'indice (71.2.0) : écrit la juste lettre dans la première case du mot
     * choisi qui ne la porte pas encore, puis place le curseur sur la
     * première case vide. Rend la case écrite (ligne, colonne), ou `null`
     * quand le mot est déjà juste.
     */
    fun indice(): Pair<Int, Int>? {
        val mot = grid.words.getOrNull(motSelectionne) ?: return null
        val i = (0 until mot.length).firstOrNull {
            lettreAt(mot.rowAt(it), mot.colAt(it)) != mot.answer[it]
        } ?: return null
        val r = mot.rowAt(i)
        val c = mot.colAt(i)
        lettres[cle(r, c)] = mot.answer[i]
        caseSelectionnee = (0 until mot.length)
            .firstOrNull { lettreAt(mot.rowAt(it), mot.colAt(it)) == null } ?: i
        return r to c
    }

    fun motRempli(index: Int): Boolean {
        val mot = grid.words[index]
        return (0 until mot.length).all { lettreAt(mot.rowAt(it), mot.colAt(it)) != null }
    }

    fun motJuste(index: Int): Boolean {
        val mot = grid.words[index]
        return (0 until mot.length).all {
            lettreAt(mot.rowAt(it), mot.colAt(it)) == mot.answer[it]
        }
    }

    /** Vrai si la case porte une lettre fausse, une fois son mot rempli. */
    fun caseFausse(r: Int, c: Int): Boolean {
        val lettre = lettreAt(r, c) ?: return false
        return lettre != grid.solutionAt(r, c)
    }

    fun motsJustes(): Int = grid.words.indices.count { motJuste(it) }

    fun termine(): Boolean = motsJustes() == grid.words.size

    /** Remplit tout : sert au bouton « Montrer la solution ». */
    fun reveler() {
        for (mot in grid.words) {
            for (i in 0 until mot.length) {
                lettres[cle(mot.rowAt(i), mot.colAt(i))] = mot.answer[i]
            }
        }
    }
}

object CrosswordData {

    private const val ASSET = "luxemburgish_crossword.json"
    private const val TAG = "CrosswordData"

    /**
     * Le pavé de saisie, **dans la disposition que l'utilisateur a choisie pour
     * son clavier**.
     *
     * Alphabétique dans la première version, et c'était une erreur : cette
     * application existe pour qu'on écrive le luxembourgeois sur son clavier à
     * elle, en QWERTZ. Un pavé alphabétique fait chercher les lettres dans un
     * ordre que le joueur ne retrouvera nulle part ensuite ; dans la
     * disposition du clavier, le jeu travaille les positions de doigts dont il
     * se servira en écrivant un message. Le jeu cesse d'être à côté du clavier,
     * il en devient l'entraînement.
     *
     * Le pavé a d'abord recopié les rangées « Luxembourg » en dur, et il les a
     * gardées quand « Suisse allemand » est devenu le défaut (v29.5.0) : le jeu
     * enseignait alors un « é » à droite du « l » à des joueurs dont le clavier
     * y met « ö » et « ä ». Il se dérive maintenant de [DispositionClavier], qui
     * est la seule source des rangées.
     *
     * Trois fidélités et une infidélité :
     *
     * - Les trois rangées de lettres sont celles de la disposition, diacritiques
     *   directes comprises, à leur place.
     * - `⌫` ferme la troisième rangée, à la place et à la largeur exactes qu'il
     *   a sur le clavier ; l'emplacement de `⇧`, inutile dans une grille tout
     *   en capitales, reste vide pour que les rangées gardent leur alignement.
     * - La dernière rangée commence par les diacritiques que la disposition met
     *   autour de la barre d'espace, dans le même ordre.
     * - **L'appui long n'est pas repris.** Les voyelles infléchies que la
     *   disposition n'offre qu'en appui long (`ö` et `ü` sur « Luxembourg »)
     *   rejoignent la dernière rangée en touches directes : les cacher
     *   priverait le joueur de lettres dont la grille a besoin, exactement le
     *   défaut que ce pavé existe pour éviter.
     *
     * `generate_crossword.py` ne retient que des mots qui s'écrivent avec ces
     * trente et une lettres ; `CrosswordAssetTest` vérifie que le pavé de
     * chaque disposition les porte toutes, car une lettre oubliée rendrait des
     * grilles inachevables sans rien casser d'autre.
     */
    fun pave(disposition: DispositionClavier): PaveSaisie {
        val rangees = disposition.rangeesLettres(KeyboardLayoutManager.ChampAdresse.AUCUN)
        fun lettresDe(rangee: Array<String>) = rangee
            .filter { it.length == 1 && it[0].isLetter() }
            .joinToString("") { it.uppercase() }

        val lettres = rangees.take(3).map(::lettresDe)
        val presentes = lettres.joinToString("").toSet()
        val autourDeLEspace = lettresDe(rangees[3])
        val manquantes = DIACRITIQUES.filter { it !in presentes && it !in autourDeLEspace }

        return PaveSaisie(
            lettres = lettres,
            accents = autourDeLEspace + manquantes,
            largeur = lettres[0].length.toFloat(),
            poidsEffacement = disposition.poidsTouche("⌫")
        )
    }

    /** Les cinq lettres accentuées que les grilles emploient, hors A–Z. */
    private const val DIACRITIQUES = "ÄËÉÖÜ"

    private var cachedGrids: List<CrosswordGrid>? = null
    private var cachedAttribution: String? = null
    private var cachedLangue: String? = null

    /**
     * Charge et met en cache les grilles livrées.
     *
     * Une grille est écartée entièrement dès qu'un seul de ses mots est de ceux
     * que [MotsEcartes] tient à l'écart. Le filtre est appliqué ici et non à la
     * génération, pour la même raison que dans Wuertlück : la liste vit côté
     * Kotlin, et l'appliquer au chargement la fait porter aussi sur les actifs
     * déjà livrés. Mesuré sur la livraison du 2026-09-06 : 16 grilles sur 300,
     * la plupart pour un seul mot (« Mord », « Droge », « Gott »).
     *
     * Aucun repli codé en dur, comme pour Wuertlück : une grille écrite à la
     * main serait jouable, donc un actif manquant passerait inaperçu.
     */
    fun loadGrids(context: Context): List<CrosswordGrid> {
        // Une série de grilles par langue de l'interface : la glose est le
        // cœur de la grille (définition ou récompense), et les mots retenus
        // dépendent de la langue de leur glose. La ressource langue_traductions
        // désigne la même langue que les traductions du reste de l'app.
        val langue = context.getString(R.string.langue_traductions)
        if (langue == cachedLangue) cachedGrids?.let { return it }
        cachedLangue = langue
        val actif = if (langue == "fr") ASSET else ASSET.replace(".json", "_$langue.json")

        val grilles = try {
            val contenu = try {
                BufferedReader(InputStreamReader(context.assets.open(actif))).use { it.readText() }
            } catch (e: java.io.IOException) {
                // Une langue sans grilles retombe sur le français plutôt que
                // de laisser le jeu vide.
                Log.e(TAG, "Actif $actif absent, repli sur $ASSET", e)
                BufferedReader(InputStreamReader(context.assets.open(ASSET))).use { it.readText() }
            }

            val racine = JSONObject(contenu)
            val credits = racine.optJSONArray("attribution")
            cachedAttribution = if (credits == null) "" else
                (0 until credits.length()).joinToString("\n") { credits.getString(it) }

            val tableau = racine.getJSONArray("grilles")
            val liste = ArrayList<CrosswordGrid>(tableau.length())
            for (i in 0 until tableau.length()) {
                val objet = tableau.getJSONObject(i)
                val motsJson = objet.getJSONArray("mots")
                val mots = ArrayList<CrosswordWord>(motsJson.length())
                var ecartee = false
                for (j in 0 until motsJson.length()) {
                    val motJson = motsJson.getJSONObject(j)
                    val canonique = motJson.getString("f")
                    if (MotsEcartes.estEcarte(canonique)) {
                        ecartee = true
                        break
                    }
                    mots.add(
                        CrosswordWord(
                            answer = motJson.getString("m"),
                            canonical = canonique,
                            clue = motJson.getString("g"),
                            row = motJson.getInt("r"),
                            col = motJson.getInt("c"),
                            across = motJson.getString("d") == "H"
                        )
                    )
                }
                if (ecartee || mots.isEmpty()) continue

                liste.add(
                    CrosswordGrid(
                        width = objet.getInt("w"),
                        height = objet.getInt("h"),
                        difficulty = CrosswordDifficulty.fromLevel(objet.optInt("l", 2)),
                        words = mots
                    )
                )
            }
            liste
        } catch (e: Exception) {
            Log.e(TAG, "Actif $ASSET illisible: ${e.message}", e)
            emptyList()
        }

        cachedGrids = grilles
        Log.d(TAG, "${grilles.size} grilles chargées")
        return grilles
    }

    /** Une grille au hasard, de la difficulté demandée, ou null s'il n'y en a pas. */
    fun newGrid(context: Context, difficulty: CrosswordDifficulty): CrosswordGrid? {
        val disponibles = loadGrids(context).filter { it.difficulty == difficulty }
        return if (disponibles.isEmpty()) null else disponibles.random()
    }

    fun countByDifficulty(context: Context): Map<CrosswordDifficulty, Int> =
        loadGrids(context).groupingBy { it.difficulty }.eachCount()

    /**
     * Crédits, tels qu'ils voyagent dans l'actif.
     *
     * Les définitions sont celles du LOD (CC0, le ZLS est cité par courtoisie),
     * les mots et leurs fréquences viennent de LuxAlign (CC BY-NC) et de LETZ
     * (CC BY), dont la citation est une obligation de licence. Le jeu affiche
     * ce texte ; ne pas le retirer de l'écran.
     */
    fun attribution(context: Context): String {
        loadGrids(context)
        return cachedAttribution ?: ""
    }
}

/**
 * Le pavé de Kräizwuert pour une disposition, voir [CrosswordData.pave].
 *
 * [lettres] : les trois rangées de lettres, en capitales ; la troisième est
 * encadrée par l'emplacement vide de `⇧` et par `⌫`, larges de
 * [poidsEffacement]. [accents] : la rangée du bas, en touches doubles,
 * centrées. Toutes les rangées pèsent [largeur] unités, une lettre valant 1,
 * comme sur le clavier.
 */
data class PaveSaisie(
    val lettres: List<String>,
    val accents: String,
    val largeur: Float,
    val poidsEffacement: Float
) {
    /** Toutes les lettres que le pavé permet d'écrire. */
    val touches: Set<Char> get() = (lettres.joinToString("") + accents).toSet()
}
