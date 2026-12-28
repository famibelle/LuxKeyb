package com.example.kreyolkeyboard

import android.content.Context
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.GridView
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import com.example.kreyolkeyboard.carnet.Essentiels
import com.example.kreyolkeyboard.carnet.Repartition
import com.example.kreyolkeyboard.carnet.Tranche
import com.example.kreyolkeyboard.carnet.Vivier
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.recompense.Etoiles
import com.example.kreyolkeyboard.wordscramble.ScrambleDifficulty
import com.example.kreyolkeyboard.wordscramble.WordScrambleData
import com.example.kreyolkeyboard.wordsearch.WordSearchDifficulty
import com.example.kreyolkeyboard.wordsearch.WordSearchGenerator
import com.example.kreyolkeyboard.wuertriet.WuertrietData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.random.Random

/** « Facile, Normal, Difficile » dans tous les jeux (81.1.0) : la barre, et les mots de chaque niveau. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
class NiveauxDesJeuxTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()
    private val attendues = mapOf(
        CrosswordDifficulty.FACILE to listOf(80, 20, 0, 0),
        CrosswordDifficulty.NORMALE to listOf(20, 50, 30, 0),
        CrosswordDifficulty.DIFFICILE to listOf(10, 20, 40, 30)
    )

    /** Un essentiel hors du vivier, ou au-delà des manuels, compte parmi les premiers mots. */
    private fun parts(mots: List<String>): List<Double> {
        val tranches = HashMap<String, Tranche>()
        Vivier.mots(ctx).forEach { tranches.putIfAbsent(it.forme.lowercase(), Tranche.de(it)) }
        val essentiels = Essentiels.donnees(ctx).mots.mapTo(HashSet()) { it.lowercase() }
        val comptes = mots.groupingBy { mot ->
            val t = tranches[mot.lowercase()] ?: Tranche.A1
            if (mot.lowercase() in essentiels && t != Tranche.A2) 0 else minOf(t.ordinal, 3)
        }.eachCount()
        return (0..3).map { 100.0 * (comptes[it] ?: 0) / mots.size }
    }

    private fun verifier(jeu: String, niveau: CrosswordDifficulty, mots: List<String>, marge: Int) {
        val lues = parts(mots)
        println("$jeu $niveau : ${lues.map { it.toInt() }}")
        attendues.getValue(niveau).zip(lues).forEach { (a, l) ->
            assertTrue("$jeu $niveau : $lues pour ${attendues[niveau]}", abs(a - l) <= marge)
        }
    }

    @Test
    fun dixMotsTombentJusteEtUnSeulSuitLaPart() {
        for ((niveau, parts) in attendues) {
            repeat(50) {
                val dix = Repartition.places(niveau, 10, Random(it)).groupingBy { t -> t.ordinal }.eachCount()
                assertEquals(parts.map { p -> p / 10 }, (0..3).map { t -> dix[t] ?: 0 })
            }
            val seuls = (1..4000).flatMap { Repartition.places(niveau, 1, Random(it)) }
            parts.forEachIndexed { t, p -> assertTrue(abs(p - 100.0 * seuls.count { it.ordinal == t } / 4000) < 4) }
        }
    }

    private fun lesTroisJeuxSuiventLaRepartition() {
        for (niveau in CrosswordDifficulty.values()) {
            val i = niveau.ordinal
            verifier("Wuertmix", niveau, (1..15).flatMap { WordScrambleData.loadWords(ctx, ScrambleDifficulty.values()[i]) }, 6)
            val grilles = (1..40).map { WordSearchGenerator.generatePuzzle(ctx, "", WordSearchDifficulty.values()[i]) }
            for (g in grilles) {
                val d = WordSearchDifficulty.values()[i]
                assertEquals(d.cote, g.gridSize)
                assertEquals("une grille complète", d.mots, g.words.size)
                assertTrue(g.words.all { it.direction in d.directions })
                // Chaque mot se lit bien dans la grille, à l'envers aussi.
                for (m in g.words) assertEquals(m.word, m.cases(d.cote).map { g.grid[it / d.cote][it % d.cote] }.joinToString(""))
            }
            verifier("Wuertsich", niveau, grilles.flatMap { g -> g.words.map { it.canonical } }, 9)
            verifier("Wuertriet", niveau, (1..400).map { WuertrietData.pickRandomWord(ctx, niveau) }, 13)
        }
    }

    @Test fun lesNiveauxEnFrancais() = lesTroisJeuxSuiventLaRepartition()
    @Test @Config(qualifiers = "de") fun lesNiveauxEnAllemand() = lesTroisJeuxSuiventLaRepartition()
    @Test @Config(qualifiers = "en") fun lesNiveauxEnAnglais() = lesTroisJeuxSuiventLaRepartition()
    @Test @Config(qualifiers = "pt") fun lesNiveauxEnPortugais() = lesTroisJeuxSuiventLaRepartition()

    private fun avancer(ms: Long) = Shadows.shadowOf(Looper.getMainLooper()).idleFor(ms, TimeUnit.MILLISECONDS)

    private fun ouvrir(fragment: Fragment): SettingsActivity {
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        activite.supportFragmentManager.beginTransaction().add(android.R.id.content, fragment, "jeu").commitNow()
        avancer(2_000)
        return activite
    }

    private inline fun <reified T> champ(fragment: Fragment, nom: String): T =
        fragment.javaClass.getDeclaredField(nom).apply { isAccessible = true }.get(fragment) as T

    private fun boutons(fragment: Fragment) =
        champ<LinearLayout>(fragment, "ligneDifficulte").let { l -> (0 until l.childCount).map { l.getChildAt(it) as Button } }

    private fun preparer() {
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit().putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear().commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
    }

    private fun garder(vue: View, nom: String) {
        val dossier = System.getProperty("planche")?.let { java.io.File(it, "niveaux") } ?: return
        dossier.mkdirs()
        val b = android.graphics.Bitmap.createBitmap(vue.width, vue.height, android.graphics.Bitmap.Config.ARGB_8888)
        vue.draw(android.graphics.Canvas(b))
        java.io.File(dossier, "$nom.png").outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun laBarreChangeLaGrilleDeWuertsich() {
        preparer()
        val f = SettingsActivity.WordSearchFragment()
        val decor = ouvrir(f).window.decorView
        assertEquals(listOf("Facile", "Normal", "Difficile"), boutons(f).map { it.text.toString() })
        assertEquals("Normal", boutons(f).single { it.isSelected }.text)
        for ((rang, cote) in listOf(0 to 6, 2 to 9, 1 to 8)) {
            boutons(f)[rang].performClick()
            avancer(1_000)
            val grille = champ<GridView>(f, "gridView")
            assertTrue(boutons(f)[rang].isSelected)
            assertEquals(cote, grille.numColumns)
            assertEquals("toutes les cases sont là", cote * cote, grille.childCount)
            val derniere = grille.getChildAt(grille.childCount - 1)
            assertTrue("la dernière case tient dans la grille", derniere.right <= grille.width && derniere.bottom <= grille.height)
            assertTrue("la case suit la grille", grille.height - derniere.bottom < 6)
            garder(decor, "wuertsich_$rang")
        }
    }

    @Test
    fun leRecordDeWuertmixPasseEnNormal() {
        preparer()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().putInt("wuertmix", 2).commit()
        val f = SettingsActivity.WordScrambleFragment()
        val decor = ouvrir(f).window.decorView
        assertEquals(listOf("Facile", "Normal ★★☆", "Difficile"), boutons(f).map { it.text.toString() })
        assertEquals(0, Etoiles.record(ctx, "wuertmix"))
        for (rang in listOf(0, 2)) {
            boutons(f)[rang].performClick()
            avancer(1_000)
            assertTrue(boutons(f)[rang].isSelected)
            garder(decor, "wuertmix_$rang")
        }
    }

    @Test
    fun wuertrietGardeSesEtoilesParNiveau() {
        preparer()
        Etoiles.noter(ctx, "wuertriet_FACILE", 3)
        val f = SettingsActivity.WuertrietFragment()
        val decor = ouvrir(f).window.decorView
        assertEquals(listOf("Facile ★★★", "Normal", "Difficile"), boutons(f).map { it.text.toString() })
        boutons(f)[2].performClick()
        avancer(500)
        assertTrue(boutons(f)[2].isSelected)
        garder(decor, "wuertriet_2")
    }
}
