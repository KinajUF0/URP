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

public final class CastleBuilder implements StructureBuilder {
	@Override
	public StructurePlan build(BlockPos origin, Direction facing) {
		OrientedPlan p = new OrientedPlan(origin, facing);
		BlockState wall = Blocks.STONE_BRICKS.defaultBlockState();
		BlockState floor = Blocks.STONE.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();

		int w = 24;
		int d = 24;
		int wallH = 8;

		// Outer walls
		p.fill(0, 0, 0, w, 0, d, floor);
		for (int y = 1; y <= wallH; y++) {
			for (int x = 0; x <= w; x++) {
				p.set(x, y, 0, wall);
				p.set(x, y, d, wall);
			}
			for (int z = 1; z < d; z++) {
				p.set(0, y, z, wall);
				p.set(w, y, z, wall);
			}
		}

		// Gate
		p.fill(10, 1, 0, 14, 4, 0, air);
		p.set(11, 1, 0, Blocks.IRON_DOOR.defaultBlockState()
				.setValue(DoorBlock.FACING, facing)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
				.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT));
		p.set(11, 2, 0, Blocks.IRON_DOOR.defaultBlockState()
				.setValue(DoorBlock.FACING, facing)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
				.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT));
		p.set(13, 1, 0, Blocks.IRON_DOOR.defaultBlockState()
				.setValue(DoorBlock.FACING, facing)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
				.setValue(DoorBlock.HINGE, DoorHingeSide.RIGHT));
		p.set(13, 2, 0, Blocks.IRON_DOOR.defaultBlockState()
				.setValue(DoorBlock.FACING, facing)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
				.setValue(DoorBlock.HINGE, DoorHingeSide.RIGHT));

		// Corner keeps
		keep(p, 0, 0);
		keep(p, w - 5, 0);
		keep(p, 0, d - 5);
		keep(p, w - 5, d - 5);

		// Keep / main building
		p.hollowBox(7, 0, 8, 17, 10, 18, wall, floor, wall);
		p.clearInterior(7, 0, 8, 17, 10, 18, air);
		p.fill(11, 1, 8, 13, 3, 8, air);

		// Battlements
		for (int x = 0; x <= w; x++) {
			if (x % 2 == 0) {
				p.set(x, wallH + 1, 0, wall);
				p.set(x, wallH + 1, d, wall);
			}
		}
		for (int z = 0; z <= d; z++) {
			if (z % 2 == 0) {
				p.set(0, wallH + 1, z, wall);
				p.set(w, wallH + 1, z, wall);
			}
		}

		// Courtyard details
		p.fill(10, 0, 4, 14, 0, 7, Blocks.GRAVEL.defaultBlockState());
		p.set(12, 1, 13, Blocks.CRAFTING_TABLE.defaultBlockState());
		p.set(13, 1, 13, Blocks.FURNACE.defaultBlockState());
		p.set(11, 1, 15, Blocks.CHEST.defaultBlockState());
		p.set(12, 5, 13, Blocks.LANTERN.defaultBlockState());

		return p.plan();
	}

	private static void keep(OrientedPlan p, int x, int z) {
		BlockState wall = Blocks.STONE_BRICKS.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		p.hollowBox(x, 0, z, x + 5, 14, z + 5, wall, Blocks.STONE.defaultBlockState(), wall);
		p.clearInterior(x, 0, z, x + 5, 14, z + 5, air);
		for (int i = 0; i <= 5; i++) {
			if (i % 2 == 0) {
				p.set(x + i, 15, z, wall);
				p.set(x + i, 15, z + 5, wall);
				p.set(x, 15, z + i, wall);
				p.set(x + 5, 15, z + i, wall);
			}
		}
	}
}
