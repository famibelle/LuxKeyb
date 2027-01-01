package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Les animaux de la carte ne s'éteignent plus d'un coup : la buse plonge
 * avant d'arriver sur un nom, les autres s'effacent. Et le téléphone penché
 * fait du vent, sans jamais pousser personne sur un nom ni hors de la carte.
 *
 * Les bandes d'images ne s'écrivent qu'avec `-Pplanche=<dossier>`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class VolDesAnimauxTest {

    private val ctx: Context = RuntimeEnvironment.getApplication()
    private val image = 1f / 60f

    @Before
    fun midiEnEte() = ilEst(7)

    @After
    fun rendreLHeure() {
        Nuit.maintenant = { Calendar.getInstance() }
    }

    private fun ilEst(mois: Int) {
        Nuit.maintenant = { Calendar.getInstance().apply { set(2027, mois - 1, 15, 12, 0, 0) } }
    }

    private fun carte(largeur: Int) = VueChemin(ctx).apply {
        measure(
            View.MeasureSpec.makeMeasureSpec(largeur, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        layout(0, 0, measuredWidth, measuredHeight)
    }

    private fun vie(carte: VueChemin, region: Int) = VieDuChemin(ctx).apply {
        this.carte = carte
        val (haut, bas) = carte.bornesDeLaRegion(region)
        defilement = { haut.toInt() }
        layout(0, 0, carte.width, (bas - haut).toInt())
    }

    private fun buses(vie: VieDuChemin) = prive<Array<VolDeLaBuse>>(vie, "buses")

    private fun clartes(vie: VieDuChemin) =
        prive<FloatArray>(prive<Presences>(vie, "presences"), "valeurs")

    @Suppress("UNCHECKED_CAST")
    private fun <T> prive(de: Any, nom: String): T =
        de.javaClass.getDeclaredField(nom).apply { isAccessible = true }.get(de) as T

    private val toile = Canvas(Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888))

    /** Deux minutes de vol, sans vent puis penché d'un côté et de l'autre. */
    @Test
    fun laBusePlongeEtNeCouvreAucunNom() {
        for (largeur in intArrayOf(320, 360, 411, 600, 800)) {
            val carte = carte(largeur)
            val vie = vie(carte, 0)
            val avant = Array(2) { FloatArray(5) { Float.NaN } }
            val visible = IntArray(2)
            val auCalme = IntArray(2)
            val piques = IntArray(2)
            val effacees = IntArray(2)
            val etats = arrayOfNulls<VolDeLaBuse.Temps>(2)
            val images = 150 * 60
            // Deux tours pleins de la première, sans un souffle.
            val calme = 57 * 60
            for (n in 0 until images) {
                vie.roulis = when {
                    n < calme -> 0f
                    (n / 400) % 2 == 0 -> -0.5f
                    else -> 0.5f
                }
                vie.avancer(image)
                vie.draw(toile)
                buses(vie).forEachIndexed { k, b ->
                    if (b.opacite > 0.5f && b.altitude > 0.5f) {
                        visible[k]++
                        if (n < calme) auCalme[k]++
                    }
                    if (b.etat != etats[k]) {
                        if (b.etat == VolDeLaBuse.Temps.PIQUE) piques[k]++
                        if (b.etat == VolDeLaBuse.Temps.EFFACEE) effacees[k]++
                        etats[k] = b.etat
                    }
                    if (b.opacite > 0.35f) {
                        assertTrue(
                            "à $largeur dp, la buse $k est sur un nom (${b.etat})",
                            !carte.poseSurLaCarte(b.x, b.y)
                        )
                        assertTrue("à $largeur dp, la buse $k sort", b.x > 8f && b.x < largeur - 8f)
                    }
                    val a = avant[k]
                    if (!a[0].isNaN() && maxOf(a[2], b.opacite) > 0.1f) {
                        assertTrue("la buse $k saute", hypot(b.x - a[0], b.y - a[1]) < 3f)
                        assertTrue("la buse $k s'éteint d'un coup", abs(b.opacite - a[2]) < 0.15f)
                        assertTrue("la buse $k change de taille d'un coup", abs(b.altitude - a[3]) < 0.06f)
                        assertTrue(
                            "la buse $k pivote sur place",
                            abs(Volants.tourner(0f, b.cap - a[4], 1f)) < 1.6f
                        )
                    }
                    a[0] = b.x; a[1] = b.y; a[2] = b.opacite; a[3] = b.altitude; a[4] = b.cap
                }
            }
            for (k in 0..1) {
                println("$largeur dp, buse $k : visible ${100 * visible[k] / images} % (sans vent ${100 * auCalme[k] / calme} %), ${piques[k]} piqués, ${effacees[k]} effacements")
                assertTrue("à $largeur dp, la buse $k ne plonge jamais", piques[k] >= 2)
                assertTrue("à $largeur dp, on ne voit pas assez la buse $k", visible[k] > images * 0.45f)
                assertTrue("à $largeur dp, la buse $k s'efface au lieu de plonger", effacees[k] <= piques[k] / 2)
            }
        }
    }

    /** Sans vent ni secousse, la tête va où va le corps. */
    @Test
    fun laBuseVaLaTeteLaPremiere() {
        val vie = vie(carte(411), 0)
        val b = buses(vie)[0]
        var x = Float.NaN
        var y = Float.NaN
        repeat(60 * 60) {
            vie.avancer(image)
            vie.draw(toile)
            if (!x.isNaN() && b.etat == VolDeLaBuse.Temps.PLANE) {
                val ecart = Volants.tourner(Volants.cap(b.x - x, b.y - y), b.cap, 1f) -
                    Volants.cap(b.x - x, b.y - y)
                assertTrue("elle vole de travers de $ecart degrés", abs(ecart) < 9f)
            }
            x = b.x; y = b.y
        }
    }

    /** La secousse pousse tout le monde sans prévenir : personne ne saute. */
    @Test
    fun laSecousseNEteintPersonne() {
        for (region in 0..5) {
            val vie = vie(carte(411), region)
            var avant: FloatArray? = null
            val opacites = FloatArray(2) { Float.NaN }
            repeat(40 * 60) { n ->
                if (n % 370 == 200) vie.secouer(1f)
                vie.avancer(image)
                vie.draw(toile)
                val valeurs = clartes(vie).copyOf()
                avant?.forEachIndexed { i, a ->
                    assertTrue(
                        "région $region, l'animal $i s'éteint d'un coup : $a puis ${valeurs[i]}",
                        abs(valeurs[i] - a) < 0.15f
                    )
                }
                // La première image pose les valeurs, les suivantes les raccordent.
                avant = valeurs
                if (region == 0) buses(vie).forEachIndexed { k, b ->
                    if (!opacites[k].isNaN()) assertTrue(abs(b.opacite - opacites[k]) < 0.15f)
                    opacites[k] = b.opacite
                }
            }
        }
    }

    /** L'automne, les neuf grues passent devant les noms sans clignoter. */
    @Test
    fun lesGruesSEffacentEnDouceur() {
        ilEst(10)
        val vie = vie(carte(411), 2)
        vie.layout(0, 0, 411, 800)
        var avant = FloatArray(0)
        var effacees = 0
        repeat(22 * 60) {
            vie.avancer(image)
            vie.draw(toile)
            val valeurs = clartes(vie).copyOfRange(10, 19)
            avant.forEachIndexed { k, a ->
                // La première fois qu'une grue entre, sa valeur se pose ; elle
                // est alors hors de l'écran.
                if (a > 0f) assertTrue("la grue $k : $a puis ${valeurs[k]}", abs(valeurs[k] - a) < 0.15f)
                if (a > 0f && valeurs[k] == 0f) effacees++
            }
            avant = valeurs
        }
        assertTrue("aucune grue n'est passée devant un nom", effacees > 0)
    }

    /** Bord droit qui descend : l'air part à droite. Une main qui tremble ne fait rien. */
    @Test
    fun leVentPartDuCotePenche() {
        assertEquals(0f, Vent.cible(0.04f), 0f)
        assertEquals(0f, Vent.cible(-0.04f), 0f)
        assertEquals(1f, Vent.cible(-0.45f), 0f)
        assertEquals(-1f, Vent.cible(0.45f), 0f)
        val vent = Vent()
        repeat(18) { vent.avancer(-0.5f, image) }
        assertTrue("l'aile tarde", vent.souffle > 0.85f)
        assertTrue("le vol suit la main comme une bille", vent.derive < 0.3f)
        repeat(102) { vent.avancer(-0.5f, image); assertTrue(vent.derive <= 1.001f) }
        assertTrue("le vent n'emporte rien en deux secondes", vent.derive > 0.9f)
        repeat(240) { vent.avancer(0f, image) }
        assertEquals("elle ne revient pas à son cercle", 0f, vent.derive, 0.02f)
    }

    /** La même heure rend la même scène, même sans l'avoir regardée venir. */
    @Test
    fun lHeureFaitLaScene() {
        val carte = carte(411)
        val suivie = vie(carte, 0)
        repeat(50 * 20) { suivie.avancer(0.02f); suivie.draw(toile) }
        val posee = vie(carte, 0)
        posee.temps = suivie.temps
        posee.draw(toile)
        for (k in 0..1) {
            val a = buses(suivie)[k]
            val b = buses(posee)[k]
            assertEquals(a.etat, b.etat)
            assertEquals(a.altitude, b.altitude, 0.1f)
        }
    }

    // ---- Les bandes d'images

    private val dossier: File? =
        System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it, "vol") }

    /** Une bande : [images] vues de la même fenêtre, prises tous les [pas] instants. */
    private fun bande(
        nom: String, vie: VieDuChemin, carte: VueChemin, cx: Float, cy: Float,
        images: Int, pas: Int, colonnes: Int = 6, avantImage: (Int) -> Unit = {}
    ) {
        val cote = 170
        val zoom = 2f
        val c = (cote * zoom).toInt()
        val lignes = (images + colonnes - 1) / colonnes
        val b = Bitmap.createBitmap(c * colonnes, c * lignes, Bitmap.Config.ARGB_8888)
        val toile = Canvas(b)
        toile.drawColor(Color.WHITE)
        val encre = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 20f; color = Color.BLACK }
        (carte.parent as? android.view.ViewGroup)?.removeAllViews()
        val pile = carte.empiler(vie)
        pile.measure(
            View.MeasureSpec.makeMeasureSpec(carte.width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(carte.height, View.MeasureSpec.EXACTLY)
        )
        pile.layout(0, 0, carte.width, carte.height)
        val haut = vie.defilement().toFloat()
        val debut = vie.temps
        for (n in 0 until images) {
            avantImage(n)
            if (n > 0) repeat(pas) { vie.avancer(image); vie.draw(this.toile) }
            toile.save()
            toile.translate((n % colonnes) * c.toFloat(), (n / colonnes) * c.toFloat())
            toile.clipRect(2, 2, c - 2, c - 2)
            toile.save()
            toile.scale(zoom, zoom)
            toile.translate(cote / 2f - cx, cote / 2f - cy)
            pile.draw(toile)
            toile.translate(0f, haut)
            vie.draw(toile)
            toile.restore()
            toile.drawText("%.2f s".format(vie.temps - debut), 10f, 26f, encre)
            toile.restore()
        }
        dossier!!.mkdirs()
        File(dossier, "$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun etat(): VueChemin.Etat {
        val n = Chemin.NIVEAUX.size
        return VueChemin.Etat(
            IntArray(n) { if (it < 3) 2 else 0 }, BooleanArray(n) { it < 4 }, 4, 0,
            Chemin.Monde.values().map { it.name }
        )
    }

    @Test
    fun bandes() {
        if (dossier == null) return
        val carte = carte(411).apply { etat = etat() }
        val b: VolDeLaBuse
        var vie = vie(carte, 0)
        fun jusqua(vie: VieDuChemin, k: Int, e: VolDeLaBuse.Temps) {
            var n = 0
            while (buses(vie)[k].etat != e && n++ < 6000) { vie.avancer(image); vie.draw(toile) }
        }
        repeat(60) { vie.avancer(image); vie.draw(toile) }
        jusqua(vie, 0, VolDeLaBuse.Temps.PIQUE)
        b = buses(vie)[0]
        bande("1_pique", vie, carte, b.x, b.y, 12, 6)
        jusqua(vie, 0, VolDeLaBuse.Temps.REMONTE)
        bande("2_remontee", vie, carte, b.x, b.y, 12, 9)
        vie = vie(carte, 0)
        jusqua(vie, 0, VolDeLaBuse.Temps.REMONTE)
        repeat(240) { vie.avancer(image); vie.draw(toile) }
        bande("3_vent_a_droite", vie, carte, buses(vie)[0].x, buses(vie)[0].y, 12, 12) { vie.roulis = -0.45f }
        // De quoi monter deux films : le piqué et le retour, puis le vent.
        vie = vie(carte, 0)
        jusqua(vie, 0, VolDeLaBuse.Temps.PIQUE)
        val debut = vie.temps - 1.5f
        vie = vie(carte, 0).apply { temps = debut; draw(toile) }
        bande("film_pique", vie, carte, carte.centreX(2), carte.centreY(2), 304, 3, 16)
        vie = vie(carte, 0)
        jusqua(vie, 1, VolDeLaBuse.Temps.REMONTE)
        repeat(100) { vie.avancer(image); vie.draw(toile) }
        bande("film_vent", vie, carte, carte.centreX(4) + 15f, carte.centreY(4) - 15f, 192, 3, 16) { n ->
            vie.roulis = if (n in 20..90) -0.45f else if (n in 91..150) 0.45f else 0f
        }
        for ((nom, region, niveau) in listOf(
            Triple("4_hirondelle", 4, 25), Triple("5_machaon", 3, 19)
        )) {
            vie = vie(carte, region)
            // On attend que l'un d'eux s'efface, et on recule un peu.
            val rang = if (region == 4) 6 else 4
            var n = 0
            do { vie.avancer(image); vie.draw(toile) } while ((clartes(vie)[rang] != 1f || n < 30) && n++ < 9000)
            while (clartes(vie)[rang] == 1f && n++ < 20000) { vie.avancer(image); vie.draw(toile) }
            val quand = vie.temps - 0.2f
            vie = vie(carte, region).apply { temps = quand }
            bande(nom, vie, carte, carte.centreX(niveau), carte.centreY(niveau), 12, 3)
        }
    }
}
