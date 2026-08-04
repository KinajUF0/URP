package com.kinaj.urpbuilds.build.builder;

import com.kinaj.urpbuilds.build.OrientedPlan;
import com.kinaj.urpbuilds.build.StructurePlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

public final class HouseBuilder implements StructureBuilder {
	@Override
	public StructurePlan build(BlockPos origin, Direction facing) {
		OrientedPlan p = new OrientedPlan(origin, facing);
		BlockState wall = Blocks.OAK_PLANKS.defaultBlockState();
		BlockState log = Blocks.OAK_LOG.defaultBlockState();
		BlockState floor = Blocks.STRIPPED_OAK_WOOD.defaultBlockState();
		BlockState roof = Blocks.BRICKS.defaultBlockState();
		BlockState glass = Blocks.GLASS_PANE.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();

		// Foundation + shell
		p.hollowBox(0, 0, 0, 8, 4, 7, wall, floor, wall);
		p.clearInterior(0, 0, 0, 8, 4, 7, air);

		// Corner posts
		for (int y = 0; y <= 4; y++) {
			p.set(0, y, 0, log);
			p.set(8, y, 0, log);
			p.set(0, y, 7, log);
			p.set(8, y, 7, log);
		}

		// Door
		p.set(4, 1, 0, Blocks.OAK_DOOR.defaultBlockState()
				.setValue(DoorBlock.FACING, facing)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
				.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT)
				.setValue(DoorBlock.OPEN, false));
		p.set(4, 2, 0, Blocks.OAK_DOOR.defaultBlockState()
				.setValue(DoorBlock.FACING, facing)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
				.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT)
				.setValue(DoorBlock.OPEN, false));

		// Windows
		p.set(2, 2, 0, glass);
		p.set(6, 2, 0, glass);
		p.set(0, 2, 3, glass);
		p.set(8, 2, 3, glass);
		p.set(4, 2, 7, glass);

		// Simple pitched roof
		for (int z = -1; z <= 8; z++) {
			for (int x = -1; x <= 9; x++) {
				int dist = Math.min(x, 8 - x);
				int y = 5 + dist / 2;
				if (x >= 0 && x <= 8 && z >= 0 && z <= 7 && y <= 7) {
					p.set(x, y, z, roof);
				} else if (z >= -1 && z <= 8) {
					int peak = 5 + Math.min(Math.max(x, 0), Math.max(8 - x, 0)) / 2;
					if (x >= -1 && x <= 9) {
						p.set(x, Math.min(peak, 8), z, Blocks.BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
					}
				}
			}
		}
		for (int z = 0; z <= 7; z++) {
			for (int layer = 0; layer < 4; layer++) {
				int y = 5 + layer;
				int inset = layer;
				p.set(inset, y, z, roof);
				p.set(8 - inset, y, z, roof);
				if (layer > 0) {
					for (int x = inset + 1; x < 8 - inset; x++) {
						p.set(x, y - 1, z, air);
					}
				}
			}
			p.set(4, 8, z, roof);
		}

		// Interior
		p.set(1, 1, 1, Blocks.CRAFTING_TABLE.defaultBlockState());
		p.set(2, 1, 1, Blocks.FURNACE.defaultBlockState());
		p.set(7, 1, 1, Blocks.CHEST.defaultBlockState());
		p.set(1, 1, 6, Blocks.WHITE_BED.defaultBlockState());
		p.set(7, 1, 5, Blocks.BOOKSHELF.defaultBlockState());
		p.set(7, 2, 5, Blocks.BOOKSHELF.defaultBlockState());
		p.set(4, 1, 5, Blocks.OAK_STAIRS.defaultBlockState());

		return p.plan();
	}
}
