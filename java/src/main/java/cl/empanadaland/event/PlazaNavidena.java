package cl.empanadaland.event;

import cl.empanadaland.block.FacingDecorBlock;
import cl.empanadaland.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Plaza navideña prearmada: plaza de piedra, gran árbol de abeto con luces y adornos, ocho regalos,
 * cuatro estufas a parafina y guirnaldas. Se construye centrada en el jugador y aplana el terreno.
 */
public final class PlazaNavidena {
	public static final int RADIUS = 12;
	private static final int TERRAIN = Block.UPDATE_CLIENTS;
	private static final int FULL = Block.UPDATE_ALL;

	private PlazaNavidena() {}

	private static BlockState b(String path) {
		return Hipodromo.named(path).defaultBlockState();
	}

	public static void build(ServerLevel level, BlockPos ground) {
		BlockState air = b("air");
		for (int x = -RADIUS; x <= RADIUS; x++) {
			for (int z = -RADIUS; z <= RADIUS; z++) {
				if (x * x + z * z > RADIUS * RADIUS) continue;
				for (int y = 1; y <= 22; y++) level.setBlock(ground.offset(x, y, z), air, TERRAIN);
				for (int y = -1; y >= -3; y--) level.setBlock(ground.offset(x, y, z), b("dirt"), TERRAIN);
				boolean ring = x * x + z * z > (RADIUS - 2) * (RADIUS - 2);
				level.setBlock(ground.offset(x, 0, z), b(ring ? "grass_block" : ((x + z) & 1) == 0 ? "stone_bricks" : "polished_andesite"), TERRAIN);
			}
		}
		tree(level, ground);
		// regalos al pie del árbol y estufas en las esquinas de la plaza
		int[][] gifts = {{3, 0}, {-3, 0}, {0, 3}, {0, -3}, {3, 3}, {-3, -3}, {3, -3}, {-3, 3}};
		Direction[] dirs = Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new);
		for (int i = 0; i < gifts.length; i++) {
			level.setBlock(ground.offset(gifts[i][0], 1, gifts[i][1]),
					ModBlocks.REGALO_NAVIDAD.defaultBlockState().setValue(FacingDecorBlock.FACING, dirs[i % 4]), FULL);
		}
		int[][] heaters = {{8, 8}, {-8, 8}, {8, -8}, {-8, -8}};
		for (int[] h : heaters) {
			level.setBlock(ground.offset(h[0], 1, h[1]),
					ModBlocks.ESTUFA_PARAFINA.defaultBlockState().setValue(FacingDecorBlock.FACING, Direction.NORTH), FULL);
		}
		// árboles pequeños y guirnaldas en el borde
		for (int i = 0; i < 8; i++) {
			double ang = Math.PI * 2 * i / 8 + Math.PI / 8;
			int x = (int) Math.round(Math.cos(ang) * (RADIUS - 3)), z = (int) Math.round(Math.sin(ang) * (RADIUS - 3));
			level.setBlock(ground.offset(x, 1, z), ModBlocks.ARBOL_NAVIDAD.defaultBlockState().setValue(FacingDecorBlock.FACING, Direction.NORTH), FULL);
		}
		for (int x = -4; x <= 4; x++) {
			level.setBlock(ground.offset(x, 4, RADIUS - 2), ModBlocks.GUIRNALDA_DIECIOCHERA.defaultBlockState().setValue(FacingDecorBlock.FACING, Direction.NORTH), FULL);
			level.setBlock(ground.offset(x, 4, -(RADIUS - 2)), ModBlocks.GUIRNALDA_DIECIOCHERA.defaultBlockState().setValue(FacingDecorBlock.FACING, Direction.NORTH), FULL);
		}
		for (int x : new int[] {-5, 5}) {
			for (int z : new int[] {RADIUS - 2, -(RADIUS - 2)}) for (int y = 1; y <= 4; y++) level.setBlock(ground.offset(x, y, z), b("oak_fence"), FULL);
		}
	}

	/** Gran árbol cónico de hojas de abeto con luces (glowstone), bolas rojas y estrella. */
	private static void tree(ServerLevel level, BlockPos ground) {
		int height = 16;
		for (int y = 1; y <= height; y++) level.setBlock(ground.above(y), b("spruce_log"), TERRAIN);
		for (int y = 3; y <= height; y++) {
			int r = Math.max(0, (height - y) * 5 / height + 1);
			if (y == height) r = 0;
			for (int x = -r; x <= r; x++) {
				for (int z = -r; z <= r; z++) {
					if (x * x + z * z > r * r + r / 2) continue;
					if (x == 0 && z == 0) continue;
					BlockState s = b("spruce_leaves");
					int h = (x * 7 + z * 13 + y * 5) & 15;
					if (r >= 2 && Math.abs(x) + Math.abs(z) >= r + (r > 3 ? 1 : 0) - 0 && h == 0) s = b("glowstone");
					else if (r >= 2 && Math.abs(x) + Math.abs(z) >= r && h == 5) s = b("red_wool");
					else if (r >= 2 && Math.abs(x) + Math.abs(z) >= r && h == 9) s = b("yellow_wool");
					level.setBlock(ground.offset(x, y, z), s, TERRAIN);
				}
			}
		}
		level.setBlock(ground.above(height + 1), b("glowstone"), TERRAIN);
		level.setBlock(ground.above(height + 2), b("gold_block"), TERRAIN);
	}
}
