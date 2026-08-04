package ru.kinaj.urpbuilds;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.kinaj.urpbuilds.build.BuildManager;
import ru.kinaj.urpbuilds.build.BuildPlan;
import ru.kinaj.urpbuilds.build.BuildingTemplates;
import ru.kinaj.urpbuilds.build.BuildingType;

public final class URPBuilds implements ModInitializer {
    public static final String MOD_ID = "urpbuilds";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("urpbuild")
                        .executes(context -> showHelp(context.getSource()))
                        .then(Commands.literal("cancel")
                                .executes(context -> cancel(context.getSource())))
                        .then(Commands.argument("request", StringArgumentType.greedyString())
                                .suggests((context, builder) -> {
                                    builder.suggest("особняк");
                                    builder.suggest("уютный дом");
                                    builder.suggest("средневековый замок");
                                    builder.suggest("каменная башня");
                                    return builder.buildFuture();
                                })
                                .executes(context -> build(
                                        context.getSource(),
                                        StringArgumentType.getString(context, "request"))))));

        ServerTickEvents.END_SERVER_TICK.register(BuildManager::tick);
        LOGGER.info("URPBuilds by Kinaj initialized");
    }

    private static int showHelp(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal(
                "§6URPBuilds§f: /urpbuild <описание>. Например: /urpbuild большой особняк"), false);
        source.sendSuccess(() -> Component.literal(
                "Доступны: особняк, дом, замок и башня. Отмена: /urpbuild cancel"), false);
        return 1;
    }

    private static int cancel(CommandSourceStack source) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception exception) {
            source.sendFailure(Component.literal("Эту команду может выполнить только игрок."));
            return 0;
        }

        if (BuildManager.cancel(player.getUUID())) {
            source.sendSuccess(() -> Component.literal("§eURPBuilds: строительство отменено."), false);
            return 1;
        }
        source.sendFailure(Component.literal("URPBuilds: у вас нет активной постройки."));
        return 0;
    }

    private static int build(CommandSourceStack source, String prompt) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (Exception exception) {
            source.sendFailure(Component.literal("Эту команду может выполнить только игрок."));
            return 0;
        }

        BuildingType type = BuildingType.fromPrompt(prompt);
        if (type == null) {
            source.sendFailure(Component.literal(
                    "Не удалось понять запрос. Укажите: особняк, дом, замок или башня."));
            return 0;
        }

        ServerLevel level = player.serverLevel();
        BlockPos target = player.blockPosition().relative(player.getDirection(), 12);
        BlockPos center = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, target);
        BuildPlan plan = BuildingTemplates.create(type, center);

        if (!BuildManager.start(player, level, type, plan)) {
            source.sendFailure(Component.literal(
                    "Сначала дождитесь завершения текущей постройки или введите /urpbuild cancel."));
            return 0;
        }

        source.sendSuccess(() -> Component.literal("§aURPBuilds: начинаю строить "
                + type.russianName() + " перед вами (" + plan.size() + " блоков)."), false);
        source.sendSuccess(() -> Component.literal(
                "§7Внимание: выбранная область будет очищена. Для отмены: /urpbuild cancel"), false);
        return 1;
    }
}
