package cl.empanadaland.event;

import cl.empanadaland.Empanadaland;
import cl.empanadaland.item.ModItems;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Carrera de surf de la playa: inscripción, cuenta regresiva, largada, medición de tiempos y premios.
 * El estado de la carrera vive en memoria; solo la ubicación de la playa se guarda en disco.
 */
public final class SurfRace {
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

	private static final int COUNTDOWN_TICKS = 100;        // 5 s
	private static final int MAX_RACE_TICKS = 20 * 240;    // 4 min

	private static Track track;
	private static State state = State.IDLE;
	private static final Map<UUID, Racer> racers = new LinkedHashMap<>();
	private static long stateTick;
	private static long startTick;
	private static int finished;

	private SurfRace() {}

	// ---------- playa (persistencia) ----------

	public static void load() {
		EventStore.Place p = EventStore.load("playa");
		if (p != null) track = new Track(p.dimension(), p.start(), p.forward());
	}

	public static void setTrack(Track t) {
		track = t;
		EventStore.save("playa", new EventStore.Place(t.dimension(), t.start(), t.forward()));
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
		if (track == null) return "Primero construye una playa con /evento construir playa.";
		if (state != State.IDLE) return "Ya hay una carrera en curso o con inscripciones abiertas.";
		reset();
		state = State.OPEN;
		broadcast(server, "§6[Surf] §f¡Inscripciones abiertas para la carrera de surf en la playa! Usa §e/evento surf inscribirse§f y sujeta tu tabla de surf.");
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
		broadcast(server, "§6[Surf] §f¡Todos a la línea de partida (con la tabla en la mano)! La largada es en 5 segundos...");
		return null;
	}

	public static void cancel(MinecraftServer server) {
		if (state != State.IDLE) broadcast(server, "§6[Surf] §cLa carrera fue cancelada.");
		reset();
	}

	public static void tick(MinecraftServer server) {
		if (state == State.COUNTDOWN) {
			long left = COUNTDOWN_TICKS - (server.getTickCount() - stateTick);
			if (left > 0 && left % 20 == 0) broadcast(server, "§e" + (left / 20) + "...");
			if (left <= 0) {
				state = State.RUNNING;
				startTick = server.getTickCount();
				broadcast(server, "§a§l¡LARGADA! §r§f¡A remar!");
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

	private static boolean hasBoard(ServerPlayer p) {
		return p.getMainHandItem().is(ModItems.TABLA_SURF) || p.getOffhandItem().is(ModItems.TABLA_SURF);
	}

	private static void update(MinecraftServer server, Racer r, ServerPlayer p, long now) {
		if (!p.level().dimension().toString().equals(track.dimension())) return;
		Direction fwd = track.forward();
		Direction right = fwd.getClockWise();
		double dx = p.getX() - (track.start().getX() + 0.5);
		double dz = p.getZ() - (track.start().getZ() + 0.5);
		double u = dx * fwd.getStepX() + dz * fwd.getStepZ();
		double v = dx * right.getStepX() + dz * right.getStepZ();
		if (v < Playa.LANE_START - 3 || v > Playa.LANE_END + 3) return;
		if (u >= Playa.LENGTH / 2.0) r.passedMid = true;
		if (hasBoard(p) && p.isInWater()) p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 60, 1, true, false, false));
		if (u < Playa.FINISH_LINE || !r.passedMid) return;
		if (!hasBoard(p) || !p.isInWater()) {
			if (!r.warned) {
				r.warned = true;
				p.sendSystemMessage(Component.literal("§6[Surf] §cDebes cruzar la meta nadando y con la tabla de surf en la mano."));
			}
			return;
		}
		r.finishTick = now;
		finished++;
		double seconds = (now - startTick) / 20.0;
		broadcast(server, String.format("§6[Surf] §e%dº §f%s §7— %s", finished, r.name, formatTime(seconds)));
		award(p, finished);
	}

	private static void end(MinecraftServer server, boolean everyoneFinished) {
		List<String> dnf = new ArrayList<>();
		for (Racer r : racers.values()) if (r.finishTick < 0) dnf.add(r.name);
		broadcast(server, "§6[Surf] §fLa carrera terminó." + (everyoneFinished || dnf.isEmpty() ? "" : " No llegaron: " + String.join(", ", dnf) + "."));
		reset();
	}

	private static String formatTime(double seconds) {
		int m = (int) (seconds / 60);
		return String.format("%d:%04.1f", m, seconds - m * 60);
	}

	/** Premios: 1º, 2º y 3º reciben melvin, humitas y esmeraldas; todos los que llegan, ensalada chilena. */
	private static void award(ServerPlayer p, int place) {
		give(p, ModItems.ENSALADA_CHILENA, 2);
		if (place == 1) {
			give(p, ModItems.MELVIN, 3);
			give(p, ModItems.HUMITAS, 4);
			give(p, Items.EMERALD, 3);
		} else if (place == 2) {
			give(p, ModItems.MELVIN, 2);
			give(p, ModItems.HUMITAS, 3);
			give(p, Items.EMERALD, 2);
		} else if (place == 3) {
			give(p, ModItems.MELVIN, 1);
			give(p, ModItems.HUMITAS, 2);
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
