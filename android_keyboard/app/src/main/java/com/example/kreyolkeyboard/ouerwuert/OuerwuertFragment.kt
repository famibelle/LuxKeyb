package com.example.kreyolkeyboard.ouerwuert

import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.kreyolkeyboard.DeuxColonnes
import com.example.kreyolkeyboard.Encres
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.applicatifDansLaLangue
import com.example.kreyolkeyboard.carnet.BilanPartie
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.FicheComplete
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.carnet.Pochette
import com.example.kreyolkeyboard.carnet.Sensations
import com.example.kreyolkeyboard.carnet.SonDuMot
import com.example.kreyolkeyboard.chemin.Chemin
import com.example.kreyolkeyboard.cloze.ClozeData
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.recompense.Combo
import com.example.kreyolkeyboard.recompense.Etoiles
import com.example.kreyolkeyboard.recompense.JaugeEnJeu
import com.example.kreyolkeyboard.recompense.JaugeRare
import com.example.kreyolkeyboard.recompense.JaugeCombo
import com.example.kreyolkeyboard.stt.ReseauDictee
import com.example.kreyolkeyboard.table.BarreDeNiveaux
import com.example.kreyolkeyboard.table.BoutonQuiSeRemplit
import com.example.kreyolkeyboard.table.Gerbe
import com.example.kreyolkeyboard.table.Glisser
import com.example.kreyolkeyboard.table.Perles
import com.example.kreyolkeyboard.table.TableDeJeu

/**
 * Fragment « Ouerwuert » : on écoute une phrase, puis on remet ses mots dans
 * l'ordre en touchant des tuiles de bois, ou en les glissant à leur place.
 *
 * L'ordre des mots luxembourgeois est souple : c'est la voix qui dit lequel
 * est le bon. Sans réseau ni son gardé, la traduction la remplace, pour que
 * le jeu ne dépende jamais d'une connexion. Le son ne part qu'au toucher de
 * 🔊, comme partout ailleurs (politique de confidentialité).
 */
class OuerwuertFragment : Fragment() {

    /** Ce qui doit survivre à une rotation : la partie, pas l'écran. */
    class Partie : ViewModel() {
        var difficulte = CrosswordDifficulty.FACILE
        var phrases: List<Phrase> = emptyList()
        var rang = 0
        var chantier: Chantier? = null
        var ecoutee = false
        /** Le son de la phrase n'est pas venu : sa traduction le remplace. */
        var sonManque = false
        /** Les mots de la phrase se sont montrés : ils ne se cachent plus. */
        var motsVus = false
        /** En facile, le joueur a demandé la traduction avant de finir. */
        var traductionVue = false
        val etats = mutableListOf<Perles.Etat>()
        var combo = Combo.Etat()
        var serieMax = 0
        var score = 0
        var annonces: List<String> = emptyList()
        val gagnes = linkedSetOf<String>()
        val neuves = mutableSetOf<String>()
        var finie = false
        var bilanFerme = false
        var etoiles = 0
        var record = false
        /** Ce que la partie finie a versé dans la jauge des cartes rares. */
        var gain: JaugeRare.Gain? = null
        var bouquet = 0
        var enAttente = false
        var demande = 0
        /** Le mot touché dans la phrase trouvée ou sa traduction. */
        var touche: MotTouche? = null
        /** Les secondes passées sur la phrase trouvée, sur [SECONDES]. */
        var secondes = 0
    }

    private val memoire by lazy { ViewModelProvider(this)[Partie::class.java] }
    private val phrase get() = memoire.phrases.getOrNull(memoire.rang)

    private var rootView: ScrollView? = null
    private lateinit var boutonCarnet: TextView
    private lateinit var barreNiveaux: LinearLayout
    private lateinit var tvProgres: TextView
    private lateinit var tvScore: TextView
    private lateinit var perles: Perles
    private lateinit var jauge: JaugeCombo
    private lateinit var jaugeRare: JaugeEnJeu
    private lateinit var tapis: LinearLayout
    /** Le tapis des tuiles : [tapis] lui-même, sauf sur une tablette couchée. */
    private lateinit var tapisChoix: LinearLayout
    private lateinit var btnEcouter: Button
    private lateinit var carte: LinearLayout
    private lateinit var tvConsigne: TextView
    private lateinit var ligne: RangsDeMots
    private lateinit var panneauTraduction: LinearLayout
    private lateinit var btnTraduction: Button
    private lateinit var tvLangue: TextView
    private lateinit var tvTraduction: TextView
    /** La traduction dont les mots se touchent ; [tvTraduction] sinon. */
    private lateinit var motsTraduits: RangsDeMots
    private lateinit var tvMessage: TextView
    private lateinit var choix: RangsDeMots
    private lateinit var btnSuite: Button
    private lateinit var fondSuite: BoutonQuiSeRemplit
    private lateinit var btnPasser: Button

    private var pochette: View? = null
    private var bilan: android.app.Dialog? = null
    private var reseau: ReseauDictee? = null
    private var enLigne = true

    /** La part du son déjà chargée, de 0 à 1 ; `null` quand rien ne se charge. */
    private var chargement: Float? = null
    /** Le numéro du dernier chargement : un plus ancien n'efface pas la barre. */
    private var essaiSon = 0
    /** Le remplissage du bouton 🔊, tant qu'il montre [chargement]. */
    private var remplissage: ClipDrawable? = null
    /** La case que vise la tuile qu'on glisse, ou -1. */
    private var visee = -1
    /** Les tuiles à l'écran montrent leur dos (voir [motsCaches]). */
    private var surLeDos = false

    private val horloge = Handler(Looper.getMainLooper())
    private val tic = Runnable { battre() }

    private val couleurJeu = JeuCarte.OUERWUERT.couleur
    private val vert = Color.parseColor(Encres.VERT)

    private fun dp(v: Float): Int = TableDeJeu.dp(requireContext(), v)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val ctx = requireContext()
        // Un niveau du chemin s'ouvre à sa difficulté.
        if (savedInstanceState == null) Chemin.difficulteDemandee(ctx, PREFIXE)
            ?.let { memoire.difficulte = CrosswordDifficulty.fromLevel(it) }
        val colonne = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16f), dp(4f), dp(16f), dp(16f))
            clipChildren = false
        }

        boutonCarnet = Pochette.bouton(this, couleurJeu, petit = true)
        val barreDuHaut = TableDeJeu.enTete(
            ctx, "🎧 Ouerwuert", couleurJeu, boutonCarnet,
            regles = { TableDeJeu.montrerRegles(ctx, texteDesRegles()) },
            nouvelle = { nouvellePartie() },
            retour = SettingsActivity.retourAuHub(this)
        )
        jaugeRare = JaugeEnJeu(this, barreDuHaut)
        colonne.addView(barreDuHaut)

        barreNiveaux = BarreDeNiveaux.creer(ctx) { niveau ->
            if (niveau != memoire.difficulte || memoire.finie) {
                memoire.difficulte = niveau
                nouvellePartie()
            }
        }
        colonne.addView(barreNiveaux)

        tvProgres = compteur(ctx)
        perles = Perles(ctx, couleurJeu)
        tvScore = compteur(ctx, gras = true)
        colonne.addView(TableDeJeu.ligneProgression(ctx, tvProgres, perles, tvScore))

        jauge = JaugeCombo(ctx, couleurJeu)
        colonne.addView(jauge, pleineLargeur().apply { bottomMargin = dp(12f) })

        btnEcouter = TableDeJeu.boutonContour(ctx, "", couleurJeu).apply {
            layoutParams = pleineLargeur().apply { bottomMargin = dp(12f) }
            setOnClickListener { ecouter() }
        }
        tvConsigne = TextView(ctx).apply {
            textSize = 14f
            setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
            setPadding(0, 0, 0, dp(10f))
        }
        ligne = RangsDeMots(ctx, dp(8f), centre = false)
        tvLangue = TextView(ctx).apply {
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
        }
        tvTraduction = TextView(ctx).apply {
            textSize = 16f
            setTextColor(Color.parseColor(TableDeJeu.ENCRE))
            setLineSpacing(0f, 1.15f)
        }
        btnTraduction = TableDeJeu.boutonContour(ctx, getString(R.string.ouerwuert_voir_traduction), couleurJeu).apply {
            visibility = View.GONE
            setOnClickListener { memoire.traductionVue = true; peindreLeSon() }
        }
        motsTraduits = RangsDeMots(ctx, 0, centre = false).apply {
            // Le premier mot s'aligne sur « En français » malgré sa marge.
            layoutParams = pleineLargeur().apply { marginStart = -dp(4f) }
        }
        panneauTraduction = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = dp(10f).toFloat()
                setColor(Color.parseColor("#DFF1FB"))
            }
            setPadding(dp(12f), dp(10f), dp(12f), dp(12f))
            addView(tvLangue)
            addView(tvTraduction)
            addView(motsTraduits)
            clipToPadding = false
        }
        carte = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            clipChildren = false
            clipToPadding = false
            TableDeJeu.carte(this)
            setPadding(dp(14f), dp(12f), dp(14f), dp(14f))
            addView(tvConsigne)
            addView(ligne, pleineLargeur())
            addView(btnTraduction, pleineLargeur().apply { topMargin = dp(12f) })
            addView(panneauTraduction, pleineLargeur().apply { topMargin = dp(12f) })
        }
        tvMessage = TextView(ctx).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            minimumHeight = dp(56f)
            setPadding(dp(4f), dp(6f), dp(4f), dp(6f))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        // Au-dessus de la carte : une tuile glissée passe devant la phrase.
        choix = RangsDeMots(ctx, dp(8f), centre = true).apply { elevation = dp(2f).toFloat() }
        // Tablette couchée : la phrase à gauche, les tuiles à droite.
        val deuxColonnes = DeuxColonnes.actives(ctx)
        val entete = (0 until colonne.childCount).map { colonne.getChildAt(it) }
        tapis = unTapis(ctx).apply {
            addView(btnEcouter)
            addView(carte, pleineLargeur())
        }
        tapisChoix = if (deuxColonnes) unTapis(ctx) else tapis
        tapisChoix.addView(tvMessage, pleineLargeur())
        tapisChoix.addView(choix, pleineLargeur())
        colonne.addView(tapis)
        if (deuxColonnes) colonne.addView(tapisChoix)

        btnSuite = TableDeJeu.boutonPlein(ctx, "", couleurJeu).apply {
            visibility = View.GONE
            setOnClickListener { if (memoire.finie) nouvellePartie() else continuer() }
        }
        fondSuite = BoutonQuiSeRemplit(btnSuite, couleurJeu)
        btnSuite.background = fondSuite
        colonne.addView(btnSuite)
        btnPasser = TableDeJeu.boutonContour(
            ctx, TableDeJeu.sansEmoji(getString(R.string.sa_passer)), couleurJeu
        ).apply {
            layoutParams = pleineLargeur()
            visibility = View.GONE
            setOnClickListener { passer() }
        }
        colonne.addView(btnPasser)
        if (deuxColonnes) {
            DeuxColonnes.repartir(colonne, enHaut = entete, aGauche = listOf(tapis))
            // Une tuile passe d'une colonne à l'autre sans être rognée.
            listOf(tapis, tapisChoix).forEach { t ->
                (t.parent as? ViewGroup)?.let { it.clipChildren = false; (it.parent as? ViewGroup)?.clipChildren = false }
            }
        }

        return ScrollView(ctx).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor(TableDeJeu.PAPIER))
            addView(colonne)
            this@OuerwuertFragment.rootView = this
            // Comme les autres jeux : ce post() peut passer après un
            // changement d'onglet, le fragment n'étant plus attaché.
            post {
                if (isAdded && this@OuerwuertFragment.rootView != null) {
                    if (memoire.chantier == null || memoire.enAttente) nouvellePartie() else reprendre()
                }
            }
        }
    }

    private fun compteur(ctx: Context, gras: Boolean = false) = TextView(ctx).apply {
        textSize = 14f
        maxLines = 1
        setTextColor(Color.parseColor(if (gras) TableDeJeu.ENCRE else TableDeJeu.ENCRE_ATTENUEE))
        if (gras) setTypeface(null, Typeface.BOLD)
    }

    private fun unTapis(ctx: Context) = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        // Une tuile qu'on glisse sort de sa rangée.
        clipChildren = false
        clipToPadding = false
        layoutParams = pleineLargeur().apply { bottomMargin = dp(12f) }
        TableDeJeu.poserTapis(this, couleurJeu)
    }

    private fun pleineLargeur() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    )

    private fun texteDesRegles(): String =
        getString(R.string.ouerwuert_regles) +
            "\n\n" + getString(R.string.combo_regle) +
            "\n\n" + getString(R.string.etoiles_regle) +
            "\n\n" + getString(R.string.sa_phrases_extraites_des_corpus) +
            ClozeData.attribution(requireContext())

    private fun anime(ctx: Context) = !Pochette.animationsReduites(ctx)

    // --- La partie ---------------------------------------------------------

    /** Tire une partie hors du fil principal : la première lit deux actifs. */
    private fun nouvellePartie() {
        val ctx = context ?: return
        couperLeSon()
        enleverPochette()
        fermerLeBilan()
        memoire.enAttente = true
        val demande = ++memoire.demande
        val niveau = memoire.difficulte
        marquerLeNiveau()
        tapis.visibility = View.INVISIBLE
        tapisChoix.visibility = View.INVISIBLE
        btnSuite.visibility = View.GONE
        btnPasser.visibility = View.GONE
        val fond = ctx.applicatifDansLaLangue()
        val reseauLa = enLigne
        val principal = Handler(Looper.getMainLooper())
        Thread {
            val tirees = OuerwuertData.tirer(OuerwuertData.charger(fond), niveau) {
                reseauLa || FicheComplete.phraseGardee(fond, it.son)
            }
            // Le sens du mot se lit dès la première phrase juste.
            TranslationDictionary.charger(fond)
            principal.post {
                if (isAdded && rootView != null && demande == memoire.demande) commencer(tirees)
            }
        }.start()
    }

    private fun commencer(tirees: List<Phrase>) {
        memoire.apply {
            enAttente = false
            phrases = tirees
            rang = 0
            etats.clear()
            combo = Combo.Etat()
            serieMax = 0
            score = 0
            annonces = emptyList()
            gagnes.clear()
            neuves.clear()
            finie = false
            bilanFerme = false
            bouquet = 0
            gain = null
        }
        jaugeRare.nouvelle()
        Pochette.rafraichir(boutonCarnet, requireContext())
        if (tirees.isEmpty()) {
            // Un actif absent se dit : pas de phrases de secours, qui feraient
            // passer une livraison cassée pour un jeu.
            memoire.chantier = null
            tapis.visibility = View.VISIBLE
            btnEcouter.visibility = View.GONE
            tvConsigne.text = getString(R.string.fuedem_illisible)
            panneauTraduction.visibility = View.GONE
            btnTraduction.visibility = View.GONE
            ligne.removeAllViews()
            choix.removeAllViews()
            return
        }
        ouvrirLaPhrase()
    }

    private fun ouvrirLaPhrase() {
        memoire.chantier = Chantier(memoire.phrases[memoire.rang])
        memoire.ecoutee = false
        memoire.sonManque = false
        memoire.motsVus = false
        memoire.traductionVue = false
        memoire.annonces = emptyList()
        memoire.touche = null
        memoire.secondes = 0
        peindre()
        jauge.montrer(memoire.combo, anime = false)
        rootView?.smoothScrollTo(0, 0)
    }

    private fun reprendre() {
        marquerLeNiveau()
        Pochette.rafraichir(boutonCarnet, requireContext())
        if (!memoire.finie) jaugeRare.reprendre(pointsPromis())
        peindre()
        jauge.montrer(memoire.combo, anime = false, annonces = memoire.annonces)
        if (memoire.finie) {
            // La pochette ne se rouvre pas : ses cartes sont au carnet.
            if (memoire.bilanFerme) proposerDeRejouer() else montrerLeBilan()
        }
    }

    private fun marquerLeNiveau() = BarreDeNiveaux.marquer(barreNiveaux, memoire.difficulte, couleurJeu, PREFIXE)

    private fun sEntend(ctx: Context, p: Phrase) =
        !memoire.sonManque && (enLigne || FicheComplete.phraseGardee(ctx, p.son))

    /**
     * Après le niveau facile, on écoute avant de lire : les mots restent
     * retournés jusqu'à ce que la voix commence. Une phrase qui ne peut pas
     * s'entendre les montre tout de suite.
     */
    private fun motsCaches(ctx: Context, c: Chantier) =
        memoire.difficulte != CrosswordDifficulty.FACILE && !memoire.motsVus && !memoire.ecoutee &&
            !c.juste && sEntend(ctx, c.phrase)

    /** Redessine tout l'écran d'après la partie. */
    private fun peindre() {
        val ctx = context ?: return
        val c = memoire.chantier ?: return
        val p = c.phrase
        val juste = c.juste
        tapis.visibility = View.VISIBLE
        tapisChoix.visibility = View.VISIBLE

        val total = memoire.phrases.size
        tvProgres.text = getString(R.string.ouerwuert_progression, memoire.rang + 1, total)
        tvScore.text = "${memoire.score} / $total"
        perles.montrer(
            memoire.etats + List(total - memoire.etats.size) { Perles.Etat.A_VENIR },
            if (juste) -1 else memoire.rang
        )
        val dosAvant = surLeDos
        surLeDos = motsCaches(ctx, c)
        if (!surLeDos) memoire.motsVus = true
        peindreLeSon()

        visee = -1
        ligne.removeAllViews()
        c.posees.forEachIndexed { i, tuile ->
            ligne.addView(if (tuile == null) caseVide(ctx) else motPose(ctx, c, i, tuile, juste))
        }
        ligne.addView(TextView(ctx).apply {
            text = p.fin
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(TableDeJeu.ENCRE))
        })

        poserLesMotsTraduits(c)
        eclairer()

        choix.visibility = if (juste) View.GONE else View.VISIBLE
        choix.removeAllViews()
        if (surLeDos) p.tuiles.forEach { _ -> choix.addView(tuileRetournee(ctx)) }
        else p.melange.forEach { tuile ->
            choix.addView(tuileDeBois(ctx, p.tuiles[tuile]).apply {
                // Sa place reste vide : les autres tuiles ne bougent pas sous le doigt.
                visibility = if (tuile in c.posees) View.INVISIBLE else View.VISIBLE
                glissable(this, tuile) { poser(tuile) }
            })
        }

        if (dosAvant && !surLeDos && !juste && anime(ctx)) (0 until choix.childCount).forEach { i ->
            choix.getChildAt(i).apply {
                scaleX = 0f
                animate().scaleX(1f).setStartDelay(i * 40L).setDuration(180).start()
            }
        }

        btnSuite.visibility = if (juste && !memoire.finie) View.VISIBLE else View.GONE
        btnPasser.visibility = if (juste) View.GONE else View.VISIBLE
        btnSuite.text = if (memoire.rang + 1 < total) getString(R.string.pause_phrase_suivante)
            else TableDeJeu.sansEmoji(getString(R.string.sa_voir_le_resultat))
        peindreLeCompte()
    }

    // --- Les mots qui se répondent -----------------------------------------

    /** Les liens de la phrase affichée ; aucun avant la réponse, ils la donneraient. */
    private fun liens(): List<Lien> {
        val c = memoire.chantier ?: return emptyList()
        if (!c.juste) return emptyList()
        val langue = c.phrase.traduction(getString(R.string.langue_traductions))?.first
        return c.phrase.liens[langue].orEmpty()
    }

    private fun morceaux(p: Phrase): List<Morceau> =
        p.traduction(getString(R.string.langue_traductions))
            ?.let { (langue, texte) -> LiensDeMots.morceaux(texte, langue) }.orEmpty()

    /** Chaque mot de la traduction devient touchable ; « l' » reste collé à « armoire ». */
    private fun poserLesMotsTraduits(c: Chantier) {
        val ctx = context ?: return
        val relies = liens().isNotEmpty()
        tvTraduction.visibility = if (relies) View.GONE else View.VISIBLE
        motsTraduits.visibility = if (relies) View.VISIBLE else View.GONE
        motsTraduits.removeAllViews()
        if (!relies) return
        var groupe: LinearLayout? = null
        morceaux(c.phrase).forEachIndexed { i, m ->
            val parent = groupe?.takeIf { m.colle } ?: LinearLayout(ctx).also { motsTraduits.addView(it); groupe = it }
            parent.addView(TextView(ctx).apply {
                text = m.texte
                textSize = 16f
                gravity = Gravity.CENTER
                minHeight = dp(40f)
                setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                setOnClickListener { toucher(MotTouche(false, i)) }
            })
        }
    }

    private fun vuesTraduites() = (0 until motsTraduits.childCount).flatMap { g ->
        (motsTraduits.getChildAt(g) as ViewGroup).let { mots -> (0 until mots.childCount).map { mots.getChildAt(it) as TextView } }
    }

    private fun toucher(mot: MotTouche) {
        memoire.touche = mot.takeIf { it != memoire.touche }
        // On regarde la phrase : elle ne part pas sous les yeux du joueur.
        relancerLeCompte()
        eclairer()
    }

    /** Éclaire le mot touché et ses équivalents, et le dit sous la phrase. */
    private fun eclairer() {
        val ctx = context ?: return
        val c = memoire.chantier ?: return
        val liens = liens()
        val touche = memoire.touche.takeIf { liens.isNotEmpty() }
        val lien = touche?.let { LiensDeMots.lien(liens, it) }
        if (liens.isNotEmpty()) {
            c.phrase.mots.indices.forEach { i ->
                val seul = lien == null && touche == MotTouche(true, i)
                habiller(ctx, ligne.getChildAt(i) as Button, c.montree, touche != null, lien != null && i in lien.mots, seul)
            }
            vuesTraduites().forEachIndexed { i, v ->
                val seul = lien == null && touche == MotTouche(false, i)
                val allume = lien != null && i in lien.traduits
                v.isSelected = allume || seul
                val groupe = v.parent as ViewGroup
                val rang = groupe.indexOfChild(v)
                val suivi = rang < groupe.childCount - 1
                v.background = when {
                    seul -> InsetDrawable(pointille(ctx), 0, dp(5f), 0, dp(5f))
                    // « Aujourd'hui » compte deux morceaux : éclairés ensemble, ils ne font qu'un.
                    allume -> surligne(rang > 0 && i - 1 in lien!!.traduits, suivi && i + 1 in lien!!.traduits)
                    else -> null
                }
                // Un fond peut reprendre le rembourrage : on le redonne.
                v.setPadding(if (rang > 0) 0 else dp(4f), 0, if (suivi) 0 else dp(4f), 0)
            }
        }
        peindreLeMessage(c, liens.isNotEmpty(), touche, lien)
    }

    /** La tuile du mot [allume], celle qui n'a pas d'équivalent ([seul]), ou celles qui s'effacent. */
    private fun habiller(ctx: Context, v: Button, montree: Boolean, choix: Boolean, allume: Boolean, seul: Boolean) {
        v.isSelected = allume || seul
        v.background = when {
            seul -> pointille(ctx)
            choix && !allume -> TableDeJeu.tuile(ctx, Color.parseColor(if (montree) "#FAF1DE" else "#DCEBDD"))
            montree -> TableDeJeu.bois(ctx)
            else -> TableDeJeu.tuile(ctx, vert)
        }
        v.setTextColor(when {
            seul -> Color.parseColor(TableDeJeu.ENCRE)
            montree -> Color.parseColor(TableDeJeu.ENCRE_BOIS)
            choix && !allume -> Color.parseColor("#2F5B32")
            else -> Color.WHITE
        })
        v.foreground = if (allume) GradientDrawable().apply {
            cornerRadius = dp(8f).toFloat()
            setStroke(dp(2.5f), Color.parseColor(TableDeJeu.ENCRE))
        } else null
        v.setPadding(dp(12f), dp(4f), dp(12f), dp(7f))
    }

    /** Le fond d'un mot éclairé de la traduction, droit du côté où il en touche un autre. */
    private fun surligne(colleAvant: Boolean, colleApres: Boolean): LayerDrawable {
        val r = dp(6f).toFloat()
        val g = if (colleAvant) 0f else r
        val d = if (colleApres) 0f else r
        fun fond(couleur: Int) = GradientDrawable().apply {
            cornerRadii = floatArrayOf(g, g, d, d, d, d, g, g)
            setColor(couleur)
        }
        return LayerDrawable(arrayOf(fond(vert), fond(Color.parseColor("#7FE08A")))).apply {
            setLayerInset(0, 0, dp(5f), 0, dp(5f))
            setLayerInset(1, 0, dp(5f), 0, dp(7f))
        }
    }

    private fun pointille(ctx: Context) = GradientDrawable().apply {
        cornerRadius = TableDeJeu.dp(ctx, 6f).toFloat()
        setColor(Color.WHITE)
        setStroke(dp(1.5f), Color.parseColor(TableDeJeu.ENCRE_ATTENUEE), dp(5f).toFloat(), dp(3f).toFloat())
    }

    private fun peindreLeMessage(c: Chantier, relies: Boolean, touche: MotTouche?, lien: Lien?) {
        val encre = Color.parseColor(TableDeJeu.ENCRE)
        tvMessage.setTextColor(when {
            touche != null -> if (lien == null) encre else vert
            c.montree -> encre
            c.juste -> vert
            else -> Color.parseColor(Encres.ORANGE)
        })
        // La phrase trouvée porte sa majuscule, comme à l'écran.
        val mots = c.phrase.mots.mapIndexed { i, m -> if (i == 0) m.replaceFirstChar { it.uppercaseChar() } else m }
        val titre = when {
            touche != null -> {
                val traduits = morceaux(c.phrase).map { it.mot }
                if (lien != null) LiensDeMots.citer(mots, lien.mots) + " = " + LiensDeMots.citer(traduits, lien.traduits)
                else if (touche.dansLaPhrase) mots[touche.rang] else traduits[touche.rang]
            }
            c.montree -> getString(R.string.ouerwuert_montree)
            c.juste -> getString(R.string.ouerwuert_bravo)
            c.malPlacees.isNotEmpty() -> getString(R.string.ouerwuert_presque)
            else -> ""
        }
        if (!relies) {
            tvMessage.text = titre
            return
        }
        val aide = getString(when {
            touche == null -> R.string.ouerwuert_toucher_un_mot
            lien == null -> R.string.ouerwuert_sans_equivalent
            else -> R.string.ouerwuert_toucher_un_autre
        })
        tvMessage.text = SpannableStringBuilder("$titre\n$aide").apply {
            val debut = titre.length + 1
            setSpan(RelativeSizeSpan(14f / 16f), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            setSpan(ForegroundColorSpan(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE)), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    // --- La phrase suivante, toute seule -------------------------------------

    /**
     * La phrase trouvée laisse la place au bout de [SECONDES]. Pas la
     * dernière, qui ouvre les cartes, ni avec un lecteur d'écran, qui a
     * besoin de son temps.
     */
    private fun compteEnCours(): Boolean {
        if (memoire.chantier?.juste != true || memoire.enAttente || memoire.finie) return false
        if (memoire.rang + 1 >= memoire.phrases.size) return false
        val acces = context?.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
        return acces?.isTouchExplorationEnabled != true
    }

    private fun relancerLeCompte() {
        memoire.secondes = 0
        reprendreLeCompte()
    }

    private fun reprendreLeCompte() {
        horloge.removeCallbacks(tic)
        if (isResumed && compteEnCours()) horloge.postDelayed(tic, 1_000)
        peindreLeCompte()
    }

    private fun battre() {
        val vue = rootView ?: return
        if (!isResumed || !compteEnCours()) return
        // Les règles ouvertes ou un son qui se charge arrêtent le compte.
        if (vue.hasWindowFocus() && chargement == null) memoire.secondes++
        if (memoire.secondes >= SECONDES) continuer() else reprendreLeCompte()
    }

    private fun peindreLeCompte() {
        if (rootView != null) fondSuite.montrer(memoire.secondes, if (compteEnCours()) SECONDES else 0)
    }

    /** Le bouton 🔊, ou la traduction quand la phrase ne peut pas s'entendre. */
    private fun peindreLeSon() {
        val ctx = context ?: return
        val c = memoire.chantier ?: return
        // La voix commence, ou ne viendra pas : les mots se retournent.
        if (surLeDos && !motsCaches(ctx, c)) { peindre(); return }
        val entend = sEntend(ctx, c.phrase)
        btnEcouter.visibility = if (entend) View.VISIBLE else View.GONE
        val charge = chargement
        btnEcouter.text = when {
            charge != null -> "🔊 " + getString(R.string.act_chargement)
            memoire.ecoutee -> getString(R.string.ecouter_encore)
            else -> getString(R.string.ecouter_libre)
        }
        // Plein tant qu'on n'a pas écouté : c'est par là que la phrase commence.
        val plein = !memoire.ecoutee && !c.juste
        btnEcouter.textSize = if (plein) 17f else 14f
        btnEcouter.setTextColor(if (plein && charge == null) Color.WHITE else couleurJeu)
        if (charge != null) montrerLeChargement(charge) else {
            remplissage = null
            btnEcouter.background = pilule(if (plein) couleurJeu else Color.WHITE, contour = true)
        }
        btnEcouter.minimumHeight = dp(if (plein) 56f else 48f)
        tvConsigne.text = getString(when {
            surLeDos -> R.string.ouerwuert_consigne_cachee
            entend -> R.string.ouerwuert_consigne
            else -> R.string.ouerwuert_consigne_sans_son
        }) + if (c.phrase.intrus != null && !surLeDos) " " + getString(R.string.ouerwuert_mot_en_trop) else ""
        val traduction = c.phrase.traduction(getString(R.string.langue_traductions))
        val traduite = traduction != null && (c.juste || !entend || memoire.traductionVue)
        panneauTraduction.visibility = if (traduite) View.VISIBLE else View.GONE
        btnTraduction.visibility =
            if (traduction != null && !traduite && memoire.difficulte == CrosswordDifficulty.FACILE) View.VISIBLE
            else View.GONE
        if (traduction != null) {
            tvLangue.setText(when (traduction.first) {
                "de" -> R.string.pause_en_allemand
                "en" -> R.string.pause_en_anglais
                else -> R.string.pause_en_francais
            })
            tvTraduction.text = traduction.second
        }
    }

    private fun pilule(fond: Int, contour: Boolean) = GradientDrawable().apply {
        cornerRadius = dp(28f).toFloat()
        setColor(fond)
        if (contour) setStroke(dp(1.5f), couleurJeu)
    }

    /**
     * Le bouton 🔊 se remplit de gauche à droite à mesure que le son arrive.
     * Un filet se voit dès le toucher : sur un réseau lent, joindre lod.lu
     * prend déjà du temps.
     */
    private fun montrerLeChargement(part: Float) {
        val ctx = context ?: return
        val niveau = (10_000 * part.coerceIn(0.06f, 1f)).toInt()
        val barre = remplissage
        if (barre == null) {
            remplissage = ClipDrawable(
                pilule(TableDeJeu.teinte(couleurJeu, 0.3f), contour = false), Gravity.START, ClipDrawable.HORIZONTAL
            ).also {
                btnEcouter.background = LayerDrawable(
                    arrayOf(pilule(Color.WHITE, contour = false), it, pilule(Color.TRANSPARENT, contour = true))
                )
                it.level = niveau
            }
        } else if (anime(ctx)) {
            ObjectAnimator.ofInt(barre, "level", barre.level, niveau).setDuration(200).start()
        } else barre.level = niveau
    }

    private fun suivreLeChargement(part: Float?) {
        chargement = part
        if (rootView != null) peindreLeSon()
    }

    /** Coupe le son, et le chargement en cours s'il y en a un. */
    private fun couperLeSon() {
        FicheComplete.couperLeSon()
        essaiSon++
        suivreLeChargement(null)
    }

    private fun tuileDeBois(ctx: Context, mot: String) = Button(ctx).apply {
        text = mot
        textSize = 18f
        isAllCaps = false
        setTypeface(null, Typeface.BOLD)
        stateListAnimator = null
        minWidth = dp(48f); minimumWidth = dp(48f)
        minHeight = dp(48f); minimumHeight = dp(48f)
        background = TableDeJeu.bois(ctx)
        setTextColor(Color.parseColor(TableDeJeu.ENCRE_BOIS))
        setPadding(dp(12f), dp(4f), dp(12f), dp(7f))
    }

    /** Un mot encore caché. Toutes de même largeur : la longueur du mot ne se devine pas. */
    private fun tuileRetournee(ctx: Context) = tuileDeBois(ctx, "?").apply {
        background = TableDeJeu.tuile(ctx, TableDeJeu.teinte(couleurJeu, 0.3f))
        setTextColor(TableDeJeu.ombre(couleurJeu))
        minWidth = dp(64f); minimumWidth = dp(64f)
        setPadding(dp(12f), dp(4f), dp(12f), dp(7f))
        contentDescription = getString(R.string.ouerwuert_mot_cache)
        // Le son ne part que du bouton 🔊 : la tuile dit seulement où aller.
        setOnClickListener {
            tvMessage.setTextColor(Color.parseColor(TableDeJeu.ENCRE))
            tvMessage.text = getString(R.string.ouerwuert_ecoutez_d_abord)
        }
    }

    private fun caseVide(ctx: Context) = View(ctx).apply {
        layoutParams = ViewGroup.LayoutParams(dp(56f), dp(48f))
        background = TableDeJeu.creux(ctx)
        contentDescription = getString(R.string.ouerwuert_place_libre)
    }

    private fun motPose(ctx: Context, c: Chantier, i: Int, tuile: Int, juste: Boolean): View {
        val mot = c.phrase.tuiles[tuile]
        return tuileDeBois(ctx, mot).apply {
            when {
                juste -> {
                    // La phrase retrouvée s'écrit comme il faut, majuscule comprise.
                    if (i == 0) text = mot.replaceFirstChar { it.uppercaseChar() }
                    // Le vert est au joueur : une phrase affichée reste en bois.
                    if (!c.montree) {
                        background = TableDeJeu.tuile(ctx, vert)
                        setTextColor(Color.WHITE)
                    }
                    isClickable = false
                    if (liens().isNotEmpty()) setOnClickListener { toucher(MotTouche(true, i)) }
                }
                i in c.malPlacees -> {
                    background = TableDeJeu.tuile(
                        ctx, Color.parseColor("#FFE3C2"), contour = Color.parseColor(Encres.ORANGE)
                    )
                    setTextColor(Color.parseColor("#7A3B00"))
                }
            }
            // Un fond peut reprendre le rembourrage : on le redonne.
            setPadding(dp(12f), dp(4f), dp(12f), dp(7f))
            if (!juste) glissable(this, tuile) { reprendreLeMot(i) }
        }
    }

    // --- Les coups ---------------------------------------------------------

    private fun ecouter() {
        val ctx = context ?: return
        val p = phrase ?: return
        // Un toucher d'impatience ne relance pas le chargement de zéro.
        if (chargement.let { it != null && it < 1f }) return
        val essai = ++essaiSon
        FicheComplete.jouerPhrase(ctx, p.son, btnEcouter, surProgres = { part ->
            if (isAdded && essai == essaiSon) suivreLeChargement(part)
        }, surEchec = {
            chargement = null
            // La phrase reste jouable : sa traduction prend la place de la voix.
            if (isAdded && rootView != null && phrase === p) {
                memoire.sonManque = true
                peindreLeSon()
            }
        }) {
            chargement = null
            if (isAdded && rootView != null && phrase === p) {
                memoire.ecoutee = true
                peindreLeSon()
                relancerLeCompte()
            }
        }
    }

    private fun poser(tuile: Int) {
        val c = memoire.chantier ?: return
        val dejaRatee = c.ratee
        val case = c.poser(tuile)
        if (case >= 0) apresLaPose(c, case, dejaRatee)
    }

    private fun apresLaPose(c: Chantier, case: Int, dejaRatee: Boolean) {
        val ctx = context ?: return
        when {
            c.montree -> montrerLaPhrase()
            c.juste -> gagner(ctx, c)
            c.pleine -> {
                // Une seule erreur compte par phrase, et elle n'ôte rien.
                if (!dejaRatee) {
                    memoire.combo = memoire.combo.apres(false)
                    jauge.montrer(memoire.combo, anime = false)
                }
                Sensations.jouer(tapis, Sensations.Geste.ESSAI_RATE)
                peindre()
            }
            else -> {
                Sensations.jouer(tapis, Sensations.Geste.LETTRE)
                peindre()
                if (anime(ctx)) Gerbe.sauter(ligne.getChildAt(case))
            }
        }
    }

    /** [vue] porte [tuile] : elle se glisse vers une case, ou se touche ([toucher]). */
    private fun glissable(vue: View, tuile: Int, toucher: () -> Unit) = Glisser.brancherLibre(
        vue,
        survol = { x, y ->
            viser(caseSous(x, y))
            // Lâchée ou reprise par le système, la tuile rend sa hauteur à la carte.
            if (x.isNaN()) monterLaPhrase(false)
        },
        lacher = { x, y -> lacher(vue, tuile, x, y) },
        toucher = toucher,
        actif = { !memoire.enAttente && memoire.chantier?.juste == false },
        prise = {
            // Un mot déjà posé passe au-dessus des tuiles restées sur la table.
            if (vue.parent === ligne) monterLaPhrase(true)
            Sensations.jouer(tapis, Sensations.Geste.LETTRE)
        }
    )

    private fun lacher(vue: View, tuile: Int, x: Float, y: Float) {
        val ctx = context ?: return
        val c = memoire.chantier ?: return
        val dejaRatee = c.ratee
        val case = caseSous(x, y)
        val origine = c.posees.indexOf(tuile)
        when {
            case >= 0 && c.poserDans(tuile, case) -> apresLaPose(c, case, dejaRatee)
            case < 0 && origine >= 0 && distance(choix, x, y) == 0f -> reprendreLeMot(origine)
            else -> Glisser.ramener(vue, anime(ctx))
        }
    }

    /** La case sous le doigt (coordonnées d'écran), ou la plus proche à un doigt près ; sinon -1. */
    private fun caseSous(x: Float, y: Float): Int {
        val n = memoire.chantier?.posees?.size ?: return -1
        if (x.isNaN() || ligne.childCount <= n) return -1
        val proche = (0 until n).minByOrNull { distance(ligne.getChildAt(it), x, y) } ?: return -1
        return if (distance(ligne.getChildAt(proche), x, y) <= dp(20f)) proche else -1
    }

    /** La distance du point à la place de [v], sans compter le glissé en cours. */
    private fun distance(v: View, x: Float, y: Float): Float {
        val parent = v.parent as? View ?: return Float.MAX_VALUE
        val o = IntArray(2).also { parent.getLocationOnScreen(it) }
        val dx = maxOf(o[0] + v.left - x, x - (o[0] + v.right), 0f)
        val dy = maxOf(o[1] + v.top - y, y - (o[1] + v.bottom), 0f)
        return kotlin.math.hypot(dx, dy)
    }

    /** Cerne la case visée, pour qu'on sache où la tuile va tomber. */
    private fun viser(case: Int) {
        if (case == visee) return
        ligne.getChildAt(visee)?.foreground = null
        visee = case
        ligne.getChildAt(case)?.foreground = GradientDrawable().apply {
            cornerRadius = dp(8f).toFloat()
            setStroke(dp(2.5f), couleurJeu)
        }
    }

    private fun monterLaPhrase(haut: Boolean) {
        val z = if (haut) dp(2f).toFloat() else 0f
        carte.translationZ = z
        // Tablette couchée : les tuiles sont dans l'autre colonne.
        if (tapisChoix !== tapis) (tapis.parent as? View)?.translationZ = z
    }

    /** Le joueur préfère une autre phrase : celle-ci s'affiche d'abord, avec son sens. */
    private fun passer() {
        val c = memoire.chantier ?: return
        if (memoire.enAttente || c.juste) return
        c.montrer()
        montrerLaPhrase()
    }

    /** Ni carte ni point ; la série s'arrête, comme pour un mot passé dans Wuertmix. */
    private fun montrerLaPhrase() {
        // Une perle vide : la phrase n'a pas été reconstituée.
        memoire.etats += Perles.Etat.A_VENIR
        memoire.combo = memoire.combo.apres(false)
        jauge.montrer(memoire.combo, anime = false)
        Sensations.jouer(tapis, Sensations.Geste.ESSAI_RATE)
        peindre()
        relancerLeCompte()
    }

    private fun reprendreLeMot(i: Int) {
        val c = memoire.chantier ?: return
        if (!c.reprendre(i)) return
        Sensations.jouer(tapis, Sensations.Geste.LETTRE)
        peindre()
    }

    private fun gagner(ctx: Context, c: Chantier) {
        val duPremierCoup = !c.ratee
        memoire.etats += if (duPremierCoup) Perles.Etat.JUSTE else Perles.Etat.APRES_ESSAI
        encarter(ctx, c.phrase.reponse)
        var geste = Sensations.Geste.MOT_TROUVE
        val avant = memoire.combo.points
        if (duPremierCoup) {
            memoire.score++
            memoire.combo = memoire.combo.apres(true)
            memoire.serieMax = maxOf(memoire.serieMax, memoire.combo.serie)
            if (Combo.palierAtteint(memoire.combo.serie)) geste = Sensations.Geste.PALIER
            if (Combo.jaugePleine(memoire.combo.serie)) carteEnPlus(ctx, c.phrase)?.let {
                encarter(ctx, it)
                memoire.annonces = listOf(getString(R.string.combo_carte_en_plus, it))
                geste = Sensations.Geste.GRAND_MOMENT
            }
        }
        peindre()
        relancerLeCompte()
        jauge.montrer(memoire.combo, anime(ctx), memoire.annonces)
        Sensations.jouer(tapis, geste)
        feter(ctx, memoire.combo.points - avant)
        if (duPremierCoup) jaugeRare.avancer(pointsPromis(), Gerbe.ENVOL) {
            Gerbe.boite((0 until ligne.childCount - 1).map { ligne.getChildAt(it) })
        }
    }

    /** Ce que la partie promet à la jauge des cartes rares, avec les étoiles déjà assurées. */
    private fun pointsPromis() = JaugeRare.pointsPour(
        BarreDeNiveaux.cle(PREFIXE, memoire.difficulte), Etoiles.pour(memoire.score, memoire.phrases.size)
    )

    /** Un autre mot de la phrase, que sa carte saura traduire sous cette forme. */
    private fun carteEnPlus(ctx: Context, p: Phrase): String? = Combo.carteEnPlus(
        propositions = p.mots.sortedByDescending { it.length }.filter {
            it.length >= 4 && SonDuMot.article(ctx, it) != null && TranslationDictionary.traduire(ctx, it) != null
        },
        reponse = p.reponse,
        dejaGagnes = memoire.gagnes,
        dansLeCarnet = { Carnet.contient(ctx, it) },
        glose = { true }
    )

    private fun feter(ctx: Context, points: Int) {
        if (!anime(ctx)) return
        val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
        ligne.post {
            if (!isAdded || rootView == null) return@post
            val mots = (0 until ligne.childCount - 1).map { ligne.getChildAt(it) }
            val boite = Gerbe.boite(mots) ?: return@post
            Gerbe.vague(mots, true)
            Gerbe.lancer(hote, boite.centerX(), boite.centerY(), Gerbe.couleursJuste(couleurJeu))
            if (points > 0) Gerbe.envoler(hote, "+$points", boite, jauge.vuePoints)
        }
    }

    private fun encarter(ctx: Context, mot: String) {
        if (Carnet.ajouter(ctx, mot, JeuCarte.OUERWUERT)) memoire.neuves.add(mot)
        memoire.gagnes.add(mot)
        Pochette.rafraichir(boutonCarnet, ctx)
    }

    private fun continuer() {
        if (memoire.chantier?.juste != true) return
        couperLeSon()
        if (memoire.rang + 1 < memoire.phrases.size) {
            memoire.rang++
            ouvrirLaPhrase()
        } else terminer()
    }

    // --- La fin ------------------------------------------------------------

    /** Les cartes d'abord, le bilan ensuite, comme dans les autres jeux. */
    private fun terminer() {
        val ctx = context ?: return
        val partie = memoire.phrases
        memoire.finie = true
        memoire.bouquet = Etoiles.bouquet(memoire.combo.serie)
        memoire.combo = memoire.combo.copy(points = memoire.combo.points + memoire.bouquet)
        memoire.etoiles = Etoiles.pour(memoire.score, partie.size)
        val cle = BarreDeNiveaux.cle(PREFIXE, memoire.difficulte)
        memoire.gain = jaugeRare.finir(JaugeRare.sources(cle, memoire.etoiles)) {
            memoire.record = Etoiles.noter(ctx, cle, memoire.etoiles)
        }
        marquerLeNiveau()
        jauge.montrer(memoire.combo, anime = false)
        btnSuite.visibility = View.GONE
        peindreLeCompte()
        Sensations.jouer(tapis, Sensations.Geste.GRILLE_FINIE)
        enleverPochette()
        Pochette.ouvrir(
            fragment = this,
            jeu = JeuCarte.OUERWUERT,
            formes = memoire.gagnes.toList(),
            neuves = HashSet(memoire.neuves),
            encoreValide = { memoire.phrases === partie },
            surVue = { pochette = it },
            surFin = { if (isAdded && memoire.phrases === partie) montrerLeBilan() }
        )
    }

    private fun montrerLeBilan() {
        val ctx = context ?: return
        val score = memoire.score
        val total = memoire.phrases.size
        val reconstituees = memoire.etats.count { it != Perles.Etat.A_VENIR }
        fermerLeBilan()
        jaugeRare.relacher()
        proposerDeRejouer()
        val lignes = mutableListOf(when {
            score == total -> getString(R.string.score_sans_faute, score, total)
            score * 2 >= total -> resources.getQuantityString(R.plurals.score_bonnes_reponses, score, score, total)
            reconstituees < total -> getString(R.string.ouerwuert_bilan_passees, score, reconstituees, total)
            else -> getString(R.string.ouerwuert_bilan_essais, score, total)
        })
        if (memoire.bouquet > 0) lignes += resources.getQuantityString(
            R.plurals.bouquet_final, memoire.bouquet, memoire.combo.serie, memoire.bouquet
        )
        val dialogue = BilanPartie.montrer(
            context = ctx,
            titre = getString(if (score * 2 >= total) R.string.sa_bravo else R.string.sa_encore_un_effort),
            message = lignes.joinToString("\n"),
            score = score,
            sur = total,
            mots = memoire.gagnes.map { BilanPartie.Mot(it, TranslationDictionary.traduire(ctx, it)) },
            etoiles = memoire.etoiles,
            record = memoire.record,
            cases = listOf(
                BilanPartie.Case("${memoire.combo.points}", getString(R.string.bilan_points)),
                BilanPartie.Case("${memoire.serieMax}", getString(R.string.bilan_meilleure_serie)),
                BilanPartie.Case("${memoire.neuves.size}", getString(R.string.fuedem_case_neuves))
            ),
            badgeRecord = true,
            confettis = memoire.etoiles >= 1,
            gain = memoire.gain,
            gainNiveau = getString(memoire.difficulte.label),
            rejouer = { if (isAdded) nouvellePartie() }
        )
        bilan = dialogue
        // Refermé par le joueur, il ne se rouvre pas à la rotation suivante ;
        // refermé par l'écran qui s'en va (voir [fermerLeBilan]), si.
        dialogue.setOnDismissListener { if (bilan === dialogue) { bilan = null; memoire.bilanFerme = true } }
    }

    private fun fermerLeBilan() {
        val ouvert = bilan
        bilan = null
        ouvert?.dismiss()
    }

    private fun proposerDeRejouer() {
        btnSuite.text = TableDeJeu.sansEmoji(getString(R.string.sa_rejouer))
        btnSuite.visibility = View.VISIBLE
    }

    private fun enleverPochette() {
        pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
        pochette = null
    }

    override fun onResume() {
        super.onResume()
        // Le 🔊 suit le réseau sous les yeux du joueur, comme dans Wuertlück.
        reseau = ReseauDictee(requireContext()) {
            enLigne = it
            if (reseau != null && rootView != null) peindreLeSon()
        }.also { enLigne = it.disponible(); it.ecouter() }
        if (rootView != null) {
            peindreLeSon()
            reprendreLeCompte()
        }
    }

    override fun onPause() {
        super.onPause()
        horloge.removeCallbacks(tic)
        couperLeSon()
        reseau?.arreter()
        reseau = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        fermerLeBilan()
        enleverPochette()
        rootView = null
    }

    private companion object {
        /**
         * La clé des étoiles : « sazmix_FACILE ». Le jeu est sorti sous le nom
         * de Sazmix ; renommer la clé effacerait les étoiles déjà gagnées.
         */
        const val PREFIXE = "sazmix"

        /** Le temps de relire une phrase trouvée avant la suivante. */
        const val SECONDES = 20
    }
}
