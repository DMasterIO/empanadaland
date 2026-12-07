// Empanadaland - zonas de spawn seguras (Bedrock).
// Administración (solo operadores, vía /scriptevent):
//   /scriptevent empanadaland:zona crear <nombre> <x1> <y1> <z1> <x2> <y2> <z2>
//   /scriptevent empanadaland:zona aqui <nombre> <radio>        (cubo centrado en quien ejecuta)
//   /scriptevent empanadaland:zona eliminar <nombre>
//   /scriptevent empanadaland:zona lista
//   /scriptevent empanadaland:zona opcion <nombre> <aventura|hostiles|danio> <true|false>
// Dentro de la zona: jugadores en supervivencia pasan a aventura (usan cofres/puertas, no rompen ni colocan),
// los monstruos hostiles se eliminan (los pasivos viven) y nadie recibe daño (Resistencia máxima).
import { world, system, GameMode } from "@minecraft/server";

const PROP_ZONAS = "empanadaland:zonas";
const PROP_PREVIOS = "empanadaland:modos_previos";

const load = (key) => { try { return JSON.parse(world.getDynamicProperty(key) ?? "null") ?? (key === PROP_ZONAS ? [] : {}); } catch (_) { return key === PROP_ZONAS ? [] : {}; } };
const save = (key, v) => world.setDynamicProperty(key, JSON.stringify(v));

const inside = (z, dimId, loc) =>
  z.dim === dimId &&
  loc.x >= z.min[0] && loc.x < z.max[0] + 1 &&
  loc.y >= z.min[1] && loc.y < z.max[1] + 1 &&
  loc.z >= z.min[2] && loc.z < z.max[2] + 1;

const reply = (ev, msg) => {
  const src = ev.sourceEntity;
  if (src && typeof src.sendMessage === "function") src.sendMessage(msg); else world.sendMessage(msg);
};

const describe = (z) => `${z.name} [${z.dim}] (${z.min.join(", ")}) -> (${z.max.join(", ")}) | aventura=${z.aventura} hostiles=${z.hostiles} danio=${z.danio}`;

system.afterEvents.scriptEventReceive.subscribe((ev) => {
  if (ev.id !== "empanadaland:zona") return;
  const [cmd, name, ...rest] = ev.message.trim().split(/\s+/);
  const zonas = load(PROP_ZONAS);
  const idx = zonas.findIndex((z) => z.name.toLowerCase() === (name ?? "").toLowerCase());
  switch (cmd) {
    case "crear":
    case "aqui": {
      if (!name) return reply(ev, "§cFalta el nombre de la zona.");
      let a, b;
      if (cmd === "crear") {
        const n = rest.map(Number);
        if (n.length !== 6 || n.some(Number.isNaN)) return reply(ev, "§cUso: crear <nombre> <x1> <y1> <z1> <x2> <y2> <z2>");
        a = n.slice(0, 3); b = n.slice(3);
      } else {
        const r = Math.floor(Number(rest[0]));
        const p = ev.sourceEntity;
        if (!p || !(r >= 1)) return reply(ev, "§cUso (como jugador): aqui <nombre> <radio>");
        const l = p.location;
        const c = [Math.floor(l.x), Math.floor(l.y), Math.floor(l.z)];
        a = c.map((v) => v - r); b = c.map((v) => v + r);
      }
      const dim = (ev.sourceEntity?.dimension ?? world.getDimension("overworld")).id;
      const z = {
        name, dim,
        min: a.map((v, i) => Math.floor(Math.min(v, b[i]))),
        max: a.map((v, i) => Math.floor(Math.max(v, b[i]))),
        aventura: true, hostiles: true, danio: true,
      };
      if (idx >= 0) zonas[idx] = z; else zonas.push(z);
      save(PROP_ZONAS, zonas);
      return reply(ev, "§aZona segura creada: " + describe(z));
    }
    case "eliminar":
      if (idx < 0) return reply(ev, `§cNo existe la zona '${name}'.`);
      zonas.splice(idx, 1);
      save(PROP_ZONAS, zonas);
      return reply(ev, `§aZona '${name}' eliminada.`);
    case "lista":
      return reply(ev, zonas.length ? zonas.map(describe).join("\n") : "No hay zonas de spawn seguras definidas.");
    case "opcion": {
      const [flag, val] = rest;
      if (idx < 0) return reply(ev, `§cNo existe la zona '${name}'.`);
      if (!["aventura", "hostiles", "danio"].includes(flag) || !["true", "false"].includes(val)) return reply(ev, "§cUso: opcion <nombre> <aventura|hostiles|danio> <true|false>");
      zonas[idx][flag] = val === "true";
      save(PROP_ZONAS, zonas);
      return reply(ev, "§a" + describe(zonas[idx]));
    }
    default:
      return reply(ev, "§cSubcomandos: crear, aqui, eliminar, lista, opcion");
  }
});

const isOp = (p) => { try { return p.commandPermissionLevel >= 2; } catch (_) { return false; } };

system.runInterval(() => {
  const zonas = load(PROP_ZONAS);
  const previos = load(PROP_PREVIOS);
  let dirty = false;

  // Jugadores: aventura dentro de la zona, restauración al salir.
  for (const p of world.getAllPlayers()) {
    const zonasAqui = zonas.filter((z) => inside(z, p.dimension.id, p.location));
    const enAventura = zonasAqui.some((z) => z.aventura) && !isOp(p);
    const modo = p.getGameMode();
    if (enAventura && modo === GameMode.Survival) {
      previos[p.id] = modo;
      p.setGameMode(GameMode.Adventure);
      dirty = true;
    } else if (!enAventura && previos[p.id] !== undefined) {
      if (modo === GameMode.Adventure) p.setGameMode(previos[p.id]);
      delete previos[p.id];
      dirty = true;
    }
    if (zonasAqui.some((z) => z.danio)) p.addEffect("resistance", 40, { amplifier: 4, showParticles: false });
  }
  if (dirty) save(PROP_PREVIOS, previos);

  for (const z of zonas) {
    let dim;
    try { dim = world.getDimension(z.dim); } catch (_) { continue; }
    const location = { x: z.min[0], y: z.min[1], z: z.min[2] };
    const volume = { x: z.max[0] - z.min[0] + 1, y: z.max[1] - z.min[1] + 1, z: z.max[2] - z.min[2] + 1 };
    if (z.hostiles) {
      for (const e of dim.getEntities({ families: ["monster"], location, volume })) {
        try { e.remove(); } catch (_) {}
      }
    }
    if (z.danio) {
      // Mobs pasivos: Resistencia máxima para que los jugadores no puedan dañarlos.
      for (const e of dim.getEntities({ excludeFamilies: ["monster"], excludeTypes: ["minecraft:player", "minecraft:item", "minecraft:xp_orb"], location, volume })) {
        try { if (e.hasComponent("minecraft:health")) e.addEffect("resistance", 40, { amplifier: 4, showParticles: false }); } catch (_) {}
      }
    }
  }
}, 10);
