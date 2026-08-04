package com.kinaj.urpbuilds.build.builder;

import com.kinaj.urpbuilds.build.OrientedPlan;
import com.kinaj.urpbuilds.build.StructurePlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class TempleBuilder implements StructureBuilder {
	@Override
	public StructurePlan build(BlockPos origin, Direction facing) {
		OrientedPlan p = new OrientedPlan(origin, facing);
		BlockState quartz = Blocks.QUARTZ_BLOCK.defaultBlockState();
		BlockState pillar = Blocks.QUARTZ_PILLAR.defaultBlockState();
		BlockState stair = Blocks.QUARTZ_STAIRS.defaultBlockState();
		BlockState floor = Blocks.SMOOTH_QUARTZ.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();

		int w = 14;
		int d = 18;
		int h = 7;

		p.fill(0, 0, 0, w, 0, d, floor);
		p.hollowBox(1, 0, 4, w - 1, h, d - 1, quartz, floor, quartz);
		p.clearInterior(1, 0, 4, w - 1, h, d - 1, air);
		p.fill(6, 1, 4, 8, 3, 4, air);

		// Columns at entrance
		for (int x = 2; x <= w - 2; x += 3) {
			for (int y = 1; y <= h; y++) {
				p.set(x, y, 1, pillar);
				p.set(x, y, 3, pillar);
			}
			p.set(x, h + 1, 1, quartz);
			p.set(x, h + 1, 3, quartz);
		}

		// Pediment / roof
		for (int layer = 0; layer < 4; layer++) {
			p.fill(layer, h + 1 + layer, 0, w - layer, h + 1 + layer, d, quartz);
		}

		// Altar
		p.fill(6, 1, d - 4, 8, 1, d - 3, Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState());
		p.set(7, 2, d - 3, Blocks.ENCHANTING_TABLE.defaultBlockState());
		p.set(5, 1, d - 3, Blocks.BOOKSHELF.defaultBlockState());
		p.set(9, 1, d - 3, Blocks.BOOKSHELF.defaultBlockState());
		p.set(7, 1, 8, stair);
		p.set(2, 1, 8, Blocks.SOUL_LANTERN.defaultBlockState());
		p.set(w - 2, 1, 8, Blocks.SOUL_LANTERN.defaultBlockState());

		return p.plan();
	}
}
