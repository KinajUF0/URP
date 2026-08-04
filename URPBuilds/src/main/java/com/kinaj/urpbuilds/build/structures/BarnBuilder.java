package com.kinaj.urpbuilds.build.structures;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.Palette;
import com.kinaj.urpbuilds.build.Placement;
import com.kinaj.urpbuilds.build.StructureGenerator;
import com.kinaj.urpbuilds.util.RoofBuilder;
import com.kinaj.urpbuilds.util.Shapes;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** A tall wooden barn with a hayloft, big double doors and a small fenced paddock beside it. */
public final class BarnBuilder implements StructureGenerator {

	@Override
	public List<Placement> generate(BuildContext ctx) {
		List<Placement> out = new ArrayList<>();
		Palette p = ctx.palette();

		int width;
		int depth;
		int wallHeight;
		switch (ctx.size()) {
			case SMALL -> {
				width = 7;
				depth = 9;
				wallHeight = 5;
			}
			case LARGE -> {
				width = 11;
				depth = 15;
				wallHeight = 7;
			}
			default -> {
				width = 9;
				depth = 12;
				wallHeight = 6;
			}
		}

		int x1 = 0, x2 = width - 1;
		int z1 = 0, z2 = depth - 1;
		BlockState wallState = p.wall().defaultBlockState();
		BlockState floorState = p.floor().defaultBlockState();
		BlockState accent = p.wallAccent().defaultBlockState();

		Shapes.box(out, ctx, x1, -1, z1, x2, -1, z2, floorState);
		Shapes.box(out, ctx, x1, 0, z1, x2, 0, z2, floorState);
		Shapes.walls(out, ctx, x1, 1, z1, x2, wallHeight, z2, wallState);
		Shapes.box(out, ctx, x1 + 1, 1, z1 + 1, x2 - 1, wallHeight, z2 - 1, Blocks.AIR.defaultBlockState());
		for (int y = 1; y <= wallHeight; y++) {
			Shapes.set(out, ctx, x1, y, z1, accent);
			Shapes.set(out, ctx, x2, y, z1, accent);
			Shapes.set(out, ctx, x1, y, z2, accent);
			Shapes.set(out, ctx, x2, y, z2, accent);
		}

		// Hayloft floor halfway up.
		int loftY = 1 + wallHeight / 2;
		Shapes.box(out, ctx, x1 + 1, loftY, z1 + 1, x2 - 1, loftY, z2 - 1, p.roofSlab().defaultBlockState());
		Shapes.box(out, ctx, x1 + 2, loftY + 1, z1 + 2, x1 + 3, loftY + 1, z1 + 3, Blocks.HAY_BLOCK.defaultBlockState());
		Shapes.box(out, ctx, x2 - 3, loftY + 1, z2 - 3, x2 - 2, loftY + 1, z2 - 2, Blocks.HAY_BLOCK.defaultBlockState());

		Shapes.box(out, ctx, x1, wallHeight + 1, z1, x2, wallHeight + 1, z2, floorState);
		boolean ridgeAlongX = width >= depth;
		if (ridgeAlongX) {
			RoofBuilder.gableAlongX(out, ctx, x1, x2, z1, z2, wallHeight + 1, 1, 1, p.roofStairs(), p.roofBlock(), p.wall());
		} else {
			RoofBuilder.gableAlongZ(out, ctx, x1, x2, z1, z2, wallHeight + 1, 1, 1, p.roofStairs(), p.roofBlock(), p.wall());
		}

		// Big double doors on the front (south) wall.
		int doorX = x1 + width / 2;
		for (int y = 1; y <= 3; y++) {
			Shapes.set(out, ctx, doorX - 1, y, z2, Blocks.AIR.defaultBlockState());
			Shapes.set(out, ctx, doorX, y, z2, Blocks.AIR.defaultBlockState());
			Shapes.set(out, ctx, doorX + 1, y, z2, Blocks.AIR.defaultBlockState());
			Shapes.set(out, ctx, doorX + 2, y, z2, Blocks.AIR.defaultBlockState());
		}
		BlockState trapdoorL = Blocks.OAK_TRAPDOOR.defaultBlockState()
				.setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, ctx.rotate(Direction.EAST))
				.setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, true);
		BlockState trapdoorR = Blocks.OAK_TRAPDOOR.defaultBlockState()
				.setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, ctx.rotate(Direction.WEST))
				.setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, true);
		for (int y = 1; y <= 3; y++) {
			Shapes.set(out, ctx, doorX - 1, y, z2, trapdoorL);
			Shapes.set(out, ctx, doorX + 2, y, z2, trapdoorR);
		}

		// Window slits.
		BlockState glass = p.glass().defaultBlockState();
		for (int z = z1 + 2; z <= z2 - 2; z += 3) {
			Shapes.set(out, ctx, x1, loftY - 1, z, glass);
			Shapes.set(out, ctx, x2, loftY - 1, z, glass);
		}

		// Fenced paddock beside the barn with hay bale decoration.
		int padX1 = x2 + 2;
		int padX2 = x2 + 6;
		for (int x = padX1; x <= padX2; x++) {
			Shapes.set(out, ctx, x, 1, z1, p.fence().defaultBlockState());
			Shapes.set(out, ctx, x, 1, z2, p.fence().defaultBlockState());
		}
		for (int z = z1; z <= z2; z++) {
			Shapes.set(out, ctx, padX1, 1, z, p.fence().defaultBlockState());
			Shapes.set(out, ctx, padX2, 1, z, p.fence().defaultBlockState());
		}
		Shapes.set(out, ctx, (padX1 + padX2) / 2, 1, (z1 + z2) / 2, p.fenceGate().defaultBlockState()
				.setValue(net.minecraft.world.level.block.FenceGateBlock.FACING, ctx.rotate(Direction.SOUTH)));
		Shapes.box(out, ctx, padX1 + 1, 0, z1 + 1, padX2 - 1, 0, z2 - 1, Blocks.GRASS_BLOCK.defaultBlockState());
		Shapes.set(out, ctx, padX1 + 2, 1, z1 + 2, Blocks.HAY_BLOCK.defaultBlockState());

		return out;
	}
}
