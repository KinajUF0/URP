package com.kinaj.urpbuilds.build.structures;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.Placement;
import com.kinaj.urpbuilds.build.Palette;
import com.kinaj.urpbuilds.build.StructureGenerator;
import com.kinaj.urpbuilds.util.Fixtures;
import com.kinaj.urpbuilds.util.RoofBuilder;
import com.kinaj.urpbuilds.util.Shapes;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** A cosy single-story house with a pitched roof, a door and a handful of windows. */
public final class HouseBuilder implements StructureGenerator {

	@Override
	public List<Placement> generate(BuildContext ctx) {
		List<Placement> out = new ArrayList<>();
		Palette p = ctx.palette();

		int width;
		int depth;
		int wallHeight;
		boolean porch;
		switch (ctx.size()) {
			case SMALL -> {
				width = 7;
				depth = 7;
				wallHeight = 4;
				porch = false;
			}
			case LARGE -> {
				width = 13;
				depth = 15;
				wallHeight = 5;
				porch = true;
			}
			default -> {
				width = 9;
				depth = 11;
				wallHeight = 5;
				porch = false;
			}
		}

		int x1 = 0, x2 = width - 1;
		int z1 = 0, z2 = depth - 1;
		BlockState wallState = p.wall().defaultBlockState();
		BlockState floorState = p.floor().defaultBlockState();
		BlockState logState = p.wallAccent().defaultBlockState();

		// Foundation + floor.
        Shapes.box(out, ctx, x1, -1, z1, x2, -1, z2, floorState);
        Shapes.box(out, ctx, x1, 0, z1, x2, 0, z2, floorState);

		// Walls with corner accents.
		Shapes.walls(out, ctx, x1, 1, z1, x2, wallHeight, z2, wallState);
		for (int y = 1; y <= wallHeight; y++) {
			Shapes.set(out, ctx, x1, y, z1, logState);
			Shapes.set(out, ctx, x2, y, z1, logState);
			Shapes.set(out, ctx, x1, y, z2, logState);
			Shapes.set(out, ctx, x2, y, z2, logState);
		}

		// Interior floor already solid; clear inside air pocket up to ceiling so it's hollow.
		Shapes.box(out, ctx, x1 + 1, 1, z1 + 1, x2 - 1, wallHeight, z2 - 1, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());

		// Ceiling.
		Shapes.box(out, ctx, x1, wallHeight + 1, z1, x2, wallHeight + 1, z2, floorState);

		// Roof.
		boolean ridgeAlongX = width >= depth;
		if (ridgeAlongX) {
			RoofBuilder.gableAlongX(out, ctx, x1, x2, z1, z2, wallHeight + 1, 1, 1, p.roofStairs(), p.roofBlock(), p.wall());
		} else {
			RoofBuilder.gableAlongZ(out, ctx, x1, x2, z1, z2, wallHeight + 1, 1, 1, p.roofStairs(), p.roofBlock(), p.wall());
		}

		// Door on the south (front) wall, centered.
		int doorX = x1 + width / 2;
		Fixtures.door(out, ctx, doorX, 1, z2, Direction.SOUTH, p.door());

		// Windows on all four walls.
		BlockState glass = p.glass().defaultBlockState();
		int windowY = 2;
		for (int x = x1 + 2; x <= x2 - 2; x += 3) {
			if (x != doorX) {
				Shapes.set(out, ctx, x, windowY, z1, glass);
				Shapes.set(out, ctx, x, windowY, z2, glass);
			}
		}
		for (int z = z1 + 2; z <= z2 - 2; z += 3) {
			Shapes.set(out, ctx, x1, windowY, z, glass);
			Shapes.set(out, ctx, x2, windowY, z, glass);
		}

		// Chimney.
		int chimX = x2 - 1;
		int chimZ = z1 + 1;
		for (int y = wallHeight + 1; y <= wallHeight + 4; y++) {
			Shapes.set(out, ctx, chimX, y, chimZ, p.wallAccent().defaultBlockState());
		}
		Shapes.set(out, ctx, chimX, wallHeight + 5, chimZ, Blocks.CAMPFIRE.defaultBlockState());

		// Simple porch with fence rail and lanterns either side of the door.
		Shapes.set(out, ctx, doorX - 2, 2, z2 + 1, p.light().defaultBlockState());
		Shapes.set(out, ctx, doorX + 2, 2, z2 + 1, p.light().defaultBlockState());
		if (porch) {
			Shapes.box(out, ctx, x1 - 1, 0, z2 + 1, x2 + 1, 0, z2 + 2, floorState);
			for (int x = x1 - 1; x <= x2 + 1; x++) {
				if (x != doorX - 2 && x != doorX + 2) {
					Shapes.set(out, ctx, x, 1, z2 + 2, p.fence().defaultBlockState());
				}
			}
		}

		return out;
	}
}
