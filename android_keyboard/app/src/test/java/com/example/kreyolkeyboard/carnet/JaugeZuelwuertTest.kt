package com.example.kreyolkeyboard.carnet

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.example.kreyolkeyboard.KeyboardPreferences
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VisiteGuidee
import com.example.kreyolkeyboard.recompense.JaugeRare
import com.example.kreyolkeyboard.recompense.PetitTube
import com.example.kreyolkeyboard.zuelen.ZuelenQuestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowChoreographer
import org.robolectric.shadows.ShadowDialog
import java.io.File
import java.time.Duration
import java.util.concurrent.TimeUnit

/**
 * Dans Zuelwuert, la jauge des cartes rares avance sous les yeux : promise
 * pendant la manche, gagnée à la fin, versée goutte à goutte au bilan. Avec
 * `-Pplanche=<dossier>`, les écrans sont gardés en images.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
class JaugeZuelwuertTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()
    private val classe = SettingsActivity.ZuelenFragment::class.java
    private lateinit var activite: SettingsActivity
    private lateinit var jeu: SettingsActivity.ZuelenFragment

    @Before
    fun preparer() {
        JaugeRare.prefs(ctx).edit().clear().commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        Carnet.vider(ctx)
        // Sans cela, Robolectric déroule les animations d'une traite, hors de l'horloge.
        ShadowChoreographer.setPaused(true)
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16))
    }

    /** Image par image : d'un seul bond, Robolectric n'en livrerait qu'une poignée. */
    private fun avancer(ms: Long) = repeat((ms / 16).toInt() + 1) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(16, TimeUnit.MILLISECONDS)
    }
    private fun tous(v: View): List<View> = listOf(v) +
        ((v as? ViewGroup)?.let { g -> (0 until g.childCount).flatMap { tous(g.getChildAt(it)) } } ?: emptyList())
    private fun appeler(nom: String) = classe.getDeclaredMethod(nom).apply { isAccessible = true }.invoke(jeu)
    private val tube get() = tous(jeu.requireView()).filterIsInstance<PetitTube>().single()

    private fun garder(v: View, nom: String) {
        val dossier = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it, "jauge_zuelwuert") } ?: return
        dossier.mkdirs()
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun ouvrir() {
        activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        jeu = SettingsActivity.ZuelenFragment()
        // Aucun bonus : les points du combo ne dépendent pas du hasard.
        jeu.hasard = object : kotlin.random.Random() {
            override fun nextBits(bitCount: Int) = 0
            override fun nextInt(until: Int) = until - 1
        }
        activite.supportFragmentManager.beginTransaction().add(android.R.id.content, jeu, "jeu").commitNow()
        avancer(1_500)
    }

    /** Répond à la question en cours ; rend la main à [apres] ms, la suivante pas encore posée. */
    private fun repondre(juste: Boolean = true, apres: Long = 5_000) {
        @Suppress("UNCHECKED_CAST")
        val q = (appeler("getRound") as List<ZuelenQuestion>)[appeler("getQuestionIndex") as Int]
        val choisir = classe.getDeclaredMethod("onOptionChosen", Int::class.javaPrimitiveType).apply { isAccessible = true }
        if (!juste) { choisir.invoke(jeu, q.options.indexOfFirst { !it.juste }); avancer(600) }
        choisir.invoke(jeu, q.options.indexOfFirst { it.juste })
        // La suite vient quand le test la demande, tous les effets retombés.
        appeler("annulerAvance")
        avancer(apres)
    }

    private fun suivante() { appeler("goToNextQuestion"); avancer(50) }

    @Test
    fun leNiveauPromisMonteAuxEtoiles() {
        JaugeRare.ajouter(ctx, 4)
        // Le début de la journée : les 4 points sont d'hier.
        JaugeRare.prefs(ctx).edit().putInt("points_du_jour", 0).commit()
        ouvrir()
        val promis = mutableListOf<Float>()
        for (i in 0 until 10) {
            if (i == 4) {
                repondre(apres = 1_700); garder(activite.window.decorView, "1_goutte")
                avancer(3_300); garder(activite.window.decorView, "2_promis")
            } else repondre(juste = i != 6)
            promis += tube.promis
            assertEquals("le vrai niveau attend la fin", 4f, tube.niveau)
            if (i < 9) suivante()
        }
        // La 7e est manquée : la 8e bonne réponse vient à la 9e question.
        assertEquals(listOf(0f, 0f, 0f, 0f, 6f, 6f, 6f, 6f, 7f, 7f), promis)

        appeler("compterLaFin")
        avancer(2_500)
        assertEquals("la promesse est tenue", 7f, tube.niveau)
        assertEquals(7, JaugeRare.etat(ctx).points)

        appeler("montrerLeBilan")
        val dialogue = ShadowDialog.getLatestDialog() as AlertDialog
        val vue = dialogue.window!!.decorView
        fun ligne() = tous(vue).filterIsInstance<JaugeDuBilan>().single()
        fun textes() = tous(ligne()).filterIsInstance<TextView>().filter { it.isShown }.map { it.text.toString() }
        avancer(200)
        assertTrue(textes().toString(), "Encore 8 points avant une carte rare" in textes())
        assertFalse(textes().toString(), textes().any { it.startsWith("+") })
        avancer(2_300); garder(vue, "3_bilan_goutte")
        avancer(12_000); garder(vue, "4_bilan_fin")
        assertEquals(listOf("+3 points", "Normal", "Encore 5 points avant une carte rare"), textes())
        assertEquals(7f, tous(ligne()).filterIsInstance<PetitTube>().single().niveau)
        assertEquals("une seule jauge au bilan", 1, tous(vue).filterIsInstance<PetitTube>().size)
    }

    /** La carte se donne en fond, avant la pochette : le tube reste plein jusqu'à elle. */
    @Test
    fun laJaugePleineResteJusquALaPochette() {
        JaugeRare.ajouter(ctx, 10)
        JaugeRare.prefs(ctx).edit().putInt("points_du_jour", 0).commit()
        ouvrir()
        for (i in 0 until 10) { repondre(juste = i != 6); if (i < 9) suivante() }
        assertEquals(12f, tube.promis)
        appeler("compterLaFin")
        JaugeRare.carteDonnee(ctx)
        avancer(2_500)
        assertEquals(12f, tube.niveau)
        garder(activite.window.decorView, "5_pleine")

        appeler("montrerLeBilan")
        assertEquals("le point en trop compte pour la suivante", 1f, tube.niveau)
        val vue = (ShadowDialog.getLatestDialog() as AlertDialog).window!!.decorView
        avancer(20_000)
        garder(vue, "6_bilan_pleine")
        val textes = tous(vue).filterIsInstance<TextView>().map { it.text.toString() }
        assertTrue(textes.toString(), ctx.getString(R.string.jauge_pleine) + "\nEncore 11 points avant une carte rare" in textes)
    }

    @Test
    fun auPlafondRienNestPromis() {
        JaugeRare.ajouter(ctx, 15)
        JaugeRare.carteDonnee(ctx)
        ouvrir()
        for (i in 0 until 10) { repondre(); assertEquals(0f, tube.promis); if (i < 9) suivante() }
        appeler("compterLaFin")
        appeler("montrerLeBilan")
        avancer(5_000)
        val vue = (ShadowDialog.getLatestDialog() as AlertDialog).window!!.decorView
        garder(vue, "7_plafond")
        val textes = tous(vue).filterIsInstance<TextView>().map { it.text.toString() }
        assertTrue(textes.toString(), ctx.getString(R.string.jauge_du_jour, 15, 15) in textes)
        assertTrue(textes.toString(), "La jauge reprend demain.\nEncore 9 points avant une carte rare" in textes)
    }

    @Test
    fun sansAnimationToutSePoseDUnCoup() {
        Settings.Global.putFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        ouvrir()
        for (i in 0 until 10) { repondre(apres = 20); if (i == 4) assertEquals(2f, tube.promis); if (i < 9) suivante() }
        assertEquals(4f, tube.promis)
        appeler("compterLaFin")
        avancer(20)
        assertEquals(4f, tube.niveau)
        appeler("montrerLeBilan")
        avancer(20)
        val textes = tous((ShadowDialog.getLatestDialog() as AlertDialog).window!!.decorView)
            .filterIsInstance<TextView>().map { it.text.toString() }
        assertTrue(textes.toString(), "+4 points" in textes)
        assertTrue(textes.toString(), "Encore 8 points avant une carte rare" in textes)
    }

    /** Une nouvelle manche n'hérite pas de la promesse de la précédente. */
    @Test
    fun uneNouvelleMancheNePrometRien() {
        ouvrir()
        for (i in 0 until 5) { repondre(); if (i < 4) suivante() }
        assertEquals(2f, tube.promis)
        appeler("startNewRound")
        avancer(5_000)
        assertEquals(0f, tube.promis)
        assertEquals(0, JaugeRare.etat(ctx).points)
    }
}
