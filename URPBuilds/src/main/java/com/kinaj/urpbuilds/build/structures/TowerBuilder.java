package com.kinaj.urpbuilds.build.structures;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.Palette;
import com.kinaj.urpbuilds.build.Placement;
import com.kinaj.urpbuilds.build.StructureGenerator;
import com.kinaj.urpbuilds.util.CircularTower;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

/** A round watchtower with a spiralling interior, battlements and a small beacon light on top. */
public final class TowerBuilder implements StructureGenerator {

	@Override
	public List<Placement> generate(BuildContext ctx) {
		List<Placement> out = new ArrayList<>();
		Palette p = ctx.palette();

		double radius;
		int height;
		switch (ctx.size()) {
			case SMALL -> {
				radius = 3;
				height = 12;
			}
			case LARGE -> {
				radius = 5.5;
				height = 30;
			}
			default -> {
				radius = 4.3;
				height = 20;
			}
		}

		int cz = (int) Math.round(radius) + 3;
		CircularTower.build(out, ctx, 0, cz, 0, radius, height,
				p.wall(), p.wallAccent(), p.glass(), true, false, p.roofBlock(),
				5, p.floor(), Blocks.LADDER, true, p.door());

		com.kinaj.urpbuilds.util.Shapes.set(out, ctx, 0, height + 2, cz, p.light().defaultBlockState());

		return out;
	}
}
