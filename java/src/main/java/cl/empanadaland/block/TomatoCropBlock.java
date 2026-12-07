package cl.empanadaland.block;

import cl.empanadaland.item.ModItems;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Mata de tomate: crece como el trigo (edad 0-7) sobre tierra de cultivo. */
public class TomatoCropBlock extends CropBlock {
	public TomatoCropBlock(BlockBehaviour.Properties props) { super(props); }

	@Override
	protected ItemLike getBaseSeedId() { return ModItems.SEMILLAS_TOMATE; }
}
