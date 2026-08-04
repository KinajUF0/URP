package com.kinaj.urpbuilds.build.builder;

import com.kinaj.urpbuilds.build.OrientedPlan;
import com.kinaj.urpbuilds.build.StructurePlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class WellBuilder implements StructureBuilder {
	@Override
	public StructurePlan build(BlockPos origin, Direction facing) {
		OrientedPlan p = new OrientedPlan(origin, facing);
		BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
		BlockState slab = Blocks.COBBLESTONE_SLAB.defaultBlockState();
		BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
		BlockState water = Blocks.WATER.defaultBlockState();

		for (int y = -8; y <= 0; y++) {
			for (int x = 0; x <= 3; x++) {
				for (int z = 0; z <= 3; z++) {
					boolean edge = x == 0 || x == 3 || z == 0 || z == 3;
					if (edge) {
						p.set(x, y, z, cobble);
					} else if (y < 0) {
						p.set(x, y, z, water);
					}
				}
			}
		}

		p.fill(0, 1, 0, 3, 1, 3, slab);
		p.set(1, 1, 1, Blocks.AIR.defaultBlockState());
		p.set(2, 1, 1, Blocks.AIR.defaultBlockState());
		p.set(1, 1, 2, Blocks.AIR.defaultBlockState());
		p.set(2, 1, 2, Blocks.AIR.defaultBlockState());

		p.set(0, 2, 0, fence);
		p.set(3, 2, 0, fence);
		p.set(0, 2, 3, fence);
		p.set(3, 2, 3, fence);
		p.set(0, 3, 0, fence);
		p.set(3, 3, 0, fence);
		p.set(0, 3, 3, fence);
		p.set(3, 3, 3, fence);
		p.fill(0, 4, 0, 3, 4, 3, Blocks.OAK_SLAB.defaultBlockState());
		p.set(1, 3, 0, Blocks.OAK_FENCE.defaultBlockState());
		p.set(2, 3, 0, Blocks.OAK_FENCE.defaultBlockState());

		return p.plan();
	}
}
