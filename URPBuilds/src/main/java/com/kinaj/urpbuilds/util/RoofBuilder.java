package com.kinaj.urpbuilds.util;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.Placement;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Builds simple symmetric pitched (gable) roofs out of stair blocks, the way most hand-built houses do it. */
public final class RoofBuilder {

	private RoofBuilder() {
	}

	private static BlockState stairs(Block block, Direction localFacing, BuildContext ctx) {
		return block.defaultBlockState().setValue(StairBlock.FACING, ctx.rotate(localFacing));
	}

	/**
	 * Ridge runs parallel to the X axis (i.e. the roof slopes up out of the Z direction).
	 * Also fills the two triangular gable end walls at x1/x2 so the roof looks finished from the side.
	 */
	public static void gableAlongX(List<Placement> out, BuildContext ctx,
			int x1, int x2, int z1, int z2, int wallTopY,
			int eaveOverhang, int gableOverhang,
			Block stairsBlock, Block capBlock, Block gableWallBlock) {
		int rz1 = z1 - eaveOverhang;
		int rz2 = z2 + eaveOverhang;
		int rx1 = x1 - gableOverhang;
		int rx2 = x2 + gableOverhang;
		int depth = rz2 - rz1 + 1;
		int halfSteps = depth / 2;
		int baseY = wallTopY + 1;

		for (int i = 0; i < halfSteps; i++) {
			int y = baseY + i;
			int zNear = rz1 + i;
			int zFar = rz2 - i;
			BlockState southFacing = stairs(stairsBlock, Direction.SOUTH, ctx);
			BlockState northFacing = stairs(stairsBlock, Direction.NORTH, ctx);
			for (int x = rx1; x <= rx2; x++) {
				Shapes.set(out, ctx, x, y, zNear, southFacing);
				if (zFar != zNear) {
					Shapes.set(out, ctx, x, y, zFar, northFacing);
				}
			}
		}
		if (depth % 2 == 1) {
			int y = baseY + halfSteps;
			int zMid = rz1 + halfSteps;
			BlockState cap = capBlock.defaultBlockState();
			for (int x = rx1; x <= rx2; x++) {
				Shapes.set(out, ctx, x, y, zMid, cap);
			}
		}

		if (gableWallBlock != null) {
			BlockState wall = gableWallBlock.defaultBlockState();
			for (int z = z1; z <= z2; z++) {
				int rise = Math.min(Math.min(z - rz1, rz2 - z), halfSteps);
				int topY = baseY + rise - 1;
				for (int y = wallTopY + 1; y <= topY; y++) {
					Shapes.set(out, ctx, x1, y, z, wall);
					Shapes.set(out, ctx, x2, y, z, wall);
				}
			}
		}
	}

	/** Ridge runs parallel to the Z axis (i.e. the roof slopes up out of the X direction). */
	public static void gableAlongZ(List<Placement> out, BuildContext ctx,
			int x1, int x2, int z1, int z2, int wallTopY,
			int eaveOverhang, int gableOverhang,
			Block stairsBlock, Block capBlock, Block gableWallBlock) {
		int rx1 = x1 - eaveOverhang;
		int rx2 = x2 + eaveOverhang;
		int rz1 = z1 - gableOverhang;
		int rz2 = z2 + gableOverhang;
		int width = rx2 - rx1 + 1;
		int halfSteps = width / 2;
		int baseY = wallTopY + 1;

		for (int i = 0; i < halfSteps; i++) {
			int y = baseY + i;
			int xNear = rx1 + i;
			int xFar = rx2 - i;
			BlockState eastFacing = stairs(stairsBlock, Direction.EAST, ctx);
			BlockState westFacing = stairs(stairsBlock, Direction.WEST, ctx);
			for (int z = rz1; z <= rz2; z++) {
				Shapes.set(out, ctx, xNear, y, z, eastFacing);
				if (xFar != xNear) {
					Shapes.set(out, ctx, xFar, y, z, westFacing);
				}
			}
		}
		if (width % 2 == 1) {
			int y = baseY + halfSteps;
			int xMid = rx1 + halfSteps;
			BlockState cap = capBlock.defaultBlockState();
			for (int z = rz1; z <= rz2; z++) {
				Shapes.set(out, ctx, xMid, y, z, cap);
			}
		}

		if (gableWallBlock != null) {
			BlockState wall = gableWallBlock.defaultBlockState();
			for (int x = x1; x <= x2; x++) {
				int rise = Math.min(Math.min(x - rx1, rx2 - x), halfSteps);
				int topY = baseY + rise - 1;
				for (int y = wallTopY + 1; y <= topY; y++) {
					Shapes.set(out, ctx, x, y, z1, wall);
					Shapes.set(out, ctx, x, y, z2, wall);
				}
			}
		}
	}
}
