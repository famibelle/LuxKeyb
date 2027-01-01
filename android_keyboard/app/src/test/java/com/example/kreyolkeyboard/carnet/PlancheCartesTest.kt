package com.example.kreyolkeyboard.carnet

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import org.robolectric.RuntimeEnvironment
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.Calendar

/**
 * Les planches de relecture des cartes : pas un test, un outil, repris de
 * KreyolKeyb (2026-11). Les cartes y sont dessinées par le vrai code, sur un
 * vrai canevas (le rendu natif de Robolectric), sans appareil ni émulateur.
 *
 * Ne tourne que sur demande, avec le dossier où poser les images :
 *
 *     ./gradlew :app:testDebugUnitTest --tests '*PlancheCartesTest*' -Pplanche=/chemin/du/dossier [-PplancheCartes] [-PplancheSaisons] [-PplancheAlbum]
 *
 * - `planche_cartes_<lieu>.png` : les cartes entières d'un lieu aux quatre
 *   raretés, telles que l'image de partage les fige (le théâtre de papier) ;
 * - `planche_lieux_<heure>.png` : la fenêtre de chaque lieu à une heure,
 *   droite puis penchée à gauche et à droite, pour voir glisser les cartons
 *   et leurs ombres ;
 * - `planche_saisons.png` : le surcadrage de quelques lieux aux quatre saisons ;
 * - `planche_album.png` : l'album en grille de 9 × 3, un champ par rangée.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PlancheCartesTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun date(mois: Int): Long = Calendar.getInstance().apply { set(2026, mois, 15, 12, 0, 0) }.timeInMillis

    private fun blason(lieu: Lieu): Blasonnement = Blasonnement(champ = lieu.champ(), lieu = lieu)

    @Test
    fun cartes() {
        assumeTrue(dossier != null && System.getProperty("planche.cartes") != null)
        val ctx = RuntimeEnvironment.getApplication()
        dossier!!.mkdirs()
        for (lieu in Lieu.values()) {
            val cases = Rarete.values().mapIndexed { i, rarete ->
                val carte = CarteMot("Bréck", date(Calendar.JUNE), 1, i + 1, setOf(JeuCarte.WUERTPLAZ))
                val contenu = ContenuCarte(
                    carte = carte, rarete = rarete, rang = null, glose = "pont",
                    autresFormes = emptyList(), exemple = "D'Bréck ass rout.", blason = blason(lieu)
                )
                "${lieu.nom} · ${rarete.name}" to PartageCarte.dessiner(ctx, contenu)
            }
            planche(cases, 4, File(dossier, "planche_cartes_${lieu.name.lowercase()}.png"), reduire = 2)
        }
    }

    /** Les lieux des planches : tous, ou ceux de `-PplancheLieux=STAD,GELLE_FRA`. */
    private fun lieuxChoisis(): List<Lieu> = System.getProperty("planche.lieux")?.takeIf { it.isNotBlank() }
        ?.split(',')?.map { Lieu.valueOf(it.trim()) } ?: Lieu.values().toList()

    @Test
    fun lieux() {
        assumeTrue(dossier != null)
        dossier!!.mkdirs()
        // La fenêtre de la carte ouverte, en unités de carte, rendue à trois pixels par unité.
        val zone = Ornement.FENETRE
        val visible = android.graphics.RectF(zone.left, zone.top, zone.right, Ornement.PLAQUE.top + 4f)
        val echelle = 3f
        val decoupe = android.graphics.Path().apply { addRect(visible, android.graphics.Path.Direction.CW) }
        val pinceau = Paint(Paint.ANTI_ALIAS_FLAG)
        for (rarete in Rarete.values()) {
            val cases = ArrayList<Pair<String, Bitmap>>()
            for (lieu in lieuxChoisis()) {
                val motif = Motif("Bréck", rarete, zone, blason(lieu)).apply { profondeur = true }
                for (regard in floatArrayOf(-1f, 0f, 1f)) {
                    val b = Bitmap.createBitmap((visible.width() * echelle).toInt(), (visible.height() * echelle).toInt(),
                        Bitmap.Config.ARGB_8888)
                    val c = Canvas(b)
                    c.scale(echelle, echelle)
                    c.translate(-visible.left, -visible.top)
                    motif.peindre(c, pinceau, 0f, decoupe, echelle, avecIris = false, avecSujet = regard == 0f,
                        regardX = regard, regardY = 0f)
                    cases += "${lieu.nom} · regard $regard" to b
                }
            }
            planche(cases, 3, File(dossier, "planche_lieux_${rarete.name.lowercase()}.png"), reduire = 1)
        }
    }

    /**
     * L'album des paysages en grille de 9 × 3 : une rangée par champ (la
     * ville des mots sans champ en dernier), ses trois lieux à l'heure de la
     * commune. Ne tourne qu'avec `-PplancheAlbum`.
     */
    @Test
    fun album() {
        assumeTrue(dossier != null && System.getProperty("planche.album") != null)
        dossier!!.mkdirs()
        val zone = Ornement.FENETRE
        val visible = android.graphics.RectF(zone.left, zone.top, zone.right, Ornement.PLAQUE.top + 4f)
        val echelle = 2f
        val decoupe = android.graphics.Path().apply { addRect(visible, android.graphics.Path.Direction.CW) }
        val pinceau = Paint(Paint.ANTI_ALIAS_FLAG)
        val cases = ArrayList<Pair<String, Bitmap>>()
        for (champ in Champ.values().toList() + null) {
            for (lieu in Lieu.choix(champ)) {
                val motif = Motif("Bréck", Rarete.COMMUN, zone, blason(lieu)).apply { profondeur = true }
                val b = Bitmap.createBitmap((visible.width() * echelle).toInt(), (visible.height() * echelle).toInt(),
                    Bitmap.Config.ARGB_8888)
                val c = Canvas(b)
                c.scale(echelle, echelle)
                c.translate(-visible.left, -visible.top)
                motif.peindre(c, pinceau, 0f, decoupe, echelle, avecIris = false, avecSujet = false, regardX = 0f, regardY = 0f)
                cases += "${champ?.nom ?: "Ville"} · ${lieu.nom}" to b
            }
        }
        planche(cases, 3, File(dossier, "planche_album.png"), reduire = 1)
    }

    /**
     * Les saisons du surcadrage (`Paysages.Surcadre`) : quelques lieux, un
     * par essence de branche et par pied, aux quatre saisons, à l'heure de
     * la commune. Ne tourne qu'avec `-PplancheSaisons`.
     */
    @Test
    fun saisons() {
        assumeTrue(dossier != null && System.getProperty("planche.saisons") != null)
        dossier!!.mkdirs()
        val zone = Ornement.FENETRE
        val visible = android.graphics.RectF(zone.left, zone.top, zone.right, Ornement.PLAQUE.top + 4f)
        val echelle = 3f
        val decoupe = android.graphics.Path().apply { addRect(visible, android.graphics.Path.Direction.CW) }
        val pinceau = Paint(Paint.ANTI_ALIAS_FLAG)
        val cases = ArrayList<Pair<String, Bitmap>>()
        val lieux = System.getProperty("planche.lieux")?.takeIf { it.isNotBlank() }?.let { lieuxChoisis() }
            ?: listOf(Lieu.NEI_BRECK, Lieu.HAFF_REIMECH, Lieu.CONZEFENN, Lieu.MUSEL, Lieu.MELLERDALL, Lieu.GELLE_FRA)
        // -PplancheRarete=TOUTES : une rangée par heure (la rareté donne l'heure).
        val raretes = if (System.getProperty("planche.rarete") == "TOUTES") Rarete.values().toList() else listOf(Rarete.COMMUN)
        for (lieu in lieux) for (rarete in raretes) for (mois in intArrayOf(4, 7, 10, 1)) {
            val souvenir = Souvenir.du(2026, mois, 15)
            val motif = Motif("Bréck", rarete, zone, blason(lieu), souvenir).apply { profondeur = true }
            val b = Bitmap.createBitmap((visible.width() * echelle).toInt(), (visible.height() * echelle).toInt(),
                Bitmap.Config.ARGB_8888)
            val c = Canvas(b)
            c.scale(echelle, echelle)
            c.translate(-visible.left, -visible.top)
            motif.peindre(c, pinceau, 0f, decoupe, echelle, avecIris = false, avecSujet = true, regardX = 0f, regardY = 0f)
            cases += "${lieu.nom} · ${souvenir.saison.nom}" to b
        }
        planche(cases, 4, File(dossier, "planche_saisons.png"), reduire = 1)
    }

    /**
     * Une même carte avant et après un réglage des couleurs (`Paysages.VIF`),
     * pour juger côte à côte. Ne tourne qu'avec `-PplancheVif`.
     */
    @Test
    fun vif() {
        assumeTrue(dossier != null && System.getProperty("planche.vif") != null)
        val ctx = RuntimeEnvironment.getApplication()
        dossier!!.mkdirs()
        val cases = ArrayList<Pair<String, Bitmap>>()
        for (rarete in listOf(Rarete.COMMUN, Rarete.RARE, Rarete.TRES_RARE)) for (vif in floatArrayOf(Paysages.VIF_RETENU)) {
            Paysages.VIF = vif
            val carte = CarteMot("Bréck", date(Calendar.JUNE), 1, 1, setOf(JeuCarte.WUERTPLAZ))
            val contenu = ContenuCarte(
                carte = carte, rarete = rarete, rang = null, glose = "pont",
                autresFormes = emptyList(), exemple = "D'Bréck ass rout.", blason = blason(Lieu.NEI_BRECK)
            )
            cases += "${rarete.name} · vif $vif" to PartageCarte.dessiner(ctx, contenu)
        }
        Paysages.VIF = Paysages.VIF_RETENU
        planche(cases, 3, File(dossier, "planche_vif.png"), reduire = 1)
    }

    /**
     * Le surcadrage qui bouge : la fenêtre d'une carte image par image, à
     * l'horloge d'essai, d'abord au repos puis secouée, dans
     * `secousse/<lieu>/image_NNN.png` (dix images par seconde), pour en faire
     * une animation. Ne tourne qu'avec `-PplancheSecousse`.
     */
    @Test
    fun secousse() {
        assumeTrue(dossier != null && System.getProperty("planche.secousse") != null)
        val zone = Ornement.FENETRE
        val visible = android.graphics.RectF(zone.left, zone.top, zone.right, Ornement.PLAQUE.top + 4f)
        val echelle = 5f
        val decoupe = android.graphics.Path().apply { addRect(visible, android.graphics.Path.Direction.CW) }
        val pinceau = Paint(Paint.ANTI_ALIAS_FLAG)
        // Avec -PplancheLieux, un film de chacun de ces lieux, à l'heure de la commune, au printemps.
        // -PplancheRarete=TRES_RARE filme la scène de nuit : sans quoi tout ce
        // qui ne vit qu'une fois les lumières allumées reste invisible.
        val rang = System.getProperty("planche.rarete")?.takeIf { it.isNotBlank() }
            ?.let { n -> Rarete.entries.first { it.name == n } } ?: Rarete.COMMUN
        val films = System.getProperty("planche.lieux")?.takeIf { it.isNotBlank() }?.let { lieuxChoisis().map { Triple(it, rang, 4) } }
            ?: listOf(Triple(Lieu.VEIANEN, Rarete.COMMUN, 1), Triple(Lieu.STAD, Rarete.RARE, 1))
        for ((lieu, rarete, mois) in films) {
            val images = if (lieu == Lieu.BREEDEWEE) 110 else 80
            val choc = if (lieu == Lieu.BREEDEWEE) 75 else 30
            val souvenir = Souvenir.du(2026, mois, 15)
            val sortie = File(dossier, "secousse/${lieu.name.lowercase()}_${rarete.name.lowercase()}_${souvenir.saison.name.lowercase()}")
                .apply { mkdirs() }
            val motif = Motif("Bréck", rarete, zone, blason(lieu), souvenir).apply { profondeur = true }
            for (k in 0 until images) {
                val t = 4f + k * 0.1f
                Paysages.horlogeEssai = t
                if (k == choc) motif.secouer(1f)
                val b = Bitmap.createBitmap((visible.width() * echelle).toInt(), (visible.height() * echelle).toInt(),
                    Bitmap.Config.ARGB_8888)
                val c = Canvas(b)
                c.scale(echelle, echelle)
                c.translate(-visible.left, -visible.top)
                motif.peindre(c, pinceau, 0f, decoupe, echelle, avecIris = false, avecSujet = true, regardX = 0f, regardY = 0f)
                File(sortie, "image_%03d.png".format(k)).outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
                b.recycle()
            }
        }
        Paysages.horlogeEssai = null
    }

    /**
     * Le cortège du Buergbrennen, tel que la carte ouverte l'anime, secoué au
     * bout de dix secondes : `cortege/<lieu>_<rareté>/image_NNN.png`, quinze
     * images par seconde ; `cortege_fige_…png`, celui des images figées ; et
     * deux planches de tous les lieux. Ne tourne qu'avec `-PplancheCortege`.
     */
    @Test
    fun cortege() {
        assumeTrue(dossier != null && System.getProperty("planche.cortege") != null)
        scene("cortege", Souvenir.du(2027, 2, 14))
    }

    /** De même pour les feux d'artifice de la Fête nationale et du Nouvel An, avec `-PplancheFeux`. */
    @Test
    fun feux() {
        assumeTrue(dossier != null && System.getProperty("planche.feux") != null)
        scene("feux", Souvenir.du(2027, 6, 23))
        scene("nouvelan", Souvenir.du(2027, 1, 1))
    }

    private fun scene(titre: String, souvenir: Souvenir) {
        dossier!!.mkdirs()
        val zone = Ornement.FENETRE
        val visible = android.graphics.RectF(zone.left, zone.top, zone.right, Ornement.PLAQUE.top + 4f)
        val echelle = 3f
        val decoupe = android.graphics.Path().apply { addRect(visible, android.graphics.Path.Direction.CW) }
        val pinceau = Paint(Paint.ANTI_ALIAS_FLAG)
        val lieux = System.getProperty("planche.lieux")?.takeIf { it.isNotBlank() }?.let { lieuxChoisis() }
            ?: listOf(Lieu.MELLERDALL, Lieu.MUSEL)
        fun image(dessin: (Canvas) -> Unit): Bitmap {
            val b = Bitmap.createBitmap((visible.width() * echelle).toInt(), (visible.height() * echelle).toInt(),
                Bitmap.Config.ARGB_8888)
            val c = Canvas(b)
            c.scale(echelle, echelle)
            c.translate(-visible.left, -visible.top)
            dessin(c)
            return b
        }
        fun ecrire(b: Bitmap, f: File) {
            f.outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
            b.recycle()
        }
        planche(Lieu.values().map { lieu ->
            lieu.name to image { Motif("Bréck", Rarete.COMMUN, zone, blason(lieu), souvenir)
                .peindre(it, pinceau, 0f, decoupe, echelle, avecIris = false) }
        }, 6, File(dossier, "planche_${titre}_lieux.png"), reduire = 2)
        // Et la vignette de la grille, dont les côtés sont rognés.
        val zv = Ornement.FENETRE_VIGNETTE
        planche(Lieu.values().map { lieu ->
            val b = Bitmap.createBitmap((zv.width() * 1.5f).toInt(), (zv.height() * 1.5f).toInt(), Bitmap.Config.ARGB_8888)
            val c = Canvas(b)
            c.scale(1.5f, 1.5f)
            c.translate(-zv.left, -zv.top)
            Motif("Bréck", Rarete.TRES_RARE, zv, blason(lieu), souvenir).peindre(c, pinceau, 0f,
                android.graphics.Path().apply { addRect(zv, android.graphics.Path.Direction.CW) }, 1.5f, avecIris = false)
            lieu.name to b
        }, 6, File(dossier, "planche_${titre}_vignettes.png"), reduire = 1)
        for (lieu in lieux) for (rarete in listOf(Rarete.COMMUN, Rarete.TRES_RARE)) {
            val nom = "${lieu.name.lowercase()}_${rarete.name.lowercase()}"
            val sortie = File(dossier, "$titre/$nom").apply { mkdirs() }
            ecrire(image { Motif("Bréck", rarete, zone, blason(lieu), souvenir)
                .peindre(it, pinceau, 0f, decoupe, echelle, avecIris = false) }, File(dossier, "${titre}_fige_$nom.png"))
            val motif = Motif("Bréck", rarete, zone, blason(lieu), souvenir).apply { profondeur = true; sceneVivante = true; garderSecondDecor(echelle) }
            val fond = image { motif.peindre(it, pinceau, 0f, decoupe, echelle, avecIris = false, avecSujet = false) }
            val a = Ambiance.pour(souvenir, visible, "Bréck".hashCode(), rarete.ordinal >= Rarete.RARE.ordinal)!!
            a.installer(motif.decorDeLaScene()!!)
            a.orienter(0f, 1f)
            for (k in 0 until 330) {
                if (k == 150) a.secouer(1f)
                repeat(2) { a.avancer(1f / 30f) }
                ecrire(image {
                    it.drawBitmap(fond, null, visible, null)
                    a.dessiner(it, pinceau)
                    motif.dessusDuLieu(it, pinceau, 0f, decoupe, avecSujet = true, avecIris = false)
                }, File(sortie, "image_%03d.png".format(k)))
            }
        }
    }

    /**
     * Les trois pièces rondes de la carte ouverte, à trois inclinaisons : la
     * perle du nombre de lettres, l'agrafe de la clef de voûte et le
     * médaillon de provenance. C'est la planche de contrôle du volume : une
     * sphère éclairée doit changer de visage quand la carte penche, et ces
     * trois-là restaient plates. Ne tourne qu'avec `-PplancheVolume`.
     */
    @Test
    fun volume() {
        assumeTrue(dossier != null && System.getProperty("planche.volume") != null)
        val ctx = RuntimeEnvironment.getApplication()
        dossier!!.mkdirs()
        val carte = CarteMot("condamnéieren", date(Calendar.DECEMBER), 1, 65, setOf(JeuCarte.SURPRISE))
        val contenu = ContenuCarte(
            carte = carte, rarete = Rarete.COMMUN, rang = 2901, glose = "condamner",
            autresFormes = emptyList(), exemple = "Hie gouf zu enger Geldstrof condamnéiert.",
            blason = blason(Lieu.values().first())
        )
        val vue = CarteCarnet.complete(ctx, contenu)
        vue.measure(
            android.view.View.MeasureSpec.makeMeasureSpec(900, android.view.View.MeasureSpec.EXACTLY),
            android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED)
        )
        vue.layout(0, 0, vue.measuredWidth, vue.measuredHeight)
        val u = vue.measuredWidth / Ornement.LARGEUR
        val cote = 72f   // la fenêtre carrée, en unités de carte, autour de chaque pièce
        val pieces = listOf(
            "perle" to Ornement.GEMME,
            "agrafe" to Ornement.GEMME_CENTRE,
            "médaillon" to Ornement.PROVENANCE
        )
        val images = ArrayList<Triple<String, Float, Bitmap>>()
        for (r in floatArrayOf(-0.5f, 0f, 0.5f)) {
            (vue as Carton).balancer(r, 0f)
            val b = Bitmap.createBitmap(vue.measuredWidth, vue.measuredHeight, Bitmap.Config.ARGB_8888)
            vue.draw(Canvas(b))
            for ((nom, zone) in pieces) {
                val x = ((zone.centerX() - cote / 2f) * u).toInt().coerceIn(0, b.width - 1)
                val y = ((zone.centerY() - cote / 2f) * u).toInt().coerceIn(0, b.height - 1)
                val c = (cote * u).toInt().coerceAtMost(minOf(b.width - x, b.height - y))
                images += Triple(nom, r, Bitmap.createBitmap(b, x, y, c, c))
            }
        }
        // Une rangée par pièce, une colonne par inclinaison.
        val cases = pieces.flatMap { (nom, _) ->
            images.filter { it.first == nom }.map { "$nom · roulis ${it.second}" to it.third }
        }
        planche(cases, 3, File(dossier, "planche_volume.png"), reduire = 1)
    }

    private fun planche(cases: List<Pair<String, Bitmap>>, colonnes: Int, sortie: File, reduire: Int) {
        val l = cases[0].second.width / reduire
        val h = cases[0].second.height / reduire
        val lignes = (cases.size + colonnes - 1) / colonnes
        val out = Bitmap.createBitmap(colonnes * (l + 8), lignes * (h + 34), Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        c.drawColor(Color.WHITE)
        val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { textSize = 22f; color = Color.BLACK }
        cases.forEachIndexed { i, (titre, b) ->
            val x = (i % colonnes) * (l + 8f)
            val y = (i / colonnes) * (h + 34f)
            c.drawText(titre, x + 4f, y + 24f, p)
            c.drawBitmap(Bitmap.createScaledBitmap(b, l, h, true), x, y + 32f, p)
        }
        sortie.outputStream().use { out.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
