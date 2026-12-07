// Empanadaland 1.2.0 - efectos de comidas/tragos, bono del conjunto huaso, brasas de la parrilla y temporadas chilenas.
import { world, system, EquipmentSlot, ItemStack } from "@minecraft/server";
import "./zona_spawn.js";

const EFFECTS = {
  "empanadaland:empanada_pino": [
    [
      "regeneration",
      120,
      0
    ],
    [
      "absorption",
      900,
      0
    ]
  ],
  "empanadaland:empanada_queso": [
    [
      "saturation",
      60,
      0
    ],
    [
      "absorption",
      600,
      0
    ]
  ],
  "empanadaland:pastel_choclo": [
    [
      "regeneration",
      200,
      1
    ],
    [
      "absorption",
      1800,
      1
    ]
  ],
  "empanadaland:anticucho": [
    [
      "regeneration",
      100,
      0
    ],
    [
      "saturation",
      80,
      0
    ]
  ],
  "empanadaland:sopaipilla_pebre": [
    [
      "saturation",
      60,
      0
    ],
    [
      "regeneration",
      80,
      0
    ]
  ],
  "empanadaland:pan_pascua": [
    [
      "regeneration",
      100,
      0
    ],
    [
      "absorption",
      800,
      0
    ]
  ],
  "empanadaland:papas_duquesas": [
    [
      "saturation",
      80,
      0
    ],
    [
      "absorption",
      600,
      0
    ]
  ],
  "empanadaland:pavo_navideno": [
    [
      "regeneration",
      160,
      1
    ],
    [
      "absorption",
      1200,
      0
    ]
  ],
  "empanadaland:humitas": [
    [
      "regeneration",
      120,
      0
    ],
    [
      "saturation",
      60,
      0
    ]
  ],
  "empanadaland:ensalada_chilena": [
    [
      "speed",
      400,
      0
    ],
    [
      "saturation",
      40,
      0
    ]
  ],
  "empanadaland:sopaipilla_pasada": [
    [
      "regeneration",
      120,
      0
    ],
    [
      "absorption",
      1200,
      0
    ]
  ],
  "empanadaland:cazuela": [
    [
      "regeneration",
      160,
      0
    ],
    [
      "resistance",
      1200,
      0
    ],
    [
      "absorption",
      600,
      0
    ]
  ],
  "empanadaland:pan_amasado": [
    [
      "saturation",
      60,
      0
    ]
  ],
  "empanadaland:tomate": [
    [
      "saturation",
      20,
      0
    ]
  ],
  "empanadaland:lentejas": [
    [
      "absorption",
      2400,
      0
    ],
    [
      "saturation",
      60,
      0
    ]
  ],
  "empanadaland:doce_uvas": [
    [
      "regeneration",
      200,
      0
    ],
    [
      "jump_boost",
      600,
      0
    ]
  ],
  "empanadaland:calzones_rotos": [
    [
      "saturation",
      60,
      0
    ],
    [
      "speed",
      400,
      0
    ]
  ],
  "empanadaland:piscola": [
    [
      "speed",
      1200,
      1
    ],
    [
      "jump_boost",
      600,
      0
    ],
    [
      "nausea",
      100,
      0
    ]
  ],
  "empanadaland:terremoto": [
    [
      "strength",
      900,
      0
    ],
    [
      "resistance",
      900,
      0
    ],
    [
      "nausea",
      200,
      0
    ]
  ],
  "empanadaland:mote_con_huesillo": [
    [
      "regeneration",
      160,
      0
    ],
    [
      "speed",
      600,
      0
    ],
    [
      "saturation",
      60,
      0
    ]
  ],
  "empanadaland:chupilca_del_diablo": [
    [
      "strength",
      600,
      1
    ],
    [
      "resistance",
      900,
      1
    ],
    [
      "nausea",
      160,
      0
    ]
  ],
  "empanadaland:cola_mono": [
    [
      "regeneration",
      200,
      0
    ],
    [
      "resistance",
      600,
      0
    ],
    [
      "nausea",
      120,
      0
    ]
  ],
  "empanadaland:melvin": [
    [
      "fire_resistance",
      1200,
      0
    ],
    [
      "speed",
      600,
      0
    ],
    [
      "nausea",
      80,
      0
    ]
  ],
  "empanadaland:chocolate_caliente": [
    [
      "regeneration",
      120,
      0
    ],
    [
      "absorption",
      900,
      0
    ]
  ],
  "empanadaland:mosto_uva": [
    [
      "regeneration",
      100,
      0
    ],
    [
      "speed",
      600,
      0
    ]
  ],
  "empanadaland:champana": [
    [
      "speed",
      800,
      0
    ],
    [
      "jump_boost",
      600,
      0
    ],
    [
      "nausea",
      100,
      0
    ]
  ]
};

world.afterEvents.itemCompleteUse.subscribe((ev) => {
  const list = EFFECTS[ev.itemStack?.typeId];
  if (!list || !ev.source) return;
  for (const [id, ticks, amp] of list) ev.source.addEffect(id, ticks, { amplifier: amp });
});

const eq = (p, slot) => p.getComponent("minecraft:equippable")?.getEquipment(slot)?.typeId;
system.runInterval(() => {
  for (const p of world.getAllPlayers()) {
    const feet = eq(p, EquipmentSlot.Feet) === "empanadaland:espuelas";
    const full = eq(p, EquipmentSlot.Head) === "empanadaland:chupalla" && eq(p, EquipmentSlot.Chest) === "empanadaland:manta_huaso" && eq(p, EquipmentSlot.Legs) === "empanadaland:pantalon_huaso" && feet;
    if (full) {
      p.addEffect("speed", 60, { amplifier: 1, showParticles: false });
      p.addEffect("resistance", 60, { amplifier: 0, showParticles: false });
    } else if (feet) {
      p.addEffect("speed", 60, { amplifier: 0, showParticles: false });
    }
  }
}, 20);

system.beforeEvents.startup.subscribe(({ blockComponentRegistry }) => {
  blockComponentRegistry.registerCustomComponent("empanadaland:parrilla_brasas", {
    onTick(e) {
      const l = e.block.location;
      try {
        e.dimension.spawnParticle("minecraft:campfire_smoke_particle", { x: l.x + 0.5, y: l.y + 1.0, z: l.z + 0.5 });
        e.dimension.spawnParticle("minecraft:basic_flame_particle", { x: l.x + 0.3 + Math.random() * 0.4, y: l.y + 0.7, z: l.z + 0.3 + Math.random() * 0.4 });
      } catch (_) {}
    },
  });
});

// ===================== TEMPORADAS CHILENAS =====================
// Edita las fechas aquí (mes 1-12, día) o fuérzalas en el juego con:
//   /scriptevent empanadaland:temporada <id> <on|off|auto>     (requiere permisos de operador)
//   /scriptevent empanadaland:temporadas                       (lista el estado)
// "restringir": true = fuera de temporada no se pueden comer/usar/colocar sus ítems.
// Las recetas de Bedrock no pueden condicionarse por fecha: se bloquea el USO, no el crafteo.
const SEASONS = [
  {
    "id": "dieciocho",
    "nombre": "Fiestas Patrias",
    "inicio": [
      9,
      10
    ],
    "fin": [
      9,
      25
    ],
    "restringir": false,
    "saludo": "¡Felices Fiestas Patrias! ¡Viva Chile!"
  },
  {
    "id": "vendimia",
    "nombre": "Vendimia (otoño)",
    "inicio": [
      3,
      15
    ],
    "fin": [
      5,
      31
    ],
    "restringir": true,
    "saludo": "¡Es temporada de vendimia! Calzones rotos y mosto de uva."
  },
  {
    "id": "invierno",
    "nombre": "Invierno",
    "inicio": [
      6,
      1
    ],
    "fin": [
      8,
      31
    ],
    "restringir": true,
    "saludo": "¡Llegó el invierno! Sopaipillas pasadas, cazuela y la estufa a parafina."
  },
  {
    "id": "navidad",
    "nombre": "Navidad",
    "inicio": [
      12,
      1
    ],
    "fin": [
      1,
      6
    ],
    "restringir": true,
    "saludo": "¡Feliz Navidad! Pan de pascua, cola de mono y el árbol te esperan."
  },
  {
    "id": "verano",
    "nombre": "Verano",
    "inicio": [
      12,
      15
    ],
    "fin": [
      3,
      14
    ],
    "restringir": true,
    "saludo": "¡Es verano! Melvin, humitas, tablas de surf y quitasoles."
  },
  {
    "id": "anonuevo",
    "nombre": "Año Nuevo",
    "inicio": [
      12,
      28
    ],
    "fin": [
      1,
      5
    ],
    "restringir": true,
    "saludo": "¡Feliz Año Nuevo! Lentejas, doce uvas y champaña para brindar."
  }
];
const SEASON_ITEMS = {
  "empanadaland:ornamento_navidad": "navidad",
  "empanadaland:pan_pascua": "navidad",
  "empanadaland:papas_duquesas": "navidad",
  "empanadaland:pavo_navideno": "navidad",
  "empanadaland:cola_mono": "navidad",
  "empanadaland:arbol_navidad": "navidad",
  "empanadaland:regalo_navidad": "navidad",
  "empanadaland:tabla_surf": "verano",
  "empanadaland:humitas": "verano",
  "empanadaland:ensalada_chilena": "verano",
  "empanadaland:melvin": "verano",
  "empanadaland:traje_bano": "verano",
  "empanadaland:quitasol": "verano",
  "empanadaland:sopaipilla_pasada": "invierno",
  "empanadaland:cazuela": "invierno",
  "empanadaland:pan_amasado": "invierno",
  "empanadaland:chocolate_caliente": "invierno",
  "empanadaland:estufa_parafina": "invierno",
  "empanadaland:calzones_rotos": "vendimia",
  "empanadaland:mosto_uva": "vendimia",
  "empanadaland:volantin": "dieciocho",
  "empanadaland:cotillon": "anonuevo",
  "empanadaland:lentejas": "anonuevo",
  "empanadaland:doce_uvas": "anonuevo",
  "empanadaland:champana": "anonuevo"
};
const BLOQUEAR_FUERA_DE_TEMPORADA = true;
const PROP = "empanadaland:temporadas";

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
    if (e.getEquipment(EquipmentSlot.Legs)?.typeId === "empanadaland:traje_bano" && available("verano")) amp = 0;
    const held = [EquipmentSlot.Mainhand, EquipmentSlot.Offhand].some((s) => e.getEquipment(s)?.typeId === "empanadaland:tabla_surf");
    if (held && available("verano")) amp = 1;
    if (amp >= 0) p.addEffect("dolphins_grace", 60, { amplifier: amp, showParticles: false });
  }
}, 20);

// Volantín (en la mano, con cielo despejado): Caída lenta. Siempre disponible (Fiestas Patrias es contenido base).
system.runInterval(() => {
  for (const p of world.getAllPlayers()) {
    const e = p.getComponent("minecraft:equippable");
    const held = [EquipmentSlot.Mainhand, EquipmentSlot.Offhand].some((s) => e?.getEquipment(s)?.typeId === "empanadaland:volantin");
    if (!held || !available("dieciocho")) continue;
    try {
      const top = p.dimension.getTopmostBlock({ x: Math.floor(p.location.x), z: Math.floor(p.location.z) });
      if (!top || top.location.y < p.location.y) p.addEffect("slow_falling", 60, { amplifier: 0, showParticles: false });
    } catch (_) {}
  }
}, 20);

// Crecimiento de tomates y cebollas (cultivo_*): sube el estado «crecimiento» de 0 a 7.
system.beforeEvents.startup.subscribe(({ blockComponentRegistry }) => {
  blockComponentRegistry.registerCustomComponent("empanadaland:crecer", {
    onTick(e) {
      const key = "empanadaland:crecimiento";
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
  const key = "empanadaland:crecimiento";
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
  if (ev.id === "empanadaland:temporadas") {
    const o = overrides();
    for (const s of SEASONS) say(`§6${s.id}§f (${s.nombre}): ${isActive(s) ? "§aACTIVA" : "§7inactiva"}§f · modo ${o[s.id] ?? "auto"} · ${s.inicio[1]}/${s.inicio[0]} a ${s.fin[1]}/${s.fin[0]}${s.restringir ? "" : " · contenido siempre disponible"}`);
  } else if (ev.id === "empanadaland:temporada") {
    const [id, modo] = ev.message.trim().split(/\s+/);
    if (!SEASONS.some((s) => s.id === id) || !["on", "off", "auto"].includes(modo)) {
      say("§cUso: /scriptevent empanadaland:temporada <" + SEASONS.map((s) => s.id).join("|") + "> <on|off|auto>");
      return;
    }
    const o = overrides();
    if (modo === "auto") delete o[id]; else o[id] = modo;
    world.setDynamicProperty(PROP, JSON.stringify(o));
    say(`§aTemporada ${id}: ${modo}`);
  }
});
