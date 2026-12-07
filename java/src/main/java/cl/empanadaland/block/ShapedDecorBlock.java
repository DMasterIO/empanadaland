package cl.empanadaland.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Bloque ornamental de temporada con forma de una o más cajas (en 1/16, mirando al norte). */
public class ShapedDecorBlock extends FacingDecorBlock {
	private final double[][] boxes;

	/** Cada caja es {x0, y0, z0, x1, y1, z1}. */
	public ShapedDecorBlock(BlockBehaviour.Properties props, double[]... boxes) {
		super(props);
		this.boxes = boxes;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		VoxelShape shape = Shapes.empty();
		for (double[] b : boxes) shape = Shapes.or(shape, rotated(state, b[0], b[1], b[2], b[3], b[4], b[5]));
		return shape;
	}
}
