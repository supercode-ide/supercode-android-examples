import supercode_3d as sc

# SuperCode 3D Stage [Python]:
# Real-time 120 FPS OpenGL ES 3.0 Raymarching Shader + Touch Controls
# Tap ▶ Run for live native 3D Stage, or Export Standalone Python APK!

FRAG_SHADER = '''
#version 300 es
precision highp float;
uniform float u_time;
uniform vec2 u_resolution;
uniform vec3 u_touch;
uniform float u_params[8];
out vec4 fragColor;

mat2 rot(float a) {
    float c = cos(a), s = sin(a);
    return mat2(c, -s, s, c);
}

float sdTorus(vec3 p, vec2 t) {
    vec2 q = vec2(length(p.xz) - t.x, p.y);
    return length(q) - t.y;
}

float mapScene(vec3 p) {
    float spin = u_time * (0.7 + u_params[0] * 0.5);
    p.xz *= rot(spin + (u_touch.x - 0.5) * 3.14);
    p.xy *= rot(spin * 0.6 + (u_touch.y - 0.5) * 2.2);
    float torus = sdTorus(p, vec2(0.88, 0.27));
    float core = length(p) - (0.36 + 0.06 * sin(u_time * 3.0));
    return min(torus, core);
}

void main() {
    vec2 uv = (gl_FragCoord.xy - 0.5 * u_resolution) / min(u_resolution.x, u_resolution.y);
    vec3 ro = vec3(0.0, 0.0, 2.75);
    vec3 rd = normalize(vec3(uv, -1.35));
    float t = 0.0;
    float glow = 0.0;
    for (int i = 0; i < 64; i++) {
        vec3 p = ro + rd * t;
        float d = mapScene(p);
        glow += 0.014 / (0.04 + abs(d));
        if (d < 0.002 || t > 8.0) break;
        t += d;
    }
    vec3 col = vec3(0.03, 0.05, 0.11);
    float paletteShift = u_params[1];
    vec3 neonA = mix(vec3(0.15, 0.80, 1.0), vec3(1.0, 0.35, 0.72), paletteShift);
    vec3 neonB = mix(vec3(0.55, 0.35, 1.0), vec3(0.20, 1.0, 0.65), paletteShift);
    if (t < 8.0) {
        vec3 p = ro + rd * t;
        vec2 e = vec2(0.002, 0.0);
        vec3 n = normalize(vec3(
            mapScene(p + e.xyy) - mapScene(p - e.xyy),
            mapScene(p + e.yxy) - mapScene(p - e.yxy),
            mapScene(p + e.yyx) - mapScene(p - e.yyx)
        ));
        float diff = max(dot(n, normalize(vec3(0.6, 0.9, 0.8))), 0.12);
        float fres = pow(1.0 - max(dot(n, -rd), 0.0), 2.5);
        col = mix(neonA, neonB, 0.5 + 0.5 * n.y) * diff + vec3(0.85, 0.95, 1.0) * fres * 0.75;
    }
    col += neonA * glow * 0.055;
    fragColor = vec4(1.0 - exp(-col * 1.15), 1.0);
}
'''

stage = sc.Stage3D()
speed_boost = 0.0
palette_mode = 0.0
stage.add_button('speed', '⚡ Turbo')
stage.add_button('color', '🎨 Palette')
print('[Python 3D Stage] GPU Raymarch active! Drag to orbit.')

def handle_event(ev):
    global speed_boost, palette_mode
    if ev.get('type') == 'button':
        if ev.get('id') == 'speed':
            speed_boost = 1.0 if speed_boost < 0.5 else 0.0
            stage.vibrate(20)
        elif ev.get('id') == 'color':
            palette_mode = 1.0 if palette_mode < 0.5 else 0.0
            stage.beep(55)
        stage.set_uniforms(p0=speed_boost, p1=palette_mode)

stage.run_shader_loop(FRAG_SHADER, on_event=handle_event, p0=0.0, p1=0.0)
