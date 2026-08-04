package com.kinaj.urpbuilds.build.builder;

import com.kinaj.urpbuilds.build.OrientedPlan;
import com.kinaj.urpbuilds.build.StructurePlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class BridgeBuilder implements StructureBuilder {
	@Override
	public StructurePlan build(BlockPos origin, Direction facing) {
		OrientedPlan p = new OrientedPlan(origin, facing);
		BlockState deck = Blocks.SPRUCE_PLANKS.defaultBlockState();
		BlockState rail = Blocks.SPRUCE_FENCE.defaultBlockState();
		BlockState pillar = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
		int length = 20;
		int width = 4;

		for (int z = 0; z <= length; z++) {
			int arch = (int) Math.round(2 * Math.sin(Math.PI * z / (double) length));
			for (int x = 0; x <= width; x++) {
				p.set(x, arch, z, deck);
				if (x == 0 || x == width) {
					p.set(x, arch + 1, z, rail);
				}
			}
			if (z % 5 == 0) {
				for (int y = -6; y < arch; y++) {
					p.set(0, y, z, pillar);
					p.set(width, y, z, pillar);
				}
			}
		}

		return p.plan();
	}
}
