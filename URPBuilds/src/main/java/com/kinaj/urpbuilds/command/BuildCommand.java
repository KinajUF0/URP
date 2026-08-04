package com.kinaj.urpbuilds.command;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.BuildJob;
import com.kinaj.urpbuilds.build.BuildManager;
import com.kinaj.urpbuilds.build.Material;
import com.kinaj.urpbuilds.build.Palette;
import com.kinaj.urpbuilds.build.Placement;
import com.kinaj.urpbuilds.build.RequestParser;
import com.kinaj.urpbuilds.build.StructureType;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/** Registers and handles the {@code /urpbuild} command. */
public final class BuildCommand {

	private BuildCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("urpbuild")
				.requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
				.then(Commands.literal("list").executes(BuildCommand::executeList))
				.then(Commands.literal("cancel").executes(BuildCommand::executeCancel))
				.then(Commands.argument("запрос", StringArgumentType.greedyString())
						.executes(BuildCommand::executeBuild))
				.executes(context -> {
					context.getSource().sendFailure(Component.literal("Использование: /urpbuild <запрос>, например /urpbuild особняк"));
					return 0;
				}));
	}

	private static int executeList(CommandContext<CommandSourceStack> context) {
		String list = java.util.Arrays.stream(StructureType.values())
				.map(StructureType::displayName)
				.collect(Collectors.joining(", "));
		context.getSource().sendSuccess(() -> Component.literal("URPBuilds умеет строить: " + list +
				". Можно уточнить материал (камень/дерево/кирпич/песчаник/лёд) и размер (маленький/большой).")
				.withStyle(ChatFormatting.GOLD), false);
		return 1;
	}

	private static int executeCancel(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		ServerPlayer player = context.getSource().getPlayerOrException();
		boolean cancelled = BuildManager.INSTANCE.cancel(player.getUUID());
		if (cancelled) {
			context.getSource().sendSuccess(() -> Component.literal("Постройка отменена.").withStyle(ChatFormatting.YELLOW), false);
		} else {
			context.getSource().sendFailure(Component.literal("У тебя нет активной постройки."));
		}
		return 1;
	}

	private static int executeBuild(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		CommandSourceStack source = context.getSource();
		ServerPlayer player = source.getPlayerOrException();
		String rawQuery = StringArgumentType.getString(context, "запрос");

		RequestParser.ParsedRequest parsed = RequestParser.parse(rawQuery);
		if (parsed == null) {
			source.sendFailure(Component.literal("Не понял, что строить. Попробуй, например: особняк, дом, замок, башня, маяк, сарай, ферма, пирамида, фонтан, мост.")
					.withStyle(ChatFormatting.RED));
			return 0;
		}

		if (BuildManager.INSTANCE.hasActiveJob(player.getUUID())) {
			source.sendFailure(Component.literal("У тебя уже идёт постройка. Подожди её завершения или используй /urpbuild cancel.")
					.withStyle(ChatFormatting.RED));
			return 0;
		}

		ServerLevel level = source.getLevel();
		Direction facing = player.getDirection();
		net.minecraft.core.BlockPos origin = player.blockPosition().relative(facing, 2);

		Palette palette = Palette.forMaterial(parsed.material());
		BuildContext ctx = new BuildContext(origin, facing, parsed.size(), palette, parsed.material(), new Random(), level);

		List<Placement> placements = parsed.type().generator().generate(ctx);
		String label = parsed.type().displayName() + " (" + parsed.material().displayName() + ", " + sizeLabel(parsed.size()) + ")";
		BuildJob job = new BuildJob(level, player, label, placements);
		BuildManager.INSTANCE.submit(job);

		source.sendSuccess(() -> Component.literal("URPBuilds: начинаю строить \"" + label + "\" — " + placements.size() + " блоков.")
				.withStyle(ChatFormatting.AQUA), false);
		return 1;
	}

	private static String sizeLabel(com.kinaj.urpbuilds.build.BuildSize size) {
		return switch (size) {
			case SMALL -> "маленький";
			case MEDIUM -> "средний";
			case LARGE -> "большой";
		};
	}
}
