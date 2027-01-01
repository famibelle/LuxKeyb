package com.example.kreyolkeyboard.carnet

import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.crossword.Fanfare
import com.example.kreyolkeyboard.recompense.BonusSurprise
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs
import kotlin.math.hypot

/**
 * L'écran d'une session de révision.
 *
 * Posé sur la vue racine du carnet, comme le voile de `montrerCarte`, et non
 * dans un second `DialogFragment` : la révision est un mode du carnet, pas une
 * destination de plus. La barre d'onglets en porte quatre et `REAL_COUNT`
 * pilote le modulo du pager cyclique ; le hub, lui, défile déjà depuis sa
 * septième carte de jeu.
 *
 * ## La carte a deux faces, et l'écran est bâti autour d'elles
 *
 * L'écran était un flux : une consigne, un énoncé, un pavé, un bouton, le tout
 * dans un `ScrollView`, et la carte n'arrivait qu'à la révélation. Le
 * retournement était donc un faux — la carte partait de `rotationY = -85°`
 * sans que rien n'occupe ces -85°.
 *
 * Il est maintenant vrai. La question est écrite sur [DosRevision], le
 * retournement se joue en deux temps comme celui de la pochette, et le recto
 * est la carte du carnet. D'où la disposition en trois bandes :
 *
 * - l'en-tête, fixe ;
 * - **la scène**, qui prend tout ce qui reste et ne contient que le carton ;
 * - **le bas**, qui porte ce qui n'est pas la carte : les boutons.
 *
 * C'est la scène qui décide de la taille du carton, via
 * [Carton.ajusteALaHauteur].
 *
 * ## Une flashcard, pour toutes les boîtes
 *
 * Le dos porte le mot seul ; on retourne la carte d'un appui ou d'un balayage
 * sur elle, ou par le bouton, et on se note « Je savais » ou « Pas su ». De la 22.0.0 à la
 * 23.0.0, les boîtes 2 et plus faisaient taper le mot sur un pavé, dans la
 * phrase du LOD trouée : c'est retiré, la révision reste une flashcard.
 *
 * ## À l'écoute
 *
 * Le 🔊 de l'en-tête remplace le mot écrit par son enregistrement : on le
 * touche, on entend le mot, on cherche son sens. Le son ne part qu'au toucher,
 * jamais tout seul : la politique de confidentialité promet que lod.lu n'est
 * contacté qu'à ce moment-là. Une carte sans son, ou sans réseau pour le
 * chercher, garde son mot écrit : la révision ne dépend jamais d'une connexion.
 *
 * La carte révélée est celle du carnet ([CarteCarnet.complete]), pas un recto
 * écrit pour l'occasion. C'est la même carte que le joueur a gagnée, avec sa
 * glose, sa phrase, sa famille et sa rareté : la révision montre la
 * collection, elle ne la double pas.
 */
class VueWidderhuelen(
    private val hote: ViewGroup,
    private val paquet: List<ContenuCarte>,
    private val monteesParLeClavier: List<String>,
    /** Note la carte ; rend vrai quand elle vient de passer « acquise ». */
    private val surNotation: (forme: String, verdict: Verdict) -> Boolean,
    private val surFin: () -> Unit,
    /**
     * La session à poursuivre. Neuve par défaut ; après une rotation, celle
     * que l'écran gardait, pour reprendre à la même carte et au même score.
     */
    private val session: SessionWidderhuelen = SessionWidderhuelen(paquet),
    /** Forme → article du LOD qui la prononce. Une forme absente n'a pas de son. */
    private val sons: Map<String, String> = emptyMap()
) {

    private val ctx: Context = hote.context
    private val d = ctx.resources.displayMetrics.density

    private val racine = FrameLayout(ctx).apply {
        layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
        setBackgroundColor(Color.parseColor("#F5F5F5"))
        isClickable = true
    }
    private val colonne = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
    }

    /**
     * La scène : le carton, et rien d'autre.
     *
     * Elle ne bouge pas d'une question à l'autre, ce qui est ce qui permet
     * d'y armer [Inclinaison] une seule fois : le suivi s'applique à la scène,
     * le retournement à la carte qui est dedans, et les deux se composent sans
     * s'écrire l'un sur l'autre.
     */
    private val scene = FrameLayout(ctx)
    private val bas = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
    }
    private lateinit var tvProgres: TextView

    private val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Le mot s'entend au lieu de se lire. Gardé d'une session à l'autre. */
    private var aLEcoute = prefs.getBoolean(CLE_ECOUTE, false)

    private var dos: DosRevision? = null

    /** La pastille du jackpot de maîtrise, tant qu'elle est à l'écran. */
    private var pastille: View? = null

    /** La face de la question posée, préparée cachée derrière le dos. */
    private var reponse: Reponse? = null

    /**
     * La face d'une carte, posée cachée dans la scène pendant qu'on lit la
     * question : son paysage et son métal se calculent en fond (voir
     * [CarteOrnee.attendreSaMatiere]) le temps que le joueur cherche le mot.
     *
     * Elle se construisait au milieu du retournement, une fois le dos de
     * profil. Sur un Galaxy A21s (2026-10-12), l'écran se figeait alors 0,45 à
     * 0,6 s carte invisible, puis la face finissait de tourner à 11-17 images
     * par seconde, tracée à chaque angle.
     */
    private class Reponse(val vue: View) {
        private var prete = vue !is CarteOrnee
        private var enAttente: (() -> Unit)? = null

        init {
            (vue as? CarteOrnee)?.attendreSaMatiere {
                prete = true
                enAttente?.invoke()
                enAttente = null
            }
        }

        fun quandPrete(action: () -> Unit) {
            if (prete) action() else enAttente = action
        }
    }

    private fun dp(v: Float) = (v * d).toInt()

    /**
     * Ouvre la session.
     *
     * File vide **et** rien monté par le clavier : il n'y a rien à dire, on ne
     * s'affiche pas. File vide mais des cartes montées par la frappe : on
     * s'ouvre directement sur le bilan, sinon le joueur ne saurait pas pourquoi
     * son paquet a fondu.
     */
    fun ouvrir() {
        if (session.fini && monteesParLeClavier.isEmpty()) {
            surFin()
            return
        }
        colonne.addView(enTete())
        scene.setPadding(dp(16f), dp(12f), dp(16f), dp(8f))
        colonne.addView(scene, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        bas.setPadding(dp(16f), dp(4f), dp(16f), dp(16f))
        colonne.addView(bas, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        racine.addView(colonne, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
        hote.addView(racine)
        FigerOrientation.tantQue(racine)
        racine.alpha = 0f
        racine.animate().alpha(1f).setDuration(160).start()
        // Armé sur la scène et non sur la carte : la scène survit à toutes les
        // questions, donc le capteur n'est enregistré qu'une fois, et le
        // retournement garde `rotationY` de la carte pour lui seul.
        Inclinaison.suivre(scene)
        afficherQuestion()
    }

    private fun fermer() {
        FicheComplete.couperLeSon()
        racine.animate().alpha(0f).setDuration(160).withEndAction {
            hote.removeView(racine)
            surFin()
        }.start()
    }

    private fun enTete() = LinearLayout(ctx).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setBackgroundColor(Carnet.COULEUR)
        setPadding(dp(16f), dp(14f), dp(16f), dp(14f))
        addView(TextView(ctx).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
            text = "🔁  Widderhuelen"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        })
        tvProgres = TextView(ctx).apply {
            textSize = 14f
            setTextColor(0xFFE8E0FF.toInt())
        }
        if (sons.isNotEmpty()) addView(interrupteurEcoute())
        addView(tvProgres)
        addView(TextView(ctx).apply {
            text = "✕"
            textSize = 22f
            setTextColor(Color.WHITE)
            setPadding(dp(18f), 0, dp(2f), 0)
            isClickable = true
            // Quitter en cours de session garde ce qui a été noté : une carte
            // répondue est notée à la réponse, pas au bilan.
            setOnClickListener { fermer() }
        })
    }

    /** Le 🔊 de l'en-tête : plein quand les mots s'entendent, effacé quand ils se lisent. */
    private fun interrupteurEcoute() = TextView(ctx).apply {
        text = "🔊"
        textSize = 18f
        gravity = Gravity.CENTER
        contentDescription = ctx.getString(R.string.fiche_ecouter)
        layoutParams = LinearLayout.LayoutParams(dp(48f), dp(36f)).apply { rightMargin = dp(10f) }
        fun peindre() {
            isSelected = aLEcoute
            alpha = if (aLEcoute) 1f else 0.55f
            background = GradientDrawable().apply {
                cornerRadius = 18f * d
                if (aLEcoute) setColor(Color.WHITE) else setStroke(dp(1.5f), Color.WHITE)
            }
        }
        peindre()
        setOnClickListener {
            aLEcoute = !aLEcoute
            prefs.edit().putBoolean(CLE_ECOUTE, aLEcoute).apply()
            peindre()
            // Une carte déjà retournée reste telle quelle : le choix vaut pour la suivante.
            if (dos != null) {
                FicheComplete.couperLeSon()
                afficherQuestion()
            }
        }
    }

    // ------------------------------------------------------------------ états

    /**
     * La question, écrite sur le dos du carton : la consigne sur la plaque de
     * nom, le mot au-dessus d'elle.
     */
    private fun afficherQuestion() {
        val q = session.courante ?: return afficherBilan()
        tvProgres.text = "${session.rang} / ${session.total}"

        val carton = DosRevision(ctx)
        carton.posee(
            ligne(ctx.getString(R.string.revision_souvenez), taille = 13f, couleur = ENCRE, gras = true),
            Ornement.PLAQUE
        )
        // Le mot ne prend **pas** la couleur de son jeu : sur un dos, elle
        // trahirait la provenance de la carte, et le paquet mélange les sept.
        val son = sons[q.mot]?.takeIf { aLEcoute && FicheComplete.motAudible(ctx, it) }
        carton.posee(
            if (son != null) enonceSonore(q, son)
            else bloc(q.mot, 32f, ENCRE, gras = true).apply { maxLines = 2 },
            Ornement.ENONCE_DOS
        )

        poserCarton(carton)
        // La face attend derrière le dos, à la même place et à la même
        // taille : la scène ne change pas de hauteur entre les deux.
        val face = CarteCarnet.complete(ctx, q.contenu).apply { visibility = View.INVISIBLE }
        reponse = Reponse(face)
        poserCarton(face, derriere = true)
        // Le dos entre sans animation : rien n'écrit dans sa rotation, il
        // peut prendre le doigt tout de suite. Les deux faces y répondent —
        // une question qui suivrait la main et une réponse qui n'y
        // répondrait plus seraient deux objets, pas un carton retourné.
        carton.sensibleAuDoigt = true
        dos = carton

        bas.removeAllViews()
        val retourner = { revelation(q) }
        bas.addView(bouton(ctx.getString(R.string.revision_retourner), Carnet.COULEUR) { retourner() })
        retournementAuPouce(carton, retourner)
    }

    /**
     * L'énoncé à l'oreille : un grand 🔊 à la place du mot. Si le son ne vient
     * pas, le mot s'écrit à sa place, et la question reste possible.
     */
    @SuppressLint("ClickableViewAccessibility")
    private fun enonceSonore(q: QuestionRevision, idLod: String): TextView =
        bloc("🔊", 72f, ENCRE, gras = false).apply {
            contentDescription = ctx.getString(R.string.fiche_ecouter)
            // Comme le carton : sans cela, le pager des onglets prend le geste.
            setOnTouchListener { v, e ->
                if (e.actionMasked == MotionEvent.ACTION_DOWN) v.parent?.requestDisallowInterceptTouchEvent(true)
                false
            }
            setOnClickListener {
                FicheComplete.jouerMot(ctx, idLod, this) {
                    setOnClickListener(null)
                    isClickable = false
                    alpha = 1f
                    contentDescription = null
                    text = q.mot
                    setTypeface(null, Typeface.BOLD)
                    maxLines = 2
                    tag = floatArrayOf(32f, 0f)
                    requestLayout()
                }
            }
        }

    /**
     * Le retournement au pouce, sur le carton lui-même.
     *
     * Le bouton reste — il nomme le geste, il est la cible d'un lecteur
     * d'écran, et c'est lui qu'on trouve sans rien savoir. Mais une carte
     * qu'on ne peut retourner qu'en visant un bouton posé sous elle n'est pas
     * tout à fait une carte : le pouce est déjà dessus, il en suit le relief
     * et en déplace la lumière, et le seul geste qu'il ne pouvait pas faire
     * était celui qu'on fait à une carte.
     *
     * Quatre choses le tiennent à l'écart de ce que le carton fait déjà :
     *
     * - **L'écouteur rend toujours la main** (`false`). Un `OnTouchListener`
     *   qui consommerait le geste couperait [Carton.onTouchEvent], c'est-à-dire
     *   l'appui, la tranche et le reflet sous le doigt — on retournerait la
     *   carte au prix de tout ce qui la rend touchable.
     * - **Un appui bref, ou un balayage franc et horizontal.** Le pouce qui
     *   se promène sur le carton en déplace la lumière, et un pouce posé la
     *   retient : ni l'un ni l'autre ne sont une demande. Un appui compte donc
     *   s'il reste sous le `scaledTouchSlop` et le délai d'appui long ; un
     *   balayage compte s'il parcourt au moins [PART_BALAYAGE] de la largeur de
     *   la carte, deux fois plus en largeur qu'en hauteur. Entre les deux, le
     *   geste appartient à la surface : sans ce partage, admirer le dos
     *   retournerait la carte.
     * - **Le glissement appartient à la carte.** Le pager des onglets de
     *   l'application intercepte tout glissement horizontal ; le carton le lui
     *   interdit dès que le doigt se pose, sans quoi le balayage n'arrivait
     *   jamais qu'en `ACTION_CANCEL`.
     * - **Un seul retournement.** `dos` est lâché dès l'entrée de [revelation],
     *   pour la raison qui y est écrite ; le comparer ici suffit à ce qu'un
     *   deuxième appui pendant l'animation ne relance rien.
     */
    @SuppressLint("ClickableViewAccessibility")
    private fun retournementAuPouce(carton: DosRevision, action: () -> Unit) {
        val ecart = ViewConfiguration.get(ctx).scaledTouchSlop
        val delaiLong = ViewConfiguration.getLongPressTimeout()
        var departX = 0f
        var departY = 0f
        var promene = false
        carton.setOnTouchListener { _, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    departX = e.rawX
                    departY = e.rawY
                    promene = false
                    // Le pager des onglets intercepte sinon tout glissement
                    // horizontal pour changer d'onglet, et le carton ne reçoit
                    // qu'un ACTION_CANCEL.
                    carton.parent?.requestDisallowInterceptTouchEvent(true)
                }
                MotionEvent.ACTION_MOVE ->
                    if (hypot(e.rawX - departX, e.rawY - departY) > ecart) promene = true
                MotionEvent.ACTION_UP -> {
                    // En coordonnées d'écran : le carton s'incline sous le doigt,
                    // et ses coordonnées à lui passent par cette perspective.
                    val dx = abs(e.rawX - departX)
                    val dy = abs(e.rawY - departY)
                    val appui = !promene && e.eventTime - e.downTime < delaiLong
                    val balayage = dx > carton.width * PART_BALAYAGE && dx > 2f * dy
                    if ((appui || balayage) && dos === carton) action()
                }
            }
            false
        }
    }

    /** La carte révélée : le joueur se note lui-même après l'avoir vue. */
    private fun revelation(q: QuestionRevision) {
        val poser = {
            bas.removeAllViews()
            bas.addView(LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = pleineLargeur()
                    addView(bouton(ctx.getString(R.string.revision_pas_su), 0xFFB0575E.toInt()) { noter(q, Verdict.FAUX) }.apply {
                        (layoutParams as LinearLayout.LayoutParams).apply {
                            width = 0; weight = 1f; rightMargin = dp(6f)
                        }
                    })
                    // Entre les deux, et non au-dessus : la scène garde sa hauteur.
                    sons[q.mot]?.let { addView(reecouter(it)) }
                    addView(bouton(ctx.getString(R.string.revision_je_savais), 0xFF2E7D32.toInt()) { noter(q, Verdict.EXACT) }.apply {
                        (layoutParams as LinearLayout.LayoutParams).apply {
                            width = 0; weight = 1f; leftMargin = dp(6f)
                        }
                    })
                })

            val prete = reponse ?: Reponse(CarteCarnet.complete(ctx, q.contenu)).also { poserCarton(it.vue) }
            reponse = null
            val recto = prete.vue
            // Le dos s'en va, la face déjà mesurée reste seule.
            for (i in scene.childCount - 1 downTo 0) {
                if (scene.getChildAt(i) !== recto) scene.removeViewAt(i)
            }
            // La carte tourne d'un bloc, comme celle du lecteur : sans couche,
            // chaque angle refaisait tous ses tracés.
            recto.setLayerType(View.LAYER_TYPE_HARDWARE, null)
            val armer = { (recto as? Carton)?.sensibleAuDoigt = true }
            if (recto is Carton && !Pochette.animationsReduites(ctx)) {
                recto.rotationY = -90f
                recto.visibility = View.VISIBLE
                prete.quandPrete {
                    recto.post {
                        Sensations.jouer(recto, Sensations.Geste.RETOURNEMENT)
                        recto.animate().rotationY(0f).setDuration(220)
                            .setInterpolator(DecelerateInterpolator())
                            .withEndAction { armer() }
                            .start()
                    }
                }
            } else {
                recto.visibility = View.VISIBLE
                prete.quandPrete(armer)
            }
        }

        // Lâché tout de suite : un second appui pendant le retournement
        // relancerait sinon un deuxième geste sur la même vue.
        val sortant = dos
        dos = null
        if (sortant == null || Pochette.animationsReduites(ctx)) {
            poser()
            return
        }
        // Le doigt vient peut-être de quitter le dos : son rebond dure trois
        // cents millisecondes et écrit lui aussi dans la rotation. Il rend la
        // main avant que le retournement ne commence.
        sortant.reposer()
        sortant.setLayerType(View.LAYER_TYPE_HARDWARE, null)
        // Premier temps : le dos se met de profil. C'est là, et pas ailleurs,
        // que la carte change de taille — de profil, elle est invisible.
        sortant.animate().rotationY(90f).setDuration(170)
            .setInterpolator(AccelerateInterpolator())
            .withEndAction { poser() }
            .start()
    }

    /**
     * Pose un carton au centre de la scène, ajusté à ce qui reste de hauteur.
     * [derriere] le glisse sous celui qui y est déjà, sans rien retirer.
     */
    private fun poserCarton(carton: View, derriere: Boolean = false) {
        if (!derriere) scene.removeAllViews()
        (carton as? Carton)?.ajusteALaHauteur = true
        carton.cameraDistance = 12000f * d
        scene.addView(carton, if (derriere) 0 else scene.childCount, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER
        ))
    }

    /** Enregistre la réponse, et passe à la carte suivante. */
    private fun noter(q: QuestionRevision, verdict: Verdict) {
        // Deux notes qui montent, ou une note seule : jamais un buzzer, jamais
        // une chute. Celui qui révise se trompe la moitié du temps par
        // construction, le son ne doit pas le lui reprocher.
        FicheComplete.couperLeSon()
        val acquise = session.repondre(verdict == Verdict.EXACT) && surNotation(q.mot, verdict)
        Sensations.jouer(
            scene,
            when {
                acquise -> Sensations.Geste.SERIE
                verdict == Verdict.EXACT -> Sensations.Geste.REVISION_SU
                else -> Sensations.Geste.REVISION_MANQUE
            }
        )
        if (acquise) {
            session.acquises += q.mot
            jackpot(q.mot)
        }
        afficherQuestion()
    }

    /**
     * Le jackpot de maîtrise : le mot est acquis, sa carte brille désormais.
     * Pas de tirage, pas de chance : c'est la mémoire qui l'a gagné.
     */
    private fun jackpot(mot: String) {
        Fanfare.retirer(pastille)
        pastille = Fanfare.afficher(
            racine, scene,
            ctx.getString(R.string.maitrise_titre),
            ctx.getString(R.string.maitrise_gain, mot),
            BonusSurprise.STYLE,
            !Pochette.animationsReduites(ctx),
            hauteur = 0.1f,
            tenue = TENUE_JACKPOT
        )
    }

    /**
     * Le bilan, et la seule mention du clavier.
     *
     * Les cartes montées par la frappe ne sont pas passées par une question :
     * les annoncer ici est la seule façon de dire au joueur pourquoi son paquet
     * était plus court que son arriéré.
     */
    private fun afficherBilan() {
        // Trois notes qui se résolvent : la session est finie, pas gagnée.
        Sensations.jouer(scene, Sensations.Geste.FIN_SESSION)
        tvProgres.text = ""
        dos = null
        reponse = null
        scene.removeAllViews()
        bas.removeAllViews()

        val feuille = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            addView(TextView(ctx).apply {
                layoutParams = pleineLargeur()
                text = ctx.getString(R.string.revision_terminee)
                textSize = 22f
                gravity = Gravity.CENTER
                setTypeface(null, Typeface.BOLD)
                setTextColor(Carnet.COULEUR)
            })
            addView(TextView(ctx).apply {
                layoutParams = pleineLargeur().apply { topMargin = dp(10f) }
                text = ctx.getString(R.string.revision_score, session.reussies.size, session.total)
                textSize = 16f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor("#424242"))
            })
            if (session.ratees.isNotEmpty()) {
                addView(TextView(ctx).apply {
                    layoutParams = pleineLargeur().apply { topMargin = dp(14f) }
                    text = ctx.getString(R.string.revision_a_revoir, session.ratees.joinToString(", "))
                    textSize = 14f
                    gravity = Gravity.CENTER
                    setTextColor(Color.parseColor("#757575"))
                    setLineSpacing(0f, 1.2f)
                })
            }
            if (session.acquises.isNotEmpty()) {
                addView(TextView(ctx).apply {
                    layoutParams = pleineLargeur().apply { topMargin = dp(18f) }
                    text = ctx.getString(R.string.maitrise_bilan, session.acquises.joinToString(", "))
                    textSize = 15f
                    gravity = Gravity.CENTER
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor("#E65100"))
                    setLineSpacing(0f, 1.2f)
                })
            }
            if (monteesParLeClavier.isNotEmpty()) {
                addView(TextView(ctx).apply {
                    layoutParams = pleineLargeur().apply { topMargin = dp(18f) }
                    text = ctx.getString(R.string.revision_ecrits, monteesParLeClavier.joinToString(", "))
                    textSize = 14f
                    gravity = Gravity.CENTER
                    setTextColor(0xFF2E7D32.toInt())
                    setLineSpacing(0f, 1.2f)
                })
            }
        }
        scene.addView(feuille, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER
        ))
        bas.addView(bouton(ctx.getString(R.string.fermer), Carnet.COULEUR) { fermer() })
    }

    // ------------------------------------------------------------- fabriques

    private fun pleineLargeur() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )

    /**
     * Une ligne posée dans un emplacement du carton.
     *
     * La taille est exprimée **en unités de carte** et voyage dans le `tag`,
     * exactement comme celles de [CarteCarnet] : c'est [Carton] qui la
     * convertit en pixels une fois qu'il connaît sa largeur réelle. Sans ça,
     * la question serait illisible sur le petit carton d'une question tapée.
     */
    private fun ligne(
        contenu: String,
        taille: Float,
        couleur: Int,
        gras: Boolean
    ): TextView = TextView(ctx).apply {
        text = contenu
        setTextColor(couleur)
        if (gras) setTypeface(null, Typeface.BOLD)
        gravity = Gravity.CENTER
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        includeFontPadding = false
        tag = floatArrayOf(taille, 0f)
    }

    /** Un texte qui a le droit de revenir à la ligne, centré dans sa case. */
    private fun bloc(
        contenu: String,
        taille: Float,
        couleur: Int,
        gras: Boolean
    ): TextView = TextView(ctx).apply {
        text = contenu
        setTextColor(couleur)
        if (gras) setTypeface(null, Typeface.BOLD)
        gravity = Gravity.CENTER
        setLineSpacing(0f, 1.14f)
        ellipsize = TextUtils.TruncateAt.END
        includeFontPadding = false
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        tag = floatArrayOf(taille, 0f)
    }

    private fun bouton(libelle: String, couleur: Int, action: () -> Unit) = TextView(ctx).apply {
        layoutParams = pleineLargeur()
        text = libelle
        textSize = 15f
        gravity = Gravity.CENTER
        setTypeface(null, Typeface.BOLD)
        setTextColor(Color.WHITE)
        setPadding(dp(16f), dp(13f), dp(16f), dp(13f))
        background = GradientDrawable().apply {
            cornerRadius = 24f * d
            setColor(couleur)
        }
        isClickable = true
        setOnClickListener { if (isEnabled) action() }
    }

    /** Le 🔊 d'une carte retournée : le mot s'entend, qu'on l'ait lu ou écouté. */
    private fun reecouter(idLod: String) = TextView(ctx).apply {
        layoutParams = LinearLayout.LayoutParams(dp(52f), LinearLayout.LayoutParams.MATCH_PARENT)
        text = "🔊"
        textSize = 17f
        gravity = Gravity.CENTER
        contentDescription = ctx.getString(R.string.fiche_ecouter)
        background = GradientDrawable().apply {
            cornerRadius = 24f * d
            setColor(Color.WHITE)
            setStroke(dp(1.5f), Carnet.COULEUR)
        }
        alpha = if (FicheComplete.motAudible(ctx, idLod)) 1f else 0.35f
        setOnClickListener { FicheComplete.jouerMot(ctx, idLod, this) }
    }

    private companion object {
        const val PREFS = "revision"
        const val CLE_ECOUTE = "a_l_ecoute"

        const val ENCRE = 0xFF1B1610.toInt()

        /** La part de la largeur de la carte qu'un balayage doit parcourir. */
        const val PART_BALAYAGE = 0.3f

        /** Le jackpot reste plus longtemps qu'un cri : c'est la plus grosse récompense. */
        const val TENUE_JACKPOT = 2_500L
    }
}
