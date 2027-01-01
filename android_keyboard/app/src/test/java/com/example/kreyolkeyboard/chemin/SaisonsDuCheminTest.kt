package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.View
import androidx.core.graphics.ColorUtils
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VisiteGuidee
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration
import java.util.Calendar

/**
 * Les quatre saisons sur la carte : que la forêt change vraiment de couleur,
 * qu'elle change **houppier par houppier** en automne, que l'hiver pose de la
 * neige, et qu'on lise toujours les noms de lieux sur un sol blanc.
 *
 * Les planches ne s'écrivent qu'avec `-Pplanche=<dossier>`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SaisonsDuCheminTest {

    private val dossier: File? =
        System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val ctx: Context = RuntimeEnvironment.getApplication()

    @After
    fun rendreLHeure() {
        Nuit.maintenant = { Calendar.getInstance() }
        Saisons.rafraichir()
    }

    private fun leJour(mois: Int, jour: Int, heure: Int = 10) {
        Nuit.maintenant = {
            Calendar.getInstance().apply {
                set(2027, mois - 1, jour, heure, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
        Saisons.rafraichir()
    }

    private fun avancer(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun carte(niveau: Int): Pair<View, Bitmap> {
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        val prefs = ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit().clear()
        listOf(3, 2, 3, 1, 3, 2, 3, 3, 2, 1, 2, 3, 2, 3, 1, 2, 3, 2)
            .forEachIndexed { i, e -> prefs.putInt("n_${i + 1}", e) }
        prefs.commit()
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, CheminFragment(), "chemin").commitNow()
        avancer(1_200)
        val fragment = activite.supportFragmentManager.findFragmentByTag("chemin")!!
        fragment.javaClass.getDeclaredMethod("choisir", Int::class.java)
            .apply { isAccessible = true }.invoke(fragment, niveau)
        fragment.javaClass.getDeclaredMethod("centrerSur", Int::class.java)
            .apply { isAccessible = true }.invoke(fragment, niveau)
        avancer(1_500)
        val vue = fragment.requireView()
        val image = Bitmap.createBitmap(vue.width, vue.height, Bitmap.Config.ARGB_8888)
        vue.draw(Canvas(image))
        return vue to image
    }

    /**
     * Les couleurs de la carte elle-même, de la plus fréquente à la moins.
     *
     * Le bandeau du haut et la fiche du bas sont blancs en toute saison :
     * comptés avec le reste, ils sortent premiers quatre fois sur quatre et
     * le test ne mesure plus rien.
     */
    private fun teintes(image: Bitmap): Map<Int, Int> {
        val compte = HashMap<Int, Int>()
        for (y in haut(image) until bas(image) step 3) {
            for (x in 0 until image.width step 3) {
                val p = image.getPixel(x, y)
                compte[p] = (compte[p] ?: 0) + 1
            }
        }
        return compte
    }

    private fun haut(image: Bitmap): Int = (image.height * 0.12f).toInt()
    private fun bas(image: Bitmap): Int = (image.height * 0.76f).toInt()

    /**
     * Les quatre saisons ne se ressemblent pas, et l'automne ne se ressemble
     * pas à lui-même : c'est la différence entre une forêt qui vire et une
     * tenue de camouflage, qui est l'erreur déjà faite une fois sur les
     * cartes du carnet.
     */
    @Test
    fun laForetChangeDeCouleurEtPasDUnBloc() {
        val vus = ArrayList<Int>()
        var rouxDAutomne = 0
        for ((mois, nom) in listOf(1 to "hiver", 4 to "printemps", 7 to "été", 10 to "automne")) {
            leJour(mois, 15)
            val (_, image) = carte(15)
            // La forêt, et elle seule : l'eau est du même bleu toute l'année,
            // et le sol pâle ne change presque pas du printemps à l'été. À ce
            // niveau, le Stauséi et ses rives prennent plus d'écran qu'elle.
            val dominante = teintes(image).filterKeys { !proches(it, EAU) && !pale(it) }
                .maxByOrNull { it.value }!!.key
            assertTrue(
                "$nom : la carte a la même dominante qu'une saison déjà vue",
                vus.none { proches(it, dominante) }
            )
            vus.add(dominante)
            if (mois == 10) {
                // Compter les familles de roux présentes : l'or, le cuivre et
                // la rouille doivent coexister avec du vert.
                val familles = HashSet<Int>()
                teintes(image).filter { it.value > 30 }.keys.forEach { c ->
                    if (Color.red(c) > Color.blue(c) + 40 && Color.red(c) > 120) {
                        familles.add(Color.red(c) / 24 * 24)
                    }
                }
                rouxDAutomne = familles.size
            }
        }
        assertTrue("l'automne n'a que $rouxDAutomne famille(s) de roux", rouxDAutomne >= 3)
    }

    private val EAU = Color.parseColor("#9BC3D9")

    private fun pale(c: Int) = minOf(Color.red(c), Color.green(c), Color.blue(c)) > 200

    private fun proches(a: Int, b: Int): Boolean =
        kotlin.math.abs(Color.red(a) - Color.red(b)) < 12 &&
            kotlin.math.abs(Color.green(a) - Color.green(b)) < 12 &&
            kotlin.math.abs(Color.blue(a) - Color.blue(b)) < 12

    /** L'hiver pose de la neige, et l'été n'en pose pas. */
    @Test
    fun ilNeigeEnHiverEtPasEnEte() {
        leJour(1, 15)
        val blancsHiver = blancs(carte(15).second)
        leJour(7, 15)
        val blancsEte = blancs(carte(15).second)
        assertTrue("trop peu de neige en janvier : $blancsHiver", blancsHiver > 4_000)
        assertTrue("de la neige en juillet : $blancsEte", blancsEte < blancsHiver / 4)
    }

    private fun blancs(image: Bitmap): Int {
        var n = 0
        for (y in haut(image) until bas(image) step 2) {
            for (x in 0 until image.width step 2) {
                val p = image.getPixel(x, y)
                if (Color.red(p) > 240 && Color.green(p) > 238 && Color.blue(p) > 232) n++
            }
        }
        return n
    }

    /**
     * L'hiver blanchit le sol, et les étiquettes des noms de lieux sont des
     * plaques de papier blanc : si les deux se rejoignent, les noms flottent
     * sans support et la carte devient illisible là où elle doit se lire.
     *
     * Le seuil est bas (1,12:1) parce qu'il ne s'agit pas de lire un texte
     * mais de voir un bord ; c'est la plaque qui porte le contraste du nom.
     */
    @Test
    fun lesEtiquettesNeSeFondentPasDansLaNeige() {
        leJour(1, 15)
        val (_, image) = carte(15)
        val papier = Color.parseColor("#FFFFFF")
        // Le sol d'hiver, c'est-à-dire la couleur claire la plus répandue de
        // la carte une fois les houppiers écartés.
        val sol = teintes(image).filter { (c, _) ->
            Color.red(c) > 200 && Color.green(c) > 200 && Color.blue(c) > 195
        }.maxByOrNull { it.value }!!.key
        val rapport = ColorUtils.calculateContrast(papier, sol)
        assertTrue(
            "la plaque d'un nom de lieu ne se détache plus du sol : %.3f:1".format(rapport),
            rapport >= 1.12
        )
    }

    @Test
    fun planches() {
        val dossier = dossier ?: return
        File(dossier, "saisons").mkdirs()
        for (niveau in intArrayOf(15, 21)) {
            for ((mois, nom) in listOf(1 to "hiver", 4 to "printemps", 7 to "ete", 10 to "automne")) {
                leJour(mois, 15)
                val (_, image) = carte(niveau)
                File(dossier, "saisons/chemin_%02d_%s.png".format(niveau, nom))
                    .outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
    }
}
