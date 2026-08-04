package ru.kinaj.urpbuilds.gen.structure;

import java.util.Random;

import ru.kinaj.urpbuilds.gen.BuildContext;
import ru.kinaj.urpbuilds.gen.Dimensions;
import ru.kinaj.urpbuilds.gen.Generator;
import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.query.BuildQuery;

/**
 * Arched bridge running away from the builder. When no length is given the generator looks ahead for the
 * far bank itself, so "мост" across a river usually lands where it should.
 */
public final class BridgeGenerator implements Generator {
	private static final int MAX_SCAN = 180;
	private static final int SPAN = 10;

	@Override
	public Dimensions dimensions(BuildQuery query, Random random) {
		int width = Math.max(5, query.size().scaleOdd(7));
		int length = query.lengthOr(40);
		return new Dimensions(width, length, 12);
	}

	@Override
	public void generate(BuildContext context) {
		Palette palette = context.palette();
		int half = context.half();
		int length = context.query().lengthOr(findFarBank(context));

		deck(context, half, length);
		arches(context, half, length);

		for (int z = 0; z <= length; z += 5) {
			railingPost(context, -half, z);
			railingPost(context, half, z);
		}

		for (int z = 0; z <= length; z++) {
			context.set(-half, 1, z, palette.lowWall());
			context.set(half, 1, z, palette.lowWall());
		}

		context.plate(-half + 1, -2, half - 1, -1, 0, palette.path());
		context.foundation(-half + 1, -2, half - 1, -1);
	}

	/** Walks forward until the ground comes back up after a dip, which is where the bridge should land. */
	private int findFarBank(BuildContext context) {
		boolean overGap = false;

		for (int z = 1; z < MAX_SCAN; z++) {
			int terrain = context.terrainY(0, z);

			if (terrain <= -2) {
				overGap = true;
			} else if (overGap && terrain >= -1) {
				return z + 1;
			}
		}

		return 40;
	}

	private void deck(BuildContext context, int half, int length) {
		Palette palette = context.palette();

		for (int z = 0; z <= length; z++) {
			context.plate(-half, z, half, z, 0, palette.floor());
			context.plate(-half + 1, z, half - 1, z, 0, palette.path());
			context.clear(-half, 1, z, half, 4, z);
		}
	}

	/**
	 * Spandrels between piers: the underside follows a circle, so the bridge reads as a run of arches
	 * rather than a wall dropped into the water.
	 */
	private void arches(BuildContext context, int half, int length) {
		Palette palette = context.palette();
		int radius = SPAN / 2;

		for (int start = 0; start < length; start += SPAN) {
			int end = Math.min(length, start + SPAN);
			int middle = (start + end) / 2;
			int spanRadius = Math.max(2, (end - start) / 2);

			for (int z = start; z <= end; z++) {
				double offset = z - middle;
				double curve = Math.sqrt(Math.max(0.0, spanRadius * spanRadius - offset * offset));
				int drop = spanRadius - (int) Math.round(curve);

				for (int x = -half; x <= half; x++) {
					for (int y = -1; y >= -drop - 1; y--) {
						if (y < context.terrainY(x, z) - 1) {
							continue;
						}

						context.set(x, y, z, y == -1 ? palette.accent() : palette.wall());
					}
				}
			}

			pier(context, half, start, radius);
		}

		pier(context, half, length, radius);
	}

	private void pier(BuildContext context, int half, int z, int radius) {
		Palette palette = context.palette();
		context.foundation(-half, z - 1, half, z, palette.foundation());

		for (int x = -half; x <= half; x++) {
			context.set(x, -1, z, palette.accent());
		}
	}

	private void railingPost(BuildContext context, int x, int z) {
		Palette palette = context.palette();
		context.set(x, 1, z, palette.wall());
		context.set(x, 2, z, palette.fence());
		context.hangingLight(x, 3, z);
	}
}
