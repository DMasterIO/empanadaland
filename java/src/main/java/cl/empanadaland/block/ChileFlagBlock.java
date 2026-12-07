package cl.empanadaland.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Bandera de Chile: asta con paño tricolor. */
public class ChileFlagBlock extends FacingDecorBlock {
	public static final MapCodec<ChileFlagBlock> CODEC = simpleCodec(ChileFlagBlock::new);

	public ChileFlagBlock(BlockBehaviour.Properties props) { super(props); }

	@Override
	protected MapCodec<? extends Block> codec() { return CODEC; }

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return rotated(state, 7, 0, 7, 16, 16, 9);
	}
}
