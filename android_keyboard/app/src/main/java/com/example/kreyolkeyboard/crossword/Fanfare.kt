package com.example.kreyolkeyboard.crossword

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.example.kreyolkeyboard.R

/**
 * Ce qui se voit des [Encouragements] : la pastille du cri, la vague qui
 * soulève les lettres d'un mot trouvé, et le rideau de la récapitulation.
 *
 * Règles communes, tirées de `GAMIFICATION-CARNET.md` §10 et de
 * `carnet/Sensations.kt` :
 * - **le mot reste lisible** : la pastille se pose au centre de la grille,
 *   mais elle ne prend jamais le doigt (elle n'est pas cliquable), et elle
 *   s'en va d'elle-même en un peu plus d'une seconde ;
 * - **aucun son de plus** : le mot trouvé et la grille finie ont déjà les
 *   leurs ;
 * - **animations réduites** : la pastille s'affiche sans bouger, la vague ne
 *   joue pas, et la récapitulation n'a pas lieu.
 */
object Fanfare {

    private const val ENTREE = 260L
    private const val TENUE = 650L
    private const val SORTIE = 260L
    private const val TENUE_FIXE = 1_100L

    /**
     * Pose le cri au centre de [ancre] (la grille), dans [hote] (le contenu de
     * l'activité), et le retire tout seul. Rend la pastille, pour que l'écran
     * puisse l'enlever s'il disparaît avant elle.
     *
     * [glose] est le sens du cri, ou `null` quand le joueur le connaît déjà.
     * [hauteur] place le centre de la pastille dans la hauteur de [ancre], de
     * 0 (en haut) à 1 (en bas) : l'écran la pose loin du mot qu'on vient de
     * trouver, pour ne pas le cacher.
     */
    fun crier(
        hote: ViewGroup,
        ancre: View,
        cri: Encouragements.Cri,
        glose: String?,
        anime: Boolean,
        hauteur: Float = 0.5f
    ): View {
        val couleur = Color.parseColor(cri.couleur)
        return afficher(
            hote, ancre, cri.mot, glose,
            Style(titre = couleur, sousTitre = Color.parseColor("#616161"), fond = Color.WHITE, bord = couleur),
            anime, hauteur
        )
    }

    /** Les couleurs d'une pastille : celle d'un cri, ou celle d'un bonus. */
    data class Style(val titre: Int, val sousTitre: Int, val fond: Int, val bord: Int, val italique: Boolean = true)

    /**
     * La pastille elle-même, pour un cri comme pour un bonus surprise
     * (`recompense/BonusSurprise.kt`) : [titre] en grand, [sousTitre] en
     * petit dessous s'il y en a un. Mêmes règles que [crier].
     */
    fun afficher(
        hote: ViewGroup,
        ancre: View,
        titre: String,
        sousTitre: String?,
        style: Style,
        anime: Boolean,
        hauteur: Float = 0.5f,
        /** Combien de temps elle reste posée ; plus long pour un jackpot. */
        tenue: Long = TENUE
    ): View {
        val ctx = hote.context
        val d = ctx.resources.displayMetrics.density
        val pastille = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding((22 * d).toInt(), (10 * d).toInt(), (22 * d).toInt(), (10 * d).toInt())
            background = GradientDrawable().apply {
                cornerRadius = 28 * d
                setColor(style.fond)
                setStroke((3 * d).toInt(), style.bord)
            }
            elevation = 10 * d
            isClickable = false
            isFocusable = false
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            alpha = 0f
        }
        pastille.addView(TextView(ctx).apply {
            text = titre
            textSize = 30f
            setTypeface(null, Typeface.BOLD)
            setTextColor(style.titre)
            gravity = Gravity.CENTER
        })
        if (sousTitre != null) {
            pastille.addView(TextView(ctx).apply {
                text = sousTitre
                textSize = 14f
                setTypeface(null, if (style.italique) Typeface.ITALIC else Typeface.BOLD)
                setTextColor(style.sousTitre)
                gravity = Gravity.CENTER
            })
        }

        hote.addView(
            pastille,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.START
            )
        )
        // TalkBack lit le cri et son sens, sans que la pastille prenne le focus.
        hote.announceForAccessibility(listOfNotNull(titre, sousTitre).joinToString(" "))

        pastille.post {
            if (pastille.parent == null) return@post
            val h = IntArray(2).also { hote.getLocationInWindow(it) }
            val a = IntArray(2).also { ancre.getLocationInWindow(it) }
            pastille.x = (a[0] - h[0]) + (ancre.width - pastille.width) / 2f
            pastille.y = (a[1] - h[1]) + ancre.height * hauteur - pastille.height / 2f
            if (!anime) {
                pastille.alpha = 1f
                pastille.postDelayed({ retirer(pastille) }, maxOf(TENUE_FIXE, tenue))
                return@post
            }
            pastille.scaleX = 0.4f
            pastille.scaleY = 0.4f
            pastille.animate()
                .alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(ENTREE)
                .setInterpolator(OvershootInterpolator(2.5f))
                .withEndAction {
                    pastille.animate()
                        .setStartDelay(tenue)
                        .alpha(0f)
                        .translationYBy(-40 * d)
                        .setDuration(SORTIE)
                        .setInterpolator(DecelerateInterpolator())
                        .withEndAction { retirer(pastille) }
                }
        }
        return pastille
    }

    /** Retire une vue posée par [crier] ou [Recapitulation], si elle est encore là. */
    fun retirer(vue: View?) {
        vue ?: return
        vue.animate().cancel()
        (vue.parent as? ViewGroup)?.removeView(vue)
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
     * Le rideau de la récapitulation : un voile transparent sur tout l'écran,
     * qui égrène [etapes] étapes toutes les [pas] millisecondes en appelant
     * [montrer], puis [fin]. Toucher l'écran passe directement à [fin].
     *
     * Le voile n'assombrit rien : la grille doit rester lisible, c'est elle
     * qu'on récapitule. Il ne porte qu'une étiquette « Passer » en bas.
     */
    class Recapitulation(
        private val hote: ViewGroup,
        private val etapes: Int,
        private val pas: Long,
        private val montrer: (Int) -> Unit,
        private val fin: () -> Unit
    ) {
        private val principal = Handler(Looper.getMainLooper())
        private var voile: View? = null
        private var etape = 0
        private var finie = false

        fun lancer(delai: Long = 0L) {
            val ctx: Context = hote.context
            val d = ctx.resources.displayMetrics.density
            voile = FrameLayout(ctx).apply {
                isClickable = true
                setOnClickListener { terminer() }
                addView(TextView(ctx).apply {
                    text = ctx.getString(R.string.pochette_passer) + " ›"
                    textSize = 14f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.WHITE)
                    setPadding((16 * d).toInt(), (8 * d).toInt(), (16 * d).toInt(), (8 * d).toInt())
                    background = GradientDrawable().apply {
                        cornerRadius = 18 * d
                        setColor(Color.parseColor("#99000000"))
                    }
                }, FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM or Gravity.END
                ).apply { setMargins(0, 0, (16 * d).toInt(), (24 * d).toInt()) })
            }
            hote.addView(
                voile,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )
            principal.postDelayed(::suivante, delai)
        }

        private fun suivante() {
            if (finie) return
            if (etape >= etapes) {
                terminer()
                return
            }
            montrer(etape++)
            principal.postDelayed(::suivante, pas)
        }

        /** Fin normale ou passée : [fin] n'est appelé qu'une fois. */
        fun terminer() {
            if (finie) return
            finie = true
            principal.removeCallbacksAndMessages(null)
            retirer(voile)
            voile = null
            fin()
        }

        /** L'écran disparaît : on range tout sans appeler [fin]. */
        fun annuler() {
            finie = true
            principal.removeCallbacksAndMessages(null)
            retirer(voile)
            voile = null
        }
    }
}
