import json, os, shutil, uuid
from data import *
from textures import Cv, PAL

NS = uuid.UUID("0a5e5a4d-2018-4e1c-9a1a-1e0000000118")
U = lambda n: str(uuid.uuid5(NS, n))
FMT = "1.21.100"
def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f: json.dump(obj, f, ensure_ascii=False, indent=2); f.write("\n")
def wt(path, s):
    os.makedirs(os.path.dirname(path), exist_ok=True); open(path, "w", encoding="utf-8").write(s)

def ing(x):
    if x.startswith("#"): return {"tag": "minecraft:" + x[1:]}
    return {"item": x}

def build(bp, rp, imgs, armor_a, armor_b, icon, swim_b):
    for d in (bp, rp): shutil.rmtree(d, ignore_errors=True)
    mods = [t[0] for t in ALL_ITEMS]
    # --- manifests
    ver = [1, 2, 0]
    wj(f"{bp}/manifest.json", {"format_version": 2,
        "header": {"name": "Empanadaland BP 1.2.0", "description": "Behavior pack: comidas, tragos, armadura huaso, bloques y temporadas chilenas.",
                   "uuid": U("bp-header"), "version": ver, "min_engine_version": [1, 21, 100]},
        "modules": [{"type": "data", "uuid": U("bp-data"), "version": ver},
                    {"type": "script", "language": "javascript", "uuid": U("bp-script"), "version": ver, "entry": "scripts/main.js"}],
        "dependencies": [{"uuid": U("rp-header"), "version": ver}, {"module_name": "@minecraft/server", "version": "2.0.0"}]})
    wj(f"{rp}/manifest.json", {"format_version": 2,
        "header": {"name": "Empanadaland RP 1.2.0", "description": "Resource pack: texturas 16x16, modelos y traducciones.",
                   "uuid": U("rp-header"), "version": ver, "min_engine_version": [1, 21, 100]},
        "modules": [{"type": "resources", "uuid": U("rp-res"), "version": ver}],
        "dependencies": [{"uuid": U("bp-header"), "version": ver}]})
    icon.save(f"{bp}/pack_icon.png"); icon.save(f"{rp}/pack_icon.png")
    # --- texturas
    for key, im in imgs.items():
        sub, base = key.split("/")
        os.makedirs(f"{rp}/textures/items", exist_ok=True); os.makedirs(f"{rp}/textures/blocks", exist_ok=True)
        im.save(f"{rp}/textures/{'items' if sub == 'item' else 'blocks'}/{MOD_ID}_{base}.png")
    os.makedirs(f"{rp}/textures/models/armor", exist_ok=True)
    armor_a.save(f"{rp}/textures/models/armor/huaso_1.png"); armor_b.save(f"{rp}/textures/models/armor/huaso_2.png")
    swim_b.save(f"{rp}/textures/models/armor/traje_bano_2.png")
    wj(f"{rp}/textures/item_texture.json", {"resource_pack_name": "empanadaland", "texture_name": "atlas.items",
        "texture_data": {f"{MOD_ID}_{n}": {"textures": f"textures/items/{MOD_ID}_{n}"} for n in mods}})
    wj(f"{rp}/textures/terrain_texture.json", {"resource_pack_name": "empanadaland", "texture_name": "atlas.terrain", "padding": 8, "num_mip_levels": 4,
        "texture_data": {f"{MOD_ID}_{v}": {"textures": f"textures/blocks/{MOD_ID}_{v}"} for b in BLOCK_TEXTURES.values() for v in b.values()}})
    wj(f"{rp}/blocks.json", {"format_version": [1, 1, 0], **{f"{MOD_ID}:{b[0]}": {"sound": "wood" if b[0] not in BLOCKS_METAL else "metal"} for b in ALL_BLOCKS}, **{f"{MOD_ID}:{c[0]}": {"sound": "grass"} for c in CROPS}})
    # --- items
    def item_base(i, cat, grp, extra):
        comps = {"minecraft:icon": {"textures": {"default": f"{MOD_ID}_{i}"}}, "minecraft:display_name": {"value": f"item.{MOD_ID}:{i}.name"}}
        comps.update(extra)
        return {"format_version": FMT, "minecraft:item": {"description": {"identifier": f"{MOD_ID}:{i}",
                "menu_category": {"category": cat, "group": grp}}, "components": comps}}
    for (i, *_r) in ALL_PLAIN:
        wj(f"{bp}/items/{i}.json", item_base(i, "items", "itemGroup.name.miscFood", {"minecraft:max_stack_size": 1 if i == "tabla_surf" else 64,
            **({"minecraft:block_placer": {"block": f"{MOD_ID}:{[c[0] for c in CROPS if c[2] == i][0]}", "use_on": ["minecraft:farmland"]}} if i.startswith("semillas_") else {})}))
    for (i, es, en, nut, sat, fx) in ALL_FOODS:
        wj(f"{bp}/items/{i}.json", item_base(i, "items", "itemGroup.name.miscFood", {"minecraft:max_stack_size": 64,
            "minecraft:use_modifiers": {"use_duration": 1.6, "movement_modifier": 0.35},
            "minecraft:food": {"nutrition": nut, "saturation_modifier": sat, "can_always_eat": False}}))
    for (i, es, en, nut, sat, fx) in ALL_DRINKS:
        wj(f"{bp}/items/{i}.json", item_base(i, "items", "itemGroup.name.potion", {"minecraft:max_stack_size": 16,
            "minecraft:use_animation": "drink", "minecraft:use_modifiers": {"use_duration": 1.6, "movement_modifier": 0.35},
            "minecraft:food": {"nutrition": nut, "saturation_modifier": sat, "can_always_eat": True, "using_converts_to": "minecraft:glass_bottle"}}))
    SLOT = {"head": ("slot.armor.head", "armor_head", "helmet", "helmet_layer_visible"), "chest": ("slot.armor.chest", "armor_torso", "chestplate", "chest_layer_visible"), "legs": ("slot.armor.legs", "armor_legs", "leggings", "leg_layer_visible"), "feet": ("slot.armor.feet", "armor_feet", "boots", "boot_layer_visible")}
    for (i, es, en, jslot, slot, prot, dur) in ALL_ARMOR:
        s, ench, geo, var = SLOT[slot]
        wj(f"{bp}/items/{i}.json", item_base(i, "equipment", f"itemGroup.name.{geo}", {"minecraft:max_stack_size": 1,
            "minecraft:durability": {"max_durability": dur}, "minecraft:enchantable": {"slot": ench, "value": 12},
            "minecraft:wearable": {"slot": s, "protection": prot},
            "minecraft:repairable": {"repair_items": [{"items": ["minecraft:leather" if ARMOR_SET[i] == "huaso" else "minecraft:string"], "repair_amount": "context.other->query.remaining_durability + 0.25 * context.other->query.max_durability"}]}}))
        wj(f"{rp}/attachables/{i}.json", {"format_version": "1.10.0", "minecraft:attachable": {"description": {
            "identifier": f"{MOD_ID}:{i}", "materials": {"default": "armor", "enchanted": "armor_enchanted"},
            "textures": {"default": f"textures/models/armor/{ARMOR_SET[i]}_" + ("2" if slot == "legs" else "1"), "enchanted": "textures/misc/enchanted_item_glint"},
            "geometry": {"default": f"geometry.humanoid.armor.{geo}"}, "scripts": {"parent_setup": f"variable.{var} = 0.0;"},
            "render_controllers": ["controller.render.armor"]}}})
    # --- bloques
    for (b, es, en) in ALL_BLOCKS:
        geo = {"format_version": "1.12.0", "minecraft:geometry": [{"description": {"identifier": f"geometry.{MOD_ID}_{b}",
            "texture_width": 16, "texture_height": 16, "visible_bounds_width": 3, "visible_bounds_height": 3, "visible_bounds_offset": [0, 1, 0]},
            "bones": []}]}
        for n, e in enumerate(BLOCK_MODELS[b]):
            f, t = e["frm"], e["to"]
            uv = {fc: {"uv": [0, 0], "uv_size": [16, 16], "material_instance": e["tex"]} for fc in e["faces"]}
            geo["minecraft:geometry"][0]["bones"].append({"name": f"b{n}", "pivot": [0, 0, 0], "cubes": [{
                "origin": [f[0] - 8, f[1], f[2] - 8], "size": [t[0] - f[0], t[1] - f[1], t[2] - f[2]], "uv": uv}]})
        wj(f"{rp}/models/blocks/{b}.geo.json", geo)
        mi = {"*": {"texture": f"{MOD_ID}_{list(BLOCK_TEXTURES[b].values())[0]}", "render_method": "alpha_test"}}
        for k, v in BLOCK_TEXTURES[b].items(): mi[k] = {"texture": f"{MOD_ID}_{v}", "render_method": "alpha_test"}
        sel = {"origin": [-8, 0, -8], "size": [16, 16, 16]} if b != "parrilla" else {"origin": [-7, 0, -6], "size": [14, 9.5, 12]}
        coll = {"origin": [-1, 0, -1], "size": [2, 16, 2]} if b == "bandera_chile" else (sel if b == "parrilla" else {"origin": [0, 0, 0], "size": [0, 0, 0]})
        if b not in ("bandera_chile", "guirnalda_dieciochera", "parrilla"):   # bloques de temporada: caja = envolvente del modelo
            els = BLOCK_MODELS[b]
            lo = [min(e["frm"][k] for e in els) for k in range(3)]; hi = [max(e["to"][k] for e in els) for k in range(3)]
            sel = {"origin": [lo[0] - 8, lo[1], lo[2] - 8], "size": [hi[0] - lo[0], hi[1] - lo[1], hi[2] - lo[2]]}
            coll = sel
        comps = {"minecraft:geometry": f"geometry.{MOD_ID}_{b}", "minecraft:material_instances": mi,
                 "minecraft:selection_box": sel, "minecraft:collision_box": coll,
                 "minecraft:destructible_by_mining": {"seconds_to_destroy": 2.0 if b in BLOCKS_METAL else 0.5},
                 "minecraft:destructible_by_explosion": {"explosion_resistance": 3.0},
                 "minecraft:loot": f"loot_tables/blocks/{b}.json", "minecraft:display_name": f"tile.{MOD_ID}:{b}.name"}
        if b in BLOCK_LIGHT: comps["minecraft:light_emission"] = BLOCK_LIGHT[b]
        if b == "parrilla":
            comps.update({"minecraft:light_emission": 7, "minecraft:tick": {"interval_range": [10, 20], "looping": True},
                          "minecraft:custom_components": [f"{MOD_ID}:parrilla_brasas"]})
        perms = [{"condition": f"q.block_state('minecraft:cardinal_direction') == '{d}'", "components": {"minecraft:transformation": {"rotation": [0, y, 0]}}}
                 for d, y in (("north", 180), ("east", 90), ("south", 0), ("west", 270))]
        wj(f"{bp}/blocks/{b}.json", {"format_version": FMT, "minecraft:block": {"description": {"identifier": f"{MOD_ID}:{b}",
            "menu_category": {"category": "construction", "group": "itemGroup.name.decoration"} if b not in BLOCKS_METAL else {"category": "items"},
            "traits": {"minecraft:placement_direction": {"enabled_states": ["minecraft:cardinal_direction"]}}},
            "components": comps, "permutations": perms}})
        if b == "regalo_navidad":   # el regalo se "abre" al romperlo
            wj(f"{bp}/loot_tables/blocks/{b}.json", {"pools": [{"rolls": {"min": 1, "max": 2}, "entries": [
                {"type": "item", "name": (n if ":" in n else f"{MOD_ID}:{n}"), "weight": w,
                 "functions": [{"function": "set_count", "count": {"min": lo, "max": hi}}]} for n, w, lo, hi in GIFT_LOOT]}]})
        else:
            wj(f"{bp}/loot_tables/blocks/{b}.json", {"pools": [{"rolls": 1, "entries": [{"type": "item", "name": f"{MOD_ID}:{b}"}]}]})
    for (cb, prod, seed) in CROPS:
        geo_mi = {f"s{i}": {"texture": f"{MOD_ID}_{cb}_{i}", "render_method": "alpha_test"} for i in range(4)}
        perms = [{"condition": f"q.block_state('{MOD_ID}:crecimiento') == {age}", "components": {
                    "minecraft:material_instances": {"*": {"texture": f"{MOD_ID}_{cb}_{CROP_STAGE[age]}", "render_method": "alpha_test"}}}}
                 for age in range(8)]
        perms.append({"condition": f"q.block_state('{MOD_ID}:crecimiento') == 7", "components": {"minecraft:loot": f"loot_tables/blocks/{cb}_maduro.json"}})
        wj(f"{bp}/blocks/{cb}.json", {"format_version": FMT, "minecraft:block": {"description": {"identifier": f"{MOD_ID}:{cb}",
            "states": {f"{MOD_ID}:crecimiento": list(range(8))}, "menu_category": {"category": "none"}},
            "components": {"minecraft:geometry": "minecraft:geometry.cross",
                           "minecraft:material_instances": {"*": {"texture": f"{MOD_ID}_{cb}_0", "render_method": "alpha_test"}},
                           "minecraft:collision_box": False, "minecraft:selection_box": {"origin": [-6, 0, -6], "size": [12, 10, 12]},
                           "minecraft:destructible_by_mining": {"seconds_to_destroy": 0},
                           "minecraft:placement_filter": {"conditions": [{"allowed_faces": ["up"], "block_filter": ["minecraft:farmland"]}]},
                           "minecraft:loot": f"loot_tables/blocks/{cb}.json",
                           "minecraft:tick": {"interval_range": [200, 400], "looping": True},
                           "minecraft:custom_components": [f"{MOD_ID}:crecer"],
                           "minecraft:display_name": f"tile.{MOD_ID}:{cb}.name"},
            "permutations": perms}})
        wj(f"{bp}/loot_tables/blocks/{cb}.json", {"pools": [{"rolls": 1, "entries": [{"type": "item", "name": f"{MOD_ID}:{seed}"}]}]})
        wj(f"{bp}/loot_tables/blocks/{cb}_maduro.json", {"pools": [
            {"rolls": 1, "entries": [{"type": "item", "name": f"{MOD_ID}:{seed}"}]},
            {"rolls": 1, "entries": [{"type": "item", "name": f"{MOD_ID}:{prod}", "functions": [{"function": "set_count", "count": {"min": 1, "max": 3}}]}]}]})
    # el icono de bloque (inventario) usa item_texture
    # --- recetas
    for r in RECIPES:
        rid = f"{MOD_ID}:{r['id']}"
        res = {"item": r["result"], "count": r["count"]}
        if r["type"] == "shapeless":
            o = {"minecraft:recipe_shapeless": {"description": {"identifier": rid}, "tags": ["crafting_table"], "ingredients": [ing(i) for i in r["ing"]], "result": res}}
        elif r["type"] == "shaped":
            o = {"minecraft:recipe_shaped": {"description": {"identifier": rid}, "tags": ["crafting_table"], "pattern": r["pattern"], "key": {k: ing(v) for k, v in r["key"].items()}, "result": res}}
        else:
            o = {"minecraft:recipe_furnace": {"description": {"identifier": rid}, "tags": ["furnace", "smoker"], "input": r["ing"], "output": r["result"]}}
        wj(f"{bp}/recipes/{r['id']}.json", {"format_version": "1.20.10", **o})
    # --- loot de cofres (tabla propia, ver README)
    wj(f"{bp}/loot_tables/chests/empanadaland_despensa.json", {"pools": [{"rolls": {"min": 2, "max": 4}, "entries": [
        {"type": "item", "name": f"{MOD_ID}:{n}", "weight": w, "functions": [{"function": "set_count", "count": {"min": 1, "max": 3}}]} for n, w in LOOT_ITEMS]}]})
    for sid, lst in SEASON_LOOT.items():
        if not lst: continue
        wj(f"{bp}/loot_tables/chests/empanadaland_{sid}.json", {"pools": [{"rolls": {"min": 2, "max": 4}, "entries": [
            {"type": "item", "name": (n if ":" in n else f"{MOD_ID}:{n}"), "weight": w, "functions": [{"function": "set_count", "count": {"min": 1, "max": 3}}]} for n, w in lst]}]})
    # --- idiomas
    for code, idx in (("es_MX", 1), ("es_ES", 1), ("en_US", 2), ("en_GB", 2)):
        L = []
        for t in ALL_ITEMS: L.append(f"item.{MOD_ID}:{t[0]}.name={t[idx]}")
        for t in ALL_BLOCKS: L.append(f"tile.{MOD_ID}:{t[0]}.name={t[idx]}"); L.append(f"item.{MOD_ID}:{t[0]}.name={t[idx]}")
        for cb, _p, _s in CROPS: L.append(f"tile.{MOD_ID}:{cb}.name={CROP_ES[cb][idx - 1]}")
        wt(f"{rp}/texts/{code}.lang", "\n".join(L) + "\n")
    wj(f"{rp}/texts/languages.json", ["en_US", "en_GB", "es_ES", "es_MX"])
    # --- script
    fx = {f"{MOD_ID}:{t[0]}": [[e, s * 20, a] for (e, s, a) in t[5]] for t in ALL_FOODS + ALL_DRINKS}
    js = f'''// Empanadaland 1.2.0 - efectos de comidas/tragos, bono del conjunto huaso, brasas de la parrilla y temporadas chilenas.
import {{ world, system, EquipmentSlot, ItemStack }} from "@minecraft/server";
import "./zona_spawn.js";

const EFFECTS = {json.dumps(fx, indent=2)};

world.afterEvents.itemCompleteUse.subscribe((ev) => {{
  const list = EFFECTS[ev.itemStack?.typeId];
  if (!list || !ev.source) return;
  for (const [id, ticks, amp] of list) ev.source.addEffect(id, ticks, {{ amplifier: amp }});
}});

const eq = (p, slot) => p.getComponent("minecraft:equippable")?.getEquipment(slot)?.typeId;
system.runInterval(() => {{
  for (const p of world.getAllPlayers()) {{
    const feet = eq(p, EquipmentSlot.Feet) === "{MOD_ID}:espuelas";
    const full = eq(p, EquipmentSlot.Head) === "{MOD_ID}:chupalla" && eq(p, EquipmentSlot.Chest) === "{MOD_ID}:manta_huaso" && eq(p, EquipmentSlot.Legs) === "{MOD_ID}:pantalon_huaso" && feet;
    if (full) {{
      p.addEffect("speed", 60, {{ amplifier: 1, showParticles: false }});
      p.addEffect("resistance", 60, {{ amplifier: 0, showParticles: false }});
    }} else if (feet) {{
      p.addEffect("speed", 60, {{ amplifier: 0, showParticles: false }});
    }}
  }}
}}, 20);

system.beforeEvents.startup.subscribe(({{ blockComponentRegistry }}) => {{
  blockComponentRegistry.registerCustomComponent("{MOD_ID}:parrilla_brasas", {{
    onTick(e) {{
      const l = e.block.location;
      try {{
        e.dimension.spawnParticle("minecraft:campfire_smoke_particle", {{ x: l.x + 0.5, y: l.y + 1.0, z: l.z + 0.5 }});
        e.dimension.spawnParticle("minecraft:basic_flame_particle", {{ x: l.x + 0.3 + Math.random() * 0.4, y: l.y + 0.7, z: l.z + 0.3 + Math.random() * 0.4 }});
      }} catch (_) {{}}
    }},
  }});
}});
'''
    js += SEASON_JS.replace("__SEASONS__", json.dumps([
        {"id": a[0], "nombre": a[1], "inicio": [int(a[3][:2]), int(a[3][3:])], "fin": [int(a[4][:2]), int(a[4][3:])], "restringir": a[5], "saludo": a[6]}
        for a in SEASONS], ensure_ascii=False, indent=2)).replace("__ITEMS__", json.dumps({f"{MOD_ID}:{k}": v for k, v in SEASON_OF.items()}, indent=2)).replace("__MOD__", MOD_ID)
    wt(f"{bp}/scripts/main.js", js)
    shutil.copyfile(os.path.join(os.path.dirname(os.path.abspath(__file__)), "bedrock_zona_spawn.js"), f"{bp}/scripts/zona_spawn.js")


SEASON_JS = r"""
// ===================== TEMPORADAS CHILENAS =====================
// Edita las fechas aquí (mes 1-12, día) o fuérzalas en el juego con:
//   /scriptevent __MOD__:temporada <id> <on|off|auto>     (requiere permisos de operador)
//   /scriptevent __MOD__:temporadas                       (lista el estado)
// "restringir": true = fuera de temporada no se pueden comer/usar/colocar sus ítems.
// Las recetas de Bedrock no pueden condicionarse por fecha: se bloquea el USO, no el crafteo.
const SEASONS = __SEASONS__;
const SEASON_ITEMS = __ITEMS__;
const BLOQUEAR_FUERA_DE_TEMPORADA = true;
const PROP = "__MOD__:temporadas";

function overrides() {
  try { return JSON.parse(world.getDynamicProperty(PROP) ?? "{}"); } catch (_) { return {}; }
}
function inRange(s, now) {
  const md = (now.getMonth() + 1) * 100 + now.getDate();
  const a = s.inicio[0] * 100 + s.inicio[1], b = s.fin[0] * 100 + s.fin[1];
  return a <= b ? md >= a && md <= b : md >= a || md <= b;
}
function isActive(s) {
  const o = overrides()[s.id];
  if (o === "on") return true;
  if (o === "off") return false;
  return inRange(s, new Date());
}
function available(id) {
  const s = SEASONS.find((x) => x.id === id);
  return !s || !s.restringir || isActive(s);
}
const mensajeFuera = (id) => "§e" + (SEASONS.find((x) => x.id === id)?.nombre ?? id) + ": fuera de temporada.";

world.beforeEvents.itemUse.subscribe((ev) => {
  const sea = SEASON_ITEMS[ev.itemStack?.typeId];
  if (!BLOQUEAR_FUERA_DE_TEMPORADA || !sea || available(sea)) return;
  ev.cancel = true;
  const p = ev.source;
  system.run(() => p.onScreenDisplay.setActionBar(mensajeFuera(sea)));
});

world.afterEvents.playerPlaceBlock.subscribe((ev) => {
  const sea = SEASON_ITEMS[ev.block.typeId];
  if (!BLOQUEAR_FUERA_DE_TEMPORADA || !sea || available(sea)) return;
  const { dimension, block, player } = ev;
  const loc = { x: block.location.x + 0.5, y: block.location.y + 0.5, z: block.location.z + 0.5 };
  const id = block.typeId;
  block.setType("minecraft:air");
  dimension.spawnItem(new ItemStack(id, 1), loc);
  player.onScreenDisplay.setActionBar(mensajeFuera(sea));
});

// Traje de baño (puesto) y tabla de surf (en la mano): Gracia del delfín en el agua.
system.runInterval(() => {
  for (const p of world.getAllPlayers()) {
    if (!p.isInWater) continue;
    const e = p.getComponent("minecraft:equippable");
    if (!e) continue;
    let amp = -1;
    if (e.getEquipment(EquipmentSlot.Legs)?.typeId === "__MOD__:traje_bano" && available("verano")) amp = 0;
    const held = [EquipmentSlot.Mainhand, EquipmentSlot.Offhand].some((s) => e.getEquipment(s)?.typeId === "__MOD__:tabla_surf");
    if (held && available("verano")) amp = 1;
    if (amp >= 0) p.addEffect("dolphins_grace", 60, { amplifier: amp, showParticles: false });
  }
}, 20);

// Volantín (en la mano, con cielo despejado): Caída lenta. Siempre disponible (Fiestas Patrias es contenido base).
system.runInterval(() => {
  for (const p of world.getAllPlayers()) {
    const e = p.getComponent("minecraft:equippable");
    const held = [EquipmentSlot.Mainhand, EquipmentSlot.Offhand].some((s) => e?.getEquipment(s)?.typeId === "__MOD__:volantin");
    if (!held || !available("dieciocho")) continue;
    try {
      const top = p.dimension.getTopmostBlock({ x: Math.floor(p.location.x), z: Math.floor(p.location.z) });
      if (!top || top.location.y < p.location.y) p.addEffect("slow_falling", 60, { amplifier: 0, showParticles: false });
    } catch (_) {}
  }
}, 20);

// Crecimiento de tomates y cebollas (cultivo_*): sube el estado «crecimiento» de 0 a 7.
system.beforeEvents.startup.subscribe(({ blockComponentRegistry }) => {
  blockComponentRegistry.registerCustomComponent("__MOD__:crecer", {
    onTick(e) {
      const key = "__MOD__:crecimiento";
      const g = e.block.permutation.getState(key);
      if (typeof g !== "number" || g >= 7) return;
      const below = e.block.below();
      if (below?.typeId !== "minecraft:farmland") return;
      if (Math.random() < 0.55) e.block.setPermutation(e.block.permutation.withState(key, g + 1));
    },
  });
});

// Harina de hueso sobre un cultivo: avanza 2-4 etapas (como el trigo vanilla).
world.afterEvents.playerInteractWithBlock.subscribe((ev) => {
  if (ev.itemStack?.typeId !== "minecraft:bone_meal") return;
  const key = "__MOD__:crecimiento";
  const g = ev.block.permutation.getState(key);
  if (typeof g !== "number" || g >= 7) return;
  ev.block.setPermutation(ev.block.permutation.withState(key, Math.min(7, g + 2 + Math.floor(Math.random() * 3))));
  const slot = ev.player.getComponent("minecraft:inventory")?.container?.getSlot(ev.player.selectedSlotIndex);
  if (slot) { if (slot.amount > 1) slot.amount -= 1; else slot.setItem(undefined); }
});

// Saludo de temporada al entrar al mundo.
world.afterEvents.playerSpawn.subscribe((ev) => {
  if (!ev.initialSpawn) return;
  for (const s of SEASONS) if (isActive(s) && s.saludo) ev.player.sendMessage("§6[Empanadaland] §f" + s.saludo);
});

// Control para administradores.
system.afterEvents.scriptEventReceive.subscribe((ev) => {
  const say = (m) => (ev.sourceEntity?.sendMessage ? ev.sourceEntity.sendMessage(m) : world.sendMessage(m));
  if (ev.id === "__MOD__:temporadas") {
    const o = overrides();
    for (const s of SEASONS) say(`§6${s.id}§f (${s.nombre}): ${isActive(s) ? "§aACTIVA" : "§7inactiva"}§f · modo ${o[s.id] ?? "auto"} · ${s.inicio[1]}/${s.inicio[0]} a ${s.fin[1]}/${s.fin[0]}${s.restringir ? "" : " · contenido siempre disponible"}`);
  } else if (ev.id === "__MOD__:temporada") {
    const [id, modo] = ev.message.trim().split(/\s+/);
    if (!SEASONS.some((s) => s.id === id) || !["on", "off", "auto"].includes(modo)) {
      say("§cUso: /scriptevent __MOD__:temporada <" + SEASONS.map((s) => s.id).join("|") + "> <on|off|auto>");
      return;
    }
    const o = overrides();
    if (modo === "auto") delete o[id]; else o[id] = modo;
    world.setDynamicProperty(PROP, JSON.stringify(o));
    say(`§aTemporada ${id}: ${modo}`);
  }
});
"""
