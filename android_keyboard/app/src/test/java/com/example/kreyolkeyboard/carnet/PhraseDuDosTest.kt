package com.example.kreyolkeyboard.carnet

import com.example.kreyolkeyboard.TranslationDictionary.Exemple
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** La phrase d'exemple choisie pour le dos de la carte : [FicheDuMot.phraseDuDos]. */
class PhraseDuDosTest {

    private fun contenu(exemple: String?, traduction: String?, nombre: Int? = null) = ContenuCarte(
        carte = CarteMot(forme = "Beie", premiereFois = 0L, rencontres = 1, numero = 51, nombre = nombre),
        rarete = Rarete.TRES_RARE,
        rang = 14475,
        glose = "abeille",
        autresFormes = listOf("Bei"),
        exemple = exemple,
        vedettesExemple = listOf(17 until 20),
        traductionExemple = traduction
    )

    private val seule = Exemple("héier emol, wéi d'Beie summen!", null)
    private val traduite = Exemple("ech si vun enger Bei gepickt ginn", "j’ai été piqué par une abeille")

    @Test
    fun `la phrase du recto reste quand elle est traduite`() {
        val e = FicheDuMot.phraseDuDos(contenu(traduite.phrase, traduite.traduction), listOf(seule, traduite))!!
        assertEquals(traduite.phrase, e.phrase)
        assertEquals(traduite.traduction, e.traduction)
        assertEquals(listOf(17 until 20), e.vedettes)
    }

    @Test
    fun `une phrase traduite passe devant une phrase seule`() {
        assertEquals(traduite, FicheDuMot.phraseDuDos(contenu(seule.phrase, null), listOf(seule, traduite)))
    }

    @Test
    fun `sans traduction publiee la phrase reste seule`() {
        val e = FicheDuMot.phraseDuDos(contenu(seule.phrase, null), listOf(seule))!!
        assertEquals(seule.phrase, e.phrase)
        assertNull(e.traduction)
    }

    @Test
    fun `ni un nombre ni un mot sans exemple n'ont de phrase`() {
        assertNull(FicheDuMot.phraseDuDos(contenu("eent + zwanzeg", null, nombre = 21), emptyList()))
        assertNull(FicheDuMot.phraseDuDos(contenu(null, null), emptyList()))
    }
}
