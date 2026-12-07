"""Genera texturas PNG pixel-art 16x16 reales por código (sin dependencias externas salvo Pillow)."""
from PIL import Image
import os, math

OUT = (0x2b, 0x1a, 0x10, 255)
def c(h, a=255):
    h = h.lstrip("#"); return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)

class Cv:
    def __init__(self, w=16, h=16): self.im = Image.new("RGBA", (w, h), (0, 0, 0, 0)); self.w, self.h = w, h
    def p(self, x, y, col):
        if 0 <= x < self.w and 0 <= y < self.h: self.im.putpixel((int(x), int(y)), col)
    def g(self, x, y): return self.im.getpixel((x, y)) if 0 <= x < self.w and 0 <= y < self.h else (0, 0, 0, 0)
    def rect(self, x0, y0, x1, y1, col):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1): self.p(x, y, col)
    def ell(self, cx, cy, rx, ry, col):
        for y in range(self.h):
            for x in range(self.w):
                if ((x + .5 - cx) / rx) ** 2 + ((y + .5 - cy) / ry) ** 2 <= 1: self.p(x, y, col)
    def line(self, x0, y0, x1, y1, col):
        n = max(abs(x1 - x0), abs(y1 - y0), 1)
        for i in range(n + 1): self.p(round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n), col)
    def outline(self, col=OUT):
        src = self.im.copy()
        for y in range(self.h):
            for x in range(self.w):
                if src.getpixel((x, y))[3] == 0:
                    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                        nx, ny = x + dx, y + dy
                        if 0 <= nx < self.w and 0 <= ny < self.h and src.getpixel((nx, ny))[3] > 0:
                            self.im.putpixel((x, y), col); break
    def shade(self):  # luz arriba-izquierda, sombra abajo-derecha
        src = self.im.copy()
        for y in range(self.h):
            for x in range(self.w):
                r, g, b, a = src.getpixel((x, y))
                if a == 0 or (r, g, b, a) == OUT: continue
                up = src.getpixel((x, y - 1))[3] if y > 0 else 0
                dn = src.getpixel((x, y + 1))[3] if y < self.h - 1 else 0
                lf = src.getpixel((x - 1, y))[3] if x > 0 else 0
                rt = src.getpixel((x + 1, y))[3] if x < self.w - 1 else 0
                k = 1.0
                if not up or not lf: k = 1.18
                if not dn or not rt: k = 0.82
                self.im.putpixel((x, y), (min(255, int(r * k)), min(255, int(g * k)), min(255, int(b * k)), a))

PAL = dict(cream=c("f1e2b8"), dough=c("e8cf94"), orange=c("e09a3c"), brown=c("8a5a2c"), dbrown=c("5a3a1c"),
           meat=c("7a3a2a"), red=c("c8302c"), green=c("4a9a3a"), white=c("f4f4f0"), blue=c("2a4aa8"),
           glass=c("cfe8f0", 200), yellow=c("f2d24a"), clay=c("b0683a"), iron=c("8c8c94"), dark=c("3a3a42"),
           wine=c("7a1a38"), wheat=c("d8b858"), straw=c("e6c870"), purple=c("5a1a4a"), amber=c("c47a2a"))

def sack(col, tie):
    k = Cv(); k.ell(8, 10, 5, 5, col); k.rect(6, 3, 10, 5, col); k.rect(5, 6, 11, 7, col)
    k.rect(6, 5, 10, 5, tie); k.p(5, 3, tie); k.p(11, 3, tie)
    k.p(7, 9, PAL["white"]); k.p(8, 10, PAL["white"]); return k
def disc(col, spot=None, n=0):
    k = Cv(); k.ell(8, 8.5, 6, 4.6, col)
    if spot: [k.p(x, y, spot) for x, y in [(6, 7), (9, 9), (8, 6), (11, 8), (5, 10)][: n or 5]]
    return k
def bowl(fill, dots=()):
    k = Cv(); k.ell(8, 10, 6.5, 4.5, PAL["clay"]); k.rect(1, 6, 14, 8, PAL["clay"])
    k.ell(8, 7, 6, 2.2, fill)
    for x, y, col in dots: k.p(x, y, col)
    k.rect(5, 13, 10, 13, PAL["dbrown"]); return k
def bottle(body, label, cork=PAL["brown"]):
    k = Cv(); k.rect(7, 1, 8, 2, cork); k.rect(7, 3, 8, 6, body); k.rect(5, 7, 10, 14, body)
    k.rect(5, 9, 10, 12, label); k.p(6, 7, PAL["white"]); k.p(6, 8, PAL["white"]); return k
def glass(liq, top=None, extra=()):
    k = Cv()
    for y in range(3, 14):
        w = 4 + (y - 3) * 0 + (0 if y > 11 else 0)
        k.rect(4 + (1 if y > 11 else 0), y, 11 - (1 if y > 11 else 0), y, PAL["glass"])
    for y in range(5 if top else 4, 13): k.rect(5 + (1 if y > 11 else 0), y, 10 - (1 if y > 11 else 0), y, liq)
    if top: k.rect(5, 4, 10, 5, top)
    for x, y, col in extra: k.p(x, y, col)
    k.p(5, 4, PAL["white"]); k.p(5, 6, PAL["white"]); return k
def empanada(fill):
    k = Cv(); k.ell(8, 9, 6.5, 5, PAL["orange"])
    for y in range(16):
        for x in range(16):
            if y < 9 and k.g(x, y)[3]: k.p(x, y, (0, 0, 0, 0)) if y < 3 else None
    for i in range(3, 14): k.p(i, 12 if i % 2 else 13, PAL["brown"])
    k.ell(8, 8.5, 3, 2, fill); k.p(5, 6, PAL["yellow"]); k.p(10, 7, PAL["yellow"]); return k
def hat():
    k = Cv(); k.ell(8, 11, 7.5, 3, PAL["straw"]); k.ell(8, 7, 4.2, 4, PAL["straw"]); k.rect(4, 9, 11, 10, PAL["red"])
    k.rect(8, 9, 9, 10, PAL["white"]); k.rect(10, 9, 11, 10, PAL["blue"])
    for x, y in [(3, 12), (6, 5), (9, 6), (12, 12), (5, 13)]: k.p(x, y, PAL["wheat"])
    return k
def manta():
    k = Cv(); k.rect(2, 3, 13, 14, PAL["red"]); k.rect(5, 2, 10, 3, PAL["red"]); k.rect(6, 3, 9, 4, (0, 0, 0, 0))
    for y in (6, 9, 12): k.rect(2, y, 13, y, PAL["white"] if y != 9 else PAL["dark"])
    k.rect(2, 14, 13, 14, PAL["dark"]); k.rect(0, 5, 1, 12, PAL["red"]); k.rect(14, 5, 15, 12, PAL["red"])
    k.p(1, 8, PAL["white"]); k.p(14, 8, PAL["white"]); return k
def spurs():
    k = Cv(); k.rect(5, 3, 9, 12, PAL["brown"]); k.rect(5, 11, 12, 13, PAL["brown"]); k.rect(10, 12, 12, 13, PAL["dbrown"])
    k.rect(5, 3, 9, 3, PAL["dbrown"])
    k.ell(13, 11, 2, 2, PAL["iron"]); k.p(13, 11, PAL["dark"]); k.p(15, 11, PAL["iron"]); k.p(13, 9, PAL["iron"]); k.p(13, 13, PAL["iron"])
    k.rect(6, 7, 8, 7, PAL["iron"]); return k
def trousers():
    k = Cv(); k.rect(3, 2, 12, 4, PAL["dbrown"]); k.rect(3, 5, 7, 14, PAL["brown"]); k.rect(8, 5, 12, 14, PAL["brown"])
    k.rect(7, 5, 8, 9, (0, 0, 0, 0)); k.rect(3, 9, 7, 10, PAL["red"]); k.rect(8, 9, 12, 10, PAL["red"]); k.rect(3, 13, 12, 14, PAL["white"])
    k.p(7, 3, PAL["yellow"]); k.p(8, 3, PAL["yellow"]); return k
def skewer():
    k = Cv(); k.line(1, 14, 14, 1, PAL["brown"])
    for (x, y, col) in [(4, 11, PAL["meat"]), (7, 8, PAL["red"]), (10, 5, PAL["cream"]), (12, 3, PAL["meat"])]:
        k.ell(x + .5, y + .5, 2.2, 2.2, col)
    return k
def sopaipilla(pebre=False):
    k = Cv(); k.ell(8, 8, 6.5, 6.5 if not pebre else 5.5, PAL["orange"])
    for x, y in [(5, 5), (9, 4), (10, 8), (6, 9), (8, 7)]: k.p(x, y, PAL["yellow"])
    if pebre:
        k.ell(8, 12, 5, 2.4, PAL["red"]); [k.p(x, 12, PAL["green"]) for x in (5, 8, 10)]; k.p(7, 11, PAL["white"])
    return k
def beans():
    k = Cv()
    for x, y in [(4, 5), (9, 4), (6, 9), (11, 9), (3, 11), (8, 12)]: k.ell(x + 1.2, y + 1.2, 2.3, 1.8, PAL["amber"]); k.p(x + 1, y + 1, PAL["orange"])
    return k

ITEMS = {
    "harina": lambda: sack(PAL["cream"], PAL["brown"]),
    "harina_tostada": lambda: sack(PAL["amber"], PAL["dbrown"]),
    "masa_empanada": lambda: disc(PAL["dough"], PAL["cream"], 3),
    "masa_sopaipilla": lambda: disc(c("e8b86a"), PAL["orange"], 4),
    "pino_carne": lambda: bowl(PAL["meat"], [(5, 7, PAL["dbrown"]), (8, 6, PAL["red"]), (10, 7, PAL["cream"]), (7, 8, PAL["dbrown"])]),
    "pebre": lambda: bowl(PAL["red"], [(5, 7, PAL["green"]), (8, 6, PAL["green"]), (10, 7, PAL["white"]), (7, 8, PAL["green"])]),
    "pastelera_choclo": lambda: bowl(PAL["yellow"], [(6, 6, PAL["white"]), (9, 7, PAL["orange"]), (11, 6, PAL["white"])]),
    "mote_cocido": lambda: bowl(PAL["cream"], [(5, 6, PAL["white"]), (8, 7, PAL["white"]), (10, 6, PAL["dough"]), (7, 5, PAL["white"])]),
    "huesillos_hidratados": beans,
    "botella_pisco": lambda: bottle(c("d8f0d0", 230), PAL["white"], PAL["red"]),
    "botella_vino_blanco": lambda: bottle(c("e8e090"), PAL["white"], PAL["green"]),
    "botella_vino_tinto": lambda: bottle(PAL["wine"], PAL["cream"], PAL["dark"]),
    "sopaipilla_cocida": lambda: sopaipilla(False),
    "empanada_pino": lambda: empanada(PAL["meat"]),
    "empanada_queso": lambda: empanada(PAL["yellow"]),
    "pastel_choclo": lambda: bowl(PAL["yellow"], [(4, 6, PAL["orange"]), (7, 5, PAL["brown"]), (10, 6, PAL["orange"]), (12, 7, PAL["brown"]), (6, 7, PAL["brown"]), (9, 8, PAL["orange"])]),
    "anticucho": skewer,
    "sopaipilla_pebre": lambda: sopaipilla(True),
    "piscola": lambda: glass(PAL["dbrown"], None, [(6, 5, PAL["white"]), (9, 6, PAL["glass"])]),
    "terremoto": lambda: glass(PAL["cream"], PAL["white"], [(6, 8, PAL["red"]), (9, 10, PAL["red"])]),
    "mote_con_huesillo": lambda: glass(PAL["amber"], None, [(6, 9, PAL["orange"]), (8, 11, PAL["orange"]), (9, 7, PAL["white"]), (7, 6, PAL["white"])]),
    "chupilca_del_diablo": lambda: glass(PAL["purple"], None, [(6, 6, PAL["red"]), (9, 9, PAL["wine"])]),
    "chupalla": hat, "manta_huaso": manta, "pantalon_huaso": trousers, "espuelas": spurs,
}

def block_tex():
    T = {}
    k = Cv(); k.rect(0, 0, 15, 15, PAL["brown"])
    for y in range(16):
        for x in range(16):
            if (x * 3 + y) % 5 == 0: k.p(x, y, PAL["dbrown"])
    T["bandera_asta"] = k
    k = Cv(); k.rect(0, 0, 15, 7, PAL["white"]); k.rect(0, 8, 15, 15, PAL["red"]); k.rect(0, 0, 6, 7, PAL["blue"])
    # estrella blanca en el cantón
    for x, y in [(3, 1), (2, 3), (3, 3), (4, 3), (1, 3), (5, 3), (2, 4), (4, 4), (3, 4), (2, 5), (4, 5)]: k.p(x, y, PAL["white"])
    for y in range(16):
        for x in range(16):
            if (x + y) % 7 == 0: r, g, b, a = k.g(x, y); k.p(x, y, (int(r * .93), int(g * .93), int(b * .93), a))
    T["bandera_tela"] = k
    k = Cv(); k.rect(0, 0, 15, 15, PAL["white"]); k.rect(0, 7, 15, 8, PAL["dough"]); T["guirnalda_cordel"] = k
    k = Cv()
    cols = [PAL["blue"], PAL["white"], PAL["red"]]
    k.rect(0, 5, 15, 5, PAL["dough"])
    for i in range(5):
        col = cols[i % 3]; x0 = i * 3 + 0
        for r in range(5): k.rect(x0 + (r // 2), 6 + r, x0 + 2 - (r // 2), 6 + r, col)
    # ajustar (último pendón recortado)
    T["guirnalda_banderines"] = k
    k = Cv(); k.rect(0, 0, 15, 15, PAL["iron"])
    for y in range(16):
        for x in range(16):
            if (x + y) % 4 == 0: k.p(x, y, PAL["dark"])
    T["parrilla_metal"] = k
    k = Cv(); k.rect(0, 0, 15, 15, c("2a1a18"))
    import random; rnd = random.Random(18)
    for _ in range(40):
        x, y = rnd.randrange(16), rnd.randrange(16); k.p(x, y, rnd.choice([c("e8501a"), c("f29a2a"), c("8a2a14"), c("f2d24a")]))
    T["parrilla_brasas"] = k
    k = Cv(); k.rect(0, 0, 15, 15, (0, 0, 0, 0))
    for x in range(0, 16, 3): k.rect(x, 0, x, 15, PAL["dark"])
    k.rect(0, 0, 15, 1, PAL["iron"]); k.rect(0, 14, 15, 15, PAL["iron"]); k.rect(0, 7, 15, 8, PAL["dark"])
    T["parrilla_rejilla"] = k
    return T

ARMOR_COL = {"chupalla": (PAL["straw"], PAL["red"]), "manta_huaso": (PAL["red"], PAL["white"]), "espuelas": (PAL["brown"], PAL["iron"])}
def armor_layers():
    """Capas de equipo 64x32 (humanoid y humanoid_leggings), disposición vanilla."""
    a, b = Cv(64, 32), Cv(64, 32)
    s, band = ARMOR_COL["chupalla"]
    # cabeza: x0..31, y0..15 -> sombrero de paja con banda tricolor
    for (x0, y0, w, h) in [(0, 8, 8, 8), (8, 8, 8, 8), (16, 8, 8, 8), (24, 8, 8, 8), (8, 0, 8, 8), (16, 0, 8, 8)]:
        for yy in range(h):
            for xx in range(w):
                col = s if (xx + yy) % 5 else PAL["wheat"]
                if y0 == 8 and yy == 6: col = [PAL["blue"], PAL["white"], PAL["red"]][xx % 3]
                a.p(x0 + xx, y0 + yy, col)
    # torso (16,16)-(40,32) y brazos (40,16)-(56,32): manta de franjas
    m, w = ARMOR_COL["manta_huaso"]
    for yy in range(16, 32):
        for xx in range(16, 56):
            if 16 <= xx < 40 or 40 <= xx < 56:
                col = m
                if (yy - 16) % 5 == 2: col = w
                if (yy - 16) % 5 == 4: col = PAL["dark"]
                a.p(xx, yy, col)
    # botas (0,16)-(16,32): piel con espuela en el costado, solo parte baja
    for yy in range(16, 32):
        for xx in range(0, 16):
            if yy >= 26: a.p(xx, yy, PAL["brown"] if (xx + yy) % 6 else PAL["dbrown"])
    for xx in (2, 6, 10, 14): a.p(xx, 30, PAL["iron"]); a.p(xx, 31, PAL["dark"])
    # leggings: piernas (0,16)-(16,32) y cintura (16,16)-(40,32) cuero con franja roja y cinturón
    for yy in range(16, 32):
        for xx in range(0, 16):
            col = PAL["brown"] if (xx + yy) % 7 else PAL["dbrown"]
            if (yy - 16) % 8 == 5: col = PAL["red"]
            b.p(xx, yy, col)
    for yy in range(16, 20):
        for xx in range(16, 40): b.p(xx, yy, PAL["dbrown"] if yy != 19 else PAL["yellow"])
    return a, b

def write_all(java_tex, bedrock_tex):
    os.makedirs(java_tex + "/item", exist_ok=True); os.makedirs(java_tex + "/block", exist_ok=True)
    os.makedirs(bedrock_tex + "/items", exist_ok=True); os.makedirs(bedrock_tex + "/blocks", exist_ok=True)
    imgs = {}
    for name, fn in ITEMS.items():
        k = fn(); k.shade(); k.outline(); imgs["item/" + name] = k.im
    for name, k in block_tex().items():
        imgs["block/" + name] = k.im
    # iconos de bloque (para inventario/catálogo): vista simple del bloque
    for n in ("bandera_chile", "guirnalda_dieciochera", "parrilla"):
        k = Cv()
        if n == "bandera_chile":
            k.rect(3, 1, 4, 14, PAL["brown"]); k.rect(5, 2, 13, 5, PAL["white"]); k.rect(5, 6, 13, 9, PAL["red"]); k.rect(5, 2, 8, 5, PAL["blue"]); k.p(6, 3, PAL["white"])
        elif n == "guirnalda_dieciochera":
            k.line(0, 3, 15, 3, PAL["dough"]); cols = [PAL["blue"], PAL["white"], PAL["red"]]
            for i in range(5):
                for r in range(5): k.rect(i * 3 + r // 2, 4 + r, i * 3 + 2 - r // 2, 4 + r, cols[i % 3])
        else:
            k.rect(1, 6, 14, 7, PAL["iron"]); k.rect(2, 8, 13, 9, c("e8501a")); k.rect(1, 6, 14, 6, PAL["white"] if False else PAL["iron"])
            for x in range(2, 14, 3): k.rect(x, 6, x, 7, PAL["dark"])
            for x in (1, 13): k.rect(x, 9, x + 1, 14, PAL["iron"])
            for x in (4, 8, 10): k.p(x, 4, c("a0a0a0")); k.p(x + 1, 2, c("c0c0c0"))
        k.shade(); k.outline(); imgs["item/" + n] = k.im
    for key, im in imgs.items():
        im.save(f"{java_tex}/{key}.png")
        sub, base = key.split("/")
        im.save(f"{bedrock_tex}/{'items' if sub == 'item' else 'blocks'}/{base}.png")
    a, b = armor_layers()
    return imgs, a.im, b.im
