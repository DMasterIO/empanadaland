package cl.empanadaland.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Guirnalda dieciochera: cordel con banderines tricolor colgando del borde superior. */
public class GarlandBlock extends FacingDecorBlock {
	public GarlandBlock(BlockBehaviour.Properties props) { super(props); }

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return rotated(state, 0, 5, 7, 16, 14, 9);
	}
}
