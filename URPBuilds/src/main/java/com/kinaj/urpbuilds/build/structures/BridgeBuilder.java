package com.kinaj.urpbuilds.build.structures;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.Palette;
import com.kinaj.urpbuilds.build.Placement;
import com.kinaj.urpbuilds.build.StructureGenerator;
import com.kinaj.urpbuilds.util.Shapes;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * A straight stone bridge stretching forward from the player, with railings and support
 * pillars that reach down to whatever terrain (or water) is beneath the deck.
 */
public final class BridgeBuilder implements StructureGenerator {

	@Override
	public List<Placement> generate(BuildContext ctx) {
		List<Placement> out = new ArrayList<>();
		Palette p = ctx.palette();

		int length;
		int width;
		switch (ctx.size()) {
			case SMALL -> {
				length = 12;
				width = 3;
			}
			case LARGE -> {
				length = 28;
				width = 5;
			}
			default -> {
				length = 18;
				width = 4;
			}
		}

		int halfWidth = width / 2;
		int x1 = -halfWidth;
		int x2 = width % 2 == 0 ? halfWidth - 1 : halfWidth;
		BlockState deckState = p.wall().defaultBlockState();
		BlockState railState = p.fence().defaultBlockState();
		BlockState accent = p.wallAccent().defaultBlockState();

		// Gently arched deck: rises towards the middle by a block or two on longer bridges.
		int maxRise = length >= 24 ? 2 : (length >= 16 ? 1 : 0);
		for (int z = 0; z < length; z++) {
			double t = (double) z / (length - 1);
			int rise = maxRise == 0 ? 0 : (int) Math.round(Math.sin(t * Math.PI) * maxRise);
			Shapes.box(out, ctx, x1, rise, z, x2, rise, z, deckState);
			Shapes.set(out, ctx, x1, rise + 1, z, railState);
			Shapes.set(out, ctx, x2, rise + 1, z, railState);
			if (z % 4 == 0) {
				Shapes.set(out, ctx, x1, rise + 1, z, accent);
				Shapes.set(out, ctx, x2, rise + 1, z, accent);
			}

			// Support pillars down to the ground/water floor every few blocks.
			if (z % 5 == 0) {
				int groundWorldY = ctx.groundY(0, z);
				int localGroundY = groundWorldY - ctx.origin().getY();
				int localBottom = Math.max(localGroundY, rise - 12);
				if (localBottom < rise - 1) {
					Shapes.box(out, ctx, x1, localBottom, z, x1, rise - 1, z, accent);
					Shapes.box(out, ctx, x2, localBottom, z, x2, rise - 1, z, accent);
				}
			}
		}

		return out;
	}
}
