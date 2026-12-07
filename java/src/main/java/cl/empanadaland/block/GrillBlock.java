package cl.empanadaland.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Parrilla de asado: emite luz y expulsa humo y brasas. */
public class GrillBlock extends FacingDecorBlock {
	public static final MapCodec<GrillBlock> CODEC = simpleCodec(GrillBlock::new);

	public GrillBlock(BlockBehaviour.Properties props) { super(props); }

	@Override
	protected MapCodec<? extends Block> codec() { return CODEC; }

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return rotated(state, 1, 0, 2, 15, 9.5, 14);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6;
		double y = pos.getY() + 0.65;
		double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4;
		if (random.nextInt(3) == 0) level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.5, z, 0.0, 0.07, 0.0);
		if (random.nextInt(4) == 0) level.addParticle(ParticleTypes.SMOKE, x, y + 0.4, z, 0.0, 0.04, 0.0);
		if (random.nextInt(5) == 0) level.addParticle(ParticleTypes.FLAME, x, y, z, 0.0, 0.01, 0.0);
	}
}
