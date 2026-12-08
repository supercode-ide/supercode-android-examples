import android.app.Activity
import android.content.Context
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Bundle
import android.view.MotionEvent
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * SuperCode 3D Stage [Kotlin]:
 * Native OpenGL ES 3.0 Rotating Neon Amethyst/Cyan Crystal Octahedron + 360° Touch Orbit
 * Tap ▶ Run for live 120 FPS Kotlin Stage, or Export Standalone Android APK!
 */
class NeonCrystal3DStageActivity : Activity() {

    private lateinit var glView: CrystalGlView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        glView = CrystalGlView(this)
        setContentView(glView)
        println("[Kotlin 3D Stage] OpenGL ES 3.0 Neon Crystal ready! Drag to orbit.")
    }

    override fun onResume() {
        super.onResume()
        glView.onResume()
    }

    override fun onPause() {
        glView.onPause()
        super.onPause()
    }
}

private class CrystalGlView(context: Context) : GLSurfaceView(context) {
    private val renderer = CrystalRenderer()
    private var prevX = 0f
    private var prevY = 0f

    init {
        setEGLContextClientVersion(3)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                renderer.dragging = true
                prevX = event.x
                prevY = event.y
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.x - prevX
                val dy = event.y - prevY
                renderer.rotY += dx * 0.42f
                renderer.rotX = (renderer.rotX + dy * 0.42f).coerceIn(-85f, 85f)
                prevX = event.x
                prevY = event.y
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                renderer.dragging = false
            }
        }
        return true
    }
}

private class CrystalRenderer : GLSurfaceView.Renderer {
    @Volatile var rotX = 24f
    @Volatile var rotY = 38f
    @Volatile var dragging = false

    private var program = 0
    private var uMvp = 0
    private var uTime = 0
    private var t = 0f
    private val proj = FloatArray(16)
    private val view = FloatArray(16)
    private val model = FloatArray(16)
    private val mvp = FloatArray(16)
    private val tmp = FloatArray(16)
    private lateinit var vbo: FloatBuffer
    private lateinit var cbo: FloatBuffer
    private var vertexCount = 0

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glClearColor(0.03f, 0.03f, 0.08f, 1.0f)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)

        val vsSrc = "#version 300 es\n" +
            "uniform mat4 uMvp;\n" +
            "uniform float uTime;\n" +
            "layout(location=0) in vec3 aPos;\n" +
            "layout(location=1) in vec3 aCol;\n" +
            "out vec3 vCol;\n" +
            "void main() {\n" +
            "  float pulse = 1.0 + 0.06 * sin(uTime * 2.5 + aPos.y * 2.0);\n" +
            "  gl_Position = uMvp * vec4(aPos * pulse, 1.0);\n" +
            "  vCol = aCol * (0.85 + 0.15 * sin(uTime * 3.0 + aPos.x * 3.0));\n" +
            "}\n"

        val fsSrc = "#version 300 es\n" +
            "precision mediump float;\n" +
            "in vec3 vCol;\n" +
            "out vec4 fragColor;\n" +
            "void main() {\n" +
            "  fragColor = vec4(vCol, 1.0);\n" +
            "}\n"

        val vs = compileShader(GLES30.GL_VERTEX_SHADER, vsSrc)
        val fs = compileShader(GLES30.GL_FRAGMENT_SHADER, fsSrc)
        program = GLES30.glCreateProgram()
        GLES30.glAttachShader(program, vs)
        GLES30.glAttachShader(program, fs)
        GLES30.glLinkProgram(program)
        uMvp = GLES30.glGetUniformLocation(program, "uMvp")
        uTime = GLES30.glGetUniformLocation(program, "uTime")

        val top = floatArrayOf(0f, 1.35f, 0f)
        val bot = floatArrayOf(0f, -1.35f, 0f)
        val ring = arrayOf(
            floatArrayOf(0.95f, 0f, 0f),
            floatArrayOf(0f, 0f, 0.95f),
            floatArrayOf(-0.95f, 0f, 0f),
            floatArrayOf(0f, 0f, -0.95f)
        )
        val palette = arrayOf(
            floatArrayOf(0.50f, 0.32f, 1.00f),
            floatArrayOf(0.82f, 0.25f, 0.95f),
            floatArrayOf(0.16f, 0.84f, 0.98f),
            floatArrayOf(0.98f, 0.36f, 0.62f)
        )
        val verts = ArrayList<Float>()
        val cols = ArrayList<Float>()
        for (i in 0 until 4) {
            val a = ring[i]
            val b = ring[(i + 1) % 4]
            val c1 = palette[i]
            val c2 = palette[(i + 1) % 4]
            addTri(verts, cols, top, a, b, floatArrayOf(0.95f, 0.90f, 1.0f), c1, c2)
            addTri(verts, cols, bot, b, a, floatArrayOf(0.12f, 0.16f, 0.42f), c2, c1)
        }
        vertexCount = verts.size / 3
        vbo = toFloatBuffer(verts)
        cbo = toFloatBuffer(cols)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES30.glViewport(0, 0, width, height)
        val aspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(proj, 0, 48f, aspect, 0.1f, 40f)
        Matrix.setLookAtM(view, 0, 0f, 0.25f, 4.4f, 0f, 0f, 0f, 0f, 1f, 0f)
    }

    override fun onDrawFrame(gl: GL10?) {
        t += 0.016f
        if (!dragging) {
            rotY += 0.85f
            rotX = 20f + 12f * kotlin.math.sin(t * 0.7f)
        }
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
        Matrix.setIdentityM(model, 0)
        Matrix.rotateM(model, 0, rotX, 1f, 0f, 0f)
        Matrix.rotateM(model, 0, rotY, 0f, 1f, 0f)
        Matrix.multiplyMM(tmp, 0, view, 0, model, 0)
        Matrix.multiplyMM(mvp, 0, proj, 0, tmp, 0)

        GLES30.glUseProgram(program)
        GLES30.glUniformMatrix4fv(uMvp, 1, false, mvp, 0)
        GLES30.glUniform1f(uTime, t)

        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, vbo)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, 0, cbo)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, vertexCount)
    }

    private fun addTri(
        verts: MutableList<Float>,
        cols: MutableList<Float>,
        p0: FloatArray, p1: FloatArray, p2: FloatArray,
        c0: FloatArray, c1: FloatArray, c2: FloatArray
    ) {
        verts.add(p0[0]); verts.add(p0[1]); verts.add(p0[2])
        verts.add(p1[0]); verts.add(p1[1]); verts.add(p1[2])
        verts.add(p2[0]); verts.add(p2[1]); verts.add(p2[2])
        cols.add(c0[0]); cols.add(c0[1]); cols.add(c0[2])
        cols.add(c1[0]); cols.add(c1[1]); cols.add(c1[2])
        cols.add(c2[0]); cols.add(c2[1]); cols.add(c2[2])
    }

    private fun toFloatBuffer(list: List<Float>): FloatBuffer {
        val arr = FloatArray(list.size) { list[it] }
        return ByteBuffer.allocateDirect(arr.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
            put(arr)
            position(0)
        }
    }

    private fun compileShader(type: Int, src: String): Int {
        val sh = GLES30.glCreateShader(type)
        GLES30.glShaderSource(sh, src)
        GLES30.glCompileShader(sh)
        return sh
    }
}
