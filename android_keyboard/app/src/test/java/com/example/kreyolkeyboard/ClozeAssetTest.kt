package com.example.kreyolkeyboard

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Contrôles du jeu de phrases à trous livré (« Wuertlück »).
 *
 * L'actif est produit hors du build par `Dictionnaires/generate_cloze.py`, donc
 * rien dans la compilation ne garantit sa forme. Une phrase sans marqueur, une
 * réponse absente des propositions ou un leurre égal à la réponse ne casse rien
 * visiblement : le jeu se lance et pose une question sans solution.
 *
 * Contrairement aux tests d'assets voisins, celui-ci **échoue** quand le fichier
 * manque au lieu de se taire. Le fichier est versionné : son absence est une
 * régression, pas une configuration locale.
 */
class ClozeAssetTest {

    private val marqueur = "___"

    private fun charger(): JSONObject {
        val fichier = File("src/main/assets/luxemburgish_cloze.json")
        assertTrue(
            "luxemburgish_cloze.json manquant — lancez Dictionnaires/generate_cloze.py",
            fichier.exists()
        )
        return JSONObject(fichier.readText())
    }

    @Test
    fun `l'actif cite le LOD`() {
        val sources = charger().getJSONArray("sources")
        assertTrue("aucune source citée", sources.length() >= 1)
        val texte = (0 until sources.length()).joinToString(" ") { sources.getString(it) }
        // Depuis la 73.6.0, les phrases sont les exemples du LOD (CC0) : plus
        // aucune n'est un extrait de LuxAlign (CC BY-NC) ni de LETZ (CC BY).
        assertTrue("LOD non cité", texte.contains("LOD"))
        assertTrue("LuxAlign cité alors qu'il ne fournit plus rien", !texte.contains("LuxAlign"))
    }

    @Test
    fun `le volume livre couvre les trois difficultes`() {
        val items = charger().getJSONArray("items")
        assertTrue("moins de 1000 questions livrées : ${items.length()}", items.length() >= 1000)

        val parNiveau = mutableMapOf<Int, Int>()
        for (i in 0 until items.length()) {
            val niveau = items.getJSONObject(i).getInt("l")
            parNiveau[niveau] = (parNiveau[niveau] ?: 0) + 1
        }
        for (niveau in 1..3) {
            // Une manche fait dix questions : en dessous de cent, une difficulté
            // se répète au bout de dix parties.
            assertTrue(
                "difficulté $niveau presque vide : ${parNiveau[niveau] ?: 0} questions",
                (parNiveau[niveau] ?: 0) >= 100
            )
        }
    }

    @Test
    fun `chaque question est jouable`() {
        val items = charger().getJSONArray("items")

        for (i in 0 until items.length()) {
            val item = items.getJSONObject(i)
            val phrase = item.getString("s")
            val reponse = item.getString("a")
            val leurres = item.getJSONArray("d")

            assertEquals(
                "question #$i : le marqueur doit apparaître une fois exactement",
                1,
                phrase.split(marqueur).size - 1
            )
            assertTrue("question #$i : réponse vide", reponse.isNotBlank())
            assertEquals("question #$i : il faut trois leurres", 3, leurres.length())

            val propositions = mutableListOf(reponse)
            for (j in 0 until leurres.length()) {
                propositions.add(leurres.getString(j))
            }
            assertEquals(
                "question #$i : propositions en doublon — $propositions",
                4,
                propositions.toSet().size
            )

            // Un leurre déjà présent dans la phrase se disqualifie tout seul :
            // le joueur voit qu'il est déjà employé ailleurs.
            val motsDeLaPhrase = phrase.split(Regex("[^\\p{L}'-]+"))
                .map { it.lowercase() }
                .toSet()
            for (j in 0 until leurres.length()) {
                val leurre = leurres.getString(j)
                assertTrue(
                    "question #$i : le leurre « $leurre » figure déjà dans la phrase",
                    !motsDeLaPhrase.contains(leurre.lowercase())
                )
            }

            assertTrue("question #$i : niveau hors bornes", item.getInt("l") in 1..3)
            assertTrue("question #$i : source absente", item.getString("src").isNotBlank())
        }
    }

    @Test
    fun `les reponses et les leurres sont des mots du vivier LOD`() {
        val vivier = JSONObject(File("src/main/assets/luxemburgish_vivier.json").readText())
        val mots = vivier.getJSONArray("mots").let { t -> (0 until t.length()).map { t.getJSONArray(it).getString(0) }.toSet() }

        val items = charger().getJSONArray("items")
        for (i in 0 until items.length()) {
            val item = items.getJSONObject(i)
            // La casse compte : le mot est affiché tel quel, et proposer
            // « joer » là où le LOD écrit « Joer » apprendrait une faute.
            assertTrue(
                "question #$i : réponse « ${item.getString("a")} » hors du vivier",
                item.getString("a") in mots
            )
            assertEquals("question #$i : source", "LOD", item.getString("src"))
            val leurres = item.getJSONArray("d")
            for (j in 0 until leurres.length()) {
                assertTrue(
                    "question #$i : leurre « ${leurres.getString(j)} » hors du vivier",
                    leurres.getString(j) in mots
                )
            }
        }
    }

    @Test
    fun `la phrase commence par une majuscule et finit par une ponctuation`() {
        val items = charger().getJSONArray("items")
        for (i in 0 until items.length()) {
            val s = items.getJSONObject(i).getString("s")
            assertTrue("question #$i : « $s »", s.first().isUpperCase())
            assertTrue("question #$i : « $s »", s.last() in ".!?…")
        }
    }

    /** Wuertlück et Ouerwuert sont ouverts aux enfants : la liste écartée à la main n'y revient pas. */
    @Test
    fun `les phrases ecartees a la main ne reviennent pas`() {
        val script = File("../../Dictionnaires/generate_cloze.py").readText()
        val ecartees = Regex("PHRASES_ECARTEES = \\((.*?)\n\\)", RegexOption.DOT_MATCHES_ALL)
            .find(script)!!.groupValues[1].lines().map { it.trim() }
            .filter { it.startsWith("\"") }.map { it.removeSuffix(",").trim('"') }
        assertTrue("liste illisible : ${ecartees.size}", ecartees.size >= 19)
        val items = charger().getJSONArray("items")
        val phrases = (0 until items.length()).map {
            items.getJSONObject(it).run { getString("s").replace(marqueur, getString("a")) }
        }.toSet()
        assertEquals(emptyList<String>(), ecartees.filter { it in phrases })
    }

    @Test
    fun `aucune phrase n'est proposee deux fois`() {
        val items = charger().getJSONArray("items")
        val phrases = (0 until items.length()).map { items.getJSONObject(it).getString("s") }
        assertEquals(
            "des phrases sont livrées en double",
            phrases.size,
            phrases.toSet().size
        )
    }

    @Test
    fun `chaque phrase a sa traduction dans les trois langues du ZLS`() {
        val racine = charger()
        val sources = racine.getJSONArray("sources").let { t -> (0 until t.length()).joinToString(" ") { t.getString(it) } }
        assertTrue("corpus du ZLS non cité", sources.contains("Iwwersetzungskorpus"))
        val items = racine.getJSONArray("items")
        for (i in 0 until items.length()) {
            val t = items.getJSONObject(i).getJSONObject("t")
            for (langue in listOf("fr", "de", "en")) {
                val texte = t.getString(langue)
                assertTrue("question #$i en $langue : « $texte »", texte.length > 4 && texte.last() in ".!?…»\"”“)")
            }
        }
    }

    @Test
    fun `une phrase ne sert qu'une fois quel que soit le mot cache`() {
        val items = charger().getJSONArray("items")
        val entieres = (0 until items.length()).map { items.getJSONObject(it) }
            .map { it.getString("s").replace(marqueur, it.getString("a")) }
        assertEquals(entieres.size, entieres.toSet().size)
    }
}
