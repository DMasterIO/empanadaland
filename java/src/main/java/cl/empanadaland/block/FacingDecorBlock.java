package cl.empanadaland.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Base de los bloques ornamentales: rotan según hacia dónde mira el jugador. */
public abstract class FacingDecorBlock extends Block {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

	protected FacingDecorBlock(BlockBehaviour.Properties props) {
		super(props);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	/** Caja (en unidades de 1/16) alineada al eje Z; se rota 90° para E/O. */
	protected static VoxelShape rotated(BlockState state, double x0, double y0, double z0, double x1, double y1, double z1) {
		VoxelShape ns = Shapes.box(x0 / 16, y0 / 16, z0 / 16, x1 / 16, y1 / 16, z1 / 16);
		Direction.Axis axis = state.getValue(FACING).getAxis();
		return axis == Direction.Axis.Z ? ns : Shapes.box(z0 / 16, y0 / 16, x0 / 16, z1 / 16, y1 / 16, x1 / 16);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	protected abstract MapCodec<? extends Block> codec();
}
