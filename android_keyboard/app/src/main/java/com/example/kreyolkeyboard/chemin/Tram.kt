package com.example.kreyolkeyboard.chemin

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.abs
import kotlin.math.atan2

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

    private var nuit = false
    private var clignote = false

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
        val forte = abs(pente) > DEMI_TOUR
        if (absence > 0f) {
            absence -= dt
            if (absence > 0f) return
            // Tant que la voie penche, rien ne la remonte : la rame suivante
            // arrive par l'autre bord. À plat, celle-ci revient sur ses pas.
            if (forte && pente * sens > 0f) place = if (sens > 0f) 0f else 1f else sens = -sens
            tete = sens
            vitesse = sens * ALLURE
        } else if (forte && pente * sens < 0f) sens = -sens

        val voulue = if (arret > 0f) 0f else sens * ALLURE * (1f + .6f * pente * sens)
        val pas = (if (arret > 0f) 2f else 1f) * ALLURE * dt
        vitesse += (voulue - vitesse).coerceIn(-pas, pas)
        if (vitesse * sens > 0f) tete = sens
        place += vitesse * d * dt / (longueur - 2f * DEMI_RAME * d)
        if (place < 0f && vitesse < 0f || place > 1f && vitesse > 0f) {
            place = place.coerceIn(0f, 1f)
            sens = if (place > .5f) 1f else -1f
            absence = ABSENCE
        }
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

        // Les soufflets d'abord : ils passent sous les caisses.
        trait.color = soufflet
        trait.strokeWidth = 5f * d
        rails.lire(milieu - demi + VOITURE / 2f * d, 0f, point)
        var x = point[0]
        var y = point[1]
        for (k in 1 until VOITURES) {
            rails.lire(milieu - demi + VOITURE / 2f * d + k * PAS_DES_VOITURES * d, 0f, point)
            canvas.drawLine(x, y, point[0], point[1], trait)
            x = point[0]
            y = point[1]
        }
        for (k in 0 until VOITURES) {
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
            voiture(canvas, k)
            canvas.restore()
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
