// Empanadaland 1.1.0 - efectos de comidas/tragos, bono del conjunto huaso y brasas de la parrilla.
import { world, system, EquipmentSlot } from "@minecraft/server";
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
