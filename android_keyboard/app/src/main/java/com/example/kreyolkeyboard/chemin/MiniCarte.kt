package com.example.kreyolkeyboard.chemin

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import com.example.kreyolkeyboard.Matiere
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.carnet.Pochette
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * « Tout le voyage » : la route entière, du premier niveau à la Gëlle Fra, en
 * une bande au bord droit de la carte.
 *
 * La carte est douze fois plus haute que large, et réduite en entier elle
 * ferait un ruban illisible : la bande ne garde que le tracé, en rouge ce qui
 * est fait, en gris ce qui reste. Le rouge est aussi deux fois plus épais, pour
 * que la couleur ne soit pas seule à le dire.
 *
 * **Discrète au repos** (propriétaire, 2026-12-28) : un trait fin, qui se
 * déplie dès que la carte défile ou qu'on le touche, et se replie ensuite. Sa
 * zone tactile suit : étroite au repos, parce que la carte a, elle aussi, de
 * quoi être touchée tout près de ce bord.
 *
 * La vue ne lit rien dans les préférences et ne montre que la route : ce que la
 * carte ne signale pas n'a pas à paraître ici.
 */
@SuppressLint("ViewConstructor")
internal class MiniCarte(context: Context, private val carte: VueChemin) : View(context) {

    /** Demande de défilement : la hauteur de carte à centrer, en glissant ou non. */
    var surAller: ((y: Float, glisser: Boolean) -> Unit)? = null

    /** Le point rouge est touché : retour à l'étape en cours. */
    var surIci: (() -> Unit)? = null

    /** La région sous le doigt et sa hauteur dans la bande ; `null` au lever. */
    var surRegion: ((nom: String?, y: Float) -> Unit)? = null

    var nuit = false
        set(valeur) { if (field != valeur) { field = valeur; invalidate() } }

    /** Les animations du système sont-elles coupées ? */
    var reduites = Pochette.animationsReduites(context)

    /** Où finit le rouge, en niveaux : 15,5 est à mi-chemin du 16 au 17. */
    internal var fait = 0f
        private set

    /** 0 replié, 1 déplié. */
    internal var ouverture = 0f
        private set

    private val d = resources.displayMetrics.density
    private val dernier = Chemin.NIVEAUX.size - 1

    private var vueHaut = 0f
    private var vueBas = 0f

    private var pli: ValueAnimator? = null
    private var pliVers = 0f
    private var avance: ValueAnimator? = null
    private var avanceVers = 0f
    private var tenue = false
    private val replier = Runnable { if (!tenue) deplier(false) }

    private val aplat = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    // La route est relevée une fois par taille ; seul le dépliage la retrace.
    private val points = 141
    private val ecarts = FloatArray(points)
    private val hauteurs = FloatArray(points)
    private var releveePour = -1L
    private val route = Path()
    private var traceePour = -1f
    private val drapeau = Path()

    init {
        isFocusable = true
        isClickable = true
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
    }

    // ---- La géométrie : de la carte à la bande, et retour.

    private val yArrivee get() = 34f * d
    private val yDepart get() = height - 18f * d
    private val carteHaut get() = carte.centreY(dernier)
    private val carteBas get() = carte.centreY(0)

    /** La hauteur dans la bande de la hauteur [y] de la carte. */
    internal fun versBande(y: Float): Float =
        yArrivee + ((y - carteHaut) / (carteBas - carteHaut)).coerceIn(0f, 1f) * (yDepart - yArrivee)

    /** La hauteur sur la carte de la hauteur [y] de la bande. */
    internal fun versCarte(y: Float): Float =
        carteHaut + ((y - yArrivee) / (yDepart - yArrivee)).coerceIn(0f, 1f) * (carteBas - carteHaut)

    private fun yDuRang(rang: Float) = versBande(carteBas - rang * carte.hauteurDuPas)

    private val largeurBande get() = (12f + 24f * ouverture) * d
    private val droite get() = width - 8f * d
    private val axe get() = droite - largeurBande / 2f

    /** La zone tactile, comptée depuis le bord : 24 dp au repos, 56 dépliée. */
    private val portee get() = (if (pliVers > 0f) 56f else 24f) * d

    // ---- Ce que l'écran lui dit.

    /** Le niveau en cours, de 1 à 36. */
    fun poserEtape(numero: Int) {
        val vers = (numero - 1f).coerceIn(0f, dernier.toFloat())
        // L'écran se met à jour pendant que le rouge avance : il y va déjà.
        if (avance?.isRunning == true && avanceVers == vers) return
        avance?.cancel()
        fait = vers
        majDescription()
        invalidate()
    }

    /** Le niveau [numero] vient d'être franchi : le rouge avance jusqu'au suivant. */
    fun avancerDepuis(numero: Int) {
        val vers = numero.coerceAtMost(dernier).toFloat()
        val de = numero - 1f
        if (reduites || de >= vers) { fait = vers; montrer(); invalidate(); return }
        avance?.cancel()
        fait = de
        avanceVers = vers
        montrer(1_500L + REPOS)
        avance = ValueAnimator.ofFloat(de, vers).apply {
            duration = 1_500L
            addUpdateListener { fait = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    /** La partie de la carte que l'on voit, entre [haut] et [bas]. */
    fun montrerFenetre(haut: Float, bas: Float) {
        if (haut == vueHaut && bas == vueBas) return
        val defile = haut != vueHaut
        vueHaut = haut
        vueBas = bas
        majDescription()
        if (defile) montrer()
        invalidate()
    }

    /** Déplie la bande, et la replie [ms] après le dernier appel. */
    private fun montrer(ms: Long = REPOS) {
        deplier(true)
        removeCallbacks(replier)
        postDelayed(replier, ms)
    }

    private fun deplier(oui: Boolean) {
        val vers = if (oui) 1f else 0f
        if (pliVers == vers) return
        pliVers = vers
        pli?.cancel()
        if (reduites) { ouverture = vers; invalidate(); return }
        pli = ValueAnimator.ofFloat(ouverture, vers).apply {
            duration = 220L
            addUpdateListener { ouverture = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        removeCallbacks(replier)
        pli?.cancel()
        avance?.cancel()
    }

    // ---- Le dessin.

    private fun relever() {
        val cle = (carte.height.toLong() shl 32) or (carte.width.toLong() shl 16) xor height.toLong()
        if (cle == releveePour) return
        releveePour = cle
        traceePour = -1f
        // La route ondule de ±0,24 largeur de carte : rapportée à ±1.
        val demi = carte.width * 0.24f
        for (i in 0 until points) {
            val y = carteBas + (carteHaut - carteBas) * i / (points - 1)
            ecarts[i] = ((carte.xDuChemin(y) - carte.width / 2f) / demi).coerceIn(-1f, 1f)
            hauteurs[i] = versBande(y)
        }
    }

    private fun xDuRang(rang: Float): Float {
        val i = (rang / dernier * (points - 1)).coerceIn(0f, points - 1f)
        val k = i.toInt().coerceAtMost(points - 2)
        return axe + (ecarts[k] + (ecarts[k + 1] - ecarts[k]) * (i - k)) * 10f * d * ouverture
    }

    override fun onDraw(canvas: Canvas) {
        if (carte.height == 0 || height == 0) return
        relever()
        if (traceePour != ouverture) {
            traceePour = ouverture
            route.rewind()
            for (i in 0 until points) {
                val x = axe + ecarts[i] * 10f * d * ouverture
                if (i == 0) route.moveTo(x, hauteurs[i]) else route.lineTo(x, hauteurs[i])
            }
        }
        val o = ouverture
        val gauche = droite - largeurBande
        val encre = if (nuit) Nuit.encre else encreDuJour
        val gris = if (nuit) grisDeNuit else grisDuJour

        val rayon = (6f + 8f * o) * d
        aplat.color = if (nuit) Nuit.papier else papierDuJour
        aplat.alpha = (204 + 36 * o).toInt()
        canvas.drawRoundRect(gauche, d, droite, height - d, rayon, rayon, aplat)
        trait.color = if (nuit) bordDeNuit else bordDuJour
        trait.strokeWidth = d
        canvas.drawRoundRect(gauche, d, droite, height - d, rayon, rayon, trait)

        // Un petit trait de chaque côté, là où l'on change de région.
        if (o > 0f) {
            trait.color = gris
            trait.alpha = (255 * o).toInt()
            trait.strokeWidth = 1.5f * d
            for (r in 1 until Chemin.Monde.values().size) {
                val y = yDuRang(r * Chemin.PAR_MONDE - 0.5f)
                canvas.drawLine(gauche + 3f * d, y, gauche + (3f + 7f * o) * d, y, trait)
                canvas.drawLine(droite - (3f + 7f * o) * d, y, droite - 3f * d, y, trait)
            }
            trait.alpha = 255
        }

        // Le même tracé deux fois, coupé à la hauteur du point.
        val yIci = yDuRang(fait)
        canvas.save()
        canvas.clipRect(0f, 0f, width.toFloat(), yIci)
        trait.color = gris
        trait.strokeWidth = 2f * d
        canvas.drawPath(route, trait)
        canvas.restore()
        canvas.save()
        canvas.clipRect(0f, yIci, width.toFloat(), height.toFloat())
        trait.color = rouge
        trait.strokeWidth = 4f * d
        canvas.drawPath(route, trait)
        canvas.restore()

        // Le drapeau de la Gëlle Fra.
        val xf = xDuRang(dernier.toFloat())
        val yf = yDuRang(dernier.toFloat())
        trait.color = encre
        trait.strokeWidth = 2f * d
        canvas.drawLine(xf, yf, xf, yf - 19f * d, trait)
        val toile = (5f + 7f * o) * d
        drapeau.rewind()
        drapeau.moveTo(xf, yf - 20f * d)
        drapeau.lineTo(xf + toile, yf - 15.5f * d)
        drapeau.lineTo(xf, yf - 11f * d)
        drapeau.close()
        aplat.color = rouge
        canvas.drawPath(drapeau, aplat)

        // Le cadre de ce qu'on voit.
        if (o > 0f && vueBas > vueHaut) {
            val y0 = versBande(vueHaut).coerceAtMost(yDepart - 6f * d)
            val y1 = versBande(vueBas).coerceAtLeast(y0 + 12f * d)
            val r = 6f * d
            aplat.color = encre
            aplat.alpha = (26 * o).toInt()
            canvas.drawRoundRect(gauche - 2f * d, y0, droite + 2f * d, y1, r, r, aplat)
            trait.color = encre
            trait.alpha = (255 * o).toInt()
            canvas.drawRoundRect(gauche - 2f * d, y0, droite + 2f * d, y1, r, r, trait)
            trait.alpha = 255
        }

        // Vous êtes ici.
        val xi = xDuRang(fait)
        aplat.color = Color.WHITE
        canvas.drawCircle(xi, yIci, (5.5f + 2f * o) * d, aplat)
        aplat.color = rouge
        canvas.drawCircle(xi, yIci, (3.5f + 2f * o) * d, aplat)
    }

    // ---- Le doigt.

    private var yPose = 0f
    private var glisse = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (event.x < width - portee) return false
                // L'onglet se balaie de côté : le doigt posé ici est à la bande.
                parent?.requestDisallowInterceptTouchEvent(true)
                tenue = true
                glisse = false
                yPose = event.y
                montrer()
            }
            MotionEvent.ACTION_MOVE -> {
                if (!glisse && abs(event.y - yPose) < 6f * d) return true
                glisse = true
                val y = versCarte(event.y)
                surRegion?.invoke(
                    Chemin.NIVEAUX[rangDe(y)].monde.nom, event.y.coerceIn(yArrivee, yDepart)
                )
                surAller?.invoke(y, false)
            }
            MotionEvent.ACTION_UP -> {
                val bref = !glisse
                lacher()
                if (bref) {
                    if (abs(event.y - yDuRang(fait)) < 13f * d) surIci?.invoke()
                    else surAller?.invoke(versCarte(event.y), true)
                }
            }
            MotionEvent.ACTION_CANCEL -> lacher()
        }
        return true
    }

    private fun lacher() {
        tenue = false
        surRegion?.invoke(null, 0f)
        montrer()
    }

    /** Le rang du niveau le plus proche de la hauteur [y] de la carte. */
    private fun rangDe(y: Float): Int =
        ((carteBas - y) / carte.hauteurDuPas).roundToInt().coerceIn(0, dernier)

    // ---- Pour qui se la fait lire : l'endroit vu, et une région par geste.

    /**
     * L'étape en cours si elle est à l'écran, où elle se tient plus bas que le
     * milieu ; sinon celle du milieu.
     */
    private fun rangVu(): Int {
        val ici = fait.roundToInt()
        return if (carte.centreY(ici) in vueHaut..vueBas) ici else rangDe((vueHaut + vueBas) / 2f)
    }

    private fun majDescription() {
        if (carte.height == 0) return
        val niveau = Chemin.NIVEAUX[rangVu()]
        val texte = context.getString(R.string.chemin_mini) + ". " +
            context.getString(R.string.chemin_etape_region, niveau.numero, niveau.monde.nom)
        if (texte != contentDescription?.toString()) contentDescription = texte
    }

    /** Toucher deux fois : retour à l'étape en cours. */
    override fun performClick(): Boolean {
        super.performClick()
        surIci?.invoke()
        return true
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.className = "android.widget.SeekBar"
        info.isScrollable = true
        info.addAction(AccessibilityNodeInfo.AccessibilityAction(
            AccessibilityNodeInfo.ACTION_CLICK, context.getString(R.string.chemin_mini_ici)
        ))
        val region = rangVu() / Chemin.PAR_MONDE
        if (region < Chemin.Monde.values().size - 1)
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD)
        if (region > 0) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD)
    }

    override fun performAccessibilityAction(action: Int, arguments: Bundle?): Boolean {
        val sens = when (action) {
            AccessibilityNodeInfo.ACTION_SCROLL_FORWARD -> 1
            AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD -> -1
            else -> return super.performAccessibilityAction(action, arguments)
        }
        val region = rangVu() / Chemin.PAR_MONDE + sens
        if (region !in Chemin.Monde.values().indices) return false
        // Le troisième niveau : la région tient alors l'écran.
        surAller?.invoke(carte.centreY(region * Chemin.PAR_MONDE + 2), false)
        return true
    }

    private companion object {
        /** Le temps qu'elle reste dépliée une fois la carte arrêtée. */
        const val REPOS = 1_500L

        val rouge = Color.parseColor("#ED2939")
        val papierDuJour = Matiere.couleur(Matiere.PAPIER)
        val encreDuJour = Matiere.couleur(Matiere.ENCRE)
        /** Ce qui reste à faire : 3,45:1 sur le papier du jour, 5,44:1 la nuit. */
        val grisDuJour = Color.parseColor("#8D8577")
        val grisDeNuit = Color.parseColor("#8FA0AE")
        val bordDuJour = Color.parseColor("#C9A273")
        val bordDeNuit = Color.parseColor("#4B5D6C")
    }
}
