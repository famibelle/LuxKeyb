package com.example.kreyolkeyboard.carnet

import com.example.kreyolkeyboard.MotsEcartes
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Calendar

/** Les 24 mots de l'Adventskalenner, et les jours où ses cases s'ouvrent. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AdventsKalennerTest {

    @Test
    fun `vingt-quatre mots distincts, glosés et jamais écartés`() {
        val mots = AdventsKalenner.MOTS
        assertEquals(24, mots.size)
        assertEquals(24, mots.toSet().size)
        val traductions = JSONObject(File("src/main/assets/luxemburgish_translations.json").readText())
            .getJSONObject("translations")
        mots.forEach {
            assertTrue("« $it » doit avoir un sens en français", traductions.has(it))
            assertFalse("« $it » est un mot écarté", MotsEcartes.estEcarte(it))
        }
    }

    private fun le(annee: Int, mois: Int, jour: Int) = Calendar.getInstance().apply { set(annee, mois, jour) }

    @Test
    fun `une case oubliée attend jusqu'au 6 janvier`() {
        assertEquals(0, AdventsKalenner.dernierOuvrable(le(2026, Calendar.NOVEMBER, 30)))
        assertEquals(1, AdventsKalenner.dernierOuvrable(le(2026, Calendar.DECEMBER, 1)))
        assertEquals(12, AdventsKalenner.dernierOuvrable(le(2026, Calendar.DECEMBER, 12)))
        assertEquals(24, AdventsKalenner.dernierOuvrable(le(2026, Calendar.DECEMBER, 31)))
        assertEquals(24, AdventsKalenner.dernierOuvrable(le(2027, Calendar.JANUARY, 6)))
        assertEquals(0, AdventsKalenner.dernierOuvrable(le(2027, Calendar.JANUARY, 7)))
    }
}
