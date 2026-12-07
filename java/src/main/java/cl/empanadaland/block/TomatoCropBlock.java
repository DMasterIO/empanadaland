package cl.empanadaland.block;

import cl.empanadaland.item.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Mata de tomate: crece como el trigo (edad 0-7) sobre tierra de cultivo. */
public class TomatoCropBlock extends CropBlock {
	public static final MapCodec<TomatoCropBlock> CODEC = simpleCodec(TomatoCropBlock::new);

	public TomatoCropBlock(BlockBehaviour.Properties props) { super(props); }

	@Override
	public MapCodec<TomatoCropBlock> codec() { return CODEC; }

	@Override
	protected ItemLike getBaseSeedId() { return ModItems.SEMILLAS_TOMATE; }
}
