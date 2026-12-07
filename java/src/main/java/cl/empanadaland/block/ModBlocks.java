package cl.empanadaland.block;

import cl.empanadaland.Empanadaland;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
	public static final Block BANDERA_CHILE = register("bandera_chile", ChileFlagBlock::new,
			BlockBehaviour.Properties.of().strength(0.8f).sound(SoundType.WOOL).noOcclusion());
	public static final Block GUIRNALDA_DIECIOCHERA = register("guirnalda_dieciochera", GarlandBlock::new,
			BlockBehaviour.Properties.of().strength(0.2f).sound(SoundType.WOOL).noCollision().noOcclusion());
	public static final Block PARRILLA = register("parrilla", GrillBlock::new,
			BlockBehaviour.Properties.of().strength(2.0f, 6.0f).sound(SoundType.METAL).noOcclusion()
					.lightLevel(state -> 7).requiresCorrectToolForDrops());

	// ---- Temporadas ----
	public static final Block ARBOL_NAVIDAD = register("arbol_navidad",
			p -> new ShapedDecorBlock(p, new double[] {7, 0, 7, 9, 3, 9}, new double[] {2.5, 3, 2.5, 13.5, 16, 13.5}),
			BlockBehaviour.Properties.of().strength(0.5f).sound(SoundType.GRASS).noOcclusion().lightLevel(state -> 8));
	public static final Block REGALO_NAVIDAD = register("regalo_navidad",
			p -> new ShapedDecorBlock(p, new double[] {3, 0, 3, 13, 11.5, 13}),
			BlockBehaviour.Properties.of().strength(0.4f).sound(SoundType.WOOL).noOcclusion());
	public static final Block QUITASOL = register("quitasol",
			p -> new ShapedDecorBlock(p, new double[] {7, 0, 7, 9, 12, 9}, new double[] {1, 11.5, 1, 15, 16, 15}),
			BlockBehaviour.Properties.of().strength(0.5f).sound(SoundType.WOOL).noOcclusion());
	public static final Block ESTUFA_PARAFINA = register("estufa_parafina",
			p -> new HeaterBlock(p, new double[] {2, 0, 2.6, 14, 14.5, 13}),
			BlockBehaviour.Properties.of().strength(1.5f, 4.0f).sound(SoundType.METAL).noOcclusion().lightLevel(state -> 12));

	// ---- Cultivos (sin ítem de bloque: se plantan con las semillas) ----
	public static final Block CULTIVO_TOMATE = registerCrop("cultivo_tomate", TomatoCropBlock::new);
	public static final Block CULTIVO_CEBOLLA = registerCrop("cultivo_cebolla", OnionCropBlock::new);

	private ModBlocks() {}

	private static Block registerCrop(String name, Function<BlockBehaviour.Properties, Block> factory) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Empanadaland.id(name));
		BlockBehaviour.Properties props = BlockBehaviour.Properties.of().noCollision().randomTicks().instabreak()
				.sound(SoundType.CROP).pushReaction(PushReaction.DESTROY);
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(props.setId(key)));
	}

	public static void initialize() {}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, Empanadaland.id(name));
		Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(props.setId(blockKey)));
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Empanadaland.id(name));
		Registry.register(BuiltInRegistries.ITEM, itemKey,
				new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey)));
		return block;
	}
}
