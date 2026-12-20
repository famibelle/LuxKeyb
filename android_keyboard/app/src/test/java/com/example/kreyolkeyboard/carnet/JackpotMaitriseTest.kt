package com.example.kreyolkeyboard.carnet

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Le jackpot de maîtrise : un mot qui passe « acquis » gagne un brillant, une seule fois. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class JackpotMaitriseTest {

    @Test
    fun seulLePassageAAcquisDeclencheLeJackpot() {
        val ctx = RuntimeEnvironment.getApplication()
        Carnet.vider(ctx)
        Carnet.ajouter(ctx, "Haus", JeuCarte.WUERTPLAZ)
        val verdicts = (1..Widderhuelen.BOITE_ACQUISE).map { Carnet.noter(ctx, "Haus", Verdict.EXACT, aujourdHui = 500 + it) }
        assertEquals(List(Widderhuelen.BOITE_ACQUISE - 1) { false } + true, verdicts)
        assertFalse("déjà acquise : pas de second jackpot", Carnet.noter(ctx, "Haus", Verdict.EXACT, aujourdHui = 900))
        assertFalse(Carnet.noter(ctx, "Absent", Verdict.EXACT))
    }

    @Test
    fun laCarteAcquiseDevientBrillanteUneFois() {
        val ctx = RuntimeEnvironment.getApplication()
        Carnet.vider(ctx)
        Carnet.ajouter(ctx, "Haus", JeuCarte.WUERTPLAZ)
        assertTrue(Carnet.recompenserLaMaitrise(ctx, "Haus"))
        assertFalse(Carnet.recompenserLaMaitrise(ctx, "Haus"))
        assertTrue(Carnet.cartes(ctx).first { it.forme == "Haus" }.brillant)
    }

    @Test
    fun uneRetombeePuisUnRetourRedonneLeJackpotSansDoublerLeBrillant() {
        val ctx = RuntimeEnvironment.getApplication()
        Carnet.vider(ctx)
        Carnet.ajouter(ctx, "Haus", JeuCarte.WUERTPLAZ)
        repeat(Widderhuelen.BOITE_ACQUISE) { Carnet.noter(ctx, "Haus", Verdict.EXACT, aujourdHui = 500 + it) }
        Carnet.noter(ctx, "Haus", Verdict.FAUX, aujourdHui = 600)
        val retour = (1..Widderhuelen.BOITE_ACQUISE).map { Carnet.noter(ctx, "Haus", Verdict.EXACT, aujourdHui = 600 + it) }
        assertTrue(retour.last())
    }

    @Test
    fun laSessionGardeLesMotsAcquis() {
        val s = SessionWidderhuelen(emptyList())
        assertTrue(s.acquises.isEmpty())
        s.acquises += "Haus"
        assertEquals(listOf("Haus"), s.acquises)
    }
}
