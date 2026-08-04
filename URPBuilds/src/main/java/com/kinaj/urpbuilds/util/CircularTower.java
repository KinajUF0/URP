package com.kinaj.urpbuilds.util;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.Placement;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.List;

/** Reusable generator for round towers: hollow shaft, optional floors/ladder, battlements and a conical or flat roof cap. */
public final class CircularTower {

	private CircularTower() {
	}

	public static void build(List<Placement> out, BuildContext ctx, int cx, int cz, int baseY, double radius, int height,
			Block wallBlock, Block accentBlock, Block glassBlock, boolean battlements, boolean conicalRoof, Block roofBlock,
			int floorInterval, Block floorBlock, Block ladderBlock, boolean hasDoor, Block doorBlock) {
		BlockState wall = wallBlock.defaultBlockState();
		BlockState accent = accentBlock.defaultBlockState();
		BlockState glass = glassBlock.defaultBlockState();

		for (int y = baseY; y < baseY + height; y++) {
			BlockState ringState = ((y - baseY) % 5 == 4) ? accent : wall;
			Shapes.ring(out, ctx, cx, y, cz, radius, ringState);
			if (floorInterval > 0 && (y - baseY) % floorInterval == 0 && y != baseY) {
				Shapes.disk(out, ctx, cx, y, cz, radius - 1, floorBlock.defaultBlockState());
				Shapes.set(out, ctx, cx, y, cz - (int) radius + 1, ladderBlock.defaultBlockState()
						.setValue(net.minecraft.world.level.block.LadderBlock.FACING, ctx.rotate(Direction.NORTH)));
			}
			if ((y - baseY) % 4 == 2) {
				int r = (int) Math.round(radius);
				Shapes.set(out, ctx, cx + r, y, cz, glass);
				Shapes.set(out, ctx, cx - r, y, cz, glass);
				Shapes.set(out, ctx, cx, y, cz + r, glass);
				Shapes.set(out, ctx, cx, y, cz - r, glass);
			}
		}

		// Ground floor.
		Shapes.disk(out, ctx, cx, baseY, cz, radius - 1, floorBlock.defaultBlockState());

		if (hasDoor) {
			int r = (int) Math.round(radius);
			BlockState lower = doorBlock.defaultBlockState().setValue(DoorBlock.FACING, ctx.rotate(Direction.SOUTH)).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
			BlockState upper = doorBlock.defaultBlockState().setValue(DoorBlock.FACING, ctx.rotate(Direction.SOUTH)).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
			Shapes.set(out, ctx, cx, baseY, cz + r, lower);
			Shapes.set(out, ctx, cx, baseY + 1, cz + r, upper);
		}

		int topY = baseY + height;
		if (battlements) {
			Shapes.ring(out, ctx, cx, topY, cz, radius, wall);
			int r = (int) Math.round(radius) + 1;
			for (int x = -r; x <= r; x++) {
				for (int z = -r; z <= r; z++) {
					double dist = Math.sqrt(x * x + z * z);
					if (dist <= radius + 0.75 && dist >= radius - 0.75 && ((x + z) % 2 == 0)) {
						Shapes.set(out, ctx, cx + x, topY + 1, cz + z, wall);
					}
				}
			}
			Shapes.disk(out, ctx, cx, topY, cz, radius - 1, floorBlock.defaultBlockState());
		} else if (conicalRoof) {
			double r = radius + 1;
			int y = topY;
			while (r > 0.3) {
				Shapes.disk(out, ctx, cx, y, cz, r, roofBlock.defaultBlockState());
				r -= 1.0;
				y++;
			}
			Shapes.set(out, ctx, cx, y, cz, roofBlock.defaultBlockState());
		}
	}
}
