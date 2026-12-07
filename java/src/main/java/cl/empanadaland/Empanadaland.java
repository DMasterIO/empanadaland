package cl.empanadaland;

import cl.empanadaland.block.ModBlocks;
import cl.empanadaland.item.ModArmorMaterial;
import cl.empanadaland.item.ModItems;
import cl.empanadaland.item.ModTabs;
import cl.empanadaland.loot.ModLoot;
import cl.empanadaland.event.EventCommands;
import cl.empanadaland.event.GiftHunt;
import cl.empanadaland.event.RaceManager;
import cl.empanadaland.event.SurfRace;
import cl.empanadaland.season.SeasonCondition;
import cl.empanadaland.season.Seasons;
import cl.empanadaland.spawn.SpawnZones;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Empanadaland 1.2.0: comida, tragos, huaso y temporadas chilenas para Minecraft Java (Fabric). */
public class Empanadaland implements ModInitializer {
	public static final String MOD_ID = "empanadaland";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	/** Huella de las temporadas con las que se cargaron recetas y botín (para detectar cambios de fecha). */
	private static String lastSeasonSignature;

	@Override
	public void onInitialize() {
		Seasons.initialize();
		EventCommands.register();
		GiftHunt.register();
		ResourceConditions.register(SeasonCondition.TYPE);
		lastSeasonSignature = Seasons.signature();
		ModArmorMaterial.touch();
		ModBlocks.initialize();
		ModItems.initialize();
		ModTabs.initialize();
		ModLoot.initialize();
		SpawnZones.initialize();
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			int tick = server.getTickCount();
			RaceManager.tick(server);
			SurfRace.tick(server);
			GiftHunt.tick(server);
			if (tick % 1200 == 0) checkSeasonChange(server);
			if (tick % 20 != 0) return;
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				applyHuasoBonuses(player);
				applySummerBonuses(player);
				applyKiteBonus(player);
			}
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			for (Seasons.Season s : Seasons.all()) {
				if (Seasons.isActive(s.id()) && !s.greeting().isBlank()) {
					handler.getPlayer().sendSystemMessage(Component.literal("[Empanadaland] " + s.greeting()));
				}
			}
		});
		LOGGER.info("¡Empanadaland 1.2.0 cargado! Buen provecho.");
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

	/** Volantín en la mano con cielo despejado: Caída lenta. */
	private static void applyKiteBonus(ServerPlayer p) {
		if (!(p.getMainHandItem().is(ModItems.VOLANTIN) || p.getOffhandItem().is(ModItems.VOLANTIN))) return;
		if (p.level().canSeeSky(p.blockPosition())) p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false, false));
	}

	/** Traje de baño puesto: Gracia del delfín I en el agua. Tabla de surf en la mano: Gracia del delfín II. */
	private static void applySummerBonuses(ServerPlayer p) {
		if (!p.isInWater() || !Seasons.isAvailable("verano")) return;
		int amp = -1;
		if (p.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.TRAJE_BANO)) amp = 0;
		if (p.getMainHandItem().is(ModItems.TABLA_SURF) || p.getOffhandItem().is(ModItems.TABLA_SURF)) amp = 1;
		if (amp >= 0) p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 60, amp, true, false, false));
	}

	/**
	 * Las recetas y el botín de temporada se evalúan al cargar los datos. Si cambió el día de inicio o fin de una
	 * temporada (o se editó el archivo de configuración), se recarga solo lo que depende de ello con /reload.
	 */
	private static void checkSeasonChange(MinecraftServer server) {
		String sig = Seasons.signature();
		if (sig.equals(lastSeasonSignature)) return;
		lastSeasonSignature = sig;
		if (!Seasons.autoReload()) return;
		LOGGER.info("Cambió el estado de las temporadas: recargando recetas y botín.");
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "reload");
	}
}
