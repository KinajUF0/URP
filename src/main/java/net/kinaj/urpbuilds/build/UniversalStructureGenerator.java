package net.kinaj.urpbuilds.build;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class UniversalStructureGenerator {
	private UniversalStructureGenerator() {
	}

	public static void generate(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint, String query) {
		switch (blueprint.id()) {
			case "mansion" -> buildMansion(level, origin, facing);
			case "house" -> buildHouse(level, origin, facing);
			case "tower" -> buildTower(level, origin, facing);
			case "castle" -> buildCastle(level, origin, facing);
			case "farm" -> buildFarm(level, origin, facing);
			case "bridge" -> buildBridge(level, origin, facing);
			case "barn" -> buildBarn(level, origin, facing);
			case "cottage" -> buildCottage(level, origin, facing);
			case "modern" -> buildStyledBox(level, origin, facing, blueprint, 3);
			case "shop" -> buildShop(level, origin, facing);
			case "warehouse" -> buildWarehouse(level, origin, facing);
			case "hospital" -> buildHospital(level, origin, facing, blueprint);
			case "police" -> buildPolice(level, origin, facing, blueprint);
			case "city_hall" -> buildCityHall(level, origin, facing, blueprint);
			case "parking" -> buildParking(level, origin, facing, blueprint);
			case "radio_center" -> buildRadioCenter(level, origin, facing, blueprint);
			case "school" -> buildSchool(level, origin, facing, blueprint);
			case "stadium" -> buildStadium(level, origin, facing, blueprint);
			case "airport" -> buildAirport(level, origin, facing, blueprint);
			case "gas_station" -> buildGasStation(level, origin, facing, blueprint);
			case "fire_station" -> buildFireStation(level, origin, facing, blueprint);
			case "prison" -> buildPrison(level, origin, facing, blueprint);
			case "park" -> buildPark(level, origin, facing, blueprint);
			case "church" -> buildChurch(level, origin, facing, blueprint);
			case "bank" -> buildBank(level, origin, facing, blueprint);
			case "metro" -> buildMetro(level, origin, facing, blueprint);
			case "factory" -> buildFactory(level, origin, facing, blueprint);
			case "hotel" -> buildHotel(level, origin, facing, blueprint);
			case "apartment" -> buildApartment(level, origin, facing, blueprint);
			default -> buildGeneric(level, origin, facing, blueprint);
		}
	}

	private static void buildGeneric(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = blueprint.width() - 1;
		int d = blueprint.depth() - 1;
		int h = blueprint.height();
		StructureStyle style = blueprint.style();

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, style.floor);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, w, h, d, style.wall);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, w - 1, h - 1, d - 1);
		addFloors(level, origin, facing, w, d, h, style.floor, 4);
		addWindows(level, origin, facing, w, d, h, style.window);
		addDoor(level, origin, facing, w, style.door);
		BlockPlacer.fill(level, origin, facing, 0, h + 1, 0, w, h + 1, d, style.roof);

		if (blueprint.category() == BuildingCategory.GOVERNMENT) {
			BlockPlacer.fill(level, origin, facing, w / 2 - 1, 1, 0, w / 2, 3, 0, Blocks.AIR);
			BlockPlacer.set(level, origin, facing, w / 2, h + 2, d / 2, Blocks.BELL);
		}
	}

	private static void buildStyledBox(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint, int floors) {
		int w = blueprint.width() - 1;
		int d = blueprint.depth() - 1;
		int h = blueprint.height();
		StructureStyle style = blueprint.style();

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.SMOOTH_STONE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, w, h, d, style.wall);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, w - 1, h - 1, d - 1);
		addFloors(level, origin, facing, w, d, h, style.floor, Math.max(3, h / floors));
		addWindows(level, origin, facing, w, d, h, style.window);
		addDoor(level, origin, facing, w, style.door);
		BlockPlacer.fill(level, origin, facing, 0, h + 1, 0, w, h + 1, d, style.roof);
	}

	private static void buildHospital(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 27;
		int d = 21;
		int h = 12;
		StructureStyle style = StructureStyle.MEDICAL;

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.WHITE_CONCRETE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, w, h, d, style.wall);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, w - 1, h - 1, d - 1);
		addFloors(level, origin, facing, w, d, h, style.floor, 4);

		for (int y = 2; y <= h - 1; y++) {
			BlockPlacer.windowRow(level, origin, facing, 0, y, 3, d - 3, style.window);
			BlockPlacer.windowRow(level, origin, facing, w, y, 3, d - 3, style.window);
		}

		BlockPlacer.fill(level, origin, facing, 10, 4, d / 2 - 1, 12, 4, d / 2 + 1, Blocks.RED_CONCRETE);
		BlockPlacer.set(level, origin, facing, 11, 5, d / 2, Blocks.REDSTONE_TORCH);
		addDoor(level, origin, facing, w, style.door);
		BlockPlacer.fill(level, origin, facing, 0, h + 1, 0, w, h + 1, d, style.roof);

		for (int x = 3; x <= w - 3; x += 5) {
			BlockPlacer.set(level, origin, facing, x, 1, 3, Blocks.WHITE_BED);
			BlockPlacer.set(level, origin, facing, x, 1, d - 3, Blocks.WHITE_BED);
		}
	}

	private static void buildPolice(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 21;
		int d = 17;
		int h = 8;
		StructureStyle style = StructureStyle.POLICE;

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.GRAY_CONCRETE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, w, h, d, style.wall);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, w - 1, h - 1, d - 1);
		addWindows(level, origin, facing, w, d, h, style.window);
		addDoor(level, origin, facing, w, style.door);

		BlockPlacer.fill(level, origin, facing, 2, 1, 2, 7, 4, 7, Blocks.IRON_BARS);
		BlockPlacer.fill(level, origin, facing, 2, 1, 8, 7, 4, 13, Blocks.IRON_BARS);
		BlockPlacer.set(level, origin, facing, w / 2, h + 1, 2, Blocks.BLUE_BANNER);
		BlockPlacer.set(level, origin, facing, w / 2, 1, d / 2, Blocks.IRON_BLOCK);
		BlockPlacer.fill(level, origin, facing, 0, h + 1, 0, w, h + 1, d, style.accent);
	}

	private static void buildCityHall(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 25;
		int d = 21;
		int h = 12;
		StructureStyle style = StructureStyle.GOVERNMENT;

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.POLISHED_ANDESITE);
		BlockPlacer.fill(level, origin, facing, 0, 1, 0, w, 3, 4, Blocks.STONE_BRICK_STAIRS);
		BlockPlacer.hollowBox(level, origin, facing, 0, 4, 0, w, h, d, style.wall);
		BlockPlacer.clearInterior(level, origin, facing, 1, 4, 1, w - 1, h - 1, d - 1);

		for (int x = 2; x <= w - 2; x += 4) {
			BlockPlacer.fill(level, origin, facing, x, 4, 0, x, h, 0, Blocks.QUARTZ_PILLAR);
		}

		BlockPlacer.fill(level, origin, facing, 10, 4, 0, 15, 7, 0, Blocks.AIR);
		addWindows(level, origin, facing, w, d, h, style.window);
		BlockPlacer.fill(level, origin, facing, 0, h + 1, 0, w, h + 1, d, style.roof);
		BlockPlacer.set(level, origin, facing, w / 2, h + 2, d / 2, Blocks.BELL);
		BlockPlacer.set(level, origin, facing, w / 2, h + 3, d / 2, Blocks.DAYLIGHT_DETECTOR);
	}

	private static void buildParking(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 23;
		int d = 19;

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.BLACK_CONCRETE);
		for (int z = 2; z <= d - 2; z += 4) {
			BlockPlacer.fill(level, origin, facing, 1, 0, z, w - 1, 0, z, Blocks.WHITE_CONCRETE);
		}

		for (int x = 3; x <= w - 6; x += 6) {
			for (int z = 3; z <= d - 8; z += 8) {
				BlockPlacer.fill(level, origin, facing, x, 0, z, x + 3, 0, z + 4, Blocks.GRAY_CONCRETE);
			}
		}

		for (int x = 2; x <= w - 2; x += 8) {
			BlockPlacer.set(level, origin, facing, x, 1, 1, Blocks.LANTERN);
			BlockPlacer.set(level, origin, facing, x, 1, d - 1, Blocks.LANTERN);
		}

		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 4, 3, 4, Blocks.GRAY_CONCRETE);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 3, 2, 3);
		BlockPlacer.set(level, origin, facing, 2, 1, 0, Blocks.IRON_DOOR);
	}

	private static void buildRadioCenter(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 19;
		int d = 17;
		int h = 8;

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.GRAY_CONCRETE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, w, h, d, Blocks.IRON_BLOCK);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, w - 1, h - 1, d - 1);
		addDoor(level, origin, facing, w, Blocks.IRON_DOOR);

		int cx = w / 2;
		int cz = d / 2;
		BlockPlacer.fill(level, origin, facing, cx - 1, 1, cz - 1, cx + 1, h + 18, cz + 1, Blocks.IRON_BLOCK);
		BlockPlacer.set(level, origin, facing, cx, h + 19, cz, Blocks.LIGHTNING_ROD);
		BlockPlacer.set(level, origin, facing, cx, h + 20, cz, Blocks.REDSTONE_LAMP);
		BlockPlacer.set(level, origin, facing, cx, h + 21, cz, Blocks.BEACON);

		for (int y = 2; y <= h - 1; y++) {
			BlockPlacer.set(level, origin, facing, 2, y, 2, Blocks.REDSTONE_LAMP);
			BlockPlacer.set(level, origin, facing, w - 2, y, d - 2, Blocks.LECTERN);
		}
	}

	private static void buildSchool(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 23;
		int d = 17;
		int h = 8;
		StructureStyle style = StructureStyle.BRICK;

		buildStyledBox(level, origin, facing, new BuildBlueprint("school", blueprint.displayName(), BuildingCategory.EDUCATION, w + 1, h, d + 1, style), 2);
		BlockPlacer.fill(level, origin, facing, w + 2, 0, 4, w + 10, 0, d - 4, Blocks.GRASS_BLOCK);
		BlockPlacer.set(level, origin, facing, w + 5, 1, 6, Blocks.OAK_FENCE);
		BlockPlacer.set(level, origin, facing, w + 7, 1, 8, Blocks.CRAFTING_TABLE);
		BlockPlacer.set(level, origin, facing, w + 8, 1, 8, Blocks.LECTERN);
	}

	private static void buildStadium(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 35;
		int d = 27;

		BlockPlacer.fill(level, origin, facing, 4, 0, 4, w - 4, 0, d - 4, Blocks.GRASS_BLOCK);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, w, 6, d, Blocks.STONE_BRICKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, w - 1, 5, d - 1);
		BlockPlacer.clearInterior(level, origin, facing, 4, 1, 4, w - 4, 5, d - 4);

		for (int x = 0; x <= w; x += 3) {
			BlockPlacer.set(level, origin, facing, x, 2, 0, Blocks.OAK_STAIRS);
			BlockPlacer.set(level, origin, facing, x, 2, d, Blocks.OAK_STAIRS);
		}
	}

	private static void buildAirport(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 39;
		int d = 27;
		int h = 10;

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.SMOOTH_STONE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, w, h, d, Blocks.WHITE_CONCRETE);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, w - 1, h - 1, d - 1);

		for (int z = 2; z <= d - 2; z += 4) {
			BlockPlacer.fill(level, origin, facing, 0, 2, z, 0, 4, z + 1, Blocks.GLASS);
			BlockPlacer.fill(level, origin, facing, w, 2, z, w, 4, z + 1, Blocks.GLASS);
		}

		BlockPlacer.fill(level, origin, facing, 10, 1, 0, 18, 4, 0, Blocks.AIR);
		BlockPlacer.fill(level, origin, facing, 0, h + 1, 0, w, h + 1, d, Blocks.LIGHT_GRAY_CONCRETE);
	}

	private static void buildGasStation(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 15;
		int d = 11;

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.GRAY_CONCRETE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 6, 4, d, Blocks.WHITE_CONCRETE);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 5, 3, d - 1);

		for (int x = 8; x <= w - 2; x += 4) {
			BlockPlacer.fill(level, origin, facing, x, 1, 2, x, 5, 2, Blocks.IRON_BLOCK);
			BlockPlacer.set(level, origin, facing, x, 6, 2, Blocks.LANTERN);
		}
	}

	private static void buildFireStation(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 17;
		int d = 13;
		int h = 6;

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.RED_CONCRETE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, w, h, d, Blocks.BRICKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, w - 1, h - 1, d - 1);
		BlockPlacer.fill(level, origin, facing, 2, 1, 0, 6, 4, 0, Blocks.AIR);
		BlockPlacer.fill(level, origin, facing, 9, 1, 0, 13, 4, 0, Blocks.AIR);
		BlockPlacer.set(level, origin, facing, w / 2, h + 1, 2, Blocks.RED_BANNER);
	}

	private static void buildPrison(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 25;
		int d = 21;
		int h = 10;

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.STONE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, w, h, d, Blocks.STONE_BRICKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, w - 1, h - 1, d - 1);
		BlockPlacer.fill(level, origin, facing, 0, h + 1, 0, w, h + 3, d, Blocks.COBBLESTONE_WALL);

		for (int x = 2; x <= w - 6; x += 5) {
			BlockPlacer.fill(level, origin, facing, x, 1, 3, x + 3, 4, 6, Blocks.IRON_BARS);
		}
	}

	private static void buildPark(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 23;
		int d = 23;

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.GRASS_BLOCK);
		BlockPlacer.fill(level, origin, facing, 2, 0, 2, w - 2, 0, d - 2, Blocks.DIRT_PATH);

		for (int i = 0; i < 12; i++) {
			int x = 2 + (i * 7) % (w - 4);
			int z = 2 + (i * 5) % (d - 4);
			BlockPlacer.fill(level, origin, facing, x, 1, z, x, 3, z, Blocks.OAK_LOG);
			BlockPlacer.fill(level, origin, facing, x - 1, 4, z - 1, x + 1, 4, z + 1, Blocks.OAK_LEAVES);
		}

		BlockPlacer.set(level, origin, facing, w / 2, 1, d / 2, Blocks.WATER);
		BlockPlacer.fill(level, origin, facing, w / 2 - 2, 0, d - 3, w / 2 + 2, 0, d - 1, Blocks.OAK_SLAB);
	}

	private static void buildChurch(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 15;
		int d = 19;
		int h = 12;

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.STONE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, w, h, d - 6, Blocks.STONE_BRICKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, w - 1, h - 1, d - 7);
		BlockPlacer.hollowBox(level, origin, facing, 4, 1, d - 6, 11, h + 4, d, Blocks.STONE_BRICKS);
		BlockPlacer.clearInterior(level, origin, facing, 5, 1, d - 5, 10, h + 3, d - 1);
		BlockPlacer.fill(level, origin, facing, 0, h + 1, 0, w, h + 1, d - 6, Blocks.STONE_BRICK_STAIRS);
		BlockPlacer.set(level, origin, facing, w / 2, 2, d / 2, Blocks.GOLD_BLOCK);
	}

	private static void buildBank(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		buildStyledBox(level, origin, facing, blueprint, 2);
		int w = blueprint.width() - 1;
		int d = blueprint.depth() - 1;
		BlockPlacer.fill(level, origin, facing, w / 2 - 2, 1, d / 2 - 2, w / 2 + 2, 1, d / 2 + 2, Blocks.IRON_BLOCK);
		BlockPlacer.set(level, origin, facing, w / 2, 2, d / 2, Blocks.CHEST);
	}

	private static void buildMetro(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 17;
		int d = 13;
		int h = 6;

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.STONE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, w, h, d, Blocks.SMOOTH_STONE);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, w - 1, h - 1, d - 1);
		BlockPlacer.fill(level, origin, facing, 2, 0, d / 2 - 1, w - 2, 0, d / 2 + 1, Blocks.RAIL);
		BlockPlacer.fill(level, origin, facing, 6, 1, 0, 11, 4, 0, Blocks.AIR);
		BlockPlacer.set(level, origin, facing, w / 2, 3, 2, Blocks.GLOWSTONE);
	}

	private static void buildFactory(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 25;
		int d = 19;
		int h = 10;

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.GRAY_CONCRETE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, w, h, d, Blocks.IRON_BLOCK);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, w - 1, h - 1, d - 1);
		BlockPlacer.fill(level, origin, facing, 0, h + 1, 0, w, h + 1, d, Blocks.IRON_BLOCK);

		for (int x = 3; x <= w - 3; x += 6) {
			BlockPlacer.set(level, origin, facing, x, 2, d / 2, Blocks.FURNACE);
			BlockPlacer.set(level, origin, facing, x + 1, 2, d / 2, Blocks.BLAST_FURNACE);
		}
	}

	private static void buildHotel(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 19;
		int d = 15;
		int h = 16;
		StructureStyle style = StructureStyle.MODERN;

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.SMOOTH_STONE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, w, h, d, style.wall);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, w - 1, h - 1, d - 1);
		addFloors(level, origin, facing, w, d, h, style.floor, 4);
		addWindows(level, origin, facing, w, d, h, Blocks.GLASS);
		addDoor(level, origin, facing, w, style.door);
		BlockPlacer.fill(level, origin, facing, 0, h + 1, 0, w, h + 1, d, style.roof);
	}

	private static void buildApartment(ServerLevel level, BlockPos origin, Direction facing, BuildBlueprint blueprint) {
		int w = 17;
		int d = 13;
		int h = 14;
		StructureStyle style = StructureStyle.MODERN;

		BlockPlacer.fill(level, origin, facing, 0, 0, 0, w, 0, d, Blocks.GRAY_CONCRETE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, w, h, d, style.wall);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, w - 1, h - 1, d - 1);
		addFloors(level, origin, facing, w, d, h, style.floor, 3);
		addWindows(level, origin, facing, w, d, h, Blocks.GLASS_PANE);
		addDoor(level, origin, facing, w, style.door);
		BlockPlacer.fill(level, origin, facing, 0, h + 1, 0, w, h + 1, d, style.roof);
	}

	private static void addFloors(ServerLevel level, BlockPos origin, Direction facing, int w, int d, int h, Block floor, int spacing) {
		for (int y = spacing; y < h; y += spacing) {
			BlockPlacer.floor(level, origin, facing, 1, 1, w - 1, d - 1, y, floor);
		}
	}

	private static void addWindows(ServerLevel level, BlockPos origin, Direction facing, int w, int d, int h, Block window) {
		for (int y = 2; y <= h - 1; y++) {
			if (y % 3 == 0) {
				continue;
			}
			BlockPlacer.windowRow(level, origin, facing, 0, y, 2, d - 2, window);
			BlockPlacer.windowRow(level, origin, facing, w, y, 2, d - 2, window);
		}
	}

	private static void addDoor(ServerLevel level, BlockPos origin, Direction facing, int w, Block door) {
		int center = w / 2;
		BlockPlacer.fill(level, origin, facing, center - 1, 1, 0, center, 2, 0, Blocks.AIR);
		BlockPlacer.set(level, origin, facing, center - 1, 1, 0, door);
		BlockPlacer.set(level, origin, facing, center - 1, 2, 0, door);
	}

	private static void buildMansion(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 23, 0, 19, Blocks.STONE_BRICKS);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 23, 12, 19, Blocks.STONE_BRICKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 22, 11, 18);
		addFloors(level, origin, facing, 23, 19, 12, Blocks.OAK_PLANKS, 5);
		addWindows(level, origin, facing, 23, 19, 12, Blocks.GLASS_PANE);
		addDoor(level, origin, facing, 23, Blocks.OAK_DOOR);
		BlockPlacer.fill(level, origin, facing, 0, 13, 0, 23, 13, 19, Blocks.DARK_OAK_STAIRS);
	}

	private static void buildHouse(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 8, 0, 8, Blocks.COBBLESTONE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 8, 5, 8, Blocks.OAK_PLANKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 7, 4, 7);
		addDoor(level, origin, facing, 8, Blocks.OAK_DOOR);
		addWindows(level, origin, facing, 8, 8, 5, Blocks.GLASS_PANE);
		BlockPlacer.fill(level, origin, facing, 0, 6, 0, 8, 6, 8, Blocks.OAK_STAIRS);
	}

	private static void buildTower(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 8, 0, 8, Blocks.STONE_BRICKS);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 8, 22, 8, Blocks.STONE_BRICKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 7, 21, 7);
		addFloors(level, origin, facing, 8, 8, 22, Blocks.OAK_PLANKS, 4);
		addDoor(level, origin, facing, 8, Blocks.IRON_DOOR);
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
		addDoor(level, origin, facing, 31, Blocks.IRON_DOOR);
	}

	private static void buildFarm(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 19, 0, 19, Blocks.GRASS_BLOCK);
		BlockPlacer.hollowBox(level, origin, facing, 1, 1, 1, 7, 5, 7, Blocks.OAK_PLANKS);
		BlockPlacer.clearInterior(level, origin, facing, 2, 1, 2, 6, 4, 6);
		addDoor(level, origin, facing, 7, Blocks.OAK_DOOR);

		for (int x = 10; x <= 18; x += 3) {
			for (int z = 2; z <= 17; z += 3) {
				BlockPlacer.fill(level, origin, facing, x, 0, z, x + 1, 0, z + 1, Blocks.FARMLAND);
				BlockPlacer.set(level, origin, facing, x, 1, z, Blocks.WHEAT);
			}
		}
	}

	private static void buildBridge(ServerLevel level, BlockPos origin, Direction facing) {
		for (int z = 0; z <= 27; z++) {
			BlockPlacer.fill(level, origin, facing, 0, 1, z, 5, 1, z, Blocks.OAK_PLANKS);
			BlockPlacer.set(level, origin, facing, 0, 2, z, Blocks.OAK_FENCE);
			BlockPlacer.set(level, origin, facing, 5, 2, z, Blocks.OAK_FENCE);
		}
	}

	private static void buildBarn(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 13, 0, 17, Blocks.DIRT);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 13, 7, 17, Blocks.SPRUCE_PLANKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 12, 6, 16);
		addDoor(level, origin, facing, 13, Blocks.SPRUCE_DOOR);
		BlockPlacer.fill(level, origin, facing, 1, 1, 8, 12, 4, 8, Blocks.HAY_BLOCK);
	}

	private static void buildCottage(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 10, 0, 10, Blocks.COBBLESTONE);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 10, 5, 10, Blocks.SPRUCE_PLANKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 9, 4, 9);
		addDoor(level, origin, facing, 10, Blocks.SPRUCE_DOOR);
		BlockPlacer.fill(level, origin, facing, 0, 6, 0, 10, 6, 10, Blocks.SPRUCE_STAIRS);
	}

	private static void buildShop(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 9, 0, 9, Blocks.STONE_BRICKS);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 9, 5, 9, Blocks.BRICKS);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 8, 4, 8);
		addWindows(level, origin, facing, 9, 9, 5, Blocks.GLASS_PANE);
		BlockPlacer.set(level, origin, facing, 4, 1, 4, Blocks.CHEST);
	}

	private static void buildWarehouse(ServerLevel level, BlockPos origin, Direction facing) {
		BlockPlacer.fill(level, origin, facing, 0, 0, 0, 17, 0, 13, Blocks.GRAVEL);
		BlockPlacer.hollowBox(level, origin, facing, 0, 1, 0, 17, 6, 13, Blocks.IRON_BLOCK);
		BlockPlacer.clearInterior(level, origin, facing, 1, 1, 1, 16, 5, 12);
		addDoor(level, origin, facing, 17, Blocks.IRON_DOOR);

		for (int x = 2; x <= 15; x += 4) {
			BlockPlacer.set(level, origin, facing, x, 1, 6, Blocks.CHEST);
		}
	}
}
