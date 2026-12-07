import base64, io, html
from data import *
from PIL import Image

def b64(im, scale=1):
    if scale != 1: im = im.resize((im.width * scale, im.height * scale), Image.NEAREST)
    buf = io.BytesIO(); im.save(buf, "PNG"); return "data:image/png;base64," + base64.b64encode(buf.getvalue()).decode()

NAMES = {t[0]: t[1] for t in ALL_PLAIN + ALL_FOODS + ALL_DRINKS + ALL_ARMOR + ALL_BLOCKS}
EFFCOL = {"regeneration": "#e0558a", "absorption": "#e8c030", "saturation": "#d87a30", "speed": "#6ac8e8", "jump_boost": "#50d870",
          "nausea": "#7a9a30", "fire_resistance": "#e8a030", "dolphins_grace": "#50a8e8", "strength": "#c83030", "resistance": "#8a8aa0"}
VAN = {"wheat": "Trigo", "water_bucket": "Cubo de agua", "pumpkin": "Calabaza", "cooked_beef": "Carne de res cocida", "carrot": "Zanahoria",
       "beetroot": "Remolacha", "red_mushroom": "Hongo rojo", "fern": "Helecho", "milk_bucket": "Cubo de leche", "sugar": "Azúcar",
       "sweet_berries": "Bayas dulces", "glow_berries": "Bayas luminosas", "glass_bottle": "Botella de cristal", "bowl": "Cuenco",
       "apple": "Manzana", "egg": "Huevo", "cooked_chicken": "Pollo cocido", "stick": "Palo", "beef": "Carne de res cruda",
       "porkchop": "Cerdo crudo", "chicken": "Pollo crudo", "cocoa_beans": "Cacao", "ice": "Hielo", "snowball": "Bola de nieve",
       "honey_bottle": "Jugo acaramelado (miel)", "leather": "Cuero", "iron_ingot": "Lingote de hierro", "blue_wool": "Lana azul",
       "white_wool": "Lana blanca", "red_wool": "Lana roja", "paper": "Papel", "coal": "Carbón", "#wool": "Lana (cualquier color)",
       "gold_nugget": "Pepita de oro", "red_dye": "Tinte rojo", "glass_pane": "Panel de cristal", "baked_potato": "Papa asada",
       "melon_slice": "Rodaja de sandía/melón", "dried_kelp": "Alga seca", "blue_dye": "Tinte azul", "birch_planks": "Tablones de abedul",
       "spruce_leaves": "Hojas de abeto", "spruce_log": "Tronco de abeto"}

def cell(x, imgs):
    if x is None: return '<div class="slot"></div>'
    if x.startswith(MOD_ID + ":"):
        n = x.split(":")[1]; k = "item/" + n
        return f'<div class="slot" title="{html.escape(NAMES[n])}"><img src="{b64(imgs[k], 3)}"><span>{html.escape(NAMES[n])}</span></div>'
    n = x.replace("minecraft:", "")
    col = "#8c8c8c"
    return f'<div class="slot van" title="{html.escape(VAN.get(n, n))}"><b>{html.escape(VAN.get(n, n)[:2].upper())}</b><span>{html.escape(VAN.get(n, n))}</span></div>'

def grid(r, imgs):
    slots = [None] * 9
    if r["type"] == "shapeless":
        for i, x in enumerate(r["ing"]): slots[i] = x
    elif r["type"] == "shaped":
        for ri, row in enumerate(r["pattern"]):
            for ci, ch in enumerate(row):
                if ch != " ": slots[ri * 3 + ci] = r["key"][ch]
    else:
        slots[4] = r["ing"]
    kind = {"shapeless": "Mesa de crafteo (sin forma)", "shaped": "Mesa de crafteo (con forma)", "smelting": "Horno"}[r["type"]]
    out = cell(r["result"], imgs).replace("slot", "slot out", 1)
    g = "".join(cell(s, imgs) for s in slots)
    return f'<div class="recipe"><div class="kind">{kind}</div><div class="rg"><div class="g3">{g}</div><div class="arrow">➜</div>{out}<div class="cnt">×{r["count"]}</div></div></div>'

def card(n, es, en, imgs, extra="", scale=4):
    k = "item/" + n
    return f'<div class="card"><img class="px" src="{b64(imgs[k], scale)}"><h3>{html.escape(es)}</h3><small>{html.escape(en)} · <code>{MOD_ID}:{n}</code></small>{extra}</div>'

def chips(fx):
    return "".join(f'<span class="chip" style="background:{EFFCOL[e]}">{EFFECT_ES[e]} {"I"*(a+1)} · {s}s</span>' for e, s, a in fx)

def build(path, imgs, armor):
    recipes = {r["id"]: r for r in RECIPES}
    def sec(title, tid, cards): return f'<section id="{tid}"><h2>{title}</h2><div class="cards">{cards}</div></section>'
    s1 = sec("1 · Ingredientes intermedios", "ing", "".join(card(i[0], i[1], i[2], imgs) for i in INTERMEDIATES + EXTRAS))
    s2 = sec("2 · Comidas típicas", "food", "".join(card(i[0], i[1], i[2], imgs, f'<p>🍗 {i[3]} · saturación {i[4]}</p><div>{chips(i[5])}</div>') for i in FOODS))
    s3 = sec("3 · Tragos dieciocheros", "drink", "".join(card(i[0], i[1], i[2], imgs, f'<p>🍾 devuelve la botella vacía</p><div>{chips(i[5])}</div>') for i in DRINKS))
    s4 = sec("4 · Equipamiento de huaso", "armor", "".join(card(i[0], i[1], i[2], imgs, f'<p>🛡️ protección {i[5]}</p>') for i in ARMOR) +
             f'<div class="card wide"><h3>Bonificación de conjunto</h3><p>{SET_BONUS_ES}</p><img class="px" src="{b64(armor, 4)}" title="Textura de equipo 64×32"></div>')
    s5 = sec("5 · Bloques ornamentales", "blocks", "".join(card(i[0], i[1], i[2], imgs, "<p>Aparece en cofres de aldeas, puestos de saqueadores y más.</p>") for i in BLOCKS))
    steps = ""
    groups = [("Cadena de crafteo", [i[0] for i in INTERMEDIATES + EXTRAS]), ("Comidas", [i[0] for i in FOODS]), ("Tragos", [i[0] for i in DRINKS]),
              ("Armadura", [i[0] for i in ARMOR]), ("Bloques", [i[0] for i in BLOCKS])]
    for gname, ids in groups:
        steps += f"<h3 class='gh'>{gname}</h3><div class='recipes'>" + "".join(
            f'<div class="rwrap"><h4>{html.escape(NAMES[i])}</h4>{grid(recipes[i], imgs)}</div>' for i in ids) + "</div>"
    s6 = f'<section id="recipes"><h2>6 · Crafteos paso a paso</h2>{steps}</section>'
    eff = "<section id='effects'><h2>Efectos de estado</h2><div class='cards'>" + "".join(
        f'<div class="card"><span class="chip big" style="background:{c}">{EFFECT_ES[e]}</span></div>' for e, c in EFFCOL.items()) + "</div></section>"
    css = """
:root{--bg:#1d1612;--panel:#2a201a;--ink:#f4e8d0;--acc:#d9482b;--blue:#2a4aa8}
*{box-sizing:border-box}body{margin:0;background:var(--bg);color:var(--ink);font-family:system-ui,Segoe UI,sans-serif}
header{background:linear-gradient(90deg,var(--blue) 0 33%,#f4f4f0 33% 66%,var(--acc) 66%);padding:2.2rem 1rem;text-align:center;color:#111}
header h1{margin:0;font-size:2.6rem;text-shadow:0 2px 0 #fff8}header p{margin:.4rem 0 0;font-weight:600}
nav{position:sticky;top:0;background:#000c;padding:.6rem;text-align:center;z-index:5}nav a{color:var(--ink);margin:0 .6rem;text-decoration:none;font-weight:600}
main{max-width:1100px;margin:auto;padding:1rem}h2{border-bottom:3px solid var(--acc);padding-bottom:.3rem;margin-top:2.4rem}
.cards{display:grid;grid-template-columns:repeat(auto-fill,minmax(210px,1fr));gap:1rem}.card{background:var(--panel);border-radius:10px;padding:1rem;text-align:center;box-shadow:0 2px 6px #0008}
.card.wide{grid-column:1/-1}.card h3{margin:.5rem 0 .1rem}.card small{opacity:.7;display:block;margin-bottom:.4rem}.card p{margin:.3rem 0}
img.px{image-rendering:pixelated;background:#0003;border-radius:6px;max-width:100%}code{font-size:.75rem}
.chip{display:inline-block;color:#111;border-radius:99px;padding:.15rem .6rem;margin:.15rem;font-size:.78rem;font-weight:700}.chip.big{font-size:1.1rem;padding:.4rem 1rem}
.recipes{display:grid;grid-template-columns:repeat(auto-fill,minmax(360px,1fr));gap:1rem}.rwrap{background:var(--panel);border-radius:10px;padding:.8rem}
.rwrap h4{margin:.1rem 0 .4rem}.kind{font-size:.75rem;opacity:.7;margin-bottom:.3rem}.rg{display:flex;align-items:center;gap:.7rem}
.g3{display:grid;grid-template-columns:repeat(3,58px);gap:3px;background:#8b8b8b;padding:4px;border-radius:4px}
.slot{width:58px;height:58px;background:#c6c6c6;border:2px inset #555;display:flex;flex-direction:column;align-items:center;justify-content:center;font-size:.55rem;color:#222;text-align:center;overflow:hidden;line-height:1.05}
.slot img{width:34px;height:34px;image-rendering:pixelated}.slot.van b{font-size:1rem;color:#444}.slot.out{border-color:#c9a227;background:#d6d6b0}.arrow{font-size:1.6rem}.cnt{font-weight:700;font-size:1.2rem}
footer{text-align:center;opacity:.6;padding:2rem}"""
    nav = '<nav><a href="#ing">Ingredientes</a><a href="#food">Comidas</a><a href="#drink">Tragos</a><a href="#armor">Armadura</a><a href="#blocks">Bloques</a><a href="#effects">Efectos</a><a href="#recipes">Crafteos</a></nav>'
    doc = f"""<!DOCTYPE html><html lang="es-CL"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Catálogo Empanadaland {VERSION}</title><style>{css}</style></head><body>
<header><h1>🥟 Empanadaland {VERSION}</h1><p>Mod / add-on chileno para Minecraft Java (Fabric) y Bedrock</p></header>{nav}
<main>{s1}{s2}{s3}{s4}{s5}{eff}{s6}</main><footer>Empanadaland {VERSION} · Texturas 16×16 generadas por código · ¡Viva Chile!</footer></body></html>"""
    open(path, "w", encoding="utf-8").write(doc)
