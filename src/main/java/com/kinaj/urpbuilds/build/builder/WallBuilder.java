package com.kinaj.urpbuilds.build.builder;

import com.kinaj.urpbuilds.build.OrientedPlan;
import com.kinaj.urpbuilds.build.StructurePlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class WallBuilder implements StructureBuilder {
	@Override
	public StructurePlan build(BlockPos origin, Direction facing) {
		OrientedPlan p = new OrientedPlan(origin, facing);
		BlockState brick = Blocks.STONE_BRICKS.defaultBlockState();
		int length = 30;
		int height = 6;

		for (int z = 0; z <= length; z++) {
			for (int y = 0; y <= height; y++) {
				p.set(0, y, z, brick);
				p.set(1, y, z, brick);
			}
			if (z % 2 == 0) {
				p.set(0, height + 1, z, brick);
				p.set(1, height + 1, z, brick);
			}
			if (z % 8 == 0) {
				for (int y = 0; y <= height + 3; y++) {
					p.set(-1, y, z, brick);
					p.set(2, y, z, brick);
				}
			}
		}

		return p.plan();
	}
}
