package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import com.example.kreyolkeyboard.Matiere

/**
 * Le voyage en une bande, pour « Mäi Lëtzebuergesch » (74.7.0).
 *
 * La carte entière est un écran à elle seule : trente-six jalons sur six
 * régions, qu'on parcourt du pouce. Ici on n'en montre que les abords du
 * niveau en cours, assez pour reconnaître où l'on en est et donner envie
 * d'ouvrir. Toucher la bande mène à la carte, qui n'a pas changé.
 *
 * Rien n'est lu dans les préférences par la vue : le nombre d'étoiles et le
 * rang lui sont posés, comme [VueChemin] le fait déjà.
 */
class ApercuChemin(context: Context) : View(context) {

    /** Les jalons montrés, du plus ancien au plus récent. */
    class Jalon(val numero: Int, val etoiles: Int, val ouvert: Boolean, val actuel: Boolean)

    var jalons: List<Jalon> = emptyList()
        set(valeur) { field = valeur; invalidate() }

    /** Le nom de la région du niveau en cours, sur son panneau de bois. */
    var region: String = ""
        set(valeur) { field = valeur; invalidate() }

    private val d = resources.displayMetrics.density
    private val encre = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trait = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onMeasure(largeur: Int, hauteur: Int) {
        setMeasuredDimension(
            MeasureSpec.getSize(largeur),
            (112 * d).toInt()
        )
    }

    override fun onDraw(canvas: Canvas) {
        val jalons = jalons.ifEmpty { return }
        val h = height.toFloat()
        val marge = 18f * d
        val pas = (width - 2 * marge) / (jalons.size - 1).coerceAtLeast(1)
        val y = h * 0.56f

        // Le fond du pays : le même jaune pâle que la carte entière.
        encre.color = Color.parseColor("#FBF3DC")
        canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), h), 12f * d, 12f * d, encre)

        // Le chemin pointillé, d'un jalon au suivant.
        trait.color = Matiere.couleur(Matiere.BOIS_BORD)
        trait.alpha = 110
        for (i in 0 until jalons.size - 1) {
            val x1 = marge + i * pas
            var x = x1 + 16f * d
            while (x < x1 + pas - 16f * d) {
                canvas.drawCircle(x, y, 2.2f * d, trait)
                x += 9f * d
            }
        }

        jalons.forEachIndexed { i, jalon ->
            val x = marge + i * pas
            val r = if (jalon.actuel) 22f * d else 16f * d
            encre.color = when {
                jalon.actuel -> Matiere.couleur(Matiere.BOIS)
                jalon.ouvert -> Color.parseColor("#EDE3C8")
                else -> Color.parseColor("#E4DECD")
            }
            // L'épaisseur du jeton, comme une pièce posée.
            encre.alpha = 255
            canvas.drawCircle(x, y + 2.5f * d, r, Paint(encre).apply {
                color = Matiere.couleur(Matiere.BOIS_BORD); alpha = if (jalon.actuel) 200 else 90
            })
            canvas.drawCircle(x, y, r, encre)

            if (jalon.actuel) {
                encre.color = Matiere.couleur(Matiere.ENCRE_BOIS)
                encre.textSize = 17f * d
                encre.textAlign = Paint.Align.CENTER
                encre.isFakeBoldText = true
                canvas.drawText("${jalon.numero}", x, y + 6f * d, encre)
                // Ses étoiles, sous le jeton.
                encre.textSize = 13f * d
                encre.isFakeBoldText = false
                canvas.drawText(
                    "★".repeat(jalon.etoiles) + "☆".repeat(3 - jalon.etoiles),
                    x, y + r + 16f * d, encre
                )
            } else if (jalon.etoiles > 0) {
                encre.color = Matiere.couleur(Matiere.BOIS_BORD)
                encre.textSize = 11f * d
                encre.textAlign = Paint.Align.CENTER
                canvas.drawText("★${jalon.etoiles}", x, y + 4f * d, encre)
            }
        }

        // Le panneau de la région, planté au-dessus du jalon en cours.
        val courant = jalons.indexOfFirst { it.actuel }.takeIf { it >= 0 } ?: return
        if (region.isBlank()) return
        encre.textSize = 12f * d
        encre.isFakeBoldText = true
        encre.textAlign = Paint.Align.CENTER
        val largeurTexte = encre.measureText(region.uppercase())
        var x = marge + courant * pas
        val demi = largeurTexte / 2 + 12f * d
        x = x.coerceIn(demi + 4f * d, width - demi - 4f * d)
        val hautPanneau = 8f * d
        val basPanneau = hautPanneau + 24f * d
        encre.color = Matiere.couleur(Matiere.BOIS_BORD)
        canvas.drawRect(x - 2f * d, basPanneau, x + 2f * d, y - 14f * d, encre)
        encre.color = Matiere.couleur(Matiere.BOIS)
        canvas.drawRoundRect(
            RectF(x - demi, hautPanneau, x + demi, basPanneau), 4f * d, 4f * d, encre
        )
        encre.color = Matiere.couleur(Matiere.ENCRE_BOIS)
        canvas.drawText(region.uppercase(), x, basPanneau - 7f * d, encre)
    }
}
