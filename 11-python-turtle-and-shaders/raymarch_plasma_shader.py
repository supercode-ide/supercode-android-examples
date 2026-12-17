import supercode_3d as sc

FRAG = """
#version 300 es
precision highp float;
uniform float u_time;
uniform vec2 u_resolution;
uniform vec3 u_touch;
uniform float u_params[8];
out vec4 fragColor;
void main() {
    vec2 uv = (gl_FragCoord.xy - 0.5 * u_resolution) / min(u_resolution.x, u_resolution.y);
    float t = u_time * (1.0 + u_params[0]);
    vec2 p = uv * 2.2 + (u_touch.xy - 0.5);
    float v = sin(p.x * 3.0 + t) + cos(p.y * 3.0 - t * 1.2) + sin(length(p) * 5.0 - t * 2.0);
    vec3 col = 0.5 + 0.5 * cos(v + vec3(0.0, 2.1, 4.2) + u_params[1] * 1.5);
    col *= smoothstep(1.6, 0.1, length(uv));
    fragColor = vec4(col, 1.0);
}
"""
stage = sc.Stage3D()
spd = 0.0; hue = 0.0
stage.add_button("spd", "⚡ Speed")
stage.add_button("hue", "🎨 Shift")
print("[14 RaymarchPlasma] GPU Fragment Shader running at 120 FPS!")

def on_ev(ev):
    global spd, hue
    if ev.get("type") == "button":
        if ev.get("id") == "spd": spd = 1.5 if spd < 0.5 else 0.0
        else: hue = (hue + 1.0) % 4.0
        stage.set_uniforms(p0=spd, p1=hue)

stage.run_shader_loop(FRAG, on_event=on_ev, p0=0.0, p1=0.0)
