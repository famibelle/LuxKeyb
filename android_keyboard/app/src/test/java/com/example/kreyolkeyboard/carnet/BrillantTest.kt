package com.example.kreyolkeyboard.carnet

import android.content.Context
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BrillantTest {

    private val ctx: Context = RuntimeEnvironment.getApplication()

    private fun stocke(): JSONArray = JSONArray(
        ctx.getSharedPreferences("carnet_cartes", Context.MODE_PRIVATE).getString("cartes", "[]")
    )

    @Test
    fun `le brillant se pose une fois, s'enregistre et ne touche pas au reste`() {
        Carnet.vider(ctx)
        Carnet.ajouter(ctx, "Kaffi", JeuCarte.WUERTLUECK)
        Carnet.ajouter(ctx, "Waasser", JeuCarte.WUERTLUECK)
        val avant = Carnet.cartes(ctx).first { it.forme == "Kaffi" }

        assertTrue(Carnet.faireBriller(ctx, "Kaffi"))
        assertFalse("une carte qui brille déjà", Carnet.faireBriller(ctx, "Kaffi"))
        assertFalse("une carte absente", Carnet.faireBriller(ctx, "Mëllech"))

        val apres = Carnet.cartes(ctx).first { it.forme == "Kaffi" }
        assertEquals(avant.copy(brillant = true), apres)
        assertFalse(Carnet.cartes(ctx).first { it.forme == "Waasser" }.brillant)

        val json = stocke()
        val kaffi = (0 until json.length()).map { json.getJSONObject(it) }.first { it.getString("m") == "Kaffi" }
        val waasser = (0 until json.length()).map { json.getJSONObject(it) }.first { it.getString("m") == "Waasser" }
        assertTrue(kaffi.getBoolean("s"))
        assertFalse("une carte sans brillant n'écrit rien de plus", waasser.has("s"))
    }

    @Test
    fun `une carte revue garde son brillant`() {
        Carnet.vider(ctx)
        Carnet.ajouter(ctx, "Kaffi", JeuCarte.WUERTLUECK)
        Carnet.faireBriller(ctx, "Kaffi")
        Carnet.ajouter(ctx, "Kaffi", JeuCarte.KRAIZWUERT)
        val c = Carnet.cartes(ctx).first { it.forme == "Kaffi" }
        assertTrue(c.brillant)
        assertEquals(2, c.rencontres)
    }
}
