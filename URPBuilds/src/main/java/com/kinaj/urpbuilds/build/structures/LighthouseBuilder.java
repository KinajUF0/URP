package com.kinaj.urpbuilds.build.structures;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.Palette;
import com.kinaj.urpbuilds.build.Placement;
import com.kinaj.urpbuilds.build.StructureGenerator;
import com.kinaj.urpbuilds.util.CircularTower;
import com.kinaj.urpbuilds.util.Shapes;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

/** A striped lighthouse (white/red bands) with a glass lantern room and a beacon light on top. */
public final class LighthouseBuilder implements StructureGenerator {

	@Override
	public List<Placement> generate(BuildContext ctx) {
		List<Placement> out = new ArrayList<>();
		Palette p = ctx.palette();

		double radius;
		int height;
		switch (ctx.size()) {
			case SMALL -> {
				radius = 3;
				height = 16;
			}
			case LARGE -> {
				radius = 4.5;
				height = 34;
			}
			default -> {
				radius = 3.7;
				height = 24;
			}
		}

		int cz = (int) Math.round(radius) + 3;

		CircularTower.build(out, ctx, 0, cz, 0, radius, height,
				Blocks.WHITE_CONCRETE, Blocks.RED_CONCRETE, p.glass(), false, false, p.roofBlock(),
				6, p.floor(), Blocks.LADDER, true, p.door());

		int topY = height;
		Shapes.ring(out, ctx, 0, topY, cz, radius, Blocks.RED_CONCRETE.defaultBlockState());
		Shapes.ring(out, ctx, 0, topY + 1, cz, radius - 0.5, p.glass().defaultBlockState());
		Shapes.disk(out, ctx, 0, topY + 1, cz, radius - 1.5, p.floor().defaultBlockState());
        Shapes.set(out, ctx, 0, topY + 1, cz, Blocks.SEA_LANTERN.defaultBlockState());
		Shapes.ring(out, ctx, 0, topY + 2, cz, radius - 0.5, Blocks.RED_CONCRETE.defaultBlockState());

		double r = radius - 1.5;
		int y = topY + 3;
		while (r > 0.3) {
			Shapes.disk(out, ctx, 0, y, cz, r, Blocks.RED_CONCRETE.defaultBlockState());
			r -= 1.0;
			y++;
		}
		Shapes.set(out, ctx, 0, y, cz, Blocks.LANTERN.defaultBlockState());

		return out;
	}
}
