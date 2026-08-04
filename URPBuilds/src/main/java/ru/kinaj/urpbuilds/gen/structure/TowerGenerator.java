package ru.kinaj.urpbuilds.gen.structure;

import java.util.Random;

import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;

import ru.kinaj.urpbuilds.gen.BuildContext;
import ru.kinaj.urpbuilds.gen.Dimensions;
import ru.kinaj.urpbuilds.gen.Generator;
import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.query.BuildQuery;

/** Round tower with a spiral stair, arrow slits and either battlements or a conical roof. */
public final class TowerGenerator implements Generator {
	private static final int STOREY = 5;

	@Override
	public Dimensions dimensions(BuildQuery query, Random random) {
		int radius = radius(query);
		int levels = levels(query);
		return new Dimensions(radius * 2 + 3, radius * 2 + 5, levels * STOREY + radius + 6);
	}

	private static int radius(BuildQuery query) {
		return Math.max(3, query.size().scale(4));
	}

	private static int levels(BuildQuery query) {
		return Math.max(2, Math.min(8, query.floorsOr(query.size().scale(4))));
	}

	@Override
	public void generate(BuildContext context) {
		Palette palette = context.palette();
		int radius = radius(context.query());
		int levels = levels(context.query());
		int top = levels * STOREY;
		double centerZ = radius + 2;

		context.clear(-radius - 2, 1, 0, radius + 2, top + radius + 4, (int) centerZ + radius + 2);
		context.foundation(-radius - 1, 0, radius + 1, (int) centerZ + radius + 1);

		context.cylinder(0, centerZ, radius, 0, 0, palette.foundation(), false);
		context.cylinder(0, centerZ, radius, 1, top, palette.wall(), false);
		context.cylinder(0, centerZ, radius - 1, 1, top, Blocks.AIR, false);

		for (int level = 0; level <= levels; level++) {
			int y = level * STOREY;

			if (level > 0 && level < levels) {
				context.disc(0, centerZ, radius - 0.5, y, palette.floor());
			}

			if (level < levels) {
				context.circle(0, centerZ, radius, y, palette.accent());
			}
		}

		context.disc(0, centerZ, radius, top, palette.floor());
		spiralStairs(context, radius, centerZ, top, levels);
		slits(context, radius, centerZ, levels);
		entrance(context, radius, centerZ);
		crown(context, radius, centerZ, top);
	}

	/**
	 * Winds a stair up the inside of the wall. The facing of each step is taken from where the next step
	 * sits, which is what makes the flight walkable rather than a row of decorative blocks.
	 */
	private void spiralStairs(BuildContext context, int radius, double centerZ, int top, int levels) {
		Palette palette = context.palette();
		double ringRadius = radius - 1.2;
		int stepsPerTurn = Math.max(8, (int) Math.round(2 * Math.PI * ringRadius));

		for (int y = 1; y <= top; y++) {
			double angle = 2 * Math.PI * (y - 1) / stepsPerTurn;
			double nextAngle = 2 * Math.PI * y / stepsPerTurn;
			int x = (int) Math.round(Math.cos(angle) * ringRadius);
			int z = (int) Math.round(centerZ + Math.sin(angle) * ringRadius);
			int nextX = (int) Math.round(Math.cos(nextAngle) * ringRadius);
			int nextZ = (int) Math.round(centerZ + Math.sin(nextAngle) * ringRadius);

			context.clear(x, y, z, x, y + 2, z);
			context.stairs(x, y, z, palette.wallStairs(), travelDirection(nextX - x, nextZ - z), false);

			// Punch through the floor above so the flight is not blocked by it.
			for (int level = 1; level < levels; level++) {
				int floorY = level * STOREY;

				if (y == floorY - 1 || y == floorY) {
					context.clear(nextX, floorY, nextZ, nextX, floorY, nextZ);
				}
			}
		}
	}

	private Direction travelDirection(int dx, int dz) {
		if (Math.abs(dx) >= Math.abs(dz)) {
			return dx >= 0 ? Direction.EAST : Direction.WEST;
		}

		return dz >= 0 ? Direction.SOUTH : Direction.NORTH;
	}

	private void slits(BuildContext context, int radius, double centerZ, int levels) {
		for (int level = 0; level < levels; level++) {
			int y = level * STOREY + 2;

			context.window(-radius, y, (int) centerZ, y + 1);
			context.window(radius, y, (int) centerZ, y + 1);
			context.window(0, y, (int) (centerZ - radius), y + 1);
			context.window(0, y, (int) (centerZ + radius), y + 1);
			context.hangingLight(0, level * STOREY + STOREY - 1, (int) centerZ);
		}
	}

	private void entrance(BuildContext context, int radius, double centerZ) {
		Palette palette = context.palette();
		int z = (int) (centerZ - radius);

		context.clear(0, 1, z, 0, 2, z);
		context.door(0, 1, z, palette.door(), BuildContext.FRONT, false);
		context.stairs(0, 3, z, palette.wallStairs(), BuildContext.FRONT, true);
		context.plate(-1, 0, 1, z - 1, 0, palette.path());
		context.foundation(-1, z - 3, 1, z - 1, palette.foundation());
		context.plate(-1, z - 3, 1, z - 1, 0, palette.path());
	}

	private void crown(BuildContext context, int radius, double centerZ, int top) {
		Palette palette = context.palette();

		if (context.chance(0.5f)) {
			context.circle(0, centerZ, radius + 0.8, top + 1, palette.roofSlab());
			context.cone(0, centerZ, radius + 0.4, top + 2, palette.roof());
			return;
		}

		context.circle(0, centerZ, radius, top + 1, palette.wall());
		context.crenellationCircle(0, centerZ, radius, top + 2);
		context.set(0, top + 1, (int) centerZ, palette.light());
	}
}
