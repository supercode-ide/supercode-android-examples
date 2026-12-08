#include <android/input.h>
#include <android/native_window.h>
#include <android_native_app_glue.h>
#include <algorithm>
#include <cmath>
#include <cstdint>
#include <cstdio>
#include <thread>
#include <vector>

/**
 * SuperCode 3D Stage [C++]:
 * 4-Thread Parallel 3D Raymarched Sphere + Dynamic Touch Light + Plasma Sky
 * Runs 100% offline in C++ Native Stage & exports to Standalone ARM64 APK!
 */
struct RayState {
    float time = 0.0f;
    float lightX = 0.55f;
    float lightY = -0.45f;
    int palette = 0;
    int w = 240;
    int h = 400;
};

static inline uint32_t packRGBA(int r, int g, int b) {
    r = std::max(0, std::min(255, r));
    g = std::max(0, std::min(255, g));
    b = std::max(0, std::min(255, b));
    return 0xFF000000u | (uint32_t(b) << 16) | (uint32_t(g) << 8) | uint32_t(r);
}

static void renderBand(uint32_t* px, int w, int h, int stride, int y0, int y1, float t, float lx, float ly, int pal) {
    float invMin = 2.0f / float(std::min(w, h));
    float cx = w * 0.5f, cy = h * 0.5f;
    float lz = 0.72f;
    float lLen = std::sqrt(lx * lx + ly * ly + lz * lz);
    lx /= lLen; ly /= lLen; lz /= lLen;

    for (int y = y0; y < y1; ++y) {
        uint32_t* row = px + y * stride;
        float ny = (y - cy) * invMin;
        for (int x = 0; x < w; ++x) {
            float nx = (x - cx) * invMin;
            float r2 = nx * nx + ny * ny;
            if (r2 < 0.62f) {
                float nz = std::sqrt(0.62f - r2);
                float invR = 1.0f / std::sqrt(0.62f);
                float sx = nx * invR, sy = ny * invR, sz = nz * invR;
                float diff = std::max(0.08f, sx * lx + sy * ly + sz * lz);
                float spec = std::pow(std::max(0.0f, sz * 0.65f + diff * 0.55f), 14.0f);
                float bands = 0.5f + 0.5f * std::sin((sx * 6.0f + sy * 4.0f) + t * 2.4f);
                int r, g, b;
                if (pal == 0) {
                    r = int((36 + 190 * bands) * diff + 210 * spec);
                    g = int((210 - 80 * bands) * diff + 235 * spec);
                    b = int(245 * diff + 255 * spec);
                } else {
                    r = int(245 * diff + 255 * spec);
                    g = int((70 + 160 * bands) * diff + 220 * spec);
                    b = int((180 - 90 * bands) * diff + 240 * spec);
                }
                row[x] = packRGBA(r, g, b);
            } else {
                float p = std::sin(nx * 4.2f + t) + std::cos(ny * 4.2f - t * 0.8f) + std::sin((nx + ny) * 3.0f + t * 0.6f);
                float v = 0.5f + 0.5f * std::sin(p * 1.4f);
                row[x] = packRGBA(int(10 + 38 * v), int(18 + 62 * (1.0f - v)), int(40 + 115 * v));
            }
        }
    }
}

static int32_t onInput(struct android_app* app, AInputEvent* ev) {
    auto* st = static_cast<RayState*>(app->userData);
    if (!st || AInputEvent_getType(ev) != AINPUT_EVENT_TYPE_MOTION || !app->window) return 0;
    int ww = ANativeWindow_getWidth(app->window);
    int wh = ANativeWindow_getHeight(app->window);
    if (ww > 0 && wh > 0) {
        st->lightX = (AMotionEvent_getX(ev, 0) / float(ww)) * 2.0f - 1.0f;
        st->lightY = (AMotionEvent_getY(ev, 0) / float(wh)) * 2.0f - 1.0f;
    }
    if ((AMotionEvent_getAction(ev) & AMOTION_EVENT_ACTION_MASK) == AMOTION_EVENT_ACTION_DOWN) {
        st->palette = (st->palette + 1) & 1;
    }
    return 1;
}

static void onCmd(struct android_app* app, int32_t cmd) {
    auto* st = static_cast<RayState*>(app->userData);
    if (cmd == APP_CMD_INIT_WINDOW && app->window && st) {
        int ww = ANativeWindow_getWidth(app->window);
        int wh = ANativeWindow_getHeight(app->window);
        if (ww > 0 && wh > 0) {
            st->w = 240;
            st->h = std::max(180, std::min(480, (wh * 240) / ww));
        }
        ANativeWindow_setBuffersGeometry(app->window, st->w, st->h, WINDOW_FORMAT_RGBA_8888);
        std::printf("[Raymarch3D] 4-thread 3D raymarcher active (%dx%d). Drag light, tap palette!\n", st->w, st->h);
        std::fflush(stdout);
    }
}

void android_main(struct android_app* app) {
    RayState st;
    app->userData = &st;
    app->onAppCmd = onCmd;
    app->onInputEvent = onInput;

    while (!app->destroyRequested) {
        int events = 0;
        struct android_poll_source* src = nullptr;
        while (ALooper_pollOnce(0, nullptr, &events, reinterpret_cast<void**>(&src)) >= 0) {
            if (src) src->process(app, src);
            if (app->destroyRequested) break;
        }
        if (app->destroyRequested) break;
        if (app->window) {
            st.time += 0.055f;
            ANativeWindow_Buffer buf{};
            if (ANativeWindow_lock(app->window, &buf, nullptr) == 0 && buf.bits) {
                auto* px = static_cast<uint32_t*>(buf.bits);
                const int kThreads = 4;
                std::vector<std::thread> workers;
                workers.reserve(kThreads);
                int slice = buf.height / kThreads;
                for (int t = 0; t < kThreads; ++t) {
                    int y0 = t * slice;
                    int y1 = (t == kThreads - 1) ? buf.height : (y0 + slice);
                    workers.emplace_back(renderBand, px, buf.width, buf.height, buf.stride,
                                         y0, y1, st.time, st.lightX, st.lightY, st.palette);
                }
                for (auto& w : workers) w.join();
                ANativeWindow_unlockAndPost(app->window);
            }
        }
    }
}
