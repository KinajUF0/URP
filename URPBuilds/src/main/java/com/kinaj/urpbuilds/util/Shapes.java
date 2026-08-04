package com.kinaj.urpbuilds.util;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.Placement;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Small geometry helpers shared by every structure generator. All coordinates here are
 * "local" (the structure is designed facing south, x = width, z = depth, y = height) and get
 * rotated/translated to world space through {@link BuildContext#toWorld(int, int, int)}.
 */
public final class Shapes {

	private Shapes() {
	}

	/** Fills a solid cuboid (inclusive on both ends, corners can be given in any order). */
	public static void box(List<Placement> out, BuildContext ctx, int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
		int minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
		int minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
		int minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
		for (int x = minX; x <= maxX; x++) {
			for (int y = minY; y <= maxY; y++) {
				for (int z = minZ; z <= maxZ; z++) {
					out.add(new Placement(ctx.toWorld(x, y, z), state));
				}
			}
		}
	}

	/** Only the four vertical wall faces of a box (no floor/ceiling), useful for room shells. */
	public static void walls(List<Placement> out, BuildContext ctx, int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
		int minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
		int minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
		int minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
		for (int y = minY; y <= maxY; y++) {
			for (int x = minX; x <= maxX; x++) {
				out.add(new Placement(ctx.toWorld(x, y, minZ), state));
				out.add(new Placement(ctx.toWorld(x, y, maxZ), state));
			}
			for (int z = minZ; z <= maxZ; z++) {
				out.add(new Placement(ctx.toWorld(minX, y, z), state));
				out.add(new Placement(ctx.toWorld(maxX, y, z), state));
			}
		}
	}

	/** A single point. */
	public static void set(List<Placement> out, BuildContext ctx, int x, int y, int z, BlockState state) {
		out.add(new Placement(ctx.toWorld(x, y, z), state));
	}

	/** Filled horizontal disk of the given radius (Chebyshev-free, true euclidean circle) at height y. */
	public static void disk(List<Placement> out, BuildContext ctx, int cx, int y, int cz, double radius, BlockState state) {
		int r = (int) Math.ceil(radius);
		for (int x = -r; x <= r; x++) {
			for (int z = -r; z <= r; z++) {
				double dist = Math.sqrt(x * x + z * z);
				if (dist <= radius + 0.25) {
					set(out, ctx, cx + x, y, cz + z, state);
				}
			}
		}
	}

	/** Hollow ring (circle outline, ~1 block thick) at height y. */
	public static void ring(List<Placement> out, BuildContext ctx, int cx, int y, int cz, double radius, BlockState state) {
		int r = (int) Math.ceil(radius) + 1;
		for (int x = -r; x <= r; x++) {
			for (int z = -r; z <= r; z++) {
				double dist = Math.sqrt(x * x + z * z);
				if (dist <= radius + 0.75 && dist >= radius - 0.75) {
					set(out, ctx, cx + x, y, cz + z, state);
				}
			}
		}
	}
}
