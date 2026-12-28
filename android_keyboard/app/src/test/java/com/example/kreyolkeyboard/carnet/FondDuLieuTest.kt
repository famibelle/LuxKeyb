package com.example.kreyolkeyboard.carnet

import android.app.Application
import android.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Le lieu en fond de la carte ouverte : voir [FondDuLieu]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FondDuLieuTest {

    @Test
    fun `chaque lieu a un cadrage dans ses bornes`() {
        for (lieu in Lieu.values()) with(FondDuLieu.cadre(lieu)) {
            assertTrue(lieu.name, x in 0f..1f && y in 0f..1f && zoom >= 1f)
        }
    }

    @Test
    fun `chaque lieu se rend aux quatre raretes et nait sous la plaque`() {
        for (lieu in Lieu.values()) for (rarete in Rarete.values()) {
            val image = FondDuLieu.image(lieu, lieu.champ(), rarete, 20f, 150)
            assertNotNull("${lieu.name} ${rarete.name}", image)
            // La première ligne de pixels est déjà au début du fondu : presque rien, pas zéro.
            assertTrue("${lieu.name} : bord franc en haut", Color.alpha(image!!.getPixel(image.width / 2, 0)) < 20)
            assertTrue("${lieu.name} vide au pied", Color.alpha(image.getPixel(image.width / 2, image.height * 9 / 10)) > 150)
        }
    }

    @Test
    fun `un fond en retard monte en fondu`() {
        assertEquals(0f, FondDuLieu.opacite(0L), 0f)
        assertEquals(0.5f, FondDuLieu.opacite(175L), 0.01f)
        assertEquals(1f, FondDuLieu.opacite(5_000L), 0f)
    }
}
