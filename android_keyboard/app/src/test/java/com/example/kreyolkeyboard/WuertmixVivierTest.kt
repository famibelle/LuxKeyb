package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Essentiels
import com.example.kreyolkeyboard.carnet.Vivier
import com.example.kreyolkeyboard.wordscramble.ScrambleDifficulty
import com.example.kreyolkeyboard.wordscramble.WordScrambleData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Wuertmix tire ses mots dans le vivier du LOD (73.4.0) : la longueur fait
 * toujours la difficulté, et le rang la borne comme dans Kräizwuert —
 * manuels A1-A2 en Facile, 3 000 premiers en Normal, 9 000 en Difficile.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr")
class WuertmixVivierTest {

    private val ctx get() = RuntimeEnvironment.getApplication()

    @Test
    fun leVivierPorteLeRangDesCartes() {
        val parForme = Vivier.mots(ctx).associateBy { it.forme }
        assertEquals(906, parForme.getValue("Haus").rang)
        assertTrue(Vivier.mots(ctx).all { it.rang != Int.MAX_VALUE })
    }

    @Test
    fun chaqueNiveauTientSaBorne() {
        val parForme = Vivier.mots(ctx).associateBy { it.forme }
        val essentiels = Essentiels.manquants(ctx).toSet()
        val bornes = mapOf(
            ScrambleDifficulty.EASY to (4..5),
            ScrambleDifficulty.NORMAL to (5..7),
            ScrambleDifficulty.HARD to (7..10)
        )
        for ((niveau, longueurs) in bornes) {
            repeat(10) {
                val tires = WordScrambleData.loadWords(ctx, niveau)
                assertEquals("$niveau : une manche fait dix mots", 10, tires.size)
                // Les essentiels qui manquent au carnet passent devant, quel
                // que soit leur rang : ils ont leur propre règle.
                for (mot in tires.filterNot { it in essentiels }) {
                    val m = parForme[mot]
                    assertTrue("$niveau : « $mot » hors du vivier", m != null)
                    assertTrue("$niveau : « $mot » de ${mot.length} lettres", mot.length in longueurs)
                    when (niveau) {
                        ScrambleDifficulty.EASY -> assertTrue("« $mot » hors des manuels", m!!.niveau <= 1)
                        ScrambleDifficulty.NORMAL -> assertTrue("« $mot » au rang ${m!!.rang}", m.niveau <= 1 || m.rang < 3000)
                        ScrambleDifficulty.HARD -> assertTrue("« $mot » au rang ${m!!.rang}", m.niveau <= 1 || m.rang < 9000)
                    }
                }
            }
        }
    }
}
