package cl.empanadaland.season;

import cl.empanadaland.Empanadaland;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Temporadas chilenas activadas por rango de fechas. La configuración vive en
 * {@code config/empanadaland-temporadas.json} (se crea sola la primera vez) y se relee cuando el
 * archivo cambia, así que no hace falta reiniciar el servidor.
 */
public final class Seasons {
	public record Season(String id, String name, MonthDay start, MonthDay end, String mode, boolean restrict, String greeting) {
		/** Activa según el modo: "on" siempre, "off" nunca, "auto" por fecha (el rango puede cruzar el fin de año). */
		public boolean isActive(MonthDay today) {
			if (mode.equals("on")) return true;
			if (mode.equals("off")) return false;
			if (start.compareTo(end) <= 0) return today.compareTo(start) >= 0 && today.compareTo(end) <= 0;
			return today.compareTo(start) >= 0 || today.compareTo(end) <= 0;
		}
	}

	private static final String DEFAULT_RESOURCE = "/empanadaland_temporadas_default.json";
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("empanadaland-temporadas.json");

	private static Map<String, Season> seasons = new LinkedHashMap<>();
	private static ZoneId zone = ZoneId.of("America/Santiago");
	private static boolean autoReload = true;
	private static long lastCheckMs = 0;
	private static long lastModified = -1;

	private Seasons() {}

	/** Crea el archivo de configuración si no existe y lo carga. */
	public static synchronized void initialize() {
		try {
			if (!Files.exists(FILE)) {
				Files.createDirectories(FILE.getParent());
				try (InputStream in = Seasons.class.getResourceAsStream(DEFAULT_RESOURCE)) {
					if (in != null) Files.copy(in, FILE);
				}
			}
		} catch (IOException e) {
			Empanadaland.LOGGER.warn("No se pudo crear {}: {}", FILE, e.toString());
		}
		load();
	}

	private static JsonObject readDefaults() {
		try (InputStream in = Seasons.class.getResourceAsStream(DEFAULT_RESOURCE);
				Reader r = new java.io.InputStreamReader(in, StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(r).getAsJsonObject();
		} catch (Exception e) {
			throw new IllegalStateException("Faltan las temporadas por defecto del mod", e);
		}
	}

	private static void load() {
		JsonObject defaults = readDefaults();
		JsonObject user = null;
		try (Reader r = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
			user = JsonParser.parseReader(r).getAsJsonObject();
			lastModified = Files.getLastModifiedTime(FILE).toMillis();
		} catch (Exception e) {
			Empanadaland.LOGGER.warn("Config de temporadas ilegible ({}); se usan las fechas por defecto.", e.toString());
		}
		Map<String, Season> result = new LinkedHashMap<>();
		JsonObject defSeasons = defaults.getAsJsonObject("temporadas");
		JsonObject userSeasons = user != null && user.has("temporadas") && user.get("temporadas").isJsonObject() ? user.getAsJsonObject("temporadas") : new JsonObject();
		for (Map.Entry<String, JsonElement> e : defSeasons.entrySet()) {
			JsonObject d = e.getValue().getAsJsonObject();
			JsonObject u = userSeasons.has(e.getKey()) && userSeasons.get(e.getKey()).isJsonObject() ? userSeasons.getAsJsonObject(e.getKey()) : new JsonObject();
			try {
				result.put(e.getKey(), new Season(e.getKey(),
						str(u, d, "nombre"), parse(str(u, d, "inicio")), parse(str(u, d, "fin")),
						str(u, d, "modo").toLowerCase(), bool(u, d, "restringir"), str(u, d, "saludo")));
			} catch (Exception ex) {
				Empanadaland.LOGGER.warn("Temporada '{}' inválida en la config ({}); se usa la de por defecto.", e.getKey(), ex.toString());
				result.put(e.getKey(), new Season(e.getKey(), str(d, d, "nombre"), parse(str(d, d, "inicio")), parse(str(d, d, "fin")),
						"auto", bool(d, d, "restringir"), str(d, d, "saludo")));
			}
		}
		ZoneId z = zone;
		try {
			z = ZoneId.of(user != null && user.has("zonaHoraria") ? user.get("zonaHoraria").getAsString() : defaults.get("zonaHoraria").getAsString());
		} catch (Exception ex) {
			Empanadaland.LOGGER.warn("Zona horaria inválida; se usa {}.", z);
		}
		boolean ar = user != null && user.has("recargarAutomaticamente") ? user.get("recargarAutomaticamente").getAsBoolean() : true;
		seasons = result; zone = z; autoReload = ar;
	}

	private static String str(JsonObject u, JsonObject d, String key) {
		return u.has(key) ? u.get(key).getAsString() : d.get(key).getAsString();
	}

	private static boolean bool(JsonObject u, JsonObject d, String key) {
		return u.has(key) ? u.get(key).getAsBoolean() : d.get(key).getAsBoolean();
	}

	private static MonthDay parse(String mmdd) {
		return MonthDay.parse("--" + mmdd);
	}

	/** Relee el archivo si cambió (se consulta como mucho cada 2 segundos). */
	private static synchronized void refresh() {
		long now = System.currentTimeMillis();
		if (now - lastCheckMs < 2000) return;
		lastCheckMs = now;
		try {
			if (Files.exists(FILE) && Files.getLastModifiedTime(FILE).toMillis() != lastModified) load();
		} catch (IOException ignored) {
			// se mantiene la última configuración válida
		}
	}

	public static synchronized List<Season> all() {
		refresh();
		return new ArrayList<>(seasons.values());
	}

	public static boolean isActive(String id) {
		Season s;
		MonthDay today;
		synchronized (Seasons.class) {
			refresh();
			s = seasons.get(id);
			today = MonthDay.from(LocalDate.now(zone));
		}
		return s != null && s.isActive(today);
	}

	/** ¿Existe hoy el contenido de esa temporada (recetas, bloques, botín)? */
	public static boolean isAvailable(String id) {
		Season s;
		synchronized (Seasons.class) {
			refresh();
			s = seasons.get(id);
		}
		return s == null || !s.restrict() || isActive(id);
	}

	public static synchronized boolean autoReload() {
		return autoReload;
	}

	/** Huella del estado actual: si cambia, hay que recargar recetas y botín. */
	public static String signature() {
		StringBuilder sb = new StringBuilder();
		for (Season s : all()) sb.append(s.id()).append(isAvailable(s.id()) ? '1' : '0').append(isActive(s.id()) ? '1' : '0').append(';');
		return sb.toString();
	}
}
