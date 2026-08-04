package ru.kinaj.urpbuilds.gen.structure;

import java.util.Random;

import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;

import ru.kinaj.urpbuilds.gen.BuildContext;
import ru.kinaj.urpbuilds.gen.Dimensions;
import ru.kinaj.urpbuilds.gen.Generator;
import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.query.BuildQuery;

/** Open pavilion: round platform, ring of columns, railings, benches and a conical roof. */
public final class GazeboGenerator implements Generator {
	@Override
	public Dimensions dimensions(BuildQuery query, Random random) {
		int radius = radius(query);
		int span = radius * 2 + 7;
		return new Dimensions(span, span, radius + 9);
	}

	private static int radius(BuildQuery query) {
		return Math.max(3, query.size().scale(4));
	}

	@Override
	public void generate(BuildContext context) {
		Palette palette = context.palette();
		int radius = radius(context.query());
		double centerZ = radius + 3;
		int columnTop = 4;

		context.clear(-radius - 3, 1, 0, radius + 3, radius + 9, (int) centerZ + radius + 3);
		context.foundation(-radius - 2, 0, radius + 2, (int) centerZ + radius + 2);

		context.disc(0, centerZ, radius + 1, 0, palette.path());
		context.disc(0, centerZ, radius, 0, palette.floor());
		context.circle(0, centerZ, radius, 0, palette.accent());

		int columns = Math.max(6, radius * 2);
		int entrance = -1;

		for (int i = 0; i < columns; i++) {
			double angle = 2 * Math.PI * i / columns;
			int x = (int) Math.round(Math.cos(angle) * radius);
			int z = (int) Math.round(centerZ + Math.sin(angle) * radius);
			boolean isEntrance = Math.abs(x) <= 1 && z < centerZ;

			if (isEntrance) {
				entrance = z;
				continue;
			}

			context.pillarColumn(x, z, 1, columnTop, palette.pillar());
			context.set(x, 1, z, palette.wall());
		}

		railing(context, radius, centerZ, entrance);

		context.circle(0, centerZ, radius, columnTop + 1, palette.accent());
		context.cone(0, centerZ, radius + 0.6, columnTop + 2, palette.roof());
		context.set(0, columnTop, (int) centerZ, palette.fence());
		context.hangingLight(0, columnTop - 1, (int) centerZ);

		benches(context, radius, centerZ);
		context.plate(-1, 0, 1, (int) centerZ - radius, 0, palette.path());
	}

	/** Fence between the columns, left open where the path arrives. */
	private void railing(BuildContext context, int radius, double centerZ, int entranceZ) {
		Palette palette = context.palette();
		int steps = Math.max(16, radius * 8);

		for (int i = 0; i < steps; i++) {
			double angle = 2 * Math.PI * i / steps;
			int x = (int) Math.round(Math.cos(angle) * radius);
			int z = (int) Math.round(centerZ + Math.sin(angle) * radius);

			if (Math.abs(x) <= 1 && z <= entranceZ + 1 && entranceZ >= 0) {
				continue;
			}

			if (context.peek(x, 1, z).isOf(palette.wall())) {
				continue;
			}

			context.set(x, 1, z, palette.fence());
		}
	}

	private void benches(BuildContext context, int radius, double centerZ) {
		Palette palette = context.palette();

		for (int i = 0; i < 4; i++) {
			double angle = Math.PI / 2 * i + Math.PI / 4;
			int x = (int) Math.round(Math.cos(angle) * (radius - 1));
			int z = (int) Math.round(centerZ + Math.sin(angle) * (radius - 1));
			Direction facing = Math.abs(Math.cos(angle)) > Math.abs(Math.sin(angle))
					? (Math.cos(angle) > 0 ? Direction.WEST : Direction.EAST)
					: (Math.sin(angle) > 0 ? Direction.NORTH : Direction.SOUTH);

			context.stairs(x, 1, z, palette.wallStairs(), facing, false);
		}

		context.set(0, 1, (int) centerZ + radius - 1, Blocks.FLOWER_POT);
	}
}
