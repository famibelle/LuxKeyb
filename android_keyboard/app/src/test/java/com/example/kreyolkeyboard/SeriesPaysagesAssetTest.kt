package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Champ
import com.example.kreyolkeyboard.carnet.Lieu
import com.example.kreyolkeyboard.carnet.Rarete
import com.example.kreyolkeyboard.carnet.Series
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * La série des paysages est complétable, case par case, dans chaque langue.
 *
 * Une case est un lieu (le champ du mot) à une heure (sa rareté). Une série
 * qu'on ne peut pas finir est pire que pas de série : le joueur la croit à sa
 * portée et s'y use. La preuve passe par Wuertplaz seul, le jeu qui se joue
 * sans connaître la langue, et dont les grilles sont fixes : chaque case doit
 * y être atteinte par au moins [PLANCHER] mots, pour qu'une grille écartée par
 * le filtre de neutralité ne suffise pas à la fermer.
 *
 * Le calcul refait celui de la carte : la forme gagnée remonte à son
 * représentant de famille (`TranslationDictionary.fiche`), qui donne son champ
 * (`Armorial`), et son rang dans le vivier du LOD donne sa rareté.
 */
class SeriesPaysagesAssetTest {

    private fun actif(nom: String): JSONObject = JSONObject(File("src/main/assets/$nom").readText())

    private val representant: Map<String, String> by lazy {
        val r = HashMap<String, String>()
        val familles = actif("luxemburgish_familles.json").getJSONObject("familles")
        for (tete in familles.keys()) {
            r[tete] = tete
            for (forme in familles.getString(tete).split(" ")) if (forme.isNotEmpty()) r.putIfAbsent(forme, tete)
        }
        r
    }

    private val champs: Map<String, Champ?> by lazy {
        val b = actif("luxemburgish_blasons.json").getJSONObject("blasons")
        b.keys().asSequence().associateWith { Champ.parId(b.getJSONObject(it).optString("c").ifEmpty { null }) }
    }

    /** Le rang qui fait la rareté des cartes : celui du vivier du LOD (73.0.0). */
    private val rangs: Map<String, Int> by lazy {
        val d = actif("luxemburgish_vivier.json").getJSONArray("rangs")
        HashMap<String, Int>().also { m -> for (i in 0 until d.length()) d.getJSONArray(i).let { m.putIfAbsent(it.getString(0), it.getInt(1)) } }
    }

    private fun cases(asset: String): Map<String, Int> {
        val compte = HashMap<String, Int>()
        val grilles = actif(asset).getJSONArray("grilles")
        val vus = HashSet<String>()
        for (g in 0 until grilles.length()) {
            val mots = grilles.getJSONObject(g).getJSONArray("mots")
            for (i in 0 until mots.length()) {
                val forme = mots.getJSONObject(i).getString("f")
                if (!vus.add(forme)) continue
                val tete = representant[forme] ?: forme
                val champ = champs[tete]
                // Une carte gagnée depuis la grille de 9 × 3 : son lieu est
                // tiré sur son représentant parmi les trois du champ.
                val rarete = Rarete.pourRang(rangs[forme])
                val cle = Series.cleDePaysage(Lieu.pour(champ, tete, rarete), rarete)
                compte[cle] = (compte[cle] ?: 0) + 1
            }
        }
        return compte
    }

    @Test
    fun lAlbumCompteQuatreVingtDixCasesDistinctes() {
        // Le premier lieu de chacun des neuf champs (avec la ville des mots
        // sans champ) aux quatre heures, les dix-huit autres sans la nuit.
        assertEquals(90, Series.PAYSAGES.size)
        assertEquals(90, Series.PAYSAGES.toSet().size)
        Series.PAYSAGES.forEach { assertTrue(it, Series.paysageDe(it) != null) }
    }

    @Test
    fun chaqueLieuSaitDeQuelChampIlEstLaFenetre() {
        Lieu.ALBUM.forEach { assertTrue(it.name, it in Lieu.choix(it.champ())) }
        // Le premier lieu de chaque champ reste celui d'avant la deuxième vague.
        (Champ.values().toList() + null).forEach { assertEquals(Lieu.de(it), Lieu.choix(it)[0]) }
    }

    /**
     * Une rangée par lieu, chaque heure dans sa colonne : la nuit d'un lieu
     * qui n'en a pas reste une place vide, et deux lieux par rangée sur un
     * écran à huit colonnes.
     */
    @Test
    fun lAlbumSeRangeUneRangeeParLieu() {
        val emplacements = Series.PAYSAGES.map { com.example.kreyolkeyboard.carnet.Emplacement<String>(it, emptyList()) }
        val rangees = Series.rangees(com.example.kreyolkeyboard.carnet.Serie.PAYSAGES, emplacements, 4)
        assertEquals(27, rangees.size)
        rangees.forEach { r ->
            assertEquals(4, r.size)
            val cases = r.filterNotNull().map { Series.paysageDe(it.cle)!! }
            assertEquals(1, cases.map { it.first }.toSet().size)
            cases.forEach { (_, rarete) -> assertEquals(r.indexOfFirst { e -> e != null && Series.paysageDe(e.cle)!!.second == rarete }, rarete.ordinal) }
            assertEquals(cases.first().first in Lieu.ALBUM_SANS_NUIT, r[3] == null)
        }
        assertEquals(14, Series.rangees(com.example.kreyolkeyboard.carnet.Serie.PAYSAGES, emplacements, 8).size)
    }

    /**
     * La grille de 9 × 3 : trois lieux par champ et pour la ville, chaque lieu
     * dans un seul champ, et tous les lieux dans l'album.
     */
    @Test
    fun chaqueChampATroisLieuxEtChaqueLieuUnChamp() {
        val champs = Champ.values().toList() + null
        champs.forEach { assertEquals("$it", 3, Lieu.choix(it).size) }
        assertEquals(27, champs.flatMap { Lieu.choix(it) }.toSet().size)
        assertEquals(Lieu.values().toSet(), Lieu.ALBUM.toSet())
        assertEquals(18, Lieu.ALBUM_SANS_NUIT.size)
        // Le Breedewee, lieu des cartes imprimées, est aussi celui de la ville.
        assertTrue(Lieu.BREEDEWEE in Lieu.choix(null))
    }

    /**
     * Une carte gagnée sous la 39.0.0 garde son tirage d'alors : deux lieux
     * au savoir, cinq à la ville. Le tirage de la grille en diffère.
     */
    @Test
    fun leTirageDeLa39EstGarde() {
        val ville39 = setOf(Lieu.STAD, Lieu.PEITRUSDALL, Lieu.WOLLEFSSCHLUCHT, Lieu.PRIEDEGTSTULL, Lieu.DUMONGSHAFF)
        val mots = representant.values.toSet().take(400)
        assertEquals(ville39, mots.map { Lieu.pour39(null, it, Rarete.COMMUN) }.toSet())
        assertEquals(setOf(Lieu.NEIMENSTER, Lieu.HOHLLAY), mots.map { Lieu.pour39(Champ.SAVOIR, it, Rarete.RARE) }.toSet())
        assertEquals(Lieu.choix(null).toSet(), mots.map { Lieu.pour(null, it, Rarete.COMMUN) }.toSet())
        // Les champs que la grille n'a pas touchés gardent aussi leur table.
        assertEquals(Lieu.choix(Champ.VIE).toSet(), mots.map { Lieu.pour39(Champ.VIE, it, Rarete.PEU_COMMUN) }.toSet())
        // La nuit reste au premier lieu, avant comme après.
        assertEquals(Lieu.STAD, Lieu.pour39(null, mots.first(), Rarete.TRES_RARE))
        assertEquals(Lieu.STAD, Lieu.pour(null, mots.first(), Rarete.TRES_RARE))
    }

    @Test
    fun wuertplazRemplitChaqueCaseDansLesQuatreLangues() {
        val manques = ArrayList<String>()
        for (suffixe in listOf("", "_de", "_en", "_pt")) {
            val asset = "luxemburgish_chassecroise$suffixe.json"
            val compte = cases(asset)
            for (cle in Series.PAYSAGES) {
                val n = compte[cle] ?: 0
                if (n < PLANCHER) manques += "$asset : la case $cle n'est atteinte que par $n mots"
            }
        }
        assertTrue(manques.joinToString("\n"), manques.isEmpty())
    }

    private companion object {
        const val PLANCHER = 3
    }
}
