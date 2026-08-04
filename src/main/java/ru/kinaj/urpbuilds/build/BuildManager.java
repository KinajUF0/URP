package ru.kinaj.urpbuilds.build;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class BuildManager {
    private static final int BLOCKS_PER_TICK = 400;
    private static final int UPDATE_FLAGS = 3;
    private static final Map<UUID, BuildJob> JOBS = new HashMap<>();

    private BuildManager() {
    }

    public static boolean start(ServerPlayer player, ServerLevel level, BuildingType type, BuildPlan plan) {
        UUID playerId = player.getUUID();
        if (JOBS.containsKey(playerId)) {
            return false;
        }

        JOBS.put(playerId, new BuildJob(playerId, level, type, plan.placements()));
        return true;
    }

    public static boolean cancel(UUID playerId) {
        return JOBS.remove(playerId) != null;
    }

    public static void tick(MinecraftServer server) {
        if (JOBS.isEmpty()) {
            return;
        }

        for (BuildJob job : List.copyOf(JOBS.values())) {
            int placed = 0;
            while (placed < BLOCKS_PER_TICK && !job.remaining.isEmpty()) {
                BuildPlan.Placement placement = job.remaining.removeFirst();
                job.level.setBlock(placement.pos(), placement.state(), UPDATE_FLAGS);
                placed++;
            }

            if (job.remaining.isEmpty()) {
                JOBS.remove(job.playerId);
                ServerPlayer player = server.getPlayerList().getPlayer(job.playerId);
                if (player != null) {
                    player.sendSystemMessage(Component.literal(
                            "§aURPBuilds: " + job.type.russianName() + " готов!"));
                }
            }
        }
    }

    private static final class BuildJob {
        private final UUID playerId;
        private final ServerLevel level;
        private final BuildingType type;
        private final Deque<BuildPlan.Placement> remaining;

        private BuildJob(UUID playerId, ServerLevel level, BuildingType type,
                         List<BuildPlan.Placement> placements) {
            this.playerId = playerId;
            this.level = level;
            this.type = type;
            this.remaining = new ArrayDeque<>(placements);
        }
    }
}
