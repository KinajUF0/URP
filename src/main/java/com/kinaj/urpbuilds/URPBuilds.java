package com.kinaj.urpbuilds;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * URPBuilds — мод для билдеров от Kinaj.
 * Введите запрос (например, «особняк») — и постройка возведётся сама.
 */
public class URPBuilds implements ModInitializer {
    public static final String MOD_ID = "urpbuilds";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            registerCommand(dispatcher, "build");
            registerCommand(dispatcher, "urpbuild");
        });
        ServerTickEvents.END_SERVER_TICK.register(BuildManager::tick);
        LOGGER.info("URPBuilds by Kinaj загружен. Команда: /build <постройка>");
    }

    private static void registerCommand(CommandDispatcher<ServerCommandSource> dispatcher, String name) {
        LiteralArgumentBuilder<ServerCommandSource> root = CommandManager.literal(name)
                .requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                .then(CommandManager.literal("list").executes(URPBuilds::executeList))
                .then(CommandManager.literal("cancel").executes(URPBuilds::executeCancel))
                .then(CommandManager.literal("undo").executes(URPBuilds::executeUndo))
                .then(CommandManager.argument("запрос", StringArgumentType.greedyString())
                        .suggests((context, builder) -> {
                            String remaining = builder.getRemaining().toLowerCase();
                            for (StructureType type : StructureType.values()) {
                                if (type.displayName().startsWith(remaining)) {
                                    builder.suggest(type.displayName());
                                }
                            }
                            return builder.buildFuture();
                        })
                        .executes(context -> executeBuild(context, StringArgumentType.getString(context, "запрос"))))
                .executes(URPBuilds::executeList);
        dispatcher.register(root);
    }

    private static int executeBuild(CommandContext<ServerCommandSource> context, String query) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player;
        try {
            player = source.getPlayerOrThrow();
        } catch (Exception e) {
            source.sendError(Text.literal("Команду может выполнять только игрок."));
            return 0;
        }

        StructureType type = StructureType.find(query);
        if (type == null) {
            source.sendError(Text.literal("Не знаю такую постройку: «" + query + "». Доступно: " + availableList()));
            return 0;
        }

        if (BuildManager.hasActiveJob(player.getUuid())) {
            source.sendError(Text.literal("У вас уже идёт строительство. Отмена: /build cancel"));
            return 0;
        }

        ServerWorld world = source.getWorld();
        Direction facing = player.getHorizontalFacing();
        BlockPos origin = player.getBlockPos().offset(facing, 4);
        BlockRotation rotation = switch (facing) {
            case WEST -> BlockRotation.CLOCKWISE_90;
            case NORTH -> BlockRotation.CLOCKWISE_180;
            case EAST -> BlockRotation.COUNTERCLOCKWISE_90;
            default -> BlockRotation.NONE; // SOUTH — базовая ориентация плана
        };

        StructurePlan plan = type.generate();
        List<Placement> placements = plan.bake(origin, rotation);
        BuildManager.start(world, player, type.displayName(), placements);

        source.sendFeedback(() -> Text.literal("[URPBuilds] Строю: " + type.displayName()
                        + " (" + placements.size() + " блоков)...")
                .formatted(Formatting.AQUA), true);
        return placements.size();
    }

    private static int executeList(CommandContext<ServerCommandSource> context) {
        context.getSource().sendFeedback(() -> Text.literal(
                        "[URPBuilds] Доступные постройки: " + availableList()
                                + "\nПример: /build особняк | Отмена: /build cancel | Откат: /build undo")
                .formatted(Formatting.YELLOW), false);
        return StructureType.values().length;
    }

    private static int executeCancel(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player;
        try {
            player = source.getPlayerOrThrow();
        } catch (Exception e) {
            source.sendError(Text.literal("Команду может выполнять только игрок."));
            return 0;
        }
        if (BuildManager.cancel(player.getUuid())) {
            source.sendFeedback(() -> Text.literal("[URPBuilds] Строительство отменено. Откат: /build undo")
                    .formatted(Formatting.YELLOW), false);
            return 1;
        }
        source.sendError(Text.literal("Сейчас ничего не строится."));
        return 0;
    }

    private static int executeUndo(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player;
        try {
            player = source.getPlayerOrThrow();
        } catch (Exception e) {
            source.sendError(Text.literal("Команду может выполнять только игрок."));
            return 0;
        }
        if (BuildManager.undo(source.getWorld(), player)) {
            source.sendFeedback(() -> Text.literal("[URPBuilds] Откатываю последнюю постройку...")
                    .formatted(Formatting.YELLOW), false);
            return 1;
        }
        source.sendError(Text.literal("Нечего откатывать."));
        return 0;
    }

    private static String availableList() {
        return Arrays.stream(StructureType.values())
                .map(StructureType::displayName)
                .collect(Collectors.joining(", "));
    }
}
