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

public final class TowerBuilder implements StructureBuilder {
	@Override
	public StructurePlan build(BlockPos origin, Direction facing) {
		OrientedPlan p = new OrientedPlan(origin, facing);
		BlockState wall = Blocks.COBBLESTONE.defaultBlockState();
		BlockState floor = Blocks.STONE.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		int h = 18;
		int r = 3;

		for (int y = 0; y <= h; y++) {
			for (int x = -r; x <= r; x++) {
				for (int z = -r; z <= r; z++) {
					int dist2 = x * x + z * z;
					boolean edge = dist2 >= (r - 1) * (r - 1) && dist2 <= r * r + 1;
					boolean inside = dist2 < (r - 1) * (r - 1);
					if (y == 0 || y == 6 || y == 12 || y == h) {
						if (dist2 <= r * r + 1) {
							p.set(x + r, y, z + r, floor);
						}
					} else if (edge) {
						p.set(x + r, y, z + r, wall);
					} else if (inside) {
						p.set(x + r, y, z + r, air);
					}
				}
			}
		}

		// Door
		p.set(r, 1, 0, Blocks.OAK_DOOR.defaultBlockState()
				.setValue(DoorBlock.FACING, facing)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
				.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT));
		p.set(r, 2, 0, Blocks.OAK_DOOR.defaultBlockState()
				.setValue(DoorBlock.FACING, facing)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
				.setValue(DoorBlock.HINGE, DoorHingeSide.LEFT));

		// Ladder
		for (int y = 1; y < h; y++) {
			p.set(r, y, r + 1, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, facing.getOpposite()));
		}

		// Windows
		p.set(0, 8, r, Blocks.GLASS_PANE.defaultBlockState());
		p.set(r * 2, 8, r, Blocks.GLASS_PANE.defaultBlockState());
		p.set(r, 14, 0, Blocks.GLASS_PANE.defaultBlockState());

		// Battlements
		for (int x = 0; x <= r * 2; x++) {
			for (int z = 0; z <= r * 2; z++) {
				int lx = x - r;
				int lz = z - r;
				if (lx * lx + lz * lz <= r * r + 1 && (x + z) % 2 == 0) {
					p.set(x, h + 1, z, wall);
				}
			}
		}
		p.set(r, h + 2, r, Blocks.TORCH.defaultBlockState());

		return p.plan();
	}
}
