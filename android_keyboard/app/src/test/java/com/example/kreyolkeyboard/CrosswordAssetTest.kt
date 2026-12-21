package com.example.kreyolkeyboard

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import java.io.File

/**
 * Contrôles des grilles de mots croisés livrées (« Kräizwuert »).
 *
 * L'actif est produit hors du build par `Dictionnaires/generate_crossword.py`,
 * donc rien dans la compilation ne garantit sa forme. Les défauts d'une grille
 * ne se voient pas à l'œil sur un fichier JSON valide : deux mots parallèles
 * collés fabriquent une colonne que personne n'a écrite, un croisement
 * contradictoire rend une grille insoluble, une définition qui contient sa
 * réponse en fait un cadeau. Tout cela s'affiche normalement.
 *
 * Ce test rejoue donc côté Kotlin la validation que le script fait côté Python.
 * La redondance est voulue : c'est la seule barrière qui reste si quelqu'un
 * régénère l'actif avec un script modifié.
 */
@RunWith(Parameterized::class)
class CrosswordAssetTest(private val langue: String) {

    companion object {
        /**
         * Une série de grilles par langue de l'interface (2026-10-03) : chaque
         * contrôle tourne sur les quatre, parce qu'un défaut de génération
         * peut ne toucher qu'une langue, celle que personne ne regarde.
         */
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun langues() = listOf("fr", "de", "en", "pt")
    }

    /** L'actif des traductions de la même langue. */
    private fun traductions(): JSONObject = JSONObject(File(
        "src/main/assets/" + if (langue == "fr") "luxemburgish_translations.json"
                             else "luxemburgish_translations_$langue.json"
    ).readText())

    private val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZÄËÉÖÜ".toSet()

    private fun charger(): JSONObject {
        val nom = if (langue == "fr") "luxemburgish_crossword.json" else "luxemburgish_crossword_$langue.json"
        val fichier = File("src/main/assets/$nom")
        assertTrue(
            "$nom manquant — lancez " +
                "Dictionnaires/generate_crossword.py --langue $langue",
            fichier.exists()
        )
        return JSONObject(fichier.readText())
    }

    private fun grilles(): JSONArray = charger().getJSONArray("grilles")

    /** Les cases écrites d'une grille : (ligne, colonne) → lettre. */
    private fun cases(grille: JSONObject): Map<Pair<Int, Int>, Char> {
        val table = HashMap<Pair<Int, Int>, Char>()
        val mots = grille.getJSONArray("mots")
        for (i in 0 until mots.length()) {
            val mot = mots.getJSONObject(i)
            val texte = mot.getString("m")
            val horizontal = mot.getString("d") == "H"
            for (j in texte.indices) {
                val ligne = if (horizontal) mot.getInt("r") else mot.getInt("r") + j
                val colonne = if (horizontal) mot.getInt("c") + j else mot.getInt("c")
                val presente = table[ligne to colonne]
                assertTrue(
                    "croisement contradictoire en ($ligne,$colonne) : " +
                        "$presente puis ${texte[j]}",
                    presente == null || presente == texte[j]
                )
                table[ligne to colonne] = texte[j]
            }
        }
        return table
    }

    @Test
    fun `l'actif porte l'attribution de ses sources`() {
        val sources = charger().getJSONArray("attribution")
        val texte = (0 until sources.length()).joinToString(" ") { sources.getString(it) }
        // Depuis la 73.2.0, les mots, leur rang et les définitions viennent
        // tous du LOD (CC0, le ZLS est cité par courtoisie). Les corpus sous
        // licence NC n'y entrent plus : les citer ferait croire le contraire.
        assertTrue("LOD non cité", texte.contains("LOD"))
        assertTrue("LuxAlign cité alors qu'il ne fournit plus rien", !texte.contains("LuxAlign"))
    }

    @Test
    fun `le volume livre couvre les trois difficultes`() {
        val grilles = grilles()
        assertTrue("moins de 250 grilles livrées : ${grilles.length()}", grilles.length() >= 250)

        val parNiveau = mutableMapOf<Int, Int>()
        for (i in 0 until grilles.length()) {
            val niveau = grilles.getJSONObject(i).getInt("l")
            parNiveau[niveau] = (parNiveau[niveau] ?: 0) + 1
        }
        for (niveau in 1..3) {
            assertTrue(
                "difficulté $niveau presque vide : ${parNiveau[niveau] ?: 0} grilles",
                (parNiveau[niveau] ?: 0) >= 80
            )
        }
    }

    @Test
    fun `chaque grille est jouable`() {
        val grilles = grilles()
        for (i in 0 until grilles.length()) {
            val grille = grilles.getJSONObject(i)
            val mots = grille.getJSONArray("mots")
            assertTrue("grille #$i : ${mots.length()} mots seulement", mots.length() >= 6)

            val vus = mutableSetOf<String>()
            for (j in 0 until mots.length()) {
                val mot = mots.getJSONObject(j)
                val reponse = mot.getString("m")
                val canonique = mot.getString("f")
                val definition = mot.getString("g")

                assertTrue("grille #$i : « $reponse » trop court", reponse.length >= 3)
                assertTrue(
                    "grille #$i : « $reponse » sort de l'alphabet du pavé",
                    reponse.all { it in alphabet }
                )
                // La grille est en capitales, la forme canonique est ce que le
                // jeu enseigne : les deux doivent désigner le même mot, sans
                // quoi le message de félicitation apprendrait autre chose que
                // ce qui vient d'être écrit.
                assertEquals(
                    "grille #$i : « $reponse » ne majuscule pas « $canonique »",
                    canonique.uppercase(), reponse
                )
                assertTrue("grille #$i : « $reponse » sans définition", definition.isNotBlank())
                assertTrue(
                    "grille #$i : la définition de « $reponse » la contient — $definition",
                    !contientLeMot(definition, canonique)
                )
                assertTrue("grille #$i : « $reponse » posé deux fois", vus.add(reponse))

                val horizontal = mot.getString("d") == "H"
                val finLigne = mot.getInt("r") + if (horizontal) 0 else reponse.length - 1
                val finColonne = mot.getInt("c") + if (horizontal) reponse.length - 1 else 0
                assertTrue(
                    "grille #$i : « $reponse » déborde de la grille",
                    mot.getInt("r") >= 0 && mot.getInt("c") >= 0 &&
                        finLigne < grille.getInt("h") && finColonne < grille.getInt("w")
                )
            }
        }
    }

    /**
     * L'invariant central : rien ne se lit dans une grille qui ne soit un mot
     * posé.
     *
     * Deux mots parallèles collés produisent, dans l'autre sens, des paires de
     * lettres que le joueur lit comme des mots — et il les corrige, croyant
     * s'être trompé. Rien d'autre ne le signalerait : la grille est valide, les
     * définitions sont bonnes, les croisements concordent.
     */
    @Test
    fun `toute suite de deux lettres est un mot pose`() {
        val grilles = grilles()
        for (i in 0 until grilles.length()) {
            val grille = grilles.getJSONObject(i)
            val table = cases(grille)
            val mots = grille.getJSONArray("mots")
            val poses = (0 until mots.length())
                .map { mots.getJSONObject(it).getString("m") }
                .groupingBy { it }.eachCount()

            val lues = ArrayList<String>()
            for (horizontal in listOf(true, false)) {
                val externes = if (horizontal) grille.getInt("h") else grille.getInt("w")
                val internes = if (horizontal) grille.getInt("w") else grille.getInt("h")
                for (a in 0 until externes) {
                    val courant = StringBuilder()
                    for (b in 0..internes) {
                        val lettre = if (b == internes) null
                        else table[if (horizontal) a to b else b to a]
                        if (lettre != null) {
                            courant.append(lettre)
                        } else {
                            if (courant.length >= 2) lues.add(courant.toString())
                            courant.setLength(0)
                        }
                    }
                }
            }

            assertEquals(
                "grille #$i : ce qui se lit dans la grille ne correspond pas aux " +
                    "mots posés",
                poses, lues.groupingBy { it }.eachCount()
            )
        }
    }

    /**
     * Une grille doit être d'un seul tenant. Deux blocs séparés sont deux
     * demi-grilles : les lettres trouvées dans l'un n'aident jamais dans
     * l'autre, ce qui est précisément ce qu'on attend de mots croisés.
     */
    @Test
    fun `chaque grille est d'un seul tenant`() {
        val grilles = grilles()
        for (i in 0 until grilles.length()) {
            val mots = grilles.getJSONObject(i).getJSONArray("mots")
            val emprises = (0 until mots.length()).map { j ->
                val mot = mots.getJSONObject(j)
                val horizontal = mot.getString("d") == "H"
                (mot.getString("m").indices).map { k ->
                    if (horizontal) mot.getInt("r") to mot.getInt("c") + k
                    else mot.getInt("r") + k to mot.getInt("c")
                }.toSet()
            }

            val atteints = mutableSetOf(0)
            val frontiere = ArrayDeque(listOf(0))
            while (frontiere.isNotEmpty()) {
                val courant = frontiere.removeLast()
                emprises.indices.forEach { autre ->
                    if (autre !in atteints && emprises[courant].any { it in emprises[autre] }) {
                        atteints.add(autre)
                        frontiere.addLast(autre)
                    }
                }
            }
            assertEquals(
                "grille #$i : la grille est en plusieurs morceaux",
                emprises.size, atteints.size
            )
        }
    }

    /**
     * Les réponses sont des lemmes du vivier du LOD, casse comprise, et chaque
     * niveau tient sa borne (73.2.0) : « Facile » les manuels A1-A2,
     * « Normal » les 3 000 premiers rangs, « Difficile » les 9 000 premiers.
     *
     * Proposer « joer » là où le LOD écrit « Joer » apprendrait une faute,
     * d'autant plus grave que le jeu affiche cette forme comme la bonne
     * orthographe.
     */
    @Test
    fun `les reponses sont des mots du vivier LOD a la borne de leur niveau`() {
        val vivier = JSONObject(File("src/main/assets/luxemburgish_vivier.json").readText())
        val niveaux = vivier.getJSONArray("mots").let { t ->
            (0 until t.length()).associate { t.getJSONArray(it).let { m -> m.getString(0) to m.getInt(2) } }
        }
        val rangs = vivier.getJSONArray("rangs").let { t ->
            (0 until t.length()).associate { t.getJSONArray(it).let { m -> m.getString(0) to m.getInt(1) } }
        }
        val grilles = grilles()
        for (i in 0 until grilles.length()) {
            val grille = grilles.getJSONObject(i)
            val niveau = grille.getInt("l")
            val mots = grille.getJSONArray("mots")
            for (j in 0 until mots.length()) {
                val canonique = mots.getJSONObject(j).getString("f")
                val manuel = niveaux[canonique]
                assertTrue("grille #$i : « $canonique » hors du vivier", manuel != null)
                val rang = rangs.getValue(canonique)
                when (niveau) {
                    1 -> assertTrue("grille facile #$i : « $canonique » hors des manuels A1-A2", manuel!! <= 1)
                    2 -> assertTrue("grille normale #$i : « $canonique » au rang $rang", rang <= 3000)
                    else -> assertTrue("grille difficile #$i : « $canonique » au rang $rang", rang <= 9000)
                }
            }
        }
    }

    /**
     * Le filtre de neutralité écarte des grilles entières, et il faut qu'il en
     * reste assez.
     *
     * Une grille part dès qu'un seul de ses mots est de ceux que l'application
     * ne propose pas d'elle-même. C'est le prix d'un filtre appliqué au
     * chargement plutôt qu'à la génération — la contrepartie étant qu'un
     * allongement de la liste porte aussi sur les actifs déjà livrés. Rien ne
     * signalerait que la réserve d'un niveau a fondu : le jeu servirait les
     * mêmes grilles de plus en plus souvent.
     */
    @Test
    fun `il reste des grilles apres le filtre de neutralite`() {
        val grilles = grilles()
        val restantes = mutableMapOf<Int, Int>()
        for (i in 0 until grilles.length()) {
            val grille = grilles.getJSONObject(i)
            val mots = grille.getJSONArray("mots")
            val ecartee = (0 until mots.length()).any {
                MotsEcartes.estEcarte(mots.getJSONObject(it).getString("f"))
            }
            if (!ecartee) {
                val niveau = grille.getInt("l")
                restantes[niveau] = (restantes[niveau] ?: 0) + 1
            }
        }
        for (niveau in 1..3) {
            assertTrue(
                "difficulté $niveau : plus que ${restantes[niveau] ?: 0} grilles " +
                    "une fois les mots écartés retirés",
                (restantes[niveau] ?: 0) >= 60
            )
        }
    }

    /**
     * Aucune définition n'est un nom propre.
     *
     * Demander « BEETEBUERG » sous la définition « Bettembourg » ne fait pas
     * apprendre un mot, cela fait recopier une carte. La livraison du
     * 2026-09-07 en portait 54 sur 1 527 formes, dont « CAFÉ » sous
     * « Eschweiler-Halte » : le mot est glosé « café, Lëtzebuerg City Museum »,
     * et `definition_de()` retire l'acception qui répète le mot, ne laissant
     * que le lieu-dit. C'est pourquoi le générateur applique la règle deux
     * fois, sur la glose source puis sur la définition retenue.
     *
     * Le repérage tient à ce que le LOD écrit ses gloses en français : un nom
     * commun français est en minuscules, donc une définition dont toutes les
     * acceptions commencent par une majuscule désigne un nom propre.
     */
    @Test
    fun `aucune definition n'est un nom propre`() {
        // Hors du français, la majuscule ne dit rien (l'allemand capitalise
        // ses noms communs) : une acception est propre quand elle traduit un
        // nom propre du LOD, comme le décide generate_crossword.acception_propre.
        val t = traductions()
        val table = t.getJSONObject("translations")
        val liste = t.getJSONArray("noms_propres")
        val acceptionsPropres = (0 until liste.length())
            .flatMap { table.optString(liste.getString(it), "").split(",") }
            .map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        fun propre(a: String) = if (langue == "fr") a.first().isUpperCase() else a in acceptionsPropres
        val grilles = grilles()
        val fautifs = mutableSetOf<String>()
        for (i in 0 until grilles.length()) {
            val mots = grilles.getJSONObject(i).getJSONArray("mots")
            for (j in 0 until mots.length()) {
                val mot = mots.getJSONObject(j)
                val acceptions = mot.getString("g").split(",")
                    .map { it.trim() }.filter { it.isNotEmpty() }
                if (acceptions.isNotEmpty() && acceptions.all { propre(it) }) {
                    fautifs.add("${mot.getString("f")} : ${mot.getString("g")}")
                }
            }
        }
        assertTrue(
            "$langue : définitions qui ne sont que des noms propres : " +
                fautifs.sorted().joinToString(" · "),
            fautifs.isEmpty()
        )
    }

    /**
     * Le pavé du jeu porte toutes les lettres qu'il faut écrire, quelle que
     * soit la disposition choisie.
     *
     * Le pavé suit la disposition du clavier, donc une rangée modifiée dans
     * [DispositionClavier] peut lui faire perdre une lettre — et rien ne le
     * signalerait : la grille s'affiche, les définitions sont bonnes, mais les
     * mots qui emploient cette lettre deviennent inachevables. C'est le seul
     * contrôle qui relie l'alphabet du générateur à celui de l'écran.
     */
    @Test
    fun `le pave porte toutes les lettres des grilles`() {
        val grilles = grilles()
        for (disposition in DispositionClavier.entries) {
            val touches = com.example.kreyolkeyboard.crossword.CrosswordData
                .pave(disposition).touches
            assertEquals(
                "$disposition : le pavé ne porte pas l'alphabet attendu",
                alphabet, touches
            )

            for (i in 0 until grilles.length()) {
                val mots = grilles.getJSONObject(i).getJSONArray("mots")
                for (j in 0 until mots.length()) {
                    val reponse = mots.getJSONObject(j).getString("m")
                    val absentes = reponse.toSet() - touches
                    assertTrue(
                        "$disposition, grille #$i : « $reponse » demande des " +
                            "lettres absentes du pavé : $absentes",
                        absentes.isEmpty()
                    )
                }
            }
        }
    }

    /**
     * Le pavé reprend les rangées du clavier, à leur place : c'est tout son
     * intérêt. Il a gardé les rangées « Luxembourg » en dur pendant que
     * « Suisse allemand » devenait le défaut, et rien ne l'a signalé.
     */
    @Test
    fun `le pave suit la disposition du clavier`() {
        val crossword = com.example.kreyolkeyboard.crossword.CrosswordData
        val suisse = crossword.pave(DispositionClavier.SUISSE_ALLEMAND)
        assertEquals(listOf("QWERTZUIOPÜ", "ASDFGHJKLÖÄ", "YXCVBNM"), suisse.lettres)
        assertEquals("ÉË", suisse.accents)
        assertEquals(11f, suisse.largeur, 0f)
        assertEquals(2f, suisse.poidsEffacement, 0f)

        val luxembourg = crossword.pave(DispositionClavier.LUXEMBOURG)
        assertEquals(listOf("QWERTZUIOP", "ASDFGHJKLÉ", "YXCVBNM"), luxembourg.lettres)
        assertEquals("ÄËÖÜ", luxembourg.accents)
        assertEquals(10f, luxembourg.largeur, 0f)
        assertEquals(1.5f, luxembourg.poidsEffacement, 0f)

        // Chaque rangée pèse la largeur du clavier, ou les touches se décalent.
        for (disposition in DispositionClavier.entries) {
            val pave = crossword.pave(disposition)
            pave.lettres.dropLast(1).forEach { assertEquals(pave.largeur, it.length.toFloat(), 0f) }
            assertEquals(
                pave.largeur,
                pave.lettres.last().length + 2 * pave.poidsEffacement,
                0f
            )
        }
    }


    /** La requête apparaît-elle comme mot entier dans le texte, accents pliés ? */
    private fun contientLeMot(texte: String, mot: String): Boolean {
        val cible = AccentTolerantMatcher.normalize(mot)
        return AccentTolerantMatcher.normalize(texte)
            .split(Regex("[^\\p{L}]+"))
            .any { it == cible }
    }
}
