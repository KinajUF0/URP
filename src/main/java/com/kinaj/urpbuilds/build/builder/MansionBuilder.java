package com.kinaj.urpbuilds.build.builder;

import com.kinaj.urpbuilds.build.OrientedPlan;
import com.kinaj.urpbuilds.build.StructurePlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;

public final class MansionBuilder implements StructureBuilder {
	@Override
	public StructurePlan build(BlockPos origin, Direction facing) {
		OrientedPlan p = new OrientedPlan(origin, facing);

		BlockState wall = Blocks.STONE_BRICKS.defaultBlockState();
		BlockState accent = Blocks.DARK_OAK_PLANKS.defaultBlockState();
		BlockState floor = Blocks.DARK_OAK_PLANKS.defaultBlockState();
		BlockState roof = Blocks.DEEPSLATE_TILES.defaultBlockState();
		BlockState glass = Blocks.GLASS_PANE.defaultBlockState();
		BlockState pillar = Blocks.POLISHED_ANDESITE.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		BlockState stairs = Blocks.STONE_BRICK_STAIRS.defaultBlockState();

		int w = 21;
		int d = 15;
		int h = 10;

		// Ground floor shell
		p.hollowBox(0, 0, 0, w, 5, d, wall, floor, accent);
		p.clearInterior(0, 0, 0, w, 5, d, air);

		// Second floor shell
		p.hollowBox(0, 5, 0, w, h, d, wall, accent, wall);
		p.clearInterior(0, 5, 0, w, h, d, air);

		// Pillars on facade
		for (int y = 0; y <= h; y++) {
			p.set(0, y, 0, pillar);
			p.set(w, y, 0, pillar);
			p.set(0, y, d, pillar);
			p.set(w, y, d, pillar);
			p.set(7, y, 0, pillar);
			p.set(14, y, 0, pillar);
		}

		// Grand entrance
		p.fill(9, 1, 0, 12, 3, 0, air);
		placeDoubleDoor(p, 10, 1, 0, facing);
		placeDoubleDoor(p, 11, 1, 0, facing, DoorHingeSide.RIGHT);

		// Entrance stairs
		for (int i = 0; i < 3; i++) {
			p.fill(9 - i, 0, -1 - i, 12 + i, 0, -1 - i, Blocks.STONE_BRICKS.defaultBlockState());
			for (int x = 9 - i; x <= 12 + i; x++) {
				p.set(x, 0, -1 - i, stairs
						.setValue(StairBlock.FACING, facing.getOpposite())
						.setValue(StairBlock.HALF, Half.BOTTOM)
						.setValue(StairBlock.SHAPE, StairsShape.STRAIGHT));
			}
		}

		// Windows — ground floor
		for (int x = 2; x <= w - 2; x += 3) {
			if (x >= 9 && x <= 12) {
				continue;
			}
			p.set(x, 2, 0, glass);
			p.set(x, 2, d, glass);
			p.set(x, 7, 0, glass);
			p.set(x, 7, d, glass);
		}
		for (int z = 3; z <= d - 3; z += 3) {
			p.set(0, 2, z, glass);
			p.set(w, 2, z, glass);
			p.set(0, 7, z, glass);
			p.set(w, 7, z, glass);
		}

		// Interior walls / rooms
		p.fill(7, 1, 1, 7, 4, d - 1, wall);
		p.fill(14, 1, 1, 14, 4, d - 1, wall);
		p.fill(1, 1, 7, 6, 4, 7, wall);
		p.fill(15, 1, 7, w - 1, 4, 7, wall);
		// Doorways in interior walls
		p.fill(7, 1, 3, 7, 3, 4, air);
		p.fill(14, 1, 3, 14, 3, 4, air);
		p.fill(3, 1, 7, 4, 3, 7, air);
		p.fill(17, 1, 7, 18, 3, 7, air);

		// Central hall chandelier-ish
		p.set(10, 4, 7, Blocks.IRON_CHAIN.defaultBlockState());
		p.set(11, 4, 7, Blocks.IRON_CHAIN.defaultBlockState());
		p.set(10, 3, 7, Blocks.LANTERN.defaultBlockState());
		p.set(11, 3, 7, Blocks.LANTERN.defaultBlockState());

		// Stairs to second floor
		for (int i = 0; i < 5; i++) {
			p.set(10, 1 + i, 11 + i, Blocks.DARK_OAK_STAIRS.defaultBlockState()
					.setValue(StairBlock.FACING, facing));
			p.set(11, 1 + i, 11 + i, Blocks.DARK_OAK_STAIRS.defaultBlockState()
					.setValue(StairBlock.FACING, facing));
			p.fill(10, 1 + i, 12 + i, 11, 1 + i, d - 1, air);
		}

		// Balcony
		p.fill(8, 5, -2, 13, 5, -1, Blocks.DARK_OAK_SLAB.defaultBlockState());
		for (int x = 8; x <= 13; x++) {
			p.set(x, 6, -2, Blocks.DARK_OAK_FENCE.defaultBlockState());
		}
		p.set(8, 6, -1, Blocks.DARK_OAK_FENCE.defaultBlockState());
		p.set(13, 6, -1, Blocks.DARK_OAK_FENCE.defaultBlockState());

		// Roof
		for (int layer = 0; layer < 5; layer++) {
			int y = h + 1 + layer;
			int inset = layer;
			p.fill(inset, y, inset, w - inset, y, d - inset, roof);
		}

		// Towers on sides
		buildTower(p, -3, 0, 0, 4);
		buildTower(p, w - 1, 0, 0, 4);

		// Furniture accents
		p.set(2, 1, 2, Blocks.BOOKSHELF.defaultBlockState());
		p.set(2, 2, 2, Blocks.BOOKSHELF.defaultBlockState());
		p.set(3, 1, 2, Blocks.BOOKSHELF.defaultBlockState());
		p.set(19, 1, 2, Blocks.CHEST.defaultBlockState());
		p.set(2, 1, 12, Blocks.RED_BED.defaultBlockState());
		p.set(18, 1, 12, Blocks.BLUE_BED.defaultBlockState());
		p.set(10, 1, 2, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, facing.getOpposite()));
		p.set(11, 1, 2, Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, facing.getOpposite()));
		p.set(10, 1, 3, Blocks.DARK_OAK_SLAB.defaultBlockState());
		p.set(11, 1, 3, Blocks.DARK_OAK_SLAB.defaultBlockState());

		// Front garden path
		for (int z = -6; z <= -1; z++) {
			p.set(10, 0, z, Blocks.GRAVEL.defaultBlockState());
			p.set(11, 0, z, Blocks.GRAVEL.defaultBlockState());
		}
		p.set(8, 0, -4, Blocks.ROSE_BUSH.defaultBlockState());
		p.set(13, 0, -4, Blocks.LILAC.defaultBlockState());

		return p.plan();
	}

	private static void buildTower(OrientedPlan p, int x, int y, int z, int size) {
		BlockState wall = Blocks.STONE_BRICKS.defaultBlockState();
		BlockState roof = Blocks.DEEPSLATE_TILES.defaultBlockState();
		BlockState air = Blocks.AIR.defaultBlockState();
		p.hollowBox(x, y, z, x + size, y + 12, z + size, wall, Blocks.STONE.defaultBlockState(), wall);
		p.clearInterior(x, y, z, x + size, y + 12, z + size, air);
		for (int i = 0; i < 3; i++) {
			p.fill(x + i, y + 13 + i, z + i, x + size - i, y + 13 + i, z + size - i, roof);
		}
		p.set(x + 2, 3, z, Blocks.GLASS_PANE.defaultBlockState());
		p.set(x + 2, 8, z, Blocks.GLASS_PANE.defaultBlockState());
	}

	private static void placeDoubleDoor(OrientedPlan p, int x, int y, int z, Direction facing) {
		placeDoubleDoor(p, x, y, z, facing, DoorHingeSide.LEFT);
	}

	private static void placeDoubleDoor(OrientedPlan p, int x, int y, int z, Direction facing, DoorHingeSide hinge) {
		p.set(x, y, z, Blocks.DARK_OAK_DOOR.defaultBlockState()
				.setValue(DoorBlock.FACING, facing)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
				.setValue(DoorBlock.HINGE, hinge)
				.setValue(DoorBlock.OPEN, false));
		p.set(x, y + 1, z, Blocks.DARK_OAK_DOOR.defaultBlockState()
				.setValue(DoorBlock.FACING, facing)
				.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
				.setValue(DoorBlock.HINGE, hinge)
				.setValue(DoorBlock.OPEN, false));
	}
}
