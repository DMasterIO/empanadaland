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
    allitems = [i[0] for i in ALL_ITEMS]
    blocks = [b[0] for b in ALL_BLOCKS]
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
        if b == "regalo_navidad":   # el regalo se "abre" al romperlo
            ents = [{"type": "minecraft:item", "name": (n if ":" in n else f"{MOD_ID}:{n}"), "weight": w,
                     "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]}
                    for n, w, lo, hi in GIFT_LOOT]
            wj(f"{D}/loot_table/blocks/{b}.json", {"type": "minecraft:block", "pools": [{"rolls": {"type": "minecraft:uniform", "min": 1, "max": 2}, "bonus_rolls": 0, "entries": ents}]})
        else:
            wj(f"{D}/loot_table/blocks/{b}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0,
                "entries": [{"type": "minecraft:item", "name": f"{MOD_ID}:{b}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    # cultivos: modelos por etapa, blockstate por edad (0-7), botín
    for (cb, prod, seed) in CROPS:
        for st in range(4):
            wj(f"{A}/models/block/{cb}_stage{st}.json", {"parent": "minecraft:block/crop", "textures": {"crop": f"{MOD_ID}:block/{cb}_{st}"}})
        wj(f"{A}/blockstates/{cb}.json", {"variants": {f"age={age}": {"model": f"{MOD_ID}:block/{cb}_stage{CROP_STAGE[age]}"} for age in range(8)}})
        wj(f"{D}/loot_table/blocks/{cb}.json", {"type": "minecraft:block", "pools": [
            {"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": f"{MOD_ID}:{seed}"}]},
            {"rolls": 1, "bonus_rolls": 0, "conditions": [{"condition": "minecraft:block_state_property", "block": f"{MOD_ID}:{cb}", "properties": {"age": "7"}}],
             "entries": [{"type": "minecraft:item", "name": f"{MOD_ID}:{prod}", "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}}]}]}]})
    # blocks mineables
    wj(f"{root}/src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json", {"values": [f"{MOD_ID}:parrilla", f"{MOD_ID}:estufa_parafina"]})
    # armadura
    layers = {k: [{"texture": f"{MOD_ID}:huaso"}] for k in ("humanoid", "humanoid_leggings", "humanoid_baby")}
    wj(f"{A}/equipment/huaso.json", {"layers": layers})
    wj(f"{D}/tags/item/repairs_huaso_armor.json", {"values": ["minecraft:leather"]})
    wj(f"{A}/equipment/traje_bano.json", {"layers": {k: [{"texture": f"{MOD_ID}:traje_bano"}] for k in ("humanoid", "humanoid_leggings", "humanoid_baby")}})
    wj(f"{D}/tags/item/repairs_traje_bano_armor.json", {"values": ["minecraft:string"]})
    # temporadas por defecto (se copian a config/ la primera vez que corre el mod)
    wj(f"{root}/src/main/resources/empanadaland_temporadas_default.json", {
        "_ayuda": "Fechas MM-DD (hemisferio sur). Si inicio es posterior a fin, el rango cruza el fin de año. modo: auto (por fecha), on (siempre activa) u off (nunca). restringir: true = las recetas, el botín y los bloques de la temporada solo existen mientras está activa.",
        "zonaHoraria": "America/Santiago",
        "recargarAutomaticamente": True,
        "temporadas": {sid: {"nombre": es, "inicio": a, "fin": b, "modo": "auto", "restringir": rs, "saludo": hi}
                       for (sid, es, en, a, b, rs, hi) in SEASONS}})
    # recetas
    for r in RECIPES:
        res = {"id": r["result"], "count": r["count"]}
        if r["type"] == "shapeless":
            o = {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [ing(i) for i in r["ing"]], "result": res}
        elif r["type"] == "shaped":
            o = {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": r["pattern"], "key": {k: ing(v) for k, v in r["key"].items()}, "result": res}
        else:
            o = {"type": "minecraft:smelting", "category": "food", "ingredient": ing(r["ing"]), "result": {"id": r["result"]}, "experience": 0.35, "cookingtime": 200}
        sea = SEASON_OF.get(r["id"])
        if sea:
            o["fabric:load_conditions"] = [{"condition": f"{MOD_ID}:season_active", "season": sea}]
        wj(f"{D}/recipe/{r['id']}.json", o)
    # idiomas
    for code, idx in (("es_cl", 1), ("en_us", 2)):
        L = {f"tag.item.{MOD_ID}.repairs_huaso_armor": "Repara armadura de huaso" if idx == 1 else "Repairs Huaso Armor", "itemGroup.empanadaland.main": CREATIVE_TAB[0 if idx == 1 else 1], f"tag.item.{MOD_ID}.repairs_traje_bano_armor": "Repara traje de baño" if idx == 1 else "Repairs Swimsuit"}
        for t in ALL_ITEMS: L[f"item.{MOD_ID}.{t[0]}"] = t[idx]
        for t in ALL_BLOCKS: L[f"block.{MOD_ID}.{t[0]}"] = t[idx]
        for cb, _p, _s in CROPS: L[f"block.{MOD_ID}.{cb}"] = CROP_ES[cb][idx - 1]
        wj(f"{A}/lang/{code}.json", L)
    # fabric.mod.json
    wj(f"{root}/src/main/resources/fabric.mod.json", {
        "schemaVersion": 1, "id": MOD_ID, "version": "${version}", "name": "Empanadaland",
        "description": "Comida, tragos, equipamiento de huaso y temporadas chilenas (Navidad, verano, invierno, vendimia). / Chilean food, drinks, huaso gear and seasons.",
        "authors": ["Empanadaland"], "contact": {"sources": "https://github.com/DMasterIO/empanadaland"},
        "license": "MIT", "icon": f"assets/{MOD_ID}/icon.png", "environment": "*",
        "entrypoints": {"main": ["cl.empanadaland.Empanadaland"]},
        "depends": {"fabricloader": ">=0.20.1", "minecraft": "~26.3", "java": ">=25", "fabric-api": "*"}})
