package ru.kinaj.urpbuilds.gen.structure;

import java.util.Random;

import net.minecraft.block.Blocks;

import ru.kinaj.urpbuilds.gen.BuildContext;
import ru.kinaj.urpbuilds.gen.Dimensions;
import ru.kinaj.urpbuilds.gen.Generator;
import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.query.BuildQuery;

/** Stepped pyramid with a corridor from the front face down into a burial chamber. */
public final class PyramidGenerator implements Generator {
	@Override
	public Dimensions dimensions(BuildQuery query, Random random) {
		int width = query.size().scaleOdd(23);
		return new Dimensions(width, width, width / 2 + 3);
	}

	@Override
	public void generate(BuildContext context) {
		Palette palette = context.palette();
		int half = context.half();
		int steps = half;

		context.clear(-half - 1, 1, -1, half + 1, steps + 3, 2 * half + 1);
		context.foundation(-half, 0, half, 2 * half);
		context.plate(-half, 0, half, 2 * half, 0, palette.foundation());

		for (int level = 0; level <= steps; level++) {
			int inset = level;
			int y = level;
			int x1 = -half + inset;
			int x2 = half - inset;
			int z1 = inset;
			int z2 = 2 * half - inset;

			if (x1 > x2 || z1 > z2) {
				break;
			}

			context.plate(x1, z1, x2, z2, y, level % 4 == 0 ? palette.accent() : palette.wall());
			context.ring(x1, z1, x2, z2, y, palette.wall());

			if (level % 4 == 0) {
				context.set(x1, y, z1, palette.detail());
				context.set(x2, y, z1, palette.detail());
				context.set(x1, y, z2, palette.detail());
				context.set(x2, y, z2, palette.detail());
			}
		}

		corridor(context, half);
		chamber(context, half);
		entranceFacade(context, half);
	}

	/** Sloped passage from the front face down to the chamber under the centre. */
	private void corridor(BuildContext context, int half) {
		Palette palette = context.palette();
		int depth = Math.max(3, half / 3);

		for (int step = 0; step < half; step++) {
			int z = step;
			int y = -Math.min(depth, step / 2);

			context.clear(-1, y + 1, z, 1, y + 3, z);
			context.plate(-1, z, 1, z, y, palette.floor());
			context.set(-2, y + 1, z, palette.wall());
			context.set(2, y + 1, z, palette.wall());
			context.set(-2, y + 2, z, palette.wall());
			context.set(2, y + 2, z, palette.wall());
			context.plate(-1, z, 1, z, y + 4, palette.wall());

			if (step % 5 == 0) {
				context.set(-1, y + 3, z, palette.light());
			}
		}
	}

	private void chamber(BuildContext context, int half) {
		Palette palette = context.palette();
		int depth = Math.max(3, half / 3);
		int centerZ = half;
		int y = -depth;

		context.clear(-3, y + 1, centerZ - 3, 3, y + 4, centerZ + 3);
		context.plate(-4, centerZ - 4, 4, centerZ + 4, y, palette.floor());
		context.plate(-4, centerZ - 4, 4, centerZ + 4, y + 5, palette.wall());

		for (int level = y + 1; level <= y + 4; level++) {
			context.ring(-4, centerZ - 4, 4, centerZ + 4, level, palette.wall());
		}

		for (int x : new int[]{-3, 3}) {
			for (int z : new int[]{centerZ - 3, centerZ + 3}) {
				context.pillarColumn(x, z, y + 1, y + 4, palette.pillar());
				context.set(x, y + 4, z, palette.light());
			}
		}

		context.plate(-1, centerZ - 1, 1, centerZ + 1, y + 1, palette.detail());
		context.facing(0, y + 2, centerZ, Blocks.CHEST, BuildContext.FRONT);
	}

	private void entranceFacade(BuildContext context, int half) {
		Palette palette = context.palette();

		context.clear(-1, 1, 0, 1, 3, 0);
		context.set(0, 4, 0, palette.detail());
		context.set(-2, 1, -1, palette.detail());
		context.set(2, 1, -1, palette.detail());
		context.plate(-2, -3, 2, -1, 0, palette.path());
		context.foundation(-2, -3, 2, -1, palette.foundation());
		context.set(-2, 2, -1, palette.light());
		context.set(2, 2, -1, palette.light());
	}
}
