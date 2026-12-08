import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.opengl.GLES30;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * SuperCode 3D Stage [Java]:
 * True Hardware GPU OpenGL ES 3.0 3D Neon Cube (GLSurfaceView + GLSL ES 300 + Touch Orbit)
 * Tap ▶ Run for instant 120 FPS Java Native Stage, or Export Standalone 86 KB APK!
 */
public class NeonCube3D_GLES3 extends Activity {

    private CubeGLView glView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(6, 10, 20));

        glView = new CubeGLView(this);
        root.addView(glView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView hud = new TextView(this);
        hud.setText("OpenGL ES 3.0 · Drag to Orbit 3D Cube");
        hud.setTextColor(Color.rgb(160, 224, 255));
        hud.setTextSize(13f);
        hud.setPadding(28, 18, 28, 14);
        hud.setBackgroundColor(Color.argb(145, 8, 14, 28));
        FrameLayout.LayoutParams hudLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        hudLp.topMargin = 20;
        root.addView(hud, hudLp);

        setContentView(root);
        System.out.println("[NeonCube3D] Hardware OpenGL ES 3.0 GLSurfaceView initialized.");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (glView != null) glView.onResume();
    }

    @Override
    protected void onPause() {
        if (glView != null) glView.onPause();
        super.onPause();
    }

    static final class CubeGLView extends GLSurfaceView {
        final CubeRenderer renderer;
        private float lastX, lastY;

        CubeGLView(Context ctx) {
            super(ctx);
            setEGLContextClientVersion(3);
            setEGLConfigChooser(8, 8, 8, 8, 16, 0);
            renderer = new CubeRenderer();
            setRenderer(renderer);
            setRenderMode(RENDERMODE_CONTINUOUSLY);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            float x = e.getX();
            float y = e.getY();
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                lastX = x;
                lastY = y;
                renderer.dragging = true;
            } else if (e.getActionMasked() == MotionEvent.ACTION_MOVE) {
                float dx = x - lastX;
                float dy = y - lastY;
                renderer.rotY += dx * 0.45f;
                renderer.rotX += dy * 0.45f;
                lastX = x;
                lastY = y;
            } else if (e.getActionMasked() == MotionEvent.ACTION_UP || e.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                renderer.dragging = false;
            }
            return true;
        }
    }

    static final class CubeRenderer implements GLSurfaceView.Renderer {
        volatile float rotX = 24f;
        volatile float rotY = 38f;
        volatile boolean dragging = false;

        private int program, uMvpLoc, uModelLoc;
        private FloatBuffer vbo;
        private final float[] proj = new float[16];
        private final float[] view = new float[16];
        private final float[] model = new float[16];
        private final float[] vp = new float[16];
        private final float[] mvp = new float[16];
        private int loggedFrames = 0;

        private static final String VS =
            "#version 300 es\n"
          + "layout(location=0) in vec3 aPos;\n"
          + "layout(location=1) in vec3 aNorm;\n"
          + "layout(location=2) in vec3 aCol;\n"
          + "uniform mat4 uMvp;\n"
          + "uniform mat4 uModel;\n"
          + "out vec3 vNorm;\n"
          + "out vec3 vCol;\n"
          + "void main() {\n"
          + "  vNorm = mat3(uModel) * aNorm;\n"
          + "  vCol = aCol;\n"
          + "  gl_Position = uMvp * vec4(aPos, 1.0);\n"
          + "}\n";

        private static final String FS =
            "#version 300 es\n"
          + "precision mediump float;\n"
          + "in vec3 vNorm;\n"
          + "in vec3 vCol;\n"
          + "out vec4 fragColor;\n"
          + "void main() {\n"
          + "  vec3 n = normalize(vNorm);\n"
          + "  vec3 l = normalize(vec3(0.5, 0.8, 1.0));\n"
          + "  vec3 h = normalize(l + vec3(0.0, 0.0, 1.0));\n"
          + "  float diff = max(dot(n, l), 0.0);\n"
          + "  float spec = pow(max(dot(n, h), 0.0), 32.0);\n"
          + "  vec3 rgb = vCol * (0.28 + 0.72 * diff) + vec3(0.45) * spec;\n"
          + "  fragColor = vec4(rgb, 1.0);\n"
          + "}\n";

        private static float[] buildCubeVertices() {
            float[][] faces = {
                {-1,-1, 1,  1,-1, 1,  1, 1, 1,  -1, 1, 1,   0, 0, 1,  0.12f, 0.85f, 0.96f},
                { 1,-1,-1, -1,-1,-1, -1, 1,-1,   1, 1,-1,   0, 0,-1,  0.94f, 0.24f, 0.64f},
                {-1,-1,-1, -1,-1, 1, -1, 1, 1,  -1, 1,-1,  -1, 0, 0,  0.16f, 0.92f, 0.56f},
                { 1,-1, 1,  1,-1,-1,  1, 1,-1,   1, 1, 1,   1, 0, 0,  1.00f, 0.72f, 0.18f},
                {-1, 1, 1,  1, 1, 1,  1, 1,-1,  -1, 1,-1,   0, 1, 0,  0.42f, 0.48f, 1.00f},
                {-1,-1,-1,  1,-1,-1,  1,-1, 1,  -1,-1, 1,   0,-1, 0,  1.00f, 0.36f, 0.38f},
            };
            float[] out = new float[6 * 6 * 9];
            int p = 0;
            int[] idx = {0, 1, 2, 0, 2, 3};
            for (float[] f : faces) {
                for (int k : idx) {
                    out[p++] = f[k * 3];
                    out[p++] = f[k * 3 + 1];
                    out[p++] = f[k * 3 + 2];
                    out[p++] = f[12];
                    out[p++] = f[13];
                    out[p++] = f[14];
                    out[p++] = f[15];
                    out[p++] = f[16];
                    out[p++] = f[17];
                }
            }
            return out;
        }

        private int compileShader(int type, String src) {
            int s = GLES30.glCreateShader(type);
            GLES30.glShaderSource(s, src);
            GLES30.glCompileShader(s);
            return s;
        }

        @Override
        public void onSurfaceCreated(GL10 gl, EGLConfig config) {
            GLES30.glClearColor(0.03f, 0.05f, 0.10f, 1f);
            GLES30.glEnable(GLES30.GL_DEPTH_TEST);
            int vs = compileShader(GLES30.GL_VERTEX_SHADER, VS);
            int fs = compileShader(GLES30.GL_FRAGMENT_SHADER, FS);
            program = GLES30.glCreateProgram();
            GLES30.glAttachShader(program, vs);
            GLES30.glAttachShader(program, fs);
            GLES30.glLinkProgram(program);
            uMvpLoc = GLES30.glGetUniformLocation(program, "uMvp");
            uModelLoc = GLES30.glGetUniformLocation(program, "uModel");

            float[] data = buildCubeVertices();
            vbo = ByteBuffer.allocateDirect(data.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
            vbo.put(data).position(0);
            Matrix.setLookAtM(view, 0, 0f, 0f, 5.2f, 0f, 0f, 0f, 0f, 1f, 0f);
            System.out.println("[NeonCube3D] GLSL ES 300 GPU ready: " + GLES30.glGetString(GLES30.GL_RENDERER));
        }

        @Override
        public void onSurfaceChanged(GL10 gl, int w, int h) {
            GLES30.glViewport(0, 0, Math.max(1, w), Math.max(1, h));
            float aspect = (float) Math.max(1, w) / (float) Math.max(1, h);
            Matrix.perspectiveM(proj, 0, 48f, aspect, 0.5f, 40f);
            Matrix.multiplyMM(vp, 0, proj, 0, view, 0);
        }

        @Override
        public void onDrawFrame(GL10 gl) {
            GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT | GLES30.GL_DEPTH_BUFFER_BIT);
            if (!dragging) {
                rotY += 0.85f;
                rotX += 0.35f;
            }
            Matrix.setIdentityM(model, 0);
            Matrix.rotateM(model, 0, rotX, 1f, 0f, 0f);
            Matrix.rotateM(model, 0, rotY, 0f, 1f, 0f);
            Matrix.multiplyMM(mvp, 0, vp, 0, model, 0);

            GLES30.glUseProgram(program);
            GLES30.glUniformMatrix4fv(uMvpLoc, 1, false, mvp, 0);
            GLES30.glUniformMatrix4fv(uModelLoc, 1, false, model, 0);

            int stride = 9 * 4;
            vbo.position(0);
            GLES30.glEnableVertexAttribArray(0);
            GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, stride, vbo);
            vbo.position(3);
            GLES30.glEnableVertexAttribArray(1);
            GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, stride, vbo);
            vbo.position(6);
            GLES30.glEnableVertexAttribArray(2);
            GLES30.glVertexAttribPointer(2, 3, GLES30.GL_FLOAT, false, stride, vbo);

            GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 36);
            if (loggedFrames == 0) {
                loggedFrames = 1;
                System.out.println("[NeonCube3D] First hardware OpenGL ES 3.0 frame rendered.");
            }
        }
    }
}
