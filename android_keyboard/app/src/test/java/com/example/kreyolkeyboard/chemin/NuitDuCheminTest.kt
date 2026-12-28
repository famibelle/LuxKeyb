package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VisiteGuidee
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
 * La nuit sur la carte du chemin : l'heure, la bascule sous les yeux de qui
 * regarde, et ce qui doit rester lisible une fois la carte éteinte.
 *
 * Les planches de jour et de nuit ne s'écrivent qu'avec `-Pplanche=<dossier>`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NuitDuCheminTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val ctx: Context = RuntimeEnvironment.getApplication()

    /** L'heure décide de la planche : un test ne doit pas dépendre de la sienne. */
    @After
    fun rendreLHeure() {
        Nuit.maintenant = { Calendar.getInstance() }
    }

    private fun ilEst(mois: Int, jour: Int, heure: Int, minute: Int = 0) {
        Nuit.maintenant = {
            Calendar.getInstance().apply {
                set(2027, mois - 1, jour, heure, minute, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
    }

    private fun avancer(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /**
     * Les bornes suivent le soleil du pays : la nuit tombe à 17 h 13 à la
     * mi-décembre et à 21 h 28 à la mi-juin, heure d'hiver, à quoi s'ajoute
     * l'heure d'été du téléphone. Une heure fixe aurait éteint la carte en
     * plein jour la moitié de l'année.
     */
    @Test
    fun laNuitSuitLeSoleilDuLuxembourg() {
        val ete = Calendar.getInstance().apply { set(2027, 5, 15, 12, 0, 0) }.get(Calendar.DST_OFFSET) / 60_000
        // À la mi-décembre : nuit à 17 h 13, jour à 7 h 47.
        ilEst(12, 15, 17, 12); assertEquals("17 h 12 en décembre", false, Nuit.ilFaitNuit())
        ilEst(12, 15, 17, 13); assertEquals("17 h 13 en décembre", true, Nuit.ilFaitNuit())
        ilEst(12, 15, 7, 46); assertEquals("7 h 46 en décembre", true, Nuit.ilFaitNuit())
        ilEst(12, 15, 7, 47); assertEquals("7 h 47 en décembre", false, Nuit.ilFaitNuit())
        // À la mi-juin, l'heure d'été du téléphone recule tout d'une heure.
        ilEst(6, 15, 21, 27 + ete); assertEquals("avant la nuit en juin", false, Nuit.ilFaitNuit())
        ilEst(6, 15, 21, 28 + ete); assertEquals("la nuit en juin", true, Nuit.ilFaitNuit())
        ilEst(6, 15, 3, 43 + ete); assertEquals("avant le jour en juin", true, Nuit.ilFaitNuit())
        ilEst(6, 15, 3, 44 + ete); assertEquals("le jour en juin", false, Nuit.ilFaitNuit())
        // Entre deux 15, la ligne droite : le 1er janvier tient entre le 15
        // décembre et le 15 janvier.
        ilEst(1, 1, 17, 28); assertEquals("le 1er janvier à 17 h 28", true, Nuit.ilFaitNuit())
        ilEst(1, 1, 17, 20); assertEquals("le 1er janvier à 17 h 20", false, Nuit.ilFaitNuit())
        // Le rendez-vous de la bascule.
        ilEst(12, 15, 16, 13); assertEquals(3_600_000L, Nuit.avantLaBascule())
        ilEst(12, 15, 23, 47); assertEquals(8 * 3_600_000L, Nuit.avantLaBascule())
        ilEst(12, 15, 6, 47); assertEquals(3_600_000L, Nuit.avantLaBascule())
    }

    private fun descendre(v: View, quoi: (View) -> Boolean): View? {
        if (quoi(v)) return v
        if (v is ViewGroup) for (i in 0 until v.childCount) {
            descendre(v.getChildAt(i), quoi)?.let { return it }
        }
        return null
    }

    private fun textes(v: View): List<TextView> =
        if (v is TextView) listOf(v)
        else if (v is ViewGroup) (0 until v.childCount).flatMap { textes(v.getChildAt(it)) }
        else emptyList()

    private fun onglet(): Pair<SettingsActivity, View> {
        // Le décor porte aussi l'en-tête de l'appli : la carte, c'est la vue
        // du fragment.
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        val prefs = ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit().clear()
        listOf(3, 2, 3, 1, 3, 2, 3, 3, 2, 1, 2).forEachIndexed { i, e -> prefs.putInt("n_${i + 1}", e) }
        prefs.commit()
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, CheminFragment(), "chemin").commitNow()
        avancer(1_200)
        return activite to activite.window.decorView
    }

    /**
     * La carte suit l'heure à l'ouverture, et bascule pendant qu'on la
     * regarde : une minute avant la tombée il fait jour, une minute après il
     * fait nuit, sans rien rouvrir.
     */
    @Test
    fun laCarteBasculeSousLesYeux() {
        ilEst(12, 15, 17, 11)
        val (_, decor) = onglet()
        val carte = descendre(decor) { it is VueChemin } as VueChemin
        val vie = descendre(decor) { it is VieDuChemin } as VieDuChemin
        assertEquals("il fait encore jour", false, carte.nuit)
        fun clarte(): Int {
            val b = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
            decor.draw(Canvas(b))
            // Au bord de la carte, à mi-hauteur : du paysage, jamais un jalon.
            return Color.green(b.getPixel(4, decor.height / 2))
        }
        val jour = clarte()
        ilEst(12, 15, 17, 13)
        avancer(3 * 60_000L)
        assertEquals("la nuit n'est pas tombée sur la carte", true, carte.nuit)
        assertEquals("ce qui bouge n'a pas suivi", true, vie.nuit)
        assertTrue("la carte ne s'est pas assombrie", clarte() < jour * 0.6f)
    }

    /**
     * Tout ce qui est écrit sur l'étiquette et sur la fiche se lit encore la
     * nuit : 4,5:1 au moins, le seuil du texte courant.
     */
    @Test
    fun lesTextesSeLisentLaNuit() {
        ilEst(12, 15, 22, 0)
        val (activite, _) = onglet()
        val carte = activite.supportFragmentManager.findFragmentByTag("chemin")!!.requireView()
        val lus = textes(carte).filter { it.isShown && it.text.isNotBlank() }
        assertTrue("l'écran est vide", lus.size >= 5)
        for (tv in lus) {
            val contraste = ColorUtils.calculateContrast(tv.currentTextColor, Nuit.papier)
            assertTrue(
                "« ${tv.text} » ne se lit pas la nuit (${"%.2f".format(contraste)}:1)",
                contraste >= 4.5 || tv.currentTextColor == Color.WHITE
            )
        }
        assertNotNull(
            "le titre de la carte manque",
            lus.firstOrNull { it.text.toString() == ctx.getString(com.example.kreyolkeyboard.R.string.chemin_titre) }
        )
    }

    /** Les planches de jour et de nuit, tout le long de la route. */
    @Test
    fun planches() {
        val dossier = dossier ?: return
        File(dossier, "nuit").mkdirs()
        for (niveau in intArrayOf(3, 9, 15, 21, 27, 33)) {
            for (heure in intArrayOf(10, 22)) {
                ilEst(12, 15, heure)
                val (activite, decor) = onglet()
                val fragment = activite.supportFragmentManager.findFragmentByTag("chemin")!!
                fragment.javaClass.getDeclaredMethod("choisir", Int::class.java)
                    .apply { isAccessible = true }.invoke(fragment, niveau)
                fragment.javaClass.getDeclaredMethod("centrerSur", Int::class.java)
                    .apply { isAccessible = true }.invoke(fragment, niveau)
                avancer(1_500)
                val b = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
                decor.draw(Canvas(b))
                File(dossier, "nuit/chemin_%02d_%s.png".format(niveau, if (heure == 10) "jour" else "nuit"))
                    .outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
    }
}
