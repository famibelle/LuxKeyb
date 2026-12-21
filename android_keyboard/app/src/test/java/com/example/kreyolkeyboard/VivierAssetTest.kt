package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Rarete
import com.example.kreyolkeyboard.carnet.Vivier
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Le vivier LOD (`luxemburgish_vivier.json`, 73.0.0) : les mots des jeux et
 * le rang qui fait la rareté des cartes.
 *
 * Ce qui casserait sans bruit :
 *
 * - un vivier maigre (une source du LOD manquée) : les jeux tireraient
 *   toujours les mêmes mots, et le mot du jour épuiserait ses bandes ;
 * - un ordre perdu : le niveau A1 doit venir avant l'A2, l'A2 avant le reste,
 *   sinon le mot du jour et les niveaux faciles sortiraient des mots rares ;
 * - une table de rangs non triée : [com.example.kreyolkeyboard.carnet.Carnet]
 *   la balaye en gardant le premier rang vu d'une forme ;
 * - une forme fléchie sans rang : une carte « Haiser » gagnée avant la 73
 *   deviendrait très rare alors que « Haus » est commun.
 */
class VivierAssetTest {

    private val texte by lazy {
        val f = File("src/main/assets/luxemburgish_vivier.json")
        assertTrue("luxemburgish_vivier.json manquant — lancez Dictionnaires/generate_vivier_lod.py", f.exists())
        f.readText()
    }

    @Test
    fun lesMotsVontDuPlusElementaireAuPlusRare() {
        val mots = Vivier.lire(texte)
        assertEquals(JSONObject(texte).getInt("count"), mots.size)
        assertTrue("vivier trop maigre : ${mots.size}", mots.size >= 12_000)
        assertTrue("au moins 600 mots du manuel A1", mots.count { it.niveau == 0 } >= 600)
        // Les niveaux ne redescendent jamais.
        assertEquals(mots.map { it.niveau }.sorted(), mots.map { it.niveau })
        assertTrue(mots.all { it.nature in "nvad" && it.exemples >= 1 && it.forme.all(Char::isLetter) })
        assertEquals("une forme n'apparaît qu'une fois", mots.size, mots.map { it.forme }.toSet().size)
        // Des mots que tout débutant rencontre, au palier commun.
        val formes = mots.map { it.forme }
        for (m in listOf("Waasser", "Schoul", "schwätzen")) {
            assertTrue("$m est dans le vivier", m in formes)
        }
    }

    @Test
    fun lesRangsSontTriesEtCouvrentLesFormesFlechies() {
        val rangs = JSONObject(texte).getJSONArray("rangs")
        assertTrue(rangs.length() > 30_000)
        var avant = -1
        val par = HashMap<String, Int>()
        for (i in 0 until rangs.length()) {
            val p = rangs.getJSONArray(i)
            val r = p.getInt(1)
            assertTrue("rangs triés : ${p}", r >= avant)
            avant = r
            par.putIfAbsent(p.getString(0), r)
        }
        assertEquals("« Haiser » prend le rang de « Haus »", par["Haus"], par["Haiser"])
        assertEquals(Rarete.COMMUN, Rarete.pourRang(par["Schoul"]))
        assertEquals(Rarete.COMMUN, Rarete.pourRang(par["Kanner"]))
    }
}
