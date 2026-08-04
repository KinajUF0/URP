package ru.kinaj.urpbuilds.gen.structure;

import java.util.Random;

import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;

import ru.kinaj.urpbuilds.gen.BuildContext;
import ru.kinaj.urpbuilds.gen.Dimensions;
import ru.kinaj.urpbuilds.gen.Generator;
import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.query.BuildQuery;

/** Tapering tower with a railed gallery, a glazed lantern room and a keeper's annex at its foot. */
public final class LighthouseGenerator implements Generator {
	@Override
	public Dimensions dimensions(BuildQuery query, Random random) {
		int height = height(query);
		int radius = baseRadius(query);
		return new Dimensions(radius * 2 + 9, radius * 2 + 12, height + 8);
	}

	private static int height(BuildQuery query) {
		int automatic = query.size().scale(24);
		return Math.max(12, query.floors() > 0 ? query.floors() * 5 : automatic);
	}

	private static int baseRadius(BuildQuery query) {
		return Math.max(3, query.size().scale(4));
	}

	@Override
	public void generate(BuildContext context) {
		Palette palette = context.palette();
		int height = height(context.query());
		int baseRadius = baseRadius(context.query());
		double centerZ = baseRadius + 6;

		context.clear(-baseRadius - 4, 1, 0, baseRadius + 4, height + 8, (int) centerZ + baseRadius + 4);
		context.foundation(-baseRadius - 3, 0, baseRadius + 3, (int) centerZ + baseRadius + 3);

		context.disc(0, centerZ, baseRadius + 2, 0, palette.path());
		context.circle(0, centerZ, baseRadius + 2, 0, palette.accent());

		tower(context, baseRadius, centerZ, height);
		gallery(context, centerZ, height, topRadius(baseRadius, height));
		annex(context, baseRadius, centerZ);
	}

	private double radiusAt(int baseRadius, int height, int y) {
		double taper = (double) y / Math.max(1, height);
		return Math.max(2.4, baseRadius - taper * (baseRadius - 2.4));
	}

	private double topRadius(int baseRadius, int height) {
		return radiusAt(baseRadius, height, height);
	}

	private void tower(BuildContext context, int baseRadius, double centerZ, int height) {
		Palette palette = context.palette();

		for (int y = 0; y <= height; y++) {
			double radius = radiusAt(baseRadius, height, y);
			boolean band = y % 5 == 0;

			context.circle(0, centerZ, radius, y, band ? palette.accent() : palette.wall());
			context.cylinder(0, centerZ, radius - 1, y, y, y == 0 ? palette.floor() : Blocks.AIR, false);

			if (y > 0 && y % 5 == 0 && y < height - 4) {
				context.window((int) Math.round(radius), y + 1, (int) centerZ, y + 2);
				context.window(-(int) Math.round(radius), y + 1, (int) centerZ, y + 2);
			}

			if (y % 6 == 3) {
				context.hangingLight(0, y, (int) centerZ);
			}
		}

		context.ladder(0, 1, (int) centerZ + 1, height - 1, BuildContext.FRONT);

		int doorZ = (int) (centerZ - baseRadius);
		context.clear(0, 1, doorZ, 0, 2, doorZ);
		context.door(0, 1, doorZ, palette.door(), BuildContext.FRONT, false);
	}

	private void gallery(BuildContext context, double centerZ, int height, double radius) {
		Palette palette = context.palette();

		context.disc(0, centerZ, radius + 1, height + 1, palette.floor());
		context.circle(0, centerZ, radius + 1, height + 2, palette.fence());
		context.clear(0, height + 2, (int) centerZ, 0, height + 2, (int) centerZ);

		// Lantern room: glass all round with a light core.
		for (int y = height + 2; y <= height + 4; y++) {
			context.circle(0, centerZ, radius - 0.4, y, palette.glass());
		}

		context.set(0, height + 2, (int) centerZ, Blocks.GLOWSTONE);
		context.set(0, height + 3, (int) centerZ, Blocks.GLOWSTONE);
		context.set(0, height + 4, (int) centerZ, Blocks.GLOWSTONE);
		context.cone(0, centerZ, radius + 0.4, height + 5, palette.roof());
	}

	private void annex(BuildContext context, int baseRadius, double centerZ) {
		Palette palette = context.palette();
		int x1 = baseRadius + 1;
		int x2 = baseRadius + 6;
		int z1 = (int) centerZ - 2;
		int z2 = (int) centerZ + 3;

		context.foundation(x1, z1, x2, z2);
		context.plate(x1, z1, x2, z2, 0, palette.floor());

		for (int y = 1; y <= 3; y++) {
			context.ring(x1, z1, x2, z2, y, palette.wall());
		}

		context.clear(x1 + 1, 1, z1 + 1, x2 - 1, 3, z2 - 1);
		context.plate(x1, z1, x2, z2, 4, palette.beam());
		context.gableRoof(x1, z1, x2, z2, 5, 1, 3);
		context.gableEnd(x1, x2, z1, 5, 3, palette.wall());
		context.gableEnd(x1, x2, z2, 5, 3, palette.wall());

		context.clear(x1, 1, z1 + 2, x1, 2, z1 + 2);
		context.door(x1, 1, z1 + 2, palette.door(), Direction.WEST, false);
		context.window(x2, 2, z1 + 2, 2);
		context.hangingLight(x1 + 2, 3, z1 + 2);
		context.bed((x1 + x2) / 2, 1, z2 - 1, Blocks.RED_BED, BuildContext.FRONT);
		context.facing(x2 - 1, 1, z1 + 1, Blocks.CHEST, Direction.WEST);
	}
}
