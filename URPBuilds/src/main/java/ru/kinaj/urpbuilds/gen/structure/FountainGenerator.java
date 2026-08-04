package ru.kinaj.urpbuilds.gen.structure;

import java.util.Random;

import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;

import ru.kinaj.urpbuilds.gen.BuildContext;
import ru.kinaj.urpbuilds.gen.Dimensions;
import ru.kinaj.urpbuilds.gen.Generator;
import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.query.BuildQuery;

/** Round fountain: paved plaza, walled basin, tiered centre piece with water and lanterns on posts. */
public final class FountainGenerator implements Generator {
	@Override
	public Dimensions dimensions(BuildQuery query, Random random) {
		int radius = radius(query);
		int span = radius * 2 + 9;
		return new Dimensions(span, span, radius + 8);
	}

	private static int radius(BuildQuery query) {
		return Math.max(3, query.size().scale(5));
	}

	@Override
	public void generate(BuildContext context) {
		Palette palette = context.palette();
		int radius = radius(context.query());
		double centerZ = radius + 4;

		context.clear(-radius - 5, 1, 0, radius + 5, radius + 8, (int) centerZ + radius + 5);
		context.foundation(-radius - 4, 0, radius + 4, (int) centerZ + radius + 4);

		context.disc(0, centerZ, radius + 4, 0, palette.path());
		context.circle(0, centerZ, radius + 4, 0, palette.accent());
		context.disc(0, centerZ, radius, 0, palette.floor());

		// Basin.
		context.circle(0, centerZ, radius, 1, palette.lowWall());
		context.disc(0, centerZ, radius - 1, 0, palette.accent());
		context.disc(0, centerZ, radius - 1, 1, Blocks.WATER);

		// Tiered centre piece; the water spills from the top down into the basin.
		context.disc(0, centerZ, 2.2, 1, palette.wall());
		context.disc(0, centerZ, 2.2, 2, palette.accent());
		context.disc(0, centerZ, 1.2, 3, palette.wall());
		context.circle(0, centerZ, 1.2, 4, palette.wallSlab());
		context.set(0, 4, (int) centerZ, palette.detail());
		context.set(0, 5, (int) centerZ, Blocks.WATER);

		rim(context, radius, centerZ);
		posts(context, radius, centerZ);
	}

	/** Seats and steps around the basin so the fountain is not a bare tub. */
	private void rim(BuildContext context, int radius, double centerZ) {
		Palette palette = context.palette();

		for (int i = 0; i < 4; i++) {
			double angle = Math.PI / 2 * i + Math.PI / 4;
			int x = (int) Math.round(Math.cos(angle) * (radius + 2));
			int z = (int) Math.round(centerZ + Math.sin(angle) * (radius + 2));
			Direction facing = Math.abs(Math.cos(angle)) > Math.abs(Math.sin(angle))
					? (Math.cos(angle) > 0 ? Direction.WEST : Direction.EAST)
					: (Math.sin(angle) > 0 ? Direction.NORTH : Direction.SOUTH);

			context.stairs(x, 1, z, palette.wallStairs(), facing, false);
		}
	}

	private void posts(BuildContext context, int radius, double centerZ) {
		Palette palette = context.palette();

		for (int i = 0; i < 4; i++) {
			double angle = Math.PI / 2 * i;
			int x = (int) Math.round(Math.cos(angle) * (radius + 3));
			int z = (int) Math.round(centerZ + Math.sin(angle) * (radius + 3));

			context.set(x, 1, z, palette.wall());
			context.set(x, 2, z, palette.fence());
			context.set(x, 3, z, palette.fence());
			context.hangingLight(x, 4, z);
		}
	}
}
