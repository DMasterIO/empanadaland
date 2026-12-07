#!/usr/bin/env python3
"""Render isométrico del hipódromo (réplica del plano de Hipodromo.java) -> docs/hipodromo.png.
No es una captura del juego: sirve de referencia visual de cómo queda la estructura."""
import sys, os
from PIL import Image, ImageDraw
L, HW = 64, 6
C = dict(grass=(96, 168, 64), dirt=(134, 96, 67), white=(236, 236, 232), black=(34, 34, 38), blue=(44, 70, 170), red=(190, 40, 40),
         wblue=(50, 70, 180), wred=(176, 44, 44), wwhite=(230, 230, 226), wblack=(30, 30, 34), fence=(168, 130, 74), spruce=(112, 82, 48),
         dark=(66, 46, 28), flagw=(244, 244, 240))
vox = {}
def S(u, v, y, c): vox[(u, v, y)] = c
for u in range(-4, L + 5):
    for v in range(-10, 16): S(u, v, 0, "grass")
for u in range(0, L + 1):
    for v in range(-HW, HW + 1): S(u, v, 0, "dirt")
for v in range(-HW, HW + 1):
    S(2, v, 0, "white"); w = (v & 1) == 0
    S(L - 2, v, 0, "white" if w else "black"); S(L - 1, v, 0, "black" if w else "white")
for u in range(0, L + 1): S(u, -HW - 1, 1, "fence"); S(u, HW + 1, 1, "fence")
for u, start in ((2, True), (L - 2, False)):
    for y in (1, 2, 3): S(u, -HW, y, "fence"); S(u, HW, y, "fence")
    for v in range(-HW, HW + 1):
        S(u, v, 4, ("wblue" if v < -2 else "wred" if v > 2 else "wwhite") if start else ("wwhite" if (v & 1) == 0 else "wblack"))
u0, u1 = 6, L - 6
for u in range(u0, u1 + 1):
    for k in range(4):
        for y in range(1, k + 2):
            seg = ((u - u0) // 4) % 3
            S(u, HW + 3 + k, y, ("wblue", "wwhite", "wred")[seg] if k == 0 else "spruce")
for u in range(u0, u1 + 1, 10):
    for y in range(1, 7): S(u, HW + 7, y, "fence")
    for y in range(2, 7): S(u, HW + 3, y, "fence")
for u in range(u0, u1 + 1):
    for v in range(HW + 3, HW + 8): S(u, v, 7, "dark")
for u in (0, L):
    for v in (-HW - 4, HW + 9):
        S(u, v, 1, "blue"); S(u, v, 2, "wwhite") ; S(u, v, 3, "red")
for side in (-HW - 3, HW + 2):
    for u in range(0, L + 1, 8):
        for y in range(1, 5): S(u, side, y, "fence")
        for du in range(1, 8):
            if u + du < L: S(u + du, side, 4, ("blue", "flagw", "red")[(u + du) % 3])

s = 11
def proj(u, v, y):
    w = -v
    return ((u + 4) - (w + 15)) * s * 0.866, ((u + 4) + (w + 15)) * s * 0.5 - y * s
xs = [proj(u, v, y)[0] for (u, v, y) in vox]; ys = [proj(u, v, y)[1] for (u, v, y) in vox]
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
out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(__file__), "..", "docs", "hipodromo.png")
im.save(out); print(out, im.size)
