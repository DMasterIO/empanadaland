package cl.empanadaland.spawn;

/** Una zona segura definida por el administrador (caja alineada a los ejes, límites inclusivos). */
public class SpawnZone {
	public String name;
	/** Identificador de la dimensión, p. ej. "minecraft:overworld". */
	public String dimension;
	public int minX, minY, minZ, maxX, maxY, maxZ;
	/** Los jugadores en supervivencia pasan a modo aventura mientras estén dentro (pueden usar cofres, puertas, mesas, etc. pero no romper ni poner bloques). */
	public boolean aventura = true;
	/** Elimina los monstruos hostiles que entren o aparezcan en la zona (los pasivos no se tocan). */
	public boolean hostiles = true;
	/** Sin daño a jugadores dentro (PvP, caídas, fuego, lava…) y los mobs pasivos no pueden ser golpeados por jugadores. */
	public boolean danio = true;

	public SpawnZone() {}

	public SpawnZone(String name, String dimension, int x1, int y1, int z1, int x2, int y2, int z2) {
		this.name = name;
		this.dimension = dimension;
		this.minX = Math.min(x1, x2);
		this.maxX = Math.max(x1, x2);
		this.minY = Math.min(y1, y2);
		this.maxY = Math.max(y1, y2);
		this.minZ = Math.min(z1, z2);
		this.maxZ = Math.max(z1, z2);
	}

	public boolean contains(String dim, double x, double y, double z) {
		if (!dimension.equals(dim)) return false;
		return x >= minX && x < maxX + 1 && y >= minY && y < maxY + 1 && z >= minZ && z < maxZ + 1;
	}

	public String describe() {
		return name + " [" + dimension + "] (" + minX + ", " + minY + ", " + minZ + ") → (" + maxX + ", " + maxY + ", " + maxZ + ")"
				+ " | aventura=" + aventura + " hostiles=" + hostiles + " danio=" + danio;
	}
}
