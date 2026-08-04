package com.kinaj.urpbuilds.util;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.Placement;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.List;

/** Small reusable pieces: doors, window rows, pillars. */
public final class Fixtures {

	private Fixtures() {
	}

	/** Places a two-tall door with its bottom at (x, y, z), facing outwards in local space. */
	public static void door(List<Placement> out, BuildContext ctx, int x, int y, int z, Direction localFacing, Block doorBlock) {
		Direction worldFacing = ctx.rotate(localFacing);
		BlockState lower = doorBlock.defaultBlockState().setValue(DoorBlock.FACING, worldFacing).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
		BlockState upper = doorBlock.defaultBlockState().setValue(DoorBlock.FACING, worldFacing).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
		Shapes.set(out, ctx, x, y, z, lower);
		Shapes.set(out, ctx, x, y + 1, z, upper);
	}

	/** A vertical 1-wide window slit, `height` blocks tall, starting at y. */
	public static void windowColumn(List<Placement> out, BuildContext ctx, int x, int y, int z, int height, Block glass) {
		BlockState state = glass.defaultBlockState();
		for (int i = 0; i < height; i++) {
			Shapes.set(out, ctx, x, y + i, z, state);
		}
	}

	/** A square/rectangular window pane. */
	public static void windowRect(List<Placement> out, BuildContext ctx, int x1, int y1, int x2, int y2, int z, Block glass) {
		BlockState state = glass.defaultBlockState();
		for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
			for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
				Shapes.set(out, ctx, x, y, z, state);
			}
		}
	}
}
