package com.example.kreyolkeyboard

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import android.widget.TextView
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.carnet.Sensations
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.fuedem.FuedemFragment
import com.example.kreyolkeyboard.fuedem.FuedemSession
import com.example.kreyolkeyboard.fuedem.Roue
import com.example.kreyolkeyboard.fuedem.RoueDeLettres
import com.example.kreyolkeyboard.recompense.Etoiles
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowChoreographer
import org.robolectric.shadows.ShadowDialog
import java.io.File
import java.time.Duration

/**
 * Fuedem sur la table, joué par de vrais gestes sur l'ardoise, dans la vraie
 * activité. Avec `-Pplanche=<dossier>`, il garde les images.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TableFuedemTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it, "fuedem") }
    private val looper = shadowOf(Looper.getMainLooper())
    private val ctx: Context get() = RuntimeEnvironment.getApplication()
    private lateinit var controleur: ActivityController<SettingsActivity>
    private val activite: SettingsActivity get() = controleur.get()
    private lateinit var fragment: FuedemFragment
    private val decor: View get() = activite.window.decorView

    private val memoire get() = appeler("getMemoire") as FuedemFragment.Partie
    private val roue get() = champ<RoueDeLettres>("roue")
    private val bandeau get() = champ<TextView>("bandeau").text.toString()
    private val session get() = memoire.session!!

    @Before
    fun ouvrir() {
        // Les animations durent leur vraie durée, au lieu de finir d'un coup.
        ShadowChoreographer.setPaused(true)
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16))
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        ctx.getSharedPreferences("etoiles", Context.MODE_PRIVATE).edit().clear().commit()
        KeyboardPreferences.setSonsCartes(ctx, false)
        Carnet.vider(ctx)
        controleur = Robolectric.buildActivity(SettingsActivity::class.java).setup()
        fragment = FuedemFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "fuedem").commitNow()
        attendreLaRoue()
    }

    @After
    fun fin() {
        Sensations.journal = null
        // Une activité laissée ouverte garde ses dictionnaires, 90 Mo : à une
        // douzaine de tests, la suite entière manquait de mémoire en CI.
        controleur.pause().stop().destroy()
        attendre(100)
    }

    /** La roue se prépare sur un autre fil : on lui laisse le temps, le vrai. */
    private fun attendreLaRoue() {
        val limite = System.currentTimeMillis() + 60_000
        do { attendre(32); Thread.sleep(10) } while (memoire.enAttente && System.currentTimeMillis() < limite)
        assertFalse("la roue n'est pas arrivée", memoire.enAttente)
        attendre(300)
    }

    /** Laisse passer [ms], image par image : d'un seul bond, une animation ne verrait qu'une trame. */
    private fun attendre(ms: Long) = repeat(((ms + 15) / 16).toInt()) { looper.idleFor(Duration.ofMillis(16)) }

    private fun appeler(methode: String, vararg arguments: Any?): Any? =
        FuedemFragment::class.java.declaredMethods
            .first { it.name == methode && it.parameterTypes.size == arguments.size }
            .apply { isAccessible = true }.invoke(fragment, *arguments)

    @Suppress("UNCHECKED_CAST")
    private fun <T> champ(champ: String): T =
        FuedemFragment::class.java.getDeclaredField(champ).apply { isAccessible = true }.get(fragment) as T

    /** Ce qu'une rotation fait à l'écran : la vue est refaite, la mémoire reste. */
    private fun tourner() {
        activite.supportFragmentManager.apply {
            beginTransaction().detach(fragment).commitNow()
            beginTransaction().attach(fragment).commitNow()
        }
        attendre(300)
    }

    private fun capturer(v: View, image: String) {
        if (dossier == null) return
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        Canvas(b).apply { drawColor(Color.WHITE) }.let { v.draw(it) }
        dossier.mkdirs()
        File(dossier, "$image.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Les textes du bilan ouvert, photographié. */
    private fun bilan(image: String): List<String> {
        val dialogue = ShadowDialog.getLatestDialog() as? AlertDialog
        assertNotNull("un bilan est ouvert", dialogue)
        assertTrue("un bilan est ouvert", dialogue!!.isShowing)
        val v = dialogue.window!!.decorView
        val d = v.resources.displayMetrics.density
        v.measure(
            View.MeasureSpec.makeMeasureSpec((328 * d).toInt(), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec((720 * d).toInt(), View.MeasureSpec.AT_MOST)
        )
        v.layout(0, 0, v.measuredWidth, v.measuredHeight)
        capturer(v, image)
        return textes(v).map { it.text.toString() }
    }

    private fun textes(v: View): List<TextView> = when (v) {
        is TextView -> listOf(v)
        is ViewGroup -> (0 until v.childCount).flatMap { textes(v.getChildAt(it)) }
        else -> emptyList()
    }

    private fun poser() {
        memoire.session = FuedemSession(
            Roue("Strand", "tsdnar".toList(), listOf("Rad", "sat", "Sand", "Strand"), setOf("Stand"))
        )
        memoire.choisi = "Rad"
        appeler("installer")
        attendre(50)
    }

    /** Ce que montrent les cases de [mot]. */
    private fun cases(mot: String): String =
        champ<Map<String, List<TextView>>>("cases")[mot]!!.joinToString("") { it.text }

    private fun rangs(mot: String): List<Int> {
        val pris = mutableListOf<Int>()
        mot.lowercase().forEach { c -> pris += session.ordre.indices.first { session.ordre[it] == c && it !in pris } }
        return pris
    }

    private fun evenement(action: Int, x: Float, y: Float, debut: Long): Boolean {
        val e = MotionEvent.obtain(debut, SystemClock.uptimeMillis(), action, x, y, 0)
        return roue.dispatchTouchEvent(e).also { e.recycle() }
    }

    /** Trace [mot] d'un seul trait, en passant par le centre de la roue entre deux lettres. */
    private fun tracer(mot: String, photo: String? = null) = tracer(rangs(mot), photo)

    private fun tracer(chemin: List<Int>, photo: String? = null) {
        val debut = SystemClock.uptimeMillis()
        val cx = roue.width / 2f
        val cy = roue.height / 2f
        evenement(MotionEvent.ACTION_DOWN, roue.xDe(chemin[0]), roue.yDe(chemin[0]), debut)
        chemin.drop(1).forEach { i ->
            evenement(MotionEvent.ACTION_MOVE, cx, cy, debut)
            evenement(MotionEvent.ACTION_MOVE, roue.xDe(i), roue.yDe(i), debut)
            attendre(16)
        }
        if (photo != null) capturer(decor, photo)
        evenement(MotionEvent.ACTION_UP, roue.xDe(chemin.last()), roue.yDe(chemin.last()), debut)
        attendre(32)
    }

    private fun toucherLettre(i: Int) {
        val debut = SystemClock.uptimeMillis()
        evenement(MotionEvent.ACTION_DOWN, roue.xDe(i), roue.yDe(i), debut)
        evenement(MotionEvent.ACTION_UP, roue.xDe(i), roue.yDe(i), debut)
        attendre(32)
    }

    @Test
    fun unTraitEcritLeMotTelQueLeDictionnaireLEcrit() {
        poser()
        capturer(decor, "0_plateau")
        assertTrue(bandeau, bandeau.startsWith("3 lettres"))
        assertTrue("le sens est toujours là", bandeau.contains("roue"))
        tracer("Sand", "1_trait")
        assertEquals(setOf("Sand"), session.trouves)
        // Tracé en minuscules, écrit et rangé avec sa majuscule.
        assertEquals("Sand", cases("Sand"))
        val carte = Carnet.carte(ctx, "Sand")!!
        assertEquals("Sand", carte.forme)
        assertEquals(setOf(JeuCarte.FUEDEM), carte.jeux)
        tracer("sat")
        assertEquals("sat", cases("sat"))
        assertEquals("sat", Carnet.carte(ctx, "sat")!!.forme)
        attendre(250)
        capturer(decor, "2_trouve")

        // Un mot juste que la grille ne demande pas fait aussi sa carte.
        tracer("stand")
        assertEquals(setOf("Stand"), session.enPlus)
        assertEquals("Stand", Carnet.carte(ctx, "Stand")!!.forme)

        // Le bandeau revient seul au sens du mot cherché.
        attendre(2_800)
        assertTrue(bandeau, bandeau.startsWith("3 lettres"))
    }

    @Test
    fun uneErreurNeCouteRien() {
        poser()
        Sensations.journal = mutableListOf()
        tracer("tan")
        assertTrue(bandeau, bandeau.contains("tan") && bandeau.contains("n'est pas dans la grille"))
        assertTrue("sans son (${Sensations.journal})",
            Sensations.journal!!.none { it.cran >= Sensations.Geste.MOT_TROUVE.cran })
        assertEquals("sans rouge", Color.parseColor("#1C1C1C"), champ<TextView>("bandeau").currentTextColor)
        assertTrue(session.trouves.isEmpty())
        assertEquals(0, session.indices)
        assertEquals(0, Carnet.taille(ctx))
    }

    @Test
    fun toucherUneRangeeMontreSonSens() {
        poser()
        champ<Map<String, View>>("cadres")["Strand"]!!.performClick()
        assertTrue(bandeau, bandeau.startsWith("6 lettres") && bandeau.contains("plage"))
    }

    @Test
    fun revenirEnArriereDefaitLaDerniereLettre() {
        poser()
        val (s, a, n, d) = rangs("sand")
        val r = rangs("r").first()
        tracer(listOf(s, a, r, a, n, d))
        assertEquals(setOf("Sand"), session.trouves)
    }

    @Test
    fun onPeutToucherLesLettresUneAUne() {
        poser()
        rangs("sand").forEach { toucherLettre(it) }
        assertEquals("proposé seul une fois complet", setOf("Sand"), session.trouves)
        // Un mot que la grille n'attend pas se propose en retouchant la dernière.
        rangs("stand").forEach { toucherLettre(it) }
        assertTrue(session.enPlus.isEmpty())
        toucherLettre(rangs("stand").last())
        assertEquals(setOf("Stand"), session.enPlus)
    }

    @Test
    fun horsDesLettresLEcranGardeLeDoigt() {
        poser()
        assertFalse(evenement(MotionEvent.ACTION_DOWN, roue.width / 2f, roue.height / 2f, SystemClock.uptimeMillis()))
    }

    @Test
    fun lIndiceEcritLeMotChoisiSansDonnerDeCarte() {
        poser()
        appeler("choisir", "sat")
        repeat(3) { champ<View>("btnIndice").performClick() }
        assertEquals(setOf("sat"), session.montres)
        assertEquals("sat", cases("sat"))
        assertNull(Carnet.carte(ctx, "sat"))
        assertEquals("on passe au mot suivant", "Rad", memoire.choisi)
        // Mélanger ne coûte rien et garde les lettres.
        champ<View>("btnMelanger").performClick()
        assertEquals("tsdnar".toList().sorted(), session.ordre.sorted())
        assertEquals(3, session.indices)
        // Trois indices : une étoile.
        listOf("rad", "sand", "strand").forEach { tracer(it) }
        assertTrue(memoire.finie)
        assertEquals(1, memoire.etoiles)
        assertEquals(1, Etoiles.record(ctx, "fuedem_FACILE"))
    }

    @Test
    fun uneGrilleEcriteParLesIndicesNeVautRien() {
        poser()
        repeat(16) { champ<View>("btnIndice").performClick() }
        assertTrue(memoire.finie)
        assertEquals(0, memoire.etoiles)
        assertEquals(0, Carnet.taille(ctx))
    }

    @Test
    fun uneRotationGardeLaPartiePuisLeBilan() {
        poser()
        tracer("sat")
        tourner()
        assertEquals(setOf("sat"), session.trouves)
        listOf("rad", "sand", "strand").forEach { tracer(it) }
        assertTrue(memoire.finie)
        assertEquals(3, memoire.etoiles)
        assertFalse("la roue ne se prend plus", evenement(
            MotionEvent.ACTION_DOWN, roue.xDe(0), roue.yDe(0), SystemClock.uptimeMillis()
        ))
        appeler("montrerLeBilan")
        attendre(6_000)
        assertTrue(bilan("4_bilan").contains("La grille est complète."))
        tourner()
        attendre(6_000)
        assertTrue("la rotation rouvre le bilan", bilan("4_bilan").contains("La grille est complète."))
        // Refermé par le joueur, il ne revient pas.
        (ShadowDialog.getLatestDialog() as AlertDialog).dismiss()
        attendre(100)
        tourner()
        assertFalse(ShadowDialog.getLatestDialog().isShowing)
    }

    /** Sept lettres et six mots : la roue reste entière à l'écran, ses lettres assez grandes. */
    @Test
    fun leNiveauDifficileTient() {
        memoire.difficulte = CrosswordDifficulty.DIFFICILE
        appeler("nouvelleRoue")
        attendreLaRoue()
        capturer(decor, "3_difficile")
        assertEquals(6, session.roue.cibles.size)
        val pas = Math.hypot((roue.xDe(0) - roue.xDe(1)).toDouble(), (roue.yDe(0) - roue.yDe(1)).toDouble())
        assertTrue("$pas", pas / ctx.resources.displayMetrics.density >= 48)
        val o = IntArray(2).also { roue.getLocationInWindow(it) }
        assertTrue("la roue dépasse : ${o[1] + roue.height} > ${decor.height}", o[1] + roue.height <= decor.height)
    }

    /** Le jeu s'ouvre aussi sur une tablette couchée, en deux colonnes. */
    @Test
    @Config(qualifiers = "fr-w1280dp-h800dp-land-mdpi")
    fun surTablette() {
        assertTrue(DeuxColonnes.actives(activite))
        capturer(decor, "9_tablette")
        assertTrue(roue.isShown && roue.width > 0)
    }

    /** Neuf cartes au hub, dix avec Ouerwuert quand un réseau est là. */
    @Test
    fun leHubLePropose() = hub("8_hub")

    @Test
    @Config(qualifiers = "fr-w1280dp-h800dp-land-mdpi")
    fun leHubLeProposeSurTablette() = hub("8_hub_tablette")

    private fun hub(image: String) {
        val hub = SettingsActivity.GamesFragment()
        activite.supportFragmentManager.beginTransaction()
            .replace(android.R.id.content, hub, "hub").commitNow()
        attendre(500)
        val vignettes = vues(hub.requireView()).filter { it is VignetteJeu && it.isShown }
        assertEquals(if (com.example.kreyolkeyboard.ouerwuert.OuerwuertData.jouable(activite)) 10 else 9, vignettes.size)
        assertTrue("aucune vignette ne remplit l'écran", vignettes.last().height < decor.height / 3)
        val defilant = generateSequence(vignettes.last()) { it.parent as? View }.first { it is ScrollView } as ViewGroup
        capturer(defilant.getChildAt(0), image)
    }

    private fun vues(v: View): List<View> =
        listOf(v) + ((v as? ViewGroup)?.let { g -> (0 until g.childCount).flatMap { vues(g.getChildAt(it)) } }.orEmpty())
}
