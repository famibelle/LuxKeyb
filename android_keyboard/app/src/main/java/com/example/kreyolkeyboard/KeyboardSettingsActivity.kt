package com.example.kreyolkeyboard

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity

/**
 * Écran des réglages du clavier, atteint par l'engrenage du bandeau de
 * [SettingsActivity].
 *
 * Écran à part et non onglet : les réglages vivent derrière un engrenage sur
 * Android, et la barre de [SettingsActivity] porte déjà sept onglets. Ils ont
 * d'abord vécu dans une carte de l'onglet À Propos (v10.11.7), qui est une page de
 * présentation où personne ne cherche un interrupteur.
 *
 * Cet écran a vocation à grandir : les points 3 à 6 de ACCESSIBILITE.md sont tous
 * des réglages (taille des touches, délai de l'appui long, nombre de propositions),
 * dont plusieurs à plusieurs crans.
 */
class KeyboardSettingsActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "KeyboardSettings"
        private const val BLEU = "#0080FF"

        /** Le rouge du drapeau : ce qui est allumé, ici comme ailleurs. */
        private const val ROUGE = "#ED2939"
        private const val ENCRE = "#333333"
        private const val ENCRE_DOUCE = "#666666"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        com.example.kreyolkeyboard.carnet.FigerOrientation.portraitSurTelephone(this)
        super.onCreate(savedInstanceState)
        // Le thème de l'application est Theme.AppCompat, qui pose une barre d'action
        // sombre : elle doublerait le bandeau bleu ci-dessous. SettingsActivity la
        // masque de la même façon.
        supportActionBar?.hide()

        val racine = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Matiere.couleur(Matiere.FOND))
        }
        racine.addView(bandeau())
        racine.addView(ScrollView(this).apply {
            // Sans identifiant, la position n'est pas sauvegardée : changer la
            // langue recrée l'écran, qui repartirait en haut, loin du choix fait.
            id = R.id.reglages_defilement
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            addView(contenu())
        })
        setContentView(racine)
        // Bord à bord sous Android 15 : le bandeau bleu passe sous la barre d'état.
        BordABord.appliquer(
            racine, haut = racine.getChildAt(0),
            lateraux = { listOf(racine.getChildAt(0), racine.getChildAt(1)) }
        )
    }

    /**
     * Le titre et le chevron de sortie, posés sur le carton (74.9.0).
     *
     * Le bandeau bleu venait du clavier créole : il n'est ni le rouge ni le
     * bleu du drapeau, et il faisait de cette page la seule de l'appli à
     * porter une barre de couleur.
     */
    private fun bandeau(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        setBackgroundColor(Matiere.couleur(Matiere.FOND))
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(8), dp(10), dp(16), dp(8))

        addView(TextView(this@KeyboardSettingsActivity).apply {
            text = "\u2039"
            textSize = 26f
            setTextColor(Matiere.couleur(Matiere.ENCRE))
            gravity = Gravity.CENTER
            // Cible confortable : ce chevron est le seul moyen de sortir.
            minWidth = dp(48)
            minHeight = dp(48)
            contentDescription = getString(R.string.retour)
            isClickable = true
            isFocusable = true
            setOnClickListener { finish() }
        })

        addView(TextView(this@KeyboardSettingsActivity).apply {
            text = getString(R.string.ks_titre)
            textSize = 22f
            setTextColor(Matiere.couleur(Matiere.ENCRE))
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(8), 0, 0, 0)
        })
    }

    private fun contenu(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        setBackgroundColor(Matiere.couleur(Matiere.FOND))
        setPadding(dp(16), dp(8), dp(16), dp(24))

        // L'apparence et la disposition se voient : on les choisit en
        // vignettes plutôt qu'en lisant trois noms (74.9.0). Voir
        // [VignetteClavier].
        addView(titreSection(R.string.ks_apparence))
        addView(explication(R.string.ks_apparence_intro))
        addView(vignettesTheme())
        addView(explication(R.string.ks_apparence_note))
        addView(espacement())

        addView(titreSection(R.string.ks_disposition))
        addView(explication(R.string.ks_disposition_intro))
        addView(vignettesDisposition())
        addView(explication(R.string.ks_disposition_note))
        addView(espacement())

        // Un seul bloc pour tout ce qui se règle par oui ou non : les
        // propositions, les deux retours de frappe et les sons des cartes
        // vivaient dans trois cartes à titre, chacune suivie de sa note.
        addView(carte().apply {
            // Sur tablette seulement : un téléphone couché n'a pas la largeur
            // d'un clavier coupé en deux.
            if (KeyboardLayoutManager.isTablet(this@KeyboardSettingsActivity)) {
                addView(interrupteur(
                    R.string.ks_clavier_scinde,
                    KeyboardPreferences.clavierScinde(this@KeyboardSettingsActivity)
                ) { actif ->
                    KeyboardPreferences.setClavierScinde(this@KeyboardSettingsActivity, actif)
                })
                addView(filet())
            }
            addView(interrupteur(
                R.string.ks_propositions_francais,
                KeyboardPreferences.propositionsFrancais(this@KeyboardSettingsActivity),
                R.string.ks_propositions_francais_detail
            ) { actif ->
                KeyboardPreferences.setPropositionsFrancais(this@KeyboardSettingsActivity, actif)
                Log.d(TAG, "Propositions en français : $actif")
            })
            addView(filet())
            addView(interrupteur(
                R.string.ks_vibration,
                KeyboardPreferences.hapticEnabled(this@KeyboardSettingsActivity)
            ) { actif ->
                KeyboardPreferences.setHapticEnabled(this@KeyboardSettingsActivity, actif)
            })
            addView(filet())
            addView(interrupteur(
                R.string.ks_son,
                KeyboardPreferences.soundEnabled(this@KeyboardSettingsActivity)
            ) { actif ->
                KeyboardPreferences.setSoundEnabled(this@KeyboardSettingsActivity, actif)
            })
            addView(filet())
            // Les sons du carnet, séparés du son des touches : quelqu'un peut
            // vouloir taper en silence et entendre quand même ce qu'il gagne.
            // Voir [com.example.kreyolkeyboard.carnet.Sensations].
            addView(interrupteur(
                R.string.ks_sons_cartes,
                KeyboardPreferences.sonsCartes(this@KeyboardSettingsActivity),
                R.string.ks_sons_cartes_detail
            ) { actif ->
                KeyboardPreferences.setSonsCartes(this@KeyboardSettingsActivity, actif)
            })
        })
        addView(espacement())

        addView(titreSection(R.string.ks_appui_long))
        addView(explication(R.string.ks_appui_long_intro))
        addView(carte().apply { addView(choixDelaiAppuiLong()) })
        addView(explication(R.string.ks_appui_long_note))
        addView(espacement())

        addView(titreSection(R.string.ks_emojis))
        addView(explication(R.string.ks_emojis_intro))
        addView(LinearLayout(this@KeyboardSettingsActivity).apply {
            orientation = LinearLayout.VERTICAL
            addView(boutonSecondaire(R.string.ks_emojis_vider) {
                EmojiRecents.vider(this@KeyboardSettingsActivity)
                Toast.makeText(
                    this@KeyboardSettingsActivity,
                    getString(R.string.ks_emojis_effaces),
                    Toast.LENGTH_SHORT
                ).show()
            })
        })
        addView(espacement())

        addView(titreSection(R.string.ks_langue))
        addView(explication(R.string.ks_langue_intro))
        addView(carte().apply { addView(choixLangue()) })
        addView(explication(R.string.ks_langue_note))
    }

    /**
     * Un bouton d'action discret, sur le modèle des interrupteurs voisins :
     * couleurs posées à la main pour ne pas dépendre du thème AppCompat, qui
     * rendrait le libellé presque invisible sur la carte blanche.
     */
    private fun boutonSecondaire(@StringRes libelleRes: Int, onClick: () -> Unit): View =
        Button(this).apply {
            val libelle = getString(libelleRes)
            text = libelle
            textSize = 15f
            isAllCaps = false
            setTextColor(Matiere.couleur(Matiere.ENCRE))
            background = Matiere.pilule(this@KeyboardSettingsActivity, Matiere.CREUX, 22f)
            stateListAnimator = null
            setPadding(dp(16), dp(12), dp(16), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
            setOnClickListener {
                onClick()
                Log.d(TAG, "Action « $libelle » déclenchée")
            }
        }

    /**
     * Les trois positions du thème, en boutons radio.
     *
     * Un groupe radio et non un interrupteur : trois états, dont un, « comme le
     * téléphone », n'est ni l'un ni l'autre des deux autres et se perdrait dans
     * une bascule à deux positions.
     */
    private fun choixTheme(): View = groupeRadio(
        options = KeyboardTheme.Mode.entries,
        actuel = KeyboardPreferences.themeMode(this),
        libelle = { getString(it.libelle) }
    ) { mode ->
        KeyboardPreferences.setThemeMode(this, mode)
        Log.d(TAG, "Thème du clavier : ${mode.cle}")
    }

    /**
     * La langue de l'interface, « comme le téléphone » en tête. La liste est
     * typée `LangueInterface.Langue?`, `null` tenant la place du téléphone.
     *
     * L'écran se recrée dans la nouvelle langue dès le choix fait, comme toutes
     * les activités ouvertes : c'est AppCompat qui s'en charge.
     */
    private fun choixLangue(): View = groupeRadio(
        options = listOf<LangueInterface.Langue?>(null) + LangueInterface.Langue.entries,
        actuel = LangueInterface.actuelle(this),
        libelle = { it?.nom ?: getString(R.string.theme_systeme) }
    ) { langue ->
        Log.d(TAG, "Langue de l'interface : ${langue?.tag ?: "téléphone"}")
        LangueInterface.choisir(this, langue)
    }

    /** Les deux dispositions de la page des lettres (v29.5.0). */
    private fun choixDisposition(): View = groupeRadio(
        options = DispositionClavier.entries,
        actuel = KeyboardPreferences.disposition(this),
        libelle = { getString(it.libelle) }
    ) { disposition ->
        KeyboardPreferences.setDisposition(this, disposition)
        Log.d(TAG, "Disposition du clavier : ${disposition.cle}")
    }

    /**
     * Les crans du délai d'appui long (v29.5.0), en boutons radio comme le
     * thème : quatre durées nommées se lisent mieux qu'un curseur, et chacune
     * se retrouve à l'identique d'un téléphone à l'autre.
     */
    private fun choixDelaiAppuiLong(): View = groupeRadio(
        options = KeyboardPreferences.DelaiAppuiLong.entries,
        actuel = KeyboardPreferences.delaiAppuiLong(this),
        libelle = { getString(it.libelle) }
    ) { delai ->
        KeyboardPreferences.setDelaiAppuiLong(this, delai)
        Log.d(TAG, "Délai d'appui long : ${delai.ms} ms")
    }

    /**
     * Un choix exclusif parmi [options], en boutons radio verticaux.
     *
     * Les couleurs sont posées à la main pour la même raison que sur les
     * interrupteurs voisins : l'état non coché du thème est un gris presque blanc,
     * invisible sur une carte blanche.
     */
    private fun <T> groupeRadio(
        options: List<T>,
        actuel: T,
        libelle: (T) -> String,
        onChoix: (T) -> Unit
    ): View = RadioGroup(this).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        options.forEach { option ->
            addView(RadioButton(this@KeyboardSettingsActivity).apply {
                id = View.generateViewId()
                text = libelle(option)
                textSize = 16f
                setTextColor(Matiere.couleur(Matiere.ENCRE))
                isChecked = option == actuel
                setPadding(dp(8), dp(12), 0, dp(12))
                buttonTintList = ColorStateList(
                    arrayOf(
                        intArrayOf(android.R.attr.state_checked),
                        intArrayOf(-android.R.attr.state_checked)
                    ),
                    intArrayOf(Color.parseColor(ROUGE), Color.parseColor("#9A9384"))
                )
            })
        }
        setOnCheckedChangeListener { groupe, idCoche ->
            val rang = groupe.indexOfChild(groupe.findViewById<View>(idCoche))
            if (rang in options.indices) onChoix(options[rang])
        }
    }

    private fun espacement(): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(16)
        )
    }

    private fun carte(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = Matiere.papier(this@KeyboardSettingsActivity, 16f)
        setPadding(dp(16), dp(4), dp(16), dp(4))
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    }

    /** Le filet entre deux lignes d'une même carte. */
    private fun filet(): View = View(this).apply {
        setBackgroundColor(Matiere.couleur(Matiere.FILET))
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(1)
        )
    }

    private fun titreSection(@StringRes texte: Int): TextView =
        Matiere.surtitre(this, getString(texte))

    private fun explication(@StringRes texte: Int): TextView = TextView(this).apply {
        setText(texte)
        textSize = 13f
        setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
        setLineSpacing(0f, 1.3f)
        setPadding(0, dp(6), 0, dp(8))
    }

    /**
     * Les trois apparences, en vignettes : la moitié droite de la première
     * est sombre, puisqu'elle suit le téléphone.
     */
    private fun vignettesTheme(): View {
        val disposition = KeyboardPreferences.disposition(this)
        return rangeeDeVignettes(
            KeyboardTheme.Mode.entries,
            KeyboardPreferences.themeMode(this),
            vignette = { mode ->
                VignetteClavier(
                    this, disposition,
                    sombre = mode == KeyboardTheme.Mode.SOMBRE,
                    mixte = mode == KeyboardTheme.Mode.SYSTEME
                )
            },
            libelle = { getString(it.libelle) }
        ) { mode ->
            KeyboardPreferences.setThemeMode(this, mode)
            Log.d(TAG, "Thème du clavier : ${mode.cle}")
        }
    }

    /** Les deux dispositions, en vignettes : la différence se voit d'un coup. */
    private fun vignettesDisposition(): View {
        val sombre = KeyboardPreferences.themeMode(this) == KeyboardTheme.Mode.SOMBRE
        return rangeeDeVignettes(
            DispositionClavier.entries,
            KeyboardPreferences.disposition(this),
            vignette = { VignetteClavier(this, it, sombre) },
            libelle = { getString(it.libelle) }
        ) { disposition ->
            KeyboardPreferences.setDisposition(this, disposition)
            Log.d(TAG, "Disposition du clavier : ${disposition.cle}")
            // Les vignettes du thème montrent la disposition choisie : l'écran
            // se refait pour qu'elles suivent.
            recreate()
        }
    }

    /**
     * Une rangée de vignettes : la choisie prend la plaque de bois, les
     * autres le papier. Le libellé reste écrit, pour qui ne reconnaît pas
     * une disposition à ses lettres et pour les lecteurs d'écran.
     */
    private fun <T> rangeeDeVignettes(
        options: List<T>,
        actuel: T,
        vignette: (T) -> VignetteClavier,
        libelle: (T) -> String,
        onChoix: (T) -> Unit
    ): View = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        val tuiles = mutableListOf<Pair<T, Pair<VignetteClavier, TextView>>>()
        options.forEachIndexed { i, option ->
            val vue = vignette(option)
            val plaque = TextView(this@KeyboardSettingsActivity).apply {
                text = libelle(option)
                textSize = 13f
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(7), dp(4), dp(7))
                maxLines = 2
            }
            tuiles += option to (vue to plaque)
            addView(LinearLayout(this@KeyboardSettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                ).apply { if (i > 0) marginStart = dp(8) }
                isClickable = true
                isFocusable = true
                contentDescription = libelle(option)
                addView(vue, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ))
                addView(plaque, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ))
                setOnClickListener {
                    tuiles.forEach { (autre, vues) -> habillerTuile(vues, autre == option) }
                    onChoix(option)
                }
            })
        }
        tuiles.forEach { (option, vues) -> habillerTuile(vues, option == actuel) }
    }

    /** La plaque d'une vignette : bois quand elle est choisie, papier sinon. */
    private fun habillerTuile(vues: Pair<VignetteClavier, TextView>, choisie: Boolean) {
        val (vignette, plaque) = vues
        vignette.choisie = choisie
        plaque.background = Matiere.pilule(
            this, if (choisie) Matiere.BOIS else Matiere.PAPIER, 10f
        )
        plaque.setTextColor(
            Matiere.couleur(if (choisie) Matiere.ENCRE_BOIS else Matiere.ENCRE_ATTENUEE)
        )
        plaque.setTypeface(null, if (choisie) Typeface.BOLD else Typeface.NORMAL)
    }

    /**
     * Une ligne de réglage avec son interrupteur.
     *
     * Les couleurs sont posées explicitement : les états non cochés du thème sont un
     * gris presque blanc, invisible sur une carte blanche, ce qui avait déjà fait
     * disparaître des boutons radio d'un premier essai de cet écran.
     */
    private fun interrupteur(
        @StringRes libelleRes: Int,
        actifAuDepart: Boolean,
        @StringRes detailRes: Int? = null,
        onChange: (Boolean) -> Unit
    ): View {
        val libelle = getString(libelleRes)
        val bascule = Switch(this).apply {
            isChecked = actifAuDepart
            val etats = arrayOf(
                intArrayOf(android.R.attr.state_checked),
                intArrayOf(-android.R.attr.state_checked)
            )
            // Le rouge du drapeau pour ce qui est allumé, comme partout
            // ailleurs dans l'appli ; le bleu venait du clavier créole.
            thumbTintList = ColorStateList(
                etats, intArrayOf(Color.parseColor(ROUGE), Color.parseColor("#F0EBE1"))
            )
            trackTintList = ColorStateList(
                etats, intArrayOf(Color.parseColor("#F7A6AC"), Color.parseColor("#BBB4A6"))
            )
            setOnCheckedChangeListener { _, coche ->
                onChange(coche)
                Log.d(TAG, "Réglage « $libelle » : $coche")
            }
        }
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(12), 0, dp(12))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            addView(LinearLayout(this@KeyboardSettingsActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
                addView(TextView(this@KeyboardSettingsActivity).apply {
                    text = libelle
                    textSize = 16f
                    setTextColor(Matiere.couleur(Matiere.ENCRE))
                })
                detailRes?.let { detail ->
                    addView(TextView(this@KeyboardSettingsActivity).apply {
                        setText(detail)
                        textSize = 13f
                        setTextColor(Matiere.couleur(Matiere.ENCRE_ATTENUEE))
                    })
                }
            })
            addView(bascule)
            // Toute la ligne bascule, pas seulement l'interrupteur.
            isClickable = true
            setOnClickListener { bascule.toggle() }
        }
    }

    private fun dp(valeur: Int): Int = (valeur * resources.displayMetrics.density).toInt()
}
