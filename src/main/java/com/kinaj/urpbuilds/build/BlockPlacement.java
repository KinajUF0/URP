package com.kinaj.urpbuilds.build;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public record BlockPlacement(BlockPos pos, BlockState state) {
}
