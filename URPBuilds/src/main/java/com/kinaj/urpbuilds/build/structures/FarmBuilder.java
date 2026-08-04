package com.kinaj.urpbuilds.build.structures;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.Palette;
import com.kinaj.urpbuilds.build.Placement;
import com.kinaj.urpbuilds.build.StructureGenerator;
import com.kinaj.urpbuilds.util.RoofBuilder;
import com.kinaj.urpbuilds.util.Shapes;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** A small farmhouse next to an irrigated, fenced crop field with a scarecrow. */
public final class FarmBuilder implements StructureGenerator {

	@Override
	public List<Placement> generate(BuildContext ctx) {
		List<Placement> out = new ArrayList<>();
		Palette p = ctx.palette();

		int houseWidth;
		int houseDepth;
		int fieldSize;
		switch (ctx.size()) {
			case SMALL -> {
				houseWidth = 7;
				houseDepth = 7;
				fieldSize = 7;
			}
			case LARGE -> {
				houseWidth = 9;
				houseDepth = 9;
				fieldSize = 13;
			}
			default -> {
				houseWidth = 7;
				houseDepth = 9;
				fieldSize = 9;
			}
		}

		int hx1 = 0, hx2 = houseWidth - 1;
		int hz1 = 0, hz2 = houseDepth - 1;
		int wallHeight = 4;
		BlockState wallState = p.wall().defaultBlockState();
		BlockState floorState = p.floor().defaultBlockState();

		Shapes.box(out, ctx, hx1, -1, hz1, hx2, -1, hz2, floorState);
		Shapes.box(out, ctx, hx1, 0, hz1, hx2, 0, hz2, floorState);
		Shapes.walls(out, ctx, hx1, 1, hz1, hx2, wallHeight, hz2, wallState);
		Shapes.box(out, ctx, hx1 + 1, 1, hz1 + 1, hx2 - 1, wallHeight, hz2 - 1, Blocks.AIR.defaultBlockState());
		Shapes.box(out, ctx, hx1, wallHeight + 1, hz1, hx2, wallHeight + 1, hz2, floorState);
		RoofBuilder.gableAlongX(out, ctx, hx1, hx2, hz1, hz2, wallHeight + 1, 1, 1, p.roofStairs(), p.roofBlock(), p.wall());

		int doorX = hx1 + houseWidth / 2;
		com.kinaj.urpbuilds.util.Fixtures.door(out, ctx, doorX, 1, hz2, Direction.SOUTH, p.door());
		BlockState glass = p.glass().defaultBlockState();
		Shapes.set(out, ctx, hx1, 2, hz1 + houseDepth / 2, glass);
		Shapes.set(out, ctx, hx2, 2, hz1 + houseDepth / 2, glass);

		// Crop field behind the house, irrigated with a central water channel.
		int fx1 = hx1 - 1;
		int fx2 = fx1 - fieldSize - 1;
		int fz1 = hz1 - 2;
		int fz2 = hz2 + 2;
		int minFx = Math.min(fx1, fx2);
		int maxFx = Math.max(fx1, fx2);

		for (int x = minFx; x <= maxFx; x++) {
			Shapes.set(out, ctx, x, 0, fz1, p.fence().defaultBlockState());
			Shapes.set(out, ctx, x, 0, fz2, p.fence().defaultBlockState());
		}
		for (int z = fz1; z <= fz2; z++) {
			Shapes.set(out, ctx, minFx, 0, z, p.fence().defaultBlockState());
			Shapes.set(out, ctx, maxFx, 0, z, p.fence().defaultBlockState());
		}
		Shapes.set(out, ctx, maxFx, 0, (fz1 + fz2) / 2, p.fenceGate().defaultBlockState()
				.setValue(FenceGateBlock.FACING, ctx.rotate(Direction.EAST)));

		int midZ = (fz1 + fz2) / 2;
		BlockState[] crops = {
				Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7),
				Blocks.CARROTS.defaultBlockState(),
				Blocks.POTATOES.defaultBlockState(),
				Blocks.BEETROOTS.defaultBlockState()
		};
		int cropIndex = 0;
		for (int x = minFx + 1; x <= maxFx - 1; x++) {
			for (int z = fz1 + 1; z <= fz2 - 1; z++) {
				if (z == midZ) {
					Shapes.set(out, ctx, x, -1, z, Blocks.WATER.defaultBlockState());
					Shapes.set(out, ctx, x, 0, z, Blocks.AIR.defaultBlockState());
				} else {
					Shapes.set(out, ctx, x, -1, z, Blocks.FARMLAND.defaultBlockState());
					Shapes.set(out, ctx, x, 0, z, crops[cropIndex % crops.length]);
				}
			}
			cropIndex++;
		}

		// Scarecrow.
		int scareX = minFx + 1;
		Shapes.set(out, ctx, scareX, 0, fz1 - 1, p.fence().defaultBlockState());
		Shapes.set(out, ctx, scareX, 1, fz1 - 1, p.fence().defaultBlockState());
		Shapes.set(out, ctx, scareX, 2, fz1 - 1, Blocks.HAY_BLOCK.defaultBlockState());
		Shapes.set(out, ctx, scareX - 1, 2, fz1 - 1, Blocks.OAK_FENCE.defaultBlockState());
		Shapes.set(out, ctx, scareX + 1, 2, fz1 - 1, Blocks.OAK_FENCE.defaultBlockState());
		Shapes.set(out, ctx, scareX, 3, fz1 - 1, Blocks.CARVED_PUMPKIN.defaultBlockState()
				.setValue(net.minecraft.world.level.block.CarvedPumpkinBlock.FACING, ctx.rotate(Direction.SOUTH)));

		return out;
	}
}
