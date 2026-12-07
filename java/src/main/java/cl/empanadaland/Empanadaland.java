package cl.empanadaland;

import cl.empanadaland.block.ModBlocks;
import cl.empanadaland.item.ModArmorMaterial;
import cl.empanadaland.item.ModItems;
import cl.empanadaland.item.ModTabs;
import cl.empanadaland.loot.ModLoot;
import cl.empanadaland.spawn.SpawnZones;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Empanadaland 1.1.0: comida, tragos y huaso chileno para Minecraft Java (Fabric). */
public class Empanadaland implements ModInitializer {
	public static final String MOD_ID = "empanadaland";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModArmorMaterial.touch();
		ModBlocks.initialize();
		ModItems.initialize();
		ModTabs.initialize();
		ModLoot.initialize();
		SpawnZones.initialize();
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) return;
			for (ServerPlayer player : server.getPlayerList().getPlayers()) applyHuasoBonuses(player);
		});
		LOGGER.info("¡Empanadaland 1.1.0 cargado! Buen provecho.");
	}

	/** Espuelas: Velocidad I. Conjunto completo de huaso (4 piezas): Resistencia I + Velocidad II. */
	private static void applyHuasoBonuses(ServerPlayer p) {
		boolean head = p.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.CHUPALLA);
		boolean chest = p.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.MANTA_HUASO);
		boolean legs = p.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.PANTALON_HUASO);
		boolean feet = p.getItemBySlot(EquipmentSlot.FEET).is(ModItems.ESPUELAS);
		if (head && chest && legs && feet) {
			p.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 1, true, false, false));
			p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 0, true, false, false));
		} else if (feet) {
			p.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 0, true, false, false));
		}
	}
}
