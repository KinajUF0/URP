package com.kinaj.urpbuilds.build.builder;

import com.kinaj.urpbuilds.build.OrientedPlan;
import com.kinaj.urpbuilds.build.StructurePlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class FarmBuilder implements StructureBuilder {
	@Override
	public StructurePlan build(BlockPos origin, Direction facing) {
		OrientedPlan p = new OrientedPlan(origin, facing);
		BlockState fence = Blocks.OAK_FENCE.defaultBlockState();
		BlockState soil = Blocks.FARMLAND.defaultBlockState();
		BlockState water = Blocks.WATER.defaultBlockState();
		BlockState wheat = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7);
		BlockState carrots = Blocks.CARROTS.defaultBlockState().setValue(CropBlock.AGE, 7);
		BlockState potatoes = Blocks.POTATOES.defaultBlockState().setValue(CropBlock.AGE, 7);

		int w = 15;
		int d = 11;

		// Fence perimeter
		for (int x = 0; x <= w; x++) {
			p.set(x, 1, 0, fence);
			p.set(x, 1, d, fence);
		}
		for (int z = 1; z < d; z++) {
			p.set(0, 1, z, fence);
			p.set(w, 1, z, fence);
		}
		p.set(w / 2, 1, 0, Blocks.OAK_FENCE_GATE.defaultBlockState());

		// Fields
		for (int x = 1; x < w; x++) {
			for (int z = 1; z < d; z++) {
				p.set(x, 0, z, Blocks.DIRT.defaultBlockState());
				if (x == 4 || x == 8 || x == 12) {
					p.set(x, 0, z, water);
				} else {
					p.set(x, 0, z, soil);
					BlockState crop = switch (z % 3) {
						case 0 -> wheat;
						case 1 -> carrots;
						default -> potatoes;
					};
					p.set(x, 1, z, crop);
				}
			}
		}

		// Barn
		BlockState planks = Blocks.SPRUCE_PLANKS.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		p.hollowBox(w + 2, 0, 1, w + 8, 4, 8, planks, Blocks.STRIPPED_SPRUCE_WOOD.defaultBlockState(), planks);
		p.clearInterior(w + 2, 0, 1, w + 8, 4, 8, air);
		p.fill(w + 4, 1, 1, w + 6, 2, 1, air);
		p.set(w + 3, 1, 2, Blocks.HAY_BLOCK.defaultBlockState());
		p.set(w + 3, 1, 3, Blocks.HAY_BLOCK.defaultBlockState());
		p.set(w + 7, 1, 2, Blocks.CHEST.defaultBlockState());
		p.set(w + 5, 1, 7, Blocks.COMPOSTER.defaultBlockState());

		return p.plan();
	}
}
