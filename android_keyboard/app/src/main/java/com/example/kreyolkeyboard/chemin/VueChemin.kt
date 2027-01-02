package com.example.kreyolkeyboard.chemin

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import android.view.MotionEvent
import android.view.View
import com.example.kreyolkeyboard.Encres
import com.example.kreyolkeyboard.Matiere
import kotlin.math.hypot
import kotlin.math.sin

/**
 * La carte du voyage : un sentier de terre qui monte à travers la forêt, vue
 * d'en haut, un jeton par niveau, le nom de son lieu dessous, et un panneau
 * de bois à l'entrée de chaque région.
 *
 * Le sentier a remplacé les pointillés sur un fond pastel (propriétaire,
 * 2026-12-26) : une carte de pays se regarde, un diagramme ne se regarde pas.
 * L'idée vient de KreyolKeyb, qui l'avait tirée de cette vue-ci et lui a
 * rendu une forêt (leur `0e7fcd58`, « un sentier dans la forêt », 27.28.0) ;
 * tout est réécrit ici pour nos six régions, nos trois étoiles et nos lieux.
 *
 * C'est une carte, donc la forêt se voit **d'en haut**, en houppiers ronds :
 * la règle de la forêt peinte de l'intérieur vaut pour la fenêtre des cartes,
 * qui regarde droit devant. Rien de pointu ni de conique.
 *
 * Le premier niveau est en bas, comme une route qu'on monte ; le fragment
 * fait défiler jusqu'au niveau en cours. La vue ne lit **rien** dans les
 * préférences : tout lui est posé dans [etat].
 *
 * **En trois couches** (2027-01-01), parce que l'eau qui bouge doit passer
 * sous les arbres et sous les ponts, et le tram sous les jalons : le sol et
 * l'eau ([peindreLeSol]), la forêt, la route et les ponts ([peindreLeDecor]),
 * la ville haute dans sa propre couche ([VilleHaute]), puis les jalons et les panneaux, que cette vue-ci dessine et qui reçoivent
 * le doigt. [empiler] les range dans l'ordre, avec [VieDuChemin] au milieu.
 */
class VueChemin(context: Context) : View(context) {

    /** Ce que la vue affiche, préparé par le fragment. */
    class Etat(
        val etoiles: IntArray,
        val ouverts: BooleanArray,
        val actuel: Int,
        val selection: Int,
        /** Le panneau de chaque région, déjà rédigé (« GUTTLAND · ★ 9 / 18 »). */
        val panneaux: List<String>
    )

    var etat: Etat? = null
        set(valeur) { field = valeur; redessiner() }

    /** Appelé avec le numéro du niveau touché. */
    var surNiveau: ((Int) -> Unit)? = null

    /**
     * Un toucher bref ailleurs que sur un jalon. Il passe par cette vue-ci, qui
     * est dans le défilement : un doigt qui fait glisser la carte ne déclenche
     * donc rien, et rien ne le retient.
     */
    internal var surLaPlanche: ((Float, Float) -> Unit)? = null

    /** L'objet qui répondrait à l'appui long en ce point, ou rien. */
    internal var aTenir: (Float, Float) -> Rencontres.Objet? = { _, _ -> null }

    /** Le doigt s'est posé pour de bon sur un objet, glisse en le tenant, puis le lâche. */
    internal var surTenir: ((Rencontres.Objet, Float, Float) -> Unit)? = null
    internal var surGlisser: ((Float, Float) -> Unit)? = null
    internal var surLacher: (() -> Unit)? = null

    private var vise: Rencontres.Objet? = null
    private var tenu = false
    private var poseX = 0f
    private var poseY = 0f
    private val tenir = Runnable {
        val o = vise ?: return@Runnable
        tenu = true
        // La route ne doit plus filer sous le doigt qui tient quelque chose.
        parent?.requestDisallowInterceptTouchEvent(true)
        surTenir?.invoke(o, poseX, poseY)
    }

    private fun lacher() {
        removeCallbacks(tenir)
        vise = null
        if (tenu) { tenu = false; surLacher?.invoke() }
    }

    /**
     * La nuit : les pinceaux du paysage passent sous le clair de lune de
     * [Nuit.filtre], et ce qui éclaire (les lampes des maisons, les lanternes
     * du chemin déjà fait, le jalon en cours) se peint avec [feu], qui n'est
     * jamais filtré.
     */
    internal var nuit = false
        set(valeur) { if (field != valeur) { field = valeur; redessiner() } }

    private val d = resources.displayMetrics.density
    private val sp = resources.displayMetrics.scaledDensity
    private val pas = 134f * d
    private val margeHaut = 76f * d
    // De quoi loger, sous le premier niveau, ses étoiles, le nom de son lieu
    // puis le panneau de la première région, qui sans cela le couvrait.
    private val margeBas = 124f * d
    private val rayon = 23f * d
    /** La largeur de la terre battue. */
    private val sentier = 15f * d

    private val niveaux = Chemin.NIVEAUX

    /**
     * Le papier de chaque région. Six teintes claires et voisines : la région
     * se voit sans que la route change de monde, parce que c'est un seul pays
     * qu'on traverse. Du blé du Guttland au gris-violet de la ville.
     */
    private val papiers = listOf(
        "#F2ECDA", "#E9EFE3", "#E4EDE7", "#ECEFDF", "#F3E4D8", "#EBE8EF"
    ).map { Color.parseColor(it) }

    private val vert = Color.parseColor(Encres.VERT)
    private val encre = Matiere.couleur(Matiere.ENCRE)
    private val encreAttenuee = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
    private val papier = Matiere.couleur(Matiere.PAPIER)
    private val bois = Matiere.couleur(Matiere.BOIS)
    private val boisBord = Matiere.couleur(Matiere.BOIS_BORD)
    private val encreBois = Matiere.couleur(Matiere.ENCRE_BOIS)
    private val creux = Matiere.couleur(Matiere.CREUX)

    /**
     * La terre du sentier : chaude là où l'on est passé, pâlie et reprise par
     * l'herbe là où l'on n'a pas encore marché.
     */
    private val terre = Color.parseColor("#C9A273")
    private val terreBord = Color.parseColor("#A8824F")
    private val terreClaire = Color.parseColor("#DCBE94")
    private val terreEndormie = Color.parseColor("#D7CDBA")
    private val terreEndormieBord = Color.parseColor("#BFB49E")

    /**
     * Ce qui pousse de part et d'autre du sentier, région par région. Une
     * carte du pays ne peut pas planter la même forêt partout : la Moselle
     * est en vignes et la ville en toits, et c'est à cela qu'on reconnaît
     * l'endroit avant même d'en lire le nom.
     */
    private enum class Couvert { FORET, VIGNE }

    private fun couvert(monde: Chemin.Monde) = when (monde) {
        Chemin.Monde.MUSEL -> Couvert.VIGNE
        else -> Couvert.FORET
    }

    /**
     * Trois verts par région, du plus clair (loin du sentier) au plus sombre :
     * le hêtre clair du Guttland, le sombre des gorges du Mëllerdall, le vert
     * bleuté des sapins de l'Éislek, la vigne, la friche rousse du Minett et
     * les arbres de la ville.
     */
    private val feuillagesParRegion = listOf(
        intArrayOf(0xFFCBDDB4.toInt(), 0xFFAECB93.toInt(), 0xFF8FB375.toInt()),
        intArrayOf(0xFFB8D2A4.toInt(), 0xFF96BB81.toInt(), 0xFF6E9A60.toInt()),
        intArrayOf(0xFFBBD4C0.toInt(), 0xFF93B79C.toInt(), 0xFF6F9A7C.toInt()),
        intArrayOf(0xFFCBD98E.toInt(), 0xFFAFC271.toInt(), 0xFF8EA355.toInt()),
        intArrayOf(0xFFC6D5A8.toInt(), 0xFFA6BE7F.toInt(), 0xFF86A05E.toInt()),
        intArrayOf(0xFFC3D5B2.toInt(), 0xFFA6BE95.toInt(), 0xFF86A179.toInt())
    )

    /** Le blanc de la neige, posé sur les houppiers l'hiver. */
    private val blancDeNeige = Color.parseColor("#FBFAF7")

    /** L'eau : son lit, sa rive et le fil clair du courant. */
    private val eau = Color.parseColor("#9BC3D9")
    private val eauClaire = Color.parseColor("#CFE4EF")
    private val eauBord = Color.parseColor("#75A0B8")

    /** Le béton d'un barrage : sa masse, sa crête au soleil, ses contreforts. */
    private val beton = Color.parseColor("#D5D2CA")
    private val betonClair = Color.parseColor("#EDEAE3")
    private val betonOmbre = Color.parseColor("#B3AFA5")

    /** La voie du tram : son lit de pierre, ses traverses et ses rails. */
    private val ballast = Color.parseColor("#CFC8BB")
    private val ballastBord = Color.parseColor("#B5AEA2")
    private val traverse = Color.parseColor("#A68460")
    private val acier = Color.parseColor("#747C82")

    /** Le couvert du niveau d'indice [i] et ses trois teintes. */
    private fun feuillages(i: Int): IntArray =
        feuillagesParRegion[(i / Chemin.PAR_MONDE).coerceIn(0, feuillagesParRegion.size - 1)]

    /** Le vert sombre du bord du sentier, celui des fougères. */
    private fun vertDuBord(i: Int): Int = feuillages(i)[2]
    private val ombreFeuillage = Color.parseColor("#1A3F2E14")

    private val fond = Paint(Paint.ANTI_ALIAS_FLAG)
    private val voie = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val bosquet = Paint(Paint.ANTI_ALIAS_FLAG)
    /** Ce qui éclaire, et ce dont la nuit choisit elle-même la couleur. */
    private val feu = Paint(Paint.ANTI_ALIAS_FLAG)
    private val jeton = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val texte = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val nom = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 11f * sp
    }
    private val etiquette = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
        textSize = 12f * sp
        letterSpacing = 0.06f
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(
            MeasureSpec.getSize(widthMeasureSpec),
            (margeHaut + margeBas + (niveaux.size - 1) * pas).toInt()
        )
    }

    /** Le centre du niveau d'indice [i] (0 pour le premier, tout en bas). */
    fun centreY(i: Int): Float = height - margeBas - i * pas
    fun centreX(i: Int): Float = width / 2f + width * 0.24f * sin(i * 1.05f)

    override fun onDraw(canvas: Canvas) {
        val e = etat ?: return
        clairDeLune(nuit)
        niveaux.indices.forEach { dessinerNiveau(canvas, e, it) }
        dessinerPanneaux(canvas, e)
        clairDeLune(false)
    }

    /** Ce qui est sous l'eau vive : le papier des régions, les rivières, les lacs. */
    private fun peindreLeSol(canvas: Canvas) {
        // La date se lit une fois par trame, et toutes les couleurs de la
        // saison en découlent.
        Saisons.rafraichir()
        clairDeLune(nuit)
        dessinerRegions(canvas)
        dessinerEaux(canvas)
        clairDeLune(false)
    }

    /** Ce qui est au-dessus : la forêt, la route, les ponts et les lanternes. */
    private fun peindreLeDecor(canvas: Canvas) {
        val e = etat ?: return
        Saisons.rafraichir()
        clairDeLune(nuit)
        dessinerForet(canvas)
        dessinerBallast(canvas)
        dessinerSentier(canvas, e)
        dessinerPonts(canvas, e)
        dessinerRails(canvas)
        if (nuit) dessinerLanternes(canvas, e)
        clairDeLune(false)
    }

    /** Une couche de la carte, à sa taille, qui ne se touche pas et ne se lit pas. */
    private class Couche(context: Context, private val peindre: (Canvas) -> Unit) : View(context) {
        init { importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO }
        override fun onDraw(canvas: Canvas) = peindre(canvas)
    }

    private val sol = Couche(context, ::peindreLeSol)
    private val decor = Couche(context, ::peindreLeDecor)

    /**
     * La ville haute, gardée en texture : elle a cent maisons, et l'eau qui
     * bouge dessous ferait sinon repeindre leurs fenêtres à chaque image.
     */
    private val cite = Couche(context, ::peindreLaVille).apply { setLayerType(LAYER_TYPE_HARDWARE, null) }

    private var villeConnue: VilleHaute? = null
    private var villeMesureeEn = 0

    internal val ville: VilleHaute
        get() {
            villeConnue?.let { if (villeMesureeEn == width) return it }
            villeMesureeEn = width
            val alzette = eaux.fils.getValue(Chemin.Monde.STAD.ordinal)
            return VilleHaute(
                width / d, { xDuSentier(it * d) / d },
                // Au pied du Grund, la rivière ne passe qu'une fois à chaque hauteur.
                { y -> (0 until alzette.taille).minByOrNull { kotlin.math.abs(alzette.y(it) - y * d) }!!.let { alzette.x(it) / d } },
                { x, y, r -> dansLEau(x * d, y * d, r * d) || surLesRails(x * d, y * d, r * d) }
            ).also { villeConnue = it }
        }

    private fun peindreLaVille(canvas: Canvas) {
        if (width == 0) return
        Saisons.rafraichir()
        clairDeLune(nuit)
        canvas.save()
        canvas.scale(d, d)
        // Les noms suivent la taille de police du téléphone, sans déborder de leur rue.
        ville.dessiner(canvas, nuit, 10.5f * (sp / d).coerceIn(0.9f, 1.2f)) { x, y, r, k ->
            canvas.save()
            canvas.scale(1 / d, 1 / d)
            touffe(canvas, x * d, y * d, r * d, STAD_PREMIER, k)
            canvas.restore()
        }
        canvas.restore()
        clairDeLune(false)
    }

    private fun redessiner() {
        sol.invalidate()
        decor.invalidate()
        cite.invalidate()
        invalidate()
    }

    /**
     * La pile entière, à poser dans le défilement : le sol, l'eau vive, la
     * forêt et la route, le tram, puis les jalons. Seules les deux couches de
     * [vie] se redessinent à l'image.
     */
    internal fun empiler(vie: VieDuChemin): View = android.widget.FrameLayout(context).apply {
        val plein = { android.widget.FrameLayout.LayoutParams(
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT
        ) }
        val eau = Couche(context) { vie.peindreLEau(it) }
        val route = Couche(context) { vie.peindreLeTram(it) }
        vie.couches = listOf(eau, route)
        surLaPlanche = vie::toucherEn
        aTenir = vie::aTenir
        for (couche in listOf(sol, eau, decor)) addView(couche, plein())
        addView(cite, android.widget.FrameLayout.LayoutParams(
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT, (VilleHaute.PROFONDEUR * d).toInt()
        ))
        addView(route, plein())
        addView(this@VueChemin, android.widget.FrameLayout.LayoutParams(
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
            android.widget.FrameLayout.LayoutParams.WRAP_CONTENT
        ))
    }

    /** Pose ou retire le clair de lune sur les pinceaux de la carte. */
    private fun clairDeLune(pose: Boolean) {
        val f = if (pose) Nuit.filtre else null
        for (pinceau in arrayOf(fond, voie, bosquet, jeton, trait)) pinceau.colorFilter = f
    }

    /** Une petite lumière chaude et son halo, hors du filtre de nuit. */
    private fun lumiere(canvas: Canvas, x: Float, y: Float, r: Float) {
        feu.color = Nuit.lampe
        feu.alpha = 26
        canvas.drawCircle(x, y, r * 4.6f, feu)
        feu.alpha = 54
        canvas.drawCircle(x, y, r * 2.6f, feu)
        feu.alpha = 255
        canvas.drawCircle(x, y, r, feu)
    }

    /**
     * Les lanternes du chemin déjà fait.
     *
     * Le jour, ce chemin se reconnaît à sa terre chaude et à sa trace ; la
     * nuit éteint cet écart, et la terre endormie, plus pâle, se verrait même
     * davantage. Les lanternes le disent mieux que la terre : c'est éclairé
     * jusqu'où l'on est allé.
     */
    private fun dessinerLanternes(canvas: Canvas, e: Etat) {
        val vue = canvas.clipBounds
        val pos = FloatArray(2)
        val tan = FloatArray(2)
        for (i in 0 until niveaux.size - 1) {
            if (e.etoiles[i] <= 0) continue
            if (centreY(i) < vue.top - pas || centreY(i + 1) > vue.bottom + pas) continue
            val mesure = PathMeasure(troncon(i), false)
            for (k in 0 until 3) {
                // Entre deux jalons, et jamais sous l'étiquette du suivant.
                mesure.getPosTan(mesure.length * (0.27f + k * 0.14f), pos, tan)
                val cote = if (k % 2 == 0) 1f else -1f
                val ecart = (sentier * 0.5f + 4f * d) * cote
                lumiere(canvas, pos[0] + tan[1] * ecart, pos[1] - tan[0] * ecart, 1.9f * d)
            }
        }
    }

    /** Le haut et le bas de la bande d'une région, dans l'ordre (haut, bas). */
    private fun bande(ordinal: Int): Pair<Float, Float> {
        val premier = ordinal * Chemin.PAR_MONDE
        val dernier = premier + Chemin.PAR_MONDE - 1
        val bas = if (ordinal == 0) height.toFloat() else centreY(premier) + pas / 2
        val haut = if (ordinal == Chemin.Monde.values().size - 1) 0f else centreY(dernier) - pas / 2
        return haut to bas
    }

    /** Une bande de papier par région, du bas de son premier niveau au haut de son dernier. */
    private fun dessinerRegions(canvas: Canvas) {
        Chemin.Monde.values().forEach { monde ->
            val (haut, bas) = bande(monde.ordinal)
            fond.color = Saisons.sol(papiers[monde.ordinal % papiers.size])
            canvas.drawRect(0f, haut, width.toFloat(), bas, fond)
        }
    }

    private var eauxConnues: Eaux? = null
    private var eauxMesureesEn = 0L

    /**
     * Les rivières, les barrages et les ponts ([Eaux]), calculés une fois
     * pour toutes tant que la carte garde sa taille.
     */
    internal val eaux: Eaux
        get() {
            val cle = (width.toLong() shl 32) or height.toLong()
            eauxConnues?.let { if (eauxMesureesEn == cle) return it }
            eauxMesureesEn = cle
            return Eaux(
                width.toFloat(), height.toFloat(), d, pas, { height - margeBas - it * pas }, ::xDuSentier
            ).also { eauxConnues = it }
        }

    private var railsConnus: Fil? = null
    private var railsMesuresEn = 0L

    /**
     * La voie du tram : elle entre par le bord gauche, rejoint la route au
     * premier jalon de la ville, passe la Rout Bréck et repart par le bord
     * droit, vers le Kirchberg. Le propriétaire trouvait trop court un trajet
     * d'un jalon à l'autre, et a choisi celui-ci (2027-01-02) plutôt que des
     * rails sur toute la route, qui aurait eu l'air d'une voie ferrée.
     *
     * Elle déborde de l'écran de quoi y cacher la rame entière, et passe d'une
     * direction à l'autre sous les jalons, où le coude ne se voit pas.
     */
    internal val rails: Fil
        get() {
            val cle = (width.toLong() shl 32) or height.toLong()
            railsConnus?.let { if (railsMesuresEn == cle) return it }
            railsMesuresEn = cle
            val px = ArrayList<Float>()
            val py = ArrayList<Float>()
            fun courbe(vararg c: Float) {
                for (k in 0..60) {
                    val t = k / 60f
                    val u = 1f - t
                    px.add(u * u * u * c[0] + 3 * u * u * t * c[2] + 3 * u * t * t * c[4] + t * t * t * c[6])
                    py.add(u * u * u * c[1] + 3 * u * u * t * c[3] + 3 * u * t * t * c[5] + t * t * t * c[7])
                }
            }
            val x0 = centreX(STAD_PREMIER)
            val y0 = centreY(STAD_PREMIER)
            val x1 = centreX(STAD_PREMIER + 1)
            val y1 = centreY(STAD_PREMIER + 1)
            val dehors = 50f * d
            courbe(-dehors, y0 - 14f * d, x0 * .45f, y0 - 22f * d, x0 - 26f * d, y0 + 20f * d, x0, y0)
            var y = y0 - d
            while (y > y1) {
                px.add(xDuSentier(y)); py.add(y)
                y -= d
            }
            courbe(x1, y1, x1 + 24f * d, y1 - 20f * d, (x1 + width) / 2f, y1 + 14f * d, width + dehors, y1 + 4f * d)
            return Fil.tendre(px, py, 2f * d).also { railsConnus = it }
        }

    /** La voie tient entre ces deux hauteurs : ailleurs, inutile de la chercher. */
    private fun presDesRails(y: Float, marge: Float) =
        y < centreY(STAD_PREMIER) + 40f * d + marge && y > centreY(STAD_PREMIER + 1) - 40f * d - marge

    /** Un rond de rayon [r] posé là toucherait-il la voie du tram ? */
    internal fun surLesRails(x: Float, y: Float, r: Float): Boolean =
        presDesRails(y, r) && rails.ecart(x, y) < r + 9f * d

    /** Un plan d'eau posé près d'un jalon : son indice, son rayon, son écart. */
    private class Lac(
        val niveau: Int, val rayon: Float, val ecart: Float,
        /** De quel côté du sentier : 0 celui qu'il laisse libre, sinon -1 ou 1. */
        val cote: Int = 0
    )

    private val lacs = listOf(
        Lac(17, 26f, 0.30f),   // la tourbière du Conzefenn
        // Les étangs du Haff Réimech, entre le sentier et le fleuve : à la
        // hauteur de Réimech, c'est là que la vallée leur laisse la place.
        Lac(18, 26f, 0.21f, 1),
        Lac(18, 16f, 0.12f, 1),
        Lac(29, 28f, 0.31f)    // l'étang de l'Ellergronn
    )

    /** Le centre d'un lac, une fois connu de quel côté le sentier le laisse. */
    private fun centreDuLac(lac: Lac): Pair<Float, Float> {
        val x = centreX(lac.niveau)
        val cote = if (lac.cote != 0) lac.cote.toFloat() else if (x < width / 2f) 1f else -1f
        return (x + cote * width * lac.ecart) to (centreY(lac.niveau) - pas * 0.18f)
    }

    private fun dessinerEaux(canvas: Canvas) {
        val vue = canvas.clipBounds
        val eaux = eaux
        val unBarrage = eaux.bas(2) > vue.top - pas && eaux.haut(2) < vue.bottom + pas
        val laChute = eaux.bas(1) > vue.top - pas && eaux.haut(1) < vue.bottom + pas
        // Les rives des lacs d'abord, sous la rivière : posées après elle, leur
        // liseré la barrait d'un arc là où elle entre et sort.
        if (unBarrage) eaux.retenues.forEach { plan(canvas, eaux.nappe(2, it.mur - it.longueur, it.mur, 2.5f * d), eauBord, 128) }
        if (laChute) plan(canvas, eaux.nappe(1, eaux.cascade, eaux.cascade + 46f * d, 2.5f * d), eauBord, 110)
        for ((region, fil) in eaux.fils) {
            if (eaux.bas(region) < vue.top - pas || eaux.haut(region) > vue.bottom + pas) continue
            val chemin = Path()
            chemin.moveTo(fil.x(0), fil.y(0))
            for (i in 1 until fil.taille) chemin.lineTo(fil.x(i), fil.y(i))
            peindreEau(canvas, chemin, eaux.largeurDe(region))
        }
        if (unBarrage) {
            eaux.retenues.forEach { barrage(canvas, eaux, it) }
        }
        if (laChute) seuil(canvas, eaux)
        lacs.forEach { lac ->
            val (cx, cy) = centreDuLac(lac)
            if (cy < vue.top - pas * 2 || cy > vue.bottom + pas * 2) return@forEach
            val r = lac.rayon * d
            val rive = Path()
            for (j in 0..28) {
                val a = j / 28f * 6.2832f
                val rr = r * (1f + 0.17f * sin(3f * a + lac.niveau) + 0.09f * sin(5f * a + 1.3f))
                val px = cx + kotlin.math.cos(a) * rr
                val py = cy + sin(a) * rr * 0.72f
                if (j == 0) rive.moveTo(px, py) else rive.lineTo(px, py)
            }
            rive.close()
            bosquet.color = eauBord
            bosquet.alpha = 90
            canvas.drawPath(rive, bosquet)
            bosquet.alpha = 255
            canvas.save()
            canvas.translate(0f, 2.5f * d)
            canvas.scale(0.965f, 0.9f, cx, cy)
            bosquet.color = eau
            canvas.drawPath(rive, bosquet)
            canvas.restore()
            // Le miroir du ciel, en haut du plan d'eau.
            bosquet.color = eauClaire
            bosquet.alpha = 130
            canvas.save()
            canvas.scale(0.6f, 0.3f, cx, cy - r * 0.26f)
            canvas.translate(0f, -r * 0.1f)
            canvas.drawPath(rive, bosquet)
            canvas.restore()
            bosquet.alpha = 255
        }
    }

    private fun plan(canvas: Canvas, contour: Path, teinte: Int, opacite: Int) {
        bosquet.color = teinte
        bosquet.alpha = opacite
        canvas.drawPath(contour, bosquet)
        bosquet.alpha = 255
    }

    /**
     * Un barrage : l'eau retenue, puis le mur d'équerre en travers.
     *
     * Ce sont les deux que tout le monde connaît : celui d'Esch-sur-Sûre, qui
     * fait le Stauséi, et celui de l'Our à Veianen. Le lac n'est pas posé à
     * côté du sentier comme une mare : c'est la rivière élargie, tenue par son
     * mur, et c'est ainsi qu'on les reconnaît d'en haut.
     */
    private fun barrage(canvas: Canvas, eaux: Eaux, b: Retenue) {
        val fil = eaux.fils.getValue(2)
        val p = FloatArray(4)
        fil.lire(b.mur, 0f, p)
        val x = p[0]; val y = p[1]; val tx = p[2]; val ty = p[3]
        plan(canvas, eaux.nappe(2, b.mur - b.longueur, b.mur, 0f), eau, 255)
        mur(
            canvas, x, y, Math.toDegrees(kotlin.math.atan2(ty, tx).toDouble()).toFloat() - 90f,
            eaux.demiRetenue(b, 0f) + 7f * d
        )
    }

    /**
     * Le mur du barrage, en travers de la vallée : son ombre portée dans
     * l'eau, le béton, la crête claire et les contreforts.
     */
    private fun mur(canvas: Canvas, x: Float, y: Float, angle: Float, demiLarge: Float) {
        val epaisseur = 7f * d
        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(angle)
        jeton.color = ombreFeuillage
        canvas.drawRoundRect(
            RectF(-demiLarge, -epaisseur + 2.5f * d, demiLarge, epaisseur + 2.5f * d),
            2f * d, 2f * d, jeton
        )
        jeton.color = beton
        canvas.drawRoundRect(
            RectF(-demiLarge, -epaisseur, demiLarge, epaisseur), 2f * d, 2f * d, jeton
        )
        // La crête, éclairée, et les contreforts du côté aval.
        jeton.color = betonClair
        canvas.drawRect(-demiLarge, -epaisseur, demiLarge, -epaisseur + 2.2f * d, jeton)
        jeton.color = betonOmbre
        var p = -demiLarge + 5f * d
        while (p < demiLarge - 3f * d) {
            canvas.drawRect(p, epaisseur - 3f * d, p + 2f * d, epaisseur + 3.5f * d, jeton)
            p += 9f * d
        }
        canvas.restore()
    }

    /** Une eau courante : sa rive, son lit, et le fil clair du courant. */
    private fun peindreEau(canvas: Canvas, chemin: Path, largeur: Float) {
        voie.color = eauBord
        voie.alpha = 110
        voie.strokeWidth = largeur + 5f * d
        canvas.drawPath(chemin, voie)
        voie.alpha = 255
        voie.color = eau
        voie.strokeWidth = largeur
        canvas.drawPath(chemin, voie)
        voie.color = eauClaire
        voie.alpha = 110
        voie.strokeWidth = largeur * 0.22f
        canvas.drawPath(chemin, voie)
        voie.alpha = 255
    }

    /**
     * Le seuil du Schéissendëmpel : la vasque au pied de la chute, et les
     * blocs de grès qui la partagent. La chute elle-même bouge ([VieDeLEau]).
     */
    private fun seuil(canvas: Canvas, eaux: Eaux) {
        val fil = eaux.fils.getValue(1)
        val p = FloatArray(4)
        plan(canvas, eaux.nappe(1, eaux.cascade, eaux.cascade + 46f * d, 0f), eau, 255)
        // Chaque bloc : son écart au fil, son rayon, et de combien il avance.
        blocsDeGres.forEachIndexed { j, (lateral, rayon, avance) ->
            fil.lire(eaux.cascade + avance * d, lateral * d, p)
            val x = p[0]; val y = p[1]; val r = rayon * d
            bosquet.color = 0x804E4A42.toInt()
            canvas.drawCircle(x + d, y + 2f * d, r, bosquet)
            bosquet.color = gres[j % gres.size]
            canvas.drawCircle(x, y, r, bosquet)
            bosquet.color = 0x8C7D7465.toInt()
            canvas.drawOval(x - r * 0.8f, y + r * 0.1f, x + r * 0.8f, y + r * 0.85f, bosquet)
            // La neige tient sur la pierre comme sur les arbres de la région.
            val neige = Saisons.neige(1)
            if (neige >= 0.08f) {
                bosquet.color = blancDeNeige
                bosquet.alpha = (neige * 255f).toInt().coerceIn(0, 217)
                canvas.drawOval(x - r * 0.75f, y - r * 0.95f, x + r * 0.7f, y, bosquet)
                bosquet.alpha = 255
            }
        }
    }

    private val blocsDeGres = listOf(
        Triple(-25f, 5.5f, 5f), Triple(-19f, 7.2f, -1f), Triple(-4.2f, 4.3f, -2f),
        Triple(4.6f, 4.6f, -1f), Triple(17.5f, 7.4f, -2f), Triple(24f, 5.4f, 4f)
    )
    private val gres = intArrayOf(0xFFA79C88.toInt(), 0xFF948A78.toInt(), 0xFFB5AA96.toInt())

    /** Les neuf ponts, là où [Eaux] fait passer la rivière sous la route. */
    private fun dessinerPonts(canvas: Canvas, e: Etat) {
        val vue = canvas.clipBounds
        val eaux = eaux
        for ((region, fil) in eaux.fils) for (p in fil.ponts) {
            if (p.y < vue.top - pas || p.y > vue.bottom + pas) continue
            pont(canvas, p, eaux.largeurDe(region), passe(e, p.y))
        }
    }

    private fun voieEnVue(canvas: Canvas): Boolean = canvas.clipBounds.let {
        it.top < centreY(STAD_PREMIER) + 40f * d && it.bottom > centreY(STAD_PREMIER + 1) - 40f * d
    }

    /** La voie, écartée de [lateral] de son milieu. */
    private fun file(rails: Fil, lateral: Float): Path {
        val p = FloatArray(4)
        return Path().apply {
            for (i in 0 until rails.taille) {
                rails.lire(i * 2f * d, lateral, p)
                if (i == 0) moveTo(p[0], p[1]) else lineTo(p[0], p[1])
            }
        }
    }

    /** Le lit de pierre de la voie, sous la route : il ne paraît que dans les prés. */
    private fun dessinerBallast(canvas: Canvas) {
        if (!voieEnVue(canvas)) return
        val file = file(rails, 0f)
        voie.color = ballastBord
        voie.strokeWidth = 14f * d
        canvas.drawPath(file, voie)
        voie.color = ballast
        voie.strokeWidth = 12f * d
        canvas.drawPath(file, voie)
    }

    /**
     * Les rails du tram, sur la terre et sur le tablier du pont : deux files
     * d'acier sur leurs traverses. Sans eux, la rame se lisait comme un bateau
     * passé par-dessus le pont (remarque du propriétaire, 2027-01-02).
     */
    private fun dessinerRails(canvas: Canvas) {
        if (!voieEnVue(canvas)) return
        val rails = rails
        val p = FloatArray(4)
        voie.color = traverse
        voie.strokeWidth = 1.6f * d
        var s = 2f * d
        while (s < rails.longueur) {
            rails.lire(s, 0f, p)
            val ex = p[3] * 4.6f * d
            val ey = p[2] * 4.6f * d
            canvas.drawLine(p[0] - ex, p[1] + ey, p[0] + ex, p[1] - ey, voie)
            s += 5f * d
        }
        voie.color = acier
        voie.strokeWidth = 1.2f * d
        for (cote in -1..1 step 2) {
            canvas.drawPath(file(rails, cote * 2.7f * d), voie)
        }
    }

    /** Le sentier est-il déjà parcouru à la hauteur [y] ? */
    private fun passe(e: Etat, y: Float): Boolean {
        val i = ((height - margeBas - y) / pas).toInt().coerceIn(0, niveaux.size - 1)
        return e.etoiles[i] > 0
    }

    /**
     * Un tablier de bois posé **dans le sens de la route**, avec ses planches
     * et ses deux garde-corps, et son ombre sur l'eau.
     */
    private fun pont(canvas: Canvas, p: Pont, largeurEau: Float, passe: Boolean) {
        val demiLarge = sentier / 2 + 5f * d
        val demiLong = largeurEau / 2 + 11f * d
        canvas.save()
        canvas.translate(p.x, p.y)
        canvas.rotate(Math.toDegrees(kotlin.math.atan2(p.versX, -p.versY).toDouble()).toFloat())
        jeton.color = 0x423F2E14
        canvas.drawRoundRect(
            RectF(-demiLarge - d, -demiLong + 3f * d, demiLarge + 3f * d, demiLong + 3f * d),
            3f * d, 3f * d, jeton
        )
        jeton.color = if (passe) bois else creux
        canvas.drawRoundRect(RectF(-demiLarge, -demiLong, demiLarge, demiLong), 3f * d, 3f * d, jeton)
        // Les planches.
        trait.color = boisBord
        trait.alpha = 120
        trait.strokeWidth = 1.2f * d
        var planche = -demiLong + 5f * d
        while (planche < demiLong - 2f * d) {
            canvas.drawLine(-demiLarge, planche, demiLarge, planche, trait)
            planche += 6f * d
        }
        trait.alpha = 255
        // Les deux garde-corps.
        jeton.color = boisBord
        canvas.drawRoundRect(
            RectF(-demiLarge - 1.5f * d, -demiLong, -demiLarge + 2f * d, demiLong), 2f * d, 2f * d, jeton
        )
        canvas.drawRoundRect(
            RectF(demiLarge - 2f * d, -demiLong, demiLarge + 1.5f * d, demiLong), 2f * d, 2f * d, jeton
        )
        canvas.restore()
    }

    /**
     * Le sentier d'un niveau au suivant : une bande de terre battue, son bord
     * d'ombre, et la trace claire du milieu, là où les pieds passent.
     *
     * Il est tracé morceau par morceau, comme les pointillés avant lui : un
     * seul chemin pour les trente-six niveaux ne permettrait pas de changer
     * de terre à l'endroit exact où le voyage s'arrête.
     */
    private fun dessinerSentier(canvas: Canvas, e: Etat) {
        val vue = canvas.clipBounds
        if (vue.top < centreY(niveaux.size - 1)) laSuiteDeLaRoute(canvas, e)
        for (i in 0 until niveaux.size - 1) {
            val y0 = centreY(i); val y1 = centreY(i + 1)
            if (maxOf(y0, y1) < vue.top - pas || minOf(y0, y1) > vue.bottom + pas) continue
            val chemin = troncon(i)
            val passe = e.etoiles[i] > 0
            // L'ombre du sentier, du côté du bas : la terre est creusée.
            voie.color = ombreFeuillage
            voie.strokeWidth = sentier + 5f * d
            canvas.save(); canvas.translate(0f, 2.5f * d)
            canvas.drawPath(chemin, voie)
            canvas.restore()
            voie.color = if (passe) terreBord else terreEndormieBord
            voie.strokeWidth = sentier + 3f * d
            canvas.drawPath(chemin, voie)
            voie.color = if (passe) terre else terreEndormie
            voie.strokeWidth = sentier
            canvas.drawPath(chemin, voie)
            val mesure = PathMeasure(chemin, false)
            val pos = FloatArray(2)
            val tan = FloatArray(2)
            // La trace du milieu, interrompue : une terre battue n'est pas une
            // route peinte. Elle ne paraît que là où l'on a déjà marché.
            if (passe) {
                voie.color = terreClaire
                voie.strokeWidth = sentier * 0.34f
                var s = 10f * d
                var k = 0
                while (s < mesure.length - 10f * d) {
                    val long = (16f + alea(i, 70 + k) * 18f) * d
                    mesure.getPosTan(s, pos, tan)
                    val x0 = pos[0]; val yA = pos[1]
                    mesure.getPosTan(minOf(s + long, mesure.length), pos, tan)
                    canvas.drawLine(x0, yA, pos[0], pos[1], voie)
                    s += long + (12f + alea(i, 90 + k) * 10f) * d
                    k++
                }
            }
            // Des cailloux au bord, posés à droite ou à gauche selon le pas.
            bosquet.color = if (passe) terreBord else terreEndormieBord
            bosquet.alpha = 150
            for (k in 0 until 5) {
                val s = mesure.length * (0.12f + 0.19f * k + alea(i, 40 + k) * 0.06f)
                mesure.getPosTan(s, pos, tan)
                val cote = if (alea(i, 50 + k) > 0.5f) 1f else -1f
                val ecart = sentier * 0.5f + (2f + alea(i, 60 + k) * 4f) * d
                canvas.drawCircle(
                    pos[0] + tan[1] * ecart * cote, pos[1] - tan[0] * ecart * cote,
                    (1.6f + alea(i, 80 + k) * 1.8f) * d, bosquet
                )
            }
            bosquet.alpha = 255
            // Les fougères du bord : la forêt vient jusqu'à la terre, sinon le
            // sentier se lit comme une route posée sur une pelouse.
            bosquet.color = vertDuBord(i)
            for (k in 0 until 7) {
                val s2 = mesure.length * (0.06f + 0.135f * k + alea(i, 160 + k) * 0.05f)
                mesure.getPosTan(s2, pos, tan)
                val cote = if (k % 2 == 0) 1f else -1f
                val ecart = sentier * 0.5f + (5f + alea(i, 170 + k) * 5f) * d
                val fx = pos[0] + tan[1] * ecart * cote
                val fy = pos[1] - tan[0] * ecart * cote
                if (dansLEau(fx, fy, d)) continue
                val rf = (4f + alea(i, 180 + k) * 3.5f) * d
                canvas.drawCircle(fx, fy, rf, bosquet)
                canvas.drawCircle(fx + rf * 0.8f * cote, fy - rf * 0.5f, rf * 0.7f, bosquet)
                canvas.drawCircle(fx - rf * 0.3f * cote, fy + rf * 0.8f, rf * 0.6f, bosquet)
            }
        }
    }

    /**
     * La route continue au-delà de la Gëlle Fra, jusqu'au bord de la carte :
     * c'est là qu'est le neuvième pont, et un pont mène quelque part.
     */
    private fun laSuiteDeLaRoute(canvas: Canvas, e: Etat) {
        val dernier = niveaux.size - 1
        val x = centreX(dernier)
        val y = centreY(dernier)
        val passe = e.etoiles[dernier] > 0
        val bout = -sentier
        voie.color = ombreFeuillage
        voie.strokeWidth = sentier + 5f * d
        canvas.drawLine(x, y + 2.5f * d, x, bout, voie)
        voie.color = if (passe) terreBord else terreEndormieBord
        voie.strokeWidth = sentier + 3f * d
        canvas.drawLine(x, y, x, bout, voie)
        voie.color = if (passe) terre else terreEndormie
        voie.strokeWidth = sentier
        canvas.drawLine(x, y, x, bout, voie)
    }

    /** La courbe d'un niveau au suivant, celle que suivait le pointillé. */
    private fun troncon(i: Int): Path {
        val x0 = centreX(i); val y0 = centreY(i)
        val x1 = centreX(i + 1); val y1 = centreY(i + 1)
        return Path().apply {
            moveTo(x0, y0)
            cubicTo(x0, (y0 + y1) / 2, x1, (y0 + y1) / 2, x1, y1)
        }
    }

    /**
     * La forêt autour du sentier : des houppiers ronds vus d'en haut, serrés
     * aux deux bords de l'écran et clairsemés dans les boucles que laisse le
     * chemin. Elle ne monte jamais jusqu'au sentier lui-même, sinon le nom des
     * lieux se lirait sur des feuilles.
     *
     * Chaque touffe est tirée d'une empreinte du numéro du niveau : elle est
     * donc la même à chaque trame et à chaque ouverture, et rien n'est gardé
     * en mémoire pour une route de plus de quatre mille points de haut. Hors
     * de la fenêtre, rien n'est dessiné.
     */
    private fun dessinerForet(canvas: Canvas) {
        val vue = canvas.clipBounds
        arbresDeLaVille(vue.top.toFloat(), vue.bottom.toFloat()) { x, y, r, k ->
            touffe(canvas, x, y, r, STAD_PREMIER + k % Chemin.PAR_MONDE, k)
        }
        for (i in 0 until STAD_PREMIER) {
            val y = centreY(i)
            if (y < vue.top - pas * 1.5f || y > vue.bottom + pas * 1.5f) continue
            if (couvert(niveaux[i].monde) == Couvert.FORET) {
                foretDense(canvas, i, y)
                continue
            }
            lisiere(i, y) { cx, cy, r, k ->
                when (couvert(niveaux[i].monde)) {
                    Couvert.FORET -> Unit
                    // Un arbre sur quatre reste : la vigne n'est pas rase.
                    Couvert.VIGNE ->
                        if (k % 4 == 0) touffe(canvas, cx, cy, r * 0.8f, i, k)
                        else rangDeVigne(canvas, cx, cy, r, i, k)
                }
            }
        }
    }

    /**
     * Les places de ce qui borde le sentier hors des forêts denses : arbres,
     * rangs de vigne ou maisons. Le dessin et la secousse ([houppiers]) y
     * passent tous les deux, pour ne jamais se contredire.
     */
    private inline fun lisiere(i: Int, y: Float, pose: (Float, Float, Float, Int) -> Unit) {
        val x = centreX(i)
        for (k in 0 until 12) {
            // Huit touffes serrées aux deux bords, en deux rangs qui se
            // recouvrent pour que la forêt s'y ferme, six au large.
            val bord = k < 8
            val gauche = if (bord) k % 2 == 0 else x > width / 2f
            val cx: Float
            val r: Float
            if (bord) {
                // Le rang du dehors déborde de l'écran : une forêt qui
                // s'arrête net sur une touffe entière se lit comme un
                // bosquet posé là.
                val dehors = k < 4
                val marge = if (dehors) width * (-0.04f + alea(i, k) * 0.06f)
                    else width * (0.09f + alea(i, k) * 0.07f)
                cx = if (gauche) marge else width - marge
                r = (if (dehors) 22f + alea(i, 30 + k) * 14f else 14f + alea(i, 30 + k) * 11f) * d
            } else {
                // Du côté où le sentier s'éloigne du bord, il reste une
                // clairière : c'est là que la forêt revient vers le mot.
                val ecart = width * (0.22f + alea(i, 20 + k) * 0.16f)
                cx = if (gauche) x - ecart else x + ecart
                r = (12f + alea(i, 30 + k) * 14f) * d
            }
            val cy = y - pas * (0.5f - alea(i, 10 + k))
            if (cx < -width * 0.15f || cx > width * 1.15f) continue
            // Le couloir du sentier reste dégagé : un houppier qui tombe
            // dessus efface la route et le nom du lieu avec elle.
            if (kotlin.math.abs(cx - xDuSentier(cy)) < r + sentier / 2 + 30f * d) continue
            if (dansLEau(cx, cy, r) || surLesRails(cx, cy, r * 1.15f)) continue
            pose(cx, cy, r, k)
        }
    }

    /**
     * Où passe le sentier à la hauteur [y], sur la courbe même qui est
     * dessinée.
     *
     * La droite entre deux jetons avait suffi tant qu'il s'agissait d'écarter
     * les arbres ; dès qu'un pont s'est posé sur un croisement, elle n'a plus
     * suffi : dans un virage, la courbe s'écarte de sa corde de plusieurs
     * dizaines de points, et le pont se posait à côté de l'eau.
     *
     * La hauteur suit `g(t) = t³ - 1,5t² + 1,5t`, strictement croissante, que
     * trois pas de Newton inversent largement assez.
     */
    private fun xDuSentier(y: Float): Float {
        val rang = (height - margeBas - y) / pas
        val i = rang.toInt().coerceIn(0, niveaux.size - 1)
        val j = (i + 1).coerceAtMost(niveaux.size - 1)
        if (i == j) return centreX(i)
        val u = (rang - i).coerceIn(0f, 1f)
        var t = u
        repeat(3) {
            val g = t * t * t - 1.5f * t * t + 1.5f * t
            val pente = 3f * t * t - 3f * t + 1.5f
            t -= (g - u) / pente
        }
        t = t.coerceIn(0f, 1f)
        val m = 1f - t
        return centreX(i) * (m * m * m + 3f * m * m * t) +
            centreX(j) * (3f * m * t * t + t * t * t)
    }

    /**
     * Un rang de vigne : des ceps alignés sur la pente, tous les rangs d'un
     * même coteau dans le même sens, comme on les voit d'en haut.
     */
    private fun rangDeVigne(canvas: Canvas, cx: Float, cy: Float, r: Float, i: Int, k: Int) {
        val teintes = feuillages(i)
        // Tous les rangs d'un coteau suivent la même pente : c'est le parallèle
        // qui fait lire une vigne, pas le cep. Un rang isolé n'est qu'un buisson.
        val pente = 0.38f
        val ecart = r * 0.40f
        val ceps = 6 + (alea(i, 210 + k) * 4f).toInt()
        val demi = (ceps - 1) / 2f
        val x0 = cx - demi * ecart
        val y0 = cy - demi * ecart * pente
        val x1 = cx + demi * ecart
        val y1 = cy + demi * ecart * pente
        // Le fil de palissage, sous les ceps. Un rang qui arrive à la rivière
        // s'arrête sur la rive, et son fil avec lui.
        val auSec = BooleanArray(ceps) { !dansLEau(x0 + it * ecart, y0 + it * ecart * pente, r * 0.2f) }
        if (auSec.all { it }) {
            voie.color = teintes[2]
            voie.alpha = 70
            voie.strokeWidth = 1.4f * d
            canvas.drawLine(x0, y0, x1, y1, voie)
            voie.alpha = 255
        }
        for (j in 0 until ceps) {
            if (!auSec[j]) continue
            val x = x0 + j * ecart
            val y = y0 + j * ecart * pente
            val rc = r * (0.17f + alea(i, 220 + k * 10 + j) * 0.06f)
            bosquet.color = ombreFeuillage
            canvas.drawCircle(x + 0.8f * d, y + 1.8f * d, rc, bosquet)
            bosquet.color = Saisons.feuillage(
                teintes[((alea(i, 230 + k * 10 + j) * 3f).toInt()).coerceIn(0, 2)],
                alea(i, 240 + k * 10 + j)
            )
            canvas.drawCircle(x, y, rc, bosquet)
        }
    }

    /**
     * Les arbres de la vallée, autour de la ville haute : ils laissent libres
     * la route, l'eau, le rocher et les maisons ([VilleHaute.occupe]). Le dessin
     * et la secousse y passent tous les deux, comme pour [lisiere].
     */
    private inline fun arbresDeLaVille(haut: Float, bas: Float, pose: (Float, Float, Float, Int) -> Unit) {
        val fin = bande(Chemin.Monde.STAD.ordinal).second
        if (haut > fin + pas) return
        val ville = ville
        val n = (420 * width / (411f * d)).toInt()
        for (k in 0 until n) {
            val x = -10f * d + alea(k, 840) * (width + 20f * d)
            val y = -10f * d + (fin + 20f * d) * k / n
            val r = (7f + alea(k, 841) * 9f) * d
            if (y < haut - pas || y > bas + pas) continue
            if (alea(k, 842) > 0.58f) continue
            if (kotlin.math.abs(x - xDuSentier(y)) < r + 22f * d) continue
            if (ville.occupe(x / d, y / d, r / d) || dansLEau(x, y, r) || surLesRails(x, y, r * 1.15f)) continue
            pose(x, y, r, k)
        }
    }

    /** Un arbre ne pousse pas dans la rivière ni au milieu d'un lac. */
    private fun dansLEau(cx: Float, cy: Float, r: Float): Boolean {
        if (eaux.touche(cx, cy, r)) return true
        lacs.forEach { lac ->
            val (lx, ly) = centreDuLac(lac)
            val dx = (cx - lx) / (lac.rayon * d)
            val dy = (cy - ly) / (lac.rayon * d * 0.72f)
            if (dx * dx + dy * dy < 1f + r / (lac.rayon * d) * 0.6f) return true
        }
        return false
    }

    /** Un houppier : quelques disques en grappe, son ombre portée dessous. */
    /**
     * La forêt d'ici : dense, et la canopée fermée.
     *
     * Elle ne se sème pas en bosquets posés sur une prairie, qui se lisaient
     * comme un verger : les houppiers viennent sur une grille brouillée de
     * neuf colonnes par trois rangs et par niveau, assez larges pour se
     * toucher, et c'est leur recouvrement qui ferme le couvert. Le rang du
     * dehors déborde l'écran des deux côtés, sans quoi la forêt s'arrêterait
     * net sur un arbre entier.
     *
     * Trois choses restent dégagées, et elles seules : le couloir du sentier
     * (un houppier dessus efface la route et le nom du lieu avec elle),
     * l'eau, et ce que la couche du dessus doit pouvoir montrer.
     */
    private fun foretDense(canvas: Canvas, i: Int, y: Float) {
        val colonnes = COLONNES
        val rangs = RANGS
        // Le sous-bois d'abord : sans lui, le sol clair se voit entre les
        // houppiers et la forêt redevient un verger. Une touffe sur deux
        // suffit, large, puisqu'il ne s'agit que de teindre le dessous.
        bosquet.color = sousBois(i)
        for (c in 0 until colonnes) {
            for (rang in 0 until rangs) {
                if ((c + rang) % 2 != 0) continue
                val k = c * rangs + rang
                val cx = foretX(i, c, colonnes, k)
                val cy = foretY(i, y, rang, rangs, k)
                val r = (15f + alea(i, 600 + k) * 13f) * d
                if (degage(cx, cy, r * 1.9f)) continue
                canvas.drawCircle(cx, cy, r * 1.9f, bosquet)
            }
        }
        cimes(i, y) { cx, cy, r, k -> touffe(canvas, cx, cy, r, i, k) }
    }

    /** Les places des houppiers d'une forêt dense, dans l'ordre du dessin. */
    private inline fun cimes(i: Int, y: Float, pose: (Float, Float, Float, Int) -> Unit) {
        for (c in 0 until COLONNES) {
            for (rang in 0 until RANGS) {
                val k = c * RANGS + rang
                val cx = foretX(i, c, COLONNES, k)
                val cy = foretY(i, y, rang, RANGS, k)
                val r = (15f + alea(i, 600 + k) * 13f) * d
                if (degage(cx, cy, r)) continue
                pose(cx, cy, r, k)
            }
        }
    }

    private fun foretX(i: Int, c: Int, colonnes: Int, k: Int): Float =
        width * (-0.06f + 1.12f * (c + 0.12f + 0.76f * alea(i, 400 + k)) / colonnes)

    private fun foretY(i: Int, y: Float, rang: Int, rangs: Int, k: Int): Float =
        y - pas * ((rang + 0.1f + 0.8f * alea(i, 500 + k)) / rangs)

    /** Ce qui ne se boise pas : le couloir du sentier, l'eau et la voie du tram. */
    private fun degage(cx: Float, cy: Float, r: Float): Boolean =
        kotlin.math.abs(cx - xDuSentier(cy)) < r + sentier / 2 + 14f * d ||
            dansLEau(cx, cy, r) || surLesRails(cx, cy, r * 1.15f)

    /**
     * Le dessous du couvert : la teinte la plus sombre de la région, encore
     * assombrie d'un cinquième. C'est l'ombre portée de la canopée sur le
     * sol, pas une couleur de feuille.
     */
    private fun sousBois(i: Int): Int {
        val c = Saisons.litDeForet(feuillages(i)[2])
        return Color.rgb(
            (Color.red(c) * 0.78f).toInt(),
            (Color.green(c) * 0.80f).toInt(),
            (Color.blue(c) * 0.76f).toInt()
        )
    }

    private fun touffe(canvas: Canvas, cx: Float, cy: Float, r: Float, i: Int, k: Int) {
        bosquet.color = ombreFeuillage
        canvas.drawCircle(cx + 1.5f * d, cy + 3f * d, r, bosquet)
        bosquet.color = teinteDuHouppier(i, k)
        // Un houppier n'est pas un rond : légèrement ovale, et chacun dans son
        // sens, sinon la forêt se lit comme une rangée de pois.
        val large = 1f + (alea(i, 190 + k) - 0.5f) * 0.5f
        canvas.drawOval(cx - r * large, cy - r / large, cx + r * large, cy + r / large, bosquet)
        for (j in 0 until 4) {
            val a = alea(i, 110 + k * 4 + j) * 6.2832f
            val d2 = r * (0.5f + alea(i, 130 + k * 4 + j) * 0.5f)
            canvas.drawCircle(
                cx + kotlin.math.cos(a) * d2, cy + kotlin.math.sin(a) * d2,
                r * (0.45f + alea(i, 150 + k * 4 + j) * 0.3f), bosquet
            )
        }
        neigeSur(canvas, cx, cy, r, i, k)
    }

    /**
     * La couleur du jour du houppier [k] du niveau [i].
     *
     * La saison tient dans un seul tirage : c'est lui qui décide si ce
     * houppier-ci vire à l'or quand son voisin résiste encore.
     */
    private fun teinteDuHouppier(i: Int, k: Int): Int {
        val couleur = Saisons.feuillage(
            feuillages(i)[((alea(i, 100 + k) * 3f).toInt()).coerceIn(0, 2)], alea(i, 170 + k)
        )
        return if (enFleur(i, k)) Saisons.floraison(couleur, alea(i, 740 + k)) else couleur
    }

    /**
     * Un arbre sur sept fleurit au printemps, et jamais un résineux : ce sont
     * eux, et eux seuls, qui lâchent des pétales à la secousse.
     */
    private fun enFleur(i: Int, k: Int): Boolean =
        alea(i, 170 + k) >= 0.22f && alea(i, 700 + k) < 0.18f && Saisons.printemps() > 0.12f

    // ---- Ce que la secousse demande à la forêt

    /** Un houppier tel qu'il est dessiné : sa place, sa couleur, ce qu'il porte. */
    internal class Houppier(
        val x: Float, val y: Float, val r: Float, val teinte: Int,
        val enFleur: Boolean, val enneige: Boolean, val cle: Int
    )

    /**
     * Les arbres dont le pied est entre [haut] et [bas]. La vigne compte pour
     * ses feuilles, la ville pour les arbres de sa vallée : ses toits et les
     * huit tilleuls de la place gardent leur neige, pour ne pas repeindre
     * cent maisons.
     */
    internal fun houppiers(haut: Float, bas: Float): List<Houppier> {
        Saisons.rafraichir()
        val vus = ArrayList<Houppier>()
        fun noter(cx: Float, cy: Float, r: Float, i: Int, k: Int, arbre: Boolean) {
            if (cy < haut || cy > bas) return
            vus.add(
                Houppier(
                    cx, cy, r, teinteDuHouppier(i, k), arbre && enFleur(i, k),
                    arbre && Saisons.neige(i / Chemin.PAR_MONDE) >= NEIGE_VISIBLE, i * CLE + k
                )
            )
        }
        arbresDeLaVille(haut, bas) { x, y, r, k ->
            noter(x, y, r, STAD_PREMIER + k % Chemin.PAR_MONDE, k, true)
        }
        for (i in 0 until STAD_PREMIER) {
            val y = centreY(i)
            if (y < haut - pas || y > bas + pas * 1.5f) continue
            if (couvert(niveaux[i].monde) == Couvert.FORET) {
                cimes(i, y) { cx, cy, r, k -> noter(cx, cy, r, i, k, true) }
            } else lisiere(i, y) { cx, cy, r, k ->
                if (k % 4 == 0) noter(cx, cy, r * 0.8f, i, k, true)
                else noter(cx, cy, r * 0.6f, i, k, false)
            }
        }
        return vus
    }

    /** Les houppiers dont la secousse a fait tomber la neige. */
    private val deneiges = HashSet<Int>()

    /** Ce que la neige a repris sur eux, de 0 (nus) à 1 (comme avant). */
    private var repriseDeNeige = 1f

    /** Sont-ils plus de moitié nus ? Alors il n'y a plus rien à en faire tomber. */
    internal fun estDeneige(cle: Int): Boolean = repriseDeNeige < 0.5f && cle in deneiges

    internal val nombreDeDeneiges: Int get() = deneiges.size

    /** Fait tomber la neige de ces houppiers-là : leur couche se redessine une fois. */
    internal fun deneiger(cles: Collection<Int>) {
        if (cles.isEmpty()) return
        if (repriseDeNeige >= 0.5f) deneiges.clear()
        deneiges.addAll(cles)
        repriseDeNeige = 0f
        decor.invalidate()
    }

    /**
     * La neige qui revient. **Par paliers**, et c'est voulu : chaque palier
     * redessine la forêt et la route, qu'on ne peut pas se permettre à chaque
     * trame. La ville haute, le sol et les jalons, eux, ne bougent pas.
     */
    internal fun reneiger(part: Float) {
        if (deneiges.isEmpty()) return
        val palier = (part.coerceIn(0f, 1f) * PALIERS_DE_NEIGE).toInt() / PALIERS_DE_NEIGE.toFloat()
        if (palier == repriseDeNeige) return
        repriseDeNeige = palier
        if (palier >= 1f) deneiges.clear()
        decor.invalidate()
    }

    /**
     * La neige posée sur le dessus d'un houppier : une calotte, pas un
     * repeint. Elle ne couvre que la moitié haute, parce que la neige tombe
     * d'en haut et que c'est ce décalage qui la distingue d'un arbre blanc.
     */
    private fun neigeSur(canvas: Canvas, cx: Float, cy: Float, r: Float, i: Int, k: Int) {
        val neige = Saisons.neige(i / Chemin.PAR_MONDE)
        if (neige < NEIGE_VISIBLE) return
        val part = if (i * CLE + k in deneiges) repriseDeNeige else 1f
        if (part <= 0f) return
        bosquet.color = blancDeNeige
        bosquet.alpha = (part * neige * 205f * (0.72f + alea(i, 310 + k) * 0.28f)).toInt().coerceIn(0, 255)
        val large = 1f + (alea(i, 190 + k) - 0.5f) * 0.5f
        canvas.drawOval(
            cx - r * large * 0.86f, cy - r / large,
            cx + r * large * 0.86f, cy + r / large * 0.18f, bosquet
        )
        bosquet.alpha = 255
    }

    /**
     * Un nombre entre 0 et 1, toujours le même pour un couple ([i], [k]) : la
     * forêt ne bouge pas d'une trame à l'autre, et aucun tirage n'est gardé.
     */
    private fun alea(i: Int, k: Int): Float {
        var h = (i * 73856093) xor (k * 19349663)
        h = h xor (h ushr 13)
        h *= 1274126177
        h = h xor (h ushr 16)
        return (h and 0xFFFF) / 65535f
    }

    private fun dessinerNiveau(canvas: Canvas, e: Etat, i: Int) {
        val niveau = niveaux[i]
        val x = centreX(i); val y = centreY(i)
        val ouvert = e.ouverts[i]
        val etoiles = e.etoiles[i]
        val ici = niveau.numero == e.actuel && ouvert
        val r = if (ici) rayon * 1.18f else rayon

        // La nuit, le jalon en cours est une lampe : c'est lui qu'on cherche
        // en ouvrant la carte.
        if (nuit && ici) {
            feu.color = Nuit.lampe
            for (k in 0 until 4) {
                feu.alpha = 22 + k * 10
                canvas.drawCircle(x, y, r + (34f - k * 8f) * d, feu)
            }
            feu.alpha = 255
        }

        if (niveau.numero == e.selection) {
            jeton.color = Color.parseColor("#55B8894A")
            canvas.drawCircle(x, y, r + 9f * d, jeton)
        }

        // L'épaisseur du jeton, comme une pièce de bois posée sur la carte.
        jeton.color = boisBord
        jeton.alpha = if (ouvert) 150 else 70
        canvas.drawCircle(x, y + 2.5f * d, r, jeton)
        jeton.alpha = 255

        jeton.color = when {
            !ouvert -> if (nuit) Nuit.creux else creux
            etoiles > 0 -> vert
            else -> papier
        }
        canvas.drawCircle(x, y, r, jeton)
        trait.strokeWidth = (if (ici) 3.5f else 2f) * d
        trait.color = if (ici) vert else boisBord
        trait.alpha = if (ici) 255 else 110
        canvas.drawCircle(x, y, r, trait)
        trait.alpha = 255

        if (ouvert) {
            texte.textSize = (if (ici) 18f else 16f) * sp
            // Sur le jeton de papier, l'encre du jour disparaîtrait : la nuit
            // l'a éteint avec le reste de la carte.
            texte.color = when {
                etoiles > 0 -> Color.WHITE
                nuit -> Nuit.encre
                else -> encre
            }
            canvas.drawText(
                niveau.numero.toString(), x, y - (texte.descent() + texte.ascent()) / 2, texte
            )
        } else {
            // Un cadenas dessiné, et non l'emoji : chaque téléphone donne à
            // l'emoji la forme et la couleur de sa propre police, et celle-ci
            // n'est jamais celle du papier.
            dessinerCadenas(canvas, x, y, 9f * d)
        }

        // Les trois étoiles, juste sous le jeton : on voit d'un coup d'œil ce
        // qu'il reste à prendre sur la route déjà faite.
        var basEtoiles = y + r
        if (ouvert && etoiles > 0) {
            texte.textSize = 12f * sp
            val plein = "★".repeat(etoiles)
            val vide = "☆".repeat(Chemin.etoilesMax - etoiles)
            val largeur = texte.measureText(plein + vide)
            val gauche = x - largeur / 2
            val base = y + r + 13f * d
            texte.textAlign = Paint.Align.LEFT
            texte.color = if (nuit) Nuit.etoile else Color.parseColor("#C8A020")
            canvas.drawText(plein, gauche, base, texte)
            texte.color = if (nuit) Nuit.etoileVide else Color.parseColor("#8D8577")
            canvas.drawText(vide, gauche + texte.measureText(plein), base, texte)
            texte.textAlign = Paint.Align.CENTER
            basEtoiles = base
        }

        // Le nom du lieu sous le jeton : c'est lui qu'on vient voir, le numéro
        // ne dit que l'ordre. Sur son papier, car il tombe sur de la terre ou
        // sur des feuilles ; un halo laisserait le vert passer entre les lettres.
        nom.color = when {
            nuit -> if (ouvert) Nuit.encre else Nuit.encreAttenuee
            else -> if (ouvert) encre else encreAttenuee
        }
        nom.typeface = if (ici) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        val coupe = TextUtils.ellipsize(niveau.lieu, nom, width * 0.44f, TextUtils.TruncateAt.END)
        val base = basEtoiles + 18f * d
        val l = nom.measureText(coupe, 0, coupe.length)
        val boite = RectF(
            x - l / 2 - 7f * d, base + nom.ascent() - 3f * d,
            x + l / 2 + 7f * d, base + nom.descent() + 3f * d
        )
        jeton.color = ombreFeuillage
        canvas.drawRoundRect(
            RectF(boite.left, boite.top + 2f * d, boite.right, boite.bottom + 2f * d),
            6f * d, 6f * d, jeton
        )
        // Le papier de l'étiquette : la nuit choisit sa couleur plutôt que de
        // la subir, parce que c'est elle qui tient le contraste du nom.
        val feuille = if (nuit) feu else jeton
        feuille.color = if (nuit) Nuit.papier else papier
        feuille.alpha = if (ouvert) 245 else 215
        canvas.drawRoundRect(boite, 6f * d, 6f * d, feuille)
        feuille.alpha = 255
        canvas.drawText(coupe, 0, coupe.length, x, base, nom)
    }

    /** Le cadenas d'un niveau fermé, dessiné pour ne dépendre d'aucune police. */
    private fun dessinerCadenas(canvas: Canvas, x: Float, y: Float, taille: Float) {
        // La nuit, le bois du cadenas et le jeton éteint se rejoignent : il
        // prend alors l'encre atténuée, qui s'y lit encore.
        if (nuit) {
            jeton.colorFilter = null
            trait.colorFilter = null
        }
        jeton.color = if (nuit) Nuit.encreAttenuee else boisBord
        trait.color = if (nuit) Nuit.encreAttenuee else boisBord
        trait.strokeWidth = taille * 0.26f
        val anse = RectF(x - taille * 0.52f, y - taille * 1.15f, x + taille * 0.52f, y + taille * 0.65f)
        canvas.drawArc(anse, 180f, 180f, false, trait)
        val corps = RectF(x - taille * 0.78f, y - taille * 0.3f, x + taille * 0.78f, y + taille * 0.9f)
        canvas.drawRoundRect(corps, taille * 0.22f, taille * 0.22f, jeton)
        if (nuit) clairDeLune(true)
    }

    /**
     * Où se plante le panneau de la région [ordinal] : entre deux niveaux,
     * assez bas pour ne pas toucher le nom du premier lieu de sa région,
     * assez haut pour ne pas mordre le jeton du dernier de la précédente.
     */
    private fun yDuPanneau(ordinal: Int): Float {
        val premier = ordinal * Chemin.PAR_MONDE
        return if (ordinal == 0) height - 26f * d else centreY(premier) + pas * 0.62f
    }

    /** Le panneau de bois de chaque région, planté à l'entrée de sa bande. */
    private fun dessinerPanneaux(canvas: Canvas, e: Etat) {
        Chemin.Monde.values().forEach { monde ->
            val premier = monde.ordinal * Chemin.PAR_MONDE
            val y = yDuPanneau(monde.ordinal)
            val ouvert = e.ouverts[premier]
            val libelle = e.panneaux[monde.ordinal]
            val l = etiquette.measureText(libelle) + 28f * d
            val boite = RectF(width / 2f - l / 2, y - 15f * d, width / 2f + l / 2, y + 15f * d)
            jeton.color = bois
            jeton.alpha = if (ouvert) 255 else 185
            canvas.drawRoundRect(boite, 7f * d, 7f * d, jeton)
            jeton.alpha = 255
            etiquette.color = if (nuit) Nuit.encre else encreBois
            canvas.drawText(
                libelle, width / 2f, y - (etiquette.descent() + etiquette.ascent()) / 2, etiquette
            )
        }
    }

    // ---- Ce que la couche animée ([VieDuChemin]) a besoin de savoir.
    //
    // Elle est posée par-dessus la carte et ne redessine qu'elle-même : il
    // lui faut donc demander ici où passent la route et l'eau, au lieu de
    // refaire les calculs pour son compte, qui dériveraient le jour où l'un
    // d'eux changera.

    /** La distance entre deux jetons. */
    val hauteurDuPas: Float get() = pas

    val rayonDuJeton: Float get() = rayon

    /** La région à laquelle appartient la hauteur [y]. */
    fun regionDe(y: Float): Int =
        (((height - margeBas - y) / pas).toInt() / Chemin.PAR_MONDE)
            .coerceIn(0, Chemin.Monde.values().size - 1)

    /** Le haut et le bas de la bande de la région [ordinal]. */
    fun bornesDeLaRegion(ordinal: Int): Pair<Float, Float> = bande(ordinal)

    /**
     * Y a-t-il quelque chose de posé sur la carte en ([x], [y]) : un jalon,
     * le nom de son lieu, le panneau d'une région ?
     *
     * Rien n'y vole et rien n'y ondule. Un animal qui passe sur un nom de
     * lieu le rend illisible une seconde sur deux, et une eau qui scintille
     * sous un panneau donne l'impression que le panneau tremble.
     *
     * [marge] est la place que prend, autour de son centre, ce qu'on veut
     * poser là : une aile couvre un nom aussi bien qu'un corps.
     */
    fun poseSurLaCarte(x: Float, y: Float, marge: Float = 0f): Boolean {
        val i = ((height - margeBas - y) / pas).toInt()
        for (k in (i - 1)..(i + 1)) {
            if (k < 0 || k >= niveaux.size) continue
            val cy = centreY(k)
            val dx = x - centreX(k)
            // Le jeton, puis les étoiles et l'étiquette du nom, à la largeur
            // de **ce** nom. La boîte a longtemps été celle du plus long
            // (« Schéissendëmpel ») : autour de « Mamer », les oiseaux
            // disparaissaient en plein ciel.
            val r = rayon * 1.2f + marge
            if (dx * dx + (y - cy) * (y - cy) < r * r) return true
            if (y > cy && y < cy + rayon + 42f * d + marge &&
                kotlin.math.abs(dx) < demiNom(k) + marge
            ) return true
        }
        for (ordinal in Chemin.Monde.values().indices) {
            if (kotlin.math.abs(y - yDuPanneau(ordinal)) < 20f * d + marge &&
                kotlin.math.abs(x - width / 2f) < width * 0.42f + marge
            ) return true
        }
        return false
    }

    private var demiNoms = FloatArray(0)
    private var largeurDesNoms = 0

    /**
     * La demi-largeur de l'étiquette du niveau [i], mesurée une fois par
     * largeur d'écran. En gras, comme celle du jalon en cours : la boîte ne
     * change pas quand on passe à l'étape suivante.
     */
    private fun demiNom(i: Int): Float {
        if (largeurDesNoms != width) {
            val mesure = TextPaint(nom).apply { typeface = Typeface.DEFAULT_BOLD }
            demiNoms = FloatArray(niveaux.size) { k ->
                val coupe = TextUtils.ellipsize(
                    niveaux[k].lieu, mesure, width * 0.44f, TextUtils.TruncateAt.END
                )
                mesure.measureText(coupe, 0, coupe.length) / 2 + 7f * d
            }
            largeurDesNoms = width
        }
        return demiNoms[i]
    }

    /** Où passe le sentier à la hauteur [y]. */
    fun xDuChemin(y: Float): Float = xDuSentier(y)

    /** Un rond de rayon [r] posé là toucherait-il la ville haute, son rocher ou le Grund ? */
    internal fun surLaVille(x: Float, y: Float, r: Float): Boolean =
        y < VilleHaute.PROFONDEUR * d && ville.occupe(x / d, y / d, r / d)

    /** Un rond de rayon [r] posé là toucherait-il l'eau ? */
    internal fun surLEau(x: Float, y: Float, r: Float): Boolean = dansLEau(x, y, r)

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lacher()
                poseX = event.x
                poseY = event.y
                // Un jalon passe avant tout ce qui bouge près de lui.
                if (niveaux.indices.none { hypot(event.x - centreX(it), event.y - centreY(it)) <= rayon * 1.2f })
                    vise = aTenir(event.x, event.y)
                if (vise != null) postDelayed(tenir, LONG)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (tenu) surGlisser?.invoke(event.x, event.y)
                else if (hypot(event.x - poseX, event.y - poseY) > 12f * d) lacher()
                return true
            }
            MotionEvent.ACTION_CANCEL -> lacher()
            MotionEvent.ACTION_UP -> {
                val etaitTenu = tenu
                lacher()
                if (etaitTenu) return true
                val touche = niveaux.indices.minByOrNull {
                    hypot(event.x - centreX(it), event.y - centreY(it))
                } ?: return false
                if (hypot(event.x - centreX(touche), event.y - centreY(touche)) <= rayon * 1.7f) {
                    surNiveau?.invoke(niveaux[touche].numero)
                    performClick()
                    return true
                }
                if (event.eventTime - event.downTime < BREF) surLaPlanche?.invoke(event.x, event.y)
            }
        }
        return false
    }

    private companion object {
        /** Un toucher bref, en millisecondes : au-delà, le doigt s'est posé, il n'a pas touché. */
        const val BREF = 350L

        /** L'appui long, en millisecondes. */
        const val LONG = 500L

        /** L'indice du premier niveau de la ville. */
        val STAD_PREMIER = Chemin.Monde.STAD.ordinal * Chemin.PAR_MONDE

        /** La grille de la forêt dense, par niveau. */
        const val COLONNES = 9
        const val RANGS = 4

        /** Un houppier se nomme par son niveau et son rang : 36 en forêt, un millier en ville. */
        const val CLE = 4096

        /** En dessous, la neige d'une région ne se dessine pas. */
        const val NEIGE_VISIBLE = 0.08f

        const val PALIERS_DE_NEIGE = 6
    }

    override fun performClick(): Boolean = super.performClick()

    /**
     * Où faire défiler pour que le niveau [numero] se pose dans le tiers bas
     * de la fenêtre, la route déjà parcourue dessous.
     *
     * [hauteurVisible] est celle de la fenêtre, pas celle de la vue : la route
     * fait plus de quatre mille points de haut, et s'en servir poserait le
     * premier niveau au milieu du voyage.
     */
    fun defilementVers(numero: Int, hauteurVisible: Int): Int =
        (centreY(numero - 1) - hauteurVisible * 0.68f).toInt().coerceAtLeast(0)
}
