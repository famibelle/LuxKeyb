package com.example.kreyolkeyboard.chemin

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.carnet.Booster
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.CarnetFragment
import com.example.kreyolkeyboard.carnet.CarteCarnet
import com.example.kreyolkeyboard.carnet.Dechirure
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.carnet.Pochette
import com.example.kreyolkeyboard.carnet.Series
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.carnet.Etapes
import com.example.kreyolkeyboard.applicatifDansLaLangue
import com.example.kreyolkeyboard.carnet.Sensations
import com.example.kreyolkeyboard.crossword.Fanfare
import com.example.kreyolkeyboard.recompense.BonusSurprise
import com.example.kreyolkeyboard.recompense.Etoiles

/**
 * « Mon voyage » : le chemin des niveaux, la page de l'onglet « Mäi
 * Lëtzebuergesch » (76.1.0).
 *
 * La route prend tout le cadre, d'un bord à l'autre. Ce qu'on lisait avant
 * elle est posé dessus : le titre et l'avancement sur une étiquette de papier
 * en haut à gauche, les étoiles en haut à droite, la fiche du niveau sur une
 * feuille en bas. Elle y a gagné la moitié de sa surface : dans le hub des
 * jeux, prise entre deux en-têtes et une fiche de quatre lignes, elle n'avait
 * que 434 dp sur 923.
 *
 * « Jouer » lance le jeu du niveau à sa difficulté, dans l'onglet Spiller ;
 * la fin de la partie ramène ici, par [SettingsActivity.ongletDOrigine].
 */
class CheminFragment : Fragment() {

    private var vue: VueChemin? = null
    private var vie: VieDuChemin? = null
    private var defilement: ScrollView? = null
    private var tvTotal: TextView? = null

    /**
     * Le compte des trouvailles, à gauche des étoiles.
     *
     * Il **n'existe pas tant qu'on n'a rien trouvé** : une ligne « 0 / 6 »
     * annoncerait les cachettes, et elles ne s'annoncent pas. Après la
     * première, savoir qu'il y en a six est ce qui donne envie de regarder
     * les cinq autres régions.
     */
    private var tvTrouvailles: TextView? = null
    /** « 11 / 36 », sur l'étiquette du titre. */
    private var tvEtapes: TextView? = null
    /** La feuille du bas : sa hauteur dit jusqu'où la route peut défiler. */
    private var fiche: View? = null
    /** L'étiquette du titre et le cadre de la carte, que la nuit assombrit. */
    private var etiquette: View? = null
    private var tvTitre: TextView? = null
    private var cadreCarte: View? = null
    /** « Tout le voyage » : la route entière en une bande, au bord droit. */
    private var mini: MiniCarte? = null
    /** La lune ou le soleil, sous le titre : un appui passe de l'un à l'autre. */
    private var pastilleCiel: PastilleDuCiel? = null
    /** Jusqu'à quand le choix tient, dit quelques secondes à côté de la pastille. */
    private var tvCiel: TextView? = null
    /** Le voile qui se ferme et se rouvre quand la carte change de ciel. */
    private var voile: View? = null
    /** Le nom de la région que le doigt parcourt sur la bande. */
    private var tvRegion: TextView? = null
    /** Le bas des étoiles et des trouvailles : la bande commence dessous. */
    private var colonneDroite: View? = null
    private var glissement: android.animation.ValueAnimator? = null
    /** L'appui long sur ce qui vit sur la carte. */
    internal var tenue: Tenue? = null
    /** La porte de la page des chiffres, à droite des étoiles. */
    private var btnChiffres: android.widget.ImageButton? = null
    /** Le lieu et ses étoiles : côte à côte, ou l'un sous l'autre s'il est long. */
    private var rangeeTitre: LinearLayout? = null
    private var tvObjectif: TextView? = null
    private var tvMeilleur: TextView? = null
    private var bouton: Button? = null
    private var tvNomJeu: TextView? = null
    /** Le cadre de la vignette : elle se redessine à chaque niveau choisi. */
    private var cadreVignette: android.widget.FrameLayout? = null

    /** Le niveau dont la fiche est montrée ; par défaut, celui où l'on en est. */
    private var selection = 0

    private val vert = Color.parseColor("#00695C")

    /** Le rouge du drapeau : l'action, ici comme sur le reste de l'appli. */
    private val rouge = Color.parseColor("#ED2939")

    /** Le pré que la carte laisse voir à ses deux bouts, de jour. */
    private val preDuJour = "#E9EFE3"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val ctx = requireContext()
        val d = resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        selection = savedInstanceState?.getInt(SELECTION) ?: Chemin.actuel(ctx)

        val cadre = android.widget.FrameLayout(ctx).apply {
            setBackgroundColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.FOND))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        vue = VueChemin(ctx).apply {
            surNiveau = { numero -> choisir(numero) }
        }
        // La route tient le cadre entier, d'un bord à l'autre, et court
        // jusque sous la feuille de l'étape : c'est ce qui dit qu'elle
        // continue. Ce qui est posé dessus ne doit enfermer aucun de ses deux
        // bouts, d'où les marges intérieures et `clipToPadding` : sans elles,
        // le jalon du jour, tout en bas des trente-six, reste à moitié caché
        // par la fiche.
        defilement = ScrollView(ctx).apply {
            layoutParams = android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT
            )
            isVerticalScrollBarEnabled = false
            clipToPadding = false
            setPadding(0, dp(58f), 0, dp(140f))
        }
        // Ce qui bouge a ses propres couches, dans la même fenêtre : la carte
        // elle-même ne se redessine pas pour faire avancer une péniche.
        vie = VieDuChemin(ctx).apply {
            carte = vue
            trouvailles = Trouvailles.trouvees(ctx)
            surTrouvaille = { cachette -> ramasser(cachette) }
            defilement = { this@CheminFragment.defilement?.scrollY ?: 0 }
            layoutParams = android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        defilement?.addView(vue!!.empiler(vie!!))
        // Animations coupées, la couche ne se redessine pas d'elle-même : il
        // faut la prévenir quand la carte glisse sous elle.
        defilement?.viewTreeObserver?.addOnScrollChangedListener {
            vie?.invalidate()
            vie?.couches?.forEach { it.invalidate() }
        }
        defilement?.setOnScrollChangeListener { _, _, _, _, _ -> majFenetreDeLaMini() }
        cadreCarte = android.widget.FrameLayout(ctx).apply {
            layoutParams = android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor(preDuJour))
            addView(defilement)
            addView(vie)
        }
        cadre.addView(cadreCarte)
        voile = View(ctx).apply {
            setBackgroundColor(Nuit.fond)
            alpha = 0f
            visibility = View.GONE
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        cadre.addView(voile)

        // L'étiquette du titre, posée en haut à gauche et non au milieu : au
        // milieu elle couvrirait le panneau de région que la route peint
        // elle-même.
        etiquette = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14f), dp(8f), dp(14f), dp(8f))
            background = com.example.kreyolkeyboard.Matiere.pilule(
                ctx, com.example.kreyolkeyboard.Matiere.PAPIER, 14f
            )
            elevation = 6f * d
            // Le sous-titre a quitté l'écran : il reste ici, pour qui se le
            // fait lire.
            contentDescription = getString(R.string.chemin_titre) + ". " +
                getString(R.string.chemin_sous_titre)
            layoutParams = android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                setMargins(dp(12f), dp(12f), dp(12f), 0)
            }
            tvTitre = TextView(ctx).apply {
                text = getString(R.string.chemin_titre)
                textSize = 20f
                setTypeface(null, Typeface.BOLD)
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                setTextColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE))
            }
            addView(tvTitre)
            tvEtapes = TextView(ctx).apply {
                textSize = 15f
                maxLines = 1
                setTypeface(null, Typeface.BOLD)
                setTextColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE_ATTENUEE))
                setPadding(dp(12f), 0, 0, 0)
            }
            addView(tvEtapes)
        }
        cadre.addView(etiquette)

        // Les étoiles en haut à droite, la porte des chiffres à côté et,
        // dessous, le compte des trouvailles.
        tvTotal = TextView(ctx).apply {
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE))
            background = com.example.kreyolkeyboard.Matiere.pilule(ctx, com.example.kreyolkeyboard.Matiere.PAPIER, 20f)
            setPadding(dp(14f), dp(6f), dp(14f), dp(6f))
            elevation = 6f * d
        }
        tvTrouvailles = TextView(ctx).apply {
            textSize = 12f
            setTextColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE))
            background = com.example.kreyolkeyboard.Matiere.pilule(ctx, com.example.kreyolkeyboard.Matiere.PAPIER, 14f)
            setPadding(dp(8f), dp(3f), dp(8f), dp(3f))
            elevation = 6f * d
            gravity = Gravity.CENTER_HORIZONTAL
            visibility = View.GONE
        }
        // Le niveau, le mot du jour et les listes de mots se lisaient derrière
        // une bande posée au-dessus de la carte : elle est partie, ce bouton
        // garde leur seule entrée. Il porte l'icône de l'onglet.
        btnChiffres = android.widget.ImageButton(ctx).apply {
            setImageResource(R.drawable.ic_onglet_progres)
            setColorFilter(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE))
            background = com.example.kreyolkeyboard.Matiere.pilule(ctx, com.example.kreyolkeyboard.Matiere.PAPIER, 24f)
            scaleType = android.widget.ImageView.ScaleType.CENTER
            setPadding(0, 0, 0, 0)
            elevation = 6f * d
            stateListAnimator = null
            // Le nom de l'onglet, titre de la page qui s'ouvre, reste en
            // luxembourgeois dans toutes les langues.
            contentDescription = "Mäi Lëtzebuergesch"
            setOnClickListener {
                val activite = activity ?: return@setOnClickListener
                SettingsActivity.SheetFragment.pour(SettingsActivity.SheetFragment.PAGE_CHIFFRES)
                    .show(activite.supportFragmentManager, "chiffres")
            }
        }
        colonneDroite = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.END
            layoutParams = android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.TOP or Gravity.END
                setMargins(0, dp(9f), dp(12f), 0)
            }
            addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                // Les ombres des deux pastilles débordent de la rangée.
                clipChildren = false
                addView(tvTotal)
                addView(btnChiffres, LinearLayout.LayoutParams(dp(48f), dp(48f)).apply { marginStart = dp(8f) })
            }, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ))
            clipChildren = false
            clipToPadding = false
            addView(tvTrouvailles, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(4f) })
        }
        cadre.addView(colonneDroite)
        colonneDroite?.addOnLayoutChangeListener { _, gauche, _, _, _, avant, _, _, _ ->
            if (gauche != avant) etiquette?.post { ajusterTitre() }
        }

        poserLeCiel(cadre, d)
        cadre.addView(ficheEtape(ctx, d, ::dp))
        poserLaMini(cadre, d)
        tenue = Tenue(cadre, vue!!, vie!!, {
            (72f * d).toInt()..((fiche?.top?.takeIf { it > 0 } ?: cadre.height) - (8f * d).toInt())
        }, ::offrir)

        majTout()
        // Le niveau choisi au-dessus de la feuille, une fois la route mesurée.
        defilement?.post { centrerSur(selection) }
        return cadre
    }

    /**
     * Le titre tient à gauche des étoiles et du bouton des chiffres.
     *
     * « Mon voyage » y tient toujours, « A minha viagem » non : il se
     * rapetisse, puis se coupe, plutôt que de passer sous les étoiles.
     */
    private fun ajusterTitre() {
        val e = etiquette ?: return
        val titre = tvTitre ?: return
        val limite = (colonneDroite?.left ?: return) - e.left - (8f * resources.displayMetrics.density).toInt()
        if (limite <= 0) return
        titre.maxWidth = Int.MAX_VALUE
        val libre = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        // En grande police, le compte des étapes cède la place avant le
        // titre : l'étape en cours se lit déjà sur la route.
        for (compte in listOf(View.VISIBLE, View.GONE)) {
            tvEtapes?.visibility = compte
            for (taille in 20 downTo 15) {
                titre.textSize = taille.toFloat()
                e.measure(libre, libre)
                if (e.measuredWidth <= limite) break
            }
            if (e.measuredWidth <= limite) break
        }
        if (e.measuredWidth > limite) {
            titre.maxWidth = (titre.measuredWidth - (e.measuredWidth - limite)).coerceAtLeast(0)
        }
        e.requestLayout()
    }

    /**
     * La pastille du ciel, sous le titre, et le mot qui la suit.
     *
     * Elle descend avec l'étiquette du titre, dont la hauteur dépend de la
     * taille de police du téléphone.
     */
    private fun poserLeCiel(cadre: android.widget.FrameLayout, d: Float) {
        val ctx = cadre.context
        fun place(l: Int, gauche: Float) = android.widget.FrameLayout.LayoutParams(l, l).apply {
            gravity = Gravity.TOP or Gravity.START
            marginStart = (gauche * d).toInt()
        }
        pastilleCiel = PastilleDuCiel(ctx).apply {
            background = com.example.kreyolkeyboard.Matiere.pilule(
                ctx, com.example.kreyolkeyboard.Matiere.PAPIER, 24f
            )
            elevation = 6f * d
            isFocusable = true
            setOnClickListener { changerDeCiel() }
        }
        cadre.addView(pastilleCiel, place((48f * d).toInt(), 12f))
        tvCiel = TextView(ctx).apply {
            textSize = 14f
            setPadding((12f * d).toInt(), (6f * d).toInt(), (12f * d).toInt(), (6f * d).toInt())
            background = com.example.kreyolkeyboard.Matiere.pilule(
                ctx, com.example.kreyolkeyboard.Matiere.PAPIER, 14f
            )
            elevation = 6f * d
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            visibility = View.GONE
        }
        cadre.addView(tvCiel, place(android.widget.FrameLayout.LayoutParams.WRAP_CONTENT, 68f).apply {
            // La bande du voyage tient le bord droit.
            marginEnd = (68f * d).toInt()
        })
        val caler = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            val haut = (etiquette?.bottom ?: 0) + 8f * d
            pastilleCiel?.translationY = haut
            tvCiel?.let { it.translationY = haut + (48f * d - it.height) / 2f }
        }
        etiquette?.addOnLayoutChangeListener(caler)
        tvCiel?.addOnLayoutChangeListener(caler)
    }

    /** La lune touchée fait le jour, le soleil touché fait la nuit ([Ciel]). */
    private fun changerDeCiel() {
        val ctx = context ?: return
        val fin = Ciel.basculer(ctx)
        val nuit = Ciel.ilFaitNuit(ctx)
        vue?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
        tvCiel?.apply {
            text = if (fin == null) getString(R.string.chemin_ciel_heure) else getString(
                if (nuit) R.string.chemin_ciel_nuit_jusqua else R.string.chemin_ciel_jour_jusqua,
                android.text.format.DateFormat.getTimeFormat(ctx).format(java.util.Date(fin))
            )
            visibility = View.VISIBLE
            removeCallbacks(taireLeCiel)
            postDelayed(taireLeCiel, 3_500L)
        }
        pastilleCiel?.poser(nuit, true)
        val v = voile
        if (v == null || Pochette.animationsReduites(ctx)) { poserLHeure(); return }
        // Le voile se ferme, la carte change dessous, et il se rouvre : fondre
        // les deux cartes l'une dans l'autre les redessinerait à chaque image.
        v.animate().cancel()
        v.visibility = View.VISIBLE
        v.animate().alpha(0.85f).setDuration(220L).withEndAction {
            poserLHeure()
            v.animate().alpha(0f).setDuration(380L).withEndAction { v.visibility = View.GONE }.start()
        }.start()
    }

    private val taireLeCiel = Runnable { tvCiel?.visibility = View.GONE }

    /**
     * Pose la bande [MiniCarte] entre les étoiles et la fiche, et le nom de
     * région qui la suit sous le doigt.
     */
    @android.annotation.SuppressLint("ClickableViewAccessibility")
    private fun poserLaMini(cadre: android.widget.FrameLayout, d: Float) {
        val ctx = cadre.context
        val carte = vue ?: return
        val bande = MiniCarte(ctx, carte).apply {
            surAller = { y, glisser -> allerA(y, glisser) }
            surIci = { glisserVers(defilementDe(Chemin.actuel(ctx))) }
            surRegion = { nom, y ->
                tvRegion?.apply {
                    visibility = if (nom == null) View.INVISIBLE else View.VISIBLE
                    if (nom != null) {
                        text = nom
                        mini?.let { translationY = it.y + y - height / 2f }
                    }
                }
            }
            visibility = View.INVISIBLE
            layoutParams = android.widget.FrameLayout.LayoutParams((56f * d).toInt(), 0).apply {
                gravity = Gravity.TOP or Gravity.END
            }
        }
        mini = bande
        cadre.addView(bande)
        tvRegion = TextView(ctx).apply {
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            maxLines = 1
            setPadding((14f * d).toInt(), (7f * d).toInt(), (14f * d).toInt(), (7f * d).toInt())
            background = com.example.kreyolkeyboard.Matiere.pilule(
                ctx, com.example.kreyolkeyboard.Matiere.PAPIER, 14f
            )
            elevation = 6f * d
            // La bande dit déjà la région à qui se la fait lire.
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            visibility = View.INVISIBLE
            layoutParams = android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.TOP or Gravity.END
                marginEnd = (54f * d).toInt()
            }
        }
        cadre.addView(tvRegion)
        // Un doigt sur la carte reprend la main sur un glissement en cours.
        defilement?.setOnTouchListener { _, _ -> glissement?.cancel(); false }

        var hauteurDuCadre = 0
        var bas = 0
        val placer = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            val haut = colonneDroite?.bottom ?: return@OnLayoutChangeListener
            val sousLaFiche = fiche?.top ?: return@OnLayoutChangeListener
            if (cadre.height == 0 || sousLaFiche == 0) return@OnLayoutChangeListener
            // La fiche grandit d'une ligne d'une étape à l'autre : la bande
            // garde la plus courte de ses hauteurs plutôt que de sautiller.
            bas = if (cadre.height != hauteurDuCadre) sousLaFiche else minOf(bas, sousLaFiche)
            hauteurDuCadre = cadre.height
            val marge = (8f * d).toInt()
            val place = bas - haut - 2 * marge
            // Couché, un téléphone n'a pas la place : pas de bande plutôt
            // qu'une bande où l'on ne peut rien viser.
            val etat = if (place >= 160f * d) View.VISIBLE else View.GONE
            val p = bande.layoutParams as android.widget.FrameLayout.LayoutParams
            if (p.topMargin != haut + marge || p.height != place || bande.visibility != etat) bande.post {
                bande.visibility = etat
                p.topMargin = haut + marge
                p.height = place.coerceAtLeast(0)
                bande.layoutParams = p
                majFenetreDeLaMini()
            }
        }
        cadre.addOnLayoutChangeListener(placer)
        fiche?.addOnLayoutChangeListener(placer)
        colonneDroite?.addOnLayoutChangeListener(placer)
    }

    /** La hauteur de route que la fiche laisse voir. */
    private fun hauteurLibre(): Int = fiche?.top?.takeIf { it > 0 } ?: defilement?.height ?: 0

    /** Dit à la bande quel morceau de la carte est à l'écran. */
    private fun majFenetreDeLaMini() {
        val s = defilement ?: return
        if (s.height == 0) return
        val haut = (s.scrollY - s.paddingTop).toFloat()
        mini?.montrerFenetre(haut, haut + hauteurLibre())
    }

    /** Amène la hauteur [y] de la carte au milieu de ce qu'on en voit. */
    private fun allerA(y: Float, glisser: Boolean) {
        val s = defilement ?: return
        val cible = (y + s.paddingTop - hauteurLibre() / 2f).toInt()
        if (glisser) glisserVers(cible) else {
            glissement?.cancel()
            s.scrollTo(0, cible)
        }
    }

    /**
     * Glisse jusqu'à [cible], d'autant de temps pour un pas que pour tout le
     * pays : c'est un trajet, pas une course. Animations coupées, on y est.
     */
    private fun glisserVers(cible: Int) {
        val s = defilement ?: return
        glissement?.cancel()
        // Un défilement lancé au doigt tirerait de son côté.
        s.fling(0)
        if (Pochette.animationsReduites(s.context)) { s.scrollTo(0, cible); return }
        glissement = android.animation.ValueAnimator.ofInt(s.scrollY, cible).apply {
            duration = 700L
            interpolator = android.view.animation.AccelerateDecelerateInterpolator()
            addUpdateListener { s.scrollTo(0, it.animatedValue as Int) }
            start()
        }
    }

    /**
     * La fiche de l'étape, posée sur le bas de la route.
     *
     * Une seule rangée : la vignette, le lieu et ses étoiles au-dessus du jeu
     * et de sa difficulté, et le bouton à droite. L'objectif en toutes
     * lettres y prenait trois lignes et le bouton une quatrième, pour redire
     * à chaque étape la même règle : une étoile suffit. Il reste dit à qui se
     * fait lire l'écran.
     */
    private fun ficheEtape(ctx: android.content.Context, d: Float, dp: (Float) -> Int): View =
        LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12f), dp(10f), dp(12f), dp(10f))
            background = GradientDrawable().apply {
                setColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.PAPIER))
                cornerRadius = 16f * d
            }
            elevation = 10f * d
            layoutParams = android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM
                setMargins(dp(12f), 0, dp(12f), dp(12f))
            }
            fiche = this
            // La vignette du jeu du niveau, à gauche : on voit à quoi on va
            // jouer avant d'appuyer.
            cadreVignette = android.widget.FrameLayout(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(dp(56f), LinearLayout.LayoutParams.WRAP_CONTENT)
                    .apply { marginEnd = dp(12f) }
            }
            addView(cadreVignette)
            addView(LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                tvNomJeu = TextView(ctx).apply {
                    textSize = 18f
                    includeFontPadding = false
                    // Un nom de lieu ne se coupe pas en deux.
                    maxLines = 1
                    ellipsize = android.text.TextUtils.TruncateAt.END
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE))
                }
                tvMeilleur = TextView(ctx).apply {
                    textSize = 15f
                    includeFontPadding = false
                    maxLines = 1
                    setTextColor(Color.parseColor("#C8A020"))
                }
                rangeeTitre = LinearLayout(ctx).apply {
                    addView(tvNomJeu)
                    addView(tvMeilleur)
                }
                addView(rangeeTitre)
                tvObjectif = TextView(ctx).apply {
                    textSize = 14f
                    maxLines = 3
                    ellipsize = android.text.TextUtils.TruncateAt.END
                    setTextColor(com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE_ATTENUEE))
                }
                addView(tvObjectif)
                addOnLayoutChangeListener { v, g, _, dr, _, ag, _, adr, _ ->
                    if (dr - g != adr - ag) v.post { rangerLesEtoiles() }
                }
            })
            bouton = Button(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, dp(48f)
                ).apply { marginStart = dp(10f) }
                minWidth = dp(76f)
                minimumWidth = dp(76f)
                setPadding(dp(13f), 0, dp(13f), 0)
                maxLines = 1
                isAllCaps = false
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                stateListAnimator = null
                setOnClickListener { jouer() }
            }
            addView(bouton)
        }

    /**
     * Les étoiles à droite du lieu, ou dessous quand il est trop long :
     * « Schéissendëmpel » prend toute la place à côté du bouton.
     */
    private fun rangerLesEtoiles() {
        val rangee = rangeeTitre ?: return
        val lieu = tvNomJeu ?: return
        val etoiles = tvMeilleur ?: return
        val place = (rangee.parent as? View)?.width ?: return
        if (place == 0) return
        val ecart = (8f * resources.displayMetrics.density).toInt()
        // Un nom de lieu ne se coupe pas : il se rapetisse.
        for (taille in 18 downTo 14) {
            lieu.textSize = taille.toFloat()
            if (lieu.paint.measureText(lieu.text.toString()) + 1f <= place) break
        }
        val largeur = lieu.paint.measureText(lieu.text.toString()) +
            etoiles.paint.measureText(etoiles.text.toString()) + ecart
        val coteACote = largeur <= place
        rangee.orientation = if (coteACote) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        etoiles.setPadding(if (coteACote) ecart else 0, 0, 0, 0)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(SELECTION, selection)
    }

    override fun onResume() {
        super.onResume()
        context?.let { vie?.trouvailles = Trouvailles.trouvees(it) }
        majTout()
        poserLHeure()
        feter()
        vie?.leverLeVent()
    }

    /** Rien ne veille quand l'écran n'est plus là. */
    override fun onPause() {
        super.onPause()
        vie?.coucherLeVent()
        tenue?.quitter()
        defilement?.removeCallbacks(bascule)
    }

    /**
     * Le jour ou la nuit, à l'heure du téléphone ou au choix de qui regarde
     * ([Ciel]), et le rendez-vous
     * suivant : la carte s'assombrit sous les yeux de qui la regarde à la
     * tombée du jour, sans attendre qu'il revienne.
     */
    private fun poserLHeure() {
        val nuit = Ciel.ilFaitNuit(context ?: return)
        vue?.nuit = nuit
        pastilleCiel?.poser(nuit, true)
        pastilleCiel?.contentDescription = getString(
            if (nuit) R.string.chemin_ciel_vers_jour else R.string.chemin_ciel_vers_nuit
        )
        vie?.nuit = nuit
        mini?.nuit = nuit
        // Le pré se voit aux deux bouts de la route : du vert tendre au bout
        // d'une carte de nuit ferait un écran allumé.
        cadreCarte?.setBackgroundColor(if (nuit) Nuit.fond else Color.parseColor(preDuJour))
        // L'étiquette et la fiche suivent la carte : en papier clair, elles
        // feraient deux lampes sur la nuit.
        val papier = if (nuit) Nuit.papier else
            com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.PAPIER)
        val encre = if (nuit) Nuit.encre else
            com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE)
        val attenuee = if (nuit) Nuit.encreAttenuee else
            com.example.kreyolkeyboard.Matiere.couleur(com.example.kreyolkeyboard.Matiere.ENCRE_ATTENUEE)
        for (feuille in listOf(etiquette, fiche, tvTotal, btnChiffres, tvTrouvailles, tvRegion, pastilleCiel, tvCiel)) {
            (feuille?.background as? GradientDrawable)?.setColor(papier)
        }
        btnChiffres?.setColorFilter(encre)
        for (t in listOf(tvTitre, tvTotal, tvTrouvailles, tvNomJeu, tvRegion, tvCiel)) t?.setTextColor(encre)
        for (t in listOf(tvEtapes, tvObjectif)) t?.setTextColor(attenuee)
        defilement?.removeCallbacks(bascule)
        defilement?.postDelayed(bascule, Nuit.avantLaBascule() + 500L)
    }

    private val bascule = Runnable { if (isAdded) poserLHeure() }

    /**
     * Une cachette vient d'être touchée : la carte est versée au carnet et
     * sort d'un sachet, comme toute carte gagnée ailleurs.
     *
     * La cachette est marquée **avant** la cérémonie, et l'éclat s'éteint
     * tout de suite : la trouvaille est à usage unique (propriétaire,
     * 2026-12-26), et un second doigt pendant que le sachet s'ouvre ne doit
     * pas pouvoir la rendre deux fois.
     */
    private fun ramasser(cachette: Trouvailles.Cachette) {
        val ctx = context?.applicationContext ?: return
        if (!Trouvailles.marquer(ctx, cachette.id)) return
        vie?.trouvailles = Trouvailles.trouvees(ctx)
        majTout()
        offrir(cachette.mot)
    }

    /** La carte de [mot] est versée au carnet et sort d'un sachet : une trouvaille, ou ce que donne l'appui long ([Tenue]). */
    private fun offrir(mot: String) {
        val ctx = context?.applicationContext ?: return
        vue?.let { Sensations.jouer(it, Sensations.Geste.GRAND_MOMENT) }
        val langue = ctx.applicatifDansLaLangue()
        Thread {
            val neuve = Carnet.ajouter(langue, mot, JeuCarte.VOYAGE)
            TranslationDictionary.charger(langue)
            TranslationDictionary.chargerExemples(langue)
            Carnet.preparer(langue)
            val carte = Carnet.cartes(langue).firstOrNull { it.forme == mot }
            val contenu = carte?.let { CarteCarnet.contenu(langue, it) }
            val avancees = if (neuve && carte != null)
                runCatching { Series.avanceesPar(langue, listOf(carte)) }.getOrDefault(emptyMap())
            else emptyMap()
            val completees = if (neuve && carte != null) Series.aFeter(langue, listOf(carte)) else emptyList()
            val etape = if (neuve) Etapes.aFeter(langue, Carnet.cartes(langue).size) else null
            val suite = Runnable {
                if (!isAdded || contenu == null) return@Runnable
                val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return@Runnable
                val anime = !Pochette.animationsReduites(langue)
                Dechirure.poser(hote, 1, anime, contenu.rarete, TITRE_SACHET, JeuCarte.VOYAGE) {
                    Booster.ouvrir(
                        hote = hote,
                        jeu = JeuCarte.VOYAGE,
                        contenus = listOf(contenu),
                        nouvelles = if (neuve) setOf(mot) else emptySet(),
                        animations = anime,
                        seriesCompletees = completees,
                        seriesAvancees = avancees,
                        etape = etape,
                        surCarnet = {
                            activity?.let { CarnetFragment().show(it.supportFragmentManager, "carnet") }
                        },
                        surFin = {}
                    )
                }
            }
            activity?.runOnUiThread(suite)
        }.start()
    }

    /**
     * Au retour d'une partie, fête ce qu'elle a fait gagner au chemin
     * (67.0.0) : une note par étoile gagnée, puis un palier pour un niveau
     * franchi, ou un grand moment pour une région qui s'ouvre, avec sa
     * pastille. Rien si la partie n'a rien amélioré.
     */
    private fun feter() {
        val ctx = context ?: return
        val gain = Chemin.prendreGain(ctx) ?: return
        val v = vue ?: return
        selection = Chemin.actuel(ctx)
        majTout()
        defilement?.post { centrerSur(gain.numero) }
        if (gain.franchi) mini?.avancerDepuis(gain.numero)
        var t = 250L
        for (rang in gain.avant until gain.apres) {
            Sensations.jouer(v, Sensations.Geste.ETOILE, rang.toFloat(), delai = t)
            t += 220L
        }
        when {
            gain.ouvreUneRegion -> Sensations.jouer(v, Sensations.Geste.GRAND_MOMENT, delai = t + 130L)
            gain.franchi -> Sensations.jouer(v, Sensations.Geste.PALIER, delai = t + 130L)
        }
        val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
        val ancre = defilement ?: return
        val anime = !Pochette.animationsReduites(ctx)
        val region = gain.region
        v.post {
            if (!isAdded) return@post
            Fanfare.retirer(pastille)
            pastille = if (region != null) Fanfare.afficher(
                hote, ancre, getString(R.string.chemin_nouvelle_region), region.nom,
                BonusSurprise.STYLE, anime, 0.4f, tenue = 1_600L
            ) else Fanfare.afficher(
                hote, ancre, getString(R.string.chemin_niveau_reussi, gain.numero), Etoiles.texte(gain.apres),
                CheminEnJeu.STYLE, anime, 0.4f
            )
        }
    }

    /** La pastille du dernier gain, à retirer si l'écran s'en va avant elle. */
    private var pastille: View? = null

    /**
     * Amène [numero] dans la partie de la route que la feuille ne couvre pas :
     * c'est la hauteur libre, et non celle de la fenêtre, qui dit où poser le
     * jalon. Sans cela le niveau du jour se cale derrière la fiche.
     */
    private fun centrerSur(numero: Int) {
        glissement?.cancel()
        defilement?.scrollTo(0, defilementDe(numero))
    }

    /** Le défilement qui montre [numero] au-dessus de la fiche. */
    private fun defilementDe(numero: Int): Int {
        val v = vue ?: return 0
        val s = defilement ?: return 0
        val marge = (24f * resources.displayMetrics.density).toInt()
        val libre = (s.height - (fiche?.height ?: 0) - marge)
            .coerceAtLeast((200f * resources.displayMetrics.density).toInt())
        return v.defilementVers(numero, libre)
    }

    private fun choisir(numero: Int) {
        tenue?.ranger()
        // Toucher un niveau est un effleurement (67.0.0).
        vue?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
        selection = numero
        majTout()
    }

    private fun majTout() {
        val ctx = context ?: return
        val niveaux = Chemin.NIVEAUX
        tvTotal?.text = "★ " + Chemin.total(ctx)
        tvEtapes?.text = "" + (Chemin.actuel(ctx) - 1).coerceIn(0, niveaux.size) +
            " / " + niveaux.size
        val (trouvees, cachees) = Trouvailles.compte(ctx)
        tvTrouvailles?.apply {
            visibility = if (trouvees > 0) View.VISIBLE else View.GONE
            text = "\uD83D\uDDFA\uFE0F $trouvees/$cachees"
            contentDescription = getString(R.string.chemin_trouvailles, trouvees, cachees)
        }
        mini?.poserEtape(Chemin.actuel(ctx))
        vue?.etat = VueChemin.Etat(
            etoiles = IntArray(niveaux.size) { Chemin.etoiles(ctx, it + 1) },
            ouverts = BooleanArray(niveaux.size) { Chemin.ouvert(ctx, it + 1) },
            actuel = Chemin.actuel(ctx),
            selection = selection,
            panneaux = Chemin.Monde.values().map { monde ->
                val nom = monde.nom.uppercase()
                if (Chemin.mondeOuvert(ctx, monde)) getString(
                    R.string.chemin_monde, nom, Chemin.totalDuMonde(ctx, monde), Chemin.PAR_MONDE * Chemin.etoilesMax
                ) else getString(R.string.chemin_monde_ferme, nom, monde.ordinal * Chemin.PAR_MONDE)
            }
        )
        majFiche()
    }

    private fun majFiche() {
        val ctx = context ?: return
        val niveau = Chemin.niveau(selection) ?: return
        val ouvert = Chemin.ouvert(ctx, niveau.numero)
        val etoiles = Chemin.etoiles(ctx, niveau.numero)
        tvNomJeu?.text = niveau.lieu
        cadreVignette?.apply {
            removeAllViews()
            val scene = com.example.kreyolkeyboard.VignetteJeu.scenePour(niveau.jeu.nom)
            val jeu = com.example.kreyolkeyboard.carnet.JeuCarte.JEUX
                .firstOrNull { it.nom == niveau.jeu.nom }
            visibility = if (scene == null || jeu == null) View.GONE else View.VISIBLE
            if (scene != null && jeu != null) {
                addView(com.example.kreyolkeyboard.VignetteJeu(ctx, niveau.jeu.nom, scene, jeu.couleur))
            }
        }
        val titreTheme = niveau.theme?.let { ThemesDuChemin.titre(ctx, it) }
        // L'objectif en toutes lettres, pour qui se fait lire l'écran.
        val objectif = when {
            !ouvert -> getString(R.string.chemin_ferme, niveau.numero - 1)
            titreTheme != null -> getString(
                R.string.chemin_objectif_theme, Chemin.OBJECTIF, titreTheme, getString(libellePalier(niveau.palier))
            )
            else -> getString(R.string.chemin_objectif, getString(libellePalier(niveau.palier)))
        }
        // À l'œil, l'essentiel : le jeu et sa difficulté, ou les mots à
        // trouver d'une étape à thème (la vignette y dit seule le jeu, sans
        // quoi la fiche prendrait une ligne de plus). Une étape fermée dit
        // comment l'ouvrir.
        tvObjectif?.text = if (!ouvert) objectif else listOfNotNull(
            niveau.jeu.nom.takeIf { titreTheme == null },
            getString(libellePalier(niveau.palier)),
            titreTheme?.let { getString(R.string.chemin_objectif_mots, Chemin.OBJECTIF, it) }
        ).joinToString(" · ")
        tvObjectif?.contentDescription = listOfNotNull(
            getString(R.string.chemin_etape_region, niveau.numero, niveau.monde.nom),
            niveau.jeu.nom,
            getString(R.string.chemin_pour_souffler).takeIf { niveau.pourSouffler },
            objectif
        ).joinToString(". ")
        // Les trois étoiles du niveau, gagnées ou non : on voit ce qu'il reste
        // à prendre avant de jouer, comme sur la bande de l'aperçu.
        tvMeilleur?.text = "★".repeat(etoiles) + "☆".repeat(Chemin.etoilesMax - etoiles)
        rangerLesEtoiles()
        bouton?.apply {
            // Rien à toucher sur une étape fermée : la place va à la phrase
            // qui dit comment l'ouvrir.
            visibility = if (ouvert) View.VISIBLE else View.GONE
            text = getString(if (etoiles > 0) R.string.chemin_rejouer else R.string.chemin_jouer)
            background = GradientDrawable().apply {
                cornerRadius = 24f * resources.displayMetrics.density
                setColor(rouge)
            }
        }
    }

    private fun libellePalier(palier: Chemin.Palier) = when (palier) {
        Chemin.Palier.FACILE -> R.string.niveau_facile
        Chemin.Palier.NORMALE -> R.string.niveau_normal
        Chemin.Palier.DIFFICILE -> R.string.niveau_difficile
    }

    private fun jouer() {
        val ctx = context ?: return
        val niveau = Chemin.niveau(selection) ?: return
        if (!Chemin.ouvert(ctx, niveau.numero)) return
        Chemin.lancer(ctx, niveau.numero)
        // Le voyage n'est plus dans le hub : le jeu s'ouvre dans Spiller, et
        // sa sortie revient ici (`ongletDOrigine`).
        (activity as? SettingsActivity)?.jouerUnNiveauDuChemin(niveau.jeu.nom)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Fanfare.retirer(pastille)
        pastille = null
        defilement?.removeCallbacks(bascule)
        glissement?.cancel()
        glissement = null
        mini = null
        tvRegion = null
        voile?.animate()?.cancel()
        voile = null
        tvCiel?.removeCallbacks(taireLeCiel)
        tvCiel = null
        pastilleCiel = null
        colonneDroite = null
        tenue = null
        vue = null
        vie = null
        defilement = null
        etiquette = null
        tvTitre = null
        cadreCarte = null
        tvTotal = null
        tvTrouvailles = null
        tvEtapes = null
        fiche = null
        btnChiffres = null
        rangeeTitre = null
        tvObjectif = null
        tvMeilleur = null
        bouton = null
    }

    private companion object {
        const val SELECTION = "selection"

        /**
         * Le titre du sachet d'une trouvaille : « Schatz », trésor, attesté
         * au LOD. Les titres de sachet restent en luxembourgeois dans toutes
         * les langues, comme « Dageswuert » et « Wuertduell ».
         */
        const val TITRE_SACHET = "Schatz"
    }
}
