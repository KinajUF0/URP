package com.kinaj.urpbuilds.build;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A single "place this block at this position" instruction produced by a structure generator.
 * Placements are collected into a list and later drained gradually by {@link BuildManager}
 * so that large structures never freeze the server in a single tick.
 */
public record Placement(BlockPos pos, BlockState state) {
}
