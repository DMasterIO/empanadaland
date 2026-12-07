package cl.empanadaland.event;

import cl.empanadaland.Empanadaland;
import cl.empanadaland.item.ModItems;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Carrera de caballos del hipódromo: inscripción, cuenta regresiva, largada, medición de tiempos y premios.
 * El estado de la carrera vive en memoria; solo la ubicación del hipódromo se guarda en disco.
 */
public final class RaceManager {
	public enum State { IDLE, OPEN, COUNTDOWN, RUNNING }

	public record Track(String dimension, BlockPos start, Direction forward) {}

	private static final class Racer {
		final UUID id;
		final String name;
		boolean passedMid;
		boolean warned;
		long finishTick = -1;

		Racer(UUID id, String name) { this.id = id; this.name = name; }
	}

	private static final Path FILE = FabricLoader.getInstance().getGameDir().resolve("empanadaland_eventos.json");
	private static final int COUNTDOWN_TICKS = 100;        // 5 s
	private static final int MAX_RACE_TICKS = 20 * 240;    // 4 min

	private static Track track;
	private static State state = State.IDLE;
	private static final Map<UUID, Racer> racers = new LinkedHashMap<>();
	private static long stateTick;
	private static long startTick;
	private static int finished;

	private RaceManager() {}

	// ---------- hipódromo (persistencia) ----------

	public static void load() {
		if (!Files.exists(FILE)) return;
		try {
			JsonObject o = JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("hipodromo");
			track = new Track(o.get("dimension").getAsString(), new BlockPos(o.get("x").getAsInt(), o.get("y").getAsInt(), o.get("z").getAsInt()),
					Direction.valueOf(o.get("direccion").getAsString()));
		} catch (Exception e) {
			Empanadaland.LOGGER.warn("No se pudo leer {}: {}", FILE, e.toString());
		}
	}

	public static void setTrack(Track t) {
		track = t;
		JsonObject o = new JsonObject();
		o.addProperty("dimension", t.dimension());
		o.addProperty("x", t.start().getX());
		o.addProperty("y", t.start().getY());
		o.addProperty("z", t.start().getZ());
		o.addProperty("direccion", t.forward().name());
		JsonObject root = new JsonObject();
		root.add("hipodromo", o);
		try {
			Files.writeString(FILE, new Gson().toJson(root), StandardCharsets.UTF_8);
		} catch (IOException e) {
			Empanadaland.LOGGER.warn("No se pudo guardar {}: {}", FILE, e.toString());
		}
		reset();
	}

	public static Track track() { return track; }

	public static State state() { return state; }

	public static int racerCount() { return racers.size(); }

	// ---------- flujo de la carrera ----------

	public static void reset() {
		state = State.IDLE;
		racers.clear();
		finished = 0;
	}

	public static String open(MinecraftServer server) {
		if (track == null) return "Primero construye un hipódromo con /evento construir hipodromo.";
		if (state != State.IDLE) return "Ya hay una carrera en curso o con inscripciones abiertas.";
		reset();
		state = State.OPEN;
		broadcast(server, "§6[Carrera] §f¡Inscripciones abiertas en el hipódromo! Usa §e/evento carrera inscribirse§f y llega montado a la partida.");
		return null;
	}

	public static String join(ServerPlayer p) {
		if (state != State.OPEN) return "No hay inscripciones abiertas.";
		if (racers.containsKey(p.getUUID())) return "Ya estás inscrito.";
		racers.put(p.getUUID(), new Racer(p.getUUID(), p.getName().getString()));
		return null;
	}

	public static String leave(ServerPlayer p) {
		if (racers.remove(p.getUUID()) == null) return "No estabas inscrito.";
		return null;
	}

	public static String start(MinecraftServer server) {
		if (state != State.OPEN) return "Abre las inscripciones primero con /evento carrera abrir.";
		if (racers.isEmpty()) return "Nadie se ha inscrito todavía.";
		state = State.COUNTDOWN;
		stateTick = server.getTickCount();
		broadcast(server, "§6[Carrera] §f¡Todos a la línea de partida! La largada es en 5 segundos...");
		return null;
	}

	public static void cancel(MinecraftServer server) {
		if (state != State.IDLE) broadcast(server, "§6[Carrera] §cLa carrera fue cancelada.");
		reset();
	}

	public static void tick(MinecraftServer server) {
		if (state == State.COUNTDOWN) {
			long left = COUNTDOWN_TICKS - (server.getTickCount() - stateTick);
			if (left > 0 && left % 20 == 0) broadcast(server, "§e" + (left / 20) + "...");
			if (left <= 0) {
				state = State.RUNNING;
				startTick = server.getTickCount();
				broadcast(server, "§a§l¡LARGADA! §r§f¡Arriba el huaso!");
			}
			return;
		}
		if (state != State.RUNNING || track == null) return;
		long now = server.getTickCount();
		boolean allDone = true;
		for (Racer r : racers.values()) {
			if (r.finishTick >= 0) continue;
			ServerPlayer p = server.getPlayerList().getPlayer(r.id);
			if (p == null) continue;   // desconectado: no cuenta
			allDone = false;
			update(server, r, p, now);
		}
		if (allDone || now - startTick > MAX_RACE_TICKS) end(server, allDone);
	}

	private static boolean isMount(Entity e) {
		if (e == null) return false;
		String id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
		return id.equals("horse") || id.equals("donkey") || id.equals("mule") || id.equals("camel")
				|| id.equals("skeleton_horse") || id.equals("zombie_horse");
	}

	private static void update(MinecraftServer server, Racer r, ServerPlayer p, long now) {
		if (!p.level().dimension().toString().equals(track.dimension())) return;
		Direction fwd = track.forward();
		Direction right = fwd.getClockWise();
		double dx = p.getX() - (track.start().getX() + 0.5);
		double dz = p.getZ() - (track.start().getZ() + 0.5);
		double u = dx * fwd.getStepX() + dz * fwd.getStepZ();
		double v = dx * right.getStepX() + dz * right.getStepZ();
		if (Math.abs(v) > Hipodromo.HALF_WIDTH + 2) return;
		if (u >= Hipodromo.LENGTH / 2.0) r.passedMid = true;
		if (u < Hipodromo.FINISH_LINE || !r.passedMid) return;
		if (!isMount(p.getVehicle())) {
			if (!r.warned) {
				r.warned = true;
				p.sendSystemMessage(Component.literal("§6[Carrera] §cDebes cruzar la meta montado en tu caballo."));
			}
			return;
		}
		r.finishTick = now;
		finished++;
		double seconds = (now - startTick) / 20.0;
		broadcast(server, String.format("§6[Carrera] §e%dº §f%s §7— %s", finished, r.name, formatTime(seconds)));
		award(p, finished);
	}

	private static void end(MinecraftServer server, boolean everyoneFinished) {
		List<String> dnf = new ArrayList<>();
		for (Racer r : racers.values()) if (r.finishTick < 0) dnf.add(r.name);
		broadcast(server, "§6[Carrera] §fLa carrera terminó." + (everyoneFinished || dnf.isEmpty() ? "" : " No llegaron: " + String.join(", ", dnf) + "."));
		reset();
	}

	private static String formatTime(double seconds) {
		int m = (int) (seconds / 60);
		return String.format("%d:%04.1f", m, seconds - m * 60);
	}

	/** Premios: 1º, 2º y 3º reciben comida de fiesta; todos los que llegan, una empanada de queso. */
	private static void award(ServerPlayer p, int place) {
		give(p, ModItems.EMPANADA_QUESO, 2);
		if (place == 1) {
			give(p, ModItems.PASTEL_CHOCLO, 3);
			give(p, ModItems.EMPANADA_PINO, 5);
			give(p, Items.EMERALD, 3);
		} else if (place == 2) {
			give(p, ModItems.PASTEL_CHOCLO, 2);
			give(p, ModItems.EMPANADA_PINO, 3);
			give(p, Items.EMERALD, 2);
		} else if (place == 3) {
			give(p, ModItems.PASTEL_CHOCLO, 1);
			give(p, ModItems.EMPANADA_PINO, 2);
			give(p, Items.EMERALD, 1);
		}
	}

	private static void give(ServerPlayer p, Item item, int count) {
		ItemStack stack = new ItemStack(item, count);
		if (!p.getInventory().add(stack)) net.minecraft.world.Containers.dropItemStack(p.level(), p.getX(), p.getY(), p.getZ(), stack);
	}

	public static ServerLevel trackLevel(MinecraftServer server) {
		if (track == null) return null;
		for (ServerLevel l : server.getAllLevels()) if (l.dimension().toString().equals(track.dimension())) return l;
		return null;
	}

	private static void broadcast(MinecraftServer server, String text) {
		server.getPlayerList().broadcastSystemMessage(Component.literal(text), false);
	}
}
