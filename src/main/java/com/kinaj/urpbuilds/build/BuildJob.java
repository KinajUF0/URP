package com.kinaj.urpbuilds.build;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.UUID;

public final class BuildJob {
	public static final int BLOCKS_PER_TICK = 80;

	private final UUID ownerId;
	private final String label;
	private final ServerLevel level;
	private final List<BlockPlacement> placements;
	private int index;

	public BuildJob(UUID ownerId, String label, ServerLevel level, List<BlockPlacement> placements) {
		this.ownerId = ownerId;
		this.label = label;
		this.level = level;
		this.placements = placements;
	}

	public UUID ownerId() {
		return ownerId;
	}

	public String label() {
		return label;
	}

	public int total() {
		return placements.size();
	}

	public int placed() {
		return index;
	}

	public boolean isDone() {
		return index >= placements.size();
	}

	/**
	 * @return true when the job finished this tick
	 */
	public boolean tick() {
		int budget = BLOCKS_PER_TICK;
		while (budget-- > 0 && index < placements.size()) {
			BlockPlacement placement = placements.get(index++);
			BlockPos pos = placement.pos();
			if (!level.isLoaded(pos)) {
				continue;
			}
			level.setBlock(pos, placement.state(), Block.UPDATE_ALL);
		}
		return isDone();
	}
}
