#include <android/input.h>
#include <android/native_window.h>
#include <android_native_app_glue.h>
#include <algorithm>
#include <cmath>
#include <cstdint>
#include <cstdio>

/**
 * SuperCode 3D Stage [C++]:
 * Real-Time 4D Neon Tesseract + Shaded 3D Octahedron Core + 360° Touch Orbit
 * Tap ▶ Run for live interactive C++ Stage, or Export Standalone ARM64 APK!
 */
struct Stage4D {
    float t = 0.0f;
    float rotX = 0.35f;
    float rotY = 0.55f;
    float velX = 0.0f;
    float velY = 0.0f;
    bool dragging = false;
    float lastX = 0.0f;
    float lastY = 0.0f;
    float pulse = 0.0f;
    int w = 280;
    int h = 460;
};

static inline uint32_t packRGBA(int r, int g, int b) {
    r = std::max(0, std::min(255, r));
    g = std::max(0, std::min(255, g));
    b = std::max(0, std::min(255, b));
    return 0xFF000000u | (uint32_t(b) << 16) | (uint32_t(g) << 8) | uint32_t(r);
}

static inline void blendPixel(uint32_t* px, int stride, int w, int h, int x, int y, int r, int g, int b, float a) {
    if (x < 0 || x >= w || y < 0 || y >= h || a <= 0.01f) return;
    if (a > 1.0f) a = 1.0f;
    uint32_t dst = px[y * stride + x];
    int dr = int(dst & 0xFFu);
    int dg = int((dst >> 8) & 0xFFu);
    int db = int((dst >> 16) & 0xFFu);
    int nr = int(dr + (r - dr) * a);
    int ng = int(dg + (g - dg) * a);
    int nb = int(db + (b - db) * a);
    px[y * stride + x] = packRGBA(nr, ng, nb);
}

static void drawGlowLine(uint32_t* px, int stride, int w, int h, float x0, float y0, float x1, float y1, int r, int g, int b, float alpha) {
    float dx = x1 - x0;
    float dy = y1 - y0;
    int steps = std::max(1, int(std::max(std::fabs(dx), std::fabs(dy))));
    float sx = dx / float(steps);
    float sy = dy / float(steps);
    float cx = x0, cy = y0;
    for (int i = 0; i <= steps; ++i) {
        int ix = int(cx);
        int iy = int(cy);
        blendPixel(px, stride, w, h, ix, iy, std::min(255, r + 60), std::min(255, g + 60), std::min(255, b + 60), alpha);
        blendPixel(px, stride, w, h, ix + 1, iy, r, g, b, alpha * 0.45f);
        blendPixel(px, stride, w, h, ix - 1, iy, r, g, b, alpha * 0.45f);
        blendPixel(px, stride, w, h, ix, iy + 1, r, g, b, alpha * 0.45f);
        blendPixel(px, stride, w, h, ix, iy - 1, r, g, b, alpha * 0.45f);
        cx += sx;
        cy += sy;
    }
}

static void drawDisk(uint32_t* px, int stride, int w, int h, float cx, float cy, int rad, int r, int g, int b, float alpha) {
    int ix = int(cx), iy = int(cy);
    int r2 = rad * rad;
    for (int dy = -rad; dy <= rad; ++dy) {
        for (int dx = -rad; dx <= rad; ++dx) {
            int d2 = dx * dx + dy * dy;
            if (d2 <= r2) {
                float k = 1.0f - float(d2) / float(r2 + 1);
                blendPixel(px, stride, w, h, ix + dx, iy + dy, r, g, b, alpha * k);
            }
        }
    }
}

static void fillTri(uint32_t* px, int stride, int w, int h,
                    float x0, float y0, float x1, float y1, float x2, float y2,
                    int r, int g, int b, float alpha) {
    int minX = std::max(0, int(std::floor(std::min(x0, std::min(x1, x2)))));
    int maxX = std::min(w - 1, int(std::ceil(std::max(x0, std::max(x1, x2)))));
    int minY = std::max(0, int(std::floor(std::min(y0, std::min(y1, y2)))));
    int maxY = std::min(h - 1, int(std::ceil(std::max(y0, std::max(y1, y2)))));
    float area = (x1 - x0) * (y2 - y0) - (y1 - y0) * (x2 - x0);
    if (std::fabs(area) < 1e-3f) return;
    float invA = 1.0f / area;
    for (int y = minY; y <= maxY; ++y) {
        float py = y + 0.5f;
        for (int x = minX; x <= maxX; ++x) {
            float pxF = x + 0.5f;
            float w0 = ((x1 - pxF) * (y2 - py) - (y1 - py) * (x2 - pxF)) * invA;
            float w1 = ((x2 - pxF) * (y0 - py) - (y2 - py) * (x0 - pxF)) * invA;
            float w2 = 1.0f - w0 - w1;
            if (w0 >= 0.0f && w1 >= 0.0f && w2 >= 0.0f) {
                blendPixel(px, stride, w, h, x, y, r, g, b, alpha);
            }
        }
    }
}

static int32_t onInput(struct android_app* app, AInputEvent* ev) {
    auto* st = static_cast<Stage4D*>(app->userData);
    if (!st || AInputEvent_getType(ev) != AINPUT_EVENT_TYPE_MOTION) return 0;
    int action = AMotionEvent_getAction(ev) & AMOTION_EVENT_ACTION_MASK;
    float x = AMotionEvent_getX(ev, 0);
    float y = AMotionEvent_getY(ev, 0);
    if (action == AMOTION_EVENT_ACTION_DOWN) {
        st->dragging = true;
        st->lastX = x;
        st->lastY = y;
        st->pulse = 1.0f;
    } else if (action == AMOTION_EVENT_ACTION_MOVE && st->dragging) {
        float dx = x - st->lastX;
        float dy = y - st->lastY;
        st->rotY += dx * 0.0085f;
        st->rotX = std::max(-1.25f, std::min(1.25f, st->rotX + dy * 0.0085f));
        st->velY = dx * 0.002f;
        st->velX = dy * 0.002f;
        st->lastX = x;
        st->lastY = y;
    } else if (action == AMOTION_EVENT_ACTION_UP || action == AMOTION_EVENT_ACTION_CANCEL) {
        st->dragging = false;
    }
    return 1;
}

static void onCmd(struct android_app* app, int32_t cmd) {
    auto* st = static_cast<Stage4D*>(app->userData);
    if (cmd == APP_CMD_INIT_WINDOW && app->window && st) {
        int ww = ANativeWindow_getWidth(app->window);
        int wh = ANativeWindow_getHeight(app->window);
        if (ww > 0 && wh > 0) {
            st->w = 280;
            st->h = std::max(200, std::min(520, (wh * 280) / ww));
        }
        ANativeWindow_setBuffersGeometry(app->window, st->w, st->h, WINDOW_FORMAT_RGBA_8888);
        std::printf("[Tesseract4D] C++ Native 3D Stage active (%dx%d). Drag to orbit!\n", st->w, st->h);
        std::fflush(stdout);
    }
}

void android_main(struct android_app* app) {
    Stage4D st;
    app->userData = &st;
    app->onAppCmd = onCmd;
    app->onInputEvent = onInput;

    int edgesA[32], edgesB[32], ec = 0;
    for (int a = 0; a < 16; ++a) {
        for (int bit = 0; bit < 4; ++bit) {
            int b = a ^ (1 << bit);
            if (a < b) { edgesA[ec] = a; edgesB[ec] = b; ++ec; }
        }
    }

    const float octV[6][3] = {
        {0, -0.58f, 0}, {0, 0.58f, 0}, {-0.58f, 0, 0}, {0.58f, 0, 0}, {0, 0, -0.58f}, {0, 0, 0.58f}
    };
    const int octF[8][3] = {
        {0,2,4},{0,4,3},{0,3,5},{0,5,2},{1,4,2},{1,3,4},{1,5,3},{1,2,5}
    };

    while (!app->destroyRequested) {
        int events = 0;
        struct android_poll_source* src = nullptr;
        while (ALooper_pollOnce(0, nullptr, &events, reinterpret_cast<void**>(&src)) >= 0) {
            if (src) src->process(app, src);
            if (app->destroyRequested) break;
        }
        if (app->destroyRequested) break;
        if (!app->window) continue;

        st.t += 0.036f;
        if (!st.dragging) {
            st.rotY += 0.018f + st.velY;
            st.rotX = std::max(-1.2f, std::min(1.2f, st.rotX + st.velX));
            st.velX *= 0.93f;
            st.velY *= 0.93f;
        }
        st.pulse *= 0.92f;

        ANativeWindow_Buffer buf{};
        if (ANativeWindow_lock(app->window, &buf, nullptr) != 0 || !buf.bits) continue;
        auto* px = static_cast<uint32_t*>(buf.bits);
        int w = buf.width, h = buf.height, stride = buf.stride;
        float cx = w * 0.5f, cy = h * 0.45f;
        float minD = float(std::min(w, h));

        // 1. Deep-space cosmic gradient background
        for (int y = 0; y < h; ++y) {
            uint32_t* row = px + y * stride;
            float fy = float(y) / float(h);
            int bgR = int(5 + 9 * fy);
            int bgG = int(10 + 18 * (1.0f - std::fabs(fy - 0.45f)));
            int bgB = int(24 + 26 * (1.0f - std::fabs(fy - 0.45f)));
            uint32_t col = packRGBA(bgR, bgG, bgB);
            for (int x = 0; x < w; ++x) row[x] = col;
        }

        // 2. Perspective floor grid
        float baseY = cy + minD * 0.34f;
        for (int i = 1; i <= 6; ++i) {
            float k = float(i) / 6.0f;
            float gy = baseY + k * k * minD * 0.24f;
            drawGlowLine(px, stride, w, h, 8.0f, gy, float(w - 8), gy, 56, 189, 248, 0.24f * (1.0f - k * 0.6f));
        }
        for (int s = -6; s <= 6; ++s) {
            float f = float(s) / 6.0f;
            drawGlowLine(px, stride, w, h, cx + f * minD * 0.24f, baseY, cx + f * w * 0.95f, baseY + minD * 0.24f, 129, 140, 248, 0.20f);
        }

        // 3. Shaded 3D Octahedron Core
        float cY = std::cos(-st.rotY * 1.4f + st.t * 0.8f), sY = std::sin(-st.rotY * 1.4f + st.t * 0.8f);
        float cX = std::cos(st.rotX * 0.8f + st.t * 0.4f), sX = std::sin(st.rotX * 0.8f + st.t * 0.4f);
        float breathe = 1.0f + 0.08f * std::sin(st.t * 3.0f) + st.pulse * 0.14f;
        float ox[6], oy[6], oz[6];
        for (int i = 0; i < 6; ++i) {
            float vx = octV[i][0] * breathe, vy = octV[i][1] * breathe, vz = octV[i][2] * breathe;
            float rx = vx * cY - vz * sY, rz = vx * sY + vz * cY;
            float ry = vy * cX - rz * sX, fz = vy * sX + rz * cX;
            float p = 3.2f / (4.3f - fz);
            ox[i] = cx + rx * minD * 0.27f * p;
            oy[i] = cy + ry * minD * 0.27f * p;
            oz[i] = fz;
        }
        for (int f = 0; f < 8; ++f) {
            int i0 = octF[f][0], i1 = octF[f][1], i2 = octF[f][2];
            float cross = (ox[i1] - ox[i0]) * (oy[i2] - oy[i0]) - (oy[i1] - oy[i0]) * (ox[i2] - ox[i0]);
            if (cross <= 0.0f) continue;
            float lit = std::max(0.25f, std::min(1.0f, ((oz[i0] + oz[i1] + oz[i2]) / 3.0f + 0.6f) * 0.85f));
            fillTri(px, stride, w, h, ox[i0], oy[i0], ox[i1], oy[i1], ox[i2], oy[i2],
                    int(40 + 60 * lit), int(160 + 70 * lit), int(200 + 40 * lit), 0.55f);
            drawGlowLine(px, stride, w, h, ox[i0], oy[i0], ox[i1], oy[i1], 220, 250, 255, 0.65f);
            drawGlowLine(px, stride, w, h, ox[i1], oy[i1], ox[i2], oy[i2], 220, 250, 255, 0.65f);
            drawGlowLine(px, stride, w, h, ox[i2], oy[i2], ox[i0], oy[i0], 220, 250, 255, 0.65f);
        }

        // 4. 4D -> 3D Neon Tesseract (16 vertices, 32 glowing laser edges)
        float cosXW = std::cos(st.t * 0.72f), sinXW = std::sin(st.t * 0.72f);
        float cosZW = std::cos(st.t * 0.48f), sinZW = std::sin(st.t * 0.48f);
        float rCY = std::cos(st.rotY), rSY = std::sin(st.rotY);
        float rCX = std::cos(st.rotX), rSX = std::sin(st.rotX);
        float px4[16], py4[16], pz4[16], pw4[16];
        for (int i = 0; i < 16; ++i) {
            float vx = (i & 1) ? 1.0f : -1.0f;
            float vy = (i & 2) ? 1.0f : -1.0f;
            float vz = (i & 4) ? 1.0f : -1.0f;
            float vw = (i & 8) ? 1.0f : -1.0f;
            float x1 = vx * cosXW - vw * sinXW;
            float w1 = vx * sinXW + vw * cosXW;
            float z1 = vz * cosZW - w1 * sinZW;
            float w2 = vz * sinZW + w1 * cosZW;
            float invW = 1.92f / (2.75f - w2);
            float x3 = x1 * invW, y3 = vy * invW, z3 = z1 * invW;
            float rx = x3 * rCY - z3 * rSY;
            float rz = x3 * rSY + z3 * rCY;
            float ry = y3 * rCX - rz * rSX;
            float fz = y3 * rSX + rz * rCX;
            float persp = 3.2f / (4.3f - fz);
            px4[i] = cx + rx * minD * 0.28f * persp;
            py4[i] = cy + ry * minD * 0.28f * persp;
            pz4[i] = fz;
            pw4[i] = w2;
        }
        for (int e = 0; e < 32; ++e) {
            int a = edgesA[e], b = edgesB[e];
            float depth = std::max(0.22f, std::min(1.0f, (pz4[a] + pz4[b]) * 0.25f + 0.55f));
            bool hi = (pw4[a] + pw4[b]) >= 0.0f;
            int er = hi ? 16 : 90;
            int eg = hi ? 215 : 175;
            int eb = hi ? 165 : 255;
            drawGlowLine(px, stride, w, h, px4[a], py4[a], px4[b], py4[b], er, eg, eb, depth * 0.92f);
        }
        for (int i = 0; i < 16; ++i) {
            float depth = std::max(0.25f, std::min(1.0f, pz4[i] * 0.35f + 0.6f));
            drawDisk(px, stride, w, h, px4[i], py4[i], 4, 56, 189, 248, depth * 0.65f);
            drawDisk(px, stride, w, h, px4[i], py4[i], 2, 255, 255, 255, depth);
        }

        ANativeWindow_unlockAndPost(app->window);
    }
}
