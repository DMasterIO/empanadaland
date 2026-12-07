package cl.empanadaland.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** Estufa a parafina: da luz y suelta un hilo de humo tibio. */
public class HeaterBlock extends ShapedDecorBlock {
	public HeaterBlock(BlockBehaviour.Properties props, double[]... boxes) { super(props, boxes); }

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.5;
		double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.3;
		if (random.nextInt(4) == 0) level.addParticle(ParticleTypes.SMOKE, x, pos.getY() + 1.0, z, 0.0, 0.03, 0.0);
		if (random.nextInt(8) == 0) level.addParticle(ParticleTypes.FLAME, x, pos.getY() + 0.5, z, 0.0, 0.0, 0.0);
	}
}
