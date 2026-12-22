// Rendu des décors des cartes pour le magazine. À copier dans app/src/test/java/com/example/kreyolkeyboard/carnet/,
// puis : ./gradlew :app:testDebugUnitTest --tests '*DecorsMagazineTest*' -Pplanche=<dossier>
// Les images gardées ici sont coupées à 88,4 % de la hauteur, au-dessus du plancher.
package com.example.kreyolkeyboard.carnet

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DecorsMagazineTest {
    @Test
    fun decors() {
        val dossier = File(System.getProperty("planche")!!).apply { mkdirs() }
        val zone = Ornement.FENETRE
        val echelle = 8f
        val decoupe = android.graphics.Path().apply { addRect(zone, android.graphics.Path.Direction.CW) }
        for (lieu in Lieu.values()) for (rarete in Rarete.values()) {
            val motif = Motif("Bréck", rarete, zone, Blasonnement(champ = lieu.champ(), lieu = lieu)).apply { profondeur = true }
            val b = Bitmap.createBitmap((zone.width() * echelle).toInt(), (zone.height() * echelle).toInt(), Bitmap.Config.ARGB_8888)
            val c = Canvas(b)
            c.scale(echelle, echelle); c.translate(-zone.left, -zone.top)
            motif.peindre(c, Paint(Paint.ANTI_ALIAS_FLAG), 0f, decoupe, echelle, avecIris = false, avecSujet = false, regardX = 0f, regardY = 0f)
            File(dossier, "${lieu.name.lowercase()}_${rarete.name.lowercase()}.jpg").outputStream().use { b.compress(Bitmap.CompressFormat.JPEG, 93, it) }
            b.recycle()
        }
    }
}
