package com.example.kreyolkeyboard.recompense

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ComboTest {

    private fun jouer(reponses: String): Combo.Etat =
        reponses.fold(Combo.Etat()) { etat, c -> etat.apres(c == 'v') }

    @Test
    fun `le multiplicateur monte a deux puis a quatre d'affilee`() {
        assertEquals(listOf(1, 2, 2, 3, 3, 3), (1..6).map { Combo.multiplicateur(it) })
    }

    @Test
    fun `une manche sans faute de dix questions rapporte vingt-six points`() {
        assertEquals(26, jouer("vvvvvvvvvv").points)
        assertEquals(26, Combo.pointsMaximum(10))
    }

    @Test
    fun `une erreur vide la jauge sans retirer de points`() {
        val avant = jouer("vvvv")
        val apres = avant.apres(false)
        assertEquals(0, apres.serie)
        assertEquals(avant.points, apres.points)
        assertEquals(0, apres.encoches)
        assertEquals(1, apres.multiplicateur)
    }

    @Test
    fun `la jauge se remplit en cinq et repart en gardant son multiplicateur`() {
        assertEquals(listOf(1, 2, 3, 4, 5, 1, 2), (1..7).map { Combo.encochesPleines(it) })
        assertTrue(Combo.jaugePleine(5))
        assertTrue(Combo.jaugePleine(10))
        assertFalse(Combo.jaugePleine(4))
        assertFalse(Combo.jaugePleine(0))
        assertEquals(3, jouer("vvvvvv").multiplicateur)
    }

    @Test
    fun `chaque reponse juste vaut son multiplicateur`() {
        // v v x v v v : 1 + 2, puis la série repart : 1 + 2 + 2.
        assertEquals(8, jouer("vvxvvv").points)
    }

    @Test
    fun `la carte en plus prefere un mot absent du carnet, puis un mot glose`() {
        val options = listOf("Waasser", "Kaffi", "Mëllech", "Wäin")
        val carnet = setOf("Waasser")
        val gloses = setOf("Waasser", "Wäin")
        assertEquals(
            "Wäin",
            Combo.carteEnPlus(options, "Kaffi", emptyList(), { it in carnet }, { it in gloses })
        )
        // Sans glose possible, le premier mot absent du carnet.
        assertEquals(
            "Mëllech",
            Combo.carteEnPlus(options, "Kaffi", emptyList(), { it in carnet }, { false })
        )
        // Tous au carnet : le premier mot glosé, dans l'ordre des propositions.
        assertEquals(
            "Waasser",
            Combo.carteEnPlus(options, "Kaffi", emptyList(), { true }, { it in gloses })
        )
    }

    @Test
    fun `la carte en plus n'est jamais la reponse ni un mot deja gagne`() {
        assertNull(Combo.carteEnPlus(listOf("Kaffi"), "Kaffi", emptyList(), { false }, { true }))
        assertNull(
            Combo.carteEnPlus(listOf("Kaffi", "Wäin"), "Kaffi", listOf("Wäin"), { false }, { true })
        )
    }

    /** 60.0.0 : le palier s'entend quand le multiplicateur change, pas après. */
    @Test
    fun palierQuandLeMultiplicateurChange() {
        val paliers = (1..10).filter { Combo.palierAtteint(it) }
        assertEquals(listOf(Combo.SEUIL_X2, Combo.SEUIL_X3), paliers)
        for (n in paliers) assertTrue(Combo.multiplicateur(n) > Combo.multiplicateur(n - 1))
        assertFalse(Combo.palierAtteint(0))
    }
}
