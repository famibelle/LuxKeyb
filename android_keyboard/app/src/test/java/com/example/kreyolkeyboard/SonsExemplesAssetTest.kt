package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.FicheComplete
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Contrôles de la table des enregistrements des phrases d'exemple
 * (`luxemburgish_exemples_sons.tsv`, idée 31). Le 🔊 d'une phrase lit le son
 * du même rang : une table décalée d'un rang ferait entendre une autre
 * phrase que celle qu'on lit, sans rien casser ailleurs. D'où la règle :
 * autant d'identifiants que de phrases, mot par mot.
 */
class SonsExemplesAssetTest {

    private fun table(): Map<String, List<String>> {
        val fichier = File("src/main/assets/luxemburgish_exemples_sons.tsv")
        assertTrue(
            "luxemburgish_exemples_sons.tsv manquant : lancez " +
                "Dictionnaires/generate_sons_exemples.py",
            fichier.exists()
        )
        return fichier.readLines().filter { it.isNotBlank() }.associate { l ->
            val (mot, ids) = l.split('\t', limit = 2)
            mot to ids.split('|')
        }
    }

    private fun exemples(): JSONObject =
        JSONObject(File("src/main/assets/luxemburgish_exemples.json").readText()).getJSONObject("exemples")

    @Test
    fun unIdentifiantParPhraseDansLeMemeOrdre() {
        val sons = table()
        val exemples = exemples()
        sons.forEach { (mot, ids) ->
            assertTrue("$mot : sans phrases dans l'actif des exemples", exemples.has(mot))
            assertEquals("$mot : un identifiant par phrase", exemples.getJSONArray(mot).length(), ids.size)
        }
    }

    @Test
    fun desIdentifiantsDuFormatDuLod() {
        val format = Regex("[0-9a-f]{32}")
        table().values.flatten().filter { it.isNotEmpty() }.forEach {
            assertTrue("« $it » n'est pas un identifiant de phrase du LOD", format.matches(it))
        }
    }

    @Test
    fun presqueToutesLesPhrasesOntLeurSon() {
        val sons = table()
        val exemples = exemples()
        var total = 0
        exemples.keys().forEach { total += exemples.getJSONArray(it).length() }
        val avecSon = sons.values.sumOf { ids -> ids.count { it.isNotEmpty() } }
        assertTrue("$avecSon phrases sur $total ont un son", avecSon > total * 0.85)
    }

    @Test
    fun lAdresseEstCelleDeLod() {
        assertEquals(
            "https://lod.lu/uploads/examples/AAC/e2/e2bc0af93c0eb766359c3954f9bb342d.m4a",
            FicheComplete.adresseSonExemple("e2bc0af93c0eb766359c3954f9bb342d")
        )
    }
}
