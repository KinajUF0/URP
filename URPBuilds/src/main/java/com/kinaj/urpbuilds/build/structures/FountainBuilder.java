package com.kinaj.urpbuilds.build.structures;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.Palette;
import com.kinaj.urpbuilds.build.Placement;
import com.kinaj.urpbuilds.build.StructureGenerator;
import com.kinaj.urpbuilds.util.Shapes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** A tiered quartz-and-water fountain with a lit central spire. */
public final class FountainBuilder implements StructureGenerator {

	@Override
	public List<Placement> generate(BuildContext ctx) {
		List<Placement> out = new ArrayList<>();
		Palette p = ctx.palette();

		double radius;
		boolean secondTier;
		switch (ctx.size()) {
			case SMALL -> {
				radius = 3;
				secondTier = false;
			}
			case LARGE -> {
				radius = 6;
				secondTier = true;
			}
			default -> {
				radius = 4.5;
				secondTier = true;
			}
		}

		int cz = (int) Math.round(radius) + 2;
		BlockState rim = Blocks.QUARTZ_BLOCK.defaultBlockState();
		BlockState trim = Blocks.SMOOTH_QUARTZ.defaultBlockState();
		BlockState water = Blocks.WATER.defaultBlockState();

		Shapes.disk(out, ctx, 0, -1, cz, radius, rim);
		Shapes.ring(out, ctx, 0, 0, cz, radius, rim);
		Shapes.disk(out, ctx, 0, 0, cz, radius - 1, water);
		Shapes.ring(out, ctx, 0, 0, cz, radius - 1, trim);

		double innerRadius = Math.max(2, radius - 2.5);
		int pillarTop;
		if (secondTier) {
			Shapes.disk(out, ctx, 0, 1, cz, innerRadius, rim);
			Shapes.ring(out, ctx, 0, 1, cz, innerRadius, rim);
			Shapes.disk(out, ctx, 0, 1, cz, innerRadius - 1, water);
			Shapes.ring(out, ctx, 0, 1, cz, innerRadius - 1, trim);
			pillarTop = 5;
		} else {
			pillarTop = 3;
		}

		for (int y = 1; y <= pillarTop; y++) {
			Shapes.set(out, ctx, 0, y, cz, trim);
		}
		Shapes.disk(out, ctx, 0, pillarTop + 1, cz, 1, rim);
		Shapes.set(out, ctx, 0, pillarTop + 1, cz, Blocks.SEA_LANTERN.defaultBlockState());

		// A few decorative water spouts flowing outward from the top basin.
		Shapes.set(out, ctx, 1, pillarTop, cz, water);
		Shapes.set(out, ctx, -1, pillarTop, cz, water);
		Shapes.set(out, ctx, 0, pillarTop, cz + 1, water);
		Shapes.set(out, ctx, 0, pillarTop, cz - 1, water);

		// A ring of lanterns on posts around the outer rim.
		int lanternCount = 4;
		for (int i = 0; i < lanternCount; i++) {
			double angle = (Math.PI * 2 / lanternCount) * i;
			int lx = (int) Math.round(Math.cos(angle) * (radius + 2));
			int lz = cz + (int) Math.round(Math.sin(angle) * (radius + 2));
			Shapes.set(out, ctx, lx, 0, lz, p.wallAccent().defaultBlockState());
			Shapes.set(out, ctx, lx, 1, lz, p.light().defaultBlockState());
		}

		return out;
	}
}
