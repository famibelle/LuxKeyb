package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.ImpressionCarte
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Le numéro de collection des cartes imprimées (`ImpressionCarte.numero`).
 *
 * Il se lit sur l'ordre des listes de `cartes_imprimees.json` : si
 * `scripts/candidats_cartes.py` réordonne la boîte, chaque carte change de
 * numéro et une liste à cocher déjà imprimée ne correspond plus aux cartes.
 * Ce test le fait voir avant l'impression.
 */
class NumeroCollectionTest {

    private fun ensembles(): Map<String, List<String>> {
        val racine = JSONObject(File("src/main/assets/cartes_imprimees.json").readText()).getJSONObject("ensembles")
        return racine.keys().asSequence().associateWith { id ->
            val cartes = racine.getJSONObject(id).getJSONArray("cartes")
            (0 until cartes.length()).map { cartes.getString(it) }
        }
    }

    @Test
    fun laBoiteVaDeUnACinquanteDeux() {
        val e = ensembles()
        assertEquals(1, ImpressionCarte.numero("Kaz", null, e))
        assertEquals(24, ImpressionCarte.numero("eent", 1, e))
        assertEquals(52, ImpressionCarte.numero("sechs", 6, e))
    }

    @Test
    fun lExtensionSuitLaBoite() {
        val e = ensembles()
        assertEquals(53, ImpressionCarte.numero("Fro", null, e))
        assertEquals(76, ImpressionCarte.numero("siwen", 7, e))
        assertEquals(79, ImpressionCarte.numero("Bam", null, e))
        assertEquals(104, ImpressionCarte.numero("zwielef", 12, e))
    }

    @Test
    fun lesBoitesDeNiveauSuiventLExtension() {
        val e = ensembles()
        assertEquals(105, ImpressionCarte.numero("Fra", null, e))
        assertEquals(156, ImpressionCarte.numero("uechtzéng", 18, e))
        assertEquals(157, ImpressionCarte.numero("Box", null, e))
        assertEquals(208, ImpressionCarte.numero("honnert", 100, e))
    }

    /** Idée 5 : la carte imprime son numéro dans sa boîte, sur le total de la boîte. */
    @Test
    fun laCarteDitSonNumeroDansSaBoite() {
        val e = ensembles()
        assertEquals(1 to 52, ImpressionCarte.numeroEdition("Kaz", null, e))
        assertEquals(1 to 52, ImpressionCarte.numeroEdition("Fro", null, e))
        assertEquals(27 to 52, ImpressionCarte.numeroEdition("Bam", null, e))
        assertEquals(52 to 52, ImpressionCarte.numeroEdition("honnert", 100, e))
        assertEquals("027/052", ImpressionCarte.numeroImprime(27 to 52))
        assertNull(ImpressionCarte.numeroEdition("Fierkelsmaart", null, e))
        // Une boîte absente ne change pas le numéro des autres.
        assertEquals(27 to 52, ImpressionCarte.numeroEdition("Bam", null, e - "B1"))
    }

    @Test
    fun horsCollectionPasDeNumero() {
        val e = ensembles()
        assertNull("la carte promo n'est pas numérotée", ImpressionCarte.numero("Fierkelsmaart", null, e))
        assertNull(ImpressionCarte.numero("Waasser", null, e))
        // Un numéral se reconnaît à sa valeur, pas à sa seule forme.
        assertNull(ImpressionCarte.numero("eent", null, e))
    }

    @Test
    fun unEnsembleManquantNeDecalePasLesNumeros() {
        val e = ensembles() - "B1"
        assertNull(ImpressionCarte.numero("Fro", null, e))
    }

    private fun paquets(): Map<String, List<Pair<String, Int>>> {
        val racine = JSONObject(File("src/main/assets/cartes_imprimees.json").readText()).getJSONObject("ensembles")
        return racine.keys().asSequence().associateWith { id ->
            val liste = racine.getJSONObject(id).getJSONArray("paquets")
            (0 until liste.length()).map { k -> liste.getJSONArray(k).let { it.getString(0) to it.getInt(1) } }
        }
    }

    @Test
    fun leMedaillonDitLePaquet() {
        val e = ensembles()
        val p = paquets()
        assertEquals(ImpressionCarte.Paquet.DEIEREN, ImpressionCarte.paquet("Kaz", null, e, p))
        assertEquals(ImpressionCarte.Paquet.DEIEREN, ImpressionCarte.paquet("dräi", 3, e, p))
        assertEquals(ImpressionCarte.Paquet.IESSEN, ImpressionCarte.paquet("Ënn", null, e, p))
        assertEquals(ImpressionCarte.Paquet.IESSEN, ImpressionCarte.paquet("sechs", 6, e, p))
        assertEquals(ImpressionCarte.Paquet.SCHOUL, ImpressionCarte.paquet("Buch", null, e, p))
        assertEquals(ImpressionCarte.Paquet.SCHOUL, ImpressionCarte.paquet("néng", 9, e, p))
        assertEquals(ImpressionCarte.Paquet.NATUR, ImpressionCarte.paquet("Reen", null, e, p))
        assertEquals(ImpressionCarte.Paquet.NATUR, ImpressionCarte.paquet("zwielef", 12, e, p))
        assertEquals(ImpressionCarte.Paquet.FIERKELSMAART, ImpressionCarte.paquet("Fierkelsmaart", null, e, p))
        assertEquals(ImpressionCarte.Paquet.DOHEEM_A1, ImpressionCarte.paquet("Fra", null, e, p))
        assertEquals(ImpressionCarte.Paquet.DOBAUSSEN_A1, ImpressionCarte.paquet("uechtzéng", 18, e, p))
        assertEquals(ImpressionCarte.Paquet.DOHEEM_A2, ImpressionCarte.paquet("Haus", null, e, p))
        assertEquals(ImpressionCarte.Paquet.DOBAUSSEN_A2, ImpressionCarte.paquet("honnert", 100, e, p))
        assertNull(ImpressionCarte.paquet("Waasser", null, e, p))
    }

    @Test
    fun lesPaquetsCouvrentChaqueEnsembleEtPortentUnEmbleme() {
        val e = ensembles()
        for ((id, liste) in paquets()) {
            assertEquals("les paquets de $id ne couvrent pas ses cartes", e.getValue(id).size, liste.sumOf { it.second })
            for ((nom, _) in liste) assertTrue("paquet $nom sans emblème", ImpressionCarte.Paquet.deNom(nom) != null)
        }
    }

    @Test
    fun chaqueCarteDeLaCollectionASonPropreNumero() {
        val e = ensembles()
        val cles = ImpressionCarte.COLLECTION.flatMap { id ->
            assertTrue("ensemble $id absent de cartes_imprimees.json", id in e)
            e.getValue(id)
        }
        assertEquals("une carte figure dans deux ensembles", cles.size, cles.toSet().size)
        val numeros = cles.map { cle ->
            val (forme, nombre) = cle.split('#').let { it[0] to it.getOrNull(1)?.toInt() }
            ImpressionCarte.numero(forme, nombre, e)
        }
        assertEquals((1..cles.size).toList(), numeros)
    }
}
