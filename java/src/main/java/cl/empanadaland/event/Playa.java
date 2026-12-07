package cl.empanadaland.event;

import cl.empanadaland.block.FacingDecorBlock;
import cl.empanadaland.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Playa prearmada de verano: franja de arena con quitasoles y toallas, torre de salvavidas, bandera de Chile y
 * una bahía cerrada de agua con boyas de partida, mitad y meta para la carrera de surf.
 *
 * Marco de coordenadas: {@code u} avanza en la dirección en que mira el jugador (a lo largo de la costa) y
 * {@code v} crece hacia la derecha, que es donde queda el mar.
 */
public final class Playa {
	public static final int LENGTH = 60;
	public static final int SEA_START = 4;     // v donde empieza el agua
	public static final int SEA_END = 26;
	public static final int LANE_START = 7;    // carril de la carrera (v)
	public static final int LANE_END = 13;
	public static final int START_LINE = 2;
	public static final int FINISH_LINE = LENGTH - 2;
	public static final int DEPTH = 5;

	private static final int TERRAIN = Block.UPDATE_CLIENTS;
	private static final int FULL = Block.UPDATE_ALL;

	private Playa() {}

	private record Frame(ServerLevel level, BlockPos origin, Direction fwd, Direction right) {
		BlockPos pos(int u, int v, int y) { return origin.relative(fwd, u).relative(right, v).above(y); }

		void set(int u, int v, int y, BlockState s, int flags) { level.setBlock(pos(u, v, y), s, flags); }
	}

	private static BlockState b(String path) {
		return Hipodromo.named(path).defaultBlockState();
	}

	public static void build(ServerLevel level, BlockPos ground, Direction fwd) {
		Frame f = new Frame(level, ground, fwd, fwd.getClockWise());
		terraform(f);
		sea(f);
		buoys(f);
		beach(f);
	}

	private static void terraform(Frame f) {
		BlockState air = b("air"), sand = b("sand");
		for (int u = -4; u <= LENGTH + 4; u++) {
			for (int v = -12; v <= SEA_END + 2; v++) {
				for (int y = 1; y <= 10; y++) f.set(u, v, y, air, TERRAIN);
				for (int y = 0; y >= -DEPTH; y--) f.set(u, v, y, sand, TERRAIN);
			}
		}
	}

	/** Bahía: agua contenida por paredes de arena para que no se escurra. */
	private static void sea(Frame f) {
		BlockState water = b("water");
		for (int u = 0; u <= LENGTH; u++) {
			for (int v = SEA_START; v <= SEA_END; v++) {
				for (int y = 0; y >= -(DEPTH - 1); y--) f.set(u, v, y, water, TERRAIN);
			}
		}
	}

	/** Boyas: partida (blanco/naranja), mitad (rojo con asta) y meta (damero). */
	private static void buoys(Frame f) {
		for (int v = LANE_START; v <= LANE_END; v++) {
			f.set(START_LINE, v, 0, b((v & 1) == 0 ? "white_wool" : "orange_wool"), TERRAIN);
			f.set(FINISH_LINE, v, 0, b((v & 1) == 0 ? "white_wool" : "black_wool"), TERRAIN);
		}
		for (int u : new int[] {START_LINE, FINISH_LINE, LENGTH / 2}) {
			for (int v : new int[] {LANE_START - 1, LANE_END + 1}) {
				f.set(u, v, 0, b("red_wool"), TERRAIN);
				for (int y = 1; y <= 3; y++) f.set(u, v, y, b("oak_fence"), FULL);
				f.set(u, v, 4, b("red_wool"), TERRAIN);
			}
		}
	}

	private static void beach(Frame f) {
		// quitasoles con toallas de colores
		String[] towels = {"red_carpet", "blue_carpet", "yellow_carpet", "white_carpet", "orange_carpet", "lime_carpet"};
		Direction[] dirs = Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new);
		int n = 0;
		for (int u = 4; u <= LENGTH - 4; u += 6) {
			int v = -9 + (n % 3) * 4;
			BlockState umbrella = ModBlocks.QUITASOL.defaultBlockState().setValue(FacingDecorBlock.FACING, dirs[n % 4]);
			f.set(u, v, 1, umbrella, FULL);
			f.set(u + 1, v + 1, 1, b(towels[n % towels.length]), FULL);
			f.set(u - 1, v + 1, 1, b(towels[(n + 3) % towels.length]), FULL);
			n++;
		}
		// torre de salvavidas
		int tu = LENGTH / 2 + 8, tv = -6;
		for (int du : new int[] {0, 3}) {
			for (int dv : new int[] {0, 3}) for (int y = 1; y <= 4; y++) f.set(tu + du, tv + dv, y, b("oak_log"), FULL);
		}
		for (int du = 0; du <= 3; du++) {
			for (int dv = 0; dv <= 3; dv++) {
				f.set(tu + du, tv + dv, 5, b("oak_planks"), FULL);
				f.set(tu + du, tv + dv, 8, b("spruce_slab"), FULL);
			}
		}
		for (int du : new int[] {0, 3}) for (int dv : new int[] {0, 3}) for (int y = 6; y <= 7; y++) f.set(tu + du, tv + dv, y, b("oak_fence"), FULL);
		BlockState flag = ModBlocks.BANDERA_CHILE.defaultBlockState().setValue(FacingDecorBlock.FACING, f.right().getOpposite());
		f.set(tu + 1, tv + 1, 6, flag, FULL);
		// banderas de Chile en los extremos de la playa
		for (int u : new int[] {0, LENGTH}) f.set(u, 0, 1, flag, FULL);
	}
}
