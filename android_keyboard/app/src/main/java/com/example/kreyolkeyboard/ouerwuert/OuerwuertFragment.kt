package com.example.kreyolkeyboard.ouerwuert

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import com.example.kreyolkeyboard.cloze.ClozeData
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.recompense.Combo
import com.example.kreyolkeyboard.recompense.Etoiles
import com.example.kreyolkeyboard.recompense.JaugeEnJeu
import com.example.kreyolkeyboard.recompense.JaugeRare
import com.example.kreyolkeyboard.recompense.JaugeCombo
import com.example.kreyolkeyboard.stt.ReseauDictee
import com.example.kreyolkeyboard.table.BarreDeNiveaux
import com.example.kreyolkeyboard.table.Gerbe
import com.example.kreyolkeyboard.table.Perles
import com.example.kreyolkeyboard.table.TableDeJeu

/**
 * Fragment « Ouerwuert » : on écoute une phrase, puis on remet ses mots dans
 * l'ordre en touchant des tuiles de bois.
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
    private lateinit var tvConsigne: TextView
    private lateinit var ligne: RangsDeMots
    private lateinit var panneauTraduction: LinearLayout
    private lateinit var tvLangue: TextView
    private lateinit var tvTraduction: TextView
    private lateinit var tvMessage: TextView
    private lateinit var choix: RangsDeMots
    private lateinit var btnSuite: Button
    private lateinit var btnPasser: Button

    private var pochette: View? = null
    private var bilan: android.app.Dialog? = null
    private var reseau: ReseauDictee? = null
    private var enLigne = true

    private val couleurJeu = JeuCarte.OUERWUERT.couleur
    private val vert = Color.parseColor(Encres.VERT)

    private fun dp(v: Float): Int = TableDeJeu.dp(requireContext(), v)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val ctx = requireContext()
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
        panneauTraduction = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = dp(10f).toFloat()
                setColor(Color.parseColor("#DFF1FB"))
            }
            setPadding(dp(12f), dp(10f), dp(12f), dp(12f))
            addView(tvLangue)
            addView(tvTraduction)
        }
        val carte = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            TableDeJeu.carte(this)
            setPadding(dp(14f), dp(12f), dp(14f), dp(14f))
            addView(tvConsigne)
            addView(ligne, pleineLargeur())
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
        choix = RangsDeMots(ctx, dp(8f), centre = true)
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
        colonne.addView(btnSuite)
        btnPasser = TableDeJeu.boutonContour(
            ctx, TableDeJeu.sansEmoji(getString(R.string.sa_passer)), couleurJeu
        ).apply {
            layoutParams = pleineLargeur()
            visibility = View.GONE
            setOnClickListener { passer() }
        }
        colonne.addView(btnPasser)
        if (deuxColonnes) DeuxColonnes.repartir(colonne, enHaut = entete, aGauche = listOf(tapis))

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
        FicheComplete.couperLeSon()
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
        memoire.annonces = emptyList()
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
        peindreLeSon()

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

        tvMessage.setTextColor(when {
            c.montree -> Color.parseColor(TableDeJeu.ENCRE)
            juste -> vert
            else -> Color.parseColor(Encres.ORANGE)
        })
        tvMessage.text = when {
            c.montree -> getString(R.string.ouerwuert_montree)
            juste -> getString(R.string.ouerwuert_bravo)
            c.malPlacees.isNotEmpty() -> getString(R.string.ouerwuert_presque)
            else -> ""
        }

        choix.visibility = if (juste) View.GONE else View.VISIBLE
        choix.removeAllViews()
        p.melange.forEach { tuile ->
            choix.addView(tuileDeBois(ctx, p.mots[tuile]).apply {
                // Sa place reste vide : les autres tuiles ne bougent pas sous le doigt.
                visibility = if (tuile in c.posees) View.INVISIBLE else View.VISIBLE
                setOnClickListener { poser(tuile) }
            })
        }

        btnSuite.visibility = if (juste && !memoire.finie) View.VISIBLE else View.GONE
        btnPasser.visibility = if (juste) View.GONE else View.VISIBLE
        btnSuite.text = if (memoire.rang + 1 < total) getString(R.string.pause_phrase_suivante)
            else TableDeJeu.sansEmoji(getString(R.string.sa_voir_le_resultat))
    }

    /** Le bouton 🔊, ou la traduction quand la phrase ne peut pas s'entendre. */
    private fun peindreLeSon() {
        val ctx = context ?: return
        val c = memoire.chantier ?: return
        val entend = sEntend(ctx, c.phrase)
        btnEcouter.visibility = if (entend) View.VISIBLE else View.GONE
        btnEcouter.text = getString(if (memoire.ecoutee) R.string.ecouter_encore else R.string.ecouter_libre)
        // Plein tant qu'on n'a pas écouté : c'est par là que la phrase commence.
        val plein = !memoire.ecoutee && !c.juste
        btnEcouter.textSize = if (plein) 17f else 14f
        btnEcouter.setTextColor(if (plein) Color.WHITE else couleurJeu)
        btnEcouter.background = GradientDrawable().apply {
            cornerRadius = dp(28f).toFloat()
            setColor(if (plein) couleurJeu else Color.WHITE)
            setStroke(dp(1.5f), couleurJeu)
        }
        btnEcouter.minimumHeight = dp(if (plein) 56f else 48f)
        tvConsigne.text = getString(if (entend) R.string.ouerwuert_consigne else R.string.ouerwuert_consigne_sans_son)
        val traduction = c.phrase.traduction(getString(R.string.langue_traductions))
        panneauTraduction.visibility = if (traduction != null && (c.juste || !entend)) View.VISIBLE else View.GONE
        if (traduction != null) {
            tvLangue.setText(when (traduction.first) {
                "de" -> R.string.pause_en_allemand
                "en" -> R.string.pause_en_anglais
                else -> R.string.pause_en_francais
            })
            tvTraduction.text = traduction.second
        }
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

    private fun caseVide(ctx: Context) = View(ctx).apply {
        layoutParams = ViewGroup.LayoutParams(dp(56f), dp(48f))
        background = TableDeJeu.creux(ctx)
        contentDescription = getString(R.string.ouerwuert_place_libre)
    }

    private fun motPose(ctx: Context, c: Chantier, i: Int, tuile: Int, juste: Boolean): View {
        val mot = c.phrase.mots[tuile]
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
            if (!juste) setOnClickListener { reprendreLeMot(i) }
        }
    }

    // --- Les coups ---------------------------------------------------------

    private fun ecouter() {
        val ctx = context ?: return
        val p = phrase ?: return
        FicheComplete.jouerPhrase(ctx, p.son, btnEcouter, surEchec = {
            // La phrase reste jouable : sa traduction prend la place de la voix.
            if (isAdded && rootView != null && phrase === p) {
                memoire.sonManque = true
                peindreLeSon()
            }
        }) {
            if (isAdded && rootView != null && phrase === p) {
                memoire.ecoutee = true
                peindreLeSon()
            }
        }
    }

    private fun poser(tuile: Int) {
        val ctx = context ?: return
        val c = memoire.chantier ?: return
        val dejaRatee = c.ratee
        val case = c.poser(tuile)
        if (case < 0) return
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
        FicheComplete.couperLeSon()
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
        if (rootView != null) peindreLeSon()
    }

    override fun onPause() {
        super.onPause()
        FicheComplete.couperLeSon()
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
    }
}
