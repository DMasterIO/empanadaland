package cl.empanadaland.event;

import cl.empanadaland.block.FacingDecorBlock;
import cl.empanadaland.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Hipódromo prearmado de Fiestas Patrias: pista recta de tierra con baranda, partida y meta con arco,
 * tribuna techada, banderas de Chile y guirnaldas dieciocheras. Se construye en el lugar donde está el
 * jugador, hacia donde mira, y aplana el terreno (despeja y rellena).
 */
public final class Hipodromo {
	public static final int LENGTH = 64;      // largo de la pista (bloques)
	public static final int HALF_WIDTH = 6;   // la pista va de v=-6 a v=+6
	public static final int START_LINE = 2;
	public static final int FINISH_LINE = LENGTH - 2;

	private static final int TERRAIN = Block.UPDATE_CLIENTS;
	private static final int FULL = Block.UPDATE_ALL;

	private Hipodromo() {}

	/** Bloque vanilla por nombre (lana y concreto de colores). */
	private static Block named(String path) {
		return BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(path));
	}

	/** Construye el hipódromo. {@code ground} es el bloque del suelo (y=0) en el punto de partida. */
	public static void build(ServerLevel level, BlockPos ground, Direction fwd) {
		Direction right = fwd.getClockWise();
		Frame f = new Frame(level, ground, fwd, right);
		terraform(f);
		track(f);
		rails(f);
		gate(f, START_LINE, true);
		gate(f, FINISH_LINE, false);
		grandstand(f);
		decorations(f);
	}

	private record Frame(ServerLevel level, BlockPos origin, Direction fwd, Direction right) {
		BlockPos pos(int u, int v, int y) {
			return origin.relative(fwd, u).relative(right, v).above(y);
		}

		void set(int u, int v, int y, BlockState state, int flags) {
			level.setBlock(pos(u, v, y), state, flags);
		}
	}

	private static void terraform(Frame f) {
		BlockState air = Blocks.AIR.defaultBlockState();
		for (int u = -4; u <= LENGTH + 4; u++) {
			for (int v = -10; v <= 15; v++) {
				for (int y = 1; y <= 10; y++) f.set(u, v, y, air, TERRAIN);
				f.set(u, v, 0, Blocks.GRASS_BLOCK.defaultBlockState(), TERRAIN);
				for (int y = -1; y >= -3; y--) f.set(u, v, y, Blocks.DIRT.defaultBlockState(), TERRAIN);
			}
		}
	}

	private static void track(Frame f) {
		BlockState dirt = Blocks.COARSE_DIRT.defaultBlockState();
		for (int u = 0; u <= LENGTH; u++) {
			for (int v = -HALF_WIDTH; v <= HALF_WIDTH; v++) f.set(u, v, 0, dirt, TERRAIN);
		}
		for (int v = -HALF_WIDTH; v <= HALF_WIDTH; v++) {
			f.set(START_LINE, v, 0, named("white_concrete").defaultBlockState(), TERRAIN);
			boolean white = (v & 1) == 0;
			f.set(FINISH_LINE, v, 0, (white ? named("white_concrete") : named("black_concrete")).defaultBlockState(), TERRAIN);
			f.set(FINISH_LINE + 1, v, 0, (white ? named("black_concrete") : named("white_concrete")).defaultBlockState(), TERRAIN);
		}
	}

	private static void rails(Frame f) {
		BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
		for (int u = 0; u <= LENGTH; u++) {
			f.set(u, -HALF_WIDTH - 1, 1, fence, FULL);
			f.set(u, HALF_WIDTH + 1, 1, fence, FULL);
		}
	}

	/** Arco de partida (azul-blanco-rojo) o de meta (damero). */
	private static void gate(Frame f, int u, boolean start) {
		BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
		for (int y = 1; y <= 3; y++) {
			f.set(u, -HALF_WIDTH, y, fence, FULL);
			f.set(u, HALF_WIDTH, y, fence, FULL);
		}
		for (int v = -HALF_WIDTH; v <= HALF_WIDTH; v++) {
			BlockState wool;
			if (start) wool = (v < -2 ? named("blue_wool") : v > 2 ? named("red_wool") : named("white_wool")).defaultBlockState();
			else wool = ((v & 1) == 0 ? named("white_wool") : named("black_wool")).defaultBlockState();
			f.set(u, v, 4, wool, FULL);
		}
	}

	private static void grandstand(Frame f) {
		int u0 = 6, u1 = LENGTH - 6;
		BlockState planks = Blocks.SPRUCE_PLANKS.defaultBlockState();
		for (int u = u0; u <= u1; u++) {
			for (int k = 0; k < 4; k++) {
				int v = HALF_WIDTH + 3 + k;
				for (int y = 1; y <= k + 1; y++) {
					BlockState s = planks;
					if (k == 0) {   // frente de la tribuna: franjas tricolor
						int seg = ((u - u0) / 4) % 3;
						s = (seg == 0 ? named("blue_wool") : seg == 1 ? named("white_wool") : named("red_wool")).defaultBlockState();
					}
					f.set(u, v, y, s, TERRAIN);
				}
			}
		}
		// techo sobre postes
		BlockState fence = Blocks.SPRUCE_FENCE.defaultBlockState();
		BlockState roof = Blocks.DARK_OAK_PLANKS.defaultBlockState();
		for (int u = u0; u <= u1; u += 10) {
			for (int y = 1; y <= 6; y++) f.set(u, HALF_WIDTH + 7, y, fence, FULL);
			for (int y = 2; y <= 6; y++) f.set(u, HALF_WIDTH + 3, y, fence, FULL);
		}
		for (int u = u0; u <= u1; u++) {
			for (int v = HALF_WIDTH + 3; v <= HALF_WIDTH + 7; v++) f.set(u, v, 7, roof, TERRAIN);
		}
	}

	private static void decorations(Frame f) {
		// banderas de Chile en las esquinas de la pista
		BlockState flag = ModBlocks.BANDERA_CHILE.defaultBlockState().setValue(FacingDecorBlock.FACING, f.fwd().getOpposite());
		for (int u : new int[] {0, LENGTH}) {
			f.set(u, -HALF_WIDTH - 4, 1, flag, FULL);
			f.set(u, HALF_WIDTH + 3 + 5 + 1, 1, flag, FULL);
		}
		// guirnaldas dieciocheras entre postes a ambos lados de la pista
		BlockState post = Blocks.OAK_FENCE.defaultBlockState();
		BlockState garland = ModBlocks.GUIRNALDA_DIECIOCHERA.defaultBlockState().setValue(FacingDecorBlock.FACING, f.right());
		for (int side : new int[] {-HALF_WIDTH - 3, HALF_WIDTH + 2}) {
			for (int u = 0; u <= LENGTH; u += 8) {
				for (int y = 1; y <= 4; y++) f.set(u, side, y, post, FULL);
				for (int du = 1; du < 8 && u + du < LENGTH; du++) f.set(u + du, side, 4, garland, FULL);
			}
		}
	}
}
