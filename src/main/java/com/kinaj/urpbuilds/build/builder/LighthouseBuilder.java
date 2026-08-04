package com.kinaj.urpbuilds.build.builder;

import com.kinaj.urpbuilds.build.OrientedPlan;
import com.kinaj.urpbuilds.build.StructurePlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public final class LighthouseBuilder implements StructureBuilder {
	@Override
	public StructurePlan build(BlockPos origin, Direction facing) {
		OrientedPlan p = new OrientedPlan(origin, facing);
		BlockState white = Blocks.WHITE_CONCRETE.defaultBlockState();
		BlockState red = Blocks.RED_CONCRETE.defaultBlockState();
		BlockState floor = Blocks.STONE.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		int h = 22;
		int r = 3;

		for (int y = 0; y <= h; y++) {
			BlockState ring = (y / 3) % 2 == 0 ? white : red;
			for (int x = -r; x <= r; x++) {
				for (int z = -r; z <= r; z++) {
					int dist2 = x * x + z * z;
					if (y == 0 || y == h) {
						if (dist2 <= r * r) {
							p.set(x + r, y, z + r, floor);
						}
					} else if (dist2 >= (r - 1) * (r - 1) && dist2 <= r * r + 1) {
						p.set(x + r, y, z + r, ring);
					} else if (dist2 < (r - 1) * (r - 1)) {
						p.set(x + r, y, z + r, air);
					}
				}
			}
		}

		p.set(r, 1, 0, Blocks.OAK_DOOR.defaultBlockState()
				.setValue(DoorBlock.FACING, facing)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
				.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT));
		p.set(r, 2, 0, Blocks.OAK_DOOR.defaultBlockState()
				.setValue(DoorBlock.FACING, facing)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
				.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT));

		for (int y = 1; y < h; y++) {
			p.set(r, y, r + 1, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, facing.getOpposite()));
		}

		// Lantern room
		p.fill(r - 1, h + 1, r - 1, r + 1, h + 3, r + 1, Blocks.GLASS.defaultBlockState());
		p.clearInterior(r - 1, h + 1, r - 1, r + 1, h + 3, r + 1, air);
		p.set(r, h + 2, r, Blocks.SEA_LANTERN.defaultBlockState());
		p.set(r, h + 4, r, Blocks.REDSTONE_LAMP.defaultBlockState());

		return p.plan();
	}
}
