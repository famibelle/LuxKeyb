package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.content.Intent
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.TranslationDictionary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File

/** Ce que reçoit l'application choisie quand on partage une carte du carnet. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr")
class PartageCarteTest {

    private val ctx get() = RuntimeEnvironment.getApplication()

    @Test
    fun `l'image porte le nom du mot, sans caractère gênant`() {
        assertEquals("weiderhin.png", PartageCarte.nomFichier("weiderhin"))
        assertEquals("Bréck.png", PartageCarte.nomFichier("Bréck"))
        // « e » suivi d'un tréma combinant : une seule lettre dans le nom.
        assertEquals("\u00EB.png", PartageCarte.nomFichier("e\u0308"))
        assertEquals("op-d-Kand.png", PartageCarte.nomFichier("op d'Kand"))
        assertEquals("a-b.png", PartageCarte.nomFichier("../a/b"))
        assertEquals("carte.png", PartageCarte.nomFichier("…"))
    }

    @Test
    fun `le partage vide les cartes d'avant et rien d'autre`() {
        val images = File(ctx.cacheDir, "images_essai").apply { deleteRecursively(); mkdirs() }
        val niveau = File(images, "niveau_lux.png").apply { writeText("n") }
        val impression = File(images, "impression_Haus.png").apply { writeText("i") }
        val ancien = File(images, "carte_lux.png").apply { writeText("a") }
        val premiere = PartageCarte.preparerFichier(images, "Haus").apply { writeText("1") }
        val seconde = PartageCarte.preparerFichier(images, "Bréck").apply { writeText("2") }

        assertFalse(ancien.exists())
        assertFalse(premiere.exists())
        assertTrue(seconde.exists() && niveau.exists() && impression.exists())
    }

    @Test
    fun `le message, son objet et son image partent ensemble`() {
        val contenu = ContenuCarte(
            carte = CarteMot("weiderhin", 0L, 1, 1, setOf(JeuCarte.WUERTPLAZ)),
            rarete = Rarete.values().first(), rang = null,
            glose = TranslationDictionary.traduire(ctx, "weiderhin")!!,
            autresFormes = emptyList(), exemple = null
        )
        PartageCarte.partager(ctx, contenu)

        val choix = shadowOf(ctx).nextStartedActivity
        @Suppress("DEPRECATION")
        val envoi = choix.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
        assertEquals("Ma carte luxembourgeoise\u00A0: weiderhin", envoi.getStringExtra(Intent.EXTRA_SUBJECT))
        val texte = envoi.getStringExtra(Intent.EXTRA_TEXT)!!
        assertTrue(texte, texte.contains("toujours, encore"))
        assertTrue(texte, texte.contains("https://luxkeyb.lu/carte\n"))
        assertTrue(envoi.clipData!!.getItemAt(0).uri.toString().endsWith("/cartes/weiderhin.png"))
        assertTrue(File(ctx.cacheDir, "images/cartes/weiderhin.png").length() > 0)
    }

    @Test
    fun `chaque langue a son objet et le lien court`() {
        for (langue in listOf("en", "fr", "lb", "de", "pt")) {
            RuntimeEnvironment.setQualifiers(langue)
            val c: Context = ctx
            val objet = c.getString(R.string.carte_partage_objet, "Haus")
            val texte = c.getString(R.string.carte_partage_message, "Haus", "x")
            assertTrue(objet, objet.endsWith("Haus"))
            assertTrue(texte, texte.contains("https://luxkeyb.lu/carte\n") && '%' !in texte)
        }
    }

    /** L'adresse courte est écrite dans les messages envoyés : sa page doit exister et garder le suivi. */
    @Test
    fun `la page du lien court mène à Google Play avec le suivi`() {
        val page = listOf("../../docs/carte.html", "../docs/carte.html").map(::File).first { it.exists() }.readText()
        val adresse = "https://play.google.com/store/apps/details?id=com.potomitan.luxkeyboard&referrer=" +
            "utm_source%3Dcard_share%26utm_medium%3Dcarte%26utm_campaign%3Dpartage"
        // Le script, le renvoi sans script et le lien visible.
        assertEquals(3, page.replace("&amp;", "&").split(adresse).size - 1)
    }
}
