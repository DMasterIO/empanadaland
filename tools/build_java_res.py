import json, os, shutil
from data import *

def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f: json.dump(obj, f, ensure_ascii=False, indent=2); f.write("\n")

def ing(x):  # ingrediente java
    return x if not x.startswith("#") else "#minecraft:" + x[1:]

def build(root):
    A = f"{root}/src/main/resources/assets/{MOD_ID}"; D = f"{root}/src/main/resources/data/{MOD_ID}"
    shutil.rmtree(f"{root}/src/main/resources", ignore_errors=True)
    allitems = [i[0] for i in INTERMEDIATES + EXTRAS + FOODS + DRINKS + ARMOR]
    blocks = [b[0] for b in BLOCKS]
    for n in allitems:
        wj(f"{A}/models/item/{n}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD_ID}:item/{n}"}})
        wj(f"{A}/items/{n}.json", {"model": {"type": "minecraft:model", "model": f"{MOD_ID}:item/{n}"}})
    for b in blocks:
        els = []
        for e in BLOCK_MODELS[b]:
            faces = {f: {"uv": [0, 0, 16, 16], "texture": "#" + e["tex"]} for f in e["faces"]}
            els.append({"from": e["frm"], "to": e["to"], "faces": faces})
        wj(f"{A}/models/block/{b}.json", {"textures": {k: f"{MOD_ID}:block/{v}" for k, v in BLOCK_TEXTURES[b].items()} | {"particle": f"{MOD_ID}:block/{list(BLOCK_TEXTURES[b].values())[0]}"}, "elements": els})
        wj(f"{A}/items/{b}.json", {"model": {"type": "minecraft:model", "model": f"{MOD_ID}:block/{b}"}})
        wj(f"{A}/blockstates/{b}.json", {"variants": {f"facing={d}": {"model": f"{MOD_ID}:block/{b}", "y": y} for d, y in
                                                  (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
        wj(f"{D}/loot_table/blocks/{b}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
            "entries": [{"type": "minecraft:item", "name": f"{MOD_ID}:{b}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    # blocks mineables
    wj(f"{root}/src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json", {"values": [f"{MOD_ID}:parrilla"]})
    # armadura
    layers = {k: [{"texture": f"{MOD_ID}:huaso"}] for k in ("humanoid", "humanoid_leggings", "humanoid_baby")}
    wj(f"{A}/equipment/huaso.json", {"layers": layers})
    wj(f"{D}/tags/item/repairs_huaso_armor.json", {"values": ["minecraft:leather"]})
    # recetas
    for r in RECIPES:
        res = {"id": r["result"], "count": r["count"]}
        if r["type"] == "shapeless":
            o = {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [ing(i) for i in r["ing"]], "result": res}
        elif r["type"] == "shaped":
            o = {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": r["pattern"], "key": {k: ing(v) for k, v in r["key"].items()}, "result": res}
        else:
            o = {"type": "minecraft:smelting", "category": "food", "ingredient": ing(r["ing"]), "result": {"id": r["result"]}, "experience": 0.35, "cookingtime": 200}
        wj(f"{D}/recipe/{r['id']}.json", o)
    # idiomas
    for code, idx in (("es_cl", 1), ("en_us", 2)):
        L = {f"tag.item.{MOD_ID}.repairs_huaso_armor": "Repara armadura de huaso" if idx == 1 else "Repairs Huaso Armor", "itemGroup.empanadaland.main": CREATIVE_TAB[0 if idx == 1 else 1]}
        for t in INTERMEDIATES + EXTRAS + FOODS + DRINKS + ARMOR: L[f"item.{MOD_ID}.{t[0]}"] = t[idx]
        for t in BLOCKS: L[f"block.{MOD_ID}.{t[0]}"] = t[idx]
        wj(f"{A}/lang/{code}.json", L)
    # fabric.mod.json
    wj(f"{root}/src/main/resources/fabric.mod.json", {
        "schemaVersion": 1, "id": MOD_ID, "version": "${version}", "name": "Empanadaland",
        "description": "Comida, tragos dieciocheros y equipamiento de huaso chileno. / Chilean food, drinks and huaso gear.",
        "authors": ["Empanadaland"], "contact": {"sources": "https://github.com/DMasterIO/empanadaland"},
        "license": "MIT", "icon": f"assets/{MOD_ID}/icon.png", "environment": "*",
        "entrypoints": {"main": ["cl.empanadaland.Empanadaland"]},
        "depends": {"fabricloader": ">=0.20.1", "minecraft": "~26.3", "java": ">=25", "fabric-api": "*"}})
