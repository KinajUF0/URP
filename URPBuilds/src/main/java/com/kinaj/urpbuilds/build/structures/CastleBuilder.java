package com.kinaj.urpbuilds.build.structures;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.Palette;
import com.kinaj.urpbuilds.build.Placement;
import com.kinaj.urpbuilds.build.StructureGenerator;
import com.kinaj.urpbuilds.util.Battlements;
import com.kinaj.urpbuilds.util.CircularTower;
import com.kinaj.urpbuilds.util.Fixtures;
import com.kinaj.urpbuilds.util.Shapes;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** A square curtain wall with round corner towers, a gatehouse and a central keep. */
public final class CastleBuilder implements StructureGenerator {

	@Override
	public List<Placement> generate(BuildContext ctx) {
		List<Placement> out = new ArrayList<>();
		Palette p = ctx.palette();

		int outer;
		int wallHeight;
		double towerRadius;
		int keepSize;
		int keepHeight;
		switch (ctx.size()) {
			case SMALL -> {
				outer = 17;
				wallHeight = 6;
				towerRadius = 2.5;
				keepSize = 7;
				keepHeight = 6;
			}
			case LARGE -> {
				outer = 29;
				wallHeight = 10;
				towerRadius = 3.5;
				keepSize = 11;
				keepHeight = 13;
			}
			default -> {
				outer = 23;
				wallHeight = 8;
				towerRadius = 3;
				keepSize = 9;
				keepHeight = 9;
			}
		}

		int x1 = 0, x2 = outer - 1;
		int z1 = 0, z2 = outer - 1;
		BlockState wallState = p.wall().defaultBlockState();
		BlockState floorState = p.floor().defaultBlockState();

		Shapes.box(out, ctx, x1, -1, z1, x2, -1, z2, floorState);

		// Curtain wall.
		Shapes.walls(out, ctx, x1, 0, z1, x2, wallHeight, z2, wallState);
		Battlements.crenellate(out, ctx, x1, z1, x2, z2, wallHeight, p.wall());

		// Gate: a wide opening in the middle of the south wall.
		int gateX = (x1 + x2) / 2;
		for (int y = 0; y <= 3; y++) {
			for (int dx = -1; dx <= 1; dx++) {
				Shapes.set(out, ctx, gateX + dx, y, z2, Blocks.AIR.defaultBlockState());
			}
		}
		Fixtures.door(out, ctx, gateX, 0, z2, Direction.SOUTH, p.door());
		for (int dx = -1; dx <= 1; dx += 2) {
			Shapes.set(out, ctx, gateX + dx, 0, z2, Blocks.IRON_BARS.defaultBlockState());
			Shapes.set(out, ctx, gateX + dx, 1, z2, Blocks.IRON_BARS.defaultBlockState());
			Shapes.set(out, ctx, gateX + dx, 2, z2, Blocks.IRON_BARS.defaultBlockState());
		}
		Shapes.set(out, ctx, gateX - 2, 2, z2, p.light().defaultBlockState());
		Shapes.set(out, ctx, gateX + 2, 2, z2, p.light().defaultBlockState());

		// Round towers on the four corners, taller than the curtain wall.
		int towerHeight = wallHeight + 6;
		CircularTower.build(out, ctx, x1, z1, 0, towerRadius, towerHeight, p.wall(), p.wallAccent(), p.glass(), true, false, p.roofBlock(), 6, p.floor(), Blocks.LADDER, false, p.door());
		CircularTower.build(out, ctx, x2, z1, 0, towerRadius, towerHeight, p.wall(), p.wallAccent(), p.glass(), true, false, p.roofBlock(), 6, p.floor(), Blocks.LADDER, false, p.door());
		CircularTower.build(out, ctx, x1, z2, 0, towerRadius, towerHeight, p.wall(), p.wallAccent(), p.glass(), true, false, p.roofBlock(), 6, p.floor(), Blocks.LADDER, false, p.door());
		CircularTower.build(out, ctx, x2, z2, 0, towerRadius, towerHeight, p.wall(), p.wallAccent(), p.glass(), true, false, p.roofBlock(), 6, p.floor(), Blocks.LADDER, false, p.door());

		// Courtyard ground cover — laid down before the keep so the keep's own walls, floor
		// and door are placed on top of (and correctly override) this base layer, not the other way around.
		Shapes.box(out, ctx, x1 + 1, 0, z1 + 1, x2 - 1, 0, z2 - 1, floorState);

		// Central keep.
		int kx1 = (outer - keepSize) / 2;
		int kx2 = kx1 + keepSize - 1;
		int kz1 = (outer - keepSize) / 2;
		int kz2 = kz1 + keepSize - 1;
		buildKeep(out, ctx, p, kx1, kx2, kz1, kz2, keepHeight);

		return out;
	}

	private void buildKeep(List<Placement> out, BuildContext ctx, Palette p, int x1, int x2, int z1, int z2, int height) {
		BlockState wallState = p.wall().defaultBlockState();
		BlockState accent = p.wallAccent().defaultBlockState();
		BlockState floorState = p.floor().defaultBlockState();
		BlockState glass = p.glass().defaultBlockState();

		Shapes.box(out, ctx, x1, -1, z1, x2, -1, z2, floorState);
		Shapes.walls(out, ctx, x1, 0, z1, x2, height, z2, wallState);
		Shapes.box(out, ctx, x1 + 1, 0, z1 + 1, x2 - 1, height, z2 - 1, Blocks.AIR.defaultBlockState());
		Shapes.box(out, ctx, x1 + 1, 0, z1 + 1, x2 - 1, 0, z2 - 1, floorState);

		for (int y = 0; y <= height; y++) {
			if (y % 5 == 4) {
				Shapes.set(out, ctx, x1, y, z1, accent);
				Shapes.set(out, ctx, x2, y, z1, accent);
				Shapes.set(out, ctx, x1, y, z2, accent);
				Shapes.set(out, ctx, x2, y, z2, accent);
			}
			if (y % 3 == 2) {
				Shapes.set(out, ctx, x1, y, (z1 + z2) / 2, glass);
				Shapes.set(out, ctx, x2, y, (z1 + z2) / 2, glass);
				Shapes.set(out, ctx, (x1 + x2) / 2, y, z1, glass);
				Shapes.set(out, ctx, (x1 + x2) / 2, y, z2, glass);
			}
		}
		for (int y = 0; y < height; y += 4) {
			Shapes.box(out, ctx, x1 + 1, y, z1 + 1, x2 - 1, y, z2 - 1, floorState);
		}

		Battlements.crenellate(out, ctx, x1, z1, x2, z2, height, p.wall());
		Fixtures.door(out, ctx, (x1 + x2) / 2, 0, z2, Direction.SOUTH, p.door());
	}
}
