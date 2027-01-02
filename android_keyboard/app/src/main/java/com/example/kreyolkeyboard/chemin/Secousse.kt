package com.example.kreyolkeyboard.chemin

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import com.example.kreyolkeyboard.carnet.Saison
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * La secousse de la carte du voyage : une animation par saison, choisie sur
 * maquette (`maquettes/secousse-saisons.html`, propriétaire, 2026-12-28).
 *
 * - **Fréijoer** : les arbres en fleur lâchent leurs pétales, puis des fleurs
 *   s'ouvrent une à une au bord du sentier et se referment.
 * - **Summer** : un coup de vent traverse les cimes, des machaons en sortent
 *   parmi les aigrettes de pissenlit. La nuit, la lumière des vers luisants
 *   remonte le sentier ([vague], dessinée par [VieDuChemin]).
 * - **Hierscht** : les feuilles tombent, chacune de la couleur de son arbre,
 *   et font un tapis que la secousse suivante soulève.
 * - **Wanter** : la neige glisse des cimes par paquets, la poudre se lève, et
 *   les arbres blanchissent de nouveau en dix secondes.
 *
 * **Ce qui tombe vient des arbres qu'on voit** ([VueChemin.houppiers]), avec
 * leur couleur : c'est ce qui fait de la secousse un geste sur la carte et non
 * une pluie posée par-dessus.
 *
 * **La carte se regarde d'en haut**, donc ce qui vole a une hauteur, [Envol.z] :
 * il vient vers l'œil, grandit, et son ombre s'écarte de lui. Rien ne se pose
 * sur un jalon ni sur un nom de lieu.
 */
internal class Secousse(private val d: Float, private val volants: Volants) {

    enum class Genre { PETALE, AIGRETTE, FEUILLE, FLOCON, PAQUET, POUDRE, MACHAON }

    /** Une chose emportée. Les distances et les vitesses sont en pixels. */
    private class Envol(
        val genre: Genre, var x: Float, var y: Float, var z: Float,
        var vx: Float, var vy: Float, var vz: Float,
        val taille: Float, val teinte: Int, val phase: Float, val duree: Float = 0f
    ) {
        var age = 0f
        var posee = false
        /** Combien de temps elle reste au sol avant d'avoir disparu. */
        var reste = 0f
        var tour = phase * 57f
    }

    /** Une fleur du bord du sentier ; son âge part négatif, le temps de l'attendre. */
    private class Fleur(val x: Float, val y: Float, val r: Float, val teinte: Int, var age: Float)

    private val envols = ArrayList<Envol>()
    private val fleurs = HashMap<Int, Fleur>()

    private var temps = 0f
    private var choc = -99f
    private var ampleur = 0f
    private var neigeTombee = -1f
    private var tirage = 0

    /** Les cimes que le vent traverse, et leur retard sur le coup. */
    private var cimes: List<VueChemin.Houppier> = emptyList()
    private var largeur = 1f
    private var hautDuVent = 0f
    private var vent = false

    // ---- Ce que les tests regardent

    fun nombre(genre: Genre): Int = envols.count { it.genre == genre }
    val auSol: Int get() = envols.count { it.posee }
    val nombreDeFleurs: Int get() = fleurs.size
    val calme: Boolean get() = envols.isEmpty() && fleurs.isEmpty() && neigeTombee < 0f && !vent
    /** Tout ce qui est posé, pour vérifier que rien ne l'est sur un nom. */
    fun poses(): List<Pair<Float, Float>> =
        envols.filter { it.posee }.map { it.x to it.y } + fleurs.values.map { it.x to it.y }

    // ---- Le coup

    fun secouer(force: Float, carte: VueChemin, haut: Float, bas: Float, nuit: Boolean, graine: Float) {
        tirage = tirage xor graine.toRawBits()
        // Un geste dure, et le capteur en rend plusieurs coups : ils
        // nourrissent la même volée, ils ne relancent pas la scène.
        val nouveau = temps - choc > 1.1f
        if (nouveau) { choc = temps; ampleur = force } else ampleur = maxOf(ampleur, force)
        val arbres = carte.houppiers(haut, bas)
        if (arbres.isEmpty()) return
        largeur = carte.width.toFloat().coerceAtLeast(1f)

        when (Calendrier.saison()) {
            Saison.FREIJOER -> {
                petales(arbres, force)
                fleurir(carte, haut, bas)
            }
            Saison.SUMMER -> {
                if (nouveau) {
                    cimes = arbres.filter { !touche(carte, it) }
                    hautDuVent = haut
                    vent = true
                }
                if (!nuit) {
                    aigrettes(force, haut, bas)
                    if (nouveau) machaons(arbres)
                }
            }
            Saison.HIERSCHT -> feuilles(arbres, force, carte, haut, bas)
            Saison.WANTER -> poudre(force, haut, bas)
        }
        // La neige tombe des arbres qui en portent, même un 1er mars. En
        // dernier : ses paquets sont nombreux, et la volée passe d'abord.
        faireTomberLaNeige(arbres, force, carte)
    }

    /** Quelques arbres qu'on effleure : la même chute que la secousse, mais d'eux seuls. */
    fun effleurer(arbres: List<VueChemin.Houppier>, carte: VueChemin, graine: Float) {
        if (arbres.isEmpty()) return
        tirage = tirage xor graine.toRawBits()
        if (Calendrier.saison() == Saison.FREIJOER) petales(arbres, 0f)
        if (Calendrier.saison() == Saison.HIERSCHT) repeat(place(9f)) { k ->
            val a = arbres[k % arbres.size]
            lancer(
                Genre.FEUILLE, a.x + entre(-1f, 1f) * a.r, a.y + entre(-1f, 1f) * a.r, 0f,
                entre(-40f, 60f), entre(-50f, 50f), entre(50f, 110f), entre(4f, 6f), a.teinte
            )
        }
        faireTomberLaNeige(arbres, 1f, carte)
    }

    /** Un nom de lieu ou un jalon touche-t-il ce houppier ? */
    private fun touche(carte: VueChemin, h: VueChemin.Houppier): Boolean =
        carte.poseSurLaCarte(h.x, h.y) || carte.poseSurLaCarte(h.x - h.r, h.y) ||
            carte.poseSurLaCarte(h.x + h.r, h.y) || carte.poseSurLaCarte(h.x, h.y - h.r) ||
            carte.poseSurLaCarte(h.x, h.y + h.r)

    /** Combien on peut encore en ajouter, sur [voulu], sans dépasser [PLAFOND]. */
    private fun place(voulu: Float): Int = voulu.toInt().coerceAtMost(PLAFOND - envols.size).coerceAtLeast(0)

    private fun lancer(
        genre: Genre, x: Float, y: Float, z: Float, vx: Float, vy: Float, vz: Float,
        taille: Float, teinte: Int, duree: Float = 0f
    ) {
        envols.add(
            Envol(genre, x, y, z * d, vx * d, vy * d, vz * d, taille * d, teinte, hasard() * TOUR, duree)
        )
    }

    private fun petales(arbres: List<VueChemin.Houppier>, force: Float) {
        val fleuris = arbres.filter { it.enFleur }
        if (fleuris.isEmpty()) return
        repeat(place(24f + 60f * force)) { k ->
            val a = fleuris[k % fleuris.size]
            lancer(
                Genre.PETALE, a.x + entre(-1f, 1f) * a.r, a.y + entre(-1f, 1f) * a.r, 0f,
                entre(-45f, 75f), entre(-65f, 45f), entre(70f, 190f) * (0.4f + 0.6f * force),
                entre(2.8f, 4.6f), a.teinte
            )
        }
    }

    /**
     * Les fleurs du bord, du bas de l'écran vers le haut. Celles qui sont déjà
     * ouvertes ne se referment pas pour se rouvrir : elles tiennent plus
     * longtemps.
     */
    private fun fleurir(carte: VueChemin, haut: Float, bas: Float) {
        val pas = 9f * d
        for (j in (haut / pas).toInt()..(bas / pas).toInt()) {
            fleurs[j]?.let { if (it.age > OUVERTURE) it.age = OUVERTURE }
            if (fleurs[j] != null) continue
            val y = j * pas
            if (y < haut || y > bas) continue
            val cote = if (j % 2 == 0) 1f else -1f
            val x = carte.xDuChemin(y) + cote * (12f + 11f * tirer(j, 3)) * d
            if (carte.poseSurLaCarte(x, y) || carte.surLEau(x, y, 3f * d) ||
                carte.surLesRails(x, y, 2f * d) || carte.surLaVille(x, y, 6f * d)) continue
            fleurs[j] = Fleur(
                x, y, (4.2f + 1.8f * tirer(j, 5)) * d, j.mod(3),
                -(0.6f + 1.3f * (bas - y) / (bas - haut) + 0.3f * tirer(j, 7))
            )
        }
    }

    private fun aigrettes(force: Float, haut: Float, bas: Float) {
        repeat(place(6f + 24f * force)) {
            lancer(
                Genre.AIGRETTE, hasard() * largeur, entre(haut, bas), 0f,
                entre(20f, 80f), entre(-45f, 20f), entre(45f, 120f) * (0.4f + 0.6f * force),
                entre(4f, 6f), Color.WHITE
            )
        }
    }

    private fun machaons(arbres: List<VueChemin.Houppier>) {
        if (!Calendrier.vole(Calendrier.Animal.PAIPERLEK)) return
        val dedans = arbres.filter { it.x > 24f * d && it.x < largeur - 24f * d }
        if (dedans.isEmpty()) return
        repeat(place(5f)) {
            val a = dedans[(hasard() * dedans.size).toInt().coerceAtMost(dedans.size - 1)]
            lancer(
                Genre.MACHAON, a.x, a.y, 0f, if (hasard() < 0.5f) 1f else -1f, 0f, 0f,
                entre(40f, 74f), 0, entre(3.4f, 5f)
            )
        }
    }

    private fun feuilles(
        arbres: List<VueChemin.Houppier>, force: Float, carte: VueChemin, haut: Float, bas: Float
    ) {
        // Le tapis se soulève d'abord : c'est la seconde secousse qui le montre.
        for (e in envols) if (e.genre == Genre.FEUILLE && e.posee) {
            e.posee = false
            e.age = 0f
            e.z = d
            e.vx = entre(-60f, 110f) * d
            e.vy = entre(-90f, 60f) * d
            e.vz = entre(60f, 170f) * (0.4f + 0.6f * force) * d
        }
        repeat(place(16f + 50f * force)) {
            val a = arbres[(hasard() * arbres.size).toInt().coerceAtMost(arbres.size - 1)]
            lancer(
                Genre.FEUILLE, a.x + entre(-1f, 1f) * a.r, a.y + entre(-1f, 1f) * a.r, 0f,
                entre(-50f, 110f), entre(-90f, 50f), entre(70f, 200f) * (0.4f + 0.6f * force),
                entre(4f, 6.5f), a.teinte
            )
        }
        // Et celles que le vent rabat sur la terre du sentier, où le tapis se
        // voit : sur la canopée, il se confond avec elle.
        repeat(place(44f * force)) {
            val a = arbres[(hasard() * arbres.size).toInt().coerceAtMost(arbres.size - 1)]
            val y = entre(haut, bas)
            lancer(
                Genre.FEUILLE, carte.xDuChemin(y) + entre(-90f, 20f) * d, y + 15f * d, 18f,
                entre(25f, 65f), entre(-30f, 0f), entre(60f, 190f) * (0.4f + 0.6f * force),
                entre(4f, 6.5f), a.teinte
            )
        }
    }

    private fun faireTomberLaNeige(arbres: List<VueChemin.Houppier>, force: Float, carte: VueChemin) {
        val part = 0.3f + 0.45f * force
        val tombes = arbres.filter { it.enneige && !carte.estDeneige(it.cle) && hasard() < part }
        if (tombes.isEmpty()) return
        carte.deneiger(tombes.map { it.cle })
        neigeTombee = 0f
        // Un nuage de poudre au pied de chacun, des paquets sous les premiers :
        // le plafond est là pour les téléphones modestes.
        tombes.forEachIndexed { rang, a ->
            if (rang < 26 && place(1f) > 0) {
                lancer(Genre.POUDRE, a.x, a.y + 3f * d, 0f, 0f, 0f, 0f, a.r / d, BLANC, 0.9f)
            }
            repeat(place(if (rang < 26) 2f else 1f)) {
                val u = hasard() * TOUR
                val v = entre(20f, 45f)
                lancer(
                    Genre.PAQUET, a.x, a.y, 8f, cos(u) * v, sin(u) * v + 12f, entre(15f, 60f),
                    entre(2.6f, 5f), BLANC
                )
            }
        }
    }

    private fun poudre(force: Float, haut: Float, bas: Float) {
        repeat(place(16f + 60f * force)) {
            lancer(
                Genre.FLOCON, hasard() * largeur, entre(haut, bas), 0f,
                entre(-50f, 70f), entre(-60f, 50f), entre(80f, 230f) * (0.4f + 0.6f * force),
                entre(1.5f, 3.3f), BLANC
            )
        }
    }

    // ---- Le temps qui passe

    /** [souffle] est celui du [Vent], de -1 à 1 : ce qui vole part du côté où l'on penche. */
    fun avancer(dt: Float, carte: VueChemin, souffle: Float = 0f) {
        temps += dt
        if (vent && temps - choc > DUREE_DU_VENT) { vent = false; cimes = emptyList() }
        if (neigeTombee >= 0f) {
            neigeTombee += dt
            carte.reneiger((neigeTombee - 2.5f) / 7.5f)
            if (neigeTombee > 10f) { carte.reneiger(1f); neigeTombee = -1f }
        }
        if (fleurs.isNotEmpty()) {
            fleurs.values.forEach { it.age += dt }
            fleurs.values.removeAll { it.age > VIE_DE_FLEUR }
        }
        val suite = envols.iterator()
        while (suite.hasNext()) if (!vit(suite.next(), dt, carte, souffle)) suite.remove()
    }

    /** Avance [e] de [dt] ; faux quand il n'est plus là. */
    private fun vit(e: Envol, dt: Float, carte: VueChemin, souffle: Float): Boolean {
        e.age += dt
        if (e.duree > 0f) return e.age < e.duree
        if (e.posee) return e.age < e.reste
        val lourd = e.genre == Genre.PAQUET
        val chute = when (e.genre) { Genre.AIGRETTE -> 36f; Genre.PAQUET -> 230f; else -> 105f }
        val limite = when (e.genre) { Genre.AIGRETTE -> -22f; Genre.PAQUET -> -200f; else -> -42f }
        e.vz = (e.vz - chute * d * dt).coerceAtLeast(limite * d)
        val frein = 1f - dt * 0.9f
        e.vx *= frein
        e.vy *= frein
        val balance = if (lourd || e.genre == Genre.FLOCON) 8f else 24f
        val pousse = if (lourd) 0f else souffle * PRISE_AU_VENT
        e.x += (e.vx + (sin(temps * 2.4f + e.phase) * balance + pousse) * d) * dt
        e.y += e.vy * dt
        e.z += e.vz * dt
        e.tour += dt * 200f * sin(e.phase)
        if (e.z > 0f) return true
        e.z = 0f
        e.posee = true
        e.age = 0f
        // Rien ne se pose sur un nom ni sur un jalon, et l'eau emporte.
        if (carte.poseSurLaCarte(e.x, e.y) || carte.surLEau(e.x, e.y, 3f * d)) return false
        e.reste = when (e.genre) { Genre.FEUILLE -> 9f; Genre.PETALE -> 2.6f; else -> 0.8f }
        return true
    }

    /** La lumière des vers luisants remonte-t-elle le sentier en ce moment ? */
    val vagueEnCours: Boolean get() = temps - choc < 6f

    /** Son éclat à la hauteur [u] de l'écran, 0 en bas et 1 en haut. */
    fun vague(u: Float): Float {
        val t = temps - choc - u.coerceIn(0f, 1f) * 1.3f
        return (t / 0.3f).coerceIn(0f, 1f) * ((4.4f - t) / 1.5f).coerceIn(0f, 1f)
    }

    // ---- Le dessin

    private val amande = Path().apply {
        moveTo(-1f, 0f); quadTo(0f, -0.95f, 1f, 0f); quadTo(0f, 0.95f, -1f, 0f); close()
    }

    /** L'ombrelle d'une aigrette : sept soies et sa tige, en segments. */
    private val soies = FloatArray(8 * 4).also { t ->
        for (i in 0 until 7) {
            val a = (i - 3) * 0.42f
            t[i * 4 + 2] = sin(a)
            t[i * 4 + 3] = -cos(a)
        }
        t[7 * 4 + 3] = 1f
    }

    /** Ce qui est posé, sous les bêtes et sous tout ce qui vole. */
    fun dessinerAuSol(canvas: Canvas, p: Paint, trait: Paint) {
        if (vent) coupDeVent(canvas, p)
        fleurs.values.forEach { fleur(canvas, p, it) }
        for (e in envols) if (e.posee) un(canvas, p, trait, e)
        p.alpha = 255
        trait.alpha = 255
    }

    fun dessinerEnLAir(canvas: Canvas, p: Paint, trait: Paint, carte: VueChemin) {
        for (e in envols) when {
            e.genre == Genre.MACHAON -> machaon(canvas, e, carte)
            !e.posee -> un(canvas, p, trait, e)
        }
        p.alpha = 255
        trait.alpha = 255
    }

    /**
     * Le vent dans les cimes : le dessous clair des feuilles, retourné par la
     * rafale, qui court de gauche à droite. Seules les cimes sous la rafale
     * se dessinent, et la carte en dessous ne bouge pas : la redessiner à
     * chaque trame coûterait toute la forêt.
     */
    private fun coupDeVent(canvas: Canvas, p: Paint) {
        val t = temps - choc
        for (h in cimes) {
            val u = (t - (h.x + (h.y - hautDuVent) * 0.25f) / largeur) / RAFALE
            if (u <= 0f || u >= 1f) continue
            val e = sin(u * PI.toFloat()) * (0.5f + 0.5f * ampleur)
            val x = h.x + e * 6f * d
            val y = h.y - h.r * 0.15f + e * 1.5f * d
            p.color = eclaircie(h.teinte)
            p.alpha = (e * 190f).toInt().coerceIn(0, 255)
            val r = h.r * 0.62f
            canvas.drawOval(x - r * 1.15f, y - r * 0.9f, x + r * 1.15f, y + r * 0.9f, p)
        }
    }

    private fun fleur(canvas: Canvas, p: Paint, f: Fleur) {
        if (f.age <= 0f) return
        val u = (f.age / OUVERTURE).coerceIn(0f, 1f) * ((VIE_DE_FLEUR - f.age) / 0.8f).coerceIn(0f, 1f)
        // Elle s'ouvre un peu trop, puis se reprend.
        val r = f.r * u * (1f + 0.25f * sin((f.age / OUVERTURE).coerceIn(0f, 1f) * PI.toFloat()))
        p.color = TIGE
        canvas.drawCircle(f.x + d, f.y + 2f * d, r * 0.9f, p)
        p.color = COROLLES[f.teinte]
        for (i in 0 until 5) {
            val a = i * TOUR / 5f + f.y
            canvas.drawCircle(f.x + cos(a) * r * 0.62f, f.y + sin(a) * r * 0.62f, r * 0.5f, p)
        }
        p.color = if (f.teinte == 1) COEUR_BRUN else COEUR
        canvas.drawCircle(f.x, f.y, r * 0.34f, p)
    }

    private fun un(canvas: Canvas, p: Paint, trait: Paint, e: Envol) {
        if (e.genre == Genre.POUDRE) {
            val u = (e.age / e.duree).coerceIn(0f, 1f)
            trait.color = BLANC
            trait.alpha = ((1f - u) * 200f).toInt()
            trait.strokeWidth = (5f * (1f - u) + 1f) * d
            canvas.drawCircle(e.x, e.y, e.taille * (0.8f + 0.9f * u), trait)
            return
        }
        val opacite = if (e.posee) ((e.reste - e.age) / minOf(1.2f, e.reste)).coerceIn(0f, 1f) else 1f
        val a = (opacite * 255f).toInt()
        if (e.z > 4f * d) {
            p.color = OMBRE
            p.alpha = (42f * (1f - e.z / (260f * d))).toInt().coerceIn(0, 42)
            val ox = e.x + e.z * 0.12f
            val oy = e.y + e.z * 0.2f
            canvas.drawOval(
                ox - e.taille * 0.8f, oy - e.taille * 0.5f, ox + e.taille * 0.8f, oy + e.taille * 0.5f, p
            )
        }
        val r = e.taille * (1f + e.z / (190f * d))
        canvas.save()
        canvas.translate(e.x, e.y - e.z * 0.35f)
        when (e.genre) {
            Genre.FLOCON, Genre.PAQUET -> {
                p.color = OMBRE_DE_NEIGE
                p.alpha = a
                canvas.drawCircle(0.6f * d, 0.9f * d, r, p)
                p.color = BLANC
                p.alpha = a
                canvas.drawCircle(0f, 0f, r, p)
            }
            Genre.AIGRETTE -> {
                canvas.rotate(sin(temps + e.phase) * 28f)
                canvas.scale(r, r)
                trait.color = SOIE_OMBRE
                trait.alpha = a
                trait.strokeWidth = 0.34f
                canvas.drawLines(soies, trait)
                trait.color = BLANC
                trait.alpha = a
                trait.strokeWidth = 0.17f
                canvas.drawLines(soies, trait)
                p.color = GRAINE
                p.alpha = a
                canvas.drawCircle(0f, 1f, 0.22f, p)
            }
            else -> {
                val feuille = e.genre == Genre.FEUILLE
                canvas.rotate(e.tour)
                // En l'air, elle se retourne ; au sol, elle est à plat.
                canvas.scale(r, r * if (e.posee) 1f else 0.45f + 0.55f * abs(cos(temps * 3f + e.phase)))
                canvas.save()
                canvas.scale(1.14f, 1.14f)
                p.color = if (feuille) KRAFT else BORD_DE_PETALE
                p.alpha = a
                canvas.drawPath(amande, p)
                canvas.restore()
                p.color = e.teinte
                p.alpha = a
                canvas.drawPath(amande, p)
                if (feuille) {
                    trait.color = KRAFT
                    trait.alpha = a * 2 / 3
                    trait.strokeWidth = 0.14f
                    canvas.drawLine(-1.45f, 0f, 0.8f, 0f, trait)
                }
            }
        }
        canvas.restore()
    }

    /** Un machaon sorti d'un houppier : une boucle, et il y retourne. */
    private fun machaon(canvas: Canvas, e: Envol, carte: VueChemin) {
        fun x(t: Float): Float {
            val u = (t / e.duree).coerceIn(0f, 1f)
            return e.x + cos(e.phase + e.vx / d * t * 1.9f) * e.taille * sin(PI.toFloat() * u)
        }
        fun y(t: Float): Float {
            val u = (t / e.duree).coerceIn(0f, 1f)
            val h = sin(PI.toFloat() * u)
            return e.y + sin(e.phase + e.vx / d * t * 1.9f) * e.taille * 0.8f * h - h * 30f * d
        }
        val px = x(e.age)
        val py = y(e.age)
        // Comme tous les animaux de la carte, il s'efface avant un nom.
        val clarte = Presences.clarte(0.25f) { dt ->
            !carte.poseSurLaCarte(x(e.age + dt), y(e.age + dt), 8f * d)
        }
        val avant = e.age - 0.08f
        val taille = (sin(PI.toFloat() * (e.age / e.duree).coerceIn(0f, 1f)) * 2.4f).coerceIn(0f, 1f)
        volants.voiler(canvas, px, py, clarte) {
            canvas.save()
            canvas.scale(taille, taille, px, py)
            volants.machaon(canvas, px, py, Volants.cap(px - x(avant), py - y(avant)), temps * 1.8f + e.phase)
            canvas.restore()
        }
    }

    // ---- Le hasard

    private fun hasard(): Float = tirer(tirage++, 11)
    private fun entre(a: Float, b: Float): Float = a + (b - a) * hasard()

    private fun tirer(i: Int, j: Int): Float {
        var h = (i * 73856093) xor (j * 19349663)
        h = h xor (h ushr 13)
        h *= 1274126177
        h = h xor (h ushr 16)
        return (h and 0xFFFF) / 65536f
    }

    private fun eclaircie(c: Int): Int = Color.rgb(
        (Color.red(c) + 245) / 2, (Color.green(c) + 250) / 2, (Color.blue(c) + 220) / 2
    )

    companion object {
        /** Ce qui vole ou jonche le sol à la fois, au plus. */
        const val PLAFOND = 150

        private const val TOUR = 6.2832f
        /** Le téléphone bien penché emporte une feuille à cette allure, en dp par seconde. */
        private const val PRISE_AU_VENT = 70f
        private const val RAFALE = 1.2f
        private const val DUREE_DU_VENT = 3.2f
        private const val OUVERTURE = 0.45f
        private const val VIE_DE_FLEUR = 7f

        private val BLANC = Color.parseColor("#FFFFFF")
        private val OMBRE = Color.parseColor("#33301F")
        private val OMBRE_DE_NEIGE = Color.parseColor("#B9CDDC")
        private val KRAFT = Color.parseColor("#6D3A1C")
        private val BORD_DE_PETALE = Color.parseColor("#C98A9C")
        private val SOIE_OMBRE = Color.parseColor("#7D8A72")
        private val GRAINE = Color.parseColor("#6B5436")
        private val TIGE = Color.parseColor("#5F8D43")
        private val COEUR = Color.parseColor("#F2C230")
        private val COEUR_BRUN = Color.parseColor("#C98A1C")
        private val COROLLES = intArrayOf(
            Color.parseColor("#FFFFFF"), Color.parseColor("#F2CF4A"), Color.parseColor("#D98BB0")
        )
    }
}
