package cl.empanadaland.event;

import cl.empanadaland.block.FacingDecorBlock;
import cl.empanadaland.block.ModBlocks;
import cl.empanadaland.item.ModItems;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/**
 * «Búsqueda de regalos» de Navidad: el viejito pascuero esconde regalos (bloques de regalo) alrededor de un
 * punto; quien más abre al romperlos gana. Cada regalo suelta su botín normal (comida y ornamentos).
 */
public final class GiftHunt {
	private static final int MAX_TICKS = 20 * 60 * 10;   // 10 min

	private static boolean active;
	private static String dimension;
	private static final Set<BlockPos> gifts = new HashSet<>();
	private static final Map<String, Integer> score = new LinkedHashMap<>();
	private static long endTick;
	private static int total;

	private GiftHunt() {}

	public static void register() {
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!active || !gifts.remove(pos)) return;
			String name = player.getName().getString();
			score.merge(name, 1, Integer::sum);
			MinecraftServer server = level.getServer();
			if (server != null) {
				broadcast(server, "§6[Regalos] §f" + name + " abrió un regalo §7(" + score.get(name) + ") §f· quedan §e" + gifts.size());
				if (gifts.isEmpty()) finish(server, "¡Se encontraron todos los regalos!");
			}
		});
	}

	public static boolean active() { return active; }

	public static int remaining() { return gifts.size(); }

	/** Esconde {@code count} regalos en un radio alrededor de {@code center}. */
	public static String start(ServerLevel level, BlockPos center, int count, int radius) {
		if (active) return "Ya hay una búsqueda de regalos en curso.";
		gifts.clear();
		score.clear();
		dimension = level.dimension().toString();
		Random rnd = new Random();
		Direction[] dirs = Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new);
		int tries = 0;
		while (gifts.size() < count && tries++ < count * 40) {
			int x = center.getX() + rnd.nextInt(radius * 2 + 1) - radius;
			int z = center.getZ() + rnd.nextInt(radius * 2 + 1) - radius;
			BlockPos spot = surface(level, x, z, center.getY());
			if (spot == null) continue;
			BlockState gift = ModBlocks.REGALO_NAVIDAD.defaultBlockState().setValue(FacingDecorBlock.FACING, dirs[rnd.nextInt(4)]);
			level.setBlock(spot, gift, 3);
			gifts.add(spot.immutable());
		}
		if (gifts.isEmpty()) return "No encontré lugares despejados para esconder regalos.";
		total = gifts.size();
		active = true;
		MinecraftServer server = level.getServer();
		endTick = server.getTickCount() + MAX_TICKS;
		broadcast(server, "§6[Regalos] §f¡El viejito pascuero escondió §e" + total + "§f regalos cerca de §e" + center.getX() + ", " + center.getZ()
				+ "§f! Rómpelos para abrirlos. Usa §e/evento navidad pista§f si te pierdes. Tienen 10 minutos.");
		return null;
	}

	/** Busca de arriba hacia abajo una superficie sólida con aire encima. */
	private static BlockPos surface(ServerLevel level, int x, int z, int aroundY) {
		for (int y = aroundY + 24; y >= aroundY - 24; y--) {
			BlockPos p = new BlockPos(x, y, z);
			if (level.getBlockState(p).isAir() && !level.getBlockState(p.below()).isAir() && level.getBlockState(p.below()).getFluidState().isEmpty()
					&& level.getBlockState(p.above()).isAir()) {
				return p;
			}
		}
		return null;
	}

	public static String hint(ServerPlayer p) {
		if (!active) return "No hay una búsqueda de regalos en curso.";
		double best = Double.MAX_VALUE;
		for (BlockPos g : gifts) best = Math.min(best, Math.sqrt(g.distSqr(p.blockPosition())));
		return "El regalo más cercano está a unos " + (int) (Math.round(best / 5.0) * 5) + " bloques.";
	}

	public static String status() {
		return active ? "Búsqueda activa: quedan " + gifts.size() + " de " + total + " regalos." : "No hay búsqueda en curso.";
	}

	public static void tick(MinecraftServer server) {
		if (active && server.getTickCount() % 20 == 0 && server.getTickCount() >= endTick) finish(server, "Se acabó el tiempo.");
	}

	public static void cancel(MinecraftServer server) {
		if (active) finish(server, "La búsqueda fue cancelada.");
	}

	private static void finish(MinecraftServer server, String reason) {
		active = false;
		StringBuilder sb = new StringBuilder("§6[Regalos] §f" + reason);
		String best = null;
		int bestN = 0;
		for (Map.Entry<String, Integer> e : score.entrySet()) {
			sb.append("\n§7 · §f").append(e.getKey()).append(": §e").append(e.getValue());
			if (e.getValue() > bestN) { best = e.getKey(); bestN = e.getValue(); }
		}
		if (gifts.size() > 0) sb.append("\n§7Quedaron sin abrir: ").append(gifts.size());
		broadcast(server, sb.toString());
		if (best != null) {
			ServerPlayer winner = server.getPlayerList().getPlayerByName(best);
			if (winner != null) {
				give(winner, ModItems.PAVO_NAVIDENO, 2);
				give(winner, ModItems.CHAMPANA, 2);
				give(winner, Items.EMERALD, 4);
				broadcast(server, "§6[Regalos] §f¡" + best + " gana la búsqueda con §e" + bestN + "§f regalos!");
			}
		}
		gifts.clear();
	}

	private static void give(ServerPlayer p, Item item, int count) {
		ItemStack stack = new ItemStack(item, count);
		if (!p.getInventory().add(stack)) net.minecraft.world.Containers.dropItemStack(p.level(), p.getX(), p.getY(), p.getZ(), stack);
	}

	private static void broadcast(MinecraftServer server, String text) {
		server.getPlayerList().broadcastSystemMessage(Component.literal(text), false);
	}
}
