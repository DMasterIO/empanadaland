package cl.empanadaland.spawn;

import cl.empanadaland.Empanadaland;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;

/**
 * Zonas de spawn seguras. Se guardan por mundo en {@code <mundo>/empanadaland_zonas.json}.
 *
 * <ul>
 *   <li>Aventura: el jugador en supervivencia pasa a aventura dentro de la zona y vuelve a supervivencia al salir.
 *       Así puede usar cofres, puertas, botones, mesas de crafteo, etc. pero no romper ni colocar bloques.</li>
 *   <li>Hostiles: se eliminan sin soltar botín; los mobs pasivos viven.</li>
 *   <li>Daño: los jugadores dentro no reciben daño (PvP, caídas, fuego, lava) salvo vacío o /kill,
 *       y los jugadores no pueden golpear mobs pasivos dentro de la zona.</li>
 * </ul>
 * Los operadores (nivel de gamemaster) no cambian de modo de juego, para poder construir con normalidad.
 */
public final class SpawnZones {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final String FILE = "empanadaland_zonas.json";

	/** Contenido del archivo JSON. */
	private static final class Data {
		List<SpawnZone> zonas = new ArrayList<>();
		/** UUID del jugador → modo de juego original, para quienes están en aventura por culpa de una zona. */
		Map<String, String> modosPrevios = new HashMap<>();
	}

	private static Data data = new Data();
	private static Path file;

	private SpawnZones() {}

	public static List<SpawnZone> zones() { return data.zonas; }

	public static void initialize() {
		ServerLifecycleEvents.SERVER_STARTED.register(SpawnZones::load);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			// Devuelve el modo original a quien siga dentro, para no dejar a nadie atrapado en aventura.
			for (ServerPlayer p : server.getPlayerList().getPlayers()) restoreMode(p);
			save();
		});
		ServerTickEvents.END_SERVER_TICK.register(SpawnZones::tick);
		ServerLivingEntityEvents.ALLOW_DAMAGE.register(SpawnZones::allowDamage);
		SpawnZoneCommands.initialize();
	}

	// ---------- persistencia ----------

	private static void load(MinecraftServer server) {
		file = server.getWorldPath(LevelResource.ROOT).resolve(FILE);
		data = new Data();
		if (Files.exists(file)) {
			try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
				Data d = GSON.fromJson(r, Data.class);
				if (d != null) {
					if (d.zonas == null) d.zonas = new ArrayList<>();
					if (d.modosPrevios == null) d.modosPrevios = new HashMap<>();
					data = d;
				}
			} catch (IOException | RuntimeException e) {
				Empanadaland.LOGGER.error("No se pudo leer {}", file, e);
			}
		}
		Empanadaland.LOGGER.info("Zonas de spawn seguras cargadas: {}", data.zonas.size());
	}

	public static void save() {
		if (file == null) return;
		try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
			GSON.toJson(data, w);
		} catch (IOException e) {
			Empanadaland.LOGGER.error("No se pudo guardar {}", file, e);
		}
	}

	public static SpawnZone find(String name) {
		for (SpawnZone z : data.zonas) if (z.name.equalsIgnoreCase(name)) return z;
		return null;
	}

	/** Crea la zona o reemplaza una existente con el mismo nombre. */
	public static void put(SpawnZone zone) {
		data.zonas.removeIf(z -> z.name.equalsIgnoreCase(zone.name));
		data.zonas.add(zone);
		save();
	}

	public static boolean remove(String name) {
		boolean removed = data.zonas.removeIf(z -> z.name.equalsIgnoreCase(name));
		if (removed) save();
		return removed;
	}

	// ---------- consultas ----------

	private static String dimId(ServerLevel level) {
		return level.dimension().identifier().toString();
	}

	private static boolean exempt(ServerPlayer p) {
		return p.createCommandSourceStack().permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
	}

	/** Zona que contiene la entidad, filtrada por una propiedad (o null). */
	private static SpawnZone zoneAt(Entity e, java.util.function.Predicate<SpawnZone> filter) {
		if (!(e.level() instanceof ServerLevel level) || data.zonas.isEmpty()) return null;
		String dim = dimId(level);
		for (SpawnZone z : data.zonas) {
			if (filter.test(z) && z.contains(dim, e.getX(), e.getY(), e.getZ())) return z;
		}
		return null;
	}

	// ---------- lógica ----------

	private static void tick(MinecraftServer server) {
		int t = server.getTickCount();
		if (data.zonas.isEmpty() && data.modosPrevios.isEmpty()) return;
		if (t % 5 == 0) {
			for (ServerPlayer p : server.getPlayerList().getPlayers()) updateMode(p);
		}
		if (t % 10 == 0) purgeHostiles(server);
	}

	private static void updateMode(ServerPlayer p) {
		String key = p.getUUID().toString();
		GameType current = p.gameMode.getGameModeForPlayer();
		boolean inside = !exempt(p) && zoneAt(p, z -> z.aventura) != null;
		if (inside && current == GameType.SURVIVAL) {
			data.modosPrevios.put(key, current.getName());
			p.setGameMode(GameType.ADVENTURE);
			save();
		} else if (!inside && data.modosPrevios.containsKey(key)) {
			restoreMode(p);
		}
	}

	/** Si el jugador está en aventura por una zona, le devuelve su modo original. */
	private static void restoreMode(ServerPlayer p) {
		String prev = data.modosPrevios.remove(p.getUUID().toString());
		if (prev == null) return;
		// Si un admin le cambió el modo a mano mientras estaba dentro, se respeta.
		if (p.gameMode.getGameModeForPlayer() == GameType.ADVENTURE) {
			p.setGameMode(GameType.byName(prev, GameType.SURVIVAL));
		}
		save();
	}

	private static void purgeHostiles(MinecraftServer server) {
		for (SpawnZone z : data.zonas) {
			if (!z.hostiles) continue;
			for (ServerLevel level : server.getAllLevels()) {
				if (!dimId(level).equals(z.dimension)) continue;
				AABB box = new AABB(z.minX, z.minY, z.minZ, z.maxX + 1, z.maxY + 1, z.maxZ + 1);
				for (Mob m : level.getEntitiesOfClass(Mob.class, box, mob -> mob instanceof Enemy)) m.discard();
			}
		}
	}

	private static boolean allowDamage(LivingEntity entity, net.minecraft.world.damagesource.DamageSource source, float amount) {
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true; // vacío, /kill
		if (entity instanceof ServerPlayer victim) {
			return zoneAt(victim, z -> z.danio) == null;
		}
		// Mobs pasivos (y soportes de armadura, etc.) dentro de la zona: los jugadores no pueden dañarlos.
		if (!(entity instanceof Enemy) && source.getEntity() instanceof ServerPlayer attacker && !exempt(attacker)) {
			return zoneAt(entity, z -> z.danio) == null;
		}
		return true;
	}
}
