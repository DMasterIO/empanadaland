package cl.empanadaland.item;

import cl.empanadaland.Empanadaland;
import cl.empanadaland.block.ModBlocks;
import java.util.function.UnaryOperator;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.equipment.ArmorType;

public final class ModItems {
	// ---- 1. Ingredientes intermedios (11) ----
	public static final Item HARINA = plain("harina");
	public static final Item MASA_EMPANADA = plain("masa_empanada");
	public static final Item MASA_SOPAIPILLA = plain("masa_sopaipilla");
	public static final Item PINO_CARNE = plain("pino_carne");
	public static final Item PEBRE = plain("pebre");
	public static final Item PASTELERA_CHOCLO = plain("pastelera_choclo");
	public static final Item BOTELLA_PISCO = plain("botella_pisco");
	public static final Item BOTELLA_VINO_BLANCO = plain("botella_vino_blanco");
	public static final Item BOTELLA_VINO_TINTO = plain("botella_vino_tinto");
	public static final Item MOTE_COCIDO = plain("mote_cocido");
	public static final Item HUESILLOS_HIDRATADOS = plain("huesillos_hidratados");
	// auxiliares de la cadena
	public static final Item HARINA_TOSTADA = plain("harina_tostada");
	public static final Item SOPAIPILLA_COCIDA = plain("sopaipilla_cocida");

	// ---- 2. Comidas típicas (5) ----
	public static final Item EMPANADA_PINO = food("empanada_pino", 8, 0.9f,
			fx(MobEffects.REGENERATION, 6, 0), fx(MobEffects.ABSORPTION, 45, 0));
	public static final Item EMPANADA_QUESO = food("empanada_queso", 6, 0.8f,
			fx(MobEffects.SATURATION, 3, 0), fx(MobEffects.ABSORPTION, 30, 0));
	public static final Item PASTEL_CHOCLO = food("pastel_choclo", 12, 1.0f,
			fx(MobEffects.REGENERATION, 10, 1), fx(MobEffects.ABSORPTION, 90, 1));
	public static final Item ANTICUCHO = food("anticucho", 10, 0.9f,
			fx(MobEffects.REGENERATION, 5, 0), fx(MobEffects.SATURATION, 4, 0));
	public static final Item SOPAIPILLA_PEBRE = food("sopaipilla_pebre", 7, 0.8f,
			fx(MobEffects.SATURATION, 3, 0), fx(MobEffects.REGENERATION, 4, 0));

	// ---- 3. Tragos dieciocheros (4): devuelven la botella vacía ----
	public static final Item PISCOLA = drink("piscola", 2, 0.3f,
			fx(MobEffects.SPEED, 60, 1), fx(MobEffects.JUMP_BOOST, 30, 0), fx(MobEffects.NAUSEA, 5, 0));
	public static final Item TERREMOTO = drink("terremoto", 3, 0.3f,
			fx(MobEffects.STRENGTH, 45, 0), fx(MobEffects.RESISTANCE, 45, 0), fx(MobEffects.NAUSEA, 10, 0));
	public static final Item MOTE_CON_HUESILLO = drink("mote_con_huesillo", 6, 0.6f,
			fx(MobEffects.REGENERATION, 8, 0), fx(MobEffects.SPEED, 30, 0), fx(MobEffects.SATURATION, 3, 0));
	public static final Item CHUPILCA_DEL_DIABLO = drink("chupilca_del_diablo", 3, 0.4f,
			fx(MobEffects.STRENGTH, 30, 1), fx(MobEffects.RESISTANCE, 45, 1), fx(MobEffects.NAUSEA, 8, 0));

	// ---- 4. Equipamiento de huaso (3) ----
	public static final Item CHUPALLA = register("chupalla",
			p -> p.humanoidArmor(ModArmorMaterial.HUASO, ArmorType.HELMET));
	public static final Item MANTA_HUASO = register("manta_huaso",
			p -> p.humanoidArmor(ModArmorMaterial.HUASO, ArmorType.CHESTPLATE));
	public static final Item PANTALON_HUASO = register("pantalon_huaso",
			p -> p.humanoidArmor(ModArmorMaterial.HUASO, ArmorType.LEGGINGS));
	public static final Item ESPUELAS = register("espuelas",
			p -> p.humanoidArmor(ModArmorMaterial.HUASO, ArmorType.BOOTS));

	// ---- 5. Temporadas chilenas ----
	// Navidad
	public static final Item ORNAMENTO_NAVIDAD = plain("ornamento_navidad");
	public static final Item PAN_PASCUA = food("pan_pascua", 6, 0.7f, fx(MobEffects.REGENERATION, 5, 0), fx(MobEffects.ABSORPTION, 40, 0));
	public static final Item PAPAS_DUQUESAS = food("papas_duquesas", 7, 0.8f, fx(MobEffects.SATURATION, 4, 0), fx(MobEffects.ABSORPTION, 30, 0));
	public static final Item PAVO_NAVIDENO = food("pavo_navideno", 11, 1.0f, fx(MobEffects.REGENERATION, 8, 1), fx(MobEffects.ABSORPTION, 60, 0));
	public static final Item COLA_MONO = drink("cola_mono", 3, 0.4f,
			fx(MobEffects.REGENERATION, 10, 0), fx(MobEffects.RESISTANCE, 30, 0), fx(MobEffects.NAUSEA, 6, 0));
	// Verano
	public static final Item MELVIN = drink("melvin", 4, 0.4f,
			fx(MobEffects.FIRE_RESISTANCE, 60, 0), fx(MobEffects.SPEED, 30, 0), fx(MobEffects.NAUSEA, 4, 0));
	public static final Item HUMITAS = food("humitas", 8, 0.9f, fx(MobEffects.REGENERATION, 6, 0), fx(MobEffects.SATURATION, 3, 0));
	public static final Item ENSALADA_CHILENA = food("ensalada_chilena", 6, 0.7f, fx(MobEffects.SPEED, 20, 0), fx(MobEffects.SATURATION, 2, 0));
	public static final Item TRAJE_BANO = register("traje_bano",
			p -> p.humanoidArmor(ModArmorMaterial.TRAJE_BANO, ArmorType.LEGGINGS));
	public static final Item TABLA_SURF = register("tabla_surf", p -> p.stacksTo(1));
	// Invierno
	public static final Item SOPAIPILLA_PASADA = food("sopaipilla_pasada", 8, 0.9f, fx(MobEffects.REGENERATION, 6, 0), fx(MobEffects.ABSORPTION, 60, 0));
	public static final Item CAZUELA = food("cazuela", 12, 1.0f,
			fx(MobEffects.REGENERATION, 8, 0), fx(MobEffects.RESISTANCE, 60, 0), fx(MobEffects.ABSORPTION, 30, 0));
	public static final Item PAN_AMASADO = food("pan_amasado", 5, 0.6f, fx(MobEffects.SATURATION, 3, 0));
	public static final Item CHOCOLATE_CALIENTE = drink("chocolate_caliente", 4, 0.5f,
			fx(MobEffects.REGENERATION, 6, 0), fx(MobEffects.ABSORPTION, 45, 0));
	// Vendimia (otoño)
	public static final Item CALZONES_ROTOS = food("calzones_rotos", 6, 0.7f, fx(MobEffects.SATURATION, 3, 0), fx(MobEffects.SPEED, 20, 0));
	public static final Item MOSTO_UVA = drink("mosto_uva", 3, 0.3f, fx(MobEffects.REGENERATION, 5, 0), fx(MobEffects.SPEED, 30, 0));

	// ---- Cultivos: tomate y cebolla ----
	public static final Item SEMILLAS_TOMATE = seeds("semillas_tomate", ModBlocks.CULTIVO_TOMATE);
	public static final Item SEMILLAS_CEBOLLA = seeds("semillas_cebolla", ModBlocks.CULTIVO_CEBOLLA);
	public static final Item TOMATE = food("tomate", 3, 0.4f, fx(MobEffects.SATURATION, 1, 0));
	public static final Item CEBOLLA = plain("cebolla");
	// ---- Fiestas Patrias: volantín ----
	public static final Item VOLANTIN = register("volantin", p -> p.stacksTo(1));
	// ---- Año Nuevo ----
	public static final Item COTILLON = plain("cotillon");
	public static final Item LENTEJAS = food("lentejas", 7, 0.8f, fx(MobEffects.ABSORPTION, 120, 0), fx(MobEffects.SATURATION, 3, 0));
	public static final Item DOCE_UVAS = food("doce_uvas", 4, 0.5f, fx(MobEffects.REGENERATION, 10, 0), fx(MobEffects.JUMP_BOOST, 30, 0));
	public static final Item CHAMPANA = drink("champana", 3, 0.3f,
			fx(MobEffects.SPEED, 40, 0), fx(MobEffects.JUMP_BOOST, 30, 0), fx(MobEffects.NAUSEA, 5, 0));

	private ModItems() {}

	private static Item seeds(String name, net.minecraft.world.level.block.Block crop) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Empanadaland.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key,
				new net.minecraft.world.item.BlockItem(crop, new Item.Properties().useItemDescriptionPrefix().setId(key)));
	}

	public static void initialize() {}

	private static MobEffectInstance fx(net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> e, int seconds, int amp) {
		return new MobEffectInstance(e, seconds * 20, amp);
	}

	public static Item register(String name, UnaryOperator<Item.Properties> props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Empanadaland.id(name));
		Item item = new Item(props.apply(new Item.Properties()).setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	private static Item plain(String name) {
		return register(name, p -> p);
	}

	private static Consumable.Builder withEffects(Consumable.Builder b, MobEffectInstance... effects) {
		for (MobEffectInstance e : effects) b.onConsume(new ApplyStatusEffectsConsumeEffect(e, 1.0f));
		return b;
	}

	private static Item food(String name, int nutrition, float saturation, MobEffectInstance... effects) {
		FoodProperties food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
		Consumable consumable = withEffects(Consumables.defaultFood(), effects).build();
		return register(name, p -> p.food(food, consumable));
	}

	private static Item drink(String name, int nutrition, float saturation, MobEffectInstance... effects) {
		FoodProperties food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).alwaysEdible().build();
		Consumable consumable = withEffects(Consumables.defaultDrink(), effects).build();
		return register(name, p -> p.food(food, consumable).stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE));
	}
}
