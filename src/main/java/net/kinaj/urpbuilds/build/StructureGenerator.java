package net.kinaj.urpbuilds.build;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

public final class StructureGenerator {
	private StructureGenerator() {
	}

	public static void generate(ServerLevel level, BlockPos origin, Direction facing, BuildType type) {
		switch (type) {
			case MANSION -> buildMansion(level, origin, facing);
			case HOUSE -> buildHouse(level, origin, facing);
			case TOWER -> buildTower(level, origin, facing);
			case CASTLE -> buildCastle(level, origin, facing);
			case FARM -> buildFarm(level, origin, facing);
			case TEMPLE -> buildTemple(level, origin, facing);
			case BRIDGE -> buildBridge(level, origin, facing);
			case BARN -> buildBarn(level, origin, facing);
			case COTTAGE -> buildCottage(level, origin, facing);
			case MODERN -> buildModern(level, origin, facing);
			case SHOP -> buildShop(level, origin, facing);
			case WAREHOUSE -> buildWarehouse(level, origin, facing);
		}
	}

	private static void buildMansion(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 23, 0, 19, Blocks.STONE_BRICKS);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 23, 12, 19, Blocks.STONE_BRICKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 22, 11, 18);

		for (int floor = 1; floor <= 11; floor += 5) {
			BlockPlacer.floor(level, origin, facing, 1, 1, 22, 18, floor, Blocks.OAK_PLANKS);
		}

		for (int x = 2; x <= 21; x += 6) {
			for (int z = 2; z <= 17; z += 5) {
				BlockPlacer.set(level, origin, facing, x, 1, z, Blocks.QUARTZ_PILLAR);
				BlockPlacer.set(level, origin, facing, x, 6, z, Blocks.QUARTZ_PILLAR);
			}
		}

		for (int y = 2; y <= 10; y++) {
			BlockPlacer.windowRow(level, origin, facing, 0, y, 4, 15, Blocks.GLASS_PANE);
			BlockPlacer.windowRow(level, origin, facing, 23, y, 4, 15, Blocks.GLASS_PANE);
		}

		BlockPlacer.fill(level, origin, facing, 10, 1, 0, 13, 3, 0, Blocks.AIR);
		BlockPlacer.set(level, origin, facing, 11, 1, 0, Blocks.OAK_DOOR);
		BlockPlacer.set(level, origin, facing, 11, 2, 0, Blocks.OAK_DOOR);
		BlockPlacer.fill(level, origin, facing, 0, 13, 0, 23, 13, 19, Blocks.DARK_OAK_STAIRS);
	}

	private static void buildHouse(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 8, 0, 8, Blocks.COBBLESTONE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 8, 5, 8, Blocks.OAK_PLANKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 7, 4, 7);
		BlockPlacer.floor(level, origin, facing, 1, 1, 7, 7, 4, Blocks.OAK_PLANKS);
		BlockPlacer.fill(level, origin, facing, 0, 6, 0, 8, 6, 8, Blocks.OAK_STAIRS);
		BlockPlacer.fill(level, origin, facing, 3, 1, 0, 4, 2, 0, Blocks.AIR);
		BlockPlacer.set(level, origin, facing, 3, 1, 0, Blocks.OAK_DOOR);
		BlockPlacer.set(level, origin, facing, 3, 2, 0, Blocks.OAK_DOOR);
		BlockPlacer.windowRow(level, origin, facing, 0, 2, 2, 6, Blocks.GLASS_PANE);
		BlockPlacer.windowRow(level, origin, facing, 8, 2, 2, 6, Blocks.GLASS_PANE);
	}

	private static void buildTower(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 8, 0, 8, Blocks.STONE_BRICKS);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 8, 22, 8, Blocks.STONE_BRICKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 7, 21, 7);

		for (int y = 1; y <= 20; y += 4) {
			BlockPlacer.floor(level, origin, facing, 1, 1, 7, 7, y, Blocks.OAK_PLANKS);
		}

		BlockPlacer.fill(level, origin, facing, 3, 1, 0, 5, 2, 0, Blocks.AIR);
		BlockPlacer.set(level, origin, facing, 4, 1, 0, Blocks.IRON_DOOR);
		BlockPlacer.set(level, origin, facing, 4, 2, 0, Blocks.IRON_DOOR);
		BlockPlacer.fill(level, origin, facing, 0, 23, 0, 8, 23, 8, Blocks.STONE_BRICK_STAIRS);
		BlockPlacer.set(level, origin, facing, 4, 24, 4, Blocks.LANTERN);
	}

	private static void buildCastle(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 31, 0, 31, Blocks.STONE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 31, 6, 31, Blocks.COBBLESTONE);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 30, 5, 30);

		for (int cornerX : new int[] {0, 24}) {
			for (int cornerZ : new int[] {0, 24}) {
				BlockPlacer.hollowBox(level, origin, facing, cornerX, 1, cornerZ, cornerX + 7, 14, cornerZ + 7, Blocks.STONE_BRICKS);
				BlockPlacer.clearInterior(level, origin, facing, cornerX + 1, 1, cornerZ + 1, cornerX + 6, 13, cornerZ + 6);
			}
		}

		BlockPlacer.hollowBox(level, origin, facing, 10, 1, 10, 21, 10, 21, Blocks.STONE_BRICKS);
		BlockPlacer.clearInterior(level, origin, facing, 11, 1, 11, 20, 9, 20);
		BlockPlacer.fill(level, origin, facing, 14, 1, 0, 17, 3, 0, Blocks.AIR);
		BlockPlacer.set(level, origin, facing, 15, 1, 0, Blocks.IRON_DOOR);
		BlockPlacer.set(level, origin, facing, 15, 2, 0, Blocks.IRON_DOOR);
	}

	private static void buildFarm(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 19, 0, 19, Blocks.GRASS_BLOCK);
		BlockPlacer.hollowBox(level, origin, facing, 1, 1, 1, 7, 5, 7, Blocks.OAK_PLANKS);
		BlockPlacer.clearInterior(level, origin, facing, 2, 1, 2, 6, 4, 6);
		BlockPlacer.fill(level, origin, facing, 1, 6, 1, 7, 6, 7, Blocks.OAK_STAIRS);
		BlockPlacer.fill(level, origin, facing, 3, 1, 1, 4, 2, 1, Blocks.AIR);
		BlockPlacer.set(level, origin, facing, 3, 1, 1, Blocks.OAK_DOOR);

		for (int x = 10; x <= 18; x += 3) {
			for (int z = 2; z <= 17; z += 3) {
				BlockPlacer.fill(level, origin, facing, x, 0, z, x + 1, 0, z + 1, Blocks.FARMLAND);
				BlockPlacer.set(level, origin, facing, x, 1, z, Blocks.WHEAT);
				BlockPlacer.set(level, origin, facing, x + 1, 1, z + 1, Blocks.WHEAT);
			}
		}

		BlockPlacer.fill(level, origin, facing, 9, 1, 2, 9, 2, 17, Blocks.OAK_FENCE);
	}

	private static void buildTemple(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 15, 0, 15, Blocks.QUARTZ_BLOCK);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 15, 8, 15, Blocks.QUARTZ_BLOCK);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 14, 7, 14);

		for (int x = 2; x <= 13; x += 4) {
			for (int z = 2; z <= 13; z += 4) {
				BlockPlacer.fill(level, origin, facing, x, 1, z, x, 7, z, Blocks.QUARTZ_PILLAR);
			}
		}

		BlockPlacer.fill(level, origin, facing, 0, 9, 0, 15, 9, 15, Blocks.QUARTZ_STAIRS);
		BlockPlacer.fill(level, origin, facing, 6, 1, 0, 9, 3, 0, Blocks.AIR);
		BlockPlacer.set(level, origin, facing, 7, 1, 0, Blocks.IRON_DOOR);
		BlockPlacer.set(level, origin, facing, 7, 2, 0, Blocks.IRON_DOOR);
		BlockPlacer.set(level, origin, facing, 7, 4, 7, Blocks.GOLD_BLOCK);
	}

	private static void buildBridge(ServerLevel level, BlockPos origin, Direction facing) {
		for (int z = 0; z <= 23; z++) {
			BlockPlacer.fill(level, origin, facing, 0, 1, z, 4, 1, z, Blocks.OAK_PLANKS);
			BlockPlacer.set(level, origin, facing, 0, 2, z, Blocks.OAK_FENCE);
			BlockPlacer.set(level, origin, facing, 4, 2, z, Blocks.OAK_FENCE);
		}

		for (int z = 0; z <= 23; z += 6) {
			BlockPlacer.fill(level, origin, facing, 0, 0, z, 4, 0, z, Blocks.OAK_LOG);
			BlockPlacer.fill(level, origin, facing, 0, 2, z, 4, 4, z, Blocks.OAK_PLANKS);
		}
	}

	private static void buildBarn(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 13, 0, 17, Blocks.DIRT);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 13, 7, 17, Blocks.SPRUCE_PLANKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 12, 6, 16);
		BlockPlacer.fill(level, origin, facing, 0, 8, 0, 13, 8, 17, Blocks.SPRUCE_STAIRS);
		BlockPlacer.fill(level, origin, facing, 5, 1, 0, 8, 4, 0, Blocks.AIR);
		BlockPlacer.set(level, origin, facing, 6, 1, 0, Blocks.SPRUCE_DOOR);
		BlockPlacer.set(level, origin, facing, 6, 2, 0, Blocks.SPRUCE_DOOR);
		BlockPlacer.fill(level, origin, facing, 1, 1, 8, 12, 4, 8, Blocks.HAY_BLOCK);
	}

	private static void buildCottage(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 10, 0, 10, Blocks.COBBLESTONE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 10, 5, 10, Blocks.SPRUCE_PLANKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 9, 4, 9);
		BlockPlacer.fill(level, origin, facing, 0, 6, 0, 10, 6, 10, Blocks.SPRUCE_STAIRS);
		BlockPlacer.fill(level, origin, facing, 4, 1, 0, 5, 2, 0, Blocks.AIR);
		BlockPlacer.set(level, origin, facing, 4, 1, 0, Blocks.SPRUCE_DOOR);
		BlockPlacer.set(level, origin, facing, 4, 2, 0, Blocks.SPRUCE_DOOR);
		BlockPlacer.set(level, origin, facing, 2, 3, 5, Blocks.FLOWER_POT);
	}

	private static void buildModern(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 13, 0, 13, Blocks.SMOOTH_STONE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 13, 7, 13, Blocks.WHITE_CONCRETE);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 12, 6, 12);

		for (int y = 2; y <= 5; y++) {
			BlockPlacer.windowRow(level, origin, facing, 0, y, 3, 10, Blocks.GLASS);
			BlockPlacer.windowRow(level, origin, facing, 13, y, 3, 10, Blocks.GLASS);
		}

		BlockPlacer.fill(level, origin, facing, 0, 8, 0, 13, 8, 13, Blocks.SMOOTH_QUARTZ);
		BlockPlacer.fill(level, origin, facing, 5, 1, 0, 8, 3, 0, Blocks.AIR);
		BlockPlacer.set(level, origin, facing, 6, 1, 0, Blocks.IRON_DOOR);
		BlockPlacer.set(level, origin, facing, 6, 2, 0, Blocks.IRON_DOOR);
	}

	private static void buildShop(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 9, 0, 9, Blocks.STONE_BRICKS);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 9, 5, 9, Blocks.BRICKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 8, 4, 8);
		BlockPlacer.fill(level, origin, facing, 0, 6, 0, 9, 6, 9, Blocks.BRICK_STAIRS);
		BlockPlacer.fill(level, origin, facing, 3, 1, 0, 6, 2, 0, Blocks.AIR);
		BlockPlacer.windowRow(level, origin, facing, 0, 2, 2, 7, Blocks.GLASS_PANE);
		BlockPlacer.set(level, origin, facing, 4, 1, 4, Blocks.CHEST);
		BlockPlacer.set(level, origin, facing, 5, 1, 4, Blocks.CRAFTING_TABLE);
	}

	private static void buildWarehouse(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 17, 0, 13, Blocks.GRAVEL);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 17, 6, 13, Blocks.IRON_BLOCK);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 16, 5, 12);
		BlockPlacer.fill(level, origin, facing, 0, 7, 0, 17, 7, 13, Blocks.IRON_BLOCK);
		BlockPlacer.fill(level, origin, facing, 7, 1, 0, 10, 3, 0, Blocks.AIR);
		BlockPlacer.set(level, origin, facing, 8, 1, 0, Blocks.IRON_DOOR);
		BlockPlacer.set(level, origin, facing, 8, 2, 0, Blocks.IRON_DOOR);

		for (int x = 2; x <= 15; x += 4) {
			BlockPlacer.set(level, origin, facing, x, 1, 6, Blocks.CHEST);
		}
	}
}
