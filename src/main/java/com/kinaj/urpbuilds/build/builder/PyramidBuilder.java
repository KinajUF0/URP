package com.kinaj.urpbuilds.build.builder;

import com.kinaj.urpbuilds.build.OrientedPlan;
import com.kinaj.urpbuilds.build.StructurePlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class PyramidBuilder implements StructureBuilder {
	@Override
	public StructurePlan build(BlockPos origin, Direction facing) {
		OrientedPlan p = new OrientedPlan(origin, facing);
		BlockState sand = Blocks.SANDSTONE.defaultBlockState();
		BlockState smooth = Blocks.SMOOTH_SANDSTONE.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		int base = 21;
		int layers = base / 2;

		for (int y = 0; y <= layers; y++) {
			int inset = y;
			BlockState mat = y % 2 == 0 ? sand : smooth;
			p.fill(inset, y, inset, base - inset, y, base - inset, mat);
		}

		// Inner chamber
		p.fill(8, 1, 8, 13, 4, 13, air);
		p.fill(10, 1, 2, 11, 2, 8, air);
		p.set(10, 1, 10, Blocks.GOLD_BLOCK.defaultBlockState());
		p.set(11, 1, 10, Blocks.GOLD_BLOCK.defaultBlockState());
		p.set(10, 1, 11, Blocks.CHEST.defaultBlockState());
		p.set(9, 2, 9, Blocks.TORCH.defaultBlockState());

		return p.plan();
	}
}
