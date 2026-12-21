package com.example.kreyolkeyboard.chemin

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Le chemin dessiné : une route en pointillés qui serpente de bas en haut,
 * un rond par niveau, une bande de couleur et un panneau par monde.
 *
 * Tout se lit dans [etat] : la vue ne touche pas aux préférences. Le premier
 * niveau est en bas, comme une route qu'on monte ; le fragment fait défiler
 * jusqu'au niveau en cours.
 */
class VueChemin(context: Context) : View(context) {

    /** Ce que la vue affiche, préparé par le fragment. */
    class Etat(
        val etoiles: IntArray,
        val ouverts: BooleanArray,
        val actuel: Int,
        val selection: Int,
        /** Le panneau de chaque monde, déjà rédigé (« GUTTLAND · ★ 9 / 18 »). */
        val panneaux: List<String>,
        val pourSouffler: String
    )

    var etat: Etat? = null
        set(valeur) { field = valeur; invalidate() }

    /** Appelé avec le numéro du niveau touché. */
    var surNiveau: ((Int) -> Unit)? = null

    private val d = resources.displayMetrics.density
    private val sp = resources.displayMetrics.scaledDensity
    private val pas = 118f * d
    private val margeHaut = 72f * d
    private val margeBas = 64f * d
    private val rayon = 24f * d

    private val niveaux = Chemin.NIVEAUX

    private val fond = Paint(Paint.ANTI_ALIAS_FLAG)
    private val point = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rond = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val texte = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val etiquette = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
        textSize = 12f * sp
        letterSpacing = 0.06f
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val largeur = MeasureSpec.getSize(widthMeasureSpec)
        val hauteur = (margeHaut + margeBas + (niveaux.size - 1) * pas).toInt()
        setMeasuredDimension(largeur, hauteur)
    }

    /** Le centre du niveau d'indice [i] (0 pour le premier, tout en bas). */
    fun centreY(i: Int): Float = height - margeBas - i * pas
    fun centreX(i: Int): Float = width / 2f + width * 0.27f * sin(i * 1.05f)

    override fun onDraw(canvas: Canvas) {
        val e = etat ?: return
        dessinerMondes(canvas, e)
        dessinerRoute(canvas, e)
        niveaux.indices.forEach { dessinerNiveau(canvas, e, it) }
        dessinerPanneaux(canvas, e)
    }

    /** Une bande par monde, du bas de son premier niveau au haut de son dernier. */
    private fun dessinerMondes(canvas: Canvas, e: Etat) {
        Chemin.Monde.values().forEach { monde ->
            val premier = monde.ordinal * Chemin.PAR_MONDE
            val bas = if (monde.ordinal == 0) height.toFloat() else centreY(premier) + pas / 2
            val haut = if (monde.ordinal == Chemin.Monde.values().size - 1) 0f
                else centreY(premier + Chemin.PAR_MONDE - 1) - pas / 2
            fond.shader = LinearGradient(0f, haut, 0f, bas,
                monde.couleurHaut.toInt(), monde.couleurBas.toInt(), Shader.TileMode.CLAMP)
            canvas.drawRect(0f, haut, width.toFloat(), bas, fond)
        }
        fond.shader = null
    }

    /** Les pointillés d'un niveau au suivant, plus foncés là où l'on est déjà passé. */
    private fun dessinerRoute(canvas: Canvas, e: Etat) {
        val chemin = Path()
        val mesure = PathMeasure()
        val pos = FloatArray(2)
        for (i in 0 until niveaux.size - 1) {
            val x0 = centreX(i); val y0 = centreY(i)
            val x1 = centreX(i + 1); val y1 = centreY(i + 1)
            chemin.reset()
            chemin.moveTo(x0, y0)
            chemin.cubicTo(x0, (y0 + y1) / 2, x1, (y0 + y1) / 2, x1, y1)
            mesure.setPath(chemin, false)
            point.color = if (e.etoiles[i] > 0) Color.parseColor("#A1887F") else Color.parseColor("#D7CCC8")
            var s = rayon + 8f * d
            // La route arrive par en dessous : elle s'arrête avant les étoiles du niveau.
            val fin = mesure.length - rayon - (if (e.etoiles[i + 1] > 0 && e.ouverts[i + 1]) 30f else 6f) * d
            while (s < fin) {
                mesure.getPosTan(s, pos, null)
                canvas.drawCircle(pos[0], pos[1], 4.5f * d, point)
                s += 14f * d
            }
        }
    }

    private fun dessinerNiveau(canvas: Canvas, e: Etat, i: Int) {
        val niveau = niveaux[i]
        val x = centreX(i); val y = centreY(i)
        val ouvert = e.ouverts[i]
        val etoiles = e.etoiles[i]
        val actuel = niveau.numero == e.actuel && ouvert
        val r = if (actuel) rayon * 1.18f else rayon

        if (niveau.numero == e.selection) {
            rond.color = Color.parseColor("#55FFB74D")
            canvas.drawCircle(x, y, r + 10f * d, rond)
        }

        // Le rond : gris fermé, blanc cerclé d'orange pour le niveau où l'on
        // en est, plein une fois gagné (vert tendre pour souffler).
        rond.color = when {
            !ouvert -> Color.parseColor("#BDBDBD")
            actuel -> Color.WHITE
            niveau.pourSouffler -> Color.parseColor("#7CB342")
            else -> Color.parseColor("#00695C")
        }
        canvas.drawCircle(x, y, r, rond)
        trait.strokeWidth = (if (actuel) 4f else 3f) * d
        trait.color = when {
            actuel -> Color.parseColor("#E65100")
            !ouvert -> Color.parseColor("#9E9E9E")
            else -> Color.parseColor("#1B5E20")
        }
        trait.alpha = if (actuel || !ouvert) 255 else 90
        canvas.drawCircle(x, y, r, trait)
        trait.alpha = 255

        texte.textSize = (if (actuel) 20f else 17f) * sp
        texte.color = when {
            actuel -> Color.parseColor("#E65100")
            else -> Color.WHITE
        }
        val libelle = if (ouvert) niveau.numero.toString() else "🔒"
        canvas.drawText(libelle, x, y - (texte.descent() + texte.ascent()) / 2, texte)

        if (ouvert && etoiles > 0) {
            texte.textSize = 13f * sp
            val plein = "★".repeat(etoiles)
            val vide = "☆".repeat(Chemin.etoilesMax - etoiles)
            val largeur = texte.measureText(plein + vide)
            val gauche = x - largeur / 2
            val base = y + r + 16f * d
            texte.textAlign = Paint.Align.LEFT
            texte.color = Color.parseColor("#FFB300")
            canvas.drawText(plein, gauche, base, texte)
            texte.color = Color.parseColor("#BDBDBD")
            canvas.drawText(vide, gauche + texte.measureText(plein), base, texte)
            texte.textAlign = Paint.Align.CENTER
        }

        if (niveau.pourSouffler && ouvert) {
            // L'étiquette du côté où il y a de la place.
            val aDroite = x < width / 2f
            etiquette.textSize = 12f * sp
            val l = etiquette.measureText(e.pourSouffler) + 18f * d
            val cx = if (aDroite) x + r + 10f * d + l / 2 else x - r - 10f * d - l / 2
            val boite = RectF(cx - l / 2, y - 13f * d, cx + l / 2, y + 13f * d)
            rond.color = Color.parseColor("#E8F5E9")
            canvas.drawRoundRect(boite, 13f * d, 13f * d, rond)
            etiquette.color = Color.parseColor("#33691E")
            canvas.drawText(e.pourSouffler, cx, y - (etiquette.descent() + etiquette.ascent()) / 2, etiquette)
        }
    }

    /** Le panneau de chaque monde, posé sur la route juste avant son premier niveau. */
    private fun dessinerPanneaux(canvas: Canvas, e: Etat) {
        Chemin.Monde.values().forEach { monde ->
            val premier = monde.ordinal * Chemin.PAR_MONDE
            val y = if (monde.ordinal == 0) height - margeBas / 2 + 6f * d else centreY(premier) + pas / 2
            val ouvert = e.ouverts[premier]
            val texteP = e.panneaux[monde.ordinal]
            etiquette.textSize = 12f * sp
            val l = etiquette.measureText(texteP) + 28f * d
            val boite = RectF(width / 2f - l / 2, y - 14f * d, width / 2f + l / 2, y + 14f * d)
            rond.color = if (ouvert) Color.parseColor("#5D4037") else Color.parseColor("#9E9E9E")
            canvas.drawRoundRect(boite, 6f * d, 6f * d, rond)
            etiquette.color = Color.WHITE
            canvas.drawText(texteP, width / 2f, y - (etiquette.descent() + etiquette.ascent()) / 2, etiquette)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> return true
            MotionEvent.ACTION_UP -> {
                val touche = niveaux.indices.minByOrNull {
                    hypot(event.x - centreX(it), event.y - centreY(it))
                } ?: return false
                if (hypot(event.x - centreX(touche), event.y - centreY(touche)) <= rayon * 1.6f) {
                    surNiveau?.invoke(niveaux[touche].numero)
                    performClick()
                    return true
                }
            }
        }
        return false
    }

    override fun performClick(): Boolean = super.performClick()
}
