package ru.kinaj.urpbuilds.gen.structure;

import java.util.Random;

import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;

import ru.kinaj.urpbuilds.gen.BuildContext;
import ru.kinaj.urpbuilds.gen.Dimensions;
import ru.kinaj.urpbuilds.gen.Generator;
import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.query.BuildQuery;
import ru.kinaj.urpbuilds.query.SizeClass;

/**
 * The flagship build: a symmetric manor with two forward wings, a columned porch under a balcony, a hipped
 * roof with a railed lookout, a double height entrance hall with a grand staircase, furnished rooms and a
 * fenced front garden.
 */
public final class MansionGenerator implements Generator {
	private static final int STOREY = 5;

	/** Depth of the double height entrance hall, which upper floors have to leave alone. */
	private static final int HALL_VOID_BACK = 3;

	@Override
	public Dimensions dimensions(BuildQuery query, Random random) {
		int width = query.size().scaleOdd(21);
		int depth = query.size().scale(17);
		int height = floors(query) * STOREY + 12;
		return new Dimensions(width, depth, height);
	}

	private static int floors(BuildQuery query) {
		int automatic = query.size().ordinal() <= SizeClass.SMALL.ordinal() ? 2 : 3;
		return Math.min(8, query.floorsOr(automatic));
	}

	@Override
	public void generate(BuildContext context) {
		int half = context.half();
		int back = context.depth() - 1;
		int floors = floors(context.query());
		int wallTop = floors * STOREY;
		int wingWidth = Math.max(4, half / 2);
		int wingDepth = Math.max(3, context.depth() / 5);
		int roofRise = Math.min(7, half / 2 + 2);
		int gardenFront = -wingDepth - 11;

		context.clear(-half - 4, 1, gardenFront - 1, half + 4, wallTop + roofRise + 5, back + 3);
		context.foundation(-half - 2, -wingDepth - 2, half + 2, back + 2);
		terrace(context, half, back, wingDepth);

		mainBlock(context, half, back, floors, wallTop, wingWidth, wingDepth);
		wings(context, half, floors, wallTop, wingWidth, wingDepth);
		porch(context, floors);
		roof(context, half, back, wallTop, roofRise);
		hall(context, half, back, floors, wallTop);
		rooms(context, half, back, floors);
		chimneys(context, half, back, wallTop, roofRise);
		garden(context, half, wingDepth, gardenFront);
	}

	private void terrace(BuildContext context, int half, int back, int wingDepth) {
		Palette palette = context.palette();
		context.plate(-half - 2, -wingDepth - 2, half + 2, back + 2, 0, palette.path());
		context.ring(-half - 2, -wingDepth - 2, half + 2, back + 2, 0, palette.accent());
	}

	private void mainBlock(BuildContext context, int half, int back, int floors, int wallTop, int wingWidth, int wingDepth) {
		Palette palette = context.palette();
		context.plate(-half, 0, half, back, 0, palette.floor());

		for (int floor = 0; floor < floors; floor++) {
			int base = floor * STOREY;
			int top = base + STOREY;

			if (floor > 0) {
				context.plate(-half, 1, half, back - 1, base, palette.floor());
			}

			context.walls(-half, 0, half, back, base + 1, top - 1, palette.wall());

			for (int x : new int[]{-half, half}) {
				for (int z : new int[]{0, back}) {
					context.pillarColumn(x, z, base + 1, top, palette.pillar());
				}
			}

			context.ring(-half, 0, half, back, top, palette.accent());
			windows(context, base, half, back, half - wingWidth);
		}

		context.plate(-half, 0, half, back, wallTop, palette.beam());
	}

	private void windows(BuildContext context, int base, int half, int back, int frontLimit) {
		int low = base + 2;
		int high = base + 4;
		int middle = back / 2;

		for (int offset = 0; offset <= middle - 1; offset += 4) {
			for (int z : new int[]{middle - offset, middle + offset}) {
				if (z < 2 || z > back - 2) {
					continue;
				}

				tallWindow(context, -half, low, z, high);
				tallWindow(context, half, low, z, high);
			}
		}

		for (int offset = 3; offset <= half - 2; offset += 4) {
			for (int x : new int[]{-offset, offset}) {
				tallWindow(context, x, low, back, high);

				if (Math.abs(x) < frontLimit) {
					tallWindow(context, x, low, 0, high);
				}
			}
		}
	}

	private void tallWindow(BuildContext context, int x, int y1, int z, int y2) {
		Palette palette = context.palette();
		context.window(x, y1, z, y2);
		context.set(x, y2 + 1, z, palette.detail());
		context.set(x, y1 - 1, z, palette.accent());
	}

	private void wings(BuildContext context, int half, int floors, int wallTop, int wingWidth, int wingDepth) {
		for (int side = -1; side <= 1; side += 2) {
			int outer = side * half;
			int inner = side * (half - wingWidth + 1);
			int x1 = Math.min(outer, inner);
			int x2 = Math.max(outer, inner);

			context.plate(x1, -wingDepth, x2, 0, 0, context.palette().floor());

			for (int floor = 0; floor < floors; floor++) {
				wingStorey(context, floor, x1, x2, wingDepth);
			}

			Palette palette = context.palette();
			context.plate(x1, -wingDepth, x2, 0, wallTop, palette.beam());
			context.gableRoof(x1, -wingDepth, x2, 0, wallTop + 1, 1, 4);
			context.gableEnd(x1, x2, -wingDepth, wallTop + 1, 4, palette.wall());
		}
	}

	private void wingStorey(BuildContext context, int floor, int x1, int x2, int wingDepth) {
		Palette palette = context.palette();
		int base = floor * STOREY;
		int top = base + STOREY;

		if (floor > 0) {
			context.plate(x1, -wingDepth + 1, x2, 0, base, palette.floor());
		}

		context.walls(x1, -wingDepth, x2, 0, base + 1, top - 1, palette.wall());

		for (int x : new int[]{x1, x2}) {
			context.pillarColumn(x, -wingDepth, base + 1, top, palette.pillar());
			context.pillarColumn(x, 0, base + 1, top, palette.pillar());
		}

		context.ring(x1, -wingDepth, x2, 0, top, palette.accent());

		// The wing opens straight into the main block instead of being a sealed box.
		context.clear(x1 + 1, base + 1, 0, x2 - 1, top - 1, 0);

		int middle = (x1 + x2) / 2;
		context.window(middle, base + 2, -wingDepth, base + 3);
		context.window(middle - 2, base + 2, -wingDepth, base + 3);
		context.window(middle + 2, base + 2, -wingDepth, base + 3);

		for (int z = -wingDepth + 1; z <= -1; z += 2) {
			context.window(x1, base + 2, z, base + 3);
			context.window(x2, base + 2, z, base + 3);
		}

		if (floor == 0) {
			context.hangingLight(middle, top - 1, -wingDepth / 2);
		}
	}

	private void porch(BuildContext context, int floors) {
		Palette palette = context.palette();

		context.clear(-1, 1, 0, 1, 4, 0);
		context.door(0, 1, 0, palette.door(), BuildContext.FRONT, false);
		context.window(-1, 1, 0, 3);
		context.window(1, 1, 0, 3);
		context.set(0, 4, 0, palette.detail());
		context.stairs(-1, 4, 0, palette.wallStairs(), Direction.EAST, true);
		context.stairs(1, 4, 0, palette.wallStairs(), Direction.WEST, true);

		for (int x : new int[]{-3, 3}) {
			for (int z : new int[]{-3, -1}) {
				context.pillarColumn(x, z, 1, STOREY - 1, palette.pillar());
				context.set(x, STOREY - 1, z, palette.detail());
			}
		}

		context.plate(-4, -3, 4, 0, STOREY, palette.floor());
		context.plate(-1, -3, 1, -1, 0, palette.path());

		if (floors > 1) {
			// Balcony on top of the porch, reached through a door on the first floor.
			context.ring(-4, -3, 4, 0, STOREY + 1, palette.fence());
			context.clear(0, STOREY + 1, 0, 0, STOREY + 2, 0);
			context.door(0, STOREY + 1, 0, palette.door(), BuildContext.FRONT, false);
			context.set(-4, STOREY + 1, -3, palette.fence());
			context.set(4, STOREY + 1, -3, palette.fence());
			context.set(-4, STOREY + 2, -3, palette.light());
			context.set(4, STOREY + 2, -3, palette.light());
		}

		context.hangingLight(-2, 3, -1);
		context.hangingLight(2, 3, -1);
	}

	private void roof(BuildContext context, int half, int back, int wallTop, int roofRise) {
		Palette palette = context.palette();
		int ridge = context.hipRoof(-half, 0, half, back, wallTop + 1, 1, roofRise);

		int capLeft = -half + roofRise - 1;
		int capRight = half - roofRise + 1;
		int capFront = roofRise - 1;
		int capBack = back - roofRise + 1;

		if (capLeft + 1 < capRight && capFront + 1 < capBack) {
			// Railed lookout on the flat part of the roof.
			context.ring(capLeft, capFront, capRight, capBack, ridge + 1, palette.fence());
			context.set(capLeft, ridge + 2, capFront, palette.light());
			context.set(capRight, ridge + 2, capBack, palette.light());
		}
	}

	private void hall(BuildContext context, int half, int back, int floors, int wallTop) {
		Palette palette = context.palette();
		int hallHalf = Math.min(4, half - 2);
		int hallBack = Math.min(back - 2, 2 + STOREY + 1);
		int voidBack = Math.min(HALL_VOID_BACK, hallBack);

		context.clear(-hallHalf, 1, 1, hallHalf, STOREY - 1, hallBack);

		if (floors > 1) {
			// Opening in the first floor so the entrance hall is double height.
			context.clear(-hallHalf, STOREY, 1, hallHalf, STOREY, voidBack);
			context.clear(-hallHalf, STOREY + 1, 1, hallHalf, 2 * STOREY - 1, voidBack);
			landingRail(context, hallHalf, voidBack);
		}

		grandStairs(context, floors);

		int chandelierY = Math.min(wallTop - 1, floors > 1 ? 2 * STOREY - 1 : STOREY - 1);
		context.set(0, chandelierY, 2, palette.fence());
		context.hangingLight(0, chandelierY - 1, 2);

		for (int z = 1; z <= hallBack; z++) {
			context.carpet(0, 1, z);
		}
	}

	/** Railing on the first floor edge around the hall void, so nobody walks off it. */
	private void landingRail(BuildContext context, int hallHalf, int voidBack) {
		Palette palette = context.palette();

		for (int z = 1; z <= voidBack + 1; z++) {
			context.set(-hallHalf - 1, STOREY + 1, z, palette.fence());
			context.set(hallHalf + 1, STOREY + 1, z, palette.fence());
		}

		for (int x = -hallHalf - 1; x <= hallHalf + 1; x++) {
			context.set(x, STOREY + 1, voidBack + 1, palette.fence());
		}
	}

	private void grandStairs(BuildContext context, int floors) {
		if (floors < 2) {
			return;
		}

		Palette palette = context.palette();
		int flightStart = 4;

		// Headroom first: the flight rises through the floor above.
		context.clear(-1, STOREY, flightStart, 1, STOREY, flightStart + STOREY - 1);

		for (int step = 0; step < STOREY; step++) {
			int z = flightStart + step;

			for (int x = -1; x <= 1; x++) {
				context.stairs(x, 1 + step, z, palette.wallStairs(), Direction.SOUTH, false);
			}

			context.set(-2, 1 + step, z, palette.fence());
			context.set(2, 1 + step, z, palette.fence());
		}
	}

	private void rooms(BuildContext context, int half, int back, int floors) {
		Palette palette = context.palette();

		for (int floor = 0; floor < floors; floor++) {
			int base = floor * STOREY;
			// Ground floor rooms start behind the staircase, upper floors behind the hall void.
			int roomFront = floor == 0 ? 4 + STOREY + 1 : HALL_VOID_BACK + 2;

			if (roomFront >= back - 3) {
				continue;
			}

			// A cross wall and two partitions turn the open shell into a suite of rooms.
			context.fill(-half + 1, base + 1, roomFront, half - 1, base + STOREY - 1, roomFront, palette.wall());
			context.clear(0, base + 1, roomFront, 0, base + 2, roomFront);

			for (int side = -1; side <= 1; side += 2) {
				int x = side * Math.max(3, half / 2);
				context.fill(x, base + 1, roomFront + 1, x, base + STOREY - 1, back - 1, palette.wall());
				context.clear(x, base + 1, back - 3, x, base + 2, back - 3);
			}

			furnish(context, floor, half, back, base, roomFront);
		}
	}

	private void furnish(BuildContext context, int floor, int half, int back, int base, int roomFront) {
		Palette palette = context.palette();

		context.hangingLight(-half + 3, base + STOREY - 1, back - 3);
		context.hangingLight(half - 3, base + STOREY - 1, back - 3);

		if (floor == 0) {
			// Dining room at the back of the ground floor.
			for (int x = -2; x <= 2; x++) {
				context.set(x, base + 1, back - 3, palette.fence());
				context.slab(x, base + 2, back - 3, palette.wallSlab(), false);
				context.stairs(x, base + 1, back - 4, palette.wallStairs(), Direction.SOUTH, false);
				context.stairs(x, base + 1, back - 2, palette.wallStairs(), Direction.NORTH, false);
			}

			context.facing(-half + 2, base + 1, back - 1, Blocks.FURNACE, BuildContext.FRONT);
			context.facing(-half + 3, base + 1, back - 1, Blocks.CRAFTING_TABLE, BuildContext.FRONT);
			context.facing(half - 2, base + 1, back - 1, Blocks.CHEST, BuildContext.FRONT);
		} else {
			context.bed(-half + 2, base + 1, back - 2, Blocks.RED_BED, BuildContext.FRONT);
			context.bed(half - 2, base + 1, back - 2, Blocks.RED_BED, BuildContext.FRONT);
			context.carpet(-half + 3, base + 1, back - 4);
			context.carpet(half - 3, base + 1, back - 4);

			for (int z = roomFront + 1; z <= back - 4; z++) {
				context.set(-half + 1, base + 1, z, Blocks.BOOKSHELF);
				context.set(-half + 1, base + 2, z, Blocks.BOOKSHELF);
			}

			context.facing(half - 1, base + 1, roomFront + 1, Blocks.LECTERN, Direction.WEST);
		}
	}

	private void chimneys(BuildContext context, int half, int back, int wallTop, int roofRise) {
		Palette palette = context.palette();
		int top = wallTop + roofRise + 3;

		for (int side = -1; side <= 1; side += 2) {
			int x = side * (half - 1);
			int z = back - 1;

			context.column(x, z, 1, top, palette.foundation());
			context.fill(x, 2, z, x, 3, z, Blocks.AIR);
			context.set(x, 1, z, Blocks.CAMPFIRE);
			context.set(x, top + 1, z, Blocks.CAMPFIRE);
		}
	}

	private void garden(BuildContext context, int half, int wingDepth, int gardenFront) {
		Palette palette = context.palette();
		int fenceX = half + 3;

		context.foundation(-fenceX, gardenFront, fenceX, -wingDepth - 3);

		for (int z = gardenFront; z <= 0; z++) {
			context.set(-fenceX, 1, z, palette.fence());
			context.set(fenceX, 1, z, palette.fence());
		}

		for (int x = -fenceX; x <= fenceX; x++) {
			if (Math.abs(x) <= 1) {
				continue;
			}

			context.set(x, 1, gardenFront, palette.fence());
		}

		context.set(-1, 1, gardenFront, palette.fenceGate());
		context.set(0, 1, gardenFront, palette.fenceGate());
		context.set(1, 1, gardenFront, palette.fenceGate());

		context.plate(-1, gardenFront, 1, -wingDepth - 3, 0, palette.path());

		for (int z = gardenFront + 2; z <= -wingDepth - 3; z += 4) {
			for (int x : new int[]{-3, 3}) {
				context.set(x, 1, z, palette.fence());
				context.set(x, 2, z, palette.fence());
				context.hangingLight(x, 3, z);
			}
		}
	}
}
