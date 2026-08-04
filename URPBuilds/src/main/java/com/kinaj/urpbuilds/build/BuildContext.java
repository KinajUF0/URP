package com.kinaj.urpbuilds.build;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Random;

/**
 * Everything a {@link StructureGenerator} needs to know in order to produce its list
 * of {@link Placement}s: where to build, which way is "front", how big and what it's made of.
 */
public record BuildContext(BlockPos origin, Direction facing, BuildSize size, Palette palette, Material material,
		Random random, ServerLevel level) {

	/** World Y of the ground surface below the given local (x, z), useful for supports that must reach the terrain. */
	public int groundY(int localX, int localZ) {
		BlockPos world = toWorld(localX, 0, localZ);
		return level.getHeight(Heightmap.Types.MOTION_BLOCKING, world.getX(), world.getZ()) - 1;
	}

	/** Rotates a local offset (assuming the structure was designed facing SOUTH) to match {@link #facing()}. */
	public BlockPos toWorld(int localX, int localY, int localZ) {
		int x;
		int z;
		switch (facing) {
			case NORTH -> {
				x = -localX;
				z = -localZ;
			}
			case EAST -> {
				x = localZ;
				z = -localX;
			}
			case WEST -> {
				x = -localZ;
				z = localX;
			}
			default -> {
				x = localX;
				z = localZ;
			}
		}
		return origin.offset(x, localY, z);
	}

	/** Rotates a horizontal direction that was designed assuming the structure faces SOUTH. */
	public Direction rotate(Direction localDirection) {
		if (localDirection.getAxis() == Direction.Axis.Y) {
			return localDirection;
		}
		int steps = switch (facing) {
			case NORTH -> 2;
			case EAST -> 3;
			case WEST -> 1;
			default -> 0;
		};
		Direction result = localDirection;
		for (int i = 0; i < steps; i++) {
			result = result.getClockWise();
		}
		return result;
	}
}
