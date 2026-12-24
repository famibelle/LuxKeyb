package com.example.kreyolkeyboard.carnet

import android.view.View
import android.view.ViewGroup
import com.example.kreyolkeyboard.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Le mot de base et ses formes (idée 1 de `IDEES-CARTES.md`) : l'onglet de
 * stade, et le médaillon qui ouvre la carte du mot de base quand on l'a.
 * Voir [CarteCarnet.stade].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr")
class StadeCarteTest {

    private val ctx get() = RuntimeEnvironment.getApplication()

    private fun carte(forme: String, nombre: Int? = null) =
        CarteMot(forme = forme, premiereFois = 0L, rencontres = 1, numero = 1, nombre = nombre)

    @Before
    fun viderLeCarnet() = Carnet.vider(ctx)

    @Test
    fun `le mot de base et sa forme`() {
        val hond = CarteCarnet.contenu(ctx, carte("Hond"))
        assertNull(hond.base)
        assertEquals(CarteCarnet.Stade.MOT, CarteCarnet.stade(hond))
        val hennn = CarteCarnet.contenu(ctx, carte("Hënn"))
        assertEquals("Hond", hennn.base)
        assertEquals(CarteCarnet.Stade.FORME, CarteCarnet.stade(hennn))
        assertEquals("froen", CarteCarnet.contenu(ctx, carte("gefrot")).base)
    }

    @Test
    fun `une autre casse ne fait pas une forme`() {
        val c = CarteCarnet.contenu(ctx, carte("Lafen"))
        assertNull(c.base)
        assertEquals(CarteCarnet.Stade.MOT, CarteCarnet.stade(c))
    }

    @Test
    fun `un nombre n'a pas d'onglet`() {
        assertNull(CarteCarnet.stade(CarteCarnet.contenu(ctx, carte("véierzeg", nombre = 40))))
    }

    @Test
    fun `le carnet retrouve une carte, quelle que soit la casse`() {
        Carnet.ajouter(ctx, "lafen", JeuCarte.WUERTPLAZ)
        assertEquals("lafen", Carnet.carte(ctx, "lafen")?.forme)
        assertEquals("lafen", Carnet.carte(ctx, "Lafen")?.forme)
        assertNull(Carnet.carte(ctx, "Hond"))
    }

    /** La vue du médaillon : celle qui porte sa description. */
    private fun medaillon(carte: View): View? {
        val g = carte as ViewGroup
        val attendus = setOf(
            ctx.getString(R.string.carte_base_ouvrir, "Hond"),
            ctx.getString(R.string.carte_base_absente, "Hond")
        )
        return (0 until g.childCount).map { g.getChildAt(it) }
            .firstOrNull { it.contentDescription?.toString() in attendus }
    }

    @Test
    fun `le medaillon ouvre la carte de base quand on l'a`() {
        Carnet.ajouter(ctx, "Hënn", JeuCarte.WUERTPLAZ)
        val c = CarteCarnet.contenu(ctx, Carnet.carte(ctx, "Hënn")!!)
        var ouverte: CarteMot? = null

        val sans = medaillon(CarteCarnet.complete(ctx, c, surBase = { ouverte = it }))
        assertNotNull(sans)
        assertEquals(ctx.getString(R.string.carte_base_absente, "Hond"), sans!!.contentDescription)
        assertFalse("pas de carte, rien à ouvrir", sans.isClickable)

        Carnet.ajouter(ctx, "Hond", JeuCarte.WUERTPLAZ)
        val avec = medaillon(CarteCarnet.complete(ctx, c, surBase = { ouverte = it }))!!
        assertEquals(ctx.getString(R.string.carte_base_ouvrir, "Hond"), avec.contentDescription)
        assertTrue(avec.isClickable)
        avec.performClick()
        assertEquals("Hond", ouverte?.forme)
    }

    @Test
    fun `la carte imprimee ne raconte pas la collection`() {
        Carnet.ajouter(ctx, "Hond", JeuCarte.WUERTPLAZ)
        val c = CarteCarnet.contenu(ctx, carte("Hënn"))
        assertNull(medaillon(CarteCarnet.complete(ctx, c, impression = true)))
    }
}
