package com.kinaj.urpbuilds.util;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.Placement;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Square crenellated parapets, used by castle walls and keeps. */
public final class Battlements {

	private Battlements() {
	}

	/** Walkway at {@code topY} plus alternating merlons at {@code topY + 1} along the whole perimeter. */
	public static void crenellate(List<Placement> out, BuildContext ctx, int x1, int z1, int x2, int z2, int topY, Block wallBlock) {
		BlockState wall = wallBlock.defaultBlockState();
		int i = 0;
		for (int x = x1; x <= x2; x++) {
			if (i++ % 2 == 0) {
				Shapes.set(out, ctx, x, topY + 1, z1, wall);
				Shapes.set(out, ctx, x, topY + 1, z2, wall);
			}
		}
		i = 0;
		for (int z = z1; z <= z2; z++) {
			if (i++ % 2 == 0) {
				Shapes.set(out, ctx, x1, topY + 1, z, wall);
				Shapes.set(out, ctx, x2, topY + 1, z, wall);
			}
		}
	}
}
