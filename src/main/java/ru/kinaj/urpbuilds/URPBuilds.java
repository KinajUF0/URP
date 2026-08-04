package ru.kinaj.urpbuilds;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Locale;

/**
 * Entry point for URPBuilds. Structures are intentionally deterministic
 * blueprints: a text request selects a supported blueprint, it is not sent to
 * an external AI service.
 */
public final class URPBuilds implements ModInitializer {
    public static final String MOD_ID = "urpbuilds";

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("urpbuild")
                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .then(Commands.argument("request", StringArgumentType.word())
                    .suggests((context, builder) -> suggestRequests(builder))
                    .executes(context -> build(
                        context.getSource(),
                        StringArgumentType.getString(context, "request")
                    )))
                .executes(context -> {
                    context.getSource().sendSuccess(
                        () -> Component.literal("Использование: /urpbuild <особняк|дом|башня>"),
                        false
                    );
                    return 1;
                })
            )
        );
    }

    private static int build(CommandSourceStack source, String request) {
        String blueprint = request.toLowerCase(Locale.ROOT);
        ServerPlayer player;

        try {
            player = source.getPlayerOrException();
        } catch (Exception exception) {
            source.sendFailure(Component.literal("Эта команда доступна только игроку."));
            return 0;
        }

        ServerLevel level = player.level();
        BlockPos origin = player.blockPosition().relative(player.getDirection(), 4).below();
        String displayName;

        switch (blueprint) {
            case "особняк", "mansion" -> {
                placeMansion(level, origin);
                displayName = "особняк";
            }
            case "дом", "house", "cottage" -> {
                placeHouse(level, origin);
                displayName = "дом";
            }
            case "башня", "tower" -> {
                placeTower(level, origin);
                displayName = "башня";
            }
            default -> {
                source.sendFailure(Component.literal(
                    "Неизвестный запрос \"" + request + "\". Доступно: особняк, дом, башня."
                ));
                return 0;
            }
        }

        source.sendSuccess(
            () -> Component.literal("URPBuilds: построен " + displayName + "."),
            true
        );
        return 1;
    }

    private static void placeMansion(ServerLevel level, BlockPos origin) {
        final int width = 15;
        final int depth = 11;

        fill(level, origin, width, 1, depth, Blocks.STONE_BRICKS.defaultBlockState());
        fill(level, origin.offset(1, 1, 1), width - 2, 5, depth - 2, Blocks.AIR.defaultBlockState());

        for (int y = 1; y <= 5; y++) {
            outline(level, origin.offset(0, y, 0), width, depth, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        }

        for (int x = 1; x < width - 1; x += 3) {
            set(level, origin.offset(x, 3, 0), Blocks.GLASS_PANE.defaultBlockState());
            set(level, origin.offset(x, 3, depth - 1), Blocks.GLASS_PANE.defaultBlockState());
        }
        for (int z = 2; z < depth - 2; z += 3) {
            set(level, origin.offset(0, 3, z), Blocks.GLASS_PANE.defaultBlockState());
            set(level, origin.offset(width - 1, 3, z), Blocks.GLASS_PANE.defaultBlockState());
        }

        int doorX = width / 2;
        set(level, origin.offset(doorX, 1, 0), Blocks.AIR.defaultBlockState());
        set(level, origin.offset(doorX, 2, 0), Blocks.AIR.defaultBlockState());
        fill(level, origin.offset(-1, 0, -3), width + 2, 1, depth + 6, Blocks.DARK_OAK_SLAB.defaultBlockState());
        fill(level, origin.offset(0, 6, 0), width, 1, depth, Blocks.DARK_OAK_SLAB.defaultBlockState());
        set(level, origin.offset(2, 1, 2), Blocks.CRAFTING_TABLE.defaultBlockState());
        set(level, origin.offset(width - 3, 1, 2), Blocks.CHEST.defaultBlockState());
    }

    private static void placeHouse(ServerLevel level, BlockPos origin) {
        final int width = 7;
        final int depth = 7;

        fill(level, origin, width, 1, depth, Blocks.COBBLESTONE.defaultBlockState());
        fill(level, origin.offset(1, 1, 1), width - 2, 4, depth - 2, Blocks.AIR.defaultBlockState());
        for (int y = 1; y <= 4; y++) {
            outline(level, origin.offset(0, y, 0), width, depth, Blocks.OAK_PLANKS.defaultBlockState());
        }
        set(level, origin.offset(width / 2, 1, 0), Blocks.AIR.defaultBlockState());
        set(level, origin.offset(width / 2, 2, 0), Blocks.AIR.defaultBlockState());
        set(level, origin.offset(1, 2, 0), Blocks.GLASS_PANE.defaultBlockState());
        set(level, origin.offset(width - 2, 2, 0), Blocks.GLASS_PANE.defaultBlockState());
        fill(level, origin.offset(-1, 5, -1), width + 2, 1, depth + 2, Blocks.OAK_SLAB.defaultBlockState());
        set(level, origin.offset(1, 1, 1), Blocks.CRAFTING_TABLE.defaultBlockState());
    }

    private static void placeTower(ServerLevel level, BlockPos origin) {
        final int size = 7;
        final int height = 12;

        fill(level, origin, size, 1, size, Blocks.STONE_BRICKS.defaultBlockState());
        fill(level, origin.offset(1, 1, 1), size - 2, height, size - 2, Blocks.AIR.defaultBlockState());
        for (int y = 1; y <= height; y++) {
            outline(level, origin.offset(0, y, 0), size, size, Blocks.STONE_BRICKS.defaultBlockState());
        }
        for (int y = 3; y < height; y += 3) {
            set(level, origin.offset(size / 2, y, 0), Blocks.GLASS_PANE.defaultBlockState());
            set(level, origin.offset(size / 2, y, size - 1), Blocks.GLASS_PANE.defaultBlockState());
        }
        set(level, origin.offset(size / 2, 1, 0), Blocks.AIR.defaultBlockState());
        set(level, origin.offset(size / 2, 2, 0), Blocks.AIR.defaultBlockState());
        fill(level, origin.offset(-1, height + 1, -1), size + 2, 1, size + 2, Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState());
    }

    private static void fill(ServerLevel level, BlockPos origin, int width, int height, int depth, BlockState state) {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                for (int z = 0; z < depth; z++) {
                    set(level, origin.offset(x, y, z), state);
                }
            }
        }
    }

    private static void outline(ServerLevel level, BlockPos origin, int width, int depth, BlockState state) {
        for (int x = 0; x < width; x++) {
            set(level, origin.offset(x, 0, 0), state);
            set(level, origin.offset(x, 0, depth - 1), state);
        }
        for (int z = 1; z < depth - 1; z++) {
            set(level, origin.offset(0, 0, z), state);
            set(level, origin.offset(width - 1, 0, z), state);
        }
    }

    private static void set(ServerLevel level, BlockPos position, BlockState state) {
        level.setBlock(position, state, 3);
    }

    private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestRequests(
        SuggestionsBuilder builder
    ) {
        builder.suggest("особняк");
        builder.suggest("дом");
        builder.suggest("башня");
        return builder.buildFuture();
    }
}
