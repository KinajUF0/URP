package com.kinaj.urpbuilds.build;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Drives every active {@link BuildJob} a little bit further on each server tick, so that even
 * a mansion with tens of thousands of blocks never causes a noticeable server freeze.
 * One job per player is allowed at a time; starting a new request replaces the previous queue.
 */
public final class BuildManager {

	public static final BuildManager INSTANCE = new BuildManager();

	/** How many blocks each active job is allowed to place per server tick. */
	private static final int BLOCKS_PER_TICK = 400;

	private final Map<java.util.UUID, BuildJob> activeJobs = new HashMap<>();
	private final Deque<java.util.UUID> order = new ArrayDeque<>();

	private BuildManager() {
	}

	public void submit(BuildJob job) {
		java.util.UUID id = job.playerId();
		if (!activeJobs.containsKey(id)) {
			order.addLast(id);
		}
		activeJobs.put(id, job);
	}

	public boolean hasActiveJob(java.util.UUID playerId) {
		return activeJobs.containsKey(playerId);
	}

	/** Stops and forgets the given player's current build, if any. Returns true if something was cancelled. */
	public boolean cancel(java.util.UUID playerId) {
		if (activeJobs.remove(playerId) != null) {
			order.remove(playerId);
			return true;
		}
		return false;
	}

	public void onServerTick(MinecraftServer server) {
		if (activeJobs.isEmpty()) {
			return;
		}
		java.util.List<java.util.UUID> toRemove = new java.util.ArrayList<>();
		for (java.util.UUID id : order) {
			BuildJob job = activeJobs.get(id);
			if (job == null) {
				continue;
			}
			job.placeNext(BLOCKS_PER_TICK);
			if (job.isDone()) {
				toRemove.add(id);
				announceDone(server, job);
			}
		}
		for (java.util.UUID id : toRemove) {
			activeJobs.remove(id);
			order.remove(id);
		}
	}

	private void announceDone(MinecraftServer server, BuildJob job) {
		ServerPlayer player = server.getPlayerList().getPlayer(job.playerId());
		if (player != null) {
			player.sendSystemMessage(Component.literal("URPBuilds: постройка \"" + job.structureName() + "\" завершена! (" + job.totalBlocks() + " блоков)")
					.withStyle(ChatFormatting.GREEN));
		}
	}
}
