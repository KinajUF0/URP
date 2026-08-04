package com.kinaj.urpbuilds.command;

import com.kinaj.urpbuilds.build.BuildJob;
import com.kinaj.urpbuilds.build.BuildScheduler;
import com.kinaj.urpbuilds.build.StructurePlan;
import com.kinaj.urpbuilds.catalog.BuildCatalog;
import com.kinaj.urpbuilds.catalog.BuildType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Optional;

public final class BuildCommand {
	private static final SuggestionProvider<CommandSourceStack> SUGGEST_BUILDS = (context, builder) -> {
		String remaining = builder.getRemainingLowerCase();
		return SharedSuggestionProvider.suggest(
				BuildCatalog.all().stream()
						.flatMap(type -> type.aliases().stream())
						.filter(alias -> alias.toLowerCase().startsWith(remaining) || remaining.isEmpty())
						.distinct()
						.sorted(),
				builder
		);
	};

	private BuildCommand() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			var root = Commands.literal("urpbuild")
					.requires(BuildCommand::canUse)
					.then(Commands.literal("list").executes(BuildCommand::list))
					.then(Commands.literal("help").executes(BuildCommand::help))
					.then(Commands.argument("query", StringArgumentType.greedyString())
							.suggests(SUGGEST_BUILDS)
							.executes(BuildCommand::build));

			var node = dispatcher.register(root);
			dispatcher.register(Commands.literal("urpbuilds").requires(BuildCommand::canUse).redirect(node));
			dispatcher.register(Commands.literal("построить").requires(BuildCommand::canUse).redirect(node));
		});
	}

	private static boolean canUse(CommandSourceStack source) {
		if (source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
			return true;
		}
		ServerPlayer player = source.getPlayer();
		if (player == null) {
			return false;
		}
		GameType mode = player.gameMode();
		return mode == GameType.CREATIVE || mode == GameType.SPECTATOR;
	}

	private static int help(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		source.sendSuccess(() -> Component.literal("§6[URPBuilds] §fКоманды:"), false);
		source.sendSuccess(() -> Component.literal("§e/urpbuild <запрос> §7— построить (особняк, дом, башня...)"), false);
		source.sendSuccess(() -> Component.literal("§e/urpbuild list §7— список шаблонов"), false);
		source.sendSuccess(() -> Component.literal("§7Также: §e/urpbuilds§7, §e/построить"), false);
		source.sendSuccess(() -> Component.literal("§7Клавиша по умолчанию §eB §7открывает окно запроса."), false);
		return 1;
	}

	private static int list(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		source.sendSuccess(() -> Component.literal("§6[URPBuilds] §fДоступные постройки:"), false);
		for (BuildType type : BuildCatalog.all()) {
			String aliases = String.join(", ", type.aliases().stream().limit(4).toList());
			source.sendSuccess(() -> Component.literal("§a• " + type.displayName() + " §7(" + aliases + ")"), false);
		}
		return BuildCatalog.size();
	}

	private static int build(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		ServerPlayer player = context.getSource().getPlayerOrException();
		String query = StringArgumentType.getString(context, "query");

		if (BuildScheduler.hasActiveJob(player.getUUID())) {
			context.getSource().sendFailure(Component.literal("§c[URPBuilds] Подожди, текущая постройка ещё идёт."));
			return 0;
		}

		Optional<BuildType> resolved = BuildCatalog.resolve(query);
		if (resolved.isEmpty()) {
			context.getSource().sendFailure(Component.literal(
					"§c[URPBuilds] Не понял запрос «" + query + "». Попробуй /urpbuild list"
			));
			return 0;
		}

		BuildType type = resolved.get();
		ServerLevel level = player.level();
		Direction facing = player.getDirection();
		BlockPos origin = findOrigin(player);

		StructurePlan plan = type.builder().build(origin, facing);
		BuildJob job = new BuildJob(player.getUUID(), type.displayName(), level, plan.toPlacements());
		BuildScheduler.enqueue(job);

		context.getSource().sendSuccess(() -> Component.literal(
				"§a[URPBuilds] Строю: §f" + type.displayName()
						+ " §7(" + plan.size() + " блоков, лицом " + facing.getName() + ")"
		), true);
		return 1;
	}

	private static BlockPos findOrigin(ServerPlayer player) {
		HitResult hit = player.pick(64.0, 0.0F, false);
		if (hit.getType() == HitResult.Type.BLOCK) {
			BlockHitResult blockHit = (BlockHitResult) hit;
			BlockPos pos = blockHit.getBlockPos().relative(blockHit.getDirection());
			// Align so structure sits on top of looked-at surface
			return pos;
		}
		return player.blockPosition();
	}
}
