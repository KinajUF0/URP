package com.kinaj.urpbuilds.build.builder;

import com.kinaj.urpbuilds.build.StructurePlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

@FunctionalInterface
public interface StructureBuilder {
	StructurePlan build(BlockPos origin, Direction facing);
}
