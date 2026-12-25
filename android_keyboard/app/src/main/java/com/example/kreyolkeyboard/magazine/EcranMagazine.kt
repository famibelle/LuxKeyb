package com.example.kreyolkeyboard.magazine

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import com.example.kreyolkeyboard.LargeurLecture
import com.example.kreyolkeyboard.Matiere
import com.example.kreyolkeyboard.R

/**
 * La liste des numéros de *Wuertschatz*, et la lecture de celui qu'on choisit.
 *
 * Un numéro est annoncé par sa couverture, son niveau et son poids ; il ne
 * part du site que sur un toucher, et reste ensuite sur le téléphone, lisible
 * sans réseau. Le poids est écrit avant le téléchargement, pas après : on
 * décide de dépenser quatre mégaoctets en le sachant.
 *
 * L'écran s'ouvre en plein écran depuis l'accueil, comme le guide et À propos,
 * et non en onglet : on lit un numéro, on ne revient pas dessus dix fois par
 * jour. Le lecteur prend toute la place de l'écran quand il s'ouvre, et le
 * retour recule d'une page avant de refermer le numéro.
 */
class EcranMagazine : Fragment() {

    companion object {
        private const val ARG_NUMERO = "numero"

        /**
         * L'écran ouvert droit sur un numéro, comme le demande la carte de
         * l'accueil. La liste reste dessous : refermer le lecteur y ramène,
         * et c'est elle qui sait télécharger le numéro s'il n'est pas encore
         * sur le téléphone.
         */
        fun pour(id: String) = EcranMagazine().apply {
            arguments = Bundle().apply { putString(ARG_NUMERO, id) }
        }
    }

    private lateinit var hote: FrameLayout
    private lateinit var liste: View
    private var lecteur: LecteurMagazine? = null
    private var retour: OnBackPressedCallback? = null

    /** L'action de chaque numéro de la liste : « Lire » ou « Télécharger ». */
    private val actions = HashMap<String, TextView>()

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, etat: Bundle?
    ): View {
        hote = FrameLayout(requireContext()).apply {
            setBackgroundColor(Color.parseColor(Matiere.FOND))
        }
        liste = construireLaListe()
        hote.addView(liste)
        retour = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                if (lecteur?.reculer() != true) fermerLeLecteur()
            }
        }.also {
            requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, it)
        }
        // Le numéro demandé par l'accueil : on fait ce que ferait le doigt
        // sur sa ligne, une fois la vue en place. Téléchargé, il s'ouvre ;
        // sinon la carte montre l'avancée du téléchargement puis l'ouvre.
        if (etat == null) arguments?.getString(ARG_NUMERO)?.let { id ->
            hote.post { if (isAdded) actions[id]?.performClick() }
        }
        return hote
    }

    override fun onDestroyView() {
        lecteur?.liberer()
        lecteur = null
        super.onDestroyView()
    }

    // ----------------------------------------------------------------- liste

    private fun construireLaListe(): View {
        val colonne = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }
        colonne.addView(TextView(requireContext()).apply {
            text = getString(R.string.mag_intro)
            textSize = 14f
            setTextColor(Color.parseColor("#5D4037"))
            setLineSpacing(0f, 1.15f)
        })
        colonne.addView(espace(dp(14)))
        val numeros = Magazine.numeros(requireContext())
        if (numeros.isEmpty()) {
            colonne.addView(TextView(requireContext()).apply {
                text = getString(R.string.mag_illisible)
                textSize = 15f
                setTextColor(Color.parseColor("#1C1C1C"))
            })
        }
        for (n in numeros) {
            colonne.addView(carte(n))
            colonne.addView(espace(dp(12)))
        }
        colonne.addView(TextView(requireContext()).apply {
            text = getString(R.string.mag_sur_le_site)
            textSize = 14f
            setTextColor(Color.parseColor("#1976D2"))
            setPadding(dp(4), dp(8), dp(4), dp(8))
            minHeight = dp(48)
            gravity = Gravity.CENTER_VERTICAL
            isClickable = true
            setOnClickListener {
                Magazine.ouvrir(requireContext(), "https://famibelle.github.io/LuxKeyb/magazine.html")
            }
        })
        LargeurLecture.borner(colonne)   // sur tablette, la colonne de lecture reste lisible
        return ScrollView(requireContext()).apply {
            isFillViewport = true
            addView(colonne)
        }
    }

    private fun espace(hauteur: Int) = View(requireContext()).apply {
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, hauteur)
    }

    private fun carte(n: Magazine.Numero): View {
        val ctx = requireContext()
        val action = TextView(ctx)
        val ligne = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(16).toFloat()
            }
            setPadding(dp(14), dp(14), dp(14), dp(14))
            contentDescription = n.annonce()
        }
        ligne.addView(ImageView(ctx).apply {
            setImageBitmap(Magazine.couverture(ctx, n))
            scaleType = ImageView.ScaleType.FIT_CENTER
            layoutParams = LinearLayout.LayoutParams(dp(72), dp(102)).apply {
                rightMargin = dp(14)
            }
        })
        val texte = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        texte.addView(TextView(ctx).apply {
            text = n.niveau
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#5D4037"))
            background = GradientDrawable().apply {
                setColor(Color.parseColor(Matiere.PAPIER))
                cornerRadius = dp(8).toFloat()
                setStroke(dp(1), Color.parseColor("#D8CCB8"))
            }
            setPadding(dp(8), dp(3), dp(8), dp(3))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            )
        })
        texte.addView(TextView(ctx).apply {
            text = n.titre
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1C1C1C"))
            setPadding(0, dp(6), 0, 0)
        })
        texte.addView(TextView(ctx).apply {
            text = n.sousTitre()
            textSize = 14f
            setTextColor(Color.parseColor("#6B6B6B"))
        })
        texte.addView(action.apply {
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(10), 0, 0)
            minHeight = dp(48)
            gravity = Gravity.CENTER_VERTICAL
            isClickable = true
        })
        ligne.addView(texte)
        rafraichir(action, n)
        actions[n.id] = action
        return ligne
    }

    /** L'action de la carte dit toujours l'état du numéro : lire, ou le faire venir. */
    private fun rafraichir(action: TextView, n: Magazine.Numero) {
        val ici = Magazine.estTelecharge(requireContext(), n)
        action.text = getString(if (ici) R.string.mag_lire else R.string.mag_telecharger)
        action.setTextColor(Color.parseColor(if (ici) "#2E7D32" else "#1976D2"))
        action.setOnClickListener {
            if (Magazine.estTelecharge(requireContext(), n)) ouvrirLeLecteur(n)
            else telecharger(action, n)
        }
    }

    private fun telecharger(action: TextView, n: Magazine.Numero) {
        action.setOnClickListener(null)
        action.setTextColor(Color.parseColor("#6B6B6B"))
        action.text = getString(R.string.mag_en_cours, 0)
        Thread {
            val fini = Magazine.telecharger(requireContext(), n) { recus, total ->
                val part = if (total > 0) (100 * recus / total).toInt() else 0
                action.post { action.text = getString(R.string.mag_en_cours, part) }
            }
            action.post {
                if (!isAdded) return@post
                if (fini) { rafraichir(action, n); ouvrirLeLecteur(n) }
                else {
                    action.text = getString(R.string.mag_echec)
                    action.setTextColor(Color.parseColor("#E53935"))
                    action.postDelayed({ if (isAdded) rafraichir(action, n) }, 3000)
                }
            }
        }.start()
    }

    // --------------------------------------------------------------- lecteur

    /** Le bandeau de la feuille qui nous héberge, s'il y en a une. */
    private fun entete(): View? =
        (parentFragment as? com.example.kreyolkeyboard.SettingsActivity.SheetFragment)?.entete

    private fun ouvrirLeLecteur(n: Magazine.Numero) {
        if (lecteur != null) return
        val vue = LecteurMagazine(requireContext(), n) { fermerLeLecteur() }
        lecteur = vue
        // Le lecteur porte déjà le titre du numéro et sa croix : deux bandeaux
        // l'un sur l'autre diraient deux fois la même chose et mangeraient le
        // haut d'une page. C'est lui qui s'écarte alors des barres système.
        entete()?.visibility = View.GONE
        liste.visibility = View.GONE
        hote.addView(vue, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))
        retour?.isEnabled = true
    }

    private fun fermerLeLecteur() {
        val vue = lecteur ?: return
        hote.removeView(vue)
        vue.liberer()
        lecteur = null
        entete()?.visibility = View.VISIBLE
        liste.visibility = View.VISIBLE
        retour?.isEnabled = false
    }
}
