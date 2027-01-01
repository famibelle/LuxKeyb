package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.carnet.Rarete
import com.example.kreyolkeyboard.zuelen.ZuelenSpeller
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * La rareté des cartes du carnet.
 *
 * Elle est lue sur le **rang LOD** d'une forme (73.0.0), la table `rangs` de
 * `luxemburgish_vivier.json` : les mots des manuels A1 et A2 d'abord, puis
 * les plus illustrés d'exemples. Le rang est vérifiable dans le dictionnaire
 * de référence, là où des « points de vie » inventés apprendraient au joueur
 * quelque chose de faux sur sa langue.
 *
 * Les seuils ont été **mesurés sur le vivier réel** avant d'être écrits. Ce
 * test rejoue la mesure sur les actifs livrés : une régénération du
 * dictionnaire ou des grilles qui déplacerait la courbe rendrait toutes les
 * cartes communes, ou toutes très rares, sans que rien d'autre ne le signale.
 */
class CarnetRareteTest {

    private fun rangs(): Map<String, Int> {
        val fichier = File("src/main/assets/luxemburgish_vivier.json")
        assertTrue("luxemburgish_vivier.json manquant", fichier.exists())
        val tableau = JSONObject(fichier.readText()).getJSONArray("rangs")
        val rangs = HashMap<String, Int>(tableau.length())
        for (i in 0 until tableau.length()) {
            val p = tableau.getJSONArray(i)
            rangs.putIfAbsent(p.getString(0), p.getInt(1))
        }
        return rangs
    }

    private fun formesDe(actif: String): Set<String> {
        val fichier = File("src/main/assets/$actif")
        assertTrue("$actif manquant", fichier.exists())
        val grilles = JSONObject(fichier.readText()).getJSONArray("grilles")
        val formes = HashSet<String>()
        for (i in 0 until grilles.length()) {
            val mots = grilles.getJSONObject(i).getJSONArray("mots")
            for (j in 0 until mots.length()) formes.add(mots.getJSONObject(j).getString("f"))
        }
        return formes
    }

    @Test
    fun `les seuils rangent dans l'ordre attendu`() {
        assertEquals(Rarete.COMMUN, Rarete.pourRang(0))
        assertEquals(Rarete.COMMUN, Rarete.pourRang(Rarete.SEUIL_COMMUN - 1))
        assertEquals(Rarete.PEU_COMMUN, Rarete.pourRang(Rarete.SEUIL_COMMUN))
        assertEquals(Rarete.PEU_COMMUN, Rarete.pourRang(Rarete.SEUIL_PEU_COMMUN - 1))
        assertEquals(Rarete.RARE, Rarete.pourRang(Rarete.SEUIL_PEU_COMMUN))
        assertEquals(Rarete.RARE, Rarete.pourRang(Rarete.SEUIL_RARE - 1))
        assertEquals(Rarete.TRES_RARE, Rarete.pourRang(Rarete.SEUIL_RARE))
    }

    /**
     * Un mot que le dictionnaire de fréquences ne connaît pas est le plus rare
     * de tous, et non le plus commun : c'est la lecture juste, et le repli sûr
     * si un jour un jeu alimentait le carnet depuis le vivier du LOD, dont les
     * formes n'ont pas de fréquence de corpus.
     */
    @Test
    fun `un rang inconnu est traite comme le plus rare`() {
        assertEquals(Rarete.TRES_RARE, Rarete.pourRang(null))
    }

    /**
     * La courbe doit rester celle d'un jeu de cartes : le commun domine, la
     * dernière catégorie se mérite. Mesuré au moment de l'écriture sur les
     * 1 963 formes de Wuertplaz : 37 / 34 / 20 / 8 %. Depuis la 79.0.0 les
     * niveaux Facile et Normal ne donnent que des communs, par décision du
     * propriétaire : 81 / 10 / 7 / 2 %, et le plafond du commun est à 85 %.
     */
    @Test
    fun `la courbe de rarete de Wuertplaz reste jouable`() {
        val rangs = rangs()
        val formes = formesDe("luxemburgish_chassecroise.json")
        assertTrue("vivier Wuertplaz trop maigre: ${formes.size}", formes.size >= 1000)

        val parts = formes.groupingBy { Rarete.pourRang(rangs[it]) }.eachCount()
        fun pourcent(r: Rarete) = (parts[r] ?: 0) * 100 / formes.size

        assertTrue(
            "le commun doit dominer sans tout prendre (${pourcent(Rarete.COMMUN)} %)",
            pourcent(Rarete.COMMUN) in 20..85
        )
        assertTrue(
            "le très rare doit rester une trouvaille (${pourcent(Rarete.TRES_RARE)} %)",
            pourcent(Rarete.TRES_RARE) in 2..20
        )
        Rarete.values().forEach {
            assertTrue(
                "aucun palier ne doit être vide : ${it.libelle}",
                (parts[it] ?: 0) > 0
            )
        }
    }

    /**
     * Les mêmes seuils appliqués à Kräizwuert. Depuis la 73.2.0 ses niveaux
     * sont bornés sur le rang du LOD (manuels A1-A2, 3 000, 9 000) : aucune de
     * ses réponses n'est très rare, par construction — un mot qu'on ne connaît
     * pas ne se devine pas à sa définition. Les trois autres paliers doivent
     * exister. Le commun y fait 78 % des mots depuis la répartition par
     * niveau de la 79.0.0 ; plafond à 85 %, comme Wuertplaz.
     */
    @Test
    fun `les memes seuils tiennent pour le vivier de Kraizwuert`() {
        val rangs = rangs()
        val formes = formesDe("luxemburgish_crossword.json")
        val parts = formes.groupingBy { Rarete.pourRang(rangs[it]) }.eachCount()
        listOf(Rarete.COMMUN, Rarete.PEU_COMMUN, Rarete.RARE).forEach {
            assertTrue(
                "aucun de ces paliers ne doit être vide : ${it.name}",
                (parts[it] ?: 0) > 0
            )
        }
        assertEquals("Kräizwuert ne demande aucun mot très rare", 0, parts[Rarete.TRES_RARE] ?: 0)
        assertTrue(
            "le commun ne doit pas tout absorber",
            (parts[Rarete.COMMUN] ?: 0) * 100 / formes.size <= 85
        )
    }

    /**
     * Le piège que `TranslationDictionary.fiche` doit éviter, documenté sur
     * les données réelles.
     *
     * Une carte affiche **la forme rencontrée**, elle doit donc afficher la
     * glose de cette forme-là. Prendre celle du représentant de sa famille
     * présentait le substantif « Notze » (utilité) sous la glose du verbe
     * « notzen » (profiter de) — le même piège que « rout », rouge et non
     * « se reposer ». Ce test vérifie que la table livrée contient bien des
     * formes dans ce cas : si elle cessait d'en contenir, la règle deviendrait
     * gratuite, et quelqu'un pourrait la retirer sans rien casser en apparence.
     */
    @Test
    fun `des formes ont leur propre glose distincte de leur famille`() {
        val traductions = File("src/main/assets/luxemburgish_translations.json")
        val familles = File("src/main/assets/luxemburgish_familles.json")
        assertTrue("actifs de traduction manquants", traductions.exists() && familles.exists())

        val gloses = JSONObject(traductions.readText()).getJSONObject("translations")
        val tableFamilles = JSONObject(familles.readText()).getJSONObject("familles")

        var divergentes = 0
        val cles = tableFamilles.keys()
        while (cles.hasNext()) {
            val representant = cles.next()
            val gloseRepresentant = gloses.optString(representant, "")
            if (gloseRepresentant.isEmpty()) continue
            for (forme in tableFamilles.getString(representant).split(" ")) {
                if (forme.isEmpty()) continue
                val propre = gloses.optString(forme, "")
                if (propre.isNotEmpty() && propre != gloseRepresentant) divergentes++
            }
        }

        assertTrue(
            "aucune forme ne diverge de son représentant : la règle de " +
                "priorité de glose serait sans objet ($divergentes)",
            divergentes >= 1000
        )
    }

    /**
     * La lecture de la rareté d'un numéral, mesurée sur l'actif livré.
     *
     * Ce test justifie l'existence de [Rarete.pourNombre]. Jusqu'à la 72, le
     * corpus ne connaissait presque aucun composé. Le LOD (73.0.0) les connaît
     * tous, mais son rang suit les manuels et le nombre d'exemples, pas ce
     * que l'orthographe demande : « zwee » y est peu commun, « honnert » très
     * rare. Lus par rang, les nombres les plus simples ne seraient presque
     * jamais communs, à rebours de ce que Zuelwuert enseigne.
     */
    @Test
    fun `le rang LOD ne dit pas la difficulte d'un numeral`() {
        val rangs = rangs()
        val simples = (0..19).map { ZuelenSpeller.enLettres(it) } + ZuelenSpeller.enLettres(ZuelenSpeller.MAXIMUM)
        val communsParRang = simples.count { Rarete.pourRang(rangs[it]) == Rarete.COMMUN }
        assertTrue(
            "le rang LOD rendrait communs $communsParRang des ${simples.size} nombres simples : " +
                "relire Rarete.pourNombre, la lecture par rang serait peut-être devenue la bonne",
            communsParRang <= simples.size / 2
        )
    }

    /**
     * Les quatre paliers d'un numéral suivent ce que son orthographe demande :
     * forme isolée, dizaine ronde, composé à liaison « an », composé où la
     * règle d'Eifel fait tomber le n.
     */
    @Test
    fun `la rarete d'un numeral suit son orthographe`() {
        assertEquals(Rarete.COMMUN, Rarete.pourNombre(8))
        assertEquals(Rarete.COMMUN, Rarete.pourNombre(19))
        assertEquals(Rarete.COMMUN, Rarete.pourNombre(ZuelenSpeller.MAXIMUM))
        assertEquals(Rarete.PEU_COMMUN, Rarete.pourNombre(20))
        assertEquals(Rarete.PEU_COMMUN, Rarete.pourNombre(90))
        // 21 = een + an + zwanzeg : le n de liaison se maintient.
        assertEquals(Rarete.RARE, Rarete.pourNombre(21))
        assertEquals(Rarete.RARE, Rarete.pourNombre(99))
        // 56 = sechs + a + fofzeg : la règle d'Eifel fait tomber le n.
        assertEquals(Rarete.TRES_RARE, Rarete.pourNombre(56))
        assertEquals(Rarete.TRES_RARE, Rarete.pourNombre(42))
        // Hors bornes, le repli commun à tout le carnet.
        assertEquals(Rarete.TRES_RARE, Rarete.pourNombre(-1))
        assertEquals(Rarete.TRES_RARE, Rarete.pourNombre(1000))
    }

    /**
     * La courbe des numéraux doit rester jouable elle aussi : Zuelwuert tire
     * les cent un nombres de 0 à 100, et aucun palier ne doit y être vide ni
     * tout absorber.
     */
    @Test
    fun `la courbe de rarete de Zuelwuert reste jouable`() {
        val produits = com.example.kreyolkeyboard.carnet.Series.NOMBRES
        val parts = produits.groupingBy { Rarete.pourNombre(it) }.eachCount()
        Rarete.values().forEach {
            assertTrue(
                "aucun palier ne doit être vide : ${it.libelle}",
                (parts[it] ?: 0) > 0
            )
        }
        Rarete.values().forEach {
            assertTrue(
                "aucun palier ne doit tout absorber : ${it.libelle}",
                (parts[it] ?: 0) * 100 / produits.size <= 50
            )
        }
    }

    /**
     * Les identifiants des jeux sont **la clé de stockage** d'une carte : les
     * renommer relirait les carnets déjà collectés comme des cartes sans
     * provenance. Ce test les fige, et vérifie qu'aucun doublon n'existe.
     */
    @Test
    fun `les identifiants de jeu sont uniques et stables`() {
        val ids = JeuCarte.values().map { it.id }
        assertEquals(16, ids.size)
        assertEquals(16, ids.toSet().size)
        assertEquals(
            listOf("ws", "wm", "wr", "wl", "zw", "kw", "wp", "ac", "cd", "pp", "ak", "mj", "sp", "vy", "fu", "sm"),
            ids
        )
        assertEquals(
            "la bienvenue, le cadeau, le papier, l'Avent, le mot du jour, la surprise " +
                "et la trouvaille du voyage ne sont pas des jeux",
            9, JeuCarte.JEUX.size
        )
        JeuCarte.values().forEach {
            assertEquals("l'identifiant reste court", 2, it.id.length)
            assertEquals(it, JeuCarte.parId(it.id))
        }
        assertTrue("un identifiant inconnu ne doit rien résoudre", JeuCarte.parId("xx") == null)
    }

    /**
     * Un jeu doit se reconnaître à son emoji et à sa couleur : ce sont les
     * deux seules choses qui disent d'où vient une carte, sur la vignette du
     * carnet comme au dos de la pochette.
     */
    @Test
    fun `chaque jeu se distingue a l'oeil`() {
        assertEquals(16, JeuCarte.values().map { it.emoji }.toSet().size)
        assertEquals(16, JeuCarte.values().map { it.couleur }.toSet().size)
        assertEquals(16, JeuCarte.values().map { it.nom }.toSet().size)
    }

    /**
     * Le symbole et la couleur doivent différer d'un palier à l'autre : c'est
     * tout ce qui distingue les cartes une fois posées côte à côte dans la
     * grille du carnet.
     */
    @Test
    fun `chaque palier se distingue a l'oeil`() {
        assertEquals(4, Rarete.values().size)
        assertEquals(4, Rarete.values().map { it.symbole }.toSet().size)
        assertEquals(4, Rarete.values().map { it.couleur }.toSet().size)
        assertEquals(4, Rarete.values().map { it.libelle }.toSet().size)
    }

    /**
     * L'insigne se lit **sans couleur**.
     *
     * C'est la seule marque de rareté qui survive à une vision déficiente : le
     * vert de *Peu commun* et le bleu-gris de *Commun* se confondent en
     * deutéranopie, et la vignette n'a pas la place d'un libellé. Compter des
     * symboles marche pour tout le monde — encore faut-il que le compte soit
     * différent d'un palier à l'autre, ce que ce test fige.
     */
    @Test
    fun `l'insigne compte les paliers sans recourir a la couleur`() {
        assertEquals(4, Rarete.values().map { it.insigne }.toSet().size)
        Rarete.values().forEachIndexed { rang, palier ->
            assertEquals(
                "le nombre de symboles doit suivre le palier",
                rang + 1,
                palier.insigne.length / palier.symbole.length
            )
            assertTrue(
                "l'insigne ne répète que le symbole du palier",
                palier.insigne.startsWith(palier.symbole)
            )
        }
        assertEquals("●", Rarete.COMMUN.insigne)
        assertEquals("✦✦✦✦", Rarete.TRES_RARE.insigne)
    }

    /**
     * Un seul palier de bascule pour toutes les marques de rareté.
     *
     * Le coin coupé, le double filet du cadre, l'ombre portée, le halo de la
     * pochette et l'éclat d'arrivée se déclenchent tous sur `distinguee`. Le
     * jour où l'un d'eux se met à tester `== TRES_RARE` de son côté, une carte
     * gagnera le coin sans le halo, et cela se lira comme un bug plutôt que
     * comme une distinction. Ce test fige les deux paliers concernés.
     */
    @Test
    fun `les marques de rarete s'allument au meme palier`() {
        assertEquals(
            listOf(Rarete.RARE, Rarete.TRES_RARE),
            Rarete.values().filter { it.distinguee }
        )
    }

    @Test
    fun `l'intensite de la gemme croit avec le rang, a travers les paliers`() {
        val rangs = intArrayOf(0, 1, 500, 2999, 3000, 5000, 6499, 6500, 8999, 9000, 15_000, 29_999, 30_000, 38_000)
        var precedent = -1f
        for (r in rangs) {
            val v = Rarete.intensitePourRang(r)
            assertTrue("intensité hors de [0, 1] au rang $r : $v", v in 0f..1f)
            assertTrue("l'intensité recule au rang $r : $v < $precedent", v >= precedent)
            precedent = v
        }
        assertEquals(0f, Rarete.intensitePourRang(0), 1e-6f)
        assertEquals(1f, Rarete.intensitePourRang(30_000), 1e-6f)
        assertEquals("hors corpus", 1f, Rarete.intensitePourRang(null), 1e-6f)
    }

    @Test
    fun `chaque palier occupe sa plage d'intensite`() {
        // Un mot juste sous le seuil d'un palier n'est jamais plus vif qu'un mot
        // juste au-dessus : la gemme ne doit pas contredire le métal.
        for (seuil in intArrayOf(Rarete.SEUIL_COMMUN, Rarete.SEUIL_PEU_COMMUN, Rarete.SEUIL_RARE)) {
            assertTrue(
                Rarete.intensitePourRang(seuil - 1) <= Rarete.intensitePourRang(seuil)
            )
        }
    }

    @Test
    fun `l'intensite d'un numeral suit son palier`() {
        var precedent = -1f
        for (r in Rarete.values()) {
            val v = Rarete.intensitePourPalier(r)
            assertTrue(v > precedent)
            precedent = v
        }
    }
}
