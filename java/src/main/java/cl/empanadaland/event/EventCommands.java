package cl.empanadaland.event;

import cl.empanadaland.Empanadaland;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;

/**
 * /evento construir hipodromo        (admin) construye el hipódromo donde estás, hacia donde miras
 * /evento construir playa        (admin) playa con bahía, quitasoles y boyas (mar a tu derecha)
 * /evento surf abrir|iniciar|cancelar (admin) · inscribirse|salir|estado (todos)
 * /evento construir plaza_navidena  (admin) plaza con gran árbol, regalos y estufas
 * /evento navidad regalos <n> [radio]  (admin) búsqueda de regalos; pista|estado (todos); cancelar (admin)
 * /evento carrera abrir|iniciar|cancelar   (admin)
 * /evento carrera inscribirse|salir|estado (todos)
 */
public final class EventCommands {
	private static final Predicate<CommandSourceStack> ADMIN =
			PermissionPredicates.require(Empanadaland.id("evento/admin"), PermissionLevel.GAMEMASTERS);

	private EventCommands() {}

	public static void register() {
		RaceManager.load();
		SurfRace.load();
		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> registerAll(dispatcher));
	}

	private static void registerAll(CommandDispatcher<CommandSourceStack> d) {
		d.register(Commands.literal("evento")
				.then(Commands.literal("construir").requires(ADMIN)
						.then(Commands.literal("hipodromo").executes(EventCommands::buildTrack))
						.then(Commands.literal("plaza_navidena").executes(EventCommands::buildPlaza))
						.then(Commands.literal("playa").executes(EventCommands::buildBeach)))
				.then(Commands.literal("surf")
						.then(Commands.literal("abrir").requires(ADMIN).executes(c -> result(c, SurfRace.open(c.getSource().getServer()), "Inscripciones abiertas.")))
						.then(Commands.literal("iniciar").requires(ADMIN).executes(c -> result(c, SurfRace.start(c.getSource().getServer()), "Cuenta regresiva iniciada.")))
						.then(Commands.literal("cancelar").requires(ADMIN).executes(c -> {
							SurfRace.cancel(c.getSource().getServer());
							return 1;
						}))
						.then(Commands.literal("inscribirse").executes(c -> {
							ServerPlayer p = c.getSource().getPlayerOrException();
							return result(c, SurfRace.join(p), "¡Inscrito! Ponte en la partida con la tabla de surf en la mano.");
						}))
						.then(Commands.literal("salir").executes(c -> {
							ServerPlayer p = c.getSource().getPlayerOrException();
							return result(c, SurfRace.leave(p), "Saliste de la carrera.");
						}))
						.then(Commands.literal("estado").executes(c -> {
							String msg = "Surf: " + SurfRace.state() + " · inscritos: " + SurfRace.racerCount()
									+ (SurfRace.track() == null ? " · sin playa construida" : "");
							c.getSource().sendSuccess(() -> Component.literal(msg), false);
							return 1;
						})))
				.then(Commands.literal("navidad")
						.then(Commands.literal("regalos").requires(ADMIN)
								.then(Commands.argument("cantidad", IntegerArgumentType.integer(1, 100))
										.executes(c -> hunt(c, IntegerArgumentType.getInteger(c, "cantidad"), 40))
										.then(Commands.argument("radio", IntegerArgumentType.integer(10, 150))
												.executes(c -> hunt(c, IntegerArgumentType.getInteger(c, "cantidad"), IntegerArgumentType.getInteger(c, "radio"))))))
						.then(Commands.literal("pista").executes(c -> {
							String msg = GiftHunt.hint(c.getSource().getPlayerOrException());
							c.getSource().sendSuccess(() -> Component.literal(msg), false);
							return 1;
						}))
						.then(Commands.literal("estado").executes(c -> {
							c.getSource().sendSuccess(() -> Component.literal(GiftHunt.status()), false);
							return 1;
						}))
						.then(Commands.literal("cancelar").requires(ADMIN).executes(c -> {
							GiftHunt.cancel(c.getSource().getServer());
							return 1;
						})))
				.then(Commands.literal("carrera")
						.then(Commands.literal("abrir").requires(ADMIN).executes(c -> result(c, RaceManager.open(c.getSource().getServer()), "Inscripciones abiertas.")))
						.then(Commands.literal("iniciar").requires(ADMIN).executes(c -> result(c, RaceManager.start(c.getSource().getServer()), "Cuenta regresiva iniciada.")))
						.then(Commands.literal("cancelar").requires(ADMIN).executes(c -> {
							RaceManager.cancel(c.getSource().getServer());
							return 1;
						}))
						.then(Commands.literal("inscribirse").executes(c -> {
							ServerPlayer p = c.getSource().getPlayerOrException();
							return result(c, RaceManager.join(p), "¡Inscrito! Ponte en la línea de partida montado en tu caballo.");
						}))
						.then(Commands.literal("salir").executes(c -> {
							ServerPlayer p = c.getSource().getPlayerOrException();
							return result(c, RaceManager.leave(p), "Saliste de la carrera.");
						}))
						.then(Commands.literal("estado").executes(c -> {
							String msg = "Carrera: " + RaceManager.state() + " · inscritos: " + RaceManager.racerCount()
									+ (RaceManager.track() == null ? " · sin hipódromo construido" : "");
							c.getSource().sendSuccess(() -> Component.literal(msg), false);
							return 1;
						}))));
	}

	/** Si {@code error} es null responde con éxito; si no, con el mensaje de error. */
	private static int result(CommandContext<CommandSourceStack> c, String error, String ok) {
		if (error != null) {
			c.getSource().sendFailure(Component.literal(error));
			return 0;
		}
		c.getSource().sendSuccess(() -> Component.literal(ok), false);
		return 1;
	}

	private static int hunt(CommandContext<CommandSourceStack> c, int count, int radius) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer p = c.getSource().getPlayerOrException();
		return result(c, GiftHunt.start(c.getSource().getLevel(), p.blockPosition(), count, radius), "Regalos escondidos.");
	}

	private static int buildBeach(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		CommandSourceStack src = c.getSource();
		ServerPlayer p = src.getPlayerOrException();
		BlockPos ground = p.blockPosition().below();
		var dir = p.getDirection();
		Playa.build(src.getLevel(), ground, dir);
		SurfRace.setTrack(new SurfRace.Track(src.getLevel().dimension().toString(), ground, dir));
		src.sendSuccess(() -> Component.literal("Playa construida: la costa sigue hacia " + dir.getName()
				+ " y el mar queda a tu derecha. Abre inscripciones con /evento surf abrir."), true);
		return 1;
	}

	private static int buildPlaza(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		CommandSourceStack src = c.getSource();
		ServerPlayer p = src.getPlayerOrException();
		PlazaNavidena.build(src.getLevel(), p.blockPosition().below());
		src.sendSuccess(() -> Component.literal("Plaza navideña construida (radio " + PlazaNavidena.RADIUS + ") centrada en tu posición."), true);
		return 1;
	}

	private static int buildTrack(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		CommandSourceStack src = c.getSource();
		ServerPlayer p = src.getPlayerOrException();
		BlockPos ground = p.blockPosition().below();
		var dir = p.getDirection();
		Hipodromo.build(src.getLevel(), ground, dir);
		RaceManager.setTrack(new RaceManager.Track(src.getLevel().dimension().toString(), ground, dir));
		src.sendSuccess(() -> Component.literal("Hipódromo construido: la pista parte aquí y sigue hacia " + dir.getName()
				+ ". Abre inscripciones con /evento carrera abrir."), true);
		return 1;
	}
}
