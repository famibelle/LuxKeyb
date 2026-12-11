package com.example.kreyolkeyboard

import com.example.kreyolkeyboard.carnet.Cession
import com.example.kreyolkeyboard.carnet.JeuCarte
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Le protocole de cession par code QR, version 3 (`CESSION-CARTES.md`) : le
 * donneur lâche la carte et montre sa remise, le receveur la scanne.
 *
 * Une faute ici ne casse rien à l'écran : un code mal lu affiche un refus
 * poli. Elle se joue dans ces quelques fonctions de texte.
 */
class CessionTest {

    private val jeton = "0123456789abcdef"

    @Test
    fun uneRemiseSeRelitTelleQuelle() {
        val r = Cession.Remise(jeton, "Kaz", null)
        assertEquals(r, Cession.lireRemise(Cession.remise(r)))
    }

    /** Les accents et la majuscule du substantif sont la carte : ils doivent passer. */
    @Test
    fun lesAccentsEtLesDeuxPointsPassent() {
        for (forme in listOf("Bréif", "véieranzwanzeg", "Kënnt:ech")) {
            assertEquals(forme, Cession.lireRemise(Cession.remise(Cession.Remise(jeton, forme, null)))?.forme)
        }
    }

    /** Un numéral voyage avec sa valeur, sans quoi sa rareté se perd. */
    @Test
    fun unNumeralGardeSaValeur() {
        val lu = Cession.lireRemise(Cession.remise(Cession.Remise(jeton, "sechsafofzeg", 56)))
        assertEquals(56, lu?.nombre)
    }

    /** Le code de la version 3 est celui qu'on attend, et ne ressemble pas à une ancienne version. */
    @Test
    fun laRemiseEstEnVersionTrois() {
        val texte = Cession.remise(Cession.Remise(jeton, "Kaz", null))
        assertEquals("LUXKEYB:C:3:$jeton::Kaz", texte)
        assertFalse(Cession.estAncienneVersion(texte))
    }

    /**
     * Une remise de la version 2 a la même forme : elle se lit encore, sans
     * demande. Un téléphone pas encore à jour qui donne peut toujours donner.
     */
    @Test
    fun uneRemiseDeLaVersionDeuxSeLitEncore() {
        assertEquals(Cession.Remise(jeton, "Kaz", 3), Cession.lireRemise("LUXKEYB:C:2:$jeton:3:Kaz"))
    }

    @Test
    fun unAutreCodeNestPasUneCarte() {
        for (texte in listOf(
            "https://play.google.com/store/apps/details?id=com.potomitan.luxkeyboard",
            "LUXKEYB:C:4:$jeton::Kaz",
            "LUXKEYB:C:3:pasunjeton::Kaz",
            "LUXKEYB:C:3:$jeton::",
            "LUXKEYB:C:3:$jeton:douze:Kaz",
            "LUXKEYB:D:2:$jeton",
            ""
        )) {
            assertNull(texte, Cession.lireRemise(texte))
        }
    }

    /**
     * Un téléphone en 35.0.x parle la version 1, un téléphone d'avant la
     * version 3 affiche encore une demande : on les reconnaît pour dire de
     * mettre l'autre téléphone à jour.
     */
    @Test
    fun lesAnciennesVersionsSontReconnues() {
        assertTrue(Cession.estAncienneVersion("LUXKEYB:O:1:$jeton:1800000000::Kaz"))
        assertTrue(Cession.estAncienneVersion("LUXKEYB:R:1:$jeton"))
        assertTrue(Cession.estAncienneVersion("LUXKEYB:D:2:$jeton"))
        assertNull(Cession.lireRemise("LUXKEYB:O:1:$jeton:1800000000::Kaz"))
    }

    @Test
    fun lesJetonsNeSeRepetentPas() {
        val jetons = List(500) { Cession.nouveauJeton() }
        assertEquals(500, jetons.toSet().size)
        assertTrue(jetons.all { it.length == 16 && it.all { c -> c in "0123456789abcdef" } })
    }

    /**
     * Les remises en attente survivent à l'appli fermée : c'est ce qui évite
     * qu'une carte sortie du carnet se perde parce qu'on a fermé l'écran.
     */
    @Test
    fun lesRemisesSeRelisentEtExpirent() {
        val maintenant = 1_800_000_000L
        val gardee = Cession.Remise(jeton, "sechsafofzeg", 56, maintenant - 3600)
        val perimee = Cession.Remise("fedcba9876543210", "Kaz", null, maintenant - Cession.VIE_REMISE_S - 1)
        val relues = Cession.remisesValides(Cession.encoderRemises(listOf(gardee, perimee)), maintenant)
        assertEquals(listOf(gardee), relues)
        assertEquals(emptyList<Cession.Remise>(), Cession.remisesValides("pas du json", maintenant))
    }

    /** Le cadeau n'est pas un jeu : il ne compte pas dans la série des sept jeux. */
    @Test
    fun leCadeauNestPasUnJeu() {
        assertFalse(JeuCarte.CADEAU in JeuCarte.JEUX)
        assertEquals(7, JeuCarte.JEUX.size)
        assertNotEquals(JeuCarte.CADEAU, JeuCarte.parId("ac"))
        assertEquals(JeuCarte.CADEAU, JeuCarte.parId("cd"))
    }
}
