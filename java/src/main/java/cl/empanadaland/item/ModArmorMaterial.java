package cl.empanadaland.item;

import cl.empanadaland.Empanadaland;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/** Material "huaso": cuero reforzado, protección ligera pero con bono de conjunto. */
public final class ModArmorMaterial {
	public static final int BASE_DURABILITY = 14;
	public static final ResourceKey<EquipmentAsset> HUASO_KEY =
			ResourceKey.create(EquipmentAssets.ROOT_ID, Empanadaland.id("huaso"));
	public static final TagKey<Item> REPAIRS_HUASO =
			TagKey.create(BuiltInRegistries.ITEM.key(), Empanadaland.id("repairs_huaso_armor"));

	public static final ArmorMaterial HUASO = new ArmorMaterial(
			BASE_DURABILITY,
			Map.of(ArmorType.HELMET, 2, ArmorType.CHESTPLATE, 6, ArmorType.LEGGINGS, 4, ArmorType.BOOTS, 2),
			12,
			SoundEvents.ARMOR_EQUIP_LEATHER,
			0.0F,
			0.0F,
			REPAIRS_HUASO,
			HUASO_KEY
	);

	public static final ResourceKey<EquipmentAsset> TRAJE_BANO_KEY =
			ResourceKey.create(EquipmentAssets.ROOT_ID, Empanadaland.id("traje_bano"));
	public static final TagKey<Item> REPAIRS_TRAJE_BANO =
			TagKey.create(BuiltInRegistries.ITEM.key(), Empanadaland.id("repairs_traje_bano_armor"));

	/** Traje de baño: casi sin protección; da Gracia del delfín en el agua (ver Empanadaland). */
	public static final ArmorMaterial TRAJE_BANO = new ArmorMaterial(
			5,
			Map.of(ArmorType.HELMET, 1, ArmorType.CHESTPLATE, 1, ArmorType.LEGGINGS, 1, ArmorType.BOOTS, 1),
			8,
			SoundEvents.ARMOR_EQUIP_LEATHER,
			0.0F,
			0.0F,
			REPAIRS_TRAJE_BANO,
			TRAJE_BANO_KEY
	);

	private ModArmorMaterial() {}

	/** Fuerza la carga de la clase. */
	public static void touch() {}
}
