package com.example.kreyolkeyboard.ouerwuert

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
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
import com.example.kreyolkeyboard.cloze.ClozeData
import com.example.kreyolkeyboard.recompense.Etoiles
import com.example.kreyolkeyboard.recompense.JaugeRare
import com.example.kreyolkeyboard.table.Flux
import com.example.kreyolkeyboard.table.Gerbe
import com.example.kreyolkeyboard.table.Glisser
import com.example.kreyolkeyboard.table.PauseTraduction
import com.example.kreyolkeyboard.table.Perles
import com.example.kreyolkeyboard.table.TableDeJeu

/**
 * Ouerwuert : on entend une phrase, puis on la reconstruit en posant ses mots
 * dans l'ordre. C'est le seul jeu qui commence par l'oreille : les tuiles
 * restent retournées tant que le son n'a pas été lancé.
 *
 * Réécouter ne coûte jamais rien. Ce qui compte, c'est le nombre d'essais :
 * voir [PhraseAPoser.points].
 */
class OuerwuertFragment : Fragment() {

    /** Ce qui doit survivre à une rotation : la partie, pas l'écran. */
    class Partie : ViewModel() {
        var manche: List<PhraseAPoser> = emptyList()
        var rang = 0
        val neuves = mutableSetOf<String>()
        var finie = false
        var bilanFerme = false
        var enAttente = false
        /** La dernière manche n'a pas pu se charger, faute de connexion. */
        var panne = false
        var demande = 0
        var etoiles = 0
        var record = false
        var gain: JaugeRare.Gain? = null

        val courante: PhraseAPoser? get() = manche.getOrNull(rang)
        val points: Int get() = manche.sumOf { it.points }
    }

    private val memoire by lazy { ViewModelProvider(this)[Partie::class.java] }

    private var rootView: ScrollView? = null
    private lateinit var boutonCarnet: TextView
    private lateinit var tvProgres: TextView
    private lateinit var perles: Perles
    private lateinit var tvPoints: TextView
    private lateinit var btnEcouter: ImageView
    private lateinit var consigne: TextView
    /** Les places de la phrase, puis les tuiles à prendre. */
    private lateinit var reponse: Flux
    private lateinit var plateau: Flux
    /** La phrase entière, sa traduction et le mot gagné. */
    private lateinit var resultat: LinearLayout
    private lateinit var btnSuite: Button

    private var pochette: View? = null
    private var bilan: AlertDialog? = null

    private val couleurJeu = JeuCarte.OUERWUERT.couleur

    private fun dp(v: Float): Int = TableDeJeu.dp(requireContext(), v)

    // --- L'écran -----------------------------------------------------------

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val ctx = requireContext()
        val colonne = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16f), dp(4f), dp(16f), dp(16f))
            clipChildren = false
            clipToPadding = false
        }
        boutonCarnet = Pochette.bouton(this, couleurJeu, petit = true)
        colonne.addView(TableDeJeu.enTete(
            ctx, "👂 Ouerwuert", couleurJeu, boutonCarnet,
            regles = { TableDeJeu.montrerRegles(ctx, texteDesRegles()) },
            nouvelle = { nouvelleManche() },
            retour = SettingsActivity.retourAuHub(this)
        ))

        tvProgres = compteur(ctx)
        perles = Perles(ctx, couleurJeu)
        tvPoints = compteur(ctx).apply { setTypeface(null, Typeface.BOLD) }
        colonne.addView(TableDeJeu.ligneProgression(ctx, tvProgres, perles, tvPoints))

        val tapis = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            clipChildren = false
            clipToPadding = false
            layoutParams = pleineLargeur().apply { bottomMargin = dp(12f) }
            TableDeJeu.poserTapis(this, couleurJeu)
        }
        colonne.addView(tapis)

        btnEcouter = ImageView(ctx).apply {
            setImageResource(R.drawable.ic_ecouter)
            setPadding(dp(18f), dp(18f), dp(18f), dp(18f))
            background = RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x55FFFFFF),
                GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(couleurJeu) }, null
            )
            elevation = dp(3f).toFloat()
            contentDescription = getString(R.string.fiche_ecouter_phrase)
            setOnClickListener { ecouter() }
        }
        tapis.addView(btnEcouter, LinearLayout.LayoutParams(dp(84f), dp(84f)).apply { topMargin = dp(4f) })

        consigne = TextView(ctx).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor(TableDeJeu.ENCRE))
            minLines = 2
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            setPadding(dp(8f), dp(10f), dp(8f), dp(8f))
        }
        tapis.addView(consigne, pleineLargeur())

        reponse = Flux(ctx, dp(6f)).apply {
            setPadding(dp(8f), dp(10f), dp(8f), dp(10f))
            TableDeJeu.carte(this)
        }
        tapis.addView(reponse, pleineLargeur())
        plateau = Flux(ctx, dp(6f)).apply {
            setPadding(dp(8f), dp(14f), dp(8f), dp(4f))
            // La phrase posée prend à peu près la place des tuiles à prendre :
            // on la réserve, pour que les tuiles ne descendent pas sous le doigt.
            addOnLayoutChangeListener { v, _, haut, _, bas, _, _, _, _ ->
                val voulue = bas - haut + reponse.paddingTop + reponse.paddingBottom - v.paddingTop - v.paddingBottom
                if (reponse.minimumHeight != voulue) v.post { reponse.minimumHeight = voulue }
            }
        }
        tapis.addView(plateau, pleineLargeur())

        resultat = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }
        tapis.addView(resultat, pleineLargeur())

        btnSuite = TableDeJeu.boutonPlein(ctx, TableDeJeu.sansEmoji(getString(R.string.sa_valider)), couleurJeu).apply {
            setOnClickListener { suite() }
        }
        colonne.addView(btnSuite)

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
                    if (memoire.manche.isEmpty() || memoire.enAttente) nouvelleManche() else reprendre()
                }
            }
        }
    }

    private fun compteur(ctx: Context) = TextView(ctx).apply {
        textSize = 14f
        maxLines = 1
        setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
    }

    private fun pleineLargeur() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    )

    private fun texteDesRegles(): String = listOf(
        getString(R.string.ouerwuert_regles),
        getString(R.string.ouerwuert_regle_points),
        getString(R.string.ouerwuert_regle_sons),
        getString(R.string.sa_phrases_extraites_des_corpus) + ClozeData.attribution(requireContext())
    ).joinToString("\n\n")

    // --- La manche ---------------------------------------------------------

    /**
     * Tire dix phrases et charge leurs sons hors du fil principal. Une demande
     * plus récente, un écran refait ou quitté rendent la réponse caduque.
     */
    private fun nouvelleManche() {
        val ctx = context ?: return
        FicheComplete.couperLeSon()
        enleverPochette()
        fermerLeBilan()
        memoire.apply {
            enAttente = true; panne = false; finie = false; bilanFerme = false
            manche = emptyList(); rang = 0; gain = null
            neuves.clear()
        }
        val demande = ++memoire.demande
        peindre()
        val fond = ctx.applicatifDansLaLangue()
        val principal = Handler(Looper.getMainLooper())
        Thread {
            val tirees = runCatching { OuerwuertData.preparer(fond) }.getOrDefault(emptyList())
            principal.post {
                if (isAdded && rootView != null && demande == memoire.demande) commencer(tirees)
            }
        }.start()
    }

    private fun commencer(tirees: List<PhraseEntendue>) {
        memoire.enAttente = false
        memoire.panne = tirees.isEmpty()
        memoire.manche = tirees.map { PhraseAPoser(it) }
        peindre()
    }

    private fun reprendre() {
        peindre()
        if (memoire.finie && !memoire.bilanFerme) montrerLeBilan()
    }

    /** Redessine tout l'écran d'après la partie. */
    private fun peindre() {
        val ctx = context ?: return
        Pochette.rafraichir(boutonCarnet, ctx)
        val p = memoire.courante
        val total = memoire.manche.size
        tvProgres.text = if (total == 0) "" else "${memoire.rang + 1} / $total"
        tvPoints.text = if (total == 0) "" else
            resources.getQuantityString(R.plurals.combo_points, memoire.points, memoire.points)
        perles.montrer(
            memoire.manche.map {
                when {
                    !it.resolue -> Perles.Etat.A_VENIR
                    it.points == PhraseAPoser.POINTS_MAX -> Perles.Etat.JUSTE
                    else -> Perles.Etat.APRES_ESSAI
                }
            },
            if (p == null || p.resolue) -1 else memoire.rang
        )

        val jeu = if (p == null) View.GONE else View.VISIBLE
        btnEcouter.visibility = jeu
        reponse.visibility = if (p == null || p.resolue) View.GONE else View.VISIBLE
        plateau.visibility = reponse.visibility
        resultat.visibility = if (p?.resolue == true) View.VISIBLE else View.GONE
        btnSuite.visibility = if (memoire.enAttente) View.GONE else View.VISIBLE

        if (p == null) {
            dire(getString(if (memoire.panne) R.string.ouerwuert_panne else R.string.ouerwuert_preparation))
            btnSuite.text = getString(R.string.act_reessayer)
            activer(true)
            return
        }
        if (p.resolue) {
            dire(annonceDuResultat(p), gras = true, encre = if (p.points > 0) Encres.VERT else TableDeJeu.ENCRE)
            montrerLeResultat(p)
            btnSuite.text = when {
                memoire.finie -> getString(R.string.sa_rejouer)
                memoire.rang == total - 1 -> getString(R.string.ouerwuert_bilan)
                else -> getString(R.string.pause_phrase_suivante)
            }
            activer(true)
        } else {
            dire(when {
                !p.entendue -> getString(R.string.ouerwuert_touchez)
                p.essais == 0 -> getString(R.string.ouerwuert_posez)
                p.nombreTenues == 0 -> getString(R.string.ouerwuert_rien_en_place)
                else -> resources.getQuantityString(R.plurals.ouerwuert_en_place, p.nombreTenues, p.nombreTenues)
            })
            poserLesTuiles(p)
            btnSuite.text = TableDeJeu.sansEmoji(getString(R.string.sa_valider))
            activer(p.complete)
        }
    }

    private fun dire(texte: String, gras: Boolean = false, encre: String = TableDeJeu.ENCRE) {
        if (consigne.text.toString() != texte) consigne.text = texte
        consigne.setTypeface(null, if (gras) Typeface.BOLD else Typeface.NORMAL)
        consigne.setTextColor(Color.parseColor(encre))
    }

    private fun activer(oui: Boolean) {
        btnSuite.isEnabled = oui
        btnSuite.alpha = if (oui) 1f else 0.45f
    }

    private fun annonceDuResultat(p: PhraseAPoser): String = when (p.points) {
        0 -> getString(R.string.ouerwuert_montree)
        PhraseAPoser.POINTS_MAX -> getString(R.string.ouerwuert_du_premier_coup, points(p.points))
        else -> getString(R.string.ouerwuert_retrouvee, points(p.points))
    }

    private fun points(n: Int) = resources.getQuantityString(R.plurals.combo_points, n, n)

    // --- Les tuiles --------------------------------------------------------

    private fun poserLesTuiles(p: PhraseAPoser) {
        val ctx = requireContext()
        reponse.removeAllViews()
        plateau.removeAllViews()
        p.mots.indices.forEach { place ->
            val t = p.tuileEn(place)
            reponse.addView(if (t == null) placeVide(ctx) else tuile(ctx, p.tuiles[t]).apply {
                if (p.tenue(place)) {
                    // Reconnue juste : elle ne bouge plus.
                    background = TableDeJeu.tuile(ctx, Color.parseColor("#C8E6C9"))
                    setTextColor(Color.parseColor("#1B5E20"))
                    setPadding(dp(13f), dp(6f), dp(13f), dp(9f))
                    isClickable = false
                    contentDescription = getString(R.string.ouerwuert_tuile_juste, p.tuiles[t])
                } else {
                    contentDescription = getString(R.string.ouerwuert_tuile_reprendre, p.tuiles[t])
                    setOnClickListener { if (p.reprendre(place)) bouger(it) }
                }
            })
        }
        p.tuiles.forEachIndexed { i, mot ->
            plateau.addView(tuile(ctx, mot).apply {
                when {
                    p.posee(i) -> {
                        TableDeJeu.peindreTuile(this, TableDeJeu.EtatTuile.VIDE)
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    }
                    !p.entendue -> {
                        // Retournée : on entend d'abord, on lit ensuite.
                        setTextColor(Color.TRANSPARENT)
                        isEnabled = false
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    }
                    else -> Glisser.brancher(
                        this,
                        cible = { boiteDeLaReponse() },
                        survol = { dessus -> reponse.alpha = if (dessus) 0.85f else 1f },
                        poser = { Glisser.remettre(this); if (p.poser(i)) bouger(this) },
                        actif = { memoire.courante === p && !p.resolue }
                    )
                }
                setPadding(dp(13f), dp(6f), dp(13f), dp(9f))
            })
        }
    }

    private fun bouger(vue: View) {
        Sensations.jouer(vue, Sensations.Geste.LETTRE)
        peindre()
    }

    /** Une tuile de bois à la largeur de son mot. */
    private fun tuile(ctx: Context, mot: String): Button = Button(ctx).apply {
        text = mot
        textSize = 18f
        setTypeface(null, Typeface.BOLD)
        isAllCaps = false
        maxLines = 1
        ellipsize = android.text.TextUtils.TruncateAt.END
        stateListAnimator = null
        minWidth = dp(48f); minimumWidth = dp(48f)
        minHeight = dp(48f); minimumHeight = dp(48f)
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        TableDeJeu.peindreTuile(this, TableDeJeu.EtatTuile.LIBRE)
        setPadding(dp(13f), dp(6f), dp(13f), dp(9f))
    }

    private fun placeVide(ctx: Context) = View(ctx).apply {
        background = TableDeJeu.creux(ctx, 10f)
        layoutParams = ViewGroup.LayoutParams(dp(48f), dp(48f))
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    private fun boiteDeLaReponse(): RectF? {
        if (!reponse.isShown) return null
        val ou = IntArray(2).also { reponse.getLocationOnScreen(it) }
        return RectF(ou[0].toFloat(), ou[1].toFloat(), (ou[0] + reponse.width).toFloat(), (ou[1] + reponse.height).toFloat())
    }

    // --- Le son ------------------------------------------------------------

    private fun ecouter() {
        val ctx = context ?: return
        val p = memoire.courante ?: return
        // Un téléphone au silence ferait découvrir les mots sans rien entendre.
        val audio = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        if (audio != null && audio.getStreamVolume(AudioManager.STREAM_MUSIC) == 0) {
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI)
            dire(getString(R.string.ouerwuert_volume))
            return
        }
        FicheComplete.jouerPhrase(ctx, p.phrase.son, btnEcouter) {
            if (!isAdded || rootView == null || memoire.courante !== p) return@jouerPhrase
            if (!p.entendue) { p.entendue = true; peindre() }
            else if (!p.resolue && p.essais == 0) dire(getString(R.string.ouerwuert_posez))
        }
    }

    // --- Les coups ---------------------------------------------------------

    /** Le seul bouton plein : vérifier, avancer, rejouer ou réessayer, selon le moment. */
    private fun suite() {
        val p = memoire.courante
        when {
            p == null || memoire.finie -> nouvelleManche()
            !p.resolue -> verifier(p)
            memoire.rang == memoire.manche.size - 1 -> terminer()
            else -> {
                FicheComplete.couperLeSon()
                memoire.rang++
                peindre()
                rootView?.scrollTo(0, 0)
            }
        }
    }

    private fun verifier(p: PhraseAPoser) {
        val ctx = context ?: return
        val verdict = p.verifier() ?: return
        if (verdict == PhraseAPoser.Verdict.JUSTE && Carnet.ajouter(ctx, p.phrase.mot, JeuCarte.OUERWUERT)) {
            memoire.neuves.add(p.phrase.mot)
        }
        peindre()
        val anime = !Pochette.animationsReduites(ctx)
        when (verdict) {
            PhraseAPoser.Verdict.JUSTE -> {
                Sensations.jouer(btnSuite, Sensations.Geste.MOT_TROUVE)
                if (anime) btnEcouter.post {
                    val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return@post
                    val b = Gerbe.boite(listOf(btnEcouter)) ?: return@post
                    Gerbe.lancer(hote, b.centerX(), b.centerY(), Gerbe.couleursJuste(couleurJeu))
                }
            }
            // Ni rouge ni son : ce qui est juste reste posé, on réécoute.
            else -> Sensations.jouer(btnSuite, Sensations.Geste.ESSAI_RATE)
        }
    }

    /** La phrase telle qu'elle s'écrit, sa traduction, et le mot dont on gagne la carte. */
    private fun montrerLeResultat(p: PhraseAPoser) {
        val ctx = requireContext()
        resultat.removeAllViews()
        resultat.addView(TextView(ctx).apply {
            text = motEnVert(p.phrase, Color.parseColor(Encres.VERT))
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor(TableDeJeu.ENCRE))
            setLineSpacing(0f, 1.15f)
            setPadding(dp(14f), dp(16f), dp(14f), dp(16f))
            TableDeJeu.carte(this)
        }, pleineLargeur())
        p.phrase.traduction(getString(R.string.langue_traductions))?.let { traduite ->
            resultat.addView(TextView(ctx).apply {
                text = traduite
                textSize = 16f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                setLineSpacing(0f, 1.15f)
                background = PauseTraduction.fondDeLaTraduction(ctx)
                setPadding(dp(14f), dp(12f), dp(14f), dp(12f))
            }, pleineLargeur().apply { topMargin = dp(10f) })
        }
        resultat.addView(TextView(ctx).apply {
            val sens = TranslationDictionary.traduire(ctx, p.phrase.mot)
            text = if (p.points > 0) android.text.TextUtils.concat("🃏 ", Gerbe.motEtSens(p.phrase.mot, sens))
                else Gerbe.motEtSens(p.phrase.mot, sens)
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor(TableDeJeu.ENCRE))
            setPadding(dp(8f), dp(14f), dp(8f), dp(6f))
        }, pleineLargeur())
    }

    private fun motEnVert(phrase: PhraseEntendue, vert: Int) = SpannableString(phrase.texte).apply {
        val fin = phrase.placeDuMot.last + 1
        setSpan(ForegroundColorSpan(vert), phrase.placeDuMot.first, fin, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        setSpan(StyleSpan(Typeface.BOLD), phrase.placeDuMot.first, fin, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }

    // --- La fin ------------------------------------------------------------

    /** Les cartes d'abord, le bilan ensuite, comme dans les autres jeux. */
    private fun terminer() {
        val ctx = context ?: return
        val manche = memoire.manche
        if (memoire.finie) return
        memoire.finie = true
        FicheComplete.couperLeSon()
        memoire.etoiles = Etoiles.pour(memoire.points, manche.size * PhraseAPoser.POINTS_MAX)
        val avant = JaugeRare.etat(ctx)
        val sources = JaugeRare.sources(CLE_ETOILES, memoire.etoiles)
        val comptes = JaugeRare.promis(avant, CLE_ETOILES, memoire.etoiles)
        memoire.gain = JaugeRare.Gain(avant, sources.take(comptes), retenus = comptes < sources.size)
        memoire.record = Etoiles.noter(ctx, CLE_ETOILES, memoire.etoiles)
        peindre()
        Sensations.jouer(btnSuite, Sensations.Geste.GRILLE_FINIE)
        enleverPochette()
        Pochette.ouvrir(
            fragment = this,
            jeu = JeuCarte.OUERWUERT,
            formes = manche.filter { it.points > 0 }.map { it.phrase.mot }.distinct(),
            neuves = HashSet(memoire.neuves),
            encoreValide = { memoire.manche === manche },
            surVue = { pochette = it },
            surFin = { if (isAdded && memoire.manche === manche) montrerLeBilan() }
        )
    }

    private fun montrerLeBilan() {
        val ctx = context ?: return
        val manche = memoire.manche
        val duPremierCoup = manche.count { it.points == PhraseAPoser.POINTS_MAX }
        val sur = manche.size * PhraseAPoser.POINTS_MAX
        fermerLeBilan()
        val dialogue = BilanPartie.montrer(
            context = ctx,
            titre = getString(if (memoire.etoiles >= 2) R.string.sa_bravo else R.string.sa_partie_terminee),
            message = resources.getQuantityString(R.plurals.ouerwuert_bilan_message, duPremierCoup, duPremierCoup, manche.size),
            score = memoire.points,
            sur = sur,
            mots = manche.filter { it.points > 0 }.map { it.phrase.mot }.distinct()
                .map { BilanPartie.Mot(it, TranslationDictionary.traduire(ctx, it)) },
            etoiles = memoire.etoiles,
            record = memoire.record,
            cases = listOf(
                BilanPartie.Case("$duPremierCoup", getString(R.string.ouerwuert_case_premier_coup)),
                BilanPartie.Case("${memoire.neuves.size}", getString(R.string.fuedem_case_neuves))
            ),
            badgeRecord = true,
            confettis = memoire.etoiles >= 1,
            relire = { relireLesPhrases(manche) },
            relireTexte = getString(R.string.ouerwuert_reecouter),
            relireCouleurs = couleurJeu to Color.parseColor("#FFAB91"),
            gain = memoire.gain,
            gainNiveau = getString(R.string.niveau_normal),
            rejouer = { if (isAdded) nouvelleManche() }
        )
        memoire.gain = null
        bilan = dialogue
        // Refermé par le joueur, il ne se rouvre pas à la rotation suivante ;
        // refermé par l'écran qui s'en va (voir [fermerLeBilan]), si.
        dialogue.setOnDismissListener { if (bilan === dialogue) { bilan = null; memoire.bilanFerme = true } }
    }

    /** Les phrases de la manche, chacune avec son 🔊 et sa traduction. */
    private fun relireLesPhrases(manche: List<PhraseAPoser>) {
        val ctx = context ?: return
        val constructeur = AlertDialog.Builder(ctx)
        val dc = constructeur.context
        fun encre(attribut: Int, sinon: String) = dc.obtainStyledAttributes(intArrayOf(attribut)).let {
            try { it.getColor(0, Color.parseColor(sinon)) } finally { it.recycle() }
        }
        val pleine = encre(android.R.attr.textColorPrimary, "#1C1C1C")
        val attenuee = encre(android.R.attr.textColorSecondary, "#5F5F5F")
        val vert = Color.parseColor(if (BilanPartie.sombre(pleine)) "#81C784" else Encres.VERT)
        val colonne = LinearLayout(dc).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24f), dp(8f), dp(24f), dp(8f))
        }
        manche.forEach { p ->
            colonne.addView(LinearLayout(dc).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(8f), 0, dp(8f))
                addView(LinearLayout(dc).apply {
                    orientation = LinearLayout.VERTICAL
                    addView(TextView(dc).apply {
                        text = motEnVert(p.phrase, vert)
                        textSize = 16f
                        setTextColor(pleine)
                    })
                    p.phrase.traduction(getString(R.string.langue_traductions))?.let { traduite ->
                        addView(TextView(dc).apply {
                            text = traduite
                            textSize = 14f
                            setTextColor(attenuee)
                        })
                    }
                }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                addView(FicheComplete.ecouterPhrase(dc, p.phrase.son, couleurJeu),
                    LinearLayout.LayoutParams(dp(48f), dp(48f)).apply { marginStart = dp(10f) })
            })
        }
        constructeur
            .setTitle(getString(R.string.bilan_phrases_titre))
            .setView(ScrollView(dc).apply { addView(colonne) })
            .setPositiveButton(getString(R.string.fermer), null)
            .setOnDismissListener { FicheComplete.couperLeSon() }
            .show()
    }

    private fun fermerLeBilan() {
        val ouvert = bilan
        bilan = null
        ouvert?.dismiss()
    }

    private fun enleverPochette() {
        pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
        pochette = null
    }

    override fun onPause() {
        super.onPause()
        FicheComplete.couperLeSon()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        fermerLeBilan()
        enleverPochette()
        rootView = null
    }

    companion object {
        /** Le niveau Normal, le seul pour l'instant ; les autres auront leur clé. */
        const val CLE_ETOILES = "ouerwuert_NORMALE"
    }
}
