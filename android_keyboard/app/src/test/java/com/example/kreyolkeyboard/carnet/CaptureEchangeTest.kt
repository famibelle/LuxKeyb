package com.example.kreyolkeyboard.carnet

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import com.example.kreyolkeyboard.VisiteGuidee
import org.json.JSONObject
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowAlertDialog
import org.robolectric.shadows.ShadowToast
import java.io.File

/**
 * L'échange d'une carte (version 3 de [Cession]), écran par écran, rendu par
 * le vrai [CarnetFragment] dans un téléphone de 360 × 800 dp. Ne tourne
 * qu'avec `-Pplanche=<dossier> -PplancheEchange`.
 *
 * Seul l'écran du scanner manque : c'est l'appareil photo, que Robolectric
 * n'a pas.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureEchangeTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }
    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    private fun attendre(fois: Int = 40) {
        repeat(fois) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(150)
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    /** Fait passer [ms] millisecondes d'horloge : la visite attend la carte posée par des délais. */
    private fun laisserPasser(ms: Long) {
        repeat((ms / 100).toInt()) { shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(100)) }
    }

    private val l = 720
    private val h = 1600

    private fun rendre(v: View): Bitmap {
        v.measure(View.MeasureSpec.makeMeasureSpec(l, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        v.layout(0, 0, l, h)
        return Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888).also { v.draw(Canvas(it)) }
    }

    private fun ecrire(b: Bitmap, nom: String) {
        File(dossier, nom).outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** Une boîte de dialogue posée au milieu de l'écran [fond], assombri comme sur le téléphone. */
    private fun avecDialogue(fond: Bitmap, dialogue: AlertDialog): Bitmap {
        val v = dialogue.window!!.decorView
        val largeur = l - 2 * 48
        v.measure(View.MeasureSpec.makeMeasureSpec(largeur, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.AT_MOST))
        v.layout(0, 0, v.measuredWidth, v.measuredHeight)
        val b = fond.copy(Bitmap.Config.ARGB_8888, true)
        val c = Canvas(b)
        c.drawColor(Color.argb(150, 0, 0, 0))
        c.save()
        c.translate(48f, (h - v.measuredHeight) / 2f)
        v.draw(c)
        c.restore()
        return b
    }

    private fun remplir() {
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        Carnet.vider(ctx)
        Carnet.basculeDesLieux(ctx)
        Carnet.basculeDeLaGrille(ctx)
        val grilles = JSONObject(File("src/main/assets/luxemburgish_chassecroise.json").readText()).getJSONArray("grilles")
        for (g in 0 until 3) {
            val mots = grilles.getJSONObject(g).getJSONArray("mots")
            for (i in 0 until mots.length()) Carnet.ajouter(ctx, mots.getJSONObject(i).getString("f"), JeuCarte.WUERTPLAZ)
        }
    }

    private fun ouvrir(): CarnetFragment {
        val activite = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val f = CarnetFragment()
        f.show(activite.supportFragmentManager, "carnet")
        attendre()
        return f
    }

    private fun appeler(f: CarnetFragment, nom: String, vararg args: Any) {
        CarnetFragment::class.java.declaredMethods.first { it.name == nom && it.parameterCount == args.size }
            .apply { isAccessible = true }.invoke(f, *args)
    }

    private fun ecran(f: CarnetFragment) = f.dialog!!.window!!.decorView

    private fun trouver(v: View, test: (View) -> Boolean): View? {
        if (test(v)) return v
        if (v is ViewGroup) for (i in 0 until v.childCount) trouver(v.getChildAt(i), test)?.let { return it }
        return null
    }

    private fun texteVisible(v: View, texte: String): View? {
        if (v is TextView && v.text.toString() == texte && v.isShown) return v
        if (v is ViewGroup) for (i in 0 until v.childCount) texteVisible(v.getChildAt(i), texte)?.let { return it }
        return null
    }

    @Test
    fun echange() {
        assumeTrue(dossier != null && System.getProperty("planche.echange") != null)
        dossier!!.mkdirs()
        remplir()

        // ---- Le téléphone qui donne
        var f = ouvrir()
        val c = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }.first { it.carte.forme.length in 4..8 }
        appeler(f, "montrerCarte", c, listOf(c))
        attendre()
        val carte = rendre(ecran(f))
        ecrire(carte, "echange_1_donneur_carte.png")

        appeler(f, "proposerCession", c)
        attendre(5)
        val confirmation = ShadowAlertDialog.getLatestAlertDialog() as AlertDialog
        ecrire(avecDialogue(carte, confirmation), "echange_2_donneur_confirmation.png")
        confirmation.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        attendre()
        ecrire(rendre(ecran(f)), "echange_3_donneur_code.png")

        val remise = Cession.remisesEnAttente(ctx).first()
        texteVisible(ecran(f), ctx.getString(com.example.kreyolkeyboard.R.string.remise_plus_tard))!!.performClick()
        attendre(10)
        ecrire(rendre(ecran(f)), "echange_4_donneur_bandeau.png")
        f.dismiss()
        attendre(5)

        // ---- Le téléphone qui reçoit : même appli, sans la remise en attente
        Cession.oublierRemise(ctx, remise.jeton)
        f = ouvrir()
        // « Recevoir » pose directement la question d'Android sur l'appareil
        // photo, puis ouvre le scanner. Cette question est une fenêtre du
        // système, que Robolectric ne dessine pas : on garde le carnet sur
        // lequel elle s'affiche.
        ecrire(rendre(ecran(f)), "echange_5_receveur_carnet.png")
        appeler(f, "recevoir", Cession.remise(remise))
        attendre(60)
        ecrire(rendre(ecran(f)), "echange_6_receveur_carte_recue.png")
        File(dossier, "echange_6_toast.txt").writeText(ShadowToast.getTextOfLatestToast() ?: "")
        f.dismiss()
        attendre(5)

        // ---- La bulle de la visite, et les trois temps de son animation
        f = ouvrir()
        appeler(f, "proposerVisite", VisiteGuidee.Sujet.DONNER_OU_RECEVOIR, false)
        laisserPasser(6000)
        ecrire(rendre(ecran(f)), "echange_7_visite_ceder.png")
        texteVisible(ecran(f), ctx.getString(com.example.kreyolkeyboard.R.string.visite_suivant))!!.performClick()
        laisserPasser(6500)
        ecrire(rendre(ecran(f)), "echange_8_visite_etapes.png")
        // Encore deux bulles : « Recevoir », puis « L'appareil photo ».
        repeat(2) {
            texteVisible(ecran(f), ctx.getString(com.example.kreyolkeyboard.R.string.visite_suivant))!!.performClick()
            laisserPasser(6500)
        }
        ecrire(rendre(ecran(f)), "echange_10_visite_camera.png")

        val anim = AnimationEchange(ctx)
        val champ = AnimationEchange::class.java.getDeclaredField("t").apply { isAccessible = true }
        val temps = listOf(0.30f, 0.52f, 0.90f)
        val largeur = 600
        val bande = Bitmap.createBitmap(largeur * temps.size, 300, Bitmap.Config.ARGB_8888)
        val cb = Canvas(bande)
        cb.drawColor(Color.WHITE)
        temps.forEachIndexed { i, t ->
            champ.setFloat(anim, t)
            anim.measure(View.MeasureSpec.makeMeasureSpec(largeur, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(300, View.MeasureSpec.AT_MOST))
            anim.layout(0, 0, largeur, anim.measuredHeight)
            cb.save()
            cb.translate((i * largeur).toFloat(), 20f)
            anim.draw(cb)
            cb.restore()
        }
        ecrire(bande, "echange_9_animation_trois_temps.png")
    }

    /**
     * L'écran de scan, celui de la bibliothèque, avec les réglages du carnet
     * ([CarnetFragment.lancerScan]). Robolectric n'a pas d'image de caméra :
     * le fond reste noir là où le téléphone montre ce qu'il voit.
     */
    @Test
    fun scanner() {
        assumeTrue(dossier != null && System.getProperty("planche.echange") != null)
        dossier!!.mkdirs()
        shadowOf(RuntimeEnvironment.getApplication()).grantPermissions(android.Manifest.permission.CAMERA)
        val options = com.journeyapps.barcodescanner.ScanOptions().apply {
            setDesiredBarcodeFormats(com.journeyapps.barcodescanner.ScanOptions.QR_CODE)
            setPrompt(ctx.getString(com.example.kreyolkeyboard.R.string.scan_invite))
            setBeepEnabled(false)
            setOrientationLocked(false)
        }
        val intention = com.journeyapps.barcodescanner.ScanContract().createIntent(ctx, options)
        val activite = Robolectric.buildActivity(com.journeyapps.barcodescanner.CaptureActivity::class.java, intention).setup().get()
        laisserPasser(2000)
        val racine = activite.window.decorView
        rendre(racine)
        // Sans caméra, l'aperçu n'a pas de taille et le viseur ne se dessine
        // pas : on lui donne celle d'une caméra en portrait, et le cadre que
        // la bibliothèque calcule pour un écran de 720 × 1600 (marge de 10 %,
        // carré centré).
        val apercu = trouver(racine) { it is com.journeyapps.barcodescanner.CameraPreview } as com.journeyapps.barcodescanner.CameraPreview
        val cp = com.journeyapps.barcodescanner.CameraPreview::class.java
        cp.getDeclaredField("framingRect").apply { isAccessible = true }.set(apercu, android.graphics.Rect(72, 512, 648, 1088))
        cp.getDeclaredField("previewSize").apply { isAccessible = true }.set(apercu, com.journeyapps.barcodescanner.Size(1080, 1920))
        val viseur = trouver(racine) { it is com.journeyapps.barcodescanner.ViewfinderView }!!
        val invite = trouver(racine) { it is TextView && it.isShown }!!
        // Le fond : ce que verrait la caméra (un montage), s'il est fourni.
        val montage = File(dossier, "scanner_fond.png")
        val b = if (montage.exists()) android.graphics.BitmapFactory.decodeFile(montage.path).copy(Bitmap.Config.ARGB_8888, true)
        else Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.BLACK) }
        val c = Canvas(b)
        // La ligne rouge clignote : son opacité avance d'un cran à chaque
        // image, à partir de zéro. Quatre images d'abord, pour la prendre allumée.
        val brouillon = Canvas(Bitmap.createBitmap(l, h, Bitmap.Config.ARGB_8888))
        repeat(4) { viseur.draw(brouillon) }
        for (v in listOf(viseur, invite)) {
            val pos = IntArray(2); v.getLocationInWindow(pos)
            c.save(); c.translate(pos[0].toFloat(), pos[1].toFloat()); v.draw(c); c.restore()
        }
        ecrire(b, "echange_scanner.png")
    }

    /**
     * L'appareil photo refusé : le message du premier refus (un toast, que
     * Robolectric ne dessine pas : son texte est écrit à côté), puis la
     * fenêtre des réglages, quand Android ne repose plus la question.
     */
    @Test
    fun refus() {
        assumeTrue(dossier != null && System.getProperty("planche.echange") != null)
        dossier!!.mkdirs()
        remplir()
        val f = ouvrir()
        val fond = rendre(ecran(f))
        ecrire(fond, "refus_0_carnet.png")
        val activite = f.requireActivity()
        shadowOf(activite.packageManager).setShouldShowRequestPermissionRationale(android.Manifest.permission.CAMERA, true)
        appeler(f, "refusCamera")
        attendre(3)
        File(dossier, "refus_1_toast.txt").writeText(ShadowToast.getTextOfLatestToast() ?: "")
        shadowOf(activite.packageManager).setShouldShowRequestPermissionRationale(android.Manifest.permission.CAMERA, false)
        appeler(f, "refusCamera")
        attendre(3)
        val reglages = ShadowAlertDialog.getLatestAlertDialog() as AlertDialog
        ecrire(avecDialogue(fond, reglages), "refus_2_reglages.png")
    }
}
