package cl.empanadaland.spawn;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

/** /zonaspawn: administración de las zonas seguras (solo operadores). */
final class SpawnZoneCommands {
	private SpawnZoneCommands() {}

	static void initialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("zonaspawn")
					.requires(src -> src.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER));

			// /zonaspawn crear <nombre> <desde> <hasta>
			root.then(Commands.literal("crear").then(Commands.argument("nombre", StringArgumentType.word())
					.then(Commands.argument("desde", BlockPosArgument.blockPos())
							.then(Commands.argument("hasta", BlockPosArgument.blockPos()).executes(ctx -> {
								CommandSourceStack src = ctx.getSource();
								BlockPos a = BlockPosArgument.getBlockPos(ctx, "desde");
								BlockPos b = BlockPosArgument.getBlockPos(ctx, "hasta");
								return create(src, StringArgumentType.getString(ctx, "nombre"), a, b);
							})))));

			// /zonaspawn aqui <nombre> <radio> : cubo centrado en quien ejecuta (alto: radio hacia arriba y abajo)
			root.then(Commands.literal("aqui").then(Commands.argument("nombre", StringArgumentType.word())
					.then(Commands.argument("radio", IntegerArgumentType.integer(1, 512)).executes(ctx -> {
						CommandSourceStack src = ctx.getSource();
						ServerPlayer p = src.getPlayerOrException();
						int r = IntegerArgumentType.getInteger(ctx, "radio");
						BlockPos c = p.blockPosition();
						return create(src, StringArgumentType.getString(ctx, "nombre"), c.offset(-r, -r, -r), c.offset(r, r, r));
					}))));

			// /zonaspawn eliminar <nombre>
			root.then(Commands.literal("eliminar").then(Commands.argument("nombre", StringArgumentType.word()).executes(ctx -> {
				String name = StringArgumentType.getString(ctx, "nombre");
				if (!SpawnZones.remove(name)) {
					ctx.getSource().sendFailure(Component.literal("No existe la zona '" + name + "'."));
					return 0;
				}
				ctx.getSource().sendSuccess(() -> Component.literal("Zona '" + name + "' eliminada."), true);
				return 1;
			})));

			// /zonaspawn lista
			root.then(Commands.literal("lista").executes(ctx -> {
				if (SpawnZones.zones().isEmpty()) {
					ctx.getSource().sendSuccess(() -> Component.literal("No hay zonas de spawn seguras definidas."), false);
					return 0;
				}
				for (SpawnZone z : SpawnZones.zones()) {
					ctx.getSource().sendSuccess(() -> Component.literal(z.describe()), false);
				}
				return SpawnZones.zones().size();
			}));

			// /zonaspawn opcion <nombre> <aventura|hostiles|danio> <true|false>
			root.then(Commands.literal("opcion").then(Commands.argument("nombre", StringArgumentType.word())
					.then(option("aventura")).then(option("hostiles")).then(option("danio"))));

			dispatcher.register(root);
		});
	}

	private static LiteralArgumentBuilder<CommandSourceStack> option(String flag) {
		return Commands.literal(flag).then(Commands.argument("valor", BoolArgumentType.bool()).executes(ctx -> {
			String name = StringArgumentType.getString(ctx, "nombre");
			SpawnZone z = SpawnZones.find(name);
			if (z == null) {
				ctx.getSource().sendFailure(Component.literal("No existe la zona '" + name + "'."));
				return 0;
			}
			boolean v = BoolArgumentType.getBool(ctx, "valor");
			switch (flag) {
				case "aventura" -> z.aventura = v;
				case "hostiles" -> z.hostiles = v;
				default -> z.danio = v;
			}
			SpawnZones.save();
			ctx.getSource().sendSuccess(() -> Component.literal(z.describe()), true);
			return 1;
		}));
	}

	private static int create(CommandSourceStack src, String name, BlockPos a, BlockPos b) {
		ServerLevel level = src.getLevel();
		SpawnZone zone = new SpawnZone(name, level.dimension().identifier().toString(), a.getX(), a.getY(), a.getZ(), b.getX(), b.getY(), b.getZ());
		SpawnZones.put(zone);
		src.sendSuccess(() -> Component.literal("Zona segura creada: " + zone.describe()), true);
		return 1;
	}
}
