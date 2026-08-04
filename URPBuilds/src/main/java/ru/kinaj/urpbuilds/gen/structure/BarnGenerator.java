package ru.kinaj.urpbuilds.gen.structure;

import java.util.Random;

import net.minecraft.block.Blocks;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;

import ru.kinaj.urpbuilds.gen.BuildContext;
import ru.kinaj.urpbuilds.gen.Dimensions;
import ru.kinaj.urpbuilds.gen.Generator;
import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.query.BuildQuery;

/** Barn with wide doors and a hayloft, a fenced paddock beside it and a watered crop field. */
public final class BarnGenerator implements Generator {
	private static final int WALL_HEIGHT = 6;

	@Override
	public Dimensions dimensions(BuildQuery query, Random random) {
		int width = query.size().scaleOdd(13);
		int depth = query.size().scale(15);
		return new Dimensions(width, depth + 14, WALL_HEIGHT + width / 2 + 3);
	}

	@Override
	public void generate(BuildContext context) {
		int half = context.half();
		int barnBack = context.query().size().scale(15) - 1;
		int roofRise = Math.min(6, half + 1);

		context.clear(-half - 12, 1, -2, half + 12, WALL_HEIGHT + roofRise + 3, context.depth() + 2);
		context.foundation(-half - 1, -1, half + 1, barnBack + 1);

		barn(context, half, barnBack, roofRise);
		paddock(context, half, barnBack);
		field(context, half, barnBack);
	}

	private void barn(BuildContext context, int half, int back, int roofRise) {
		Palette palette = context.palette();

		context.plate(-half, 0, half, back, 0, palette.floor());
		context.ring(-half, 0, half, back, 0, palette.foundation());

		for (int y = 1; y < WALL_HEIGHT; y++) {
			context.ring(-half, 0, half, back, y, palette.wall());
		}

		context.clear(-half + 1, 1, 1, half - 1, WALL_HEIGHT - 1, back - 1);

		for (int z = 0; z <= back; z += 4) {
			context.pillarColumn(-half, z, 1, WALL_HEIGHT - 1, palette.pillar());
			context.pillarColumn(half, z, 1, WALL_HEIGHT - 1, palette.pillar());
		}

		context.ring(-half, 0, half, back, WALL_HEIGHT, palette.accent());
		context.gableRoof(-half, 0, half, back, WALL_HEIGHT + 1, 1, roofRise);
		context.gableEnd(-half, half, 0, WALL_HEIGHT + 1, roofRise, palette.wall());
		context.gableEnd(-half, half, back, WALL_HEIGHT + 1, roofRise, palette.wall());

		// Wide double doors at the front, with a hay hatch above them.
		context.clear(-1, 1, 0, 1, 4, 0);
		context.door(-1, 1, 0, palette.door(), BuildContext.FRONT, false);
		context.door(0, 1, 0, palette.door(), BuildContext.FRONT, true);
		context.door(1, 1, 0, palette.door(), BuildContext.FRONT, false);
		context.stairs(-2, 5, -1, palette.roofStairs(), Direction.EAST, true);
		context.stairs(2, 5, -1, palette.roofStairs(), Direction.WEST, true);
		context.trapdoor(0, WALL_HEIGHT + 1, 0, palette.trapdoor(), BuildContext.FRONT, false, true);

		// Hayloft over the back half.
		int loftFront = back / 2;
		context.plate(-half + 1, loftFront, half - 1, back - 1, WALL_HEIGHT - 2, palette.beam());
		context.fill(-half + 2, WALL_HEIGHT - 1, loftFront + 1, half - 2, WALL_HEIGHT - 1, back - 2, Blocks.HAY_BLOCK);
		context.ladder(half - 1, 1, loftFront, WALL_HEIGHT - 3, Direction.WEST);
		context.clear(half - 1, WALL_HEIGHT - 2, loftFront, half - 1, WALL_HEIGHT - 2, loftFront);

		context.hangingLight(0, WALL_HEIGHT - 1, 2);
		context.hangingLight(0, WALL_HEIGHT - 1, loftFront - 1);

		for (int z = 2; z <= back - 2; z += 3) {
			context.window(-half, 3, z, 4);
			context.window(half, 3, z, 4);
		}

		// Stalls along one side.
		for (int z = 2; z <= loftFront - 2; z += 3) {
			context.set(-half + 2, 1, z, palette.fenceGate());
			context.set(-half + 1, 1, z, Blocks.HAY_BLOCK);
		}

		context.facing(half - 2, 1, 1, Blocks.BARREL, Direction.WEST);
		context.set(half - 3, 1, 1, Blocks.COMPOSTER);
	}

	private void paddock(BuildContext context, int half, int back) {
		Palette palette = context.palette();
		int x1 = half + 2;
		int x2 = half + 11;

		context.foundation(x1, 0, x2, back);

		for (int x = x1; x <= x2; x++) {
			context.set(x, 1, 0, palette.fence());
			context.set(x, 1, back, palette.fence());
		}

		for (int z = 0; z <= back; z++) {
			context.set(x1, 1, z, palette.fence());
			context.set(x2, 1, z, palette.fence());
		}

		context.set(x1, 1, back / 2, palette.fenceGate());
		context.set((x1 + x2) / 2, 1, back / 2, Blocks.WATER_CAULDRON);
		context.set((x1 + x2) / 2 + 2, 1, back / 2, Blocks.HAY_BLOCK);
	}

	private void field(BuildContext context, int half, int back) {
		int x1 = -half - 11;
		int x2 = -half - 2;

		context.foundation(x1, 0, x2, back);

		for (int x = x1; x <= x2; x++) {
			for (int z = 0; z <= back; z++) {
				boolean channel = (x - x1) % 5 == 2;

				if (channel) {
					context.set(x, 0, z, Blocks.WATER);
					continue;
				}

				context.set(x, 0, z, Blocks.FARMLAND.getDefaultState().with(Properties.MOISTURE, 7));
				context.set(x, 1, z, Blocks.WHEAT.getDefaultState().with(Properties.AGE_7, 7));
			}
		}

		// Border keeps the irrigation channels from draining into the surrounding terrain.
		context.ring(x1 - 1, -1, x2 + 1, back + 1, 0, context.palette().path());
		context.foundation(x1 - 1, -1, x2 + 1, back + 1);
	}
}
