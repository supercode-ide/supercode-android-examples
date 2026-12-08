import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.Bundle;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;

/**
 * SuperCode 3D Stage [Java]:
 * 120 FPS Native HWUI 3D Quantum DNA Double Helix + Orbiting Photon Rings
 * Drag to orbit 360° · Tap anywhere to trigger neon shockwave & switch colors!
 */
public class CyberHelix3D_Stage extends Activity {

    private HelixView helixView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        helixView = new HelixView(this);
        setContentView(helixView);
        System.out.println("[CyberHelix3D] 120 FPS Native Java 3D Stage launched.");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (helixView != null) helixView.start();
    }

    @Override
    protected void onPause() {
        if (helixView != null) helixView.stop();
        super.onPause();
    }

    static final class HelixView extends View implements Choreographer.FrameCallback {
        private static final int PAIRS = 24;
        private final float[] ax = new float[PAIRS], ay = new float[PAIRS], az = new float[PAIRS];
        private final float[] bx = new float[PAIRS], by = new float[PAIRS], bz = new float[PAIRS];
        private final int[] order = new int[PAIRS];
        private final float[] depth = new float[PAIRS];

        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Shader bgShader;

        private boolean running = false;
        private long lastNanos = 0L;
        private float simT = 0f, rotX = 0.25f, rotY = 0.5f, velX = 0f, velY = 0f;
        private float lastX, lastY, downX, downY;
        private boolean dragging = false;
        private float pulseAge = 9f, pulseX = 0f, pulseY = 0f;
        private int themeIdx = 0;

        private static final int[][] PALETTES = {
            {0xFF38BDF8, 0xFF10B981, 0xFF818CF8},
            {0xFFF472B6, 0xFFF59E0B, 0xFFA78BFA},
            {0xFF22D3EE, 0xFFA3E635, 0xFF60A5FA}
        };

        HelixView(Context ctx) {
            super(ctx);
            linePaint.setStyle(Paint.Style.STROKE);
            linePaint.setStrokeCap(Paint.Cap.ROUND);
            dotPaint.setStyle(Paint.Style.FILL);
            textPaint.setColor(0xCCE2E8F0);
            textPaint.setTextSize(13f * ctx.getResources().getDisplayMetrics().density);
            textPaint.setTextAlign(Paint.Align.CENTER);
        }

        void start() {
            if (running) return;
            running = true;
            lastNanos = 0L;
            Choreographer.getInstance().postFrameCallback(this);
        }

        void stop() {
            running = false;
            Choreographer.getInstance().removeFrameCallback(this);
        }

        @Override
        public void doFrame(long frameTimeNanos) {
            if (!running) return;
            if (lastNanos != 0L) {
                float dt = Math.min(0.05f, Math.max(0.001f, (frameTimeNanos - lastNanos) * 1e-9f));
                simT += dt;
                if (!dragging) {
                    rotY += (0.65f + velY) * dt;
                    rotX = Math.max(-1.1f, Math.min(1.1f, rotX + velX * dt));
                    velX *= 0.93f;
                    velY *= 0.93f;
                }
                if (pulseAge < 1.2f) pulseAge += dt;
            }
            lastNanos = frameTimeNanos;
            invalidate();
            Choreographer.getInstance().postFrameCallback(this);
        }

        @Override
        protected void onSizeChanged(int w, int h, int ow, int oh) {
            if (w > 0 && h > 0) {
                bgShader = new LinearGradient(0f, 0f, w, h,
                    new int[]{0xFF040814, 0xFF0A142D, 0xFF050A18},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            float x = e.getX(), y = e.getY();
            int act = e.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN) {
                dragging = true;
                downX = lastX = x;
                downY = lastY = y;
                velX = velY = 0f;
                return true;
            } else if (act == MotionEvent.ACTION_MOVE && dragging) {
                float scale = 1f / Math.max(240f, Math.min(getWidth(), getHeight()));
                float dx = x - lastX, dy = y - lastY;
                rotY += dx * scale * 3.6f;
                rotX = Math.max(-1.1f, Math.min(1.1f, rotX + dy * scale * 3.0f));
                velY = dx * scale * 90f;
                velX = dy * scale * 80f;
                lastX = x; lastY = y;
                return true;
            } else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
                dragging = false;
                if (act == MotionEvent.ACTION_UP && Math.hypot(x - downX, y - downY) < 28f) {
                    pulseX = x; pulseY = y; pulseAge = 0f;
                    themeIdx = (themeIdx + 1) % PALETTES.length;
                    velY += 2.2f;
                }
                return true;
            }
            return super.onTouchEvent(e);
        }

        private static int withAlpha(int rgb, int a) {
            int ca = Math.max(0, Math.min(255, a));
            return (rgb & 0x00FFFFFF) | (ca << 24);
        }

        @Override
        protected void onDraw(Canvas c) {
            int w = getWidth(), h = getHeight();
            if (w <= 1 || h <= 1) return;
            float d = getResources().getDisplayMetrics().density;
            bgPaint.setShader(bgShader);
            c.drawRect(0, 0, w, h, bgPaint);

            float cx = w * 0.5f, cy = h * 0.48f;
            float minDim = Math.min(w, h);
            float scale = minDim * 0.34f;
            float cosY = (float) Math.cos(rotY), sinY = (float) Math.sin(rotY);
            float cosX = (float) Math.cos(rotX * 0.7f), sinX = (float) Math.sin(rotX * 0.7f);
            int[] pal = PALETTES[themeIdx];

            // 3 tilted photon rings
            for (int ring = 0; ring < 3; ring++) {
                float rR = minDim * (0.28f + ring * 0.075f);
                float ph = simT * (0.7f + ring * 0.35f) + ring * 1.1f;
                linePaint.setColor(withAlpha(pal[ring], 86));
                linePaint.setStrokeWidth(1.5f * d);
                float px = 0f, py = 0f;
                for (int s = 0; s <= 36; s++) {
                    float a = (s / 36f) * (float) (Math.PI * 2.0);
                    float lx = (float) Math.cos(a) * rR;
                    float lz = (float) Math.sin(a) * rR;
                    float ly = (float) Math.sin(a + ph) * rR * 0.32f;
                    float rx = lx * cosY - lz * sinY;
                    float rz = lx * sinY + lz * cosY;
                    float ry = ly * cosX - rz * sinX;
                    float sx = cx + rx, sy = cy + ry * 0.58f;
                    if (s > 0) c.drawLine(px, py, sx, sy, linePaint);
                    px = sx; py = sy;
                }
            }

            // 24 3D DNA base pairs
            for (int i = 0; i < PAIRS; i++) {
                float u = (i / (float) (PAIRS - 1)) * 2f - 1f;
                float yL = u * 1.48f;
                float ang = u * 4.5f + simT * 1.9f;
                float lx = (float) Math.cos(ang) * 0.68f;
                float lz = (float) Math.sin(ang) * 0.68f;

                float arx = lx * cosY - lz * sinY, arz = lx * sinY + lz * cosY;
                float ary = yL * cosX - arz * sinX, afz = yL * sinX + arz * cosX;
                float ap = 3.2f / (4.4f - afz);
                ax[i] = cx + arx * scale * ap; ay[i] = cy + ary * scale * ap; az[i] = afz;

                float brx = -lx * cosY + lz * sinY, brz = -lx * sinY - lz * cosY;
                float bry = yL * cosX - brz * sinX, bfz = yL * sinX + brz * cosX;
                float bp = 3.2f / (4.4f - bfz);
                bx[i] = cx + brx * scale * bp; by[i] = cy + bry * scale * bp; bz[i] = bfz;

                order[i] = i;
                depth[i] = (afz + bfz) * 0.5f;
            }
            for (int i = 1; i < PAIRS; i++) {
                int k = order[i]; float kd = depth[k]; int j = i - 1;
                while (j >= 0 && depth[order[j]] > kd) { order[j + 1] = order[j]; j--; }
                order[j + 1] = k;
            }

            for (int i = 0; i < PAIRS - 1; i++) {
                linePaint.setColor(withAlpha(pal[0], 195));
                linePaint.setStrokeWidth(2.2f * d);
                c.drawLine(ax[i], ay[i], ax[i + 1], ay[i + 1], linePaint);
                linePaint.setColor(withAlpha(pal[1], 195));
                c.drawLine(bx[i], by[i], bx[i + 1], by[i + 1], linePaint);
            }
            for (int k = 0; k < PAIRS; k++) {
                int i = order[k];
                float dpNorm = Math.max(0.25f, Math.min(1f, (depth[i] + 1.4f) / 2.8f));
                linePaint.setColor(withAlpha(pal[2], (int) (dpNorm * 190)));
                linePaint.setStrokeWidth((1.5f * dpNorm + 0.6f) * d);
                c.drawLine(ax[i], ay[i], bx[i], by[i], linePaint);

                float rA = (3.8f * dpNorm + 2.2f) * d;
                dotPaint.setColor(withAlpha(pal[0], 95)); c.drawCircle(ax[i], ay[i], rA * 1.9f, dotPaint);
                dotPaint.setColor(pal[0]); c.drawCircle(ax[i], ay[i], rA, dotPaint);
                dotPaint.setColor(Color.WHITE); c.drawCircle(ax[i], ay[i], rA * 0.42f, dotPaint);

                dotPaint.setColor(withAlpha(pal[1], 95)); c.drawCircle(bx[i], by[i], rA * 1.9f, dotPaint);
                dotPaint.setColor(pal[1]); c.drawCircle(bx[i], by[i], rA, dotPaint);
                dotPaint.setColor(Color.WHITE); c.drawCircle(bx[i], by[i], rA * 0.42f, dotPaint);
            }

            if (pulseAge < 0.72f) {
                float pt = pulseAge / 0.72f;
                linePaint.setColor(withAlpha(pal[1], (int) ((1f - pt) * (1f - pt) * 220)));
                linePaint.setStrokeWidth((2.8f * (1f - pt) + 0.8f) * d);
                c.drawCircle(pulseX, pulseY, 14f + pt * minDim * 0.34f, linePaint);
            }

            c.drawText("JAVA 3D HELIX · DRAG ORBIT · TAP PULSE", cx, h - 22f * d, textPaint);
        }
    }
}
