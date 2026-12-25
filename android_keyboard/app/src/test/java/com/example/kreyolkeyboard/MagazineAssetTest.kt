package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.magazine.LecteurMagazine
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Contrôles de la liste des numéros du magazine (`magazine.json`) et de ce
 * dont le lecteur dépend.
 *
 * Trois régressions passeraient sans rien casser à la compilation :
 *
 * - **une couverture absente** laisse une case vide dans la liste, et rien ne
 *   le dit : `Magazine.couverture` rend `null` exprès pour ne pas faire tomber
 *   l'écran ;
 * - **`telephone-page.js` oublié dans l'APK** laisse le lecteur afficher la
 *   page A4 entière, c'est-à-dire un texte de l'ordre de 9 sp. Le magazine
 *   reste « lisible », donc personne ne verra d'erreur : seulement un numéro
 *   qu'on ne lit pas ;
 * - **un poids annoncé à zéro** ferait proposer un téléchargement sans dire ce
 *   qu'il coûte, alors que c'est la seule chose que l'écran promet de dire
 *   avant de dépenser les mégaoctets de quelqu'un.
 *
 * Tout cela est écrit par `magazine/asset_appli.py`, que
 * `magazine/fabriquer.py --site` appelle.
 */
class MagazineAssetTest {

    private fun liste(): JSONObject {
        val fichier = File("src/main/assets/magazine.json")
        assertTrue(
            "magazine.json manquant — lancez magazine/asset_appli.py",
            fichier.exists()
        )
        return JSONObject(fichier.readText())
    }

    @Test
    fun chaqueNumeroEstComplet() {
        val numeros = liste().getJSONArray("numeros")
        assertTrue("aucun numéro dans magazine.json", numeros.length() >= 1)
        for (i in 0 until numeros.length()) {
            val n = numeros.getJSONObject(i)
            val id = n.getString("id")
            assertTrue("identifiant vide", id.isNotEmpty())
            assertTrue("$id : niveau manquant", n.getString("niveau").isNotEmpty())
            assertTrue("$id : titre manquant", n.getString("titre").isNotEmpty())
            assertTrue("$id : pages invalides", n.getInt("pages") >= 1)
            assertTrue(
                "$id : poids non annoncé, l'écran promet de le dire avant de télécharger",
                n.getLong("octets") > 0
            )
        }
    }

    @Test
    fun chaqueNumeroAsaCouverture() {
        val numeros = liste().getJSONArray("numeros")
        for (i in 0 until numeros.length()) {
            val id = numeros.getJSONObject(i).getString("id")
            val couverture = File("src/main/assets/magazine/$id.webp")
            assertTrue("couverture absente : $id.webp", couverture.length() > 0)
        }
    }

    @Test
    fun laMiseEnPageTelephoneEstDansLapk() {
        val js = File("src/main/assets/magazine/telephone-page.js")
        assertTrue("telephone-page.js manquant dans les assets", js.exists())
        val source = js.readText()
        assertTrue(
            "telephone-page.js ne définit plus window.Telephone",
            source.contains("window.Telephone")
        )
        for (fonction in listOf("mettreEnPage", "repli", "largeurEcranMM", "pageEntiere")) {
            assertTrue(
                "telephone-page.js n'expose plus $fonction, que le lecteur appelle",
                source.contains("$fonction(")
            )
        }
    }

    /**
     * Les pages se lisent dans l'ordre du dos de l'EPUB, jamais d'un nom
     * deviné : un numéro qui n'aurait pas seize pages se lirait quand même.
     */
    @Test
    fun lesPagesSuiventLeDosDeLepub() {
        val opf = """
            <package><manifest>
              <item id="p02" href="p02.xhtml" media-type="application/xhtml+xml"/>
              <item id="css" href="style.css" media-type="text/css"/>
              <item id="p01" href="p01.xhtml" media-type="application/xhtml+xml"/>
            </manifest><spine>
              <itemref idref="p01"/><itemref idref="p02"/>
            </spine></package>
        """.trimIndent()
        assertEquals(
            listOf("EPUB/p01.xhtml", "EPUB/p02.xhtml"),
            LecteurMagazine.pagesDuDos(opf, "EPUB")
        )
        assertEquals(
            listOf("p01.xhtml", "p02.xhtml"),
            LecteurMagazine.pagesDuDos(opf, "")
        )
    }
}
