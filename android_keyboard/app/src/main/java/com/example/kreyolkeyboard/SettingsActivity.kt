package com.example.kreyolkeyboard

import androidx.annotation.StringRes
import android.Manifest
import android.content.ClipData
import android.content.Context
import android.animation.ValueAnimator
import android.app.Dialog
import android.graphics.drawable.ColorDrawable
import android.view.Window
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import com.example.kreyolkeyboard.gamification.LuxLevels
import com.example.kreyolkeyboard.gamification.MotDuJour
import com.example.kreyolkeyboard.gamification.LevelUpNotifier
import android.content.Intent
import android.content.SharedPreferences
import android.database.ContentObserver
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.CountDownTimer
import android.provider.Settings
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import android.util.Log
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.*
import kotlin.random.Random
import com.example.kreyolkeyboard.wordsearch.WordSearchGenerator
import com.example.kreyolkeyboard.wordsearch.WordSearchPuzzle
import com.example.kreyolkeyboard.wordsearch.WordSearchWord
import com.example.kreyolkeyboard.wordsearch.WordSearchDifficulty
import com.example.kreyolkeyboard.table.BarreDeNiveaux
import com.example.kreyolkeyboard.wordsearch.WordSearchThemes
import com.example.kreyolkeyboard.wordsearch.WordSearchGridAdapter
import com.example.kreyolkeyboard.wuertriet.RouleauView
import com.example.kreyolkeyboard.zuelen.Compteur
import com.example.kreyolkeyboard.zuelen.CompteurView
import com.example.kreyolkeyboard.wuertriet.Rouleaux
import com.example.kreyolkeyboard.wuertriet.WuertrietData
import com.example.kreyolkeyboard.wuertriet.WuertrietRow
import com.example.kreyolkeyboard.wuertriet.LetterState
import com.example.kreyolkeyboard.wuertriet.color
import com.example.kreyolkeyboard.wuertriet.encre
import com.example.kreyolkeyboard.wuertriet.marque
import com.example.kreyolkeyboard.table.PauseTraduction
import com.example.kreyolkeyboard.table.TableDeJeu
import com.example.kreyolkeyboard.cloze.ClozeData
import com.example.kreyolkeyboard.cloze.ClozeDifficulty
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import com.example.kreyolkeyboard.crossword.CrosswordData
import com.example.kreyolkeyboard.crossword.CrosswordDifficulty
import com.example.kreyolkeyboard.crossword.CrosswordGrid
import com.example.kreyolkeyboard.crossword.CrosswordSession
import com.example.kreyolkeyboard.crossword.CrosswordWord
import com.example.kreyolkeyboard.crossword.Encouragements
import com.example.kreyolkeyboard.crossword.Fanfare
import com.example.kreyolkeyboard.chemin.CheminEnJeu
import com.example.kreyolkeyboard.recompense.BonusSurprise
import com.example.kreyolkeyboard.recompense.JaugeEnJeu
import com.example.kreyolkeyboard.recompense.JaugeRare
import com.example.kreyolkeyboard.recompense.Combo
import com.example.kreyolkeyboard.recompense.EncoreUnCoup
import com.example.kreyolkeyboard.recompense.Etoiles
import com.example.kreyolkeyboard.recompense.Joker
import com.example.kreyolkeyboard.recompense.JaugeCombo
import com.example.kreyolkeyboard.chassecroise.ChasseCroiseData
import com.example.kreyolkeyboard.chassecroise.ChasseCroiseSession
import com.example.kreyolkeyboard.carnet.BilanPartie
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.carnet.Booster
import com.example.kreyolkeyboard.carnet.CarteAccueil
import com.example.kreyolkeyboard.carnet.CarteCarnet
import com.example.kreyolkeyboard.carnet.CarnetFragment
import com.example.kreyolkeyboard.carnet.Sensations
import com.example.kreyolkeyboard.carnet.BoiteFragment
import com.example.kreyolkeyboard.carnet.JeuCarte
import com.example.kreyolkeyboard.carnet.Rarete
import com.example.kreyolkeyboard.carnet.ContenuCarte
import com.example.kreyolkeyboard.carnet.Pochette
import com.example.kreyolkeyboard.carnet.Series
import com.example.kreyolkeyboard.carnet.Etapes
import com.example.kreyolkeyboard.carnet.Dechirure
import com.example.kreyolkeyboard.carnet.VignetteSachet
import com.example.kreyolkeyboard.carnet.LecteurCartes
import com.example.kreyolkeyboard.zuelen.ZuelenData
import com.example.kreyolkeyboard.zuelen.ZuelenDifficulty
import com.example.kreyolkeyboard.zuelen.ZuelenQuestion
import com.example.kreyolkeyboard.zuelen.ZuelenSpeller
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.text.style.StrikethroughSpan
import com.google.android.play.core.review.ReviewManagerFactory
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import androidx.core.content.FileProvider
import java.io.FileOutputStream
import android.widget.Toast
import android.widget.GridView
import android.widget.ScrollView
import com.example.kreyolkeyboard.magazine.Magazine

class SettingsActivity : AppCompatActivity() {
    /**
     * Le jeu ouvert dans l'onglet Spiller (rang dans `GamesFragment.jeux`), ou -1.
     *
     * Tenu par l'activité et non par le fragment : c'est elle qui sauvegarde
     * son état à la rotation, et le fragment de l'onglet est recréé à neuf par
     * le pager. Sans cela, tourner le téléphone ramenait au choix des jeux. La
     * partie elle-même repart de zéro : chaque jeu calcule sa grille d'après
     * l'écran à l'ouverture, et une grille de portrait ne tient pas en paysage.
     */
    internal var jeuOuvert = -1

    /** La visite guidée à l'écran, s'il y en a une : voir [lancerVisite]. */
    private var visite: VisiteGuidee.Voile? = null
    /** Le sujet que rejoue la visite à l'écran, `null` pour la visite entière. */
    private var visiteSujet: VisiteGuidee.Sujet? = null
    private val retourVisite = object : androidx.activity.OnBackPressedCallback(false) {
        override fun handleOnBackPressed() { visite?.passer() }
    }

    /**
     * Le retour referme la carte du mot du jour avant de quitter l'écran.
     *
     * Le lecteur est une vue posée sur le contenu de l'activité, pas une
     * destination : sans ce rappel, le retour sort de l'application avec la
     * carte à l'écran, comme il le faisait au premier essai.
     */
    private val retourCarteDuJour = object : androidx.activity.OnBackPressedCallback(false) {
        override fun handleOnBackPressed() { lecteurMotDuJour?.fermer() }
    }

    /**
     * Demandes faites depuis l'accueil « Aujourd'hui » à un autre onglet : le
     * jeu à ouvrir dans Spiller (par son nom), le mot à chercher dans le
     * Wierderbuch. Consommées par l'onglet visé à son onResume(), qui est
     * appelé quand il devient l'onglet courant, qu'il existe déjà ou non.
     */
    internal var jeuDemande: String? = null
    /** Avec [jeuDemande] = la Boîte de Leitner : lancer la séance dès l'ouverture. */
    internal var revisionDemandee = false
    internal var rechercheDemandee: String? = null

    private var currentTab = 0 // 0 = démarrage, 1 = spiller, 2 = wierderbuch, 3 = mäi lëtzebuergesch (stats)
    private lateinit var viewPager: ViewPager2
    private lateinit var tabBar: LinearLayout

    /**
     * Le bandeau, séparé de la barre d'onglets depuis la 74.0.0 : celle-ci est
     * passée en bas de l'écran sur téléphone, le bandeau reste en haut. Les
     * deux se cachent ensemble tant que le clavier n'a pas été activé.
     */
    private lateinit var enTete: LinearLayout

    /**
     * La coque est masquée parce que le clavier n'est pas encore installé :
     * sortir d'une partie ne doit pas la faire réapparaître.
     */

    /** Un écran qui sait recevoir les touches d'un clavier physique. */
    interface JeuAuClavier {
        fun surToucheClavier(event: android.view.KeyEvent): Boolean
    }

    /** Le jeu à l'écran qui sait recevoir les touches d'un clavier physique. */
    var jeuAuClavier: JeuAuClavier? = null

    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        // Un champ de texte qui a le focus garde ses touches ; sinon, le jeu
        // ouvert les prend avant la navigation.
        if (currentFocus !is EditText && jeuAuClavier?.surToucheClavier(event) == true) return true
        return super.dispatchKeyEvent(event)
    }

    /**
     * Étape dépliée dans la carte « Configuration rapide » : null laisse
     * l'ouverture automatique décider (l'étape qui reste à faire), -1 signifie
     * que l'utilisateur les a toutes repliées.
     */
    private var etapeConfigOuverte: Int? = null

    /** Les 3 lignes restent-elles visibles une fois la configuration terminée ? */
    private var detailsConfigDeplies = false

    /**
     * Présence de la pastille de niveau dans la barre d'onglets telle qu'elle
     * est actuellement dessinée, à distinguer de l'état enregistré dans les
     * préférences. Le service de saisie pose la pastille pendant que
     * l'application est en arrière-plan : sans ce repère, [onResume] ne saurait
     * pas si la barre affichée est à jour.
     */
    private var levelBadgeDrawn = false
    
    // 🔧 FIX CRITIQUE: Scope lié au lifecycle de l'activité
    private val activityScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    companion object {
        /**
         * Les écrans de texte, ramenés à une colonne centrée sur tablette (voir
         * [LargeurLecture]). Les jeux à grille n'y sont pas : ils ont leurs deux
         * colonnes ([DeuxColonnes]). Le Wierderbuch non plus : il montre sa
         * liste et sa fiche côte à côte.
         */
        private val ECRANS_DE_LECTURE = setOf(
            OnboardingFragment::class.java,
            StatsFragment::class.java,
            AboutFragment::class.java,
            GuideFragment::class.java,
            com.example.kreyolkeyboard.actualites.ActualitesFragment::class.java,
            WordScrambleFragment::class.java,
            WuertrietFragment::class.java,
            ClozeFragment::class.java,
            ZuelenFragment::class.java,
        )

        const val PRIVACY_POLICY_URL = "https://famibelle.github.io/LuxKeyb/privacy/privacy-policy.html"

        /**
         * Pause dans la frappe avant d'ouvrir la pochette « Moien ». À 2,5 s,
         * le temps de chercher la lettre suivante suffisait à l'ouvrir, et les
         * touches visées tombaient sur la carte.
         */
        private const val DELAI_POCHETTE_MS = 4000L

        /** Partage de l'activation à proposer à la prochaine ouverture. */
        private const val PREF_PARTAGE_EN_ATTENTE = "partage_activation_en_attente"
        private const val REQ_REGLAGES_CLAVIER = 7301

        /** Onglet à ouvrir au démarrage, quand l'activité est lancée depuis le clavier. */
        const val EXTRA_OPEN_TAB = "open_tab"
        const val TAB_STATS = 3

        /** Largeur du rail d'onglets d'une tablette couchée. */
        const val RAIL_LARGEUR_DP = 104
        /** La sarcelle de la progression, et son encre pâle sur elle. */
        private const val SARCELLE = "#0E6E76"
        private val SARCELLE_PALE = Color.parseColor("#BFE0E3")

        private const val TAB_SPILLER = 1
        private const val TAB_WIERDERBUCH = 2

        /**
         * Les actualités de l'INLL (33.2.x, test fermé seulement) restent dans
         * le code mais sans lien : les conditions de l'INLL interdisent de
         * reprendre ses contenus sans autorisation écrite. À rallumer quand
         * elle sera obtenue.
         */
        private const val ACTUALITES_INLL = false

        private const val ACCUEIL_PREFS = "lux_accueil_prefs"

        /**
         * Le kraft de la pochette du mot du jour, autour de la couleur de
         * [JeuCarte.PAPIER] (le brun 600 de Material) : son brun 400 en haut,
         * son brun 800 en bas. L'or est celui que la vraie pochette écrit.
         */
        private val KRAFT_CLAIR = 0xFF8D6E63.toInt()
        private val KRAFT_SOMBRE = 0xFF4E342E.toInt()
        private val OR_POCHETTE = 0xFFFFE082.toInt()
        private const val PREF_DERNIER_JEU_NOM = "dernier_jeu_nom"
        private const val PREF_CORRECTEUR_ACCUEIL_MASQUE = "correcteur_accueil_masque"
        private const val PREF_DERNIER_JEU_EMOJI = "dernier_jeu_emoji"
        /** Nom de la Boîte de Leitner dans GamesFragment.jeux : le bouton « Réviser » l'ouvre. */
        private const val JEU_LEITNER = "Boîte de Leitner"

        /**
         * Ce que fait le chevron de l'en-tête d'un jeu : refermer la partie
         * et revenir au hub. Le jeu ne sait pas dans quel cadre il est posé ;
         * son parent, lui, le sait.
         */
        internal fun retourAuHub(jeu: Fragment): () -> Unit = {
            (jeu.parentFragment as? GamesFragment)?.fermerLeJeu()
        }
        private const val JEU_CHEMIN = "Chemin"

        /** Code de la demande de permission POST_NOTIFICATIONS (pastille de niveau). */
        private const val REQUEST_NOTIFICATIONS = 4201

        /**
         * Posé par le service de saisie au franchissement d'un palier, effacé
         * quand l'utilisateur affiche enfin ses statistiques. Sert la pastille
         * de la barre d'onglets. Écrit aussi dans KreyolInputMethodServiceRefactored.
         */
        const val PREF_LEVEL_BADGE_PENDING = "level_badge_pending"

        /**
         * Mot-dièse commun à tous les partages sortants, pour que les messages
         * envoyés depuis l'application se retrouvent entre eux sur les réseaux.
         *
         * Toujours placé en dernier, après une ligne vide : collé juste derrière
         * le lien Play Store, certains clients l'aspireraient dans l'URL.
         * Le message inséré par la puce du clavier fait exception, il tient sur
         * une seule ligne au milieu de ce que l'utilisateur écrit.
         */
        const val SHARE_HASHTAG = "#LëtzebuergeschClavier"

        // Les astuces de la carte « Astuce de la semaine » vivent dans les
        // ressources (`astuces_semaine`), une liste par langue. Chaque entrée
        // décrit une fonctionnalité réellement présente dans l'application :
        // ASTUCES.md donne, pour chacune, le code qui la justifie ; toute
        // astuce ajoutée doit y être sourcée, et toute astuce dont la source
        // disparaît doit être retirée des deux côtés, dans toutes les langues.
        // Les thèmes sont volontairement entrelacés : l'index avance d'un cran
        // par semaine, donc deux astuces voisines se suivent à l'écran.
    }
    
    /**
     * Le manifeste déclare la taille et l'orientation pour que l'activité ne
     * soit pas recréée sous une carte ouverte (voir [FigerOrientation]). Hors
     * de ce cas, on la recrée comme Android l'aurait fait : les écrans
     * choisissent leur mise en page à la construction (deux colonnes sur
     * tablette en paysage, colonne de lecture), et ne la refont pas d'eux-mêmes.
     */
    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        if (!com.example.kreyolkeyboard.carnet.FigerOrientation.differer()) recreate()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        com.example.kreyolkeyboard.carnet.FigerOrientation.portraitSurTelephone(this)
        super.onCreate(savedInstanceState)

        // Sur tablette, les écrans de texte sont ramenés à une colonne de
        // lecture centrée. Une seule surveillance plutôt qu'un appel dans
        // chaque écran : elle couvre aussi le guide et les actualités, ouverts
        // dans une feuille.
        supportFragmentManager.registerFragmentLifecycleCallbacks(
            object : androidx.fragment.app.FragmentManager.FragmentLifecycleCallbacks() {
                override fun onFragmentViewCreated(
                    fm: androidx.fragment.app.FragmentManager,
                    f: Fragment,
                    v: View,
                    savedInstanceState: Bundle?
                ) {
                    if (f.javaClass in ECRANS_DE_LECTURE) LargeurLecture.borner(v)
                }
            },
            true
        )

        if (!ACTUALITES_INLL) com.example.kreyolkeyboard.actualites.FluxInll.oublier(this)

        // Restaurer l'onglet actif si l'activité a été recréée, ou honorer
        // l'onglet demandé par l'intent (puce de niveau tapée depuis le clavier).
        //
        // Gardé dans une variable locale en plus de currentTab : la mise en page
        // du ViewPager déclenche onPageSelected(), qui réécrit currentTab à 0
        // avant que le post{} plus bas ne le lise. Sans cette copie, l'onglet
        // demandé est systématiquement perdu entre les deux.
        val requestedTab = savedInstanceState?.getInt("currentTab", 0)
            ?: intent?.getIntExtra(EXTRA_OPEN_TAB, 0)
            ?: 0
        currentTab = requestedTab
        jeuOuvert = savedInstanceState?.getInt("jeuOuvert", -1) ?: -1
        
        // Masquer la barre d'action (bandeau noir)
        supportActionBar?.hide()
        
        Log.d("SettingsActivity", "Création de l'activité principale de Lëtzebuerger Clavier")
        
        // Layout principal vertical : Tabs en haut, puis ViewPager
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
        }
        
        // Le bandeau en haut, la barre des destinations en bas (en rail à
        // gauche sur tablette couchée).
        enTete = createAppHeader()
        tabBar = createTabBar()
        
        // ViewPager2 pour le contenu avec navigation swipe
        viewPager = ViewPager2(this).apply {
            id = R.id.onglets
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            adapter = SettingsPagerAdapter(this@SettingsActivity)
            
            // 🎨 Effet de swipe style Tinder
            setPageTransformer(TinderSwipeTransformer())
            
            // Callback pour synchroniser avec la barre d'onglets
            registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    // Calculer la position réelle (0, 1 ou 2) avec modulo
                    currentTab = position % SettingsPagerAdapter.REAL_COUNT
                    updateTabBar()
                }
            })
            
            // 🔄 Démarrer au milieu de la plage virtuelle pour permettre le swipe dans les deux sens
            post {
                // Après une rotation, ViewPager2 a déjà rétabli sa page et les
                // fragments qu'elle portait : y sauter à nouveau en créerait
                // une neuve, et le jeu en cours serait perdu.
                if (savedInstanceState != null &&
                    currentItem % SettingsPagerAdapter.REAL_COUNT == requestedTab
                ) return@post
                val startPosition = SettingsPagerAdapter.START_POSITION - (SettingsPagerAdapter.START_POSITION % SettingsPagerAdapter.REAL_COUNT) + requestedTab
                setCurrentItem(startPosition, false)
            }
        }
        
        if (navigationLaterale()) {
            mainLayout.addView(enTete)
            mainLayout.addView(LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
                )
                addView(tabBar)
                viewPager.layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
                )
                addView(viewPager)
            })
        } else {
            mainLayout.addView(enTete)
            mainLayout.addView(viewPager)
            mainLayout.addView(tabBar)
        }

        // FrameLayout racine : mainLayout en plein écran. Le bandeau
        // d'installation n'y est plus superposé mais empilé au-dessus de la
        // barre des destinations, qui occupe désormais le bas de l'écran.
        val rootLayout = FrameLayout(this).apply {
            // Visible sous la barre de navigation en bord à bord (Android 15+) :
            // sans fond, c'est celui du thème AppCompat, sombre, qui s'y montre.
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
            addView(mainLayout, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ))
        }

        setContentView(rootLayout)
        // Bord à bord : la bande sous la barre d'état est peinte du bleu du
        // bandeau. La marge va sur mainLayout, pas sur le bandeau lui-même :
        // updateTabBar() reconstruit ce dernier à chaque changement d'onglet, et
        // la barre d'onglets est masquée au premier lancement. Le bas, bandeau
        // d'installation compris, s'écarte de la navigation et du clavier.
        // En paysage, le bandeau et les onglets s'étendent sous l'encoche et
        // seul leur contenu s'en écarte ; sinon une bande grise longe l'écran
        // du côté de la caméra.
        BordABord.appliquer(
            rootLayout, haut = mainLayout, couleurHaut = Matiere.couleur(Matiere.FOND),
            lateraux = {
                (0 until tabBar.childCount).map { tabBar.getChildAt(it) } + enTete + viewPager
            }
        )

        recordFunnelStep("funnel_first_open")
        applyFirstRunMode()

        Log.d("SettingsActivity", "Interface avec tabs en haut et swipe cyclique créée avec succès")

        // Le partage reporté passe seul : la demande d'avis et celle des
        // notifications attendent l'ouverture suivante plutôt que de s'empiler.
        val partageMontre = savedInstanceState == null && proposerPartageEnAttente()
        if (!partageMontre) {
            maybeAskForReview()
            maybeAskForNotificationPermission()
        }

        onBackPressedDispatcher.addCallback(this, retourVisite)
        onBackPressedDispatcher.addCallback(this, retourCarteDuJour)
        // Une tablette tournée pendant la visite la reprend à la même étape.
        savedInstanceState?.getInt("visiteEtape", -1)?.takeIf { it >= 0 }?.let { etape ->
            val sujet = savedInstanceState.getString("visiteSujet")
                ?.let { n -> VisiteGuidee.Sujet.entries.firstOrNull { it.name == n } }
            window.decorView.post { lancerVisite(etape, sujet) }
        }
    }

    // ────────────────────────────────────────────────────────────────────
    // Visite guidée (reprise de KreyolKeyb 23.3.0, avec la dictée en plus)
    // ────────────────────────────────────────────────────────────────────

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) window.decorView.postDelayed({ proposerVisite() }, 600L)
    }

    /** L'accueil « Aujourd'hui » : clavier installé, activé et choisi. */
    private fun accueilAujourdhui(): Boolean =
        onboardingPrefs().getBoolean("onboarding_completed", false) && isKeyboardEnabled() && isKeyboardSelected()

    /**
     * Propose la visite de l'application, une seule fois, quand l'accueil
     * « Aujourd'hui » est à l'écran et que rien ne le couvre : ni la pochette
     * « Moien », ni un jeu, ni un écran ouvert par-dessus. La pochette passe
     * d'abord ; elle rappelle ceci en se fermant.
     */
    private fun proposerVisite() {
        if (visite != null || isFinishing || isDestroyed) return
        val prefs = onboardingPrefs()
        // Sans le focus, quelque chose couvre l'accueil : le partage proposé
        // après l'installation, la demande de notifications ou d'avis. Vu sur
        // le A21s : le partage s'ouvrait par-dessus la première bulle.
        // [onWindowFocusChanged] repropose la visite quand il revient.
        val autreChose = !hasWindowFocus() || pochetteAccueilOuverte || currentTab != 0 || jeuOuvert != -1 ||
            !prefs.getBoolean("activation_success_card_shown", false) ||
            supportFragmentManager.fragments.any { it is androidx.fragment.app.DialogFragment }
        if (!VisiteGuidee.doitSeLancer(
                prefs.getBoolean(VisiteGuidee.VISITE_APPLICATION, false), accueilAujourdhui(), autreChose
            )) return
        lancerVisite()
    }

    /**
     * La visite de l'application : les quatre onglets, l'engrenage des
     * réglages, le bandeau du carnet, les trois gestes du clavier et la
     * dictée. Rien n'est ouvert à la place de l'utilisateur : chaque étape
     * amène l'onglet, puis l'éclaire. La dictée vit dans le clavier, pas dans
     * l'application : son étape n'éclaire rien et montre le micro dans la bulle.
     */
    fun lancerVisite(depart: Int = 0, sujet: VisiteGuidee.Sujet? = null) {
        if (visite != null) return
        val racine = findViewById<FrameLayout>(android.R.id.content) ?: return
        fun onglet(i: Int) = { VisiteGuidee.rectDe(VisiteGuidee.vueVisible(racine, "visite_onglet_$i")) }
        fun aller(i: Int): (() -> Unit) -> Unit = { suite ->
            allerAOnglet(i)
            VisiteGuidee.attendre({ currentTab == i && onglet(i)() != null }, puis = suite)
        }
        fun etape(titre: Int, texte: Int, preparer: (() -> Unit) -> Unit, cible: () -> android.graphics.RectF?) =
            VisiteGuidee.Etape(getString(titre), getString(texte), preparer, cible)
        // Le clavier d'abord : c'est pour lui qu'on installe l'application, et
        // quelqu'un qui passe la visite à mi-chemin doit l'avoir vu. Puis les
        // cartes, le dictionnaire, les jeux, le reste, les réglages en dernier :
        // l'ordre du sommaire.
        val etapes = listOf(
            VisiteGuidee.Etape(getString(R.string.visite_gestes_titre), getString(R.string.visite_gestes_texte),
                preparer = aller(0), essai = { ouvrirEssai(R.string.essai_gestes) }, illustration = { AnimationGestes(it) }),
            VisiteGuidee.Etape(getString(R.string.visite_dictee_titre), getString(R.string.visite_dictee_texte),
                preparer = aller(0), icone = R.drawable.ic_mic, essai = { ouvrirEssai(R.string.essai_dictee) },
                illustration = { AnimationDictee(it) }),
            etape(R.string.visite_carnet_titre, R.string.visite_carnet_texte, aller(TAB_SPILLER)) {
                VisiteGuidee.rectDe(VisiteGuidee.vueVisible(racine, "visite_carnet"))
            },
            VisiteGuidee.Etape(getString(R.string.visite_dico_titre), getString(R.string.visite_dico_texte),
                aller(TAB_WIERDERBUCH), onglet(TAB_WIERDERBUCH), illustration = { AnimationDictionnaire(it) }),
            etape(R.string.visite_jeux_titre, R.string.visite_jeux_texte, aller(TAB_SPILLER), onglet(TAB_SPILLER)),
            etape(R.string.visite_accueil_titre, R.string.visite_accueil_texte, aller(0), onglet(0)),
            etape(R.string.visite_progres_titre, R.string.visite_progres_texte, aller(TAB_STATS), onglet(TAB_STATS)),
            etape(R.string.visite_reglages_titre, R.string.visite_reglages_texte, aller(0)) {
                VisiteGuidee.rectDe(VisiteGuidee.vueVisible(racine, "visite_reglages"))
            }
        )
        // Les sujets du sommaire désignent ces étapes par leur rang.
        if (BuildConfig.DEBUG) check(etapes.size == VisiteGuidee.ETAPES_APPLICATION)
        // La visite entière finit en disant où la retrouver, et « Passer » y
        // mène d'abord : passée sans le savoir, elle était perdue.
        val rappel = etape(R.string.visite_rappel_titre, R.string.visite_rappel_texte, aller(0)) {
            VisiteGuidee.rectDe(VisiteGuidee.vueVisible(racine, "visite_aide"))
        }
        val montrees = sujet?.let { etapes.slice(it.etapes) } ?: (etapes + rappel)
        retourVisite.isEnabled = true
        visiteSujet = sujet
        visite = VisiteGuidee.Voile(racine, montrees, depart, rappel = if (sujet == null) montrees.size - 1 else null) { _ ->
            // Passée ou finie, elle ne revient pas d'elle-même : « Visite
            // guidée », au pied de l'accueil, la relance.
            onboardingPrefs().edit().putBoolean(VisiteGuidee.VISITE_APPLICATION, true).apply()
            visite = null
            visiteSujet = null
            retourVisite.isEnabled = false
        }.also { it.ouvrir() }
    }

    /**
     * L'aide, ouverte par le « ? » du bandeau ou la ligne « Aide » de
     * l'accueil : toute la visite, un seul sujet, ou le guide à lire. Quelqu'un qui a passé la visite au premier lancement revient
     * plus tard pour la dictée ou le partage d'une carte, et refaire huit
     * étapes pour y arriver l'en dissuaderait. Les sujets des cartes ouvrent
     * le carnet, où leur visite se joue sur une vraie carte.
     *
     * Depuis la 74.10.0 c'est un écran, [SommaireAide], et non plus la boîte
     * de dialogue grise du système.
     */
    private fun ouvrirSommaireVisite() {
        SommaireAide().show(supportFragmentManager, "aide")
    }

    /**
     * Le champ d'essai des bulles du clavier : les gestes et la dictée se
     * lisent mal, ils s'apprennent en les faisant. Le clavier vit hors de
     * l'application, et sans ce champ il fallait quitter la visite et
     * trouver soi-même où écrire. Le dialogue se pose par-dessus la bulle ;
     * le refermer y ramène, à la même étape.
     */
    private fun ouvrirEssai(consigne: Int) {
        val champ = EditText(this).apply {
            hint = getString(R.string.essai_indice)
            minLines = 2
            gravity = Gravity.TOP or Gravity.START
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }
        val dialogue = AlertDialog.Builder(this)
            .setTitle(getString(R.string.essai_titre))
            .setMessage(getString(consigne))
            .setView(FrameLayout(this).apply {
                setPadding(enDp(20), enDp(4), enDp(20), 0)
                addView(champ)
            })
            .setPositiveButton(getString(R.string.essai_fermer), null)
            .create()
        dialogue.window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
        dialogue.setOnShowListener { champ.requestFocus() }
        // Sinon le clavier restait levé sous la bulle une fois l'essai refermé :
        // il se redemande quand l'écran reprend le focus, d'où le délai.
        dialogue.setOnDismissListener {
            window.decorView.postDelayed({
                currentFocus?.clearFocus()
                (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                    .hideSoftInputFromWindow(window.decorView.windowToken, 0)
            }, 200L)
        }
        dialogue.show()
    }

    /** Un sujet du sommaire : sur l'onglet qu'il présente, ou dans le carnet pour les cartes. */
    private fun ouvrirSujet(sujet: VisiteGuidee.Sujet) {
        when (sujet.visite) {
            VisiteGuidee.Visite.APPLICATION -> lancerVisite(sujet = sujet)
            VisiteGuidee.Visite.CARNET ->
                com.example.kreyolkeyboard.carnet.CarnetFragment.pourSujet(sujet).show(supportFragmentManager, "carnet")
        }
    }

    /**
     * Demande la permission de notification, une seule fois, et seulement une
     * fois le clavier réellement configuré : avant cela l'utilisateur est en
     * pleine installation, et une demande de plus dans ce tunnel déjà long ne
     * serait qu'une occasion supplémentaire d'abandonner.
     *
     * Cette permission ne sert qu'à la pastille de passage de niveau. Refusée,
     * le clavier fonctionne exactement comme avant : voir [LevelUpNotifier],
     * qui ne publie rien sans elle. La demande vient de l'activité parce qu'un
     * service de saisie ne peut pas afficher de dialogue de permission.
     */
    private fun maybeAskForNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (!isKeyboardEnabled() || !isKeyboardSelected()) return
        if (LevelUpNotifier.canNotify(this)) {
            LevelUpNotifier.ensureChannel(this)
            return
        }

        val prefs = getSharedPreferences("lux_onboarding_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("notification_permission_asked", false)) return
        prefs.edit().putBoolean("notification_permission_asked", true).apply()

        LevelUpNotifier.ensureChannel(this)
        requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS)
    }

    // Mode « première ouverture » : tant que le clavier n'a jamais été activé,
    // la barre d'onglets et le swipe sont masqués pour concentrer sur la
    // configuration. Le flag ne se pose qu'une fois : un utilisateur configuré
    // qui désélectionne plus tard le clavier garde l'accès à tout.
    //
    // Le mode restreint s'arrêtait auparavant à la configuration *complète* —
    // clavier activé **et** sélectionné comme clavier courant. C'était trop
    // tard : quelqu'un qui a activé le clavier puis essayé un autre, ou qu'une
    // mise à jour système a désélectionné, se retrouvait renvoyé dans le
    // tunnel, sans Wierderbuch ni jeux, alors qu'il connaît déjà l'application.
    // Or ces deux-là ne dépendent que des assets et marchent sans clavier
    // installé. La barre revient donc dès l'activation, et ne repart plus.
    private fun onboardingPrefs() =
        getSharedPreferences("lux_onboarding_prefs", Context.MODE_PRIVATE)

    // Tunnel d'activation local : horodate chaque jalon du parcours
    // (première ouverture, activation, sélection, premier mot) une seule
    // fois, en SharedPreferences — diagnostic consultable dans À Propos,
    // rien ne quitte le téléphone, cohérent avec la politique « aucune
    // collecte » de l'app
    private fun recordFunnelStep(key: String) {
        val prefs = onboardingPrefs()
        if (!prefs.contains(key)) {
            prefs.edit().putLong(key, System.currentTimeMillis()).apply()
        }
    }

    /**
     * Pose le jalon « déjà configuré » pour qui l'était avant ce code.
     *
     * Jusqu'à la 75.13.0, cette méthode faisait bien davantage : tant que le
     * clavier n'avait jamais été activé, elle cachait l'en-tête et la barre
     * des destinations et coupait le balayage, pour qu'il ne reste qu'une
     * chose à faire. C'était défendable quand l'application était un panneau
     * de configuration ; elle contient maintenant sept jeux, un carnet de
     * cartes, un dictionnaire et un magazine, qui marchent tous sans le
     * clavier. On cachait donc ce qui donne envie de l'installer. L'appel à
     * l'action est désormais porté par la carte « Votre clavier dort », en
     * tête de l'accueil, et rien n'est verrouillé.
     */
    private fun applyFirstRunMode() {
        if (onboardingPrefs().getBoolean("onboarding_completed", false)) return
        if (isKeyboardEnabled() && isKeyboardSelected()) {
            onboardingPrefs().edit().putBoolean("onboarding_completed", true).apply()
        }
    }

    /**
     * Rend la navigation dès l'activation, sans attendre la sélection.
     *
     * [onOnboardingCompleted] ne se déclenche qu'à la configuration complète.
     */
    // Appelé par l'onboarding quand la configuration vient d'aboutir.
    /** Vrai tant que la pochette de bienvenue est à l'écran : le clavier reste baissé. */
    var pochetteAccueilOuverte = false
        private set

    fun onOnboardingCompleted() {
        val prefs = onboardingPrefs()
        if (!prefs.getBoolean("onboarding_completed", false)) {
            prefs.edit().putBoolean("onboarding_completed", true).apply()
        }
        // Le clavier d'essai (dictionnaires + moteur de suggestions chargés
        // dans le processus de l'app) n'a plus de raison d'exister une fois
        // la configuration terminée : la carte qui l'hébergeait disparaît
        // du wizard, mais l'objet restait sinon référencé indéfiniment
        demoKeyboardManager?.cleanup()
        demoKeyboardManager = null
        demoEngine = null
        demoEngineReady = false

        // La pochette « Moien » attend le premier mot. Ouverte à la sélection du
        // clavier, elle tombait au moment exact où l'on touchait le champ
        // d'essai, prenait ce toucher, et l'étape 3 se faisait derrière elle.
        // Si le mot a déjà été écrit (ailleurs, ou avant ce rafraîchissement),
        // elle s'ouvre tout de suite ; sinon c'est [planifierPochette] qui
        // l'ouvre, une fois la frappe arrêtée.
        if (aEcritUnMot()) maybeShowActivationSuccessCard()
    }

    /** Écoute du jalon `funnel_first_word`, tenue ici : l'abonnement est faible. */
    private var ecoutePremierMot: SharedPreferences.OnSharedPreferenceChangeListener? = null
    private val minuteriePochette = Handler(Looper.getMainLooper())
    private val ouvrirPochetteApresPause = Runnable {
        if (!isFinishing && !isDestroyed && aEcritUnMot()) maybeShowActivationSuccessCard()
    }

    /**
     * Ouvre la pochette « Moien » après une pause dans la frappe, jamais au
     * milieu : l'étape 3 propose d'écrire « Moien alleguer », et une pochette
     * ouverte après le premier mot baisserait le clavier avant le second.
     */
    private fun planifierPochette() {
        if (onboardingPrefs().getBoolean("activation_success_card_shown", false)) return
        minuteriePochette.removeCallbacks(ouvrirPochetteApresPause)
        minuteriePochette.postDelayed(ouvrirPochetteApresPause, DELAI_POCHETTE_MS)
    }

    // Récompense l'utilisateur juste après un parcours d'activation identifié
    // comme un point de friction (réglages système, sélecteur) : un seul
    // affichage, jamais reposé même si l'onboarding se rejoue. La récompense
    // est la carte « Moien », versée au carnet et ouverte comme une pochette ;
    // le partage vient ensuite, une fois la pochette refermée. Le message
    // proposé au partage est fixe, écrit avant que l'utilisateur ait tapé
    // quoi que ce soit avec le clavier — aucun contenu personnel n'est lu.
    private fun maybeShowActivationSuccessCard() {
        val prefs = onboardingPrefs()
        if (prefs.getBoolean("activation_success_card_shown", false)) return
        prefs.edit().putBoolean("activation_success_card_shown", true).apply()

        // L'onboarding lève le clavier sur le champ d'essai dès que le clavier
        // est sélectionné, et la fenêtre rétrécie coupait la carte sous la
        // plaque du nom : le sens, qui est ce qu'on offre, restait caché.
        pochetteAccueilOuverte = true
        currentFocus?.clearFocus()
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(window.decorView.windowToken, 0)

        val ctx = applicatifDansLaLangue()
        Thread {
            val neuve = CarteAccueil.offrir(ctx)
            TranslationDictionary.charger(ctx)
            TranslationDictionary.chargerExemples(ctx)
            val contenu = Carnet.cartes(ctx).firstOrNull { it.forme == CarteAccueil.FORME }
                ?.let { CarteCarnet.contenu(ctx, it) }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (contenu == null) {
                    pochetteAccueilOuverte = false
                    reporterPartage()
                    return@runOnUiThread
                }
                Booster.ouvrir(
                    hote = findViewById(android.R.id.content),
                    jeu = JeuCarte.ACCUEIL,
                    contenus = listOf(contenu),
                    nouvelles = if (neuve) setOf(CarteAccueil.FORME) else emptySet(),
                    animations = !Pochette.animationsReduites(ctx),
                    surCarnet = { CarnetFragment().show(supportFragmentManager, "carnet") },
                    surFin = {
                        pochetteAccueilOuverte = false
                        reporterPartage()
                        window.decorView.postDelayed({ proposerVisite() }, 600L)
                    }
                )
            }
        }.start()
    }

    /**
     * Le partage n'est plus proposé dans la foulée de la pochette : c'était la
     * deuxième fenêtre de suite avant même d'avoir vraiment écrit. Il l'est à
     * l'ouverture suivante de l'application, une seule fois, et prend alors la
     * place des demandes d'avis et de notifications, pour ne pas les empiler.
     */
    private fun reporterPartage() {
        onboardingPrefs().edit().putBoolean(PREF_PARTAGE_EN_ATTENTE, true).apply()
    }

    /** Vrai si la fenêtre de partage a été montrée. */
    private fun proposerPartageEnAttente(): Boolean {
        val prefs = onboardingPrefs()
        if (!prefs.getBoolean(PREF_PARTAGE_EN_ATTENTE, false)) return false
        // « Il est activé ! » au-dessus de la carte « Revenir au clavier »
        // se contredirait : le partage attend que le clavier soit de retour.
        if (!isKeyboardEnabled() || !isKeyboardSelected()) return false
        prefs.edit().remove(PREF_PARTAGE_EN_ATTENTE).apply()
        showActivationShareDialog(carteOfferte = true)
        return true
    }

    private fun showActivationShareDialog(carteOfferte: Boolean) {
        val bravo = getString(R.string.sa_bravo_et_ass_geschafft_le)
        AlertDialog.Builder(this)
            .setTitle("🎉 De Lëtzebuerger Clavier ass aktivéiert !")
            .setMessage(if (carteOfferte) getString(R.string.sa_la_carte_moien_est_dans, bravo) else bravo)
            .setPositiveButton(getString(R.string.sa_partager_la_nouvelle)) { _, _ -> shareActivationSuccess() }
            .setNegativeButton(getString(R.string.sa_plus_tard), null)
            .setCancelable(true)
            .show()
    }

    // Partage natif (chooser Android), message pré-rédigé et fixe : célèbre
    // l'activation, pas un contenu écrit par l'utilisateur
    private fun shareActivationSuccess() {
        val message = getString(R.string.sa_ech_schreiwen_elo_op_letzebuergesch, packageName) +
            SHARE_HASHTAG
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            startActivity(Intent.createChooser(intent, getString(R.string.sa_partager_le_letzebuergesch_clavier)))
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur partage activation: ${e.message}")
            Toast.makeText(this, getString(R.string.sa_impossible_de_partager_pour_le), Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Demande d'avis Google Play (In-App Review), déclenchée seulement après
     * un vrai usage du clavier (flag posé par le service IME) et à partir de
     * la 2ᵉ ouverture de l'app — le moment où l'utilisateur revient de lui-même.
     * L'API Play limite elle-même la fréquence d'affichage ; on ne tente
     * qu'une fois pour ne pas consommer le quota inutilement.
     */
    private fun maybeAskForReview() {
        // Mêmes clés que dans KreyolInputMethodServiceRefactored
        val prefs = getSharedPreferences("lux_onboarding_prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("first_real_use_tip_shown", false)) return
        if (prefs.getBoolean("review_flow_requested", false)) return

        val openCount = prefs.getInt("settings_open_count_after_use", 0) + 1
        prefs.edit().putInt("settings_open_count_after_use", openCount).apply()
        if (openCount < 2) return

        try {
            val manager = ReviewManagerFactory.create(this)
            manager.requestReviewFlow().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    prefs.edit().putBoolean("review_flow_requested", true).apply()
                    manager.launchReviewFlow(this, task.result)
                    Log.d("SettingsActivity", "Flux d'avis Google Play lancé")
                } else {
                    Log.d("SettingsActivity", "Flux d'avis indisponible: ${task.exception?.message}")
                }
            }
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur demande d'avis: ${e.message}")
        }
    }
    
    /**
     * La pastille de l'onglet statistiques n'était lue qu'au moment de
     * construire la barre d'onglets, donc uniquement au démarrage à froid.
     * Un palier franchi pendant que l'application dormait dans la pile des
     * tâches restait invisible au retour (constaté sur émulateur le
     * 08/08/2026) — et quand la permission de notification a été refusée,
     * cette pastille est le seul signal qui existe.
     */
    override fun onResume() {
        super.onResume()
        // Revenu dans l'appli, de lui-même ou ramené : plus rien à guetter.
        arreterGuetActivation()

        // Une fois par installation : les shaders des cartes se compilent ici,
        // sur un écran immobile, et non au retournement de la première carte.
        com.example.kreyolkeyboard.carnet.ChauffeCartes.planifier(this)

        // Laisse l'accueil se poser avant de proposer la visite.
        window.decorView.postDelayed({ proposerVisite() }, 900L)

        if (::tabBar.isInitialized && hasPendingLevelBadge() != levelBadgeDrawn) {
            Log.d("SettingsActivity", "🔄 Pastille de niveau à rafraîchir au retour au premier plan")
            updateTabBar()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Sauvegarder l'onglet actif avant que l'activité soit recréée
        outState.putInt("currentTab", currentTab)
        outState.putInt("jeuOuvert", jeuOuvert)
        visite?.let {
            outState.putInt("visiteEtape", it.etapeCourante)
            outState.putString("visiteSujet", visiteSujet?.name)
        }
        Log.d("SettingsActivity", "💾 Sauvegarde de l'onglet actif: $currentTab")
    }
    
    override fun onDestroy() {
        // 🔧 FIX CRITIQUE: Annuler toutes les coroutines de l'activité
        activityScope.cancel()
        ecoutePremierMot?.let { onboardingPrefs().unregisterOnSharedPreferenceChangeListener(it) }
        ecoutePremierMot = null
        minuteriePochette.removeCallbacks(ouvrirPochetteApresPause)
        arreterGuetActivation()
        Log.d("SettingsActivity", "✅ Coroutines de l'activité annulées proprement")
        
        super.onDestroy()
    }
    
    /**
     * 🔧 FIX CRITIQUE: Ajouter délai avant fermeture pour éviter "Consumer closed input channel"
     * Laisse le temps aux derniers événements tactiles d'être traités
     */
    override fun onBackPressed() {
        // Délai de 100ms pour traiter les événements en cours
        Handler(Looper.getMainLooper()).postDelayed({
            super.onBackPressed()
        }, 100)
    }
    
    /**
     * Sur une tablette couchée, les onglets passent dans un rail à gauche.
     *
     * En haut, ils prenaient 70 dp sur les 800 de hauteur, et c'est la hauteur
     * qui manque aux jeux à grille ; la largeur, elle, est en trop. Le bandeau
     * bleu reste en haut, sur toute la largeur.
     */
    private fun navigationLaterale(): Boolean = DeuxColonnes.actives(this)

    /** Le bandeau bleu : titre et engrenage des réglages du clavier. */
    /**
     * Le bandeau de l'application, en carton et à l'encre depuis la 74.0.0.
     *
     * Il était un aplat bleu `#0080FF` hérité du clavier créole, hors du
     * drapeau et à 3,80:1 sous son titre blanc. Le titre est maintenant posé
     * à l'encre sur le carton de la coque (13,74:1), aligné à gauche comme
     * sur une page, et les deux commandes sont des pastilles de papier : on
     * voit qu'on peut appuyer dessus sans qu'elles crient.
     */
    private fun createAppHeader(): LinearLayout {
            val densite = resources.displayMetrics.density
            val appHeader = LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
                gravity = Gravity.CENTER_VERTICAL
                val marge = Matiere.dp(this@SettingsActivity, 12f)
                setPadding(Matiere.dp(this@SettingsActivity, 16f), marge,
                    Matiere.dp(this@SettingsActivity, 12f), marge)
            }

            val appTitle = TextView(this@SettingsActivity).apply {
                text = "De Lëtzebuerger Clavier"
                textSize = 22f
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
            }

            /**
             * Une commande du bandeau : une pastille de papier de 48 dp, le
             * tracé à l'encre. Icône vectorielle et non emoji, pour que le
             * dessin ne dépende pas de la police du téléphone.
             */
            fun pastille(etiquette: String, icone: Int, description: String, action: () -> Unit) =
                ImageView(this@SettingsActivity).apply {
                    tag = etiquette
                    setImageResource(icone)
                    scaleType = ImageView.ScaleType.CENTER_INSIDE
                    imageTintList = android.content.res.ColorStateList.valueOf(
                        Matiere.couleur(Matiere.ENCRE)
                    )
                    contentDescription = description
                    background = Matiere.papier(this@SettingsActivity, rayon = 24f)
                    val zone = (48 * densite).toInt()
                    layoutParams = LinearLayout.LayoutParams(zone, zone).apply {
                        marginStart = Matiere.dp(this@SettingsActivity, 8f)
                    }
                    val marge = (11 * densite).toInt()
                    setPadding(marge, marge, marge, marge)
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { action() }
                }

            appHeader.addView(appTitle)
            // L'aide avant l'engrenage : on la consulte plus souvent que les
            // réglages, et elle reste à portée du pouce sur tous les onglets.
            appHeader.addView(pastille("visite_aide", R.drawable.ic_aide,
                getString(R.string.aide_titre)) { ouvrirSommaireVisite() })
            appHeader.addView(pastille("visite_reglages", R.drawable.ic_settings_gear,
                getString(R.string.ks_titre)) {
                startActivity(Intent(this@SettingsActivity, KeyboardSettingsActivity::class.java))
            })
            return appHeader
    }

    /**
     * La barre des quatre destinations.
     *
     * Depuis la 74.0.0 elle est **en bas** sur téléphone, à portée du pouce,
     * et ne porte plus le bandeau : celui-ci est posé séparément en haut de
     * l'écran. Sur tablette couchée, elle reste le rail vertical de gauche
     * ([DeuxColonnes]), et le bandeau garde sa place au-dessus.
     */
    private fun createTabBar(): LinearLayout {
        val rail = navigationLaterale()
        return LinearLayout(this).apply {
            orientation = if (rail) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            layoutParams = if (rail) {
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
                )
            } else {
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            setBackgroundColor(Matiere.couleur(Matiere.FOND))

            // Le filet qui détache la barre du contenu. En bas de l'écran il
            // passe au-dessus d'elle ; dans le rail, à sa droite. Plus
            // d'élévation : une ombre portée sous une barre de carton la
            // ferait flotter.
            val separator = View(this@SettingsActivity).apply {
                layoutParams = if (rail) {
                    LinearLayout.LayoutParams(Matiere.dp(this@SettingsActivity, 1f),
                        LinearLayout.LayoutParams.MATCH_PARENT)
                } else {
                    LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        Matiere.dp(this@SettingsActivity, 1f))
                }
                setBackgroundColor(Matiere.couleur(Matiere.FILET))
            }

            val tabContainer = LinearLayout(this@SettingsActivity).apply {
                orientation = if (rail) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
                layoutParams = if (rail) {
                    LinearLayout.LayoutParams(
                        (RAIL_LARGEUR_DP * resources.displayMetrics.density).toInt(),
                        LinearLayout.LayoutParams.MATCH_PARENT
                    )
                } else {
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                }
                gravity = if (rail) Gravity.CENTER_HORIZONTAL or Gravity.TOP else Gravity.CENTER
                val marge = Matiere.dp(this@SettingsActivity, 6f)
                if (rail) setPadding(0, Matiere.dp(this@SettingsActivity, 8f), 0, 0)
                else setPadding(marge, marge, marge, marge)
            }

            // Haut : une fois le clavier installé, l'onglet montre le jour.
            tabContainer.addView(createTab(0, R.drawable.ic_onglet_haut, "Haut"))
            // Spiller : les sept jeux et le carnet derrière une destination.
            tabContainer.addView(createTab(1, R.drawable.ic_onglet_spiller, "Spiller"))
            tabContainer.addView(createTab(2, R.drawable.ic_onglet_wierderbuch, "Wierderbuch"))
            // Mäi Lëtzebuergesch en dernier (demande du propriétaire, 2026-09-15).
            tabContainer.addView(createTab(3, R.drawable.ic_onglet_progres, "Mäi Lëtzebuergesch"))

            // Guide et À Propos ne sont pas des onglets : ce sont des pages de
            // référence que l'on lit une fois. Elles s'ouvrent en plein écran
            // depuis le pied de l'onglet Haut (voir SheetFragment).

            if (rail) {
                addView(tabContainer)
                addView(separator)
            } else {
                addView(separator)
                addView(tabContainer)
            }
        }
    }
    
    /** Préférences partagées avec le service de saisie pour la progression. */
    private fun gamificationPrefs() =
        getSharedPreferences("lux_gamification_prefs", Context.MODE_PRIVATE)

    /** Un palier a-t-il été franchi sans que l'utilisateur ait rouvert ses statistiques ? */
    private fun hasPendingLevelBadge(): Boolean =
        gamificationPrefs().getBoolean(PREF_LEVEL_BADGE_PENDING, false)

    /**
     * Un onglet : le dessin au-dessus du mot, sur une tuile de bois quand il
     * est actif.
     *
     * L'emoji a disparu en 74.0.0 : quatre emojis de familles différentes
     * (une maison en couleur, une manette grise, des livres, un graphique)
     * ne faisaient pas une barre, et chaque téléphone les dessinait à sa
     * façon. Quatre tracés à l'encre, de la même main, les remplacent.
     * L'actif se lit à trois signes et non à la seule couleur : la tuile de
     * bois sombre, le mot en gras, le dessin plein.
     */
    private fun createTab(tabIndex: Int, icone: Int, label: String): LinearLayout {
        val actif = tabIndex == currentTab
        val densite = resources.displayMetrics.density
        return LinearLayout(this).apply {
            tag = "visite_onglet_$tabIndex"
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            val h = Matiere.dp(this@SettingsActivity, 6f)
            setPadding(h, Matiere.dp(this@SettingsActivity, 8f), h,
                Matiere.dp(this@SettingsActivity, 6f))
            layoutParams = if (navigationLaterale()) {
                // Dans le rail : empilés en haut, chacun à sa hauteur.
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = (4 * densite).toInt()
                    marginStart = Matiere.dp(this@SettingsActivity, 6f)
                    marginEnd = Matiere.dp(this@SettingsActivity, 6f)
                }
            } else {
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    .apply { marginStart = 1; marginEnd = 1 }
            }
            // Même hauteur pour les quatre : « Mäi Lëtzebuergesch » passe à la
            // ligne, et sans plancher commun sa tuile serait plus haute que
            // les autres.
            minimumHeight = Matiere.dp(this@SettingsActivity, 60f)
            // La tuile de l'onglet actif : bois foncé, le blanc y fait 13,82:1.
            background = if (actif) Matiere.pilule(this@SettingsActivity, Matiere.ENCRE_BOIS, 14f)
                else null
            val encre = Matiere.couleur(if (actif) Matiere.BOIS_CLAIR else Matiere.ENCRE_ATTENUEE)

            val iconeVue = ImageView(this@SettingsActivity).apply {
                setImageResource(icone)
                scaleType = ImageView.ScaleType.FIT_CENTER
                imageTintList = android.content.res.ColorStateList.valueOf(encre)
                val cote = (26 * densite).toInt()
                layoutParams = LinearLayout.LayoutParams(cote, cote)
            }

            val labelView = TextView(this@SettingsActivity).apply {
                text = label
                // 11sp : quatre onglets se partagent la largeur, et
                // « Wierderbuch », le plus long, tient largement.
                textSize = 11f
                gravity = Gravity.CENTER
                setPadding(0, Matiere.dp(this@SettingsActivity, 3f), 0, 0)
                // Garde-fou : un libellé plus long qu'attendu passe à la ligne
                // ou se termine en points de suspension, jamais ne repousse
                // ses voisins.
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
                setTextColor(if (actif) Color.WHITE else encre)
                setTypeface(null, if (actif) Typeface.BOLD else Typeface.NORMAL)
            }

            // Pastille de niveau non vu : le franchissement d'un palier n'est
            // célébré qu'au dessin du contenu de l'onglet. Sans ce repère,
            // quelqu'un qui reste sur Haut ne saurait jamais qu'il a quelque
            // chose à y voir.
            if (tabIndex == TAB_STATS && hasPendingLevelBadge()) {
                levelBadgeDrawn = true
                addView(FrameLayout(this@SettingsActivity).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    addView(iconeVue)
                    addView(View(this@SettingsActivity).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            (10 * densite).toInt(), (10 * densite).toInt()
                        ).apply { gravity = Gravity.TOP or Gravity.END }
                        background = GradientDrawable().apply {
                            shape = GradientDrawable.OVAL
                            setColor(Color.parseColor(Encres.ORANGE))
                            setStroke((2 * densite).toInt(),
                                Matiere.couleur(if (actif) Matiere.ENCRE_BOIS else Matiere.FOND))
                        }
                    })
                })
            } else {
                if (tabIndex == TAB_STATS) levelBadgeDrawn = false
                addView(iconeVue)
            }
            addView(labelView)
            setOnClickListener {
                // Calculer la position virtuelle la plus proche pour le tabIndex demandé
                val currentPosition = viewPager.currentItem
                val currentRealTab = currentPosition % SettingsPagerAdapter.REAL_COUNT
                val targetRealTab = tabIndex
                
                // Calculer la distance la plus courte en tenant compte du cycle
                val forwardDistance = (targetRealTab - currentRealTab + SettingsPagerAdapter.REAL_COUNT) % SettingsPagerAdapter.REAL_COUNT
                val backwardDistance = (currentRealTab - targetRealTab + SettingsPagerAdapter.REAL_COUNT) % SettingsPagerAdapter.REAL_COUNT
                
                // Choisir la direction la plus courte
                val distance = minOf(forwardDistance, backwardDistance)
                val targetPosition = if (forwardDistance <= backwardDistance) {
                    currentPosition + forwardDistance
                } else {
                    currentPosition - backwardDistance
                }

                // Défilement animé pour un onglet voisin seulement. Au-delà,
                // ViewPager2 s'arrête en chemin : un saut de trois pages
                // atterrissait une ou deux pages trop tôt, la barre d'onglets
                // affichant pourtant l'onglet demandé — `onPageSelected` reçoit
                // bien la position visée, c'est le défilement qui n'y arrive
                // pas. Constaté sur émulateur pour 0 → 3 (on atterrit sur
                // Wuertsich) et 0 → 5 (on atterrit sur À Propos). Le défaut
                // vaut pour toute distance ≥ 2 et ne dépend pas du nombre
                // d'onglets ; il devient simplement visible depuis l'accueil
                // avec un huitième onglet.
                viewPager.setCurrentItem(targetPosition, distance <= 1)
            }
        }
    }
    
    /**
     * Reconstruit la barre après un changement d'onglet, pour que l'onglet actif
     * change d'aspect.
     *
     * Elle recopiait auparavant toute la construction de [createTabBar], et les deux
     * copies ont divergé : l'engrenage des réglages et la correction de hauteur des
     * onglets n'existaient que dans l'original, donc ne s'affichaient jamais, cette
     * fonction étant appelée dès le premier changement d'onglet. Une seule
     * construction fait désormais autorité.
     */
    private fun updateTabBar() {
        tabBar.removeAllViews()
        val fraiche = createTabBar()
        val enfants = (0 until fraiche.childCount).map { fraiche.getChildAt(it) }
        fraiche.removeAllViews() // une vue ne peut pas avoir deux parents
        enfants.forEach { tabBar.addView(it) }
        // Les enfants neufs n'ont pas encore l'écart de l'encoche (paysage).
        BordABord.ecarterLateralement(enfants)
    }

    // Onglet 1 : Démarrage / Onboarding
    fun createOnboardingContent(): LinearLayout {
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 32)
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val isEnabled = isKeyboardEnabled()
        val isSelected = isKeyboardSelected()
        // Distingue le tout premier setup d'un retour après désélection
        // (mise à jour système, changement de clavier...) : le ton et
        // l'habillage diffèrent, mais les étapes restent les mêmes
        val hasCompletedBefore = onboardingPrefs().getBoolean("onboarding_completed", false)

        // Toute reconstruction complète de l'onglet (retour au premier plan,
        // changement détecté dans les réglages système) rend la main à
        // l'ouverture automatique : c'est l'étape qui reste à faire qui doit
        // être dépliée, pas celle que l'utilisateur avait ouverte à la main
        // deux écrans plus tôt.
        etapeConfigOuverte = null

        // 🔍 Log pour déboguer l'état du clavier
        Log.d("SettingsActivity", "📋 État du clavier: isEnabled=$isEnabled, isSelected=$isSelected")

        // Jalons du tunnel d'activation (horodatés une seule fois)
        if (isEnabled) recordFunnelStep("funnel_keyboard_enabled")
        if (isSelected) recordFunnelStep("funnel_keyboard_selected")

        // Nudge « activation inachevée » : l'utilisateur est allé dans les
        // réglages mais le clavier n'est toujours pas activé — le cas le
        // plus fréquent est l'abandon au second des deux avertissements
        // système (qui annule silencieusement l'activation)
        val settingsVisitAt = onboardingPrefs().getLong("settings_visit_at", 0L)
        if (isEnabled && settingsVisitAt != 0L) {
            onboardingPrefs().edit().remove("settings_visit_at").apply()
        }
        val showIncompleteNudge = !isEnabled && settingsVisitAt != 0L
        if (showIncompleteNudge) recordFunnelStep("funnel_settings_return_no_enable")

        // Retour au clavier après un détour : l'utilisateur a déjà configuré
        // l'application, le clavier est toujours installé, mais ce n'est plus
        // lui qui s'ouvre. C'est l'état où l'on se retrouve après un appui
        // long sur la barre d'espace suivi d'un choix dans le sélecteur
        // système — et l'observation de terrain qui a motivé cette carte est
        // que personne n'en revient tout seul.
        //
        // Android interdit à un clavier de se remettre en service lui-même :
        // un IME peut demander à partir (showInputMethodPicker), jamais à
        // revenir. Une fois l'autre clavier actif, il n'y a plus rien à
        // chercher dans le clavier, et le seul chemin de retour passe par
        // l'application ou par la petite icône de la barre de navigation. La
        // carte est donc placée en tête, avant même la configuration rapide.
        // Depuis la 75.13.0, la carte paraît dans les deux états où le
        // clavier ne sert pas encore : jamais activé ([aActiver]), ou activé
        // mais remplacé par un autre. Les deux se règlent dans un écran
        // système, et le texte seul change ; le bouton mène aux réglages
        // Android dans le premier cas, au sélecteur de claviers dans le
        // second.
        val aActiver = !isEnabled
        val endormi = !isEnabled || !isSelected
        if (endormi) {
            mainLayout.addView(creerClavierEndormi(aActiver))
            mainLayout.addView(createSpacing(16))
        }

        // Accueil « Aujourd'hui » (v29.4.0), montré dans tous les cas depuis
        // la 75.13.0. Il l'était seulement une fois le clavier activé et
        // choisi : le mot du jour, les cartes à revoir, les jeux et le
        // magazine — qui ne dépendent pas du clavier — restaient donc cachés
        // à qui ne l'avait pas encore installé, c'est-à-dire exactement à qui
        // il fallait donner envie. La configuration, elle, reste dans un
        // volet replié sous une seule ligne, et l'appel à l'action est porté
        // par la carte ci-dessus.
        val cible = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding(0, enDp(12), 0, 0)
        }
        // La salutation se tait quand une carte d'appel occupe déjà la tête
        // de l'écran : deux titres de 24 sp l'un sur l'autre, dont un seul
        // demande quelque chose.
        mainLayout.addView(creerAujourdhui(salutation = !endormi))
        // Le correcteur était rangé dans le volet replié ci-dessous, que
        // personne ne rouvre une fois le clavier installé : un utilisateur
        // configuré ne le découvrait jamais. Android interdit de le choisir
        // à sa place, donc on le lui propose ici, jusqu'à ce qu'il le fasse
        // ou qu'il dise « plus tard ». Tant que le clavier dort, il attend :
        // un seul appel à l'action à la fois.
        if (!endormi && !isSpellCheckerSelected() &&
            !onboardingPrefs().getBoolean(PREF_CORRECTEUR_ACCUEIL_MASQUE, false)) {
            mainLayout.addView(carteCorrecteurAccueil())
        }
        mainLayout.addView(createSpacing(8))
        mainLayout.addView(ligneConfiguration(cible, aActiver))
        mainLayout.addView(cible)
        mainLayout.addView(createSpacing(16))

        // Bandeau de réussite : le clavier est utilisable dès qu'il est
        // activé et sélectionné, avant même que l'utilisateur ait écrit quoi
        // que ce soit. Son texte le dit alors sans prétendre que la
        // configuration est terminée, sinon il contredirait l'anneau 2/3.
        if (isEnabled && isSelected) {
            cible.addView(createReadyBanner(aEcritUnMot()))
            cible.addView(createSpacing(12))
        }

        // Carte de configuration, isolée dans son propre conteneur : déplier
        // une étape ne reconstruit qu'elle, et ne refait pas le clavier
        // d'essai (rechargement des dictionnaires, perte du texte déjà tapé
        // dedans).
        val conteneurConfig = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        remplirCarteConfig(conteneurConfig, isEnabled, isSelected, hasCompletedBefore, showIncompleteNudge)
        cible.addView(conteneurConfig)
        cible.addView(createSpacing(24))

        // Essai du clavier : un vrai clavier interactif avec suggestions
        // bilingues, à essayer sans rien installer. Il ouvrait l'onglet, pour
        // que la motivation précède la mécanique, mais il occupait alors toute
        // la hauteur visible et repoussait sous la ligne de flottaison le
        // bouton qui ouvre les réglages Android : l'action attendue de
        // l'utilisateur ne se voyait plus sans faire défiler. Il passe donc
        // sous la carte de configuration, où il reste la première chose que
        // l'on rencontre en descendant. Inutile pour un utilisateur qui
        // revient après une désélection : il connaît déjà.
        if ((!isEnabled || !isSelected) && !hasCompletedBefore) {
            cible.addView(createDemoKeyboardCard())
            cible.addView(createSpacing(24))
        }

        // Correcteur orthographique : fonctionnalité indépendante des 3 étapes
        // critiques (fonctionne même sans avoir activé le clavier Kréyòl),
        // sortie du parcours numéroté pour ne pas laisser croire à une
        // "étape 4" alors que la barre de progression annonce 3 étapes
        if (!endormi) {
            val extrasTitle = TextView(this).apply {
                text = getString(R.string.sa_pour_aller_plus_loin_optionnel)
                textSize = 16f
                setTextColor(Color.parseColor("#666666"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 0, 12)
            }
            cible.addView(extrasTitle)

            cible.addView(createGroussschreiwungCard())
            cible.addView(createSpacing(16))
            cible.addView(createSpellCheckerCard())
            cible.addView(createSpacing(24))
        }

        // Bascule d'un clavier à l'autre : l'aller et le retour n'utilisent
        // pas le même geste (chemins vérifiés à l'émulateur), et c'est le
        // retour vers le luxembourgeois qui bloque les utilisateurs, l'appui long sur
        // la barre d'espace des autres claviers ne changeant que leur propre
        // langue. Affiché une fois la configuration terminée, au moment où la
        // question se pose vraiment.
        if (isEnabled && isSelected) {
            val switchCard = createRoundedCard("#E3F2FD")

            val switchTitle = TextView(this).apply {
                text = getString(R.string.sa_passer_du_francais_au_luxembourgeois)
                textSize = 18f
                setTextColor(Color.parseColor("#0D47A1"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 0, 12)
            }

            val switchIntro = TextView(this).apply {
                text = getString(R.string.sa_letzebuergesch_clavier_ne_remplace_pas)
                textSize = 14f
                setTextColor(Color.parseColor("#1565C0"))
                setLineSpacing(0f, 1.3f)
                setPadding(0, 0, 0, 12)
            }

            val switchAwayTitle = TextView(this).apply {
                text = getString(R.string.sa_quitter_le_luxembourgeois)
                textSize = 15f
                setTextColor(Color.parseColor("#0D47A1"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 0, 4)
            }

            val switchAway = TextView(this).apply {
                text = getString(R.string.sa_appuyez_une_seconde_sur_la)
                textSize = 14f
                setTextColor(Color.parseColor("#1565C0"))
                setLineSpacing(0f, 1.3f)
                setPadding(0, 0, 0, 12)
            }

            val switchBackTitle = TextView(this).apply {
                text = getString(R.string.sa_revenir_au_luxembourgeois)
                textSize = 15f
                setTextColor(Color.parseColor("#0D47A1"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 0, 4)
            }

            val switchBack = TextView(this).apply {
                text = getString(R.string.sa_le_geste_est_pas_symetrique)
                textSize = 14f
                setTextColor(Color.parseColor("#1565C0"))
                setLineSpacing(0f, 1.3f)
                setPadding(0, 0, 0, 12)
            }

            val switchNote = TextView(this).apply {
                text = getString(R.string.sa_le_choix_vaut_pour_toutes)
                textSize = 13f
                setTextColor(Color.parseColor("#5C6BC0"))
                setLineSpacing(0f, 1.3f)
                setPadding(0, 0, 0, 16)
            }

            val switchButton = Button(this).apply {
                text = getString(R.string.sa_ouvrir_le_selecteur_de_claviers_2)
                textSize = 15f
                setBackgroundColor(Color.parseColor("#0080FF"))
                setTextColor(Color.WHITE)
                setPadding(24, 16, 24, 16)
                setOnClickListener { openInputMethodPicker() }
            }

            switchCard.addView(switchTitle)
            switchCard.addView(switchIntro)
            switchCard.addView(switchAwayTitle)
            switchCard.addView(switchAway)
            switchCard.addView(switchBackTitle)
            switchCard.addView(switchBack)
            switchCard.addView(switchNote)
            switchCard.addView(switchButton)

            cible.addView(switchCard)
            cible.addView(createSpacing(16))
        }

        // Section "Astuce" si tout est configuré
        if (isEnabled && isSelected) {
            val tipCard = createRoundedCard("#FFF9E6")
            
            val tipHeader = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, 0, 0, 8)
            }
            
            val tipIcon = TextView(this).apply {
                text = "💡"
                textSize = 24f
                setPadding(0, 0, 12, 0)
            }
            
            val tipTitle = TextView(this).apply {
                text = getString(R.string.sa_astuce_de_la_semaine)
                textSize = 16f
                setTextColor(Color.parseColor(Encres.ORANGE))
                setTypeface(null, Typeface.BOLD)
            }
            
            tipHeader.addView(tipIcon)
            tipHeader.addView(tipTitle)
            
            val tipText = TextView(this).apply {
                text = getTipOfTheWeek()
                textSize = 14f
                setTextColor(Color.parseColor("#666666"))
                setLineSpacing(0f, 1.3f)
            }
            
            tipCard.addView(tipHeader)
            tipCard.addView(tipText)
            
            mainLayout.addView(tipCard)
            mainLayout.addView(createSpacing(16))
            
        }

        // Guide et À Propos ont quitté la barre d'onglets : ce sont des pages
        // qu'on lit une fois, et elles y coûtaient deux neuvièmes de la largeur
        // à chaque ouverture de l'application. Elles atterrissent ici, en pied
        // de l'écran de configuration, qui est déjà l'endroit où l'on vient
        // quand on cherche à comprendre plutôt qu'à jouer.
        mainLayout.addView(createSpacing(8))
        if (ACTUALITES_INLL) {
            mainLayout.addView(createReferenceLink(
                "📰", getString(R.string.act_lien_titre),
                getString(R.string.act_lien_resume),
                SheetFragment.PAGE_ACTUALITES
            ))
            mainLayout.addView(createSpacing(8))
        }
        // Pas de ligne « Wuertschatz, le magazine » en pied : la carte du
        // magazine, plus haut, dit la même chose et mieux (le numéro en
        // cours, sa couverture, « Tous les numéros »). Elle y était tant que
        // l'accueil pouvait être absent de l'écran ; depuis la 75.13.0 il y
        // est toujours.
        // Une seule porte pour l'aide : le guide à lire et la visite guidée
        // étaient deux lignes voisines, et le guide ne parle ni de la dictée
        // ni des cartes. Les deux vivent dans [ouvrirSommaireVisite].
        mainLayout.addView(createReferenceLink(
            "❓", getString(R.string.aide_titre),
            getString(R.string.aide_resume),
            page = null
        ) { ouvrirSommaireVisite() })
        mainLayout.addView(createSpacing(8))
        mainLayout.addView(createReferenceLink(
            "ℹ️", getString(R.string.sa_propos_2),
            getString(R.string.sa_version_sources_des_donnees_licences),
            SheetFragment.PAGE_A_PROPOS
        ))
        mainLayout.addView(createSpacing(16))

        return mainLayout
    }

    // ===== Accueil « Aujourd'hui » =====

    private fun accueilPrefs() = getSharedPreferences(ACCUEIL_PREFS, Context.MODE_PRIVATE)

    /**
     * Retient le dernier jeu ouvert, pour la carte « Reprendre » de l'accueil.
     * Un fichier de préférences à part, hors de la liste de sauvegarde Android :
     * c'est une trace d'usage, elle ne quitte pas le téléphone.
     */
    internal fun retenirDernierJeu(emoji: String, nom: String) {
        accueilPrefs().edit()
            .putString(PREF_DERNIER_JEU_NOM, nom)
            .putString(PREF_DERNIER_JEU_EMOJI, emoji)
            .apply()
    }

    /**
     * Une partie prend tout l'écran : le bandeau et la barre des
     * destinations s'effacent le temps du jeu (74.4.0).
     *
     * Une grille de Kräizwuert ou la table de Wuertmix se jouent au pouce,
     * et les 60 dp de la barre leur manquaient ; surtout, la barre propose
     * de partir ailleurs au moment précis où l'on vient de choisir où être.
     * On revient par le chevron de l'en-tête du jeu, ou par le retour
     * d'Android, qui faisait déjà exactement cela.
     */
    internal fun pleinEcranJeu(actif: Boolean) {
        if (!::enTete.isInitialized) return
        val visible = if (actif) View.GONE else View.VISIBLE
        enTete.visibility = visible
        tabBar.visibility = visible
    }

    /** Ouvre l'onglet Spiller, et le jeu [nom] dedans s'il est donné. */
    private fun ouvrirSpiller(nom: String? = null, retourA: Int? = null) {
        jeuDemande = nom
        revisionDemandee = false
        ongletDOrigine = retourA
        allerAOnglet(TAB_SPILLER)
    }

    /**
     * L'onglet qui a ouvert ce qui est dans le cadre, s'il n'est pas Spiller.
     *
     * Le voyage s'ouvre depuis « Mäi Lëtzebuergesch » (74.7.0) : sa sortie doit
     * y ramener, pas déposer le joueur devant la grille des jeux.
     */
    internal var ongletDOrigine: Int? = null

    /**
     * Un niveau du voyage : son jeu s'ouvre dans Spiller, et la fin de la
     * partie ramène sur « Mäi Lëtzebuergesch », c'est-à-dire sur la carte.
     */
    internal fun jouerUnNiveauDuChemin(nomDuJeu: String) {
        ouvrirSpiller(nomDuJeu, TAB_STATS)
    }

    /** Ouvre la Boîte de Leitner avec sa séance de révision déjà lancée. */
    private fun lancerRevisionDepuisAccueil() {
        jeuDemande = JEU_LEITNER
        revisionDemandee = true
        allerAOnglet(TAB_SPILLER)
    }

    private fun carteAccueil(fond: Int): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(enDp(18), enDp(16), enDp(18), enDp(16))
        background = GradientDrawable().apply {
            cornerRadius = enDp(16).toFloat()
            setColor(fond)
        }
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = enDp(12) }
        isClickable = true
        isFocusable = true
    }

    private fun texteAccueil(texte: CharSequence, taille: Float, couleur: Int, gras: Boolean = false) =
        TextView(this).apply {
            text = texte
            textSize = taille
            setTextColor(couleur)
            if (gras) setTypeface(null, Typeface.BOLD)
            setLineSpacing(0f, 1.15f)
        }

    private fun boutonAccueil(libelle: String, fond: Int, encre: Int, action: () -> Unit) =
        Button(this).apply {
            text = libelle
            textSize = 15f
            isAllCaps = false
            setTextColor(encre)
            background = GradientDrawable().apply {
                cornerRadius = enDp(22).toFloat()
                setColor(fond)
            }
            setPadding(enDp(20), enDp(8), enDp(20), enDp(8))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = enDp(12) }
            setOnClickListener { action() }
        }

    /**
     * L'accueil d'un utilisateur installé : quatre cartes, de la plus urgente
     * à la plus lointaine. Les cartes à revoir d'abord, parce que la
     * répétition espacée ne marche que si l'on revient le jour dit ; le mot du
     * jour ensuite ; le dernier jeu ; la progression, qui se regarde plutôt
     * qu'elle ne s'agit.
     *
     * Le mot du jour et la progression lisent le fichier d'usage, soit
     * plusieurs dizaines de milliers d'entrées : ils se remplissent sur un fil
     * à part pour ne pas figer l'onglet à chaque retour, qui le reconstruit.
     */
    private fun creerAujourdhui(salutation: Boolean = true): LinearLayout {
        val colonne = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val encre = Color.parseColor("#1C1C1C")
        val gris = Color.parseColor("#6B6B6B")

        if (salutation) {
            colonne.addView(texteAccueil("Moien ! 👋", 24f, encre, gras = true))
            colonne.addView(texteAccueil(
                java.util.Locale.getDefault().let { langue ->
                    // L'ordre du jour et du mois suit la langue du téléphone :
                    // « samedi 3 octobre », « Saturday, October 3 ».
                    java.text.SimpleDateFormat(
                        android.text.format.DateFormat.getBestDateTimePattern(langue, "EEEEdMMMM"),
                        langue
                    ).format(java.util.Date()).replaceFirstChar { it.titlecase(langue) }
                },
                14f, gris
            ).apply { setPadding(0, 0, 0, enDp(14)) })
        }

        // 1. Le mot du jour, rempli en arrière-plan. Tant que sa pochette
        // n'est pas déchirée, la carte ne montre pas le mot : elle montre la
        // pochette, et c'est en l'ouvrant qu'on le découvre. Elle passe en
        // tête depuis la 74.1.0 : c'est le geste du jour, celui pour lequel
        // on ouvre l'application, et il ne prend que deux secondes.
        val tvMot = texteAccueil("…", 30f, encre, gras = true)
        val tvGlose = texteAccueil("", 16f, gris).apply { visibility = View.GONE }
        val carteMot = carteAccueil(Color.WHITE)
        garnirCarteDuMotDuJour(carteMot, tvMot, tvGlose)
        motDuJourAReveler["accueil"] = { garnirCarteDuMotDuJour(carteMot, tvMot, tvGlose) }
        colonne.addView(carteMot)

        // 2. Les cartes à revoir, montrées plutôt qu'annoncées.
        colonne.addView(sectionARevoir())

        // 3. La bande des jeux. Une ligne « Rejouer à Wuertmix » tenait
        // lieu de hub sur l'accueil : elle ne proposait qu'un jeu, celui
        // d'hier, et les sept autres n'existaient pas tant qu'on n'avait pas
        // trouvé l'onglet. La bande les montre tous, en vignettes, et met en
        // tête celui que le voyage demande aujourd'hui.
        colonne.addView(bandeDesJeux())

        // 4. Le magazine. Il était une ligne en pied d'accueil, « Wuertschatz,
        // le magazine » : elle disait qu'un magazine existe, jamais ce qu'il y
        // a dedans. Voir [carteMagazine].
        colonne.addView(carteMagazine())

        // La progression a quitté l'accueil en 74.1.0 : elle est le sujet
        // entier de « Mäi Lëtzebuergesch », et sa carte restait souvent sur
        // ses points de suspension, le temps que le fichier d'usage soit lu.

        Thread {
            val (mot, usage) = getWordOfTheDay()
            val forme = formeAffichee(mot)
            val glose = TranslationDictionary.traduire(this, mot)
            val ouverte = MotDuJour.estOuverte(this)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                motDuJourForme = forme
                pochetteMotDuJourEnAttente?.let { attendue ->
                    pochetteMotDuJourEnAttente = null
                    ouvrirPochetteDuMotDuJour(attendue)
                }
                tvMot.text = forme
                if (glose != null) {
                    tvGlose.text = getString(R.string.sa_en_francais_3, glose)
                    tvGlose.visibility = View.VISIBLE
                }
                // La carte se regarnit une fois le mot lu : le premier jour
                // d'un mot neuf, elle a été dessinée avec la pochette d'hier,
                // déjà ouverte, et montrait le nouveau mot sans pochette. Le
                // tirage vient de sceller la sienne (72.0.1).
                garnirCarteDuMotDuJour(carteMot, tvMot, tvGlose)
            }
            // Le reste coûte un actif ou deux, et la carte n'a pas à attendre
            // pour dire le mot : elle se complète ensuite, pochette fermée
            // comme ouverte.
            if (ouverte) {
                // La carte du mot. Elle n'existe au carnet qu'une fois la
                // pochette déchirée, et la préparer coûte les gloses, les
                // exemples et le paysage du lieu.
                val contenu = contenuDuMotDuJour(forme)
                runOnUiThread {
                    if (isFinishing || isDestroyed || contenu == null) return@runOnUiThread
                    contenuMotDuJour = contenu
                    garnirCarteDuMotDuJour(carteMot, tvMot, tvGlose)
                }
            } else {
                // Ce que la pochette a le droit de dire du mot sans le dire :
                // sa rareté, sa longueur, et qu'on ne l'a jamais écrit. Le
                // tirage écarte justement les mots déjà écrits, mais il
                // retombe sur son dernier choix quand toutes les bandes sont
                // épuisées : d'où la seconde phrase.
                val indices = runCatching {
                    getString(
                        if (usage > 0) R.string.sa_pochette_indices_connu
                        else R.string.sa_pochette_indices_neuf,
                        getString(Rarete.pourRang(rangDeLaForme(forme)).libelle), forme.length
                    )
                }.getOrNull()
                runOnUiThread {
                    if (isFinishing || isDestroyed || indices == null) return@runOnUiThread
                    indicesPochette = indices
                    if (!MotDuJour.estOuverte(this)) garnirCarteDuMotDuJour(carteMot, tvMot, tvGlose)
                }
            }
        }.start()

        // Sur une tablette couchée, les cartes tiennent en deux rangées sous
        // la salutation et la date.
        if (DeuxColonnes.actives(this)) DeuxColonnes.parPaires(colonne, 2)

        return colonne
    }

    /**
     * Les cartes à revoir aujourd'hui, montrées plutôt qu'annoncées.
     *
     * Jusqu'à la 74.0.0, l'accueil disait « 12 cartes à revoir » sur un aplat
     * violet. On ne voyait pas une seule carte, alors que ce sont elles qu'on
     * vient chercher, et c'est le seul endroit de l'application où le carnet
     * se montre sans qu'on l'ouvre. Trois vignettes, les mêmes que dans le
     * carnet et l'Adventskalenner ([CarteCarnet.vignette]), et le compte à
     * droite du surtitre pour celles qui ne tiennent pas.
     *
     * Elles se préparent sur un fil : [CarteCarnet.contenu] lit le
     * dictionnaire et ses exemples, ce qui figerait l'onglet à chaque retour.
     */
    /**
     * La bande des jeux de l'accueil : les neuf vignettes, à faire défiler,
     * le niveau du jour en tête.
     *
     * Elle donne à l'accueil ce que le hub a déjà : de quoi reconnaître un
     * jeu sans le lire. L'ordre n'est pas figé, c'est le propos : le jeu du
     * niveau en cours vient d'abord, puis le dernier joué, puis les autres
     * dans l'ordre du hub.
     */
    private fun bandeDesJeux(): View {
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        val largeur = enDp(128)

        val bloc = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = enDp(12) }
        }

        bloc.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(enDp(2), 0, enDp(2), enDp(8))
            addView(Matiere.surtitre(this@SettingsActivity, getString(R.string.accueil_jouer)),
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(texteAccueil(getString(R.string.accueil_tous_les_jeux), 14f, gris, gras = true).apply {
                setOnClickListener { ouvrirSpiller() }
            })
        })

        // L'ordre : le niveau du jour, puis le dernier joué, puis le hub.
        val duChemin = com.example.kreyolkeyboard.chemin.Chemin.let { c ->
            c.niveau(c.actuel(this))?.jeu?.nom
        }
        val dernier = accueilPrefs().getString(PREF_DERNIER_JEU_NOM, null)
        val tous = JeuCarte.JEUX.map { it.nom }
        val ordre = (listOfNotNull(duChemin, dernier).filter { it in tous } + tous).distinct()

        val rangee = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(enDp(2), 0, enDp(2), enDp(4))
        }
        ordre.forEach { nom ->
            val jeu = JeuCarte.JEUX.firstOrNull { it.nom == nom } ?: return@forEach
            val scene = VignetteJeu.scenePour(nom) ?: return@forEach
            rangee.addView(VignetteJeu(this, nom, scene, jeu.couleur).apply {
                setOnClickListener { ouvrirSpiller(nom) }
            }, LinearLayout.LayoutParams(largeur, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                marginEnd = enDp(10)
            })
        }
        bloc.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(rangee)
        })
        return bloc
    }

    private fun sectionARevoir(): View {
        val bloc = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = enDp(4); bottomMargin = enDp(12) }
        }
        val file = Carnet.file(this)
        val total = Carnet.taille(this)

        // Rien à revoir : une carte de papier, et l'invitation à en gagner.
        if (file.isEmpty()) {
            bloc.addView(carteAccueil(Matiere.couleur(Matiere.PAPIER)).apply {
                val encre = Matiere.couleur(Matiere.ENCRE)
                val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
                if (total > 0) {
                    addView(texteAccueil(getString(R.string.sa_rien_revoir_aujourd_hui), 20f, encre, gras = true))
                    addView(texteAccueil(
                        resources.getQuantityString(R.plurals.accueil_cartes_carnet, total, total), 14f, gris))
                    addView(boutonAccueil(getString(R.string.sa_gagner_autres_cartes),
                        Carnet.COULEUR, Color.WHITE) { ouvrirSpiller() })
                } else {
                    addView(texteAccueil(getString(R.string.sa_votre_carnet_est_vide), 20f, encre, gras = true))
                    addView(texteAccueil(getString(R.string.sa_chaque_mot_trouve_dans_un), 14f, gris))
                    addView(boutonAccueil(getString(R.string.sa_jouer),
                        Carnet.COULEUR, Color.WHITE) { ouvrirSpiller() })
                }
                setOnClickListener { ouvrirSpiller() }
            })
            return bloc
        }

        val dues = Carnet.aRevoir(this)
        bloc.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(Matiere.surtitre(this@SettingsActivity,
                getString(R.string.accueil_a_revoir_aujourdhui)).apply {
                layoutParams = LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(texteAccueil(
                resources.getQuantityString(R.plurals.cartes, dues, dues),
                14f, Matiere.couleur(Matiere.ENCRE_ATTENUEE), gras = true))
        })

        // Trois vignettes de front, au plus : au-delà elles deviennent des
        // timbres où le mot ne se lit plus.
        val montrees = file.take(3)
        val ecart = enDp(10)
        // La largeur utile : l'écran (moins le rail sur tablette) moins les
        // marges de la colonne de l'accueil.
        val largeur = LargeurLecture.largeurEcran(this) - enDp(32)
        val cote = ((largeur - ecart * (montrees.size - 1)) / montrees.size).coerceAtMost(enDp(150))
        val rangee = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, cote
            ).apply { topMargin = enDp(2) }
        }
        // Les places des cartes, creusées, le temps que le dictionnaire se
        // charge : au premier lancement il met plusieurs secondes, et sans
        // elles l'accueil montre un trou entre son surtitre et son bouton.
        montrees.indices.forEach { i ->
            rangee.addView(View(this).apply { background = Matiere.creux(this@SettingsActivity, 14f) },
                LinearLayout.LayoutParams(cote, cote).apply { if (i > 0) marginStart = ecart })
        }
        bloc.addView(rangee)

        bloc.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = enDp(10) }
            addView(texteAccueil(getString(R.string.sa_quelques_minutes_suffisent), 14f,
                Matiere.couleur(Matiere.ENCRE_ATTENUEE)).apply {
                layoutParams = LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(boutonAccueil(getString(R.string.sa_reviser_maintenant),
                Carnet.COULEUR, Color.WHITE) {
                lancerRevisionDepuisAccueil()
            }.apply { (layoutParams as LinearLayout.LayoutParams).topMargin = 0 })
        })

        val ctx = applicatifDansLaLangue()
        Thread {
            TranslationDictionary.charger(ctx)
            Carnet.preparer(ctx)
            val contenus = montrees.map { CarteCarnet.contenu(ctx, it) }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                rangee.removeAllViews()
                contenus.forEachIndexed { i, contenu ->
                    rangee.addView(CarteCarnet.vignette(this, contenu, cote).apply {
                        setOnClickListener { lancerRevisionDepuisAccueil() }
                    }, LinearLayout.LayoutParams(cote, cote).apply {
                        if (i > 0) marginStart = ecart
                    })
                }
            }
        }.start()
        return bloc
    }

    /**
     * La carte du mot du jour, dans l'un de ses deux états : la pochette
     * scellée tant qu'elle n'a pas été déchirée, le mot et son sens ensuite.
     *
     * La pochette est un rappel de celle qui suit chaque partie : le kraft de
     * [JeuCarte.PAPIER], son or, et la ligne de pointillés où passe le doigt.
     * Elle n'essaie pas d'en être une miniature fidèle : le vrai sachet, avec
     * son emblème, son serti et sa déchirure, arrive plein écran au toucher.
     */
    /** Une pastille de carte d'accueil : un mot court sur une pilule. */
    private fun pastilleAccueil(texte: String, fond: String, encre: Int) =
        TextView(this).apply {
            text = texte
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            setTextColor(encre)
            background = Matiere.pilule(this@SettingsActivity, fond, 10f)
            setPadding(enDp(8), enDp(2), enDp(8), enDp(3))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { rightMargin = enDp(6) }
        }

    /** Le filet qui sépare deux lignes d'une même carte. */
    private fun filetAccueil() = View(this).apply {
        setBackgroundColor(Matiere.couleur(Matiere.FILET))
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, enDp(1)
        ).apply { topMargin = enDp(13); bottomMargin = enDp(11) }
    }

    /** La couverture d'un numéro, ou sa place creusée le temps qu'elle vienne. */
    /**
     * La couverture du numéro, et le nuage quand il n'est pas encore sur le
     * téléphone (75.12.0, demande du propriétaire).
     *
     * Un numéro ne part du site que lorsqu'on le demande, et la carte ne le
     * disait pas : « Lire » promettait une lecture immédiate là où il y a
     * 7 Mo à faire venir. Le nuage à la flèche le dit sans un mot, comme
     * toutes les bibliothèques le font, et il disparaît une fois le numéro
     * posé sur le téléphone.
     */
    private fun couvertureMagazine(
        image: Bitmap?, largeur: Int, hauteur: Int, aTelecharger: Boolean = false
    ): View {
        val couverture = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            if (image != null) setImageBitmap(image)
            else background = Matiere.creux(this@SettingsActivity, 3f)
        }
        val dehors = LinearLayout.LayoutParams(enDp(largeur), enDp(hauteur)).apply {
            rightMargin = enDp(14)
        }
        if (!aTelecharger) return couverture.apply { layoutParams = dehors }
        // La pastille suit la couverture : la même part de l'image, qu'elle
        // soit montrée en 72 ou en 96 dp.
        val pastille = (largeur / 3.4f).toInt().coerceIn(22, 30)
        return FrameLayout(this).apply {
            layoutParams = dehors
            addView(couverture, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
            addView(ImageView(this@SettingsActivity).apply {
                setImageResource(R.drawable.ic_nuage_telecharger)
                val marge = enDp(5)
                setPadding(marge, marge, marge, marge)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(0xCC1A1A1A.toInt())
                }
                contentDescription = getString(R.string.mag_telecharger)
            }, FrameLayout.LayoutParams(
                enDp(pastille), enDp(pastille), Gravity.BOTTOM or Gravity.END
            ).apply { bottomMargin = enDp(6); rightMargin = enDp(6) })
        }
    }

    /**
     * La carte du magazine sur l'accueil (75.9.0, l'idée vient de KreyolKeyb
     * 27.20.0, réécrite ici pour nos quatre séries).
     *
     * Le magazine est entré dans l'application en 75.6.0 et l'accueil n'en
     * disait rien : une ligne en pied d'écran, un emoji, un titre. Une ligne
     * annonce qu'un magazine existe ; elle ne donne pas envie de l'ouvrir, et
     * elle ne dit pas qu'on en avait commencé un.
     *
     * **Deux états, et le premier parle de vous** :
     *
     * - un numéro commencé et pas fini ([Magazine.derniereLecture]) : la
     *   carte propose de le reprendre, avec la page où l'on s'est arrêté et
     *   une barre qui la montre. Lu jusqu'au bout, il ne se reprend plus et
     *   la carte revient à l'état suivant ;
     * - sinon un numéro à découvrir ([Magazine.misEnAvant]) : sa couverture
     *   en grand, son niveau, son titre, et une pastille « Nouveau » **tant
     *   qu'il n'a pas été ouvert**. Une pastille qui reste allumée après coup
     *   apprend à ne plus la croire.
     *
     * Dans les deux cas, une ligne mène à la liste complète : c'est elle qui
     * rattrape le choix de niveau que la carte a fait à notre place.
     *
     * Tout ce qui lit les actifs et les préférences se fait sur un fil, comme
     * le mot du jour et les cartes à revoir. L'esquisse (la couverture
     * creusée et deux lignes) est posée d'emblée, sinon l'accueil montre un
     * trou le temps d'un démarrage à froid.
     */
    /** Ce que la pochette du jour dit du mot sans le dire. Voir [garnirCarteDuMotDuJour]. */
    private var indicesPochette: String? = null

    /** La carte du mot du jour, une fois la pochette ouverte. */
    private var contenuMotDuJour: ContenuCarte? = null

    /** De quoi refaire la carte du magazine quand sa feuille se referme. */
    private var magazineARafraichir: (() -> Unit)? = null

    /** Appelé par [SheetFragment] à la fermeture du magazine. */
    internal fun rafraichirLeMagazine() = magazineARafraichir?.invoke()

    private fun carteMagazine(): View {
        val carte = carteAccueil(Color.WHITE)
        garnirCarteMagazine(carte)
        // Lire un numéro change ce que la carte doit dire, et l'accueil ne se
        // reconstruit pas derrière une feuille : c'est elle qui le rappelle
        // en se refermant.
        magazineARafraichir = { garnirCarteMagazine(carte) }
        return carte
    }

    /** Remplit (ou refait) la carte du magazine. Voir [carteMagazine]. */
    private fun garnirCarteMagazine(carte: LinearLayout) {
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        carte.removeAllViews()
        carte.addView(Matiere.surtitre(this, getString(R.string.mag_accueil_surtitre)).apply {
            (layoutParams as? LinearLayout.LayoutParams)?.bottomMargin = enDp(8)
        })
        val esquisse = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(couvertureMagazine(null, 96, 136))
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(texteAccueil(getString(R.string.mag_lien_titre), 19f, encre, gras = true))
                addView(texteAccueil(getString(R.string.mag_lien_resume), 13f, gris))
            })
        }
        carte.addView(esquisse)
        carte.setOnClickListener { ouvrirLeMagazine(null) }

        Thread {
            val tous = Magazine.numeros(this)
            val reprise = Magazine.derniereLecture(this)?.takeIf { !it.finie() }
            val aDecouvrir = if (reprise == null) Magazine.misEnAvant(this) else null
            val neuf = aDecouvrir != null && !Magazine.estOuvert(this, aDecouvrir)
            val montre = (reprise?.numero ?: aDecouvrir) ?: return@Thread
            val couverture = Magazine.couverture(this, montre)
            val aTelecharger = !Magazine.estTelecharge(this, montre)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                carte.removeView(esquisse)
                if (reprise != null) remplirReprise(carte, reprise, couverture, aTelecharger)
                else remplirADecouvrir(carte, aDecouvrir!!, couverture, neuf, aTelecharger)
                carte.addView(texteAccueil(
                    getString(R.string.mag_accueil_tous, tous.size), 14f,
                    Color.parseColor("#1976D2")
                ).apply {
                    setPadding(0, enDp(10), 0, 0)
                    minHeight = enDp(44)
                    setOnClickListener { ouvrirLeMagazine(null) }
                })
            }
        }.start()
    }

    /** Un numéro commencé : où l'on s'est arrêté, et de quoi continuer. */
    private fun remplirReprise(
        carte: LinearLayout, lecture: Magazine.Lecture, couverture: Bitmap?, aTelecharger: Boolean
    ) {
        val n = lecture.numero
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        carte.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(couvertureMagazine(couverture, 72, 102, aTelecharger))
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(texteAccueil(
                    getString(R.string.mag_accueil_reprendre, n.titre), 19f, encre, gras = true))
                addView(texteAccueil(getString(
                    R.string.mag_accueil_ou_on_en_est, lecture.pageLue(), n.pages, n.niveau, n.numero
                ), 13f, gris).apply { setPadding(0, enDp(4), 0, 0) })
                // La barre est un dessin, pas un texte : la ligne au-dessus
                // dit déjà la page, et c'est elle que lit TalkBack.
                addView(LinearLayout(this@SettingsActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    background = Matiere.creux(this@SettingsActivity, 4f)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, enDp(7)
                    ).apply { topMargin = enDp(9) }
                    addView(View(this@SettingsActivity).apply {
                        background = GradientDrawable().apply {
                            cornerRadius = enDp(4).toFloat()
                            setColor(Color.parseColor(Encres.VERT))
                        }
                        layoutParams = LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.MATCH_PARENT, lecture.avance())
                    })
                    addView(View(this@SettingsActivity), LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.MATCH_PARENT, 1f - lecture.avance()))
                })
                addView(boutonAccueil(getString(R.string.mag_accueil_continuer),
                    Color.parseColor(Encres.VERT), Color.WHITE) { ouvrirLeMagazine(n) })
            })
        })
        carte.setOnClickListener { ouvrirLeMagazine(n) }
        carte.contentDescription = getString(
            R.string.mag_accueil_annonce_reprise, n.titre, lecture.pageLue(), n.pages)
    }

    /** Un numéro à découvrir : la couverture en grand, le niveau, « Lire ». */
    private fun remplirADecouvrir(
        carte: LinearLayout, n: Magazine.Numero, couverture: Bitmap?, neuf: Boolean,
        aTelecharger: Boolean
    ) {
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        carte.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(couvertureMagazine(couverture, 96, 136, aTelecharger))
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(LinearLayout(this@SettingsActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    addView(pastilleAccueil(n.niveau, Matiere.PAPIER, Color.parseColor("#5D4037")))
                    if (neuf) addView(pastilleAccueil(
                        getString(R.string.mag_accueil_nouveau), Encres.VERT, Color.WHITE))
                })
                addView(texteAccueil(n.titre, 19f, encre, gras = true).apply {
                    setPadding(0, enDp(6), 0, 0)
                })
                addView(texteAccueil(
                    getString(R.string.mag_accueil_details, n.numero, n.pages), 13f, gris))
                addView(boutonAccueil(getString(R.string.mag_lire),
                    Color.parseColor(Encres.VERT), Color.WHITE) { ouvrirLeMagazine(n) })
            })
        })
        carte.setOnClickListener { ouvrirLeMagazine(n) }
        carte.contentDescription = getString(R.string.mag_accueil_surtitre) + ". " + n.annonce()
    }

    /**
     * Ouvre le magazine : sur un numéro quand la carte en désigne un, sinon
     * sur la liste. L'écran se charge du reste, y compris de faire venir le
     * numéro s'il n'est pas encore sur le téléphone, et le lecteur reprend
     * tout seul à la page retenue.
     */
    private fun ouvrirLeMagazine(n: Magazine.Numero?) {
        SheetFragment.pour(SheetFragment.PAGE_MAGAZINE, n?.id)
            .show(supportFragmentManager, "sheet_magazine")
    }

    /**
     * Le rang de fréquence de [forme], d'où se lit sa rareté. Le carnet ne
     * connaît le rang que des formes qu'il possède, et le mot du jour n'y
     * entre qu'une fois la pochette ouverte : sans la seconde lecture, tout
     * mot du jour serait annoncé « très rare », qui est le palier des formes
     * sans rang. À appeler sur un fil, elle lit un actif.
     */
    private fun rangDeLaForme(forme: String): Int? =
        Carnet.rang(this, forme) ?: Carnet.rangsDe(this, setOf(forme))[forme]

    /**
     * La carte du carnet qui porte [forme], prête à être dessinée, ou `null`
     * si le carnet ne l'a pas encore. À appeler sur un fil : elle lit les
     * gloses, les exemples et le paysage du lieu.
     */
    private fun contenuDuMotDuJour(forme: String): ContenuCarte? = runCatching {
        val ctx = applicatifDansLaLangue()
        TranslationDictionary.charger(ctx)
        TranslationDictionary.chargerExemples(ctx)
        Carnet.preparer(ctx)
        Carnet.cartes(ctx).firstOrNull { it.forme == forme }?.let { CarteCarnet.contenu(ctx, it) }
    }.getOrNull()

    private fun garnirCarteDuMotDuJour(carte: LinearLayout, tvMot: TextView, tvGlose: TextView) {
        carte.removeAllViews()
        val etiquette = { encreEtiquette: Int ->
            texteAccueil(getString(R.string.sa_mot_du_jour), 12f, encreEtiquette, gras = true).apply {
                letterSpacing = 0.1f
                setPadding(0, 0, 0, enDp(4))
            }
        }
        if (MotDuJour.estOuverte(this)) {
            (carte.background as? GradientDrawable)?.setColor(Color.WHITE)
            carte.addView(etiquette(Color.parseColor(Encres.ORANGE)))
            (tvMot.parent as? ViewGroup)?.removeView(tvMot)
            (tvGlose.parent as? ViewGroup)?.removeView(tvGlose)
            val c = contenuMotDuJour
            if (c == null) {
                carte.addView(tvMot)
                carte.addView(tvGlose)
            } else {
                // La carte gagnée, à côté du mot : c'est elle qu'on vient de
                // sortir de la pochette, et l'accueil était le seul endroit
                // qui ne la montrait pas. Le mot descend de 30 à 24 sp, la
                // place qu'il reste à droite d'une vignette de 88 dp.
                val cote = enDp(88)
                tvMot.textSize = 24f
                carte.addView(LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    addView(CarteCarnet.vignette(this@SettingsActivity, c, cote),
                        LinearLayout.LayoutParams(cote, cote).apply { rightMargin = enDp(14) })
                    addView(LinearLayout(this@SettingsActivity).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER_VERTICAL
                        addView(tvMot)
                        addView(tvGlose)
                    }, LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                })
            }
            // La phrase du LOD, et la traduction officielle du ZLS quand elle
            // existe : un mot se retient dans une phrase, pas seul.
            c?.exemple?.let { phrase ->
                carte.addView(texteAccueil(getString(R.string.citation, phrase), 15f,
                    Matiere.couleur(Matiere.ENCRE)).apply {
                    setTypeface(null, Typeface.ITALIC)
                    maxLines = 3
                    ellipsize = android.text.TextUtils.TruncateAt.END
                    setPadding(0, enDp(10), 0, 0)
                })
                c.traductionExemple?.let { traduction ->
                    carte.addView(texteAccueil(traduction, 13f,
                        Matiere.couleur(Matiere.ENCRE_ATTENUEE)).apply {
                        maxLines = 3
                        ellipsize = android.text.TextUtils.TruncateAt.END
                        setPadding(0, enDp(2), 0, 0)
                    })
                }
            }
            // Le mot du jour entre au carnet au moment où la pochette se
            // déchire, et sa carte est déjà là, en vignette, sur cette
            // carte-ci : la toucher ouvre donc la carte, et non plus le
            // Wierderbuch. C'est ce que la vignette promet, et le dos de la
            // carte porte de toute façon le sens, la phrase et le lien vers
            // le dictionnaire officiel. Tant que la carte n'a pas pu être
            // préparée (asset absent, forme inconnue du carnet), le lien vers
            // le Wierderbuch reste : mieux vaut le dictionnaire que rien.
            val contenu = contenuMotDuJour
            carte.addView(texteAccueil(
                if (contenu != null) getString(R.string.carte_base_ouvrir, contenu.carte.forme)
                else getString(R.string.sa_voir_dans_le_wierderbuch),
                14f, Color.parseColor("#1976D2")
            ).apply {
                setPadding(0, enDp(8), 0, 0)
                minHeight = enDp(44)
            })
            if (contenu != null) {
                carte.setOnClickListener { ouvrirLaCarteDuMotDuJour(contenu) }
            } else motDuJourForme?.let { forme ->
                carte.setOnClickListener {
                    rechercheDemandee = forme
                    allerAOnglet(TAB_WIERDERBUCH)
                }
            }
            return
        }
        // Le sachet se montre au lieu de se dire (75.11.0, idée reprise de
        // l'accueil de KreyolKeyb) : la carte annonçait sa pochette sur un
        // aplat brun à pointillés, alors que l'objet qu'on va déchirer est
        // déjà dessiné dans l'application. La carte redevient donc du papier
        // blanc, comme les autres, et porte le sachet.
        (carte.background as? GradientDrawable)?.let { fond ->
            fond.colors = null
            fond.setColor(Color.WHITE)
        }
        carte.addView(etiquette(Color.parseColor(Encres.ORANGE)))
        val largeurSachet = enDp(96)
        val hauteurSachet = (largeurSachet * 1.42f).toInt()
        carte.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(VignetteSachet(this@SettingsActivity, MotDuJour.TITRE_POCHETTE),
                LinearLayout.LayoutParams(largeurSachet, hauteurSachet).apply { rightMargin = enDp(14) })
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL
                addView(texteAccueil(getString(R.string.sa_un_mot_vous_attend), 19f,
                    Matiere.couleur(Matiere.ENCRE), gras = true))
                // Trois indices plutôt qu'une consigne : la rareté du mot, sa
                // longueur et le fait qu'on ne l'a jamais écrit disent assez
                // pour donner envie de déchirer, sans rien livrer du mot.
                // Tant que le fil n'a pas lu le tirage, la carte garde la
                // consigne.
                addView(texteAccueil(
                    indicesPochette ?: getString(R.string.sa_dechirez_la_pochette), 14f,
                    Matiere.couleur(Matiere.ENCRE_ATTENUEE)).apply {
                    setPadding(0, enDp(4), 0, 0)
                })
                addView(boutonAccueil(getString(R.string.sa_ouvrir_la_pochette),
                    Dechirure.SACHET, Color.WHITE) {
                    ouvrirPochetteDuMotDuJour { garnirCarteDuMotDuJour(carte, tvMot, tvGlose) }
                })
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        })
        carte.setOnClickListener {
            ouvrirPochetteDuMotDuJour { garnirCarteDuMotDuJour(carte, tvMot, tvGlose) }
        }
    }

    /**
     * Déchire la pochette du mot du jour, et sa carte en sort.
     *
     * C'est le chemin d'une case de l'Adventskalenner : le mot rejoint le
     * carnet, puis [Dechirure] et [Booster] font le reste, exactement comme à
     * la fin d'une partie. La carte est donc une vraie carte, avec son
     * paysage, sa rareté, sa phrase du LOD et sa provenance
     * ([JeuCarte.MOT_DU_JOUR]).
     *
     * Une seule par jour, et [MotDuJour.marquerOuverte] est posé avant toute
     * autre chose : un double toucher ne doit pas ouvrir deux pochettes.
     */
    /**
     * La carte du mot du jour, en grand, depuis l'accueil.
     *
     * Le lecteur du carnet, posé sur le contenu de l'activité comme la
     * pochette l'est : une seule carte, donc pas de feuilletage, et
     * [FigerOrientation] s'occupe de lui tout seul puisqu'il bloque
     * l'orientation tant que la vue est attachée.
     */
    private fun ouvrirLaCarteDuMotDuJour(contenu: ContenuCarte) {
        if (isFinishing || isDestroyed) return
        if (lecteurMotDuJour?.ouvert == true) return
        val hote = findViewById<FrameLayout>(android.R.id.content) ?: return
        lecteurMotDuJour = LecteurCartes(hote, listOf(contenu), 0,
            surFermeture = {
                lecteurMotDuJour = null
                retourCarteDuJour.isEnabled = false
            }).also { it.ouvrir() }
        retourCarteDuJour.isEnabled = true
    }

    private fun ouvrirPochetteDuMotDuJour(apres: () -> Unit) {
        // Déjà déchirée ailleurs (l'accueil ou « Mäi Lëtzebuergesch ») : on
        // ne la rouvre pas, on montre le mot.
        if (MotDuJour.estOuverte(this) && !pochetteMotDuJourEnCours) {
            apres()
            motDuJourAReveler.values.toList().forEach { it() }
            return
        }
        val forme = motDuJourForme ?: run {
            pochetteMotDuJourEnAttente = apres
            return
        }
        if (pochetteMotDuJourEnCours) return
        pochetteMotDuJourEnCours = true
        MotDuJour.marquerOuverte(this)
        val ctx = applicatifDansLaLangue()
        Thread {
            val neuve = Carnet.ajouter(ctx, forme, JeuCarte.MOT_DU_JOUR)
            TranslationDictionary.charger(ctx)
            TranslationDictionary.chargerExemples(ctx)
            Carnet.preparer(ctx)
            val carte = Carnet.cartes(ctx).firstOrNull { it.forme == forme }
            val contenu = carte?.let { CarteCarnet.contenu(ctx, it) }
            // La même carte servira sur l'accueil, sous le mot : inutile de
            // la préparer une seconde fois au prochain affichage.
            runOnUiThread { contenuMotDuJour = contenu }
            val avancees = if (neuve && carte != null)
                runCatching { Series.avanceesPar(ctx, listOf(carte)) }.getOrDefault(emptyMap())
            else emptyMap()
            val completees = if (neuve && carte != null) Series.aFeter(ctx, listOf(carte)) else emptyList()
            val etape = if (neuve) Etapes.aFeter(ctx, Carnet.cartes(ctx).size) else null
            runOnUiThread {
                pochetteMotDuJourEnCours = false
                if (isFinishing || isDestroyed) return@runOnUiThread
                val hote = findViewById<ViewGroup>(android.R.id.content)
                if (contenu == null || hote == null) {
                    apres()
                    motDuJourAReveler.values.toList().forEach { it() }
                    return@runOnUiThread
                }
                val anime = !Pochette.animationsReduites(ctx)
                Dechirure.poser(hote, 1, anime, contenu.rarete, MotDuJour.TITRE_POCHETTE, JeuCarte.MOT_DU_JOUR) {
                    Booster.ouvrir(
                        hote = hote,
                        jeu = JeuCarte.MOT_DU_JOUR,
                        contenus = listOf(contenu),
                        nouvelles = if (neuve) setOf(forme) else emptySet(),
                        animations = anime,
                        seriesCompletees = completees,
                        seriesAvancees = avancees,
                        etape = etape,
                        surCarnet = { CarnetFragment().show(supportFragmentManager, "carnet") },
                        // La carte de l'accueil ne s'ouvre qu'ici : sous le
                        // voile de la déchirure, elle montrait déjà le mot
                        // qu'on était en train de venir découvrir.
                        surFin = {
                            apres()
                            motDuJourAReveler.values.toList().forEach { it() }
                        }
                    )
                }
            }
        }.start()
    }

    /**
     * Barre de progression vers le palier suivant, ou `null` au plus haut
     * niveau. Partagée par l'accueil et « Mäi Lëtzebuergesch », qui doivent
     * montrer la même chose.
     */
    private fun creerBarreNiveau(motsDecouverts: Int): View? {
        val index = getCurrentLevelIndex(motsDecouverts)
        if (index == LuxLevels.MAX_INDEX) return null
        val seuils = calculateGaussianThresholds()
        val depuis = seuils[index]
        val etape = (seuils[index + 1] - depuis).coerceAtLeast(1)
        val fait = (motsDecouverts - depuis).coerceIn(0, etape)
        return android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = etape
            progress = fait
            progressTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#0E6E76"))
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#DDE6E7"))
            layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, enDp(10)).apply {
                topMargin = enDp(8); bottomMargin = enDp(8)
            }
            contentDescription = resources.getQuantityString(R.plurals.mots_jusqu_au_niveau, fait, fait, nombre(etape))
        }
    }

    /**
     * Invitation au correcteur sur l'accueil, pour qui a installé le clavier
     * sans jamais ouvrir le volet de configuration. Un toucher ouvre
     * directement le bon écran d'Android ; « Plus tard » la retire de
     * l'accueil, la carte complète restant dans le volet.
     */
    /**
     * La carte du correcteur, sur l'accueil.
     *
     * Le mode d'emploi est le même depuis la 44.1.0 (relevé sur un Redmi :
     * l'interrupteur du haut est déjà allumé chez presque tout le monde, tout
     * se joue sur « Correcteur par défaut », une ligne du bas qui porte une
     * roue dentée et se lit comme un réglage du correcteur en place). Ce qui
     * change en 74.2.0, c'est qu'il se lit : les trois touchers étaient un
     * paragraphe de 13 sp en gris, ils deviennent trois lignes numérotées.
     *
     * Les numéros sont découpés dans la chaîne traduite, de la forme
     * « intro\n1. …\n2. … » dans les cinq langues : une seule chaîne à
     * traduire, et aucune de perdue si l'une d'elles n'a pas cette forme
     * (elle s'affiche alors d'un bloc, comme avant).
     */
    private fun carteCorrecteurAccueil(): LinearLayout {
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        val coupe = isSpellCheckerChosenButOff()
        val carte = Matiere.carte(this)
        return carte.apply {
            addView(Matiere.surtitre(this@SettingsActivity, getString(R.string.sa_correcteur)))
            addView(texteAccueil(getString(R.string.sa_fini_le_trait_rouge_sous), 18f, encre, gras = true))
            addView(texteAccueil(
                if (coupe) getString(R.string.sa_la_correction_orthographique_est_coupee)
                else getString(R.string.sa_android_souligne_vos_mots_luxembourgeois),
                14f, gris).apply { setPadding(0, enDp(4), 0, 0) })

            if (!coupe) {
                val lignes = getString(R.string.sa_dans_ecran_qui_ouvre_allumez).split("\n")
                addView(texteAccueil(lignes.first(), 14f, encre).apply {
                    setPadding(0, enDp(14), 0, enDp(8))
                })
                lignes.drop(1).forEachIndexed { i, ligne ->
                    addView(LinearLayout(this@SettingsActivity).apply {
                        orientation = LinearLayout.HORIZONTAL
                        setPadding(0, 0, 0, enDp(8))
                        addView(TextView(this@SettingsActivity).apply {
                            text = (i + 1).toString()
                            textSize = 13f
                            gravity = Gravity.CENTER
                            setTextColor(Color.WHITE)
                            setTypeface(null, Typeface.BOLD)
                            background = GradientDrawable().apply {
                                shape = GradientDrawable.OVAL
                                setColor(Matiere.couleur(Matiere.ENCRE_BOIS))
                            }
                            layoutParams = LinearLayout.LayoutParams(enDp(22), enDp(22)).apply {
                                marginEnd = enDp(10)
                            }
                        })
                        addView(texteAccueil(ligne.substringAfter(". ", ligne), 14f, encre),
                            LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ))
                    })
                }
                // L'avertissement d'Android parle de mots de passe et de cartes
                // bancaires : dit d'avance, il fait moins peur.
                addView(texteAccueil(
                    getString(R.string.sa_android_affichera_un_avertissement_comme),
                    13f, gris).apply { setPadding(0, enDp(4), 0, 0) })
            }

            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, enDp(14), 0, 0)
                addView(Button(this@SettingsActivity).apply {
                    text = if (coupe) getString(R.string.sa_rallumer) else getString(R.string.sa_activer)
                    textSize = 16f
                    isAllCaps = false
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.WHITE)
                    background = Matiere.pilule(this@SettingsActivity, "#ED2939", 24f)
                    stateListAnimator = null
                    minHeight = enDp(48)
                    minWidth = enDp(140)
                    setOnClickListener { openSpellCheckerSettings() }
                })
                addView(texteAccueil(getString(R.string.sa_plus_tard), 15f, gris).apply {
                    setPadding(enDp(20), enDp(12), enDp(20), enDp(12))
                    setOnClickListener {
                        onboardingPrefs().edit()
                            .putBoolean(PREF_CORRECTEUR_ACCUEIL_MASQUE, true).apply()
                        (carte.parent as? ViewGroup)?.removeView(carte)
                    }
                })
            })
            setOnClickListener { openSpellCheckerSettings() }
        }
    }

    /**
     * La ligne qui remplace, en mode « Aujourd'hui », toute la configuration :
     * elle la déplie et la replie sur place.
     */
    private fun ligneConfiguration(volet: LinearLayout, aActiver: Boolean = false): LinearLayout {
        val fleche = texteAccueil("›", 22f, Color.parseColor("#6B6B6B"))
        return carteAccueil(Color.WHITE).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            // Une coche verte et « Clavier installé » au-dessous d'une carte
            // qui dit qu'il dort : tant qu'il n'est pas activé, la ligne
            // annonce ce qu'elle ouvre, et rien de plus.
            addView(texteAccueil(if (aActiver) "⚙️" else "✅", 20f, Color.BLACK)
                .apply { setPadding(0, 0, enDp(12), 0) })
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(texteAccueil(getString(
                    if (aActiver) R.string.sa_configuration_du_clavier else R.string.sa_clavier_installe
                ), 16f, Color.parseColor("#1C1C1C"), gras = true))
                addView(texteAccueil(getString(R.string.sa_configuration_reglages_changer_de_clavier), 13f,
                    Color.parseColor("#6B6B6B")))
            })
            addView(fleche)
            setOnClickListener {
                val ouvrir = volet.visibility != View.VISIBLE
                volet.visibility = if (ouvrir) View.VISIBLE else View.GONE
                fleche.rotation = if (ouvrir) 90f else 0f
            }
        }
    }

    /**
     * Ligne d'accès à une page de référence, ouverte en plein écran.
     *
     * Volontairement plus discrète que les cartes de configuration au-dessus :
     * ces deux pages ne demandent aucune action, elles répondent à une question
     * que l'utilisateur ne se pose pas encore.
     */
    private fun createReferenceLink(
        emoji: String,
        titre: String,
        resume: String,
        page: String?,
        action: (() -> Unit)? = null
    ): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setBackgroundColor(Color.WHITE)
        setPadding(20, 18, 20, 18)
        isClickable = true
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        addView(TextView(this@SettingsActivity).apply {
            text = emoji
            textSize = 22f
            setPadding(0, 0, 18, 0)
        })
        addView(LinearLayout(this@SettingsActivity).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
            addView(TextView(this@SettingsActivity).apply {
                text = titre
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#1C1C1C"))
            })
            addView(TextView(this@SettingsActivity).apply {
                text = resume
                textSize = 13f
                setTextColor(Color.parseColor("#888888"))
            })
        })
        addView(TextView(this@SettingsActivity).apply {
            text = "›"
            textSize = 24f
            setTextColor(Color.parseColor("#BBBBBB"))
        })

        setOnClickListener {
            if (page != null) SheetFragment.pour(page).show(supportFragmentManager, "sheet_$page")
            else action?.invoke()
        }
    }
    
    /**
     * Amène le pager sur un onglet, en restant dans le cycle courant.
     *
     * Le ViewPager répète les onglets sur une longue plage virtuelle pour que
     * le balayage puisse tourner dans les deux sens indéfiniment ; une position
     * absolue n'a donc de sens que relativement à celle où l'on se trouve.
     */
    private fun allerAOnglet(onglet: Int) {
        val position = viewPager.currentItem
        val actuel = position % SettingsPagerAdapter.REAL_COUNT
        val avant = (onglet - actuel + SettingsPagerAdapter.REAL_COUNT) % SettingsPagerAdapter.REAL_COUNT
        val arriere = (actuel - onglet + SettingsPagerAdapter.REAL_COUNT) % SettingsPagerAdapter.REAL_COUNT
        val cible = if (avant <= arriere) position + avant else position - arriere
        viewPager.setCurrentItem(cible, avant.coerceAtMost(arriere) <= 1)
    }

    /** Conversion en pixels d'une dimension exprimée en dp. */
    private fun enDp(valeur: Int): Int = (valeur * resources.displayMetrics.density).toInt()

    /** Entier avec l'espace des milliers : « 38 442 » et non « 38442 ». */
    private fun nombre(n: Int): String =
        java.text.NumberFormat.getIntegerInstance(java.util.Locale.FRANCE).format(n)

    /**
     * Une couleur `#RRGGBB` reprise avec l'opacité demandée.
     *
     * Concaténer les deux chaînes — `"$couleur20"` — ne donne pas ce qu'on
     * croit : `Color.parseColor` lit huit chiffres comme `#AARRGGBB`, si bien
     * que `"#4CAF50" + "20"` devient un alpha de 0x4C sur le brun `#AF5020`.
     * L'astuce se lit comme un ajout de transparence et produit une autre
     * teinte, opaque.
     */
    fun avecOpacite(couleur: String, alpha: Int): Int =
        (alpha shl 24) or (Color.parseColor(couleur) and 0x00FFFFFF)

    /**
     * Un mot a-t-il déjà été écrit avec le clavier ? Le jalon est posé par le
     * service de saisie au premier mot validé, y compris dans le champ de test
     * de l'application : c'est donc le seul signal honnête pour cocher la
     * troisième étape, qui n'est pas un réglage mais un essai.
     */
    private fun aEcritUnMot(): Boolean = onboardingPrefs().contains("funnel_first_word")

    /**
     * Carte à coins arrondis, réservée à l'onglet Démarrage. [createCard] reste
     * la carte carrée utilisée par tous les autres onglets : les arrondir tous
     * d'un coup dépasserait ce qui a été demandé ici.
     */
    private fun createRoundedCard(backgroundColor: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(enDp(18), enDp(18), enDp(18), enDp(18))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = enDp(16).toFloat()
                setColor(Color.parseColor(backgroundColor))
            }
        }
    }

    /**
     * Anneau « n/3 » : arc proportionnel au nombre d'étapes faites, chiffre au
     * centre. Il remplace l'ancienne barre de progression, qui disait où on en
     * était mais pas ce qu'il restait.
     */
    private class ProgressRingView(context: Context, private val total: Int) : View(context) {
        var done: Int = 0
            set(value) {
                field = value
                invalidate()
            }

        private val densite = context.resources.displayMetrics.density
        private val piste = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f * densite
            color = Color.parseColor("#E8EAED")
        }
        private val arc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f * densite
            strokeCap = Paint.Cap.ROUND
        }
        private val encre = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 15f * densite
            typeface = Typeface.DEFAULT_BOLD
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val marge = piste.strokeWidth / 2f
            val cadre = android.graphics.RectF(marge, marge, width - marge, height - marge)
            val couleur = Color.parseColor(if (done >= total) Encres.VERT else "#0080FF")
            arc.color = couleur
            encre.color = couleur
            canvas.drawArc(cadre, 0f, 360f, false, piste)
            if (done > 0) {
                canvas.drawArc(cadre, -90f, 360f * done / total, false, arc)
            }
            val ligneDeBase = height / 2f - (encre.descent() + encre.ascent()) / 2f
            canvas.drawText("$done/$total", width / 2f, ligneDeBase, encre)
        }
    }

    /**
     * Bandeau vert de réussite. Deux textes distincts selon que l'utilisateur
     * a déjà écrit un mot ou non : afficher « Tout est prêt » au-dessus d'un
     * anneau qui affiche 2/3 ferait dire deux choses différentes au même écran.
     */
    private fun createReadyBanner(aDejaEcrit: Boolean): LinearLayout {
        val banner = createRoundedCard(Encres.VERT).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val icone = TextView(this).apply {
            text = "✅"
            textSize = 24f
            setPadding(0, 0, enDp(14), 0)
        }

        val textes = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f)
        }

        val titre = TextView(this).apply {
            tag = "bandeau_pret_titre"
            text = if (aDejaEcrit) getString(R.string.sa_tout_est_pret) else getString(R.string.sa_clavier_en_place)
            textSize = 17f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
        }

        val sousTitre = TextView(this).apply {
            tag = "bandeau_pret_sous_titre"
            text = if (aDejaEcrit) getString(R.string.sa_vous_pouvez_taper_en_letzebuergesch)
                   else getString(R.string.sa_ecrivez_un_mot_pour_terminer)
            textSize = 13f
            setTextColor(Color.parseColor("#E8F5E9"))
            setPadding(0, enDp(2), 0, 0)
        }

        textes.addView(titre)
        textes.addView(sousTitre)
        banner.addView(icone)
        banner.addView(textes)
        return banner
    }

    /**
     * Carte « Revenir au clavier luxembourgeois », en tête de l'onglet
     * Démarrage quand le clavier est installé mais qu'un autre est en service.
     *
     * Elle existe parce qu'Android ne laisse pas un clavier se réactiver
     * lui-même : `showInputMethodPicker()` ne fonctionne que depuis le clavier
     * courant ou depuis une activité au premier plan. Une fois parti, le
     * clavier ne peut plus rien pour l'utilisateur ; seule l'application le
     * peut, et encore faut-il qu'elle le propose au lieu de rejouer un tunnel
     * de configuration en trois étapes à quelqu'un qui a tout configuré.
     *
     * Le clavier n'est ni désinstallé ni désactivé dans cet état, et le texte
     * le dit : la seule chose à faire est de le rechoisir. Un seul bouton,
     * pleine largeur, et l'autre chemin — l'icône de la barre de navigation —
     * rappelé en dessous pour la fois d'après, puisque c'est celui qui marche
     * sans quitter l'application où l'on écrit.
     *
     * Rien à rafraîchir à la main : [OnboardingFragment] observe
     * `DEFAULT_INPUT_METHOD` et reconstruit l'onglet dès que le choix est fait,
     * ce qui fait disparaître la carte et apparaître le bandeau de réussite.
     *
     * Les tailles de texte sont au-dessus de celles des autres cartes de
     * l'onglet : c'est l'écran que lit quelqu'un qui a perdu son clavier et qui
     * ne sait pas pourquoi, et rien d'utile n'y descend sous 16 sp.
     */
    /**
     * L'écran du clavier endormi : installé, mais ce n'est plus lui qui
     * s'ouvre quand on écrit.
     *
     * Android interdit à un clavier de se remettre en service lui-même : un
     * IME peut demander à partir (`showInputMethodPicker`), jamais à revenir.
     * Une fois l'autre clavier actif, le seul chemin de retour passe par
     * cette page, et l'observation de terrain est que personne n'en revient
     * tout seul. Jusqu'à la 74.1.0 c'était une carte orange avec trois
     * paragraphes et un bouton bleu ; on y lisait tout sauf ce qu'il faut
     * faire.
     *
     * Trois changements, et c'est tout ce que l'écran dit : le clavier se
     * **montre** (endormi, en gris, sous la page), la ligne à toucher est
     * **dessinée** telle qu'elle apparaîtra dans la liste d'Android, et le
     * reste a disparu.
     *
     * Depuis la 75.13.0 elle sert aussi au premier état, [aActiver] : le
     * clavier n'a jamais été activé. Le titre ne change pas — il dort, dans
     * les deux cas — mais l'écran système à ouvrir n'est pas le même (les
     * réglages Android, et non le sélecteur de claviers), et la carte se fait
     * alors plus courte : elle n'est plus seule à l'écran, l'accueil la suit,
     * et montrer un clavier gris endormi à qui n'en a encore jamais vu un
     * n'apprend rien.
     */
    private fun creerClavierEndormi(aActiver: Boolean): LinearLayout {
        val encre = Matiere.couleur(Matiere.ENCRE)
        val gris = Matiere.couleur(Matiere.ENCRE_ATTENUEE)
        val rouge = Color.parseColor("#ED2939")

        val colonne = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        colonne.addView(texteAccueil(getString(R.string.reveil_titre), 24f, encre, gras = true))
        colonne.addView(texteAccueil(getString(
            if (aActiver) R.string.reveil_sous_titre_activer else R.string.reveil_sous_titre
        ), 16f, gris).apply {
            setPadding(0, 0, 0, enDp(12))
        })

        // Les trois jalons de l'activation. Le point plein marque celui qui
        // reste à faire : on voit d'un coup d'œil où l'on en est.
        colonne.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, enDp(16))
            fun jalon(texte: String, etat: Int) {
                addView(View(this@SettingsActivity).apply {
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        when (etat) {
                            0 -> setColor(Color.parseColor(Encres.VERT))
                            1 -> setColor(Matiere.couleur(Matiere.ENCRE_BOIS))
                            else -> {
                                setColor(Color.TRANSPARENT)
                                setStroke(enDp(2), Matiere.couleur(Matiere.FILET))
                            }
                        }
                    }
                    layoutParams = LinearLayout.LayoutParams(enDp(14), enDp(14)).apply {
                        marginEnd = enDp(6)
                    }
                })
                // Les trois libellés gardent la même encre lisible (5,15:1
                // sur le carton) : c'est la pastille, pas un gris pâle, qui
                // dit où l'on en est.
                addView(texteAccueil(texte, 15f, gris, gras = etat == 1),
                    LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = enDp(18) })
            }
            if (aActiver) {
                jalon(getString(R.string.reveil_jalon_a_activer), 1)
                jalon(getString(R.string.reveil_jalon_puis_choisir), 2)
            } else {
                jalon(getString(R.string.reveil_jalon_installe), 0)
                jalon(getString(R.string.reveil_jalon_a_choisir), 1)
            }
            jalon(getString(R.string.reveil_jalon_correcteur), 2)
        })

        // La note de papier : la ligne à toucher, dessinée comme Android la
        // montrera, cerclée de rouge. C'est la seule chose à retenir.
        colonne.addView(Matiere.carte(this).apply {
            addView(texteAccueil(getString(
                if (aActiver) R.string.reveil_note_activer else R.string.reveil_note
            ), 16f, encre))
            addView(LinearLayout(this@SettingsActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = GradientDrawable().apply {
                    cornerRadius = enDp(12).toFloat()
                    setColor(Color.WHITE)
                    setStroke(enDp(2), rouge)
                }
                setPadding(enDp(12), enDp(10), enDp(12), enDp(10))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = enDp(10); bottomMargin = enDp(10) }
                // Notre icône et notre nom, et rien d'autre : la liste
                // d'Android n'a pas la même forme d'un téléphone à l'autre
                // (bouton radio chez Samsung, pastille cochée ailleurs, le
                // nom en tête d'un groupe sur Android 16). Ce qui ne change
                // pas, c'est le nom à chercher.
                addView(ImageView(this@SettingsActivity).apply {
                    setImageResource(R.mipmap.ic_launcher)
                    layoutParams = LinearLayout.LayoutParams(enDp(28), enDp(28)).apply {
                        marginEnd = enDp(12)
                    }
                })
                addView(texteAccueil(getString(R.string.app_name), 16f, encre))
            })
            addView(texteAccueil(getString(
                if (aActiver) R.string.reveil_note_bas_activer else R.string.reveil_note_bas
            ), 14f, gris))
        })

        // Le seul bouton de l'écran.
        colonne.addView(Button(this).apply {
            text = getString(if (aActiver) R.string.reveil_action_activer else R.string.reveil_action)
            textSize = 18f
            isAllCaps = false
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            background = Matiere.pilule(this@SettingsActivity, "#ED2939", 28f)
            stateListAnimator = null
            minHeight = enDp(56)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = enDp(6) }
            setOnClickListener { if (aActiver) openKeyboardSettings() else openInputMethodPicker() }
        })
        colonne.addView(texteAccueil(getString(R.string.reveil_rassurance), 14f, gris).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, enDp(10), 0, enDp(18))
        })

        // Le clavier lui-même, endormi : la disposition par défaut en gris,
        // sous la page. Il est là, il attend. Seulement pour qui l'a déjà
        // utilisé : il n'a pas encore de visage pour les autres, et la carte
        // doit laisser voir le mot du jour sous elle.
        if (!aActiver) {
            colonne.addView(texteAccueil(getString(R.string.reveil_attente), 14f, gris).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(0, 0, 0, enDp(10))
            })
            colonne.addView(ClavierEndormi(this), LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ))
        }
        return colonne
    }

    private fun createRetourClavierCard(): LinearLayout {
        val card = createRoundedCard("#FFF3E0")

        val titre = TextView(this).apply {
            text = getString(R.string.sa_revenir_au_clavier_luxembourgeois)
            textSize = 19f
            setTextColor(Color.parseColor("#E65100"))
            setTypeface(null, Typeface.BOLD)
            setLineSpacing(0f, 1.25f)
            setPadding(0, 0, 0, enDp(10))
        }

        val explication = TextView(this).apply {
            text = getString(R.string.sa_en_ce_moment_est_un)
            textSize = 16f
            setTextColor(Color.parseColor("#5D4037"))
            setLineSpacing(0f, 1.35f)
            setPadding(0, 0, 0, enDp(16))
        }

        val bouton = Button(this).apply {
            text = getString(R.string.sa_choisir_le_clavier_luxembourgeois)
            textSize = 17f
            setBackgroundColor(Color.parseColor("#0080FF"))
            setTextColor(Color.WHITE)
            minHeight = enDp(56)
            setPadding(enDp(16), enDp(14), enDp(16), enDp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener { openInputMethodPicker() }
        }

        val autreChemin = TextView(this).apply {
            text = getString(R.string.sa_sans_passer_par_ici_pendant)
            textSize = 16f
            setTextColor(Color.parseColor("#795548"))
            setLineSpacing(0f, 1.35f)
            setPadding(0, enDp(14), 0, 0)
        }

        card.addView(titre)
        card.addView(explication)
        card.addView(bouton)
        card.addView(autreChemin)
        return card
    }

    /**
     * (Re)construit la carte de configuration dans son conteneur. Passer par le
     * conteneur plutôt que par un rafraîchissement complet de l'onglet évite de
     * reconstruire le clavier d'essai à chaque fois qu'une étape se déplie.
     */
    private fun remplirCarteConfig(
        conteneur: LinearLayout,
        isEnabled: Boolean,
        isSelected: Boolean,
        hasCompletedBefore: Boolean,
        showIncompleteNudge: Boolean
    ) {
        conteneur.removeAllViews()
        conteneur.addView(
            createQuickSetupCard(isEnabled, isSelected, hasCompletedBefore, showIncompleteNudge) {
                remplirCarteConfig(conteneur, isEnabled, isSelected, hasCompletedBefore, showIncompleteNudge)
            }
        )
    }

    /**
     * Carte « Configuration rapide » : une ligne compacte par étape, et une
     * seule dépliée à la fois — celle qui reste à faire, sauf si l'utilisateur
     * en ouvre une autre.
     *
     * Le repli est piloté par l'état, jamais systématique : la description de
     * l'étape en cours, l'avertissement Android et le rappel des deux
     * validations successives sont ce qui fait passer l'utilisateur à travers
     * les réglages système. Les réduire à un chevron ferait gagner de la place
     * là où le tunnel se joue.
     */
    private fun createQuickSetupCard(
        isEnabled: Boolean,
        isSelected: Boolean,
        hasCompletedBefore: Boolean,
        showIncompleteNudge: Boolean,
        onRebuild: () -> Unit
    ): LinearLayout {
        val card = createRoundedCard("#FFFFFF")

        val etape3Faite = isEnabled && isSelected && aEcritUnMot()
        val faites = listOf(isEnabled, isSelected, etape3Faite).count { it }
        val toutFait = faites == 3

        // === En-tête : titre, état, anneau ===
        val entete = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val textesEntete = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f)
        }

        val titre = TextView(this).apply {
            text = getString(R.string.sa_configuration_rapide)
            textSize = 18f
            setTextColor(Color.parseColor("#1C1C1C"))
            setTypeface(null, Typeface.BOLD)
        }

        val sousTitre = TextView(this).apply {
            text = when {
                toutFait -> getString(R.string.sa_les_etapes_sont_faites)
                isEnabled && isSelected -> getString(R.string.sa_plus_qu_essayer)
                // Sans « sans doute après une mise à jour » : la cause la plus
                // fréquente est un détour volontaire par un autre clavier, et
                // annoncer un incident système à quelqu'un qui a simplement
                // changé de clavier l'envoie chercher au mauvais endroit.
                hasCompletedBefore && isEnabled -> getString(R.string.sa_le_clavier_luxembourgeois_est_plus_2)
                hasCompletedBefore -> getString(R.string.sa_le_clavier_luxembourgeois_est_plus)
                isEnabled -> getString(R.string.sa_plus_qu_une_etape)
                else -> getString(R.string.sa_etapes_pour_taper_en_letzebuergesch)
            }
            textSize = 13f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, enDp(3), enDp(12), 0)
            setLineSpacing(0f, 1.25f)
        }

        val anneau = ProgressRingView(this, 3).apply {
            done = faites
            contentDescription = resources.getQuantityString(R.plurals.etapes_terminees, faites, faites)
            layoutParams = LinearLayout.LayoutParams(enDp(52), enDp(52))
        }

        textesEntete.addView(titre)
        textesEntete.addView(sousTitre)
        entete.addView(textesEntete)
        entete.addView(anneau)
        card.addView(entete)

        // Une fois les 3 étapes faites, la carte n'a plus rien à demander :
        // elle se replie sur son en-tête et laisse la place au reste de
        // l'onglet, au lieu de garder trois lignes cochées en haut de l'écran
        // pour toujours.
        if (toutFait && !detailsConfigDeplies) {
            card.addView(TextView(this).apply {
                text = getString(R.string.sa_voir_les_etapes)
                textSize = 14f
                setTextColor(Color.parseColor("#0080FF"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, enDp(14), 0, 0)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    detailsConfigDeplies = true
                    onRebuild()
                }
            })
            return card
        }

        // === Étape dépliée : celle qui reste à faire, sauf choix contraire ===
        val etapeParDefaut = when {
            !isEnabled -> 0
            !isSelected -> 1
            !etape3Faite -> 2
            else -> -1
        }
        val ouverte = etapeConfigOuverte ?: etapeParDefaut

        fun basculer(index: Int): () -> Unit = {
            etapeConfigOuverte = if (ouverte == index) -1 else index
            onRebuild()
        }

        fun corps(): LinearLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(enDp(40), 0, 0, enDp(16))
        }

        fun texte(contenu: String): TextView = TextView(this).apply {
            text = contenu
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setLineSpacing(0f, 1.35f)
            setPadding(0, 0, 0, enDp(12))
        }

        fun encart(fond: String, encre: String, contenu: String): TextView = TextView(this).apply {
            text = contenu
            textSize = 13f
            setTextColor(Color.parseColor(encre))
            setLineSpacing(0f, 1.3f)
            setPadding(enDp(12), enDp(12), enDp(12), enDp(12))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = enDp(10).toFloat()
                setColor(Color.parseColor(fond))
            }
        }

        // Le libellé porte le fait que le bouton quitte l'application : un
        // chevron seul laisserait croire à une navigation interne, alors que
        // ces deux étapes se terminent dans les réglages Android.
        fun bouton(libelle: String, action: () -> Unit): Button = Button(this).apply {
            text = libelle
            textSize = 15f
            isAllCaps = false
            setTextColor(Color.WHITE)
            setPadding(enDp(20), enDp(14), enDp(20), enDp(14))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = enDp(10).toFloat()
                setColor(Color.parseColor("#0080FF"))
            }
            setOnClickListener { action() }
        }

        // === Étape 1 : activer le clavier ===
        val corps1 = corps().apply {
            addView(texte(getString(R.string.sa_trouvez_letzebuergesch_clavier_dans_ecran)))
            when {
                showIncompleteNudge -> addView(encart("#FFF3E0", "#BF360C",
                    getString(R.string.sa_presque_validez_bien_les_avertissements)))
                !isEnabled -> addView(encart("#FFF8E1", "#5D4037",
                    getString(R.string.sa_android_affiche_un_avertissement_de)))
            }
            if (!isEnabled) {
                addView(TextView(this@SettingsActivity).apply {
                    text = getString(R.string.sa_lire_la_politique_de_confidentialite)
                    textSize = 13f
                    setTextColor(Color.parseColor("#0080FF"))
                    setTypeface(null, Typeface.BOLD)
                    setPadding(0, enDp(10), 0, 0)
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { openPrivacyPolicy() }
                })
            }
            addView(createSpacing(12))
            addView(bouton(
                if (isEnabled) getString(R.string.sa_rouvrir_les_reglages_android) else getString(R.string.sa_ouvrir_les_reglages_android)
            ) { openKeyboardSettings() })
        }

        val ligne1 = createSetupRow(
            numero = 1,
            faite = isEnabled,
            verrouillee = false,
            titre = getString(R.string.sa_activer_le_clavier),
            sousTitre = if (isEnabled) getString(R.string.sa_le_clavier_est_active) else getString(R.string.sa_dans_les_reglages_android),
            ouverte = ouverte == 0,
            contenu = corps1,
            onToggle = basculer(0)
        )

        // === Étape 2 : sélectionner le clavier ===
        val corps2 = corps().apply {
            addView(texte(getString(R.string.sa_choisissez_letzebuergesch_clavier_dans_la)))
            addView(bouton(getString(R.string.sa_ouvrir_le_selecteur_de_claviers)) { openInputMethodPicker() })
        }

        val ligne2 = createSetupRow(
            numero = 2,
            faite = isSelected,
            verrouillee = !isEnabled,
            titre = getString(R.string.sa_selectionner_le_clavier_2),
            sousTitre = when {
                isSelected -> getString(R.string.sa_letzebuergesch_clavier_est_selectionne)
                !isEnabled -> getString(R.string.sa_terminez_abord_etape)
                else -> getString(R.string.sa_choisissez_le_dans_la_liste)
            },
            ouverte = ouverte == 1,
            contenu = corps2,
            onToggle = basculer(1)
        )

        // === Étape 3 : essayer le clavier ===
        val champTest = EditText(this).apply {
            tag = "onboarding_test_field"
            hint = getString(R.string.sa_schreift_op_letzebuergesch_ecrivez_en)
            // Sans correcteur système, comme le champ du clavier d'essai : celui
            // de Gboard, encore choisi à ce stade, soulignait en rouge « Moien »,
            // le mot même que l'étape demande d'écrire. Notre clavier ignore ce
            // drapeau et propose ses suggestions comme ailleurs.
            // Multiligne comme avant : sans ce drapeau, l'indication tenait sur
            // une ligne coupée et la touche Entrée devenait « Terminé ».
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS or
                    android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
            textSize = 16f
            setPadding(enDp(14), enDp(14), enDp(14), enDp(14))
            minHeight = enDp(56)
            setTextColor(Color.parseColor("#1C1C1C"))
            setHintTextColor(Color.parseColor("#999999"))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = enDp(10).toFloat()
                setColor(Color.parseColor("#F7F7F7"))
                setStroke(enDp(1), Color.parseColor("#E0E0E0"))
            }
            // Force le scroll vers ce champ quand il obtient le focus
            setOnFocusChangeListener { view, hasFocus ->
                if (hasFocus) {
                    // Délai : laisser le clavier s'ouvrir avant de recadrer
                    Handler(Looper.getMainLooper()).postDelayed({
                        view.parent?.requestChildFocus(view, view)
                    }, 300)
                }
            }
        }

        val corps3 = corps().apply {
            addView(texte(getString(R.string.sa_ecrivez_moien_alleguer_et_regardez)))
            addView(champTest)
        }

        val ligne3 = createSetupRow(
            numero = 3,
            faite = etape3Faite,
            verrouillee = !isEnabled || !isSelected,
            titre = getString(R.string.sa_essayer_le_clavier),
            sousTitre = when {
                etape3Faite -> getString(R.string.sa_vous_avez_ecrit_vos_premiers)
                !isEnabled || !isSelected -> getString(R.string.sa_terminez_les_etapes_et)
                else -> getString(R.string.sa_ecrivez_un_mot_pour_verifier)
            },
            ouverte = ouverte == 2,
            contenu = corps3,
            onToggle = basculer(2)
        )

        // La troisième étape se coche pendant la frappe, sans reconstruire la
        // carte : reconstruire ferait perdre le focus et refermerait le clavier
        // au premier mot écrit. Le jalon lu est celui du service de saisie, donc
        // la pastille ne s'allume pas sur un texte collé ou tapé avec un autre
        // clavier — et ne se rallume pas à faux au rafraîchissement suivant.
        //
        // Le texte du champ change avant que le service n'ait posé son jalon :
        // relire le jalon à chaque frappe laissait l'étape à 2/3 après le
        // premier mot, et ne la cochait qu'au deuxième. On écoute donc le jalon
        // lui-même ; le service tourne dans le même processus, l'écoute est
        // prévenue dès son écriture. Les frappes, elles, repoussent la pochette.
        if (!etape3Faite) {
            fun cocher() {
                if (anneau.done >= 3) return
                marquerEtapeFaite(ligne3)
                anneau.done = 3
                sousTitre.text = getString(R.string.sa_les_etapes_sont_faites)
                window.decorView.findViewWithTag<TextView>("bandeau_pret_titre")
                    ?.text = getString(R.string.sa_tout_est_pret)
                window.decorView.findViewWithTag<TextView>("bandeau_pret_sous_titre")
                    ?.text = getString(R.string.sa_vous_pouvez_taper_en_letzebuergesch)
            }
            ecoutePremierMot?.let { onboardingPrefs().unregisterOnSharedPreferenceChangeListener(it) }
            ecoutePremierMot = SharedPreferences.OnSharedPreferenceChangeListener { _, cle ->
                if (cle == "funnel_first_word" && aEcritUnMot()) {
                    cocher()
                    planifierPochette()
                }
            }.also { onboardingPrefs().registerOnSharedPreferenceChangeListener(it) }
            champTest.addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: android.text.Editable?) {
                    if (s.isNullOrEmpty() || !aEcritUnMot()) return
                    cocher()
                    planifierPochette()
                }
            })
        }

        card.addView(createSpacing(6))
        card.addView(ligne1)
        card.addView(createSetupSeparator())
        card.addView(ligne2)
        card.addView(createSetupSeparator())
        card.addView(ligne3)

        if (toutFait) {
            card.addView(TextView(this).apply {
                text = getString(R.string.sa_masquer_le_detail)
                textSize = 14f
                setTextColor(Color.parseColor("#0080FF"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, enDp(12), 0, 0)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    detailsConfigDeplies = false
                    onRebuild()
                }
            })
        }

        return card
    }

    /**
     * Une ligne d'étape : pastille d'état, titre, sous-titre d'une ligne, et
     * son contenu déplié en dessous. Verrouillée, la ligne est grisée et sans
     * chevron — pas de cadenas : c'est une icône de plus pour dire ce que le
     * gris dit déjà.
     */
    private fun createSetupRow(
        numero: Int,
        faite: Boolean,
        verrouillee: Boolean,
        titre: String,
        sousTitre: String,
        ouverte: Boolean,
        contenu: View?,
        onToggle: () -> Unit
    ): LinearLayout {
        val bloc = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val ligne = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            // 56 dp : au-delà des 48 dp de cible tactile minimale, la ligne
            // reste confortable à viser pour une main qui tremble
            minimumHeight = enDp(56)
            setPadding(0, enDp(12), 0, enDp(12))
            contentDescription = when {
                faite -> getString(R.string.sa_etape_terminee, titre)
                verrouillee -> getString(R.string.sa_etape_verrouillee, titre)
                else -> titre
            }
            if (!verrouillee) {
                isClickable = true
                isFocusable = true
                setOnClickListener { onToggle() }
            }
        }

        val pastille = TextView(this).apply {
            tag = "pastille_etape"
            text = if (faite) "✓" else numero.toString()
            textSize = 14f
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setTextColor(when {
                faite -> Color.WHITE
                verrouillee -> Color.parseColor("#9E9E9E")
                else -> Color.parseColor("#0080FF")
            })
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor(when {
                    faite -> Encres.VERT
                    verrouillee -> "#F0F0F0"
                    else -> "#E3F2FD"
                }))
            }
            layoutParams = LinearLayout.LayoutParams(enDp(28), enDp(28)).apply {
                rightMargin = enDp(12)
            }
        }

        val colonne = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f)
        }

        colonne.addView(TextView(this).apply {
            text = titre
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(if (verrouillee) "#9E9E9E" else "#1C1C1C"))
        })

        colonne.addView(TextView(this).apply {
            text = sousTitre
            textSize = 13f
            setTextColor(Color.parseColor(if (verrouillee) "#BDBDBD" else "#666666"))
            setPadding(0, enDp(2), enDp(8), 0)
        })

        val chevron = TextView(this).apply {
            text = "›"
            textSize = 22f
            setTextColor(Color.parseColor("#B0B0B0"))
            rotation = if (ouverte) 90f else 0f
            visibility = if (verrouillee) View.INVISIBLE else View.VISIBLE
        }

        ligne.addView(pastille)
        ligne.addView(colonne)
        ligne.addView(chevron)
        bloc.addView(ligne)

        if (ouverte && !verrouillee && contenu != null) {
            bloc.addView(contenu)
        }

        return bloc
    }

    /** Filet de séparation entre deux lignes, aligné sur le texte. */
    private fun createSetupSeparator(): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 1
        ).apply { leftMargin = enDp(40) }
        setBackgroundColor(Color.parseColor("#EEEEEE"))
    }

    /** Passe la pastille d'une ligne d'étape au vert, sans reconstruire la carte. */
    private fun marquerEtapeFaite(ligne: View) {
        val pastille = ligne.findViewWithTag<TextView>("pastille_etape") ?: return
        pastille.text = "✓"
        pastille.setTextColor(Color.WHITE)
        (pastille.background as? GradientDrawable)?.setColor(Color.parseColor(Encres.VERT))
    }

    // Fonction pour créer une card d'étape
    /**
     * Carte du correcteur orthographique. Elle emprunte l'habillage des étapes
     * de configuration (badge, icône, titre) mais pas leur mécanique : ce n'est
     * pas une étape du parcours numéroté, et sa mise en page diverge sur trois
     * points.
     *
     * La carte entière est la cible de clic, signalée par un chevron : un
     * bouton pleine largeur donnait à une fonction optionnelle le même poids
     * visuel qu'aux trois étapes qui, elles, conditionnent l'usage du clavier.
     *
     * Ne reste visible que la promesse, plus l'avertissement qu'Android
     * affichera. Ce dernier ne peut pas être replié : le dialogue système
     * prévient que le correcteur « peut collecter tout le texte que vous tapez,
     * y compris des données personnelles comme les mots de passe », et c'est là
     * que l'utilisateur non prévenu abandonne. Une ligne le désamorce.
     *
     * La marche à suivre, elle, se déplie à la demande, sous un intitulé qui
     * annonce ce qu'on y trouve : elle ne sert qu'une fois l'écran système
     * ouvert, où la sélection se fait dans un sous-menu (« Correcteur par
     * défaut ») que rien ne signale.
     */
    /**
     * Interrupteur de la correction automatique de la Groussschreiwung.
     *
     * Le luxembourgeois capitalise tous ses substantifs, et le clavier rétablit
     * la majuscule quand le contexte l'atteste — « an der rue » devient « an
     * der Rue » à la validation du mot. La fonction est active par défaut :
     * elle n'a d'intérêt que si elle agit sans qu'on la cherche.
     *
     * Mais une correction imposée qu'on ne peut pas éteindre est une fonction
     * subie, et c'est le seul endroit de l'application où l'on peut la couper.
     */
    private fun createGroussschreiwungCard(): LinearLayout {
        val card = createRoundedCard("#FFFFFF")

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val iconText = TextView(this).apply {
            text = "🔠"
            textSize = 24f
            setPadding(0, 0, 12, 0)
        }

        val titleText = TextView(this).apply {
            text = getString(R.string.sa_majuscules_automatiques)
            textSize = 18f
            setTextColor(Color.parseColor("#333333"))
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
        }

        val prefs = getSharedPreferences(
            KreyolInputMethodServiceRefactored.KEYBOARD_PREFS_NAME, Context.MODE_PRIVATE
        )
        val interrupteur = Switch(this).apply {
            isChecked = prefs.getBoolean(
                KreyolInputMethodServiceRefactored.PREF_AUTO_CAPITALIZE, true
            )
            setOnCheckedChangeListener { _, coche ->
                prefs.edit()
                    .putBoolean(
                        KreyolInputMethodServiceRefactored.PREF_AUTO_CAPITALIZE, coche
                    )
                    .apply()
            }
        }

        header.addView(iconText)
        header.addView(titleText)
        header.addView(interrupteur)

        val description = TextView(this).apply {
            text = getString(R.string.sa_retablit_la_majuscule_des_substantifs)
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, 10, 0, 0)
        }

        card.addView(header)
        card.addView(description)
        return card
    }

    private fun createSpellCheckerCard(): LinearLayout {
        val estActif = isSpellCheckerSelected()
        val coupe = isSpellCheckerChosenButOff()
        val card = createRoundedCard("#FFFFFF")

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 12)
        }

        val badgeView = TextView(this).apply {
            text = "✚"
            textSize = 20f
            setTextColor(Color.parseColor(if (estActif) Encres.VERT else "#0080FF"))
            setTypeface(null, Typeface.BOLD)
            setPadding(12, 8, 12, 8)
            setBackgroundColor(Color.parseColor(if (estActif) "#E8F5E9" else "#E3F2FD"))
        }

        val iconText = TextView(this).apply {
            text = "🔤"
            textSize = 24f
            setPadding(16, 0, 12, 0)
        }

        val titleText = TextView(this).apply {
            text = getString(R.string.sa_corriger_orthographe_partout)
            textSize = 18f
            setTextColor(Color.parseColor("#333333"))
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        val marqueur = TextView(this).apply {
            text = if (estActif) "✓" else "›"
            textSize = if (estActif) 24f else 34f
            setTextColor(Color.parseColor(if (estActif) Encres.VERT else "#757575"))
            setTypeface(null, Typeface.BOLD)
            setPadding(12, 0, 4, 0)
        }

        header.addView(badgeView)
        header.addView(iconText)
        header.addView(titleText)
        header.addView(marqueur)

        val descText = TextView(this).apply {
            // Le bénéfice s'énonce par ce qu'il apporte, pas par ce qu'il
            // supprime, mais le trait rouge reste nommé : c'est à lui que
            // l'utilisateur reconnaît la gêne qu'il subit tous les jours.
            text = if (estActif) {
                getString(R.string.sa_vos_mots_luxembourgeois_sont_reconnus)
            } else if (coupe) {
                getString(R.string.sa_le_correcteur_luxembourgeois_est_bien)
            } else {
                getString(R.string.sa_faites_reconnaitre_vos_mots_luxembourgeois)
            }
            textSize = 16f
            setTextColor(Color.parseColor("#666666"))
            setLineSpacing(0f, 1.3f)
            setPadding(0, 0, 0, if (estActif) 0 else 12)
        }

        card.addView(header)
        card.addView(descText)

        if (estActif) return card

        val avertissement = TextView(this).apply {
            text = getString(R.string.sa_android_vous_previendra_qu_un)
            textSize = 13f
            setTextColor(Color.parseColor("#9E9E9E"))
            setLineSpacing(0f, 1.3f)
            setPadding(0, 0, 0, 12)
        }
        // Déjà choisi et seulement coupé : Android ne repose pas la question.
        if (!coupe) card.addView(avertissement)

        val details = TextView(this).apply {
            text = if (coupe) getString(R.string.sa_dans_ecran_qui_ouvre_allumez_2) else getString(R.string.sa_dans_ecran_qui_ouvre_allumez)
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setLineSpacing(0f, 1.35f)
            setPadding(0, 0, 0, 12)
            visibility = View.GONE
        }

        val lien = TextView(this).apply {
            text = getString(R.string.sa_ce_qu_android_va_vous)
            textSize = 14f
            setTextColor(Color.parseColor("#0080FF"))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
            setOnClickListener {
                val ouvert = details.visibility == View.VISIBLE
                details.visibility = if (ouvert) View.GONE else View.VISIBLE
                text = if (ouvert) getString(R.string.sa_ce_qu_android_va_vous) else getString(R.string.sa_masquer)
            }
        }

        card.addView(details)
        card.addView(lien)

        card.isClickable = true
        card.setOnClickListener { openSpellCheckerSettings() }

        return card
    }

    private fun createStepCard(
        badge: String,
        isCompleted: Boolean,
        isLocked: Boolean,
        icon: String,
        title: String,
        description: String,
        buttonText: String,
        buttonEnabled: Boolean,
        buttonAction: () -> Unit
    ): LinearLayout {
        val card = createRoundedCard("#FFFFFF")
        
        // Appliquer une opacité si verrouillé
        if (isLocked) {
            card.alpha = 0.6f
        }
        
        // Header avec numéro et icône
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 12)
        }
        
        val badgeView = TextView(this).apply {
            text = badge
            textSize = 20f
            setTextColor(
                when {
                    isLocked -> Color.parseColor("#999999")
                    isCompleted -> Color.parseColor(Encres.VERT)
                    else -> Color.parseColor("#0080FF")
                }
            )
            setTypeface(null, Typeface.BOLD)
            setPadding(12, 8, 12, 8)
            setBackgroundColor(
                when {
                    isLocked -> Color.parseColor("#F5F5F5")
                    isCompleted -> Color.parseColor("#E8F5E9")
                    else -> Color.parseColor("#E3F2FD")
                }
            )
        }
        
        val iconText = TextView(this).apply {
            text = icon
            textSize = 24f
            setPadding(16, 0, 12, 0)
        }
        
        val titleText = TextView(this).apply {
            text = title
            textSize = 18f
            setTextColor(if (isLocked) Color.parseColor("#999999") else Color.parseColor("#333333"))
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }
        
        if (isCompleted) {
            val checkIcon = TextView(this).apply {
                text = "✓"
                textSize = 24f
                setTextColor(Color.parseColor(Encres.VERT))
                setTypeface(null, Typeface.BOLD)
            }
            header.addView(badgeView)
            header.addView(iconText)
            header.addView(titleText)
            header.addView(checkIcon)
        } else if (isLocked) {
            val lockIcon = TextView(this).apply {
                text = "🔒"
                textSize = 20f
            }
            header.addView(badgeView)
            header.addView(iconText)
            header.addView(titleText)
            header.addView(lockIcon)
        } else {
            header.addView(badgeView)
            header.addView(iconText)
            header.addView(titleText)
        }
        
        val descText = TextView(this).apply {
            text = description
            textSize = 16f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, 0, 0, 16)
            setLineSpacing(0f, 1.3f)
        }
        
        val button = Button(this).apply {
            text = buttonText
            textSize = 15f
            setBackgroundColor(
                when {
                    isLocked -> Color.parseColor("#EEEEEE")
                    isCompleted -> Color.parseColor("#E0E0E0")
                    buttonEnabled -> Color.parseColor("#0080FF")
                    else -> Color.parseColor("#BDBDBD")
                }
            )
            setTextColor(
                when {
                    isLocked -> Color.parseColor("#999999")
                    isCompleted -> Color.parseColor("#757575")
                    else -> Color.WHITE
                }
            )
            setPadding(24, 16, 24, 16)
            this.isEnabled = buttonEnabled && !isCompleted && !isLocked
            setOnClickListener {
                if (!isCompleted && !isLocked) {
                    buttonAction()
                }
            }
        }
        
        card.addView(header)
        card.addView(descText)
        card.addView(button)
        
        return card
    }
    
    // Onglet 3 : À Propos
    fun createAboutContent(): LinearLayout {
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 32)
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        
        // Mission
        val missionCard = createCard("#FFFFFF")
        
        val missionTitle = TextView(this).apply {
            text = getString(R.string.sa_notre_mission)
            textSize = 20f
            setTextColor(Color.parseColor("#0080FF"))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        }
        
        val missionText = TextView(this).apply {
            text = getString(R.string.sa_ce_clavier_ete_specialement_concu)
            textSize = 16f
            setTextColor(Color.parseColor("#333333"))
            setLineSpacing(0f, 1.3f)
        }
        
        missionCard.addView(missionTitle)
        missionCard.addView(missionText)
        mainLayout.addView(missionCard)
        mainLayout.addView(createSpacing(16))

        // Partage
        val shareCard = createCard("#E8F5FF")

        val shareTitle = TextView(this).apply {
            text = "📣 Maacht Reklamm fir d'Sprooch !"
            textSize = 18f
            setTextColor(Color.parseColor("#0080FF"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        }

        val shareText = TextView(this).apply {
            text = getString(R.string.sa_ce_clavier_grandit_grace_au)
            textSize = 14f
            setTextColor(Color.parseColor("#333333"))
            setLineSpacing(0f, 1.3f)
            setPadding(0, 0, 0, 16)
        }

        val shareButton = Button(this).apply {
            text = getString(R.string.sa_partager_application)
            textSize = 15f
            setBackgroundColor(Color.parseColor("#0080FF"))
            setTextColor(Color.WHITE)
            setPadding(24, 24, 24, 24)
            setOnClickListener { shareApp() }
        }

        val rateButton = Button(this).apply {
            text = getString(R.string.sa_noter_application)
            textSize = 15f
            setBackgroundColor(Color.parseColor("#FFB300"))
            setTextColor(Color.parseColor("#333333"))
            setPadding(24, 24, 24, 24)
            setOnClickListener { openPlayStoreListing() }
        }

        val shareProverb = TextView(this).apply {
            text = "« Mir wëlle bleiwe wat mir sinn »"
            textSize = 14f
            setTextColor(Color.parseColor("#0080FF"))
            setTypeface(null, Typeface.ITALIC)
            gravity = Gravity.CENTER
            setLineSpacing(0f, 1.3f)
        }

        shareCard.addView(shareTitle)
        shareCard.addView(shareText)
        shareCard.addView(shareButton)
        shareCard.addView(createSpacing(12))
        shareCard.addView(rateButton)
        shareCard.addView(createSpacing(16))
        shareCard.addView(shareProverb)
        mainLayout.addView(shareCard)
        mainLayout.addView(createSpacing(16))

        // Sources littéraires
        val sourcesCard = createCard("#F0F8E8")
        
        val sourcesTitle = TextView(this).apply {
            text = getString(R.string.sa_sources_litteraires)
            textSize = 18f
            setTextColor(Color.parseColor("#228B22"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        }
        
        // Attribution des sources. Trois des quatre exigent la citation de
        // leurs auteurs : cette carte n'est pas décorative, elle remplit
        // l'obligation « BY ». LuxAlign porte en plus une clause
        // NonCommercial, et Lexique un partage à l'identique qui porte sur
        // l'actif français dérivé. Seul le LOD, en CC0, n'impose rien — il est
        // cité quand même. Détail complet et références bibliographiques dans
        // Dictionnaires/CORPUS.md.
        val sourcesText = TextView(this).apply {
            text = getString(R.string.sa_les_suggestions_de_mots_sont)
            textSize = 14f
            setTextColor(Color.parseColor("#2F5233"))
            setLineSpacing(0f, 1.3f)
        }
        
        sourcesCard.addView(sourcesTitle)
        sourcesCard.addView(sourcesText)
        mainLayout.addView(sourcesCard)
        mainLayout.addView(createSpacing(16))
        
        // Informations app
        val infoCard = createCard("#F8F9FA")
        
        val infoTitle = TextView(this).apply {
            text = getString(R.string.sa_informations)
            textSize = 18f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#333333"))
            setPadding(0, 0, 0, 24)
        }

        val versionText = TextView(this).apply {
            text = getString(R.string.sa_version_potomitantm_letzebuergesch_clavier_fait, BuildConfig.VERSION_NAME)
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setLineSpacing(0f, 1.3f)
            gravity = Gravity.CENTER
        }
        
        infoCard.addView(infoTitle)
        infoCard.addView(versionText)
        mainLayout.addView(infoCard)
        mainLayout.addView(createSpacing(16))

        // Confidentialité
        val privacyCard = createCard("#FFF8E1")

        val privacyTitle = TextView(this).apply {
            text = getString(R.string.sa_confidentialite)
            textSize = 18f
            setTextColor(Color.parseColor("#5D4037"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        }

        val privacyText = TextView(this).apply {
            text = getString(R.string.sa_zero_collecte_de_donnees_personnelles)
            textSize = 14f
            setTextColor(Color.parseColor("#5D4037"))
            setLineSpacing(0f, 1.3f)
        }

        val privacyLink = TextView(this).apply {
            text = getString(R.string.sa_lire_la_politique_de_confidentialite)
            textSize = 14f
            setTextColor(Color.parseColor("#0080FF"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 12, 0, 0)
            setOnClickListener { openPrivacyPolicy() }
        }

        privacyCard.addView(privacyTitle)
        privacyCard.addView(privacyText)
        privacyCard.addView(privacyLink)
        mainLayout.addView(privacyCard)
        mainLayout.addView(createSpacing(16))

        // Tunnel d'activation : diagnostic local du parcours de configuration
        mainLayout.addView(createFunnelCard())

        return mainLayout
    }

    // ═══ Clavier d'essai du wizard ═══
    // Un vrai clavier Kréyòl interactif (les mêmes composants que l'IME :
    // KeyboardLayoutManager + SuggestionEngine) branché sur un champ de
    // démonstration : l'utilisateur essaie les suggestions bilingues AVANT
    // d'accepter les avertissements système. Aucune activation requise,
    // tout tourne dans l'activité.
    private var demoEngine: SuggestionEngine? = null
    private var demoEngineReady = false
    private var demoKeyboardManager: KeyboardLayoutManager? = null

    private fun createDemoKeyboardCard(): LinearLayout {
        val card = createRoundedCard("#FFFFFF")

        val title = TextView(this).apply {
            text = getString(R.string.sa_essayez_le_tout_de_suite)
            textSize = 18f
            setTextColor(Color.parseColor("#333333"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 4)
        }
        val caption = TextView(this).apply {
            text = getString(R.string.sa_tapez_moien_et_touchez_une)
            textSize = 13f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, 0, 0, 12)
        }

        val demoField = EditText(this).apply {
            hint = getString(R.string.sa_probeiert_et_hei_essayez_ici)
            // Ne jamais ouvrir le clavier système (Gboard) sur ce champ :
            // c'est le clavier d'essai ci-dessous qui écrit dedans
            showSoftInputOnFocus = false
            // Sans correcteur système : il soulignerait les mots créoles en
            // rouge, à rebours de ce que la démo veut montrer
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            textSize = 16f
            setPadding(16, 16, 16, 16)
            minHeight = 90
            setBackgroundColor(Color.parseColor("#F9F9F9"))
            setTextColor(Color.parseColor("#1C1C1C"))
            setHintTextColor(Color.parseColor("#999999"))
        }

        val suggestionsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 12, 0, 4)
            minimumHeight = 110
        }

        // Pont entre le « aha » et l'action : la démo crée la motivation
        // mais ne la convertissait pas encore — l'utilisateur devait
        // comprendre seul qu'il fallait redescendre vers l'étape 1. Ce
        // bouton apparaît au premier signe d'engagement (première touche
        // pressée) et enchaîne directement vers l'activation système
        var installCtaShown = false
        val installCta = Button(this).apply {
            text = getString(R.string.sa_ca_vous_plait_installez_le)
            textSize = 15f
            isAllCaps = false
            setBackgroundColor(Color.parseColor("#0080FF"))
            setTextColor(Color.WHITE)
            setPadding(24, 20, 24, 20)
            // INVISIBLE (pas GONE) dès la création : réserve sa place tout de
            // suite pour que son apparition ne décale jamais le clavier situé
            // juste en dessous. Un décalage au premier caractère tapé ferait
            // rater les touches suivantes, frappées de mémoire par l'utilisateur
            // (repro confirmée en test automatisé : les taps suivants
            // atterrissaient sur ce bouton une fois révélé, ouvrant les
            // réglages système en pleine frappe)
            visibility = View.INVISIBLE
            alpha = 0f
            setOnClickListener { poursuivreInstallation() }
        }

        fun revealInstallCta() {
            recordFunnelStep("funnel_demo_first_key")
            if (!installCtaShown) {
                installCtaShown = true
                installCta.visibility = View.VISIBLE
                installCta.animate().alpha(1f).setDuration(300).start()
            }
        }

        val keyboardContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#ECEFF1"))
        }

        // Moteur partagé entre les refreshs du wizard : dictionnaires
        // chargés une seule fois
        val engine = demoEngine ?: SuggestionEngine(this).also { created ->
            demoEngine = created
            activityScope.launch {
                created.initialize()
                created.enableBilingualSupport()
                demoEngineReady = true
            }
        }

        fun cursor(): Int =
            demoField.selectionStart.let { if (it >= 0) it else demoField.text.length }

        fun currentWord(): String =
            demoField.text.toString().substring(0, cursor())
                .takeLastWhile { it.isLetter() || it == '\'' || it == '-' }

        fun clearChips() = suggestionsRow.removeAllViews()

        fun refreshSuggestions() {
            val word = currentWord()
            if (word.isNotEmpty() && demoEngineReady) {
                engine.generateBilingualSuggestions(word)
            } else {
                clearChips()
            }
        }

        engine.setSuggestionListener(object : SuggestionEngine.SuggestionListener {
            override fun onSuggestionsReady(suggestions: List<String>) {}
            override fun onBilingualSuggestionsReady(suggestions: List<BilingualSuggestion>) {
                clearChips()
                suggestions.take(3).forEach { suggestion ->
                    val chip = TextView(this@SettingsActivity).apply {
                        text = suggestion.word
                        textSize = 15f
                        setTextColor(Color.WHITE)
                        setTypeface(null, Typeface.BOLD)
                        setPadding(28, 14, 28, 14)
                        background = android.graphics.drawable.GradientDrawable().apply {
                            cornerRadius = 40f
                            setColor(suggestion.getColor())
                        }
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { rightMargin = 12 }
                        setOnClickListener {
                            val pos = cursor()
                            val word = currentWord()
                            val start = (pos - word.length).coerceAtLeast(0)
                            demoField.text.replace(start, pos, suggestion.word + " ")
                            clearChips()
                            revealInstallCta()
                        }
                    }
                    suggestionsRow.addView(chip)
                }
            }
            override fun onDictionaryLoaded(wordCount: Int) {}
            override fun onNgramModelLoaded() {}
            override fun onFrenchDictionaryLoaded(wordCount: Int) {}
            override fun onModeChanged(newMode: SuggestionEngine.SuggestionMode) {}
        })

        demoKeyboardManager?.cleanup()
        val manager = KeyboardLayoutManager(this)
        // La démonstration montre le clavier tel que l'utilisateur l'aura.
        manager.definirDisposition(KeyboardPreferences.disposition(this))
        demoKeyboardManager = manager
        // Mirroir local de l'état shift (le manager n'expose pas de getter) :
        // cycle minuscules → majuscule ponctuelle → verrouillage → minuscules
        var demoCapital = false
        var demoCapsLock = false

        fun insertText(t: String) {
            demoField.text.insert(cursor(), t)
        }

        manager.setInteractionListener(object : KeyboardLayoutManager.KeyboardInteractionListener {
            override fun onKeyPress(key: String) {
                when (key) {
                    "⌫" -> {
                        val pos = cursor()
                        if (pos > 0) demoField.text.delete(pos - 1, pos)
                    }
                    "⏎" -> insertText("\n")
                    "⇧" -> {
                        when {
                            !demoCapital && !demoCapsLock -> demoCapital = true
                            demoCapital && !demoCapsLock -> demoCapsLock = true
                            else -> { demoCapital = false; demoCapsLock = false }
                        }
                        manager.updateKeyboardStates(manager.isNumericMode(), manager.isEmojiMode(), demoCapital, demoCapsLock)
                        manager.updateKeyboardDisplay()
                    }
                    "123", "ABC" -> {
                        manager.switchKeyboardMode()
                        manager.applyMode()
                    }
                    "EMOJI" -> {
                        manager.switchToEmojiMode()
                        manager.applyMode()
                    }
                    else -> {
                        insertText(if (demoCapital || demoCapsLock) key.uppercase() else key)
                        if (demoCapital && !demoCapsLock) {
                            demoCapital = false
                            manager.updateKeyboardStates(manager.isNumericMode(), manager.isEmojiMode(), false, false)
                            manager.updateKeyboardDisplay()
                        }
                        revealInstallCta()
                    }
                }
                refreshSuggestions()
            }
            // Pas de popup d'accents en démo : é, è et ò sont déjà des touches directes
            override fun onLongPress(key: String, button: View) {}
            override fun onKeyRelease() {}
        })
        keyboardContainer.addView(manager.createKeyboardLayout())

        card.addView(title)
        card.addView(caption)
        card.addView(demoField)
        card.addView(suggestionsRow)
        card.addView(installCta)
        card.addView(createSpacing(8))
        card.addView(keyboardContainer)
        return card
    }

    // Carte diagnostic du tunnel d'activation : quand chaque jalon a été
    // franchi (données 100 % locales). Sert à comprendre où le parcours
    // accroche quand un utilisateur montre son téléphone, sans télémétrie
    private fun createFunnelCard(): LinearLayout {
        val card = createCard("#F8F9FA")

        val title = TextView(this).apply {
            text = getString(R.string.sa_diagnostic_activation)
            textSize = 18f
            setTextColor(Color.parseColor("#333333"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        }
        card.addView(title)

        val prefs = onboardingPrefs()
        val firstOpen = prefs.getLong("funnel_first_open", 0L)
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)

        fun funnelLine(label: String, key: String): String {
            val ts = prefs.getLong(key, 0L)
            return when {
                ts == 0L -> getString(R.string.sa_pas_encore, label)
                firstOpen == 0L || ts <= firstOpen -> "$label : ${dateFormat.format(Date(ts))}"
                else -> {
                    val minutes = (ts - firstOpen) / 60000
                    val delta = when {
                        minutes < 1 -> getString(R.string.sa_moins_une_minute_apres_ouverture)
                        minutes < 60 -> getString(R.string.sa_min_apres_ouverture, minutes)
                        minutes < 1440 -> getString(R.string.sa_apres_ouverture_2, minutes / 60)
                        else -> getString(R.string.sa_apres_ouverture, minutes / 1440)
                    }
                    "$label : $delta"
                }
            }
        }

        val lines = TextView(this).apply {
            text = listOf(
                if (firstOpen == 0L) getString(R.string.sa_premiere_ouverture_pas_encore)
                else getString(R.string.sa_premiere_ouverture, dateFormat.format(Date(firstOpen))),
                funnelLine(getString(R.string.sa_premier_essai_clavier_de_demo), "funnel_demo_first_key"),
                funnelLine(getString(R.string.sa_clavier_active), "funnel_keyboard_enabled"),
                funnelLine(getString(R.string.sa_retour_sans_avoir_active), "funnel_settings_return_no_enable"),
                funnelLine(getString(R.string.sa_clavier_selectionne), "funnel_keyboard_selected"),
                funnelLine(getString(R.string.sa_premier_mot_tape), "funnel_first_word")
            ).joinToString("\n")
            textSize = 14f
            setTextColor(Color.parseColor("#333333"))
            setLineSpacing(0f, 1.5f)
        }
        card.addView(lines)

        val note = TextView(this).apply {
            text = getString(R.string.sa_ces_horodatages_restent_sur_votre)
            textSize = 12f
            setTextColor(Color.parseColor("#888888"))
            setPadding(0, 8, 0, 0)
        }
        card.addView(note)

        return card
    }

    fun createGuideContent(): LinearLayout {
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 32)
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val guideTitle = TextView(this).apply {
            text = getString(R.string.sa_guide_de_utilisateur)
            textSize = 20f
            setTextColor(Color.parseColor("#0080FF"))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        }
        mainLayout.addView(guideTitle)
        mainLayout.addView(createSpacing(8))

        addGuideSection(
            mainLayout, "#E3F2FD", getString(R.string.sa_installation_et_activation),
            getString(R.string.sa_le_clavier_doit_etre_active)
        )

        addGuideSection(
            mainLayout, "#FFFFFF", getString(R.string.sa_ouvrir_les_parametres_de_clavier),
            getString(R.string.sa_depuis_onglet_haut_le_bouton)
        )
        addGuideImage(mainLayout, R.drawable.guide_screenshot_install_settings, getString(R.string.sa_ecran_systeme_listant_les_claviers))

        addGuideSection(
            mainLayout, "#FFF8E1", getString(R.string.sa_valider_les_avertissements_android),
            getString(R.string.sa_en_activant_interrupteur_android_affiche)
        )
        addGuideImage(mainLayout, R.drawable.guide_screenshot_install_warning, getString(R.string.sa_avertissement_systeme_affiche_pour_tout))

        addGuideSection(
            mainLayout, "#FFFFFF", getString(R.string.sa_selectionner_le_clavier),
            getString(R.string.sa_de_retour_dans_application_etape)
        )
        addGuideImage(mainLayout, R.drawable.guide_screenshot_install_picker, getString(R.string.sa_selecteur_systeme_de_mode_de))

        addGuideSection(
            mainLayout, "#F0F8E8", getString(R.string.sa_configuration_terminee),
            getString(R.string.sa_les_deux_etapes_cochees_le)
        )
        addGuideImage(mainLayout, R.drawable.guide_screenshot_install_done, getString(R.string.sa_les_trois_etapes_cochees_clavier))

        addGuideSection(
            mainLayout, "#FFFFFF", getString(R.string.sa_ecrire_en_letzebuergesch),
            getString(R.string.sa_le_clavier_demarre_en_mode)
        )

        addGuideSection(
            mainLayout, "#F0F8E8", getString(R.string.sa_accents_et_caracteres_speciaux),
            getString(R.string.sa_les_lettres_du_luxembourgeois_ont)
        )
        addGuideImage(mainLayout, R.drawable.guide_screenshot_accents, getString(R.string.sa_popup_accents_sur_la_lettre))

        addGuideSection(
            mainLayout, "#FFFFFF", getString(R.string.sa_suggestions_et_autocompletion),
            getString(R.string.sa_une_barre_de_suggestions_apparait)
        )
        addGuideImage(mainLayout, R.drawable.guide_screenshot_suggestions, getString(R.string.sa_barre_de_suggestions_active))

        // La dictée : absente du guide jusqu'à la 37.7.6, alors que c'est l'une
        // des deux raisons d'installer le clavier.
        addGuideSection(
            mainLayout, "#E3F2FD", getString(R.string.guide_dictee_titre),
            getString(R.string.guide_dictee_texte)
        )

        addGuideSection(
            mainLayout, "#F0F8E8", getString(R.string.sa_correction_orthographique_partout),
            getString(R.string.sa_activez_le_correcteur_luxembourgeois_dans)
        )

        addGuideSection(
            mainLayout, "#FFFFFF", getString(R.string.sa_chiffres_et_symboles),
            getString(R.string.sa_le_bouton_en_bas_gauche)
        )
        addGuideImage(mainLayout, R.drawable.guide_screenshot_numeric, getString(R.string.sa_mode_chiffres_et_symboles))

        addGuideSection(
            mainLayout, "#F0F8E8", getString(R.string.sa_jeux_de_vocabulaire),
            getString(R.string.sa_sept_jeux_reunis_dans_onglet)
        )

        addGuideSection(
            mainLayout, "#FFF3E0", getString(R.string.sa_les_cartes_du_carnet),
            getString(R.string.sa_chaque_mot_gagne_dans_un)
        )

        addGuideImage(mainLayout, R.drawable.guide_carte_haut, getString(R.string.sa_le_haut_de_la_carte_2))
        addGuideSection(
            mainLayout, "#FFFFFF", getString(R.string.sa_le_haut_de_la_carte),
            getString(R.string.sa_le_mot_tel_que_vous)
        )

        addGuideImage(mainLayout, R.drawable.guide_carte_texte, getString(R.string.sa_le_texte_de_la_carte_2))
        addGuideSection(
            mainLayout, "#FFF3E0", getString(R.string.sa_le_texte_de_la_carte),
            getString(R.string.sa_la_ligne_de_nature_ce)
        )

        addGuideImage(mainLayout, R.drawable.guide_carte_bas, getString(R.string.sa_le_bas_de_la_carte_2))
        addGuideSection(
            mainLayout, "#FFFFFF", getString(R.string.sa_le_bas_de_la_carte),
            getString(R.string.sa_ecu_vues_combien_de_fois)
        )

        addGuideImage(mainLayout, R.drawable.guide_carte_vignette, getString(R.string.sa_la_petite_carte_dans_la))
        addGuideSection(
            mainLayout, "#FFF3E0", getString(R.string.sa_dans_la_grille_du_carnet),
            getString(R.string.sa_la_petite_carte_ne_garde)
        )

        addGuideSection(
            mainLayout, "#F0F8E8", getString(R.string.guide_echanger_titre),
            getString(R.string.guide_echanger_texte)
        )

        addGuideSection(
            mainLayout, "#FFFFFF", getString(R.string.sa_progression),
            getString(R.string.sa_chaque_mot_que_vous_tapez)
        )

        val faqCard = createCard("#FFF8E1")
        val faqTitle = TextView(this).apply {
            text = getString(R.string.sa_questions_frequentes)
            textSize = 18f
            setTextColor(Color.parseColor("#5D4037"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        }
        val faqText = TextView(this).apply {
            text = getString(R.string.sa_le_clavier_luxembourgeois_apparait_pas)
            textSize = 14f
            setTextColor(Color.parseColor("#5D4037"))
            setLineSpacing(0f, 1.3f)
        }
        val faqPrivacyLink = TextView(this).apply {
            text = getString(R.string.sa_lire_la_politique_de_confidentialite)
            textSize = 14f
            setTextColor(Color.parseColor("#0080FF"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 12, 0, 0)
            setOnClickListener { openPrivacyPolicy() }
        }
        faqCard.addView(faqTitle)
        faqCard.addView(faqText)
        faqCard.addView(faqPrivacyLink)
        mainLayout.addView(faqCard)

        return mainLayout
    }

    private fun addGuideSection(parent: LinearLayout, backgroundColor: String, title: String, body: String) {
        val card = createCard(backgroundColor)
        val titleView = TextView(this).apply {
            text = title
            textSize = 18f
            setTextColor(Color.parseColor("#333333"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        }
        val bodyView = TextView(this).apply {
            text = body
            textSize = 14f
            setTextColor(Color.parseColor("#333333"))
            setLineSpacing(0f, 1.3f)
        }
        card.addView(titleView)
        card.addView(bodyView)
        parent.addView(card)
        parent.addView(createSpacing(16))
    }

    private fun addGuideImage(parent: LinearLayout, drawableResId: Int, description: String) {
        val card = createCard("#FFFFFF")
        val image = ImageView(this).apply {
            setImageResource(drawableResId)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = description
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val caption = TextView(this).apply {
            text = description
            textSize = 12f
            setTextColor(Color.parseColor("#888888"))
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
        }
        card.addView(image)
        card.addView(caption)
        parent.addView(card)
        parent.addView(createSpacing(16))
    }

    // Helpers pour créer les éléments UI
    private fun createCard(backgroundColor: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            setBackgroundColor(Color.parseColor(backgroundColor))
        }
    }
    
    private fun createSpacing(heightDp: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (heightDp * resources.displayMetrics.density).toInt()
            )
        }
    }
    
    private fun createChecklistItem(isChecked: Boolean, title: String, description: String): LinearLayout {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
        }
        
        val checkbox = TextView(this).apply {
            text = if (isChecked) "✅" else "⚠️"
            textSize = 24f
            setPadding(0, 0, 16, 0)
        }
        
        val textContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }
        
        val titleText = TextView(this).apply {
            text = title
            textSize = 16f
            setTextColor(if (isChecked) Color.parseColor("#228B22") else Color.parseColor("#FF6B35"))
            setTypeface(null, Typeface.BOLD)
        }
        
        val descText = TextView(this).apply {
            text = description
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setLineSpacing(0f, 1.2f)
        }
        
        textContainer.addView(titleText)
        textContainer.addView(descText)
        
        item.addView(checkbox)
        item.addView(textContainer)
        
        return item
    }
    
    private fun createGuideCard(icon: String, title: String, description: String): LinearLayout {
        val card = createCard("#FFFFFF")
        
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        
        val iconText = TextView(this).apply {
            text = icon
            textSize = 28f
            setPadding(0, 0, 16, 0)
        }
        
        val titleText = TextView(this).apply {
            text = title
            textSize = 16f
            setTextColor(Color.parseColor("#333333"))
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }
        
        header.addView(iconText)
        header.addView(titleText)
        
        val descText = TextView(this).apply {
            text = description
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setLineSpacing(0f, 1.3f)
            setPadding(0, 8, 0, 0)
        }
        
        card.addView(header)
        card.addView(descText)
        
        return card
    }
    

    // Fonction pour vérifier si le clavier est activé
    fun isKeyboardEnabled(): Boolean {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val enabledIMEs = imm.enabledInputMethodList
        val myPackageName = packageName
        
        return enabledIMEs.any { it.packageName == myPackageName }
    }
    
    // Fonction pour vérifier si le clavier est sélectionné comme clavier actif
    fun isKeyboardSelected(): Boolean {
        try {
            val currentIme = Settings.Secure.getString(
                contentResolver,
                Settings.Secure.DEFAULT_INPUT_METHOD
            )
            return currentIme?.contains(packageName) == true
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur vérification clavier sélectionné: ${e.message}")
            return false
        }
    }
    
    // Notre correcteur travaille-t-il vraiment ? Il faut qu'il soit choisi ET
    // que l'interrupteur général « Utiliser le correcteur » soit allumé : choisi
    // mais coupé, il ne souligne rien, et la carte annonçait pourtant « actif ».
    fun isSpellCheckerSelected(): Boolean = isSpellCheckerChosen() && isSpellCheckingOn()

    private fun isSpellCheckerChosen(): Boolean {
        return try {
            val current = Settings.Secure.getString(contentResolver, "selected_spell_checker")
            current?.contains(packageName) == true
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur vérification correcteur sélectionné: ${e.message}")
            false
        }
    }

    // Absent sur une installation neuve : Android le considère alors allumé.
    private fun isSpellCheckingOn(): Boolean = try {
        Settings.Secure.getString(contentResolver, "spell_checker_enabled") != "0"
    } catch (e: Exception) {
        true
    }

    /** Choisi, mais l'interrupteur général l'empêche de travailler. */
    fun isSpellCheckerChosenButOff(): Boolean = isSpellCheckerChosen() && !isSpellCheckingOn()

    // Fonction pour ouvrir les paramètres où choisir le correcteur orthographique
    private fun openSpellCheckerSettings() {
        // ACTION_INPUT_METHOD_SETTINGS ouvre la liste des CLAVIERS, pas le
        // sélecteur de correcteur orthographique. Le seul point d'entrée public
        // vers cet écran est ce composant Settings (standard AOSP depuis
        // Android 4.2), avec repli sur l'écran clavier si absent sur certains ROM.
        try {
            val intent = Intent().apply {
                setClassName("com.android.settings", "com.android.settings.Settings\$SpellCheckersSettingsActivity")
                // Sans FLAG_ACTIVITY_NEW_TASK : voir openKeyboardSettings().
            }
            startActivity(intent)
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur ouverture écran correcteur, repli sur les paramètres clavier: ${e.message}")
            try {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                // Seul cas où un Toast d'instruction reste utile : l'écran de
                // repli n'est pas celui attendu, la carte de l'étape 4 ne
                // décrit donc pas ce que l'utilisateur a sous les yeux
                Toast.makeText(this,
                    getString(R.string.sa_dans_langues_et_saisie_ouvrez),
                    Toast.LENGTH_LONG
                ).show()
            } catch (ex: Exception) {
                try {
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                } catch (ex2: Exception) {
                    Toast.makeText(this, getString(R.string.sa_impossible_ouvrir_les_parametres), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    /**
     * Ce qui reste à faire pour installer le clavier, depuis les boutons qui ne
     * savent pas où en est l'utilisateur (bandeau du bas, bouton du clavier
     * d'essai) : ils renvoyaient tous à l'étape 1, y compris quand elle était
     * faite.
     */
    private fun poursuivreInstallation() {
        if (isKeyboardEnabled()) openInputMethodPicker() else openKeyboardSettings()
    }

    private val minuterieGuet = Handler(Looper.getMainLooper())
    private var guetEnCours: Runnable? = null

    /**
     * Ramène l'utilisateur dans l'appli dès que le clavier est activé, sans
     * qu'il ait à trouver Retour (34.5.0). Il en était à l'interrupteur, puis
     * à l'avertissement d'Android : dès qu'il touche OK, l'appli referme
     * l'écran des réglages qu'elle avait ouvert, et l'étape 2 ouvre d'elle-même
     * le choix du clavier.
     *
     * Cela ne marche que parce que les réglages s'ouvrent dans la tâche de
     * l'appli (34.4.1) : finishActivity ne referme que ce que l'activité a
     * lancé pour résultat.
     *
     * On interroge InputMethodManager à intervalle court plutôt que d'observer
     * le réglage : ENABLED_INPUT_METHODS n'est plus lisible depuis Android 14
     * pour une appli qui vise au-delà de l'API 33, et la notification d'un
     * ContentObserver arrivait à une appli en arrière-plan avec dix secondes
     * de retard (mesuré sur Android 16), le temps que l'utilisateur cherche
     * Retour. L'appli reste vivante pendant ce temps : elle est juste sous les
     * réglages, dans la même tâche. Le guet s'arrête au bout de trois minutes,
     * ou dès que l'appli revient au premier plan.
     */
    private fun guetterActivation() {
        arreterGuetActivation()
        val fin = SystemClock.uptimeMillis() + 3 * 60_000L
        val guet = object : Runnable {
            override fun run() {
                if (guetEnCours !== this) return
                if (isKeyboardEnabled()) {
                    arreterGuetActivation()
                    Log.d("SettingsActivity", "🔙 Clavier activé : retour automatique dans l'appli")
                    @Suppress("DEPRECATION")
                    finishActivity(REQ_REGLAGES_CLAVIER)
                } else if (SystemClock.uptimeMillis() < fin) {
                    minuterieGuet.postDelayed(this, 400)
                } else {
                    arreterGuetActivation()
                }
            }
        }
        guetEnCours = guet
        minuterieGuet.postDelayed(guet, 400)
    }

    private fun arreterGuetActivation() {
        guetEnCours?.let { minuterieGuet.removeCallbacks(it) }
        guetEnCours = null
    }

    // Ouvre les paramètres de clavier système, directement. Il y avait avant un
    // écran « Avant de continuer » montrant une capture de l'avertissement
    // d'Android : retiré en 34.4.0, parce que la capture, nette, ressemblait
    // plus à une vraie fenêtre que la vraie, grisée par le thème sombre, et
    // qu'on touchait le « OK » de l'image sans que rien ne se passe. La carte
    // de l'étape 1 dit la même chose avant le départ. Pas de Toast non plus :
    // il s'affichait par-dessus l'écran système, sans garantie de durée.
    private fun openKeyboardSettings() {
        try {
            // Horodater le départ vers les réglages : si l'utilisateur
            // revient sans avoir activé le clavier (abandon au premier des
            // deux avertissements, ligne pas trouvée...), l'onboarding
            // affiche une carte d'encouragement ciblée
            onboardingPrefs().edit()
                .putLong("settings_visit_at", System.currentTimeMillis()).apply()
            // Pas de FLAG_ACTIVITY_NEW_TASK : l'écran des réglages doit
            // s'empiler sur l'appli, pour que Retour y ramène. Avec ce
            // drapeau, Samsung le posait dans la tâche Réglages déjà ouverte,
            // par-dessus ce qu'on y avait laissé, et Retour menait à un ancien
            // écran (« Correction orthographique ») au lieu de l'étape 2.
            val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
            if (!isKeyboardEnabled()) guetterActivation()
            // Tentative de surlignage de la ligne IME dans l'écran système :
            // extra non documenté, respecté par les Settings AOSP/Pixel,
            // ignoré silencieusement ailleurs (pas d'effet de bord).
            intent.putExtra(
                ":settings:fragment_args_key",
                "$packageName/com.example.kreyolkeyboard.KreyolInputMethodServiceRefactored"
            )
            // « pour résultat » : c'est ce qui permet de refermer l'écran des
            // réglages depuis l'appli (finishActivity), voir guetterActivation().
            @Suppress("DEPRECATION")
            startActivityForResult(intent, REQ_REGLAGES_CLAVIER)
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur ouverture paramètres clavier: ${e.message}")
            // Fallback vers paramètres généraux
            try {
                val intent = Intent(Settings.ACTION_SETTINGS)
                startActivity(intent)
            } catch (ex: Exception) {
                Toast.makeText(this, getString(R.string.sa_impossible_ouvrir_les_parametres), Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun openPrivacyPolicy() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL)))
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur ouverture politique de confidentialité: ${e.message}")
            Toast.makeText(this, getString(R.string.sa_impossible_ouvrir_la_politique_de), Toast.LENGTH_SHORT).show()
        }
    }

    // Ouvre la fiche Play Store pour noter l'app (complément de l'In-App Review, soumis à quota)
    private fun openPlayStoreListing() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")))
        } catch (e: Exception) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=$packageName")))
            } catch (ex: Exception) {
                Log.e("SettingsActivity", "Erreur ouverture fiche Play Store: ${ex.message}")
                Toast.makeText(this, getString(R.string.sa_play_store_indisponible), Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Fonction pour partager l'application (bouche-à-oreille)
    private fun shareApp() {
        val message = getString(R.string.sa_ech_schreiwen_op_letzebuergesch_op, packageName) +
                SHARE_HASHTAG
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            startActivity(Intent.createChooser(intent, getString(R.string.sa_partager_le_letzebuergesch_clavier)))
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur partage application: ${e.message}")
            Toast.makeText(this, getString(R.string.sa_impossible_de_partager_pour_le), Toast.LENGTH_SHORT).show()
        }
    }

    // Ouvre le sélecteur de clavier système, immédiatement. Ne pas ajouter de
    // Toast d'instruction ici : sa gravité est ignorée depuis API 30, il
    // s'affiche en bas par-dessus le sélecteur et masque l'entrée à choisir ;
    // l'instruction est déjà portée par la carte de l'étape 2, visible
    // derrière le dialogue.
    private fun openInputMethodPicker() {
        try {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur ouverture sélecteur clavier: ${e.message}")
            Toast.makeText(this, 
                getString(R.string.sa_impossible_ouvrir_le_selecteur_touchez), 
                Toast.LENGTH_LONG
            ).show()
        }
    }
    
    fun createStatsContent(): LinearLayout {
        Log.d("SettingsActivity", "Création du contenu des statistiques")
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, 0)
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        
        val stats = loadVocabularyStats()
        Log.d("SettingsActivity", "Stats chargées: ${stats.wordsDiscovered} mots découverts, ${stats.totalUsages} utilisations")
        
        // Container principal
        val statsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(enDp(16), enDp(10), enDp(16), enDp(24))
        }

        // Le titre de la page, puis un surtitre par sujet : l'onglet
        // enchaînait quatre listes sans jamais dire de quoi il parle.
        statsContainer.addView(TextView(this).apply {
            text = "Mäi Lëtzebuergesch"
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Matiere.couleur(Matiere.ENCRE))
        })
        statsContainer.addView(Matiere.surtitre(this, getString(R.string.mai_ce_que_vous_ecrivez)))
        
        // === Niveau - Badge minimaliste ===
        val level = getCurrentLevel(stats.wordsDiscovered)
        val levelParts = level.split(" ")
        val levelEmoji = levelParts[0]
        val levelName = if (levelParts.size > 1) levelParts.drop(1).joinToString(" ") else ""
        
        // Calcul des mots restants pour le niveau suivant
        val (nextLevelName, wordsRemaining) = getNextLevelInfo(stats.wordsDiscovered)

        // L'utilisateur consulte enfin sa progression : la pastille de l'onglet
        // a rempli son office, on l'éteint et on redessine la barre.
        if (hasPendingLevelBadge()) {
            gamificationPrefs().edit().putBoolean(PREF_LEVEL_BADGE_PENDING, false).apply()
            if (::tabBar.isInitialized) tabBar.post { updateTabBar() }
        }

        // La notification et la pastille d'icône disent « il y a quelque chose à
        // voir ici » : cet écran est précisément ce quelque chose. setAutoCancel
        // ne les efface qu'au tap sur la notification, si bien que l'utilisateur
        // arrivé par le lanceur gardait une pastille sur son écran d'accueil
        // après avoir déjà tout vu.
        LevelUpNotifier.clear(this)

        // Célébration + carte partageable si un niveau vient d'être franchi
        maybeCelebrateLevelUp(stats.wordsDiscovered, levelEmoji, levelName)

        // 🔍 DEBUG: Log pour vérifier les calculs
        val thresholdsDebug = calculateGaussianThresholds()
        Log.d("SettingsActivity", "📊 DEBUG Niveau: wordsDiscovered=${stats.wordsDiscovered}, " +
                "levelName=$levelName, nextLevelName=$nextLevelName, wordsRemaining=$wordsRemaining")
        Log.d("SettingsActivity", "📊 DEBUG Seuils: ${thresholdsDebug.joinToString(", ")}")
        
        val levelContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = enDp(16).toFloat()
                setColor(Color.parseColor(SARCELLE))
            }
            setPadding(enDp(18), enDp(16), enDp(18), enDp(16))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        // v29.3.0 : l'écran s'ouvrait sur « 0.0% » en très gros et « 7 mots
        // découverts sur les 38442 mots » : pour qui débute, lire qu'il ne sait
        // rien. On montre d'abord le niveau, puis le chemin jusqu'au palier
        // suivant, seul objectif à portée ; la part du dictionnaire entier
        // passe en petit, sans pourcentage tant qu'il ne dépasse pas 1 %.
        val levelBadge = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val levelEmojiText = TextView(this).apply {
            text = levelEmoji
            textSize = 34f
            setPadding(0, 0, enDp(10), 0)
        }

        val levelNameText = TextView(this).apply {
            text = levelName
            textSize = 26f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
        }

        levelBadge.addView(levelEmojiText)
        levelBadge.addView(levelNameText)
        // Le rang en chiffre, dans son anneau : huit paliers, on aime savoir
        // lequel on tient.
        levelBadge.addView(TextView(this).apply {
            text = "${getCurrentLevelIndex(stats.wordsDiscovered) + 1}"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.TRANSPARENT)
                setStroke(enDp(2), 0x66FFFFFF)
            }
            layoutParams = LinearLayout.LayoutParams(enDp(46), enDp(46))
        })
        levelContainer.addView(levelBadge)

        val totalWords = getTotalDictionaryWords()
        val auSommet = getCurrentLevelIndex(stats.wordsDiscovered) == LuxLevels.MAX_INDEX

        creerBarreNiveau(stats.wordsDiscovered)?.let { barre ->
            // Sur la sarcelle, la piste grise et le remplissage sarcelle
            // disparaissaient l'un dans l'autre.
            (barre as? android.widget.ProgressBar)?.apply {
                progressTintList = android.content.res.ColorStateList.valueOf(Color.parseColor(Matiere.BOIS))
                progressBackgroundTintList = android.content.res.ColorStateList.valueOf(0x33000000)
            }
            levelContainer.addView(FrameLayout(this).apply { addView(barre) })
        }

        val progressMessage = TextView(this).apply {
            text = if (auSommet) {
                getString(R.string.sa_vous_avez_atteint_le_plus)
            } else {
                resources.getQuantityString(R.plurals.encore_mots_avant, wordsRemaining, nombre(wordsRemaining), nextLevelName)
            }
            textSize = 17f
            setTextColor(Color.WHITE)
            setPadding(0, enDp(4), 0, enDp(2))
        }
        levelContainer.addView(progressMessage)

        val part = if (totalWords > 0) stats.wordsDiscovered * 100.0 / totalWords else 0.0
        val percentageLabel = TextView(this).apply {
            val mots = resources.getQuantityString(
                R.plurals.mots_decouverts_sur, stats.wordsDiscovered,
                nombre(stats.wordsDiscovered), nombre(totalWords)
            )
            text = if (part >= 1.0) "$mots (${part.toInt()} %)" else mots
            textSize = 14f
            setTextColor(SARCELLE_PALE)
            setPadding(0, 0, 0, enDp(12))
        }
        levelContainer.addView(percentageLabel)

        // Partage permanent de la carte de niveau. Jusqu'ici, shareLevelCard()
        // n'était atteignable que par le bouton de la boîte de célébration :
        // répondre « Plus tard » perdait la carte définitivement, puisque le
        // palier était déjà marqué comme célébré et que la boîte ne
        // réapparaissait jamais. L'astuce qui promet de partager sa carte
        // « depuis Mäi Lëtzebuergesch » décrit désormais quelque chose qui existe.
        // Placé après le niveau : on partage ce qu'on vient de lire.
        val shareLevelButton = Button(this).apply {
            text = getString(R.string.sa_partager_ma_carte_de_niveau_2)
            textSize = 15f
            isAllCaps = false
            setTextColor(Color.parseColor(SARCELLE))
            background = Matiere.pilule(this@SettingsActivity, "#FFFFFF", 22f)
            stateListAnimator = null
            setPadding(enDp(20), enDp(10), enDp(20), enDp(10))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener {
                try {
                    shareLevelCard(
                        buildLevelCardBitmap(levelEmoji, levelName, stats.wordsDiscovered),
                        levelName
                    )
                } catch (e: Exception) {
                    Log.e("SettingsActivity", "Erreur partage carte de niveau: ${e.message}")
                    Toast.makeText(
                        this@SettingsActivity,
                        getString(R.string.sa_impossible_de_partager_pour_le),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
        levelContainer.addView(shareLevelButton)

        // === Mot du Jour - Design épuré ===
        val (wordOfDay, usageCount) = getWordOfTheDay()
        
        val wordContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(enDp(16), enDp(20), enDp(16), enDp(20))
            background = Matiere.papier(this@SettingsActivity, 16f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = enDp(12) }
        }
        
        val wordLabel = TextView(this).apply {
            text = getString(R.string.sa_mot_du_jour)
            textSize = 12f
            setTextColor(Color.parseColor(Encres.ORANGE))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            letterSpacing = 0.1f
            setPadding(0, 0, 0, 16)
        }
        
        val wordText = TextView(this).apply {
            // Forme du dictionnaire et non clé du fichier d'usage, qui est en
            // minuscules : « Brauereien », pas « brauereien ». L'appli enseigne
            // la majuscule des noms dans ses jeux, elle ne l'efface pas ici.
            text = formeAffichee(wordOfDay)
            textSize = 48f
            setTextColor(Color.parseColor("#1C1C1C"))
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        }
        
        // Sans sa traduction, le mot du jour est une suite de lettres qu'on
        // regarde une seconde et qu'on oublie. C'est la seule chose qui en fait
        // un mot du jour plutôt qu'un tirage au sort.
        //
        // La glose est annoncée, pas seulement posée sous le mot : entre le mot
        // en 48sp et la ligne d'usage en gris, une ligne grise de plus se lit
        // comme un sous-titre quelconque. « en français : » lève l'ambiguïté en
        // trois mots, et le sens lui-même est repris en plus sombre.
        val glose = TranslationDictionary.traduire(this@SettingsActivity, wordOfDay)
        val wordGloss = TextView(this).apply {
            text = if (glose == null) "" else SpannableStringBuilder(getString(R.string.sa_en_francais_2)).apply {
                setSpan(ForegroundColorSpan(Color.parseColor("#999999")),
                    0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                val debut = length
                append(glose)
                setSpan(ForegroundColorSpan(Color.parseColor("#333333")),
                    debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 12)
            visibility = if (glose == null) View.GONE else View.VISIBLE
        }

        val wordUsage = TextView(this).apply {
            text = if (usageCount > 0) resources.getQuantityString(R.plurals.utilise_fois, usageCount, usageCount) else getString(R.string.sa_nouveau_mot_decouvrir)
            textSize = 14f
            setTextColor(Color.parseColor("#999999"))
            gravity = Gravity.CENTER
        }
        
        wordContainer.addView(wordLabel)
        wordContainer.addView(wordText)
        wordContainer.addView(wordGloss)
        wordContainer.addView(wordUsage)

        // Tant que la pochette n'est pas déchirée, le mot reste caché ici
        // aussi : cet onglet le montrait en clair et gâchait la surprise de
        // l'accueil (72.0.1). Le même bouton ouvre la même pochette.
        if (!MotDuJour.estOuverte(this)) {
            if (motDuJourForme == null) motDuJourForme = formeAffichee(wordOfDay)
            val mot = wordText.text
            val usage = wordUsage.text
            val avecGlose = wordGloss.visibility
            val kraft = JeuCarte.PAPIER.couleur
            lateinit var bouton: Button
            val reveler = {
                wordText.text = mot
                wordText.textSize = 48f
                wordGloss.visibility = avecGlose
                wordUsage.text = usage
                (bouton.parent as? ViewGroup)?.removeView(bouton)
            }
            wordText.text = getString(R.string.sa_un_mot_vous_attend)
            wordText.textSize = 24f
            wordGloss.visibility = View.GONE
            wordUsage.text = getString(R.string.sa_dechirez_la_pochette)
            // Blanc sur le kraft #6D4C41 : 7,61:1.
            bouton = boutonAccueil(getString(R.string.sa_ouvrir_la_pochette), kraft, Color.WHITE) {
                ouvrirPochetteDuMotDuJour { reveler() }
            }.apply {
                (layoutParams as? LinearLayout.LayoutParams)?.gravity = Gravity.CENTER_HORIZONTAL
            }
            wordContainer.addView(bouton)
            motDuJourAReveler["stats"] = { if (bouton.parent != null) reveler() }
        }
        
        // === Top 5 - Liste simple ===
        val top5Container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 0, 24, 40)
        }
        
        val top5Title = TextView(this).apply {
            text = getString(R.string.sa_mots_les_plus_utilises)
            textSize = 16f
            setTextColor(Color.parseColor("#1C1C1C"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 24)
        }
        
        top5Container.addView(top5Title)
        
        stats.topWords.take(5).forEachIndexed { index, word ->
            val wordRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 0, 0, 16)
            }
            
            val rank = TextView(this).apply {
                text = "${index + 1}."
                textSize = 20f
                setTextColor(Color.parseColor(Encres.ORANGE))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 16, 0)
            }
            
            val wordName = TextView(this).apply {
                val glose = TranslationDictionary.traduire(this@SettingsActivity, word.first)
                text = if (glose != null) {
                    SpannableStringBuilder(word.first).apply {
                        val debut = length
                        append("  ").append(glose)
                        setSpan(ForegroundColorSpan(Color.parseColor("#999999")),
                            debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                        setSpan(RelativeSizeSpan(0.7f),
                            debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    }
                } else word.first
                textSize = 20f
                setTextColor(Color.parseColor("#1C1C1C"))
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }
            
            val wordCount = TextView(this).apply {
                text = "${word.second}"
                textSize = 20f
                setTextColor(Color.parseColor("#999999"))
                gravity = Gravity.END
            }
            
            wordRow.addView(rank)
            wordRow.addView(wordName)
            wordRow.addView(wordCount)
            top5Container.addView(wordRow)
        }
        
        // === Statistiques - Grille 2x2 ===
        val statsGridContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 40, 24, 40)
        }
        
        val statsGridTitle = TextView(this).apply {
            text = getString(R.string.sa_statistiques_globales)
            textSize = 16f
            setTextColor(Color.parseColor("#1C1C1C"))
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 32)
        }
        
        statsGridContainer.addView(statsGridTitle)
        
        // Ligne unique: Découverts | Utilisations
        val statsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, 32)
        }
        
        statsRow.addView(createStatBlock("${stats.wordsDiscovered}", getString(R.string.sa_mots_decouverts_2)))
        statsRow.addView(createStatBlock("${stats.totalUsages}", getString(R.string.sa_utilisations)))
        
        statsGridContainer.addView(statsRow)
        
        // === Mots à Découvrir ===
        val wordsToDiscoverContainer = createWordListSection(
            getString(R.string.sa_mots_decouvrir),
            stats.wordsToDiscover,
            "#2196F3"
        )
        
        // === Mots Découverts ===
        val discoveredWordsContainer = createWordListSection(
            getString(R.string.sa_mots_decouverts, stats.discoveredWordsList.size),
            stats.discoveredWordsList,
            Encres.VERT
        )
        
        // Assembler.
        //
        // L'onglet empilait sept blocs de même poids : le niveau, les titres,
        // le mot du jour, trois listes de mots et un couple de chiffres. On
        // lisait tout ou rien. Il tient maintenant en trois sujets, et les
        // listes attendent derrière leur chevron.
        statsContainer.addView(levelContainer)
        // L'aperçu du voyage a quitté cette page en 76.1.0 : le voyage *est*
        // l'onglet, et cette page est ce qu'on lit en repliant sa bande. Un
        // aperçu de la carte qui se trouve juste derrière n'apprendrait rien.
        statsContainer.addView(wordContainer)
        statsContainer.addView(Matiere.surtitre(this, getString(R.string.mai_vos_mots)))
        statsContainer.addView(carteDeVosMots(stats, listOf(
            wordsToDiscoverContainer, top5Container, discoveredWordsContainer
        )))
        statsContainer.addView(ligneDesTitres())
        
        mainLayout.addView(statsContainer)
        
        return mainLayout
    }
    
    /**
     * « Vos mots » : les deux chiffres, puis la première ligne des mots
     * découverts et un chevron qui ouvre les listes entières.
     *
     * Les trois listes (à découvrir, les plus employés, découverts) prenaient
     * trois écrans sur une page où l'on vient voir sa progression. Elles sont
     * gardées telles quelles, derrière la ligne qui les annonce.
     */
    private fun carteDeVosMots(stats: VocabularyStats, listes: List<View>): View {
        val carte = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = Matiere.papier(this@SettingsActivity, 16f)
            setPadding(enDp(16), enDp(14), enDp(16), enDp(6))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = enDp(12) }
        }
        carte.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(createStatBlock("${stats.wordsDiscovered}", getString(R.string.sa_mots_decouverts_2)))
            addView(createStatBlock("${stats.totalUsages}", getString(R.string.sa_utilisations)))
        })
        carte.addView(View(this).apply {
            setBackgroundColor(Matiere.couleur(Matiere.FILET))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, enDp(1)
            ).apply { topMargin = enDp(8) }
        })
        carte.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, enDp(12), 0, enDp(12))
            isClickable = true
            setOnClickListener { ouvrirLesListesDeMots(listes) }
            addView(TextView(this@SettingsActivity).apply {
                text = stats.discoveredWordsList.take(5).joinToString(" \u00b7 ")
                    .ifBlank { getString(R.string.mai_aucun_mot_encore) }
                textSize = 16f
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
            })
            addView(TextView(this@SettingsActivity).apply {
                text = "\u203a"
                textSize = 20f
                setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
            })
        })
        return carte
    }

    /** Les trois listes de mots, en plein écran, telles qu'elles étaient. */
    private fun ouvrirLesListesDeMots(listes: List<View>) {
        val colonne = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(enDp(16), enDp(8), enDp(16), enDp(24))
            listes.forEach { vue ->
                (vue.parent as? ViewGroup)?.removeView(vue)
                addView(vue)
            }
        }
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.mai_vos_mots))
            // Le cadre du dialogue suit le thème du système : sur un
            // téléphone en sombre, ces listes, dessinées pour du papier, se
            // retrouvaient sur du noir. On pose le papier dessous.
            .setView(ScrollView(this).apply {
                setBackgroundColor(Matiere.couleur(Matiere.PAPIER))
                addView(colonne)
            })
            .setPositiveButton(getString(R.string.fermer), null)
            .show()
    }

    /** « Mes titres », en une ligne : le compte, des pastilles, un chevron. */
    private fun ligneDesTitres(): View {
        val ligne = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = Matiere.papier(this@SettingsActivity, 16f)
            setPadding(enDp(16), enDp(14), enDp(16), enDp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            isClickable = true
        }
        val textes = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
        }
        textes.addView(TextView(this).apply {
            text = getString(R.string.mai_mes_titres)
            textSize = 16f
            setTextColor(Matiere.couleur(Matiere.ENCRE))
        })
        val detail = TextView(this).apply {
            text = getString(R.string.mai_titres_gagnes, 0, com.example.kreyolkeyboard.carnet.Titre.values().size)
            textSize = 14f
            setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
        }
        textes.addView(detail)
        ligne.addView(textes)
        ligne.addView(TextView(this).apply {
            text = "\u203a"
            textSize = 20f
            setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
        })
        ligne.setOnClickListener {
            AlertDialog.Builder(this)
                .setView(ScrollView(this).apply {
                    setBackgroundColor(Matiere.couleur(Matiere.PAPIER))
                    addView(com.example.kreyolkeyboard.carnet.Titres.section(this@SettingsActivity))
                })
                .setPositiveButton(getString(R.string.fermer), null)
                .show()
        }
        // Les titres lisent les rangs de fréquence : hors du fil principal.
        Thread {
            val obtenus = com.example.kreyolkeyboard.carnet.Titres.obtenus(this).size
            runOnUiThread {
                if (!isFinishing && !isDestroyed) detail.text = getString(
                    R.string.mai_titres_gagnes, obtenus,
                    com.example.kreyolkeyboard.carnet.Titre.values().size
                )
            }
        }.start()
        return ligne
    }

    private fun createStatBlock(number: String, label: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
            
            val numText = TextView(this@SettingsActivity).apply {
                text = number
                textSize = 36f
                setTextColor(Color.parseColor("#1C1C1C"))
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, 8)
            }
            
            val labelText = TextView(this@SettingsActivity).apply {
                text = label
                textSize = 12f
                setTextColor(Color.parseColor("#999999"))
                gravity = Gravity.CENTER
            }
            
            addView(numText)
            addView(labelText)
        }
    }
    
    private fun createWordListSection(title: String, words: List<String>, accentColor: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, 0)
            
            // Titre de la section
            val sectionTitle = TextView(this@SettingsActivity).apply {
                text = title
                textSize = 24f  // Augmenté de 1.5x (16f * 1.5)
                setTextColor(Color.parseColor("#1C1C1C"))
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 0, 16)
            }
            addView(sectionTitle)
            
            if (words.isEmpty()) {
                // Message si aucun mot
                val emptyMessage = TextView(this@SettingsActivity).apply {
                    text = getString(R.string.sa_aucun_mot_dans_cette_categorie)
                    textSize = 21f  // Augmenté de 1.5x (14f * 1.5)
                    setTextColor(Color.parseColor("#999999"))
                    setTypeface(null, Typeface.ITALIC)
                    setPadding(16, 12, 16, 12)
                    setBackgroundColor(Color.parseColor("#F5F5F5"))
                }
                addView(emptyMessage)
            } else {
                // Conteneur pour les mots avec scroll
                val scrollView = ScrollView(this@SettingsActivity).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        450 // Hauteur maximale augmentée de 1.5x (300 * 1.5)
                    )
                }
                
                // Container avec retour à la ligne automatique (FlowLayout simulé)
                val wordsContainer = LinearLayout(this@SettingsActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(12, 12, 12, 12)
                    setBackgroundColor(Color.parseColor("#FAFAFA"))
                }
                
                // Créer des lignes dynamiques qui s'adaptent à la largeur
                var currentRow = LinearLayout(this@SettingsActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.START or Gravity.CENTER_VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = 6
                    }
                }
                wordsContainer.addView(currentRow)
                
                var currentRowWidth = 0
                // Calculer la largeur disponible: largeur écran - padding container (24) - padding statsContainer (48) - marges (24)
                // La largeur du contenu, et non celle de l'écran : sur tablette
                // l'onglet est ramené à une colonne (voir LargeurLecture).
                val screenWidth = LargeurLecture.largeur(this@SettingsActivity) - 96
                
                words.forEach { word ->
                    // Créer le chip du mot, suivi de sa traduction quand on la
                    // connaît. Le chip mesure sa propre largeur juste après,
                    // donc l'ajout de la glose est absorbé par le passage à la
                    // ligne : rien d'autre n'est à ajuster.
                    val wordChip = TextView(this@SettingsActivity).apply {
                        // Une seule acception sur un chip : « Aarbechtsmaart ·
                        // marché du travail, marché de l'emploi » déborde de la
                        // largeur de l'écran. Le sens complet est dans l'onglet
                        // Wierderbuch.
                        val glose = TranslationDictionary.traduire(this@SettingsActivity, word)
                            ?.substringBefore(",")
                        text = if (glose != null) {
                            SpannableStringBuilder(word).apply {
                                val debut = length
                                append(" · ").append(glose)
                                setSpan(ForegroundColorSpan(Color.parseColor("#8A8A8A")),
                                    debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                                setSpan(RelativeSizeSpan(0.75f),
                                    debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                            }
                        } else word
                        textSize = 19.5f  // Augmenté de 1.5x (13f * 1.5)
                        setTextColor(Color.parseColor(accentColor))
                        setPadding(15, 7, 15, 7)  // Augmenté de 1.5x (10, 5, 10, 5)
                        // 8 % et non 12 % : sous le vert des mots découverts,
                        // le fond plus soutenu ramenait le mot à 4,35:1.
                        setBackgroundColor(avecOpacite(accentColor, 0x14))
                        setSingleLine(true)
                        // Filet de sécurité : un mot composé suivi de sa glose
                        // peut dépasser la largeur de l'écran, et le calcul de
                        // passage à la ligne ne saurait alors où le couper.
                        maxWidth = screenWidth
                        ellipsize = android.text.TextUtils.TruncateAt.END
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply {
                            rightMargin = 5
                            bottomMargin = 5
                        }
                    }
                    
                    // Mesurer la largeur du mot avant de l'ajouter
                    wordChip.measure(
                        View.MeasureSpec.UNSPECIFIED,
                        View.MeasureSpec.UNSPECIFIED
                    )
                    val wordWidth = wordChip.measuredWidth + 10 // +marge droite + espace sécurité
                    
                    // Si le mot ne rentre pas dans la ligne actuelle, créer une nouvelle ligne
                    if (currentRowWidth + wordWidth > screenWidth && currentRowWidth > 0) {
                        currentRow = LinearLayout(this@SettingsActivity).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.START or Gravity.CENTER_VERTICAL
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply {
                                bottomMargin = 6
                            }
                        }
                        wordsContainer.addView(currentRow)
                        currentRowWidth = 0
                    }
                    
                    currentRow.addView(wordChip)
                    currentRowWidth += wordWidth
                }
                
                scrollView.addView(wordsContainer)
                addView(scrollView)
            }
        }
    }
    
    // === Fonctions de chargement de données ===
    
    data class VocabularyStats(
        val totalWords: Int,
        val wordsDiscovered: Int,
        val totalUsages: Int,
        val topWords: List<Pair<String, Int>>,
        val coveragePercentage: Float,
        val discoveredWordsList: List<String>,
        val wordsToDiscover: List<String>
    )
    
    private fun loadVocabularyStats(): VocabularyStats {
        Log.d("SettingsActivity", "🔍 Chargement des statistiques du vocabulaire")
        return try {
            // Toujours charger le total depuis le dictionnaire source
            val totalDictWords = getTotalDictionaryWords()
            
            // Essayer le fichier avec usage
            val usageFile = File(filesDir, "luxemburgish_dict_with_usage.json")
            Log.d("SettingsActivity", "📂 Fichier usage existe: ${usageFile.exists()}")
            Log.d("SettingsActivity", "📂 Chemin fichier: ${usageFile.absolutePath}")
            
            if (usageFile.exists()) {
                val jsonString = usageFile.readText()
                Log.d("SettingsActivity", "📄 Contenu fichier (${jsonString.length} chars): ${jsonString.take(200)}...")
                val jsonObject = JSONObject(jsonString)
                Log.d("SettingsActivity", "🔑 Clés JSON trouvées: ${jsonObject.keys().asSequence().toList().size}")
                
                var wordsDiscovered = 0
                var totalUsages = 0
                val wordUsages = mutableListOf<Pair<String, Int>>()
                val discoveredWords = mutableListOf<String>()
                
                val motsTrouves = mutableListOf<String>()
                jsonObject.keys().forEach { word ->
                    // Gérer les deux formats possibles
                    val userCount = try {
                        val rawValue = jsonObject.get(word)
                        when (rawValue) {
                            is Int -> {
                                // Format simplifié: "mot": 1
                                rawValue
                            }
                            is JSONObject -> {
                                // Format complet: "mot": {"frequency": X, "user_count": Y}
                                rawValue.optInt("user_count", 0)
                            }
                            else -> 0
                        }
                    } catch (e: Exception) {
                        Log.e("SettingsActivity", "Erreur lecture '$word': ${e.message}")
                        0
                    }
                    
                    if (userCount > 0) {
                        totalUsages += userCount
                        wordUsages.add(Pair(word, userCount))
                        motsTrouves.add("$word($userCount)")

                        // Un mot est "découvert" dès qu'il a été utilisé au moins une fois
                        // (même définition que CreoleDictionaryWithUsage.getDiscoveredWordsCount())
                        wordsDiscovered++
                        // Tous les mots, y compris « an », « ech », « du ».
                        // La liste écartait les mots de moins de trois
                        // lettres alors que le compteur les comptait : la
                        // page affichait « 7 mots découverts » au-dessus
                        // d'une liste de cinq, et le niveau se calcule sur
                        // sept. Le plus court des mots luxembourgeois est
                        // aussi le plus employé.
                        discoveredWords.add(word)
                    }
                }
                
                Log.d("SettingsActivity", "Mots avec usage > 0: ${motsTrouves.joinToString(", ")}")
                Log.d("SettingsActivity", "Total: $totalDictWords mots, Usage: $totalUsages, Découverts: $wordsDiscovered")
                
                val topWords = wordUsages.sortedByDescending { it.second }.take(5)
                    .map { formeAffichee(it.first) to it.second }
                val coverage = if (totalDictWords > 0) (wordsDiscovered.toFloat() / totalDictWords * 100) else 0f
                
                // Les mots à découvrir : peu ou pas employés, et proposables.
                //
                // Ils étaient tirés dans le dictionnaire entier, sans filtre :
                // d'où les noms de localités sans glose (« Ierpeldeng-Sauer »)
                // et le vocabulaire d'actualité que le corpus de dépêches
                // charrie — c'est ainsi que « Ramadan » se retrouvait proposé.
                // estProposable() exige une glose qui apprenne quelque chose et
                // écarte le confessionnel ; il écarte aussi, par la seule
                // exigence de glose, l'essentiel des noms propres, personnalités
                // politiques comprises.
                //
                // Le compteur se lit comme plus haut : optInt() ne reconnaît que
                // l'entier nu des premières versions, si bien que le seuil ne
                // filtrait rien du tout.
                val dejaEmploye = wordUsages.toMap()
                // « Mots à Découvrir » tirait dans les clés du fichier
                // d'usage, sans aucune notion de rang : 79 % des formes
                // livrées sont au-delà du rang 9 000, donc la liste sortait
                // surtout des mots que personne n'écrira jamais. C'est le
                // défaut que le mot du jour a perdu le 2026-12-14 ; elle tire
                // maintenant dans les mêmes bandes, c'est-à-dire les
                // [MotDuJour.BANDES] premières formes du dictionnaire trié
                // par fréquence. Avant que ce dictionnaire ne soit lu,
                // `formesEnTete` est vide et on retombe sur les clés.
                val emplois = dejaEmploye.mapKeys { it.key.lowercase() }
                val source = formesEnTete.ifEmpty { jsonObject.keys().asSequence().toList() }
                val wordsToDiscoverCandidates = source.asSequence()
                    .filter { word ->
                        word.length >= 3 &&
                            (emplois[word.lowercase()] ?: 0) <= 2 &&
                            TranslationDictionary.estProposable(this, word)
                    }
                    .toList()
                val wordsToDiscoverList = wordsToDiscoverCandidates.shuffled().take(5).map { formeAffichee(it) }
                
                return VocabularyStats(
                    totalDictWords,
                    wordsDiscovered,
                    totalUsages,
                    topWords,
                    coverage,
                    discoveredWords.map { formeAffichee(it) }.sortedBy { it.lowercase() },
                    wordsToDiscoverList
                )
            }
            
            // Sinon créer un fichier vide pour la première installation
            val emptyUsageObject = JSONObject()
            usageFile.writeText(emptyUsageObject.toString())
            
            // Retourner des statistiques avec le vrai total de mots du dictionnaire
            return VocabularyStats(
                totalWords = totalDictWords,
                wordsDiscovered = 0,
                totalUsages = 0,
                topWords = emptyList(),
                coveragePercentage = 0f,
                discoveredWordsList = emptyList(),
                wordsToDiscover = emptyList()
            )
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur chargement stats: ${e.message}")
            VocabularyStats(0, 0, 0, emptyList(), 0f, emptyList(), emptyList())
        }
    }
    
    // Niveaux : la logique vit désormais dans gamification/LuxLevels.kt, pour
    // que le service de saisie puisse détecter un passage de niveau au moment
    // où l'utilisateur tape. Les méthodes ci-dessous restent des raccourcis
    // locaux qui fournissent la taille du dictionnaire.

    private fun getCurrentLevel(wordsDiscovered: Int): String =
        LuxLevels.labelFor(wordsDiscovered, getTotalDictionaryWords())

    private fun getNextLevelInfo(wordsDiscovered: Int): Pair<String, Int> =
        LuxLevels.nextLevelInfo(wordsDiscovered, getTotalDictionaryWords())

    /**
     * Index du niveau actuel (0 = Pipirit ... 7 = Benzo), même logique que getCurrentLevel()
     */
    private fun getCurrentLevelIndex(wordsDiscovered: Int): Int =
        LuxLevels.indexFor(wordsDiscovered, getTotalDictionaryWords())

    /**
     * Affiche la célébration de passage de niveau avec carte partageable.
     * Ne se déclenche que sur une progression réelle : au premier passage,
     * le niveau courant est mémorisé silencieusement (pas de célébration
     * rétroactive pour un utilisateur existant).
     */
    private fun maybeCelebrateLevelUp(wordsDiscovered: Int, levelEmoji: String, levelName: String) {
        try {
            val prefs = getSharedPreferences("lux_gamification_prefs", Context.MODE_PRIVATE)
            val currentIndex = getCurrentLevelIndex(wordsDiscovered)
            val lastCelebrated = prefs.getInt("last_celebrated_level_index", -1)

            if (lastCelebrated == -1) {
                prefs.edit().putInt("last_celebrated_level_index", currentIndex).apply()
                return
            }
            if (currentIndex <= lastCelebrated) return

            prefs.edit().putInt("last_celebrated_level_index", currentIndex).apply()

            val cardBitmap = buildLevelCardBitmap(levelEmoji, levelName, wordsDiscovered)

            val preview = ImageView(this).apply {
                setImageBitmap(cardBitmap)
                adjustViewBounds = true
                setPadding(32, 24, 32, 8)
            }

            AlertDialog.Builder(this)
                .setTitle("🎉 Bravo ! Dir sidd virugaangen !")
                .setMessage(getString(R.string.sa_dir_hutt_den_niveau_erreecht, levelName))
                .setView(preview)
                .setPositiveButton(getString(R.string.sa_partager)) { _, _ -> shareLevelCard(cardBitmap, levelName) }
                .setNegativeButton(getString(R.string.sa_plus_tard), null)
                .show()
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur célébration de niveau: ${e.message}")
        }
    }

    /**
     * Dessine la carte de niveau partageable (1080×1350, format portrait réseaux sociaux)
     */
    private fun buildLevelCardBitmap(levelEmoji: String, levelName: String, wordsDiscovered: Int): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = width / 2f

        // Fond dégradé mer des Caraïbes
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                Color.parseColor("#0E6E76"), Color.parseColor("#052E33"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Soleil décoratif en haut à droite
        val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#33F6E9D2")
        }
        canvas.drawCircle(width - 120f, 130f, 190f, sunPaint)

        // Eyebrow
        val eyebrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E3AE5E")
            textSize = 42f
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("MÄI NIVEAU OP LËTZEBUERGESCH", cx, 240f, eyebrowPaint)

        // Emoji du niveau
        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 280f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(levelEmoji, cx, 620f, emojiPaint)

        // Nom du niveau
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 116f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(levelName, cx, 790f, namePaint)

        // Compteur de mots
        val statsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DDEEEE")
            textSize = 54f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(getString(R.string.sa_mots_luxembourgeois_decouverts, wordsDiscovered), cx, 900f, statsPaint)

        // Séparateur
        val linePaint = Paint().apply { color = Color.parseColor("#33FFFFFF"); strokeWidth = 3f }
        canvas.drawLine(cx - 220f, 1010f, cx + 220f, 1010f, linePaint)

        // Pied de carte
        val footerBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 56f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("De Lëtzebuerger Clavier", cx, 1120f, footerBoldPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A9D4D6")
            textSize = 42f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Gratis Tastatur um Google Play", cx, 1195f, footerPaint)

        return bitmap
    }

    /**
     * Enregistre la carte dans le cache et ouvre le sélecteur de partage
     * (image + texte avec lien tracké utm_source=level_share)
     */
    private fun shareLevelCard(bitmap: Bitmap, levelName: String) {
        try {
            val imagesDir = File(cacheDir, "images").apply { mkdirs() }
            val imageFile = File(imagesDir, "niveau_lux.png")
            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", imageFile)

            val message = getString(R.string.sa_ech_sinn_um_niveau_am, levelName, packageName) +
                    SHARE_HASHTAG

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, message)
                // Le flag FLAG_GRANT_READ_URI_PERMISSION ne s'applique qu'à l'URI
                // porté par setData()/ClipData, pas à EXTRA_STREAM seul. Sans ClipData,
                // sous Android 14 l'aperçu du sélecteur ET l'app cible (ex. Messages)
                // reçoivent un SecurityException et l'image ne s'attache pas (le partage
                // retombe en SMS texte). On expose donc l'URI via ClipData pour que la
                // permission de lecture soit bien propagée.
                clipData = ClipData.newUri(contentResolver, "niveau_lux.png", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, getString(R.string.sa_partager_ma_carte_de_niveau)))
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur partage carte de niveau: ${e.message}")
            Toast.makeText(this, getString(R.string.sa_impossible_de_partager_la_carte), Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Calcule les seuils de niveau de façon dynamique selon la taille du dictionnaire
     *
     * Progression motivante basée sur des pourcentages du dictionnaire total:
     * - Pipirit (début): 0% - démarrage
     * - Ti moun: 1.5% - premiers pas (rapide à atteindre!)
     * - Débrouya: 5% - débrouillard
     * - An mitan: 12% - au milieu du chemin
     * - Kompè Lapen: 25% - bon niveau
     * - Kompè Zamba: 45% - niveau avancé
     * - Potomitan: 70% - expert
     * - Benzo: 100% - maître absolu (tous les mots!)
     * 
     * Avantages:
     * - S'adapte automatiquement à la croissance du dictionnaire
     * - Progression douce au début (1.5% pour Ti moun)
     * - Écarts progressifs entre niveaux (motivant!)
     * - Benzo reste l'objectif ultime (100%)
     * 
     * Exemples pour 3680 mots:
     * - Ti moun: 55 mots, Débrouya: 184 mots, An mitan: 442 mots
     * - Kompè Lapen: 920 mots, Kompè Zamba: 1656 mots
     * - Potomitan: 2576 mots, Benzo: 3680 mots
     * 
     * @return IntArray avec 8 seuils calculés dynamiquement
     */
    private fun calculateGaussianThresholds(): IntArray =
        LuxLevels.thresholds(getTotalDictionaryWords())
    
    /**
     * Récupère le nombre total de mots dans le dictionnaire
     * Utilise un cache pour éviter de relire le fichier à chaque fois
     */
    private var cachedTotalWords: Int? = null
    private var formesCanoniques: Map<String, String> = emptyMap()
    /**
     * Les premiers mots du vivier LOD, par rang croissant, autant qu'en
     * demande la dernière bande de [MotDuJour]. Le tirage du mot du jour a
     * besoin de l'ordre, que `formesCanoniques` perd en se rangeant par clé.
     */
    internal var formesEnTete: List<String> = emptyList()

    /** Le mot du jour une fois lu, pour la pochette et le lien vers le Wierderbuch. */
    internal var motDuJourForme: String? = null

    /** La carte du mot du jour quand elle est ouverte depuis l'accueil. */
    private var lecteurMotDuJour: LecteurCartes? = null

    /**
     * Ce qui montre le mot du jour ailleurs que là où sa pochette s'ouvre :
     * la carte de l'accueil et le bloc de « Mäi Lëtzebuergesch », chacun sous
     * sa clé, remplacé à chaque reconstruction. Une fois la pochette
     * déchirée d'un côté, l'autre se découvre aussi (72.0.1).
     */
    private val motDuJourAReveler = mutableMapOf<String, () -> Unit>()

    /** Une pochette du mot du jour s'assemble déjà : ne pas en ouvrir deux. */
    private var pochetteMotDuJourEnCours = false

    /**
     * Le toucher d'une pochette demandée avant que le mot soit lu : il s'ouvre
     * dès qu'il arrive. Le mot se lit en fond, et sur un téléphone chargé cela
     * prend quelques secondes, pendant lesquelles « Ouvrir » ne faisait rien
     * du tout.
     */
    private var pochetteMotDuJourEnAttente: (() -> Unit)? = null

    /**
     * Forme d'un mot telle que le dictionnaire l'écrit, majuscule des noms
     * comprise. Repli sur le mot lui-même si le dictionnaire ne le connaît pas.
     */
    internal fun formeAffichee(mot: String): String {
        getTotalDictionaryWords()
        return formesCanoniques[mot.lowercase()] ?: mot
    }
    
    private fun getTotalDictionaryWords(): Int {
        // Retourner depuis le cache si disponible
        cachedTotalWords?.let { return it }
        
        return try {
            // Toujours charger le dictionnaire source depuis assets
            // car luxemburgish_dict_with_usage.json peut être vide (nouveau install)
            val jsonString = assets.open("luxemburgish_dict.json").bufferedReader().use { it.readText() }
            val jsonArray = org.json.JSONArray(jsonString)
            val count = jsonArray.length()

            // Même lecture, pour la casse : les clés du fichier d'usage sont en
            // minuscules, le dictionnaire porte la forme à afficher. Il est trié
            // par fréquence décroissante, donc pour un homographe (« Froen » /
            // « froen ») la première rencontrée est la plus courante.
            val formes = HashMap<String, String>(count * 2)
            for (i in 0 until count) {
                val forme = jsonArray.optJSONArray(i)?.optString(0).orEmpty()
                if (forme.isNotEmpty()) formes.putIfAbsent(forme.lowercase(), forme)
            }
            // Le mot du jour et « Mots à découvrir » se tirent dans les
            // premiers mots du vivier LOD (73.0.0), du plus élémentaire au
            // plus rare, et non plus dans le dictionnaire du clavier. Leur
            // forme s'affiche telle que le LOD l'écrit.
            val vivier = com.example.kreyolkeyboard.carnet.Vivier.formes(this)
            vivier.forEach { formes.putIfAbsent(it.lowercase(), it) }
            formesCanoniques = formes
            formesEnTete = vivier.take(MotDuJour.BANDES.last())

            cachedTotalWords = count
            Log.d("SettingsActivity", "📊 Total mots dictionnaire: $count")
            count
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur comptage mots: ${e.message}")
            // Repli sur la taille connue du dictionnaire livré. Sert de
            // dénominateur aux paliers de progression : une valeur trop basse
            // ferait afficher des pourcentages supérieurs à 100 %.
            37734
        }
    }
    
    // Adapter pour ViewPager2 avec swipe cyclique
    private class SettingsPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
        companion object {
            const val REAL_COUNT = 4 // Nombre réel d'onglets (jeux regroupés)
            const val VIRTUAL_COUNT = Int.MAX_VALUE // Nombre virtuel pour simuler l'infini
            const val START_POSITION = VIRTUAL_COUNT / 2 // Position de départ au milieu
        }

        override fun getItemCount(): Int = VIRTUAL_COUNT

        override fun createFragment(position: Int): Fragment {
            // Utiliser le modulo pour revenir aux vraies pages
            val realPosition = position % REAL_COUNT
            return when (realPosition) {
                0 -> OnboardingFragment()
                1 -> GamesFragment()
                2 -> DictionaryFragment()
                3 -> StatsFragment()
                else -> OnboardingFragment()
            }
        }
    }
    
    // Fragment pour le démarrage / onboarding
    class OnboardingFragment : Fragment() {
        private var rootView: ScrollView? = null

        // Observe les réglages système du clavier au lieu de les sonder
        // toutes les 2 secondes : réaction immédiate quand l'utilisateur
        // active ou sélectionne le clavier (notamment pendant que le
        // sélecteur système est affiché par-dessus l'activité, qui reste
        // resumed), et plus de Handler périodique qui tourne à vide.
        private val settingsObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                val activity = activity as? SettingsActivity ?: return
                val wasEnabled = lastKnownEnabled
                val wasSelected = lastKnownSelected
                val changed = shouldRefresh(
                    activity.isKeyboardEnabled(),
                    activity.isKeyboardSelected(),
                    activity.isSpellCheckerSelected()
                )
                if (changed) {
                    refreshContent()
                    chainNextStep(wasEnabled, wasSelected)
                    confirmerCorrecteurSiActive()
                }
            }
        }

        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            rootView = ScrollView(activity).apply {
                isFillViewport = true
                isVerticalScrollBarEnabled = true
            }
            refreshContent()
            return rootView!!
        }
        
        override fun onResume() {
            super.onResume()
            // Rafraîchir pour rattraper les changements survenus pendant que
            // le fragment était masqué (ex. activation dans les réglages
            // système), puis observer les réglages en continu
            val wasEnabled = lastKnownEnabled
            val wasSelected = lastKnownSelected
            refreshContent()
            chainNextStep(wasEnabled, wasSelected)
            confirmerCorrecteurSiActive()

            val resolver = requireContext().contentResolver
            resolver.registerContentObserver(
                Settings.Secure.getUriFor(Settings.Secure.DEFAULT_INPUT_METHOD), false, settingsObserver)
            resolver.registerContentObserver(
                Settings.Secure.getUriFor(Settings.Secure.ENABLED_INPUT_METHODS), false, settingsObserver)
            resolver.registerContentObserver(
                Settings.Secure.getUriFor("selected_spell_checker"), false, settingsObserver)
            resolver.registerContentObserver(
                Settings.Secure.getUriFor("spell_checker_enabled"), false, settingsObserver)
        }

        override fun onPause() {
            super.onPause()
            requireContext().contentResolver.unregisterContentObserver(settingsObserver)
        }

        private var lastKnownEnabled = false
        private var lastKnownSelected = false
        private var lastKnownSpellCheckerOn = false

        // État du correcteur au dernier passage, null avant le premier : sans
        // cela, ouvrir l'application avec un correcteur déjà actif afficherait
        // la confirmation à chaque fois.
        private var correcteurConnu: Boolean? = null

        /**
         * Dit « c'est bon » quand le correcteur vient de passer actif, en
         * général au retour de l'écran système où l'utilisateur l'a choisi.
         * Sans ce mot, il revient sans savoir si sa manipulation a marché.
         */
        private fun confirmerCorrecteurSiActive() {
            val avant = correcteurConnu
            correcteurConnu = lastKnownSpellCheckerOn
            if (avant == false && lastKnownSpellCheckerOn) {
                Toast.makeText(requireContext(),
                    getString(R.string.sa_correcteur_active_vos_mots_luxembourgeois),
                    Toast.LENGTH_LONG).show()
            }
        }

        private fun shouldRefresh(currentEnabled: Boolean, currentSelected: Boolean, currentSpellCheckerOn: Boolean): Boolean {
            val hasChanged = currentEnabled != lastKnownEnabled || currentSelected != lastKnownSelected || currentSpellCheckerOn != lastKnownSpellCheckerOn
            lastKnownEnabled = currentEnabled
            lastKnownSelected = currentSelected
            lastKnownSpellCheckerOn = currentSpellCheckerOn
            return hasChanged
        }

        private fun refreshContent() {
            val activity = requireActivity() as SettingsActivity
            lastKnownEnabled = activity.isKeyboardEnabled()
            lastKnownSelected = activity.isKeyboardSelected()
            lastKnownSpellCheckerOn = activity.isSpellCheckerSelected()
            rootView?.removeAllViews()
            rootView?.addView(activity.createOnboardingContent())
            // Configuration aboutie : poser le jalon (idempotent).
            if (lastKnownEnabled && lastKnownSelected) activity.onOnboardingCompleted()
            Log.d("SettingsActivity", "🔄 Contenu de l'onboarding rafraîchi (enabled=$lastKnownEnabled, selected=$lastKnownSelected, spellChecker=$lastKnownSpellCheckerOn)")
        }

        // Enchaîne automatiquement l'étape suivante quand une action système
        // vient d'aboutir, pour économiser des taps de navigation : clavier
        // sélectionné → focus sur le champ de test (le clavier Kréyòl
        // apparaît aussitôt) ; clavier activé (retour des réglages système)
        // → ouverture directe du sélecteur. À appeler après refreshContent(),
        // qui met à jour lastKnownEnabled/lastKnownSelected. Le délai initial
        // laisse l'utilisateur voir l'étape passer au vert avant la suite.
        private fun chainNextStep(wasEnabled: Boolean, wasSelected: Boolean) {
            when {
                !wasSelected && lastKnownSelected -> rootView?.postDelayed({
                    runWhenWindowFocused { focusTestField() }
                }, 400)
                !wasEnabled && lastKnownEnabled -> rootView?.postDelayed({
                    runWhenWindowFocused {
                        (activity as? SettingsActivity)?.openInputMethodPicker()
                    }
                }, 400)
            }
        }

        // showInputMethodPicker() et showSoftInput() sont ignorés par le
        // système tant que la fenêtre n'a pas repris le focus après le retour
        // des réglages (InputMethodManagerService rejette les clients non
        // courants, vu dans logcat : « Ignoring showInputMethodPickerFromClient »).
        // On attend donc le focus fenêtre, plus une courte marge pour que le
        // système réenregistre l'activité comme client de saisie courant.
        private fun runWhenWindowFocused(attemptsLeft: Int = 10, action: () -> Unit) {
            if (!isAdded) return
            if (requireActivity().hasWindowFocus()) {
                rootView?.postDelayed({ if (isAdded) action() }, 150)
            } else if (attemptsLeft > 0) {
                rootView?.postDelayed({ runWhenWindowFocused(attemptsLeft - 1, action) }, 200)
            }
        }

        private fun focusTestField() {
            if ((activity as? SettingsActivity)?.pochetteAccueilOuverte == true) return
            val field = rootView?.findViewWithTag<EditText>("onboarding_test_field") ?: return
            field.requestFocus()
            val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(field, InputMethodManager.SHOW_IMPLICIT)
        }
    }
    
    // Fragment pour l'à propos
    class AboutFragment : Fragment() {
        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            val scrollView = ScrollView(activity)
            scrollView.addView(activity.createAboutContent())
            return scrollView
        }
    }

    // Fragment pour le guide de l'utilisateur
    class GuideFragment : Fragment() {
        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            val scrollView = ScrollView(activity)
            scrollView.addView(activity.createGuideContent())
            return scrollView
        }
    }

    // Fragment pour les statistiques
    /**
     * « Mäi Lëtzebuergesch » : la carte du voyage, pleine page.
     *
     * Une bande du niveau la surmontait depuis la 76.1.0. Elle est partie
     * (propriétaire, 2026-12-28) : ses chiffres se lisent toujours d'une
     * touche, par le bouton posé à côté des étoiles ([ChiffresFragment]).
     */
    class StatsFragment : Fragment() {
        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val hote = FrameLayout(requireContext()).apply {
                id = View.generateViewId()
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
            }
            // Le voyage est un fragment, comme dans le hub : il garde son
            // état (le niveau choisi) à travers une rotation.
            if (childFragmentManager.findFragmentById(hote.id) == null) {
                childFragmentManager.beginTransaction()
                    .replace(hote.id, com.example.kreyolkeyboard.chemin.CheminFragment())
                    .commit()
            }
            return hote
        }
    }

    /**
     * La page des chiffres, derrière le bouton posé sur la carte : tout ce que
     * l'onglet montrait avant la 76.1.0, à l'aperçu du voyage près.
     */
    class ChiffresFragment : Fragment() {
        private var scrollView: ScrollView? = null

        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            val swipeRefreshLayout = androidx.swiperefreshlayout.widget.SwipeRefreshLayout(activity).apply {
                setColorSchemeColors(
                    Color.parseColor("#0080FF"),
                    Color.parseColor("#4CAF50"),
                    Color.parseColor("#FF9800")
                )
                setProgressBackgroundColorSchemeColor(Color.WHITE)
                setOnRefreshListener {
                    val vue = this@ChiffresFragment.scrollView
                    isRefreshing = false
                    vue?.removeAllViews()
                    vue?.addView(activity.createStatsContent())
                }
            }
            val scrollView = ScrollView(activity).apply {
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
                isFillViewport = true
            }
            this.scrollView = scrollView
            scrollView.addView(activity.createStatsContent())
            swipeRefreshLayout.addView(scrollView)
            return swipeRefreshLayout
        }

        override fun onDestroyView() {
            super.onDestroyView()
            scrollView = null
        }
    }
    
    /**
     * Astuce de la semaine : l'index suit le numéro de semaine plutôt qu'un
     * tirage aléatoire seedé sur la date (comme [getWordOfTheDay]), pour que la
     * liste soit parcourue en entier et que deux semaines de suite ne retombent
     * jamais sur la même astuce. Le décalage de fuseau est ajouté pour que le
     * changement se fasse à minuit local et non à minuit UTC.
     *
     * Le +3 cale la bascule sur le lundi : le jour 0 de l'ère Unix étant un
     * jeudi, sans lui l'astuce changerait en plein milieu de semaine.
     */
    private fun getTipOfTheWeek(): String {
        val calendar = Calendar.getInstance()
        val localMillis = calendar.timeInMillis +
                calendar.get(Calendar.ZONE_OFFSET) + calendar.get(Calendar.DST_OFFSET)
        val dayIndex = TimeUnit.MILLISECONDS.toDays(localMillis)
        val weekIndex = (dayIndex + 3) / 7
        val astuces = resources.getStringArray(R.array.astuces_semaine)
        return astuces[(weekIndex % astuces.size).toInt()]
    }

    /**
     * Tire un mot du jour que l'application peut proposer — glose instructive,
     * et pas une forme mise à l'écart — en gardant le tirage déterministe pour
     * la journée.
     *
     * On ne filtre pas la liste avant de tirer : la construire coûterait un
     * parcours de 38 000 formes à chaque ouverture de l'onglet, pour une chance
     * sur deux de tomber juste du premier coup. Quelques essais successifs sur
     * le même générateur suffisent dans l'immense majorité des cas.
     *
     * Deux garde-fous, parce qu'un mot du jour sans glose ne se signale par
     * rien — la ligne de traduction passe en `GONE` et l'écran a l'air normal,
     * seulement moins utile :
     *
     * - le critère est [TranslationDictionary.estProposable] et non la simple
     *   présence d'une glose. Le luxembourgeois a emprunté assez de mots au
     *   français pour que 1 278 formes se glosent par elles-mêmes
     *   (« Accident » → accident) : la traduction est là, elle n'apprend rien,
     *   et [MotsEcartes] retire au passage le vocabulaire confessionnel que le
     *   corpus de dépêches charrie ;
     * - si les vingt tirages échouent — table absente, ou malchance — on
     *   parcourt la liste au lieu de rendre le dernier tirage tel quel. Le
     *   parcours part de l'index tiré et reste donc déterministe : le mot du
     *   jour ne change pas d'un affichage à l'autre dans la journée.
     */
    private fun tirerMotTraduisible(mots: List<String>, random: Random): String {
        var index = random.nextInt(mots.size)
        repeat(20) {
            if (TranslationDictionary.estProposable(this, mots[index])) {
                return mots[index]
            }
            index = random.nextInt(mots.size)
        }
        for (decalage in mots.indices) {
            val candidat = mots[(index + decalage) % mots.size]
            if (TranslationDictionary.estProposable(this, candidat)) return candidat
        }
        // Aucune glose nulle part : l'actif manque. Un mot sans traduction vaut
        // mieux qu'un écran vide.
        return mots[index]
    }

    /**
     * Le mot du jour, et le nombre de fois qu'il a déjà été écrit.
     *
     * Le tirage lui-même est dans [MotDuJour] : un mot courant que
     * l'utilisateur n'a pas encore écrit, figé pour la journée. Ne restent ici
     * que les lectures de fichiers et le repli sur l'ancien tirage, uniforme
     * sur tout le dictionnaire, pour le jour où les neuf mille premières
     * formes seront toutes écrites.
     */
    internal fun getWordOfTheDay(): Pair<String, Int> {
        return try {
            val usageFile = File(filesDir, "luxemburgish_dict_with_usage.json")
            val usage = if (usageFile.exists()) JSONObject(usageFile.readText()) else null
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            // Remplit formesCanoniques et formesEnTete : le mot du jour se tire
            // sur les rangs, que seul le dictionnaire livré porte.
            getTotalDictionaryWords()
            val mot = MotDuJour.duJour(this, date, formesEnTete, motsEcrits(usage)) {
                TranslationDictionary.estProposable(this, it)
            } ?: repliMotDuJour(usage, date) ?: return Pair("Moien", 0)
            Pair(mot, compteurUsage(usage, mot))
        } catch (e: Exception) {
            Log.e("SettingsActivity", "Erreur mot du jour: ${e.message}")
            Pair("Moien", 0)
        }
    }

    /**
     * Les formes déjà écrites au clavier, en minuscules comme les clés du
     * fichier d'usage. Le critère est celui de [loadVocabularyStats] : un
     * compteur d'emploi non nul. La présence de la clé ne dit rien, le fichier
     * naissant d'une copie du dictionnaire entier.
     */
    private fun motsEcrits(usage: JSONObject?): Set<String> {
        if (usage == null) return emptySet()
        val ecrits = HashSet<String>()
        usage.keys().forEach { mot -> if (compteurUsage(usage, mot) > 0) ecrits.add(mot.lowercase()) }
        return ecrits
    }

    /**
     * Le compteur d'emploi de [mot], dans les deux formats que le fichier
     * porte : l'objet `{"frequency", "user_count"}` qu'écrit
     * `CreoleDictionaryWithUsage`, et l'entier nu des toutes premières
     * versions. `optInt()` seul ne lisait que le second, si bien qu'un mot
     * employé cent fois s'annonçait quand même « nouveau mot à découvrir ».
     */
    private fun compteurUsage(usage: JSONObject?, mot: String): Int {
        if (usage == null) return 0
        return when (val brut = usage.opt(mot) ?: usage.opt(mot.lowercase())) {
            is Int -> brut
            is JSONObject -> brut.optInt("user_count", 0)
            else -> 0
        }
    }

    /**
     * L'ancien tirage, uniforme sur tout le dictionnaire. Il ne sert plus que
     * si [MotDuJour] ne trouve rien : les neuf mille premières formes toutes
     * écrites, ou un dictionnaire illisible.
     */
    private fun repliMotDuJour(usage: JSONObject?, date: String): String? {
        val mots = usage?.keys()?.asSequence()?.toList()?.takeIf { it.isNotEmpty() }
            ?: formesCanoniques.values.toList().takeIf { it.isNotEmpty() }
            ?: return null
        return tirerMotTraduisible(mots, Random(date.hashCode().toLong()))
    }
    
    /**
     * 🎨 Transformateur personnalisé pour effet Tinder Swipe
     * 
     * Caractéristiques :
     * - Rotation de -15° à +15° selon la direction du swipe
     * - Translation verticale : la carte se soulève légèrement
     * - Scale : la carte rétrécit un peu en s'éloignant
     * - Fade out progressif
     * - Élévation : la page courante est au-dessus
     */
    private class TinderSwipeTransformer : ViewPager2.PageTransformer {
        override fun transformPage(page: View, position: Float) {
            page.apply {
                when {
                    position < -1 -> { // [-Infinity,-1)
                        // Page complètement à gauche, hors écran
                        alpha = 0f
                        translationX = 0f
                        translationY = 0f
                        rotation = 0f
                        scaleX = 1f
                        scaleY = 1f
                    }
                    position <= 1 -> { // [-1,1]
                        // Page visible ou en transition
                        
                        // 🎯 Effet Tinder : rotation + translation + scale
                        val absPosition = Math.abs(position)
                        
                        // Rotation de -15° à +15° selon la direction du swipe
                        rotation = -15f * position
                        
                        // Translation verticale : la carte se soulève légèrement
                        translationY = -Math.abs(position) * 50f
                        
                        // Translation horizontale pour accentuer le mouvement
                        translationX = position * width * 0.3f
                        
                        // Scale : la carte rétrécit un peu en s'éloignant
                        val scale = 1f - absPosition * 0.2f
                        scaleX = scale
                        scaleY = scale
                        
                        // Alpha : fade out progressif
                        alpha = 1f - absPosition * 0.5f
                        
                        // Élévation : la page courante est au-dessus
                        elevation = (1f - absPosition) * 10f
                    }
                    else -> { // (1,+Infinity]
                        // Page complètement à droite, hors écran
                        alpha = 0f
                        translationX = 0f
                        translationY = 0f
                        rotation = 0f
                        scaleX = 1f
                        scaleY = 1f
                    }
                }
            }
        }
    }
    
    // Fragment pour les mots mêlés
    class WordSearchFragment : Fragment() {
        
        /**
         * Ce qui doit survivre à une rotation : la grille, ses mots trouvés et
         * le score. Même raison que pour Kräizwuert, voir
         * [CrosswordFragment.Partie].
         */
        class Partie : androidx.lifecycle.ViewModel() {
            var puzzle: WordSearchPuzzle? = null
            var difficulte = CrosswordDifficulty.NORMALE
            /** Les rangs des mots trouvés, dans l'ordre : le dernier colore les cases partagées (70.8.0). */
            val ordre = mutableListOf<Int>()
            var startTime: Long = 0
            var wordsFound = 0
            var score = 0
            val gagnes = mutableListOf<String>()
            val neuves = mutableSetOf<String>()
            /** Les indices qui restent pour la grille, et les rangs des mots qu'ils ont montrés (70.9.0). */
            var indicesRestants = INDICES
            val indices = mutableSetOf<Int>()
            /** Les tracés de la grille (au moins deux cases) et ceux qui ont donné un mot, pour le bilan (70.10.0). */
            var traces = 0
            var tracesJustes = 0
            /** Les points de la grille en cours ; [score] les cumule d'une grille à l'autre. */
            var pointsGrille = 0
            /** Ce que la partie finie a versé dans la jauge des cartes rares. */
            var gain: JaugeRare.Gain? = null
        }

        companion object {
            /** Les indices d'une grille : la première lettre de deux mots. */
            const val INDICES = 2

            /** L'espace entre deux cases, en dp. */
            private const val ESPACE = 4f
        }

        private val memoire by lazy {
            androidx.lifecycle.ViewModelProvider(this)[Partie::class.java]
        }

        private var currentPuzzle: WordSearchPuzzle?
            get() = memoire.puzzle
            set(valeur) { memoire.puzzle = valeur }
        private var startTime: Long
            get() = memoire.startTime
            set(valeur) { memoire.startTime = valeur }
        private var wordsFound: Int
            get() = memoire.wordsFound
            set(valeur) { memoire.wordsFound = valeur }
        private lateinit var gridView: GridView

        /** Le cadre de la grille, et la place qu'il a : le nombre de cases suit le niveau (81.1.0). */
        private lateinit var cadreGrille: android.widget.FrameLayout
        private lateinit var ligneDifficulte: LinearLayout
        private var largeurDispo = 0
        private var hauteurDispo = Int.MAX_VALUE

        /** La gélule du tracé, par-dessus la grille (70.8.0). */
        private lateinit var gelule: com.example.kreyolkeyboard.wordsearch.Gelule
        private lateinit var wordsListContainer: LinearLayout
        private lateinit var tvTheme: TextView
        private lateinit var tvScore: TextView
        private lateinit var barreMots: ProgressBar
        private lateinit var boutonCarnet: TextView
        private lateinit var btnIndice: TextView
        private lateinit var jaugeRare: JaugeEnJeu
        private var pastilleBonus: View? = null

        /** Le hasard du bonus surprise ; les captures le remplacent par un tirage écrit d'avance. */
        internal var hasard: kotlin.random.Random = kotlin.random.Random.Default

        /** Les formes gagnées dans la grille en cours, dans l'ordre du tracé. */
        private val gagnes get() = memoire.gagnes

        /** Celles que le carnet n'avait jamais vues. */
        private val neuves get() = memoire.neuves

        /** La pochette de fin de grille, posée au-dessus de tout. */
        private var pochette: View? = null
        
        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            
            val dp = { v: Float -> TableDeJeu.dp(activity, v) }
            // Le violet de Wuertsich porte du texte : 6,30:1 sous du blanc.
            val violet = Color.parseColor("#9C27B0")

            // La table de jeu commune (70.2.0) : le papier, la grille sur
            // son tapis violet, les mots à trouver en carte blanche.
            return ScrollView(activity).apply {
                setBackgroundColor(Color.parseColor(TableDeJeu.PAPIER))
                isFillViewport = true

                val mainLayout = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(16f), dp(4f), dp(16f), dp(16f))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )

                    // L'en-tête commun. L'entrée du carnet y reste visible
                    // même quand rien n'a été gagné : un joueur qui revient
                    // doit retrouver sa collection sans finir une grille.
                    boutonCarnet = Pochette.bouton(this@WordSearchFragment, violet, petit = true)
                    val enTete = TableDeJeu.enTete(
                        activity, "🎲 Wuertsich", violet, boutonCarnet,
                        regles = { TableDeJeu.montrerRegles(activity, texteDesRegles()) },
                        nouvelle = { generateNewPuzzle() },
                        retour = retourAuHub(this@WordSearchFragment)
                    )
                    jaugeRare = JaugeEnJeu(this@WordSearchFragment, enTete)
                    addView(enTete)

                    ligneDifficulte = BarreDeNiveaux.creer(activity) { niveau ->
                        memoire.difficulte = niveau
                        generateNewPuzzle()
                    }
                    addView(ligneDifficulte)

                    // Les mots trouvés à gauche, le score à droite, la barre entre les deux.
                    tvTheme = TextView(activity).apply {
                        textSize = 13f
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                        maxLines = 1
                    }
                    barreMots = TableDeJeu.barre(activity, violet)
                    tvScore = TextView(activity).apply {
                        text = "⭐ 0"
                        textSize = 14f
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                        setTypeface(null, Typeface.BOLD)
                        maxLines = 1
                    }
                    val progression = TableDeJeu.ligneProgression(activity, tvTheme, barreMots, tvScore)
                    addView(progression)

                    // Les chances du bonus surprise, toujours à l'écran
                    // (GAMIFICATION-CARNET.md §10), en une puce.
                    val chances = TableDeJeu.puceChance(
                        activity,
                        getString(
                            R.string.bonus_chances_nombres,
                            BonusSurprise.Lot.BRILLANT.surN,
                            BonusSurprise.casesDoubleSansCarte,
                            BonusSurprise.TIRAGES
                        )
                    )
                    addView(chances)

                    // La grille sur son tapis.
                    val deuxColonnes = DeuxColonnes.actives(activity)
                    val tapis = LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER_HORIZONTAL
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(12f) }
                        TableDeJeu.poserTapis(this, violet)
                    }
                    gridView = GridView(activity).apply {
                        // La largeur utile : l'écran moins les marges du
                        // papier et du tapis.
                        val screenWidth = LargeurLecture.largeurEcran(activity)
                        largeurDispo = ((screenWidth - 2 * dp(16f) - 2 * dp(12f)) *
                            (if (deuxColonnes) DeuxColonnes.PART_GRILLE else 1f)).toInt()
                        val espace = dp(ESPACE)
                        // Sur tablette, la largeur seule donnait des cases de
                        // trois centimètres et une grille plus haute que
                        // l'écran : la hauteur borne aussi. Un téléphone
                        // couché avait le même défaut, en pire : une seule
                        // rangée visible. Debout, il garde sa grille.
                        val configuration = resources.configuration
                        if (configuration.smallestScreenWidthDp >= 600 ||
                            configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE) {
                            hauteurDispo = (resources.displayMetrics.heightPixels *
                                (if (deuxColonnes) DeuxColonnes.PART_HAUTEUR else 0.5f)).toInt()
                        }
                        setPadding(0, 0, 0, 0)
                        stretchMode = GridView.STRETCH_COLUMN_WIDTH
                        verticalSpacing = espace
                        horizontalSpacing = espace
                        // Pas de reflet de sélection : la case se colore elle-même.
                        selector = android.graphics.drawable.ColorDrawable(Color.TRANSPARENT)

                        // Les touches se gèrent au niveau de la grille pour
                        // permettre le glissement d'une case à l'autre.
                        setOnTouchListener { view, event ->
                            // Demander au parent de ne pas intercepter les événements
                            parent?.requestDisallowInterceptTouchEvent(true)

                            // Calculer quelle cellule est touchée
                            val position = pointToPosition(event.x.toInt(), event.y.toInt())

                            if (position != android.widget.AdapterView.INVALID_POSITION) {
                                val adapter = adapter as? WordSearchGridAdapter
                                adapter?.handleTouchEvent(position, event, view)
                            }

                            // Réactiver l'interception après ACTION_UP ou ACTION_CANCEL
                            if (event.action == android.view.MotionEvent.ACTION_UP ||
                                event.action == android.view.MotionEvent.ACTION_CANCEL) {
                                parent?.requestDisallowInterceptTouchEvent(false)
                            }

                            true // Consommer l'événement
                        }
                    }
                    // La gélule se pose par-dessus la grille, à sa taille.
                    cadreGrille = android.widget.FrameLayout(activity).apply {
                        clipChildren = false
                    }
                    gelule = com.example.kreyolkeyboard.wordsearch.Gelule(activity, gridView)
                    cadreGrille.addView(gridView, android.widget.FrameLayout.LayoutParams(
                        android.widget.FrameLayout.LayoutParams.MATCH_PARENT, android.widget.FrameLayout.LayoutParams.MATCH_PARENT
                    ))
                    cadreGrille.addView(gelule, android.widget.FrameLayout.LayoutParams(
                        android.widget.FrameLayout.LayoutParams.MATCH_PARENT, android.widget.FrameLayout.LayoutParams.MATCH_PARENT
                    ))
                    tapis.addView(cadreGrille)
                    dimensionner(WordSearchDifficulty.values()[memoire.difficulte.ordinal].cote)
                    addView(tapis)

                    // Les mots à trouver, avec leur traduction, en carte blanche.
                    wordsListContainer = LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(dp(8f), dp(4f), dp(8f), dp(4f))
                    }
                    addView(LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        setPadding(dp(8f), dp(10f), dp(8f), dp(6f))
                        TableDeJeu.carte(this)
                        // Le titre de la liste, et l'indice à sa droite (70.9.0).
                        btnIndice = TextView(activity).apply {
                            textSize = 14f
                            setTypeface(null, Typeface.BOLD)
                            gravity = Gravity.CENTER
                            minHeight = dp(40f)
                            setPadding(dp(14f), dp(4f), dp(14f), dp(4f))
                            isClickable = true
                            isFocusable = true
                            setOnClickListener { prendreIndice() }
                        }
                        addView(LinearLayout(activity).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                            addView(TextView(activity).apply {
                                text = getString(R.string.sa_mots_trouver)
                                textSize = 14f
                                setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                                setTypeface(null, Typeface.BOLD)
                                setPadding(dp(8f), 0, dp(8f), dp(2f))
                            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                            addView(btnIndice)
                        })
                        addView(wordsListContainer)
                    })

                    if (deuxColonnes) {
                        DeuxColonnes.repartir(
                            this,
                            enHaut = listOf(enTete, ligneDifficulte, progression, chances),
                            aGauche = listOf(tapis)
                        )
                    }
                }
                
                addView(mainLayout)
                
                // Générer la première grille après que la vue soit créée
                post {
                    // Le post() s'exécute au prochain passage de la boucle de messages :
                    // si l'utilisateur a déjà changé d'onglet entre-temps, le fragment
                    // n'est plus attaché et requireActivity()/requireContext() planterait.
                    if (isAdded) {
                        val enCours = currentPuzzle
                        if (enCours == null) {
                            generateNewPuzzle()
                        } else {
                            // Après une rotation : la même grille, ses mots
                            // trouvés, le même score.
                            displayPuzzle(enCours)
                            if (wordsFound < enCours.words.size) jaugeRare.reprendre(pointsPromis())
                            Pochette.rafraichir(boutonCarnet, activity)
                            updateScore(0)
                        }
                    }
                }
            }
        }

        /** La grille et sa gélule à la taille de [n] cases de côté, dans la place qu'elles ont. */
        private fun dimensionner(n: Int) {
            val espace = TableDeJeu.dp(cadreGrille.context, ESPACE)
            val case = minOf((largeurDispo - espace * (n - 1)) / n, hauteurDispo / n)
            val cote = case * n + espace * (n - 1)
            cadreGrille.layoutParams = LinearLayout.LayoutParams(cote, cote)
            for (vue in listOf(gridView, gelule)) vue.layoutParams = android.widget.FrameLayout.LayoutParams(cote, cote)
        }

        private fun generateNewPuzzle() {
            try {
                val activity = requireActivity() as SettingsActivity

                // Une nouvelle grille, à la taille et aux mots du niveau.
                memoire.ordre.clear()
                memoire.indices.clear()
                memoire.indicesRestants = INDICES
                memoire.traces = 0
                memoire.tracesJustes = 0
                memoire.pointsGrille = 0
                currentPuzzle = WordSearchGenerator.generatePuzzle(
                    context = activity,
                    theme = "lux", // Thème unique
                    difficulty = WordSearchDifficulty.values()[memoire.difficulte.ordinal]
                )

                // Afficher la grille
                displayPuzzle(currentPuzzle!!)

                // Réinitialiser
                startTime = System.currentTimeMillis()
                wordsFound = 0
                gagnes.clear()
                neuves.clear()
                memoire.gain = null
                jaugeRare.nouvelle()
                enleverPochette()
                Pochette.rafraichir(boutonCarnet, activity)
                updateScore(0)

                Log.d("WordSearchFragment", "Nouvelle grille générée: ${currentPuzzle?.words?.size} mots")

            } catch (e: Exception) {
                Log.e("WordSearchFragment", "Erreur génération: ${e.message}", e)
                // context (nullable) au lieu de requireContext() : si le fragment vient
                // justement d'être détaché, ce bloc catch ne doit pas planter à son tour.
                context?.let { Toast.makeText(it, getString(R.string.sa_erreur_lors_de_la_generation), Toast.LENGTH_SHORT).show() }
            }
        }
        
        private fun displayPuzzle(puzzle: WordSearchPuzzle) {
            val activity = requireActivity() as SettingsActivity
            
            // Configurer l'adaptateur de la grille
            val adapter = WordSearchGridAdapter(activity, puzzle) { position -> teinte(position) }
            adapter.gelule = gelule
            adapter.anime = !Pochette.animationsReduites(activity)
            gelule.effacer()
            BarreDeNiveaux.marquer(ligneDifficulte, memoire.difficulte, Color.parseColor("#9C27B0"), prefixe = null)
            dimensionner(puzzle.gridSize)
            adapter.setOnWordFoundListener { word ->
                onWordFound(word)
            }
            adapter.surTrace = { juste ->
                memoire.traces++
                if (juste) memoire.tracesJustes++
            }
            majIndices()
            gridView.adapter = adapter
            gridView.numColumns = puzzle.gridSize
            
            // Afficher la liste des mots
            displayWordsList(puzzle.words)
        }
        
        /**
         * Le rang du mot trouvé qui colore la case [position] : le dernier
         * trouvé, quand deux mots se croisent.
         */
        private fun teinte(position: Int): Int? {
            val grille = currentPuzzle ?: return null
            return memoire.ordre.lastOrNull { grille.words.getOrNull(it)?.cases(grille.gridSize)?.contains(position) == true }
        }

        private fun displayWordsList(words: List<WordSearchWord>) {
            wordsListContainer.removeAllViews()
            val activity = requireActivity() as SettingsActivity
            // La progression : les mots trouvés sur les mots de la grille.
            val trouves = words.count { it.isFound }
            tvTheme.text = "$trouves / ${words.size}"
            barreMots.max = words.size.coerceAtLeast(1)
            barreMots.progress = trouves
            
            // Les mots à trouver en puces (70.8.0) : blanches et cernées
            // tant qu'on cherche, puis de la couleur du mot dans la grille,
            // barrées, encre foncée de la même famille. La liste se lit comme
            // un tableau de chasse.
            val d = { v: Float -> TableDeJeu.dp(activity, v) }
            words.forEachIndexed { rang, word ->
                val glose = TranslationDictionary.traduire(activity, word.canonical)
                val indique = !word.isFound && rang in memoire.indices
                val ligne = SpannableStringBuilder(if (word.isFound) "✓ " else if (indique) "💡 " else "").append(word.word.uppercase())
                val finMot = ligne.length
                if (word.isFound) ligne.setSpan(StrikethroughSpan(), ligne.length - word.word.length, finMot, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                ligne.setSpan(StyleSpan(Typeface.BOLD), 0, finMot, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                if (glose != null) {
                    val debut = ligne.length
                    ligne.append("  ").append(glose)
                    if (!word.isFound) ligne.setSpan(
                        ForegroundColorSpan(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE)),
                        debut, ligne.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    ligne.setSpan(RelativeSizeSpan(0.85f), debut, ligne.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                val wordView = TextView(activity).apply {
                    text = ligne
                    textSize = 14f
                    setPadding(d(12f), d(6f), d(12f), d(7f))
                    background = android.graphics.drawable.GradientDrawable().apply {
                        cornerRadius = d(16f).toFloat()
                        if (word.isFound) {
                            setColor(com.example.kreyolkeyboard.wordsearch.CouleursDesMots.fond(rang))
                        } else if (indique) {
                            // Le mot de l'indice : cerné du même orange que sa première lettre.
                            setColor(Color.parseColor("#FFF3E0"))
                            setStroke(d(2f), Color.parseColor("#FB8C00"))
                        } else {
                            setColor(Color.WHITE)
                            setStroke(d(1.5f), Color.parseColor(TableDeJeu.BORD_BLANC))
                        }
                    }
                    setTextColor(
                        if (word.isFound) com.example.kreyolkeyboard.wordsearch.CouleursDesMots.encre(rang)
                        else Color.parseColor(TableDeJeu.ENCRE)
                    )
                    contentDescription = listOfNotNull(
                        word.word, glose, if (word.isFound) getString(R.string.wuertsich_trouve) else null
                    ).joinToString(", ")
                }
                wordsListContainer.addView(wordView, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = d(3f); bottomMargin = d(3f) })
            }
        }
        
        private fun onWordFound(word: String) {
            wordsFound++
            
            // Mettre à jour la liste
            val trouve = currentPuzzle?.words?.find { it.word.equals(word, ignoreCase = true) }
            trouve?.isFound = true
            // Le mot prend sa couleur dans la grille (70.8.0).
            currentPuzzle?.words?.indexOf(trouve)?.takeIf { it >= 0 && it !in memoire.ordre }?.let { memoire.ordre += it }
            (gridView.adapter as? android.widget.BaseAdapter)?.notifyDataSetChanged()
            displayWordsList(currentPuzzle?.words ?: emptyList())

            encarter(trouve?.canonical)
            
            // Les points : la moitié pour un mot dont l'indice a montré la
            // première lettre (70.9.0).
            val rang = currentPuzzle?.words?.indexOf(trouve) ?: -1
            val points = word.length * 10 / (if (rang in memoire.indices) 2 else 1)
            updateScore(points)
            val bonus = bonusSurprise(trouve?.canonical, points)
            // La goutte part après l'étiquette et les points, du même mot.
            if (trouve != null) jaugeRare.avancer(pointsPromis(), com.example.kreyolkeyboard.table.Gerbe.ENVOL) { boiteDuMot(trouve) }
            // Un seul son pour le mot, au cran le plus haut (64.0.0) : le
            // bonus est un grand moment. La grille finie vibre en plus, sans
            // son : la pochette qui s'ouvre a les siens.
            val finie = wordsFound == currentPuzzle?.words?.size
            view?.let { v ->
                // Le carillon monte d'un demi-ton à chaque mot de la grille (70.9.0).
                Sensations.jouer(
                    v, if (bonus != null) Sensations.Geste.GRAND_MOMENT else Sensations.Geste.MOT_TROUVE,
                    (wordsFound - 1).toFloat()
                )
                if (finie) Sensations.jouer(v, Sensations.Geste.GRILLE_FINIE, delai = 110L)
            }
            
            // Vérifier si tous les mots sont trouvés
            // Toast.setGravity() est ignoré par le système depuis Android 11 : on utilise
            // un bandeau (vue applicative, pas une fenêtre système) pour l'ancrer en haut
            // et éviter qu'elle ne recouvre le mot qui vient de passer en vert dans la liste.
            majIndices()
            // Le mot et son sens montent de la grille, les points filent au
            // score (70.9.0) ; le bandeau ne reste que pour la grille finie,
            // et quand les animations sont coupées.
            val anime = context?.let { !Pochette.animationsReduites(it) } ?: false
            if (finie || !anime || trouve == null || !celebrer(trouve, rang, points)) {
                val message = if (finie) {
                    getString(R.string.sa_felicitations_tous_les_mots_trouves)
                } else {
                    getString(R.string.sa_mot_trouve_pts, word, points)
                } + (bonus?.let { "\n" + it } ?: "")
                bandeauEnHaut(requireView(), message, longue = finie)
            } else {
                gridView.announceForAccessibility(getString(R.string.sa_mot_trouve_pts, word, points))
            }

            if (wordsFound == currentPuzzle?.words?.size) {
                // Pas d'étoiles dans ce jeu : la grille finie vaut ses points selon le niveau.
                val gagnes = JaugeRare.pointsDeGrille(memoire.difficulte)
                memoire.gain = jaugeRare.finir(List(gagnes) { JaugeRare.DU_NIVEAU }) {
                    context?.let { JaugeRare.ajouter(it, gagnes) }
                }
                ouvrirPochette()
            }
        }

        /** Ce que la partie promet à la jauge des cartes rares, si elle se finit. */
        private fun pointsPromis() = JaugeRare.part(
            JaugeRare.pointsDeGrille(memoire.difficulte), wordsFound, currentPuzzle?.words?.size ?: 0
        )

        /** La boîte d'un mot dans la fenêtre, de sa première à sa dernière case. */
        private fun boiteDuMot(mot: WordSearchWord): android.graphics.RectF? {
            val grille = currentPuzzle ?: return null
            val boite = android.graphics.RectF()
            var vide = true
            for (p in mot.cases(grille.gridSize)) {
                val case = gridView.getChildAt(p - gridView.firstVisiblePosition) ?: return null
                val o = IntArray(2).also { case.getLocationInWindow(it) }
                val r = android.graphics.RectF(o[0].toFloat(), o[1].toFloat(), (o[0] + case.width).toFloat(), (o[1] + case.height).toFloat())
                if (vide) boite.set(r) else boite.union(r)
                vide = false
            }
            return if (vide) null else boite
        }

        /**
         * Le mot trouvé fêté sur la grille (70.9.0) : son étiquette « MOT ·
         * sens » surgit au-dessus de lui dans sa couleur et monte en
         * s'effaçant, et les points s'envolent jusqu'au score. Faux si la
         * grille n'est pas encore posée : le bandeau prend le relais.
         */
        private fun celebrer(mot: WordSearchWord, rang: Int, points: Int): Boolean {
            val ctx = context ?: return false
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return false
            val boite = boiteDuMot(mot) ?: return false
            val encre = com.example.kreyolkeyboard.wordsearch.CouleursDesMots.encre(rang)
            val glose = TranslationDictionary.traduire(ctx, mot.canonical)
            val texte = SpannableStringBuilder(mot.word.uppercase()).apply {
                setSpan(StyleSpan(Typeface.BOLD), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                if (glose != null) {
                    val debut = length
                    append(" · ").append(glose)
                    setSpan(ForegroundColorSpan(Color.parseColor(TableDeJeu.ENCRE)), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
            }
            val d = resources.displayMetrics.density
            com.example.kreyolkeyboard.table.Gerbe.etiquette(hote, boite.centerX(), boite.top - 18 * d, texte, encre, encre)
            // Les points partent de sous le mot, l'étiquette au-dessus : les deux se lisent.
            val sous = android.graphics.RectF(boite.left, boite.bottom + 34 * d, boite.right, boite.bottom + 34 * d)
            com.example.kreyolkeyboard.table.Gerbe.envoler(hote, "+$points", sous, tvScore)
            return true
        }

        /**
         * Un indice (70.9.0) : la première lettre du premier mot qui reste à
         * trouver s'entoure d'orange, sa puce aussi. Il en coûte la moitié
         * des points de ce mot ; sa carte, elle, reste entière.
         */
        private fun prendreIndice() {
            val grille = currentPuzzle ?: return
            if (memoire.indicesRestants <= 0) return
            val rang = grille.words.indices.firstOrNull { !grille.words[it].isFound && it !in memoire.indices } ?: return
            memoire.indices += rang
            memoire.indicesRestants--
            view?.let { Sensations.jouer(it, Sensations.Geste.INDICE) }
            majIndices()
            displayWordsList(grille.words)
            val premiere = grille.words[rang].cases(grille.gridSize).first()
            gridView.announceForAccessibility(getString(
                R.string.wuertsich_indice_annonce, grille.words[rang].word,
                premiere / grille.gridSize + 1, premiere % grille.gridSize + 1
            ))
        }

        /** Les repères des indices sur la grille, et le bouton qui en dit le nombre. */
        private fun majIndices() {
            val grille = currentPuzzle
            gelule.reperes = if (grille == null) emptySet() else memoire.indices
                .filter { grille.words.getOrNull(it)?.isFound == false }
                .map { grille.words[it].cases(grille.gridSize).first() }
                .toSet()
            val reste = grille?.words?.indices?.any { !grille.words[it].isFound && it !in memoire.indices } == true
            val actif = memoire.indicesRestants > 0 && reste
            btnIndice.text = getString(R.string.wuertsich_indice, memoire.indicesRestants)
            btnIndice.isEnabled = actif
            // Orange du jeu (5,11:1 sur blanc) tant qu'il en reste, gris atténué ensuite.
            val couleur = Color.parseColor(if (actif) Encres.ORANGE else TableDeJeu.ENCRE_ATTENUEE)
            btnIndice.setTextColor(couleur)
            btnIndice.background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = TableDeJeu.dp(btnIndice.context, 20f).toFloat()
                setColor(Color.WHITE)
                setStroke(TableDeJeu.dp(btnIndice.context, 1.5f), couleur)
            }
        }

        /**
         * Verse au carnet un mot **trouvé dans la grille**.
         *
         * Le mot était donné d'avance ici : ce qui se gagne n'est pas sa
         * traduction mais sa graphie, repérée lettre à lettre. C'est tout de
         * même une rencontre, et le carnet les garde toutes.
         */
        private fun encarter(forme: String?) {
            val ctx = context ?: return
            if (forme.isNullOrBlank()) return
            if (Carnet.ajouter(ctx, forme, JeuCarte.WUERTSICH)) neuves.add(forme)
            gagnes.add(forme)
            Pochette.rafraichir(boutonCarnet, ctx)
        }

        /** La pochette, une fois la grille complète. */
        private fun ouvrirPochette() {
            val grille = currentPuzzle ?: return
            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.WUERTSICH,
                formes = gagnes.toList(),
                neuves = HashSet(neuves),
                encoreValide = { currentPuzzle === grille },
                surVue = { pochette = it },
                surFin = { if (isAdded && currentPuzzle === grille) montrerLeBilan() }
            )
        }

        /**
         * Le bilan d'une grille finie (70.10.0), après la pochette : les
         * points de la grille au compteur, une pluie de confettis, trois cases
         * (précision des tracés, indices pris, mots trouvés) et les mots avec
         * leur sens. Ni chronomètre ni série de jours.
         */
        private fun montrerLeBilan() {
            val ctx = context ?: return
            val grille = currentPuzzle ?: return
            jaugeRare.relacher()
            val total = grille.words.size
            // Les tracés comptés par la grille ; un mot donné autrement (une
            // reprise après rotation) compte comme un tracé juste.
            val traces = maxOf(memoire.traces, memoire.tracesJustes, wordsFound)
            val justes = maxOf(memoire.tracesJustes, wordsFound)
            val precision = if (traces > 0) justes.toDouble() / traces else 1.0
            val pourcent = java.text.NumberFormat.getPercentInstance(resources.configuration.locales[0]).format(precision)
            BilanPartie.montrer(
                context = ctx,
                titre = getString(R.string.sa_bravo),
                message = getString(R.string.sa_felicitations_tous_les_mots_trouves),
                score = memoire.pointsGrille,
                sur = null,
                mots = gagnes.map { BilanPartie.Mot(it, TranslationDictionary.traduire(ctx, it)) },
                cases = listOf(
                    BilanPartie.Case(pourcent, getString(R.string.bilan_precision)),
                    BilanPartie.Case((INDICES - memoire.indicesRestants).toString(), getString(R.string.bilan_indices)),
                    BilanPartie.Case("$wordsFound / $total", getString(R.string.bilan_mots))
                ),
                confettis = true,
                gain = memoire.gain,
                gainNiveau = getString(memoire.difficulte.label),
                rejouer = { generateNewPuzzle() }
            )
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }

        /**
         * Le tirage du bonus surprise d'un mot trouvé : un brillant sur sa
         * carte, ou ses points doublés. Rend la ligne qui le dit, ou `null`.
         * Pas de carte en plus : la grille donne déjà tous ses mots.
         */
        private fun bonusSurprise(forme: String?, points: Int): String? {
            val ctx = context ?: return null
            var lot = BonusSurprise.tirerSansCarte(hasard) ?: return null
            var ligne: String? = null
            if (lot == BonusSurprise.Lot.BRILLANT) {
                if (forme != null && Carnet.faireBriller(ctx, forme)) {
                    Pochette.rafraichir(boutonCarnet, ctx)
                    ligne = getString(R.string.bonus_brillant, forme)
                } else {
                    lot = BonusSurprise.Lot.DOUBLE
                }
            }
            if (lot == BonusSurprise.Lot.DOUBLE) {
                updateScore(points)
                ligne = getString(R.string.bonus_double, points)
            }
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return ligne
            Fanfare.retirer(pastilleBonus)
            pastilleBonus = Fanfare.afficher(
                hote, gridView, getString(R.string.bonus_titre), ligne,
                BonusSurprise.STYLE, !Pochette.animationsReduites(ctx), 0.5f
            )
            return ligne
        }

        override fun onDestroyView() {
            super.onDestroyView()
            Fanfare.retirer(pastilleBonus)
            enleverPochette()
        }
        
        /** La règle du jeu et celle du bonus, derrière le « ? » de l'en-tête. */
        private fun texteDesRegles(): String =
            getString(R.string.wuertsich_regle) + "\n\n" + getString(R.string.niveaux_regle) + "\n\n" + getString(R.string.wuertsich_indice_regle, INDICES) +
                "\n\n" + getString(R.string.bonus_regle_mots)

        private fun updateScore(points: Int) {
            // Le score se cumule d'une grille à l'autre, et survit à une
            // rotation : il est gardé avec la partie, plus relu dans le texte.
            memoire.score += points
            memoire.pointsGrille += points
            tvScore.text = "⭐ ${memoire.score}"
        }
    }
    
    // Fragment pour le jeu de mots mélangés
    class WordScrambleFragment : Fragment() {
        private var rootView: ScrollView? = null
        
        private lateinit var tvScore: TextView

        /** L'objectif du niveau à thème du chemin, s'il y en a un en cours. */
        private var tvObjectif: TextView? = null
        private lateinit var tvWordNumber: TextView
        private lateinit var tvTranslation: TextView
        private lateinit var gridScrambled: GridView
        private lateinit var gridAnswer: GridView
        private lateinit var btnSkip: Button
        private lateinit var btnHint: Button
        private lateinit var btnClear: Button
        /** Le 🔊 du mot cherché : une aide payante, libre une fois le mot trouvé. */
        private lateinit var btnEcouter: Button
        /** L'article du LOD dont le son dit le mot en cours, ou `null` (une expression n'en a pas). */
        private var sonDuMot: String? = null
        /** Y a-t-il un réseau ? Suivi tant que l'écran est là, pour le 🔊. */
        private var reseau: com.example.kreyolkeyboard.stt.ReseauDictee? = null
        private var enLigne = true
        /** Une perle par mot de la manche (71.4.0, comme Zuelwuert). */
        private lateinit var perles: com.example.kreyolkeyboard.table.Perles
        /** Le bleu de Wuertmix. */
        private val couleurJeu = Color.parseColor("#1976D2")
        /** Le mot suivant, programmé après un mot trouvé (71.4.0). */
        private var avance: Runnable? = null
        /** La réponse fausse se secoue : les gestes attendent qu'elle se vide. */
        private var enSecousse = false
        /** La case de la réponse que vise la tuile tenue, cerclée de bleu. */
        private var caseVisee: View? = null
        private lateinit var jaugeCombo: JaugeCombo
        private lateinit var ligneDifficulte: LinearLayout
        private var pastilleBonus: View? = null

        /** Le hasard du bonus surprise ; les captures le remplacent par un tirage écrit d'avance. */
        internal var hasard: kotlin.random.Random = kotlin.random.Random.Default
        private var combo: Combo.Etat
            get() = memoire.combo
            set(valeur) { memoire.combo = valeur }
        
        private var scrambledAdapter: com.example.kreyolkeyboard.wordscramble.ScrambledLettersAdapter? = null
        private var answerAdapter: com.example.kreyolkeyboard.wordscramble.AnswerLettersAdapter? = null
        
        /**
         * Ce qui doit survivre à une rotation : la série de mots, le mot en
         * cours avec ses lettres déjà placées, et le score. Même raison que
         * pour Kräizwuert, voir [CrosswordFragment.Partie].
         */
        class Partie : androidx.lifecycle.ViewModel() {
            var currentWord: String = ""
            var scrambledLetters: List<Char> = listOf()
            val currentAnswer = mutableListOf<Char?>()
            /** Pour chaque case remplie par le joueur, la place de sa lettre dans le mélange. */
            val origines = mutableMapOf<Int, Int>()
            var gameWords: List<String> = listOf()
            var currentWordIndex = 0
            var wordsCorrect = 0
            var score = 0
            var difficulte = CrosswordDifficulty.NORMALE
            val gagnes = mutableListOf<String>()
            val neuves = mutableSetOf<String>()
            /** La série de mots trouvés et les points de combo de la partie. */
            var combo = Combo.Etat()
            /** Ce que le dernier mot trouvé a rapporté de plus : le bonus. */
            var annonces: List<String> = emptyList()
            /** La fin de partie est comptée : étoiles, record et bouquet final. */
            var finComptee = false
            var etoiles = 0
            var bouquet = 0
            var record = false
            /** L'état de chaque mot de la manche, pour les perles (71.4.0). */
            val perles = mutableListOf<com.example.kreyolkeyboard.table.Perles.Etat>()
            /** Le mot en cours a connu un essai faux ou un indice. */
            var essaiSurMot = false
            /** Le mot en cours a été écouté avant d'être trouvé : il vaut moins. */
            var ecoute = false
            /** Les réponses complètes qui n'étaient pas le mot. */
            var ratees = 0
            var serieMax = 0
            /** Le mot en cours est trouvé : le suivant va venir. */
            var trouve = false
            /** Ce que la partie finie a versé dans la jauge des cartes rares. */
            var gain: JaugeRare.Gain? = null
        }

        private val memoire by lazy {
            androidx.lifecycle.ViewModelProvider(this)[Partie::class.java]
        }

        private var currentWord: String
            get() = memoire.currentWord
            set(valeur) { memoire.currentWord = valeur }
        private var scrambledLetters: List<Char>
            get() = memoire.scrambledLetters
            set(valeur) { memoire.scrambledLetters = valeur }
        private val currentAnswer get() = memoire.currentAnswer
        private val origines get() = memoire.origines
        private var gameWords: List<String>
            get() = memoire.gameWords
            set(valeur) { memoire.gameWords = valeur }
        private var currentWordIndex: Int
            get() = memoire.currentWordIndex
            set(valeur) { memoire.currentWordIndex = valeur }
        private var wordsCorrect: Int
            get() = memoire.wordsCorrect
            set(valeur) { memoire.wordsCorrect = valeur }
        private var score: Int
            get() = memoire.score
            set(valeur) { memoire.score = valeur }
        private var difficulte: CrosswordDifficulty
            get() = memoire.difficulte
            set(valeur) { memoire.difficulte = valeur }

        private lateinit var boutonCarnet: TextView
        private lateinit var jaugeRare: JaugeEnJeu

        /** Les mots remis dans l'ordre pendant la manche. Un mot passé n'y est pas. */
        private val gagnes get() = memoire.gagnes
        private val neuves get() = memoire.neuves
        private var pochette: View? = null
        
        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            // Un niveau du chemin s'ouvre à sa difficulté.
            if (savedInstanceState == null) com.example.kreyolkeyboard.chemin.Chemin
                .difficulteDemandee(requireContext(), "wuertmix")?.let { difficulte = CrosswordDifficulty.fromLevel(it) }
            // Jusqu'à la 81.0.0, Wuertmix se jouait toujours en Normal.
            Etoiles.reprendre(requireContext(), "wuertmix", BarreDeNiveaux.cle("wuertmix", CrosswordDifficulty.NORMALE))
            val activity = requireActivity() as SettingsActivity
            
            val dp = { v: Float -> TableDeJeu.dp(activity, v) }
            val bleu = Color.parseColor("#1976D2")
            // Le bleu des pilules en contour : 5,09:1 au moins, sur blanc comme sur le tapis.
            val bleuEncre = Color.parseColor("#1565C0")

            rootView = ScrollView(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                // La table de jeu commune (68.0.0) : le papier, le tapis bleu
                // de Wuertmix, des tuiles de bois qu'on pose dans des creux.
                setBackgroundColor(Color.parseColor(TableDeJeu.PAPIER))
                isFillViewport = true

                val mainLayout = LinearLayout(activity).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(16f), dp(4f), dp(16f), dp(16f))
                    // Une lettre glissée peut sortir du tapis sans être rognée.
                    clipChildren = false

                    // L'en-tête commun : jusqu'ici Wuertmix n'avait que son
                    // score en titre.
                    boutonCarnet = Pochette.bouton(this@WordScrambleFragment, bleu, petit = true)
                    addView(TableDeJeu.enTete(
                        activity, "🔤 Wuertmix", bleu, boutonCarnet,
                        regles = { TableDeJeu.montrerRegles(activity, texteDesRegles()) },
                        nouvelle = { startNewGame() },
                        retour = retourAuHub(this@WordScrambleFragment)
                    ).also { jaugeRare = JaugeEnJeu(this@WordScrambleFragment, it) })

                    ligneDifficulte = BarreDeNiveaux.creer(activity) { niveau ->
                        difficulte = niveau
                        startNewGame()
                    }
                    addView(ligneDifficulte)

                    // Le mot en cours à gauche, le score à droite, la barre entre les deux.
                    tvWordNumber = TextView(activity).apply {
                        text = getString(R.string.sa_mot_2)
                        textSize = 13f
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                        maxLines = 1
                    }
                    perles = com.example.kreyolkeyboard.table.Perles(activity, bleu)
                    tvScore = TextView(activity).apply {
                        text = getString(R.string.sa_score_2)
                        textSize = 14f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                        maxLines = 1
                    }
                    addView(TableDeJeu.ligneProgression(activity, tvWordNumber, perles, tvScore))

                    // Le combo, comme dans Wuertlück : les mots trouvés
                    // d'affilée font monter les points.
                    jaugeCombo = JaugeCombo(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(8f) }
                    }
                    addView(jaugeCombo)

                    // Les chances du bonus surprise, toujours à l'écran
                    // (GAMIFICATION-CARNET.md §10), en une puce.
                    addView(TableDeJeu.puceChance(
                        activity,
                        getString(
                            R.string.bonus_chances_nombres,
                            BonusSurprise.Lot.BRILLANT.surN,
                            BonusSurprise.casesDoubleSansCarte,
                            BonusSurprise.TIRAGES
                        )
                    ))

                    tvObjectif = CheminEnJeu.ligne(activity).also { addView(it) }

                    // Le tapis : la traduction en bulle, la réponse en creux,
                    // puis les lettres de bois à poser.
                    addView(LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(12f) }
                        TableDeJeu.poserTapis(this, bleu)
                        clipChildren = false
                        clipToPadding = false
                        // Un mot trouvé, un toucher sur le tapis appelle le suivant.
                        setOnClickListener { passer() }

                        // Traduction du mot caché. Contrairement aux autres jeux
                        // ce n'est pas un simple rappel de vocabulaire mais la
                        // consigne elle-même : sans elle, remettre des lettres
                        // dans l'ordre se joue par permutations, pas par le sens.
                        tvTranslation = TextView(activity).apply {
                            textSize = 18f
                            setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                            setPadding(dp(14f), dp(8f), dp(14f), dp(8f))
                            background = GradientDrawable().apply {
                                cornerRadius = dp(14f).toFloat()
                                setColor(Color.WHITE)
                            }
                            elevation = dp(1f).toFloat()
                            visibility = View.GONE
                        }
                        btnEcouter = TableDeJeu.boutonJoker(activity).apply {
                            minWidth = dp(48f)
                            minimumWidth = dp(48f)
                            visibility = View.GONE
                            setOnClickListener { ecouterLeMot() }
                        }
                        // La bulle à gauche, le 🔊 au bout de la ligne ; la
                        // hauteur ne change pas quand il paraît ou s'en va.
                        addView(LinearLayout(activity).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                            minimumHeight = dp(48f)
                            clipChildren = false
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { bottomMargin = dp(10f) }
                            addView(FrameLayout(activity).apply {
                                clipChildren = false
                                addView(tvTranslation, FrameLayout.LayoutParams(
                                    FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT
                                ))
                            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                            addView(btnEcouter, LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { marginStart = dp(8f) })
                        })

                        // La réponse : des creux, les lettres données d'avance gravées dedans.
                        gridAnswer = GridView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                            numColumns = 5
                            verticalSpacing = dp(8f)
                            horizontalSpacing = dp(6f)
                            stretchMode = GridView.STRETCH_COLUMN_WIDTH
                            gravity = Gravity.CENTER
                            clipChildren = false
                            clipToPadding = false
                            contentDescription = sansDeuxPoints(getString(R.string.sa_ta_reponse))
                            setOnItemClickListener { _, _, position, _ ->
                                val index = caractereSous(position)
                                if (index >= 0) removeLetterFromAnswer(index)
                            }
                        }
                        addView(gridAnswer)

                        // Un filet pointillé sépare la réponse des lettres à poser.
                        addView(View(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT, dp(18f)
                            )
                            background = GradientDrawable().apply {
                                shape = GradientDrawable.LINE
                                setStroke(dp(1.5f), Color.parseColor("#C9D8EC"), dp(5f).toFloat(), dp(4f).toFloat())
                            }
                        })

                        // Les lettres mélangées, en tuiles de bois.
                        gridScrambled = GridView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { topMargin = dp(6f) }
                            numColumns = 5
                            verticalSpacing = dp(8f)
                            horizontalSpacing = dp(6f)
                            stretchMode = GridView.NO_STRETCH
                            columnWidth = dp(52f)
                            gravity = Gravity.CENTER
                            clipChildren = false
                            clipToPadding = false
                            contentDescription = sansDeuxPoints(getString(R.string.sa_lettres_disponibles))
                            // Le doigt passe par la tuile elle-même ([rendreGlissable]) ;
                            // ce clic sert à TalkBack et au clavier.
                            setOnItemClickListener { _, _, position, _ -> addLetterToAnswer(position) }
                        }
                        addView(gridScrambled)

                        addView(TextView(activity).apply {
                            text = getString(R.string.sa_remets_les_lettres_dans_ordre)
                            textSize = 13f
                            gravity = Gravity.CENTER
                            // 5,65:1 sur le tapis bleu.
                            setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                            setPadding(0, dp(6f), 0, 0)
                        })
                    })

                    // Les actions secondaires, en pilules cernées.
                    addView(LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(10f) }
                        orientation = LinearLayout.HORIZONTAL
                        fun place(b: Button, premier: Boolean) = b.apply {
                            layoutParams = LinearLayout.LayoutParams(0, dp(48f), 1f).apply {
                                if (!premier) marginStart = dp(8f)
                            }
                        }
                        btnClear = place(TableDeJeu.boutonContour(activity, getString(R.string.sa_effacer), bleuEncre), true)
                            .apply { setOnClickListener { clearAnswer() } }
                        addView(btnClear)
                        btnHint = place(TableDeJeu.boutonContour(activity, getString(R.string.sa_indice), bleuEncre), false)
                            .apply { setOnClickListener { showHint() } }
                        addView(btnHint)
                        btnSkip = place(TableDeJeu.boutonContour(activity, getString(R.string.sa_passer), bleuEncre), false)
                            .apply { setOnClickListener { skipWord() } }
                        addView(btnSkip)
                    })

                    // Plus de bouton « Valider » (71.4.0) : le mot se vérifie
                    // seul dès que sa dernière lettre est posée.
                }

                addView(mainLayout)

                post {
                    // Même précaution que WordSearchFragment.generateNewPuzzle() :
                    // ce post() peut s'exécuter après que l'utilisateur a changé
                    // d'onglet, auquel cas le fragment n'est plus attaché.
                    if (isAdded) {
                        if (gameWords.isEmpty()) {
                            startNewGame()
                        } else {
                            // Après une rotation : le même mot, avec les
                            // lettres déjà placées.
                            Pochette.rafraichir(boutonCarnet, requireContext())
                            jaugeCombo.montrer(combo, anime = false, annonces = memoire.annonces)
                            montrerRecord()
                            if (!memoire.finComptee) jaugeRare.reprendre(pointsPromis())
                            if (currentWordIndex < gameWords.size) {
                                afficherMot()
                                if (memoire.trouve) programmerAvance()
                            }
                        }
                    }
                }
            }

            return rootView!!
        }
        
        private fun startNewGame() {
            score = 0
            currentWordIndex = 0
            wordsCorrect = 0
            gagnes.clear()
            neuves.clear()
            combo = Combo.Etat()
            memoire.annonces = emptyList()
            memoire.finComptee = false
            memoire.gain = null
            jaugeRare.nouvelle()
            memoire.ratees = 0
            memoire.serieMax = 0
            memoire.trouve = false
            memoire.essaiSurMot = false
            memoire.ecoute = false
            memoire.perles.clear()
            annulerAvance()
            enSecousse = false
            jaugeCombo.montrer(combo, anime = false)
            Fanfare.retirer(pastilleBonus)
            montrerRecord()
            enleverPochette()
            Pochette.rafraichir(boutonCarnet, requireContext())
            
            com.example.kreyolkeyboard.chemin.Chemin.nouvellePartie(requireContext())
            gameWords = com.example.kreyolkeyboard.wordscramble.WordScrambleData.loadWords(
                requireContext(), com.example.kreyolkeyboard.wordscramble.ScrambleDifficulty.values()[difficulte.ordinal],
                com.example.kreyolkeyboard.chemin.Chemin.themeDemande(requireContext(), "wuertmix")
            )
            CheminEnJeu.majLigne(tvObjectif, "wuertmix")
            
            if (gameWords.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.sa_erreur_de_chargement), Toast.LENGTH_SHORT).show()
                return
            }
            
            repeat(gameWords.size) { memoire.perles += com.example.kreyolkeyboard.table.Perles.Etat.A_VENIR }
            loadNextWord()
        }
        
        private fun loadNextWord() {
            // Le son du mot précédent ne déborde pas sur celui-ci.
            com.example.kreyolkeyboard.carnet.FicheComplete.couperLeSon()
            if (currentWordIndex >= gameWords.size) {
                endGame()
                return
            }
            
            currentWord = gameWords[currentWordIndex]
            memoire.trouve = false
            memoire.essaiSurMot = false
            memoire.ecoute = false

            // Les cases données d'avance (la première et la dernière lettre,
            // l'espace et la ponctuation d'une expression) sont posées ; le
            // reste des lettres est mélangé. Voir [MiseEnPage].
            val fixes = com.example.kreyolkeyboard.wordscramble.MiseEnPage.fixes(currentWord)
            currentAnswer.clear()
            origines.clear()
            currentWord.forEachIndexed { i, c -> currentAnswer.add(if (i in fixes) c else null) }
            val aMelanger = currentWord.filterIndexed { i, _ -> i !in fixes }
            scrambledLetters = com.example.kreyolkeyboard.wordscramble.WordScrambleData.scrambleWord(aMelanger)

            afficherMot()
        }

        /**
         * La hauteur d'une rangée de la réponse, écart compris : 68 dp pour
         * des cases de 52 dp, moins quand un long mot les rétrécit (71.4.1).
         */
        private fun hauteurDeRangee(colonnes: Int): Int {
            val d = resources.displayMetrics.density
            val largeurCase = if (colonnes > 5 && gridAnswer.width > 0)
                (gridAnswer.width - gridAnswer.paddingLeft - gridAnswer.paddingRight -
                    (colonnes - 1) * gridAnswer.horizontalSpacing) / colonnes
            else 0
            return if (largeurCase in 1 until (52 * d).toInt())
                minOf((60 * d).toInt(), largeurCase * 60 / 52) + (8 * d).toInt()
            else (68 * d).toInt()
        }

        /** Montre le mot en cours dans l'état où il est. */
        private fun afficherMot() {
            scrambledAdapter = com.example.kreyolkeyboard.wordscramble.ScrambledLettersAdapter(requireContext(), scrambledLetters) { tuile, position ->
                rendreGlissable(
                    tuile, gridScrambled, com.example.kreyolkeyboard.wordscramble.penteDe(position),
                    toucher = { addLetterToAnswer(position) },
                    poser = { index -> placerLettre(position, index) }
                )
            }
            val (cases, colonnes) = com.example.kreyolkeyboard.wordscramble.MiseEnPage.cases(currentWord)
            answerAdapter = com.example.kreyolkeyboard.wordscramble.AnswerLettersAdapter(requireContext(), reponseAffichee(), casesDonnees()) { tuile, position ->
                val depart = caractereSous(position)
                rendreGlissable(
                    tuile, gridAnswer, 0f,
                    toucher = { removeLetterFromAnswer(depart) },
                    poser = { index -> deplacerLettre(depart, index) },
                    dehors = { removeLetterFromAnswer(depart) }
                )
            }
                .also { it.juste = memoire.trouve }
            
            gridScrambled.adapter = scrambledAdapter
            gridAnswer.adapter = answerAdapter
            origines.values.forEach { scrambledAdapter?.markAsSelected(it) }
            
            gridScrambled.numColumns = minOf(scrambledLetters.size, 5).coerceAtLeast(1)
            gridAnswer.numColumns = colonnes
            // Jusqu'à cinq colonnes, des cases de 52 dp centrées ; un mot ou
            // une expression plus large se partage la largeur du tapis, sur
            // une seule rangée par mot (71.4.1), les cases plus serrées.
            val d = resources.displayMetrics.density
            if (colonnes <= 5) {
                gridAnswer.stretchMode = GridView.NO_STRETCH
                gridAnswer.columnWidth = (52 * d).toInt()
                gridAnswer.horizontalSpacing = (6 * d).toInt()
            } else {
                gridAnswer.stretchMode = GridView.STRETCH_COLUMN_WIDTH
                gridAnswer.horizontalSpacing = ((if (colonnes > 7) 3 else 5) * d).toInt()
                // La GridView part de la largeur demandée et lui ajoute sa part
                // du reste : partie des 52 dp d'un mot court, ce reste est
                // négatif, s'arrondit vers zéro, et la dernière case dépassait
                // du tapis de quelques pixels. Partir de 1 px le rend positif.
                gridAnswer.columnWidth = 1
            }

            // La hauteur des grilles : 60 dp par rangée, 8 dp entre deux.
            val numRowsScrambled = (scrambledLetters.size + 4) / 5
            val numRowsAnswer = (cases.size + colonnes - 1) / colonnes
            val rangee = (68 * d).toInt()
            gridScrambled.layoutParams.height = numRowsScrambled * rangee
            gridAnswer.layoutParams.height = numRowsAnswer * hauteurDeRangee(colonnes)
            // Avant la première mise en page, la largeur du tapis n'est pas
            // connue : la hauteur se reprend une fois qu'elle l'est.
            if (gridAnswer.width == 0 && colonnes > 5) gridAnswer.post {
                if (!isAdded || com.example.kreyolkeyboard.wordscramble.MiseEnPage.cases(currentWord).second != colonnes) return@post
                gridAnswer.layoutParams.height = numRowsAnswer * hauteurDeRangee(colonnes)
                gridAnswer.requestLayout()
            }
            
            tvWordNumber.text = getString(R.string.sa_mot, currentWordIndex + 1, gameWords.size)
            tvScore.text = getString(R.string.sa_score, score)
            majPerles()
            chercherLeSon()

            val glose = TranslationDictionary.traduire(requireContext(), currentWord)
            if (glose != null) {
                tvTranslation.text = if (memoire.trouve) bulleDuMot(glose) else "💡 $glose"
                tvTranslation.visibility = View.VISIBLE
            } else {
                // Le tirage ne propose normalement que des mots traduits ; ce
                // cas ne survient qu'en repli, table des gloses absente.
                tvTranslation.visibility = View.GONE
            }
        }

        
        /** Cherche l'enregistrement qui dit le mot en cours ; la table se lit hors du fil principal. */
        private fun chercherLeSon() {
            sonDuMot = null
            majEcouter()
            val ctx = context?.applicationContext ?: return
            val vue = rootView ?: return
            val mot = currentWord
            Thread {
                val article = com.example.kreyolkeyboard.carnet.SonDuMot.article(ctx, mot)
                vue.post {
                    if (isAdded && rootView === vue && currentWord == mot) {
                        sonDuMot = article
                        majEcouter()
                    }
                }
            }.start()
        }

        /**
         * Le 🔊 du mot : son prix tant qu'il n'est pas payé, puis le seul
         * haut-parleur. Sans réseau, un mot jamais écouté ne peut pas se
         * lire : pas de bouton.
         */
        private fun majEcouter() {
            val ctx = context ?: return
            val son = sonDuMot
            val possible = son != null &&
                (enLigne || com.example.kreyolkeyboard.carnet.FicheComplete.motGarde(ctx, son))
            btnEcouter.visibility = if (possible) View.VISIBLE else View.GONE
            if (!possible) return
            val payant = !memoire.trouve && !memoire.ecoute
            btnEcouter.text = if (payant) getString(R.string.wuertmix_ecouter_prix, POINTS_MOT - POINTS_MOT_ECOUTE) else "🔊"
            btnEcouter.contentDescription =
                if (payant) getString(R.string.wuertmix_ecouter_prix_dit, POINTS_MOT_ECOUTE, POINTS_MOT)
                else getString(R.string.fiche_ecouter)
            btnEcouter.alpha = 1f
            TableDeJeu.peindreJoker(btnEcouter, true, couleurJeu)
        }

        /**
         * Le 🔊 touché. Le mot se paie quand son enregistrement commence, et
         * pas au toucher : une écoute qui échoue ne coûte rien. Une fois le
         * mot trouvé, l'écoute est libre et le suivant attend qu'elle parte.
         */
        private fun ecouterLeMot() {
            val ctx = context ?: return
            val son = sonDuMot ?: return
            val manche = gameWords
            val rang = currentWordIndex
            if (memoire.trouve) annulerAvance()
            val suite = {
                if (isAdded && rootView != null && gameWords === manche && currentWordIndex == rang) {
                    if (memoire.trouve) programmerAvance()
                    true
                } else false
            }
            com.example.kreyolkeyboard.carnet.FicheComplete.jouerMot(
                ctx, son, btnEcouter,
                surDebut = {
                    if (suite() && !memoire.trouve && !memoire.ecoute) {
                        memoire.ecoute = true
                        // Comme avec un indice, la perle dira que le mot a été aidé.
                        memoire.essaiSurMot = true
                        majEcouter()
                    }
                },
                surEchec = { suite() }
            )
        }

        /**
         * La réponse telle que la grille la montre : une case par caractère
         * affiché, un blanc pour finir la rangée d'un mot court. L'espace d'une
         * expression n'a pas de case : le mot suivant commence une rangée.
         */
        private fun reponseAffichee(): List<Char?> =
            com.example.kreyolkeyboard.wordscramble.MiseEnPage.cases(currentWord).first
                .map { i -> if (i < 0) ' ' else currentAnswer[i] }

        /** Les cases de la grille de réponse qui portent une lettre donnée d'avance. */
        private fun casesDonnees(): Set<Int> {
            val fixes = com.example.kreyolkeyboard.wordscramble.MiseEnPage.fixes(currentWord)
            return com.example.kreyolkeyboard.wordscramble.MiseEnPage.cases(currentWord).first
                .withIndex().filter { it.value >= 0 && it.value in fixes }.map { it.index }.toSet()
        }

        /** Un libellé sans ses deux-points, pour TalkBack. */
        private fun sansDeuxPoints(texte: String): String = texte.trimEnd(' ', '\u00a0', ':')

        /** Les règles, derrière le « ? » de l'en-tête. */
        private fun texteDesRegles(): String =
            getString(R.string.wuertmix_regle) +
                "\n\n" + getString(R.string.wuertmix_glisser_regle) +
                "\n\n" + getString(R.string.wuertmix_ecouter_regle, POINTS_MOT_ECOUTE, POINTS_MOT) +
                "\n\n" + getString(R.string.niveaux_regle) +
                "\n\n" + getString(R.string.combo_regle_mots) +
                "\n\n" + getString(R.string.bonus_regle_mots) +
                "\n\n" + getString(R.string.etoiles_regle_mots)

        /** Le caractère du mot sous la case [position] de la grille, ou -1. */
        private fun caractereSous(position: Int): Int =
            com.example.kreyolkeyboard.wordscramble.MiseEnPage.cases(currentWord).first.getOrElse(position) { -1 }

        /** Une lettre du mélange touchée : elle va dans la première case libre. */
        private fun addLetterToAnswer(position: Int) {
            val libre = currentAnswer.indexOfFirst { it == null }
            if (libre != -1) placerLettre(position, libre)
        }

        /**
         * Pose la lettre [position] du mélange dans la case du caractère
         * [index]. Une lettre qui s'y trouvait déjà retourne au mélange.
         */
        private fun placerLettre(position: Int, index: Int) {
            if (memoire.trouve || enSecousse || position in origines.values) return
            if (!caseLibreDeJeu(index)) return
            currentAnswer[index] = scrambledLetters[position]
            origines[index] = position
            apresDeplacement()
            // La dernière lettre posée, le mot se vérifie seul (71.4.0).
            if (currentAnswer.all { it != null }) validateAnswer()
        }

        /** Change une lettre posée de case ; si l'autre est prise, les deux s'échangent. */
        private fun deplacerLettre(de: Int, vers: Int) {
            if (memoire.trouve || enSecousse || !caseLibreDeJeu(vers)) return
            val origine = origines.remove(de) ?: return
            val autre = origines.remove(vers)
            origines[vers] = origine
            if (autre != null) origines[de] = autre
            currentAnswer[vers] = scrambledLetters[origine]
            currentAnswer[de] = autre?.let { scrambledLetters[it] }
            apresDeplacement()
        }

        /**
         * Retire la lettre posée au caractère [index] du mot : sa case reste
         * vide, les autres lettres ne bougent pas, puisque le joueur a pu
         * choisir leur place en les glissant.
         */
        private fun removeLetterFromAnswer(index: Int) {
            if (memoire.trouve || enSecousse || origines.remove(index) == null) return
            currentAnswer[index] = null
            apresDeplacement()
        }

        /** La case du caractère [index] se joue : elle n'est pas donnée d'avance. */
        private fun caseLibreDeJeu(index: Int): Boolean =
            index in currentAnswer.indices &&
                index !in com.example.kreyolkeyboard.wordscramble.MiseEnPage.fixes(currentWord)

        /** Redessine les deux grilles après une lettre posée, déplacée ou retirée. */
        private fun apresDeplacement() {
            scrambledAdapter?.clearSelections()
            origines.values.forEach { scrambledAdapter?.markAsSelected(it) }
            answerAdapter?.updateLetters(reponseAffichee())
            view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
        }

        /**
         * Rend une lettre glissable, comme les tuiles de Wuertplaz : touchée,
         * elle fait [toucher] ; lâchée sur une case à remplir, [poser] ; hors
         * des cases, [dehors], ou elle revient à sa place. Sur une lettre
         * donnée d'avance, elle se dandine et revient.
         */
        private fun rendreGlissable(
            tuile: TextView, grille: GridView, pente: Float,
            toucher: () -> Unit, poser: (Int) -> Unit, dehors: (() -> Unit)? = null
        ) {
            val cadre = tuile.parent as View
            fun revenir(refusee: Boolean) {
                val anime = !Pochette.animationsReduites(tuile.context)
                // Le temps du retour, la tuile ne se reprend pas en vol.
                tuile.isEnabled = false
                val fin = { tuile.isEnabled = true; cadre.background = null }
                if (refusee) com.example.kreyolkeyboard.table.Glisser.refuser(tuile, anime, pente, fin)
                else com.example.kreyolkeyboard.table.Glisser.ramener(tuile, anime, pente, fin)
            }
            com.example.kreyolkeyboard.table.Glisser.brancherLibre(
                tuile,
                survol = { x, y ->
                    viser(caseSousLeDoigt(x, y)?.takeIf { caseLibreDeJeu(caractereSous(it)) })
                },
                lacher = { x, y ->
                    val case = caseSousLeDoigt(x, y)
                    val index = case?.let { caractereSous(it) } ?: -1
                    when {
                        case == null -> if (dehors != null) dehors() else revenir(refusee = false)
                        // Relâchée sur sa propre case : rien n'a bougé.
                        grille === gridAnswer && grille.getChildAt(case) === cadre -> revenir(refusee = false)
                        caseLibreDeJeu(index) -> poser(index)
                        else -> revenir(refusee = true)
                    }
                },
                toucher = toucher,
                actif = { isAdded && !memoire.trouve && !enSecousse },
                prise = {
                    // Le creux apparaît sous la tuile qu'on soulève, et sa
                    // grille passe devant l'autre et devant la bulle.
                    cadre.background = TableDeJeu.creux(tuile.context)
                    val d = resources.displayMetrics.density
                    gridAnswer.translationZ = 0f
                    gridScrambled.translationZ = 0f
                    grille.translationZ = 2 * d
                    // Dans la grille aussi : Z ne vaut qu'entre voisines.
                    (0 until grille.childCount).forEach { grille.getChildAt(it).translationZ = 0f }
                    cadre.translationZ = d
                    view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
                }
            )
            // Le clic reste à la grille, pour TalkBack et le clavier : une
            // lettre cliquable serait un second arrêt dans chaque case.
            tuile.setOnClickListener(null)
            tuile.isClickable = false
        }

        /**
         * La case de la réponse sous le doigt (coordonnées d'écran), ou
         * `null`. Elle déborde de quelques dp : entre deux cases, la plus
         * proche l'emporte.
         */
        private fun caseSousLeDoigt(x: Float, y: Float): Int? {
            if (x.isNaN()) return null
            val marge = 8 * resources.displayMetrics.density
            val o = IntArray(2)
            return (0 until gridAnswer.childCount).filter { caractereSous(it) >= 0 }.mapNotNull { i ->
                val c = gridAnswer.getChildAt(i)
                c.getLocationOnScreen(o)
                val dx = x - (o[0] + c.width / 2f)
                val dy = y - (o[1] + c.height / 2f)
                if (kotlin.math.abs(dx) > c.width / 2f + marge || kotlin.math.abs(dy) > c.height / 2f + marge) null
                else i to dx * dx + dy * dy
            }.minByOrNull { it.second }?.first
        }

        /** Cercle la case visée de la réponse, et elle seule ; `null` n'en vise aucune. */
        private fun viser(case: Int?) {
            val vue = case?.let { gridAnswer.getChildAt(it) }
            if (vue === caseVisee) return
            caseVisee?.foreground = null
            caseVisee = vue
            vue?.foreground = GradientDrawable().apply {
                cornerRadius = TableDeJeu.dp(vue.context, 8f).toFloat()
                setStroke(TableDeJeu.dp(vue.context, 2.5f), couleurJeu)
            }
        }

        private fun validateAnswer() {
            if (memoire.trouve || enSecousse) return
            val answer = currentAnswer.filterNotNull().joinToString("")
            val juste = answer.equals(currentWord, ignoreCase = true)
            // Un essai qui ne passe pas ne fait rien (60.0.0) ; un mot trouvé
            // ne joue qu'un geste, au cran le plus haut (62.0.0).
            if (!juste) {
                view?.let { Sensations.jouer(it, Sensations.Geste.ESSAI_RATE) }
                // Ni message ni rouge (71.4.0) : la réponse se secoue, ses
                // lettres reviennent, et l'on réessaie.
                memoire.ratees++
                memoire.essaiSurMot = true
                rootView?.announceForAccessibility(getString(R.string.sa_essaie_encore))
                secouer()
                return
            }

            score += if (memoire.ecoute) POINTS_MOT_ECOUTE else POINTS_MOT
            encarter(currentWord)
            wordsCorrect++
            val avant = combo.points
            var geste = compterCombo(currentWord, juste = true)
            memoire.serieMax = maxOf(memoire.serieMax, combo.serie)
            // L'objectif du chemin atteint a sa pastille, sauf si un bonus
            // vient d'avoir la sienne : la dorée reste.
            CheminEnJeu.apresMot(tvObjectif, "wuertmix", currentWord)?.let { pastille ->
                if (geste != Sensations.Geste.GRAND_MOMENT) {
                    activity?.findViewById<ViewGroup>(android.R.id.content)?.let { hote ->
                        Fanfare.retirer(pastilleBonus)
                        pastilleBonus = pastille(hote, gridScrambled, 0.5f)
                    }
                }
                geste = Sensations.plusFort(geste, Sensations.Geste.PALIER)
            }
            // Le mot trouvé monte d'un demi-ton à chaque mot de la série (71.4.0).
            val transposition = if (geste == Sensations.Geste.GRAND_MOMENT) 0f
                else (combo.serie - 1).coerceAtLeast(0).toFloat()
            view?.let { Sensations.jouer(it, geste, transposition) }
            memoire.perles[currentWordIndex] =
                if (memoire.essaiSurMot) com.example.kreyolkeyboard.table.Perles.Etat.APRES_ESSAI
                else com.example.kreyolkeyboard.table.Perles.Etat.JUSTE
            memoire.trouve = true
            answerAdapter?.juste = true
            majEcouter()
            tvScore.text = getString(R.string.sa_score, score)
            majPerles()
            TranslationDictionary.traduire(requireContext(), currentWord)?.let {
                tvTranslation.text = bulleDuMot(it)
                tvTranslation.visibility = View.VISIBLE
            }
            recompenser(combo.points - avant)
            jaugeRare.avancer(pointsPromis(), com.example.kreyolkeyboard.table.Gerbe.ENVOL) { JaugeEnJeu.boite(gridAnswer) }
            programmerAvance()
        }

        /** Ce que la partie promet à la jauge des cartes rares, si elle se finit. */
        private fun pointsPromis() = JaugeRare.pointsPour(cleEtoiles, Etoiles.pour(wordsCorrect, gameWords.size))

        /** La bulle du mot trouvé : le mot en bleu gras, puis son sens. */
        private fun bulleDuMot(glose: String): CharSequence =
            SpannableStringBuilder(currentWord).apply {
                setSpan(StyleSpan(Typeface.BOLD), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                // Le bleu des pilules : 5,09:1 au moins sur blanc.
                setSpan(ForegroundColorSpan(Color.parseColor("#1565C0")), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                append(" · ").append(glose)
            }

        /** Les perles de la manche, le mot en cours cerclé. */
        private fun majPerles() {
            perles.montrer(memoire.perles.toList(), if (memoire.trouve) -1 else currentWordIndex)
        }

        /**
         * La réponse fausse se secoue, puis ses lettres retournent au
         * mélange. Ni son ni rouge : on réessaie.
         */
        private fun secouer() {
            val ctx = context ?: return
            if (Pochette.animationsReduites(ctx)) { clearAnswer(); return }
            enSecousse = true
            val d = resources.displayMetrics.density
            val g = gridAnswer
            g.animate().cancel()
            g.animate().translationX(-10 * d).setDuration(60).withEndAction {
                g.animate().translationX(8 * d).setDuration(80).withEndAction {
                    g.animate().translationX(-5 * d).setDuration(70).withEndAction {
                        g.animate().translationX(0f).setDuration(60).withEndAction {
                            enSecousse = false
                            if (isAdded) clearAnswer()
                        }.start()
                    }.start()
                }.start()
            }.start()
        }

        /**
         * La récompense en images d'un mot trouvé (71.4.0, comme Wuertlück) :
         * une gerbe jaillit de la réponse, les points gagnés s'envolent vers
         * la jauge, et la bulle du sens saute en montrant le mot. Rien en
         * animations réduites.
         */
        private fun recompenser(points: Int) {
            val ctx = context ?: return
            if (Pochette.animationsReduites(ctx)) return
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
            gridAnswer.post {
                if (!isAdded) return@post
                val o = IntArray(2).also { gridAnswer.getLocationInWindow(it) }
                val boite = android.graphics.RectF(
                    o[0].toFloat(), o[1].toFloat(),
                    (o[0] + gridAnswer.width).toFloat(), (o[1] + gridAnswer.height).toFloat()
                )
                com.example.kreyolkeyboard.table.Gerbe.lancer(
                    hote, boite.centerX(), boite.centerY(),
                    com.example.kreyolkeyboard.table.Gerbe.couleursJuste(couleurJeu)
                )
                if (points > 0) com.example.kreyolkeyboard.table.Gerbe.envoler(hote, "+$points", boite, jaugeCombo.vuePoints)
                com.example.kreyolkeyboard.table.Gerbe.sauter(tvTranslation)
            }
        }

        /**
         * Après un mot trouvé, le suivant vient seul (71.4.0) ; un toucher
         * sur le tapis l'appelle plus tôt. Une annonce de bonus allonge
         * l'attente ; avec un lecteur d'écran, elle laisse le temps
         * d'entendre le mot et son sens.
         */
        private fun programmerAvance() {
            annulerAvance()
            val vue = view ?: return
            val ctx = context ?: return
            var delai = 2_200L
            if (memoire.annonces.isNotEmpty()) delai += 1_000L
            val lecteur = (ctx.getSystemService(android.content.Context.ACCESSIBILITY_SERVICE) as? android.view.accessibility.AccessibilityManager)
                ?.isTouchExplorationEnabled == true
            if (lecteur) delai += 2_000L
            val r = Runnable { avance = null; if (isAdded) avancer() }
            avance = r
            vue.postDelayed(r, delai)
        }

        private fun annulerAvance() {
            avance?.let { view?.removeCallbacks(it) }
            avance = null
        }

        /** Le mot suivant, une fois le mot en cours trouvé. */
        private fun avancer() {
            annulerAvance()
            if (!memoire.trouve) return
            currentWordIndex++
            loadNextWord()
        }

        /** Un toucher sur le tapis après un mot trouvé : la suite tout de suite. */
        private fun passer() {
            if (memoire.trouve) avancer()
        }
        
        private fun skipWord() {
            // Le mot trouvé, « Passer » appelle simplement le suivant.
            if (memoire.trouve) { avancer(); return }
            if (enSecousse) return
            val glose = TranslationDictionary.traduire(requireContext(), currentWord)
            val revelation = if (glose != null) getString(R.string.sa_le_mot_etait_2, currentWord, glose)
                             else getString(R.string.sa_le_mot_etait, currentWord)
            Toast.makeText(requireContext(), revelation, Toast.LENGTH_SHORT).show()
            compterCombo(currentWord, juste = false)
            currentWordIndex++
            loadNextWord()
        }
        
        private fun showHint() {
            if (memoire.trouve || enSecousse) return
            val firstEmpty = currentAnswer.indexOfFirst { it == null }
            if (firstEmpty != -1) {
                val correctLetter = currentWord[firstEmpty]
                
                val posInScrambled = scrambledLetters.indices.firstOrNull { i ->
                    scrambledLetters[i] == correctLetter && i !in origines.values
                } ?: -1
                
                if (posInScrambled != -1) {
                    // Un mot aidé n'est plus trouvé du premier coup : sa perle le dira.
                    memoire.essaiSurMot = true
                    addLetterToAnswer(posInScrambled)
                    score -= 20
                    tvScore.text = getString(R.string.sa_score, score)
                    Toast.makeText(requireContext(), getString(R.string.sa_indice_pts), Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        private fun clearAnswer() {
            if (memoire.trouve) return
            val fixes = com.example.kreyolkeyboard.wordscramble.MiseEnPage.fixes(currentWord)
            currentAnswer.clear()
            origines.clear()
            currentWord.forEachIndexed { i, c -> currentAnswer.add(if (i in fixes) c else null) }
            
            scrambledAdapter?.clearSelections()
            answerAdapter?.updateLetters(reponseAffichee())
        }
        
        /**
         * La fin de manche : la pochette d'abord, le bilan ensuite.
         *
         * L'`AlertDialog` est une fenêtre à part : ouvert en même temps que la
         * pochette, il la recouvrirait. Les cartes se regardent, puis le score
         * se lit.
         */
        private fun endGame() {
            val manche = gameWords
            compterLaFin()
            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.WUERTMIX,
                formes = gagnes.toList(),
                neuves = HashSet(neuves),
                encoreValide = { gameWords === manche },
                surVue = { pochette = it },
                surFin = { if (isAdded && gameWords === manche) montrerLeBilan() }
            )
        }

        private fun montrerLeBilan() {
            jaugeRare.relacher()
            val ctx = requireContext()
            val lignes = mutableListOf(getString(R.string.sa_score_final_mots_reussis, score, wordsCorrect, gameWords.size))
            if (memoire.bouquet > 0) lignes += resources.getQuantityString(
                R.plurals.bouquet_final, memoire.bouquet, combo.serie, memoire.bouquet
            )
            // Les chiffres de la manche (71.4.0, comme Wuertlück) : la
            // précision compte chaque réponse complète et chaque mot passé ;
            // les points du combo et la plus longue série suivent. Le record
            // a sa pastille.
            val passes = (gameWords.size - wordsCorrect).coerceAtLeast(0)
            val tentes = wordsCorrect + memoire.ratees + passes
            val precision = if (tentes > 0) wordsCorrect.toDouble() / tentes else 0.0
            val pourcent = java.text.NumberFormat.getPercentInstance(resources.configuration.locales[0]).format(precision)
            val cases = listOf(
                BilanPartie.Case(pourcent, getString(R.string.bilan_precision)),
                BilanPartie.Case(combo.points.toString(), getString(R.string.bilan_points)),
                BilanPartie.Case(memoire.serieMax.toString(), getString(R.string.bilan_meilleure_serie))
            )
            BilanPartie.montrer(
                context = ctx,
                titre = getString(R.string.sa_partie_terminee),
                message = lignes.joinToString("\n"),
                score = wordsCorrect,
                sur = gameWords.size,
                mots = gagnes.map { BilanPartie.Mot(it, TranslationDictionary.traduire(ctx, it)) },
                etoiles = memoire.etoiles,
                record = memoire.record,
                cases = cases,
                badgeRecord = true,
                confettis = memoire.etoiles >= 1,
                gain = memoire.gain,
                gainNiveau = getString(difficulte.label),
                rejouer = { startNewGame() }
            )
        }

        private val cleEtoiles get() = BarreDeNiveaux.cle("wuertmix", difficulte)

        /** Le niveau choisi, et le meilleur résultat de chacun en étoiles. */
        private fun montrerRecord() {
            BarreDeNiveaux.marquer(ligneDifficulte, difficulte, Color.parseColor("#1976D2"), "wuertmix")
        }

        /** Compte la fin de partie une seule fois : bouquet final, étoiles, record. */
        private fun compterLaFin() {
            if (memoire.finComptee) return
            val ctx = context ?: return
            memoire.finComptee = true
            memoire.bouquet = Etoiles.bouquet(combo.serie)
            combo = combo.copy(points = combo.points + memoire.bouquet)
            memoire.etoiles = Etoiles.pour(wordsCorrect, gameWords.size)
            val cle = cleEtoiles
            memoire.gain = jaugeRare.finir(JaugeRare.sources(cle, memoire.etoiles)) {
                memoire.record = Etoiles.noter(ctx, cle, memoire.etoiles)
            }
            jaugeCombo.montrer(combo, anime = false)
            montrerRecord()
        }

        /**
         * Fait avancer le combo : un mot trouvé le monte et tire le bonus
         * surprise (un brillant sur sa carte, ou le mot compté double) ; un
         * mot passé vide la jauge, sans rien de plus.
         *
         * Rend le geste d'un mot trouvé : le cran le plus haut de ce qu'il a
         * déclenché (voir [Sensations.Geste]).
         */
        private fun compterCombo(forme: String, juste: Boolean): Sensations.Geste {
            val ctx = context ?: return Sensations.Geste.ESSAI_RATE
            // Trouvé à l'oreille, comme dans Wuertlück : un point, la série
            // attend, et pas de bonus surprise.
            if (juste && memoire.ecoute) {
                combo = combo.apresEcoute()
                memoire.annonces = listOf(getString(R.string.wuertmix_ecouter_compte))
                jaugeCombo.montrer(combo, !Pochette.animationsReduites(ctx), memoire.annonces)
                Fanfare.retirer(pastilleBonus)
                return Sensations.Geste.MOT_TROUVE
            }
            combo = combo.apres(juste)
            val anime = !Pochette.animationsReduites(ctx)
            val annonces = mutableListOf<String>()
            var geste = if (juste) Sensations.Geste.MOT_TROUVE else Sensations.Geste.ESSAI_RATE
            if (juste && Combo.palierAtteint(combo.serie)) geste = Sensations.Geste.PALIER
            // Le dernier mot d'une partie sans mot passé : un grand moment.
            if (juste && currentWordIndex + 1 >= gameWords.size && wordsCorrect == gameWords.size) {
                geste = Sensations.Geste.GRAND_MOMENT
            }
            var lot = if (juste) BonusSurprise.tirerSansCarte(hasard) else null
            if (lot == BonusSurprise.Lot.BRILLANT) {
                if (Carnet.faireBriller(ctx, forme)) {
                    Pochette.rafraichir(boutonCarnet, ctx)
                    annonces += getString(R.string.bonus_brillant, forme)
                } else {
                    lot = BonusSurprise.Lot.DOUBLE
                }
            }
            if (lot == BonusSurprise.Lot.DOUBLE) {
                val avant = combo.points
                combo = combo.doubler()
                annonces += getString(R.string.bonus_double, combo.points - avant)
            }
            memoire.annonces = annonces
            jaugeCombo.montrer(combo, anime, annonces)
            Fanfare.retirer(pastilleBonus)
            if (lot == null) return geste
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return Sensations.Geste.GRAND_MOMENT
            pastilleBonus = Fanfare.afficher(
                hote, gridScrambled, getString(R.string.bonus_titre), annonces.last(),
                BonusSurprise.STYLE, anime, 0.5f
            )
            return Sensations.Geste.GRAND_MOMENT
        }

        /**
         * Verse au carnet un mot **remis dans l'ordre**.
         *
         * Un mot passé ne compte pas : sa réponse a été montrée, pas trouvée.
         */
        private fun encarter(forme: String) {
            val ctx = context ?: return
            if (forme.isBlank()) return
            if (Carnet.ajouter(ctx, forme, JeuCarte.WUERTMIX)) neuves.add(forme)
            gagnes.add(forme)
            Pochette.rafraichir(boutonCarnet, ctx)
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }
        
        // L'appli passe derrière une autre : le son se tait, et le mot trouvé
        // attend le retour.
        override fun onPause() {
            super.onPause()
            annulerAvance()
            com.example.kreyolkeyboard.carnet.FicheComplete.couperLeSon()
            reseau?.arreter()
            reseau = null
        }

        override fun onResume() {
            super.onResume()
            // Le 🔊 suit le réseau sous les yeux du joueur, comme dans Wuertlück.
            reseau = com.example.kreyolkeyboard.stt.ReseauDictee(requireContext()) {
                enLigne = it
                if (reseau != null && rootView != null) majEcouter()
            }.also { enLigne = it.disponible(); it.ecouter() }
            if (rootView != null) {
                majEcouter()
                if (memoire.trouve && currentWordIndex < gameWords.size) programmerAvance()
            }
        }

        private companion object {
            /** Ce que rapporte un mot trouvé, et un mot trouvé après l'avoir écouté. */
            const val POINTS_MOT = 100
            const val POINTS_MOT_ECOUTE = 50
        }

        override fun onDestroyView() {
            super.onDestroyView()
            annulerAvance()
            Fanfare.retirer(pastilleBonus)
            enleverPochette()
            rootView = null
        }
    }

    // Fragment pour le Wuertriet : deviner un mot kréyòl de 5 lettres en 6 essais
    class WuertrietFragment : Fragment() {
        private var rootView: ScrollView? = null

        private lateinit var gridBoard: LinearLayout
        private lateinit var editGuess: EditText
        private lateinit var btnSubmit: Button
        private lateinit var tvAttempts: TextView
        private lateinit var legendContainer: LinearLayout
        private lateinit var tvMessage: TextView
        private lateinit var tvSerie: TextView
        private lateinit var ligneDifficulte: LinearLayout
        private lateinit var barreEssais: ProgressBar
        private lateinit var tvToucher: TextView
        /** L'indice « première lettre », un par partie (71.5.0). */
        private lateinit var btnIndice: Button

        /** Les cases de la rangée en cours : son cadre et sa lettre, que la frappe remplit. */
        private val ligneEnCours = mutableListOf<Pair<View, TextView>>()

        /** Le hasard du bonus surprise ; les captures le remplacent par un tirage écrit d'avance. */
        internal var hasard: kotlin.random.Random = kotlin.random.Random.Default

        /**
         * Le champ vient d'être rempli d'un bloc, et non lettre à lettre :
         * c'est une pastille du clavier. Un refus de longueur dit alors d'où
         * vient le piège, ce qu'une joueuse n'avait pas compris (retour du
         * 27 novembre 2026).
         */
        private var venuDUneSuggestion = false

        /**
         * Ce qui doit survivre à une rotation : le mot à trouver et les essais
         * déjà joués. Même raison que pour Kräizwuert, voir
         * [CrosswordFragment.Partie].
         */
        class Partie : androidx.lifecycle.ViewModel() {
            var targetWord: String = ""
            var difficulte = CrosswordDifficulty.NORMALE
            var currentAttempt = 0
            var gameOver = false
            val rows = mutableListOf<WuertrietRow>()
            val letterBestState = mutableMapOf<Char, LetterState>()

            /**
             * La partie est finie (gagnée : `true`, perdue : `false`), mais
             * ses rouleaux tournaient encore : la fin reste à jouer. Une
             * rotation pendant ce temps-là la joue dans le nouvel écran.
             */
            var finEnAttente: Boolean? = null

            /** La fin est comptée : étoiles, série, brillant. Une seule fois, même après une rotation. */
            var finComptee = false
            var etoiles = 0
            var serie: Etoiles.Serie? = null
            var brillant = false
            /** L'indice de la partie est pris : la première lettre est donnée. */
            var indicePris = false
            /** Ce que la partie finie a versé dans la jauge des cartes rares. */
            var gain: JaugeRare.Gain? = null
        }

        companion object {
            /** Un indice par partie : la première lettre du mot. */
            const val INDICES = 1
        }

        private val memoire by lazy {
            androidx.lifecycle.ViewModelProvider(this)[Partie::class.java]
        }

        private var targetWord: String
            get() = memoire.targetWord
            set(valeur) { memoire.targetWord = valeur }
        private var currentAttempt: Int
            get() = memoire.currentAttempt
            set(valeur) { memoire.currentAttempt = valeur }
        private var gameOver: Boolean
            get() = memoire.gameOver
            set(valeur) { memoire.gameOver = valeur }
        private val rows get() = memoire.rows
        private val letterBestState get() = memoire.letterBestState

        private lateinit var boutonCarnet: TextView
        private lateinit var jaugeRare: JaugeEnJeu
        private var pochette: View? = null

        /** Les rouleaux de la rangée qui vient d'être jouée, tant qu'ils tournent. */
        private val rouleaux = mutableListOf<RouleauView>()

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity

            val dp = { v: Float -> TableDeJeu.dp(activity, v) }
            val vert = Color.parseColor(Encres.VERT)

            rootView = ScrollView(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                // La table de jeu commune (68.0.0) : le papier, le tapis vert
                // de Wuertriet, des cases creusées et des tuiles en relief.
                setBackgroundColor(Color.parseColor(TableDeJeu.PAPIER))

                val mainLayout = LinearLayout(activity).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(16f), dp(4f), dp(16f), dp(16f))

                    // L'en-tête commun : le nom, le carnet, « ? » pour les
                    // règles et ↻ pour une nouvelle partie.
                    boutonCarnet = Pochette.bouton(this@WuertrietFragment, vert, petit = true)
                    addView(TableDeJeu.enTete(
                        activity, "🟩 Wuertriet", vert, boutonCarnet,
                        regles = { TableDeJeu.montrerRegles(activity, texteDesRegles()) },
                        nouvelle = { startNewGame() },
                        retour = retourAuHub(this@WuertrietFragment)
                    ).also { jaugeRare = JaugeEnJeu(this@WuertrietFragment, it) })

                    ligneDifficulte = BarreDeNiveaux.creer(activity) { niveau ->
                        memoire.difficulte = niveau
                        startNewGame()
                    }
                    addView(ligneDifficulte)

                    // La série à gauche, les essais à droite, la barre entre
                    // les deux (GAMIFICATION-CARNET.md §10 pour la série).
                    tvSerie = TextView(activity).apply {
                        textSize = 13f
                        setTypeface(null, Typeface.BOLD)
                        // 4,83:1 sur le papier.
                        setTextColor(Color.parseColor(Encres.ORANGE))
                        maxLines = 1
                    }
                    barreEssais = TableDeJeu.barre(activity, vert).apply {
                        max = WuertrietData.MAX_ATTEMPTS
                    }
                    tvAttempts = TextView(activity).apply {
                        text = getString(R.string.sa_essai_2, WuertrietData.MAX_ATTEMPTS)
                        textSize = 13f
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                        maxLines = 1
                    }
                    addView(TableDeJeu.ligneProgression(activity, tvSerie, barreEssais, tvAttempts))

                    // Les chances du brillant, toujours à l'écran, en une puce.
                    addView(TableDeJeu.puceChance(
                        activity,
                        getString(R.string.bonus_chances_brillant, BonusSurprise.TIRAGES / BonusSurprise.gagnantes)
                    ))

                    // Le tapis : la grille des essais, et de quoi dire qu'on
                    // écrit en la touchant. Un simple LinearLayout, pas une
                    // GridView : une GridView (AbsListView) vole le geste de
                    // défilement vertical à la ScrollView parente.
                    addView(LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(12f) }
                        TableDeJeu.poserTapis(this, vert)
                        gridBoard = LinearLayout(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                            orientation = LinearLayout.VERTICAL
                        }
                        addView(gridBoard)
                        tvToucher = TextView(activity).apply {
                            text = getString(R.string.wuertriet_toucher_pour_ecrire)
                            textSize = 13f
                            gravity = Gravity.CENTER
                            // 5,79:1 sur le tapis vert.
                            setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                            setPadding(0, dp(4f), 0, 0)
                        }
                        addView(tvToucher)
                        // On écrit avec le clavier du téléphone, LuxKeyb, qui
                        // ne propose ici que des mots de cinq lettres : toucher
                        // le tapis l'ouvre.
                        setOnClickListener { ouvrirLeClavier() }
                    })

                    // Les lettres déjà jouées, en petites tuiles.
                    val legendRow = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(8f) }
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL

                        addView(TextView(activity).apply {
                            text = getString(R.string.sa_lettres_deja_jouees)
                            textSize = 13f
                            setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                            setPadding(0, 0, dp(8f), 0)
                        })

                        legendContainer = LinearLayout(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                            orientation = LinearLayout.HORIZONTAL
                        }
                        addView(HorizontalScrollView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0,
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                1f
                            )
                            // Même défaut que la barre de suggestions du clavier :
                            // la barre de défilement se dessine par-dessus le
                            // contenu, et cette rangée n'est haute que d'une puce.
                            isHorizontalScrollBarEnabled = false
                            addView(legendContainer)
                        })
                    }
                    addView(legendRow)

                    // Le refus s'écrit juste sous la grille et y reste jusqu'à
                    // la frappe suivante. Le bandeau en haut de la fenêtre,
                    // lui, s'affichait une seconde et demie à l'autre bout de
                    // l'écran, alors que les yeux sont sur la grille et le
                    // clavier : une joueuse ne l'a pas lu (27 novembre 2026).
                    tvMessage = TextView(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(8f) }
                        textSize = 14f
                        // À l'encre de la table, sans rouge (71.5.0) : un mot
                        // refusé renseigne, il ne sanctionne pas.
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                        setLineSpacing(0f, 1.2f)
                        visibility = View.GONE
                    }

                    // Le champ reste, mais ne se voit plus (68.0.0) : c'est lui
                    // qui reçoit le clavier, et ses lettres s'écrivent dans la
                    // rangée en cours de la grille ([majLigneEnCours]).
                    editGuess = EditText(activity).apply {
                        id = R.id.essai_wuertriet
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, 1
                        )
                        alpha = 0f
                        background = null
                        isCursorVisible = false
                        hint = getString(R.string.sa_votre_mot_de_lettres, WuertrietData.WORD_LENGTH)
                        textSize = 18f
                        // Pas de filtre de longueur. Une pastille du
                        // clavier écrit le mot entier suivi d'une espace,
                        // et un filtre à cinq caractères le coupait sans
                        // rien dire : « Gromperen » devenait « Gromp »,
                        // refusé ensuite comme inconnu du dictionnaire,
                        // sur un mot que la joueuse n'avait pas écrit. Le
                        // mot arrive maintenant en entier, et le message
                        // peut le nommer.
                        setSingleLine(true)
                        // Le clavier ne proposera que des mots de cinq
                        // lettres ici : chaque pastille devient un coup
                        // jouable, et son vocabulaire est exactement celui
                        // que le jeu accepte. Voir
                        // InputProcessor.longueurExigeeParLeChamp.
                        privateImeOptions =
                            "${activity.packageName}.motDe=${WuertrietData.WORD_LENGTH}"
                        isAllCaps = true // après setSingleLine() : sinon la transformation majuscules est écrasée
                        imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_DONE
                        // Entrée sur un clavier physique n'arrive pas comme
                        // l'action « Terminé » du clavier à l'écran, mais
                        // comme une touche, sans action : on l'accepte aussi.
                        setOnEditorActionListener { _, actionId, event ->
                            val entreePhysique = event?.keyCode == android.view.KeyEvent.KEYCODE_ENTER &&
                                event.action == android.view.KeyEvent.ACTION_DOWN
                            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE || entreePhysique) {
                                submitGuess()
                                true
                            } else false
                        }
                        // Une frappe change le texte d'un caractère, une
                        // pastille le remplace d'un bloc : de quoi dire à
                        // qui vient d'en toucher une pourquoi son mot est
                        // refusé, sans rien demander au clavier.
                        addTextChangedListener(object : android.text.TextWatcher {
                            override fun beforeTextChanged(s: CharSequence?, debut: Int, avant: Int, apres: Int) {}
                            override fun onTextChanged(s: CharSequence?, debut: Int, avant: Int, nombre: Int) {
                                // Plusieurs caractères d'un coup : une
                                // pastille. Un seul : une frappe, et le
                                // champ n'est plus celui d'une pastille.
                                if (nombre > 1) venuDUneSuggestion = true
                                else if (nombre == 1) venuDUneSuggestion = false
                            }
                            override fun afterTextChanged(s: android.text.Editable?) {
                                if (s.isNullOrEmpty()) venuDUneSuggestion = false
                                effacerMessage()
                                majLigneEnCours()
                            }
                        })
                    }
                    addView(editGuess)
                    addView(tvMessage)

                    // L'indice, en pilule cernée au-dessus du bouton plein.
                    btnIndice = TableDeJeu.boutonContour(activity, getString(R.string.wuertsich_indice, INDICES), vert).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, dp(48f)
                        ).apply { bottomMargin = dp(8f) }
                        setOnClickListener { prendreIndice() }
                    }
                    addView(btnIndice)

                    // Le seul bouton plein de l'écran.
                    btnSubmit = TableDeJeu.boutonPlein(activity, getString(R.string.sa_valider), vert).apply {
                        setOnClickListener { submitGuess() }
                    }
                    addView(btnSubmit)
                }

                addView(mainLayout)

                post {
                    // Même précaution que les autres jeux : si l'utilisateur a déjà
                    // changé d'onglet, le fragment n'est plus attaché.
                    if (isAdded) {
                        if (targetWord.isEmpty()) startNewGame() else reprendre()
                        // Les mots acceptés en plus du dictionnaire : 1,8 Mo à
                        // lire, pendant qu'elle lit la règle et tape cinq
                        // lettres. Le contexte de l'application, jamais le
                        // fragment : le fil survit à l'onglet.
                        val applicatif = activity.applicationContext
                        Thread { WuertrietData.chargerMotsAcceptes(applicatif) }.start()
                    }
                }
            }

            return rootView!!
        }

        /**
         * Dessine la grille des essais. La rangée [enRouleaux], si elle est
         * donnée, est faite de [RouleauView] immobiles, que [faireTourner]
         * lance ensuite ; les autres sont des cases fixes.
         */
        private fun renderBoard(enRouleaux: Int = -1) {
            val activity = requireActivity()
            val dp = { v: Float -> TableDeJeu.dp(activity, v) }
            val vert = Color.parseColor(Encres.VERT)
            gridBoard.removeAllViews()
            rouleaux.clear()
            ligneEnCours.clear()
            rows.forEachIndexed { rang, row ->
                val enCours = !gameOver && rang == currentAttempt
                val rowLayout = LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(3f) }
                    setPadding(dp(4f), dp(3f), dp(4f), dp(3f))
                    // La rangée en cours est cerclée du vert du jeu.
                    if (enCours) background = GradientDrawable().apply {
                        cornerRadius = dp(11f).toFloat()
                        setStroke(dp(2f), vert)
                    }
                }
                val hauteur = dp(56f)
                if (rang == enRouleaux) {
                    row.letters.forEachIndexed { index, letter ->
                        val state = row.states[index]
                        val rouleau = RouleauView(
                            activity,
                            Rouleaux.bande(letter ?: ' ', targetWord.getOrElse(index) { ' ' }, index),
                            state.color(),
                            state.encre(),
                            state.marque()
                        ).apply {
                            layoutParams = LinearLayout.LayoutParams(0, hauteur, 1f).apply {
                                if (index > 0) marginStart = dp(7f)
                            }
                            contentDescription = descriptionCase(letter, state)
                        }
                        rouleaux += rouleau
                        rowLayout.addView(rouleau)
                    }
                    // Toucher la rangée arrête tous les rouleaux d'un coup.
                    rowLayout.setOnClickListener { rouleaux.toList().forEach { it.finir() } }
                    gridBoard.addView(rowLayout)
                    return@forEachIndexed
                }
                row.letters.forEachIndexed { index, letter ->
                    val state = row.states[index]
                    val cadre = FrameLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(0, hauteur, 1f).apply {
                            if (index > 0) marginStart = dp(7f)
                        }
                        background = if (state == LetterState.EMPTY) TableDeJeu.creux(activity)
                                     else TableDeJeu.tuile(activity, state.color())
                        if (state != LetterState.EMPTY) contentDescription = descriptionCase(letter, state)
                    }
                    val lettre = TextView(activity).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
                        )
                        gravity = Gravity.CENTER
                        // La face de la tuile s'arrête 3 dp au-dessus de son bord.
                        setPadding(0, 0, 0, dp(3f))
                        text = letter?.toString()?.uppercase() ?: ""
                        textSize = 24f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(state.encre())
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    }
                    cadre.addView(lettre)
                    state.marque()?.let { signe ->
                        cadre.addView(TextView(activity).apply {
                            text = signe
                            textSize = 10f
                            setTextColor(state.encre())
                            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                            layoutParams = FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                                Gravity.TOP or Gravity.END
                            ).apply { topMargin = dp(1f); marginEnd = dp(5f) }
                        })
                    }
                    if (enCours) ligneEnCours += cadre to lettre
                    rowLayout.addView(cadre)
                }
                gridBoard.addView(rowLayout)
            }
            majLigneEnCours()
        }

        /** Ce que TalkBack dit d'une tuile jouée : la lettre et sa place. */
        private fun descriptionCase(lettre: Char?, etat: LetterState): String? {
            val l = lettre?.uppercaseChar() ?: return null
            val place = when (etat) {
                LetterState.CORRECT -> getString(R.string.wuertriet_lettre_juste)
                LetterState.PRESENT -> getString(R.string.wuertriet_lettre_presente)
                LetterState.ABSENT -> getString(R.string.wuertriet_lettre_absente)
                LetterState.EMPTY -> return l.toString()
            }
            return "$l, $place"
        }

        /**
         * Écrit dans la rangée en cours ce que le champ invisible contient :
         * une tuile blanche cernée de vert par lettre, le creux ensuite.
         * Ne touche qu'à ces cinq cases, jamais à la grille : des rouleaux
         * qui tournent ailleurs ne sont pas interrompus.
         */
        private fun majLigneEnCours() {
            if (ligneEnCours.isEmpty() || !::editGuess.isInitialized) return
            val ctx = context ?: return
            val saisie = editGuess.text.toString().trim().uppercase()
            ligneEnCours.forEachIndexed { i, (cadre, lettre) ->
                val c = saisie.getOrNull(i)
                lettre.text = c?.toString() ?: ""
                lettre.setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                cadre.background = if (c != null) TableDeJeu.tuile(
                    ctx, Color.WHITE, Color.parseColor("#E0D9CC"), contour = Color.parseColor(Encres.VERT)
                ) else TableDeJeu.creux(ctx)
            }
        }

        /** Toucher le tapis ouvre le clavier du téléphone sur le champ invisible. */
        private fun ouvrirLeClavier() {
            if (gameOver || !::editGuess.isInitialized) return
            editGuess.requestFocus()
            (context?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)
                ?.showSoftInput(editGuess, InputMethodManager.SHOW_IMPLICIT)
        }

        /** Le compteur d'essais et sa barre. */
        private fun majEssais() {
            tvAttempts.text = getString(
                R.string.sa_essai,
                minOf(currentAttempt + 1, WuertrietData.MAX_ATTEMPTS),
                WuertrietData.MAX_ATTEMPTS
            )
            barreEssais.progress = currentAttempt
        }

        /** Les règles, derrière le « ? » de l'en-tête. */
        private fun texteDesRegles(): String =
            getString(R.string.sa_devine_le_mot_luxembourgeois_de, WuertrietData.WORD_LENGTH, WuertrietData.MAX_ATTEMPTS) +
                "\n\n" + getString(R.string.niveaux_regle) +
                "\n\n" + getString(R.string.wuertriet_indice_regle) +
                "\n\n" + getString(R.string.etoiles_regle_essais) +
                "\n\n" + getString(R.string.bonus_regle_brillant)

        /**
         * Lance les rouleaux de la rangée qui vient d'être dessinée : ils
         * s'arrêtent de gauche à droite, chacun avec le tic d'une lettre
         * posée. Une rangée gagnante finit par un chenillard (la vague passe
         * deux fois) et le son d'un mot trouvé. [apres] suit le dernier arrêt.
         */
        private fun faireTourner(gagne: Boolean, apres: () -> Unit) {
            val tournants = rouleaux.toList()
            if (tournants.isEmpty()) {
                apres()
                return
            }
            var arretes = 0
            // Les lettres bien placées montent la gamme, une note chacune
            // (71.5.0) ; les autres gardent le tic d'une lettre posée.
            val etats = rows.getOrNull(currentAttempt - 1)?.states.orEmpty()
            var justes = 0
            tournants.forEachIndexed { rang, rouleau ->
                rouleau.lancer(Rouleaux.duree(rang)) {
                    if (etats.getOrNull(rang) == LetterState.CORRECT) {
                        Sensations.jouer(rouleau, Sensations.Geste.LETTRE_JUSTE, (justes++).toFloat())
                    } else {
                        Sensations.jouer(rouleau, Sensations.Geste.LETTRE)
                    }
                    arretes++
                    if (arretes == tournants.size) {
                        // Le son de la victoire part avec la fin de partie,
                        // une fois le brillant tiré (63.0.0) : voir [endGame].
                        if (gagne) {
                            for (tour in 0..1) {
                                rouleau.postDelayed({
                                    if (rouleau.isAttachedToWindow) {
                                        com.example.kreyolkeyboard.crossword.Fanfare.vague(tournants, true)
                                    }
                                }, 220L + tour * 420L)
                            }
                        }
                        apres()
                    }
                }
            }
        }

        /** Ce qui attendait l'arrêt des rouleaux : la légende des lettres, puis la fin de partie. */
        private fun apresRouleaux() {
            if (!isAdded) return
            afficherLegende()
            memoire.finEnAttente?.let { gagne ->
                memoire.finEnAttente = null
                endGame(gagne)
            }
        }

        /** Après une rotation : la même grille d'essais, la même légende. */
        private fun reprendre() {
            Pochette.rafraichir(boutonCarnet, requireActivity())
            majSerie()
            renderBoard()
            editGuess.isEnabled = !gameOver
            btnSubmit.isEnabled = !gameOver
            tvToucher.visibility = if (gameOver) View.GONE else View.VISIBLE
            majEssais()
            majIndice()
            afficherLegende()
            // Les rouleaux tournaient quand l'écran a tourné : la fin de
            // partie qu'ils attendaient se joue maintenant.
            memoire.finEnAttente?.let { gagne ->
                memoire.finEnAttente = null
                endGame(gagne)
            }
        }

        private fun startNewGame() {
            val activity = requireActivity()
            targetWord = WuertrietData.pickRandomWord(activity, memoire.difficulte)
            currentAttempt = 0
            gameOver = false
            memoire.finEnAttente = null
            memoire.finComptee = false
            memoire.gain = null
            jaugeRare.nouvelle()
            memoire.brillant = false
            memoire.indicePris = false
            majSerie()
            letterBestState.clear()
            enleverPochette()
            Pochette.rafraichir(boutonCarnet, activity)
            rows.clear()
            repeat(WuertrietData.MAX_ATTEMPTS) {
                rows.add(
                    WuertrietRow(
                        letters = List(WuertrietData.WORD_LENGTH) { null },
                        states = List(WuertrietData.WORD_LENGTH) { LetterState.EMPTY }
                    )
                )
            }
            renderBoard()
            editGuess.setText("")
            editGuess.isEnabled = true
            btnSubmit.isEnabled = true
            majEssais()
            majIndice()
            tvToucher.visibility = View.VISIBLE
            legendContainer.removeAllViews()
            montrerLegende()
            effacerMessage()
            venuDUneSuggestion = false
        }

        private fun submitGuess() {
            if (gameOver) return
            val activity = requireActivity()
            val saisie = editGuess.text.toString().trim()
            val guess = saisie.lowercase()

            if (guess.isEmpty()) {
                afficherMessage(getString(R.string.sa_votre_mot_de_lettres, WuertrietData.WORD_LENGTH))
                return
            }
            if (guess.length != WuertrietData.WORD_LENGTH || !guess.all { it.isLetter() }) {
                // Le champ est vidé avant le message : le texte qui change
                // efface le message précédent, celui-ci y compris.
                val pastille = venuDUneSuggestion
                editGuess.setText("")
                var message = getString(
                    R.string.sa_wuertriet_pas_la_longueur, saisie, WuertrietData.WORD_LENGTH
                )
                if (pastille) {
                    message += "\n" + getString(
                        R.string.sa_wuertriet_suggestion_longueur, WuertrietData.WORD_LENGTH
                    )
                }
                afficherMessage(message)
                return
            }
            if (!WuertrietData.isValidWord(activity, guess)) {
                // Le mot reste dans le champ : il a la bonne longueur, une
                // lettre à changer suffit peut-être.
                view?.let { Sensations.jouer(it, Sensations.Geste.ESSAI_RATE) }
                afficherMessage(getString(R.string.sa_wuertriet_inconnu, saisie))
                return
            }
            effacerMessage()
            venuDUneSuggestion = false

            val states = WuertrietData.evaluateGuess(targetWord, guess)
            val rang = currentAttempt
            rows[rang] = WuertrietRow(guess.toList(), states)
            updateLegend(guess, states)

            val won = states.all { it == LetterState.CORRECT }
            currentAttempt++

            // Tout est décidé avant que rien ne tourne : les couleurs, la
            // légende, la fin de partie. Les rouleaux ne font que le montrer.
            val fin: Boolean? = when {
                won -> true
                currentAttempt >= WuertrietData.MAX_ATTEMPTS -> false
                else -> null
            }
            if (fin != null) {
                gameOver = true
                memoire.finEnAttente = fin
                editGuess.isEnabled = false
                btnSubmit.isEnabled = false
                majIndice()
            } else {
                editGuess.setText("")
                majEssais()
            }
            if (fin != null) tvToucher.visibility = View.GONE

            if (Pochette.animationsReduites(activity)) {
                renderBoard()
                // Un essai qui ne gagne pas n'est pas une faute : il renseigne.
                // Il a donc le tic d'une lettre posée. Le mot trouvé sonne
                // avec la fin de partie, une fois le brillant tiré.
                if (!won) view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
                apresRouleaux()
            } else {
                renderBoard(enRouleaux = rang)
                val mot = targetWord
                faireTourner(won) { if (isAdded && targetWord == mot) apresRouleaux() }
            }
        }

        /** Le bouton de l'indice : éteint une fois pris, ou la partie finie. */
        private fun majIndice() {
            if (!::btnIndice.isInitialized) return
            val reste = if (memoire.indicePris) 0 else INDICES
            btnIndice.text = getString(R.string.wuertsich_indice, reste)
            val actif = reste > 0 && !gameOver
            btnIndice.isEnabled = actif
            btnIndice.alpha = if (actif) 1f else 0.5f
        }

        /**
         * L'indice (71.5.0) : la première lettre du mot passe au vert dans
         * les lettres jouées, s'écrit en tête de la rangée en cours, et une
         * ligne la nomme. Un son à part, celui des autres indices.
         */
        private fun prendreIndice() {
            if (memoire.indicePris || gameOver || targetWord.isEmpty()) return
            memoire.indicePris = true
            val premiere = targetWord.first()
            letterBestState[premiere] = LetterState.CORRECT
            view?.let { Sensations.jouer(it, Sensations.Geste.INDICE) }
            if (editGuess.text.isNullOrEmpty()) {
                editGuess.setText(premiere.toString())
                editGuess.setSelection(editGuess.text.length)
            }
            afficherLegende()
            majIndice()
            afficherMessage(getString(R.string.wuertriet_indice_donne, premiere.uppercaseChar().toString()))
            ligneEnCours.firstOrNull()?.first?.let {
                if (!Pochette.animationsReduites(requireContext())) com.example.kreyolkeyboard.table.Gerbe.sauter(it)
            }
            ouvrirLeClavier()
        }

        /**
         * Le mot trouvé fêté sur la grille (71.5.0, comme Wuertsich) : une
         * gerbe jaillit de la rangée gagnante, et l'étiquette « mot · sens »
         * surgit au-dessus d'elle et monte en s'effaçant.
         */
        private fun celebrer(rang: Int, forme: String) {
            val ctx = context ?: return
            if (Pochette.animationsReduites(ctx)) return
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
            val rangee = gridBoard.getChildAt(rang) ?: return
            gridBoard.post {
                if (!isAdded) return@post
                val o = IntArray(2).also { rangee.getLocationInWindow(it) }
                val cx = o[0] + rangee.width / 2f
                val cy = o[1] + rangee.height / 2f
                val vert = Color.parseColor(Encres.VERT)
                com.example.kreyolkeyboard.table.Gerbe.lancer(
                    hote, cx, cy, com.example.kreyolkeyboard.table.Gerbe.couleursJuste(vert)
                )
                val glose = TranslationDictionary.traduire(ctx, targetWord) ?: return@post
                val texte = SpannableStringBuilder(forme).apply {
                    setSpan(StyleSpan(Typeface.BOLD), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    val debut = length
                    append(" · ").append(glose)
                    setSpan(ForegroundColorSpan(Color.parseColor(TableDeJeu.ENCRE)), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                val d = resources.displayMetrics.density
                com.example.kreyolkeyboard.table.Gerbe.etiquette(hote, cx, o[1] - 14 * d, texte, vert, vert)
            }
        }

        private fun afficherMessage(message: String) {
            tvMessage.text = message
            tvMessage.visibility = View.VISIBLE
        }

        private fun effacerMessage() {
            if (tvMessage.visibility != View.GONE) {
                tvMessage.text = ""
                tvMessage.visibility = View.GONE
            }
        }

        private fun updateLegend(guess: String, states: List<LetterState>) {
            val activity = requireActivity()
            guess.forEachIndexed { index, letter ->
                val newState = states[index]
                val existing = letterBestState[letter]
                if (existing == null || statePriority(newState) > statePriority(existing)) {
                    letterBestState[letter] = newState
                }
            }
            // La légende ne s'affiche qu'à l'arrêt des rouleaux
            // ([apresRouleaux]) : elle donnerait les couleurs avant eux.
        }

        private fun afficherLegende() {
            val activity = requireActivity()
            legendContainer.removeAllViews()
            val dp = { v: Float -> TableDeJeu.dp(activity, v) }
            montrerLegende()
            letterBestState.entries.sortedBy { it.key }.forEach { (letter, state) ->
                // De petites tuiles, aux couleurs et à l'encre de la grille.
                val chip = TextView(activity).apply {
                    text = letter.toString().uppercase()
                    textSize = 14f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(state.encre())
                    background = TableDeJeu.tuile(activity, state.color(), rayon = 6f)
                    gravity = Gravity.CENTER
                    minWidth = dp(30f)
                    setPadding(dp(8f), dp(5f), dp(8f), dp(8f))
                    contentDescription = descriptionCase(letter, state)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { marginEnd = dp(5f) }
                }
                legendContainer.addView(chip)
            }
        }

        /** La rangée des lettres jouées n'a pas de titre seul : elle attend le premier essai. */
        private fun montrerLegende() {
            (legendContainer.parent?.parent as? View)?.visibility =
                if (letterBestState.isEmpty()) View.GONE else View.VISIBLE
        }

        private fun statePriority(state: LetterState): Int = when (state) {
            LetterState.CORRECT -> 3
            LetterState.PRESENT -> 2
            LetterState.ABSENT -> 1
            LetterState.EMPTY -> 0
        }

        /**
         * La fin de partie.
         *
         * **Une seule carte est en jeu, et elle ne se gagne qu'en trouvant.**
         * Un mot perdu a été montré, pas deviné : il donne sa traduction — ce
         * que le jeu enseigne — mais pas sa carte. C'est la même règle que la
         * « Solution » de Kräizwuert.
         */
        private fun endGame(won: Boolean) {
            editGuess.isEnabled = false
            btnSubmit.isEnabled = false

            val mot = targetWord
            // La grille est en minuscules, la carte prend la forme du
            // dictionnaire : « Affer », pas une seconde carte « affer ».
            val forme = WuertrietData.formeCanonique(requireContext(), mot)
            val neuve = won && Carnet.ajouter(requireContext(), forme, JeuCarte.WUERTRIET)
            // Un seul geste pour le mot trouvé, au cran le plus haut (63.0.0) :
            // le brillant est un grand moment, trois étoiles un palier. Un
            // mot manqué ne fait rien.
            if (compterLaFin(won, forme) && won) {
                view?.let { Sensations.jouer(it, gesteDeVictoire()) }
                celebrer(currentAttempt - 1, forme)
            }
            if (won) Pochette.rafraichir(boutonCarnet, requireContext())
            majIndice()

            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.WUERTRIET,
                formes = if (won) listOf(forme) else emptyList(),
                neuves = if (neuve) setOf(forme) else emptySet(),
                encoreValide = { targetWord == mot },
                surVue = { pochette = it },
                surFin = { if (isAdded && targetWord == mot) montrerLeBilan(won) }
            )
        }

        private fun montrerLeBilan(won: Boolean) {
            jaugeRare.relacher()
            val ctx = requireContext()
            // Le mot n'a été montré à personne pendant la partie : la fin est
            // le seul moment où sa traduction peut être donnée sans livrer la
            // réponse. C'est là que le jeu apprend quelque chose. Il retombe
            // avec son sens sous les cases (71.5.0).
            val forme = WuertrietData.formeCanonique(ctx, targetWord)
            val glose = TranslationDictionary.traduire(ctx, targetWord)
            val lignes = mutableListOf(
                if (won) resources.getQuantityString(R.plurals.trouve_en_essais, currentAttempt, currentAttempt, forme)
                else getString(R.string.sa_le_mot_etait, forme)
            )
            if (memoire.brillant) lignes += getString(R.string.bonus_brillant, forme)
            // Les chiffres de la partie (71.5.0, comme Wuertlück) : les
            // essais, la série en cours, l'indice pris. Le record de série a
            // sa pastille.
            val serie = memoire.serie
            val cases = listOf(
                BilanPartie.Case(
                    if (won) "$currentAttempt / ${WuertrietData.MAX_ATTEMPTS}" else "–",
                    getString(R.string.bilan_essais)
                ),
                BilanPartie.Case((serie?.longueur ?: 0).toString(), getString(R.string.bilan_serie)),
                BilanPartie.Case((if (memoire.indicePris) 1 else 0).toString(), getString(R.string.bilan_indices))
            )
            BilanPartie.montrer(
                context = ctx,
                titre = if (won) getString(R.string.sa_bravo) else getString(R.string.sa_domaj),
                message = lignes.joinToString("\n"),
                score = null,
                sur = null,
                mots = listOf(BilanPartie.Mot(forme, glose)),
                etoiles = if (won) memoire.etoiles else null,
                record = serie?.let { it.nouveauRecord && it.longueur > 1 } ?: false,
                cases = cases,
                badgeRecord = true,
                confettis = won && memoire.etoiles >= 1,
                gain = memoire.gain,
                gainNiveau = getString(memoire.difficulte.label),
                rejouer = { startNewGame() }
            )
        }

        private val cleSerie = "wuertriet"

        /** La série en cours et son record, sous le titre ; le niveau et ses étoiles, au-dessus. */
        private fun majSerie() {
            val ctx = context ?: return
            BarreDeNiveaux.marquer(ligneDifficulte, memoire.difficulte, Color.parseColor(Encres.VERT), cleSerie)
            val s = Etoiles.serie(ctx, cleSerie)
            tvSerie.text = getString(R.string.serie_en_cours, s.longueur, s.record)
        }

        /**
         * Compte la fin une seule fois : les étoiles selon les essais, la
         * série, et le tirage du brillant pour un mot trouvé.
         */
        private fun compterLaFin(won: Boolean, forme: String): Boolean {
            if (memoire.finComptee) return false
            val ctx = context ?: return false
            memoire.finComptee = true
            memoire.etoiles = Etoiles.pourEssais(currentAttempt, won)
            memoire.serie = Etoiles.noterSerie(ctx, cleSerie, won)
            val cle = BarreDeNiveaux.cle(cleSerie, memoire.difficulte)
            // Un seul mot par partie : une seule goutte, et le niveau monte avec elle.
            if (won) jaugeRare.avancer(0) { gridBoard.getChildAt(currentAttempt - 1)?.let { JaugeEnJeu.boite(it) } }
            memoire.gain = jaugeRare.finir(JaugeRare.sources(cle, memoire.etoiles)) {
                Etoiles.noter(ctx, cle, memoire.etoiles)
            }
            memoire.brillant = won && BonusSurprise.tirerBrillantSeul(hasard) && Carnet.faireBriller(ctx, forme)
            majSerie()
            return true
        }

        /** Le geste d'un mot trouvé : le brillant, trois étoiles, ou le mot seul. */
        private fun gesteDeVictoire(): Sensations.Geste = when {
            memoire.brillant -> Sensations.Geste.GRAND_MOMENT
            memoire.etoiles >= Etoiles.MAX -> Sensations.Geste.PALIER
            else -> Sensations.Geste.MOT_TROUVE
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }

        override fun onDestroyView() {
            super.onDestroyView()
            enleverPochette()
            rootView = null
        }
    }

    // Fragment pour le Wuertlück : une phrase authentique dont un mot manque,
    // et quatre propositions. Les phrases, la réponse et les leurres viennent
    // tels quels de l'actif ; ce fragment ne fait que présenter et compter.
    class ClozeFragment : Fragment() {
        private var rootView: ScrollView? = null

        private lateinit var tvScore: TextView

        /** L'objectif du niveau à thème du chemin, s'il y en a un en cours. */
        private var tvObjectif: TextView? = null
        private lateinit var tvProgress: TextView
        /** La manche en perles, une par question (70.5.0). */
        private lateinit var perles: com.example.kreyolkeyboard.table.Perles
        private lateinit var tvSentence: TextView
        private lateinit var tvSource: TextView
        private lateinit var tvFeedback: TextView
        private lateinit var optionsContainer: LinearLayout
        private lateinit var btnNext: Button
        private lateinit var difficultyRow: LinearLayout
        private lateinit var jaugeCombo: JaugeCombo
        private lateinit var btnJoker: Button
        /** L'aide à l'oreille : la phrase lue, contre un mot à 1 point. */
        private lateinit var btnEcouter: Button
        /** Le même 🔊, libre, à côté de la phrase une fois la réponse donnée. */
        private lateinit var btnEcouterPause: Button
        /** Y a-t-il un réseau ? Suivi tant que l'écran est là, pour les deux 🔊. */
        private var reseau: com.example.kreyolkeyboard.stt.ReseauDictee? = null
        private var enLigne = true
        private var pastilleCri: View? = null

        /** Le hasard du bonus surprise ; les captures le remplacent par un tirage écrit d'avance. */
        internal var hasard: kotlin.random.Random = kotlin.random.Random.Default

        private val optionButtons = mutableListOf<Button>()

        /**
         * Les quatre tuiles de bois de la manche (70.5.0) : on les glisse
         * dans le trou de la phrase ou on les touche. Les boutons d'avant
         * ([optionButtons]) ne servent plus qu'à « Encore un coup ».
         */
        private val tuiles = mutableListOf<Button>()
        private lateinit var grilleTuiles: LinearLayout
        private lateinit var carteDePhrase: LinearLayout
        private lateinit var tapis: LinearLayout

        /** Le mot retrouvé et son sens, sous la phrase, une fois la question réussie. */
        private lateinit var tvGlose: TextView

        /**
         * La pause d'après la bonne réponse (78.0.0) : la phrase traduite
         * sous la phrase, la pile des phrases lues et le décompte.
         */
        private lateinit var panneauTraduction: LinearLayout
        private lateinit var tvLangueTraduction: TextView
        private lateinit var tvTraduction: TextView
        private lateinit var tvAideMots: TextView
        private lateinit var rangPile: LinearLayout
        private lateinit var pile: com.example.kreyolkeyboard.table.PileDePhrases
        private lateinit var tvPile: TextView
        private lateinit var tvDecompte: TextView
        private var motsTouchables: List<PauseTraduction.MotTouchable> = emptyList()
        /** Où l'écran était défilé avant la pause, pour y revenir. */
        private var defilementAvantPause: Int? = null

        /** Le trou de la phrase en cours, et sa place dans le texte. */
        private var trou: com.example.kreyolkeyboard.table.Trou? = null
        private var debutTrou = 0

        /** Une tuile vole vers le trou, ou la phrase suivante arrive : on attend. */
        private var enVol = false
        private var enTransition = false

        /** La question suivante, programmée après une bonne réponse. */
        private var avance: Runnable? = null

        /**
         * Ce qui doit survivre à une rotation : la manche, la question en
         * cours, le score et la réponse déjà donnée. Même raison que pour
         * Kräizwuert, voir [CrosswordFragment.Partie].
         */
        class Partie : androidx.lifecycle.ViewModel() {
            var round: List<ClozeQuestion> = emptyList()
            var questionIndex = 0
            var score = 0
            var answered = false
            /** La proposition touchée à la question en cours, -1 avant. */
            var choisi = -1
            var difficulty = ClozeDifficulty.NORMALE
            val gagnes = mutableListOf<String>()
            val neuves = mutableSetOf<String>()
            /** La série de bonnes réponses et les points de la manche. */
            var combo = Combo.Etat()
            /** Ce que la question en cours a rapporté de plus : carte, bonus. */
            var annonces: List<String> = emptyList()
            /** Les questions manquées de la manche, dans l'ordre. */
            val manquees = mutableListOf<Int>()
            /** Où en est la manche : voir [EncoreUnCoup.Etape]. */
            var etape = EncoreUnCoup.Etape.MANCHE
            var encoreJoue = false
            /** Le mot de carnet d'« Encore un coup », son sens et les sens proposés. */
            var motRevise = ""
            var sensJuste = ""
            var sensProposes: List<String> = emptyList()
            var revisionReussie = false
            /** Les propositions de la question rejouée, remélangées. */
            var rattrapage: List<String> = emptyList()
            /** La fin de manche est comptée : étoiles, record et bouquet final. */
            var finComptee = false
            /** Ce que la partie finie a versé dans la jauge des cartes rares. */
            var gain: JaugeRare.Gain? = null
            var etoiles = 0
            var bouquet = 0
            var record = false
            /** Le joker est en main ; [retirees] : les propositions qu'il a retirées à la question en cours. */
            var joker = false
            var retirees: List<Int> = emptyList()
            /** La phrase en cours a été écoutée avant la réponse : le mot vaut 1 point. */
            var ecoute = false
            /** Les tuiles déjà essayées à la question en cours, qui ne sont pas entrées. */
            val essais = mutableListOf<Int>()
            /** Une perle par question : ce que la question a donné. */
            val perles = mutableListOf<com.example.kreyolkeyboard.table.Perles.Etat>()
            /** La plus longue série de la manche, pour le bilan (70.7.0). */
            var serieMax = 0
            /** Le joueur a touché la phrase pendant la pause : le décompte ne repart pas. */
            var tempsArrete = false
            /** Le mot touché pendant la pause (rang dans les mots touchables), -1 : la réponse. */
            var motTouche = -1
            /** Les tuiles posées qui ne sont pas entrées, pour la précision du bilan (70.7.0). */
            var ratees = 0
        }

        private val memoire by lazy {
            androidx.lifecycle.ViewModelProvider(this)[Partie::class.java]
        }

        private var round: List<ClozeQuestion>
            get() = memoire.round
            set(valeur) { memoire.round = valeur }
        private var questionIndex: Int
            get() = memoire.questionIndex
            set(valeur) { memoire.questionIndex = valeur }
        private var score: Int
            get() = memoire.score
            set(valeur) { memoire.score = valeur }
        private var answered: Boolean
            get() = memoire.answered
            set(valeur) { memoire.answered = valeur }
        private var difficulty: ClozeDifficulty
            get() = memoire.difficulty
            set(valeur) { memoire.difficulty = valeur }
        private var combo: Combo.Etat
            get() = memoire.combo
            set(valeur) { memoire.combo = valeur }

        private lateinit var boutonCarnet: TextView
        private lateinit var jaugeRare: JaugeEnJeu

        /** Les mots retrouvés dans la phrase pendant la manche. */
        private val gagnes get() = memoire.gagnes
        private val neuves get() = memoire.neuves
        private var pochette: View? = null

        /** La couleur de Wuertlück qui porte du texte : 5,11:1 sous du blanc. */
        private val couleurJeu = Color.parseColor(Encres.ORANGE)
        /** Une proposition qu'on peut toucher : tuile blanche, encre noire. */
        private val couleurNeutre = Color.WHITE
        private val couleurJuste = Color.parseColor(Encres.VERT)
        // Rouge foncé : 5,62:1 sous du blanc, 5,31:1 en texte sur le papier.
        private val couleurFausse = Color.parseColor("#C62828")
        /** Une proposition éteinte : un creux, encre atténuée. */
        private val couleurInerte = Color.parseColor(TableDeJeu.CREUX)

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            // Un niveau du chemin s'ouvre à sa difficulté.
            if (savedInstanceState == null) com.example.kreyolkeyboard.chemin.Chemin
                .difficulteDemandee(requireContext(), "wuertlueck")?.let { difficulty = ClozeDifficulty.fromLevel(it) }
            val activity = requireActivity() as SettingsActivity
            val dp = { v: Float -> TableDeJeu.dp(activity, v) }

            rootView = ScrollView(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                // La table de jeu commune (70.0.0) : le papier, le tapis
                // orange, la phrase en carte blanche, les propositions en tuiles.
                setBackgroundColor(Color.parseColor(TableDeJeu.PAPIER))
                isFillViewport = true

                val mainLayout = LinearLayout(activity).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(16f), dp(4f), dp(16f), dp(16f))

                    // L'en-tête commun : les règles et la nouvelle partie
                    // passent en icônes, la carte des règles disparaît du bas.
                    boutonCarnet = Pochette.bouton(this@ClozeFragment, couleurJeu, petit = true)
                    addView(TableDeJeu.enTete(
                        activity, "📝 Wuertlück", couleurJeu, boutonCarnet,
                        regles = { TableDeJeu.montrerRegles(activity, texteDesRegles()) },
                        nouvelle = { startNewRound() },
                        retour = retourAuHub(this@ClozeFragment)
                    ).also { jaugeRare = JaugeEnJeu(this@ClozeFragment, it) })

                    // Choix de la difficulté : elle porte sur la fréquence du
                    // mot masqué, pas sur le nombre de propositions. Trois
                    // segments dans une pilule, l'actif en orange.
                    difficultyRow = TableDeJeu.segments(activity)
                    ClozeDifficulty.values().forEach { niveau ->
                        val bouton = TableDeJeu.segment(activity).apply {
                            setText(niveau.label)
                            tag = niveau
                            setOnClickListener {
                                difficulty = niveau
                                startNewRound()
                            }
                        }
                        difficultyRow.addView(bouton)
                    }
                    addView(difficultyRow)

                    // La question en cours à gauche, le score à droite, la barre entre les deux.
                    tvProgress = TextView(activity).apply {
                        text = getString(R.string.sa_question_2, ClozeData.QUESTIONS_PER_ROUND)
                        textSize = 13f
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                        maxLines = 1
                    }
                    perles = com.example.kreyolkeyboard.table.Perles(activity, couleurJeu)
                    tvScore = TextView(activity).apply {
                        text = "0 / ${ClozeData.QUESTIONS_PER_ROUND}"
                        textSize = 14f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                        maxLines = 1
                    }
                    addView(TableDeJeu.ligneProgression(activity, tvProgress, perles, tvScore))

                    // Le combo : les bonnes réponses d'affilée font monter
                    // les points, et la cinquième donne une carte en plus.
                    jaugeCombo = JaugeCombo(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(8f) }
                    }
                    addView(jaugeCombo)

                    // Les chances du bonus surprise, toujours à l'écran :
                    // un tirage dont on ne dit pas les chances n'est pas
                    // permis (GAMIFICATION-CARNET.md §10). En une puce.
                    addView(TableDeJeu.puceChance(
                        activity,
                        getString(
                            R.string.bonus_chances,
                            BonusSurprise.Lot.BRILLANT.surN,
                            BonusSurprise.Lot.CARTE.surN,
                            BonusSurprise.Lot.DOUBLE.surN
                        )
                    ))

                    tvObjectif = CheminEnJeu.ligne(activity).also { addView(it) }

                    // Le tapis : la phrase en carte blanche, le joker, puis
                    // les quatre propositions en tuiles.
                    tapis = LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(10f) }
                        TableDeJeu.poserTapis(this, couleurJeu)
                        // Une tuile qui vole vers le trou sort de sa grille : rien ne la rogne.
                        clipChildren = false
                        clipToPadding = false
                        // Pendant la pause, toucher la table arrête le décompte.
                        setOnClickListener { arreterLeTemps() }

                        val sentenceCard = LinearLayout(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { bottomMargin = dp(12f) }
                            orientation = LinearLayout.VERTICAL
                            setPadding(dp(16f), dp(16f), dp(16f), dp(12f))
                            TableDeJeu.carte(this)

                            tvSentence = TextView(activity).apply {
                                layoutParams = LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                )
                                textSize = 20f
                                setLineSpacing(0f, 1.45f)
                                setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                                // Le trou déborde de sa ligne de texte : sans cette place,
                                // la vue le rogne sur la première et la dernière ligne.
                                setPadding(0, dp(3f), 0, dp(6f))
                            }
                            addView(tvSentence)

                            // La source est affichée par phrase : les deux corpus
                            // sont sous licence Creative Commons et exigent la
                            // citation de leurs auteurs.
                            tvSource = TextView(activity).apply {
                                layoutParams = LinearLayout.LayoutParams(
                                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                                )
                                textSize = 12f
                                setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                            }
                            btnEcouterPause = TableDeJeu.boutonJoker(activity).apply {
                                minWidth = 0
                                minimumWidth = 0
                                visibility = View.GONE
                                setOnClickListener { ecouterLaPhrase(it) }
                            }
                            addView(LinearLayout(activity).apply {
                                orientation = LinearLayout.HORIZONTAL
                                gravity = Gravity.CENTER_VERTICAL
                                layoutParams = LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                ).apply { topMargin = dp(10f) }
                                addView(tvSource)
                                addView(btnEcouterPause, LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.WRAP_CONTENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                ).apply { marginStart = dp(8f) })
                            })

                            // La phrase miroir (78.0.0) : la traduction entière
                            // sous la phrase, sur le bleu pâle de l'autre langue.
                            tvLangueTraduction = TextView(activity).apply {
                                textSize = 12f
                                letterSpacing = 0.1f
                                isAllCaps = true
                                setTypeface(null, Typeface.BOLD)
                                setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                            }
                            tvTraduction = TextView(activity).apply {
                                textSize = 20f
                                setLineSpacing(0f, 1.15f)
                                setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                                setPadding(0, dp(4f), 0, 0)
                            }
                            panneauTraduction = LinearLayout(activity).apply {
                                orientation = LinearLayout.VERTICAL
                                layoutParams = LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                ).apply { topMargin = dp(10f); bottomMargin = dp(4f) }
                                setPadding(dp(12f), dp(10f), dp(12f), dp(12f))
                                background = PauseTraduction.fondDeLaTraduction(activity)
                                visibility = View.GONE
                                addView(tvLangueTraduction)
                                addView(tvTraduction)
                            }
                            addView(panneauTraduction)
                        }
                        carteDePhrase = sentenceCard
                        sentenceCard.setOnClickListener { arreterLeTemps() }
                        addView(sentenceCard)

                        // Le mot retrouvé et son sens : la récompense est la leçon.
                        tvGlose = TextView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { gravity = Gravity.CENTER_HORIZONTAL; bottomMargin = dp(12f) }
                            textSize = 15f
                            gravity = Gravity.CENTER
                            setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                            setPadding(dp(14f), dp(6f), dp(14f), dp(6f))
                            background = android.graphics.drawable.GradientDrawable().apply {
                                cornerRadius = dp(16f).toFloat()
                                setColor(Color.WHITE)
                                setStroke(dp(1f), Color.parseColor(TableDeJeu.FILET))
                            }
                            visibility = View.INVISIBLE
                        }
                        addView(tvGlose)

                        tvAideMots = TextView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { bottomMargin = dp(12f) }
                            setText(R.string.pause_toucher_mot)
                            textSize = 14f
                            gravity = Gravity.CENTER
                            setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                            visibility = View.GONE
                        }
                        addView(tvAideMots)

                        // La pile des phrases lues, à la place des tuiles.
                        pile = com.example.kreyolkeyboard.table.PileDePhrases(activity)
                        tvPile = TextView(activity).apply {
                            textSize = 14f
                            setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                        }
                        rangPile = LinearLayout(activity).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER
                            visibility = View.GONE
                            addView(pile, LinearLayout.LayoutParams(dp(44f), dp(44f)).apply { marginEnd = dp(10f) })
                            addView(tvPile)
                        }
                        addView(rangPile)

                        // Les quatre tuiles de bois, deux par deux, sous le pouce.
                        // Elles se dessinent au-dessus de la carte de la phrase,
                        // qui a son élévation : sans quoi la tuile volerait dessous.
                        grilleTuiles = LinearLayout(activity).apply {
                            orientation = LinearLayout.VERTICAL
                            clipChildren = false
                            clipToPadding = false
                            translationZ = dp(4f).toFloat()
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { bottomMargin = dp(12f) }
                        }
                        repeat(4) { position ->
                            val tuile = TableDeJeu.tuileBois(activity)
                            com.example.kreyolkeyboard.table.Glisser.brancher(
                                tuile,
                                cible = { boiteDuTrou() },
                                survol = { vise -> trou?.let { it.vise = vise; tvSentence.invalidate() } },
                                poser = { poserTuile(position) },
                                actif = { peutJouer() },
                                prise = { view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) } }
                            )
                            tuiles.add(tuile)
                        }
                        addView(grilleTuiles)


                        // Les quatre propositions, une par ligne : les mots
                        // luxembourgeois composés sont longs, deux colonnes les
                        // couperaient.
                        optionsContainer = LinearLayout(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                            orientation = LinearLayout.VERTICAL
                        }
                        repeat(4) { position ->
                            val bouton = TableDeJeu.boutonProposition(activity).apply {
                                layoutParams = LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                ).apply { if (position < 3) bottomMargin = dp(8f) }
                                setOnClickListener { onOptionChosen(position) }
                            }
                            optionButtons.add(bouton)
                            optionsContainer.addView(bouton)
                        }
                        addView(optionsContainer)

                        // Écouter la phrase : le mot caché s'y entend, il ne
                        // vaut donc plus qu'un point. Le bouton le dit avant.
                        btnEcouter = TableDeJeu.boutonJoker(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { topMargin = dp(2f); bottomMargin = dp(8f) }
                            setOnClickListener { ecouterLaPhrase(it) }
                        }
                        addView(btnEcouter)

                        // Le joker : gagné par un mot long ou une série de trois,
                        // il retire deux mauvaises réponses. Le bouton dit toujours
                        // comment le gagner.
                        btnJoker = TableDeJeu.boutonJoker(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { topMargin = dp(2f) }
                            setOnClickListener { utiliserJoker() }
                        }
                        addView(btnJoker)
                    }
                    addView(tapis)

                    // Le verdict, sur le papier : le vert y tient 4,84:1,
                    // le rouge 5,31:1 (sur le tapis, le vert tomberait à 4,58:1).
                    tvFeedback = TextView(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(8f) }
                        textSize = 14f
                        setTypeface(null, Typeface.BOLD)
                        gravity = Gravity.CENTER
                        visibility = View.GONE
                    }
                    addView(tvFeedback)

                    btnNext = TableDeJeu.boutonPlein(
                        activity, getString(R.string.sa_question_suivante), couleurJeu
                    ).apply {
                        visibility = View.INVISIBLE
                        background = PauseTraduction.fondDuBouton(activity, couleurJeu)
                        setOnClickListener { goToNextQuestion() }
                    }
                    addView(btnNext)

                    tvDecompte = TextView(activity).apply {
                        textSize = 14f
                        gravity = Gravity.CENTER
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                        setPadding(0, dp(6f), 0, 0)
                        visibility = View.GONE
                        // Il change chaque seconde : un lecteur d'écran n'a pas à le suivre.
                        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    }
                    addView(tvDecompte)
                }

                addView(mainLayout)

                post {
                    // Même précaution que les autres jeux : ce post() peut
                    // s'exécuter après un changement d'onglet.
                    if (isAdded) {
                        if (round.isEmpty()) startNewRound() else reprendre()
                    }
                }
            }

            return rootView!!
        }

        private fun startNewRound() {
            val activity = requireActivity()
            com.example.kreyolkeyboard.chemin.Chemin.nouvellePartie(activity)
            round = ClozeData.newRound(
                activity, difficulty, com.example.kreyolkeyboard.chemin.Chemin.themeDemande(activity, "wuertlueck")
            )
            CheminEnJeu.majLigne(tvObjectif, "wuertlueck")
            questionIndex = 0
            score = 0
            answered = false
            gagnes.clear()
            neuves.clear()
            combo = Combo.Etat()
            memoire.annonces = emptyList()
            memoire.manquees.clear()
            memoire.etape = EncoreUnCoup.Etape.MANCHE
            memoire.encoreJoue = false
            memoire.finComptee = false
            memoire.gain = null
            jaugeRare.nouvelle()
            memoire.joker = false
            memoire.retirees = emptyList()
            memoire.essais.clear()
            memoire.perles.clear()
            memoire.serieMax = 0
            memoire.ratees = 0
            repeat(round.size) { memoire.perles += com.example.kreyolkeyboard.table.Perles.Etat.A_VENIR }
            annulerAvance()
            com.example.kreyolkeyboard.carnet.FicheComplete.couperLeSon()
            enVol = false
            enTransition = false
            jaugeCombo.montrer(combo, anime = false)
            Fanfare.retirer(pastilleCri)
            enleverPochette()
            Pochette.rafraichir(boutonCarnet, activity)
            tvScore.text = "0 / ${ClozeData.QUESTIONS_PER_ROUND}"
            highlightDifficulty()

            if (round.isEmpty()) {
                showMissingAsset()
                return
            }
            renderQuestion()
        }

        /**
         * Après une rotation : la même question, et la réponse déjà donnée
         * reste affichée sans compter une seconde fois.
         */
        private fun reprendre() {
            Pochette.rafraichir(boutonCarnet, requireActivity())
            tvScore.text = "$score / ${round.size}"
            val choisi = memoire.choisi
            val annonces = memoire.annonces
            val retirees = memoire.retirees
            val essais = memoire.essais.toList()
            val ecoute = memoire.ecoute
            val tempsArrete = memoire.tempsArrete
            val motTouche = memoire.motTouche
            highlightDifficulty()
            if (!memoire.finComptee) jaugeRare.reprendre(pointsPromis())
            when (memoire.etape) {
                EncoreUnCoup.Etape.OFFRE -> {
                    jaugeCombo.montrer(combo, anime = false)
                    proposerEncoreUnCoup()
                    return
                }
                EncoreUnCoup.Etape.REVISION -> {
                    jaugeCombo.montrer(combo, anime = false)
                    montrerRevision()
                    if (choisi >= 0) { answered = true; memoire.choisi = choisi; verdictRevision(choisi) }
                    return
                }
                EncoreUnCoup.Etape.RATTRAPAGE -> {
                    jaugeCombo.montrer(combo, anime = false)
                    montrerRattrapage()
                    if (choisi >= 0) { answered = true; memoire.choisi = choisi; verdictRattrapage(choisi) }
                    return
                }
                EncoreUnCoup.Etape.MANCHE -> Unit
            }
            renderQuestion()
            memoire.retirees = retirees
            memoire.ecoute = ecoute
            memoire.essais += essais
            appliquerJoker()
            essais.forEach { tuiles.getOrNull(it)?.let { t -> TableDeJeu.peindreTuile(t, TableDeJeu.EtatTuile.ETEINTE) } }
            if (choisi >= 0) {
                answered = true
                memoire.choisi = choisi
                memoire.annonces = annonces
                jaugeCombo.montrer(combo, anime = false, annonces = annonces)
                montrerVerdict(choisi)
                memoire.tempsArrete = tempsArrete
                if (motTouche in motsTouchables.indices) { memoire.motTouche = motTouche; peindreLaPause() }
                programmerAvance()
            }
        }

        private fun highlightDifficulty() {
            val ctx = context ?: return
            for (i in 0 until difficultyRow.childCount) {
                val bouton = difficultyRow.getChildAt(i) as Button
                val actif = bouton.tag == difficulty
                // Le segment actif en orange, texte blanc (5,11:1).
                TableDeJeu.marquerSegment(bouton, actif, couleurJeu)
                // Le meilleur résultat de cette difficulté, en étoiles.
                val niveau = bouton.tag as ClozeDifficulty
                val record = Etoiles.record(ctx, cleEtoiles(niveau))
                bouton.text = getString(niveau.label) + if (record > 0) " " + Etoiles.texte(record) else ""
            }
        }

        private fun cleEtoiles(niveau: ClozeDifficulty) = "wuertlueck_" + niveau.name

        /** Ce que la partie promet à la jauge des cartes rares, si elle se finit. */
        private fun pointsPromis() = JaugeRare.pointsPour(cleEtoiles(difficulty), Etoiles.pour(score, round.size))

        /**
         * Compte la fin de manche une seule fois, même après une rotation :
         * le bouquet final s'ajoute aux points, les étoiles et le record
         * sont notés.
         */
        private fun compterLaFin() {
            if (memoire.finComptee) return
            val ctx = context ?: return
            memoire.finComptee = true
            memoire.bouquet = Etoiles.bouquet(combo.serie)
            combo = combo.copy(points = combo.points + memoire.bouquet)
            memoire.etoiles = Etoiles.pour(score, round.size)
            val cle = cleEtoiles(difficulty)
            memoire.gain = jaugeRare.finir(JaugeRare.sources(cle, memoire.etoiles)) {
                memoire.record = Etoiles.noter(ctx, cle, memoire.etoiles)
            }
            jaugeCombo.montrer(combo, anime = false)
            highlightDifficulty()
        }

        /**
         * Sans l'actif, le jeu ne se rabat pas sur des phrases de secours : il
         * le dit. Un jeu de dépannage jouable masquerait une livraison cassée.
         */
        private fun showMissingAsset() {
            tvSentence.text = getString(R.string.sa_les_phrases_du_wuertluck_ont)
            tvSource.text = ""
            tvProgress.text = ""
            tvFeedback.visibility = View.GONE
            btnNext.visibility = View.INVISIBLE
            optionButtons.forEach {
                it.visibility = View.GONE
            }
            grilleTuiles.visibility = View.GONE
            tvGlose.visibility = View.GONE
            fermerLaPause()
        }

        private fun renderQuestion() {
            val question = round[questionIndex]
            answered = false
            memoire.choisi = -1
            memoire.annonces = emptyList()
            jaugeCombo.montrer(combo, anime = false)

            memoire.essais.clear()
            annulerAvance()
            fermerLaPause()

            tvProgress.text = getString(R.string.sa_question, questionIndex + 1, round.size)
            tvSource.text = getString(R.string.sa_phrase_du_corpus, question.source)
            tvSentence.text = sentenceWithBlank(question)
            tvFeedback.visibility = View.GONE
            // Pas de bouton tant qu'on cherche : il vient avec la pause.
            btnNext.visibility = View.GONE
            tvGlose.visibility = View.INVISIBLE
            optionsContainer.visibility = View.GONE
            grilleTuiles.visibility = View.VISIBLE
            poserLesTuiles(question.options)
            majPerles()
            memoire.retirees = emptyList()
            memoire.ecoute = false
            majJoker()
        }

        /**
         * Pose les tuiles de [propositions] deux par deux, ou une par ligne
         * quand un mot dépasse 15 lettres (17 phrases sur 1 600) : un mot
         * composé coupé en deux ne se lirait plus.
         */
        private fun poserLesTuiles(propositions: List<String>) {
            val ctx = context ?: return
            val parLigne = if ((propositions.maxOfOrNull { it.length } ?: 0) > 15) 1 else 2
            grilleTuiles.removeAllViews()
            var ligne: LinearLayout? = null
            tuiles.forEachIndexed { i, tuile ->
                com.example.kreyolkeyboard.table.Glisser.remettre(tuile)
                (tuile.parent as? ViewGroup)?.removeView(tuile)
                val mot = propositions.getOrNull(i) ?: return@forEachIndexed
                if (ligne == null || ligne!!.childCount == parLigne) {
                    ligne = LinearLayout(ctx).apply {
                        orientation = LinearLayout.HORIZONTAL
                        clipChildren = false
                        clipToPadding = false
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { if (grilleTuiles.childCount > 0) topMargin = TableDeJeu.dp(ctx, 10f) }
                    }
                    grilleTuiles.addView(ligne)
                }
                tuile.text = mot
                tuile.visibility = View.VISIBLE
                TableDeJeu.peindreTuile(tuile, TableDeJeu.EtatTuile.LIBRE)
                ligne!!.addView(tuile, LinearLayout.LayoutParams(0, TableDeJeu.dp(ctx, 60f), 1f).apply {
                    if (ligne!!.childCount > 0) marginStart = TableDeJeu.dp(ctx, 10f)
                })
            }
        }

        /** Les perles de la manche, la question en cours cerclée. */
        private fun majPerles() {
            val courante = if (memoire.etape == EncoreUnCoup.Etape.MANCHE && !answered) questionIndex else -1
            perles.montrer(memoire.perles.toList(), courante)
        }

        /** Le jeu accepte une tuile : la manche, pas encore répondu, rien en vol. */
        private fun peutJouer(): Boolean =
            memoire.etape == EncoreUnCoup.Etape.MANCHE && round.isNotEmpty() &&
                !answered && !enVol && !enTransition

        /** La boîte du trou de la phrase en cours, en coordonnées de fenêtre. */
        private fun boiteDuTrou(): android.graphics.RectF? =
            if (trou == null) null else com.example.kreyolkeyboard.table.Trou.boite(tvSentence, debutTrou)

        /**
         * Pose la tuile [position] : elle vole jusqu'au trou, puis la réponse
         * se juge ([onOptionChosen]). Sans animation, elle se juge tout de suite.
         */
        private fun poserTuile(position: Int) {
            if (!peutJouer()) return
            val tuile = tuiles.getOrNull(position) ?: return
            if (position in memoire.essais || position in memoire.retirees) return
            val boite = boiteDuTrou()
            val anime = !Pochette.animationsReduites(requireContext())
            if (boite == null || !anime) { onOptionChosen(position); return }
            enVol = true
            com.example.kreyolkeyboard.table.Glisser.voler(tuile, boite, anime) {
                enVol = false
                if (isAdded) onOptionChosen(position)
            }
        }

        /**
         * Après une bonne réponse, le décompte vers la phrase suivante
         * (78.0.0). Il dure le temps de lire la phrase et sa traduction, se
         * voit sur le bouton, et s'arrête pour de bon dès qu'on touche la
         * phrase. Avec un lecteur d'écran, seul le bouton fait avancer.
         */
        private fun programmerAvance() {
            if (memoire.etape != EncoreUnCoup.Etape.MANCHE || !answered) return
            annulerAvance()
            val vue = view ?: return
            val ctx = context ?: return
            val question = round.getOrNull(questionIndex) ?: return
            val lecteur = (ctx.getSystemService(android.content.Context.ACCESSIBILITY_SERVICE) as? android.view.accessibility.AccessibilityManager)
                ?.isTouchExplorationEnabled == true
            if (lecteur || memoire.tempsArrete) {
                btnNext.background.level = 0
                tvDecompte.visibility = if (lecteur) View.GONE else View.VISIBLE
                tvDecompte.setText(R.string.pause_temps_arrete)
                return
            }
            val duree = PauseTraduction.duree(question.completed, traductionDe(question)?.second, memoire.annonces.isNotEmpty())
            val fin = android.os.SystemClock.uptimeMillis() + duree
            // Animations coupées : le bouton se vide seconde par seconde.
            val pas = if (Pochette.animationsReduites(ctx)) 1_000L else 50L
            tvDecompte.visibility = View.VISIBLE
            val r = object : Runnable {
                override fun run() {
                    if (!isAdded || !answered) { avance = null; return }
                    val reste = fin - android.os.SystemClock.uptimeMillis()
                    if (reste <= 0) { avance = null; goToNextQuestion(); return }
                    btnNext.background.level = (reste * 10_000 / duree).toInt()
                    val texte = getString(R.string.pause_decompte, ((reste + 999) / 1_000).toInt())
                    if (tvDecompte.text.toString() != texte) tvDecompte.text = texte
                    vue.postDelayed(this, minOf(pas, reste))
                }
            }
            avance = r
            r.run()
        }

        private fun annulerAvance() {
            avance?.let { view?.removeCallbacks(it) }
            avance = null
        }

        /** Un toucher sur la phrase ou la table pendant la pause : on prend son temps. */
        private fun arreterLeTemps() {
            if (memoire.etape != EncoreUnCoup.Etape.MANCHE || !answered || enTransition || memoire.tempsArrete) return
            memoire.tempsArrete = true
            programmerAvance()
        }

        // L'appli passe derrière une autre : la phrase attend, et le décompte
        // repart du début au retour.
        override fun onPause() {
            super.onPause()
            annulerAvance()
            com.example.kreyolkeyboard.carnet.FicheComplete.couperLeSon()
            reseau?.arreter()
            reseau = null
        }

        override fun onResume() {
            super.onResume()
            // Le 🔊 suit le réseau sous les yeux du joueur, comme le micro du clavier.
            reseau = com.example.kreyolkeyboard.stt.ReseauDictee(requireContext()) {
                enLigne = it
                if (reseau != null && rootView != null) majEcouter()
            }.also { enLigne = it.disponible(); it.ecouter() }
            if (rootView != null) majEcouter()
            if (rootView != null && round.isNotEmpty() && answered && !enTransition && btnNext.visibility == View.VISIBLE) programmerAvance()
        }

        /** La langue et le texte de la traduction de [question], dans la langue de l'interface si elle existe. */
        private fun traductionDe(question: ClozeQuestion): Pair<String, String>? {
            val langue = question.langueDeTraduction(getString(R.string.langue_traductions)) ?: return null
            return langue to question.traductions.getValue(langue)
        }

        /** Ouvre la pause : la traduction, la pile et le bouton prennent la place des tuiles. */
        private fun ouvrirLaPause(question: ClozeQuestion) {
            val ctx = requireContext()
            memoire.tempsArrete = false
            memoire.motTouche = -1
            grilleTuiles.visibility = View.GONE
            btnJoker.visibility = View.GONE
            majEcouter()
            val traduction = traductionDe(question)
            // Les gloses et la traduction doivent parler la même langue pour se
            // répondre : en portugais, la phrase se montre en français.
            val memeLangue = traduction?.first == getString(R.string.langue_traductions)
            val reponse = question.before.length until question.before.length + question.answer.length
            motsTouchables = if (traduction == null || !memeLangue) emptyList() else
                PauseTraduction.motsTouchables(question.completed, reponse, traduction.second) {
                    TranslationDictionary.traduire(ctx, it)
                }
            panneauTraduction.visibility = if (traduction == null) View.GONE else View.VISIBLE
            if (traduction != null) tvLangueTraduction.setText(when (traduction.first) {
                "de" -> R.string.pause_en_allemand
                "en" -> R.string.pause_en_anglais
                else -> R.string.pause_en_francais
            })
            tvAideMots.visibility = if (motsTouchables.isEmpty()) View.GONE else View.VISIBLE
            val lues = questionIndex + 1
            pile.phrases = lues
            tvPile.text = resources.getQuantityString(R.plurals.pause_phrases_lues, lues, lues)
            rangPile.visibility = View.VISIBLE
            peindreLaPause()
            btnNext.visibility = View.VISIBLE
            btnNext.text = if (questionIndex + 1 >= round.size) TableDeJeu.sansEmoji(getString(R.string.sa_voir_le_resultat))
                else getString(R.string.pause_phrase_suivante)
            if (!Pochette.animationsReduites(ctx)) panneauTraduction.apply {
                alpha = 0f
                translationY = -TableDeJeu.dp(ctx, 12f).toFloat()
                animate().alpha(1f).translationY(0f).setStartDelay(200).setDuration(350)
                    .withEndAction { animate().setStartDelay(0) }.start()
            }
            // Le bouton et son décompte remontent dans la vue, mais jamais au
            // prix de la phrase : sur un petit écran, c'est elle qu'on garde.
            val defilement = rootView ?: return
            defilementAvantPause = defilement.scrollY
            // Après la mise en page : la traduction vient d'apparaître, rien n'a encore sa place.
            tvDecompte.postDelayed({
                if (!isAdded || !answered) return@postDelayed
                val marge = TableDeJeu.dp(ctx, 8f)
                val pourLeBouton = tvDecompte.bottom + marge - defilement.height
                val pourLaPhrase = tapis.top + carteDePhrase.top - marge
                val cible = minOf(pourLeBouton, pourLaPhrase)
                if (cible > defilement.scrollY) defilement.smoothScrollTo(0, cible)
            }, 150L)
        }

        /** Range tout ce que la pause avait sorti. */
        private fun fermerLaPause() {
            motsTouchables = emptyList()
            memoire.tempsArrete = false
            memoire.motTouche = -1
            tvSentence.movementMethod = null
            listOf(panneauTraduction, tvAideMots, rangPile, tvDecompte).forEach { it.visibility = View.GONE }
            btnNext.background.level = 0
            defilementAvantPause?.let { rootView?.smoothScrollTo(0, it) }
            defilementAvantPause = null
        }

        /**
         * Écrit la phrase, sa traduction et la bulle du sens, selon le mot
         * touché : lui et ce qui le traduit se surlignent, la bulle le dit.
         */
        private fun peindreLaPause() {
            val ctx = context ?: return
            val question = round.getOrNull(questionIndex) ?: return
            val touche = motsTouchables.getOrNull(memoire.motTouche)
            val surligne = Color.parseColor(PauseTraduction.SURLIGNE)
            val exclusif = Spanned.SPAN_EXCLUSIVE_EXCLUSIVE

            // Dans la phrase affichée, la réponse n'est qu'un caractère : le trou rempli.
            val decalage = question.answer.length - 1
            tvSentence.text = SpannableString(question.before + "\uFFFC" + question.after).apply {
                trou?.let { setSpan(it, debutTrou, debutTrou + 1, exclusif) }
                motsTouchables.forEachIndexed { i, mot ->
                    val debut = mot.place.first - if (mot.place.first > debutTrou) decalage else 0
                    val fin = debut + mot.texte.length
                    setSpan(object : android.text.style.ClickableSpan() {
                        override fun onClick(vue: View) = toucherUnMot(i)
                        // Souligné, dans l'encre de la phrase : ce n'est pas un lien.
                        override fun updateDrawState(ds: android.text.TextPaint) { ds.isUnderlineText = true }
                    }, debut, fin, exclusif)
                    if (mot === touche) setSpan(android.text.style.BackgroundColorSpan(surligne), debut, fin, exclusif)
                }
            }
            tvSentence.highlightColor = Color.TRANSPARENT
            tvSentence.movementMethod = if (motsTouchables.isEmpty()) null else android.text.method.LinkMovementMethod.getInstance()
            // Avec un lecteur d'écran, le texte ne doit pas dire le caractère du trou.
            tvSentence.contentDescription = question.completed

            val glose = TranslationDictionary.traduire(ctx, question.answer)
            traductionDe(question)?.let { (langue, texte) ->
                tvTraduction.text = SpannableString(texte).apply {
                    if (langue == getString(R.string.langue_traductions)) {
                        TranslationDictionary.placesDeLaGlose(texte, glose).forEach {
                            setSpan(StyleSpan(Typeface.BOLD), it.first, it.last + 1, exclusif)
                            setSpan(android.text.style.UnderlineSpan(), it.first, it.last + 1, exclusif)
                            setSpan(ForegroundColorSpan(Color.parseColor(PauseTraduction.VERT)), it.first, it.last + 1, exclusif)
                        }
                    }
                    touche?.dansLaTraduction?.forEach {
                        setSpan(android.text.style.BackgroundColorSpan(surligne), it.first, it.last + 1, exclusif)
                    }
                }
            }

            val mot = touche?.texte ?: question.answer
            val sens = touche?.sens ?: glose
            tvGlose.text = SpannableString(mot + (sens?.let { " · $it" } ?: "")).apply {
                setSpan(StyleSpan(Typeface.BOLD), 0, mot.length, exclusif)
                setSpan(ForegroundColorSpan(couleurJuste), 0, mot.length, exclusif)
            }
        }

        /** Un mot souligné : son sens dans la bulle, et le temps s'arrête. */
        private fun toucherUnMot(rang: Int) {
            if (!answered || enTransition || rang !in motsTouchables.indices) return
            memoire.motTouche = if (memoire.motTouche == rang) -1 else rang
            peindreLaPause()
            arreterLeTemps()
            tvGlose.announceForAccessibility(tvGlose.text)
        }

        /** L'enregistrement de la question en cours, pendant la manche seulement. */
        private fun sonEnCours(): String? =
            if (memoire.etape != EncoreUnCoup.Etape.MANCHE) null else round.getOrNull(questionIndex)?.son

        /**
         * Les deux 🔊 : l'aide sous les tuiles tant qu'on cherche, l'écoute
         * libre à côté de la phrase après. Sans réseau, une phrase jamais
         * écoutée ne peut pas se lire : pas de bouton.
         */
        private fun majEcouter() {
            val ctx = context ?: return
            val son = sonEnCours()
            val possible = son != null && (enLigne || com.example.kreyolkeyboard.carnet.FicheComplete.phraseGardee(ctx, son))
            btnEcouter.visibility = if (possible && !answered) View.VISIBLE else View.GONE
            btnEcouterPause.visibility = if (possible && answered) View.VISIBLE else View.GONE
            if (!possible) return
            btnEcouter.text = getString(when {
                memoire.ecoute -> R.string.ecouter_encore
                // Après un essai, le mot ne rapporte déjà plus de point : rien à payer.
                memoire.essais.isNotEmpty() -> R.string.ecouter_libre
                else -> R.string.ecouter_prix
            })
            btnEcouterPause.text = "🔊 " + getString(R.string.fiche_ecouter)
            listOf(btnEcouter, btnEcouterPause).forEach {
                it.alpha = 1f
                TableDeJeu.peindreJoker(it, true, couleurJeu)
            }
        }

        /** Un 🔊 touché : la phrase se lit, et le mot se paie si on le cherchait encore. */
        private fun ecouterLaPhrase(bouton: View) {
            val ctx = context ?: return
            val question = round.getOrNull(questionIndex) ?: return
            val son = sonEnCours() ?: return
            if (enTransition) return
            arreterLeTemps()
            if (!enLigne && !com.example.kreyolkeyboard.carnet.FicheComplete.phraseGardee(ctx, son)) {
                com.example.kreyolkeyboard.carnet.FicheComplete.erreurSon(ctx)
                return
            }
            com.example.kreyolkeyboard.carnet.FicheComplete.jouerPhrase(ctx, son, bouton) { phraseEntendue(question) }
        }

        /**
         * Le son de [question] commence. C'est là, et pas au toucher, que
         * l'aide se compte : sans réseau, elle n'aurait rien donné. Une
         * réponse déjà posée garde ses points.
         */
        private fun phraseEntendue(question: ClozeQuestion) {
            if (!isAdded || rootView == null || answered || enVol || memoire.etape != EncoreUnCoup.Etape.MANCHE) return
            if (round.getOrNull(questionIndex) !== question) return
            memoire.ecoute = true
            majEcouter()
        }

        /** Le bouton du joker, selon qu'on le tient, qu'il a servi ou qu'il reste à gagner. */
        private fun majJoker() {
            majEcouter()
            if (memoire.etape != EncoreUnCoup.Etape.MANCHE || round.isEmpty()) {
                btnJoker.visibility = View.GONE
                return
            }
            // Pendant la pause, la place est à la traduction.
            btnJoker.visibility = if (answered) View.GONE else View.VISIBLE
            val tenu = memoire.joker && memoire.retirees.isEmpty()
            btnJoker.text = when {
                memoire.retirees.isNotEmpty() -> getString(R.string.joker_utilise)
                memoire.joker -> getString(R.string.joker_utiliser)
                else -> getString(R.string.joker_a_gagner, Joker.MOT_LONG, Joker.SERIE)
            }
            btnJoker.isEnabled = tenu && !answered
            TableDeJeu.peindreJoker(btnJoker, tenu, couleurJeu)
        }

        /** Joue le joker : deux mauvaises réponses s'éteignent. */
        private fun utiliserJoker() {
            if (!memoire.joker || answered || enVol || round.isEmpty() || memoire.etape != EncoreUnCoup.Etape.MANCHE) return
            val question = round[questionIndex]
            // Le joker ne retire pas une tuile déjà essayée : elle est éteinte, elle ne trompe plus.
            val restantes = question.options.filterIndexed { i, _ -> i !in memoire.essais }
            memoire.retirees = Joker.retirer(restantes, question.answer, hasard)
                .map { question.options.indexOf(restantes[it]) }
            memoire.joker = false
            appliquerJoker(anime = !Pochette.animationsReduites(requireContext()))
        }

        /**
         * Éteint les propositions retirées par le joker. [anime] quand on
         * vient de le jouer (70.6.0) : le joker scintille et les deux tuiles
         * tombent en miettes avant de laisser leur place creuse ; à la
         * reprise d'une partie, elles sont creuses tout de suite.
         */
        private fun appliquerJoker(anime: Boolean = false) {
            val hote = if (anime) activity?.findViewById<ViewGroup>(android.R.id.content) else null
            if (hote != null && btnJoker.isAttachedToWindow) {
                val ou = IntArray(2).also { btnJoker.getLocationInWindow(it) }
                com.example.kreyolkeyboard.table.Gerbe.lancer(
                    hote, ou[0] + btnJoker.width / 2f, ou[1] + btnJoker.height / 2f,
                    intArrayOf(Color.parseColor("#FFD54F"), Color.parseColor("#FFB300"), couleurJeu),
                    nombre = 14, vitesse = 0.6f, montee = 0.9f, pesanteur = 0.6f, duree = 600L, graine = 3
                )
            }
            memoire.retirees.forEachIndexed { k, i ->
                optionButtons.getOrNull(i)?.apply {
                    isEnabled = false
                    alpha = 0.5f
                    peindre(this, couleurInerte)
                }
                // Sur la table, la tuile retirée laisse sa place creuse.
                tuiles.getOrNull(i)?.let { t ->
                    t.isEnabled = false
                    if (hote != null && t.isAttachedToWindow && t.visibility == View.VISIBLE) {
                        com.example.kreyolkeyboard.table.Gerbe.emietter(hote, t, 120L + k * 140L) {
                            if (isAdded) TableDeJeu.peindreTuile(t, TableDeJeu.EtatTuile.VIDE)
                        }
                    } else {
                        TableDeJeu.peindreTuile(t, TableDeJeu.EtatTuile.VIDE)
                    }
                }
            }
            majJoker()
        }

        /** La phrase avec son trou matérialisé, en gras et en couleur. */
        private fun sentenceWithBlank(question: ClozeQuestion): CharSequence {
            // Le trou est un creux dans la ligne (70.5.0), de la largeur du
            // plus long mot proposé : la tuile qu'on y glisse s'y loge.
            val creux = com.example.kreyolkeyboard.table.Trou(requireContext(), question.options, couleurJeu)
            trou = creux
            debutTrou = question.before.length
            tvSentence.contentDescription = question.before + " … " + question.after
            return SpannableString(question.before + "\uFFFC" + question.after).apply {
                setSpan(creux, debutTrou, debutTrou + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }

        /** La phrase complétée, le mot retrouvé mis en évidence. */
        private fun sentenceWithAnswer(question: ClozeQuestion): CharSequence {
            val texte = question.completed
            return SpannableString(texte).apply {
                val debut = question.before.length
                setSpan(
                    ForegroundColorSpan(couleurJuste),
                    debut, debut + question.answer.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                setSpan(
                    StyleSpan(Typeface.BOLD),
                    debut, debut + question.answer.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }

        private fun onOptionChosen(position: Int) {
            if (answered || round.isEmpty()) return
            when (memoire.etape) {
                EncoreUnCoup.Etape.OFFRE -> {
                    if (position == 0) commencerRevision() else endRound()
                    return
                }
                EncoreUnCoup.Etape.REVISION -> { repondreRevision(position); return }
                EncoreUnCoup.Etape.RATTRAPAGE -> { repondreRattrapage(position); return }
                EncoreUnCoup.Etape.MANCHE -> Unit
            }
            val question = round[questionIndex]
            val choix = question.options.getOrNull(position) ?: return
            if (position in memoire.essais || position in memoire.retirees) return
            val juste = choix == question.answer

            // Un essai qui n'entre pas (70.5.0) : la tuile revient et s'éteint,
            // et l'on peut réessayer. La question compte comme manquée dès le
            // premier essai, le combo retombe, et rien ne sonne.
            if (!juste) {
                val premier = memoire.essais.isEmpty()
                memoire.essais += position
                memoire.ratees++
                if (premier) {
                    memoire.manquees += questionIndex
                    compterCombo(question, false)
                }
                view?.let { Sensations.jouer(it, Sensations.Geste.ESSAI_RATE) }
                eteindre(position)
                majEcouter()
                return
            }

            answered = true
            memoire.choisi = position
            // Retrouvé après un essai : la phrase se complète et se traduit,
            // mais le mot a été cherché par élimination, pas trouvé. Ni point,
            // ni carte, ni combo : le geste d'une tuile posée, sans plus.
            if (memoire.essais.isNotEmpty()) {
                memoire.perles[questionIndex] = com.example.kreyolkeyboard.table.Perles.Etat.APRES_ESSAI
                view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
                montrerVerdict(position)
                majJoker()
                programmerAvance()
                return
            }
            memoire.perles[questionIndex] = com.example.kreyolkeyboard.table.Perles.Etat.JUSTE
            score++
            tvScore.text = "$score / ${round.size}"
            encarter(question.answer)
            val pointsAvant = combo.points
            // Un seul son pour la réponse : le cran le plus haut de ce qu'elle
            // a déclenché (60.0.0). Une erreur n'en a aucun.
            var geste = compterCombo(question, juste)
            if (juste) {
                // L'objectif du chemin atteint prend la place du cri, pas
                // celle de la pastille dorée d'un bonus.
                CheminEnJeu.apresMot(tvObjectif, "wuertlueck", question.answer)?.let { pastille ->
                    if (geste != Sensations.Geste.GRAND_MOMENT) {
                        poser { hote, hauteur -> pastille(hote, ancre(), hauteur) }
                    }
                    geste = Sensations.plusFort(geste, Sensations.Geste.PALIER)
                }
            }
            // Le mot trouvé monte d'un demi-ton à chaque bonne réponse de la
            // série (70.6.0) : le premier sonne comme avant.
            view?.let { Sensations.jouer(it, geste, (combo.serie - 1).coerceAtLeast(0).toFloat()) }

            montrerVerdict(position)
            recompenser(combo.points - pointsAvant)
            jaugeRare.avancer(pointsPromis(), com.example.kreyolkeyboard.table.Gerbe.ENVOL) { boiteDuTrou() }
            majJoker()
            programmerAvance()
        }

        /**
         * La récompense en images d'un mot trouvé du premier coup (70.6.0) :
         * une gerbe jaillit du trou et les points gagnés s'envolent vers la
         * jauge. Rien en animations réduites : la jauge les compte déjà.
         */
        private fun recompenser(points: Int) {
            val ctx = context ?: return
            if (Pochette.animationsReduites(ctx)) return
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
            tvSentence.post {
                if (!isAdded) return@post
                val boite = boiteDuTrou() ?: return@post
                com.example.kreyolkeyboard.table.Gerbe.lancer(hote, boite.centerX(), boite.centerY(), com.example.kreyolkeyboard.table.Gerbe.couleursJuste(couleurJeu))
                if (points > 0) com.example.kreyolkeyboard.table.Gerbe.envoler(hote, "+$points", boite, jaugeCombo.vuePoints)
            }
        }

        /** La tuile [position], qui n'est pas entrée : elle revient à sa place et s'éteint. */
        private fun eteindre(position: Int) {
            val tuile = tuiles.getOrNull(position) ?: return
            val ctx = context ?: return
            val apres = { if (isAdded) TableDeJeu.peindreTuile(tuile, TableDeJeu.EtatTuile.ETEINTE) }
            val anime = !Pochette.animationsReduites(ctx)
            if (tuile.translationX == 0f && tuile.translationY == 0f) {
                com.example.kreyolkeyboard.table.Glisser.remettre(tuile)
                apres()
                return
            }
            enVol = true
            com.example.kreyolkeyboard.table.Glisser.refuser(tuile, anime) { enVol = false; apres() }
        }

        /** Ce que les pastilles visent : les tuiles pendant la manche, les boutons après. */
        private fun ancre(): View = when {
            // Dès la bonne réponse, la traduction prend la place des tuiles :
            // le cri se pose en haut, sur le choix du niveau, sans la couvrir.
            memoire.etape == EncoreUnCoup.Etape.MANCHE && answered -> difficultyRow
            grilleTuiles.visibility == View.VISIBLE -> grilleTuiles
            else -> optionsContainer
        }

        /**
         * Fait avancer le combo après une réponse : la jauge, le cri quand
         * les bonnes réponses s'enchaînent, et la carte en plus quand la
         * jauge est pleine. Une erreur vide la jauge, sans cri ni son.
         *
         * Rend le geste à faire sentir : le cran le plus haut de ce que la
         * réponse a déclenché (voir [Sensations.Geste]).
         */
        private fun compterCombo(question: ClozeQuestion, juste: Boolean): Sensations.Geste {
            // Trouvé à l'oreille : un point, la série attend, et ni joker, ni
            // carte en plus, ni bonus surprise.
            if (juste && memoire.ecoute) {
                val ctx = context ?: return Sensations.Geste.MOT_TROUVE
                combo = combo.apresEcoute()
                memoire.annonces = listOf(getString(R.string.ecouter_compte))
                jaugeCombo.montrer(combo, !Pochette.animationsReduites(ctx), memoire.annonces)
                Fanfare.retirer(pastilleCri)
                return Sensations.Geste.MOT_TROUVE
            }
            combo = combo.apres(juste)
            memoire.serieMax = maxOf(memoire.serieMax, combo.serie)
            val ctx = context ?: return Sensations.Geste.ESSAI_RATE
            val anime = !Pochette.animationsReduites(ctx)
            val annonces = mutableListOf<String>()
            var geste = if (juste) Sensations.Geste.MOT_TROUVE else Sensations.Geste.ESSAI_RATE
            if (juste && Combo.palierAtteint(combo.serie)) {
                geste = Sensations.plusFort(geste, Sensations.Geste.PALIER)
            }
            if (juste && Combo.jaugePleine(combo.serie)) {
                donnerUneCarte(question)?.let {
                    annonces += getString(R.string.combo_carte_en_plus, it)
                    geste = Sensations.Geste.GRAND_MOMENT
                }
            }
            if (juste && Joker.gagne(combo.serie, question.answer, memoire.joker, memoire.retirees.isNotEmpty())) {
                geste = Sensations.plusFort(geste, Sensations.Geste.PALIER)
                memoire.joker = true
                annonces += if (Joker.parMotLong(question.answer)) {
                    getString(R.string.joker_gagne_mot, question.answer, question.answer.length)
                } else {
                    getString(R.string.joker_gagne_serie, combo.serie)
                }
            }
            val bonus = if (juste) bonusSurprise(question) else null
            bonus?.let { annonces += it.second }
            memoire.annonces = annonces
            jaugeCombo.montrer(combo, anime, annonces)
            if (!juste) {
                Fanfare.retirer(pastilleCri)
                return geste
            }
            if (bonus != null) {
                // La pastille dorée prend la place du cri : un seul message à
                // la fois (60.0.0 : elle remplace le rouleau à ampoules).
                val gain = bonus.second
                poser { hote, hauteur ->
                    Fanfare.afficher(
                        hote, ancre(), getString(R.string.bonus_titre), gain,
                        BonusSurprise.STYLE, anime, hauteur
                    )
                }
                return Sensations.Geste.GRAND_MOMENT
            }
            val cri = if (questionIndex + 1 >= round.size && score == round.size) {
                geste = Sensations.Geste.GRAND_MOMENT
                Encouragements.Cri.PERFEKT
            } else {
                Encouragements.apresMots(combo.serie, 1, question.answer.length)
            }
            acclamer(cri)
            return geste
        }

        /**
         * Verse au carnet une carte en plus, prise parmi les autres mots de
         * [question] (voir [Combo.carteEnPlus]). Rend la forme et son sens,
         * prêts à afficher, ou `null` s'il n'y avait aucun mot à donner.
         */
        private fun donnerUneCarte(question: ClozeQuestion): String? {
            val ctx = context ?: return null
            val forme = Combo.carteEnPlus(
                propositions = question.options,
                reponse = question.answer,
                dejaGagnes = gagnes,
                dansLeCarnet = { Carnet.contient(ctx, it) },
                glose = { TranslationDictionary.traduire(ctx, it) != null }
            ) ?: return null
            encarter(forme)
            return TranslationDictionary.traduire(ctx, forme)?.let { "$forme ($it)" } ?: forme
        }

        /**
         * Le tirage du bonus surprise d'une bonne réponse, appliqué : rend la
         * ligne qui le dit, ou `null` quand le tirage ne donne rien. Un lot
         * qui ne peut pas se donner (carte déjà brillante, aucun mot en plus)
         * devient « points doublés » : voir [BonusSurprise].
         */
        private fun bonusSurprise(question: ClozeQuestion): Pair<BonusSurprise.Lot, String>? {
            val ctx = context ?: return null
            var lot = BonusSurprise.tirer(hasard) ?: return null
            if (lot == BonusSurprise.Lot.BRILLANT) {
                if (Carnet.faireBriller(ctx, question.answer)) {
                    Pochette.rafraichir(boutonCarnet, ctx)
                    return lot to getString(R.string.bonus_brillant, question.answer)
                }
                lot = BonusSurprise.Lot.DOUBLE
            }
            if (lot == BonusSurprise.Lot.CARTE) {
                donnerUneCarte(question)?.let { return lot to getString(R.string.combo_carte_en_plus, it) }
                lot = BonusSurprise.Lot.DOUBLE
            }
            val avant = combo.points
            combo = combo.doubler()
            return BonusSurprise.Lot.DOUBLE to getString(R.string.bonus_double, combo.points - avant)
        }

        /** Pose une pastille au-dessus des propositions, du côté opposé à la bonne réponse. */
        private fun poser(afficher: (ViewGroup, Float) -> View) {
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
            val question = round.getOrNull(questionIndex)
            val juste = question?.options?.indexOf(question.answer) ?: -1
            val hauteur = if (ancre() === difficultyRow) 0.5f else if (juste >= 0 && juste < optionButtons.size / 2) 0.75f else 0.25f
            Fanfare.retirer(pastilleCri)
            pastilleCri = afficher(hote, hauteur)
        }

        /**
         * Un cri au-dessus des propositions, avec son sens les premières fois
         * (compté par cri, pour tous les jeux, comme dans Kräizwuert). Il se
         * pose sur les boutons déjà figés, du côté opposé à la bonne réponse :
         * la phrase complétée et le mot en vert restent lisibles.
         */
        private fun acclamer(cri: Encouragements.Cri?) {
            cri ?: return
            val activity = activity ?: return
            val prefs = activity.getSharedPreferences(
                Encouragements.PREFS, android.content.Context.MODE_PRIVATE
            )
            val vus = prefs.getInt(cri.name, 0)
            val glose = if (vus < Encouragements.GLOSES_MONTREES) getString(cri.glose) else null
            prefs.edit().putInt(cri.name, vus + 1).apply()
            poser { h, hauteur ->
                Fanfare.crier(h, ancre(), cri, glose, !Pochette.animationsReduites(activity), hauteur)
            }
        }

        /** Fige les propositions et donne le verdict de la proposition [position]. */
        private fun montrerVerdict(position: Int) {
            val question = round[questionIndex]
            if (memoire.etape == EncoreUnCoup.Etape.MANCHE) { montrerTrouRempli(question, position); return }
            val juste = question.options.getOrNull(position) == question.answer
            // Toutes les propositions se figent : la bonne en vert, celle qu'on
            // a touchée en rouge si elle était fausse. Voir la bonne réponse
            // compte autant que marquer le point.
            optionButtons.forEachIndexed { i, bouton ->
                val proposition = question.options.getOrNull(i)
                bouton.isEnabled = false
                peindre(
                    bouton,
                    when {
                        proposition == question.answer -> couleurJuste
                        i == position -> couleurFausse
                        else -> couleurInerte
                    }
                )
            }

            tvSentence.text = sentenceWithAnswer(question)
            // La glose ne s'affiche qu'une fois la question tranchée : donnée
            // avant, elle désignerait la bonne case. Les mots masqués sont des
            // mots pleins, donc le LOD en glose la plupart — mais pas tous, et
            // une réponse sans traduction se contente du verdict.
            val glose = TranslationDictionary.traduire(requireContext(), question.answer)
            val gloseAffichee = glose?.let { " (${question.answer} : $it)" } ?: ""
            tvFeedback.apply {
                text = if (juste) getString(R.string.sa_richteg, gloseAffichee)
                       else getString(R.string.sa_la_phrase_disait, question.answer) +
                            (glose?.let { " : $it" } ?: "")
                setTextColor(if (juste) couleurJuste else couleurFausse)
                visibility = View.VISIBLE
            }

            majPerles()
            btnNext.visibility = View.VISIBLE
            btnNext.text = when {
                questionIndex + 1 >= round.size -> TableDeJeu.sansEmoji(getString(R.string.sa_voir_le_resultat))
                else -> TableDeJeu.sansEmoji(getString(R.string.sa_question_suivante))
            }
        }

        /**
         * La bonne tuile est entrée (70.5.0) : elle devient le mot vert dans
         * le trou, et la pause montre la phrase entière traduite (78.0.0).
         */
        private fun montrerTrouRempli(question: ClozeQuestion, position: Int) {
            val ctx = requireContext()
            tuiles.forEachIndexed { i, t ->
                t.isEnabled = false
                if (i == position) { com.example.kreyolkeyboard.table.Glisser.remettre(t); t.visibility = View.INVISIBLE }
            }
            trou?.let { creux ->
                creux.vise = false
                creux.mot = question.answer
                tvSentence.invalidate()
                if (!Pochette.animationsReduites(ctx)) {
                    android.animation.ValueAnimator.ofFloat(1.12f, 0.96f, 1f).apply {
                        duration = 320
                        addUpdateListener { creux.echelle = it.animatedValue as Float; tvSentence.invalidate() }
                        start()
                    }
                }
            }
            val glose = TranslationDictionary.traduire(ctx, question.answer)
            ouvrirLaPause(question)
            tvGlose.visibility = View.VISIBLE
            if (!Pochette.animationsReduites(ctx)) faireSortirLaBulle()
            tvSentence.announceForAccessibility(getString(R.string.sa_richteg, glose?.let { " (${question.answer} : $it)" } ?: "") +
                traductionDe(question)?.let { " " + it.second }.orEmpty())
            majPerles()
        }

        /**
         * La bulle « mot · traduction » sort du trou (70.6.0) : elle part du
         * mot qu'on vient de poser, petite, et descend se poser sous la phrase.
         */
        private fun faireSortirLaBulle() {
            tvGlose.alpha = 0f
            tvGlose.post {
                if (!isAdded) return@post
                val boite = boiteDuTrou()
                val ou = IntArray(2).also { tvGlose.getLocationInWindow(it) }
                val dx = boite?.let { it.centerX() - (ou[0] + tvGlose.width / 2f) } ?: 0f
                val dy = boite?.let { it.centerY() - (ou[1] + tvGlose.height / 2f) } ?: 0f
                tvGlose.translationX = dx
                tvGlose.translationY = dy
                tvGlose.scaleX = 0.3f
                tvGlose.scaleY = 0.3f
                tvGlose.animate().translationX(0f).translationY(0f).scaleX(1f).scaleY(1f).alpha(1f)
                    .setStartDelay(140).setDuration(420)
                    .setInterpolator(android.view.animation.OvershootInterpolator(1.4f))
                    .withEndAction { tvGlose.animate().setStartDelay(0) }
                    .start()
            }
        }

        private fun goToNextQuestion() {
            // Pendant la manche, on n'avance qu'après la bonne réponse, et une
            // seule fois : l'avance programmée et un toucher ne se cumulent pas.
            if (memoire.etape == EncoreUnCoup.Etape.MANCHE && (!answered || enTransition)) return
            annulerAvance()
            com.example.kreyolkeyboard.carnet.FicheComplete.couperLeSon()
            when (memoire.etape) {
                EncoreUnCoup.Etape.REVISION -> {
                    if (memoire.revisionReussie) commencerRattrapage() else endRound()
                    return
                }
                EncoreUnCoup.Etape.RATTRAPAGE, EncoreUnCoup.Etape.OFFRE -> {
                    endRound()
                    return
                }
                EncoreUnCoup.Etape.MANCHE -> Unit
            }
            if (questionIndex + 1 >= round.size) {
                if (EncoreUnCoup.offert(memoire.manquees.size, memoire.encoreJoue) && preparerRevision()) {
                    memoire.etape = EncoreUnCoup.Etape.OFFRE
                    memoire.encoreJoue = true
                    proposerEncoreUnCoup()
                } else {
                    endRound()
                }
                return
            }
            enchainer()
        }

        /**
         * La phrase suivante (70.5.0) : la carte lue rejoint la pile (78.0.0),
         * la nouvelle arrive de droite et les tuiles se redistribuent une à une. L'état
         * change tout de suite ; seule l'image prend son temps.
         */
        private fun enchainer() {
            val ctx = context ?: return
            val anime = !Pochette.animationsReduites(ctx) && carteDePhrase.width > 0
            if (!anime) {
                questionIndex++
                renderQuestion()
                return
            }
            enTransition = true
            val largeur = carteDePhrase.width.toFloat()
            tvGlose.animate().alpha(0f).setDuration(150).start()
            grilleTuiles.animate().alpha(0f).translationY(TableDeJeu.dp(ctx, 30f).toFloat()).setDuration(200).start()
            tvAideMots.visibility = View.INVISIBLE
            val versLaPile = if (rangPile.visibility == View.VISIBLE && pile.width > 0) {
                val p = IntArray(2).also { pile.getLocationInWindow(it) }
                val c = IntArray(2).also { carteDePhrase.getLocationInWindow(it) }
                floatArrayOf(
                    p[0] + pile.width / 2f - (c[0] + largeur / 2f),
                    p[1] + pile.height / 2f - (c[1] + carteDePhrase.height / 2f)
                )
            } else null
            carteDePhrase.animate()
                .translationX(versLaPile?.get(0) ?: (-largeur * 1.1f)).translationY(versLaPile?.get(1) ?: 0f)
                .scaleX(if (versLaPile == null) 1f else 0.1f).scaleY(if (versLaPile == null) 1f else 0.1f)
                .rotation(-4f).alpha(0f)
                .setDuration(if (versLaPile == null) 230 else 340).setInterpolator(android.view.animation.AccelerateInterpolator())
                .withEndAction {
                    if (!isAdded) return@withEndAction
                    questionIndex++
                    renderQuestion()
                    tvGlose.alpha = 1f
                    grilleTuiles.alpha = 1f
                    grilleTuiles.translationY = 0f
                    carteDePhrase.translationX = largeur * 1.1f
                    carteDePhrase.translationY = 0f
                    carteDePhrase.scaleX = 1f
                    carteDePhrase.scaleY = 1f
                    carteDePhrase.rotation = 4f
                    carteDePhrase.animate().translationX(0f).rotation(0f).alpha(1f).setDuration(380)
                        .setInterpolator(android.view.animation.OvershootInterpolator(1.1f)).start()
                    val bas = TableDeJeu.dp(ctx, 60f).toFloat()
                    tuiles.forEachIndexed { k, t ->
                        if (t.parent == null) return@forEachIndexed
                        t.translationY = bas; t.alpha = 0f; t.scaleX = 0.6f; t.scaleY = 0.6f
                        t.animate().translationY(0f).alpha(1f).scaleX(1f).scaleY(1f)
                            .setStartDelay(120L + k * 60L).setDuration(320)
                            .setInterpolator(android.view.animation.OvershootInterpolator(1.6f))
                            .withEndAction { t.animate().setStartDelay(0) }.start()
                    }
                    enTransition = false
                }.start()
        }

        /**
         * Choisit le mot de carnet d'« Encore un coup » et ses sens proposés.
         * Faux s'il n'y a pas de mot à revoir ou pas assez de leurres : on va
         * alors au bilan comme avant.
         */
        private fun preparerRevision(): Boolean {
            val ctx = context ?: return false
            val glose = { m: String -> TranslationDictionary.traduire(ctx, m) }
            val exclus = round.flatMap { it.options }.toSet() + gagnes
            val mot = EncoreUnCoup.motARevoir(
                aRevoir = Carnet.file(ctx).map { it.forme },
                carnet = Carnet.cartes(ctx).map { it.forme },
                exclus = exclus,
                glose = glose
            ) ?: return false
            val juste = EncoreUnCoup.sens(glose(mot) ?: return false)
            val leurres = round.flatMap { it.options }.mapNotNull { glose(it)?.let(EncoreUnCoup::sens) }
            val proposes = EncoreUnCoup.propositions(juste, leurres, kotlin.random.Random.Default)
            if (proposes.size < EncoreUnCoup.PROPOSITIONS) return false
            memoire.motRevise = mot
            memoire.sensJuste = juste
            memoire.sensProposes = proposes
            return true
        }

        /** Les boutons de propositions, remplis avec [textes] et remis à neuf. */
        private fun remplirBoutons(textes: List<String>, couleur: Int = couleurNeutre) {
            // « Encore un coup » garde ses boutons, une ligne chacun : les sens
            // proposés sont des phrases françaises, pas des tuiles.
            fermerLaPause()
            grilleTuiles.visibility = View.GONE
            tvGlose.visibility = View.GONE
            optionsContainer.visibility = View.VISIBLE
            trou = null
            majPerles()
            optionButtons.forEachIndexed { i, bouton ->
                val t = textes.getOrNull(i)
                bouton.visibility = if (t == null) View.GONE else View.VISIBLE
                bouton.text = t ?: ""
                bouton.isEnabled = true
                bouton.alpha = 1f
                peindre(bouton, couleur)
            }
            majJoker()
        }

        /** Fige les boutons : [juste] en vert, [touche] en rouge s'il est faux. */
        private fun figerBoutons(textes: List<String>, juste: String, touche: Int) {
            optionButtons.forEachIndexed { i, bouton ->
                bouton.isEnabled = false
                peindre(
                    bouton,
                    when {
                        textes.getOrNull(i) == juste -> couleurJuste
                        i == touche -> couleurFausse
                        else -> couleurInerte
                    }
                )
            }
        }

        /**
         * Pose une proposition sur la table : tuile blanche à encre noire tant
         * qu'on peut la toucher, creux à encre atténuée une fois éteinte,
         * tuile pleine à texte blanc pour juste, faux ou l'offre orange.
         */
        private fun peindre(bouton: Button, couleur: Int) = when (couleur) {
            couleurNeutre -> TableDeJeu.proposition(bouton)
            couleurInerte -> TableDeJeu.proposition(bouton, eteinte = true)
            else -> TableDeJeu.proposition(bouton, couleur)
        }

        /** Les règles et les crédits des corpus, derrière le « ? » de l'en-tête. */
        private fun texteDesRegles(): String =
            getString(R.string.sa_chaque_phrase_est_une_phrase) +
                "\n\n" + getString(R.string.wuertlueck_tuiles_regle) +
                "\n\n" + getString(R.string.combo_regle) +
                "\n\n" + getString(R.string.bonus_regle) +
                "\n\n" + getString(R.string.encore_regle) +
                "\n\n" + getString(R.string.etoiles_regle) +
                "\n\n" + getString(R.string.joker_regle, Joker.MOT_LONG, Joker.SERIE) +
                "\n\n" + getString(R.string.ecouter_regle) +
                "\n\n" + getString(R.string.sa_phrases_extraites_des_corpus) +
                ClozeData.attribution(requireContext())

        /** L'offre de fin de manche : réviser un mot pour rejouer une question manquée. */
        private fun proposerEncoreUnCoup() {
            Fanfare.retirer(pastilleCri)
            answered = false
            memoire.choisi = -1
            val manquee = round[memoire.manquees.first()]
            tvProgress.text = getString(R.string.encore_titre)
            tvSentence.text = getString(R.string.encore_offre, score, round.size, manquee.answer)
            tvSource.text = ""
            tvFeedback.visibility = View.GONE
            btnNext.visibility = View.INVISIBLE
            remplirBoutons(listOf(
                getString(R.string.encore_reviser, memoire.motRevise),
                getString(R.string.sa_voir_le_resultat)
            ))
            peindre(optionButtons[0], couleurJeu)
            peindre(optionButtons[1], couleurNeutre)
        }

        private fun commencerRevision() {
            memoire.etape = EncoreUnCoup.Etape.REVISION
            memoire.revisionReussie = false
            montrerRevision()
        }

        private fun montrerRevision() {
            answered = false
            memoire.choisi = -1
            tvProgress.text = getString(R.string.encore_titre)
            tvSentence.text = getString(R.string.encore_question, memoire.motRevise)
            tvSource.text = getString(R.string.encore_source)
            tvFeedback.visibility = View.GONE
            btnNext.visibility = View.INVISIBLE
            remplirBoutons(memoire.sensProposes)
        }

        private fun repondreRevision(position: Int) {
            val choix = memoire.sensProposes.getOrNull(position) ?: return
            answered = true
            memoire.choisi = position
            memoire.revisionReussie = choix == memoire.sensJuste
            view?.let {
                Sensations.jouer(
                    it,
                    if (memoire.revisionReussie) Sensations.Geste.MOT_TROUVE else Sensations.Geste.ESSAI_RATE
                )
            }
            verdictRevision(position)
        }

        private fun verdictRevision(position: Int) {
            val juste = memoire.sensProposes.getOrNull(position) == memoire.sensJuste
            figerBoutons(memoire.sensProposes, memoire.sensJuste, position)
            tvFeedback.apply {
                text = if (juste) getString(R.string.encore_juste, memoire.motRevise, memoire.sensJuste)
                       else getString(R.string.encore_faux, memoire.motRevise, memoire.sensJuste)
                setTextColor(if (juste) couleurJuste else couleurFausse)
                visibility = View.VISIBLE
            }
            btnNext.visibility = View.VISIBLE
            btnNext.text = TableDeJeu.sansEmoji(
                if (juste) getString(R.string.encore_rejouer) else getString(R.string.sa_voir_le_resultat)
            )
        }

        private fun commencerRattrapage() {
            memoire.etape = EncoreUnCoup.Etape.RATTRAPAGE
            memoire.rattrapage = round[memoire.manquees.first()].options.shuffled()
            montrerRattrapage()
        }

        private fun montrerRattrapage() {
            answered = false
            memoire.choisi = -1
            val question = round[memoire.manquees.first()]
            tvProgress.text = getString(R.string.encore_titre)
            tvSentence.text = sentenceWithBlank(question)
            tvSource.text = getString(R.string.sa_phrase_du_corpus, question.source)
            tvFeedback.visibility = View.GONE
            btnNext.visibility = View.INVISIBLE
            remplirBoutons(memoire.rattrapage)
        }

        private fun repondreRattrapage(position: Int) {
            val question = round[memoire.manquees.first()]
            val choix = memoire.rattrapage.getOrNull(position) ?: return
            answered = true
            memoire.choisi = position
            val juste = choix == question.answer
            view?.let {
                // La question rattrapée gagne une carte : un palier.
                Sensations.jouer(it, if (juste) Sensations.Geste.PALIER else Sensations.Geste.ESSAI_RATE)
            }
            // La question rattrapée donne sa carte, pas un point : le score
            // reste celui de la manche.
            if (juste) encarter(question.answer)
            verdictRattrapage(position)
        }

        private fun verdictRattrapage(position: Int) {
            val question = round[memoire.manquees.first()]
            val juste = memoire.rattrapage.getOrNull(position) == question.answer
            figerBoutons(memoire.rattrapage, question.answer, position)
            tvSentence.text = sentenceWithAnswer(question)
            tvFeedback.apply {
                text = if (juste) getString(R.string.encore_rattrape, question.answer)
                       else getString(R.string.sa_la_phrase_disait, question.answer)
                setTextColor(if (juste) couleurJuste else couleurFausse)
                visibility = View.VISIBLE
            }
            btnNext.visibility = View.VISIBLE
            btnNext.text = TableDeJeu.sansEmoji(getString(R.string.sa_voir_le_resultat))
        }

        /**
         * Verse au carnet le mot **retrouvé dans la phrase**.
         *
         * Une réponse fausse ne donne rien : la bonne proposition s'affiche
         * alors en vert, mais elle a été montrée, pas trouvée.
         */
        private fun encarter(forme: String) {
            val ctx = context ?: return
            if (forme.isBlank()) return
            if (Carnet.ajouter(ctx, forme, JeuCarte.WUERTLUECK)) neuves.add(forme)
            gagnes.add(forme)
            Pochette.rafraichir(boutonCarnet, ctx)
        }

        /** La pochette d'abord, le bilan de manche ensuite. */
        private fun endRound() {
            val manche = round
            compterLaFin()
            Fanfare.retirer(pastilleCri)
            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.WUERTLUECK,
                formes = gagnes.toList(),
                neuves = HashSet(neuves),
                encoreValide = { round === manche },
                surVue = { pochette = it },
                surFin = { if (isAdded && round === manche) montrerLeBilan() }
            )
        }

        private fun montrerLeBilan() {
            jaugeRare.relacher()
            val total = round.size
            val message = when {
                score == total -> getString(R.string.score_sans_faute, score, total)
                score == 0 -> getString(R.string.score_aucune)
                score * 2 >= total -> resources.getQuantityString(R.plurals.score_bonnes_reponses, score, score, total)
                else -> resources.getQuantityString(R.plurals.score_bonnes_reponses_relance, score, score, total)
            }
            val ctx = requireContext()
            val lignes = mutableListOf(message)
            if (memoire.bouquet > 0) lignes += resources.getQuantityString(
                R.plurals.bouquet_final, memoire.bouquet, combo.serie, memoire.bouquet
            )
            // Les chiffres de la manche (70.7.0) : la précision compte les
            // tuiles posées, pas les mots ; une tuile éteinte ne retire rien
            // d'autre. Les points du combo et la plus longue série suivent.
            val posees = total + memoire.ratees
            val precision = if (posees > 0) total.toDouble() / posees else 0.0
            val pourcent = java.text.NumberFormat.getPercentInstance(resources.configuration.locales[0]).format(precision)
            val cases = listOf(
                BilanPartie.Case(pourcent, getString(R.string.bilan_precision)),
                BilanPartie.Case(combo.points.toString(), getString(R.string.bilan_points)),
                BilanPartie.Case(memoire.serieMax.toString(), getString(R.string.bilan_meilleure_serie))
            )
            val manche = round
            BilanPartie.montrer(
                context = ctx,
                titre = if (score * 2 >= total) getString(R.string.sa_bravo) else getString(R.string.sa_encore_un_effort),
                message = lignes.joinToString("\n"),
                score = score,
                sur = total,
                mots = gagnes.map { BilanPartie.Mot(it, TranslationDictionary.traduire(ctx, it)) },
                rejouer = { startNewRound() },
                etoiles = memoire.etoiles,
                record = memoire.record,
                cases = cases,
                badgeRecord = true,
                confettis = memoire.etoiles >= 1,
                gain = memoire.gain,
                gainNiveau = getString(difficulty.label),
                relire = { relireLesPhrases(manche) }
            )
        }

        /**
         * « Relire les phrases » (70.7.0) : les phrases de la manche,
         * complétées, le mot en vert, la phrase traduite (78.0.0) et le sens
         * du mot dessous. Ce que la partie
         * a fait lire, à relire sans enjeu : ni point ni chrono.
         */
        private fun relireLesPhrases(manche: List<ClozeQuestion>) {
            val ctx = context ?: return
            val d = resources.displayMetrics.density
            val constructeur = android.app.AlertDialog.Builder(ctx)
            val dc = constructeur.context
            val encre = dc.obtainStyledAttributes(intArrayOf(android.R.attr.textColorPrimary)).let {
                try { it.getColor(0, Color.parseColor("#1C1C1C")) } finally { it.recycle() }
            }
            val encreAttenuee = dc.obtainStyledAttributes(intArrayOf(android.R.attr.textColorSecondary)).let {
                try { it.getColor(0, Color.parseColor("#5F5F5F")) } finally { it.recycle() }
            }
            // Le vert des réponses justes sur un dialogue clair (5,13:1), un
            // vert pâle sur un dialogue sombre (4,99:1 sur #424242), mesurés.
            val vert = if (BilanPartie.sombre(encre)) Color.parseColor("#81C784") else couleurJuste
            val colonne = LinearLayout(dc).apply {
                orientation = LinearLayout.VERTICAL
                setPadding((24 * d).toInt(), (8 * d).toInt(), (24 * d).toInt(), (8 * d).toInt())
            }
            manche.forEachIndexed { i, q ->
                val glose = TranslationDictionary.traduire(ctx, q.answer)
                val phrase = SpannableString(q.completed).apply {
                    val debut = q.before.length
                    setSpan(ForegroundColorSpan(vert), debut, debut + q.answer.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    setSpan(StyleSpan(Typeface.BOLD), debut, debut + q.answer.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                val ligne = TextView(dc).apply {
                    text = android.text.SpannableStringBuilder("${i + 1}. ").append(phrase)
                    textSize = 16f
                    setTextColor(encre)
                    setLineSpacing(0f, 1.15f)
                }
                colonne.addView(LinearLayout(dc).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(0, if (i == 0) 0 else (12 * d).toInt(), 0, 0)
                    addView(ligne, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                    q.son?.takeIf { enLigne || com.example.kreyolkeyboard.carnet.FicheComplete.phraseGardee(ctx, it) }?.let {
                        addView(
                            com.example.kreyolkeyboard.carnet.FicheComplete.ecouterPhrase(dc, it, couleurJeu),
                            LinearLayout.LayoutParams((40 * d).toInt(), (40 * d).toInt()).apply { marginStart = (8 * d).toInt() }
                        )
                    }
                })
                traductionDe(q)?.let { (_, traduite) ->
                    colonne.addView(TextView(dc).apply {
                        text = traduite
                        textSize = 16f
                        setTextColor(encreAttenuee)
                        setLineSpacing(0f, 1.15f)
                        setPadding((18 * d).toInt(), (2 * d).toInt(), 0, 0)
                    })
                }
                if (glose != null) colonne.addView(TextView(dc).apply {
                    text = SpannableString(q.answer + " · " + glose).apply {
                        setSpan(StyleSpan(Typeface.BOLD), 0, q.answer.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    }
                    textSize = 14f
                    setTextColor(encreAttenuee)
                    setPadding((18 * d).toInt(), (2 * d).toInt(), 0, 0)
                })
            }
            constructeur
                .setTitle(getString(R.string.bilan_phrases_titre))
                .setOnDismissListener { com.example.kreyolkeyboard.carnet.FicheComplete.couperLeSon() }
                .setView(ScrollView(dc).apply { addView(colonne) })
                .setPositiveButton(getString(R.string.fermer), null)
                .show()
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }

        override fun onDestroyView() {
            super.onDestroyView()
            Fanfare.retirer(pastilleCri)
            pastilleCri = null
            enleverPochette()
            annulerAvance()
            optionButtons.clear()
            tuiles.clear()
            rootView = null
        }
    }

    /**
     * Fragment « Zuelwuert » : un nombre de 0 à 100, seul ou au bout d'une
     * opération, et quatre orthographes.
     *
     * Le seul jeu qui ne tire rien du dictionnaire : ses mots se calculent
     * (voir [ZuelenSpeller]). Il n'affiche donc pas de glose française — le
     * chiffre est déjà à l'écran, il est sa propre traduction.
     */
    class ZuelenFragment : Fragment() {
        private var rootView: ScrollView? = null

        private lateinit var tvScore: TextView
        private lateinit var tvProgress: TextView
        /** La manche en perles, une par question (71.1.0). */
        private lateinit var perles: com.example.kreyolkeyboard.table.Perles
        private lateinit var tvOperation: TextView
        private lateinit var tvConsigne: TextView
        private lateinit var tvFeedback: TextView
        private lateinit var optionsContainer: LinearLayout
        /** La fente sous le compteur, où l'on pose la tuile de l'orthographe (71.1.0). */
        private lateinit var fente: FrameLayout
        /** Une tuile vole vers la fente : le jeu attend qu'elle se pose. */
        private var enVol = false
        /** La question suivante, qui vient seule après la réponse (71.1.0). */
        private var avance: Runnable? = null
        private lateinit var btnNext: Button
        private lateinit var difficultyRow: LinearLayout

        /** Le nombre de la question, sur ses roues : voir [Compteur]. */
        private lateinit var compteur: CompteurView
        private lateinit var jaugeCombo: JaugeCombo
        private lateinit var btnJoker: Button
        private var pastilleBonus: View? = null
        /** La jauge des cartes rares, dans l'en-tête. */
        private lateinit var jaugeRare: JaugeEnJeu

        /** Le hasard du bonus surprise ; les captures le remplacent par un tirage écrit d'avance. */
        internal var hasard: kotlin.random.Random = kotlin.random.Random.Default

        /** La bonne graphie, qui tombe sous le compteur une fois la réponse donnée. */
        private lateinit var motTombe: LinearLayout

        private val optionButtons = mutableListOf<Button>()

        /**
         * Ce qui doit survivre à une rotation : la manche, la question en
         * cours, le score et la réponse déjà donnée. Même raison que pour
         * Kräizwuert, voir [CrosswordFragment.Partie].
         */
        class Partie : androidx.lifecycle.ViewModel() {
            var round: List<ZuelenQuestion> = emptyList()
            var questionIndex = 0
            var score = 0
            var answered = false
            /** La proposition touchée à la question en cours, -1 avant. */
            var choisi = -1
            var difficulty = ZuelenDifficulty.NORMALE
            val gagnes = LinkedHashMap<String, Int>()
            val neuves = mutableSetOf<String>()
            /** La série de bonnes réponses et les points de la manche. */
            var combo = Combo.Etat()
            /** Ce que la question en cours a rapporté de plus : le bonus. */
            var annonces: List<String> = emptyList()
            /** La fin de manche est comptée : étoiles, record et bouquet final. */
            var finComptee = false
            var etoiles = 0
            var bouquet = 0
            var record = false
            /** Le joker est en main ; [retirees] : les propositions qu'il a retirées à la question en cours. */
            var joker = false
            var retirees: List<Int> = emptyList()
            /** Les tuiles déjà essayées à la question en cours, qui ne sont pas entrées (71.1.0). */
            val essais = mutableListOf<Int>()
            /** Une perle par question : ce que la question a donné. */
            val perles = mutableListOf<com.example.kreyolkeyboard.table.Perles.Etat>()
            /** La plus longue série de la manche, et les tuiles posées à tort, pour le bilan. */
            var serieMax = 0
            var ratees = 0
            /** Ce que la manche finie a versé dans la jauge des cartes rares. */
            var gain: JaugeRare.Gain? = null
        }

        private val memoire by lazy {
            androidx.lifecycle.ViewModelProvider(this)[Partie::class.java]
        }

        private var round: List<ZuelenQuestion>
            get() = memoire.round
            set(valeur) { memoire.round = valeur }
        private var questionIndex: Int
            get() = memoire.questionIndex
            set(valeur) { memoire.questionIndex = valeur }
        private var score: Int
            get() = memoire.score
            set(valeur) { memoire.score = valeur }
        private var answered: Boolean
            get() = memoire.answered
            set(valeur) { memoire.answered = valeur }
        private var difficulty: ZuelenDifficulty
            get() = memoire.difficulty
            set(valeur) { memoire.difficulty = valeur }
        private var combo: Combo.Etat
            get() = memoire.combo
            set(valeur) { memoire.combo = valeur }

        private lateinit var boutonCarnet: TextView

        /**
         * Les numéraux bien orthographiés de la manche, avec leur valeur.
         *
         * La valeur suit la forme jusqu'au carnet : elle est la seule manière
         * de lire la rareté d'un composé, que le corpus ne contient pas.
         */
        private val gagnes get() = memoire.gagnes
        private val neuves get() = memoire.neuves
        private var pochette: View? = null

        /** La couleur de Zuelwuert sur le décor : tapis, barre (4,32:1, jamais sous du texte). */
        private val couleurDecor = Color.parseColor("#00897B")
        /** Sa version qui porte du texte : 6,61:1 sous du blanc. */
        private val couleurJeu = Color.parseColor("#00695C")
        private val couleurJuste = Color.parseColor(Encres.VERT)

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            // Un niveau du chemin s'ouvre à sa difficulté.
            if (savedInstanceState == null) com.example.kreyolkeyboard.chemin.Chemin
                .difficulteDemandee(requireContext(), "zuelwuert")?.let { difficulty = ZuelenDifficulty.fromLevel(it) }
            val activity = requireActivity() as SettingsActivity
            val dp = { v: Float -> TableDeJeu.dp(activity, v) }

            rootView = ScrollView(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                // La table de jeu commune (70.1.0) : le papier, le tapis
                // sarcelle, l'opération en carte blanche, les orthographes en tuiles.
                setBackgroundColor(Color.parseColor(TableDeJeu.PAPIER))
                isFillViewport = true

                val mainLayout = LinearLayout(activity).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(16f), dp(4f), dp(16f), dp(16f))

                    // L'en-tête commun : les règles et la nouvelle partie
                    // passent en icônes, la carte des règles disparaît du bas.
                    boutonCarnet = Pochette.bouton(this@ZuelenFragment, couleurJeu, petit = true)
                    addView(TableDeJeu.enTete(
                        activity, "🔢 Zuelwuert", couleurJeu, boutonCarnet,
                        regles = { TableDeJeu.montrerRegles(activity, texteDesRegles()) },
                        nouvelle = { startNewRound() },
                        retour = retourAuHub(this@ZuelenFragment)
                    ).also { jaugeRare = JaugeEnJeu(this@ZuelenFragment, it) })
                    clipChildren = false
                    clipToPadding = false

                    // La difficulté porte sur les tables tirées, sur la finesse
                    // des leurres, et — au niveau le plus dur — sur le fait que
                    // le produit n'est plus donné. Trois segments dans une pilule.
                    difficultyRow = TableDeJeu.segments(activity)
                    ZuelenDifficulty.values().forEach { niveau ->
                        val bouton = TableDeJeu.segment(activity).apply {
                            setText(niveau.label)
                            tag = niveau
                            setOnClickListener {
                                difficulty = niveau
                                startNewRound()
                            }
                        }
                        difficultyRow.addView(bouton)
                    }
                    addView(difficultyRow)

                    // La question en cours à gauche, le score à droite, la barre entre les deux.
                    tvProgress = TextView(activity).apply {
                        text = getString(R.string.sa_question_2, ZuelenData.QUESTIONS_PER_ROUND)
                        textSize = 13f
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                        maxLines = 1
                    }
                    perles = com.example.kreyolkeyboard.table.Perles(activity, couleurJeu)
                    tvScore = TextView(activity).apply {
                        text = "0 / ${ZuelenData.QUESTIONS_PER_ROUND}"
                        textSize = 14f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                        maxLines = 1
                    }
                    addView(TableDeJeu.ligneProgression(activity, tvProgress, perles, tvScore))

                    // Le combo, comme dans Wuertlück : les bonnes réponses
                    // d'affilée font monter les points.
                    jaugeCombo = JaugeCombo(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(8f) }
                    }
                    addView(jaugeCombo)

                    // Les chances du bonus surprise, toujours à l'écran
                    // (GAMIFICATION-CARNET.md §10), en une puce.
                    addView(TableDeJeu.puceChance(
                        activity,
                        getString(
                            R.string.bonus_chances_nombres,
                            BonusSurprise.Lot.BRILLANT.surN,
                            BonusSurprise.casesDoubleSansCarte,
                            BonusSurprise.TIRAGES
                        )
                    ))

                    // Le tapis : l'opération et son compteur en carte blanche,
                    // le joker, puis les orthographes en tuiles.
                    addView(LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(10f) }
                        TableDeJeu.poserTapis(this, couleurDecor)
                        // La tuile qui vole jusqu'à la fente ne doit pas être rognée.
                        clipChildren = false
                        clipToPadding = false
                        // Un toucher sur la table après la réponse : la suite tout de suite.
                        setOnClickListener { passer() }

                        val operationCard = LinearLayout(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { bottomMargin = dp(12f) }
                            orientation = LinearLayout.VERTICAL
                            gravity = Gravity.CENTER_HORIZONTAL
                            setPadding(dp(14f), dp(14f), dp(14f), dp(12f))
                            TableDeJeu.carte(this)
                            setOnClickListener { passer() }

                            // L'opération en texte, puis le nombre sur son compteur.
                            val ligneOperation = LinearLayout(activity).apply {
                                layoutParams = LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.WRAP_CONTENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                )
                                orientation = LinearLayout.HORIZONTAL
                                gravity = Gravity.CENTER_VERTICAL
                            }
                            tvOperation = TextView(activity).apply {
                                layoutParams = LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.WRAP_CONTENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                )
                                textSize = 34f
                                gravity = Gravity.CENTER
                                setTypeface(null, Typeface.BOLD)
                                setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                            }
                            ligneOperation.addView(tvOperation)
                            compteur = CompteurView(activity)
                            ligneOperation.addView(compteur)
                            addView(ligneOperation)

                            // La consigne et le mot qui tombe occupent la même
                            // place, réservée pour le plus haut des deux : sans
                            // cela, les propositions descendraient d'un cran au
                            // moment où l'on vient d'en toucher une.
                            // C'est aussi la fente où se pose la tuile (71.1.0) :
                            // un creux dans la carte, cerclé quand une tuile le vise.
                            val sousLeNombre = FrameLayout(activity).apply {
                                layoutParams = LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                ).apply { topMargin = dp(8f) }
                                minimumHeight = dp(52f)
                                setPadding(dp(10f), dp(8f), dp(10f), dp(8f))
                            }
                            fente = sousLeNombre
                            tvConsigne = TextView(activity).apply {
                                layoutParams = FrameLayout.LayoutParams(
                                    FrameLayout.LayoutParams.MATCH_PARENT,
                                    FrameLayout.LayoutParams.WRAP_CONTENT,
                                    Gravity.CENTER
                                )
                                textSize = 13f
                                gravity = Gravity.CENTER
                                setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                            }
                            sousLeNombre.addView(tvConsigne)
                            motTombe = LinearLayout(activity).apply {
                                layoutParams = FrameLayout.LayoutParams(
                                    FrameLayout.LayoutParams.WRAP_CONTENT,
                                    FrameLayout.LayoutParams.WRAP_CONTENT,
                                    Gravity.CENTER
                                )
                                orientation = LinearLayout.HORIZONTAL
                                gravity = Gravity.CENTER_VERTICAL
                                visibility = View.INVISIBLE
                                // Une ligne vide à la taille du mot, pour que la
                                // place soit réservée dès la question.
                                addView(lettresDuMot(activity, " "))
                            }
                            sousLeNombre.addView(motTombe)
                            addView(sousLeNombre)
                        }
                        addView(operationCard)

                        // Le joker : gagné par trois bonnes réponses d'affilée, il
                        // retire deux mauvaises orthographes.
                        btnJoker = TableDeJeu.boutonJoker(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { bottomMargin = dp(10f) }
                            setOnClickListener { utiliserJoker() }
                        }
                        addView(btnJoker)

                        // Une tuile de bois par ligne (71.1.0) : « fënnefasiwwenzeg »
                        // et son leurre allemand ne tiennent pas côte à côte. On la
                        // touche et elle vole jusqu'à la fente, ou on l'y glisse.
                        // Elles se dessinent au-dessus de la carte, qui a son
                        // élévation : sans quoi la tuile volerait dessous.
                        optionsContainer = LinearLayout(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                            orientation = LinearLayout.VERTICAL
                            clipChildren = false
                            clipToPadding = false
                            translationZ = dp(4f).toFloat()
                        }
                        repeat(ZuelenData.OPTIONS_PER_QUESTION) { position ->
                            val tuile = TableDeJeu.tuileBois(activity).apply {
                                layoutParams = LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    dp(56f)
                                ).apply {
                                    if (position < ZuelenData.OPTIONS_PER_QUESTION - 1) bottomMargin = dp(8f)
                                }
                            }
                            com.example.kreyolkeyboard.table.Glisser.brancher(
                                tuile,
                                cible = { boiteDeLaFente() },
                                survol = { vise -> peindreFente(if (vise) EtatFente.VISEE else EtatFente.VIDE) },
                                poser = { poserTuile(position) },
                                actif = { peutJouer() },
                                prise = { view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) } }
                            )
                            optionButtons.add(tuile)
                            optionsContainer.addView(tuile)
                        }
                        addView(optionsContainer)
                    })

                    // Le verdict, sur le papier : le vert y tient 4,84:1,
                    // le rouge 5,31:1.
                    tvFeedback = TextView(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(8f) }
                        textSize = 14f
                        setLineSpacing(0f, 1.2f)
                        gravity = Gravity.CENTER
                        visibility = View.GONE
                    }
                    addView(tvFeedback)

                    // Plus de bouton « Suivant » pendant la manche (71.1.0) :
                        // la question suivante vient seule. Il ne reste que pour
                        // un lecteur d'écran, qui n'a pas à courir après le délai.
                    btnNext = TableDeJeu.boutonPlein(
                        activity, getString(R.string.sa_question_suivante), couleurJeu
                    ).apply {
                        visibility = View.GONE
                        setOnClickListener { goToNextQuestion() }
                    }
                    addView(btnNext)
                }

                addView(mainLayout)

                post {
                    // Même précaution que les autres jeux : ce post() peut
                    // s'exécuter après un changement d'onglet.
                    if (isAdded) {
                        if (round.isEmpty()) startNewRound() else reprendre()
                    }
                }
            }

            return rootView!!
        }

        private fun startNewRound() {
            // Les nombres qui manquent à la série passent devant : sans eux,
            // finir les 101 demanderait des dizaines de manches de hasard.
            val manquants = context?.let { ctx ->
                val gagnes = Carnet.nombres(ctx)
                Series.NOMBRES.filterNotTo(HashSet()) { it in gagnes }
            }.orEmpty()
            round = ZuelenData.newRound(difficulty, manquants = manquants)
            questionIndex = 0
            score = 0
            answered = false
            gagnes.clear()
            neuves.clear()
            combo = Combo.Etat()
            memoire.annonces = emptyList()
            memoire.finComptee = false
            memoire.joker = false
            memoire.retirees = emptyList()
            memoire.essais.clear()
            memoire.perles.clear()
            repeat(round.size) { memoire.perles += com.example.kreyolkeyboard.table.Perles.Etat.A_VENIR }
            memoire.serieMax = 0
            memoire.ratees = 0
            memoire.gain = null
            jaugeRare.nouvelle()
            annulerAvance()
            jaugeCombo.montrer(combo, anime = false)
            Fanfare.retirer(pastilleBonus)
            enleverPochette()
            context?.let { Pochette.rafraichir(boutonCarnet, it) }
            tvScore.text = "0 / ${round.size.coerceAtLeast(1)}"
            highlightDifficulty()
            if (round.isNotEmpty()) renderQuestion()
        }

        /**
         * Après une rotation : la même question, et la réponse déjà donnée
         * reste affichée sans compter une seconde fois.
         */
        private fun reprendre() {
            context?.let { Pochette.rafraichir(boutonCarnet, it) }
            tvScore.text = "$score / ${round.size}"
            val choisi = memoire.choisi
            val annonces = memoire.annonces
            val retirees = memoire.retirees
            val essais = memoire.essais.toList()
            highlightDifficulty()
            if (!memoire.finComptee) jaugeRare.reprendre(pointsPromis())
            renderQuestion(anime = false)
            memoire.retirees = retirees
            memoire.essais += essais
            essais.forEach { optionButtons.getOrNull(it)?.let { t -> eteindreSansBouger(t) } }
            appliquerJoker()
            if (choisi >= 0) {
                answered = true
                memoire.choisi = choisi
                memoire.annonces = annonces
                jaugeCombo.montrer(combo, anime = false, annonces = annonces)
                montrerVerdict(choisi, anime = false)
                programmerAvance()
            }
        }

        private fun highlightDifficulty() {
            val ctx = context ?: return
            for (i in 0 until difficultyRow.childCount) {
                val bouton = difficultyRow.getChildAt(i) as Button
                val actif = bouton.tag == difficulty
                // Le segment actif en sarcelle foncé, texte blanc (6,61:1).
                TableDeJeu.marquerSegment(bouton, actif, couleurJeu)
                // Le meilleur résultat de cette difficulté, en étoiles.
                val niveau = bouton.tag as ZuelenDifficulty
                val record = Etoiles.record(ctx, cleEtoiles(niveau))
                bouton.text = getString(niveau.label) + if (record > 0) " " + Etoiles.texte(record) else ""
            }
        }

        private fun cleEtoiles(niveau: ZuelenDifficulty) = "zuelwuert_" + niveau.name

        /** Ce que la partie promet à la jauge des cartes rares, si elle se finit. */
        private fun pointsPromis() = JaugeRare.pointsPour(cleEtoiles(difficulty), Etoiles.pour(score, round.size))

        /** Compte la fin de manche une seule fois : bouquet final, étoiles, record, jauge. */
        private fun compterLaFin() {
            if (memoire.finComptee) return
            val ctx = context ?: return
            memoire.finComptee = true
            memoire.bouquet = Etoiles.bouquet(combo.serie)
            combo = combo.copy(points = combo.points + memoire.bouquet)
            memoire.etoiles = Etoiles.pour(score, round.size)
            val cle = cleEtoiles(difficulty)
            memoire.gain = jaugeRare.finir(JaugeRare.sources(cle, memoire.etoiles)) {
                memoire.record = Etoiles.noter(ctx, cle, memoire.etoiles)
            }
            jaugeCombo.montrer(combo, anime = false)
            highlightDifficulty()
        }

        /**
         * Fait avancer le combo après une réponse, et tire le bonus surprise
         * d'une bonne réponse : un brillant sur la carte du nombre, ou les
         * points doublés. Une erreur vide la jauge, sans rien de plus.
         *
         * Rend le geste à faire sentir : le cran le plus haut de ce que la
         * réponse a déclenché (voir [Sensations.Geste]).
         */
        private fun compterCombo(forme: String, juste: Boolean): Sensations.Geste {
            val ctx = context ?: return Sensations.Geste.ESSAI_RATE
            combo = combo.apres(juste)
            memoire.serieMax = maxOf(memoire.serieMax, combo.serie)
            val anime = !Pochette.animationsReduites(ctx)
            val annonces = mutableListOf<String>()
            var geste = if (juste) Sensations.Geste.MOT_TROUVE else Sensations.Geste.ESSAI_RATE
            if (juste && Combo.palierAtteint(combo.serie)) geste = Sensations.Geste.PALIER
            // Le sans-faute, à la dernière question : un grand moment.
            if (juste && questionIndex + 1 >= round.size && score == round.size) geste = Sensations.Geste.GRAND_MOMENT
            if (juste && Joker.gagneParLaSerie(combo.serie, memoire.joker, memoire.retirees.isNotEmpty())) {
                geste = Sensations.plusFort(geste, Sensations.Geste.PALIER)
                memoire.joker = true
                annonces += getString(R.string.joker_gagne_serie, combo.serie)
            }
            var lot = if (juste) BonusSurprise.tirerSansCarte(hasard) else null
            if (lot == BonusSurprise.Lot.BRILLANT) {
                if (Carnet.faireBriller(ctx, forme)) {
                    Pochette.rafraichir(boutonCarnet, ctx)
                    annonces += getString(R.string.bonus_brillant, forme)
                } else {
                    lot = BonusSurprise.Lot.DOUBLE
                }
            }
            if (lot == BonusSurprise.Lot.DOUBLE) {
                val avant = combo.points
                combo = combo.doubler()
                annonces += getString(R.string.bonus_double, combo.points - avant)
            }
            memoire.annonces = annonces
            jaugeCombo.montrer(combo, anime, annonces)
            Fanfare.retirer(pastilleBonus)
            if (lot == null) return geste
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return Sensations.Geste.GRAND_MOMENT
            val question = round.getOrNull(questionIndex)
            val juste = question?.options?.indexOfFirst { it.juste } ?: -1
            val hauteur = if (juste >= 0 && juste < optionButtons.size / 2) 0.75f else 0.25f
            pastilleBonus = Fanfare.afficher(
                hote, optionsContainer, getString(R.string.bonus_titre), annonces.last(),
                BonusSurprise.STYLE, anime, hauteur
            )
            return Sensations.Geste.GRAND_MOMENT
        }

        /**
         * Pose la question. Le nombre roule sur son compteur quand il est
         * donné ([anime], hors animations réduites) ; au niveau difficile,
         * le compteur montre « ? » jusqu'à la réponse.
         */
        private fun renderQuestion(anime: Boolean = true) {
            val question = round[questionIndex]
            answered = false
            memoire.choisi = -1

            memoire.annonces = emptyList()
            jaugeCombo.montrer(combo, anime = false)
            memoire.essais.clear()
            annulerAvance()
            enVol = false
            peindreFente(EtatFente.VIDE)

            tvProgress.text = getString(R.string.sa_question, questionIndex + 1, round.size)
            tvOperation.text = question.avantLeNombre
            tvOperation.visibility = if (question.avantLeNombre.isEmpty()) View.GONE else View.VISIBLE
            when {
                !question.montreLeProduit -> compteur.cacher()
                anime && !Pochette.animationsReduites(requireContext()) -> compteur.rouler(question.nombre)
                else -> compteur.montrer(question.nombre)
            }
            tvConsigne.visibility = View.VISIBLE
            motTombe.animate().cancel()
            for (i in 0 until motTombe.childCount) motTombe.getChildAt(i).animate().cancel()
            motTombe.visibility = View.INVISIBLE
            tvConsigne.text = if (question.montreLeProduit)
                getString(R.string.sa_comment_ecrit_ce_nombre)
            else
                getString(R.string.sa_calculez_puis_choisissez_orthographe)
            tvFeedback.visibility = View.GONE
            btnNext.visibility = View.GONE

            optionButtons.forEachIndexed { position, tuile ->
                com.example.kreyolkeyboard.table.Glisser.remettre(tuile)
                val proposition = question.options.getOrNull(position)
                if (proposition == null) {
                    tuile.visibility = View.GONE
                } else {
                    tuile.visibility = View.VISIBLE
                    tuile.text = proposition.texte
                    tuile.isEnabled = true
                    tuile.contentDescription = null
                    TableDeJeu.peindreTuile(tuile, TableDeJeu.EtatTuile.LIBRE)
                }
            }
            memoire.retirees = emptyList()
            majPerles()
            majJoker()
        }

        /** Le bouton du joker, selon qu'on le tient, qu'il a servi ou qu'il reste à gagner. */
        private fun majJoker() {
            if (round.isEmpty()) {
                btnJoker.visibility = View.GONE
                return
            }
            btnJoker.visibility = View.VISIBLE
            val tenu = memoire.joker && memoire.retirees.isEmpty()
            btnJoker.text = when {
                memoire.retirees.isNotEmpty() -> getString(R.string.joker_utilise)
                memoire.joker -> getString(R.string.joker_utiliser)
                else -> getString(R.string.joker_a_gagner_serie, Joker.SERIE)
            }
            btnJoker.isEnabled = tenu && !answered
            TableDeJeu.peindreJoker(btnJoker, tenu, couleurJeu)
        }

        /** Joue le joker : deux mauvaises orthographes s'éteignent. */
        private fun utiliserJoker() {
            if (!memoire.joker || answered || enVol || round.isEmpty()) return
            val question = round[questionIndex]
            // Le joker ne retire pas une tuile déjà essayée : éteinte, elle ne trompe plus.
            val restantes = question.options.indices.filter { it !in memoire.essais }
            val juste = question.options.firstOrNull { it.juste }?.texte ?: return
            memoire.retirees = Joker.retirer(restantes.map { question.options[it].texte }, juste, hasard)
                .map { restantes[it] }
            memoire.joker = false
            view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
            appliquerJoker(anime = !Pochette.animationsReduites(requireContext()))
        }

        /**
         * Éteint les propositions retirées par le joker. [anime] quand on
         * vient de le jouer (71.1.0, comme Wuertlück) : le joker scintille et
         * les deux tuiles tombent en miettes avant de laisser leur place
         * creuse ; à la reprise d'une partie, elles sont creuses tout de suite.
         */
        private fun appliquerJoker(anime: Boolean = false) {
            val hote = if (anime) activity?.findViewById<ViewGroup>(android.R.id.content) else null
            if (hote != null && btnJoker.isAttachedToWindow) {
                val ou = IntArray(2).also { btnJoker.getLocationInWindow(it) }
                com.example.kreyolkeyboard.table.Gerbe.lancer(
                    hote, ou[0] + btnJoker.width / 2f, ou[1] + btnJoker.height / 2f,
                    intArrayOf(Color.parseColor("#FFD54F"), Color.parseColor("#FFB300"), couleurJeu),
                    nombre = 14, vitesse = 0.6f, montee = 0.9f, pesanteur = 0.6f, duree = 600L, graine = 3
                )
            }
            memoire.retirees.forEachIndexed { k, i ->
                optionButtons.getOrNull(i)?.let { t ->
                    t.isEnabled = false
                    if (hote != null && t.isAttachedToWindow && t.visibility == View.VISIBLE) {
                        com.example.kreyolkeyboard.table.Gerbe.emietter(hote, t, 120L + k * 140L) {
                            if (isAdded) TableDeJeu.peindreTuile(t, TableDeJeu.EtatTuile.VIDE)
                        }
                    } else {
                        TableDeJeu.peindreTuile(t, TableDeJeu.EtatTuile.VIDE)
                    }
                }
            }
            majJoker()
        }

        /** Les états de la fente sous le compteur. */
        private enum class EtatFente { VIDE, VISEE, REMPLIE }

        /**
         * Peint la fente : un creux pendant la question, cerclé de la
         * couleur du jeu quand une tuile la vise, une plaque blanche cerclée
         * de vert une fois la bonne orthographe posée.
         */
        private fun peindreFente(etat: EtatFente) {
            val ctx = context ?: return
            val d = resources.displayMetrics.density
            fente.background = when (etat) {
                EtatFente.VIDE -> TableDeJeu.creux(ctx, 10f)
                EtatFente.VISEE -> GradientDrawable().apply {
                    cornerRadius = 10 * d
                    setColor(Color.parseColor(TableDeJeu.CREUX))
                    setStroke((2 * d).toInt(), couleurJeu)
                }
                EtatFente.REMPLIE -> GradientDrawable().apply {
                    cornerRadius = 10 * d
                    setColor(Color.WHITE)
                    setStroke((2 * d).toInt(), couleurJuste)
                }
            }
        }

        /** La boîte de la fente, en coordonnées de fenêtre. */
        private fun boiteDeLaFente(): android.graphics.RectF? {
            if (!fente.isAttachedToWindow || fente.width == 0) return null
            val ou = IntArray(2).also { fente.getLocationInWindow(it) }
            return android.graphics.RectF(
                ou[0].toFloat(), ou[1].toFloat(),
                (ou[0] + fente.width).toFloat(), (ou[1] + fente.height).toFloat()
            )
        }

        /** Le jeu accepte une tuile : une question en cours, pas encore résolue, rien en vol. */
        private fun peutJouer(): Boolean = round.isNotEmpty() && !answered && !enVol

        /**
         * Pose la tuile [position] : elle vole jusqu'à la fente, puis la
         * réponse se juge ([onOptionChosen]). Sans animation, tout de suite.
         */
        private fun poserTuile(position: Int) {
            if (!peutJouer()) return
            val tuile = optionButtons.getOrNull(position) ?: return
            if (position in memoire.essais || position in memoire.retirees) return
            val boite = boiteDeLaFente()
            val anime = !Pochette.animationsReduites(requireContext())
            if (boite == null || !anime) { onOptionChosen(position); return }
            enVol = true
            com.example.kreyolkeyboard.table.Glisser.voler(tuile, boite, anime) {
                enVol = false
                if (isAdded) onOptionChosen(position)
            }
        }

        /** La tuile [position], qui n'est pas entrée : elle se dandine, revient et s'éteint. */
        private fun eteindre(position: Int) {
            val tuile = optionButtons.getOrNull(position) ?: return
            val ctx = context ?: return
            peindreFente(EtatFente.VIDE)
            if (tuile.translationX == 0f && tuile.translationY == 0f) {
                eteindreSansBouger(tuile)
                return
            }
            enVol = true
            com.example.kreyolkeyboard.table.Glisser.refuser(tuile, !Pochette.animationsReduites(ctx)) {
                enVol = false
                if (isAdded) eteindreSansBouger(tuile)
            }
        }

        private fun eteindreSansBouger(tuile: Button) {
            com.example.kreyolkeyboard.table.Glisser.remettre(tuile)
            tuile.isEnabled = false
            TableDeJeu.peindreTuile(tuile, TableDeJeu.EtatTuile.ETEINTE)
        }

        /** Les perles de la manche, la question en cours cerclée. */
        private fun majPerles() {
            perles.montrer(memoire.perles.toList(), if (answered) -1 else questionIndex)
        }

        /**
         * Après la réponse, la question suivante vient seule (71.1.0) ; un
         * toucher sur la table l'appelle plus tôt. Le délai laisse le temps
         * de lire la décomposition du nombre, et plus quand le compteur roule,
         * que la règle d'Eifel se joue ou qu'une annonce passe. Avec un
         * lecteur d'écran, c'est le bouton qui fait avancer.
         */
        private fun programmerAvance() {
            annulerAvance()
            val vue = view ?: return
            val ctx = context ?: return
            if (lecteurDEcran(ctx)) {
                btnNext.visibility = View.VISIBLE
                btnNext.text =
                    if (questionIndex + 1 >= round.size) TableDeJeu.sansEmoji(getString(R.string.sa_voir_le_resultat))
                    else TableDeJeu.sansEmoji(getString(R.string.sa_question_suivante))
                return
            }
            val question = round.getOrNull(questionIndex) ?: return
            var delai = 2_600L
            if (!question.montreLeProduit) delai += Compteur.arret(1)
            if (Compteur.morceaux(question.nombre).plaquette.isNotEmpty()) delai += 1_000L
            if (memoire.essais.isNotEmpty()) delai += 1_200L
            if (memoire.annonces.isNotEmpty()) delai += 1_000L
            val r = Runnable { avance = null; if (isAdded && answered) goToNextQuestion() }
            avance = r
            vue.postDelayed(r, delai)
        }

        private fun lecteurDEcran(ctx: android.content.Context): Boolean =
            (ctx.getSystemService(android.content.Context.ACCESSIBILITY_SERVICE) as? android.view.accessibility.AccessibilityManager)
                ?.isTouchExplorationEnabled == true

        private fun annulerAvance() {
            avance?.let { view?.removeCallbacks(it) }
            avance = null
        }

        /** Un toucher sur la table après la réponse : la suite tout de suite. */
        private fun passer() {
            if (answered && !enVol && round.isNotEmpty()) goToNextQuestion()
        }

        /**
         * La récompense en images d'une bonne réponse du premier coup
         * (71.1.0, comme Wuertlück) : une gerbe jaillit de la fente et les
         * points gagnés s'envolent vers le combo. Rien en animations réduites.
         */
        private fun recompenser(points: Int) {
            val ctx = context ?: return
            if (Pochette.animationsReduites(ctx)) return
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
            fente.post {
                if (!isAdded) return@post
                val boite = boiteDeLaFente() ?: return@post
                com.example.kreyolkeyboard.table.Gerbe.lancer(
                    hote, boite.centerX(), boite.centerY(),
                    com.example.kreyolkeyboard.table.Gerbe.couleursJuste(couleurJeu)
                )
                com.example.kreyolkeyboard.table.Gerbe.envoler(hote, "+$points", boite, jaugeCombo.vuePoints)
            }
        }

        private fun onOptionChosen(position: Int) {
            if (answered || round.isEmpty()) return
            val question = round[questionIndex]
            val choix = question.options.getOrNull(position) ?: return
            if (position in memoire.essais || position in memoire.retirees) return

            // Une orthographe qui n'entre pas (71.1.0) : la tuile revient et
            // s'éteint, et l'on peut réessayer. La question compte comme
            // manquée dès le premier essai, le combo retombe, et rien ne sonne.
            if (!choix.juste) {
                val premier = memoire.essais.isEmpty()
                memoire.essais += position
                memoire.ratees++
                if (premier) compterCombo(choix.texte, false)
                view?.let { Sensations.jouer(it, Sensations.Geste.ESSAI_RATE) }
                eteindre(position)
                majJoker()
                return
            }

            answered = true
            memoire.choisi = position
            // Retrouvée après un essai : le nombre s'écrit et s'explique, mais
            // l'orthographe a été cherchée par élimination. Ni point, ni carte,
            // ni combo : le geste d'une tuile posée, sans plus.
            if (memoire.essais.isNotEmpty()) {
                memoire.perles[questionIndex] = com.example.kreyolkeyboard.table.Perles.Etat.APRES_ESSAI
                view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
                montrerVerdict(position)
                majJoker()
                programmerAvance()
                return
            }
            memoire.perles[questionIndex] = com.example.kreyolkeyboard.table.Perles.Etat.JUSTE
            score++
            tvScore.text = "$score / ${round.size}"
            encarter(choix.texte, question.nombre)
            val pointsAvant = combo.points
            // Un seul son pour la réponse, au cran le plus haut (61.0.0), qui
            // monte d'un demi-ton à chaque bonne réponse de la série (71.1.0).
            val geste = compterCombo(choix.texte, true)
            view?.let { Sensations.jouer(it, geste, (combo.serie - 1).toFloat()) }

            montrerVerdict(position)
            recompenser(combo.points - pointsAvant)
            // L'un après l'autre : d'abord les points, ensuite la jauge.
            jaugeRare.avancer(pointsPromis(), com.example.kreyolkeyboard.table.Gerbe.ENVOL) { boiteDeLaFente() }
            majJoker()
            programmerAvance()
        }

        /**
         * Fige les propositions et donne le verdict de la proposition
         * [position]. [anime] fait rouler le compteur du niveau difficile et
         * tomber la bonne graphie ; après une rotation, tout se pose sans
         * bouger.
         */
        private fun montrerVerdict(position: Int, anime: Boolean = true) {
            val question = round[questionIndex]
            val choix = question.options.getOrNull(position) ?: return
            // La bonne tuile est entrée dans la fente : elle y devient le mot
            // qui tombe ; les autres se figent, éteintes (71.1.0).
            optionButtons.forEachIndexed { i, tuile ->
                tuile.isEnabled = false
                when {
                    i == position -> {
                        com.example.kreyolkeyboard.table.Glisser.remettre(tuile)
                        tuile.visibility = View.INVISIBLE
                    }
                    i in memoire.retirees -> TableDeJeu.peindreTuile(tuile, TableDeJeu.EtatTuile.VIDE)
                    question.options.getOrNull(i) != null -> TableDeJeu.peindreTuile(tuile, TableDeJeu.EtatTuile.ETEINTE)
                }
            }
            peindreFente(EtatFente.REMPLIE)
            if (anime && !Pochette.animationsReduites(requireContext())) {
                fente.scaleX = 1.06f; fente.scaleY = 1.06f
                fente.animate().scaleX(1f).scaleY(1f).setDuration(320)
                    .setInterpolator(android.view.animation.OvershootInterpolator(2f)).start()
            }

            // Le résultat reste caché pendant la question au niveau difficile ;
            // une fois répondu il n'y a plus de raison de le taire.
            val bouge = anime && !Pochette.animationsReduites(requireContext())
            if (!question.montreLeProduit) {
                if (bouge) compteur.rouler(question.nombre) else compteur.montrer(question.nombre)
            }
            // Le mot tombe dans l'ordre où il se dit : l'unité quand sa roue
            // s'arrête, la dizaine quand la sienne s'arrête.
            if (!question.montreLeProduit && bouge)
                faireTomber(question.nombre, bouge, Compteur.arret(0), Compteur.arret(1))
            else
                faireTomber(question.nombre, bouge, 0L, Compteur.ECART)
            // Après une bonne réponse, chaque roue claque en s'arrêtant,
            // l'unité d'abord (61.0.0). Après une erreur, le compteur se tait.
            if (choix.juste && bouge && !question.montreLeProduit) view?.let { v ->
                for (rang in 0 until Compteur.roues(question.nombre)) {
                    Sensations.jouer(v, Sensations.Geste.LETTRE, delai = Compteur.arret(rang))
                }
            }

            // C'est ici que le jeu enseigne : la raison de la faute commise,
            // pas seulement le verdict. Une bonne réponse rappelle la forme.
            // Du premier coup, la décomposition du nombre, en vert. Après un
            // essai, ce qui clochait dans la première tuile essayée, puis la
            // décomposition, à l'encre de la table : ni croix, ni rouge (71.1.0).
            tvFeedback.apply {
                val ctx = requireContext()
                val raison = choix.raison.texte(ctx)
                val essai = memoire.essais.firstOrNull()?.let { question.options.getOrNull(it) }
                if (essai == null) {
                    text = getString(R.string.zuelen_juste, raison)
                    setTextColor(couleurJuste)
                } else {
                    text = essai.raison.texte(ctx) + "\n" + raison
                    setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                }
                visibility = View.VISIBLE
            }
            majPerles()
        }

        /** Une lettre ou un morceau du mot qui tombe, à la taille du mot. */
        private fun lettresDuMot(ctx: android.content.Context, texte: String) = TextView(ctx).apply {
            text = texte
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            setTextColor(couleurJuste)
            includeFontPadding = false
        }

        /**
         * La bonne graphie tombe sous le compteur, dans l'ordre où elle se
         * dit : l'unité et sa liaison après [delaiUnites], la dizaine après
         * [delaiDizaines] (`fënnefa`, puis `fofzeg`). Quand la règle d'Eifel
         * fait tomber le n de la liaison (`sechsafofzeg`), le mot arrive
         * d'abord avec son n sur une plaquette (`sechsanfofzeg`), puis la
         * plaquette tombe et le mot se referme : la règle se voit au lieu de
         * se lire.
         */
        private fun faireTomber(nombre: Int, anime: Boolean, delaiUnites: Long, delaiDizaines: Long) {
            val ctx = context ?: return
            val morceaux = Compteur.morceaux(nombre)
            val d = resources.displayMetrics.density
            motTombe.animate().cancel()
            for (i in 0 until motTombe.childCount) motTombe.getChildAt(i).animate().cancel()
            motTombe.removeAllViews()
            motTombe.contentDescription = morceaux.mot
            val avant = lettresDuMot(ctx, morceaux.avant)
            motTombe.addView(avant)
            val plaquette = morceaux.plaquette.takeIf { it.isNotEmpty() && anime }?.let {
                lettresDuMot(ctx, it).apply {
                    setTextColor(Color.parseColor("#AD5600"))
                    setPadding((3 * d).toInt(), 0, (3 * d).toInt(), 0)
                    background = GradientDrawable().apply {
                        cornerRadius = 4 * d
                        setColor(Color.parseColor("#FFF3E0"))
                        setStroke((1 * d).toInt(), Color.parseColor("#AD5600"))
                    }
                }
            }
            plaquette?.let { motTombe.addView(it) }
            val apres = morceaux.apres.takeIf { it.isNotEmpty() }?.let { lettresDuMot(ctx, it) }
            apres?.let { motTombe.addView(it) }
            tvConsigne.visibility = View.INVISIBLE
            motTombe.visibility = View.VISIBLE

            motTombe.alpha = 1f
            motTombe.translationY = 0f
            if (!anime) return

            // Chaque morceau tombe à son tour ; la plaquette arrive avec
            // l'unité, dont elle est la liaison.
            fun tomber(vue: View, delai: Long) = vue.apply {
                alpha = 0f
                translationY = -28 * d
            }.animate()
                .setStartDelay(delai)
                .alpha(1f).translationY(0f)
                .setDuration(320)
                .setInterpolator(android.view.animation.OvershootInterpolator(2f))
            val unites = tomber(avant, delaiUnites)
            plaquette?.let { tomber(it, delaiUnites) }
            val dernier = apres?.let { tomber(it, delaiDizaines) } ?: unites
            dernier.withEndAction {
                    plaquette ?: return@withEndAction
                    plaquette.animate()
                        .setStartDelay(450)
                        .translationY(36 * d).rotation(35f).alpha(0f)
                        .setDuration(380)
                        .setInterpolator(android.view.animation.AccelerateInterpolator())
                        .withEndAction {
                            // La place du n se referme.
                            val depart = plaquette.width
                            ValueAnimator.ofInt(depart, 0).apply {
                                duration = 160
                                addUpdateListener {
                                    plaquette.layoutParams = plaquette.layoutParams.apply {
                                        width = it.animatedValue as Int
                                    }
                                }
                                addListener(object : android.animation.AnimatorListenerAdapter() {
                                    override fun onAnimationEnd(animation: android.animation.Animator) {
                                        plaquette.visibility = View.GONE
                                    }
                                })
                                start()
                            }
                        }
                }
        }

        /** Les règles, et d'où viennent les orthographes, derrière le « ? » de l'en-tête. */
        private fun texteDesRegles(): String =
            getString(R.string.sa_une_multiplication_et_quatre_facons) +
                "\n\n" + getString(R.string.combo_regle_nombres) +
                "\n\n" + getString(R.string.bonus_regle_nombres) +
                "\n\n" + getString(R.string.etoiles_regle) +
                "\n\n" + getString(R.string.joker_regle_nombres, Joker.SERIE) +
                "\n\n" + getString(R.string.sa_orthographes_verifiees_contre_le_letzebuerger)

        private fun goToNextQuestion() {
            // On n'avance qu'après la bonne réponse, et une seule fois :
            // l'avance programmée et un toucher ne se cumulent pas (71.1.0).
            if (!answered || memoire.finComptee) return
            annulerAvance()
            if (questionIndex + 1 >= round.size) {
                endRound()
                return
            }
            questionIndex++
            renderQuestion()
        }

        /**
         * Verse au carnet le numéral **bien orthographié**.
         *
         * Une réponse fausse ne donne rien : la bonne forme s'affiche alors en
         * vert, mais elle a été montrée, pas écrite. Et une même manche ne tire
         * jamais deux fois le même produit, donc jamais deux fois la même
         * carte.
         */
        private fun encarter(forme: String, valeur: Int) {
            val ctx = context ?: return
            if (forme.isBlank()) return
            if (Carnet.ajouter(ctx, forme, JeuCarte.ZUELWUERT, valeur)) neuves.add(forme)
            gagnes[forme] = valeur
            Pochette.rafraichir(boutonCarnet, ctx)
        }

        /** La pochette d'abord, le bilan de manche ensuite. */
        private fun endRound() {
            val manche = round
            compterLaFin()
            Fanfare.retirer(pastilleBonus)
            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.ZUELWUERT,
                formes = gagnes.keys.toList(),
                neuves = HashSet(neuves),
                encoreValide = { round === manche },
                surVue = { pochette = it },
                surFin = { if (isAdded && round === manche) montrerLeBilan() }
            )
        }

        private fun montrerLeBilan() {
            jaugeRare.relacher()
            val total = round.size
            val message = when {
                score == total -> getString(R.string.score_sans_faute, score, total)
                score == 0 -> getString(R.string.score_aucune)
                score * 2 >= total -> resources.getQuantityString(R.plurals.score_bonnes_reponses, score, score, total)
                else -> resources.getQuantityString(R.plurals.score_bonnes_reponses_relance, score, score, total)
            }
            val lignes = mutableListOf(message)
            if (memoire.bouquet > 0) lignes += resources.getQuantityString(
                R.plurals.bouquet_final, memoire.bouquet, combo.serie, memoire.bouquet
            )
            // Les chiffres de la manche (71.1.0, comme Wuertlück) : la
            // précision compte les tuiles posées, les points du combo et la
            // plus longue série suivent. Le record a sa pastille.
            val posees = total + memoire.ratees
            val precision = if (posees > 0) total.toDouble() / posees else 0.0
            val pourcent = java.text.NumberFormat.getPercentInstance(resources.configuration.locales[0]).format(precision)
            val cases = listOf(
                BilanPartie.Case(pourcent, getString(R.string.bilan_precision)),
                BilanPartie.Case(combo.points.toString(), getString(R.string.bilan_points)),
                BilanPartie.Case(memoire.serieMax.toString(), getString(R.string.bilan_meilleure_serie))
            )
            val manche = round
            // Le nombre est la traduction de son écriture en lettres.
            BilanPartie.montrer(
                context = requireContext(),
                titre = if (score * 2 >= total) getString(R.string.sa_bravo) else getString(R.string.sa_encore_un_effort),
                message = lignes.joinToString("\n"),
                score = score,
                sur = total,
                mots = gagnes.map { (forme, valeur) -> BilanPartie.Mot(forme, valeur.toString()) },
                etoiles = memoire.etoiles,
                record = memoire.record,
                cases = cases,
                badgeRecord = true,
                confettis = memoire.etoiles >= 1,
                relire = { relireLesNombres(manche) },
                relireTexte = getString(R.string.bilan_relire_nombres),
                // La sarcelle du jeu sur un dialogue clair (6,61:1), une
                // sarcelle pâle sur un dialogue sombre (5,39:1 sur #424242).
                relireCouleurs = couleurJeu to Color.parseColor("#80CBC4"),
                gain = memoire.gain,
                gainNiveau = getString(difficulty.label),
                rejouer = { startNewRound() }
            )
        }

        /**
         * « Relire les nombres » (71.1.0) : les opérations de la manche,
         * leur nombre écrit en vert et sa décomposition dessous. Ce que la
         * partie a fait écrire, à relire sans enjeu : ni point ni chrono.
         */
        private fun relireLesNombres(manche: List<ZuelenQuestion>) {
            val ctx = context ?: return
            val d = resources.displayMetrics.density
            val constructeur = android.app.AlertDialog.Builder(ctx)
            val dc = constructeur.context
            val encre = dc.obtainStyledAttributes(intArrayOf(android.R.attr.textColorPrimary)).let {
                try { it.getColor(0, Color.parseColor("#1C1C1C")) } finally { it.recycle() }
            }
            val encreAttenuee = dc.obtainStyledAttributes(intArrayOf(android.R.attr.textColorSecondary)).let {
                try { it.getColor(0, Color.parseColor("#5F5F5F")) } finally { it.recycle() }
            }
            // Le vert sur un dialogue clair (5,13:1), pâle sur un sombre (4,99:1).
            val vert = if (BilanPartie.sombre(encre)) Color.parseColor("#81C784") else couleurJuste
            val colonne = LinearLayout(dc).apply {
                orientation = LinearLayout.VERTICAL
                setPadding((24 * d).toInt(), (8 * d).toInt(), (24 * d).toInt(), (8 * d).toInt())
            }
            manche.forEachIndexed { i, q ->
                val juste = q.options.firstOrNull { it.juste } ?: return@forEachIndexed
                val ligne = android.text.SpannableStringBuilder("${i + 1}. ${q.solution}  ")
                val debut = ligne.length
                ligne.append(juste.texte)
                ligne.setSpan(ForegroundColorSpan(vert), debut, ligne.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                ligne.setSpan(StyleSpan(Typeface.BOLD), debut, ligne.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                colonne.addView(TextView(dc).apply {
                    text = ligne
                    textSize = 16f
                    setTextColor(encre)
                    setPadding(0, if (i == 0) 0 else (12 * d).toInt(), 0, 0)
                })
                colonne.addView(TextView(dc).apply {
                    text = juste.raison.texte(ctx)
                    textSize = 14f
                    setTextColor(encreAttenuee)
                    setPadding((18 * d).toInt(), (2 * d).toInt(), 0, 0)
                })
            }
            constructeur
                .setTitle(getString(R.string.bilan_nombres_titre))
                .setView(ScrollView(dc).apply { addView(colonne) })
                .setPositiveButton(getString(R.string.fermer), null)
                .show()
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }

        override fun onDestroyView() {
            super.onDestroyView()
            Fanfare.retirer(pastilleBonus)
            enleverPochette()
            annulerAvance()
            optionButtons.clear()
            rootView = null
        }
    }

    /**
     * Fragment « Kräizwuert » : une grille de mots croisés numérotée, ses
     * définitions en français, et un pavé de lettres pour y répondre.
     *
     * C'est le seul jeu qui demande d'**écrire** le luxembourgeois. Trois
     * conséquences sur l'écran :
     *
     * - Le pavé de lettres est fourni par le jeu et non par le clavier système.
     *   Il porte Ä Ë É Ö Ü, que le clavier actif de l'appareil n'a aucune raison
     *   d'offrir — et si le joueur ne peut pas écrire « gréng », la seule chose
     *   que le jeu lui apprend est de laisser tomber l'accent.
     * - La grille est en capitales, comme toute grille de mots croisés, mais la
     *   forme canonique est rappelée à chaque mot trouvé : la capitale efface
     *   justement la majuscule des substantifs, qui est une règle de la langue.
     * - Rien n'est corrigé lettre à lettre. Une case fausse ne se signale
     *   qu'une fois son mot entièrement rempli, sinon le jeu dicte la réponse.
     */
    class CrosswordFragment : Fragment(), JeuAuClavier {

        private var rootView: ScrollView? = null

        private lateinit var tvProgres: TextView
        private lateinit var barreMots: ProgressBar
        private lateinit var tvDefinition: TextView
        private lateinit var tvNumero: TextView
        private lateinit var tvRetour: TextView
        private lateinit var conteneurGrille: LinearLayout
        private lateinit var conteneurPave: LinearLayout
        private lateinit var conteneurHorizontal: LinearLayout
        private lateinit var conteneurVertical: LinearLayout
        private lateinit var ligneDifficulte: LinearLayout

        /**
         * Ce qui doit survivre à une rotation : la partie, pas l'écran.
         *
         * Tourner une tablette recrée tout l'écran, et la grille en cours
         * repartait de zéro avec ses mots déjà trouvés. Le ViewModel survit à
         * la recréation ; il disparaît avec le jeu quand on le ferme.
         */
        class Partie : androidx.lifecycle.ViewModel() {
            var session: CrosswordSession? = null
            var difficulte = CrosswordDifficulty.NORMALE
            val resolus = mutableSetOf<Int>()
            val cartesNeuves = mutableSetOf<Int>()
            var solutionMontree = false

            /** Mots trouvés d'affilée depuis la dernière faute : voir [Encouragements.apresMots]. */
            var serie = 0

            /** Aucun mot rempli de travers de toute la grille : la condition de « Perfekt! ». */
            var sansFaute = true

            /** Les mots remplis de travers au moins une fois : ce qui fait les étoiles. */
            val motsRates = mutableSetOf<Int>()
            /** La fin de grille est comptée : étoiles et record, une seule fois. */
            var finComptee = false
            /** Ce que la partie finie a versé dans la jauge des cartes rares. */
            var gain: JaugeRare.Gain? = null
            var etoiles = 0
            var record = false
            /**
             * Le rang de découverte de chaque mot trouvé : sa couleur dans la
             * grille et dans la liste (71.2.0, comme Wuertsich).
             */
            val rangs = LinkedHashMap<Int, Int>()
            /** Les indices qui restent pour cette grille, et ceux pris (71.2.0). */
            var indicesRestants = INDICES
        }

        companion object {
            /** Deux indices par grille, comme Wuertsich. */
            const val INDICES = 2

            /**
             * Les couleurs des mots trouvés : celles de Wuertsich, sans le
             * rose, qui se confondrait ici avec le mot choisi.
             */
            private val RANGS_COULEUR = intArrayOf(0, 2, 3, 4, 5, 6, 7)
            fun fondDuRang(rang: Int) = com.example.kreyolkeyboard.wordsearch.CouleursDesMots.fond(RANGS_COULEUR[Math.floorMod(rang, RANGS_COULEUR.size)])
            fun encreDuRang(rang: Int) = com.example.kreyolkeyboard.wordsearch.CouleursDesMots.encre(RANGS_COULEUR[Math.floorMod(rang, RANGS_COULEUR.size)])
        }

        /** Le bouton de l'indice, sous le pavé (71.2.0). */
        private lateinit var btnIndice: Button

        private val memoire by lazy {
            androidx.lifecycle.ViewModelProvider(this)[Partie::class.java]
        }

        /** Le cri en cours d'affichage au-dessus de la grille, s'il y en a un. */
        private var pastilleCri: View? = null

        /** Le hasard du bonus surprise ; les captures le remplacent par un tirage écrit d'avance. */
        internal var hasard: kotlin.random.Random = kotlin.random.Random.Default

        /** La récapitulation de fin de grille, pendant qu'elle se déroule. */
        private var recapitulation: Fanfare.Recapitulation? = null

        private var session: CrosswordSession?
            get() = memoire.session
            set(valeur) { memoire.session = valeur }
        private var difficulte: CrosswordDifficulty
            get() = memoire.difficulte
            set(valeur) { memoire.difficulte = valeur }

        /** Fond de chaque case jouable, indexé par ligne × largeur + colonne. */
        private val fondsCase = mutableMapOf<Int, GradientDrawable>()
        private val lettresCase = mutableMapOf<Int, TextView>()
        private val lignesDefinition = mutableMapOf<Int, TextView>()

        /** Mots déjà trouvés, pour ne féliciter qu'une fois. */
        private val resolus get() = memoire.resolus

        private lateinit var boutonCarnet: TextView
        private lateinit var jaugeRare: JaugeEnJeu

        /** Emplacements dont le mot est entré au carnet pour la première fois. */
        private val cartesNeuves get() = memoire.cartesNeuves

        /** La pochette de fin de grille, posée au-dessus de tout. */
        private var pochette: View? = null

        /**
         * Vrai dès que « Solution » a été touché.
         *
         * Une grille révélée ne verse rien au carnet et n'ouvre pas de
         * pochette : la récompense suit ce qui a été trouvé, pas ce qui a été
         * montré. Les mots déjà gagnés avant la révélation, eux, restent
         * acquis — ils l'ont été.
         */
        private var solutionMontree: Boolean
            get() = memoire.solutionMontree
            set(valeur) { memoire.solutionMontree = valeur }

        /** Le rose de Kräizwuert : 5,87:1 sous du blanc, 5,54:1 en texte sur le papier. */
        private val couleurJeu = Color.parseColor("#C2185B")
        private val couleurJuste = Color.parseColor(Encres.VERT)
        // Rouge foncé : la lettre fausse se lit à 4,94:1 sur son fond rose pâle.
        private val fondCase = Color.WHITE
        // La sélection prend la couleur du jeu : le mot en rose très pâle, la
        // case du curseur en rose (la lettre noire y fait 10,56:1).
        private val fondMotChoisi = Color.parseColor("#FCE4EC")
        private val fondCaseChoisie = Color.parseColor("#F8BBD0")
        private val fondJuste = Color.parseColor("#C8E6C9")
        private val fondJusteChoisi = Color.parseColor("#A5D6A7")
        /**
         * Une lettre fausse, une fois son mot rempli : un gris neutre, ni
         * croix ni rouge (71.2.0). L'encre atténuée y tient 4,98:1.
         */
        private val fondFaux = Color.parseColor("#E3E3E3")

        /** Le mot que la récapitulation montre : un or pâle, la lettre reste noire. */
        private val fondRecapitulation = Color.parseColor("#FFE082")

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            // Un niveau du chemin s'ouvre à sa difficulté.
            if (savedInstanceState == null) com.example.kreyolkeyboard.chemin.Chemin
                .difficulteDemandee(requireContext(), "kraizwuert")?.let { difficulte = CrosswordDifficulty.fromLevel(it) }
            val activity = requireActivity() as SettingsActivity
            val dp = { v: Float -> TableDeJeu.dp(activity, v) }

            rootView = ScrollView(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                // La table de jeu commune (70.3.0) : le papier, la grille et
                // sa définition sur le tapis rose, le pavé en touches de relief.
                setBackgroundColor(Color.parseColor(TableDeJeu.PAPIER))
                isFillViewport = true

                val colonne = LinearLayout(activity).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    orientation = LinearLayout.VERTICAL
                    // Marges serrées, et elles ne sont pas décoratives : la
                    // grille et le pavé doivent tenir ensemble sous la barre
                    // d'onglets, sinon il faut faire défiler l'écran entre
                    // chaque lettre.
                    setPadding(dp(12f), dp(4f), dp(12f), dp(16f))

                    // L'en-tête commun : les règles et les crédits derrière le
                    // « ? », la nouvelle grille en icône.
                    boutonCarnet = Pochette.bouton(this@CrosswordFragment, couleurJeu, petit = true)
                    val entete = TableDeJeu.enTete(
                        activity, "🧩 Kräizwuert", couleurJeu, boutonCarnet,
                        regles = { TableDeJeu.montrerRegles(activity, texteDesRegles()) },
                        nouvelle = { nouvelleGrille() },
                        retour = retourAuHub(this@CrosswordFragment)
                    )
                    jaugeRare = JaugeEnJeu(this@CrosswordFragment, entete)
                    addView(entete)

                    ligneDifficulte = TableDeJeu.segments(activity)
                    CrosswordDifficulty.values().forEach { niveau ->
                        ligneDifficulte.addView(TableDeJeu.segment(activity).apply {
                            setText(niveau.label)
                            tag = niveau
                            setOnClickListener {
                                difficulte = niveau
                                nouvelleGrille()
                            }
                        })
                    }
                    addView(ligneDifficulte)

                    // Les mots justes sur le total, autour d'une barre rose.
                    tvProgres = TextView(activity).apply {
                        textSize = 13f
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                        maxLines = 1
                    }
                    barreMots = TableDeJeu.barre(activity, couleurJeu)
                    val progression = TableDeJeu.ligneProgression(
                        activity, tvProgres, barreMots,
                        // Rien à droite : une vue sans taille, sinon elle prendrait la ligne.
                        View(activity).apply { layoutParams = LinearLayout.LayoutParams(0, 0) }
                    )
                    addView(progression)

                    // Les chances du brillant, toujours à l'écran
                    // (GAMIFICATION-CARNET.md §10), en une puce.
                    val chances = TableDeJeu.puceChance(
                        activity, getString(R.string.bonus_chances_brillant, BonusSurprise.Lot.BRILLANT.surN)
                    )
                    addView(chances)

                    // Le tapis : la définition du mot choisi en carte blanche,
                    // puis la grille.
                    val tapis = LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER_HORIZONTAL
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(4f) }
                        TableDeJeu.poserTapis(this, couleurJeu)
                        setPadding(dp(8f), dp(10f), dp(8f), dp(10f))
                    }

                    // La définition du mot sélectionné, en grand et au-dessus de
                    // la grille. C'est le choix qui remplace les cases-flèches :
                    // une définition écrite dans une case de trente pixels ne se
                    // lit pas, et la reléguer sous la grille obligerait à faire
                    // défiler l'écran entre chaque lettre.
                    val carteDefinition = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(10f) }
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        setPadding(dp(12f), dp(8f), dp(12f), dp(8f))
                        TableDeJeu.carte(this)

                        tvNumero = TextView(activity).apply {
                            textSize = 16f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(couleurJeu)
                            setPadding(0, 0, dp(8f), 0)
                        }
                        addView(tvNumero)

                        tvDefinition = TextView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                            )
                            textSize = 16f
                            setLineSpacing(0f, 1.2f)
                            setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                        }
                        addView(tvDefinition)
                    }
                    tapis.addView(carteDefinition)

                    // La grille, ligne par ligne. Un LinearLayout et non une
                    // GridView : celle-ci vole le geste de défilement vertical
                    // à la ScrollView parente, même en lecture seule (même
                    // piège que Wuertriet et Wuertsich).
                    conteneurGrille = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { gravity = Gravity.CENTER_HORIZONTAL }
                        orientation = LinearLayout.VERTICAL
                    }
                    tapis.addView(conteneurGrille)
                    addView(tapis)

                    tvRetour = TextView(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { topMargin = dp(4f); bottomMargin = dp(4f) }
                        textSize = 14f
                        gravity = Gravity.CENTER
                        setTypeface(null, Typeface.BOLD)
                        setLineSpacing(0f, 1.2f)
                        visibility = View.INVISIBLE
                        // La ligne garde sa place même vide : sans cela, la
                        // grille et le pavé sautent d'un cran à chaque mot
                        // trouvé, et le doigt tombe à côté de la touche visée.
                        text = " "
                    }
                    addView(tvRetour)

                    conteneurPave = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(10f) }
                        orientation = LinearLayout.VERTICAL
                    }
                    addView(conteneurPave)
                    construirePave(activity)

                    // L'indice (71.2.0) : la prochaine juste lettre du mot
                    // choisi, deux fois par grille.
                    btnIndice = TableDeJeu.boutonContour(activity, "", couleurJeu).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(8f) }
                        setOnClickListener { prendreIndice() }
                    }
                    addView(btnIndice)

                    // La solution, en pilule cernée : on la demande, elle ne
                    // s'impose pas. La nouvelle grille est dans l'en-tête.
                    addView(TableDeJeu.boutonContour(activity, TableDeJeu.sansEmoji(getString(R.string.sa_solution)), couleurJeu).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(12f) }
                        setOnClickListener { montrerLaSolution() }
                    })

                    val carteDefinitions = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        orientation = LinearLayout.VERTICAL
                        setPadding(dp(14f), dp(12f), dp(14f), dp(12f))
                        TableDeJeu.carte(this)

                        addView(TextView(activity).apply {
                            text = getString(R.string.sa_horizontalement)
                            textSize = 15f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(couleurJeu)
                            setPadding(0, 0, 0, dp(4f))
                        })
                        conteneurHorizontal = LinearLayout(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { bottomMargin = dp(10f) }
                            orientation = LinearLayout.VERTICAL
                        }
                        addView(conteneurHorizontal)

                        addView(TextView(activity).apply {
                            text = getString(R.string.sa_verticalement)
                            textSize = 15f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(couleurJeu)
                            setPadding(0, 0, 0, dp(4f))
                        })
                        conteneurVertical = LinearLayout(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                            orientation = LinearLayout.VERTICAL
                        }
                        addView(conteneurVertical)
                    }
                    addView(carteDefinitions)

                    if (DeuxColonnes.actives(activity)) {
                        DeuxColonnes.repartir(
                            this,
                            enHaut = listOf(entete, ligneDifficulte, progression, chances),
                            aGauche = listOf(tapis)
                        )
                    }
                }

                addView(colonne)

                post {
                    // Même précaution que les autres jeux : ce post() peut
                    // s'exécuter après un changement d'onglet.
                    if (isAdded) {
                        if (session == null) nouvelleGrille() else reprendre()
                    }
                }
            }

            return rootView!!
        }

        /**
         * Le pavé de saisie, dans la disposition choisie pour le clavier : voir
         * [CrosswordData.pave] pour le raisonnement.
         *
         * Chaque rangée pèse autant d'unités que les rangées du clavier (dix
         * sur « Luxembourg », onze sur « Suisse allemand »), et c'est ce qui
         * aligne les touches d'une rangée à l'autre : la troisième porte sept
         * lettres entre l'emplacement vide de `⇧` et `⌫`, à leur largeur du
         * clavier ; la quatrième porte les diacritiques restantes en touches
         * doubles, centrées.
         *
         * Il ne dépend pas de la grille ; il est refait seulement quand la
         * disposition a changé entre-temps (voir [onResume]).
         */
        private fun construirePave(activity: SettingsActivity) {
            val disposition = KeyboardPreferences.disposition(activity)
            dispositionDuPave = disposition
            conteneurPave.removeAllViews()
            val pave = CrosswordData.pave(disposition)
            lettresDuPave = (pave.lettres.joinToString("") + pave.accents).toSet()

            fun nouvelleLigne() = LinearLayout(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 5 }
                orientation = LinearLayout.HORIZONTAL
                weightSum = pave.largeur
            }
            fun ajouterLettres(ligne: LinearLayout, lettres: String, poids: Float) =
                lettres.forEach { lettre ->
                    ligne.addView(toucheDuPave(activity, lettre.toString(), poids) {
                        session?.ecrire(lettre)
                        apresSaisie()
                    })
                }

            pave.lettres.forEachIndexed { rang, lettres ->
                val ligne = nouvelleLigne()
                val derniere = rang == pave.lettres.lastIndex
                if (derniere) {
                    // L'emplacement de la touche majuscule reste vide : la
                    // grille est tout en capitales, mais retirer la place
                    // décalerait la rangée par rapport aux deux du dessus.
                    ligne.addView(espaceurDuPave(activity, pave.poidsEffacement))
                }
                ajouterLettres(ligne, lettres, 1f)
                if (derniere) {
                    ligne.addView(toucheDuPave(activity, "⌫", pave.poidsEffacement) {
                        session?.effacer()
                        apresSaisie()
                    })
                }
                conteneurPave.addView(ligne)
            }

            val ligneAccents = nouvelleLigne()
            val marge = (pave.largeur - 2f * pave.accents.length) / 2f
            ligneAccents.addView(espaceurDuPave(activity, marge))
            ajouterLettres(ligneAccents, pave.accents, 2f)
            ligneAccents.addView(espaceurDuPave(activity, marge))
            conteneurPave.addView(ligneAccents)
        }

        /** La disposition du pavé affiché, pour le refaire si elle a changé. */
        private var dispositionDuPave: DispositionClavier? = null

        /** Les lettres que le pavé propose : un clavier physique n'écrit que celles-là. */
        private var lettresDuPave: Set<Char> = emptySet()

        /**
         * Un clavier physique branché (tablette avec étui-clavier) écrit dans
         * la grille comme le pavé : mêmes lettres, ⌫ pour effacer. Une lettre
         * absente du pavé, un chiffre par exemple, est ignorée.
         */
        override fun surToucheClavier(event: android.view.KeyEvent): Boolean {
            if (event.action != android.view.KeyEvent.ACTION_DOWN) return false
            if (event.keyCode == android.view.KeyEvent.KEYCODE_DEL) {
                session?.effacer()
                apresSaisie()
                return true
            }
            val code = event.unicodeChar
            if (code == 0 || code and android.view.KeyCharacterMap.COMBINING_ACCENT != 0) return false
            val lettre = code.toChar().uppercaseChar()
            if (lettre !in lettresDuPave) return false
            session?.ecrire(lettre)
            apresSaisie()
            return true
        }

        override fun onPause() {
            (activity as? SettingsActivity)?.let { if (it.jeuAuClavier === this) it.jeuAuClavier = null }
            super.onPause()
        }

        override fun onResume() {
            super.onResume()
            (activity as? SettingsActivity)?.jeuAuClavier = this
            // Les réglages du clavier s'ouvrent par-dessus cet écran : au
            // retour, le pavé suit la disposition qu'on vient d'y choisir.
            val activity = activity as? SettingsActivity ?: return
            if (::conteneurPave.isInitialized &&
                dispositionDuPave != KeyboardPreferences.disposition(activity)
            ) {
                construirePave(activity)
            }
        }

        /** Place réservée dans une rangée du pavé, sans touche dessous. */
        private fun espaceurDuPave(activity: SettingsActivity, poids: Float) =
            View(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, poids
                )
            }

        private fun toucheDuPave(
            activity: SettingsActivity,
            libelle: String,
            poids: Float = 1f,
            action: () -> Unit
        ) = TextView(activity).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, poids
            ).apply { setMargins(3, 0, 3, 0) }
            text = libelle
            textSize = 16f
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(TableDeJeu.ENCRE))
            // Une touche en relief, comme celles du clavier LuxKeyb.
            background = TableDeJeu.tuile(activity, Color.WHITE, Color.parseColor(TableDeJeu.BORD_BLANC))
            setPadding(0, TableDeJeu.dp(activity, 7f), 0, TableDeJeu.dp(activity, 10f))
            isClickable = true
            setOnClickListener {
                // Le pavé de Kräizwuert est le seul endroit des jeux où l'on
                // écrit : il a le même tic qu'une lettre posée ailleurs.
                Sensations.jouer(this, Sensations.Geste.LETTRE)
                action()
            }
        }

        private fun nouvelleGrille() {
            val activity = requireActivity()
            val grille = CrosswordData.newGrid(activity, difficulte)
            resolus.clear()
            cartesNeuves.clear()
            solutionMontree = false
            memoire.serie = 0
            memoire.sansFaute = true
            memoire.motsRates.clear()
            memoire.finComptee = false
            memoire.gain = null
            jaugeRare.nouvelle()
            memoire.rangs.clear()
            memoire.indicesRestants = INDICES
            rangerFanfare()
            enleverPochette()
            Pochette.rafraichir(boutonCarnet, activity)
            surlignerDifficulte()
            // Sans cela « Solution affichée — cette grille ne compte pas »
            // survit au changement de grille et accuse la suivante.
            tvRetour.visibility = View.INVISIBLE

            if (grille == null) {
                session = null
                conteneurGrille.removeAllViews()
                conteneurHorizontal.removeAllViews()
                conteneurVertical.removeAllViews()
                tvProgres.text = ""
                tvNumero.text = ""
                tvDefinition.text = getString(R.string.sa_aucune_grille_disponible_actif_luxemburgish_2)
                return
            }

            val nouvelle = CrosswordSession(grille)
            session = nouvelle
            // On commence sur le 1, pas sur le premier mot du fichier : celui-ci
            // est le mot d'amorce du générateur, qui peut porter n'importe quel
            // numéro et laisse croire que la grille commence au milieu.
            nouvelle.selectionnerMot(maxOf(0, grille.numeros.indexOf(1)))
            construireGrille(requireActivity() as SettingsActivity, grille)
            construireDefinitions(requireActivity() as SettingsActivity, grille)
            rafraichir()
        }

        /**
         * Redessine la partie en cours dans un écran neuf, après une rotation :
         * mêmes lettres, même mot choisi, à la taille du nouvel écran.
         */
        private fun reprendre() {
            val activity = requireActivity() as SettingsActivity
            val partie = session ?: return nouvelleGrille()
            if (!partie.termine()) jaugeRare.reprendre(pointsPromis(partie.grid))
            Pochette.rafraichir(boutonCarnet, activity)
            surlignerDifficulte()
            construireGrille(activity, partie.grid)
            construireDefinitions(activity, partie.grid)
            rafraichir()
            when {
                solutionMontree -> {
                    tvRetour.text = getString(R.string.sa_solution_affichee_cette_grille_ne_2)
                    tvRetour.setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                    tvRetour.visibility = View.VISIBLE
                }
                partie.termine() -> {
                    tvRetour.text = texteDeFin(partie.grid)
                    tvRetour.setTextColor(couleurJuste)
                    tvRetour.visibility = View.VISIBLE
                }
            }
        }

        private fun cleEtoiles(niveau: CrosswordDifficulty) = "kraizwuert_" + niveau.name

        /** Ce que la partie promet à la jauge des cartes rares, si elle se finit. */
        private fun pointsPromis(grille: CrosswordGrid) =
            JaugeRare.promisDeGrille(cleEtoiles(difficulte), resolus.size, grille.words.size)

        /** Compte la grille finie une seule fois : étoiles et record. Une solution affichée ne compte pas. */
        private fun compterLaFin() {
            if (memoire.finComptee || solutionMontree) return
            val ctx = context ?: return
            memoire.finComptee = true
            memoire.etoiles = Etoiles.pourFautes(memoire.motsRates.size)
            val cle = cleEtoiles(difficulte)
            memoire.gain = jaugeRare.finir(JaugeRare.sources(cle, memoire.etoiles)) {
                memoire.record = Etoiles.noter(ctx, cle, memoire.etoiles)
            }
            surlignerDifficulte()
        }

        /** « Grille terminée », ses étoiles et, s'il y a lieu, le nouveau record. */
        private fun texteDeFin(grille: CrosswordGrid): String {
            var texte = getString(R.string.sa_grille_terminee_mots_sur, grille.words.size)
            if (memoire.finComptee) {
                texte += "  " + Etoiles.texte(memoire.etoiles)
                if (memoire.record) texte += "\n" + getString(
                    R.string.etoiles_record, getString(difficulte.label), Etoiles.texte(memoire.etoiles)
                )
            }
            return texte
        }

        /**
         * Le brillant d'un mot trouvé : 1 chance sur 20 par mot. Rend la
         * forme qui brille désormais, ou `null`.
         */
        private fun tirerBrillant(nouveaux: List<Int>): String? {
            if (solutionMontree) return null
            val ctx = context ?: return null
            val grille = session?.grid ?: return null
            var gagne: String? = null
            nouveaux.forEach { i ->
                val forme = grille.words[i].canonical
                if (BonusSurprise.tirerBrillant(hasard) && Carnet.faireBriller(ctx, forme)) gagne = forme
            }
            if (gagne != null) Pochette.rafraichir(boutonCarnet, ctx)
            return gagne
        }

        private fun surlignerDifficulte() {
            val ctx = context ?: return
            for (i in 0 until ligneDifficulte.childCount) {
                val bouton = ligneDifficulte.getChildAt(i) as Button
                // Le segment actif en rose, texte blanc (5,87:1).
                TableDeJeu.marquerSegment(bouton, bouton.tag == difficulte, couleurJeu)
                // Le meilleur résultat de cette difficulté, en étoiles.
                val niveau = bouton.tag as CrosswordDifficulty
                val record = Etoiles.record(ctx, cleEtoiles(niveau))
                bouton.text = getString(niveau.label) + if (record > 0) " " + Etoiles.texte(record) else ""
            }
        }

        /**
         * Dessine la grille.
         *
         * Le côté d'une case se déduit de la largeur de l'écran et du nombre de
         * colonnes : une taille fixe déborderait sur les grilles de onze
         * colonnes, et laisserait la moitié de l'écran vide sur celles de neuf.
         */
        private fun construireGrille(activity: SettingsActivity, grille: CrosswordGrid) {
            conteneurGrille.removeAllViews()
            fondsCase.clear()
            lettresCase.clear()

            val densite = resources.displayMetrics.density
            val deuxColonnes = DeuxColonnes.actives(activity)
            // La largeur de l'écran moins les marges du papier et du tapis.
            val disponible = ((LargeurLecture.largeurEcran(activity) - 2 * TableDeJeu.dp(activity, 12f) -
                2 * TableDeJeu.dp(activity, 8f)) *
                (if (deuxColonnes) DeuxColonnes.PART_GRILLE else 1f)).toInt()
            // Trois bornes, et la troisième est celle qui compte : une grille
            // haute chassait le pavé hors de l'écran, en commençant par sa
            // rangée d'accents — c'est-à-dire par les cinq touches pour
            // lesquelles ce pavé existe. La grille cède donc quelques pixels
            // plutôt que le pavé, qui est le seul des deux dont on ne peut pas
            // se passer sans faire défiler l'écran à chaque lettre.
            // En deux colonnes, le pavé n'est plus sous la grille : elle
            // reprend la hauteur qu'il occupait.
            val budgetHauteur = (resources.displayMetrics.heightPixels *
                (if (deuxColonnes) DeuxColonnes.PART_HAUTEUR else 0.40f)).toInt()
            // Chaque case a 1 px de marge de chaque côté : à compter, sinon une
            // grille qui occupe sa dernière colonne déborde du tapis (comme
            // Wuertplaz, corrigé avant elle).
            val cote = minOf(
                disponible / grille.width - 2,
                budgetHauteur / grille.height,
                (44 * densite).toInt()
            )

            for (r in 0 until grille.height) {
                val ligne = LinearLayout(activity).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    orientation = LinearLayout.HORIZONTAL
                }

                for (c in 0 until grille.width) {
                    val cadre = FrameLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(cote, cote).apply {
                            setMargins(1, 1, 1, 1)
                        }
                    }

                    if (grille.estCaseJouable(r, c)) {
                        // Une case en relief sur le tapis : sa face (le fond
                        // qu'on recolore) posée sur un bord beige de 2 dp.
                        val fond = GradientDrawable().apply {
                            cornerRadius = 4f * densite
                            setColor(fondCase)
                        }
                        cadre.background = android.graphics.drawable.LayerDrawable(arrayOf(
                            GradientDrawable().apply {
                                cornerRadius = 4f * densite
                                setColor(Color.parseColor(TableDeJeu.BORD_BLANC))
                            },
                            fond
                        )).apply { setLayerInset(1, 0, 0, 0, (2 * densite).toInt()) }

                        grille.numerosParCase[r * grille.width + c]?.let { numero ->
                            cadre.addView(TextView(activity).apply {
                                layoutParams = FrameLayout.LayoutParams(
                                    FrameLayout.LayoutParams.WRAP_CONTENT,
                                    FrameLayout.LayoutParams.WRAP_CONTENT
                                ).apply { gravity = Gravity.START or Gravity.TOP }
                                text = numero.toString()
                                textSize = 8f
                                setPadding((2 * densite).toInt(), 0, 0, 0)
                                setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                            })
                        }

                        val lettre = TextView(activity).apply {
                            layoutParams = FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.MATCH_PARENT
                            )
                            gravity = Gravity.CENTER
                            textSize = 16f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                            setPadding(0, 0, 0, (2 * densite).toInt())
                        }
                        cadre.addView(lettre)

                        cadre.isClickable = true
                        cadre.setOnClickListener {
                            session?.selectionner(r, c)
                            rafraichir()
                        }

                        fondsCase[r * grille.width + c] = fond
                        lettresCase[r * grille.width + c] = lettre
                    }

                    ligne.addView(cadre)
                }
                conteneurGrille.addView(ligne)
            }
        }

        private fun construireDefinitions(activity: SettingsActivity, grille: CrosswordGrid) {
            conteneurHorizontal.removeAllViews()
            conteneurVertical.removeAllViews()
            lignesDefinition.clear()

            listOf(true to conteneurHorizontal, false to conteneurVertical)
                .forEach { (horizontal, conteneur) ->
                    grille.definitions(horizontal).forEach { index ->
                        val mot = grille.words[index]
                        val vue = TextView(activity).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply { bottomMargin = 8 }
                            text = getString(R.string.sa_lettres_3, grille.numeros[index], mot.clue, mot.length)
                            textSize = 14f
                            setLineSpacing(0f, 1.15f)
                            isClickable = true
                            setOnClickListener {
                                session?.selectionnerMot(index)
                                rafraichir()
                            }
                        }
                        lignesDefinition[index] = vue
                        conteneur.addView(vue)
                    }
                }
        }

        /**
         * Appelé après chaque touche du pavé : rafraîchit, puis dit ce qui vient
         * d'être trouvé.
         *
         * Le message n'apparaît qu'au moment où un mot devient juste, et il
         * rappelle la forme canonique — c'est la seule chose que la grille, tout
         * en capitales, ne peut pas montrer.
         */
        private fun apresSaisie() {
            val partie = session ?: return
            val grille = partie.grid

            val nouveaux = grille.words.indices.filter {
                it !in resolus && partie.motJuste(it)
            }
            resolus.addAll(nouveaux)
            if (!solutionMontree) nouveaux.forEach { memoire.rangs.getOrPut(it) { memoire.rangs.size } }
            encarter(nouveaux)
            val brillant = tirerBrillant(nouveaux)
            if (nouveaux.isNotEmpty()) {
                memoire.serie += nouveaux.size
                // Un seul son pour le mot, au cran le plus haut (65.0.0) : la
                // grille finie et le brillant sont des grands moments ; un cri
                // au-delà du premier (« Super », « Wonnerbar », « Fantastesch » :
                // une série qui dure, un coup double, un mot long) un palier.
                val cri = Encouragements.apresMots(
                    memoire.serie, nouveaux.size, nouveaux.maxOf { grille.words[it].length }
                )
                val geste = when {
                    partie.termine() && !solutionMontree -> Sensations.Geste.GRAND_MOMENT
                    brillant != null -> Sensations.Geste.GRAND_MOMENT
                    cri != null && cri != Encouragements.Cri.GUTT && !solutionMontree -> Sensations.Geste.PALIER
                    else -> Sensations.Geste.MOT_TROUVE
                }
                // Le mot trouvé monte d'un demi-ton à chaque mot de la série (71.2.0).
                view?.let { Sensations.jouer(it, geste, (memoire.serie - 1).toFloat()) }
                val anime = activity?.let { !Pochette.animationsReduites(it) } ?: false
                nouveaux.forEach { Fanfare.vague(casesDu(grille.words[it]), anime) }
                if (anime && !partie.termine()) celebrer(nouveaux.first())
                // Une goutte par mot, l'une après l'autre quand un coup en finit plusieurs.
                if (!solutionMontree) nouveaux.forEachIndexed { i, mot ->
                    jaugeRare.avancer(pointsPromis(grille), i * JaugeEnJeu.ECART) { boiteDuMot(grille.words[mot]) }
                }
            }
            // Un mot achevé rend la main au suivant : sans cela le pavé continue
            // d'écrire dans un mot déjà juste, et le joueur doit viser une case
            // pour repartir.
            if (partie.motSelectionne in resolus && !partie.termine()) {
                avancerAuMotSuivant(partie)
            }
            rafraichir()

            when {
                partie.termine() -> {
                    compterLaFin()
                    tvRetour.text = texteDeFin(grille)
                    tvRetour.setTextColor(couleurJuste)
                    tvRetour.visibility = View.VISIBLE
                    // Trois secousses et aucun son : la pochette qui suit a les
                    // siens (voir [Sensations.Geste.GRILLE_FINIE]).
                    view?.let { v ->
                        for (t in listOf(0L, 85L, 170L)) {
                            Sensations.jouer(v, Sensations.Geste.GRILLE_FINIE, delai = t)
                        }
                    }
                    if (!solutionMontree) celebrerFin()
                }
                nouveaux.isNotEmpty() -> {
                    val mot = grille.words[nouveaux.first()]
                    tvRetour.text = if (mot.enseigneUneMajuscule) {
                        getString(R.string.sa_un_substantif_hors_de_la, mot.canonical)
                    } else {
                        getString(R.string.sa_ecrit_en_minuscules, mot.canonical)
                    }
                    tvRetour.setTextColor(couleurJuste)
                    tvRetour.visibility = View.VISIBLE
                    if (brillant != null) {
                        // Le brillant prend la place du cri : un seul message à la fois.
                        val hote = activity?.findViewById<ViewGroup>(android.R.id.content)
                        if (hote != null) {
                            Fanfare.retirer(pastilleCri)
                            pastilleCri = Fanfare.afficher(
                                hote, conteneurGrille, getString(R.string.bonus_titre),
                                getString(R.string.bonus_brillant, brillant), BonusSurprise.STYLE,
                                !Pochette.animationsReduites(hote.context)
                            )
                        }
                    } else if (!solutionMontree) {
                        acclamer(
                            Encouragements.apresMots(
                                memoire.serie,
                                nouveaux.size,
                                nouveaux.maxOf { grille.words[it].length }
                            ),
                            loinDe = mot
                        )
                    }
                }
                else -> {
                    val choisi = partie.motSelectionne
                    if (choisi >= 0 && partie.motRempli(choisi) && !partie.motJuste(choisi)) {
                        // La série retombe en silence : aucun cri, aucun son
                        // ne relève une faute (règle de [Sensations]).
                        memoire.serie = 0
                        memoire.sansFaute = false
                        memoire.motsRates += choisi
                        tvRetour.text = getString(R.string.sa_ce_est_pas_le_mot)
                        // À l'encre de la table : ni croix, ni rouge (71.2.0).
                        tvRetour.setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                        tvRetour.visibility = View.VISIBLE
                    } else {
                        tvRetour.visibility = View.INVISIBLE
                    }
                }
            }
        }

        /**
         * Verse au carnet les mots qui viennent d'être écrits.
         *
         * Kräizwuert est le seul jeu où le joueur **écrit** le mot lui-même, à
         * partir de sa seule définition : la carte s'y mérite plus qu'ailleurs.
         * Elle se prend sur la forme canonique — la grille, elle, est tout en
         * capitales, et la majuscule des substantifs y disparaît.
         *
         * Une grille révélée ne verse rien : `reveler()` remplit les cases
         * sans que personne les ait trouvées, et [apresSaisie] n'est de toute
         * façon plus appelé à ce moment-là.
         */
        private fun encarter(nouveaux: List<Int>) {
            if (nouveaux.isEmpty() || solutionMontree) return
            val ctx = context ?: return
            val grille = session?.grid ?: return
            nouveaux.forEach { emplacement ->
                val forme = grille.words[emplacement].canonical
                if (Carnet.ajouter(ctx, forme, JeuCarte.KRAIZWUERT)) {
                    cartesNeuves.add(emplacement)
                }
            }
            Pochette.rafraichir(boutonCarnet, ctx)
        }

        /**
         * Un cri au-dessus de la grille, avec son sens les premières fois
         * (compté par cri, pour toutes les grilles). `null` ne fait rien.
         *
         * Le cri se pose dans la moitié de la grille opposée à [loinDe], le
         * mot qu'on vient de trouver : il ne doit pas le cacher.
         */
        private fun acclamer(cri: Encouragements.Cri?, loinDe: CrosswordWord? = null) {
            cri ?: return
            val activity = activity ?: return
            val hote = activity.findViewById<ViewGroup>(android.R.id.content) ?: return
            val prefs = activity.getSharedPreferences(
                Encouragements.PREFS, android.content.Context.MODE_PRIVATE
            )
            val vus = prefs.getInt(cri.name, 0)
            val glose = if (vus < Encouragements.GLOSES_MONTREES) getString(cri.glose) else null
            prefs.edit().putInt(cri.name, vus + 1).apply()
            Fanfare.retirer(pastilleCri)
            val hauteurGrille = session?.grid?.height ?: 1
            val hauteur = loinDe?.let { mot ->
                val milieu = mot.row + (if (mot.across) 0f else (mot.length - 1) / 2f) + 0.5f
                if (milieu / hauteurGrille < 0.5f) 0.72f else 0.28f
            } ?: 0.5f
            pastilleCri = Fanfare.crier(
                hote, conteneurGrille, cri, glose, !Pochette.animationsReduites(activity), hauteur
            )
        }

        /** La boîte d'un mot sur la fenêtre, ou `null` s'il n'est pas posé. */
        private fun boiteDuMot(mot: CrosswordWord): android.graphics.RectF? {
            val boite = android.graphics.RectF()
            var vide = true
            for (case in casesDu(mot)) {
                if (!case.isAttachedToWindow || case.width == 0) return null
                val o = IntArray(2).also { case.getLocationInWindow(it) }
                val r = android.graphics.RectF(o[0].toFloat(), o[1].toFloat(), (o[0] + case.width).toFloat(), (o[1] + case.height).toFloat())
                if (vide) boite.set(r) else boite.union(r)
                vide = false
            }
            return if (vide) null else boite
        }

        /**
         * Le mot trouvé fêté sur la grille (71.2.0, comme Wuertsich) : une
         * gerbe jaillit du mot, et son étiquette « MOT · définition » surgit
         * au-dessus de lui dans sa couleur et monte en s'effaçant.
         */
        private fun celebrer(index: Int) {
            val grille = session?.grid ?: return
            val mot = grille.words.getOrNull(index) ?: return
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
            conteneurGrille.post {
                if (!isAdded) return@post
                val boite = boiteDuMot(mot) ?: return@post
                val rang = memoire.rangs[index] ?: 0
                val encre = encreDuRang(rang)
                com.example.kreyolkeyboard.table.Gerbe.lancer(
                    hote, boite.centerX(), boite.centerY(),
                    com.example.kreyolkeyboard.table.Gerbe.couleursJuste(couleurJeu)
                )
                val texte = SpannableStringBuilder(mot.canonical).apply {
                    setSpan(StyleSpan(Typeface.BOLD), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    val debut = length
                    append(" · ").append(mot.clue)
                    setSpan(ForegroundColorSpan(Color.parseColor(TableDeJeu.ENCRE)), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                val d = resources.displayMetrics.density
                com.example.kreyolkeyboard.table.Gerbe.etiquette(hote, boite.centerX(), boite.top - 18 * d, texte, encre, encre)
            }
        }

        /** Le bouton de l'indice : ce qui reste, éteint quand il n'y a plus rien à demander. */
        private fun majIndice() {
            if (!::btnIndice.isInitialized) return
            val partie = session
            btnIndice.text = getString(R.string.wuertsich_indice, memoire.indicesRestants)
            val actif = partie != null && memoire.indicesRestants > 0 && !solutionMontree && !partie.termine()
            btnIndice.isEnabled = actif
            btnIndice.alpha = if (actif) 1f else 0.5f
        }

        /**
         * L'indice (71.2.0) : la prochaine juste lettre du mot choisi s'écrit
         * dans sa case, qui saute ; un son à part, celui de Wuertsich. Le mot
         * reste à finir, et il rapporte sa carte comme les autres.
         */
        private fun prendreIndice() {
            val partie = session ?: return
            if (memoire.indicesRestants <= 0 || solutionMontree || partie.termine()) return
            val (r, c) = partie.indice() ?: return
            memoire.indicesRestants--
            view?.let { Sensations.jouer(it, Sensations.Geste.INDICE) }
            rafraichir()
            val case = lettresCase[r * partie.grid.width + c]?.parent as? View
            if (case != null && !Pochette.animationsReduites(requireContext())) com.example.kreyolkeyboard.table.Gerbe.sauter(case)
            apresSaisie()
        }

        /** Les cases d'un mot, cadre compris, dans l'ordre de lecture. */
        private fun casesDu(mot: CrosswordWord): List<View> {
            val largeur = session?.grid?.width ?: return emptyList()
            return (0 until mot.length).mapNotNull { i ->
                lettresCase[mot.rowAt(i) * largeur + mot.colAt(i)]?.parent as? View
            }
        }

        private fun teinter(mot: CrosswordWord, couleur: Int) {
            val largeur = session?.grid?.width ?: return
            for (i in 0 until mot.length) {
                fondsCase[mot.rowAt(i) * largeur + mot.colAt(i)]?.setColor(couleur)
            }
        }

        /**
         * La grille finie : un cri, puis chaque mot se soulève une dernière
         * fois en montrant son sens dans la carte de définition, puis la
         * pochette. C'est la fête qui sert de révision : le joueur revoit
         * en quelques secondes tout ce qu'il vient d'écrire.
         *
         * Toucher l'écran passe à la pochette. En animations réduites, la
         * récapitulation n'a pas lieu et la pochette s'ouvre comme avant.
         */
        private fun celebrerFin() {
            val partie = session ?: return
            val grille = partie.grid
            val activity = activity ?: return
            acclamer(Encouragements.finDeGrille(memoire.sansFaute))
            val hote = activity.findViewById<ViewGroup>(android.R.id.content)
            if (Pochette.animationsReduites(activity) || hote == null) {
                ouvrirPochette()
                return
            }
            val ordre = Encouragements.ordreRecapitulation(grille)
            var precedent: CrosswordWord? = null
            recapitulation?.annuler()
            recapitulation = Fanfare.Recapitulation(
                hote,
                etapes = ordre.size,
                pas = Encouragements.pas(ordre.size),
                montrer = { i ->
                    if (isAdded && session === partie) {
                        val index = ordre[i]
                        val mot = grille.words[index]
                        precedent?.let { teinter(it, fondJuste) }
                        teinter(mot, fondRecapitulation)
                        Fanfare.vague(casesDu(mot), true)
                        // Chaque mot rappelé fait un tic, comme une lettre (65.0.0).
                        view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
                        tvNumero.text = "${grille.numeros[index]} " +
                            if (mot.across) "➡️" else "⬇️"
                        tvDefinition.text = android.text.SpannableStringBuilder().apply {
                            append(mot.canonical)
                            val n = mot.canonical.length
                            val sans = android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                            setSpan(android.text.style.StyleSpan(Typeface.BOLD), 0, n, sans)
                            setSpan(android.text.style.ForegroundColorSpan(couleurJuste), 0, n, sans)
                            // Sur la ligne de la définition, comme en jeu : un
                            // retour à la ligne ferait sauter la grille.
                            append("  ·  ")
                            append(mot.clue)
                        }
                        precedent = mot
                    }
                },
                fin = {
                    recapitulation = null
                    if (isAdded && session === partie) {
                        rafraichir()
                        ouvrirPochette(delai = 300L)
                    }
                }
            ).also { it.lancer(delai = 1_200L) }
        }

        /** Range le cri et la récapitulation en cours, sans ouvrir la pochette. */
        private fun rangerFanfare() {
            recapitulation?.annuler()
            recapitulation = null
            Fanfare.retirer(pastilleCri)
            pastilleCri = null
        }

        /** La pochette, une fois la grille entièrement trouvée. */
        private fun ouvrirPochette(delai: Long = Pochette.DELAI) {
            val partie = session ?: return
            val grille = partie.grid
            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.KRAIZWUERT,
                delai = delai,
                formes = resolus.sorted().map { grille.words[it].canonical },
                neuves = cartesNeuves.mapTo(HashSet()) { grille.words[it].canonical },
                encoreValide = { session === partie },
                surVue = { pochette = it },
                surFin = { if (isAdded && session === partie) montrerLeBilan() }
            )
        }

        /**
         * Le bilan de la grille (71.2.0) : les étoiles sous une pluie de
         * confettis, puis trois cases, la précision (les mots justes du
         * premier remplissage), les indices pris et les mots trouvés, et la
         * liste des mots avec leur définition, à relire une dernière fois.
         */
        private fun montrerLeBilan() {
            val partie = session ?: return
            if (solutionMontree) return
            jaugeRare.relacher()
            val grille = partie.grid
            val ctx = requireContext()
            val total = grille.words.size
            val precision = if (total > 0) (total - memoire.motsRates.size).toDouble() / total else 0.0
            val pourcent = java.text.NumberFormat.getPercentInstance(resources.configuration.locales[0]).format(precision)
            val cases = listOf(
                BilanPartie.Case(pourcent, getString(R.string.bilan_precision)),
                BilanPartie.Case((INDICES - memoire.indicesRestants).toString(), getString(R.string.bilan_indices)),
                BilanPartie.Case("${partie.motsJustes()} / $total", getString(R.string.bilan_mots))
            )
            val ordre = grille.words.indices.sortedWith(compareBy({ grille.numeros[it] }, { !grille.words[it].across }))
            BilanPartie.montrer(
                context = ctx,
                titre = getString(R.string.sa_bravo),
                message = getString(R.string.sa_grille_terminee_mots_sur, total),
                score = null,
                sur = null,
                mots = ordre.map { BilanPartie.Mot(grille.words[it].canonical, grille.words[it].clue) },
                etoiles = memoire.etoiles,
                record = memoire.record,
                cases = cases,
                badgeRecord = true,
                confettis = memoire.etoiles >= 1,
                gain = memoire.gain,
                gainNiveau = getString(difficulte.label),
                rejouer = { nouvelleGrille() }
            )
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }

        /**
         * Passe au premier mot encore faux, dans l'ordre des numéros. Le tour
         * est circulaire : après le dernier on revient au début, parce que les
         * mots trouvés ne le sont pas dans l'ordre de la grille.
         */
        private fun avancerAuMotSuivant(partie: CrosswordSession) {
            val grille = partie.grid
            val ordre = grille.words.indices.sortedWith(
                compareBy({ grille.numeros[it] }, { !grille.words[it].across })
            )
            val depuis = ordre.indexOf(partie.motSelectionne)
            for (pas in 1..ordre.size) {
                val candidat = ordre[(depuis + pas) % ordre.size]
                if (!partie.motJuste(candidat)) {
                    partie.selectionnerMot(candidat)
                    return
                }
            }
        }

        /** Les règles et les crédits des définitions, derrière le « ? » de l'en-tête. */
        private fun texteDesRegles(): String =
            getString(R.string.sa_chaque_definition_est_le_sens) +
                "\n\n" + getString(R.string.etoiles_regle_grille) +
                "\n\n" + getString(R.string.kraizwuert_indice_regle, INDICES) +
                "\n\n" + getString(R.string.sa_definitions_et_vocabulaire) +
                CrosswordData.attribution(requireContext())

        private fun montrerLaSolution() {
            val partie = session ?: return
            solutionMontree = true
            jaugeRare.nouvelle()
            partie.reveler()
            resolus.addAll(partie.grid.words.indices)
            rafraichir()
            majIndice()
            tvRetour.text = getString(R.string.sa_solution_affichee_cette_grille_ne_2)
            tvRetour.setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
            tvRetour.visibility = View.VISIBLE
        }

        /** Repeint la grille, la définition courante et les listes. */
        private fun rafraichir() {
            val partie = session ?: return
            val grille = partie.grid

            val choisi = partie.motSelectionne
            val mot = grille.words.getOrNull(choisi)

            for (r in 0 until grille.height) {
                for (c in 0 until grille.width) {
                    val cle = r * grille.width + c
                    val fond = fondsCase[cle] ?: continue
                    val vue = lettresCase[cle] ?: continue

                    val lettre = partie.lettreAt(r, c)
                    vue.text = lettre?.toString() ?: ""

                    val dansLeMot = mot != null && mot.indexOf(r, c) >= 0
                    val caseCourante = dansLeMot &&
                        mot!!.indexOf(r, c) == partie.caseSelectionnee
                    // Une faute ne se montre qu'une fois le mot rempli : le
                    // signaler à la frappe reviendrait à dicter la réponse
                    // lettre par lettre.
                    val revelee = grille.motsSur(r, c).any { partie.motRempli(it) }
                    val fausse = revelee && partie.caseFausse(r, c)
                    val juste = grille.motsSur(r, c).any {
                        partie.motRempli(it) && partie.motJuste(it)
                    }
                    // Un mot trouvé garde sa couleur (71.2.0) ; une case de
                    // deux mots trouvés prend celle du premier trouvé.
                    val rang = grille.motsSur(r, c).mapNotNull { memoire.rangs[it] }.minOrNull()

                    // Un mot trouvé reste vert de bout en bout, curseur compris :
                    // laisser la dernière case en bleu donnait un mot vert à
                    // une case près, qu'on lit comme une faute.
                    fond.setColor(
                        when {
                            fausse -> fondFaux
                            juste && rang != null -> fondDuRang(rang)
                            juste && caseCourante -> fondJusteChoisi
                            juste -> fondJuste
                            caseCourante -> fondCaseChoisie
                            dansLeMot -> fondMotChoisi
                            else -> fondCase
                        }
                    )
                    vue.setTextColor(
                        when {
                            fausse -> Color.parseColor(TableDeJeu.ENCRE_ATTENUEE)
                            juste && rang != null -> encreDuRang(rang)
                            else -> Color.parseColor(TableDeJeu.ENCRE)
                        }
                    )
                }
            }

            if (mot != null) {
                tvNumero.text = "${grille.numeros[choisi]} " +
                    if (mot.across) "➡️" else "⬇️"
                tvDefinition.text = getString(R.string.sa_lettres_2, mot.clue, mot.length)
            }

            lignesDefinition.forEach { (index, vue) ->
                val trouve = index in resolus
                val rang = memoire.rangs[index]
                // Une définition résolue est barrée ; trouvée par le joueur,
                // elle prend la couleur de son mot dans la grille (71.2.0,
                // encres ≥ 5,34:1 sur leur fond), sinon l'encre atténuée.
                vue.setTextColor(
                    when {
                        trouve && rang != null -> encreDuRang(rang)
                        trouve -> Color.parseColor(TableDeJeu.ENCRE_ATTENUEE)
                        index == choisi -> couleurJeu
                        else -> Color.parseColor(TableDeJeu.ENCRE)
                    }
                )
                val d = resources.displayMetrics.density
                if (trouve && rang != null) {
                    vue.background = GradientDrawable().apply {
                        cornerRadius = 8 * d
                        setColor(fondDuRang(rang))
                    }
                    vue.setPadding((8 * d).toInt(), (2 * d).toInt(), (8 * d).toInt(), (2 * d).toInt())
                } else {
                    vue.background = null
                    vue.setPadding(0, 0, 0, 0)
                }
                vue.paintFlags = if (trouve) vue.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                    else vue.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
                vue.setTypeface(null, if (index == choisi) Typeface.BOLD else Typeface.NORMAL)
            }

            majIndice()
            tvProgres.text = getString(R.string.sa_mots, partie.motsJustes(), grille.words.size)
            barreMots.max = grille.words.size.coerceAtLeast(1)
            barreMots.progress = partie.motsJustes()
        }

        override fun onDestroyView() {
            super.onDestroyView()
            rangerFanfare()
            enleverPochette()
            fondsCase.clear()
            lettresCase.clear()
            lignesDefinition.clear()
            // La partie, elle, reste : voir [Partie].
            rootView = null
        }
    }

    /**
     * Fragment « Wuertplaz » : une grille vide, la liste des mots à y caser, et
     * pas une seule définition.
     *
     * C'est le seul jeu **jouable sans connaître un mot de luxembourgeois**.
     * Les six autres supposent une compréhension préalable, ne serait-ce que
     * pour lire une définition ; ici la déduction est géométrique — une
     * longueur, des croisements — et la langue s'apprend en récompense.
     *
     * Trois conséquences sur l'écran :
     *
     * - **La glose française n'apparaît qu'au verrouillage d'un mot**, c'est-à-
     *   dire quand tous ses croisements sont posés. La montrer au dépôt ferait
     *   résoudre la grille par sondage — poser, regarder si la glose s'allume,
     *   retirer. Même discipline que Kräizwuert, qui ne signale une lettre
     *   fausse qu'une fois son mot entièrement écrit.
     * - **Un mot incompatible ne se pose pas.** Ce n'est pas une correction,
     *   c'est le crayon : on n'écrit pas deux lettres dans la même case. Ce qui
     *   reste faux est un mot compatible mais mal placé, et celui-là attend
     *   d'être confronté à tous ses croisements pour se signaler.
     * - **Les mots sont groupés par longueur** dans la liste, parce que c'est
     *   ainsi qu'on joue : on cherche d'abord ce qui a la bonne taille. Les
     *   ranger dans le désordre obligerait à recompter chaque mot à chaque
     *   essai, ce qui n'apprend rien.
     */
    class ChasseCroiseFragment : Fragment() {

        private var rootView: ScrollView? = null

        /** La pochette de fin de grille, posée dans le cadre de contenu de l'activité. */
        private var pochette: View? = null

        private lateinit var tvProgres: TextView
        private lateinit var barreMots: ProgressBar
        private lateinit var tvRetour: TextView
        private lateinit var conteneurGrille: LinearLayout
        private lateinit var conteneurMots: LinearLayout
        private lateinit var titreGagnes: TextView
        private lateinit var boutonCarnet: TextView
        private lateinit var jaugeRare: JaugeEnJeu
        private lateinit var conteneurGagnes: LinearLayout
        private lateinit var ligneDifficulte: LinearLayout

        /**
         * Ce qui doit survivre à une rotation : la partie, pas l'écran. Même
         * raison que pour Kräizwuert, voir [CrosswordFragment.Partie].
         */
        class Partie : androidx.lifecycle.ViewModel() {
            var session: ChasseCroiseSession? = null
            var difficulte = CrosswordDifficulty.NORMALE
            val resolus = mutableSetOf<Int>()
            val gagnesAffiches = mutableSetOf<Int>()
            var retraits = 0
            val cartesNeuves = mutableSetOf<Int>()
            /** Le rang de chaque mot gagné, qui lui donne sa couleur (71.3.0). */
            val rangs = LinkedHashMap<Int, Int>()
            /** Les mots verrouillés d'affilée, sans reprise ni mot fautif. */
            var serie = 0
            var serieMax = 0
            var etoiles = 0
            var record = false
            /** Ce que la partie finie a versé dans la jauge des cartes rares. */
            var gain: JaugeRare.Gain? = null
        }

        companion object {
            /**
             * Les couleurs des mots gagnés : celles de Wuertsich, sans la
             * menthe, qui est ici celle des emplacements possibles.
             */
            private val RANGS_COULEUR = intArrayOf(0, 1, 2, 3, 4, 5, 7)
            fun fondDuRang(rang: Int) = com.example.kreyolkeyboard.wordsearch.CouleursDesMots.fond(RANGS_COULEUR[Math.floorMod(rang, RANGS_COULEUR.size)])
            fun encreDuRang(rang: Int) = com.example.kreyolkeyboard.wordsearch.CouleursDesMots.encre(RANGS_COULEUR[Math.floorMod(rang, RANGS_COULEUR.size)])
        }

        /** Une tuile est en vol vers la grille : les gestes attendent qu'elle se pose. */
        private var enVol = false

        /** Les cases de l'emplacement que vise la tuile tenue au doigt. */
        private var viseeCases: Set<Int> = emptySet()

        /** Le brillant en cours d'affichage au-dessus de la grille, s'il y en a un. */
        private var pastilleBonus: View? = null

        /** Le hasard du bonus surprise ; les captures le remplacent par un tirage écrit d'avance. */
        internal var hasard: kotlin.random.Random = kotlin.random.Random.Default

        private val memoire by lazy {
            androidx.lifecycle.ViewModelProvider(this)[Partie::class.java]
        }

        private var session: ChasseCroiseSession?
            get() = memoire.session
            set(valeur) { memoire.session = valeur }
        private var difficulte: CrosswordDifficulty
            get() = memoire.difficulte
            set(valeur) { memoire.difficulte = valeur }

        private val fondsCase = mutableMapOf<Int, GradientDrawable>()
        private val lettresCase = mutableMapOf<Int, TextView>()
        private val chipsParMot = mutableMapOf<Int, TextView>()

        /** Mots déjà verrouillés, pour ne récompenser qu'une fois. */
        private val resolus get() = memoire.resolus

        /**
         * Lignes de « Ce que vous avez gagné » déjà portées à l'écran : sert à
         * n'animer l'entrée que des nouvelles, la liste étant reconstruite en
         * entier à chaque rafraîchissement.
         */
        private val gagnesAffiches get() = memoire.gagnesAffiches

        /**
         * Nombre de mots repris de la grille dans la partie en cours. Un mot
         * gagné ne se reprend plus, donc ceci ne compte que les tâtonnements —
         * c'est la note de fin de grille.
         */
        private var retraits: Int
            get() = memoire.retraits
            set(valeur) { memoire.retraits = valeur }

        /**
         * Emplacements dont le mot est entré au carnet pour la première fois
         * — jamais rencontré dans aucune partie précédente. C'est ce qui
         * distingue « nouveau » de « revu » dans la liste des sens gagnés, et
         * c'est le seul frisson que la collection ait à offrir.
         */
        private val cartesNeuves get() = memoire.cartesNeuves

        /** Le vert d'eau de Wuertplaz : 5,32:1 sous du blanc. */
        private val couleurNeutre = Color.parseColor("#00796B")
        private val couleurJuste = Color.parseColor(Encres.VERT)
        // Rouge foncé : la lettre fausse se lit à 4,94:1 sur son fond rose pâle.
        private val fondCase = Color.WHITE
        private val fondPose = Color.parseColor("#E0F2F1")
        private val fondPossible = Color.parseColor("#B2DFDB")
        private val fondJuste = Color.parseColor("#C8E6C9")
        /** Un mot à la mauvaise place : gris, sans rouge (71.3.0) ; l'encre atténuée y tient 4,98:1. */
        private val fondFaux = Color.parseColor("#E3E3E3")
        /** L'emplacement que vise la tuile tenue : la menthe appuyée ; l'encre y tient 9,14:1. */
        private val fondVise = Color.parseColor("#80CBC4")

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View {
            // Un niveau du chemin s'ouvre à sa difficulté.
            if (savedInstanceState == null) com.example.kreyolkeyboard.chemin.Chemin
                .difficulteDemandee(requireContext(), "wuertplaz")?.let { difficulte = CrosswordDifficulty.fromLevel(it) }
            val activity = requireActivity() as SettingsActivity
            val dp = { v: Float -> TableDeJeu.dp(activity, v) }

            rootView = ScrollView(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                // La table de jeu commune (70.4.0) : le papier, la ligne de
                // récompense et la grille sur le tapis vert d'eau, les mots à
                // poser en tuiles de bois.
                setBackgroundColor(Color.parseColor(TableDeJeu.PAPIER))
                isFillViewport = true

                val colonne = LinearLayout(activity).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(12f), dp(4f), dp(12f), dp(16f))
                    // La tuile qu'on glisse monte au-dessus de la grille.
                    clipChildren = false
                    clipToPadding = false

                    // L'en-tête commun. L'entrée du carnet y rejoint celle des
                    // six autres jeux ; elle reste visible même quand rien n'a
                    // été gagné, l'idée venue de Wuertplaz.
                    boutonCarnet = Pochette.bouton(this@ChasseCroiseFragment, couleurNeutre, petit = true)
                    val entete = TableDeJeu.enTete(
                        activity, "🔡 Wuertplaz", couleurNeutre, boutonCarnet,
                        regles = { TableDeJeu.montrerRegles(activity, texteDesRegles()) },
                        nouvelle = { nouvelleGrille() },
                        retour = retourAuHub(this@ChasseCroiseFragment)
                    )
                    jaugeRare = JaugeEnJeu(this@ChasseCroiseFragment, entete)
                    addView(entete)

                    ligneDifficulte = TableDeJeu.segments(activity)
                    CrosswordDifficulty.values().forEach { niveau ->
                        ligneDifficulte.addView(TableDeJeu.segment(activity).apply {
                            setText(niveau.label)
                            tag = niveau
                            setOnClickListener {
                                difficulte = niveau
                                nouvelleGrille()
                            }
                        })
                    }
                    addView(ligneDifficulte)

                    // Les mots justes sur le total, autour d'une barre vert d'eau.
                    tvProgres = TextView(activity).apply {
                        textSize = 13f
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                        maxLines = 1
                    }
                    barreMots = TableDeJeu.barre(activity, couleurNeutre)
                    val progression = TableDeJeu.ligneProgression(
                        activity, tvProgres, barreMots,
                        // Rien à droite : une vue sans taille, sinon elle prendrait la ligne.
                        View(activity).apply { layoutParams = LinearLayout.LayoutParams(0, 0) }
                    )
                    addView(progression)

                    // Les chances du brillant, toujours à l'écran
                    // (GAMIFICATION-CARNET.md §10), en une puce.
                    val chances = TableDeJeu.puceChance(
                        activity, getString(R.string.bonus_chances_brillant, BonusSurprise.Lot.BRILLANT.surN)
                    )
                    addView(chances)

                    val tapis = LinearLayout(activity).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER_HORIZONTAL
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(12f) }
                        TableDeJeu.poserTapis(this, couleurNeutre)
                        setPadding(dp(8f), dp(10f), dp(8f), dp(10f))
                    }

                    // La ligne de récompense, au-dessus de la grille : c'est ce
                    // que le joueur gagne, et c'est la seule chose que ce jeu
                    // enseigne. Elle garde sa place même vide, sinon la grille
                    // saute d'un cran à chaque mot verrouillé et le doigt tombe
                    // à côté de la case visée.
                    //
                    // Hauteur figée à deux lignes — minLines ET maxLines — pour
                    // que la carte ne change jamais la mise en page, quel que
                    // soit le message : « 🔥 3 mots d'un coup ! » tient sur une
                    // ligne, les formes sur la seconde, et une glose trop
                    // longue est tronquée plutôt que de pousser la grille (sans
                    // quoi c'est l'appui suivant qui paie le décalage et tombe
                    // sur la mauvaise case). Le texte complet des sens gagnés
                    // reste lisible dans « Ce que vous avez gagné ».
                    tvRetour = TextView(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(10f) }
                        textSize = 15f
                        gravity = Gravity.CENTER
                        setTypeface(null, Typeface.BOLD)
                        setLineSpacing(0f, 1.2f)
                        setPadding(dp(8f), dp(7f), dp(8f), dp(7f))
                        minLines = 2
                        maxLines = 2
                        ellipsize = android.text.TextUtils.TruncateAt.END
                        TableDeJeu.carte(this)
                        visibility = View.INVISIBLE
                        text = " "
                    }
                    tapis.addView(tvRetour)

                    // Un LinearLayout et non une GridView : celle-ci vole le
                    // geste de défilement vertical à la ScrollView parente,
                    // même en lecture seule (même piège que Kräizwuert).
                    conteneurGrille = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { gravity = Gravity.CENTER_HORIZONTAL }
                        orientation = LinearLayout.VERTICAL
                    }
                    tapis.addView(conteneurGrille)
                    addView(tapis)

                    conteneurMots = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(8f) }
                        orientation = LinearLayout.VERTICAL
                        clipChildren = false
                        clipToPadding = false
                        // Au-dessus du tapis (2 dp), sinon la tuile glissée passe dessous.
                        // Sans fond, la liste ne porte pas d'ombre.
                        elevation = dp(3f).toFloat()
                    }
                    addView(conteneurMots)

                    // Les sens gagnés, qui s'accumulent au lieu de passer.
                    //
                    // Le bandeau du haut annonce, il ne conserve pas : plusieurs
                    // mots se verrouillent souvent d'un coup, et « Grille
                    // terminée » recouvrait le dernier lot. Mesuré sur les 284
                    // grilles livrées, vingt ordres de pose chacune : 58,8 % des
                    // mots ne montraient jamais leur traduction. Or c'est la
                    // seule chose que ce jeu enseigne, donc la récompense doit
                    // rester lisible après coup. La liste grandit vers le bas,
                    // sous les pastilles : elle ne déplace ni la grille ni les
                    // mots à poser, dont les appuis suivants dépendent.
                    titreGagnes = TextView(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(4f) }
                        text = getString(R.string.sa_ce_que_vous_avez_gagne_2)
                        textSize = 15f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(couleurNeutre)
                        visibility = View.INVISIBLE
                    }
                    addView(titreGagnes)

                    conteneurGagnes = LinearLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        ).apply { bottomMargin = dp(12f) }
                        orientation = LinearLayout.VERTICAL
                    }
                    addView(conteneurGagnes)

                    // La solution, en pilule cernée : on la demande, elle ne
                    // s'impose pas. La nouvelle grille est dans l'en-tête.
                    addView(TableDeJeu.boutonContour(activity, TableDeJeu.sansEmoji(getString(R.string.sa_solution)), couleurNeutre).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        setOnClickListener { montrerLaSolution() }
                    })

                    if (DeuxColonnes.actives(activity)) {
                        DeuxColonnes.repartir(
                            this,
                            enHaut = listOf(entete, ligneDifficulte, progression, chances),
                            aGauche = listOf(tapis)
                        )
                    }
                }

                addView(colonne)

                post {
                    // Même précaution que les autres jeux : ce post() peut
                    // s'exécuter après un changement d'onglet.
                    if (isAdded) {
                        if (session == null) nouvelleGrille() else reprendre()
                    }
                }
            }

            return rootView!!
        }

        private fun nouvelleGrille() {
            val activity = requireActivity() as SettingsActivity
            val grille = ChasseCroiseData.newGrid(activity, difficulte)
            resolus.clear()
            gagnesAffiches.clear()
            cartesNeuves.clear()
            retraits = 0
            memoire.rangs.clear()
            memoire.serie = 0
            memoire.serieMax = 0
            memoire.etoiles = 0
            memoire.record = false
            memoire.gain = null
            jaugeRare.nouvelle()
            enVol = false
            viseeCases = emptySet()
            Fanfare.retirer(pastilleBonus)
            pastilleBonus = null
            enleverPochette()
            surlignerDifficulte()
            majBoutonCarnet()
            titreGagnes.animate().cancel()
            titreGagnes.scaleX = 1f
            titreGagnes.scaleY = 1f
            tvRetour.animate().cancel()
            tvRetour.alpha = 1f
            tvRetour.translationY = 0f
            tvRetour.scaleX = 1f
            tvRetour.scaleY = 1f
            tvRetour.visibility = View.INVISIBLE

            if (grille == null) {
                session = null
                conteneurGrille.removeAllViews()
                conteneurMots.removeAllViews()
                conteneurGagnes.removeAllViews()
                titreGagnes.visibility = View.GONE
                tvProgres.text = ""
                annoncer(
                    getString(R.string.sa_aucune_grille_disponible_actif_luxemburgish),
                    Color.parseColor(TableDeJeu.ENCRE_ATTENUEE)
                )
                return
            }

            session = ChasseCroiseSession(grille) { it.shuffled() }
            construireGrille(activity, grille)
            construireListe(activity, session!!)
            rafraichir()
        }

        /**
         * Redessine la partie en cours dans un écran neuf, après une rotation :
         * mêmes mots posés, mêmes sens gagnés, à la taille du nouvel écran.
         */
        private fun reprendre() {
            val activity = requireActivity() as SettingsActivity
            val partie = session ?: return nouvelleGrille()
            if (!partie.termine()) jaugeRare.reprendre(pointsPromis(partie.grid))
            surlignerDifficulte()
            majBoutonCarnet()
            construireGrille(activity, partie.grid)
            construireListe(activity, partie)
            rafraichir()
        }

        private fun surlignerDifficulte() {
            val ctx = context ?: return
            for (i in 0 until ligneDifficulte.childCount) {
                val bouton = ligneDifficulte.getChildAt(i) as Button
                // Le segment actif en vert d'eau, texte blanc (5,32:1).
                TableDeJeu.marquerSegment(bouton, bouton.tag == difficulte, couleurNeutre)
                // Le meilleur résultat de cette difficulté, en étoiles.
                val niveau = bouton.tag as CrosswordDifficulty
                val record = Etoiles.record(ctx, cleEtoiles(niveau))
                bouton.text = getString(niveau.label) + if (record > 0) " " + Etoiles.texte(record) else ""
            }
        }

        private fun cleEtoiles(niveau: CrosswordDifficulty) = "wuertplaz_" + niveau.name

        /** Ce que la partie promet à la jauge des cartes rares, si elle se finit. */
        private fun pointsPromis(grille: CrosswordGrid) =
            JaugeRare.promisDeGrille(cleEtoiles(difficulte), resolus.size, grille.words.size)

        /**
         * Le brillant des mots qui viennent d'être verrouillés : 1 chance sur
         * 20 par mot. Rend la forme qui brille désormais, ou `null`.
         */
        private fun tirerBrillant(nouveaux: List<Int>): String? {
            val ctx = context ?: return null
            val grille = session?.grid ?: return null
            var gagne: String? = null
            nouveaux.forEach { i ->
                val forme = grille.words[i].canonical
                if (BonusSurprise.tirerBrillant(hasard) && Carnet.faireBriller(ctx, forme)) gagne = forme
            }
            if (gagne != null) majBoutonCarnet()
            return gagne
        }

        /** La pastille du brillant, posée sur la grille ; la carte du sens reste lisible au-dessus. */
        private fun montrerBrillant(forme: String) {
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
            Fanfare.retirer(pastilleBonus)
            pastilleBonus = Fanfare.afficher(
                hote, conteneurGrille, getString(R.string.bonus_titre),
                getString(R.string.bonus_brillant, forme), BonusSurprise.STYLE,
                !animationsReduites()
            )
        }

        /**
         * Dessine la grille.
         *
         * Le côté d'une case se déduit de la largeur de l'écran et du nombre de
         * colonnes, borné aussi par une part de la hauteur : sans cette
         * troisième borne, une grille de onze lignes pousse la liste des mots
         * hors de l'écran — et sans la liste, ce jeu n'existe pas.
         */
        private fun construireGrille(activity: SettingsActivity, grille: CrosswordGrid) {
            conteneurGrille.removeAllViews()
            fondsCase.clear()
            lettresCase.clear()

            // Le balayage de verrouillage fait légèrement grossir une case
            // au-delà de sa ligne : sans cela elle serait rognée en haut et
            // en bas. Purement visuel, aucun effet sur la mise en page.
            conteneurGrille.clipChildren = false
            conteneurGrille.clipToPadding = false

            val densite = resources.displayMetrics.density
            val deuxColonnes = DeuxColonnes.actives(activity)
            // La largeur de l'écran moins les marges du papier et du tapis.
            val disponible = ((LargeurLecture.largeurEcran(activity) - 2 * TableDeJeu.dp(activity, 12f) -
                2 * TableDeJeu.dp(activity, 8f)) *
                (if (deuxColonnes) DeuxColonnes.PART_GRILLE else 1f)).toInt()
            // En deux colonnes, la liste des mots n'est plus sous la grille.
            val budgetHauteur = (resources.displayMetrics.heightPixels *
                (if (deuxColonnes) DeuxColonnes.PART_HAUTEUR else 0.38f)).toInt()
            // Chaque case a 1 px de marge de chaque côté : à compter, sinon une
            // grille de onze colonnes déborde du tapis.
            val cote = minOf(
                disponible / grille.width - 2,
                budgetHauteur / grille.height,
                (44 * densite).toInt()
            )

            for (r in 0 until grille.height) {
                val ligne = LinearLayout(activity).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    orientation = LinearLayout.HORIZONTAL
                }

                for (c in 0 until grille.width) {
                    val cadre = FrameLayout(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(cote, cote).apply {
                            setMargins(1, 1, 1, 1)
                        }
                    }

                    if (grille.estCaseJouable(r, c)) {
                        // Une case en relief sur le tapis : sa face (le fond
                        // qu'on recolore) posée sur un bord beige de 2 dp.
                        val fond = GradientDrawable().apply {
                            cornerRadius = 4f * densite
                            setColor(fondCase)
                        }
                        cadre.background = android.graphics.drawable.LayerDrawable(arrayOf(
                            GradientDrawable().apply {
                                cornerRadius = 4f * densite
                                setColor(Color.parseColor(TableDeJeu.BORD_BLANC))
                            },
                            fond
                        )).apply { setLayerInset(1, 0, 0, 0, (2 * densite).toInt()) }

                        val lettre = TextView(activity).apply {
                            layoutParams = FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.MATCH_PARENT
                            )
                            gravity = Gravity.CENTER
                            textSize = 16f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                            setPadding(0, 0, 0, (2 * densite).toInt())
                        }
                        cadre.addView(lettre)

                        cadre.isClickable = true
                        cadre.setOnClickListener { toucherCase(r, c) }

                        fondsCase[r * grille.width + c] = fond
                        lettresCase[r * grille.width + c] = lettre
                    }

                    ligne.addView(cadre)
                }
                ligne.clipChildren = false
                ligne.clipToPadding = false
                conteneurGrille.addView(ligne)
            }
        }

        /**
         * La liste des mots, groupée par longueur et rangée par longueur
         * croissante — c'est ainsi qu'on joue : on cherche d'abord ce qui a la
         * bonne taille.
         *
         * Le retour à la ligne est calculé à la mesure du texte plutôt que sur
         * un nombre fixe de pastilles : « ASS » et « MËTTELPUNKT » n'occupent
         * pas la même largeur, et trois par ligne laisserait la moitié de
         * l'écran vide sur les mots courts.
         */
        private fun construireListe(activity: SettingsActivity, partie: ChasseCroiseSession) {
            conteneurMots.removeAllViews()
            chipsParMot.clear()

            val grille = partie.grid
            val densite = resources.displayMetrics.density
            // En deux colonnes, la liste n'a que la colonne de droite.
            val largeurDispo = ((LargeurLecture.largeurEcran(activity) - 2 * TableDeJeu.dp(activity, 12f)) *
                (if (DeuxColonnes.actives(activity)) 1f - DeuxColonnes.PART_GRILLE else 1f)).toInt()
            val ecart = (8 * densite).toInt()

            partie.liste
                .groupBy { grille.words[it].length }
                .toSortedMap()
                .forEach { (longueur, mots) ->
                    conteneurMots.addView(TextView(activity).apply {
                        text = getString(R.string.sa_lettres, longueur)
                        textSize = 12f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                        setPadding(2, 4, 0, 6)
                    })

                    var ligne = ligneDeMots(activity)
                    var reste = largeurDispo
                    mots.forEach { index ->
                        val texte = grille.words[index].answer
                        val chip = chipMot(activity, texte, index)
                        val largeur =
                            (chip.paint.measureText(texte) + 40 * densite).toInt()
                        if (largeur > reste && ligne.childCount > 0) {
                            conteneurMots.addView(ligne)
                            ligne = ligneDeMots(activity)
                            reste = largeurDispo
                        }
                        ligne.addView(chip)
                        reste -= largeur + ecart
                        chipsParMot[index] = chip
                    }
                    if (ligne.childCount > 0) conteneurMots.addView(ligne)
                }
        }

        private fun ligneDeMots(activity: SettingsActivity) = LinearLayout(activity).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.HORIZONTAL
            clipChildren = false
            clipToPadding = false
        }

        private fun chipMot(activity: SettingsActivity, texte: String, index: Int) =
            TextView(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = 8; bottomMargin = 8 }
                text = texte
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                // Une tuile de bois qu'on prend pour la poser, comme les
                // lettres de Wuertmix ; rafraichir() la repeint selon son état.
                peindreChip(this, Etat.LIBRE)
                isClickable = true
                // On la touche pour la choisir, puis une case ; ou on la
                // glisse du doigt jusqu'à sa place (71.3.0, comme Wuertlück).
                val tuile = this
                com.example.kreyolkeyboard.table.Glisser.brancherLibre(
                    tuile,
                    survol = { x, y -> viser(index, x, y) },
                    lacher = { x, y -> lacher(tuile, index, x, y) },
                    toucher = {
                        val partie = session
                        if (partie != null && !partie.estPose(index)) {
                            partie.choisir(index)
                            tvRetour.visibility = View.INVISIBLE
                            rafraichir()
                        }
                    },
                    actif = { val partie = session; partie != null && !enVol && !partie.estPose(index) },
                    prise = {
                        val partie = session
                        tvRetour.visibility = View.INVISIBLE
                        if (partie != null && partie.motChoisi != index) {
                            partie.choisir(index)
                            rafraichir()
                        }
                        view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
                    }
                )
            }

        /** La case de la grille sous le doigt (coordonnées d'écran), ou `null`. */
        private fun caseSous(x: Float, y: Float): Pair<Int, Int>? {
            if (x.isNaN()) return null
            val grille = session?.grid ?: return null
            val o = IntArray(2)
            for ((cle, lettre) in lettresCase) {
                val cadre = lettre.parent as? View ?: continue
                cadre.getLocationInWindow(o)
                if (x >= o[0] && x < o[0] + cadre.width && y >= o[1] && y < o[1] + cadre.height) {
                    return (cle / grille.width) to (cle % grille.width)
                }
            }
            return null
        }

        /** L'emplacement sous le doigt qui accepte le mot [index], ou `null`. */
        private fun emplacementSous(index: Int, x: Float, y: Float): Int? {
            val partie = session ?: return null
            val (r, c) = caseSous(x, y) ?: return null
            return partie.grid.motsSur(r, c).firstOrNull { partie.peutPoser(it, index) }
        }

        /** Le survol d'une tuile tenue : l'emplacement visé s'appuie, s'il veut d'elle. */
        private fun viser(index: Int, x: Float, y: Float) {
            val partie = session ?: return
            val cible = emplacementSous(index, x, y)
            val cases = if (cible == null) emptySet() else {
                val mot = partie.grid.words[cible]
                (0 until mot.length).mapTo(HashSet()) { mot.rowAt(it) * partie.grid.width + mot.colAt(it) }
            }
            if (cases != viseeCases) {
                viseeCases = cases
                rafraichir()
            }
        }

        /**
         * La tuile lâchée : sur un emplacement qui l'accepte, elle s'y pose ;
         * sur une case qui n'en veut pas, elle se dandine et revient, sans
         * son ni rouge ; ailleurs, elle revient simplement, toujours choisie.
         */
        private fun lacher(tuile: View, index: Int, x: Float, y: Float) {
            val partie = session ?: return
            val anime = !animationsReduites()
            val cible = emplacementSous(index, x, y)
            when {
                cible != null -> poserEnVol(tuile, cible)
                caseSous(x, y) != null -> {
                    enVol = true
                    com.example.kreyolkeyboard.table.Glisser.refuser(tuile, anime) { enVol = false }
                    annoncer(getString(R.string.sa_ce_mot_ne_peut_pas), Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                }
                else -> {
                    enVol = true
                    com.example.kreyolkeyboard.table.Glisser.ramener(tuile, anime) { enVol = false }
                }
            }
            if (partie.motChoisi < 0) rafraichir()
        }

        /**
         * Le mot choisi vole jusqu'à l'emplacement [cible], puis s'y écrit ;
         * sa tuile retrouve alors sa place dans la liste, en creux.
         */
        private fun poserEnVol(tuile: View?, cible: Int) {
            val partie = session ?: return
            val boite = boiteDuMot(partie.grid.words[cible])
            val poser = {
                tuile?.let { com.example.kreyolkeyboard.table.Glisser.remettre(it) }
                enVol = false
                if (isAdded && session === partie && partie.poser(cible)) {
                    view?.let { Sensations.jouer(it, Sensations.Geste.LETTRE) }
                    apresCoup()
                }
            }
            if (tuile == null || boite == null || animationsReduites()) {
                poser()
                return
            }
            enVol = true
            com.example.kreyolkeyboard.table.Glisser.voler(tuile, boite, true) { poser() }
        }

        /** Les cases d'un mot, en coordonnées de fenêtre. */
        private fun boiteDuMot(mot: CrosswordWord): android.graphics.RectF? {
            val largeur = session?.grid?.width ?: return null
            val boite = android.graphics.RectF()
            var vide = true
            val o = IntArray(2)
            for (i in 0 until mot.length) {
                val cadre = lettresCase[mot.rowAt(i) * largeur + mot.colAt(i)]?.parent as? View ?: continue
                cadre.getLocationInWindow(o)
                val r = android.graphics.RectF(o[0].toFloat(), o[1].toFloat(), (o[0] + cadre.width).toFloat(), (o[1] + cadre.height).toFloat())
                if (vide) boite.set(r) else boite.union(r)
                vide = false
            }
            return if (vide) null else boite
        }

        /**
         * Une case touchée : on pose le mot choisi, ou on retire celui qui est
         * là.
         *
         * Une case peut appartenir à deux emplacements, l'horizontal et le
         * vertical. On prend le premier qui accepte le mot choisi — l'ambiguïté
         * est rare, parce qu'elle demande que les deux emplacements aient la
         * même longueur *et* acceptent le même mot, et le joueur la lève en
         * touchant une autre case du mot visé.
         *
         * Un mot gagné ne se retire plus : le geste est refusé et dit
         * pourquoi, plutôt que de ne rien faire — un appui sans effet se lit
         * comme une panne.
         */
        private fun toucherCase(r: Int, c: Int) {
            val partie = session ?: return
            val emplacements = partie.grid.motsSur(r, c)

            if (enVol) return
            if (partie.motChoisi >= 0) {
                val cible = emplacements.firstOrNull {
                    partie.peutPoser(it, partie.motChoisi)
                }
                if (cible == null) {
                    // Ni croix ni rouge : la tuile se dandine à sa place (71.3.0).
                    annoncer(getString(R.string.sa_ce_mot_ne_peut_pas), Color.parseColor(TableDeJeu.ENCRE_ATTENUEE))
                    chipsParMot[partie.motChoisi]?.let {
                        enVol = true
                        com.example.kreyolkeyboard.table.Glisser.refuser(it, !animationsReduites()) { enVol = false }
                    }
                    return
                }
                poserEnVol(chipsParMot[partie.motChoisi], cible)
                return
            }

            val occupe = emplacements.firstOrNull { it in partie.occupes } ?: return
            if (partie.retirer(occupe)) {
                retraits++
                // Une reprise remet la série à zéro, en silence.
                memoire.serie = 0
                tvRetour.visibility = View.INVISIBLE
                rafraichir()
            } else {
                annoncer(
                    getString(R.string.sa_est_gagne_il_reste_en, partie.grid.words[occupe].canonical),
                    couleurNeutre
                )
            }
        }

        /**
         * Appelé après chaque pose : rafraîchit, puis dit ce qui vient d'être
         * gagné.
         *
         * La glose n'apparaît qu'ici, au verrouillage, et le mot est rappelé
         * sous sa forme canonique parce que la grille est tout en capitales.
         *
         * Le rappel s'arrête là. Kräizwuert ajoute « un substantif : hors de
         * la grille, il garde sa majuscule », et c'est justifié là-bas : le
         * joueur a produit l'orthographe lui-même, sans jamais voir la forme
         * écrite. Ici les mots sont donnés dans la liste, déjà casés comme il
         * faut — la phrase ne dit alors que ce que l'écran montre déjà, et
         * elle le répète à chaque mot gagné.
         */
        private fun apresCoup() {
            val partie = session ?: return
            val grille = partie.grid

            val nouveaux = grille.words.indices.filter {
                it !in resolus && partie.verrouille(it)
            }
            resolus.addAll(nouveaux)
            nouveaux.forEach { memoire.rangs.getOrPut(it) { memoire.rangs.size } }
            if (nouveaux.isNotEmpty()) {
                memoire.serie += nouveaux.size
                memoire.serieMax = maxOf(memoire.serieMax, memoire.serie)
            }
            encarter(nouveaux)
            val brillant = tirerBrillant(nouveaux)
            // Une goutte par mot, l'une après l'autre quand un coup en gagne plusieurs.
            nouveaux.forEachIndexed { i, mot ->
                jaugeRare.avancer(pointsPromis(grille), i * JaugeEnJeu.ECART) { boiteDuMot(grille.words[mot]) }
            }
            viseeCases = emptySet()
            rafraichir()

            when {
                partie.termine() -> {
                    balayerMots(nouveaux)
                    // La grille finie est un grand moment (66.0.0) : il sonne,
                    // puis les trois secousses.
                    rootView?.let { Sensations.jouer(it, Sensations.Geste.GRAND_MOMENT) }
                    finDeGrille()
                    // Une note douce : trois paliers, tous félicitants. Elle
                    // suit les tâtonnements ([retraits]), pas le chrono — le
                    // jeu n'est pas contre la montre.
                    val (etoiles, mention) = when {
                        retraits == 0 -> 3 to getString(R.string.sa_sans_une_seule_reprise)
                        retraits <= 2 -> 2 to getString(R.string.sa_bien_joue)
                        else -> 1 to getString(R.string.sa_grille_bouclee)
                    }
                    val cle = cleEtoiles(difficulte)
                    var record = false
                    memoire.gain = jaugeRare.finir(JaugeRare.sources(cle, etoiles)) {
                        record = context?.let { Etoiles.noter(it, cle, etoiles) } ?: false
                    }
                    memoire.etoiles = etoiles
                    memoire.record = record
                    surlignerDifficulte()
                    val note = if (record) getString(R.string.etoiles_record_simple, Etoiles.texte(etoiles))
                        else Etoiles.texte(etoiles)
                    annoncerCarte(
                        getString(R.string.sa_grille_terminee_mots, grille.words.size) + "\n$note  $mention",
                        couleurJuste
                    )
                    brillant?.let { montrerBrillant(it) }
                    if (!animationsReduites()) nouveaux.forEach { gerbe(it) }
                    // Les confettis attendent le bilan, après la pochette (71.3.0).
                    ouvrirPochette()
                    annoncerA11y(
                        getString(R.string.wuertplaz_terminee_a11y, grille.words.size,
                            resources.getQuantityString(R.plurals.etoiles_sur_3, etoiles, etoiles))
                    )
                }
                nouveaux.isNotEmpty() -> {
                    celebrerGains(nouveaux, brillant != null)
                    brillant?.let { montrerBrillant(it) }
                }
                grille.words.indices.any { partie.fautif(it) } -> {
                    // La série retombe en silence ; le message à l'encre de la table.
                    memoire.serie = 0
                    annoncer(
                        getString(R.string.sa_un_mot_est_la_mauvaise),
                        Color.parseColor(TableDeJeu.ENCRE_ATTENUEE)
                    )
                }
                else -> tvRetour.visibility = View.INVISIBLE
            }
        }

        /**
         * Verse au carnet les mots qui viennent d'être gagnés.
         *
         * C'est le seul point d'entrée de la collection permanente : un mot
         * n'y entre qu'une fois **verrouillé**, c'est-à-dire prouvé par ses
         * croisements. Un mot simplement posé, ou posé puis repris, ne compte
         * pas — la carte se gagne comme la glose se gagne.
         *
         * La forme versée est la forme canonique, celle que le joueur lit dans
         * la liste et que la table des gloses sait traduire ; la grille, elle,
         * est tout en capitales.
         */
        private fun encarter(nouveaux: List<Int>) {
            if (nouveaux.isEmpty()) return
            val ctx = context ?: return
            val grille = session?.grid ?: return
            nouveaux.forEach { emplacement ->
                val forme = grille.words[emplacement].canonical
                if (Carnet.ajouter(ctx, forme, JeuCarte.WUERTPLAZ)) {
                    cartesNeuves.add(emplacement)
                }
            }
            majBoutonCarnet()
        }

        private fun majBoutonCarnet() {
            val ctx = context ?: return
            Pochette.rafraichir(boutonCarnet, ctx)
        }

        /** Les états d'un mot à poser. */
        private enum class Etat { LIBRE, CHOISI, POSE, GAGNE }

        /**
         * Libre : tuile de bois, encre brune (8,02:1). Choisi : la même, cernée
         * de vert d'eau. Posé : un creux, barré, encre atténuée (6,57:1).
         * Gagné : vert pâle, encre vert d'eau foncé (7,31:1 ; le vert d'eau
         * du jeu n'y tenait que 3,96:1).
         */
        private fun peindreChip(chip: TextView, etat: Etat, rang: Int? = null) {
            val ctx = chip.context
            val bois = Color.parseColor(TableDeJeu.BOIS)
            val boisBord = Color.parseColor(TableDeJeu.BOIS_BORD)
            val boisClair = Color.parseColor(TableDeJeu.BOIS_CLAIR)
            chip.background = when (etat) {
                Etat.LIBRE -> TableDeJeu.bois(ctx)
                Etat.CHOISI -> TableDeJeu.tuile(ctx, bois, boisBord, contour = couleurNeutre, degrade = boisClair)
                Etat.POSE -> TableDeJeu.creux(ctx)
                Etat.GAGNE -> TableDeJeu.tuile(ctx, rang?.let { fondDuRang(it) } ?: fondJuste)
            }
            chip.setTextColor(
                when (etat) {
                    Etat.LIBRE, Etat.CHOISI -> Color.parseColor(TableDeJeu.ENCRE_BOIS)
                    Etat.POSE -> Color.parseColor(TableDeJeu.ENCRE_ATTENUEE)
                    Etat.GAGNE -> rang?.let { encreDuRang(it) } ?: Color.parseColor("#004D40")
                }
            )
            // Le fond remet le rembourrage à zéro ; 3 dp de plus en bas pour
            // le bord de la tuile.
            val d = { v: Float -> TableDeJeu.dp(ctx, v) }
            chip.setPadding(d(11f), d(6f), d(11f), d(if (etat == Etat.POSE) 6f else 9f))
        }

        /** Les règles et les crédits des traductions, derrière le « ? » de l'en-tête. */
        private fun texteDesRegles(): String =
            getString(R.string.sa_tous_les_mots_vous_sont) +
                "\n\n" + getString(R.string.wuertplaz_glisser_regle) +
                "\n\n" + getString(R.string.etoiles_regle_wuertplaz) +
                "\n\n" + getString(R.string.sa_traductions_et_vocabulaire) +
                ChasseCroiseData.attribution(requireContext())

        /**
         * La pochette de fin de grille.
         *
         * Elle n'arrive qu'après une grille **gagnée** : « Solution » ne passe
         * pas par ici, ne verse rien au carnet, et n'ouvre donc pas de
         * pochette. Le reste — le chargement en fond, le délai plancher, la
         * vue hôte — appartient à [Pochette], qui le fait pour les sept jeux.
         */
        private fun ouvrirPochette() {
            val partie = session ?: return
            val grille = partie.grid
            enleverPochette()
            Pochette.ouvrir(
                fragment = this,
                jeu = JeuCarte.WUERTPLAZ,
                formes = resolus.map { grille.words[it].canonical },
                neuves = cartesNeuves.mapTo(HashSet()) { grille.words[it].canonical },
                delai = Pochette.DELAI,
                encoreValide = { session === partie },
                surVue = { pochette = it },
                surFin = { if (isAdded && session === partie) montrerLeBilan() }
            )
        }

        /**
         * Le bilan de la grille (71.3.0), après la pochette : les reprises,
         * la meilleure série et les mots, sous les confettis ; puis chaque mot
         * retombe avec son sens, dans l'ordre où il a été gagné.
         */
        private fun montrerLeBilan() {
            val partie = session ?: return
            jaugeRare.relacher()
            val grille = partie.grid
            val total = grille.words.size
            val cases = listOf(
                BilanPartie.Case(retraits.toString(), getString(R.string.bilan_reprises)),
                BilanPartie.Case(memoire.serieMax.toString(), getString(R.string.bilan_meilleure_serie)),
                BilanPartie.Case("${partie.motsJustes()} / $total", getString(R.string.bilan_mots))
            )
            BilanPartie.montrer(
                context = requireContext(),
                titre = getString(R.string.sa_bravo),
                message = getString(R.string.sa_grille_terminee_mots_sur, total),
                score = null,
                sur = null,
                mots = resolus.map { BilanPartie.Mot(grille.words[it].canonical, grille.words[it].clue) },
                etoiles = memoire.etoiles,
                record = memoire.record,
                cases = cases,
                badgeRecord = true,
                confettis = memoire.etoiles >= 1,
                gain = memoire.gain,
                gainNiveau = getString(difficulte.label),
                rejouer = { nouvelleGrille() }
            )
        }

        private fun enleverPochette() {
            pochette?.let { (it.parent as? ViewGroup)?.removeView(it) }
            pochette = null
        }

        /**
         * La récompense d'un ou plusieurs mots verrouillés d'un coup.
         *
         * Le verrouillage est le seul moment où ce jeu enseigne, et un joueur a
         * signalé qu'il passait inaperçu : les cases changeaient d'un vert pâle
         * à un autre, sans mouvement ni son. Ici on le ponctue — balayage des
         * cases du mot, retour haptique, carte qui entre en scène — et on
         * distingue le coup double : plusieurs mots d'un coup est l'événement
         * le plus gratifiant de la partie, il mérite une carte à part (orange)
         * et un retour haptique plus appuyé. Le détail des sens va, comme
         * avant, dans « Ce que vous avez gagné » ; la carte ne fait que fêter.
         */
        private fun celebrerGains(nouveaux: List<Int>, brillant: Boolean = false) {
            val grille = session?.grid ?: return
            val combo = nouveaux.size > 1
            balayerMots(nouveaux)
            retourHaptique(
                when {
                    brillant -> Sensations.Geste.GRAND_MOMENT
                    combo -> Sensations.Geste.PALIER
                    else -> Sensations.Geste.MOT_TROUVE
                }
            )
            if (!animationsReduites()) {
                nouveaux.forEach { gerbe(it) }
                if (!brillant) etiquette(nouveaux.first())
            }

            if (combo) {
                val formes = nouveaux.take(3)
                    .joinToString(" · ") { grille.words[it].canonical }
                val suite = if (nouveaux.size > 3) " +${nouveaux.size - 3}" else ""
                annoncerCarte(
                    getString(R.string.wuertplaz_combo, nouveaux.size) + "\n$formes$suite",
                    Color.parseColor("#FB8C00")
                )
                annoncerA11y(
                    getString(R.string.wuertplaz_mots_gagnes_a11y, nouveaux.size,
                        nouveaux.joinToString(", ") {
                            "${grille.words[it].canonical}, ${grille.words[it].clue}"
                        })
                )
            } else {
                val mot = grille.words[nouveaux.first()]
                annoncerCarte("✅ ${mot.canonical} : ${mot.clue}", couleurJuste)
                annoncerA11y(getString(R.string.sa_mot_gagne, mot.canonical, mot.clue))
            }
        }

        /**
         * Balaye les cases des mots donnés : chaque case s'allume en vert vif
         * avec un léger rebond, l'une après l'autre dans le sens du mot, et les
         * mots s'enchaînent. On lit un courant qui parcourt le mot.
         *
         * Purement visuel : aucune vue n'est ajoutée ni retirée, seules la
         * couleur du fond et l'échelle de la case bougent, et un unique
         * `rafraichir()` en fin de course remet chaque case à sa couleur
         * d'état réelle. Sauté quand les animations système sont coupées.
         */
        private fun balayerMots(emplacements: List<Int>) {
            val partie = session ?: return
            val grille = partie.grid
            if (emplacements.isEmpty() || animationsReduites()) return
            val vif = Color.parseColor("#69F0AE")
            var pas = 0L
            emplacements.forEach { emplacement ->
                val mot = grille.words.getOrNull(emplacement) ?: return@forEach
                for (i in 0 until mot.length) {
                    val cle = mot.rowAt(i) * grille.width + mot.colAt(i)
                    val fond = fondsCase[cle] ?: continue
                    val cadre = lettresCase[cle]?.parent as? View ?: continue
                    tvRetour.postDelayed({
                        if (!isAdded || session !== partie) return@postDelayed
                        fond.setColor(vif)
                        cadre.scaleX = 0.8f
                        cadre.scaleY = 0.8f
                        cadre.animate()
                            .scaleX(1f).scaleY(1f)
                            .setInterpolator(OvershootInterpolator(2.5f))
                            .setDuration(280)
                            .start()
                    }, pas)
                    pas += 45L
                }
                pas += 120L
            }
            tvRetour.postDelayed(
                { if (isAdded && session === partie) rafraichir() },
                pas + 260L
            )
        }

        /**
         * Un mot verrouillé, au cran de son [geste].
         *
         * Passait par `performHapticFeedback` en direct jusqu'à la 46.2.0, et
         * ignorait donc le réglage « Vibration » de l'appli ; c'était le seul
         * jeu à vibrer, et il le faisait sans rien demander à personne. Il
         * passe par [Sensations] comme le reste : le mot gagné s'entend aussi,
         * la grille bouclée reste muette parce que la pochette suit.
         */
        private fun retourHaptique(geste: Sensations.Geste) {
            val v = rootView ?: return
            // Un seul son par coup, au cran le plus haut (66.0.0) : le coup
            // double est un palier, le brillant un grand moment. Deux
            // carillons qui se chevauchent ne font qu'une bouillie. Le mot
            // monte d'un demi-ton à chaque mot de la série (71.3.0).
            val transposition = if (geste == Sensations.Geste.GRAND_MOMENT) 0f
                else (memoire.serie - 1).coerceAtLeast(0).toFloat()
            Sensations.jouer(v, geste, transposition)
        }

        /** Une gerbe de paillettes jaillit du mot gagné (71.3.0, comme Wuertsich). */
        private fun gerbe(index: Int) {
            val mot = session?.grid?.words?.getOrNull(index) ?: return
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
            conteneurGrille.post {
                if (!isAdded) return@post
                val boite = boiteDuMot(mot) ?: return@post
                com.example.kreyolkeyboard.table.Gerbe.lancer(
                    hote, boite.centerX(), boite.centerY(),
                    com.example.kreyolkeyboard.table.Gerbe.couleursJuste(couleurNeutre)
                )
            }
        }

        /** L'étiquette « mot · sens » surgit au-dessus du mot, dans sa couleur, et monte en s'effaçant. */
        private fun etiquette(index: Int) {
            val mot = session?.grid?.words?.getOrNull(index) ?: return
            val hote = activity?.findViewById<ViewGroup>(android.R.id.content) ?: return
            conteneurGrille.post {
                if (!isAdded) return@post
                val boite = boiteDuMot(mot) ?: return@post
                val encre = encreDuRang(memoire.rangs[index] ?: 0)
                val texte = SpannableStringBuilder(mot.canonical).apply {
                    setSpan(StyleSpan(Typeface.BOLD), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    val debut = length
                    append(" · ").append(mot.clue)
                    setSpan(ForegroundColorSpan(Color.parseColor(TableDeJeu.ENCRE)), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                val d = resources.displayMetrics.density
                com.example.kreyolkeyboard.table.Gerbe.etiquette(hote, boite.centerX(), boite.top - 18 * d, texte, encre, encre)
            }
        }

        /**
         * La grille bouclée : trois secousses et aucun son, parce que la
         * pochette qui s'ouvre juste après a les siens (voir
         * [Sensations.Geste.GRILLE_FINIE]).
         */
        private fun finDeGrille() {
            val v = rootView ?: return
            for (t in listOf(0L, 85L, 170L)) {
                Sensations.jouer(v, Sensations.Geste.GRILLE_FINIE, delai = t)
            }
        }

        /**
         * La carte de récompense : fond plein de la couleur donnée, texte
         * blanc, et une entrée en scène (fondu + léger rebond) pour qu'on la
         * voie apparaître. `annoncer` reste pour les messages neutres, sur
         * fond blanc et sans animation.
         */
        private fun annoncerCarte(texte: String, couleurFond: Int) {
            tvRetour.animate().cancel()
            tvRetour.text = texte
            tvRetour.setTextColor(Color.WHITE)
            (tvRetour.background as? GradientDrawable)?.setColor(couleurFond)
            tvRetour.visibility = View.VISIBLE
            if (animationsReduites()) {
                tvRetour.alpha = 1f
                tvRetour.translationY = 0f
                tvRetour.scaleX = 1f
                tvRetour.scaleY = 1f
                return
            }
            tvRetour.alpha = 0f
            tvRetour.translationY = 14f
            tvRetour.scaleX = 0.96f
            tvRetour.scaleY = 0.96f
            tvRetour.animate()
                .alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
                .setInterpolator(OvershootInterpolator(1.7f))
                .setDuration(300)
                .start()
        }

        private fun annoncerA11y(texte: String) {
            rootView?.announceForAccessibility(texte)
        }

        /** Vrai si l'utilisateur a coupé les animations système. */
        private fun animationsReduites(): Boolean = try {
            Settings.Global.getFloat(
                requireContext().contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (e: Exception) {
            false
        }

        /** Un petit rebond d'échelle, pour attirer l'œil sur un compteur qui bouge. */
        private fun pop(v: View) {
            v.animate().cancel()
            v.scaleX = 1f
            v.scaleY = 1f
            v.animate().scaleX(1.14f).scaleY(1.14f).setDuration(110)
                .withEndAction {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(170)
                        .setInterpolator(OvershootInterpolator(3f)).start()
                }.start()
        }

        /**
         * L'entrée d'une ligne fraîchement gagnée dans « Ce que vous avez
         * gagné » : elle glisse depuis la gauche et un fond vert s'éteint sur
         * elle, le temps qu'on la repère.
         */
        private fun animerEntreeLigne(v: TextView) {
            v.alpha = 0f
            v.translationX = -24f
            v.animate().alpha(1f).translationX(0f).setDuration(300)
                .setInterpolator(OvershootInterpolator(1.4f)).start()

            val surligne = Color.parseColor("#B2DFDB")
            val fond = GradientDrawable().apply {
                cornerRadius = 8f * resources.displayMetrics.density
                setColor(surligne)
            }
            v.background = fond
            v.setPadding(10, 6, 10, 6)
            ValueAnimator.ofArgb(surligne, Color.TRANSPARENT).apply {
                duration = 1100
                startDelay = 220
                addUpdateListener { fond.setColor(it.animatedValue as Int) }
                addListener(object : android.animation.AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: android.animation.Animator) {
                        v.background = null
                        v.setPadding(0, 0, 0, 0)
                    }
                })
                start()
            }
        }

        private fun annoncer(texte: String, couleur: Int) {
            tvRetour.animate().cancel()
            tvRetour.alpha = 1f
            tvRetour.translationY = 0f
            tvRetour.scaleX = 1f
            tvRetour.scaleY = 1f
            (tvRetour.background as? GradientDrawable)?.setColor(Color.WHITE)
            tvRetour.text = texte
            tvRetour.setTextColor(couleur)
            tvRetour.visibility = View.VISIBLE
        }

        private fun montrerLaSolution() {
            val partie = session ?: return
            partie.reveler()
            jaugeRare.nouvelle()
            resolus.addAll(partie.grid.words.indices)
            rafraichir()
            annoncer(
                getString(R.string.sa_solution_affichee_cette_grille_ne),
                Color.parseColor(TableDeJeu.ENCRE_ATTENUEE)
            )
        }

        /** Repeint la grille, les pastilles et le compteur. */
        private fun rafraichir() {
            val partie = session ?: return
            val grille = partie.grid

            fun casesDe(emplacement: Int): List<Int> {
                val mot = grille.words[emplacement]
                return (0 until mot.length).map {
                    mot.rowAt(it) * grille.width + mot.colAt(it)
                }
            }

            val gagnees = grille.words.indices
                .filter { partie.verrouille(it) }.flatMap { casesDe(it) }.toSet()
            // Le rang d'une case gagnée : celui du premier mot gagné qui la porte.
            fun rangDe(r: Int, c: Int): Int? =
                grille.motsSur(r, c).filter { partie.verrouille(it) }.mapNotNull { memoire.rangs[it] }.minOrNull()
            val fautives = grille.words.indices
                .filter { partie.fautif(it) }.flatMap { casesDe(it) }.toSet()
            // Les emplacements où le mot choisi pourrait aller. C'est ce qui
            // rend le geste « toucher un mot puis une case » lisible : sans
            // cela, le joueur vise à l'aveugle et le refus lui paraît
            // arbitraire.
            val possibles = if (partie.motChoisi >= 0)
                partie.emplacementsPossibles(partie.motChoisi)
                    .flatMap { casesDe(it) }.toSet()
            else emptySet()

            for (r in 0 until grille.height) {
                for (c in 0 until grille.width) {
                    val cle = r * grille.width + c
                    val fond = fondsCase[cle] ?: continue
                    val vue = lettresCase[cle] ?: continue

                    val lettre = partie.lettreAt(r, c)
                    vue.text = lettre?.toString() ?: ""

                    val rang = if (cle in gagnees) rangDe(r, c) else null
                    fond.setColor(
                        when {
                            cle in fautives -> fondFaux
                            cle in gagnees -> rang?.let { fondDuRang(it) } ?: fondJuste
                            cle in viseeCases -> fondVise
                            cle in possibles -> fondPossible
                            lettre != null -> fondPose
                            else -> fondCase
                        }
                    )
                    vue.setTextColor(
                        when {
                            cle in fautives -> Color.parseColor(TableDeJeu.ENCRE_ATTENUEE)
                            rang != null -> encreDuRang(rang)
                            else -> Color.parseColor(TableDeJeu.ENCRE)
                        }
                    )
                }
            }

            chipsParMot.forEach { (index, chip) ->
                val pose = partie.estPose(index)
                val choisi = index == partie.motChoisi
                // Un mot gagné se distingue d'un mot seulement posé : le
                // premier est acquis et ne bougera plus, le second peut
                // encore être repris. Les deux étaient gris, donc rien ne
                // disait lesquels étaient encore en jeu.
                val ou = partie.grid.words.indices.firstOrNull {
                    partie.motDe(it) == index && partie.verrouille(it)
                }
                val gagne = ou != null
                peindreChip(chip, when {
                    gagne -> Etat.GAGNE
                    pose -> Etat.POSE
                    choisi -> Etat.CHOISI
                    else -> Etat.LIBRE
                }, ou?.let { memoire.rangs[it] })
                chip.paintFlags = if (pose) {
                    chip.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                } else {
                    chip.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                }
            }

            tvProgres.text = getString(R.string.sa_mots, partie.motsJustes(), grille.words.size)
            barreMots.max = grille.words.size.coerceAtLeast(1)
            barreMots.progress = partie.motsJustes()
            rafraichirGagnes(partie)
        }

        /**
         * Reconstruit la liste des sens gagnés.
         *
         * L'ordre est celui des verrouillages, que [resolus] conserve puisque
         * `mutableSetOf` est un LinkedHashSet : l'ordre d'obtention raconte la
         * partie, là où l'ordre de la grille ne dit rien. C'est aussi pourquoi
         * l'ordre vit ici et non dans la partie, dont l'ensemble des gagnés est
         * un HashSet.
         *
         * La liste ne perd jamais une ligne : un mot gagné ne se retire plus
         * (voir `ChasseCroiseSession.retirer`), donc ce qui est versé est
         * acquis. Elle est tout de même reconstruite à chaque rafraîchissement
         * plutôt que tenue par ajouts, pour que l'affichage n'ait qu'une seule
         * source de vérité.
         */
        private fun rafraichirGagnes(partie: ChasseCroiseSession) {
            val ctx = context ?: return
            conteneurGagnes.removeAllViews()

            val n = resolus.size
            // INVISIBLE et non GONE : la place du titre reste réservée.
            titreGagnes.visibility = if (n == 0) View.INVISIBLE else View.VISIBLE
            // Le compteur vit dans le titre : c'est là que l'œil va quand la
            // liste grandit, et il n'ajoute aucune vue à la mise en page.
            titreGagnes.text = getString(R.string.sa_ce_que_vous_avez_gagne, n)

            var duNeuf = false
            resolus.forEach { index ->
                val mot = partie.grid.words[index]
                val nouveau = index !in gagnesAffiches
                if (nouveau) {
                    gagnesAffiches.add(index)
                    duNeuf = true
                }
                // « ✨ » signale une carte que le carnet n'avait jamais vue,
                // toutes parties confondues. Sans ce repère, la vingtième
                // rencontre de « Haus » se lit comme la première.
                val marque = if (index in cartesNeuves) "✨ " else ""
                val ligne = SpannableString("$marque${mot.canonical} : ${mot.clue}")
                ligne.setSpan(
                    StyleSpan(Typeface.BOLD), marque.length,
                    marque.length + mot.canonical.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                ligne.setSpan(
                    ForegroundColorSpan(memoire.rangs[index]?.let { encreDuRang(it) } ?: couleurNeutre), marque.length,
                    marque.length + mot.canonical.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                val tv = TextView(ctx).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = 7 }
                    text = ligne
                    textSize = 14f
                    setLineSpacing(0f, 1.15f)
                    setTextColor(Color.parseColor(TableDeJeu.ENCRE))
                }
                conteneurGagnes.addView(tv)
                if (nouveau && !animationsReduites()) animerEntreeLigne(tv)
            }
            if (duNeuf && !animationsReduites()) pop(titreGagnes)
        }

        override fun onDestroyView() {
            super.onDestroyView()
            Fanfare.retirer(pastilleBonus)
            pastilleBonus = null
            enleverPochette()
            fondsCase.clear()
            lettresCase.clear()
            chipsParMot.clear()
            // La partie, elle, reste : voir [Partie].
            rootView = null
        }
    }

    class DictionaryFragment : Fragment() {

        private var rootView: ScrollView? = null
        private lateinit var champRecherche: EditText

        /**
         * Le panneau de droite où s'ouvre la fiche, sur tablette en paysage
         * seulement ; ailleurs elle reste une fenêtre ancrée en bas.
         *
         * Côte à côte, on parcourt les résultats sans ouvrir et fermer une
         * fenêtre à chaque mot : c'est ce que le grand écran apporte à un
         * dictionnaire.
         */
        private var panneauFiche: FrameLayout? = null

        /** La fiche ouverte dans le panneau, pour la retrouver après une rotation. */
        class FicheOuverte : androidx.lifecycle.ViewModel() {
            var resultat: TranslationDictionary.Resultat? = null
        }

        private val ficheOuverte by lazy {
            androidx.lifecycle.ViewModelProvider(this)[FicheOuverte::class.java]
        }
        private lateinit var conteneurResultats: LinearLayout

        /** L'écran d'arrivée, montré tant que le champ est vide (74.5.0). */
        private lateinit var accueilWierderbuch: LinearLayout

        /** L'écran d'arrivée est en train de se préparer sur un fil de fond. */
        private var accueilEnPreparation = false
        private lateinit var tvEtat: TextView

        // La recherche parcourt 20 000 entrées : à la vitesse de frappe, c'est
        // une dizaine de parcours par mot tapé. On attend 200 ms de silence
        // avant de chercher, ce qui ramène cela à un seul.
        private val delaiRecherche = Handler(Looper.getMainLooper())
        private var rechercheEnAttente: Runnable? = null

        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity

            val racine = ScrollView(activity).apply {
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
                isFillViewport = true
            }

            val colonne = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(24, 24, 24, 24)
            }

            colonne.addView(TextView(activity).apply {
                text = getString(R.string.wb_titre)
                textSize = 24f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                setPadding(0, 0, 0, enDp(2))
            })

            // Les gloses (2,7 Mo), les exemples (2,6 Mo) et les articles partent
            // sur un fil de fond. Les gloses se chargeaient ici, sur le fil
            // principal, pour que la première recherche n'attende pas ; mais
            // l'onglet est construit à côté de l'accueil par le ViewPager, et
            // sur l'émulateur, juste après une installation, l'analyse a passé
            // les cinq secondes : Android proposait de fermer l'appli
            // (2026-10-10). Une recherche lancée avant la fin attend sur le
            // verrou de `charger`, c'est-à-dire seulement le temps qui reste,
            // et la requête vide de l'ouverture n'y touche pas. Le contexte de
            // l'application, jamais le fragment : le fil survit à l'onglet.
            val applicatif = activity.applicatifDansLaLangue()
            Thread {
                TranslationDictionary.charger(applicatif)
                TranslationDictionary.chargerExemples(applicatif)
                TranslationDictionary.chargerArticles(applicatif)
                // La nature de chaque résultat (« Nom féminin ») : 542 Ko lus
                // au premier résultat affiché seraient un arrêt visible.
                TranslationDictionary.chargerCategories(applicatif)
            }.start()

            colonne.addView(TextView(activity).apply {
                text = getString(R.string.wb_sous_titre)
                textSize = 14f
                setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                setLineSpacing(0f, 1.2f)
                setPadding(0, 0, 0, enDp(14))
            })

            champRecherche = EditText(activity).apply {
                // Un identifiant fixe : Android garde ainsi la requête à la
                // rotation, et la recherche repart d'elle-même.
                id = R.id.recherche_wierderbuch
                hint = getString(R.string.sa_haus_maison_kaz_chat)
                textSize = 18f
                // Couleurs explicites : sur fond blanc imposé, la couleur de
                // texte héritée du thème est elle-même claire, et le champ
                // paraissait vide alors qu'il contenait la requête.
                setTextColor(Color.parseColor("#1C1C1C"))
                setHintTextColor(Color.parseColor("#BBBBBB"))
                setSingleLine(true)
                imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
                setPadding(enDp(16), enDp(14), enDp(16), enDp(14))
                background = Matiere.creux(activity, 14f)
                compoundDrawablePadding = enDp(10)
                setCompoundDrawablesRelativeWithIntrinsicBounds(
                    R.drawable.ic_recherche, 0, 0, 0
                )
                compoundDrawableTintList = android.content.res.ColorStateList.valueOf(
                    Matiere.couleur(Matiere.ENCRE_ATTENUEE)
                )
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                addTextChangedListener(object : android.text.TextWatcher {
                    override fun afterTextChanged(s: android.text.Editable?) {
                        rechercheEnAttente?.let { delaiRecherche.removeCallbacks(it) }
                        val requete = s?.toString() ?: ""
                        val tache = Runnable { if (isAdded) afficherResultats(requete) }
                        rechercheEnAttente = tache
                        delaiRecherche.postDelayed(tache, 200)
                    }

                    override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                    override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                })
            }
            colonne.addView(champRecherche)

            // L'écran d'arrivée : ce qu'on voit tant qu'on n'a rien tapé.
            // Un dictionnaire ouvert sur un champ vide ne dit pas ce qu'il
            // sait ; celui-ci montre le mot du jour et deux portes d'entrée.
            accueilWierderbuch = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = enDp(16) }
            }
            colonne.addView(accueilWierderbuch)

            tvEtat = TextView(activity).apply {
                textSize = 15f
                setTextColor(Color.parseColor("#999999"))
                setPadding(4, 20, 4, 8)
                setLineSpacing(0f, 1.25f)
            }
            colonne.addView(tvEtat)

            conteneurResultats = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Color.WHITE)
                setPadding(0, 0, 0, 0)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
            colonne.addView(conteneurResultats)

            // La source est en CC0 : la citation n'est pas due, elle est rendue.
            // C'est aussi ce qui dit à l'utilisateur d'où sort la traduction
            // qu'il lit, et donc jusqu'où il peut lui faire confiance.
            colonne.addView(TextView(activity).apply {
                text = getString(R.string.sa_traductions_et_exemples_issus_du)
                textSize = 12f
                setTextColor(Color.parseColor("#AAAAAA"))
                setLineSpacing(0f, 1.2f)
                setPadding(4, 28, 4, 8)
            })

            racine.addView(colonne)
            rootView = racine

            afficherResultats("")
            if (!DeuxColonnes.actives(activity)) {
                panneauFiche = null
                return racine
            }

            // Tablette en paysage : la liste à gauche, la fiche à droite.
            val panneau = FrameLayout(activity).apply {
                setBackgroundColor(Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
                )
            }
            panneauFiche = panneau
            val choisie = ficheOuverte.resultat
            if (choisie != null) montrerDansLePanneau(activity, choisie) else inviterAuChoix(activity)

            return LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                setBackgroundColor(Color.parseColor("#F5F5F5"))
                addView(racine, LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
                ))
                addView(panneau)
            }
        }

        /** Le panneau vide : il dit à quoi il sert plutôt que de rester blanc. */
        private fun inviterAuChoix(activity: SettingsActivity) {
            val panneau = panneauFiche ?: return
            panneau.removeAllViews()
            panneau.addView(TextView(activity).apply {
                text = getString(R.string.wb_choisir_un_mot)
                textSize = 16f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor("#999999"))
                setLineSpacing(0f, 1.25f)
                setPadding(48, 48, 48, 48)
            }, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ))
        }

        private fun montrerDansLePanneau(
            activity: SettingsActivity,
            resultat: TranslationDictionary.Resultat
        ) {
            val panneau = panneauFiche ?: return
            ficheOuverte.resultat = resultat
            panneau.removeAllViews()
            panneau.addView(contenuFiche(activity, resultat, null))
        }

        override fun onResume() {
            super.onResume()
            // Un mot demandé depuis l'accueil (le mot du jour) : le champ le
            // reçoit, la recherche part comme si on l'avait tapé.
            val activite = activity as? SettingsActivity ?: return
            activite.rechercheDemandee?.let { mot ->
                activite.rechercheDemandee = null
                champRecherche.setText(mot)
                champRecherche.setSelection(mot.length)
            }
        }

        /**
         * Affiche les résultats d'une requête, ou l'invite quand elle est vide.
         *
         * Le cas « rien trouvé » mérite une explication plutôt qu'un vide :
         * près de la moitié des formes du dictionnaire de saisie n'ont pas de
         * traduction, et ce sont massivement des noms propres. Sans ce message,
         * l'utilisateur qui cherche « Bettel » croit l'application cassée.
         */
        private fun afficherResultats(requete: String) {
            val activity = activity as? SettingsActivity ?: return
            conteneurResultats.removeAllViews()

            // Rien de tapé : l'écran d'arrivée prend la place de la liste.
            accueilWierderbuch.visibility =
                if (requete.isBlank()) View.VISIBLE else View.GONE
            if (requete.isBlank()) {
                conteneurResultats.removeAllViews()
                tvEtat.text = ""
                tvEtat.setOnClickListener(null)
                tvEtat.setTextColor(Color.parseColor("#999999"))
                construireAccueil(activity)
                return
            }

            var nettoyee = TranslationDictionary.nettoyerRequete(requete)

            // Le LOD n'a aucune entrée en chiffres : « 11 » ne trouvait rien.
            // Jusqu'à 100, le nombre devient sa forme vérifiée du Zuelwuert et
            // la recherche part sur elle. Au-delà, aucune source n'atteste
            // « 1989 » en lettres, et le LOD écrit lui-même ses années en
            // chiffres : on le dit plutôt que d'inventer une orthographe.
            var annonce: String? = null
            if (nettoyee.isNotEmpty() && nettoyee.all { it in '0'..'9' }) {
                val nombre = nettoyee.trimStart('0').ifEmpty { "0" }
                val enLettres = nombre.toIntOrNull()?.let { ZuelenSpeller.enLettres(it) } ?: ""
                if (enLettres.isEmpty()) {
                    tvEtat.text = getString(R.string.wb_nombre_en_chiffres)
                    return
                }
                annonce = getString(R.string.wb_nombre_secrit, nombre, enLettres)
                nettoyee = enLettres
            }

            if (nettoyee.length < 2) {
                tvEtat.text = getString(R.string.sa_entrez_au_moins_deux_lettres)
                return
            }

            val resultats = TranslationDictionary.rechercher(activity, nettoyee)
            if (resultats.isEmpty()) {
                tvEtat.text = annonce ?: getString(R.string.sa_aucun_resultat_pour_les_noms, nettoyee)
                return
            }

            tvEtat.text = annonce
                ?: resources.getQuantityString(R.plurals.resultats, resultats.size, resultats.size)

            resultats.forEachIndexed { rang, resultat ->
                conteneurResultats.addView(ligneResultat(activity, resultat, rang))
            }
        }

        /**
         * L'écran d'arrivée du dictionnaire.
         *
         * Il ne montre que ce que les données portent vraiment : le sens, la
         * nature et l'exemple du LOD. Ni prononciation, ni niveau, ni
         * enregistrement : nous ne les avons pas, et un dictionnaire qui
         * invente ces lignes-là ne vaut plus rien.
         */
        private fun construireAccueil(activity: SettingsActivity) {
            if (accueilWierderbuch.childCount > 0 || accueilEnPreparation) return
            accueilEnPreparation = true
            val ctx = activity.applicatifDansLaLangue()
            // Ce qui ne demande rien aux données paraît tout de suite : sur un
            // premier lancement, les gloses mettent une minute à s'analyser et
            // l'onglet restait vide tout ce temps.
            garnirAccueil(activity, null, null, null, 0)
            // Les gloses (2,7 Mo) sont encore en train de s'analyser quand le
            // ViewPager construit cet onglet à côté de l'accueil : chercher
            // une fiche ici, sur le fil principal, attend le verrou de
            // `charger` et Android propose de fermer l'appli. Tout ce qui lit
            // les données se fait donc à côté, et seules les vues reviennent.
            Thread {
                // L'accueil tire le mot sur son propre fil : à l'ouverture,
                // les deux onglets se construisent ensemble et le nôtre
                // arrive souvent le premier. On le tire donc aussi, plutôt
                // que de montrer une carte au hasard de la course.
                val forme = (
                    activity.motDuJourForme
                        ?: activity.formeAffichee(activity.getWordOfTheDay().first)
                            .also { activity.motDuJourForme = it }
                    ).takeIf { MotDuJour.estOuverte(ctx) }
                val duJour = forme?.let { TranslationDictionary.fiche(ctx, it) }
                val nature = duJour?.let { TranslationDictionary.categorie(ctx, it.mot) }
                val exemple = duJour?.let {
                    TranslationDictionary.exemplesTraduits(ctx, it).firstOrNull()
                }
                val cartes = com.example.kreyolkeyboard.carnet.Carnet.cartes(ctx).size
                activity.runOnUiThread {
                    if (!isAdded) return@runOnUiThread
                    // La carte du mot du jour passe en tête, la porte des
                    // cartes à la fin : les deux ont dû attendre le disque.
                    if (duJour != null) {
                        accueilWierderbuch.addView(
                            carteMotDuJour(activity, duJour, nature, exemple), 0
                        )
                    }
                    // Avant le conseil, qui ferme l'écran.
                    if (cartes > 0) accueilWierderbuch.addView(
                        porteDesCartes(activity, cartes),
                        maxOf(0, accueilWierderbuch.childCount - 1)
                    )
                }
            }.start()
        }

        private fun garnirAccueil(
            activity: SettingsActivity,
            duJour: TranslationDictionary.Resultat?,
            nature: Int?,
            exemple: TranslationDictionary.Exemple?,
            cartes: Int
        ) {
            val ctx = activity

            accueilWierderbuch.addView(Matiere.surtitre(ctx, getString(R.string.wb_par_ou_commencer)).apply {
                (layoutParams as? LinearLayout.LayoutParams)?.topMargin = enDp(20)
            })

            accueilWierderbuch.addView(porte(
                activity,
                getString(R.string.wb_porte_courants),
                getString(R.string.wb_porte_courants_detail)
            ) {
                val mots = activity.formesEnTete.take(300)
                    .map { TranslationDictionary.fiche(ctx, it) }
                    .filter { it.glose.isNotBlank() }
                    .take(40)
                afficherListe(activity, getString(R.string.wb_porte_courants), mots)
            })

            accueilWierderbuch.addView(TextView(ctx).apply {
                text = getString(R.string.sa_tapez_un_mot_luxembourgeois_ou)
                textSize = 13f
                setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                setLineSpacing(0f, 1.2f)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = enDp(14) }
            })
        }

        /** La porte des mots gagnés dans les jeux, quand il y en a. */
        private fun porteDesCartes(activity: SettingsActivity, cartes: Int): View {
            val ctx = activity.applicatifDansLaLangue()
            return porte(
                activity,
                getString(R.string.wb_porte_cartes),
                resources.getQuantityString(R.plurals.cartes, cartes, cartes)
            ) {
                val mots = com.example.kreyolkeyboard.carnet.Carnet.cartes(ctx)
                    .sortedByDescending { it.premiereFois }.take(40)
                    .map { TranslationDictionary.fiche(ctx, it.forme) }
                afficherListe(activity, getString(R.string.wb_porte_cartes), mots)
            }
        }

        /** Une porte d'entrée : un titre, une ligne de détail, un chevron. */
        private fun porte(
            activity: SettingsActivity,
            titre: String,
            detail: String,
            action: () -> Unit
        ): View = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = Matiere.papier(activity, 14f)
            setPadding(enDp(16), enDp(14), enDp(16), enDp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = enDp(10) }
            isClickable = true
            setOnClickListener { action() }
            addView(LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
                addView(TextView(activity).apply {
                    text = titre
                    textSize = 16f
                    setTextColor(Matiere.couleur(Matiere.ENCRE))
                })
                addView(TextView(activity).apply {
                    text = detail
                    textSize = 14f
                    setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                })
            })
            addView(TextView(activity).apply {
                text = "›"
                textSize = 20f
                setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
            })
        }

        /** Une liste toute faite, à la place des résultats d'une recherche. */
        private fun afficherListe(
            activity: SettingsActivity,
            titre: String,
            resultats: List<TranslationDictionary.Resultat>
        ) {
            accueilWierderbuch.visibility = View.GONE
            conteneurResultats.removeAllViews()
            // Le titre de la liste ramène à l'écran d'arrivée : le champ est
            // vide, rien d'autre ne l'y ramènerait.
            tvEtat.text = "\u2039  " + titre
            tvEtat.setTextColor(Matiere.couleur(Matiere.ENCRE))
            tvEtat.setOnClickListener {
                tvEtat.setOnClickListener(null)
                tvEtat.setTextColor(Color.parseColor("#999999"))
                afficherResultats("")
            }
            resultats.forEachIndexed { rang, resultat ->
                conteneurResultats.addView(ligneResultat(activity, resultat, rang))
            }
            rootView?.post { rootView?.fullScroll(View.FOCUS_UP) }
        }

        /**
         * Le mot du jour, en grand, une fois sa pochette ouverte sur Haut.
         *
         * Avant qu'elle le soit, rien ici : le mot se découvre à l'accueil, et
         * le dictionnaire n'a pas à vendre la mèche.
         */
        private fun carteMotDuJour(
            activity: SettingsActivity,
            resultat: TranslationDictionary.Resultat,
            nature: Int?,
            exemple: TranslationDictionary.Exemple?
        ): View {
            val bleu = Color.parseColor("#003876")
            val pale = Color.parseColor("#C8DCF0")
            return LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                background = GradientDrawable().apply {
                    cornerRadius = enDp(16).toFloat()
                    setColor(bleu)
                }
                setPadding(enDp(18), enDp(16), enDp(18), enDp(16))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                isClickable = true
                setOnClickListener { ouvrirFiche(activity, resultat) }

                addView(TextView(activity).apply {
                    text = getString(R.string.sa_mot_du_jour)
                    textSize = 12f
                    letterSpacing = 0.1f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(pale)
                })
                addView(TextView(activity).apply {
                    text = resultat.mot
                    textSize = 30f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.WHITE)
                    setPadding(0, enDp(6), 0, 0)
                })
                if (resultat.glose.isNotBlank()) addView(TextView(activity).apply {
                    text = resultat.glose
                    textSize = 18f
                    setTextColor(pale)
                    setLineSpacing(0f, 1.15f)
                })
                nature?.let { code ->
                    addView(TextView(activity).apply {
                        text = getString(code)
                        textSize = 14f
                        setTextColor(pale)
                        setPadding(0, enDp(2), 0, 0)
                    })
                }
                exemple?.let { ex ->
                    addView(TextView(activity).apply {
                        text = TranslationDictionary.enGras(
                            ex.phrase, ex.phrase, ex.vedettes, resultat.formes + resultat.mot
                        )
                        textSize = 16f
                        setTextColor(Color.WHITE)
                        setLineSpacing(0f, 1.2f)
                        setPadding(0, enDp(14), 0, 0)
                    })
                    ex.traduction?.takeIf { it.isNotBlank() }?.let { fr ->
                        addView(TextView(activity).apply {
                            text = fr
                            textSize = 14f
                            setTextColor(pale)
                            setLineSpacing(0f, 1.2f)
                        })
                    }
                }
                addView(TextView(activity).apply {
                    text = getString(R.string.wb_ouvrir_la_fiche)
                    textSize = 16f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.WHITE)
                    setPadding(0, enDp(16), 0, 0)
                })
            }
        }

        private fun ligneResultat(
            activity: SettingsActivity,
            resultat: TranslationDictionary.Resultat,
            rang: Int
        ): View = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(20, 16, 20, 16)
            // Une ligne sur deux légèrement teintée : la liste peut compter
            // quarante entrées, et rien d'autre ne sépare une glose du mot
            // suivant.
            setBackgroundColor(
                if (rang % 2 == 0) Color.WHITE else Color.parseColor("#FAFAFA")
            )
            isClickable = true
            setOnClickListener { ouvrirFiche(activity, resultat) }
            // L'appui long garde la copie à un seul geste : c'est l'action
            // courante, et la faire passer par la fiche coûterait deux taps à
            // qui veut seulement coller un mot ailleurs.
            setOnLongClickListener { copierMot(activity, resultat.mot); true }

            addView(LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
                // La nature à droite du mot, sur sa ligne : sous la glose, elle
                // aurait ajouté une troisième ligne à chacun des quarante
                // résultats. Le libellé entier plutôt qu'une abréviation
                // (« n. » se lit nom ou neutre), sauf pour les trois genres
                // composés, qui ne tiendraient pas. Quand même ainsi il ne
                // tient pas (« Fussballseuropameeschterschaft » ne lui laissait
                // que « N… » sur le A21s), il s'efface tout entier : un libellé
                // coupé n'apprend rien, et la fiche le donne.
                addView(LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    isBaselineAligned = true
                    addView(TextView(activity).apply {
                        text = resultat.mot
                        textSize = 19f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.parseColor("#1C1C1C"))
                    })
                    TranslationDictionary.categorie(activity, resultat.mot)?.let { nature ->
                        addView(TextView(activity).apply {
                            text = getString(TranslationDictionary.categorieCourte(nature))
                            textSize = 14f
                            // 5,33:1 sur le blanc, 5,19:1 sur la ligne teintée.
                            setTextColor(Color.parseColor("#6B6B6B"))
                            maxLines = 1
                            ellipsize = android.text.TextUtils.TruncateAt.END
                            setPadding(enDp(10), 0, 0, 0)
                            layoutParams = LinearLayout.LayoutParams(
                                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                            )
                            // INVISIBLE et non GONE : la ligne garde sa mise
                            // en page, rien ne se recalcule en boucle.
                            addOnLayoutChangeListener { vue, _, _, _, _, _, _, _, _ ->
                                val coupe = (vue as TextView).layout
                                    ?.let { it.lineCount > 0 && it.getEllipsisCount(0) > 0 } == true
                                vue.visibility = if (coupe) View.INVISIBLE else View.VISIBLE
                            }
                        })
                    }
                })
                addView(TextView(activity).apply {
                    text = resultat.glose
                    textSize = 16f
                    setTextColor(Color.parseColor("#555555"))
                    setPadding(0, 4, 0, 0)
                })
            })

            // Le chevron de [createReferenceLink] plutôt qu'une puce d'action :
            // c'est déjà, ailleurs dans l'application, ce qui annonce qu'une
            // ligne ouvre quelque chose, et quarante chevrons se lisent comme
            // une colonne là où quarante puces bleues se lisaient comme du
            // bruit — en prenant la largeur des gloses à trois sens, qui sont
            // justement les plus utiles.
            addView(TextView(activity).apply {
                text = "›"
                textSize = 22f
                setTextColor(Color.parseColor("#BBBBBB"))
                setPadding(20, 0, 0, 0)
            })
        }

        /**
         * Fiche d'un mot : ses sens un par un, et les actions.
         *
         * La liste ne porte plus que du contenu. Une puce « lod.lu » par ligne
         * répétait quarante fois la même étiquette, et toute action ajoutée
         * ensuite — prononciation, favori — aurait ajouté une puce de plus.
         * Ici elles ont la place de porter un vrai libellé.
         *
         * La fiche a d'abord annoncé la provenance du mot — « mot du corpus,
         * 65 occurrences » contre « forme du LOD ». C'était une confidence de
         * pipeline : elle décrit d'où vient notre fichier, pas le mot que la
         * personne cherche, et personne n'ouvre un dictionnaire pour lire un
         * décompte d'occurrences. Retirée, avec la table de fréquences qui
         * n'existait que pour elle.
         */
        private fun ouvrirFiche(
            activity: SettingsActivity,
            resultat: TranslationDictionary.Resultat
        ) {
            if (panneauFiche != null) {
                montrerDansLePanneau(activity, resultat)
                return
            }
            // Une Dialog ordinaire ancrée en bas, et non un BottomSheetDialog :
            // Material 1.12 et 1.13 y appellent Window.setStatusBarColor et
            // setNavigationBarColor, obsolètes depuis Android 15, et la Play
            // Console le signale. Ce n'était qu'un usage sur toute l'appli. Le
            // contenu défile déjà dans un ScrollView, qui prend la hauteur de
            // l'écran s'il la dépasse : plus de position repliée à gérer.
            val dialogue = Dialog(activity)
            dialogue.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialogue.setContentView(contenuFiche(activity, resultat, dialogue))
            dialogue.window?.apply {
                setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                setGravity(Gravity.BOTTOM)
                setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            }
            dialogue.show()
        }

        private fun contenuFiche(
            activity: SettingsActivity,
            resultat: TranslationDictionary.Resultat,
            /** Null quand la fiche est dans le panneau : rien à fermer. */
            dialogue: Dialog?
        ): View {
            val colonne = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Color.WHITE)
                // À droite, de quoi loger la croix sans que le mot passe
                // dessous.
                setPadding(40, 36, if (dialogue != null) enDp(60) else 40, 44)
            }

            colonne.addView(TextView(activity).apply {
                text = resultat.mot
                textSize = 30f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#1C1C1C"))
            })

            // La nature du mot, sous lui et avant son sens : le genre d'un nom
            // ne se devine pas, et c'est lui qui donne l'article (dat Haus).
            // Une seule pastille neutre pour toutes les natures, sans couleur
            // par genre : toutes les teintes libres de l'appli portent déjà un
            // sens (langue, carnet, jeux, rareté), et c'est le texte qui
            // informe. Le libellé entier ici, la fiche a la place.
            TranslationDictionary.categorie(activity, resultat.mot)?.let { nature ->
                colonne.addView(TextView(activity).apply {
                    text = getString(nature)
                    textSize = 14f
                    setTypeface(null, Typeface.BOLD)
                    // 8,35:1.
                    setTextColor(Color.parseColor("#37474F"))
                    setPadding(enDp(12), enDp(4), enDp(12), enDp(4))
                    background = GradientDrawable().apply {
                        cornerRadius = enDp(12).toFloat()
                        setColor(Color.parseColor("#ECEFF1"))
                    }
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = enDp(6) }
                })
            }

            // 🔊 viendra ici, sous la nature, une fois l'article du LOD lu.
            val indexEcouter = colonne.childCount
            colonne.addView(titreSection(activity, getString(R.string.sa_en_francais), 30))

            // Le générateur assemble les acceptions avec « , » ; rien ne lui
            // interdit d'en produire une qui contienne elle-même une virgule.
            // Découper là est donc une heuristique : au pire une acception
            // s'affiche sur deux lignes, jamais aucune n'est perdue.
            resultat.glose.split(", ").filter { it.isNotBlank() }.forEach { sens ->
                colonne.addView(TextView(activity).apply {
                    text = "•  $sens"
                    textSize = 17f
                    setTextColor(Color.parseColor("#333333"))
                    setPadding(0, 0, 0, 8)
                    setLineSpacing(0f, 1.15f)
                })
            }

            // Le reste de la fiche est celui du carnet ([FicheComplete]),
            // moins ce qui parle de la carte : tout ce qui dit le mot vaut
            // pour n'importe quel mot du dictionnaire. Lu sur un fil de fond
            // (l'identité, les tables, les sons), puis posé dans [suite] ; le
            // sens, déjà connu, s'affiche tout de suite au-dessus.
            //
            // L'ordre est celui d'un dictionnaire, pas celui d'une fiche de
            // carte : on vient chercher ce que le mot veut dire, donc le sens,
            // puis les phrases qui l'illustrent, puis la grammaire.
            //
            // Les phrases du LOD gardent leur rendu d'ici : le mot cherché en
            // gras comme le LOD le balise, et le mot français en gras dans la
            // traduction quand elle l'emploie ([glosEnGras]). Un mot sur cinq
            // n'a pas de phrase : la section disparaît plutôt que de poser un
            // titre sur du vide.
            val suite = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
            val attente = ProgressBar(activity).apply { isIndeterminate = true }
            suite.addView(attente, LinearLayout.LayoutParams(enDp(32), enDp(32)).apply {
                gravity = Gravity.CENTER_HORIZONTAL; topMargin = enDp(20)
            })
            colonne.addView(suite, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ))
            val style = com.example.kreyolkeyboard.carnet.FicheComplete.Style(
                accent = BLEU_FICHE,
                fondExemple = Color.parseColor("#F6F7F8"),
                texteExemple = { e -> texteExemple(e, resultat) },
                // Les gris bleutés du Wierderbuch, pas le beige du papier du carnet.
                bordureTableau = Color.parseColor("#DDE3E8"),
                filetTableau = Color.parseColor("#EEF1F4"),
                bordurePuce = Color.parseColor("#DDE3E8"),
                natureDansIdentite = false
            ) { libelle ->
                // Les titres d'ici sont en capitales ; certains libellés
                // partagés avec le carnet (« Identité du mot ») ne le sont pas.
                suite.addView(titreSection(activity, libelle.uppercase(resources.configuration.locales[0]), 26))
            }
            val principal = Handler(Looper.getMainLooper())
            Thread {
                val donnees = runCatching {
                    com.example.kreyolkeyboard.carnet.FicheComplete.lireMot(
                        activity, resultat.mot,
                        rang = com.example.kreyolkeyboard.carnet.Carnet.rang(activity, resultat.mot),
                        estNombre = false, fiche = resultat
                    )
                }.getOrNull()
                principal.post {
                    if (!isAdded) return@post
                    suite.removeView(attente)
                    if (donnees != null) remplirSuite(activity, colonne, suite, indexEcouter, donnees, style, dialogue)
                }
            }.start()

            colonne.addView(LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, 30, 0, 0)

                addView(boutonFiche(
                    activity, getString(R.string.sa_copier_le_mot),
                    Color.parseColor("#1976D2"), Color.WHITE, null
                ) {
                    copierMot(activity, resultat.mot)
                    dialogue?.dismiss()
                }.apply {
                    (layoutParams as LinearLayout.LayoutParams).bottomMargin = 20
                })

                addView(boutonFiche(
                    activity, getString(R.string.sa_voir_sur_le_dictionnaire_officiel),
                    Color.WHITE, Color.parseColor("#2C7A8C"), Color.parseColor("#B9D6DD")
                ) {
                    ouvrirLod(activity, resultat.mot)
                    dialogue?.dismiss()
                })

                // Pour qui arrive au bas d'une fiche longue : la croix est
                // restée tout en haut, et les deux boutons ci-dessus ne
                // ferment la fiche qu'en passant, comme effet de leur action.
                if (dialogue != null) addView(boutonFiche(
                    activity, getString(R.string.fermer),
                    Color.WHITE, Color.parseColor("#666666"), Color.parseColor("#DDDDDD")
                ) {
                    dialogue.dismiss()
                }.apply {
                    (layoutParams as LinearLayout.LayoutParams).topMargin = 20
                })
            })

            val defilant = ScrollView(activity).apply {
                addView(colonne)
                // Affichage bord à bord (Android 15) : la fenêtre passe sous la
                // barre de navigation, le bas de la fiche doit la contourner.
                clipToPadding = false
                androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(this) { vue, insets ->
                    val barres = insets.getInsets(
                        androidx.core.view.WindowInsetsCompat.Type.systemBars()
                    )
                    vue.setPadding(0, 0, 0, barres.bottom)
                    insets
                }
            }
            // Une fois chargée, la fiche prend tout l'écran : il ne reste plus
            // rien à toucher à côté d'elle pour la fermer, et il n'y avait que
            // le Retour du système (signalé par le propriétaire, 2026-12-14).
            // La croix est posée par dessus le défilant, dans un cadre, donc
            // elle ne part pas avec le texte qui défile. Dans le panneau des
            // tablettes, il n'y a rien à fermer.
            if (dialogue == null) return defilant
            return FrameLayout(activity).apply {
                addView(
                    defilant,
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                )
                addView(TextView(activity).apply {
                    text = "✕"
                    textSize = 18f
                    gravity = Gravity.CENTER
                    setTextColor(Color.parseColor("#555555"))
                    contentDescription = getString(R.string.fermer)
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(Color.parseColor("#EFEFEF"))
                        setStroke(2, Color.parseColor("#DDDDDD"))
                    }
                    isClickable = true
                    setOnClickListener { dialogue.dismiss() }
                    layoutParams = FrameLayout.LayoutParams(enDp(40), enDp(40)).apply {
                        gravity = Gravity.TOP or Gravity.END
                        topMargin = enDp(12)
                        marginEnd = enDp(12)
                    }
                })
            }
        }

        /**
         * La fiche une fois lue : 🔊 sous la nature, puis les blocs du mot
         * communs avec le carnet, et le pont vers lui. Les mots liés ouvrent
         * leur propre fiche.
         */
        private fun remplirSuite(
            activity: SettingsActivity,
            colonne: LinearLayout,
            suite: LinearLayout,
            indexEcouter: Int,
            donnees: com.example.kreyolkeyboard.carnet.FicheComplete.Donnees,
            style: com.example.kreyolkeyboard.carnet.FicheComplete.Style,
            dialogue: Dialog?
        ) {
            val f = com.example.kreyolkeyboard.carnet.FicheComplete
            val marquees = f.marquees(donnees)
            val prononce = f.blocEcouter(activity, colonne, donnees, style, index = indexEcouter)
            f.blocExemples(activity, suite, donnees, style, prononce)
            f.blocIdentite(activity, suite, donnees, style, marquees)
            f.blocTables(activity, suite, donnees, style, marquees)
            f.blocFormes(activity, suite, donnees, style)
            f.blocLiesEnPastilles(activity, suite, donnees, style) { mot ->
                dialogue?.dismiss()
                ouvrirFiche(activity, TranslationDictionary.fiche(activity, mot))
            }
            // Le pont vers le carnet : la carte si on l'a, sinon où la gagner.
            val auCarnet = marquees.isNotEmpty()
            if (auCarnet) {
                suite.addView(boutonFiche(
                    activity, getString(R.string.wb_voir_ma_carte),
                    Color.WHITE, BLEU_FICHE, Color.parseColor("#BBD3F0")
                ) {
                    dialogue?.dismiss()
                    val forme = if (donnees.forme in donnees.gagnees) donnees.forme
                        else marquees.first()
                    com.example.kreyolkeyboard.carnet.CarnetFragment.pourMot(forme)
                        .show(activity.supportFragmentManager, "carnet")
                }.apply {
                    (layoutParams as LinearLayout.LayoutParams).topMargin = enDp(24)
                })
            } else {
                f.blocOuTrouver(activity, suite, donnees, style, getString(R.string.fiche_ou_retrouver).uppercase())
            }
        }

        /** Une phrase d'exemple et sa traduction, au rendu du Wierderbuch. */
        private fun texteExemple(
            exemple: TranslationDictionary.Exemple,
            resultat: TranslationDictionary.Resultat
        ): CharSequence = SpannableStringBuilder(phraseIllustree(exemple, resultat)).apply {
            exemple.traduction?.let { francais ->
                append("\n")
                val debut = length
                // Le mot français en gras quand la traduction l'emploie, comme
                // le luxembourgeois l'est au-dessus : voir [glosEnGras].
                append(TranslationDictionary.glosEnGras(francais, resultat.glose))
                setSpan(RelativeSizeSpan(0.85f), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                setSpan(
                    ForegroundColorSpan(Color.parseColor("#777777")),
                    debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }

        /**
         * Intitulé d'une section de la fiche. Les trois se ressemblent au
         * pixel près ; seul l'espace au-dessus du premier diffère, la fiche
         * ouvrant sur le mot en 30sp.
         */
        private fun titreSection(
            activity: SettingsActivity,
            libelle: String,
            marge: Int
        ): TextView = TextView(activity).apply {
            text = libelle
            textSize = 11f
            letterSpacing = 0.12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#AAAAAA"))
            setPadding(0, marge, 0, 10)
        }

        /**
         * La phrase d'exemple, le mot cherché en gras. Le pourquoi du gras sur
         * toute la famille est dans [TranslationDictionary.enGras], que la
         * carte du carnet emploie aussi.
         */
        private fun phraseIllustree(
            exemple: TranslationDictionary.Exemple,
            resultat: TranslationDictionary.Resultat
        ): CharSequence = TranslationDictionary.enGras(
            exemple.phrase, exemple.phrase, exemple.vedettes, resultat.formes + resultat.mot)

        private fun boutonFiche(
            activity: SettingsActivity,
            libelle: String,
            fond: Int,
            encre: Int,
            bordure: Int?,
            action: () -> Unit
        ): TextView = TextView(activity).apply {
            text = libelle
            textSize = 15f
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setTextColor(encre)
            setPadding(20, 32, 20, 32)
            background = GradientDrawable().apply {
                cornerRadius = 14f
                setColor(fond)
                if (bordure != null) setStroke(3, bordure)
            }
            isClickable = true
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        /**
         * Copie le mot dans le presse-papiers.
         *
         * Le Toast se tait à partir d'Android 13 : le système affiche lui-même
         * une confirmation de copie, et les deux se superposaient.
         */
        private fun copierMot(activity: SettingsActivity, mot: String) {
            val presse = activity.getSystemService(Context.CLIPBOARD_SERVICE)
                    as? android.content.ClipboardManager ?: return
            presse.setPrimaryClip(ClipData.newPlainText("Wierderbuch", mot))
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                Toast.makeText(activity, getString(R.string.sa_copie, mot), Toast.LENGTH_SHORT).show()
            }
        }

        /**
         * Ouvre la fiche LOD du mot dans le navigateur.
         *
         * **Par l'identifiant d'article, jamais par la recherche.** La route
         * `/sich/<langue>/<mot>` du LOD paraissait le lien naturel — c'est
         * celui que le site fabrique lui-même — mais elle ne fonctionne pas
         * quand on y arrive de l'extérieur : le composant qui la sert émet sa
         * requête sur un bus d'événements dans son `mounted()`, et à
         * l'ouverture à froid d'un onglet neuf l'écouteur n'est pas encore là.
         * La recherche se perd, et la page propose d'ajouter le mot au
         * dictionnaire — y compris pour « Haus ». Vérifié au navigateur le
         * 2026-09-03 ; c'est un défaut de leur côté, pas du nôtre.
         *
         * `/artikel/<id>` est rendue par leur serveur et arrive directement
         * sur l'article, ce qui vaut mieux qu'une liste de résultats de toute
         * façon. Les identifiants viennent de `luxemburgish_lod_ids.json`,
         * indexé par la forme que la fiche affiche.
         *
         * Le repli sur la recherche reste là pour les mots hors table — noms
         * propres, formes que l'index du LOD ne rattache à rien. Il ne mènera
         * à rien tant que leur défaut dure, mais c'est déjà ce que donnait
         * l'ancienne adresse.
         */
        private fun ouvrirLod(activity: SettingsActivity, mot: String) {
            val article = TranslationDictionary.articleLod(activity, mot)
            val url = if (article != null) LOD_ARTICLE + Uri.encode(article)
                      else LOD_RECHERCHE + Uri.encode(mot)
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (e: Exception) {
                Log.e("DictionaryFragment", "Ouverture de lod.lu impossible", e)
                Toast.makeText(activity, getString(R.string.sa_impossible_ouvrir_lod_lu), Toast.LENGTH_SHORT).show()
            }
        }

        private fun enDp(valeur: Int): Int =
            (valeur * resources.displayMetrics.density).toInt()

        companion object {
            /** Le bleu du Wierderbuch, accent de sa fiche (boutons, 🔊, tableaux). */
            private val BLEU_FICHE = Color.parseColor("#1976D2")
            private const val LOD_ARTICLE = "https://lod.lu/artikel/"
            private const val LOD_RECHERCHE = "https://lod.lu/sich/lb/"
        }

        override fun onDestroyView() {
            super.onDestroyView()
            rechercheEnAttente?.let { delaiRecherche.removeCallbacks(it) }
            rechercheEnAttente = null
            rootView = null
            panneauFiche = null
        }
    }

    /**
     * Onglet « Spiller » : le choix du jeu, puis le jeu choisi.
     *
     * Ce fragment ne joue à rien lui-même. Il montre quatre cartes et, au tap,
     * installe le fragment du jeu dans son propre conteneur. Aucun pager
     * imbriqué : les jeux comportent des grilles qui se manipulent au doigt
     * (le glissé de Wuertsich, notamment), et un second ViewPager leur aurait
     * disputé chaque geste horizontal.
     *
     * Le retour au choix passe par [OnBackPressedCallback] plutôt que par
     * l'override d'`onBackPressed` de l'activité : le rappel n'est actif que
     * pendant qu'un jeu est ouvert, si bien que le bouton Retour continue de
     * quitter l'application partout ailleurs, sans que l'activité ait à savoir
     * ce que ses onglets contiennent.
     */
    class GamesFragment : Fragment() {

        private var rootView: LinearLayout? = null
        private var conteneurJeu: FrameLayout? = null
        private var barreRetour: LinearLayout? = null
        private var grilleChoix: View? = null

        /** La bannière du carnet, en tête du hub, remise à jour au retour. */
        private var tvCarnetTotal: TextView? = null
        private var tvCarnetDetail: TextView? = null
        private var tvCarnetRevision: TextView? = null

        /** La bannière du chemin des niveaux, sous celle du carnet. */
        private var tvCheminProgres: TextView? = null

        /** Le libellé de la barre de retour : « Tous les jeux », ou le chemin. */
        private var tvBarreRetour: TextView? = null

        private val retourAuChoix = object : androidx.activity.OnBackPressedCallback(false) {
            override fun handleOnBackPressed() = fermerLeJeu()
        }

        /**
         * [nom] identifie le jeu (il est retenu pour « Rejouer à … ») et reste le
         * même dans toutes les langues : les huit jeux portent un nom
         * luxembourgeois. Seule la Boîte de Leitner a un [titre] traduit.
         */
        private data class Jeu(
            val emoji: String,
            val nom: String,
            @StringRes val resume: Int,
            val couleur: String,
            @StringRes val titre: Int? = null,
            val fabrique: () -> Fragment
        )

        private val jeux = listOf(
            Jeu("📚", "Boîte de Leitner", R.string.sa_revisez_vos_cartes_intervalle_regulier,
                "#8B4513", titre = R.string.jeu_leitner) { BoiteFragment() },
            Jeu("🎲", "Wuertsich", R.string.sa_retrouvez_les_mots_caches_dans,
                "#9C27B0") { WordSearchFragment() },
            Jeu("🔤", "Wuertmix", R.string.sa_remettez_les_lettres_dans_ordre,
                "#1976D2") { WordScrambleFragment() },
            Jeu("🟩", "Wuertriet", R.string.sa_devinez_le_mot_de_lettres,
                Encres.VERT) { WuertrietFragment() },
            Jeu("📝", "Wuertlück", R.string.sa_completez_la_phrase_laquelle_il,
                Encres.ORANGE) { ClozeFragment() },
            Jeu("🔢", "Zuelwuert", R.string.sa_ecrivez_en_lettres_le_resultat,
                "#00897B") { ZuelenFragment() },
            Jeu("🧩", "Kräizwuert", R.string.sa_ecrivez_les_mots_dans_la,
                "#C2185B") { CrosswordFragment() },
            Jeu("🔡", "Wuertplaz", R.string.sa_casez_les_mots_donnes_dans,
                "#00796B") { ChasseCroiseFragment() },
            Jeu("🧵", "Fuedem", R.string.fuedem_resume,
                "#455A64") { com.example.kreyolkeyboard.fuedem.FuedemFragment() },
            Jeu("🎧", "Ouerwuert", R.string.ouerwuert_resume,
                "#6D6A00") { com.example.kreyolkeyboard.ouerwuert.OuerwuertFragment() }
        )

        /**
         * Le chemin des niveaux s'ouvre dans le même cadre qu'un jeu, mais par
         * sa bannière et non par une carte : il ne fait que proposer un ordre
         * entre les jeux (voir [com.example.kreyolkeyboard.chemin.Chemin]).
         */
        private val chemin = Jeu("🗺️", JEU_CHEMIN, R.string.chemin_accroche, "#00695C",
            titre = R.string.chemin_titre) { com.example.kreyolkeyboard.chemin.CheminFragment() }

        /**
         * Tout ce qui s'ouvre dans le cadre.
         *
         * Le voyage n'en fait plus partie depuis la 76.1.0 : il est la page
         * de « Mäi Lëtzebuergesch ». L'entrée [chemin] reste, mais pour ce
         * qu'elle dessine (emoji, couleur, titre) dans la bannière.
         */
        private val ouvrables get() = jeux

        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity

            val colonne = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
                )
            }

            barreRetour = construireBarreRetour(activity).also {
                it.visibility = View.GONE
                colonne.addView(it)
            }

            grilleChoix = construireGrilleChoix(activity).also { colonne.addView(it) }

            conteneurJeu = FrameLayout(activity).apply {
                id = R.id.conteneur_jeu
                visibility = View.GONE
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
            }
            colonne.addView(conteneurJeu)

            requireActivity().onBackPressedDispatcher
                .addCallback(viewLifecycleOwner, retourAuChoix)

            rootView = colonne
            // Après une rotation, on rouvre le jeu qui était ouvert, et le
            // même : le système l'a restauré dans son cadre, avec sa partie.
            val ouvert = activity.jeuOuvert.takeIf { it in ouvrables.indices }
            ouvert?.let { i ->
                val restaure = childFragmentManager.findFragmentById(R.id.conteneur_jeu)
                if (restaure != null) ouvrirLeJeu(ouvrables[i], restaure) else ouvrirLeJeu(ouvrables[i])
            }
            // Aucun jeu ouvert et aucun demandé : plus aucun niveau n'est en
            // cours. Le jeu demandé compte, sans quoi le hub, créé par le
            // passage à Spiller que « Jouer » vient de provoquer, annulerait le
            // niveau lancé une milliseconde plus tôt : le jeu s'ouvrirait sans
            // sa difficulté ni son objectif, et sans rendre ses étoiles.
            if (ouvert == null && activity.jeuDemande == null) {
                com.example.kreyolkeyboard.chemin.Chemin.quitter(activity)
            }
            return colonne
        }

        private fun construireBarreRetour(activity: SettingsActivity) =
            LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundColor(Color.WHITE)
                setPadding(16, 12, 16, 12)
                isClickable = true
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                tvBarreRetour = TextView(activity).apply {
                    text = getString(R.string.sa_tous_les_jeux)
                    textSize = 16f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor("#1976D2"))
                }
                addView(tvBarreRetour)
                setOnClickListener { fermerLeJeu() }
            }

        private fun construireGrilleChoix(activity: SettingsActivity): View {
            val colonne = LinearLayout(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                orientation = LinearLayout.VERTICAL
                setPadding(20, 24, 20, 24)
            }

            val d0 = resources.displayMetrics.density
            colonne.addView(TextView(activity).apply {
                text = "Spiller"
                textSize = 24f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                setPadding((4 * d0).toInt(), 0, (4 * d0).toInt(), (2 * d0).toInt())
            })
            // Une ligne, pas un paragraphe : le hub se parcourt des yeux. Ce
            // que chaque jeu demande, sa vignette le montre, et sa fiche le
            // dit en entier.
            colonne.addView(TextView(activity).apply {
                text = getString(R.string.spiller_accroche)
                textSize = 15f
                setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                setPadding((4 * d0).toInt(), 0, (4 * d0).toInt(), (18 * d0).toInt())
            })

            // Le voyage a quitté Spiller en 74.7.0 : il est le parcours de
            // « Mäi Lëtzebuergesch », pas une bannière au-dessus des jeux.
            // Ses parties s'ouvrent toujours ici, par `ouvrirLeJeu(chemin)`.
            colonne.addView(banniereCarnet(activity))

            colonne.addView(Matiere.surtitre(activity, getString(R.string.spiller_les_jeux)).apply {
                setPadding((4 * d0).toInt(), (4 * d0).toInt(), 0, (10 * d0).toInt())
            })

            // Deux cartes par ligne : une carte pleine largeur par jeu aurait
            // poussé les derniers hors de l'écran, là où on ne les découvre
            // plus. Un nombre impair de jeux laisse le dernier occuper toute
            // la ligne — c'est voulu, il est ainsi le plus visible.
            // Cinq sur une tablette couchée, pour dix cartes : à trois, la
            // dernière resterait seule et prendrait l'écran entier.
            val parLigne = if (DeuxColonnes.actives(activity)) 5 else 2
            jeux.chunked(parLigne).forEach { paire ->
                colonne.addView(LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = (12 * d0).toInt() }
                    paire.forEachIndexed { rang, jeu ->
                        addView(carteJeu(activity, jeu, marginDroite = rang < paire.size - 1))
                    }
                })
            }

            // Le choix défile depuis la septième carte. Six tenaient dans un
            // écran de téléphone, si bien que le hub n'avait jamais eu besoin
            // de défiler ; la septième tombait sous le bord, et rien ne le
            // signalait : la carte existait, elle était simplement
            // inatteignable. Le poids fait prendre à la vue la hauteur restante
            // sous la barre de retour, et jamais plus, sinon les cartes se
            // centrent au lieu de commencer en haut.
            return ScrollView(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
                )
                addView(colonne)
            }
        }

        /**
         * La bannière du carnet, au-dessus des sept jeux.
         *
         * Le carnet était une pastille au fond d'un seul jeu : pour le
         * découvrir il fallait avoir choisi Wuertplaz, puis avoir fini une
         * grille. C'était l'inverse de ce qu'il est — la chose qui relie les
         * sept parties entre elles, et la seule qui reste quand la partie est
         * finie. Il est donc en tête du hub, pleine largeur, au-dessus des jeux
         * plutôt qu'à côté d'eux.
         *
         * Elle n'affiche que ce qui se lit **sans toucher aux actifs** : le
         * total et les jeux représentés sortent des préférences. Les raretés
         * demanderaient le balayage de `luxemburgish_dict.json` (1,27 Mo), qui
         * n'a rien à faire sur le fil principal à l'ouverture d'un onglet —
         * elles sont dans le carnet lui-même, à une touche d'ici.
         */
        private fun banniereCarnet(activity: SettingsActivity): View {
            val d = resources.displayMetrics.density
            fun dp(v: Float) = (v * d).toInt()

            return LinearLayout(activity).apply {
                tag = "visite_carnet"
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14f), dp(12f), dp(14f), dp(12f))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(18f) }
                // Sur papier, et non plus sur un aplat violet : la bannière du
                // voyage est juste au-dessus, et deux aplats pleins à la suite
                // faisaient deux titres qui se disputent l'écran. Le violet
                // reste, sur le picto et sur ce qui est dû aujourd'hui.
                background = Matiere.papier(activity)

                addView(PictoCartes(activity), LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = dp(12f) })

                addView(LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    )
                    addView(TextView(activity).apply {
                        text = "Mäi Carnet"
                        textSize = 18f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Matiere.couleur(Matiere.ENCRE))
                    })
                    tvCarnetTotal = TextView(activity).apply {
                        textSize = 13f
                        setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                        setLineSpacing(0f, 1.2f)
                    }
                    addView(tvCarnetTotal)
                    // Ce qui est dû aujourd'hui, sous le total. Se lit dans les
                    // préférences comme le reste de la bannière : la règle
                    // tient, rien ici ne touche aux actifs.
                    tvCarnetRevision = TextView(activity).apply {
                        textSize = 13f
                        setTypeface(null, Typeface.BOLD)
                        setPadding(0, dp(2f), 0, 0)
                    }
                    addView(tvCarnetRevision)
                    tvCarnetDetail = TextView(activity).apply {
                        textSize = 13f
                        setPadding(0, dp(2f), 0, 0)
                    }
                    addView(tvCarnetDetail)
                })

                addView(TextView(activity).apply {
                    text = "›"
                    textSize = 22f
                    setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                    setPadding(dp(10f), 0, dp(4f), 0)
                })

                isClickable = true
                setOnClickListener {
                    CarnetFragment().show(parentFragmentManager, "carnet")
                }
                majBanniereCarnet()
            }
        }

        /**
         * La bannière du chemin des niveaux : où l'on en est et le total
         * d'étoiles. Comme celle du carnet, elle ne lit que les préférences.
         */
        private fun banniereChemin(activity: SettingsActivity): View {
            val d = resources.displayMetrics.density
            fun dp(v: Float) = (v * d).toInt()
            val accent = Color.parseColor(chemin.couleur)
            return LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(16f), dp(14f), dp(16f), dp(14f))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(18f) }
                background = GradientDrawable().apply {
                    cornerRadius = 16f * d
                    setColor(accent)
                }
                addView(TextView(activity).apply {
                    text = chemin.emoji
                    textSize = 30f
                    setPadding(0, 0, dp(14f), 0)
                })
                addView(LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    addView(TextView(activity).apply {
                        text = getString(R.string.chemin_titre)
                        textSize = 18f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.WHITE)
                    })
                    tvCheminProgres = TextView(activity).apply {
                        textSize = 13f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(Color.WHITE)
                    }
                    addView(tvCheminProgres)
                    addView(TextView(activity).apply {
                        text = getString(R.string.chemin_accroche)
                        textSize = 13f
                        setTextColor(0xFFB2DFDB.toInt())
                        setPadding(0, dp(2f), 0, 0)
                    })
                })
                addView(TextView(activity).apply {
                    text = getString(R.string.sa_ouvrir)
                    textSize = 14f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(accent)
                    setPadding(dp(14f), dp(8f), dp(14f), dp(8f))
                    background = GradientDrawable().apply {
                        cornerRadius = 20f * d
                        setColor(Color.WHITE)
                    }
                })
                isClickable = true
                setOnClickListener {
                    (activity as? SettingsActivity)?.allerAOnglet(TAB_STATS)
                }
            }
        }

        private fun majBanniereChemin() {
            val ctx = context ?: return
            val c = com.example.kreyolkeyboard.chemin.Chemin
            tvCheminProgres?.text = getString(R.string.chemin_progres, c.actuel(ctx), c.NIVEAUX.size, c.total(ctx))
        }

        /**
         * Remet la bannière à jour.
         *
         * Appelée à la construction et à chaque retour sur le hub : une partie
         * qui vient de se finir a presque toujours changé le total, et une
         * bannière figée ferait mentir la seule chose qu'elle affiche.
         */
        private fun majBanniereCarnet() {
            val ctx = context ?: return
            majBanniereChemin()
            val total = Carnet.taille(ctx)
            tvCarnetTotal?.text = when (total) {
                0 -> getString(R.string.sa_les_mots_que_vous_gagnez)
                else -> resources.getQuantityString(R.plurals.cartes_collectees, total, total)
            }
            // Le décompte est celui de la file, donc plafonné : la bannière
            // annonce ce que la prochaine session contient, jamais l'arriéré.
            // Promettre « 213 cartes à revoir » est la façon de n'en faire
            // réviser aucune.
            val dues = Carnet.aRevoir(ctx)
            tvCarnetRevision?.apply {
                if (dues == 0) {
                    visibility = View.GONE
                } else {
                    visibility = View.VISIBLE
                    text = resources.getQuantityString(R.plurals.cartes_a_revoir_aujourdhui, dues, dues)
                    setTextColor(Carnet.COULEUR)
                }
            }
            val jeux = Carnet.jeuxRepresentes(ctx)
            tvCarnetDetail?.apply {
                if (jeux.isEmpty()) {
                    text = getString(R.string.sa_les_sept_jeux_versent)
                    setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                } else {
                    // Les emojis des jeux qui ont déjà donné une carte : la
                    // collection se lit d'un coup d'œil comme une carte de
                    // progression, sans compter ni classer.
                    text = jeux.joinToString(" ") { it.emoji } +
                        getString(R.string.sa_jeux, jeux.size, JeuCarte.JEUX.size)
                    setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                }
            }
        }

        override fun onResume() {
            super.onResume()
            majBanniereCarnet()
            // Un jeu demandé depuis l'accueil (« Reprendre », « Réviser »)
            val activite = activity as? SettingsActivity ?: return
            activite.jeuDemande?.let { nom ->
                val revision = activite.revisionDemandee
                activite.jeuDemande = null
                activite.revisionDemandee = false
                // `ouvrables` et non `jeux` : la Boîte de Leitner s'ouvre ici
                // comme un jeu sans en être un.
                ouvrables.firstOrNull { it.nom == nom }?.let { jeu ->
                    if (revision && nom == JEU_LEITNER) ouvrirLeJeu(jeu, BoiteFragment.pourRevision())
                    else ouvrirLeJeu(jeu)
                }
            }
        }

        /**
         * Une tuile du hub : la vignette peinte du jeu, son nom sur la
         * plaque, et rien d'autre.
         *
         * Elle portait un emoji de 40 sp, le titre en couleur et deux lignes
         * de résumé sur une carte blanche. Le résumé disparaît avec la
         * 74.3.0 : l'image dit ce que le jeu demande mieux que « Remettez les
         * lettres dans l'ordre », et le texte complet reste à une touche, sur
         * la fiche du jeu, que le ⓘ de la plaque ouvre. Les jeux sans
         * vignette (il n'y en a pas aujourd'hui) gardent l'ancienne carte.
         */
        private fun carteJeu(activity: SettingsActivity, jeu: Jeu, marginDroite: Boolean): View {
            val d = resources.displayMetrics.density
            val scene = VignetteJeu.scenePour(jeu.nom) ?: return carteJeuSansVignette(activity, jeu, marginDroite)
            val titre = jeu.titre?.let { activity.getString(it) } ?: jeu.nom
            val fiche = com.example.kreyolkeyboard.carnet.JeuCarte.values()
                .firstOrNull { it.nom == jeu.nom && it in com.example.kreyolkeyboard.carnet.FicheJeu.JEUX }

            return FrameLayout(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                ).apply { if (marginDroite) rightMargin = (12 * d).toInt() }
                addView(VignetteJeu(activity, titre, scene, Color.parseColor(jeu.couleur)),
                    FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT
                    ))
                // Le ⓘ de la fiche, dans le coin de la plaque : il doit rester
                // touchable sans que le doigt ouvre le jeu.
                fiche?.let { jc ->
                    addView(TextView(activity).apply {
                        text = "ⓘ"
                        textSize = 17f
                        setTextColor(Color.WHITE)
                        gravity = Gravity.CENTER
                        contentDescription = getString(R.string.jeu_fiche_lien)
                        setPadding((12 * d).toInt(), (8 * d).toInt(), (12 * d).toInt(), (8 * d).toInt())
                        setOnClickListener {
                            com.example.kreyolkeyboard.carnet.FicheJeu.montrer(
                                activity, jc, getString(jeu.resume))
                        }
                    }, FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.BOTTOM or Gravity.END
                    ))
                }
                isClickable = true
                setOnClickListener { ouvrirLeJeu(jeu) }
            }
        }

        /** L'ancienne carte blanche, pour un jeu qui n'aurait pas de vignette. */
        private fun carteJeuSansVignette(activity: SettingsActivity, jeu: Jeu, marginDroite: Boolean) =
            LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(16, 24, 16, 24)
                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = 16f * resources.displayMetrics.density
                    setStroke(
                        (1.5f * resources.displayMetrics.density).toInt(),
                        activity.avecOpacite(jeu.couleur, 0x55)
                    )
                }
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                ).apply { if (marginDroite) rightMargin = 16 }

                addView(TextView(activity).apply {
                    text = jeu.emoji
                    textSize = 40f
                    gravity = Gravity.CENTER
                })
                addView(TextView(activity).apply {
                    text = jeu.titre?.let { activity.getString(it) } ?: jeu.nom
                    textSize = 17f
                    setTypeface(null, Typeface.BOLD)
                    gravity = Gravity.CENTER
                    setTextColor(Color.parseColor(jeu.couleur))
                    setPadding(0, 8, 0, 4)
                })
                addView(TextView(activity).apply {
                    setText(jeu.resume)
                    textSize = 12f
                    gravity = Gravity.CENTER
                    setTextColor(Color.parseColor("#777777"))
                    setLineSpacing(0f, 1.2f)
                })
                isClickable = true
                setOnClickListener { ouvrirLeJeu(jeu) }
            }

        private fun ouvrirLeJeu(jeu: Jeu, fragment: Fragment = jeu.fabrique()) {
            val conteneur = conteneurJeu ?: return
            (activity as? SettingsActivity)?.jeuOuvert = ouvrables.indexOf(jeu)
            // La Boîte de Leitner a sa propre carte sur l'accueil ; le chemin
            // n'est pas un jeu à reprendre.
            if (jeu.nom != JEU_LEITNER && jeu !== chemin) (activity as? SettingsActivity)?.retenirDernierJeu(jeu.emoji, jeu.nom)
            // Un jeu lancé depuis le chemin y ramène.
            val depuisLeChemin = jeu !== chemin &&
                com.example.kreyolkeyboard.chemin.Chemin.enCours(requireContext()) != null
            tvBarreRetour?.text = getString(if (depuisLeChemin) R.string.chemin_retour else R.string.sa_tous_les_jeux)
            if (!fragment.isAdded) {
                childFragmentManager.beginTransaction().apply {
                    // Un seul jeu à la fois dans le cadre.
                    childFragmentManager.fragments.forEach { remove(it) }
                    add(conteneur.id, fragment)
                }.commit()
            }
            grilleChoix?.visibility = View.GONE
            conteneur.visibility = View.VISIBLE
            // Les sept jeux portent le chevron de sortie dans leur propre
            // en-tête (74.4.0), et le voyage dans le sien (74.7.0) ; seule la
            // Boîte de Leitner garde la barre au-dessus.
            barreRetour?.visibility =
                if (jeu.nom == JEU_LEITNER) View.VISIBLE
                else if (VignetteJeu.scenePour(jeu.nom) != null || jeu.nom == JEU_CHEMIN) View.GONE
                else View.VISIBLE
            (activity as? SettingsActivity)?.pleinEcranJeu(true)
            retourAuChoix.isEnabled = true
        }

        /**
         * Public, et non `internal` : `CaptureCheminTest` l'appelle par
         * réflexion, et Kotlin décore le nom d'un membre `internal` du nom du
         * module (`fermerLeJeu$app_debug`), ce que `getDeclaredMethod` ne
         * trouve pas.
         */
        fun fermerLeJeu() {
            val conteneur = conteneurJeu ?: return
            // La fin d'un niveau du voyage : la partie est close ici, et le
            // retour à l'onglet d'origine (« Mäi Lëtzebuergesch », posé par
            // `jouerUnNiveauDuChemin`) rouvre la carte avec ses étoiles.
            val ctx = context
            if (ctx != null) com.example.kreyolkeyboard.chemin.Chemin.quitter(ctx)
            (activity as? SettingsActivity)?.jeuOuvert = -1
            // Le hub redevient visible sans repasser par onResume : la
            // bannière se remettrait à jour au prochain onglet, c'est-à-dire
            // trop tard pour la partie qu'on vient de finir.
            majBanniereCarnet()
            childFragmentManager.findFragmentById(conteneur.id)?.let {
                childFragmentManager.beginTransaction().remove(it).commit()
            }
            conteneur.visibility = View.GONE
            barreRetour?.visibility = View.GONE
            grilleChoix?.visibility = View.VISIBLE
            (activity as? SettingsActivity)?.let { a ->
                a.pleinEcranJeu(false)
                a.ongletDOrigine?.let { onglet -> a.ongletDOrigine = null; a.allerAOnglet(onglet) }
            }
            retourAuChoix.isEnabled = false
        }

        override fun onDestroyView() {
            super.onDestroyView()
            rootView = null
            conteneurJeu = null
            barreRetour = null
            grilleChoix = null
            tvCarnetTotal = null
            tvCarnetDetail = null
            tvCarnetRevision = null
            tvCheminProgres = null
            tvBarreRetour = null
        }
    }

    /**
     * Enveloppe plein écran pour les pages de référence — Guide, À Propos —
     * sorties de la barre d'onglets.
     *
     * Un [DialogFragment] plutôt qu'une Activity : les deux pages existent déjà
     * sous forme de Fragment, et les héberger ici évite deux déclarations de
     * manifeste et deux cycles de vie de plus pour un contenu qu'on ouvre et
     * qu'on referme.
     */
    /**
     * Le sommaire de l'aide : un écran de la matière commune (74.10.0).
     *
     * C'était la boîte de dialogue grise du système, la dernière de
     * l'application : elle flottait au milieu de l'écran, son dernier sujet
     * était coupé en bas, et son unique bouton disait « ANNULER » en
     * majuscules, dans un turquoise qui n'existe nulle part ailleurs ici. Le
     * contenu n'a pas bougé d'une ligne, seule la matière change : le carton,
     * le papier des cartes, le rouge du drapeau pour l'action qu'on
     * recommande à qui ouvre l'aide pour la première fois.
     *
     * Plein écran comme [SheetFragment], et pour la même raison : le sommaire
     * compte douze lignes et quatre groupes, un dialogue les coupe.
     */
    class SommaireAide : androidx.fragment.app.DialogFragment() {

        override fun onCreate(savedInstanceState: android.os.Bundle?) {
            super.onCreate(savedInstanceState)
            setStyle(STYLE_NORMAL, android.R.style.Theme_DeviceDefault_Light_NoActionBar)
        }

        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val activite = requireActivity() as SettingsActivity
            val ctx = activite
            fun dp(v: Float) = (v * resources.displayMetrics.density).toInt()
            val encre = Matiere.couleur(Matiere.ENCRE)
            val attenuee = Matiere.couleur(Matiere.ENCRE_ATTENUEE)

            val colonne = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
            }

            val entete = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(4f), dp(4f), dp(16f), dp(4f))
                addView(TextView(ctx).apply {
                    text = "‹"
                    textSize = 30f
                    setTextColor(encre)
                    setPadding(dp(16f), 0, dp(16f), dp(6f))
                    isClickable = true
                    isFocusable = true
                    contentDescription = getString(R.string.fermer)
                    setOnClickListener { dismiss() }
                })
                addView(TextView(ctx).apply {
                    text = getString(R.string.aide_titre)
                    textSize = 22f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(encre)
                })
            }
            colonne.addView(entete)

            val liste = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12f), dp(4f), dp(12f), dp(12f))
            }

            // L'action qu'on recommande à qui ouvre l'aide pour la première
            // fois : le rouge du drapeau, le seul de l'écran.
            liste.addView(TextView(ctx).apply {
                text = "▶️  " + getString(R.string.visite_toute)
                textSize = 17f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                background = Matiere.pilule(ctx, "#ED2939", 24f)
                setPadding(dp(16f), dp(14f), dp(16f), dp(14f))
                isClickable = true
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(dp(4f), dp(4f), dp(4f), dp(6f)) }
                setOnClickListener {
                    dismiss()
                    activite.onboardingPrefs().edit()
                        .putBoolean(VisiteGuidee.VISITE_CARNET, false).apply()
                    activite.lancerVisite()
                }
            })
            // Le nombre d'étapes est écrit en toutes lettres : « 8 étapes,
            // deux minutes » mêlait un chiffre et un mot dans la même phrase.
            // `VisiteGuideeTest` échoue si ce nombre change.
            liste.addView(TextView(ctx).apply {
                text = getString(R.string.aide_visite_duree)
                textSize = 13f
                setTextColor(attenuee)
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(16f) }
            })

            fun ligne(emoji: String, titre: String, action: () -> Unit) = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(52f)
                setPadding(dp(14f), dp(10f), dp(14f), dp(10f))
                isClickable = true
                isFocusable = true
                addView(TextView(ctx).apply {
                    text = emoji
                    textSize = 19f
                    width = dp(46f)
                })
                addView(TextView(ctx).apply {
                    text = titre
                    textSize = 16f
                    setTextColor(encre)
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    )
                })
                addView(TextView(ctx).apply {
                    text = "›"
                    textSize = 20f
                    setTextColor(attenuee)
                })
                setOnClickListener {
                    dismiss()
                    action()
                }
            }

            fun groupe(@androidx.annotation.StringRes titre: Int, lignes: List<View>) {
                liste.addView(Matiere.surtitre(ctx, getString(titre)).apply {
                    setPadding(dp(8f), dp(6f), dp(8f), 0)
                })
                liste.addView(LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    background = Matiere.papier(ctx, 16f)
                    setPadding(0, dp(4f), 0, dp(4f))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(14f) }
                    lignes.forEachIndexed { i, vue ->
                        if (i > 0) addView(View(ctx).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT, dp(1f)
                            ).apply { setMargins(dp(60f), 0, dp(14f), 0) }
                            setBackgroundColor(Matiere.couleur(Matiere.FILET))
                        })
                        addView(vue)
                    }
                })
            }

            val titres = mapOf(
                VisiteGuidee.Sujet.ACCUEIL to R.string.visite_sujet_accueil,
                VisiteGuidee.Sujet.REGLAGES to R.string.visite_sujet_reglages,
                VisiteGuidee.Sujet.JEUX to R.string.visite_sujet_jeux,
                VisiteGuidee.Sujet.DICTIONNAIRE to R.string.visite_sujet_dico,
                VisiteGuidee.Sujet.PROGRES to R.string.visite_sujet_progres,
                VisiteGuidee.Sujet.GESTES to R.string.visite_sujet_gestes,
                VisiteGuidee.Sujet.DICTEE to R.string.visite_sujet_dictee,
                VisiteGuidee.Sujet.LIRE_UNE_CARTE to R.string.visite_sujet_lire,
                VisiteGuidee.Sujet.PARTAGER to R.string.visite_sujet_partager,
                VisiteGuidee.Sujet.DONNER_OU_RECEVOIR to R.string.visite_sujet_echanger
            )
            val groupes = listOf(
                R.string.visite_groupe_clavier,
                R.string.visite_groupe_cartes,
                R.string.visite_groupe_application
            )
            VisiteGuidee.Sujet.entries.groupBy { it.groupe }.forEach { (rang, sujets) ->
                groupe(groupes[rang], sujets.map { sujet ->
                    ligne(sujet.emoji, getString(titres.getValue(sujet))) {
                        activite.ouvrirSujet(sujet)
                    }
                })
            }
            groupe(R.string.aide_groupe_lire, listOf(
                ligne("📖", getString(R.string.aide_guide_complet)) {
                    SheetFragment.pour(SheetFragment.PAGE_GUIDE)
                        .show(activite.supportFragmentManager, "sheet_${SheetFragment.PAGE_GUIDE}")
                }
            ))

            val defilement = ScrollView(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
                )
                addView(liste)
            }
            colonne.addView(defilement)

            val pied = LinearLayout(ctx).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(6f), 0, dp(12f))
                addView(TextView(ctx).apply {
                    text = getString(R.string.fermer)
                    textSize = 16f
                    setTextColor(encre)
                    background = Matiere.creux(ctx, 24f)
                    setPadding(dp(44f), dp(12f), dp(44f), dp(12f))
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { dismiss() }
                })
            }
            colonne.addView(pied)

            BordABord.appliquer(
                colonne, haut = entete, bas = pied,
                lateraux = { listOf(entete, defilement, pied) }
            )
            return colonne
        }

        override fun onStart() {
            super.onStart()
            dialog?.window?.setLayout(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }

    class SheetFragment : androidx.fragment.app.DialogFragment() {

        companion object {
            private const val ARG_PAGE = "page"
            private const val ARG_NUMERO = "numero"
            const val PAGE_GUIDE = "guide"
            const val PAGE_A_PROPOS = "a_propos"
            const val PAGE_ACTUALITES = "actualites"
            const val PAGE_MAGAZINE = "magazine"
            const val PAGE_CHIFFRES = "chiffres"

            /** [numero] n'a de sens que pour [PAGE_MAGAZINE] : le numéro à ouvrir. */
            fun pour(page: String, numero: String? = null) = SheetFragment().apply {
                arguments = android.os.Bundle().apply {
                    putString(ARG_PAGE, page)
                    if (numero != null) putString(ARG_NUMERO, numero)
                }
            }
        }

        /** Le bandeau de la feuille, qu'une page prenant tout l'écran peut effacer. */
        var entete: View? = null
            private set

        override fun onCreate(savedInstanceState: android.os.Bundle?) {
            super.onCreate(savedInstanceState)
            setStyle(STYLE_NORMAL, android.R.style.Theme_DeviceDefault_Light_NoActionBar)
        }

        override fun onCreateView(
            inflater: android.view.LayoutInflater,
            container: android.view.ViewGroup?,
            savedInstanceState: android.os.Bundle?
        ): View {
            val activity = requireActivity() as SettingsActivity
            val page = arguments?.getString(ARG_PAGE) ?: PAGE_GUIDE

            val colonne = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Color.WHITE)
            }

            colonne.addView(LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundColor(Color.parseColor("#2196F3"))
                setPadding(16, 14, 16, 14)
                addView(TextView(activity).apply {
                    text = when (page) {
                        PAGE_GUIDE -> getString(R.string.sa_guide)
                        PAGE_ACTUALITES -> getString(R.string.act_titre_page)
                        PAGE_MAGAZINE -> getString(R.string.mag_titre_page)
                        PAGE_CHIFFRES -> "Mäi Lëtzebuergesch"
                        else -> getString(R.string.sa_propos)
                    }
                    textSize = 18f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.WHITE)
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    )
                })
                addView(TextView(activity).apply {
                    text = "✕"
                    textSize = 22f
                    setTextColor(Color.WHITE)
                    setPadding(20, 0, 8, 0)
                    isClickable = true
                    setOnClickListener { dismiss() }
                })
            })

            // Une page qui prend tout l'écran, comme le lecteur du magazine,
            // remplace ce bandeau plutôt que de poser le sien dessous.
            entete = colonne.getChildAt(0)

            val hote = FrameLayout(activity).apply {
                id = View.generateViewId()
                // Le fond des deux pages : en paysage, la bande de l'encoche
                // est ce fond-là, et une bande blanche longeait le gris.
                setBackgroundColor(Matiere.couleur(Matiere.FOND))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT
                )
            }
            colonne.addView(hote)
            // Fenêtre plein écran : bord à bord comme l'activité sous Android 15.
            BordABord.appliquer(
                colonne, haut = colonne.getChildAt(0),
                lateraux = { listOf(colonne.getChildAt(0), colonne.getChildAt(1)) }
            )

            if (savedInstanceState == null) {
                childFragmentManager.beginTransaction()
                    .replace(
                        hote.id,
                        when (page) {
                            PAGE_GUIDE -> GuideFragment()
                            PAGE_ACTUALITES -> com.example.kreyolkeyboard.actualites.ActualitesFragment()
                            PAGE_CHIFFRES -> ChiffresFragment()
                            PAGE_MAGAZINE -> arguments?.getString(ARG_NUMERO)
                                ?.let { com.example.kreyolkeyboard.magazine.EcranMagazine.pour(it) }
                                ?: com.example.kreyolkeyboard.magazine.EcranMagazine()
                            else -> AboutFragment()
                        }
                    )
                    .commit()
            }

            return colonne
        }

        override fun onDismiss(dialogue: android.content.DialogInterface) {
            super.onDismiss(dialogue)
            // On revient d'un numéro : la carte de l'accueil doit maintenant
            // proposer de le reprendre, à la page où on l'a laissé.
            if (arguments?.getString(ARG_PAGE) == PAGE_MAGAZINE)
                (activity as? SettingsActivity)?.rafraichirLeMagazine()
        }

        override fun onStart() {
            super.onStart()
            // Sans cela le dialogue s'ajuste à son contenu et laisse le fond de
            // l'activité visible sur les bords : ces deux pages sont de la
            // lecture longue, elles méritent tout l'écran.
            dialog?.window?.setLayout(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }
}

/**
 * Message bref ancré en haut de l'écran, à la place de la Snackbar de Material.
 *
 * La bibliothèque Material a été retirée en 27.0.0 : même inutilisés, ses
 * composants restaient dans le dex (R8 garde `MaterialDatePicker` par un layout
 * interne) et y laissaient `Window.setStatusBarColor` / `setNavigationBarColor`,
 * obsolètes depuis Android 15, que la Play Console signale. Ce bandeau est une
 * simple vue posée dans le contenu de l'activité, comme l'était la Snackbar.
 */
internal fun bandeauEnHaut(ancre: View, message: String, longue: Boolean) {
    val racine = ancre.rootView.findViewById<ViewGroup>(android.R.id.content) as? FrameLayout ?: return
    val densite = ancre.resources.displayMetrics.density
    val marge = (8 * densite).toInt()
    val bandeau = TextView(ancre.context).apply {
        text = message
        textSize = 14f
        setTextColor(Color.WHITE)
        setPadding((16 * densite).toInt(), (14 * densite).toInt(), (16 * densite).toInt(), (14 * densite).toInt())
        background = GradientDrawable().apply {
            setColor(Color.parseColor("#323232"))
            cornerRadius = 4 * densite
        }
        elevation = 6 * densite
        alpha = 0f
    }
    // Bord à bord (Android 15+) : le contenu commence sous la barre d'état, le
    // bandeau doit s'en écarter pour ne pas recouvrir l'heure. Les encarts de la
    // fenêtre comptent la barre d'état même quand le système a déjà écarté le
    // contenu (avant Android 15), d'où la soustraction de sa position réelle.
    val barres = ViewCompat.getRootWindowInsets(ancre)?.getInsets(
        WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
    )
    val position = IntArray(2).also { racine.getLocationInWindow(it) }
    racine.addView(bandeau, FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
        Gravity.TOP
    ).apply {
        setMargins(
            marge + maxOf(0, (barres?.left ?: 0) - position[0]),
            marge + maxOf(0, (barres?.top ?: 0) - position[1]),
            marge + maxOf(0, (barres?.right ?: 0) - (racine.rootView.width - position[0] - racine.width)),
            marge
        )
    })
    bandeau.animate().alpha(1f).setDuration(150).start()
    bandeau.postDelayed({
        bandeau.animate().alpha(0f).setDuration(150).withEndAction {
            racine.removeView(bandeau)
        }.start()
    }, if (longue) 2750L else 1500L)
}
