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

public final class ModBlocks {
	public static final Block BANDERA_CHILE = register("bandera_chile", ChileFlagBlock::new,
			BlockBehaviour.Properties.of().strength(0.8f).sound(SoundType.WOOL).noOcclusion());
	public static final Block GUIRNALDA_DIECIOCHERA = register("guirnalda_dieciochera", GarlandBlock::new,
			BlockBehaviour.Properties.of().strength(0.2f).sound(SoundType.WOOL).noCollision().noOcclusion());
	public static final Block PARRILLA = register("parrilla", GrillBlock::new,
			BlockBehaviour.Properties.of().strength(2.0f, 6.0f).sound(SoundType.METAL).noOcclusion()
					.lightLevel(state -> 7).requiresCorrectToolForDrops());

	private ModBlocks() {}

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
