package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import android.widget.EditText
import androidx.fragment.app.FragmentActivity
import com.example.kreyolkeyboard.VisiteGuidee
import org.json.JSONObject
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Les écrans des nouveautés du carnet reprises de Kyara
 * (`IDEES-A-EXPLORER.md`), rendus par le vrai code dans un téléphone de
 * 360 × 800 dp, pour être montrés au propriétaire au fil de leur réalisation.
 * Ne tourne qu'avec `-Pplanche=<dossier> -PplancheCarnet`, comme
 * [CaptureCarnetTest], dont il reprend le carnet de départ.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureNouveautesTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    private fun attendre(fois: Int = 40) {
        repeat(fois) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(150)
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun capturer(v: View, nom: String) {
        val l = 720
        val h = 1600
        v.measure(View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        v.layout(0, 0, l, h)
        val b = Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        dossier!!.mkdirs()
        File(dossier, nom).outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Le carnet de [CaptureCarnetTest] : les mots de huit grilles de Wuertplaz. */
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

    private fun ouvrir(): CarnetFragment {
        val activite = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val f = CarnetFragment()
        f.show(activite.supportFragmentManager, "carnet")
        attendre()
        return f
    }

    private fun champ(f: CarnetFragment, nom: String): Any? =
        CarnetFragment::class.java.getDeclaredField(nom).apply { isAccessible = true }.get(f)

    /** Idée 17 : un sens tapé dans la recherche ne garde que ses cartes. */
    @Test
    fun recherche() {
        assumeTrue(actif())
        remplir()
        val f = ouvrir()
        (champ(f, "champRecherche") as EditText).setText("ver")
        // La recherche attend 200 ms de silence : l'horloge de Robolectric
        // n'avance pas toute seule.
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(400))
        attendre(10)
        capturer(f.dialog!!.window!!.decorView, "17_recherche.png")
    }

    /** Ouvre la première carte de [palier] du carnet, comme au toucher de sa vignette. */
    private fun ouvrirCarte(f: CarnetFragment, palier: Rarete): ContenuCarte {
        val ctx = RuntimeEnvironment.getApplication()
        val c = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }.first { it.rarete == palier }
        CarnetFragment::class.java.getDeclaredMethod("montrerCarte", ContenuCarte::class.java, List::class.java)
            .apply { isAccessible = true }.invoke(f, c, listOf(c))
        attendre()
        return c
    }

    /** Idée 19 : une carte verrouillée, « Céder » pâli. */
    @Test
    fun verrou() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences("carnet_verrous", Context.MODE_PRIVATE).edit().clear().commit()
        val f = ouvrir()
        val c = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }.first { it.rarete == Rarete.TRES_RARE }
        Verrous.basculer(ctx, c.carte.forme)
        ouvrirCarte(f, Rarete.TRES_RARE)
        capturer(f.dialog!!.window!!.decorView, "19_verrou.png")
    }

    /**
     * Ouvre une pochette de Wuertplaz : neuf cartes du carnet, dont trois
     * neuves qui font avancer une série, puis touche la scène [touches] fois.
     */
    private fun pochette(touches: Int, rejouer: Boolean = false): View {
        val ctx = RuntimeEnvironment.getApplication()
        val activite = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val hote = activite.findViewById<android.view.ViewGroup>(android.R.id.content)
        val cartes = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }
        val contenus = (Rarete.values().mapNotNull { r -> cartes.firstOrNull { it.rarete == r } } +
            cartes).distinctBy { it.carte.forme }.take(9)
        val neuves = contenus.take(3).map { it.carte.forme }.toSet()
        val avancees = Series.avanceesPar(ctx, contenus.take(3).map { it.carte })
        val voile = Booster.ouvrir(
            hote, JeuCarte.WUERTPLAZ, contenus, neuves, animations = false,
            seriesAvancees = avancees.ifEmpty { mapOf(contenus[0].carte.forme to "Les paysages · 17/90") },
            surRejouer = if (rejouer) ({}) else null,
            surCarnet = {}, surFin = {}
        )!!
        attendre(10)
        fun trouver(v: View): ScenePochette? = v as? ScenePochette ?: (v as? android.view.ViewGroup)?.let { g ->
            (0 until g.childCount).firstNotNullOfOrNull { trouver(g.getChildAt(it)) }
        }
        val tape = trouver(voile)!!.surTape
        repeat(touches) { tape(); attendre(6) }
        return activite.window.decorView
    }

    /** Idées 1 et 2 : la bande des cartes du paquet, la série qui avance. */
    @Test
    fun bandePochette() {
        assumeTrue(actif())
        remplir()
        capturer(pochette(0), "01_bande_pochette.png")
    }

    @Test
    fun bandePochetteAvancee() {
        assumeTrue(actif())
        remplir()
        capturer(pochette(4), "01_bande_pochette_5.png")
    }

    /** Idées 3 et 4 : le bilan en mosaïque, et « Rejouer ». */
    @Test
    fun bilanMosaique() {
        assumeTrue(actif())
        remplir()
        val v = pochette(9, rejouer = true)
        // Les vignettes demandent leur paysage au premier dessin.
        capturer(v, "03_bilan_mosaique.png")
        attendre(20)
        capturer(v, "03_bilan_mosaique.png")
    }

    private fun tous(v: View): List<View> = listOf(v) +
        ((v as? android.view.ViewGroup)?.let { g -> (0 until g.childCount).flatMap { tous(g.getChildAt(it)) } } ?: emptyList())

    /**
     * Les animateurs de vues ne tournent pas sous Robolectric : la carte reste
     * à -85°, où le retournement la commence. On la pose à plat, comme à la
     * fin du retournement, pour que son halo se montre.
     */
    private fun poserLesCartes(decor: View) {
        tous(decor).filterIsInstance<HaloCarte>().forEach { h ->
            // Son alpha suit la carte à chaque image, ce qu'un dessin direct ne déclenche pas.
            h.alpha = 1f
            val g = h.parent as android.view.ViewGroup
            (0 until g.childCount).map { g.getChildAt(it) }.filter { it !is HaloCarte }.forEach {
                it.animate().cancel(); it.rotationY = 0f; it.alpha = 1f; it.translationX = 0f
            }
        }
        attendre(3)
    }

    /** Idée 9 : le halo du palier derrière la carte ouverte, décalé par l'inclinaison. */
    @Test
    fun haloCarte() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences("carnet_verrous", Context.MODE_PRIVATE).edit().clear().commit()
        val f = ouvrir()
        val decor = f.dialog!!.window!!.decorView
        // Le retournement et le voile s'animent : l'horloge doit avancer.
        val horloge = { shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(3)); attendre(5) }
        ouvrirCarte(f, Rarete.TRES_RARE)
        horloge()
        poserLesCartes(decor)
        capturer(decor, "09_halo_tres_rare.png")
        ouvrirCarte(f, Rarete.RARE)
        horloge()
        poserLesCartes(decor)
        capturer(decor, "09_halo_rare.png")
    }

    /** Idée 18 : les séries les plus avancées d'abord. */
    @Test
    fun filtresSeries() {
        assumeTrue(actif())
        remplir()
        val f = ouvrir()
        fun poser(nom: String, valeur: Any) =
            CarnetFragment::class.java.getDeclaredField(nom).apply { isAccessible = true }.set(f, valeur)
        poser("tri", Class.forName("com.example.kreyolkeyboard.carnet.CarnetFragment\$Tri").enumConstants.first { (it as Enum<*>).name == "SERIES" })
        val filtre = Class.forName("com.example.kreyolkeyboard.carnet.CarnetFragment\$FiltreSeries")
        poser("filtreSeries", filtre.enumConstants.first { (it as Enum<*>).name == "EN_COURS" })
        CarnetFragment::class.java.getDeclaredMethod("surlignerTri").apply { isAccessible = true }.invoke(f)
        CarnetFragment::class.java.getDeclaredMethod("remplirGrille").apply { isAccessible = true }.invoke(f)
        attendre(10)
        capturer(f.dialog!!.window!!.decorView, "18_series_avancees.png")
    }

    /** Rend la fenêtre d'un dialogue à sa taille, sur [largeur] pixels. */
    private fun capturerDialogue(d: android.app.Dialog, nom: String, largeur: Int = 620) {
        val v = d.window!!.decorView
        v.measure(View.MeasureSpec.makeMeasureSpec(largeur, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        v.layout(0, 0, largeur, v.measuredHeight)
        val b = Bitmap.createBitmap(largeur, v.measuredHeight, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, nom).outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Idée 20 : toucher une case vide dit où trouver sa carte. */
    @Test
    fun ouTrouver() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        val f = ouvrir()
        val tri = Class.forName("com.example.kreyolkeyboard.carnet.CarnetFragment\$Tri")
        CarnetFragment::class.java.getDeclaredField("tri").apply { isAccessible = true }
            .set(f, tri.enumConstants.first { (it as Enum<*>).name == "SERIES" })
        CarnetFragment::class.java.getDeclaredMethod("surlignerTri").apply { isAccessible = true }.invoke(f)
        CarnetFragment::class.java.getDeclaredMethod("remplirGrille").apply { isAccessible = true }.invoke(f)
        attendre(10)
        capturer(f.dialog!!.window!!.decorView, "20_fond.png")
        val formes = Carnet.cartes(ctx).map { it.forme }.toSet()
        val mot = Essentiels.pages(ctx, Serie.ESSENTIELS).themes.flatMap { it.mots }
            .filter { it !in formes }
            .first { OuTrouver.texte(ctx, Serie.ESSENTIELS, it).contains("•") }
        val dire = CarnetFragment::class.java.getDeclaredMethod("direOuTrouver", Serie::class.java, String::class.java)
            .apply { isAccessible = true }
        for ((serie, cle, nom) in listOf(
            Triple(Serie.ESSENTIELS, mot, "20_ou_trouver_mot.png"),
            Triple(Serie.NOMBRES, "17", "20_ou_trouver_nombre.png"),
            Triple(Serie.PAYSAGES, Series.PAYSAGES.first(), "20_ou_trouver_paysage.png")
        )) {
            dire.invoke(f, serie, cle)
            Thread.sleep(1500)
            attendre(10)
            val d = org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog()
            capturerDialogue(d, nom)
            d.dismiss()
        }
    }

    /** Idées 10 à 16 : le dos de la carte, la fiche du mot. */
    @Test
    fun dosDeCarte() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences("carnet_verrous", Context.MODE_PRIVATE).edit().clear().commit()
        val f = ouvrir()
        val decor = f.dialog!!.window!!.decorView
        // Une carte qui a des phrases et d'autres formes.
        val c = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }.first { c ->
            val fiche = com.example.kreyolkeyboard.TranslationDictionary.fiche(ctx, c.carte.forme)
            fiche.formes.size >= 2 && com.example.kreyolkeyboard.TranslationDictionary.exemplesTraduits(ctx, fiche).isNotEmpty()
        }
        CarnetFragment::class.java.getDeclaredMethod("montrerCarte", ContenuCarte::class.java, List::class.java)
            .apply { isAccessible = true }.invoke(f, c, listOf(c))
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(3)); attendre(5)
        poserLesCartes(decor)
        val lecteur = CarnetFragment::class.java.getDeclaredField("lecteur").apply { isAccessible = true }.get(f) as LecteurCartes
        val posee = LecteurCartes::class.java.getDeclaredField("posee").apply { isAccessible = true }
        posee.setBoolean(lecteur, true)
        capturer(decor, "10_face.png")
        lecteur.retourner()
        // On saute au bout du demi-tour et on pose le dos à plat.
        val carte = lecteur.carteMontree!!
        val dos = LecteurCartes::class.java.getDeclaredField("dos").apply { isAccessible = true }.get(lecteur) as View
        lecteur.demiTour?.end(); carte.animate().cancel(); dos.animate().cancel()
        carte.visibility = View.INVISIBLE; carte.rotationY = 0f
        dos.visibility = View.VISIBLE; dos.rotationY = 0f
        attendre(3)
        capturer(decor, "10_dos.png")
        val defile = tous(dos).filterIsInstance<android.widget.ScrollView>().first()
        defile.scrollTo(0, 100000)
        (LecteurCartes::class.java.getDeclaredField("provenance").apply { isAccessible = true }.get(lecteur) as View).alpha = 0f
        capturer(decor, "10_dos_bas.png")
    }

    /**
     * Idée 8 : la carte en main. Le doigt se pose en haut à droite, attend le
     * quart de seconde, puis glisse vers le coin. Le dessin logiciel de
     * Robolectric ignore `rotationX` et `rotationY` : on relit l'angle que le
     * code a donné à la carte et on la redessine en perspective, comme le
     * ferait le GPU.
     */
    /**
     * Idée 32 : le demi-tour de la carte ouverte, image par image (60 par
     * seconde) : l'angle et la caméra lus sur la carte et sa fiche pendant que
     * le vrai animateur tourne, dans `gif_retour/angles.txt`, avec la face, la
     * fiche et le fond à plat. Robolectric ne dessine pas la perspective :
     * `docs/scripts/gif_demi_tour.py` la refait, à côté de l'ancien geste.
     */
    @Test
    fun gifDemiTour() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences("carnet_verrous", Context.MODE_PRIVATE).edit().clear().commit()
        val f = ouvrir()
        val decor = f.dialog!!.window!!.decorView
        ouvrirCarte(f, Rarete.RARE)
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(3)); attendre(5)
        poserLesCartes(decor)
        val lecteur = CarnetFragment::class.java.getDeclaredField("lecteur").apply { isAccessible = true }.get(f) as LecteurCartes
        LecteurCartes::class.java.getDeclaredField("posee").apply { isAccessible = true }.setBoolean(lecteur, true)
        val carte = lecteur.carteMontree!!
        val w = carte.width.toFloat(); val h = carte.height.toFloat()
        val densite = ctx.resources.displayMetrics.density
        val dpi = ctx.resources.displayMetrics.densityDpi
        capturer(decor, "gif_retour_tmp.png")
        // La face à plat.
        val face = Bitmap.createBitmap(carte.width, carte.height, Bitmap.Config.ARGB_8888)
        carte.draw(Canvas(face))
        // La fiche à plat : un premier demi-tour posé d'un coup la construit.
        lecteur.retourner(); lecteur.demiTour?.end()
        val dos = LecteurCartes::class.java.getDeclaredField("dos").apply { isAccessible = true }.get(lecteur) as View
        attendre(3)
        val fiche = Bitmap.createBitmap(dos.width, dos.height, Bitmap.Config.ARGB_8888)
        dos.draw(Canvas(fiche))
        lecteur.retourner(); lecteur.demiTour?.end()
        attendre(2)
        // Le fond, avec et sans le halo.
        val halos = tous(decor).filterIsInstance<HaloCarte>()
        carte.visibility = View.INVISIBLE; dos.visibility = View.INVISIBLE
        halos.forEach { it.alpha = 1f }
        capturer(decor, "gif_retour_tmp.png")
        val fondHalo = android.graphics.BitmapFactory.decodeFile(File(dossier, "gif_retour_tmp.png").path)
        halos.forEach { it.alpha = 0f }
        capturer(decor, "gif_retour_tmp.png")
        val fondNu = android.graphics.BitmapFactory.decodeFile(File(dossier, "gif_retour_tmp.png").path)
        File(dossier, "gif_retour_tmp.png").delete()
        carte.visibility = View.VISIBLE
        val pos = IntArray(2); carte.getLocationInWindow(pos)
        // Les pièces, à plat : le script `docs/scripts/gif_demi_tour.py` les
        // redessine en perspective sous les angles lus ici.
        val rep = File(dossier, "gif_retour").apply { deleteRecursively(); mkdirs() }
        fun ecrire(b: Bitmap, nom: String) = File(rep, nom).outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        ecrire(face, "face.png"); ecrire(fiche, "fiche.png"); ecrire(fondNu, "fond.png"); ecrire(fondHalo, "fond_halo.png")
        val journal = StringBuilder("carte ${pos[0]} ${pos[1]} ${carte.width} ${carte.height} dpi $dpi densite $densite\n")
        val pas = 1000L / 60
        // Le geste, lu sur les vues. Robolectric déroule un animateur d'un
        // trait au premier `idle` : on le met en pause et on le place à
        // chaque instant.
        lecteur.retourner()
        val anim = lecteur.demiTour!!
        anim.pause()
        anim.currentPlayTime = 0
        val n = ((LecteurCartes.COUP_SEC_MS + LecteurCartes.GLISSADE_MS) / pas).toInt() + 2
        for (k in 0..n) {
            val montreFace = carte.visibility == View.VISIBLE
            val v = if (montreFace) carte else dos
            journal.append("${k * pas} ${if (montreFace) "face" else "dos"} ${v.rotationY} ${v.cameraDistance}\n")
            if ((k + 1) * pas <= anim.duration) anim.currentPlayTime = (k + 1) * pas
            else anim.end()
        }
        assertTrue("posée sur sa fiche", dos.visibility == View.VISIBLE && dos.rotationY == 0f && carte.visibility != View.VISIBLE)
        assertTrue("caméra rendue", dos.cameraDistance == 9000f * densite && carte.cameraDistance == 9000f * densite)
        File(rep, "angles.txt").writeText(journal.toString())
    }

    @Test
    fun inclinaisonAuDoigt() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences("carnet_verrous", Context.MODE_PRIVATE).edit().clear().commit()
        val f = ouvrir()
        val decor = f.dialog!!.window!!.decorView
        ouvrirCarte(f, Rarete.TRES_RARE)
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(3)); attendre(5)
        poserLesCartes(decor)
        val lecteur = CarnetFragment::class.java.getDeclaredField("lecteur").apply { isAccessible = true }.get(f) as LecteurCartes
        val carte = lecteur.carteMontree as Carton
        carte.sensibleAuDoigt = true
        val w = carte.width.toFloat(); val h = carte.height.toFloat()
        val t0 = android.os.SystemClock.uptimeMillis()
        fun ev(a: Int, x: Float, y: Float, dt: Long) = android.view.MotionEvent.obtain(t0, t0 + dt, a, x, y, 0)
        carte.dispatchTouchEvent(ev(android.view.MotionEvent.ACTION_DOWN, w * 0.70f, h * 0.35f, 0))
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(300))
        carte.dispatchTouchEvent(ev(android.view.MotionEvent.ACTION_MOVE, w * 0.95f, h * 0.08f, 320))
        println("INCLINAISON rotX=${carte.rotationX} rotY=${carte.rotationY}")
        val rx = carte.rotationX; val ry = carte.rotationY
        // La carte seule, à plat, puis redessinée sous l'angle lu.
        val plate = Bitmap.createBitmap(carte.width, carte.height, Bitmap.Config.ARGB_8888)
        carte.draw(Canvas(plate))
        // Le fond sans la carte, le halo décalé comme le ferait son écouteur d'image.
        val course = 18f * ctx.resources.displayMetrics.density
        tous(decor).filterIsInstance<HaloCarte>().forEach {
            it.alpha = 1f
            it.translationX = -(ry / Inclinaison.AMPLITUDE).coerceIn(-1f, 1f) * course
            it.translationY = (rx / Inclinaison.AMPLITUDE).coerceIn(-1f, 1f) * course
        }
        carte.visibility = View.INVISIBLE
        capturer(decor, "08_fond.png")
        val fond = android.graphics.BitmapFactory.decodeFile(File(dossier, "08_fond.png").path).copy(Bitmap.Config.ARGB_8888, true)
        val toile = Canvas(fond)
        val pos = IntArray(2); carte.getLocationInWindow(pos)
        val camera = android.graphics.Camera()
        camera.setLocation(0f, 0f, -carte.cameraDistance / ctx.resources.displayMetrics.densityDpi)
        camera.save(); camera.rotateX(rx); camera.rotateY(-ry)
        val m = android.graphics.Matrix(); camera.getMatrix(m); camera.restore()
        m.preTranslate(-w / 2f, -h / 2f); m.postTranslate(pos[0] + w / 2f, pos[1] + h / 2f)
        toile.drawBitmap(plate, m, android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG or android.graphics.Paint.ANTI_ALIAS_FLAG))
        File(dossier, "08_inclinaison.png").outputStream().use { fond.compress(Bitmap.CompressFormat.PNG, 100, it) }
        carte.dispatchTouchEvent(ev(android.view.MotionEvent.ACTION_UP, w * 0.95f, h * 0.08f, 400))
    }

    /**
     * Sur la carte ouverte, un glissé lent l'incline sans changer de carte, et
     * un geste vif passe à la voisine (2026-12-12). Les gestes passent par la
     * racine de la fenêtre, pour que le voile ait son mot à dire.
     */
    @Test
    fun glisseLentInclineGesteVifFeuillette() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        val f = ouvrir()
        val decor = f.dialog!!.window!!.decorView
        val toutes = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }
        val c = toutes.first { it.rarete == Rarete.TRES_RARE }
        val autre = toutes.first { it !== c }
        CarnetFragment::class.java.getDeclaredMethod("montrerCarte", ContenuCarte::class.java, List::class.java)
            .apply { isAccessible = true }.invoke(f, c, listOf(c, autre))
        attendre()
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(3)); attendre(5)
        poserLesCartes(decor)
        val lecteur = CarnetFragment::class.java.getDeclaredField("lecteur").apply { isAccessible = true }.get(f) as LecteurCartes
        val rang = LecteurCartes::class.java.getDeclaredField("rang").apply { isAccessible = true }
        val carte = lecteur.carteMontree as Carton
        carte.sensibleAuDoigt = true
        val o = IntArray(2); carte.getLocationOnScreen(o)
        val x0 = o[0] + carte.width * 0.5f; val y0 = o[1] + carte.height * 0.5f
        val dp = ctx.resources.displayMetrics.density
        // Les gestes avancent l'horloge du test image par image, comme un vrai
        // doigt : des événements datés dans le futur sur une horloge arrêtée
        // faisaient tourner le Choreographer de Robolectric sans fin.
        // Rend la rotation de la carte juste avant que le doigt se lève.
        fun geste(pasDp: Float, n: Int): Float {
            val t0 = android.os.SystemClock.uptimeMillis()
            var x = x0
            fun ev(a: Int) = android.view.MotionEvent.obtain(t0, android.os.SystemClock.uptimeMillis(), a, x, y0, 0)
            decor.dispatchTouchEvent(ev(android.view.MotionEvent.ACTION_DOWN))
            repeat(n) {
                org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(16))
                x -= pasDp * dp
                decor.dispatchTouchEvent(ev(android.view.MotionEvent.ACTION_MOVE))
            }
            val rotation = carte.rotationY
            org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(16))
            decor.dispatchTouchEvent(ev(android.view.MotionEvent.ACTION_UP))
            // Pas d'attente ensuite : le rang change dès le geste fini, et
            // laisser tourner les images redessine la carte animée sans fin
            // sous Robolectric.
            return rotation
        }
        // Lent : 3 dp par image, environ 190 dp/s, sur 90 dp.
        val inclineeEnRoute = geste(3f, 30)
        println("GLISSE lent : rang=${rang.get(lecteur)} rotY=$inclineeEnRoute")
        org.junit.Assert.assertEquals("le glissé lent ne change pas de carte", 0, rang.getInt(lecteur))
        org.junit.Assert.assertSame(carte, lecteur.carteMontree)
        org.junit.Assert.assertTrue("le glissé lent incline la carte", inclineeEnRoute < -5f)
        // Vif : 30 dp par image, environ 1 900 dp/s, sur 150 dp.
        geste(30f, 5)
        println("GLISSE vif : rang=${rang.get(lecteur)}")
        org.junit.Assert.assertEquals("le geste vif passe à la voisine", 1, rang.getInt(lecteur))
    }

    /**
     * Le GIF de la 44.0.0 : un glissé lent sur la carte ouverte, du centre au
     * bord droit, puis au bord gauche, puis retour au centre, et le doigt se
     * lève. Une image toutes les quatre images du geste ; les positions du
     * doigt vont dans `doigt.txt` pour que le script y pose un disque.
     * L'horloge avance par `idleFor` à chaque pas, pour que la lumière
     * suive le doigt (elle passe du capteur au pouce par une animation).
     */
    @Test
    fun gifGlisseLent() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences("carnet_verrous", Context.MODE_PRIVATE).edit().clear().commit()
        val f = ouvrir()
        val decor = f.dialog!!.window!!.decorView
        ouvrirCarte(f, Rarete.TRES_RARE)
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(3)); attendre(5)
        poserLesCartes(decor)
        val lecteur = CarnetFragment::class.java.getDeclaredField("lecteur").apply { isAccessible = true }.get(f) as LecteurCartes
        val carte = lecteur.carteMontree as Carton
        carte.sensibleAuDoigt = true
        val o = IntArray(2); carte.getLocationOnScreen(o)
        val dp = ctx.resources.displayMetrics.density
        val xc = o[0] + carte.width * 0.5f; val y0 = o[1] + carte.height * 0.5f
        val demi = carte.width * 0.42f
        val pas = 3f * dp
        // Le chemin du doigt : centre, bord droit, bord gauche, centre.
        val cibles = listOf(xc + demi, xc - demi, xc)
        val t0 = android.os.SystemClock.uptimeMillis()
        var x = xc
        var i = 0
        val positions = StringBuilder()
        fun ev(a: Int) = android.view.MotionEvent.obtain(t0, android.os.SystemClock.uptimeMillis(), a, x, y0, 0)
        fun image(posé: Boolean) {
            cadre(decor, "glisse", i)
            positions.append("$i ${x.toInt()} ${y0.toInt()} ${if (posé) 1 else 0} ${"%.1f".format(carte.rotationY)}\n")
            i++
        }
        val frame = { shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(16)) }
        image(false)
        decor.dispatchTouchEvent(ev(android.view.MotionEvent.ACTION_DOWN))
        repeat(4) { frame() }
        var n = 0
        for (c in cibles) {
            while (kotlin.math.abs(c - x) > 0.5f) {
                x += (c - x).coerceIn(-pas, pas)
                frame()
                decor.dispatchTouchEvent(ev(android.view.MotionEvent.ACTION_MOVE))
                if (n++ % 4 == 0) image(true)
            }
        }
        frame()
        decor.dispatchTouchEvent(ev(android.view.MotionEvent.ACTION_UP))
        // Le rebond du lâcher, puis le repos.
        repeat(12) { shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(48)); image(false) }
        File(dossier, "gif_glisse/doigt.txt").writeText(positions.toString())
        println("GLISSE GIF : $i images")
    }

    /**
     * La carte ouverte flotte quand personne ne la touche (2026-12-12) : un
     * balancement de quelques degrés, qui se tait dès qu'elle est figée (en
     * main ou en plein retournement) et reprend ensuite.
     */
    @Test
    fun balancementAuRepos() {
        assumeTrue(actif())
        remplir()
        val f = ouvrir()
        val decor = f.dialog!!.window!!.decorView
        ouvrirCarte(f, Rarete.RARE)
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(3)); attendre(5)
        poserLesCartes(decor)
        val lecteur = CarnetFragment::class.java.getDeclaredField("lecteur").apply { isAccessible = true }.get(f) as LecteurCartes
        val carte = lecteur.carteMontree!!
        // Coupé par défaut sous Robolectric (voir `balancementActif`) : on
        // l'arme à la main, et on n'attend plus qu'avec `idleFor`.
        Inclinaison.balancementActif = true
        try {
        Inclinaison.balancer(carte)
        val avance = { ms: Long -> shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(ms)) }
        val y = mutableListOf<Float>(); val x = mutableListOf<Float>(); val h = mutableListOf<Float>()
        repeat(16) {
            avance(400)
            y += carte.rotationY; x += carte.rotationX; h += carte.translationY
        }
        println("BALANCE rotY=" + y.joinToString { "%.2f".format(it) })
        println("BALANCE rotX=" + x.joinToString { "%.2f".format(it) })
        println("BALANCE dy=" + h.joinToString { "%.1f".format(it) })
        org.junit.Assert.assertTrue("elle penche de gauche à droite", y.max() - y.min() > 1.5f)
        org.junit.Assert.assertTrue("elle penche d'avant en arrière", x.max() - x.min() > 0.8f)
        org.junit.Assert.assertTrue("à peine", y.all { kotlin.math.abs(it) <= 2.6f } && x.all { kotlin.math.abs(it) <= 1.6f })
        org.junit.Assert.assertTrue("elle monte et descend", h.max() - h.min() > 2f)
        // Figée, comme sous le doigt : le balancement n'écrit plus l'angle.
        Inclinaison.figer(carte, true)
        avance(100)
        carte.rotationY = 0f; carte.rotationX = 0f
        avance(1500)
        org.junit.Assert.assertEquals(0f, carte.rotationY, 0f)
        org.junit.Assert.assertEquals(0f, carte.rotationX, 0f)
        // Rendue, elle repart en douceur : presque rien au premier tiers de seconde.
        Inclinaison.figer(carte, false)
        avance(100)
        val juste = kotlin.math.abs(carte.rotationY)
        avance(2500)
        println("BALANCE reprise : ${"%.2f".format(juste)} puis ${"%.2f".format(carte.rotationY)}")
        org.junit.Assert.assertTrue("sans à-coup", juste < 0.3f)
        } finally {
            Inclinaison.balancementActif = false
        }
    }

    /**
     * Idée 22 : l'Adventskalenner au 12 décembre, sept cases ouvertes, puis
     * la case du jour ouverte, puis la carte qu'elle a donnée.
     */
    @Test
    fun adventsKalenner() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        AdventsKalenner.maintenant = { java.util.Calendar.getInstance().apply { set(2026, java.util.Calendar.DECEMBER, 12, 18, 0) } }
        val ouvertes = listOf(1, 2, 3, 4, 6, 8, 9)
        ouvertes.forEach { Carnet.ajouter(ctx, AdventsKalenner.MOTS[it - 1], JeuCarte.AVENT) }
        ctx.getSharedPreferences("carnet_avent", Context.MODE_PRIVATE).edit()
            .putStringSet("ouvertes_2026", ouvertes.map { it.toString() }.toSet()).commit()
        val f = ouvrir()
        capturer(f.dialog!!.window!!.decorView, "22a_bandeau_avent.png")
        f.montrerAvent()
        attendre()
        capturer(f.dialog!!.window!!.decorView, "22b_adventskalenner.png")
        tous(f.dialog!!.window!!.decorView).first { it.contentDescription == "12" && it.hasOnClickListeners() }.performClick()
        attendre()
        capturer(f.dialog!!.window!!.decorView, "22c_case_ouverte.png")
        val c = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }.first { it.carte.forme == AdventsKalenner.MOTS[11] }
        CarnetFragment::class.java.getDeclaredMethod("montrerCarte", ContenuCarte::class.java, List::class.java)
            .apply { isAccessible = true }.invoke(f, c, listOf(c))
        attendre()
        poserLesCartes(f.dialog!!.window!!.decorView)
        attendre(10)
        capturer(f.dialog!!.window!!.decorView, "22d_carte_avent.png")
    }

    /** Idée 21 : le bandeau du thème du jour, puis la vue Séries qui le met en tête. */
    @Test
    fun themeDuJour() {
        assumeTrue(actif())
        remplir()
        AdventsKalenner.maintenant = { java.util.Calendar.getInstance().apply { set(2026, java.util.Calendar.MARCH, 3) } }
        Series.aujourdhui = { 20_515L }
        val f = ouvrir()
        capturer(f.dialog!!.window!!.decorView, "21a_bandeau_theme.png")
        (champ(f, "bandeauTheme") as View).performClick()
        attendre()
        capturer(f.dialog!!.window!!.decorView, "21b_theme_du_jour.png")
    }

    /** Idée 23 : la section des titres de Mäi Lëtzebuergesch. */
    @Test
    fun titresGagnes() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences("carnet_titres", Context.MODE_PRIVATE).edit().clear().commit()
        Carnet.ajouter(ctx, "Kaddo", JeuCarte.CADEAU)
        Carnet.ajouter(ctx, "Schnéi", JeuCarte.AVENT)
        val activite = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val page = android.widget.LinearLayout(activite).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.WHITE)
            addView(android.widget.TextView(activite).apply {
                text = "Mäi Lëtzebuergesch"
                textSize = 20f
                setTypeface(null, android.graphics.Typeface.BOLD)
                setTextColor(android.graphics.Color.WHITE)
                setBackgroundColor(0xFF00A1DE.toInt())
                setPadding(40, 40, 40, 40)
            })
            addView(Titres.section(activite))
        }
        activite.setContentView(page)
        attendre()
        capturer(page, "23_titres.png")
    }

    /** Idée 6 : la pochette d'une carte en papier, scellée, à moitié déchirée, puis ouverte. */
    @Test
    fun dechirerLaPochette() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        val f = ouvrir()
        val cartes = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }
        val contenus = (Rarete.values().mapNotNull { r -> cartes.firstOrNull { it.rarete == r } }).take(3)
        f.ouvrirPochettePapier(contenus, setOf(contenus[0].carte.forme))
        attendre(5)
        val decor = f.dialog!!.window!!.decorView
        val pochette = tous(decor).filterIsInstance<Dechirure>().first()
        capturer(decor, "06a_pochette_scellee.png")
        pochette.avance = 0.55f
        capturer(decor, "06b_pochette_dechiree.png")
        pochette.performClick()
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(2))
        attendre()
        capturer(decor, "06c_pochette_ouverte.png")
    }

    /** Idée 15 : la fiche du mot en page entière, ouverte depuis le dos de la carte. */
    @Test
    fun ficheComplete() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        val f = ouvrir()
        val decor = f.dialog!!.window!!.decorView
        // Un mot riche : plusieurs formes et plusieurs phrases.
        val c = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }.maxByOrNull { c ->
            val fiche = com.example.kreyolkeyboard.TranslationDictionary.fiche(ctx, c.carte.forme)
            minOf(fiche.formes.size, 6) + minOf(com.example.kreyolkeyboard.TranslationDictionary.exemplesTraduits(ctx, fiche).size, 5) * 2
        }!!
        CarnetFragment::class.java.getDeclaredMethod("montrerCarte", ContenuCarte::class.java, List::class.java)
            .apply { isAccessible = true }.invoke(f, c, listOf(c))
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(3)); attendre(5)
        poserLesCartes(decor)
        val lecteur = CarnetFragment::class.java.getDeclaredField("lecteur").apply { isAccessible = true }.get(f) as LecteurCartes
        LecteurCartes::class.java.getDeclaredField("posee").apply { isAccessible = true }.setBoolean(lecteur, true)
        lecteur.retourner()
        val carte = lecteur.carteMontree!!
        val dos = LecteurCartes::class.java.getDeclaredField("dos").apply { isAccessible = true }.get(lecteur) as View
        lecteur.demiTour?.end(); carte.animate().cancel(); dos.animate().cancel()
        carte.visibility = View.INVISIBLE; carte.rotationY = 0f
        dos.visibility = View.VISIBLE; dos.rotationY = 0f
        attendre(3)
        tous(dos).filterIsInstance<android.widget.ScrollView>().first().scrollTo(0, 100000)
        (LecteurCartes::class.java.getDeclaredField("provenance").apply { isAccessible = true }.get(lecteur) as View).alpha = 0f
        capturer(decor, "15a_dos_bouton.png")
        val texte = ctx.getString(com.example.kreyolkeyboard.R.string.fiche_voir_tout)
        val voirTout = tous(dos).filterIsInstance<android.widget.TextView>().first { it.text == texte }
        val centres = StringBuilder()
        fun centre(nom: String, v: View) {
            val p = IntArray(2); v.getLocationInWindow(p)
            centres.append("$nom ${p[0] + v.width / 2} ${p[1] + v.height / 2}\n")
        }
        centre("voir_tout", voirTout)
        voirTout.performClick()
        attendre()
        val page = tous(decor).filter { it.elevation > 30f && it is android.widget.FrameLayout }.last()
        capturer(decor, "15b_fiche_haut.png")
        val defile = tous(page).filterIsInstance<android.widget.ScrollView>().first()
        // Idée 31 : les phrases d'exemple et leur 🔊.
        val boutons = tous(page).filterIsInstance<android.widget.TextView>().filter { it.text == "🔊" }
        boutons.firstOrNull()?.let { haut ->
            val bloc = haut.parent as View
            val pos = IntArray(2); val base = IntArray(2)
            bloc.getLocationInWindow(pos); defile.getLocationInWindow(base)
            val cible = defile.scrollY + pos[1] - base[1] - 260
            // Le GIF de la page Nouveautés : la fiche défile jusqu'aux
            // exemples, une image tous les 24 px (docs/scripts/gif_phrase_son.py).
            File(dossier, "gif_phrase").mkdirs()
            var y = 0; var n = 0
            while (y < cible) {
                defile.scrollTo(0, y)
                capturer(decor, "gif_phrase/%03d.png".format(n++))
                y += 24
            }
            defile.scrollTo(0, cible)
            capturer(decor, "15d_fiche_exemples.png")
            capturer(decor, "gif_phrase/%03d.png".format(n))
            boutons.forEachIndexed { i, b -> centre("son_$i", b) }
            File(dossier, "gif_phrase/centres.txt").writeText(centres.toString())
        }
        defile.scrollTo(0, 100000)
        capturer(decor, "15c_fiche_bas.png")
    }

    /** Idées 26 et 28 : le tableau d'identité et l'onglet de conjugaison. */
    @Test
    fun identiteEtConjugaison() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        listOf("goen", "geet", "gaangen", "Haus", "gënschteg", "passen", "agoen").forEach { Carnet.ajouter(ctx, it, JeuCarte.WUERTPLAZ) }
        val f = ouvrir()
        val decor = f.dialog!!.window!!.decorView
        val hote = decor.findViewById<android.widget.FrameLayout>(android.R.id.content)
        fun fiche(mot: String, nom: String, onglet: Int? = null) {
            val c = CarteCarnet.contenu(ctx, Carnet.cartes(ctx).first { it.forme == mot })
            val page = FicheComplete.ouvrir(hote, c)
            attendre()
            if (onglet != null) {
                val defile = tous(page).filterIsInstance<android.widget.HorizontalScrollView>().first()
                ((defile.getChildAt(0) as android.view.ViewGroup).getChildAt(onglet)).performClick()
                attendre(3)
            }
            capturerLongue(tous(page).filterIsInstance<android.widget.ScrollView>().first().getChildAt(0), nom)
            hote.removeView(page)
        }
        fiche("goen", "26a_goen.png")
        fiche("goen", "26b_goen_passe_compose.png", onglet = 2)
        fiche("gënschteg", "26c_genschteg.png")
        fiche("Haus", "26d_haus.png")
    }

    /** Toute la hauteur d'une colonne qui défile, sur 720 de large. */
    private fun capturerLongue(v: View, nom: String) {
        val l = 720
        v.measure(View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        v.layout(0, 0, l, v.measuredHeight)
        val b = Bitmap.createBitmap(l, v.measuredHeight, Bitmap.Config.ARGB_8888)
        b.eraseColor(0xFFFBF6EA.toInt())
        v.draw(Canvas(b))
        dossier!!.mkdirs()
        File(dossier, nom).outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Idée 14 : la phrase d'aide des gestes sous la carte ouverte. */
    @Test
    fun aideGestes() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences("lecteur_cartes", Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("carnet_verrous", Context.MODE_PRIVATE).edit().clear().commit()
        val f = ouvrir()
        val decor = f.dialog!!.window!!.decorView
        ouvrirCarte(f, Rarete.RARE)
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(3)); attendre(5)
        poserLesCartes(decor)
        capturer(decor, "14_aide_gestes.png")
    }

    /** Idée 19 : la lueur qui court sur les pointillés de la pochette scellée. */
    @Test
    fun lueurPointilles() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        val f = ouvrir()
        val cartes = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }
        f.ouvrirPochettePapier(cartes.take(3), emptySet())
        attendre(5)
        val decor = f.dialog!!.window!!.decorView
        val pochette = tous(decor).filterIsInstance<Dechirure>().first()
        pochette.phaseFigee = 0.3f
        capturer(decor, "19a_lueur_depart.png")
        pochette.avance = 0.35f
        pochette.phaseFigee = 0.6f
        capturer(decor, "19b_lueur_course.png")
    }

    /** Idée 13 : la ligne des cartes à une révision d'être acquises. */
    @Test
    fun presqueAcquises() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        Carnet.cartes(ctx).take(4).forEach { c ->
            repeat(Widderhuelen.BOITE_ACQUISE - 1) { Carnet.noter(ctx, c.forme, Verdict.EXACT) }
        }
        val f = ouvrir()
        capturer(f.dialog!!.window!!.decorView, "13_presque_acquises.png")
    }

    /** Idées 10, 11 et 12 : la fiche d'un jeu, ses pavés, ses barres et sa garantie. */
    @Test
    fun ficheJeu() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        for ((jeu, nom) in listOf(JeuCarte.WUERTPLAZ to "10a_fiche_wuertplaz.png", JeuCarte.ZUELWUERT to "10b_fiche_zuelwuert.png")) {
            val col = android.widget.LinearLayout(ctx).apply {
                orientation = android.widget.LinearLayout.VERTICAL
                setBackgroundColor(android.graphics.Color.WHITE)
                setPadding(44, 36, 44, 36)
                addView(android.widget.TextView(ctx).apply { text = jeu.emoji + "  " + jeu.libelle(ctx); textSize = 24f; setTextColor(jeu.encre); setTypeface(null, android.graphics.Typeface.BOLD) })
            }
            FicheJeu.remplir(ctx, col, FicheJeu.calculer(ctx, jeu))
            capturerLongue(col, nom)
        }
    }

    /** Idées 20, 21 et 22 : la pochette qui respire, la déchirure qui brille, les cartes qui sortent. */
    @Test
    fun pochetteVivante() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        val f = ouvrir()
        val cartes = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }
        val contenus = (Rarete.values().mapNotNull { r -> cartes.firstOrNull { it.rarete == r } }).take(3)
        f.ouvrirPochettePapier(contenus, emptySet())
        attendre(5)
        val decor = f.dialog!!.window!!.decorView
        val pochette = tous(decor).filterIsInstance<Dechirure>().first()
        pochette.phaseFigee = 2f
        for ((ms, nom) in listOf(0L to "20a_respire.png", 1600L to "20b_respire.png")) {
            pochette.instantFige = 800L + ms
            capturer(decor, nom)
        }
        pochette.figer(0.6f, 0f); capturer(decor, "21a_dechirure_lumiere.png")
        pochette.figer(1f, 0.3f); capturer(decor, "21b_eclats.png")
        pochette.figer(1f, 1f, 0.3f); capturer(decor, "22a_colonne.png")
        pochette.figer(1f, 1f, 0.62f); capturer(decor, "22b_carte_sort.png")
        pochette.figer(1f, 1f, 0.85f); capturer(decor, "22c_pochette_tombe.png")
    }

    /**
     * Le sachet de la maquette du 2026-12-22 (`maquettes/sachet-et-cartes.html`),
     * celui d'une partie de Wuertplaz gagnée : lampe au repos, penchée à
     * gauche puis à droite, et le doigt posé.
     */
    @Test
    fun sachetDeLaMaquette() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        val p = Dechirure(
            ctx, 3, true, Rarete.RARE, JeuCarte.WUERTPLAZ.nom, JeuCarte.WUERTPLAZ, Dechirure.NOM_PARTIE
        ) {}
        p.phaseFigee = 2f
        p.instantFige = 0L
        capturer(p, "23a_sachet.png")
        for ((nom, r) in listOf("23b_sachet_gauche.png" to -0.5f, "23c_sachet_droite.png" to 0.5f)) {
            p.incliner(r, 0.2f)
            capturer(p, nom)
        }
        p.incliner(0f, 0f)
        p.dispatchTouchEvent(android.view.MotionEvent.obtain(0L, 0L, android.view.MotionEvent.ACTION_DOWN, 360f, 900f, 0))
        capturer(p, "23d_sachet_doigt.png")
    }

    /**
     * Les images du GIF de la page Nouveautés (75.0.0) : la lumière qui suit
     * le téléphone, le doigt posé, la déchirure, l'envol et la carte qui sort.
     * Écrites dans `gif_sachet/`, assemblées hors du test.
     */
    @Test
    fun sachetAnime() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        val p = Dechirure(
            ctx, 3, true, Rarete.RARE, JeuCarte.WUERTPLAZ.nom, JeuCarte.WUERTPLAZ, Dechirure.NOM_PARTIE
        ) {}
        p.phaseFigee = 2f
        val rep = File(dossier, "gif_sachet").apply { deleteRecursively(); mkdirs() }
        var n = 0
        fun image() { capturer(p, "gif_sachet/%03d.png".format(n++)) }
        for (i in 0 until 24) {
            val a = 2 * Math.PI * i / 24
            p.instantFige = i * 130L
            p.incliner(0.55f * kotlin.math.sin(a).toFloat(), 0.3f * kotlin.math.sin(a + 1).toFloat())
            image()
        }
        p.incliner(0f, 0f)
        p.dispatchTouchEvent(android.view.MotionEvent.obtain(0L, 0L, android.view.MotionEvent.ACTION_DOWN, 360f, 760f, 0))
        repeat(4) { image() }
        p.dispatchTouchEvent(android.view.MotionEvent.obtain(0L, 0L, android.view.MotionEvent.ACTION_CANCEL, 360f, 760f, 0))
        for (i in 1..8) { p.figer(i / 8f, 0f); image() }
        for (i in 1..5) { p.figer(1f, i / 5f); image() }
        for (i in 1..7) { p.figer(1f, 1f, i / 8f); image() }
        assertTrue(rep.list()!!.size == n)
    }

    /**
     * Idée 1 de `IDEES-CARTES.md` : le mot de base et ses formes. « Hond »
     * (MOT), « Hënn » avec la carte de « Hond » au carnet, « gefrot » sans
     * celle de « froen » (médaillon en creux).
     */
    @Test
    fun motDeBaseEtFormes() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        Carnet.vider(ctx)
        listOf("Hond", "Hënn", "gefrot").forEach { Carnet.ajouter(ctx, it, JeuCarte.WUERTPLAZ) }
        val formes = listOf("Hond", "Hënn", "gefrot")
        val l = 480
        val h = 704
        val b = Bitmap.createBitmap(formes.size * (l + 16), h, Bitmap.Config.ARGB_8888)
        val toile = Canvas(b)
        toile.drawColor(0xFFEDE6D8.toInt())
        formes.forEachIndexed { i, f ->
            val v = CarteCarnet.complete(ctx, CarteCarnet.contenu(ctx, Carnet.carte(ctx, f)!!))
            v.measure(View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
            v.layout(0, 0, l, h)
            toile.save(); toile.translate(i * (l + 16f), 0f); v.draw(toile); toile.restore()
        }
        dossier!!.mkdirs()
        File(dossier, "c1_mot_de_base.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Idée 5 : « Wuertduell · n° 027/052 » au pied de la carte imprimée. */
    @Test
    fun numeroImprime() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        val cartes = listOf(CarteMot(forme = "Kaz", premiereFois = 0L, rencontres = 1, numero = 1),
            CarteMot(forme = "Bam", premiereFois = 0L, rencontres = 1, numero = 2))
        val l = 600
        val h = 880
        val b = Bitmap.createBitmap(l * 2 + 20, h, Bitmap.Config.ARGB_8888)
        val toile = Canvas(b)
        toile.drawColor(0xFFFFFFFF.toInt())
        cartes.forEachIndexed { i, m ->
            val v = CarteCarnet.complete(ctx, CartesPapier.corriger(CarteCarnet.contenu(ctx, m)), impression = true)
            v.measure(View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
            v.layout(0, 0, l, h)
            toile.save(); toile.translate(i * (l + 20f), 0f); v.draw(toile); toile.restore()
        }
        dossier!!.mkdirs()
        File(dossier, "05_numero_imprime.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Idée 29 : la courbe des révisions dans la fiche, une chute comprise. */
    @Test
    fun courbeRevisions() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        Carnet.ajouter(ctx, "Haus", JeuCarte.WUERTPLAZ)
        HistoriqueRevision.oublier(ctx, "Haus")
        val t = Widderhuelen.aujourdHui() - 60
        listOf(1 to Verdict.EXACT, 4 to Verdict.EXACT, 11 to Verdict.EXACT, 27 to Verdict.FAUX,
            28 to Verdict.EXACT, 31 to Verdict.EXACT, 38 to Verdict.EXACT, 54 to Verdict.EXACT)
            .forEach { (j, v) -> Carnet.noter(ctx, "Haus", v, aujourdHui = t + j) }
        val f = ouvrir()
        val hote = f.dialog!!.window!!.decorView.findViewById<android.widget.FrameLayout>(android.R.id.content)
        val page = FicheComplete.ouvrir(hote, CarteCarnet.contenu(ctx, Carnet.cartes(ctx).first { it.forme == "Haus" }))
        attendre()
        capturerLongue(tous(page).filterIsInstance<android.widget.ScrollView>().first().getChildAt(0), "29_courbe_revisions.png")
    }

    /**
     * Idées 5 et 6 de `IDEES-CARTES.md` : le bas de la fiche complète de
     * « Hond », avec le crédit du décor, et sa carte, avec « n° …/… ».
     */
    @Test
    fun creditEtTotal() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        Carnet.ajouter(ctx, "Hond", JeuCarte.WUERTPLAZ)
        val f = ouvrir()
        val hote = f.dialog!!.window!!.decorView.findViewById<android.widget.FrameLayout>(android.R.id.content)
        val page = FicheComplete.ouvrir(hote, CarteCarnet.contenu(ctx, Carnet.carte(ctx, "Hond")!!))
        attendre()
        capturerLongue(tous(page).filterIsInstance<android.widget.ScrollView>().first().getChildAt(0), "c5_fiche_credit.png")
    }

    // ---------------------------------------------------------------- GIF
    // Les images des GIF animés de la page Nouveautés (43.0.0) : chaque
    // instant est figé puis capturé, docs/scripts/gif_nouveautes_43.py les
    // assemble. Robolectric ne fait pas tourner les animations : on les pose
    // une à une.

    private fun cadre(v: View, serie: String, i: Int) {
        File(dossier, "gif_$serie").mkdirs()
        capturer(v, "gif_$serie/%03d.png".format(i))
    }

    /** La pochette d'une carte en papier : elle respire, se déchire, s'ouvre. */
    @Test
    fun gifPochettePapier() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        val f = ouvrir()
        val cartes = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }
        val contenus = (Rarete.values().mapNotNull { r -> cartes.firstOrNull { it.rarete == r } }).take(3)
        f.ouvrirPochettePapier(contenus, setOf(contenus[0].carte.forme))
        attendre(5)
        val decor = f.dialog!!.window!!.decorView
        val pochette = tous(decor).filterIsInstance<Dechirure>().first()
        var i = 0
        // Au repos : elle flotte, la lueur court sur les pointillés.
        for (k in 0 until 16) {
            pochette.instantFige = 800L + k * 200L
            pochette.phaseFigee = k / 16f
            cadre(decor, "papier", i++)
        }
        pochette.phaseFigee = 2f
        // Le doigt déchire la bande.
        for (k in 1..10) { pochette.figer(k / 10f, 0f); cadre(decor, "papier", i++) }
        // La bande part en éclats.
        for (k in 1..8) { pochette.figer(1f, k / 8f); cadre(decor, "papier", i++) }
        // La lumière monte, la carte sort, la pochette tombe.
        for (k in 1..12) { pochette.figer(1f, 1f, k / 12f); cadre(decor, "papier", i++) }
        pochette.performClick()
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(2))
        attendre()
        cadre(decor, "papier", i++)
        println("GIF papier : $i images")
    }

    /**
     * La pochette du mot du jour (45.1.0) : le sachet « Dageswuert » respire,
     * le doigt le déchire, la carte du jour en sort.
     *
     * Même façon de faire que [gifPochettePapier] : Robolectric ne joue pas
     * les animations, donc chaque instant est figé à la main. La pochette
     * figée ne s'ouvre plus d'un toucher, et c'est pourquoi la carte est
     * montée ici par un second appel plutôt que par le rappel de la
     * déchirure.
     */
    @Test
    fun gifMotDuJour() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        // Dans le carnet, comme [gifPochettePapier] : une activité nue ne
        // donne jamais sa taille à la pochette, qui ne dessine alors rien.
        val f = ouvrir()
        val decor = f.dialog!!.window!!.decorView
        val hote = champ(f, "racine") as android.view.ViewGroup
        val contenu = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }
            .first { it.rarete == Rarete.PEU_COMMUN }
        // `animations = false` ferait disparaître la pochette aussitôt
        // (`init` appelle `finir()`) : c'est le chemin des appareils où
        // l'utilisateur a coupé les animations.
        val pochette = Dechirure.poser(
            hote, 1, animations = true, meilleure = contenu.rarete,
            titre = com.example.kreyolkeyboard.gamification.MotDuJour.TITRE_POCHETTE
        ) {}
        attendre(5)
        var i = 0
        for (k in 0 until 16) {
            pochette.instantFige = 800L + k * 200L
            pochette.phaseFigee = k / 16f
            cadre(decor, "motdujour", i++)
        }
        pochette.phaseFigee = 2f
        for (k in 1..10) { pochette.figer(k / 10f, 0f); cadre(decor, "motdujour", i++) }
        for (k in 1..8) { pochette.figer(1f, k / 8f); cadre(decor, "motdujour", i++) }
        for (k in 1..12) { pochette.figer(1f, 1f, k / 12f); cadre(decor, "motdujour", i++) }
        hote.removeView(pochette)
        Booster.ouvrir(
            hote, JeuCarte.MOT_DU_JOUR, listOf(contenu), setOf(contenu.carte.forme),
            animations = false, surRejouer = {}, surCarnet = {}, surFin = {}
        )
        attendre(10)
        cadre(decor, "motdujour", i++)
        println("GIF mot du jour : $i images")
    }

    /**
     * Le sachet qui respire, à douze images et demie par seconde (46.2.1).
     *
     * Les deux GIF de pochette ci-dessus échantillonnent le repos tous les
     * 200 ms, ce qui donne cinq images par seconde : c'était par hasard la
     * cadence à laquelle le sachet avançait vraiment sur un téléphone, parce
     * qu'il regravait trois dos de cartes par image (voir `dosPret`). Celui-ci
     * montre ce que le geste vaut une fois les dos gravés une seule fois.
     */
    @Test
    fun gifSachetRespire() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        val f = ouvrir()
        val decor = f.dialog!!.window!!.decorView
        val hote = champ(f, "racine") as android.view.ViewGroup
        val contenu = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }
            .first { it.rarete == Rarete.RARE }
        val pochette = Dechirure.poser(
            hote, 3, animations = true, meilleure = contenu.rarete
        ) {}
        attendre(5)
        var i = 0
        // Plus d'images que la boucle n'en gardera : le script choisit la
        // longueur qui referme le mieux le cycle.
        for (k in 0 until 110) {
            pochette.instantFige = 800L + k * 80L
            cadre(decor, "sachet_respire", i++)
        }
        println("GIF sachet qui respire : $i images")
    }

    /**
     * La carte d'une pochette s'incline sous le doigt (45.1.0).
     *
     * C'est [gifGlisseLent] joué dans la pochette, là où le geste n'existait
     * pas : le doigt part lentement du centre, va au bord droit, revient au
     * bord gauche, et la carte penche au lieu de se laisser feuilleter.
     */
    @Test
    fun gifInclinaisonPochette() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        val activite = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val hote = activite.findViewById<android.view.ViewGroup>(android.R.id.content)
        val decor = activite.window.decorView
        val contenu = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }
            .first { it.rarete == Rarete.RARE }
        Booster.ouvrir(
            hote, JeuCarte.AVENT, listOf(contenu), setOf(contenu.carte.forme),
            animations = false, surRejouer = {}, surCarnet = {}, surFin = {}
        )
        attendre(10)
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(720, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1600, View.MeasureSpec.EXACTLY)
        )
        decor.layout(0, 0, 720, 1600)
        val carte = tous(decor).filterIsInstance<Carton>().first { it.sensibleAuDoigt }
        val o = IntArray(2); carte.getLocationOnScreen(o)
        val dp = ctx.resources.displayMetrics.density
        val xc = o[0] + carte.width * 0.5f
        val y0 = o[1] + carte.height * 0.5f
        val demi = carte.width * 0.42f
        val pas = 3f * dp
        val t0 = android.os.SystemClock.uptimeMillis()
        var x = xc
        var i = 0
        val positions = StringBuilder()
        fun ev(a: Int) = android.view.MotionEvent.obtain(
            t0, android.os.SystemClock.uptimeMillis(), a, x, y0, 0
        )
        fun image(pose: Boolean) {
            cadre(decor, "inclinaison", i)
            positions.append("$i ${x.toInt()} ${y0.toInt()} ${if (pose) 1 else 0} ${"%.1f".format(carte.rotationY)}\n")
            i++
        }
        val frame = { shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(16)) }
        image(false)
        decor.dispatchTouchEvent(ev(android.view.MotionEvent.ACTION_DOWN))
        repeat(4) { frame() }
        var n = 0
        for (c in listOf(xc + demi, xc - demi, xc)) {
            while (kotlin.math.abs(c - x) > 0.5f) {
                x += (c - x).coerceIn(-pas, pas)
                frame()
                decor.dispatchTouchEvent(ev(android.view.MotionEvent.ACTION_MOVE))
                if (n++ % 4 == 0) image(true)
            }
        }
        frame()
        decor.dispatchTouchEvent(ev(android.view.MotionEvent.ACTION_UP))
        repeat(10) { shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(48)); image(false) }
        File(dossier, "gif_inclinaison/doigt.txt").writeText(positions.toString())
        println("GIF inclinaison : $i images")
    }

    /**
     * La carte au repos, personne ne la touche (45.1.0) : elle monte et
     * descend, dérive, tangue, roule et pivote, cinq mouvements de périodes
     * différentes (4,6 à 8,9 s). Neuf secondes à huit images par seconde :
     * en deçà le glissement se hache, au delà le GIF pèse trop.
     */
    @Test
    fun gifFlottement() {
        assumeTrue(actif())
        remplir()
        val f = ouvrir()
        val decor = f.dialog!!.window!!.decorView
        ouvrirCarte(f, Rarete.TRES_RARE)
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(3)); attendre(5)
        poserLesCartes(decor)
        val lecteur = CarnetFragment::class.java.getDeclaredField("lecteur")
            .apply { isAccessible = true }.get(f) as LecteurCartes
        val carte = lecteur.carteMontree!!
        // Coupé par défaut sous Robolectric (voir `balancementActif`).
        Inclinaison.balancementActif = true
        try {
            Inclinaison.balancer(carte)
            val avance = { ms: Long ->
                shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(ms))
            }
            // Le temps que l'enveloppe monte (MONTEE = 1,2 s) avant la
            // première image : sinon le GIF commence par une carte figée.
            avance(1500)
            var i = 0
            // Douze images et demie par seconde, et plus d'images que la
            // boucle n'en gardera : voir [gifFlottementPochette].
            repeat(110) {
                cadre(decor, "flottement", i++)
                avance(80)
            }
            println("GIF flottement : $i images")
        } finally {
            Inclinaison.balancementActif = false
        }
    }

    /**
     * La carte de la pochette, personne ne la touche (46.0.0) : elle flotte
     * comme celle du lecteur, et la phrase d'aide aux gestes est sous elle.
     * Même cadence que [gifFlottement] ; `balancementActif` doit être armé
     * **avant** l'ouverture, puisque c'est [Booster.aLaMain] qui balance.
     * À lancer seule, comme les autres captures de pochette : deux scènes
     * dans la même JVM et la seconde ne s'anime plus.
     */
    @Test
    fun gifFlottementPochette() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        val activite = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val hote = activite.findViewById<android.view.ViewGroup>(android.R.id.content)
        val decor = activite.window.decorView
        val contenu = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }
            .first { it.rarete == Rarete.RARE }
        Inclinaison.balancementActif = true
        try {
            Booster.ouvrir(
                hote, JeuCarte.WUERTMIX, listOf(contenu), setOf(contenu.carte.forme),
                animations = false, surRejouer = {}, surCarnet = {}, surFin = {}
            )
            attendre(10)
            decor.measure(
                View.MeasureSpec.makeMeasureSpec(720, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1600, View.MeasureSpec.EXACTLY)
            )
            decor.layout(0, 0, 720, 1600)
            val avance = { ms: Long ->
                shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(ms))
            }
            avance(500)
            var i = 0
            // Douze images et demie par seconde, pas huit (46.2.1) : le
            // flottement est un mouvement lent et continu, et à huit images
            // le pas se voit. 80 ms tombe juste en centièmes de seconde,
            // l'unité où un GIF range ses durées ; 125 ms, non, et ffmpeg
            // tenait une image sur huit 40 ms de trop. On en prend plus que
            // la boucle n'en gardera : le script choisit la longueur qui
            // referme le mieux le cycle (`gif_nouveautes_46.py`).
            repeat(110) {
                cadre(decor, "flottement_pochette", i++)
                avance(80)
            }
            println("GIF flottement pochette : $i images")
        } finally {
            Inclinaison.balancementActif = false
        }
    }

    /**
     * La pochette, au repos et à demi déchirée : le sachet plastifié adopté
     * le 2026-12-14. Sert aux planches montrées au propriétaire et aux
     * images de la page Nouveautés.
     */
    @Test
    fun planchesPochette() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        val f = ouvrir()
        val decor = f.dialog!!.window!!.decorView
        val hote = champ(f, "racine") as android.view.ViewGroup
        val contenu = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }
            .first { it.rarete == Rarete.PEU_COMMUN }
        val pochette = Dechirure.poser(
            hote, 1, animations = true, meilleure = contenu.rarete,
            titre = com.example.kreyolkeyboard.gamification.MotDuJour.TITRE_POCHETTE
        ) {}
        attendre(4)
        pochette.instantFige = 1400L
        pochette.phaseFigee = 0.45f
        capturer(decor, "sachet_repos.png")
        pochette.phaseFigee = 2f
        pochette.figer(0.55f, 0f)
        capturer(decor, "sachet_dechirure.png")
        pochette.figer(1f, 0.6f)
        capturer(decor, "sachet_eclats.png")
        hote.removeView(pochette)
        println("PLANCHES sachet : 3 images")
    }

    /** La pochette d'un jeu : chaque toucher retourne une carte, puis le bilan. */
    @Test
    fun gifPochetteJeu() {
        assumeTrue(actif())
        remplir()
        val ctx = RuntimeEnvironment.getApplication()
        val activite = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val hote = activite.findViewById<android.view.ViewGroup>(android.R.id.content)
        val cartes = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }
        val contenus = (Rarete.values().mapNotNull { r -> cartes.firstOrNull { it.rarete == r } } +
            cartes).distinctBy { it.carte.forme }.take(9)
        val neuves = contenus.take(3).map { it.carte.forme }.toSet()
        val avancees = Series.avanceesPar(ctx, contenus.take(3).map { it.carte })
        val voile = Booster.ouvrir(
            hote, JeuCarte.WUERTPLAZ, contenus, neuves, animations = false,
            seriesAvancees = avancees.ifEmpty { mapOf(contenus[0].carte.forme to "Les paysages · 17/90") },
            surRejouer = {}, surCarnet = {}, surFin = {}
        )!!
        attendre(10)
        fun trouver(v: View): ScenePochette? = v as? ScenePochette ?: (v as? android.view.ViewGroup)?.let { g ->
            (0 until g.childCount).firstNotNullOfOrNull { trouver(g.getChildAt(it)) }
        }
        val tape = trouver(voile)!!.surTape
        val decor = activite.window.decorView
        cadre(decor, "jeu", 0)
        for (k in 1..9) {
            tape(); attendre(6)
            if (k == 9) attendre(20)
            cadre(decor, "jeu", k)
        }
        println("GIF jeu : 10 images")
    }
}
