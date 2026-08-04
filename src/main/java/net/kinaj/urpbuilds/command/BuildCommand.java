package net.kinaj.urpbuilds.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.kinaj.urpbuilds.build.BuildRegistry;
import net.kinaj.urpbuilds.build.BuildType;
import net.kinaj.urpbuilds.build.StructureGenerator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.levelgen.Heightmap;

public final class BuildCommand {
	private static final SimpleCommandExceptionType UNKNOWN_BUILD = new SimpleCommandExceptionType(
			Component.translatable("command.urpbuilds.unknown")
	);
	private static final SimpleCommandExceptionType NEED_PLAYER = new SimpleCommandExceptionType(
			Component.translatable("command.urpbuilds.need_player")
	);

	private static final SuggestionProvider<CommandSourceStack> BUILD_SUGGESTIONS = (context, builder) ->
			SharedSuggestionProvider.suggest(BuildRegistry.suggestions(builder.getRemaining()), builder);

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
						.then(Commands.argument("request", StringArgumentType.greedyString())
								.suggests(BUILD_SUGGESTIONS)
								.executes(BuildCommand::executeBuild))
		);
	}

	private static int executeList(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		source.sendSuccess(() -> Component.translatable("command.urpbuilds.list.header"), false);

		for (BuildType type : BuildRegistry.allTypes()) {
			source.sendSuccess(() -> Component.literal(" • ")
					.append(type.getDisplayName())
					.append(Component.literal(" (" + type.getId() + ")")), false);
		}

		return 1;
	}

	private static int executeHelp(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		source.sendSuccess(() -> Component.translatable("command.urpbuilds.help.line1"), false);
		source.sendSuccess(() -> Component.translatable("command.urpbuilds.help.line2"), false);
		source.sendSuccess(() -> Component.translatable("command.urpbuilds.help.line3"), false);
		return 1;
	}

	private static int executeBuild(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		CommandSourceStack source = context.getSource();
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			throw NEED_PLAYER.create();
		}

		String request = StringArgumentType.getString(context, "request");
		BuildType buildType = BuildRegistry.resolve(request).orElseThrow(UNKNOWN_BUILD::create);

		ServerLevel level = player.level();
		Direction facing = player.getDirection();
		BlockPos origin = findBuildOrigin(level, player.blockPosition(), facing, buildType);

		StructureGenerator.generate(level, origin, facing, buildType);

		source.sendSuccess(
				() -> Component.translatable("command.urpbuilds.success", buildType.getDisplayName()),
				true
		);
		return 1;
	}

	private static BlockPos findBuildOrigin(ServerLevel level, BlockPos playerPos, Direction facing, BuildType type) {
		int offset = Math.max(type.getWidth(), type.getDepth()) / 2 + 2;
		BlockPos front = playerPos.relative(facing, offset);
		int groundY = level.getHeight(Heightmap.Types.WORLD_SURFACE, front.getX(), front.getZ());
		return new BlockPos(front.getX(), groundY, front.getZ());
	}
}
