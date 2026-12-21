package com.example.kreyolkeyboard.chemin

import com.example.kreyolkeyboard.carnet.Essentiels
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Chaque niveau à thème du chemin doit pouvoir se jouer : assez de questions
 * de Wuertlück dont la réponse est du thème, à la difficulté du niveau, et
 * assez de mots du thème pour Wuertmix à chacune de ses trois longueurs (le
 * chemin n'y fixe pas la difficulté). Une régénération des actifs qui casse
 * un thème se voit ici, pas chez le joueur.
 */
class CheminThemesAssetTest {

    private val listes by lazy {
        listOf("luxemburgish_essentiels.json", "luxemburgish_niveau_a1.json", "luxemburgish_niveau_a2.json")
            .map { Essentiels.lire(File("src/main/assets/$it").readText()) }
    }

    /** (niveau 1 à 3, réponse) des questions de Wuertlück. */
    private val cloze by lazy {
        val items = JSONObject(File("src/main/assets/luxemburgish_cloze.json").readText()).getJSONArray("items")
        List(items.length()) { items.getJSONObject(it).let { o -> o.getInt("l") to o.getString("a").lowercase() } }
    }

    private val traduits by lazy {
        val t = JSONObject(File("src/main/assets/luxemburgish_translations.json").readText()).getJSONObject("translations")
        t.keys().asSequence().toSet()
    }

    private val niveauxAThemes get() = Chemin.NIVEAUX.filter { it.theme != null }

    @Test
    fun seulsWuertlueckEtWuertmixOntDesThemesEtLePremierNiveauNEnAPas() {
        assertNull(Chemin.NIVEAUX.first().theme)
        assertTrue(niveauxAThemes.size >= 12)
        niveauxAThemes.forEach {
            assertTrue("niveau ${it.numero}", it.jeu == Chemin.JeuDuChemin.WUERTLUECK || it.jeu == Chemin.JeuDuChemin.WUERTMIX)
        }
        Chemin.NIVEAUX.filter { it.jeu == Chemin.JeuDuChemin.WUERTLUECK || it.jeu == Chemin.JeuDuChemin.WUERTMIX }
            .drop(1).forEach { assertTrue("niveau ${it.numero} sans thème", it.theme != null) }
    }

    @Test
    fun chaqueThemeAUnTitreSansNumeroDansLesCinqLangues() {
        niveauxAThemes.map { it.theme!! }.distinct().forEach { id ->
            for (l in listOf("fr", "en", "de", "lb", "pt")) {
                val titre = ThemesDuChemin.titreDans(listes, id, l)
                assertFalse("« $id » en $l : $titre", titre == id || titre.last().isDigit())
            }
        }
        assertEquals("Manger et boire", ThemesDuChemin.titreDans(listes, "repas", "fr"))
    }

    @Test
    fun chaqueNiveauDeWuertlueckADeQuoiRemplirSonObjectif() {
        niveauxAThemes.filter { it.jeu == Chemin.JeuDuChemin.WUERTLUECK }.forEach { n ->
            val mots = ThemesDuChemin.formesDans(listes, n.theme!!).map { it.lowercase() }.toSet()
            val questions = cloze.count { (l, a) -> l == n.palier.ordinal + 1 && a in mots }
            assertTrue("niveau ${n.numero} (${n.theme}) : $questions questions", questions >= 6)
        }
    }

    @Test
    fun chaqueNiveauDeWuertmixADesMotsAChaqueLongueur() {
        val longueurs = listOf(4..5, 5..7, 7..10)
        niveauxAThemes.filter { it.jeu == Chemin.JeuDuChemin.WUERTMIX }.forEach { n ->
            val formes = ThemesDuChemin.formesDans(listes, n.theme!!)
                .filter { !Essentiels.estExpression(it) && it in traduits }
            longueurs.forEach { r ->
                val k = formes.count { it.length in r }
                assertTrue("niveau ${n.numero} (${n.theme}) : $k mots de $r lettres", k >= 5)
            }
        }
    }

    @Test
    fun lesThemesVoisinsSeFondent() {
        val sante = ThemesDuChemin.formesDans(listes, "sante").toSet()
        assertTrue(ThemesDuChemin.formesDans(listes, "corps").all { it in sante })
    }
}
