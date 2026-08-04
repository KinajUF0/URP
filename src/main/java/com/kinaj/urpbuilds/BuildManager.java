package com.kinaj.urpbuilds;

import net.minecraft.block.Block;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Ставит блоки постепенно (порциями каждый тик), чтобы постройка «вырастала»
 * на глазах и не подвешивала сервер. Хранит историю для /build undo.
 */
public final class BuildManager {
    private static final int BLOCKS_PER_TICK = 300;

    private static final List<Job> jobs = new ArrayList<>();
    private static final Map<UUID, List<Placement>> undoHistory = new HashMap<>();

    private BuildManager() {
    }

    private static final class Job {
        final ServerWorld world;
        final UUID player;
        final String title;
        final List<Placement> placements;
        final boolean recordUndo;
        final List<Placement> undo = new ArrayList<>();
        int index;

        Job(ServerWorld world, UUID player, String title, List<Placement> placements, boolean recordUndo) {
            this.world = world;
            this.player = player;
            this.title = title;
            this.placements = placements;
            this.recordUndo = recordUndo;
        }
    }

    public static boolean hasActiveJob(UUID player) {
        return jobs.stream().anyMatch(job -> job.player.equals(player));
    }

    public static void start(ServerWorld world, ServerPlayerEntity player, String title, List<Placement> placements) {
        jobs.add(new Job(world, player.getUuid(), title, placements, true));
    }

    public static boolean cancel(UUID player) {
        Iterator<Job> it = jobs.iterator();
        boolean cancelled = false;
        while (it.hasNext()) {
            Job job = it.next();
            if (job.player.equals(player)) {
                if (job.recordUndo) {
                    undoHistory.put(player, job.undo);
                }
                it.remove();
                cancelled = true;
            }
        }
        return cancelled;
    }

    /** Откатывает последнюю постройку игрока (возвращает прежние блоки). */
    public static boolean undo(ServerWorld world, ServerPlayerEntity player) {
        List<Placement> history = undoHistory.remove(player.getUuid());
        if (history == null || history.isEmpty()) {
            return false;
        }
        List<Placement> reversed = new ArrayList<>(history);
        java.util.Collections.reverse(reversed); // разбираем сверху вниз
        jobs.add(new Job(world, player.getUuid(), "откат постройки", reversed, false));
        return true;
    }

    public static void tick(MinecraftServer server) {
        if (jobs.isEmpty()) {
            return;
        }
        Iterator<Job> it = jobs.iterator();
        while (it.hasNext()) {
            Job job = it.next();
            int placed = 0;
            while (placed < BLOCKS_PER_TICK && job.index < job.placements.size()) {
                Placement placement = job.placements.get(job.index++);
                if (job.recordUndo) {
                    job.undo.add(new Placement(placement.pos(), job.world.getBlockState(placement.pos())));
                }
                job.world.setBlockState(placement.pos(), placement.state(), Block.NOTIFY_ALL);
                placed++;
            }
            if (job.index >= job.placements.size()) {
                if (job.recordUndo) {
                    undoHistory.put(job.player, job.undo);
                }
                it.remove();
                ServerPlayerEntity player = server.getPlayerManager().getPlayer(job.player);
                if (player != null) {
                    player.sendMessage(Text.literal("[URPBuilds] Готово: " + job.title + "!")
                            .formatted(Formatting.GREEN), false);
                }
            }
        }
    }
}
