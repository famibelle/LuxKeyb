package com.example.kreyolkeyboard.carnet

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import android.widget.FrameLayout
import com.example.kreyolkeyboard.VisiteGuidee
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/**
 * Le jackpot de maîtrise dans les révisions : la pastille quand un mot passe
 * « acquis », puis la ligne du bilan. Ne tourne qu'avec
 * `-Pplanche=<dossier> -PplancheCarnet`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureJackpotTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    private fun capturer(v: View, nom: String) {
        v.measure(View.MeasureSpec.makeMeasureSpec(v.width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(v.height, View.MeasureSpec.EXACTLY))
        v.layout(v.left, v.top, v.right, v.bottom)
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "jackpot").mkdirs()
        File(dossier, "jackpot/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun jackpot() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        Carnet.vider(ctx)
        listOf("Hond", "Kaz").forEach { Carnet.ajouter(ctx, it, JeuCarte.WUERTPLAZ) }
        repeat(Widderhuelen.BOITE_ACQUISE - 1) { Carnet.noter(ctx, "Hond", Verdict.EXACT, aujourdHui = 100 + it) }
        val paquet = Carnet.cartes(ctx).sortedBy { it.forme }.map { CarteCarnet.contenu(ctx, it) }

        val activite = Robolectric.buildActivity(Activity::class.java).setup().get()
        val hote = FrameLayout(activite)
        activite.setContentView(hote)
        val looper = shadowOf(Looper.getMainLooper())
        looper.idleFor(Duration.ofMillis(300))
        val session = SessionWidderhuelen(paquet)
        val vue = VueWidderhuelen(
            hote, paquet, emptyList(),
            surNotation = { forme, verdict ->
                Carnet.noter(ctx, forme, verdict).also { if (it) Carnet.recompenserLaMaitrise(ctx, forme) }
            },
            surFin = {},
            session = session
        )
        vue.ouvrir()
        looper.idleFor(Duration.ofMillis(1_000))
        val noter = VueWidderhuelen::class.java.getDeclaredMethod("noter", QuestionRevision::class.java, Verdict::class.java)
            .apply { isAccessible = true }
        // Animations réduites : la pastille reste posée, sans s'envoler, le temps de la photo.
        android.provider.Settings.Global.putFloat(ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        noter.invoke(vue, session.courante, Verdict.EXACT)
        looper.idleFor(Duration.ofMillis(300))
        capturer(activite.window.decorView, "1_jackpot.png")
        looper.idleFor(Duration.ofMillis(3_000))
        noter.invoke(vue, session.courante, Verdict.EXACT)
        looper.idleFor(Duration.ofMillis(3_000))
        capturer(activite.window.decorView, "2_bilan.png")
    }
}
