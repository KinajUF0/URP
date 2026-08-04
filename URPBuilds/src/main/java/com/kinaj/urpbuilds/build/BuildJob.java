package com.kinaj.urpbuilds.build;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * One in-progress construction: a level to build in, an ordered queue of placements
 * (bottom to top, so the structure appears to rise naturally) and a cursor into that list.
 */
public final class BuildJob {

	private final ServerLevel level;
	private final UUID playerId;
	private final String structureName;
	private final List<Placement> placements;
	private int cursor = 0;

	public BuildJob(ServerLevel level, ServerPlayer player, String structureName, List<Placement> placements) {
		this.level = level;
		this.playerId = player.getUUID();
		this.structureName = structureName;
		this.placements = placements;
		this.placements.sort(Comparator.comparingInt(p -> p.pos().getY()));
	}

	public ServerLevel level() {
		return level;
	}

	public UUID playerId() {
		return playerId;
	}

	public String structureName() {
		return structureName;
	}

	public int totalBlocks() {
		return placements.size();
	}

	public boolean isDone() {
		return cursor >= placements.size();
	}

	/**
	 * Flags used for every placement: sync to clients, but skip the automatic neighbour
	 * shape recalculation ({@code Level.setBlock} runs it whenever {@code UPDATE_KNOWN_SHAPE}
	 * is absent, independently of {@code UPDATE_NEIGHBORS}). Without this, placing a door's
	 * lower half before its upper half exists makes vanilla's door-pairing check in
	 * {@code DoorBlock#updateShape} think the door is malformed and turns it back into air the
	 * moment the other half gets placed next to it. Every block we place is already a complete,
	 * self-consistent state, so we never need the engine to "fix up" shapes for us.
	 */
	private static final int PLACEMENT_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

	/** Places up to {@code count} blocks and returns how many were actually placed. */
	public int placeNext(int count) {
		int placed = 0;
		while (placed < count && cursor < placements.size()) {
			Placement placement = placements.get(cursor++);
			level.setBlock(placement.pos(), placement.state(), PLACEMENT_FLAGS);
			placed++;
		}
		return placed;
	}

	public Component progressMessage() {
		int percent = totalBlocks() == 0 ? 100 : (int) ((cursor * 100L) / totalBlocks());
		return Component.literal("URPBuilds: \"" + structureName + "\" — " + percent + "% (" + cursor + "/" + totalBlocks() + ")");
	}
}
