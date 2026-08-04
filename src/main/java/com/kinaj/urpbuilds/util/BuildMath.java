package com.kinaj.urpbuilds.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class BuildMath {
	private BuildMath() {
	}

	/**
	 * Rotates local (x, z) around origin so +Z becomes the facing direction.
	 * Local +X is to the right of facing.
	 */
	public static BlockPos local(BlockPos origin, Direction facing, int x, int y, int z) {
		return switch (facing) {
			case SOUTH -> origin.offset(x, y, z);
			case NORTH -> origin.offset(-x, y, -z);
			case EAST -> origin.offset(z, y, -x);
			case WEST -> origin.offset(-z, y, x);
			default -> origin.offset(x, y, z);
		};
	}
}
