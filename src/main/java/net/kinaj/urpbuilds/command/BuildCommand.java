package net.kinaj.urpbuilds.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.kinaj.urpbuilds.build.BuildBlueprint;
import net.kinaj.urpbuilds.build.BuildService;
import net.kinaj.urpbuilds.build.SmartBuildResolver;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

public final class BuildCommand {
	private static final SimpleCommandExceptionType NEED_PLAYER = new SimpleCommandExceptionType(
			Component.translatable("command.urpbuilds.need_player")
	);
	private static final SimpleCommandExceptionType EMPTY_REQUEST = new SimpleCommandExceptionType(
			Component.translatable("command.urpbuilds.empty_request")
	);

	private static final SuggestionProvider<CommandSourceStack> BUILD_SUGGESTIONS = (context, builder) ->
			SharedSuggestionProvider.suggest(SmartBuildResolver.suggestions(builder.getRemaining()), builder);

	private BuildCommand() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> register(dispatcher));
	}

	private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(
				Commands.literal("urpbuild")
						.requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
						.then(Commands.literal("list")
								.executes(BuildCommand::executeList))
						.then(Commands.literal("help")
								.executes(BuildCommand::executeHelp))
						.then(Commands.literal("examples")
								.executes(BuildCommand::executeExamples))
						.then(Commands.argument("request", StringArgumentType.greedyString())
								.suggests(BUILD_SUGGESTIONS)
								.executes(BuildCommand::executeBuild))
		);
	}

	private static int executeList(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		source.sendSuccess(() -> Component.translatable("command.urpbuilds.list.header"), false);
		source.sendSuccess(() -> Component.translatable("command.urpbuilds.list.any"), false);
		return 1;
	}

	private static int executeExamples(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		source.sendSuccess(() -> Component.translatable("command.urpbuilds.examples.header"), false);
		for (String example : SmartBuildResolver.examples().stream().distinct().limit(30).toList()) {
			source.sendSuccess(() -> Component.literal(" • " + example), false);
		}
		return 1;
	}

	private static int executeHelp(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		source.sendSuccess(() -> Component.translatable("command.urpbuilds.help.line1"), false);
		source.sendSuccess(() -> Component.translatable("command.urpbuilds.help.line2"), false);
		source.sendSuccess(() -> Component.translatable("command.urpbuilds.help.line3"), false);
		source.sendSuccess(() -> Component.translatable("command.urpbuilds.help.line4"), false);
		return 1;
	}

	private static int executeBuild(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		CommandSourceStack source = context.getSource();
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			throw NEED_PLAYER.create();
		}

		String request = StringArgumentType.getString(context, "request").trim();
		if (request.isEmpty()) {
			throw EMPTY_REQUEST.create();
		}

		BuildBlueprint blueprint = SmartBuildResolver.resolve(request);
		BuildService.buildForPlayer(player, request);

		source.sendSuccess(
				() -> Component.translatable("command.urpbuilds.success", blueprint.displayName()),
				true
		);
		return 1;
	}
}
