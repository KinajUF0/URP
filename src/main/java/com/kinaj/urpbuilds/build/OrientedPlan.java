package com.kinaj.urpbuilds.build;

import com.kinaj.urpbuilds.util.BuildMath;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Structure plan that maps local coordinates (facing = +Z) into world space.
 */
public final class OrientedPlan {
	private final StructurePlan plan = new StructurePlan();
	private final BlockPos origin;
	private final Direction facing;

	public OrientedPlan(BlockPos origin, Direction facing) {
		this.origin = origin;
		this.facing = facing.getAxis().isHorizontal() ? facing : Direction.SOUTH;
	}

	public void set(int x, int y, int z, BlockState state) {
		plan.set(BuildMath.local(origin, facing, x, y, z), state);
	}

	public void fill(int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
		int minX = Math.min(x1, x2);
		int maxX = Math.max(x1, x2);
		int minY = Math.min(y1, y2);
		int maxY = Math.max(y1, y2);
		int minZ = Math.min(z1, z2);
		int maxZ = Math.max(z1, z2);

		for (int x = minX; x <= maxX; x++) {
			for (int y = minY; y <= maxY; y++) {
				for (int z = minZ; z <= maxZ; z++) {
					set(x, y, z, state);
				}
			}
		}
	}

	public void hollowBox(int x1, int y1, int z1, int x2, int y2, int z2, BlockState wall, BlockState floor, BlockState ceiling) {
		int minX = Math.min(x1, x2);
		int maxX = Math.max(x1, x2);
		int minY = Math.min(y1, y2);
		int maxY = Math.max(y1, y2);
		int minZ = Math.min(z1, z2);
		int maxZ = Math.max(z1, z2);

		fill(minX, minY, minZ, maxX, minY, maxZ, floor);
		fill(minX, maxY, minZ, maxX, maxY, maxZ, ceiling);

		for (int y = minY + 1; y < maxY; y++) {
			for (int x = minX; x <= maxX; x++) {
				set(x, y, minZ, wall);
				set(x, y, maxZ, wall);
			}
			for (int z = minZ + 1; z < maxZ; z++) {
				set(minX, y, z, wall);
				set(maxX, y, z, wall);
			}
		}
	}

	public void clearInterior(int x1, int y1, int z1, int x2, int y2, int z2, BlockState air) {
		int minX = Math.min(x1, x2) + 1;
		int maxX = Math.max(x1, x2) - 1;
		int minY = Math.min(y1, y2) + 1;
		int maxY = Math.max(y1, y2) - 1;
		int minZ = Math.min(z1, z2) + 1;
		int maxZ = Math.max(z1, z2) - 1;
		if (minX > maxX || minY > maxY || minZ > maxZ) {
			return;
		}
		fill(minX, minY, minZ, maxX, maxY, maxZ, air);
	}

	public StructurePlan plan() {
		return plan;
	}
}
