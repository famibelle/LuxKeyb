package com.example.kreyolkeyboard.table

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import com.example.kreyolkeyboard.Encres
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * La récompense d'un mot trouvé, en images (Wuertlück, 70.6.0) : une gerbe
 * de paillettes qui jaillit du trou, les points qui s'envolent vers la jauge,
 * les tuiles que le joker fait tomber en miettes.
 *
 * Tout se pose dans [hote] (le contenu de l'activité), par-dessus l'écran,
 * sans jamais prendre le doigt ni le focus d'un lecteur d'écran, et s'en va
 * de lui-même en moins d'une seconde. Rien ne s'appelle quand les animations
 * sont coupées : l'appelant le vérifie, et le jeu reste juste sans.
 *
 * Les paillettes sont un décor : elles ne portent aucun texte, donc aucune
 * contrainte de contraste. Le « +n » qui vole, lui, est en blanc gras sur
 * le vert des réponses justes (5,13:1).
 */
object Gerbe {

    /** Les couleurs de la gerbe d'un mot trouvé : le vert juste, l'or, la couleur du jeu. */
    fun couleursJuste(couleurJeu: Int): IntArray = intArrayOf(
        Color.parseColor(Encres.VERT), Color.parseColor("#66BB6A"),
        Color.parseColor("#FFD54F"), Color.parseColor("#FFB300"), couleurJeu
    )

    /** Les couleurs du bois, pour les miettes d'une tuile. */
    val BOIS = intArrayOf(
        Color.parseColor("#E6C07B"), Color.parseColor("#C9A063"),
        Color.parseColor("#F3D9A4"), Color.parseColor("#A9814A")
    )

    /**
     * Fait jaillir [nombre] paillettes du point ([x], [y]) de la fenêtre.
     * [montee] est la part de la gerbe qui part vers le haut (1 : un jet, 0 :
     * un éclatement tout autour) ; [pesanteur] les fait retomber. Une graine
     * fixe : la même gerbe à chaque mot, qu'on reconnaît d'une fois sur l'autre.
     */
    fun lancer(
        hote: ViewGroup,
        x: Float,
        y: Float,
        couleurs: IntArray,
        nombre: Int = 30,
        vitesse: Float = 1f,
        montee: Float = 0.7f,
        pesanteur: Float = 1f,
        duree: Long = 760L,
        graine: Int = 7
    ) {
        val ctx = hote.context
        val ou = IntArray(2).also { hote.getLocationInWindow(it) }
        val vue = Paillettes(ctx, x - ou[0], y - ou[1], couleurs, nombre, vitesse, montee, pesanteur, graine)
        hote.addView(vue, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        ValueAnimator.ofFloat(0f, 1f).apply {
            this.duration = duree
            interpolator = LinearInterpolator()
            addUpdateListener { vue.t = it.animatedValue as Float; vue.invalidate() }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    (vue.parent as? ViewGroup)?.removeView(vue)
                }
            })
            start()
        }
    }

    /**
     * Le « +[points] » qui part de [depart] (boîte en coordonnées de fenêtre)
     * et s'envole jusqu'à [arrivee], qu'il fait sauter en se posant. [fin]
     * suit, même si l'écran a disparu entre-temps.
     */
    fun envoler(hote: ViewGroup, texte: String, depart: RectF, arrivee: View, fin: () -> Unit = {}) {
        val ctx = hote.context
        val d = ctx.resources.displayMetrics.density
        val etiquette = TextView(ctx).apply {
            text = texte
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding((10 * d).toInt(), (3 * d).toInt(), (10 * d).toInt(), (4 * d).toInt())
            background = GradientDrawable().apply {
                cornerRadius = 14 * d
                setColor(Color.parseColor(Encres.VERT))
                setStroke((2 * d).toInt(), Color.parseColor("#FFD54F"))
            }
            elevation = 12 * d
            isClickable = false
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            alpha = 0f
        }
        hote.addView(
            etiquette,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.START)
        )
        etiquette.post {
            if (etiquette.parent == null) { fin(); return@post }
            val h = IntArray(2).also { hote.getLocationInWindow(it) }
            val a = IntArray(2).also { arrivee.getLocationInWindow(it) }
            val x0 = depart.centerX() - h[0] - etiquette.width / 2f
            val y0 = depart.top - h[1] - etiquette.height - 2 * d
            val x1 = a[0] - h[0] + arrivee.width / 2f - etiquette.width / 2f
            val y1 = a[1] - h[1] + arrivee.height / 2f - etiquette.height / 2f
            etiquette.x = x0
            etiquette.y = y0 + 12 * d
            etiquette.scaleX = 0.5f
            etiquette.scaleY = 0.5f
            // Il sort du trou, se tient un instant, puis file en arc vers la jauge.
            etiquette.animate().alpha(1f).y(y0).scaleX(1f).scaleY(1f).setDuration(200)
                .setInterpolator(OvershootInterpolator(2f)).withEndAction {
                    ValueAnimator.ofFloat(0f, 1f).apply {
                        startDelay = 120
                        duration = 520
                        interpolator = AccelerateInterpolator(1.2f)
                        addUpdateListener {
                            val t = it.animatedValue as Float
                            // Une parabole : l'arc passe au-dessus de la ligne droite.
                            etiquette.x = x0 + (x1 - x0) * t
                            etiquette.y = y0 + (y1 - y0) * t - 60 * d * 4 * t * (1 - t)
                            val s = 1f - 0.45f * t
                            etiquette.scaleX = s
                            etiquette.scaleY = s
                        }
                        addListener(object : android.animation.AnimatorListenerAdapter() {
                            override fun onAnimationEnd(animation: android.animation.Animator) {
                                (etiquette.parent as? ViewGroup)?.removeView(etiquette)
                                if (arrivee.isAttachedToWindow) sauter(arrivee)
                                fin()
                            }
                        })
                        start()
                    }
                }.start()
        }
    }

    /** « mot · sens », le mot en gras (à l'[encre] donnée) ; le mot seul si le sens manque. */
    fun motEtSens(mot: String, sens: String?, encre: Int? = null): CharSequence =
        android.text.SpannableString(if (sens.isNullOrBlank()) mot else "$mot · $sens").apply {
            setSpan(android.text.style.StyleSpan(android.graphics.Typeface.BOLD), 0, mot.length, 0)
            if (encre != null) setSpan(android.text.style.ForegroundColorSpan(encre), 0, mot.length, 0)
        }

    /** La boîte qui contient toutes les [vues], dans la fenêtre. */
    fun boite(vues: List<View>): RectF? {
        val o = IntArray(2)
        return vues.map {
            it.getLocationInWindow(o)
            RectF(o[0].toFloat(), o[1].toFloat(), (o[0] + it.width).toFloat(), (o[1] + it.height).toFloat())
        }.reduceOrNull { a, b -> a.apply { union(b) } }
    }

    /**
     * Soulève les cases d'un mot l'une après l'autre, comme une vague. Rien
     * en animations réduites. Chaque case revient exactement à sa taille :
     * une rotation au milieu de la vague ne laisse pas de case grossie.
     */
    fun vague(cases: List<View>, anime: Boolean) {
        if (!anime) return
        cases.forEachIndexed { i, case ->
            case.animate().cancel()
            case.scaleX = 1f
            case.scaleY = 1f
            case.animate()
                .setStartDelay(i * 40L)
                .scaleX(1.28f).scaleY(1.28f)
                .setDuration(90)
                // L'animateur d'une vue garde son dernier interpolateur : sans
                // celui-ci, la montée de la vague suivante rebondirait.
                .setInterpolator(DecelerateInterpolator())
                .withEndAction {
                    case.animate()
                        .setStartDelay(0)
                        .scaleX(1f).scaleY(1f)
                        .setDuration(150)
                        .setInterpolator(OvershootInterpolator(3f))
                }
        }
    }

    /**
     * L'étiquette d'un mot trouvé (Wuertsich, 70.9.0) : une pastille blanche
     * cernée de [bord] qui surgit au point ([x], [y]) de la fenêtre, se tient
     * un instant, puis monte en s'effaçant. [texte] dit le mot et son sens :
     * la récompense est la leçon. Elle ne prend ni le doigt ni le focus.
     */
    fun etiquette(hote: ViewGroup, x: Float, y: Float, texte: CharSequence, bord: Int, encre: Int) {
        val ctx = hote.context
        val d = ctx.resources.displayMetrics.density
        val bulle = TextView(ctx).apply {
            text = texte
            textSize = 15f
            setTextColor(encre)
            gravity = Gravity.CENTER
            maxLines = 2
            maxWidth = (hote.width * 0.8f).toInt()
            setPadding((14 * d).toInt(), (6 * d).toInt(), (14 * d).toInt(), (7 * d).toInt())
            background = GradientDrawable().apply {
                cornerRadius = 18 * d
                setColor(Color.WHITE)
                setStroke((2.5f * d).toInt(), bord)
            }
            elevation = 12 * d
            isClickable = false
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            alpha = 0f
        }
        hote.addView(
            bulle,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.START)
        )
        bulle.post {
            if (bulle.parent == null) return@post
            val h = IntArray(2).also { hote.getLocationInWindow(it) }
            bulle.x = (x - h[0] - bulle.width / 2f).coerceIn(4 * d, hote.width - bulle.width - 4 * d)
            bulle.y = y - h[1] - bulle.height / 2f
            bulle.scaleX = 0.5f
            bulle.scaleY = 0.5f
            bulle.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(200)
                .setInterpolator(OvershootInterpolator(2.2f)).withEndAction {
                    bulle.animate().setStartDelay(700).alpha(0f).translationYBy(-44 * d).setDuration(520)
                        .setInterpolator(DecelerateInterpolator())
                        .withEndAction { (bulle.parent as? ViewGroup)?.removeView(bulle) }.start()
                }.start()
        }
    }

    /**
     * Une goutte de la jauge des cartes rares : elle perle au-dessus de
     * [depart] (boîte en coordonnées de fenêtre), s'y tient le temps d'être
     * vue, puis file en arc jusqu'à la boule du tube [arrivee], hors de
     * l'écran si la page a défilé. [fin] suit, même si l'écran a disparu.
     */
    fun goutte(hote: ViewGroup, depart: RectF, arrivee: View, couleur: Int, fin: () -> Unit = {}) {
        val d = hote.resources.displayMetrics.density
        val h = IntArray(2).also { hote.getLocationInWindow(it) }
        val a = IntArray(2).also { arrivee.getLocationInWindow(it) }
        val x0 = depart.centerX() - h[0]
        val y0 = depart.top - h[1]
        val x1 = a[0] - h[0] + arrivee.width / 2f
        val y1 = a[1] - h[1] + arrivee.height * 0.19f
        // Elle monte en cloche vers l'en-tête, et tombe droit vers le bilan.
        val arc = (if (y1 < y0) -60f else 30f) * d
        val vue = Goutte(hote.context, couleur)
        hote.addView(vue, FrameLayout.LayoutParams((28 * d).toInt(), (35 * d).toInt(), Gravity.TOP or Gravity.START))
        fun poser(x: Float, y: Float, echelle: Float) {
            vue.x = x - 14 * d
            vue.y = y - 17.5f * d
            vue.scaleX = echelle
            vue.scaleY = echelle
        }
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = GOUTTE
            interpolator = LinearInterpolator()
            addUpdateListener {
                val t = it.animatedValue as Float
                val perle = (t / 0.2f).coerceAtMost(1f)
                val u = ((t - 0.35f) / 0.65f).coerceIn(0f, 1f).let { v -> v * v * (3 - 2 * v) }
                vue.alpha = perle
                poser(
                    x0 + (x1 - x0) * u,
                    y0 + (y1 - y0) * u + arc * sin(PI * u).toFloat() * (1 - u),
                    0.4f + 0.8f * perle - 0.6f * u
                )
            }
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    (vue.parent as? ViewGroup)?.removeView(vue)
                    fin()
                }
            })
            poser(x0, y0, 0.4f)
            start()
        }
    }

    /** Le vol d'une goutte, du mot ou de l'étoile jusqu'au tube. */
    const val GOUTTE = 1_050L

    /** Le temps que met un « +n » à rejoindre le combo ([envoler]) : la goutte part après lui. */
    const val ENVOL = 840L

    /** Une goutte dans la couleur de la carte à venir, cernée de blanc. */
    private class Goutte(ctx: Context, private val couleur: Int) : View(ctx) {
        private val pinceau = Paint(Paint.ANTI_ALIAS_FLAG)
        private val forme = Path().apply {
            moveTo(8f, 1f); cubicTo(10f, 6f, 14.5f, 8.5f, 14.5f, 13f)
            arcTo(RectF(1.5f, 6.5f, 14.5f, 19.5f), 0f, 180f)
            cubicTo(1.5f, 8.5f, 6f, 6f, 8f, 1f); close()
        }

        init {
            isClickable = false
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            elevation = 14 * resources.displayMetrics.density
            alpha = 0f
        }

        override fun onDraw(canvas: Canvas) {
            canvas.scale(width / 16f, height / 20f)
            pinceau.style = Paint.Style.FILL
            pinceau.color = couleur
            canvas.drawPath(forme, pinceau)
            pinceau.style = Paint.Style.STROKE
            pinceau.strokeWidth = 1.2f
            pinceau.color = Color.WHITE
            canvas.drawPath(forme, pinceau)
            pinceau.style = Paint.Style.FILL
            pinceau.color = 0xB3FFFFFF.toInt()
            canvas.drawOval(4f, 10.5f, 6.6f, 15.5f, pinceau)
        }
    }

    /** Fait sauter [vue] d'un cran, comme une encoche de la jauge qui se remplit. */
    fun sauter(vue: View) {
        vue.animate().cancel()
        vue.scaleX = 1f
        vue.scaleY = 1f
        vue.animate().scaleX(1.3f).scaleY(1.3f).setDuration(110).setInterpolator(null).withEndAction {
            vue.animate().scaleX(1f).scaleY(1f).setDuration(200).setInterpolator(OvershootInterpolator(3f)).start()
        }.start()
    }

    /**
     * La tuile que le joker retire tremble, se fend en miettes de bois qui
     * tombent, et laisse sa place creuse : [fin] la repeint (vide) et lui
     * rend sa taille. [delai] échelonne les deux tuiles retirées.
     */
    fun emietter(hote: ViewGroup, tuile: View, delai: Long, fin: () -> Unit) {
        tuile.animate().cancel()
        tuile.animate().setStartDelay(delai).rotation(-4f).setDuration(60).setInterpolator(null).withEndAction {
            tuile.animate().setStartDelay(0).rotation(4f).setDuration(70).withEndAction {
                tuile.animate().rotation(0f).setDuration(60).withEndAction {
                    if (!tuile.isAttachedToWindow) { fin(); return@withEndAction }
                    val ou = IntArray(2).also { tuile.getLocationInWindow(it) }
                    lancer(
                        hote, ou[0] + tuile.width / 2f, ou[1] + tuile.height / 2f, BOIS,
                        nombre = 16, vitesse = 0.55f, montee = 0.2f, pesanteur = 2.2f, duree = 620L, graine = 11
                    )
                    tuile.animate().scaleX(0.7f).scaleY(0.7f).alpha(0f).setDuration(180)
                        .setInterpolator(AccelerateInterpolator()).withEndAction {
                            fin()
                            tuile.scaleX = 0.7f
                            tuile.scaleY = 0.7f
                            tuile.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(220)
                                .setInterpolator(DecelerateInterpolator()).start()
                        }.start()
                }.start()
            }.start()
        }.start()
    }

    /** Le dessin des paillettes : des éclats, des points et quelques étoiles à quatre branches. */
    @SuppressLint("ViewConstructor")
    private class Paillettes(
        ctx: Context,
        private val x0: Float,
        private val y0: Float,
        couleurs: IntArray,
        nombre: Int,
        vitesse: Float,
        montee: Float,
        private val pesanteur: Float,
        graine: Int
    ) : View(ctx) {
        var t = 0f
        private val d = resources.displayMetrics.density
        private val pinceau = Paint(Paint.ANTI_ALIAS_FLAG)
        private val etoile = Path()

        private class Grain(
            val vx: Float, val vy: Float, val couleur: Int, val taille: Float,
            val forme: Int, val tour: Float
        )

        private val grains: List<Grain> = Random(graine).let { r ->
            List(nombre) { i ->
                // Une part monte en éventail, le reste éclate tout autour.
                val angle = if (r.nextFloat() < montee) {
                    -PI / 2 + (r.nextDouble() - 0.5) * PI * 0.9
                } else {
                    r.nextDouble() * 2 * PI
                }
                val v = (190 + r.nextFloat() * 230) * d * vitesse
                Grain(
                    vx = (cos(angle) * v).toFloat(),
                    vy = (sin(angle) * v).toFloat(),
                    couleur = couleurs[i % couleurs.size],
                    taille = (3.5f + r.nextFloat() * 4f) * d,
                    forme = if (i % 6 == 0) 2 else i % 2,
                    tour = (r.nextFloat() - 0.5f) * 900f
                )
            }
        }

        init {
            isClickable = false
            isFocusable = false
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            elevation = 14 * d
        }

        /**
         * Les paillettes prennent la taille de leur hôte, elles ne la lui
         * dictent pas. Sans cela, une fenêtre qui s'ajuste à son contenu (le
         * bilan) s'élargissait le temps de la pluie, puis se resserrait d'un
         * coup : une vue nue réclame toute la place qu'on lui laisse. L'hôte
         * remesure ensuite ses enfants à sa taille exacte.
         */
        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            fun cote(spec: Int) = if (MeasureSpec.getMode(spec) == MeasureSpec.EXACTLY) MeasureSpec.getSize(spec) else 0
            setMeasuredDimension(cote(widthMeasureSpec), cote(heightMeasureSpec))
        }

        override fun onDraw(canvas: Canvas) {
            val s = t * 0.85f
            val g = 520 * d * pesanteur
            val fondu = if (t < 0.55f) 1f else (1f - (t - 0.55f) / 0.45f)
            // Le frein de l'air : la vitesse se perd, la chute s'installe.
            val frein = (1 - kotlin.math.exp(-3.2f * s)) / 3.2f
            for (p in grains) {
                val x = x0 + p.vx * frein
                val y = y0 + p.vy * frein + 0.5f * g * s * s
                pinceau.color = p.couleur
                pinceau.alpha = (255 * fondu.coerceIn(0f, 1f)).toInt()
                canvas.save()
                canvas.translate(x, y)
                canvas.rotate(p.tour * s)
                when (p.forme) {
                    0 -> canvas.drawRoundRect(-p.taille, -p.taille * 0.45f, p.taille, p.taille * 0.45f, p.taille * 0.3f, p.taille * 0.3f, pinceau)
                    1 -> canvas.drawCircle(0f, 0f, p.taille * 0.6f, pinceau)
                    else -> {
                        val r = p.taille * 1.5f
                        etoile.reset()
                        etoile.moveTo(0f, -r)
                        etoile.quadTo(0f, 0f, r, 0f)
                        etoile.quadTo(0f, 0f, 0f, r)
                        etoile.quadTo(0f, 0f, -r, 0f)
                        etoile.quadTo(0f, 0f, 0f, -r)
                        canvas.drawPath(etoile, pinceau)
                    }
                }
                canvas.restore()
            }
        }
    }
}
