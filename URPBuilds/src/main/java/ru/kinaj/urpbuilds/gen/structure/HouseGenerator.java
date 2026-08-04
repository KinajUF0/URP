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

/** A liveable house: gable roof, framed windows, furnished rooms and a path to the door. */
public final class HouseGenerator implements Generator {
	static final int STOREY = 4;

	@Override
	public Dimensions dimensions(BuildQuery query, Random random) {
		int width = query.size().scaleOdd(9);
		int depth = query.size().scale(11);
		int floors = floors(query);
		int height = floors * STOREY + Math.min(6, width / 2) + 3;
		return new Dimensions(width, depth, height);
	}

	static int floors(BuildQuery query) {
		int automatic = query.size().ordinal() >= SizeClass.LARGE.ordinal() ? 2 : 1;
		return Math.min(6, query.floorsOr(automatic));
	}

	@Override
	public void generate(BuildContext context) {
		Palette palette = context.palette();
		int half = context.half();
		int back = context.depth() - 1;
		int floors = floors(context.query());
		int wallTop = floors * STOREY;
		int roofRise = Math.min(6, half + 1);

		context.clear(-half - 2, 1, -2, half + 2, wallTop + roofRise + 3, back + 2);
		context.foundation(-half - 1, -1, half + 1, back + 1);
		context.plate(-half, 0, half, back, 0, palette.floor());
		context.ring(-half, 0, half, back, 0, palette.foundation());

		for (int floor = 0; floor < floors; floor++) {
			storey(context, floor, half, back);
		}

		// The attic floor doubles as the ceiling of the top storey.
		context.plate(-half, 0, half, back, wallTop, palette.beam());
		context.gableRoof(-half, 0, half, back, wallTop + 1, 1, roofRise);
		context.gableEnd(-half, half, 0, wallTop + 1, roofRise, palette.wall());
		context.gableEnd(-half, half, back, wallTop + 1, roofRise, palette.wall());
		atticWindow(context, half, back, wallTop);

		if (floors > 1) {
			interiorStairs(context, half, floors);
		}

		entrance(context);
		chimney(context, half, back, wallTop, roofRise);
		yard(context);

		for (int floor = 0; floor < floors; floor++) {
			furnish(context, floor, half, back);
		}
	}

	private void storey(BuildContext context, int floor, int half, int back) {
		Palette palette = context.palette();
		int base = floor * STOREY;
		int top = base + STOREY;

		if (floor > 0) {
			context.plate(-half + 1, 1, half - 1, back - 1, base, palette.floor());
		}

		context.walls(-half, 0, half, back, base + 1, top - 1, palette.wall());

		for (int x : new int[]{-half, half}) {
			for (int z : new int[]{0, back}) {
				context.pillarColumn(x, z, base + 1, top, palette.pillar());
			}
		}

		// String course between storeys, which reads as a floor line from outside.
		context.ring(-half, 0, half, back, top, palette.accent());

		windows(context, base, half, back, floor);
	}

	private void windows(BuildContext context, int base, int half, int back, int floor) {
		int low = base + 2;
		int high = base + 3;
		int middle = back / 2;

		for (int offset = 0; offset <= middle - 1; offset += 3) {
			for (int z : new int[]{middle - offset, middle + offset}) {
				if (z < 1 || z > back - 1) {
					continue;
				}

				frameWindow(context, -half, low, z, high);
				frameWindow(context, half, low, z, high);
			}
		}

		for (int offset = 0; offset <= half - 2; offset += 3) {
			for (int x : new int[]{-offset, offset}) {
				boolean doorway = floor == 0 && x == 0;

				if (!doorway) {
					frameWindow(context, x, low, 0, high);
				}

				frameWindow(context, x, low, back, high);
			}
		}
	}

	private void atticWindow(BuildContext context, int half, int back, int wallTop) {
		if (half < 3) {
			return;
		}

		context.window(0, wallTop + 2, 0, wallTop + 3);
		context.window(0, wallTop + 2, back, wallTop + 3);
	}

	private void frameWindow(BuildContext context, int x, int y1, int z, int y2) {
		context.window(x, y1, z, y2);
		context.set(x, y2 + 1, z, context.palette().accent());
	}

	private void entrance(BuildContext context) {
		Palette palette = context.palette();

		context.clear(0, 1, 0, 0, 2, 0);
		context.door(0, 1, 0, palette.door(), BuildContext.FRONT, false);
		context.set(0, 3, 0, palette.detail());

		for (int x = -2; x <= 2; x++) {
			context.set(x, 4, -1, palette.roof());
			context.slab(x, 5, -1, palette.roofSlab(), false);
		}

		context.hangingLight(-2, 3, -1);
		context.hangingLight(2, 3, -1);
	}

	private void chimney(BuildContext context, int half, int back, int wallTop, int roofRise) {
		Palette palette = context.palette();
		int x = -half + 1;
		int z = back - 1;
		int top = wallTop + roofRise + 2;

		context.column(x, z, 1, top, palette.foundation());
		context.fill(x, 2, z, x, 3, z, Blocks.AIR);
		context.set(x, 1, z, Blocks.CAMPFIRE);
		context.set(x, top + 1, z, Blocks.CAMPFIRE);
	}

	private void yard(BuildContext context) {
		Palette palette = context.palette();

		context.foundation(-1, -5, 1, -2, palette.foundation());
		context.plate(-1, -5, 1, -2, 0, palette.path());

		for (int x : new int[]{-2, 2}) {
			context.set(x, 1, -4, palette.fence());
			context.hangingLight(x, 2, -4);
		}
	}

	private void furnish(BuildContext context, int floor, int half, int back) {
		Palette palette = context.palette();
		int base = floor * STOREY;

		context.hangingLight(0, base + STOREY - 1, back / 2);

		if (floor == 0) {
			context.facing(half - 1, base + 1, 2, Blocks.CRAFTING_TABLE, Direction.WEST);
			context.facing(half - 1, base + 1, 3, Blocks.FURNACE, Direction.WEST);
			context.facing(-half + 2, base + 1, back - 1, Blocks.CHEST, BuildContext.FRONT);
			context.carpet(0, base + 1, back / 2);
		} else {
			context.bed(-half + 2, base + 1, back - 2, Blocks.RED_BED, BuildContext.FRONT);
			context.set(half - 1, base + 1, back - 2, Blocks.BOOKSHELF);
			context.facing(half - 1, base + 1, back - 3, Blocks.LECTERN, Direction.WEST);
			context.carpet(0, base + 1, back / 2);
		}
	}

	private void interiorStairs(BuildContext context, int half, int floors) {
		Palette palette = context.palette();
		int x = half - 1;

		for (int floor = 0; floor < floors - 1; floor++) {
			int base = floor * STOREY;

			// Opening for the flight to arrive through, cut before the steps are placed.
			context.clear(x, base + STOREY, 1, x, base + STOREY, STOREY + 1);

			for (int step = 0; step < STOREY; step++) {
				context.stairs(x, base + 1 + step, 1 + step, palette.wallStairs(), Direction.SOUTH, false);
			}
		}
	}
}
