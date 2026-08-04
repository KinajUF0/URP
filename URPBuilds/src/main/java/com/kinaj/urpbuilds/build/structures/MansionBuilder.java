package com.kinaj.urpbuilds.build.structures;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.Palette;
import com.kinaj.urpbuilds.build.Placement;
import com.kinaj.urpbuilds.build.StructureGenerator;
import com.kinaj.urpbuilds.util.Fixtures;
import com.kinaj.urpbuilds.util.RoofBuilder;
import com.kinaj.urpbuilds.util.Shapes;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * A grand two/three-story mansion: a taller central hall with a portico entrance,
 * flanked by two lower symmetric wings, each with its own front-facing gable.
 */
public final class MansionBuilder implements StructureGenerator {

	@Override
	public List<Placement> generate(BuildContext ctx) {
		List<Placement> out = new ArrayList<>();
		Palette p = ctx.palette();

		int centralWidth;
		int wingWidth;
		int depth;
		int centralFloors;
		int wingFloors;
		int floorHeight = 4;
		switch (ctx.size()) {
			case SMALL -> {
				centralWidth = 11;
				wingWidth = 7;
				depth = 9;
				centralFloors = 2;
				wingFloors = 1;
			}
			case LARGE -> {
				centralWidth = 19;
				wingWidth = 11;
				depth = 13;
				centralFloors = 3;
				wingFloors = 2;
			}
			default -> {
				centralWidth = 15;
				wingWidth = 9;
				depth = 11;
				centralFloors = 2;
				wingFloors = 1;
			}
		}

		int totalWidth = wingWidth * 2 + centralWidth;
		int z1 = 0;
		int z2 = depth - 1;

		int leftX1 = 0;
		int leftX2 = wingWidth - 1;
		int centerX1 = wingWidth;
		int centerX2 = wingWidth + centralWidth - 1;
		int rightX1 = wingWidth + centralWidth;
		int rightX2 = totalWidth - 1;

		// Shared foundation/ground floor slab across the whole footprint so the wings visually merge.
		Shapes.box(out, ctx, 0, -1, z1, totalWidth - 1, 0, z2, p.floor().defaultBlockState());

		buildWing(out, ctx, p, leftX1, leftX2, z1, z2, wingFloors, floorHeight, false);
		buildWing(out, ctx, p, rightX1, rightX2, z1, z2, wingFloors, floorHeight, false);
		int centralTopY = buildWing(out, ctx, p, centerX1, centerX2, z1, z2, centralFloors, floorHeight, true);

		// Small decorative turret domes on the outer corners of the wings for the LARGE mansion.
		if (ctx.size() == com.kinaj.urpbuilds.build.BuildSize.LARGE) {
			addTurret(out, ctx, p, leftX1, z2, wingFloors * (floorHeight + 1));
			addTurret(out, ctx, p, rightX2, z2, wingFloors * (floorHeight + 1));
		}

		return out;
	}

	/** Builds one rectangular section (wing or central hall) and returns the Y of its topmost wall row. */
	private int buildWing(List<Placement> out, BuildContext ctx, Palette p, int x1, int x2, int z1, int z2,
			int floors, int floorHeight, boolean withEntrance) {
		BlockState wallState = p.wall().defaultBlockState();
		BlockState accentState = p.wallAccent().defaultBlockState();
		BlockState floorState = p.floor().defaultBlockState();
		BlockState glass = p.glass().defaultBlockState();

		int currentY = 1;
		int lastWallEnd = currentY;
		for (int f = 0; f < floors; f++) {
			int wallStart = currentY;
			int wallEnd = wallStart + floorHeight - 1;
			lastWallEnd = wallEnd;

			if (x2 - x1 > 2 && z2 - z1 > 2) {
				Shapes.box(out, ctx, x1 + 1, wallStart, z1 + 1, x2 - 1, wallEnd, z2 - 1, Blocks.AIR.defaultBlockState());
			}
			Shapes.walls(out, ctx, x1, wallStart, z1, x2, wallEnd, z2, wallState);
			for (int y = wallStart; y <= wallEnd; y++) {
				Shapes.set(out, ctx, x1, y, z1, accentState);
				Shapes.set(out, ctx, x2, y, z1, accentState);
				Shapes.set(out, ctx, x1, y, z2, accentState);
				Shapes.set(out, ctx, x2, y, z2, accentState);
			}

			// Window band on every wall except where the entrance sits.
			int windowY = wallStart + 1;
			for (int x = x1 + 2; x <= x2 - 2; x += 2) {
				Shapes.set(out, ctx, x, windowY, z1, glass);
				if (!(withEntrance && f == 0)) {
					Shapes.set(out, ctx, x, windowY, z2, glass);
				}
			}
			for (int z = z1 + 2; z <= z2 - 2; z += 2) {
				Shapes.set(out, ctx, x1, windowY, z, glass);
				Shapes.set(out, ctx, x2, windowY, z, glass);
			}

			if (f < floors - 1) {
				Shapes.box(out, ctx, x1, wallEnd + 1, z1, x2, wallEnd + 1, z2, floorState);
				currentY = wallEnd + 2;
			} else {
				Shapes.box(out, ctx, x1, wallEnd + 1, z1, x2, wallEnd + 1, z2, floorState);
			}
		}

		RoofBuilder.gableAlongZ(out, ctx, x1, x2, z1, z2, lastWallEnd + 1, 1, 1, p.roofStairs(), p.roofBlock(), p.wall());

		if (withEntrance) {
			int doorX = x1 + (x2 - x1) / 2;
			Fixtures.door(out, ctx, doorX, 1, z2, Direction.SOUTH, p.door());
			Fixtures.door(out, ctx, doorX + 1, 1, z2, Direction.SOUTH, p.door());

			// Columns flanking the entrance holding up a small balcony slab.
			int colLeftX = doorX - 2;
			int colRightX = doorX + 3;
			for (int y = 1; y <= floorHeight; y++) {
				Shapes.set(out, ctx, colLeftX, y, z2 + 1, accentState);
				Shapes.set(out, ctx, colRightX, y, z2 + 1, accentState);
			}
			Shapes.box(out, ctx, colLeftX, floorHeight + 1, z2 + 1, colRightX, floorHeight + 1, z2 + 1, p.roofSlab().defaultBlockState());
			for (int x = colLeftX; x <= colRightX; x++) {
				if (x != colLeftX && x != colRightX) {
					Shapes.set(out, ctx, x, floorHeight + 2, z2 + 1, p.fence().defaultBlockState());
				}
			}
			Shapes.set(out, ctx, doorX - 1, 2, z2 + 1, p.light().defaultBlockState());
			Shapes.set(out, ctx, doorX + 2, 2, z2 + 1, p.light().defaultBlockState());

			// A short flight of steps down to ground level in front of the entrance.
			Shapes.box(out, ctx, doorX - 2, 0, z2 + 2, doorX + 3, 0, z2 + 2, floorState);
		}

		return lastWallEnd;
	}

	private void addTurret(List<Placement> out, BuildContext ctx, Palette p, int x, int z, int height) {
		BlockState wall = p.wall().defaultBlockState();
		BlockState glass = p.glass().defaultBlockState();
		for (int y = 1; y <= height; y++) {
			Shapes.disk(out, ctx, x, y, z, 1.4, y % 3 == 0 ? glass : wall);
		}
		Shapes.disk(out, ctx, x, height + 1, z, 1.6, p.roofBlock().defaultBlockState());
		Shapes.disk(out, ctx, x, height + 2, z, 0.9, p.roofBlock().defaultBlockState());
		Shapes.set(out, ctx, x, height + 3, z, p.roofBlock().defaultBlockState());
	}
}
