package net.kinaj.urpbuilds.build;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockPlacer {
	private BlockPlacer() {
	}

	public static void set(Level level, BlockPos origin, Direction facing, int dx, int dy, int dz, Block block) {
		set(level, origin, facing, dx, dy, dz, block.defaultBlockState());
	}

	public static void set(Level level, BlockPos origin, Direction facing, int dx, int dy, int dz, BlockState state) {
		level.setBlock(rotate(origin, facing, dx, dy, dz), state, Block.UPDATE_ALL);
	}

	public static void fill(Level level, BlockPos origin, Direction facing, int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
		int minX = Math.min(x1, x2);
		int maxX = Math.max(x1, x2);
		int minY = Math.min(y1, y2);
		int maxY = Math.max(y1, y2);
		int minZ = Math.min(z1, z2);
		int maxZ = Math.max(z1, z2);

		for (int x = minX; x <= maxX; x++) {
			for (int y = minY; y <= maxY; y++) {
				for (int z = minZ; z <= maxZ; z++) {
					set(level, origin, facing, x, y, z, block);
				}
			}
		}
	}

	public static void hollowBox(Level level, BlockPos origin, Direction facing, int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
		fill(level, origin, facing, x1, y1, z1, x2, y2, z1, block);
		fill(level, origin, facing, x1, y1, z2, x2, y2, z2, block);
		fill(level, origin, facing, x1, y1, z1, x1, y2, z2, block);
		fill(level, origin, facing, x2, y1, z1, x2, y2, z2, block);
		fill(level, origin, facing, x1, y1, z1, x2, y1, z2, block);
		fill(level, origin, facing, x1, y2, z1, x2, y2, z2, block);
	}

	public static void floor(Level level, BlockPos origin, Direction facing, int x1, int z1, int x2, int z2, int y, Block block) {
		fill(level, origin, facing, x1, y, z1, x2, y, z2, block);
	}

	public static void windowRow(Level level, BlockPos origin, Direction facing, int x, int y, int z1, int z2, Block glass) {
		for (int z = z1; z <= z2; z++) {
			set(level, origin, facing, x, y, z, glass);
		}
	}

	public static void clearInterior(Level level, BlockPos origin, Direction facing, int x1, int y1, int z1, int x2, int y2, int z2) {
		fill(level, origin, facing, x1, y1, z1, x2, y2, z2, Blocks.AIR);
	}

	public static BlockPos rotate(BlockPos origin, Direction facing, int dx, int dy, int dz) {
		return switch (facing) {
			case SOUTH -> origin.offset(-dx, dy, -dz);
			case EAST -> origin.offset(-dz, dy, dx);
			case WEST -> origin.offset(dz, dy, -dx);
			default -> origin.offset(dx, dy, dz);
		};
	}
}
