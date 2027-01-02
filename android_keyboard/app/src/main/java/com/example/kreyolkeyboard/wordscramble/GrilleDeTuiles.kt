package com.example.kreyolkeyboard.wordscramble

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.widget.GridView
import android.widget.ListAdapter

/**
 * Les tuiles de Wuertmix, en rangées centrées. Une GridView n'a que des
 * colonnes égales : elle ne sait ni séparer deux mots d'un blanc, ni centrer
 * une rangée plus courte. Celle-ci garde d'elle les clics, le clavier et
 * TalkBack, et place ses cases d'après [disposer], qui reçoit la largeur en
 * dp. Sa hauteur suit.
 *
 * Quand la réponse a plusieurs mots, chacun est posé sur sa plaque claire :
 * on voit où il commence et où il finit, même après un retour à la ligne. Un
 * mot seul n'en a pas.
 */
@SuppressLint("ViewConstructor")
class GrilleDeTuiles(context: Context) : GridView(context) {

    /** La disposition voulue, pour une largeur en dp. */
    var disposer: (Float) -> MiseEnPage.Disposition = { MiseEnPage.disposer(emptyList(), it) }
        set(valeur) { field = valeur; requestLayout() }

    /** La largeur d'une case, en dp. */
    var largeurCase = MiseEnPage.CASE
        private set

    private var disposition = MiseEnPage.disposer(emptyList(), 0f)
    private val d = resources.displayMetrics.density
    private val plaques = mutableListOf<RectF>()
    private val fond = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val bord = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = d
        color = Color.parseColor("#C9D8EC")
    }

    init {
        stretchMode = NO_STRETCH
        columnWidth = 1
        clipChildren = false
        clipToPadding = false
    }

    /** Toutes les cases en une rangée, aux yeux de la GridView : elle les crée toutes. */
    override fun setAdapter(adapter: ListAdapter?) {
        super.setAdapter(adapter)
        numColumns = (adapter?.count ?: 0).coerceAtLeast(1)
    }

    private fun hauteurCase() = disposition.case * 60f / 52f * d
    private fun debord() = if (disposition.plaques) MiseEnPage.PLAQUE * d else 0f
    private fun entreRangees() = 8 * d + 2 * debord()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        disposition = disposer(MeasureSpec.getSize(widthMeasureSpec) / d)
        if (disposition.case != largeurCase) {
            largeurCase = disposition.case
            // La taille des lettres en dépend : les cases se refont.
            invalidateViews()
        }
        val n = disposition.rangees.size
        val hauteur = n * hauteurCase() + (n - 1).coerceAtLeast(0) * entreRangees() + 2 * debord()
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(kotlin.math.ceil(hauteur).toInt(), MeasureSpec.EXACTLY))
    }

    /** La GridView crée ses cases ; on les met ensuite à leur place. */
    override fun layoutChildren() {
        super.layoutChildren()
        plaques.clear()
        val large = (disposition.case * d).toInt()
        val haut = hauteurCase().toInt()
        val mesureL = MeasureSpec.makeMeasureSpec(large, MeasureSpec.EXACTLY)
        val mesureH = MeasureSpec.makeMeasureSpec(haut, MeasureSpec.EXACTLY)
        var i = 0
        var y = debord()
        for (rangee in disposition.rangees) {
            var x = (width - disposition.largeur(rangee) * d) / 2f
            for (mot in rangee) {
                val debut = x
                repeat(mot) { k ->
                    val case = getChildAt(i++) ?: return
                    val gauche = (debut + k * (disposition.case + disposition.ecart) * d).toInt()
                    case.measure(mesureL, mesureH)
                    case.layout(gauche, y.toInt(), gauche + large, y.toInt() + haut)
                }
                val fin = debut + (mot * disposition.case + (mot - 1) * disposition.ecart) * d
                if (disposition.plaques) plaques += RectF(
                    debut - debord(), y - debord(), fin + debord(), y + haut + debord()
                )
                x = fin + disposition.blanc * d
            }
            y += hauteurCase() + entreRangees()
        }
    }

    /** Les plaques des mots, sous les cases. */
    override fun dispatchDraw(canvas: Canvas) {
        val rayon = 10 * d
        plaques.forEach {
            canvas.drawRoundRect(it, rayon, rayon, fond)
            canvas.drawRoundRect(it, rayon, rayon, bord)
        }
        super.dispatchDraw(canvas)
    }
}
