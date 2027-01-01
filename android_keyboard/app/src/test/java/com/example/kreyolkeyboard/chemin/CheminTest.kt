package com.example.kreyolkeyboard.chemin

import android.content.Context
import com.example.kreyolkeyboard.recompense.Etoiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CheminTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    @Before
    fun vider() {
        ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun `six mondes de six niveaux numerotes dans l ordre`() {
        assertEquals(36, Chemin.NIVEAUX.size)
        assertEquals((1..36).toList(), Chemin.NIVEAUX.map { it.numero })
        Chemin.Monde.values().forEach { m -> assertEquals(6, Chemin.NIVEAUX.count { it.monde == m }) }
        assertEquals(Chemin.Monde.GUTTLAND, Chemin.NIVEAUX.first().monde)
    }

    @Test
    fun `chaque monde souffle en facile juste apres son niveau le plus dur`() {
        Chemin.Monde.values().forEach { m ->
            val niveaux = Chemin.NIVEAUX.filter { it.monde == m }
            val souffle = niveaux.single { it.pourSouffler }
            assertEquals(Chemin.Palier.FACILE, souffle.palier)
            val avant = niveaux[niveaux.indexOf(souffle) - 1]
            assertEquals(niveaux.maxOf { it.palier.ordinal }, avant.palier.ordinal)
        }
    }

    @Test
    fun `deux niveaux voisins ne sont jamais le meme jeu et tous les jeux y passent`() {
        Chemin.NIVEAUX.zipWithNext().forEach { (a, b) -> assertTrue(a.jeu != b.jeu) }
        assertEquals(Chemin.JeuDuChemin.values().toSet(), Chemin.NIVEAUX.map { it.jeu }.toSet())
    }

    @Test
    fun `Kraizwuert, ou l on ecrit de memoire, attend la quatrieme region et commence en facile`() {
        val k = Chemin.NIVEAUX.filter { it.jeu == Chemin.JeuDuChemin.KRAIZWUERT }
        assertTrue("niveau ${k.first().numero}", k.first().monde >= Chemin.Monde.MUSEL)
        assertEquals(Chemin.Palier.FACILE, k.first().palier)
    }

    @Test
    fun `Ouerwuert commence en facile apres la premiere region`() {
        val o = Chemin.NIVEAUX.first { it.jeu == Chemin.JeuDuChemin.OUERWUERT }
        assertTrue("niveau ${o.numero}", o.monde > Chemin.Monde.GUTTLAND)
        assertEquals(Chemin.Palier.FACILE, o.palier)
    }

    @Test
    fun `les trois premiers niveaux sont faciles`() {
        Chemin.NIVEAUX.take(3).forEach { assertEquals("niveau ${it.numero}", Chemin.Palier.FACILE, it.palier) }
    }

    @Test
    fun `les cles sont celles que les jeux notent`() {
        val k = Chemin.NIVEAUX.first { it.jeu == Chemin.JeuDuChemin.KRAIZWUERT && it.palier == Chemin.Palier.NORMALE }
        assertEquals("kraizwuert_NORMALE", k.cle)
        assertEquals("wuertmix_NORMALE", Chemin.NIVEAUX.first { it.jeu == Chemin.JeuDuChemin.WUERTMIX && it.palier == Chemin.Palier.NORMALE }.cle)
    }

    @Test
    fun `une etoile ouvre le niveau suivant`() {
        assertTrue(Chemin.ouvert(ctx, 1))
        assertFalse(Chemin.ouvert(ctx, 2))
        assertEquals(1, Chemin.actuel(ctx))
        val un = Chemin.niveau(1)!!
        Chemin.lancer(ctx, 1)
        Etoiles.noter(ctx, un.cle, 1)
        assertEquals(1, Chemin.etoiles(ctx, 1))
        assertTrue(Chemin.ouvert(ctx, 2))
        assertEquals(2, Chemin.actuel(ctx))
    }

    @Test
    fun `seules les etoiles du niveau lance comptent, et seulement si c est mieux`() {
        val un = Chemin.niveau(1)!!
        // Hors du chemin : rien.
        Etoiles.noter(ctx, un.cle, 3)
        assertEquals(0, Chemin.etoiles(ctx, 1))
        Chemin.lancer(ctx, 1)
        // Un autre jeu ou une autre difficulté : rien.
        Etoiles.noter(ctx, "autre_NORMALE", 3)
        assertEquals(0, Chemin.etoiles(ctx, 1))
        // Le record du jeu est déjà à 3, le niveau prend quand même les siennes.
        Etoiles.noter(ctx, un.cle, 2)
        assertEquals(2, Chemin.etoiles(ctx, 1))
        Etoiles.noter(ctx, un.cle, 1)
        assertEquals(2, Chemin.etoiles(ctx, 1))
        assertEquals(2, Chemin.total(ctx))
    }

    @Test
    fun `un niveau ferme ne se lance pas et quitter arrete le niveau`() {
        Chemin.lancer(ctx, 5)
        assertNull(Chemin.enCours(ctx))
        Chemin.lancer(ctx, 1)
        assertEquals(1, Chemin.enCours(ctx)?.numero)
        Chemin.quitter(ctx)
        assertNull(Chemin.enCours(ctx))
    }

    @Test
    fun `la difficulte demandee ne vaut que pour le jeu du niveau`() {
        val un = Chemin.niveau(1)!!
        Chemin.lancer(ctx, 1)
        assertEquals(un.palier.ordinal + 1, Chemin.difficulteDemandee(ctx, un.jeu.prefixe))
        val autre = Chemin.JeuDuChemin.values().first { it != un.jeu }
        assertNull(Chemin.difficulteDemandee(ctx, autre.prefixe))
    }

    @Test
    fun `un niveau a theme se gagne par son objectif, qui vaut au moins une etoile`() {
        // Ouvrir jusqu'au niveau 5 (Wuertmix, thème Famille).
        (1..4).forEach { n ->
            Chemin.lancer(ctx, n)
            Etoiles.noter(ctx, Chemin.niveau(n)!!.cle, 1)
        }
        val cinq = Chemin.niveau(5)!!
        assertEquals("famille", cinq.theme)
        Chemin.lancer(ctx, 5)
        assertTrue(Chemin.themeDemande(ctx, "wuertmix")!!.contains("Papp"))
        assertNull(Chemin.themeDemande(ctx, "wuertlueck"))
        // Deux mots du thème, un hors thème, un en double : 2 sur 3.
        assertEquals(1, Chemin.motTrouve(ctx, "wuertmix", "Papp")?.trouves)
        assertNull(Chemin.motTrouve(ctx, "wuertmix", "Haus"))
        assertNull(Chemin.motTrouve(ctx, "wuertmix", "papp"))
        assertEquals(2, Chemin.motTrouve(ctx, "wuertmix", "Mamm")?.trouves)
        // La partie finit sans l'objectif : rien, et la suivante repart de zéro.
        Etoiles.noter(ctx, cinq.cle, 3)
        assertEquals(0, Chemin.etoiles(ctx, 5))
        assertEquals(0, Chemin.avancee(ctx, "wuertmix")?.trouves)
        // Trois mots, mais aucune étoile de partie : l'objectif en donne une.
        listOf("Papp", "Mamm", "Brudder").forEach { Chemin.motTrouve(ctx, "wuertmix", it) }
        assertTrue(Chemin.avancee(ctx, "wuertmix")!!.atteint)
        Etoiles.noter(ctx, cinq.cle, 0)
        assertEquals(1, Chemin.etoiles(ctx, 5))
    }

    @Test
    fun `le gain d une partie se lit une seule fois`() {
        assertNull(Chemin.prendreGain(ctx))
        val un = Chemin.niveau(1)!!
        Chemin.lancer(ctx, 1)
        Etoiles.noter(ctx, un.cle, 2)
        val g = Chemin.prendreGain(ctx)!!
        assertEquals(Chemin.Gain(1, 0, 2), g)
        assertTrue(g.franchi)
        assertFalse(g.ouvreUneRegion)
        assertNull(Chemin.prendreGain(ctx))
        // Rejouer moins bien ne gagne rien, mieux gagne la troisième étoile.
        Chemin.lancer(ctx, 1)
        Etoiles.noter(ctx, un.cle, 1)
        assertNull(Chemin.prendreGain(ctx))
        Chemin.lancer(ctx, 1)
        Etoiles.noter(ctx, un.cle, 3)
        val mieux = Chemin.prendreGain(ctx)!!
        assertEquals(Chemin.Gain(1, 2, 3), mieux)
        assertFalse(mieux.franchi)
    }

    @Test
    fun `franchir le dernier niveau d une region ouvre la suivante`() {
        assertEquals(Chemin.Monde.values()[1], Chemin.Gain(6, 0, 1).region)
        assertTrue(Chemin.Gain(12, 0, 3).ouvreUneRegion)
        assertNull(Chemin.Gain(6, 1, 2).region)
        assertNull(Chemin.Gain(5, 0, 3).region)
        // Le dernier niveau du chemin n'ouvre rien : il n'y a plus de région.
        assertFalse(Chemin.Gain(36, 0, 3).ouvreUneRegion)
    }
}
