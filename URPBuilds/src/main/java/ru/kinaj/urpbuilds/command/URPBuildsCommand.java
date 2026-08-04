package ru.kinaj.urpbuilds.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.LiteralCommandNode;

import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import ru.kinaj.urpbuilds.BuildService;
import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.palette.Palettes;
import ru.kinaj.urpbuilds.query.BuildKind;
import ru.kinaj.urpbuilds.query.BuildQuery;
import ru.kinaj.urpbuilds.query.QueryParser;
import ru.kinaj.urpbuilds.query.SizeClass;
import ru.kinaj.urpbuilds.world.BuildSnapshot;
import ru.kinaj.urpbuilds.world.UndoHistory;

/** The {@code /urpbuild} command: build from a phrase, preview it, undo it, or list what is available. */
public final class URPBuildsCommand {
	private static final String QUERY = "query";
	private static final Random SEED_SOURCE = new Random();

	private static final SuggestionProvider<ServerCommandSource> QUERY_SUGGESTIONS = (context, builder) -> {
		List<String> suggestions = new ArrayList<>();

		for (BuildKind kind : BuildKind.values()) {
			suggestions.add(kind.displayName());
		}

		suggestions.add("большой особняк из тёмного дуба");
		suggestions.add("особняк в 4 этажа");
		suggestions.add("каменная башня");
		suggestions.add("огромный замок");
		suggestions.add("дом из ели");
		suggestions.add("мост длиной 40");

		return CommandSource.suggestMatching(suggestions, builder);
	};

	private URPBuildsCommand() {
	}

	public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
		LiteralArgumentBuilder<ServerCommandSource> root = CommandManager.literal("urpbuild")
				.requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
				.executes(context -> help(context.getSource()))
				.then(CommandManager.literal("help").executes(context -> help(context.getSource())))
				.then(CommandManager.literal("list").executes(context -> list(context.getSource())))
				.then(CommandManager.literal("palettes").executes(context -> palettes(context.getSource())))
				.then(CommandManager.literal("undo")
						.executes(context -> undo(context.getSource(), 1))
						.then(CommandManager.argument("count", IntegerArgumentType.integer(1, 8))
								.executes(context -> undo(context.getSource(), IntegerArgumentType.getInteger(context, "count")))))
				.then(CommandManager.literal("preview")
						.then(CommandManager.argument(QUERY, StringArgumentType.greedyString())
								.suggests(QUERY_SUGGESTIONS)
								.executes(context -> build(context, false))))
				.then(CommandManager.argument(QUERY, StringArgumentType.greedyString())
						.suggests(QUERY_SUGGESTIONS)
						.executes(context -> build(context, true)));

		LiteralCommandNode<ServerCommandSource> node = dispatcher.register(root);
		dispatcher.register(CommandManager.literal("urpb").requires(node.getRequirement()).redirect(node));
	}

	private static int build(CommandContext<ServerCommandSource> context, boolean apply) {
		ServerCommandSource source = context.getSource();
		String input = StringArgumentType.getString(context, QUERY);
		QueryParser.Result parsed = QueryParser.parse(input, SEED_SOURCE);

		if (!parsed.ok()) {
			source.sendError(Text.literal(parsed.error()).formatted(Formatting.RED));
			return 0;
		}

		BuildQuery query = parsed.query();
		BuildService.Result result = BuildService.run(source, query, apply);

		if (!parsed.unknownWords().isEmpty()) {
			source.sendFeedback(() -> Text.literal("Не понял и пропустил: " + String.join(", ", parsed.unknownWords()))
					.formatted(Formatting.GRAY), false);
		}

		String head = apply ? "Построено: " : "Предпросмотр: ";
		Formatting colour = apply ? Formatting.GREEN : Formatting.AQUA;

		source.sendFeedback(() -> Text.literal(head).formatted(colour)
				.append(Text.literal(query.describe()).formatted(Formatting.WHITE)), true);

		source.sendFeedback(() -> Text.literal(String.format(
						"Размер %d×%d×%d, блоков: %d, точка: %d %d %d, сид: %d",
						result.dimensions().width(), result.dimensions().depth(), result.dimensions().height(),
						apply ? result.changed() : result.blocks(),
						result.origin().getX(), result.origin().getY(), result.origin().getZ(),
						query.seed()))
				.formatted(Formatting.GRAY), false);

		if (result.truncated()) {
			source.sendFeedback(() -> Text.literal("Постройка слишком большая и была обрезана по лимиту блоков. Попробуй размер поменьше.")
					.formatted(Formatting.YELLOW), false);
		}

		if (apply) {
			source.sendFeedback(() -> Text.literal("Не нравится? /urpbuild undo").formatted(Formatting.DARK_GRAY), false);
		}

		return result.blocks();
	}

	private static int undo(ServerCommandSource source, int count) {
		ServerWorld world = source.getWorld();
		int undone = 0;
		int restored = 0;

		for (int i = 0; i < count; i++) {
			BuildSnapshot snapshot = UndoHistory.pop(BuildService.builderId(source));

			if (snapshot == null) {
				break;
			}

			if (!snapshot.dimension().equals(world.getRegistryKey())) {
				source.sendError(Text.literal("Последняя постройка была в другом мире, отмена там: " + snapshot.dimension().getValue())
						.formatted(Formatting.RED));
				UndoHistory.push(BuildService.builderId(source), snapshot);
				break;
			}

			restored += snapshot.restore(world);
			undone++;
		}

		if (undone == 0) {
			source.sendError(Text.literal("Отменять нечего.").formatted(Formatting.RED));
			return 0;
		}

		int total = restored;
		int builds = undone;
		source.sendFeedback(() -> Text.literal("Отменено построек: " + builds + " (" + total + " блоков возвращено)")
				.formatted(Formatting.GREEN), true);
		return undone;
	}

	private static int list(ServerCommandSource source) {
		source.sendFeedback(() -> Text.literal("Что умеет URPBuilds:").formatted(Formatting.GOLD), false);

		for (BuildKind kind : BuildKind.values()) {
			source.sendFeedback(() -> Text.literal(" • ").formatted(Formatting.DARK_GRAY)
					.append(Text.literal(kind.displayName()).formatted(Formatting.WHITE))
					.append(Text.literal(" — " + kind.description()).formatted(Formatting.GRAY)), false);
		}

		source.sendFeedback(() -> Text.literal("Размеры: " + sizes()).formatted(Formatting.GRAY), false);
		return BuildKind.values().length;
	}

	private static int palettes(ServerCommandSource source) {
		source.sendFeedback(() -> Text.literal("Материалы:").formatted(Formatting.GOLD), false);

		for (Palette palette : Palettes.all()) {
			source.sendFeedback(() -> Text.literal(" • ").formatted(Formatting.DARK_GRAY)
					.append(Text.literal(palette.displayName()).formatted(Formatting.WHITE))
					.append(Text.literal(" (" + palette.id() + ")").formatted(Formatting.DARK_GRAY)), false);
		}

		source.sendFeedback(() -> Text.literal("Пример: /urpbuild особняк из кварца").formatted(Formatting.GRAY), false);
		return Palettes.all().size();
	}

	private static int help(ServerCommandSource source) {
		source.sendFeedback(() -> Text.literal("URPBuilds").formatted(Formatting.GOLD, Formatting.BOLD)
				.append(Text.literal(" — опиши постройку словами, и она появится перед тобой.").formatted(Formatting.WHITE)), false);
		line(source, "/urpbuild <запрос>", "построить, например: /urpbuild большой особняк из тёмного дуба");
		line(source, "/urpbuild preview <запрос>", "посчитать размер и блоки, ничего не меняя");
		line(source, "/urpbuild undo [сколько]", "отменить последние постройки");
		line(source, "/urpbuild list", "список построек");
		line(source, "/urpbuild palettes", "список материалов");
		source.sendFeedback(() -> Text.literal("В запросе можно указать размер, материал, этажи и длину: ")
				.formatted(Formatting.GRAY)
				.append(Text.literal("«огромный замок из сланца», «дом в 3 этажа», «мост длиной 48»").formatted(Formatting.WHITE)), false);
		return 1;
	}

	private static void line(ServerCommandSource source, String command, String description) {
		source.sendFeedback(() -> Text.literal(command).formatted(Formatting.YELLOW)
				.append(Text.literal(" — " + description).formatted(Formatting.GRAY)), false);
	}

	private static String sizes() {
		List<String> names = new ArrayList<>();

		for (SizeClass size : SizeClass.values()) {
			names.add(size.displayName());
		}

		return String.join(", ", names);
	}
}
