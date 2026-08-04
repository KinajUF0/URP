package com.kinaj.urpbuilds.build.builder;

import com.kinaj.urpbuilds.build.OrientedPlan;
import com.kinaj.urpbuilds.build.StructurePlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public final class CottageBuilder implements StructureBuilder {
	@Override
	public StructurePlan build(BlockPos origin, Direction facing) {
		OrientedPlan p = new OrientedPlan(origin, facing);
		BlockState wall = Blocks.SPRUCE_PLANKS.defaultBlockState();
		BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
		BlockState roof = Blocks.SPRUCE_STAIRS.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();

		p.hollowBox(0, 0, 0, 6, 3, 6, wall, cobble, wall);
		p.clearInterior(0, 0, 0, 6, 3, 6, air);

		p.set(3, 1, 0, Blocks.SPRUCE_DOOR.defaultBlockState()
				.setValue(DoorBlock.FACING, facing)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
				.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT));
		p.set(3, 2, 0, Blocks.SPRUCE_DOOR.defaultBlockState()
				.setValue(DoorBlock.FACING, facing)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
				.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT));

		p.set(1, 2, 0, Blocks.GLASS_PANE.defaultBlockState());
		p.set(5, 2, 0, Blocks.GLASS_PANE.defaultBlockState());
		p.set(0, 2, 3, Blocks.GLASS_PANE.defaultBlockState());
		p.set(6, 2, 3, Blocks.GLASS_PANE.defaultBlockState());

		// Chimney
		for (int y = 1; y <= 6; y++) {
			p.set(5, y, 5, cobble);
		}
		p.set(5, 7, 5, Blocks.CAMPFIRE.defaultBlockState());

		// Roof
		for (int z = -1; z <= 7; z++) {
			for (int layer = 0; layer < 4; layer++) {
				p.set(layer, 4 + layer, z, roof);
				p.set(6 - layer, 4 + layer, z, roof);
			}
		}

		p.set(1, 1, 1, Blocks.CRAFTING_TABLE.defaultBlockState());
		p.set(2, 1, 1, Blocks.FURNACE.defaultBlockState());
		p.set(5, 1, 1, Blocks.CHEST.defaultBlockState());
		p.set(1, 1, 5, Blocks.RED_BED.defaultBlockState());
		p.set(3, 0, -1, Blocks.GRASS_BLOCK.defaultBlockState());
		p.set(2, 1, -1, Blocks.POPPY.defaultBlockState());
		p.set(4, 1, -1, Blocks.DANDELION.defaultBlockState());

		return p.plan();
	}
}
