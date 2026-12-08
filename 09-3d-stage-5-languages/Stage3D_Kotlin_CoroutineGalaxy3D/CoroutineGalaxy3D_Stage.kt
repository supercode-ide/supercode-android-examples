import com.supercode.android.SuperCodeAndroid
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * SuperCode 3D Stage [Kotlin + Coroutines]:
 * 240-Star 3D Spiral Galaxy projected in real time via kotlinx.coroutines!
 * Touch to tilt the galaxy, tap Warp or Palette buttons below.
 */
data class Star3D(val radius: Float, val armOffset: Float, val y: Float, val speed: Float, val colorIdx: Int)

fun main() = runBlocking {
    SuperCodeAndroid.canvasInit(420, 620)
    var warp = 1.0f
    var paletteMode = 0
    var tiltX = 0.55f
    var spinY = 0.0f

    SuperCodeAndroid.addButton(1, "⚡ Warp")
    SuperCodeAndroid.addButton(2, "🎨 Theme")

    val rng = Random(2026)
    val stars = List(240) { i ->
        val arm = (i % 3) * (2.094395f)
        val r = 24f + (i / 240f) * 165f
        val y = (rng.nextFloat() - 0.5f) * (26f - r * 0.1f)
        Star3D(r, arm + r * 0.022f, y, 0.015f + (1f / (r * 0.2f + 1f)) * 0.05f, i % 4)
    }
    val palettes = arrayOf(
        arrayOf("#7F52FF", "#C084FC", "#38BDF8", "#F472B6"),
        arrayOf("#10B981", "#34D399", "#22D3EE", "#A3E635"),
        arrayOf("#F97316", "#FACC15", "#FB7185", "#FDE047")
    )

    println("[Kotlin Galaxy] 240 stars active with kotlinx.coroutines!")
    var frame = 0
    while (frame < 7200) {
        when (SuperCodeAndroid.pollButton()) {
            1 -> {
                warp = if (warp > 1.5f) 1.0f else 2.8f
                SuperCodeAndroid.vibrate(18)
            }
            2 -> {
                paletteMode = (paletteMode + 1) % 3
                SuperCodeAndroid.vibrate(18)
            }
        }
        if (SuperCodeAndroid.canvasTouchDown()) {
            val tx = SuperCodeAndroid.canvasTouchX().toFloat()
            val ty = SuperCodeAndroid.canvasTouchY().toFloat()
            tiltX = ((ty / 620f) - 0.5f) * 2.2f
            spinY += ((tx / 420f) - 0.5f) * 0.14f
        }
        spinY += 0.018f * warp
        val pal = palettes[paletteMode]
        val cX = cos(tiltX)
        val sX = sin(tiltX)

        SuperCodeAndroid.canvasClear("#050712")
        SuperCodeAndroid.canvasFillCircle(210f, 300f, 22f, pal[0])
        SuperCodeAndroid.canvasFillCircle(210f, 300f, 10f, "#FFFFFF")

        for (s in stars) {
            val angle = s.armOffset + spinY * (1f + s.speed * 8f)
            val x3 = cos(angle) * s.radius
            val z3 = sin(angle) * s.radius
            val ry = s.y * cX - z3 * sX
            val rz = s.y * sX + z3 * cX
            val persp = 360f / (420f - rz)
            val sx = 210f + x3 * persp
            val sy = 300f + ry * persp
            val rad = (1.6f * persp).coerceIn(1.2f, 5.2f)
            SuperCodeAndroid.canvasFillCircle(sx, sy, rad, pal[s.colorIdx])
        }

        SuperCodeAndroid.canvasDrawText(22f, 36f, "KOTLIN 2.2 · COROUTINE 3D GALAXY", "#E2E8F0", 14f)
        SuperCodeAndroid.canvasDrawText(22f, 58f, "Warp: ${warp}x  Stars: 240", pal[2], 12f)
        SuperCodeAndroid.canvasPresent()
        frame++
        delay(16L)
    }
}
