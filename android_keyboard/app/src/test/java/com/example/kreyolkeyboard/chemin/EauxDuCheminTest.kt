package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.hypot

/**
 * L'eau, les ponts et le ciel de la carte du voyage, tels que le
 * propriétaire les a demandés le 1er janvier 2027 : neuf ponts d'équerre,
 * rien de blanc sur les arbres, et une lune qui fait le jour.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h923dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EauxDuCheminTest {

    private val ctx: Context = RuntimeEnvironment.getApplication()

    @Before
    fun cielNeuf() {
        ctx.getSharedPreferences("ciel_du_chemin", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun rendreLHeure() {
        Nuit.maintenant = { Calendar.getInstance() }
    }

    private fun ilEst(mois: Int, jour: Int, heure: Int, minute: Int = 0) {
        Nuit.maintenant = {
            Calendar.getInstance().apply {
                set(2027, mois - 1, jour, heure, minute, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
    }

    private fun carte(largeur: Int) = VueChemin(ctx).apply {
        measure(
            View.MeasureSpec.makeMeasureSpec(largeur, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        layout(0, 0, measuredWidth, measuredHeight)
    }

    /** Neuf ponts, tous d'équerre, et aucun croisement sans pont, du petit téléphone à la tablette. */
    @Test
    fun neufPontsDEquerre() {
        for (largeur in intArrayOf(320, 360, 411, 480, 600, 800, 1280)) {
            val carte = carte(largeur)
            val eaux = carte.eaux
            assertEquals("ponts à $largeur dp", 9, eaux.fils.values.sumOf { it.ponts.size })
            val p = FloatArray(4)
            for ((region, fil) in eaux.fils) {
                for (pont in fil.ponts) {
                    fil.lire(fil.distanceAuPlusPres(pont.x, pont.y), 0f, p)
                    val angle = Math.toDegrees(
                        acos(abs(p[2] * pont.versX + p[3] * pont.versY).toDouble().coerceAtMost(1.0))
                    )
                    assertTrue("pont de la région $region à $largeur dp : $angle°", angle > 84)
                    assertEquals("le pont n'est pas sur la route", carte.xDuChemin(pont.y), pont.x, 1f)
                    val jeton = Chemin.NIVEAUX.indices.minOf {
                        hypot(carte.centreX(it) - pont.x, carte.centreY(it) - pont.y)
                    }
                    assertTrue("un pont sous un jeton à $largeur dp ($jeton)", jeton > 23 + 15)
                }
                var croisements = 0
                var avant = 0f
                for (i in 0 until fil.taille) {
                    if (fil.y(i) < 0 || fil.y(i) > carte.centreY(0)) { avant = 0f; continue }
                    val ecart = fil.x(i) - carte.xDuChemin(fil.y(i))
                    if (avant != 0f && (ecart > 0) != (avant > 0)) croisements++
                    avant = ecart
                }
                assertEquals("croisements de la région $region à $largeur dp", fil.ponts.size, croisements)
                if (region != 3) for (i in Chemin.NIVEAUX.indices) assertTrue(
                    "l'eau passe sous le jeton ${i + 1} à $largeur dp",
                    fil.ecart(carte.centreX(i), carte.centreY(i)) > 23 + eaux.largeurDe(region) / 2
                )
            }
        }
    }

    /** Ce qui vit sur l'eau reste sur l'eau : rien ne se peint hors du lit. */
    @Test
    fun rienNeSortDuLit() {
        val carte = carte(411)
        val vie = VieDeLEau(1f)
        val image = Bitmap.createBitmap(carte.width, carte.height, Bitmap.Config.ARGB_8888)
        // Au calme, puis penché d'un côté et de l'autre, avec la houle d'une secousse.
        for ((temps, vent) in listOf(0f to 0f, 7f to 1f, 31f to 0f, 31f to -1f, 122f to 1f, 300f to 0f, 300f to -1f)) {
            image.eraseColor(Color.TRANSPARENT)
            vie.dessiner(
                Canvas(image), carte.eaux, temps, temps, false, 0f, carte.height.toFloat(), vent, abs(vent)
            )
            val points = IntArray(image.width * image.height)
            image.getPixels(points, 0, image.width, 0, 0, image.width, image.height)
            var peints = 0
            for (i in points.indices step 7) {
                if (Color.alpha(points[i]) < 40) continue
                peints++
                val x = (i % image.width).toFloat()
                val y = (i / image.width).toFloat()
                assertTrue("de l'eau vive hors de l'eau en ($x, $y) à $temps s", carte.surLEau(x, y, 6f))
            }
            assertTrue("rien ne vit sur l'eau", peints > 50)
        }
    }

    /** Aucune carte cachée ne s'est perdue quand les rivières ont changé de lit. */
    @Test
    @Suppress("UNCHECKED_CAST")
    fun toutesLesCachettesSontPosees() {
        for (largeur in intArrayOf(320, 360, 411, 480, 600, 800)) {
            val carte = carte(largeur)
            val vie = VieDuChemin(ctx)
            vie.carte = carte
            vie.layout(0, 0, largeur, 900)
            VieDuChemin::class.java.getDeclaredMethod("poser", VueChemin::class.java)
                .apply { isAccessible = true }.invoke(vie, carte)
            val posees = VieDuChemin::class.java.getDeclaredField("posees")
                .apply { isAccessible = true }.get(vie) as Map<String, android.graphics.PointF>
            val perdues = Trouvailles.CACHETTES.map { it.id } - posees.keys
            assertTrue("cachettes perdues à $largeur dp : $perdues", perdues.isEmpty())
            for (c in Trouvailles.CACHETTES) if (c.pose == Trouvailles.Pose.EAU) {
                val p = posees.getValue(c.id)
                assertTrue("${c.id} n'est plus dans l'eau", carte.surLEau(p.x, p.y, 0f))
            }
        }
    }

    /** Toucher la lune fait le jour jusqu'au lever, puis l'heure reprend la main. */
    @Test
    fun leChoixTientJusquALaBascule() {
        ilEst(1, 1, 20)
        assertTrue(Ciel.ilFaitNuit(ctx))
        assertNotNull(Ciel.basculer(ctx))
        assertFalse("la lune touchée n'a pas fait le jour", Ciel.ilFaitNuit(ctx))
        ilEst(1, 2, 3); assertFalse("le choix n'a pas tenu la nuit", Ciel.ilFaitNuit(ctx))
        ilEst(1, 2, 12); assertFalse(Ciel.ilFaitNuit(ctx))
        ilEst(1, 2, 20); assertTrue("le choix a survécu à sa bascule", Ciel.ilFaitNuit(ctx))
        // En plein jour, le soleil fait la nuit ; touchée, la lune rend l'heure.
        ilEst(1, 3, 12)
        assertNotNull(Ciel.basculer(ctx)); assertTrue(Ciel.ilFaitNuit(ctx))
        assertNull(Ciel.basculer(ctx)); assertFalse(Ciel.ilFaitNuit(ctx))
        // Une horloge reculée n'enferme personne dans son choix.
        ilEst(6, 1, 12); Ciel.basculer(ctx)
        ilEst(1, 1, 12); assertFalse(Ciel.ilFaitNuit(ctx))
    }

    /** La lune de l'icône est celle du ciel, à une dizaine d'heures près. */
    @Test
    fun laPhaseDeLaLune() {
        fun instant(a: Int, m: Int, j: Int, h: Int, min: Int) =
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear(); set(a, m - 1, j, h, min)
            }.timeInMillis
        // Nouvelles et pleines lunes connues (UTC).
        for ((t, attendue) in listOf(
            instant(2024, 4, 8, 18, 21) to 0f, instant(2024, 9, 18, 2, 34) to .5f,
            instant(2025, 3, 14, 6, 55) to .5f, instant(2026, 8, 12, 17, 37) to 0f
        )) {
            val ecart = abs(Ciel.lune(t) - attendue).let { minOf(it, 1f - it) }
            assertTrue("phase fausse de $ecart", ecart < .014f)
        }
    }
}
