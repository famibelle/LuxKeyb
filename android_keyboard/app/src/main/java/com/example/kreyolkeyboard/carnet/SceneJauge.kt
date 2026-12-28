package com.example.kreyolkeyboard.carnet

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.recompense.PetitTube
import java.util.Random
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * La jauge pleine : un grand tube de verre se remplit, tremble, son sommet
 * éclate et la carte gagnée en sort, face cachée. Le [Booster] prend la suite
 * et la retourne avec la cérémonie de sa rareté.
 *
 * Jouée une fois, juste avant la carte que la jauge devait. Elle se passe d'un
 * toucher ([passer]). Animations coupées, elle se pose tout de suite sur sa
 * dernière image, la carte sortie et la phrase dessous, et attend ce toucher.
 *
 * Aucun clignotement : une seule lueur, qui monte puis redescend.
 */
class SceneJauge(
    context: Context,
    jeu: JeuCarte,
    private val rarete: Rarete,
    private val surFin: () -> Unit
) : FrameLayout(context) {

    private val tres = rarete == Rarete.TRES_RARE
    private val d = resources.displayMetrics.density

    /** Une très rare tremble plus longtemps. */
    private val eclatement = REMPLIR + if (tres) 1200L else 800L
    private val depart = eclatement + LIRE
    internal val duree = depart + SORTIR
    internal val instantEclat get() = eclatement

    private val rayons = RayonsRarete(context, rarete)
    private val tube = Tube(context)
    private val dos = DosDeCarte(context, jeu, rarete).apply { visibility = INVISIBLE }
    private val grand = texte(22f)
    private val petit = texte(16f)

    private var temps = 0L
    private var lecture: ValueAnimator? = null
    private var finie = false
    private var tremblements = 0
    private var eclatee = false

    init {
        val plein = { LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT) }
        addView(rayons, plein())
        addView(tube, plein())
        addView(dos, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, Gravity.CENTER))
        addView(grand, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        addView(petit, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        petit.text = context.getString(if (tres) R.string.jauge_gagne_tres_rare else R.string.jauge_gagne_rare)
        // Lue d'une traite par le lecteur d'écran, à l'éclatement.
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
    }

    private fun texte(taille: Float) = TextView(context).apply {
        textSize = taille
        gravity = Gravity.CENTER
        setTypeface(null, Typeface.BOLD)
        setTextColor(Color.WHITE)
        setPadding((16 * d).toInt(), 0, (16 * d).toInt(), 0)
        if (android.os.Build.VERSION.SDK_INT >= 23) breakStrategy = android.text.Layout.BREAK_STRATEGY_BALANCED
    }

    fun jouer(animations: Boolean) {
        if (!animations) {
            eclatee = true
            annoncer()
            poser(depart)
            return
        }
        lecture = ValueAnimator.ofInt(0, duree.toInt()).apply {
            duration = duree
            interpolator = LinearInterpolator()
            addUpdateListener {
                poser((it.animatedValue as Int).toLong())
                accompagner()
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) = passer()
            })
            start()
        }
    }

    /** La fin, d'elle-même ou d'un toucher : la carte passe au [Booster]. Une seule fois. */
    fun passer() {
        if (finie) return
        finie = true
        lecture?.cancel()
        surFin()
    }

    override fun onDetachedFromWindow() {
        // La page a quitté la scène : personne n'attend plus la suite.
        finie = true
        lecture?.cancel()
        super.onDetachedFromWindow()
    }

    private fun annoncer() = announceForAccessibility(context.getString(R.string.jauge_pleine) + " " + petit.text)

    /** Le téléphone tremble avec le tube, puis sonne à l'éclatement, comme aux grands moments. */
    private fun accompagner() {
        if (temps in REMPLIR until eclatement) {
            val rang = ((temps - REMPLIR) / 200).toInt() + 1
            if (rang > tremblements) {
                tremblements = rang
                com.example.kreyolkeyboard.KeyFeedback.onRevelation(this, (0.12f + 0.07f * rang).coerceAtMost(0.5f))
            }
        } else if (temps >= eclatement && !eclatee) {
            eclatee = true
            Sensations.jouer(this, Sensations.Geste.GRAND_MOMENT)
            annoncer()
        }
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)
        poser(temps)
    }

    /** L'échelle du dessin : un cadre de 720 × [CADRE], et deux ou trois lignes de texte dessous. */
    private fun echelle() = minOf(width / 720f, (height - 104 * d) / CADRE).coerceAtLeast(0.05f)
    private fun hautDuCadre() = ((height - 104 * d - CADRE * echelle()) / 2).coerceAtLeast(0f)

    /** Pose la scène à l'instant [ms]. Tout s'en déduit : les tests la photographient ainsi. */
    internal fun poser(ms: Long) {
        temps = ms.coerceIn(0, duree)
        if (width == 0) return
        val e = echelle()
        val haut = hautDuCadre()
        val depuis = temps - eclatement
        val fin = ((temps - depart).toFloat() / SORTIR).coerceIn(0f, 1f)

        tube.alpha = 1f - fin
        tube.invalidate()
        // Plus larges que la scène : leur bord ne se voit pas derrière la phrase.
        rayons.scaleX = 1.5f
        rayons.scaleY = 1.5f
        rayons.translationY = haut + SORTIE_CARTE * e - height / 2f
        rayons.avancement = if (depuis <= 0) 0f else (depuis / 4200f).coerceAtMost(0.45f)
        rayons.alpha = 1f - fin

        // Les textes, sous le socle.
        grand.text = when {
            depuis >= 0 -> context.getString(R.string.jauge_pleine)
            temps >= REMPLIR -> context.getString(R.string.jauge_va_eclater)
            else -> ""
        }
        petit.visibility = if (depuis >= 0) VISIBLE else INVISIBLE
        grand.translationY = haut + CADRE * e + 6 * d
        petit.translationY = grand.translationY + grand.height + 4 * d
        grand.alpha = 1f - fin
        petit.alpha = 1f - fin

        // La carte jaillit du tube, puis prend sa place (une très rare s'envole).
        dos.visibility = if (depuis >= 0) VISIBLE else INVISIBLE
        if (depuis >= 0 && dos.height > 0) {
            val u = (depuis / 450f).coerceIn(0f, 1f)
            val jaillit = 1f - (1f - u) * (1f - u) * (1f - u)
            val petite = HAUTEUR_CARTE * e / dos.height
            val dehors = haut + (BRISURE + (SORTIE_CARTE - BRISURE) * jaillit) * e - height / 2f
            dos.scaleX = petite * (0.25f + 0.75f * jaillit)
            dos.rotation = -7f * jaillit * (1f - fin)
            dos.translationY = dehors
            if (tres) dos.translationY = dehors - fin * fin * height
            else {
                dos.scaleX += (1f - dos.scaleX) * fin
                dos.translationY = dehors * (1f - fin)
            }
            dos.scaleY = dos.scaleX
        }
    }

    /** Un éclat de verre : sa course, sa taille, sa couleur. */
    private class Eclat(val vx: Float, val vy: Float, val taille: Float, val tour: Float, val teinte: Int)

    private inner class Tube(context: Context) : View(context) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private val chemin = Path()
        private val dedans = Path()
        private val clair = ColorUtils.blendARGB(rarete.couleur, Color.WHITE, .5f)
        private val metal = if (tres) PetitTube.OR else PetitTube.ARGENT
        private val bulles = Random(3).let { h -> List(16) { Triple(-28 + h.nextFloat() * 56, h.nextFloat(), 3 + h.nextFloat() * 5) } }
        private val eclats = Random(11).let { h ->
            List(46) {
                val a = -PI / 2 + (h.nextFloat() - .5) * 2.7
                val v = 260 + h.nextFloat() * 620
                Eclat((cos(a) * v).toFloat(), (sin(a) * v).toFloat(), 7 + h.nextFloat() * 17, h.nextFloat() * 720 - 360,
                    when (it % 3) { 0 -> Color.WHITE; 1 -> clair; else -> metal[1] })
            }
        }

        private fun lueur(c: Canvas, x: Float, y: Float, r: Float, force: Int) {
            p.shader = RadialGradient(x, y, r, ColorUtils.setAlphaComponent(clair, force), ColorUtils.setAlphaComponent(clair, 0), Shader.TileMode.CLAMP)
            p.color = Color.WHITE
            c.drawCircle(x, y, r, p)
            p.shader = null
        }

        private fun bague(c: Canvas, y: Float, demi: Float, h: Float) {
            p.shader = LinearGradient(AXE - demi, 0f, AXE + demi, 0f, metal, floatArrayOf(0f, .35f, 1f), Shader.TileMode.CLAMP)
            p.color = Color.WHITE
            c.drawRoundRect(AXE - demi, y, AXE + demi, y + h, 9f, 9f, p)
            p.shader = null
        }

        override fun onDraw(canvas: Canvas) {
            val e = echelle()
            canvas.save()
            canvas.translate((width - 720 * e) / 2, hautDuCadre())
            canvas.scale(e, e)
            val u = (temps.toFloat() / REMPLIR).coerceIn(0f, 1f)
            val rempli = 1f - (1f - u) * (1f - u)
            val casse = temps >= eclatement
            // Il tremble de plus en plus fort, puis plus du tout.
            val peur = if (casse || temps < REMPLIR) 0f else (temps - REMPLIR).toFloat() / (eclatement - REMPLIR)
            canvas.translate(sin(temps * 0.085f) * 11f * peur, 0f)

            val haut = if (casse) BRISURE else HAUT
            val y = BAS - (BAS - HAUT) * rempli
            if (!casse) lueur(canvas, AXE, if (peur > 0f) BOULE else y, 180f + 150f * peur, (60 * rempli + 130 * peur).toInt())

            // Le verre et ce qu'il contient.
            p.color = 0x2EFFFFFF
            canvas.drawRoundRect(AXE - L, haut, AXE + L, BAS, 30f, 30f, p)
            canvas.save()
            dedans.rewind()
            dedans.addRoundRect(AXE - L + 7, haut + 6, AXE + L - 7, BAS - 7, 26f, 26f, Path.Direction.CW)
            canvas.clipPath(dedans)
            p.shader = LinearGradient(0f, BAS, 0f, HAUT, rarete.couleur, clair, Shader.TileMode.CLAMP)
            p.color = Color.WHITE
            canvas.drawRect(AXE - L, y, AXE + L, BAS, p)
            p.shader = null
            if (rempli in .01f..0.99f) {
                p.color = ColorUtils.blendARGB(clair, Color.WHITE, .6f)
                canvas.drawOval(AXE - L, y - 9, AXE + L, y + 9, p)
            }
            p.color = 0x70FFFFFF
            for ((dx, part, r) in bulles) {
                val yb = BAS - ((part + temps / 2600f) % 1f) * (BAS - HAUT)
                if (yb > y + 15) canvas.drawCircle(AXE + dx, yb, r, p)
            }
            canvas.restore()
            p.color = 0x59FFFFFF
            canvas.drawRoundRect(AXE - L + 13, haut + 22, AXE - L + 22, BAS - 30, 5f, 5f, p)
            p.color = 0xB0FFFFFF.toInt()
            p.strokeWidth = 3f
            for (i in 1 until 12) {
                val yt = BAS - (BAS - HAUT) * i / 12
                if (yt > haut + 30) canvas.drawLine(AXE + L - (if (i % 3 == 0) 30f else 18f), yt, AXE + L - 5, yt, p)
            }
            p.style = Paint.Style.STROKE
            p.strokeWidth = 4f
            p.color = 0x99FFFFFF.toInt()
            canvas.drawRoundRect(AXE - L, haut, AXE + L, BAS, 30f, 30f, p)
            p.style = Paint.Style.FILL
            bague(canvas, BAS - 8, L + 26, 30f)
            bague(canvas, BAS + 18, L + 48, 26f)
            if (casse) eclater(canvas) else sommet(canvas, peur)
            canvas.restore()
        }

        /** Le collier et la boule, qui s'éclaire et se fendille à mesure qu'elle tremble. */
        private fun sommet(c: Canvas, peur: Float) {
            bague(c, HAUT - 10, L + 12, 24f)
            p.color = 0x33FFFFFF
            c.drawCircle(AXE, BOULE, 62f, p)
            if (peur > 0f) {
                p.shader = RadialGradient(AXE, BOULE, 62f, Color.WHITE, clair, Shader.TileMode.CLAMP)
                p.color = Color.WHITE
                p.alpha = (255 * peur).toInt()
                c.drawCircle(AXE, BOULE, 62f, p)
                p.shader = null
            }
            p.style = Paint.Style.STROKE
            p.strokeWidth = 5f
            p.color = 0xAAFFFFFF.toInt()
            c.drawCircle(AXE, BOULE, 62f, p)
            p.color = rarete.couleur
            p.strokeWidth = 4f
            FELURES.forEachIndexed { k, f ->
                if (peur <= 0.2f + 0.25f * k) return@forEachIndexed
                chemin.rewind()
                chemin.moveTo(AXE + f[0], BOULE + f[1])
                for (i in 2 until f.size step 2) chemin.lineTo(AXE + f[i], BOULE + f[i + 1])
                c.drawPath(chemin, p)
            }
            p.style = Paint.Style.FILL
            p.typeface = Typeface.DEFAULT_BOLD
            p.textAlign = Paint.Align.CENTER
            p.textSize = 66f
            p.color = ColorUtils.blendARGB(ColorUtils.blendARGB(rarete.couleur, Color.WHITE, .3f), rarete.couleur, peur)
            c.drawText(rarete.symbole, AXE, BOULE - (p.ascent() + p.descent()) / 2, p)
        }

        /** Le sommet a sauté : le verre brisé, le jet de lumière, les éclats qui retombent. */
        private fun eclater(c: Canvas) {
            val s = (temps - eclatement) / 1000f
            val jet = (s / 0.2f).coerceIn(0f, 1f)
            p.shader = LinearGradient(0f, BRISURE + 40, 0f, 110f, ColorUtils.setAlphaComponent(Color.WHITE, 235), ColorUtils.setAlphaComponent(clair, 0), Shader.TileMode.CLAMP)
            p.color = Color.WHITE
            p.alpha = (255 * jet).toInt()
            chemin.rewind()
            chemin.moveTo(AXE - 40, BRISURE + 30); chemin.lineTo(AXE - 190, 110f)
            chemin.lineTo(AXE + 190, 110f); chemin.lineTo(AXE + 40, BRISURE + 30); chemin.close()
            c.drawPath(chemin, p)
            p.shader = null
            p.color = 0xCCFFFFFF.toInt()
            chemin.rewind()
            chemin.moveTo(AXE - L, BRISURE + 34)
            for (i in BORDS.indices step 2) chemin.lineTo(AXE + BORDS[i], BRISURE + BORDS[i + 1])
            chemin.lineTo(AXE + L, BRISURE + 34)
            chemin.close()
            c.drawPath(chemin, p)
            val reste = (1f - (s - 0.9f) / 0.7f).coerceIn(0f, 1f)
            if (reste <= 0f) return
            for (m in eclats) {
                val x = AXE + m.vx * s
                val y = BRISURE - 90 + m.vy * s + 420 * s * s
                val t = m.taille
                p.color = ColorUtils.setAlphaComponent(m.teinte, (215 * reste).toInt())
                c.save()
                c.rotate(m.tour * s, x, y)
                chemin.rewind()
                chemin.moveTo(x, y - t); chemin.lineTo(x + t * .6f, y + t * .5f); chemin.lineTo(x - t * .5f, y + t * .7f); chemin.close()
                c.drawPath(chemin, p)
                c.restore()
            }
        }
    }

    internal companion object {
        const val REMPLIR = 900L
        /** Le temps de lire la phrase, la carte sortie. */
        const val LIRE = 2000L
        const val SORTIR = 350L

        // Le dessin, dans son cadre de 720 de large.
        private const val CADRE = 890f
        private const val AXE = 360f
        private const val L = 46f
        private const val BOULE = 168f
        private const val HAUT = 230f
        private const val BAS = 840f
        private const val BRISURE = 500f
        private const val SORTIE_CARTE = 235f
        private const val HAUTEUR_CARTE = 430f
        private val FELURES = arrayOf(
            floatArrayOf(-60f, -8f, -34f, -14f, -26f, 8f, -6f, 14f),
            floatArrayOf(58f, 14f, 34f, 4f, 30f, -20f, 12f, -26f),
            floatArrayOf(-8f, -61f, -4f, -40f, -20f, -30f)
        )
        private val BORDS = floatArrayOf(-56f, -22f, -24f, 12f, -8f, -14f, 14f, 16f, 34f, -26f)
    }
}
