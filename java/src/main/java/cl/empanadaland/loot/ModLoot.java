package cl.empanadaland.loot;

import cl.empanadaland.block.ModBlocks;
import cl.empanadaland.item.ModItems;
import cl.empanadaland.season.Seasons;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

/** Inserta productos de Empanadaland en los cofres de aldeas, puestos de saqueadores y otras estructuras. */
public final class ModLoot {
	private static final Set<ResourceKey<LootTable>> TARGETS = Set.of(
			BuiltInLootTables.VILLAGE_PLAINS_HOUSE, BuiltInLootTables.VILLAGE_TAIGA_HOUSE,
			BuiltInLootTables.VILLAGE_SAVANNA_HOUSE, BuiltInLootTables.VILLAGE_DESERT_HOUSE,
			BuiltInLootTables.VILLAGE_SNOWY_HOUSE, BuiltInLootTables.VILLAGE_BUTCHER,
			BuiltInLootTables.VILLAGE_TANNERY, BuiltInLootTables.VILLAGE_WEAPONSMITH,
			BuiltInLootTables.PILLAGER_OUTPOST, BuiltInLootTables.ABANDONED_MINESHAFT,
			BuiltInLootTables.SIMPLE_DUNGEON, BuiltInLootTables.WOODLAND_MANSION,
			BuiltInLootTables.SHIPWRECK_SUPPLY, BuiltInLootTables.BURIED_TREASURE);

	/** Botín extra por temporada (solo se inyecta mientras la temporada está activa). */
	private static final Map<String, Object[][]> SEASON_LOOT = new LinkedHashMap<>();

	static {
		SEASON_LOOT.put("navidad", new Object[][] {
			entry(ModItems.PAN_PASCUA, 8), entry(ModItems.COLA_MONO, 5), entry(ModItems.PAPAS_DUQUESAS, 6),
			entry(ModItems.PAVO_NAVIDENO, 3), entry(ModItems.ORNAMENTO_NAVIDAD, 6),
			entry(ModBlocks.ARBOL_NAVIDAD.asItem(), 2), entry(ModBlocks.REGALO_NAVIDAD.asItem(), 3)});
		SEASON_LOOT.put("verano", new Object[][] {
			entry(ModItems.MELVIN, 5), entry(ModItems.HUMITAS, 8), entry(ModItems.ENSALADA_CHILENA, 8),
			entry(ModItems.PASTEL_CHOCLO, 4), entry(ModItems.TRAJE_BANO, 2), entry(ModItems.TABLA_SURF, 2),
			entry(ModBlocks.QUITASOL.asItem(), 3)});
		SEASON_LOOT.put("invierno", new Object[][] {
			entry(ModItems.SOPAIPILLA_PASADA, 8), entry(ModItems.CAZUELA, 5), entry(ModItems.PAN_AMASADO, 8),
			entry(ModItems.CHOCOLATE_CALIENTE, 6), entry(ModBlocks.ESTUFA_PARAFINA.asItem(), 2)});
		SEASON_LOOT.put("dieciocho", new Object[][] {
			entry(ModItems.VOLANTIN, 8), entry(ModItems.TERREMOTO, 4), entry(ModItems.PISCOLA, 4), entry(ModItems.CHUPILCA_DEL_DIABLO, 3)});
		SEASON_LOOT.put("anonuevo", new Object[][] {
			entry(ModItems.LENTEJAS, 8), entry(ModItems.DOCE_UVAS, 8), entry(ModItems.CHAMPANA, 5), entry(ModItems.COTILLON, 6)});
		SEASON_LOOT.put("vendimia", new Object[][] {
			entry(ModItems.CALZONES_ROTOS, 8), entry(ModItems.MOSTO_UVA, 6),
			entry(ModItems.BOTELLA_VINO_TINTO, 4), entry(ModItems.BOTELLA_VINO_BLANCO, 4)});
	}

	private ModLoot() {}

	private static LootPool.Builder entries(LootPool.Builder pool, Object[][] entries) {
		for (Object[] e : entries) pool.add(LootItem.lootTableItem((Item) e[0]).setWeight((Integer) e[1]));
		return pool;
	}

	private static Object[] entry(Item item, int weight) { return new Object[] {item, weight}; }

	public static void initialize() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (!TARGETS.contains(key)) return;
			LootPool.Builder pool = LootPool.lootPool()
					.when(LootItemRandomChanceCondition.randomChance(0.45f));
			entries(pool, new Object[][] {
				entry(ModItems.SEMILLAS_TOMATE, 5),
				entry(ModItems.SEMILLAS_CEBOLLA, 5),
				entry(ModItems.TOMATE, 4),
				entry(ModItems.CEBOLLA, 4),
				entry(ModItems.EMPANADA_PINO, 8),
				entry(ModItems.EMPANADA_QUESO, 8),
				entry(ModItems.ANTICUCHO, 5),
				entry(ModItems.SOPAIPILLA_PEBRE, 5),
				entry(ModItems.PASTEL_CHOCLO, 2),
				entry(ModItems.HARINA, 6),
				entry(ModItems.BOTELLA_PISCO, 3),
				entry(ModItems.BOTELLA_VINO_TINTO, 3),
				entry(ModItems.CHUPALLA, 2),
				entry(ModItems.MANTA_HUASO, 1),
				entry(ModItems.ESPUELAS, 2),
				entry(ModBlocks.BANDERA_CHILE.asItem(), 4),
				entry(ModBlocks.GUIRNALDA_DIECIOCHERA.asItem(), 5),
				entry(ModBlocks.PARRILLA.asItem(), 2)
			});
			tableBuilder.withPool(pool);
			// Los botines de temporada se evalúan al (re)cargar los datos: ver Empanadaland#checkSeasonChange.
			for (Map.Entry<String, Object[][]> season : SEASON_LOOT.entrySet()) {
				if (!Seasons.isActive(season.getKey())) continue;
				tableBuilder.withPool(entries(LootPool.lootPool().when(LootItemRandomChanceCondition.randomChance(0.35f)), season.getValue()));
			}
		});
	}
}
