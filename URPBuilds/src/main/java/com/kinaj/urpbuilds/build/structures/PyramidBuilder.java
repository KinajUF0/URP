package com.kinaj.urpbuilds.build.structures;

import com.kinaj.urpbuilds.build.BuildContext;
import com.kinaj.urpbuilds.build.Palette;
import com.kinaj.urpbuilds.build.Placement;
import com.kinaj.urpbuilds.build.StructureGenerator;
import com.kinaj.urpbuilds.util.Shapes;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** A smooth stepped pyramid built from sloped stairs, with a small hidden burial chamber inside. */
public final class PyramidBuilder implements StructureGenerator {

	@Override
	public List<Placement> generate(BuildContext ctx) {
		List<Placement> out = new ArrayList<>();
		Palette p = ctx.palette();

		int base;
		switch (ctx.size()) {
			case SMALL -> base = 11;
			case LARGE -> base = 23;
			default -> base = 17;
		}

		BlockState solid = p.wall().defaultBlockState();
		BlockState accent = p.wallAccent().defaultBlockState();

		int layers = (base + 1) / 2;
		for (int y = 0; y < layers; y++) {
			int length = base - 2 * y;
			if (length < 1) {
				break;
			}
			int x1 = y, x2 = y + length - 1;
			int z1 = y, z2 = y + length - 1;
			Shapes.box(out, ctx, x1, y, z1, x2, y, z2, solid);
			if (length > 1) {
				BlockState north = p.roofStairs().defaultBlockState().setValue(StairBlock.FACING, ctx.rotate(Direction.NORTH));
				BlockState south = p.roofStairs().defaultBlockState().setValue(StairBlock.FACING, ctx.rotate(Direction.SOUTH));
				BlockState east = p.roofStairs().defaultBlockState().setValue(StairBlock.FACING, ctx.rotate(Direction.EAST));
				BlockState west = p.roofStairs().defaultBlockState().setValue(StairBlock.FACING, ctx.rotate(Direction.WEST));
				for (int x = x1; x <= x2; x++) {
					Shapes.set(out, ctx, x, y, z1, north);
					Shapes.set(out, ctx, x, y, z2, south);
				}
				for (int z = z1; z <= z2; z++) {
					Shapes.set(out, ctx, x1, y, z, west);
					Shapes.set(out, ctx, x2, y, z, east);
				}
			} else {
				Shapes.set(out, ctx, x1, y, z1, accent);
			}
		}

		// Hidden burial chamber reached through a corridor from the south face.
		int centerX = base / 2;
		int centerZ = base / 2;
		int corridorZStart = base - 1;
		for (int z = centerZ + 2; z <= corridorZStart; z++) {
			Shapes.box(out, ctx, centerX - 1, 0, z, centerX + 1, 1, z, Blocks.AIR.defaultBlockState());
		}
		Shapes.box(out, ctx, centerX - 2, 0, centerZ - 2, centerX + 2, 2, centerZ + 2, Blocks.AIR.defaultBlockState());
		Shapes.box(out, ctx, centerX - 2, -1, centerZ - 2, centerX + 2, -1, centerZ + 2, p.floor().defaultBlockState());
		Shapes.set(out, ctx, centerX - 2, 1, centerZ, Blocks.WALL_TORCH.defaultBlockState().setValue(net.minecraft.world.level.block.WallTorchBlock.FACING, ctx.rotate(Direction.EAST)));
		Shapes.set(out, ctx, centerX + 2, 1, centerZ, Blocks.WALL_TORCH.defaultBlockState().setValue(net.minecraft.world.level.block.WallTorchBlock.FACING, ctx.rotate(Direction.WEST)));
		Shapes.set(out, ctx, centerX, 0, centerZ, p.wallAccent().defaultBlockState());

		return out;
	}
}
