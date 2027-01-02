package com.example.kreyolkeyboard.chemin

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sin

/**
 * Le tram de la Rout Bréck : une rame de quatre voitures qui suit ses rails
 * ([VueChemin.rails]), entre par un bord de l'écran, passe le pont, sort par
 * l'autre et revient.
 *
 * Il ne quitte jamais la ville, et la ville haute n'en a pas : celui-ci
 * suffit. Chaque voiture se pose par ses deux bouts, si bien que la rame plie
 * dans la courbe. D'une seule pièce, blanche et ronde, elle passait pour un
 * bateau sur le pont (remarque du propriétaire, 2027-01-02).
 *
 * **Il suit la pente** (demande du propriétaire, 2027-01-02). Penché vers où il
 * va, il accélère ; à rebours, il ralentit ; et au-delà de [DEMI_TOUR], il
 * freine, s'arrête et repart dans l'autre sens. Le téléphone remis à plat, il
 * reprend son allure, dans le sens où il roule. Le doigt l'arrête un instant,
 * le temps de faire clignoter ses phares.
 *
 * **Tenu sous le doigt**, il attend ([retenu]) et joue une des scènes de
 * [Rencontres] ([jouer]).
 */
internal class Tram(private val d: Float) {

    private val pinceau = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    /** Ce qui éclaire : jamais sous le clair de lune. */
    private val feu = Paint(Paint.ANTI_ALIAS_FLAG)
    private val boite = RectF()
    private val point = FloatArray(4)

    private val cabine = Color.parseColor("#FAFAFA")
    private val rouge = Color.parseColor("#ED2939")
    private val bordDuTram = Color.parseColor("#7C858C")
    private val vitre = Color.parseColor("#31505F")
    private val soufflet = Color.parseColor("#3F464B")
    private val creme = Color.parseColor("#F1E3BC")
    private val bois = Color.parseColor("#7A4B2A")
    private val toit = Color.parseColor("#A9A69C")
    private val manteau = Color.parseColor("#D9782D")
    private val pantalon = Color.parseColor("#2E3A4A")
    private val peau = Color.parseColor("#E9B98F")
    private val pelage = Color.parseColor("#33302F")
    private val plastron = Color.parseColor("#F4F1EA")
    private val yeux = Color.parseColor("#F0C419")
    private val drapeau = intArrayOf(Color.parseColor("#ED2939"), Color.WHITE, Color.parseColor("#00A1DE"))
    private val guirlande = intArrayOf(
        Color.parseColor("#FFD27A"), Color.parseColor("#FF6B5E"), Color.parseColor("#7FD6FF"), Color.parseColor("#9BE58A")
    )
    private val forme = Path()

    private var nuit = false
    private var clignote = false

    /** Ce qui arrive au tram qu'on tient sous le doigt. */
    enum class Spectacle(val duree: Float) {
        /** Un passager en retard court après la dernière voiture et saute dedans. */
        RETARDATAIRE(4.2f),
        /** Un chat s'est assis sur les rails. */
        CHAT(6.5f),
        /** La tenue du moment : tout s'allume, la neige tient sur le toit, ou un reflet court sur la caisse. */
        LUMIERES(5f), NEIGE(7f), REFLET(3.5f)
    }

    var spectacle: Spectacle? = null
        private set
    private var age = 0f

    /** Le doigt le tient, ou sa pancarte est ouverte : il attend. */
    var retenu = false
        set(valeur) { field = valeur; if (!valeur) arret = 0f }

    /** Où le doigt l'emmène, de 0 à 1 : il le conduit tant que ce n'est pas nul. */
    var cible: Float? = null

    /** Le fanion reçu une fois pour toutes. */
    var fanion = false

    /** Le tram d'autrefois, jusqu'à ce qu'il sorte de l'écran. */
    var ancien = false
    private var eclat = 1f

    /** Il vient de faire demi-tour parce qu'on penche. */
    var surDemiTour: (() -> Unit)? = null

    fun jouer(s: Spectacle) { spectacle = s; age = 0f }

    fun redevenirAncien() { ancien = true; eclat = 0f }

    /** Où est le milieu de la rame, de 0 (dehors, à gauche) à 1 (dehors, à droite). */
    var place = DEPART
        private set

    /** Sa vitesse en dp par seconde : positive vers la droite. */
    var vitesse = ALLURE
        private set

    /** Où il veut aller : 1 vers la droite, -1 vers la gauche. */
    private var sens = 1f
    /** De quel côté est sa tête : elle ne change qu'une fois la rame arrêtée. */
    private var tete = 1f
    private var absence = 0f
    private var arret = 0f

    /**
     * [dt] secondes de plus. [pente] va de -1 (penché à gauche) à 1 (à
     * droite), [longueur] est celle de la voie, en pixels.
     */
    fun avancer(dt: Float, pente: Float, longueur: Float) {
        if (dt <= 0f) return
        arret = (arret - dt).coerceAtLeast(0f)
        eclat = (eclat + dt / .9f).coerceAtMost(1f)
        spectacle?.let { age += dt; if (age > it.duree) spectacle = null }
        cible?.let { conduire(it, dt, longueur); return }
        val forte = abs(pente) > DEMI_TOUR
        if (absence > 0f) {
            absence -= dt
            if (absence > 0f) return
            // Tant que la voie penche, rien ne la remonte : la rame suivante
            // arrive par l'autre bord. À plat, celle-ci revient sur ses pas.
            if (forte && pente * sens > 0f) place = if (sens > 0f) 0f else 1f else sens = -sens
            tete = sens
            vitesse = sens * ALLURE
        } else if (forte && pente * sens < 0f && !retenu) { sens = -sens; surDemiTour?.invoke() }

        val immobile = arret > 0f || retenu || spectacle == Spectacle.CHAT
        val voulue = if (immobile) 0f else sens * ALLURE * (1f + .6f * pente * sens)
        val pas = (if (immobile) 2f else 1f) * ALLURE * dt
        vitesse += (voulue - vitesse).coerceIn(-pas, pas)
        if (vitesse * sens > 0f) tete = sens
        place += vitesse * d * dt / (longueur - 2f * DEMI_RAME * d)
        if (place < 0f && vitesse < 0f || place > 1f && vitesse > 0f) {
            place = place.coerceIn(0f, 1f)
            sens = if (place > .5f) 1f else -1f
            absence = ABSENCE
            ancien = false
        }
    }

    /** Il suit le doigt, avec un peu d'élan, sans jamais quitter l'écran. */
    private fun conduire(but: Float, dt: Float, longueur: Float) {
        val voie = (longueur - 2f * DEMI_RAME * d) / d
        val voulue = ((but - place) * voie * 3f).coerceIn(-MANETTE, MANETTE)
        vitesse += (voulue - vitesse).coerceIn(-MANETTE * 4f * dt, MANETTE * 4f * dt)
        place = (place + vitesse * dt / voie).coerceIn(0f, 1f)
        if (abs(vitesse) > 4f) { sens = if (vitesse > 0f) 1f else -1f; tete = sens }
    }

    /** La place de la rame quand son milieu passe au plus près de ce point. */
    fun placeDe(rails: Fil, x: Float, y: Float): Float =
        ((rails.distanceAuPlusPres(x, y) - DEMI_RAME * d) / (rails.longueur - 2f * DEMI_RAME * d))
            .coerceIn(.12f, .88f)

    /** Le milieu de la rame, posé dans [sortie], ou rien s'il est dehors. */
    fun ou(rails: Fil, sortie: FloatArray): Boolean {
        rails.lire(milieu(rails), 0f, sortie)
        return absence <= 0f
    }

    /** Le doigt dessus : il s'arrête, fait clignoter ses phares et repart. */
    fun toucher() { if (arret == 0f) arret = ARRET }

    private fun milieu(rails: Fil) = DEMI_RAME * d + (rails.longueur - 2f * DEMI_RAME * d) * place

    /** La rame est-elle sous ce point, à [marge] près ? */
    fun sous(rails: Fil, x: Float, y: Float, marge: Float): Boolean =
        absence <= 0f && rails.ecart(x, y) < marge &&
            abs(rails.distanceAuPlusPres(x, y) - milieu(rails)) < DEMI_RAME * d + marge / 2f

    fun dessiner(canvas: Canvas, rails: Fil, nuit: Boolean) {
        if (absence > 0f) return
        this.nuit = nuit
        clignote = arret > 0f && ((ARRET - arret) / .22f).toInt() % 2 == 0
        pinceau.colorFilter = if (nuit) Nuit.filtre else null
        trait.colorFilter = pinceau.colorFilter
        val demi = DEMI_RAME * d
        val milieu = milieu(rails)
        val n = if (ancien) 2 else VOITURES

        // Les soufflets d'abord : ils passent sous les caisses.
        trait.color = soufflet
        trait.strokeWidth = 5f * d
        rails.lire(milieu + tete * (demi - VOITURE / 2f * d), 0f, point)
        var x = point[0]
        var y = point[1]
        for (k in 1 until n) {
            rails.lire(milieu + tete * (demi - (VOITURE / 2f + k * PAS_DES_VOITURES) * d), 0f, point)
            canvas.drawLine(x, y, point[0], point[1], trait)
            x = point[0]
            y = point[1]
        }
        for (k in 0 until n) {
            val s = milieu + tete * (demi - (VOITURE / 2f + k * PAS_DES_VOITURES) * d)
            rails.lire(s - tete * 3.5f * d, 0f, point)
            val ax = point[0]
            val ay = point[1]
            rails.lire(s + tete * 3.5f * d, 0f, point)
            canvas.save()
            canvas.translate((ax + point[0]) / 2f, (ay + point[1]) / 2f)
            canvas.rotate(
                Math.toDegrees(atan2((point[0] - ax).toDouble(), (ay - point[1]).toDouble())).toFloat()
            )
            if (ancien) motrice(canvas, k) else voiture(canvas, k)
            canvas.restore()
        }
        if (fanion && !ancien) pavillon(canvas, rails, milieu + tete * (demi - 2f * d))
        when (spectacle) {
            Spectacle.RETARDATAIRE -> retardataire(canvas, rails, milieu)
            Spectacle.CHAT -> chat(canvas, rails, milieu)
            else -> Unit
        }
        if (eclat < 1f) {
            // Un éclat de lumière passe, et c'est un autre tram.
            feu.color = Nuit.lampe
            feu.alpha = ((1f - eclat) * 210).toInt()
            rails.lire(milieu, 0f, point)
            canvas.drawCircle(point[0], point[1], (16f + 22f * eclat) * d, feu)
            feu.alpha = 255
        }
    }

    // ---- Les scènes

    /** Le fanion, dressé à l'avant : rouge, blanc, bleu, et le vent de la course dans l'étoffe. */
    private fun pavillon(canvas: Canvas, rails: Fil, s: Float) {
        rails.lire(s, 0f, point)
        val x = point[0]
        val y = point[1]
        trait.color = soufflet
        trait.strokeWidth = .9f * d
        canvas.drawLine(x, y, x, y - 14f * d, trait)
        val ondule = sin(place * 90f) * .8f * d
        for ((i, c) in drapeau.withIndex()) {
            val h = y + (i * 1.9f - 14f) * d
            forme.rewind()
            forme.moveTo(x, h)
            forme.quadTo(x - tete * 4.5f * d, h - ondule, x - tete * 9f * d, h + ondule)
            forme.rLineTo(0f, 1.9f * d)
            forme.quadTo(x - tete * 4.5f * d, h + 1.9f * d - ondule, x, h + 1.9f * d)
            forme.close()
            pinceau.color = c
            canvas.drawPath(forme, pinceau)
        }
    }

    /** Il part de loin derrière, rattrape la dernière voiture et disparaît dedans. */
    private fun retardataire(canvas: Canvas, rails: Fil, milieu: Float) {
        val u = (age / 3.1f).coerceAtMost(1f)
        if (u >= 1f) return
        val recul = (1f - u) * 62f * d
        val s = milieu - tete * (DEMI_RAME * d + recul)
        if (s < 0f || s > rails.longueur) return
        rails.lire(s, (1f - u) * 7f * d, point)
        val saut = if (u > .86f) sin((u - .86f) / .14f * PI.toFloat()) * 4f else abs(sin(age * 11f)) * 1.2f
        val x = point[0]
        val y = point[1] - saut * d
        val foulee = sin(age * 11f) * 2.3f
        trait.color = pantalon
        trait.strokeWidth = 1.5f * d
        trait.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(x, y - 4f * d, x - foulee * d, y, trait)
        canvas.drawLine(x, y - 4f * d, x + foulee * d, y, trait)
        // Le bras levé fait signe au chauffeur.
        trait.color = manteau
        canvas.drawLine(x, y - 8f * d, x + 3.4f * d, y - (11.5f + sin(age * 14f)) * d, trait)
        canvas.drawLine(x, y - 8f * d, x - 2.6f * d, y - (6f + foulee * .5f) * d, trait)
        trait.strokeCap = Paint.Cap.BUTT
        pinceau.color = manteau
        boite.set(x - 2f * d, y - 9.2f * d, x + 2f * d, y - 3.4f * d)
        canvas.drawRoundRect(boite, 1.6f * d, 1.6f * d, pinceau)
        pinceau.color = peau
        canvas.drawCircle(x, y - 10.9f * d, 1.9f * d, pinceau)
        pinceau.color = pantalon
        boite.set(x - 2f * d, y - 13f * d, x + 2f * d, y - 11f * d)
        canvas.drawArc(boite, 180f, 180f, true, pinceau)
    }

    /** Assis devant la motrice, il se lèche, regarde le tram, puis s'en va quand il l'a décidé. */
    private fun chat(canvas: Canvas, rails: Fil, milieu: Float) {
        val s = (milieu + tete * (DEMI_RAME + 15f) * d).coerceIn(6f * d, rails.longueur - 6f * d)
        val part = ((age - 4.6f) / 1.9f).coerceIn(0f, 1f)
        rails.lire(s, part * 34f * d, point)
        val a = ((age / .3f).coerceAtMost(1f) * (1f - (part - .8f).coerceAtLeast(0f) * 5f) * 255).toInt()
        if (a <= 0) return
        canvas.save()
        canvas.translate(point[0], point[1] - abs(sin(part * 14f)) * 1.2f * d)
        canvas.scale(d * 1.25f, d * 1.25f)
        trait.color = pelage
        trait.alpha = a
        trait.strokeWidth = 1.3f
        trait.strokeCap = Paint.Cap.ROUND
        // La queue bat l'air : il sait très bien qu'on l'attend.
        val bout = sin(age * 2.6f) * 1.6f
        canvas.drawLine(2.2f, 2.4f, 5f, 1.6f, trait)
        canvas.drawLine(5f, 1.6f, 6.2f + bout * .4f, -1.4f + bout, trait)
        trait.strokeCap = Paint.Cap.BUTT
        pinceau.color = pelage
        pinceau.alpha = a
        boite.set(-2.8f, -3.2f, 2.8f, 3.4f)
        canvas.drawOval(boite, pinceau)
        val penche = if (age in 1.2f..3f) sin(age * 9f) * .7f else 0f
        canvas.drawCircle(penche, -4.6f, 2.5f, pinceau)
        for (c in -1..1 step 2) {
            forme.rewind()
            forme.moveTo(penche + c * 2.3f, -5.2f); forme.lineTo(penche + c * 2.1f, -8.1f)
            forme.lineTo(penche + c * .4f, -6.7f); forme.close()
            canvas.drawPath(forme, pinceau)
        }
        pinceau.color = plastron
        pinceau.alpha = a
        boite.set(-1.4f, -1.8f, 1.4f, 2.8f)
        canvas.drawOval(boite, pinceau)
        feu.color = yeux
        feu.alpha = if (age % 2.3f < .12f) 0 else a
        for (c in -1..1 step 2) canvas.drawCircle(penche + c * 1f, -4.8f, .5f, feu)
        feu.alpha = 255
        pinceau.alpha = 255
        trait.alpha = 255
        canvas.restore()
    }

    /** La motrice d'autrefois et sa remorque : du bois crème, un toit gris, une perche. */
    private fun motrice(canvas: Canvas, k: Int) {
        pave(canvas, -4.6f, -5f, 4.6f, 5f, bois)
        pave(canvas, -4f, -4.4f, 4f, 4.4f, creme)
        pave(canvas, -2.6f, -4.1f, 2.6f, 4.1f, toit)
        // Les planches du toit, et une marche à chaque bout.
        for (i in -1..1) pave(canvas, -2.6f, i * 2.4f - .2f, 2.6f, i * 2.4f + .2f, bois)
        pave(canvas, -1.8f, -5.6f, 1.8f, -5f, bois)
        pave(canvas, -1.8f, 5f, 1.8f, 5.6f, bois)
        if (k == 0) {
            trait.color = soufflet
            trait.strokeWidth = .9f * d
            canvas.drawLine(0f, 0f, 0f, 7.5f * d, trait)
            pinceau.color = soufflet
            canvas.drawCircle(0f, 0f, 1.1f * d, pinceau)
            feu.style = Paint.Style.FILL
            feu.color = Nuit.lampe
            feu.alpha = 70
            canvas.drawCircle(0f, -5.4f * d, 3.4f * d, feu)
            feu.alpha = 255
            canvas.drawCircle(0f, -5.4f * d, 1.1f * d, feu)
        }
    }

    /** La voiture [k] de la rame, vue d'en haut, l'avant vers le haut ; 0 est la tête. */
    private fun voiture(canvas: Canvas, k: Int) {
        val devant = k == 0
        val queue = k == VOITURES - 1
        caisse(canvas, 4.8f, 5f, devant, queue, bordDuTram)
        caisse(canvas, 4f, 4.4f, devant, queue, cabine)
        // Le filet rouge court le long du toit, jamais en travers.
        pave(canvas, -3.5f, -3.4f, -2.7f, 3.4f, rouge)
        pave(canvas, 2.7f, -3.4f, 3.5f, 3.4f, rouge)
        if (devant) pave(canvas, -2.4f, -3.7f, 2.4f, -2f, vitre)
        if (queue) pave(canvas, -2.4f, 2f, 2.4f, 3.7f, vitre)
        if (k == 1) {
            // Le pantographe, replié sur son toit.
            pave(canvas, -1.4f, -2.6f, 1.4f, -1.8f, soufflet)
            pave(canvas, -.4f, -2.6f, .4f, 2f, soufflet)
        }
        if (spectacle == Spectacle.NEIGE) {
            val u = (age / 1.2f).coerceAtMost(1f) * ((Spectacle.NEIGE.duree - age) / 1f).coerceIn(0f, 1f)
            pinceau.color = Color.WHITE
            pinceau.alpha = (245 * u).toInt()
            boite.set(-3.3f * d, -3.5f * d, 3.3f * d, 3.5f * d)
            canvas.drawRoundRect(boite, 2f * d, 2f * d, pinceau)
            for (c in -1..1 step 2) canvas.drawCircle(c * 3.1f * d, (k % 3 - 1) * 2f * d, 1.3f * d, pinceau)
            pinceau.alpha = 255
        }
        if (spectacle == Spectacle.REFLET) {
            // Le reflet court de la tête à la queue.
            val y = (age * 22f - k * 11f) - 5f
            if (y > -4.2f && y < 4.2f) {
                feu.style = Paint.Style.FILL
                feu.color = Color.WHITE
                feu.alpha = 235
                canvas.drawRect(-3.9f * d, (y - 1.4f).coerceAtLeast(-4.2f) * d, 3.9f * d, (y + 1.4f).coerceAtMost(4.2f) * d, feu)
                feu.alpha = 255
            }
        }
        if (spectacle == Spectacle.LUMIERES) {
            // Une guirlande court le long du toit.
            feu.style = Paint.Style.FILL
            for (c in -1..1 step 2) for (f in -1..1) {
                val allume = ((age * 5f).toInt() + k * 3 + f) % 3 == 0
                feu.color = guirlande[(k * 3 + f + 1 + (c + 1)) % guirlande.size]
                feu.alpha = if (allume) 90 else 0
                canvas.drawCircle(c * 4.4f * d, f * 3f * d, 3.4f * d, feu)
                feu.alpha = if (allume) 255 else 120
                canvas.drawCircle(c * 4.4f * d, f * 3f * d, 1.2f * d, feu)
            }
            feu.alpha = 255
        }
        if (devant && clignote) for (cote in -1..1 step 2) phare(canvas, cote * 1.8f * d)
        // Il roule jusqu'à minuit passé, toutes ses fenêtres allumées.
        if (!nuit) return
        feu.style = Paint.Style.FILL
        feu.color = Nuit.lampe
        feu.alpha = 60
        boite.set(-6f * d, -5.6f * d, 6f * d, 5.6f * d)
        canvas.drawRoundRect(boite, 3f * d, 3f * d, feu)
        feu.alpha = 235
        for (cote in -1..1 step 2) for (f in -1..1) {
            val cx = cote * 4.1f * d
            canvas.drawRect(cx - .6f * d, (f * 2.8f - 1f) * d, cx + .6f * d, (f * 2.8f + 1f) * d, feu)
        }
        feu.alpha = 255
        if (devant) for (cote in -1..1 step 2) phare(canvas, cote * 1.8f * d)
    }

    /** Une caisse du tram, ronde au seul bout qui termine la rame. */
    private fun caisse(canvas: Canvas, large: Float, long: Float, tete: Boolean, queue: Boolean, couleur: Int) {
        pinceau.color = couleur
        boite.set(-large * d, -long * d, large * d, long * d)
        canvas.drawRoundRect(boite, 2.6f * d, 2.6f * d, pinceau)
        if (!tete) {
            boite.set(-large * d, -long * d, large * d, 0f)
            canvas.drawRoundRect(boite, .6f * d, .6f * d, pinceau)
        }
        if (!queue) {
            boite.set(-large * d, 0f, large * d, long * d)
            canvas.drawRoundRect(boite, .6f * d, .6f * d, pinceau)
        }
    }

    private fun pave(canvas: Canvas, g: Float, h: Float, dr: Float, b: Float, couleur: Int) {
        pinceau.color = couleur
        canvas.drawRect(g * d, h * d, dr * d, b * d, pinceau)
    }

    private fun phare(canvas: Canvas, x: Float) {
        val y = -4.4f * d
        feu.color = Nuit.lampe
        feu.alpha = 54
        canvas.drawCircle(x, y, 3.2f * d, feu)
        feu.alpha = 255
        canvas.drawCircle(x, y, (if (clignote) 1.3f else .7f) * d, feu)
    }

    companion object {
        /** Ce qu'il parcourt en une seconde (dp), et ce qu'il reste au dehors ou à l'arrêt (s). */
        const val ALLURE = 24f
        private const val MANETTE = 130f
        private const val ABSENCE = 3f
        private const val ARRET = 2f

        /** La pente qui lui fait faire demi-tour : une quinzaine de degrés ([Vent.cible]). */
        const val DEMI_TOUR = .56f

        /** Il part déjà engagé sur la voie : animations coupées, il resterait sinon hors de l'écran. */
        private const val DEPART = .28f

        /** La rame, en dp : elle tient tout entière hors de l'écran. */
        private const val VOITURES = 4
        private const val VOITURE = 10f
        private const val PAS_DES_VOITURES = 11f
        private const val DEMI_RAME = ((VOITURES - 1) * PAS_DES_VOITURES + VOITURE) / 2f
    }
}
