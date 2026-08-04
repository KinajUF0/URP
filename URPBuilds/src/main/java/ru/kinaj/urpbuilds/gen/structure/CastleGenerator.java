package ru.kinaj.urpbuilds.gen.structure;

import java.util.Random;

import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;

import ru.kinaj.urpbuilds.gen.BuildContext;
import ru.kinaj.urpbuilds.gen.Dimensions;
import ru.kinaj.urpbuilds.gen.Generator;
import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.query.BuildQuery;

/** Curtain walls with a walkway, four round corner towers, a gatehouse and a keep in the courtyard. */
public final class CastleGenerator implements Generator {
	private static final int WALL_HEIGHT = 7;
	private static final int TOWER_HEIGHT = 13;

	@Override
	public Dimensions dimensions(BuildQuery query, Random random) {
		int width = query.size().scaleOdd(31);
		int depth = query.size().scale(29);
		return new Dimensions(width, depth, TOWER_HEIGHT + 8);
	}

	@Override
	public void generate(BuildContext context) {
		int half = context.half();
		int back = context.depth() - 1;

		context.clear(-half - 3, 1, -3, half + 3, TOWER_HEIGHT + 8, back + 3);
		context.foundation(-half - 1, -1, half + 1, back + 1);

		courtyard(context, half, back);
		curtainWalls(context, half, back);
		cornerTowers(context, half, back);
		gatehouse(context, half);
		keep(context, half, back);
		wallStairs(context, half, back);
	}

	private void courtyard(BuildContext context, int half, int back) {
		Palette palette = context.palette();
		context.plate(-half, 0, half, back, 0, palette.path());
		context.plate(-half + 2, 2, half - 2, back - 2, 0, palette.path());
	}

	private void curtainWalls(BuildContext context, int half, int back) {
		Palette palette = context.palette();

		// Two block thick walls with a walkway on top.
		for (int offset = 0; offset <= 1; offset++) {
			context.walls(-half + offset, offset, half - offset, back - offset, 1, WALL_HEIGHT - 1, palette.wall());
		}

		context.ring(-half, 0, half, back, WALL_HEIGHT - 1, palette.accent());
		ringPlate(context, half, back, WALL_HEIGHT);
		context.crenellation(-half, 0, half, back, WALL_HEIGHT + 1);
		context.crenellation(-half + 2, 2, half - 2, back - 2, WALL_HEIGHT + 1);

		for (int z = 4; z <= back - 4; z += 6) {
			context.set(-half + 1, WALL_HEIGHT + 1, z, palette.light());
			context.set(half - 1, WALL_HEIGHT + 1, z, palette.light());
		}
	}

	/** Fills the walkway on top of the two block thick curtain wall. */
	private void ringPlate(BuildContext context, int half, int back, int y) {
		Palette palette = context.palette();

		for (int offset = 0; offset <= 2; offset++) {
			context.ring(-half + offset, offset, half - offset, back - offset, y, palette.floor());
		}
	}

	private void cornerTowers(BuildContext context, int half, int back) {
		Palette palette = context.palette();
		double radius = 3.4;

		for (int sideX = -1; sideX <= 1; sideX += 2) {
			for (int sideZ = 0; sideZ <= 1; sideZ++) {
				double centerX = sideX * (half - 1);
				double centerZ = sideZ == 0 ? 1 : back - 1;

				context.cylinder(centerX, centerZ, radius, 0, TOWER_HEIGHT, palette.wall(), false);
				context.cylinder(centerX, centerZ, radius - 1, 1, TOWER_HEIGHT - 1, Blocks.AIR, false);
				context.disc(centerX, centerZ, radius - 1, TOWER_HEIGHT - 1, palette.floor());
				context.circle(centerX, centerZ, radius, TOWER_HEIGHT, palette.accent());
				context.crenellationCircle(centerX, centerZ, radius, TOWER_HEIGHT + 1);
				context.set((int) centerX, TOWER_HEIGHT, (int) centerZ, palette.light());

				context.ladder((int) centerX, 1, (int) centerZ, TOWER_HEIGHT - 2,
						sideZ == 0 ? Direction.SOUTH : Direction.NORTH);
				context.clear((int) centerX, TOWER_HEIGHT - 1, (int) centerZ, (int) centerX, TOWER_HEIGHT - 1, (int) centerZ);

				for (int y = 3; y < TOWER_HEIGHT - 2; y += 4) {
					context.window((int) (centerX + sideX * radius), y, (int) centerZ, y + 1);
				}
			}
		}
	}

	private void gatehouse(BuildContext context, int half) {
		Palette palette = context.palette();

		// Archway through the front wall.
		context.clear(-1, 1, 0, 1, 4, 1);
		context.stairs(-1, 5, 0, palette.wallStairs(), Direction.EAST, true);
		context.stairs(1, 5, 0, palette.wallStairs(), Direction.WEST, true);
		context.set(0, 5, 0, palette.detail());
		context.fill(-1, 5, 1, 1, 5, 1, palette.wall());
		context.fill(-1, 4, 1, 1, 4, 1, Blocks.IRON_BARS);

		for (int side = -1; side <= 1; side += 2) {
			int x = side * 3;
			context.fill(x - 1, 1, -1, x + 1, WALL_HEIGHT + 2, 2, palette.wall());
			context.fill(x, 1, 0, x, WALL_HEIGHT, 1, palette.pillar());
			context.crenellation(x - 1, -1, x + 1, 2, WALL_HEIGHT + 3);
			context.window(x, 4, -1, 5);
			context.hangingLight(side * 2, 4, -1);
		}

		context.plate(-1, -3, 1, -1, 0, palette.path());
		context.foundation(-1, -3, 1, -1, palette.foundation());
	}

	private void keep(BuildContext context, int half, int back) {
		Palette palette = context.palette();
		int keepHalf = Math.max(4, half / 3);
		int keepFront = back - 2 * keepHalf - 4;
		int keepBack = back - 4;
		int keepTop = 11;

		context.plate(-keepHalf, keepFront, keepHalf, keepBack, 0, palette.floor());

		for (int y = 1; y <= keepTop; y++) {
			context.ring(-keepHalf, keepFront, keepHalf, keepBack, y, palette.wall());
		}

		context.clear(-keepHalf + 1, 1, keepFront + 1, keepHalf - 1, keepTop, keepBack - 1);
		context.plate(-keepHalf + 1, keepFront + 1, keepHalf - 1, keepBack - 1, 5, palette.floor());
		context.plate(-keepHalf, keepFront, keepHalf, keepBack, keepTop + 1, palette.floor());
		context.crenellation(-keepHalf, keepFront, keepHalf, keepBack, keepTop + 2);

		for (int x : new int[]{-keepHalf, keepHalf}) {
			context.pillarColumn(x, keepFront, 1, keepTop, palette.pillar());
			context.pillarColumn(x, keepBack, 1, keepTop, palette.pillar());
		}

		context.clear(0, 1, keepFront, 0, 2, keepFront);
		context.door(0, 1, keepFront, palette.door(), BuildContext.FRONT, false);

		for (int y : new int[]{3, 8}) {
			for (int x = -keepHalf + 2; x <= keepHalf - 2; x += 3) {
				context.window(x, y, keepFront, y + 1);
				context.window(x, y, keepBack, y + 1);
			}
		}

		context.hangingLight(0, 4, keepFront + 2);
		context.hangingLight(0, keepTop, keepFront + 2);

		// Ladder up to the roof of the keep.
		context.ladder(keepHalf - 1, 1, keepBack - 1, keepTop, Direction.NORTH);
		context.clear(keepHalf - 1, 5, keepBack - 1, keepHalf - 1, 5, keepBack - 1);
		context.clear(keepHalf - 1, keepTop + 1, keepBack - 1, keepHalf - 1, keepTop + 1, keepBack - 1);
	}

	private void wallStairs(BuildContext context, int half, int back) {
		Palette palette = context.palette();

		for (int side = -1; side <= 1; side += 2) {
			int x = side * (half - 3);

			for (int step = 0; step < WALL_HEIGHT; step++) {
				context.stairs(x, 1 + step, 4 + step, palette.wallStairs(), Direction.SOUTH, false);
				context.set(x, step, 4 + step, palette.wall());
			}
		}
	}
}
