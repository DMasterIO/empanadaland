#!/usr/bin/env python3
"""Render isométrico de la playa de verano (réplica del plano de Playa.java) -> docs/playa.png.
No es una captura del juego: sirve de referencia visual."""
import sys, os
from PIL import Image, ImageDraw
L, S0, S1, L0, L1, DEPTH = 60, 4, 26, 7, 13, 5
C = dict(sand=(232, 214, 150), water=(52, 110, 200), white=(236, 236, 232), orange=(232, 136, 40), black=(34, 34, 38), red=(190, 40, 40),
         fence=(168, 130, 74), log=(110, 82, 48), plank=(172, 134, 78), roof=(100, 70, 40), umb_r=(196, 44, 44), umb_w=(240, 240, 236),
         pole=(230, 230, 226), t1=(200, 50, 50), t2=(50, 90, 200), t3=(230, 200, 60), t4=(240, 240, 240), t5=(232, 136, 40), t6=(120, 200, 60),
         flag=(44, 70, 170))
vox = {}
def S(u, v, y, c): vox[(u, v, y)] = c
for u in range(-4, L + 5):
    for v in range(-12, S1 + 3): S(u, v, 0, "sand")
for u in range(0, L + 1):
    for v in range(S0, S1 + 1): S(u, v, 0, "water")
for v in range(L0, L1 + 1):
    S(2, v, 0, "white" if v % 2 == 0 else "orange"); S(L - 2, v, 0, "white" if v % 2 == 0 else "black")
for u in (2, L - 2, L // 2):
    for v in (L0 - 1, L1 + 1):
        S(u, v, 0, "red")
        for y in (1, 2, 3): S(u, v, y, "fence")
        S(u, v, 4, "red")
towels = ["t1", "t2", "t3", "t4", "t5", "t6"]
n = 0
for u in range(4, L - 3, 6):
    v = -9 + (n % 3) * 4
    S(u, v, 1, "umb_r" if n % 2 == 0 else "umb_w")   # quitasol: 1 bloque (copa roja/blanca)
    S(u + 1, v + 1, 1, towels[n % 6]); S(u - 1, v + 1, 1, towels[(n + 3) % 6]); n += 1
tu, tv = L // 2 + 8, -6
for du in (0, 3):
    for dv in (0, 3):
        for y in range(1, 5): S(tu + du, tv + dv, y, "log")
for du in range(4):
    for dv in range(4): S(tu + du, tv + dv, 5, "plank"); S(tu + du, tv + dv, 8, "roof")
for du in (0, 3):
    for dv in (0, 3):
        for y in (6, 7): S(tu + du, tv + dv, y, "fence")
for y in (6, 7, 8): S(tu + 1, tv + 1, y, "flag") if y < 8 else None
s = 11
def proj(u, v, y):
    w = -v
    return ((u + 4) - (w + 27)) * s * 0.866, ((u + 4) + (w + 27)) * s * 0.5 - y * s
xs = [proj(*k)[0] for k in vox]; ys = [proj(*k)[1] for k in vox]
mx, my = min(xs) - 20, min(ys) - 20
W, H = int(max(xs) - mx + s * 2 + 20), int(max(ys) - my + s * 2 + 20)
im = Image.new("RGB", (W, H), (150, 196, 235)); d = ImageDraw.Draw(im)
def sh(c, k): return tuple(max(0, min(255, int(x * k))) for x in c)
for (u, v, y) in sorted(vox, key=lambda t: (t[0] - t[1] + t[2] * 0.01, t[2])):
    c = C[vox[(u, v, y)]]; x, yy = proj(u, v, y); x -= mx; yy -= my
    h = s * 0.866; q = s * 0.5
    top = [(x, yy - q), (x + h, yy), (x, yy + q), (x - h, yy)]
    left = [(x - h, yy), (x, yy + q), (x, yy + q + s), (x - h, yy + s)]
    right = [(x + h, yy), (x, yy + q), (x, yy + q + s), (x + h, yy + s)]
    d.polygon(left, fill=sh(c, 0.72)); d.polygon(right, fill=sh(c, 0.55)); d.polygon(top, fill=sh(c, 1.0))
out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(__file__), "..", "docs", "playa.png")
im.save(out); print(out, im.size)
