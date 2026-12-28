package com.example.kreyolkeyboard.chemin

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

/**
 * Les bêtes volent-elles la tête la première ?
 *
 * La question n'est pas rhétorique : elles ont volé un quart de tour de
 * travers pendant une version entière, parce que la rotation à leur donner
 * avait été corrigée « à l'œil » sur une planche où rien ne disait dans quel
 * sens elles allaient. Un oiseau de profil, posé sur une forêt, se lit très
 * bien de travers.
 *
 * Le test enlève l'œil du circuit : il pose un martin-pêcheur dans quatre
 * directions connues, cherche les pixels de son bec, qui est de la seule
 * couleur presque noire du dessin, et vérifie que le bec est bien du côté où
 * la bête va. Toutes les bêtes partagent la convention ([Volants.cap], tête
 * vers les x croissants) : celle-ci répond pour les autres.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CapDesVolantsTest {

    @Test
    fun lesBetesVolentLaTetePremiere() {
        val d = RuntimeEnvironment.getApplication().resources.displayMetrics.density
        val volants = Volants(d)
        val cx = 100f
        val cy = 100f
        val directions = listOf(
            Triple("vers la droite", 1f, 0f),
            Triple("vers le bas", 0f, 1f),
            Triple("vers la gauche", -1f, 0f),
            Triple("vers le haut", 0f, -1f)
        )
        for ((nom, dx, dy) in directions) {
            val image = Bitmap.createBitmap(200, 200, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(image)
            canvas.drawColor(Color.WHITE)
            volants.martinPecheur(canvas, cx, cy, Volants.cap(dx, dy), 0.3f)

            var sommeX = 0.0
            var sommeY = 0.0
            var compte = 0
            for (y in 0 until image.height) {
                for (x in 0 until image.width) {
                    val p = image.getPixel(x, y)
                    // Le bec, #1F2529 : la seule encre presque noire du dessin.
                    if (Color.red(p) < 70 && Color.green(p) < 70 && Color.blue(p) < 70) {
                        sommeX += x
                        sommeY += y
                        compte++
                    }
                }
            }
            assertTrue("$nom : le bec du martin-pêcheur n'est pas dessiné", compte > 20)
            val becX = (sommeX / compte).toFloat()
            val becY = (sommeY / compte).toFloat()
            // Le bec est devant, et il n'est pas sur le côté.
            val devant = (becX - cx) * dx + (becY - cy) * dy
            val travers = abs((becX - cx) * dy - (becY - cy) * dx)
            assertTrue(
                "$nom : le bec est à ${becX - cx}, ${becY - cy} du corps, " +
                    "donc la bête ne vole pas la tête la première",
                devant > 6f && travers < devant / 2f
            )
        }
    }
}
