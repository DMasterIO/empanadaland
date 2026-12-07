package cl.empanadaland.block;

import cl.empanadaland.item.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Cultivo de cebolla: crece como el trigo (edad 0-7) sobre tierra de cultivo. */
public class OnionCropBlock extends CropBlock {
	public static final MapCodec<OnionCropBlock> CODEC = simpleCodec(OnionCropBlock::new);

	public OnionCropBlock(BlockBehaviour.Properties props) { super(props); }

	@Override
	public MapCodec<OnionCropBlock> codec() { return CODEC; }

	@Override
	protected ItemLike getBaseSeedId() { return ModItems.SEMILLAS_CEBOLLA; }
}
