import math, time
import supercode_3d as sc

# SuperCode 3D Stage [Python]:
# Pure Python 4x4 Perspective MVP + OpenGL ES 3.0 3D Mesh Renderer
stage = sc.Stage3D()
stage.add_button('mode', 'Toggle Wire / Solid')
stage.add_button('reset', 'Reset Camera')

CUBE_V = [
    (-1,-1,-1), (1,-1,-1), (1,1,-1), (-1,1,-1),
    (-1,-1, 1), (1,-1, 1), (1,1, 1), (-1,1, 1)
]
EDGES = [
    (0,1),(1,2),(2,3),(3,0),
    (4,5),(5,6),(6,7),(7,4),
    (0,4),(1,5),(2,6),(3,7)
]
TRIS = [
    (0,1,2),(0,2,3), (4,6,5),(4,7,6),
    (0,4,5),(0,5,1), (2,6,7),(2,7,3),
    (0,3,7),(0,7,4), (1,5,6),(1,6,2)
]
FACE_COLS = [
    (0.15,0.75,1.0,1.0), (0.65,0.35,1.0,1.0),
    (0.15,0.92,0.65,1.0), (1.0,0.42,0.68,1.0),
    (1.0,0.75,0.20,1.0), (0.35,0.55,1.0,1.0)
]

def build_wire():
    v, c = [], []
    for i, (a, b) in enumerate(EDGES):
        v.extend(CUBE_V[a]); v.extend(CUBE_V[b])
        col = (0.22, 0.85, 1.0, 1.0) if i < 8 else (0.78, 0.45, 1.0, 1.0)
        c.extend(col); c.extend(col)
    return v, c

def build_solid():
    v, c = [], []
    for idx, (a, b, d) in enumerate(TRIS):
        col = FACE_COLS[idx // 2]
        v.extend(CUBE_V[a]); v.extend(CUBE_V[b]); v.extend(CUBE_V[d])
        c.extend(col); c.extend(col); c.extend(col)
    return v, c

def mat_mul(a, b):
    out = [0.0] * 16
    for col in range(4):
        for row in range(4):
            out[col*4 + row] = sum(a[k*4 + row] * b[col*4 + k] for k in range(4))
    return out

def perspective(fov, aspect, near, far):
    f = 1.0 / math.tan(fov * 0.5)
    return [
        f/aspect, 0, 0, 0,
        0, f, 0, 0,
        0, 0, (far+near)/(near-far), -1,
        0, 0, (2*far*near)/(near-far), 0
    ]

def rotate_xy_translate(rx, ry, tz):
    cx, sx = math.cos(rx), math.sin(rx)
    cy, sy = math.cos(ry), math.sin(ry)
    m_x = [1,0,0,0, 0,cx,sx,0, 0,-sx,cx,0, 0,0,0,1]
    m_y = [cy,0,-sy,0, 0,1,0,0, sy,0,cy,0, 0,0,0,1]
    m_t = [1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,tz,1]
    return mat_mul(m_t, mat_mul(m_x, m_y))

wire_v, wire_c = build_wire()
solid_v, solid_c = build_solid()
wireframe = False
rx, ry = 0.45, 0.65
dragging = False
lx, ly = 0.0, 0.0

print('[Python 3D Mesh] Running! Drag to rotate.')
while stage.running():
    for ev in stage.poll_events():
        t = ev.get('type')
        if t == 'button':
            if ev.get('id') == 'mode':
                wireframe = not wireframe
                stage.vibrate(20)
            elif ev.get('id') == 'reset':
                rx, ry = 0.45, 0.65
        elif t == 'touch_down':
            dragging = True; lx, ly = ev.get('nx', 0.5), ev.get('ny', 0.5)
        elif t == 'touch_move' and dragging:
            nx, ny = ev.get('nx', 0.5), ev.get('ny', 0.5)
            ry += (nx - lx) * 4.5
            rx += (ny - ly) * 4.5
            lx, ly = nx, ny
        elif t == 'touch_up':
            dragging = False
    if not dragging:
        ry += 0.022
        rx += 0.009
    w, h = stage.size()
    mvp = mat_mul(perspective(1.0, max(0.3, w / max(1, h)), 0.1, 40.0), rotate_xy_translate(rx, ry, -4.6))
    if wireframe:
        stage.draw_mesh(wire_v, wire_c, mvp=mvp, mode=1, bg=0xFF070B14)
    else:
        stage.draw_mesh(solid_v, solid_c, mvp=mvp, mode=4, bg=0xFF070B14)
    time.sleep(0.016)
