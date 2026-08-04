package ru.kinaj.urpbuilds.gen.structure;

import java.util.Random;

import net.minecraft.util.math.Direction;

import ru.kinaj.urpbuilds.gen.BuildContext;
import ru.kinaj.urpbuilds.gen.Dimensions;
import ru.kinaj.urpbuilds.gen.Generator;
import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.query.BuildQuery;

/** Defensive wall across the builder's view, with a walkway, battlements and stair towers. */
public final class WallGenerator implements Generator {
	private static final int HEIGHT = 6;
	private static final int THICKNESS = 3;
	private static final int TOWER_SPACING = 24;

	@Override
	public Dimensions dimensions(BuildQuery query, Random random) {
		int length = query.lengthOr(query.size().scale(41));

		if (length % 2 == 0) {
			length++;
		}

		return new Dimensions(length, THICKNESS + HEIGHT + 3, HEIGHT + 6);
	}

	@Override
	public void generate(BuildContext context) {
		Palette palette = context.palette();
		int half = context.half();

		context.clear(-half - 1, 1, -1, half + 1, HEIGHT + 6, THICKNESS + HEIGHT + 2);
		context.foundation(-half, 0, half, THICKNESS);

		context.fill(-half, 0, 0, half, HEIGHT - 1, THICKNESS - 1, palette.wall());
		context.fill(-half, 0, 0, half, 0, THICKNESS - 1, palette.foundation());
		context.plate(-half, 0, half, THICKNESS - 1, HEIGHT, palette.floor());

		for (int x = -half; x <= half; x++) {
			boolean merlon = (x + half) % 2 == 0;
			context.set(x, HEIGHT + 1, 0, merlon ? palette.wall() : palette.lowWall());
			context.set(x, HEIGHT + 1, THICKNESS - 1, merlon ? palette.wall() : palette.lowWall());

			if ((x + half) % 6 == 3) {
				context.window(x, HEIGHT - 2, 0, HEIGHT - 2);
			}

			if ((x + half) % 8 == 4) {
				context.set(x, HEIGHT + 1, 1, palette.light());
			}
		}

		for (int x = -half + 2; x <= half - 2; x += TOWER_SPACING) {
			tower(context, x);
		}

		stairs(context, half);
	}

	private void tower(BuildContext context, int centerX) {
		Palette palette = context.palette();
		int top = HEIGHT + 4;

		context.fill(centerX - 2, 0, -1, centerX + 2, top, THICKNESS, palette.wall());
		context.clear(centerX - 1, 1, 0, centerX + 1, top - 1, THICKNESS - 1);
		context.plate(centerX - 2, -1, centerX + 2, THICKNESS, top, palette.floor());
		context.crenellation(centerX - 2, -1, centerX + 2, THICKNESS, top + 1);

		for (int y : new int[]{2, top - 3}) {
			context.window(centerX, y, -1, y + 1);
		}

		context.ladder(centerX + 1, 1, THICKNESS - 1, top - 1, BuildContext.FRONT);
		context.clear(centerX + 1, top, THICKNESS - 1, centerX + 1, top, THICKNESS - 1);
		context.hangingLight(centerX - 1, top - 1, 1);
		context.clear(centerX, 1, THICKNESS, centerX, 2, THICKNESS);
		context.door(centerX, 1, THICKNESS, palette.door(), BuildContext.FRONT.getOpposite(), false);
	}

	private void stairs(BuildContext context, int half) {
		Palette palette = context.palette();

		for (int side = -1; side <= 1; side += 2) {
			int x = side * (half - 4);

			for (int step = 0; step < HEIGHT; step++) {
				int z = THICKNESS + HEIGHT - 1 - step;
				context.stairs(x, 1 + step, z, palette.wallStairs(), BuildContext.FRONT, false);
				context.fill(x, 0, z, x, step, z, palette.wall());
			}
		}
	}
}
