package com.kinaj.urpbuilds.build;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Queue;
import java.util.UUID;

public final class BuildScheduler {
	private static final Queue<BuildJob> QUEUE = new ArrayDeque<>();

	private BuildScheduler() {
	}

	public static void enqueue(BuildJob job) {
		QUEUE.add(job);
	}

	public static boolean hasActiveJob(UUID playerId) {
		for (BuildJob job : QUEUE) {
			if (job.ownerId().equals(playerId)) {
				return true;
			}
		}
		return false;
	}

	public static void tick(MinecraftServer server) {
		if (QUEUE.isEmpty()) {
			return;
		}

		Iterator<BuildJob> it = QUEUE.iterator();
		while (it.hasNext()) {
			BuildJob job = it.next();
			boolean done = job.tick();
			if (done) {
				it.remove();
				ServerPlayer player = server.getPlayerList().getPlayer(job.ownerId());
				if (player != null) {
					player.sendSystemMessage(Component.literal(
							"§a[URPBuilds] Готово: §f" + job.label() + " §7(" + job.total() + " блоков)"
					));
				}
			}
		}
	}
}
