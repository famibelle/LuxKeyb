package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Essentiels
import com.example.kreyolkeyboard.carnet.Vivier
import com.example.kreyolkeyboard.wuertriet.WuertrietData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Wuertriet tire ses mots dans le vivier du LOD (73.5.0) : des lemmes de cinq
 * lettres jusqu'aux rares. Il accepte toujours tout ce que le clavier
 * connaît, et la cible tirée doit en faire partie.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr")
class WuertrietVivierTest {

    private val ctx get() = RuntimeEnvironment.getApplication()

    @Test
    fun leTirageVientDuVivier() {
        // « flott » (A1) et « Flott » (rang 14 210) se confondent en minuscules :
        // il suffit qu'une des formes tienne la borne.
        val parForme = Vivier.mots(ctx).groupBy { it.forme.lowercase() }
        val tirables = WuertrietData.motsATirer(ctx)
        assertTrue("seulement ${tirables.size} mots à tirer", tirables.size >= 500)
        for (mot in tirables) {
            val formes = parForme[mot].orEmpty()
            assertTrue("« $mot » hors du vivier", formes.isNotEmpty())
            assertTrue("« $mot » au rang ${formes.map { it.rang }}", formes.any { it.niveau <= 1 || it.rang < 9000 })
        }
        val traduits = TranslationDictionary.filtrerMotsTraduits(ctx, tirables)
        assertTrue("seulement ${traduits.size} mots traduits", traduits.size >= 300)
    }

    @Test
    fun laCibleEstToujoursAcceptee() {
        val refuses = WuertrietData.motsATirer(ctx).filterNot { WuertrietData.isValidWord(ctx, it) }
        assertTrue("cibles refusées en proposition : ${refuses.take(10)}", refuses.isEmpty())
    }

    @Test
    fun leTirageNeSortQueDuVivierOuDesEssentiels() {
        val tirables = WuertrietData.motsATirer(ctx).toSet()
        val essentiels = Essentiels.manquants(ctx).mapTo(HashSet()) { it.lowercase() }
        repeat(50) {
            val mot = WuertrietData.pickRandomWord(ctx)
            assertTrue("« $mot » tiré hors du vivier", mot in tirables || mot in essentiels)
        }
    }

    @Test
    fun laCarteGardeSaMajuscule() {
        assertEquals("Kaffi", WuertrietData.formeCanonique(ctx, "kaffi"))
        assertEquals("kleng", WuertrietData.formeCanonique(ctx, "kleng"))
    }
}
