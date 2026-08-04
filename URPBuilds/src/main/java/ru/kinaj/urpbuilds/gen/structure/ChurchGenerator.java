package ru.kinaj.urpbuilds.gen.structure;

import java.util.Random;

import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;

import ru.kinaj.urpbuilds.gen.BuildContext;
import ru.kinaj.urpbuilds.gen.Dimensions;
import ru.kinaj.urpbuilds.gen.Generator;
import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.query.BuildQuery;

/** A nave with arched windows and columns, a bell tower over the entrance and an altar at the far end. */
public final class ChurchGenerator implements Generator {
	private static final int NAVE_HEIGHT = 9;

	@Override
	public Dimensions dimensions(BuildQuery query, Random random) {
		int width = query.size().scaleOdd(13);
		int depth = query.size().scale(21);
		return new Dimensions(width, depth, NAVE_HEIGHT + width + 12);
	}

	@Override
	public void generate(BuildContext context) {
		int half = context.half();
		int back = context.depth() - 1;
		int towerDepth = 5;
		int roofRise = Math.min(7, half + 1);

		context.clear(-half - 3, 1, -towerDepth - 4, half + 3, NAVE_HEIGHT + roofRise + 18, back + 3);
		context.foundation(-half - 2, -towerDepth - 2, half + 2, back + 2);

		plaza(context, half, back, towerDepth);
		nave(context, half, back, roofRise);
		tower(context, towerDepth, half);
		interior(context, half, back);
	}

	private void plaza(BuildContext context, int half, int back, int towerDepth) {
		Palette palette = context.palette();
		context.plate(-half - 2, -towerDepth - 2, half + 2, back + 2, 0, palette.path());
		context.plate(-half, 0, half, back, 0, palette.floor());
	}

	private void nave(BuildContext context, int half, int back, int roofRise) {
		Palette palette = context.palette();

		for (int y = 1; y <= NAVE_HEIGHT; y++) {
			context.ring(-half, 0, half, back, y, palette.wall());
		}

		context.clear(-half + 1, 1, 1, half - 1, NAVE_HEIGHT, back - 1);

		// Buttresses read as ribs along the outside of the nave.
		for (int z = 3; z <= back - 3; z += 4) {
			for (int x : new int[]{-half, half}) {
				context.pillarColumn(x, z, 1, NAVE_HEIGHT, palette.pillar());
				context.set(x + (x < 0 ? -1 : 1), 1, z, palette.wall());
				context.set(x + (x < 0 ? -1 : 1), 2, z, palette.wall());
				context.stairs(x + (x < 0 ? -1 : 1), 3, z, palette.wallStairs(),
						x < 0 ? Direction.EAST : Direction.WEST, false);
			}

			archedWindow(context, -half, z + 1, 4);
			archedWindow(context, half, z + 1, 4);
		}

		context.ring(-half, 0, half, back, NAVE_HEIGHT + 1, palette.accent());
		context.plate(-half, 0, half, back, NAVE_HEIGHT + 1, palette.beam());
		context.gableRoof(-half, 0, half, back, NAVE_HEIGHT + 2, 1, roofRise);
		context.gableEnd(-half, half, back, NAVE_HEIGHT + 2, roofRise, palette.wall());

		// Great window over the altar.
		context.window(0, 5, back, 8);
		context.window(-1, 5, back, 7);
		context.window(1, 5, back, 7);
	}

	private void archedWindow(BuildContext context, int x, int z, int baseY) {
		Palette palette = context.palette();
		context.window(x, baseY, z, baseY + 3);
		context.set(x, baseY + 4, z, palette.detail());
		context.set(x, baseY - 1, z, palette.accent());
	}

	private void tower(BuildContext context, int towerDepth, int half) {
		Palette palette = context.palette();
		int towerHalf = 2;
		int towerTop = NAVE_HEIGHT + 9;

		for (int y = 1; y <= towerTop; y++) {
			context.ring(-towerHalf, -towerDepth, towerHalf, 0, y, palette.wall());
		}

		context.clear(-towerHalf + 1, 1, -towerDepth + 1, towerHalf - 1, towerTop - 1, 0);
		context.plate(-towerHalf, -towerDepth, towerHalf, 0, 0, palette.floor());

		for (int x : new int[]{-towerHalf, towerHalf}) {
			context.pillarColumn(x, -towerDepth, 1, towerTop, palette.pillar());
			context.pillarColumn(x, 0, 1, towerTop, palette.pillar());
		}

		// Doorway into the church and the arch above it.
		context.clear(0, 1, -towerDepth, 0, 3, -towerDepth);
		context.door(0, 1, -towerDepth, palette.door(), BuildContext.FRONT, false);
		context.stairs(-1, 4, -towerDepth, palette.wallStairs(), Direction.EAST, true);
		context.stairs(1, 4, -towerDepth, palette.wallStairs(), Direction.WEST, true);
		context.set(0, 4, -towerDepth, palette.detail());
		context.clear(-1, 1, 0, 1, 4, 0);

		// Belfry openings and the bell itself.
		for (int y = towerTop - 4; y <= towerTop - 2; y++) {
			context.window(0, y, -towerDepth, y);
			context.window(-towerHalf, y, -towerDepth / 2, y);
			context.window(towerHalf, y, -towerDepth / 2, y);
		}

		context.set(0, towerTop - 2, -towerDepth / 2, Blocks.BELL);
		context.plate(-towerHalf, -towerDepth, towerHalf, 0, towerTop, palette.floor());
		// Hatch above the ladder, otherwise the belfry roof cannot be reached.
		context.clear(0, towerTop, -1, 0, towerTop, -1);
		context.crenellation(-towerHalf, -towerDepth, towerHalf, 0, towerTop + 1);
		spire(context, towerHalf, towerDepth, towerTop + 2);

		context.ladder(0, 1, -1, towerTop - 3, BuildContext.FRONT);
		context.hangingLight(0, 4, -towerDepth / 2);
	}

	private void spire(BuildContext context, int towerHalf, int towerDepth, int baseY) {
		Palette palette = context.palette();
		int left = -towerHalf;
		int right = towerHalf;
		int front = -towerDepth;
		int back = 0;
		int y = baseY;

		while (left <= right && front <= back) {
			context.ring(left, front, right, back, y, palette.roof());
			left++;
			right--;
			front++;
			back--;
			y++;
		}

		context.set(0, y, -towerDepth / 2, palette.light());
	}

	private void interior(BuildContext context, int half, int back) {
		Palette palette = context.palette();

		// Aisle and pews.
		for (int z = 2; z <= back - 5; z++) {
			context.carpet(0, 1, z);

			if (z % 2 == 0) {
				for (int x = -half + 2; x <= -1; x++) {
					context.stairs(x, 1, z, palette.wallStairs(), Direction.SOUTH, false);
				}

				for (int x = 1; x <= half - 2; x++) {
					context.stairs(x, 1, z, palette.wallStairs(), Direction.SOUTH, false);
				}
			}
		}

		// Columns carrying the roof.
		for (int z = 4; z <= back - 6; z += 5) {
			for (int x : new int[]{-half + 1, half - 1}) {
				context.pillarColumn(x, z, 1, NAVE_HEIGHT - 1, palette.pillar());
				context.stairs(x, NAVE_HEIGHT, z, palette.wallStairs(), Direction.NORTH, true);
			}

			context.hangingLight(-half + 3, NAVE_HEIGHT, z);
			context.hangingLight(half - 3, NAVE_HEIGHT, z);
		}

		// Altar platform at the far end.
		int altar = back - 3;
		context.plate(-3, altar, 3, back - 1, 1, palette.accent());
		context.plate(-2, altar + 1, 2, back - 1, 2, palette.accent());

		for (int x = -3; x <= 3; x++) {
			context.stairs(x, 1, altar - 1, palette.wallStairs(), Direction.NORTH, false);
		}

		context.set(0, 3, back - 2, palette.detail());
		context.set(-2, 3, back - 2, palette.light());
		context.set(2, 3, back - 2, palette.light());
		context.facing(0, 3, altar + 1, Blocks.LECTERN, BuildContext.FRONT);
	}
}
