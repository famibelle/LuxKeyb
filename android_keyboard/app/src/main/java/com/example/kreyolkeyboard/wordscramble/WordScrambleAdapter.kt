package com.example.kreyolkeyboard.wordscramble

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.BaseAdapter
import android.widget.FrameLayout
import android.widget.TextView
import com.example.kreyolkeyboard.table.TableDeJeu

/** La hauteur d'une case, bord de la tuile compris (68.0.0). */
private const val HAUTEUR_CASE = 60f

/**
 * Les tuiles de bois sont posées un peu de travers, chacune à sa façon,
 * comme sorties d'un sac : un angle par place, toujours le même.
 */
private val PENTES = floatArrayOf(-4f, 3f, -2f, 4f, -3f)

private fun case(context: Context): Pair<FrameLayout, TextView> {
    val d = context.resources.displayMetrics.density
    val cadre = FrameLayout(context).apply {
        // Une tuile glissée sort de sa case : rien ne doit la rogner.
        clipChildren = false
        layoutParams = AbsListView.LayoutParams(AbsListView.LayoutParams.MATCH_PARENT, (HAUTEUR_CASE * d).toInt())
    }
    val lettre = TextView(context).apply {
        layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        )
        gravity = Gravity.CENTER
        // La face de la tuile s'arrête 3 dp au-dessus de son bord.
        setPadding(0, 0, 0, (3 * d).toInt())
        textSize = 26f
        setTypeface(null, Typeface.BOLD)
    }
    cadre.addView(lettre)
    return cadre to lettre
}

/**
 * Une case de la réponse plus étroite que la tuile de 52 dp (un mot de six
 * lettres et plus tient sur une rangée, 71.4.1) : elle garde la proportion
 * de la tuile, et sa lettre la moitié de sa largeur.
 */
private fun ajuster(cadre: FrameLayout, lettre: TextView, parent: ViewGroup?) {
    val largeur = (parent as? android.widget.GridView)?.columnWidth ?: return
    val d = cadre.resources.displayMetrics.density
    if (largeur <= 0 || largeur >= 52 * d) return
    cadre.layoutParams.height = minOf((HAUTEUR_CASE * d).toInt(), (largeur * 60f / 52f).toInt())
    lettre.textSize = (largeur / d) * 0.5f
}

/** L'angle de la tuile à la place [position] du mélange. */
fun penteDe(position: Int): Float = PENTES[position % PENTES.size]

/** Pose le bois sur la lettre ; un fond a ses marges, qui écraseraient celles de la lettre. */
private fun habiller(lettre: TextView, fond: android.graphics.drawable.Drawable) {
    val bas = lettre.paddingBottom
    lettre.background = fond
    lettre.setPadding(0, 0, 0, bas)
}

/**
 * Adaptateur pour afficher les lettres mélangées. La tuile de bois est la
 * lettre elle-même, et non son cadre : [brancher] la reçoit avec sa place
 * pour qu'on puisse la prendre et la glisser.
 */
class ScrambledLettersAdapter(
    private val context: Context,
    private var letters: List<Char>,
    private val brancher: (TextView, Int) -> Unit = { _, _ -> }
) : BaseAdapter() {
    
    private val selectedPositions = mutableSetOf<Int>()
    
    override fun getCount(): Int = letters.size
    
    override fun getItem(position: Int): Char = letters[position]
    
    override fun getItemId(position: Int): Long = position.toLong()
    
    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val (cadre, lettre) = case(context)
        if (selectedPositions.contains(position)) {
            // La lettre est partie dans la réponse : il reste sa place vide.
            cadre.background = TableDeJeu.creux(context)
            lettre.text = ""
            cadre.contentDescription = null
        } else {
            // Une tuile de bois, encre brune (8,02:1), un peu de travers.
            habiller(lettre, TableDeJeu.bois(context))
            lettre.text = letters[position].toString().uppercase()
            lettre.setTextColor(Color.parseColor(TableDeJeu.ENCRE_BOIS))
            lettre.rotation = penteDe(position)
            brancher(lettre, position)
        }
        return cadre
    }
    
    fun markAsSelected(position: Int) {
        selectedPositions.add(position)
        notifyDataSetChanged()
    }
    
    fun clearSelections() {
        selectedPositions.clear()
        notifyDataSetChanged()
    }
    
    fun updateLetters(newLetters: List<Char>) {
        letters = newLetters
        selectedPositions.clear()
        notifyDataSetChanged()
    }
}

/**
 * Adaptateur pour afficher la réponse en construction
 */
class AnswerLettersAdapter(
    private val context: Context,
    private var letters: List<Char?>,
    /** Les cases dont la lettre est donnée d'avance : gravée dans son creux, elle ne se retire pas. */
    private val donnees: Set<Int> = emptySet(),
    /** Reçoit chaque tuile posée par le joueur, avec sa case, pour la rendre glissable. */
    private val brancher: (TextView, Int) -> Unit = { _, _ -> }
) : BaseAdapter() {

    /** Le mot est trouvé (71.4.0) : les tuiles posées passent au vert pâle. */
    var juste = false
        set(valeur) { field = valeur; notifyDataSetChanged() }
    
    override fun getCount(): Int = letters.size
    
    override fun getItem(position: Int): Char? = letters[position]
    
    override fun getItemId(position: Int): Long = position.toLong()
    
    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val (cadre, lettre) = case(context)
        ajuster(cadre, lettre, parent)
        val letter = letters[position]
        when {
            // Le blanc qui finit la rangée d'un mot court, dans une expression.
            letter == ' ' -> lettre.text = ""
            // Donnée d'avance : gravée dans le creux (6,57:1).
            letter != null && position in donnees -> {
                cadre.background = TableDeJeu.creux(context)
                lettre.text = letter.toString().uppercase()
                lettre.setTextColor(Color.parseColor(TableDeJeu.GRAVEE))
            }
            // Le mot trouvé : vert pâle, encre vert foncé (5,85:1).
            letter != null && juste -> {
                cadre.background = TableDeJeu.tuile(context, Color.parseColor("#C8E6C9"))
                lettre.text = letter.toString().uppercase()
                lettre.setTextColor(Color.parseColor("#1B5E20"))
            }
            // Posée par le joueur : la tuile de bois, droite cette fois.
            letter != null -> {
                habiller(lettre, TableDeJeu.bois(context))
                lettre.text = letter.toString().uppercase()
                lettre.setTextColor(Color.parseColor(TableDeJeu.ENCRE_BOIS))
                brancher(lettre, position)
            }
            else -> cadre.background = TableDeJeu.creux(context)
        }
        return cadre
    }
    
    fun updateLetters(newLetters: List<Char?>) {
        letters = newLetters
        notifyDataSetChanged()
    }
}
