package com.example.kreyolkeyboard.carnet

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Le journal des révisions (idée 29) : ce qui est noté, ce qui est relu, d'où part la courbe. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HistoriqueRevisionTest {

    private val p = HistoriqueRevision.Pas(20435, 2, 3)

    @Test
    fun allerEtRetour() {
        val l = listOf(p, HistoriqueRevision.Pas(20442, 3, 0))
        assertEquals("20435:2:3,20442:3:0", HistoriqueRevision.encoder(l))
        assertEquals(l, HistoriqueRevision.decoder(HistoriqueRevision.encoder(l)))
        assertEquals(listOf(p), HistoriqueRevision.decoder("x:1,20435:2:3,1:2"))
        assertTrue(HistoriqueRevision.decoder(null).isEmpty())
    }

    @Test
    fun laCourbePartDuJourGagneSiLaCarteEtaitAuDebut() {
        val l = listOf(HistoriqueRevision.Pas(100, 0, 1), HistoriqueRevision.Pas(103, 1, 2))
        assertEquals(listOf(98 to 0, 100 to 1, 103 to 2), HistoriqueRevision.points(l, 98))
        // Une carte déjà montée avant le journal part du niveau qu'elle avait.
        assertEquals(listOf(207 to 3, 207 to 4), HistoriqueRevision.points(listOf(HistoriqueRevision.Pas(207, 3, 4)), 98))
    }

    @Test
    fun carnetNoteChaqueRevisionEtOublieUneCarteCedee() {
        val ctx = RuntimeEnvironment.getApplication()
        Carnet.vider(ctx)
        Carnet.ajouter(ctx, "Haus", JeuCarte.WUERTPLAZ)
        HistoriqueRevision.oublier(ctx, "Haus")
        Carnet.noter(ctx, "Haus", Verdict.EXACT, aujourdHui = 500)
        Carnet.noter(ctx, "Haus", Verdict.EXACT, aujourdHui = 503)
        Carnet.noter(ctx, "Haus", Verdict.FAUX, aujourdHui = 510)
        assertEquals(
            listOf(HistoriqueRevision.Pas(500, 0, 1), HistoriqueRevision.Pas(503, 1, 2), HistoriqueRevision.Pas(510, 2, 0)),
            HistoriqueRevision.lire(ctx, "Haus")
        )
        assertTrue(Carnet.retirer(ctx, "Haus"))
        assertTrue(HistoriqueRevision.lire(ctx, "Haus").isEmpty())
    }

    @Test
    fun leJournalGardeLesPlusRecentes() {
        val ctx = RuntimeEnvironment.getApplication()
        HistoriqueRevision.oublier(ctx, "Kaz")
        repeat(HistoriqueRevision.MAX + 5) { HistoriqueRevision.noter(ctx, "Kaz", HistoriqueRevision.Pas(it, 0, 1)) }
        val l = HistoriqueRevision.lire(ctx, "Kaz")
        assertEquals(HistoriqueRevision.MAX, l.size)
        assertEquals(5, l.first().jour)
    }
}
