package com.example.kreyolkeyboard.carnet

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.Calendar

/**
 * Les cartes du numéro des magazines, dessinées par le code de l'application.
 * Pas un test de l'appli : à copier dans android_keyboard/app/src/test/java/com/example/kreyolkeyboard/carnet/, puis
 *
 *     MAGAZINE_CARTES=/dossier MAGAZINE_MOTS=Hummer:WUERTPLAZ,Safe:KRAIZWUERT ./gradlew :app:testDebugUnitTest --tests '*CartesDuNumeroTest*'
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CartesDuNumeroTest {
    @Test
    fun cartes() {
        val dossier = System.getenv("MAGAZINE_CARTES")
        assumeTrue(dossier != null)
        val ctx = RuntimeEnvironment.getApplication()
        Carnet.vider(ctx); Carnet.basculeDesLieux(ctx); Carnet.basculeDeLaGrille(ctx)
        // Le jour où la carte est gagnée : il donne sa saison. MAGAZINE_JOUR=2027-01-10 pour une carte d'hiver.
        val (an, mois, j) = (System.getenv("MAGAZINE_JOUR") ?: "2027-04-10").split('-').map { it.toInt() }
        val jour = Calendar.getInstance().apply { set(an, mois - 1, j, 12, 0, 0) }.timeInMillis
        // Les rangs, donc la rareté, ne sont lus que pour les cartes du carnet : on les gagne d'abord.
        System.getenv("MAGAZINE_MOTS")!!.split(',').forEach { m -> m.split(':').let { Carnet.ajouter(ctx, it[0], JeuCarte.valueOf(it[1])) } }
        Carnet.preparer(ctx)
        System.getenv("MAGAZINE_MOTS")!!.split(',').forEachIndexed { i, m ->
            val (mot, jeu) = m.split(':')
            val contenu = CarteCarnet.contenu(ctx, CarteMot(mot, jour, 1, i + 1, setOf(JeuCarte.valueOf(jeu))))
            println("CARTE $mot | ${contenu.rarete} | rang ${contenu.rang} | ${Lieu.de(contenu.blason)} | ${contenu.glose} | ${contenu.exemple}")
            val v = CarteCarnet.complete(ctx, contenu).also { (it as? CarteOrnee)?.enTheatre() }
            v.measure(View.MeasureSpec.makeMeasureSpec(1200, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
            v.layout(0, 0, v.measuredWidth, v.measuredHeight)
            val b = Bitmap.createBitmap(v.measuredWidth, v.measuredHeight, Bitmap.Config.ARGB_8888)
            v.draw(Canvas(b))
            File(dossier!!, "$mot.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
