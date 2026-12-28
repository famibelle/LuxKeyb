package com.example.kreyolkeyboard

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs

/**
 * Chaque grille de Kräizwuert et de Wuertplaz tient la répartition de mots de
 * son niveau (79.0.0), à un mot près par tranche, dans les quatre langues :
 *
 * |           | A1   | A2   | courants | rares |
 * |-----------|------|------|----------|-------|
 * | Facile    | 80 % | 20 % |          |       |
 * | Normal    | 20 % | 50 % | 30 %     |       |
 * | Difficile | 10 % | 20 % | 40 %     | 30 %  |
 *
 * A1 et A2 sont les mots des manuels tels que le LOD les marque, « courants »
 * les autres mots des 3 000 premiers rangs. Les rares vont jusqu'au rang 9 000
 * dans Kräizwuert, 10 500 dans Wuertplaz, qui remplit la nuit de l'album.
 */
class RepartitionNiveauxTest {

    private fun actif(nom: String) = JSONObject(File("src/main/assets/$nom").readText())

    private val vivier by lazy { actif("luxemburgish_vivier.json") }
    private val manuel by lazy {
        val t = vivier.getJSONArray("mots")
        (0 until t.length()).associate { t.getJSONArray(it).let { m -> m.getString(0) to m.getInt(2) } }
    }
    private val rangs by lazy {
        val t = vivier.getJSONArray("rangs")
        (0 until t.length()).associate { t.getJSONArray(it).let { m -> m.getString(0) to m.getInt(1) } }
    }

    private val parts = mapOf(
        1 to listOf(0.80, 0.20, 0.0, 0.0),
        2 to listOf(0.20, 0.50, 0.30, 0.0),
        3 to listOf(0.10, 0.20, 0.40, 0.30)
    )

    /** 0 : A1, 1 : A2, 2 : courant, 3 : rare. */
    private fun tranche(mot: String, rangMax: Int): Int {
        val niveau = manuel[mot] ?: error("« $mot » hors du vivier")
        val rang = rangs.getValue(mot)
        return when {
            niveau <= 1 -> niveau
            rang < 3000 -> 2
            else -> 3.also { assertTrue("« $mot » au rang $rang", rang <= rangMax) }
        }
    }

    private fun mots(grille: JSONObject) = grille.getJSONArray("mots").let { m ->
        (0 until m.length()).map { m.getJSONObject(it).getString("f") }
    }

    private fun verifier(jeu: String, rangMax: Int) {
        for (langue in listOf("", "_de", "_en", "_pt")) {
            val nom = "luxemburgish_$jeu$langue.json"
            val grilles = actif(nom).getJSONArray("grilles")
            for (i in 0 until grilles.length()) {
                val grille = grilles.getJSONObject(i)
                val mots = mots(grille)
                val compte = mots.groupingBy { tranche(it, rangMax) }.eachCount()
                parts.getValue(grille.getInt("l")).forEachIndexed { t, part ->
                    val n = compte[t] ?: 0
                    if (part == 0.0) assertEquals("$nom, grille $i : tranche $t interdite à ce niveau", 0, n)
                    else assertTrue("$nom, grille $i : $n mots de la tranche $t sur ${mots.size}", abs(n - part * mots.size) <= 1.0 + 1e-9)
                }
            }
        }
    }

    @Test
    fun `chaque grille de Kraizwuert suit la repartition de son niveau`() = verifier("crossword", 8999)

    @Test
    fun `chaque grille de Wuertplaz suit la repartition de son niveau`() = verifier("chassecroise", 10500)

    /**
     * Les cartes que le magazine annonce « à gagner dans » un jeu y sont, dans
     * une grille que le filtre de neutralité ne retire pas.
     */
    @Test
    fun `les cartes annoncees par le magazine sont dans les grilles`() {
        val motif = Regex("""^carte_du_numero\('([^']+)', (?:'[^']*'|"[^"]*"), '(\w+)'""", RegexOption.MULTILINE)
        val promis = File("../../magazine").walk().maxDepth(2).filter { it.name == "construire.py" }
            .flatMap { f -> motif.findAll(f.readText()).map { it.groupValues[1] to it.groupValues[2] } }.toList()
        assertTrue("aucune carte lue dans le magazine", promis.size >= 28)
        val gagnables = promis.map { it.second }.toSet().associateWith { jeu ->
            val grilles = actif("luxemburgish_$jeu.json").getJSONArray("grilles")
            (0 until grilles.length()).map { mots(grilles.getJSONObject(it)) }
                .filter { g -> g.none(MotsEcartes::estEcarte) }.flatten().toSet()
        }
        val absents = promis.filter { (mot, jeu) -> mot !in gagnables.getValue(jeu) }
        assertTrue("annoncés par le magazine et introuvables : $absents", absents.isEmpty())
    }
}
