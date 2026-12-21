package com.example.kreyolkeyboard

import android.content.Context
import android.os.Looper
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.Sensations
import com.example.kreyolkeyboard.carnet.Sensations.Geste as G
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import com.example.kreyolkeyboard.zuelen.ZuelenQuestion
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration
import kotlin.random.Random

/**
 * Ce que le téléphone fait entendre et sentir à chaque réponse, jeu par jeu
 * (60.0.0 et suivantes, `GAMIFICATION-CARNET.md` §10) : **un seul** geste par
 * réponse, au cran le plus haut de ce qu'elle a déclenché, et une erreur qui
 * ne joue rien qui s'entende ou se sente.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
class ReponsesDuTelephoneTest {

    /** Un tirage écrit d'avance ; ensuite, plus rien. */
    private class Ecrit(vararg cases: Int) : Random() {
        private val suite = ArrayDeque(cases.toList())
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = suite.removeFirstOrNull() ?: (until - 1)
    }

    private val journal = mutableListOf<Sensations.Geste>()
    private val ctx: Context get() = RuntimeEnvironment.getApplication()
    private val looper get() = shadowOf(Looper.getMainLooper())

    @Before
    fun preparer() {
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear().commit()
        Carnet.vider(ctx)
        // Sans animation : les roues du compteur ne claquent pas, et seul
        // reste le geste de la réponse.
        android.provider.Settings.Global.putFloat(
            ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f
        )
        Sensations.oublierRafale()
        Sensations.journal = journal
    }

    @After
    fun ranger() {
        Sensations.journal = null
        Sensations.oublierRafale()
    }

    /** Joue toute la manche ; [faux] dit quelles questions rater. Rend un geste par réponse. */
    private fun <Q> jouer(
        fragment: androidx.fragment.app.Fragment,
        manche: (androidx.fragment.app.Fragment) -> List<Q>,
        position: (Q, Boolean) -> Int,
        faux: Set<Int> = emptySet()
    ): List<Sensations.Geste> {
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "jeu").commitNow()
        looper.idleFor(Duration.ofMillis(1_500))
        val classe = fragment.javaClass
        val choisir = classe.getDeclaredMethod("onOptionChosen", Int::class.javaPrimitiveType).apply { isAccessible = true }
        val suivante = classe.getDeclaredMethod("goToNextQuestion").apply { isAccessible = true }
        val questions = manche(fragment)
        val gestes = mutableListOf<Sensations.Geste>()
        questions.forEachIndexed { i, q ->
            journal.clear()
            choisir.invoke(fragment, position(q, i !in faux))
            looper.idleFor(Duration.ofMillis(2_000))
            assertEquals("question ${i + 1} : un seul geste ($journal)", 1, journal.size)
            gestes += journal.single()
            if (i < questions.size - 1) suivante.invoke(fragment)
        }
        return gestes
    }

    @Test
    fun zuelwuert() {
        val fragment = SettingsActivity.ZuelenFragment()
        // Rien, rien, puis un brillant à la troisième bonne réponse.
        fragment.hasard = Ecrit(19, 19, 0)
        val gestes = jouer(
            fragment,
            {
                @Suppress("UNCHECKED_CAST")
                it.javaClass.getDeclaredMethod("getRound").apply { isAccessible = true }.invoke(it) as List<ZuelenQuestion>
            },
            { q, juste -> q.options.indexOfFirst { it.juste == juste } },
            faux = setOf(6)
        )
        assertEquals(
            listOf(
                G.MOT_TROUVE,   // 1
                G.PALIER,       // 2 : ×2
                G.GRAND_MOMENT, // 3 : le brillant (et le joker, plus bas)
                G.PALIER,       // 4 : ×3
                G.MOT_TROUVE, G.MOT_TROUVE,
                G.ESSAI_RATE,   // 7 : l'erreur, qui ne fait rien
                G.MOT_TROUVE,
                G.PALIER,       // 9 : ×2 de nouveau
                G.MOT_TROUVE
            ),
            gestes
        )
        assertEquals(0f, G.ESSAI_RATE.vibration, 0f)
    }

    @Test
    fun zuelwuertSansFaute() {
        val fragment = SettingsActivity.ZuelenFragment()
        fragment.hasard = Ecrit()
        val gestes = jouer(
            fragment,
            {
                @Suppress("UNCHECKED_CAST")
                it.javaClass.getDeclaredMethod("getRound").apply { isAccessible = true }.invoke(it) as List<ZuelenQuestion>
            },
            { q, juste -> q.options.indexOfFirst { it.juste == juste } }
        )
        assertEquals("le sans-faute est un grand moment", G.GRAND_MOMENT, gestes.last())
    }

    @Test
    fun wuertlueck() {
        val fragment = SettingsActivity.ClozeFragment()
        fragment.hasard = Ecrit()
        val gestes = jouer(
            fragment,
            {
                @Suppress("UNCHECKED_CAST")
                it.javaClass.getDeclaredMethod("getRound").apply { isAccessible = true }.invoke(it) as List<ClozeQuestion>
            },
            { q, juste -> q.options.indexOfFirst { (it == q.answer) == juste } },
            faux = setOf(5)
        )
        assertEquals(G.PALIER, gestes[1])
        assertEquals("l'erreur ne fait rien", G.ESSAI_RATE, gestes[5])
        assertTrue("une bonne réponse sonne au moins comme un mot trouvé",
            gestes.filterIndexed { i, _ -> i != 5 }.all { it.cran >= G.MOT_TROUVE.cran })
        assertEquals("×2 après l'erreur", G.PALIER, gestes[7])
    }

    @Test
    fun wuertlueckSansFaute() {
        val fragment = SettingsActivity.ClozeFragment()
        fragment.hasard = Ecrit()
        val gestes = jouer(
            fragment,
            {
                @Suppress("UNCHECKED_CAST")
                it.javaClass.getDeclaredMethod("getRound").apply { isAccessible = true }.invoke(it) as List<ClozeQuestion>
            },
            { q, juste -> q.options.indexOfFirst { (it == q.answer) == juste } }
        )
        assertEquals("la jauge pleine à la cinquième : une carte en plus", G.GRAND_MOMENT, gestes[4])
        assertEquals("le sans-faute", G.GRAND_MOMENT, gestes.last())
    }
}
