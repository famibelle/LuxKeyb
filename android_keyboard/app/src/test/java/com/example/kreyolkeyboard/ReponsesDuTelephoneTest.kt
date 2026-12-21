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

    private val activites = mutableListOf<org.robolectric.android.controller.ActivityController<SettingsActivity>>()

    private fun ouvrir(): SettingsActivity =
        Robolectric.buildActivity(SettingsActivity::class.java).setup().also { activites += it }.get()

    @After
    fun ranger() {
        // Ce qui reste à jouer (le bilan, ses étoiles) se joue ici, pas dans
        // le test suivant ; puis l'activité s'en va, sans quoi elles
        // s'empilent jusqu'à manquer de mémoire.
        looper.idleFor(Duration.ofSeconds(60))
        Sensations.journal = null
        Sensations.oublierRafale()
        activites.forEach { runCatching { it.pause().stop().destroy() } }
        activites.clear()
    }

    /** Joue toute la manche ; [faux] dit quelles questions rater. Rend un geste par réponse. */
    private fun <Q> jouer(
        fragment: androidx.fragment.app.Fragment,
        manche: (androidx.fragment.app.Fragment) -> List<Q>,
        position: (Q, Boolean) -> Int,
        faux: Set<Int> = emptySet(),
        /** Wuertlück (70.5.0) : après un essai faux, on réessaie avec la bonne tuile. */
        reessayer: Boolean = false
    ): List<Sensations.Geste> {
        val activite = ouvrir()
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
            if (reessayer && i in faux) {
                journal.clear()
                choisir.invoke(fragment, position(q, true))
                assertEquals("question ${i + 1} retrouvée après un essai : une tuile posée, sans plus",
                    listOf(G.LETTRE), journal.toList())
            }
            // Wuertlück avance seul après une bonne réponse (70.5.0) : on attend
            // la fin de l'enchaînement ; l'appel à la suite est alors sans effet.
            looper.idleFor(Duration.ofMillis(4_000))
            if (i < questions.size - 1) suivante.invoke(fragment)
            looper.idleFor(Duration.ofMillis(1_000))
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
            faux = setOf(6),
            // 71.1.0 : après une orthographe qui n'entre pas, on réessaie.
            reessayer = true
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
            faux = setOf(5),
            reessayer = true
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

    /** Les gestes qui disent une réponse, sans les lettres ni la pochette. */
    private fun reponses() = journal.filter { it.cran >= G.MOT_TROUVE.cran || it == G.ESSAI_RATE }

    @Test
    fun wuertmix() {
        val fragment = SettingsActivity.WordScrambleFragment()
        fragment.hasard = Ecrit()
        val activite = ouvrir()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "jeu").commitNow()
        looper.idleFor(Duration.ofMillis(1_500))
        val classe = fragment.javaClass
        fun <T> lire(nom: String): T {
            @Suppress("UNCHECKED_CAST")
            return classe.getDeclaredMethod(nom).apply { isAccessible = true }.invoke(fragment) as T
        }
        val valider = classe.getDeclaredMethod("validateAnswer").apply { isAccessible = true }
        fun poser(mot: String) {
            val reponse = lire<MutableList<Char?>>("getCurrentAnswer")
            reponse.clear(); mot.forEach { reponse += it }
        }
        val total = lire<List<String>>("getGameWords").size
        val gestes = mutableListOf<Sensations.Geste>()
        repeat(total) { i ->
            val mot = lire<String>("getCurrentWord")
            if (i == 0 && mot.reversed() != mot) {
                // Un essai de travers d'abord : rien ne s'entend ni ne se sent.
                journal.clear()
                poser(mot.reversed())
                valider.invoke(fragment)
                assertEquals(listOf(G.ESSAI_RATE), reponses())
                // La réponse fausse se secoue, puis se vide (71.4.0).
                looper.idleFor(Duration.ofMillis(600))
            }
            journal.clear()
            poser(mot)
            valider.invoke(fragment)
            // Le mot suivant vient seul, après la récompense (71.4.0).
            looper.idleFor(Duration.ofMillis(4_000))
            assertEquals("mot ${i + 1} : un seul geste (${reponses()})", 1, reponses().size)
            gestes += reponses().single()
        }
        assertEquals(G.MOT_TROUVE, gestes[0])
        assertEquals("×2", G.PALIER, gestes[1])
        assertEquals("le sans-faute", G.GRAND_MOMENT, gestes.last())
    }

    /** Une partie de Wuertriet : un mot inconnu, puis le bon mot du premier coup. */
    private fun wuertriet(hasard: Random): Pair<List<Sensations.Geste>, List<Sensations.Geste>> {
        val fragment = SettingsActivity.WuertrietFragment()
        fragment.hasard = hasard
        val activite = ouvrir()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "jeu").commitNow()
        looper.idleFor(Duration.ofMillis(1_500))
        val classe = fragment.javaClass
        val cible = classe.getDeclaredMethod("getTargetWord").apply { isAccessible = true }.invoke(fragment) as String
        val champ = classe.getDeclaredField("editGuess").apply { isAccessible = true }.get(fragment) as android.widget.EditText
        val valider = classe.getDeclaredMethod("submitGuess").apply { isAccessible = true }
        journal.clear()
        champ.setText("q".repeat(cible.length))
        valider.invoke(fragment)
        val inconnu = reponses().toList()
        journal.clear()
        champ.setText(cible)
        valider.invoke(fragment)
        looper.idleFor(Duration.ofMillis(1_000))
        return inconnu to reponses().toList()
    }

    @Test
    fun wuertriet() {
        val (inconnu, trouve) = wuertriet(Ecrit())
        assertEquals("un mot que le jeu ne connaît pas ne fait rien", listOf(G.ESSAI_RATE), inconnu)
        assertEquals("trouvé du premier coup : trois étoiles, un palier", listOf(G.PALIER), trouve)
    }

    @Test
    fun wuertrietBrillant() {
        val (_, trouve) = wuertriet(Ecrit(0))
        assertEquals("le brillant : un grand moment", listOf(G.GRAND_MOMENT), trouve)
    }

    /** Une grille de Wuertsich trouvée mot à mot ; rend les gestes de chaque mot. */
    private fun wuertsich(hasard: Random): List<List<Sensations.Geste>> {
        val fragment = SettingsActivity.WordSearchFragment()
        fragment.hasard = hasard
        val activite = ouvrir()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "jeu").commitNow()
        looper.idleFor(Duration.ofMillis(1_500))
        val classe = fragment.javaClass
        val grille = classe.getDeclaredMethod("getCurrentPuzzle").apply { isAccessible = true }.invoke(fragment)
            as com.example.kreyolkeyboard.wordsearch.WordSearchPuzzle
        val trouver = classe.getDeclaredMethod("onWordFound", String::class.java).apply { isAccessible = true }
        return grille.words.map { mot ->
            journal.clear()
            trouver.invoke(fragment, mot.word)
            looper.idleFor(Duration.ofMillis(1_000))
            journal.toList()
        }
    }

    @Test
    fun wuertsich() {
        val gestes = wuertsich(Ecrit())
        gestes.dropLast(1).forEach { assertEquals(listOf(G.MOT_TROUVE), it) }
        assertEquals("le dernier mot, puis la grille finie qui vibre", listOf(G.MOT_TROUVE, G.GRILLE_FINIE),
            gestes.last().filter { it == G.MOT_TROUVE || it == G.GRILLE_FINIE })
    }

    @Test
    fun wuertsichBonus() {
        val gestes = wuertsich(Ecrit(0))
        assertEquals("le brillant : un grand moment, et lui seul", listOf(G.GRAND_MOMENT), gestes.first())
    }

    @Test
    fun kraizwuert() {
        val fragment = SettingsActivity.CrosswordFragment()
        fragment.hasard = Ecrit()
        val activite = ouvrir()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "jeu").commitNow()
        looper.idleFor(Duration.ofMillis(1_500))
        // Le premier mot trouvé ne gagne rien, le deuxième gagne le brillant.
        fragment.hasard = Ecrit(19, 0)
        val classe = fragment.javaClass
        val session = classe.getDeclaredMethod("getSession").apply { isAccessible = true }
            .invoke(fragment) as com.example.kreyolkeyboard.crossword.CrosswordSession
        val apresSaisie = classe.getDeclaredMethod("apresSaisie").apply { isAccessible = true }
        val grille = session.grid
        val ordre = grille.words.indices.sortedBy { grille.numeros[it] }
        val parMot = mutableListOf<List<Sensations.Geste>>()
        ordre.forEachIndexed { rang, index ->
            if (session.motJuste(index)) return@forEachIndexed
            val mot = grille.words[index]
            if (rang == 0) {
                session.selectionnerMot(index)
                repeat(mot.length) {
                    if (!session.motRempli(index)) session.ecrire(if (mot.answer[session.caseSelectionnee] == 'Z') 'Q' else 'Z')
                }
                journal.clear()
                apresSaisie.invoke(fragment)
                looper.idleFor(Duration.ofMillis(300))
                assertTrue("un mot rempli de travers ne fait rien ($journal)", reponses().isEmpty())
                repeat(mot.length + 2) { session.effacer() }
            }
            session.selectionnerMot(index)
            repeat(mot.length) {
                if (!session.motRempli(index)) session.ecrire(mot.answer[session.caseSelectionnee])
            }
            journal.clear()
            apresSaisie.invoke(fragment)
            looper.idleFor(Duration.ofMillis(400))
            parMot += journal.toList()
            looper.idleFor(Duration.ofMillis(2_500))
        }
        parMot.forEach { assertEquals("un seul son par mot ($it)", 1, it.count { g -> g.cran >= G.MOT_TROUVE.cran }) }
        assertEquals(G.MOT_TROUVE, parMot[0].single { it.cran >= 2 })
        assertEquals("le brillant", G.GRAND_MOMENT, parMot[1].single { it.cran >= 2 })
        assertEquals("la grille finie", G.GRAND_MOMENT, parMot.last().single { it.cran >= 2 })
        assertEquals("trois secousses sans son", 3, parMot.last().count { it == G.GRILLE_FINIE })
    }

    @Test
    fun wuertplaz() {
        val fragment = SettingsActivity.ChasseCroiseFragment()
        val activite = ouvrir()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "jeu").commitNow()
        looper.idleFor(Duration.ofMillis(1_500))
        // Le premier coup gagnant ne tire aucun brillant, même s'il verrouille
        // plusieurs mots (chaque mot tire au sort : la grille régénérée en CI
        // n'est pas celle du dépôt) ; le coup gagnant suivant tire le brillant.
        fragment.hasard = Ecrit()
        val classe = fragment.javaClass
        val session = classe.getDeclaredMethod("getSession").apply { isAccessible = true }
            .invoke(fragment) as com.example.kreyolkeyboard.chassecroise.ChasseCroiseSession
        val apresCoup = classe.getDeclaredMethod("apresCoup").apply { isAccessible = true }
        val grille = session.grid
        val coups = mutableListOf<Pair<Int, List<Sensations.Geste>>>()
        grille.words.indices.forEach { mot ->
            if (session.estPose(mot)) return@forEach
            val avant = grille.words.indices.count { session.verrouille(it) }
            session.choisir(mot)
            session.poser(mot)
            journal.clear()
            apresCoup.invoke(fragment)
            looper.idleFor(Duration.ofMillis(400))
            val verrouilles = grille.words.indices.count { session.verrouille(it) } - avant
            coups += verrouilles to journal.toList()
            if (verrouilles > 0 && coups.count { it.first > 0 } == 1) fragment.hasard = Ecrit(0)
            looper.idleFor(Duration.ofMillis(2_500))
        }
        coups.forEach { (n, gestes) ->
            val sons = gestes.filter { it.cran >= G.MOT_TROUVE.cran }
            if (n == 0) assertTrue("un coup qui ne verrouille rien ne fait rien ($gestes)", sons.isEmpty())
            else assertEquals("un seul son par coup ($gestes)", 1, sons.size)
        }
        val gagnants = coups.filter { it.first > 0 }.map { (_, g) -> g.single { it.cran >= 2 } }
        val premier = coups.first { it.first > 0 }
        assertEquals("le premier mot, sans bonus", if (premier.first > 1) G.PALIER else G.MOT_TROUVE, gagnants.first())
        assertTrue("le brillant sonne en grand moment", G.GRAND_MOMENT in gagnants.dropLast(1))
        assertEquals("la grille finie", G.GRAND_MOMENT, gagnants.last())
        assertEquals("trois secousses sans son", 3, coups.last().second.count { it == G.GRILLE_FINIE })
    }
}
