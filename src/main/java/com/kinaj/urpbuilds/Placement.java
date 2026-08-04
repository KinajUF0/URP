package com.kinaj.urpbuilds;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

/** Одна ячейка постройки: мировая позиция и состояние блока. */
public record Placement(BlockPos pos, BlockState state) {
}
