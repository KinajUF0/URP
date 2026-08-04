package ru.kinaj.urpbuilds.gen.structure;

import java.util.Random;

import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;

import ru.kinaj.urpbuilds.gen.BuildContext;
import ru.kinaj.urpbuilds.gen.Dimensions;
import ru.kinaj.urpbuilds.gen.Generator;
import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.query.BuildQuery;

/** Village well: rim of masonry over a water shaft, four posts and a small roof. */
public final class WellGenerator implements Generator {
	@Override
	public Dimensions dimensions(BuildQuery query, Random random) {
		int inner = query.size().ordinal() >= 3 ? 3 : 1;
		int span = inner + 8;
		return new Dimensions(span, span, 8);
	}

	@Override
	public void generate(BuildContext context) {
		Palette palette = context.palette();
		int inner = context.query().size().ordinal() >= 3 ? 1 : 0;
		int centerZ = inner + 4;
		int rim = inner + 1;

		context.clear(-rim - 3, 1, 0, rim + 3, 8, centerZ + rim + 3);
		context.foundation(-rim - 2, 0, rim + 2, centerZ + rim + 2);

		context.plate(-rim - 2, centerZ - rim - 2, rim + 2, centerZ + rim + 2, 0, palette.path());
		context.ring(-rim - 2, centerZ - rim - 2, rim + 2, centerZ + rim + 2, 0, palette.accent());

		// Shaft with water at the bottom.
		context.fill(-inner, -1, centerZ - inner, inner, -4, centerZ + inner, Blocks.WATER);
		context.ring(-rim, centerZ - rim, rim, centerZ + rim, 0, palette.wall());
		context.ring(-rim, centerZ - rim, rim, centerZ + rim, 1, palette.wall());

		for (int y = -1; y >= -5; y--) {
			context.ring(-rim, centerZ - rim, rim, centerZ + rim, y, palette.foundation());
		}

		context.plate(-inner, centerZ - inner, inner, centerZ + inner, -5, palette.foundation());

		// Posts and roof.
		for (int x : new int[]{-rim, rim}) {
			for (int z : new int[]{centerZ - rim, centerZ + rim}) {
				context.pillarColumn(x, z, 2, 4, palette.pillar());
			}
		}

		context.gableRoof(-rim, centerZ - rim, rim, centerZ + rim, 5, 1, 3);
		context.gableEnd(-rim, rim, centerZ - rim, 5, 3, palette.wall());
		context.gableEnd(-rim, rim, centerZ + rim, 5, 3, palette.wall());

		context.set(0, 4, centerZ, palette.fence());
		context.hangingLight(0, 3, centerZ);
		context.facing(rim + 1, 1, centerZ, Blocks.BARREL, Direction.WEST);
		context.set(-rim - 1, 1, centerZ, Blocks.FLOWER_POT);
	}
}
