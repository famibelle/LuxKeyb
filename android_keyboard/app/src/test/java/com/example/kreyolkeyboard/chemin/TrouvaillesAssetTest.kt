package com.example.kreyolkeyboard.chemin

import com.example.kreyolkeyboard.MotsEcartes
import com.example.kreyolkeyboard.carnet.JeuCarte
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Contrôles des cartes cachées sur la carte du voyage ([Trouvailles]).
 *
 * Elles ne sont annoncées nulle part, donc **rien à l'écran ne dirait qu'une
 * d'elles est cassée**. Quatre régressions silencieuses :
 *
 * - un mot absent de `luxemburgish_dict.json` : la carte n'a pas de rareté,
 *   puisque la rareté est le rang de fréquence ;
 * - un mot sans glose ou sans phrase d'exemple : la carte sort muette, et la
 *   révision la retourne sur rien ;
 * - un mot écarté par [MotsEcartes] : l'application le proposerait d'elle-même,
 *   ce qu'elle ne fait jamais ;
 * - deux cachettes au même endroit, ou deux fois le même identifiant : la
 *   seconde serait introuvable, sans erreur.
 */
class TrouvaillesAssetTest {

    private fun dictionnaire(): Map<String, Int> {
        val fichier = File("src/main/assets/luxemburgish_dict.json")
        assertTrue("luxemburgish_dict.json manquant", fichier.exists())
        val tableau = JSONArray(fichier.readText())
        val mots = HashMap<String, Int>(tableau.length())
        for (i in 0 until tableau.length()) {
            val paire = tableau.getJSONArray(i)
            mots[paire.getString(0)] = paire.getInt(1)
        }
        return mots
    }

    private fun section(fichier: String, section: String): JSONObject {
        val f = File("src/main/assets/$fichier")
        assertTrue("$fichier manquant", f.exists())
        return JSONObject(f.readText()).getJSONObject(section)
    }

    @Test
    fun chaqueMotCacheExisteEtEnseigneQuelqueChose() {
        val dico = dictionnaire()
        val gloses = section("luxemburgish_translations.json", "translations")
        val exemples = section("luxemburgish_exemples.json", "exemples")
        for (c in Trouvailles.CACHETTES) {
            assertTrue(
                "${c.mot} absent du dictionnaire : sa carte n'aurait pas de rareté",
                dico.containsKey(c.mot)
            )
            assertTrue("${c.mot} n'a pas de glose", gloses.has(c.mot))
            assertTrue("la glose de ${c.mot} est vide", gloses.getString(c.mot).isNotBlank())
            assertTrue(
                "${c.mot} n'a aucune phrase d'exemple : la carte serait muette",
                exemples.has(c.mot) && exemples.getJSONArray(c.mot).length() > 0
            )
        }
    }

    @Test
    fun aucunMotCacheNEstEcarte() {
        for (c in Trouvailles.CACHETTES) {
            assertFalse(
                "${c.mot} est écarté par MotsEcartes : l'application ne le propose jamais d'elle-même",
                MotsEcartes.estEcarte(c.mot)
            )
        }
    }

    @Test
    fun uneCachetteParRegionEtDesIdentifiantsUniques() {
        val ids = Trouvailles.CACHETTES.map { it.id }
        assertEquals("deux cachettes portent le même identifiant", ids.size, ids.toSet().size)
        val regions = Trouvailles.CACHETTES.map { it.niveau / Chemin.PAR_MONDE }
        assertEquals(
            "il doit y avoir une cachette par région, pas deux dans la même",
            Chemin.Monde.values().size, regions.toSet().size
        )
        for (c in Trouvailles.CACHETTES) {
            assertTrue("${c.id} pointe un niveau hors du chemin", c.niveau in Chemin.NIVEAUX.indices)
        }
    }

    @Test
    fun laProvenanceNEstPasComptéeCommeUnJeu() {
        assertFalse(
            "la trouvaille compterait dans la fiche d'un jeu",
            JeuCarte.VOYAGE in JeuCarte.JEUX
        )
    }
}
