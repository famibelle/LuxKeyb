package com.example.kreyolkeyboard.carnet

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Le numéro sur le total du carnet (idée 6 de `IDEES-CARTES.md`) et le
 * crédit du décor de la fiche (idée 5).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr")
class PiedEtCreditTest {

    private val ctx get() = RuntimeEnvironment.getApplication()
    private val nbsp = '\u00a0'

    @Before
    fun remplir() {
        Carnet.vider(ctx)
        listOf("Hond", "Hënn", "Hong").forEach { Carnet.ajouter(ctx, it, JeuCarte.WUERTPLAZ) }
    }

    @Test
    fun `le numero porte le total du carnet`() {
        assertEquals("002/003", CarteCarnet.numero(ctx, Carnet.carte(ctx, "Hënn")!!))
    }

    @Test
    fun `une carte hors du carnet garde son numero seul`() {
        assertEquals("000", CarteCarnet.numero(ctx, CarteMot("froen", 0L, 0, 0)))
        assertEquals("007", CarteCarnet.numero(ctx, CarteMot("froen", 0L, 0, 7)))
    }

    private fun textes(v: View): List<String> =
        if (v is ViewGroup) (0 until v.childCount).flatMap { textes(v.getChildAt(it)) }
        else listOfNotNull((v as? TextView)?.text?.toString())

    @Test
    fun `le pied de la carte dit le numero sur le total`() {
        val c = CarteCarnet.contenu(ctx, Carnet.carte(ctx, "Hong")!!)
        assertTrue(textes(CarteCarnet.complete(ctx, c)).contains("n° 003/003"))
    }

    @Test
    fun `le decor et l'auteur de la silhouette`() {
        val c = CarteCarnet.contenu(ctx, Carnet.carte(ctx, "Hond")!!)
        assertEquals("chien", c.blason.meuble)
        assertEquals(
            "Décor$nbsp: ${Lieu.de(c.blason).nom} · Silhouette$nbsp: Jody Taylor, PhyloPic",
            CarteCarnet.creditDecor(ctx, c)
        )
    }

    @Test
    fun `sans meuble, le decor seul`() {
        val c = CarteCarnet.contenu(ctx, Carnet.carte(ctx, "Hong")!!)
        assertEquals(null, c.blason.meuble)
        assertEquals("Décor$nbsp: ${Lieu.de(c.blason).nom}", CarteCarnet.creditDecor(ctx, c))
    }

    @Test
    fun `un nombre n'a pas d'auteur`() {
        val c = CarteCarnet.contenu(ctx, CarteMot("véierzeg", 0L, 1, 4, nombre = 40))
        assertFalse(CarteCarnet.creditDecor(ctx, c).contains("Silhouette"))
    }
}
