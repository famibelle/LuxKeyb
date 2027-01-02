package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.ScrollView
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration
import java.util.Calendar
import kotlin.math.abs

/** L'appui long, du doigt posé à la pancarte refermée. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TenueTest {

    private lateinit var ctx: Context
    private lateinit var carte: VueChemin
    private lateinit var vie: VieDuChemin
    private lateinit var cadre: FrameLayout
    private lateinit var tenue: Tenue
    private lateinit var defile: ScrollView
    private val offertes = ArrayList<String>()
    private val p = FloatArray(4)

    @Before
    fun poser() {
        Nuit.maintenant = { Calendar.getInstance().apply { set(2027, 6, 15, 11, 0, 0) } }
        Saisons.rafraichir()
        Tact.journal = ArrayList()
        val activite = Robolectric.buildActivity(android.app.Activity::class.java).setup().get()
        ctx = activite
        val d = ctx.resources.displayMetrics.density
        cadre = FrameLayout(ctx)
        carte = VueChemin(ctx)
        carte.etat = VueChemin.Etat(IntArray(36) { 1 + it % 3 }, BooleanArray(36) { true }, 35, 35, List(6) { "" })
        vie = VieDuChemin(ctx)
        vie.carte = carte
        vie.trouvailles = Trouvailles.CACHETTES.map { it.id }.toSet()
        defile = ScrollView(ctx).apply { addView(carte.empiler(vie)) }
        vie.defilement = { defile.scrollY }
        cadre.addView(defile)
        cadre.addView(vie)
        activite.setContentView(cadre)
        cadre.measure(
            View.MeasureSpec.makeMeasureSpec((411 * d).toInt(), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec((560 * d).toInt(), View.MeasureSpec.EXACTLY)
        )
        cadre.layout(0, 0, cadre.measuredWidth, cadre.measuredHeight)
        tenue = Tenue(cadre, carte, vie, { (8 * d).toInt()..(cadre.height - (8 * d).toInt()) }, { offertes += it })
        vie.tram.ou(carte.rails, p)
        defile.scrollTo(0, (p[1] - 300 * d).toInt())
    }

    @After
    fun rendre() {
        Tact.journal = null
        Nuit.maintenant = { Calendar.getInstance() }
        Saisons.rafraichir()
    }

    private fun passer(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun geste(quoi: Int, x: Float, y: Float) =
        carte.onTouchEvent(MotionEvent.obtain(0, 60, quoi, x, y, 0))

    private fun poserLeDoigt() {
        vie.tram.ou(carte.rails, p)
        geste(MotionEvent.ACTION_DOWN, p[0], p[1])
    }

    /** Un point de la carte où l'objet [o] est seul sous le doigt. */
    private fun trouver(o: Rencontres.Objet): Pair<Float, Float> {
        val d = ctx.resources.displayMetrics.density
        fun libre(x: Float, y: Float) = x in 60 * d..350 * d && !carte.poseSurLaCarte(x, y, 30 * d) && vie.aTenir(x, y) == o
        return when (o) {
            Rencontres.Objet.TRAM -> { vie.tram.ou(carte.rails, p); p[0] to p[1] }
            Rencontres.Objet.EAU -> carte.eaux.fils.getValue(1).let { f ->
                (0 until f.taille).map { f.x(it) to f.y(it) }.first { libre(it.first, it.second) && carte.surLEau(it.first, it.second, 2 * d) && !vie.sousLaChute(it.first + 30 * d, it.second - 20 * d) && it.second < carte.centreY(8) } }
            Rencontres.Objet.ARBRE -> carte.houppiers(carte.centreY(9), carte.centreY(7)).map { it.x to it.y }.first { libre(it.first, it.second) }
            Rencontres.Objet.TUERM -> carte.ville.edifices.first { it.estLaCathedrale }.emprise
                .let { it.centerX() * d to it.centerY() * d }
            Rencontres.Objet.HEICHUEWEN -> vie.ancre(o, 0f, 0f).let { it.first to it.second - 12 * d }
            Rencontres.Objet.CASCADE -> attendre(1, o) { vie.ancre(o, 0f, 0f) }
            Rencontres.Objet.MAISON -> carte.ville.edifices.filter { !it.aDesCloches }.map { it.emprise.centerX() * d to it.emprise.centerY() * d }
                .first { vie.yALEcran(0f) < 1e6f && libre(it.first, it.second) }
            Rencontres.Objet.PENICHE -> attendre(3, o) { vie.ancre(o, -1f, -1f).takeIf { it.first > 0f && vie.yALEcran(it.second) in cadre.height * .3f..cadre.height * .7f } }
            Rencontres.Objet.BATEAU -> attendre(2, o) { vie.ancre(o, -1f, -1f).takeIf { it.first > 0f } }
            Rencontres.Objet.BUSE -> attendre(0, o) { vie.enVue(o) }
            Rencontres.Objet.MARTIN -> attendre(1, o) { vie.enVue(o) }
            Rencontres.Objet.DEMOISELLE -> attendre(2, o) { vie.enVue(o) }
            Rencontres.Objet.PAPILLON -> attendre(3, o) { vie.enVue(o) }
            Rencontres.Objet.HIRONDELLE -> attendre(4, o) { vie.enVue(o) }
            Rencontres.Objet.LUCIOLE -> attendre(0, o) { vie.enVue(o) }
        }
    }

    private val brouillon = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)

    /** Laisse vivre la [region] sous les yeux jusqu'à ce que la bête ou le bateau y paraisse. */
    private fun attendre(region: Int, o: Rencontres.Objet, quoi: () -> Pair<Float, Float>?): Pair<Float, Float> {
        val (haut, bas) = carte.bornesDeLaRegion(region)
        for (tour in 0 until 60) {
            defile.scrollTo(0, (haut + (bas - haut) * (.2f + .12f * (tour % 6)) - cadre.height / 2).toInt())
            repeat(6) {
                vie.avancer(.4f)
                cadre.draw(Canvas(brouillon))
                quoi()?.takeIf { vie.aTenir(it.first, it.second) == o }?.let { return it }
            }
        }
        throw AssertionError("rien ne paraît dans la région $region")
    }

    private fun jouer(scene: Rencontres.Scene, o: Rencontres.Objet = Rencontres.Objet.TRAM) {
        tenue.ranger()
        tenue.scenario = { Rencontres.Rencontre(scene, true) }
        vie.nuit = o == Rencontres.Objet.LUCIOLE
        carte.nuit = vie.nuit
        if (o == Rencontres.Objet.TRAM) poserLeDoigt() else {
            val (x, y) = trouver(o)
            defile.scrollTo(0, (y - cadre.height * .45f).toInt())
            cadre.draw(Canvas(brouillon))
            // Un oiseau passe devant : on le laisse passer.
            for (k in 0 until 20) if (vie.aTenir(x, y) != o) { vie.avancer(.5f); cadre.draw(Canvas(brouillon)) }
            p[0] = x; p[1] = y
            assertEquals("ce n'est pas ce qu'on tient", o, vie.aTenir(x, y))
            geste(MotionEvent.ACTION_DOWN, x, y)
        }
        passer(520)
        vie.avancer(.02f)
    }

    @Test
    fun appuyerLongtempsOuvreUnePancarteEtRetientLeTram() {
        poserLeDoigt()
        passer(300)
        assertNull("trop tôt", tenue.pancarte)
        passer(250)
        assertEquals("den Tram", tenue.pancarte?.mot)
        assertEquals(listOf(Tact.Motif.ETIQUETTE), Tact.journal)
        repeat(40) { vie.avancer(.05f) }
        assertEquals("le tram n'attend pas", 0f, vie.tram.vitesse, .01f)
        passer(20_000)
        assertNotNull("elle se ferme sous le doigt", tenue.pancarte)
        geste(MotionEvent.ACTION_UP, p[0], p[1])
        passer(1_000)
        assertNotNull("pas le temps de lire", tenue.pancarte)
        passer(8_000)
        assertNull("elle reste ouverte", tenue.pancarte)
        repeat(40) { vie.avancer(.05f) }
        assertTrue("le tram ne repart pas", abs(vie.tram.vitesse) > Tram.ALLURE * .9f)
    }

    @Test
    fun glisserNEstPasAppuyer() {
        poserLeDoigt()
        geste(MotionEvent.ACTION_MOVE, p[0], p[1] + 30f)
        passer(900)
        assertNull(tenue.pancarte)
        poserLeDoigt()
        geste(MotionEvent.ACTION_CANCEL, p[0], p[1])
        passer(900)
        assertNull(tenue.pancarte)
    }

    /** Chaque scène dit quelque chose, tient dans l'écran et se referme ; une question se laisse répondre. */
    @Test
    fun lesVingtScenesSeJouent() {
        for (o in Rencontres.Objet.values()) for (scene in Rencontres.Scene.values()) {
            jouer(scene, o)
            val papier = tenue.pancarte
            assertNotNull("$scene ne dit rien ($o)", papier)
            papier!!
            if (scene == Rencontres.Scene.ECOUTE) repeat(3) { Thread.sleep(40); passer(30) }
            cadre.measure(
                View.MeasureSpec.makeMeasureSpec(cadre.width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(cadre.height, View.MeasureSpec.EXACTLY)
            )
            cadre.layout(0, 0, cadre.width, cadre.height)
            assertTrue("$scene est vide", papier.mot.isNotBlank())
            val haut = papier.y
            assertTrue("$scene sort de l'écran", haut >= 0f && haut + papier.height <= cadre.height && papier.left >= 0)
            if (o == Rencontres.Objet.TRAM) vie.tram.ou(carte.rails, p)
            if (scene != Rencontres.Scene.CONDUITE) {
                val y = vie.yALEcran(p[1])
                assertTrue("$scene cache l'objet ($o)", haut + papier.height < y - 20f || haut > y + 20f)
            }
            geste(MotionEvent.ACTION_UP, p[0], p[1])
            if (papier.attend) {
                // On essaie tout, plusieurs fois : une erreur ne ferme rien.
                repeat(6) { papier.boutons.forEach { it.performClick() } }
                assertFalse("$scene ne se résout pas", papier.attend)
            }
            passer(26_000)
            assertNull("$scene ne se referme pas", tenue.pancarte)
        }
        assertTrue("le fanion n'est pas resté", vie.tram.fanion)
        assertTrue("la péniche et le bateau n'ont pas gardé la leur", vie.pavois && vie.bouee)
        assertEquals("une marque par objet", Rencontres.Objet.values().size - 3, vie.apparitions.marques.size)
    }

    @Test
    fun leDoigtConduitLeTram() {
        jouer(Rencontres.Scene.CONDUITE)
        val depart = p[0]
        for (but in listOf(320f, 90f)) {
            // Le doigt suit la voie, comme on la suit des yeux.
            val i = (0 until carte.rails.taille).minByOrNull { abs(carte.rails.x(it) - but) }!!
            repeat(80) { geste(MotionEvent.ACTION_MOVE, carte.rails.x(i), carte.rails.y(i)); vie.avancer(.05f) }
            vie.tram.ou(carte.rails, p)
            assertTrue("parti de $depart, il est en ${p[0]} et non en $but", abs(p[0] - but) < 40f)
        }
        geste(MotionEvent.ACTION_UP, p[0], p[1])
        assertNull(vie.tram.cible)
    }

    /** Tenue, la bête ou la péniche s'arrête ; menée, elle suit ; lâchée, elle reprend sa route. */
    @Test
    fun ceQuOnTientSArreteEtSuitLeDoigt() {
        for (o in listOf(Rencontres.Objet.PAPILLON, Rencontres.Objet.PENICHE)) {
            fun ou() = vie.ancre(o, p[0], p[1])
            fun vivre(n: Int) = repeat(n) { vie.avancer(.05f); cadre.draw(Canvas(brouillon)) }
            jouer(Rencontres.Scene.PHRASE, o)
            val pose = ou()
            vivre(40)
            assertEquals("$o ne s'arrête pas", pose.first, ou().first, 2f)
            assertEquals("$o ne s'arrête pas", pose.second, ou().second, 2f)
            geste(MotionEvent.ACTION_UP, p[0], p[1])
            jouer(Rencontres.Scene.CONDUITE, o)
            val depart = ou()
            val but = depart.second + 60f
            geste(MotionEvent.ACTION_MOVE, p[0], but)
            vivre(60)
            assertTrue("$o ne suit pas le doigt", ou().second - depart.second > 35f)
            geste(MotionEvent.ACTION_UP, p[0], but)
            tenue.ranger()
            val lache = ou()
            vivre(80)
            assertTrue("$o ne repart pas", abs(ou().second - lache.second) + abs(ou().first - lache.first) > 3f)
        }
    }

    /** Ce que la saison ou l'heure a fait partir ne se tient plus, même là où on l'a vu. */
    @Test
    fun ceQuiNEstPasLaNeSeTientPas() {
        val (x, y) = trouver(Rencontres.Objet.PAPILLON)
        vie.nuit = true
        cadre.draw(Canvas(brouillon))
        assertFalse(vie.aTenir(x, y) == Rencontres.Objet.PAPILLON)
        vie.nuit = false
        val (bx, by) = trouver(Rencontres.Objet.BATEAU)
        vie.nuit = true
        cadre.draw(Canvas(brouillon))
        assertEquals("la nuit, le bateau est rentré", Rencontres.Objet.EAU, vie.aTenir(bx, by))
    }

    @Test
    fun laCarteGagneeTombeQuandLaPancarteSeFerme() {
        // La vingtième donne la carte du tram.
        for (jour in 0..6) repeat(3) {
            if (Rencontres.vues(ctx, Rencontres.Objet.TRAM) < 19) Rencontres.suivante(ctx, Rencontres.Objet.TRAM, jour)
        }
        poserLeDoigt()
        passer(520)
        assertTrue(offertes.isEmpty())
        geste(MotionEvent.ACTION_UP, p[0], p[1])
        passer(12_000)
        assertEquals(listOf("Tram"), offertes)
        assertEquals(20, Rencontres.vues(ctx, Rencontres.Objet.TRAM))
    }

    /** Toutes les apparitions, une par ligne, à quatre moments : `-Pplanche=<dossier>`. */
    @Test
    fun toutesLesApparitions() {
        val dossier = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it, "apparitions") }
        val e = 3f
        for ((page, sortes) in Apparitions.Sorte.values().toList().chunked(12).withIndex()) {
            val b = Bitmap.createBitmap(8 * 120 * 3 / 2, 6 * 110 * 3 / 2, Bitmap.Config.ARGB_8888)
            val c = Canvas(b)
            c.drawColor(android.graphics.Color.parseColor("#A9C486"))
            for ((i, s) in sortes.withIndex()) for (k in 0 until 4) {
                val a = Apparitions(e / 2)
                val x = (i % 2 * 4 + k) * 180f + 90f
                val y = i / 2 * 165f + 130f
                if (s.duree == 0f) a.marques[s] = x to y else a.paraitre(s, x, y)
                a.avancer(if (s.duree == 0f) 1.7f * k else s.duree * (.16f + .23f * k))
                c.save()
                c.clipRect(x - 90f, y - 130f, x + 90f, y + 35f)
                a.dessiner(c, false)
                c.restore()
            }
            if (dossier != null) File(dossier.apply { mkdirs() }, "$page.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 90, it) }
        }
    }

    /** Des images de chaque scène, pour les regarder : `-Pplanche=<dossier>`. */
    @Test
    @Config(qualifiers = "fr-w411dp-h923dp-xhdpi")
    fun planches() {
        val dossier = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it, "tenue") } ?: return
        val scenes = listOf(
            Rencontres.Scene.VISITE, Rencontres.Scene.IMPREVU, Rencontres.Scene.MARQUE, Rencontres.Scene.MOMENT,
            Rencontres.Scene.REPONSE, Rencontres.Scene.MERVEILLE, Rencontres.Scene.LETTRES
        )
        for (o in Rencontres.Objet.values()) for (scene in scenes) {
            jouer(scene, o)
            geste(MotionEvent.ACTION_UP, p[0], p[1])
            val sous = File(dossier, "$o-$scene").apply { mkdirs() }
            if (scene == scenes[0]) vie.ancre(o, p[0], p[1]).let { File(dossier, "pos.txt").appendText("$o=${it.first.toInt()},${vie.yALEcran(it.second).toInt()}\n") }
            val b = Bitmap.createBitmap(cadre.width, cadre.height, Bitmap.Config.ARGB_8888)
            for (i in 0 until 4) {
                passer(if (i == 0) 600 else 1_200)
                repeat(if (i == 0) 12 else 24) { vie.avancer(.05f) }
                cadre.measure(
                    View.MeasureSpec.makeMeasureSpec(cadre.width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(cadre.height, View.MeasureSpec.EXACTLY)
                )
                cadre.layout(0, 0, cadre.width, cadre.height)
                cadre.draw(Canvas(b))
                File(sous, "$i.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 90, it) }
            }
        }
    }
}
