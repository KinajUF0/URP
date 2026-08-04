package ru.kinaj.urpbuilds.gen.structure;

import java.util.Random;

import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;

import ru.kinaj.urpbuilds.gen.BuildContext;
import ru.kinaj.urpbuilds.gen.Dimensions;
import ru.kinaj.urpbuilds.gen.Generator;
import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.query.BuildQuery;

/** Windmill: round mill house with a conical cap and a sail cross on the front. */
public final class WindmillGenerator implements Generator {
	@Override
	public Dimensions dimensions(BuildQuery query, Random random) {
		int radius = radius(query);
		int height = height(query);
		int sail = sailLength(query);
		return new Dimensions(Math.max(radius * 2 + 3, sail * 2 + 3), radius * 2 + 7, height + radius + sail + 4);
	}

	private static int radius(BuildQuery query) {
		return Math.max(3, query.size().scale(4));
	}

	private static int height(BuildQuery query) {
		return Math.max(9, query.size().scale(12));
	}

	private static int sailLength(BuildQuery query) {
		return Math.max(4, query.size().scale(6));
	}

	@Override
	public void generate(BuildContext context) {
		Palette palette = context.palette();
		int radius = radius(context.query());
		int height = height(context.query());
		int sail = sailLength(context.query());
		double centerZ = radius + 3;
		int hubY = height - 1;

		context.clear(-sail - 2, 1, 0, sail + 2, hubY + sail + 4, (int) centerZ + radius + 3);
		context.foundation(-radius - 2, 0, radius + 2, (int) centerZ + radius + 2);

		context.disc(0, centerZ, radius + 2, 0, palette.path());
		context.cylinder(0, centerZ, radius, 0, 0, palette.foundation(), false);
		context.cylinder(0, centerZ, radius, 1, height, palette.wall(), false);
		context.cylinder(0, centerZ, radius - 1, 1, height, Blocks.AIR, false);

		for (int y = 4; y <= height; y += 4) {
			context.circle(0, centerZ, radius, y, palette.accent());
			context.disc(0, centerZ, radius - 1, y, palette.floor());
			context.clear(radius - 1, y, (int) centerZ, radius - 1, y, (int) centerZ);
		}

		context.disc(0, centerZ, radius, height, palette.beam());
		context.cone(0, centerZ, radius + 0.6, height + 1, palette.roof());

		int doorZ = (int) (centerZ - radius);
		context.clear(0, 1, doorZ, 0, 2, doorZ);
		context.door(0, 1, doorZ, palette.door(), BuildContext.FRONT, false);

		context.ladder(radius - 1, 1, (int) centerZ + 1, height - 2, BuildContext.FRONT);
		context.set(-radius + 1, 1, (int) centerZ, Blocks.GRINDSTONE);
		context.facing(-radius + 1, 1, (int) centerZ + 1, Blocks.BARREL, Direction.EAST);
		context.hangingLight(0, 3, (int) centerZ);
		context.window(-radius, 5, (int) centerZ, 6);
		context.window(radius, 5, (int) centerZ, 6);

		sails(context, radius, centerZ, hubY, sail);
	}

	/**
	 * Sail cross on the front wall. The arms are drawn in the vertical plane in front of the mill so they
	 * read as blades from every angle a builder is likely to look from.
	 */
	private void sails(BuildContext context, int radius, double centerZ, int hubY, int sail) {
		Palette palette = context.palette();
		int z = (int) (centerZ - radius - 1);

		context.set(0, hubY, z + 1, palette.beam());
		context.set(0, hubY, z, palette.detail());

		for (int step = 1; step <= sail; step++) {
			context.set(step, hubY, z, palette.fence());
			context.set(-step, hubY, z, palette.fence());
			context.set(0, hubY + step, z, palette.fence());
			context.set(0, hubY - step, z, palette.fence());

			if (step >= 2) {
				context.set(step, hubY + 1, z, Blocks.WHITE_WOOL);
				context.set(-step, hubY - 1, z, Blocks.WHITE_WOOL);
				context.set(1, hubY + step, z, Blocks.WHITE_WOOL);
				context.set(-1, hubY - step, z, Blocks.WHITE_WOOL);
			}
		}
	}
}
