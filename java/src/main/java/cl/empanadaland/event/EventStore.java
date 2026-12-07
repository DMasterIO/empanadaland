package cl.empanadaland.event;

import cl.empanadaland.Empanadaland;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** Guarda en {@code empanadaland_eventos.json} la ubicación de las estructuras de eventos (hipódromo, playa...). */
public final class EventStore {
	public record Place(String dimension, BlockPos start, Direction forward) {}

	private static final Path FILE = FabricLoader.getInstance().getGameDir().resolve("empanadaland_eventos.json");

	private EventStore() {}

	private static JsonObject read() {
		try {
			if (Files.exists(FILE)) return JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8)).getAsJsonObject();
		} catch (Exception e) {
			Empanadaland.LOGGER.warn("No se pudo leer {}: {}", FILE, e.toString());
		}
		return new JsonObject();
	}

	public static Place load(String key) {
		JsonObject o = read();
		if (!o.has(key)) return null;
		try {
			JsonObject p = o.getAsJsonObject(key);
			return new Place(p.get("dimension").getAsString(), new BlockPos(p.get("x").getAsInt(), p.get("y").getAsInt(), p.get("z").getAsInt()),
					Direction.valueOf(p.get("direccion").getAsString()));
		} catch (Exception e) {
			Empanadaland.LOGGER.warn("Ubicación '{}' inválida en {}: {}", key, FILE, e.toString());
			return null;
		}
	}

	public static void save(String key, Place t) {
		JsonObject root = read();
		JsonObject o = new JsonObject();
		o.addProperty("dimension", t.dimension());
		o.addProperty("x", t.start().getX());
		o.addProperty("y", t.start().getY());
		o.addProperty("z", t.start().getZ());
		o.addProperty("direccion", t.forward().name());
		root.add(key, o);
		try {
			Files.writeString(FILE, new Gson().toJson(root), StandardCharsets.UTF_8);
		} catch (IOException e) {
			Empanadaland.LOGGER.warn("No se pudo guardar {}: {}", FILE, e.toString());
		}
	}
}
