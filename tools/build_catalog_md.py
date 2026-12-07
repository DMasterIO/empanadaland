from data import *
from build_catalog import NAMES, VAN
def nm(x):
    if x.startswith(MOD_ID + ":"): return "**" + NAMES[x.split(":")[1]] + "**"
    return VAN.get(x.replace("minecraft:", ""), x)
def eff(fx): return ", ".join(f"{EFFECT_ES[e]} {'I'*(a+1)} ({s}s)" for e, s, a in fx)
def tex(kind, n): return f"![{n}](java/src/main/resources/assets/{MOD_ID}/textures/item/{n}.png)"
def recipe(r):
    if r["type"] == "shapeless":
        from collections import Counter
        c = Counter(r["ing"]); s = " + ".join(f"{v}× {nm(k)}" if v > 1 else nm(k) for k, v in c.items()); k = "Mesa de crafteo (sin forma)"
    elif r["type"] == "shaped":
        s = "`" + " / ".join(row.replace(" ", "·") for row in r["pattern"]) + "` con " + ", ".join(f"`{k}`={nm(v)}" for k, v in r["key"].items()); k = "Mesa de crafteo (con forma; `·` = vacío)"
    else:
        s = nm(r["ing"]); k = "Horno / ahumador"
    return f"| {nm(r['result'])} ×{r['count']} | {k} | {s} |"
def table(rows, head): return head + "\n" + "|---" * head.count("|")[:0] if False else head
out = [f"# Catálogo Empanadaland {VERSION}\n", "Texturas 16×16 en `java/src/main/resources/assets/empanadaland/textures/`.\n"]
def sect(title, items, extra=None):
    out.append(f"## {title}\n")
    if extra: out.append("| | Nombre | ID | " + extra[0] + " |\n|---|---|---|---|")
    else: out.append("| | Nombre | ID |\n|---|---|---|")
    for i in items:
        t = f"<img src='java/src/main/resources/assets/{MOD_ID}/textures/item/{i[0]}.png' width='32'>"
        out.append(f"| {t} | {i[1]} | `{MOD_ID}:{i[0]}` |" + (f" {extra[1](i)} |" if extra else ""))
    out.append("")
sect("1. Ingredientes intermedios", INTERMEDIATES + EXTRAS)
sect("2. Comidas típicas", FOODS, ("Nutrición / saturación · efectos", lambda i: f"{i[3]} / {i[4]} · {eff(i[5])}"))
sect("3. Tragos dieciocheros (devuelven la botella)", DRINKS, ("Nutrición / saturación · efectos", lambda i: f"{i[3]} / {i[4]} · {eff(i[5])}"))
sect("4. Equipamiento de huaso", ARMOR, ("Protección", lambda i: str(i[5])))
out.append(f"> **Bono de conjunto:** {SET_BONUS_ES}\n")
sect("5. Bloques ornamentales", BLOCKS)
out.append("## 6. Temporadas chilenas\n")
out.append("Se activan por rango de fechas (ver README, «Temporadas»). Fechas por defecto, hemisferio sur:\n")
out.append("| Temporada | ID | Fechas por defecto | Contenido |\n|---|---|---|---|")
for sid, es, en, a, b, rs, hi in SEASONS:
    ids = [k for k, v in SEASON_OF.items() if v == sid]
    cont = ", ".join(NAMES[k] for k in ids) if ids else "Contenido base 1.1.0 (siempre disponible; solo saludo)"
    out.append(f"| {es} | `{sid}` | {a[3:]}/{a[:2]} → {b[3:]}/{b[:2]} | {cont} |")
out.append("")
def sect_season(sid):
    es = SEASON_ES[sid]
    foods = [i for i in ALL_FOODS + ALL_DRINKS if SEASON_OF.get(i[0]) == sid]
    plain = [i for i in ALL_PLAIN + ALL_ARMOR + ALL_BLOCKS if SEASON_OF.get(i[0]) == sid]
    out.append(f"### {es}\n")
    out.append("| | Nombre | ID | Nutr./Sat. · efectos |\n|---|---|---|---|")
    for i in foods:
        t = f"<img src='java/src/main/resources/assets/{MOD_ID}/textures/item/{i[0]}.png' width='32'>"
        out.append(f"| {t} | {i[1]} | `{MOD_ID}:{i[0]}` | {i[3]} / {i[4]} · {eff(i[5])} |")
    for i in plain:
        t = f"<img src='java/src/main/resources/assets/{MOD_ID}/textures/item/{i[0]}.png' width='32'>"
        out.append(f"| {t} | {i[1]} | `{MOD_ID}:{i[0]}` | — |")
    out.append("")
for sid in ("dieciocho", "navidad", "verano", "invierno", "vendimia", "anonuevo"): sect_season(sid)
out.append(f"> **Bonos de verano:** {TRAJE_BANO_BONUS_ES}\n")
out.append("## Crafteos paso a paso\n\n| Resultado | Estación | Receta |\n|---|---|---|")
out += [recipe(r) for r in RECIPES]
open("CATALOGO.md", "w", encoding="utf-8").write("\n".join(out) + "\n")
