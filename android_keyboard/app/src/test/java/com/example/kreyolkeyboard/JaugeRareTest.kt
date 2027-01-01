package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import android.content.Context
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.carnet.Rarete
import com.example.kreyolkeyboard.carnet.Surprise
import com.example.kreyolkeyboard.recompense.Etoiles
import com.example.kreyolkeyboard.recompense.JaugeRare
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** La jauge des cartes rares : qui la remplit, et ce qu'elle donne. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr")
class JaugeRareTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    @Before
    fun vider() {
        ctx.getSharedPreferences("jauge_rare", Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear().commit()
        Carnet.vider(ctx)
    }

    @Test
    fun lesPointsSuiventLesEtoilesEtLeNiveau() {
        assertEquals(3, JaugeRare.pointsPour("fuedem_FACILE", 3))
        assertEquals(4, JaugeRare.pointsPour("fuedem_NORMALE", 3))
        assertEquals(6, JaugeRare.pointsPour("fuedem_DIFFICILE", 3))
        assertEquals("une grille de Wuertsich", listOf(1, 2, 3), CrosswordDifficulty.values().map { JaugeRare.pointsDeGrille(it) })
        for (cle in listOf("fuedem_FACILE", "fuedem_NORMALE", "fuedem_DIFFICILE")) assertEquals(0, JaugeRare.pointsPour(cle, 0))
    }

    /** Rejouer sans battre son record compte autant : c'est la régularité qu'on récompense. */
    @Test
    fun unePartieCompteMemeSansRecord() {
        repeat(3) { Etoiles.noter(ctx, "wuertplaz_FACILE", 2) }
        assertEquals(6, JaugeRare.etat(ctx).points)
    }

    @Test
    fun quinzePointsParJourAuPlusEtRienNeRedescend() {
        assertEquals(15, (1..10).sumOf { JaugeRare.ajouter(ctx, 4, jour = 100) })
        assertTrue(JaugeRare.etat(ctx, 100).journeePleine)
        // Trois mois d'absence : tout est encore là, et la journée repart.
        assertEquals(15, JaugeRare.etat(ctx, 190).points)
        assertEquals(4, JaugeRare.ajouter(ctx, 4, jour = 190))
        assertEquals(19, JaugeRare.etat(ctx, 190).points)
    }

    @Test
    fun uneTresRareToutesLesQuatreCartes() {
        assertEquals(
            listOf(Rarete.RARE, Rarete.RARE, Rarete.RARE, Rarete.TRES_RARE, Rarete.RARE),
            (0..4).map { JaugeRare.Etat(0, it).palier }
        )
        assertEquals(12, JaugeRare.Etat(0, 0).manque)
        assertEquals(1, JaugeRare.Etat(23, 1).manque)
        assertTrue(JaugeRare.Etat(12, 0).prete)
        assertEquals("les points en trop restent", 9, JaugeRare.Etat(15, 1).manque)
    }

    /** Un joueur qui ne fait que du Facile, sur le dictionnaire livré : 48 points, trois rares et une très rare. */
    private fun jouerEnFacile() {
        Carnet.preparer(ctx)
        TranslationDictionary.charger(ctx)
        val mots = listOf("Haus", "Bam", "Kand", "Hond", "Kaz", "Schoul", "Brout", "Waasser", "Dag", "Auto", "Mëllech", "Dësch")
        val paliers = ArrayList<Rarete>()
        repeat(16) { partie ->
            val mot = mots[partie % mots.size]
            Carnet.ajouter(ctx, mot, JeuCarte.FUEDEM)
            JaugeRare.ajouter(ctx, JaugeRare.pointsPour("fuedem_FACILE", 3), jour = 100 + partie)
            val tiree = Surprise.ajouter(ctx, listOf(mot), graine = partie.toLong())
            assertNotNull("partie $partie sans surprise", tiree)
            Carnet.preparer(ctx)
            tiree!!.palier?.let {
                paliers += it
                println("Jauge ${ctx.getString(R.string.langue_traductions)} : $it ${tiree.carte.forme}")
                assertEquals(tiree.carte.forme, it, Carnet.rarete(ctx, tiree.carte))
                assertTrue(TranslationDictionary.estProposable(ctx, tiree.carte.forme))
            }
        }
        assertEquals(listOf(Rarete.RARE, Rarete.RARE, Rarete.RARE, Rarete.TRES_RARE), paliers)
    }

    @Test fun enFacileOnGagneAussiDesTresRares() = jouerEnFacile()
    @Test @Config(qualifiers = "de") fun enAllemand() = jouerEnFacile()
    @Test @Config(qualifiers = "en") fun enAnglais() = jouerEnFacile()
    @Test @Config(qualifiers = "pt") fun enPortugais() = jouerEnFacile()

    @Test
    fun laCarteDueSuitLesMotsConnusPuisLesPlusCourants() {
        val rangs = mapOf("Haus" to 100, "Bud" to 7000, "Villa" to 7500, "Hëtt" to 12000)
        fun choisir(palier: Rarete, voisins: List<String>, possedees: Set<String> = emptySet()) = Surprise.choisirDuPalier(
            palier, listOf(voisins), rangs.keys.toList(), rangs, possedees, { true }, 1L
        )
        assertEquals("un voisin du palier d'abord", "Villa", choisir(Rarete.RARE, listOf("Haus", "Villa")))
        assertEquals("Hëtt", choisir(Rarete.TRES_RARE, listOf("Haus", "Villa")))
        assertNull("tout est déjà au carnet", choisir(Rarete.TRES_RARE, emptyList(), setOf("hëtt")))
        assertNull("un mot sans rang n'est pas une très rare",
            Surprise.choisirDuPalier(Rarete.TRES_RARE, listOf(listOf("Inconnu")), emptyList(), rangs, emptySet(), { true }, 1L))
    }

    @Test
    fun laJaugePleineAttendSaPochettePuisRepart() {
        JaugeRare.ajouter(ctx, 12)
        assertEquals(Rarete.RARE, JaugeRare.carteDue(ctx))
        assertEquals("💎 Une carte rare vous attend dans votre prochaine pochette", JaugeRare.texte(ctx))
        JaugeRare.carteDonnee(ctx)
        assertNull(JaugeRare.carteDue(ctx))
        assertEquals("💎 Encore 12 points avant une carte rare", JaugeRare.texte(ctx))
        assertEquals("💎 Encore 1 point avant une carte très rare", JaugeRare.texte(ctx, JaugeRare.Etat(47, 3)))
    }

    @Test
    fun unMotAcquisFaitAvancerLaJauge() {
        Carnet.ajouter(ctx, "Haus", JeuCarte.FUEDEM)
        Carnet.recompenserLaMaitrise(ctx, "Haus")
        assertEquals(2, JaugeRare.etat(ctx).points)
    }

    /** Au bilan, une goutte par point : ni plus, ni moins. */
    @Test
    fun chaquePointAUneSource() {
        for (niveau in listOf("FACILE", "NORMALE", "DIFFICILE")) for (e in 0..3) {
            val cle = "zuelwuert_$niveau"
            assertEquals("$niveau $e", JaugeRare.pointsPour(cle, e), JaugeRare.sources(cle, e).size)
        }
        assertEquals(listOf(0, 1, JaugeRare.DU_NIVEAU), JaugeRare.sources("zuelwuert_NORMALE", 2))
    }

    /** Ce qui se promet pendant la partie est ce qui se versera, plafond du jour compris. */
    @Test
    fun laPromesseEstTenue() {
        for (deja in 0..JaugeRare.PLAFOND_DU_JOUR) for (e in 0..3) {
            JaugeRare.prefs(ctx).edit().clear().commit()
            JaugeRare.ajouter(ctx, deja)
            val cle = "zuelwuert_NORMALE"
            val promis = JaugeRare.promis(JaugeRare.etat(ctx), cle, e)
            assertEquals("$deja, $e", promis, JaugeRare.ajouter(ctx, JaugeRare.pointsPour(cle, e)))
        }
    }

    @Test
    fun lesEtapesDuBilan() {
        fun rempli(avant: JaugeRare.Etat, maintenant: JaugeRare.Etat, n: Int) =
            JaugeRare.Gain(avant, List(n) { it }, false).etapes(maintenant).map { it.rempli }
        val e = { p: Int, d: Int -> JaugeRare.Etat(p, d) }
        assertEquals(listOf(4, 5, 6, 7), rempli(e(4, 0), e(7, 0), 3))
        assertEquals("pleine, puis le point en trop pour la suivante", listOf(10, 11, 12, 1), rempli(e(10, 0), e(13, 1), 3))
        assertEquals("pile pleine", listOf(10, 11, 12), rempli(e(10, 0), e(12, 1), 2))
        assertEquals("la carte attend encore", listOf(11, 12, 12), rempli(e(11, 0), e(13, 0), 2))
        assertEquals("une carte attendait déjà", listOf(1, 2, 3), rempli(e(13, 0), e(15, 1), 2))
    }
}
