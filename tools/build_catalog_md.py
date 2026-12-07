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
out.append("## Crafteos paso a paso\n\n| Resultado | Estación | Receta |\n|---|---|---|")
out += [recipe(r) for r in RECIPES]
open("CATALOGO.md", "w", encoding="utf-8").write("\n".join(out) + "\n")
