package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentActivity
import com.example.kreyolkeyboard.VisiteGuidee
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Le chenillard et la jauge de la pochette ([Foire]), rendus par le vrai
 * [Booster] dans un téléphone de 360 × 800 dp. Robolectric joue une animation
 * d'un seul saut : l'instant du chenillard et la hauteur du palet sont donc
 * posés à la main. Ne tourne qu'avec `-Pplanche=<dossier> -PplancheCarnet`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureFoireTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    private fun remplir() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        Carnet.vider(ctx)
        Carnet.basculeDesLieux(ctx)
        Carnet.basculeDeLaGrille(ctx)
        val grilles = JSONObject(File("src/main/assets/luxemburgish_chassecroise.json").readText()).getJSONArray("grilles")
        for (g in 0 until 8) {
            val mots = grilles.getJSONObject(g).getJSONArray("mots")
            for (i in 0 until mots.length()) Carnet.ajouter(ctx, mots.getJSONObject(i).getString("f"), JeuCarte.WUERTPLAZ)
        }
    }

    private fun tous(v: View): List<View> = listOf(v) +
        ((v as? ViewGroup)?.let { g -> (0 until g.childCount).flatMap { tous(g.getChildAt(it)) } } ?: emptyList())

    private fun capturer(v: View, nom: String) {
        v.measure(View.MeasureSpec.makeMeasureSpec(720, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(1600, View.MeasureSpec.EXACTLY))
        v.layout(0, 0, 720, 1600)
        val b = Bitmap.createBitmap(720, 1600, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        dossier!!.mkdirs()
        File(dossier, nom).outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Ouvre une pochette d'une carte neuve de [palier], animations allumées, et rend le décor. */
    private fun pochette(palier: Rarete): View {
        val ctx = RuntimeEnvironment.getApplication()
        val activite = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val hote = activite.findViewById<ViewGroup>(android.R.id.content)
        val contenu = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }.first { it.rarete == palier }
        val voile = Booster.ouvrir(
            hote, JeuCarte.WUERTPLAZ, listOf(contenu), setOf(contenu.carte.forme),
            animations = true, surRejouer = {}, surCarnet = {}, surFin = {}
        )!!
        // Sans faire tourner la boucle : la page se pose d'un coup, et
        // Robolectric jouerait toute la cérémonie jusqu'au retournement.
        // Le voile et le dos arrivent en fondu : on les pose à la fin du fondu.
        voile.animate().cancel(); voile.alpha = 1f
        // Une très rare monte du bas en tournant : on la prend arrivée, la nuit tombée.
        tous(voile).filterIsInstance<DosDeCarte>().forEach {
            it.animate().cancel(); it.alpha = 1f
            it.translationY = 0f; it.scaleX = 1f; it.scaleY = 1f; it.rotationY = 0f
        }
        tous(voile).filterIsInstance<NuitEtoilee>().forEach { it.animate().cancel(); it.alpha = 1f }
        return activite.window.decorView
    }

    private fun poser(decor: View, instant: Long, progression: Float) {
        val vues = tous(decor)
        vues.filterIsInstance<Chenillard>().forEach { it.instant = instant }
        vues.filterIsInstance<Jauge>().forEach { it.progression = progression }
        // La lueur monte avec le palet, comme dans l'appli.
        vues.filterIsInstance<HaloRarete>().forEach { it.alpha = progression }
    }

    @Test
    fun chenillardEtJauge() {
        assumeTrue(actif())
        remplir()
        var decor = pochette(Rarete.RARE)
        assertEquals(1, tous(decor).filterIsInstance<Chenillard>().size)
        assertEquals(1, tous(decor).filterIsInstance<Jauge>().size)
        poser(decor, 0L, 0.35f); capturer(decor, "1_rare_monte.png")
        poser(decor, Foire.BATTEMENT, 1f); capturer(decor, "2_rare_arrive.png")
        decor = pochette(Rarete.TRES_RARE)
        poser(decor, 0L, 1f); capturer(decor, "3_tres_rare.png")
        decor = pochette(Rarete.PEU_COMMUN)
        poser(decor, 0L, 1f); capturer(decor, "4_peu_commun.png")
        decor = pochette(Rarete.COMMUN)
        poser(decor, 0L, 1f); capturer(decor, "5_commun.png")
    }
}
