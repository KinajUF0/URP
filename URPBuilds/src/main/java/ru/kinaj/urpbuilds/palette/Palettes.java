package ru.kinaj.urpbuilds.palette;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Blocks;

/** Every palette the mod knows about, keyed by id. */
public final class Palettes {
	private static final Map<String, Palette> BY_ID = new LinkedHashMap<>();

	public static final Palette OAK = register(Palette.builder("oak", "дубовый", "дуб", "деревян", "дерев", "oak", "wood")
			.foundation(Blocks.COBBLESTONE)
			.wall(Blocks.OAK_PLANKS)
			.accent(Blocks.STRIPPED_OAK_WOOD)
			.pillar(Blocks.OAK_LOG)
			.floor(Blocks.OAK_PLANKS)
			.wallStairs(Blocks.OAK_STAIRS)
			.wallSlab(Blocks.OAK_SLAB)
			.lowWall(Blocks.COBBLESTONE_WALL)
			.roof(Blocks.SPRUCE_PLANKS)
			.roofStairs(Blocks.SPRUCE_STAIRS)
			.roofSlab(Blocks.SPRUCE_SLAB)
			.fence(Blocks.OAK_FENCE)
			.fenceGate(Blocks.OAK_FENCE_GATE)
			.door(Blocks.OAK_DOOR)
			.trapdoor(Blocks.OAK_TRAPDOOR)
			.detail(Blocks.BOOKSHELF)
			.carpet(Blocks.RED_CARPET)
			.build());

	public static final Palette SPRUCE = register(Palette.builder("spruce", "еловый", "ел", "ель", "таеж", "северн", "spruce")
			.foundation(Blocks.COBBLESTONE)
			.wall(Blocks.SPRUCE_PLANKS)
			.accent(Blocks.STRIPPED_SPRUCE_WOOD)
			.pillar(Blocks.SPRUCE_LOG)
			.floor(Blocks.SPRUCE_PLANKS)
			.wallStairs(Blocks.SPRUCE_STAIRS)
			.wallSlab(Blocks.SPRUCE_SLAB)
			.lowWall(Blocks.COBBLESTONE_WALL)
			.roof(Blocks.DARK_OAK_PLANKS)
			.roofStairs(Blocks.DARK_OAK_STAIRS)
			.roofSlab(Blocks.DARK_OAK_SLAB)
			.fence(Blocks.SPRUCE_FENCE)
			.fenceGate(Blocks.SPRUCE_FENCE_GATE)
			.door(Blocks.SPRUCE_DOOR)
			.trapdoor(Blocks.SPRUCE_TRAPDOOR)
			.detail(Blocks.BOOKSHELF)
			.carpet(Blocks.GREEN_CARPET)
			.build());

	public static final Palette DARK_OAK = register(Palette.builder("dark_oak", "тёмный дуб", "темн", "тёмн", "мрачн", "готич", "dark")
			.foundation(Blocks.COBBLESTONE)
			.wall(Blocks.DARK_OAK_PLANKS)
			.accent(Blocks.STRIPPED_DARK_OAK_WOOD)
			.pillar(Blocks.DARK_OAK_LOG)
			.floor(Blocks.DARK_OAK_PLANKS)
			.wallStairs(Blocks.DARK_OAK_STAIRS)
			.wallSlab(Blocks.DARK_OAK_SLAB)
			.lowWall(Blocks.COBBLESTONE_WALL)
			.roof(Blocks.DEEPSLATE_TILES)
			.roofStairs(Blocks.DEEPSLATE_TILE_STAIRS)
			.roofSlab(Blocks.DEEPSLATE_TILE_SLAB)
			.fence(Blocks.DARK_OAK_FENCE)
			.fenceGate(Blocks.DARK_OAK_FENCE_GATE)
			.door(Blocks.DARK_OAK_DOOR)
			.trapdoor(Blocks.DARK_OAK_TRAPDOOR)
			.detail(Blocks.BOOKSHELF)
			.carpet(Blocks.RED_CARPET)
			.build());

	public static final Palette BIRCH = register(Palette.builder("birch", "берёзовый", "берез", "берёз", "светл", "birch")
			.foundation(Blocks.STONE_BRICKS)
			.wall(Blocks.BIRCH_PLANKS)
			.accent(Blocks.STRIPPED_BIRCH_WOOD)
			.pillar(Blocks.BIRCH_LOG)
			.floor(Blocks.BIRCH_PLANKS)
			.wallStairs(Blocks.BIRCH_STAIRS)
			.wallSlab(Blocks.BIRCH_SLAB)
			.lowWall(Blocks.STONE_BRICK_WALL)
			.roof(Blocks.SPRUCE_PLANKS)
			.roofStairs(Blocks.SPRUCE_STAIRS)
			.roofSlab(Blocks.SPRUCE_SLAB)
			.fence(Blocks.BIRCH_FENCE)
			.fenceGate(Blocks.BIRCH_FENCE_GATE)
			.door(Blocks.BIRCH_DOOR)
			.trapdoor(Blocks.BIRCH_TRAPDOOR)
			.detail(Blocks.BOOKSHELF)
			.carpet(Blocks.LIGHT_BLUE_CARPET)
			.build());

	public static final Palette STONE = register(Palette.builder("stone", "каменный", "камен", "камн", "камень", "stone")
			.foundation(Blocks.COBBLESTONE)
			.wall(Blocks.STONE)
			.accent(Blocks.POLISHED_ANDESITE)
			.pillar(Blocks.STONE_BRICKS)
			.floor(Blocks.SMOOTH_STONE)
			.wallStairs(Blocks.STONE_STAIRS)
			.wallSlab(Blocks.STONE_SLAB)
			.lowWall(Blocks.COBBLESTONE_WALL)
			.roof(Blocks.DARK_OAK_PLANKS)
			.roofStairs(Blocks.DARK_OAK_STAIRS)
			.roofSlab(Blocks.DARK_OAK_SLAB)
			.fence(Blocks.DARK_OAK_FENCE)
			.fenceGate(Blocks.DARK_OAK_FENCE_GATE)
			.door(Blocks.DARK_OAK_DOOR)
			.trapdoor(Blocks.DARK_OAK_TRAPDOOR)
			.detail(Blocks.CHISELED_STONE_BRICKS)
			.carpet(Blocks.GRAY_CARPET)
			.beam(Blocks.DARK_OAK_LOG)
			.build());

	public static final Palette STONE_BRICK = register(Palette.builder("stone_brick", "каменный кирпич", "камен кирпич", "камн кирпич", "средневеков", "рыцарск", "stone brick")
			.foundation(Blocks.COBBLESTONE)
			.wall(Blocks.STONE_BRICKS)
			.accent(Blocks.CHISELED_STONE_BRICKS)
			.pillar(Blocks.STONE_BRICKS)
			.floor(Blocks.POLISHED_ANDESITE)
			.wallStairs(Blocks.STONE_BRICK_STAIRS)
			.wallSlab(Blocks.STONE_BRICK_SLAB)
			.lowWall(Blocks.STONE_BRICK_WALL)
			.roof(Blocks.DARK_OAK_PLANKS)
			.roofStairs(Blocks.DARK_OAK_STAIRS)
			.roofSlab(Blocks.DARK_OAK_SLAB)
			.fence(Blocks.DARK_OAK_FENCE)
			.fenceGate(Blocks.DARK_OAK_FENCE_GATE)
			.door(Blocks.DARK_OAK_DOOR)
			.trapdoor(Blocks.DARK_OAK_TRAPDOOR)
			.detail(Blocks.CHISELED_STONE_BRICKS)
			.carpet(Blocks.RED_CARPET)
			.beam(Blocks.DARK_OAK_LOG)
			.build());

	public static final Palette DEEPSLATE = register(Palette.builder("deepslate", "сланцевый", "сланц", "глубинн", "черн", "чёрн", "deepslate")
			.foundation(Blocks.COBBLED_DEEPSLATE)
			.wall(Blocks.DEEPSLATE_BRICKS)
			.accent(Blocks.POLISHED_DEEPSLATE)
			.pillar(Blocks.CHISELED_DEEPSLATE)
			.floor(Blocks.DEEPSLATE_TILES)
			.wallStairs(Blocks.DEEPSLATE_BRICK_STAIRS)
			.wallSlab(Blocks.DEEPSLATE_BRICK_SLAB)
			.lowWall(Blocks.DEEPSLATE_BRICK_WALL)
			.roof(Blocks.DEEPSLATE_TILES)
			.roofStairs(Blocks.DEEPSLATE_TILE_STAIRS)
			.roofSlab(Blocks.DEEPSLATE_TILE_SLAB)
			.fence(Blocks.DARK_OAK_FENCE)
			.fenceGate(Blocks.DARK_OAK_FENCE_GATE)
			.door(Blocks.DARK_OAK_DOOR)
			.trapdoor(Blocks.DARK_OAK_TRAPDOOR)
			.light(Blocks.SOUL_LANTERN)
			.detail(Blocks.CHISELED_DEEPSLATE)
			.carpet(Blocks.BLACK_CARPET)
			.beam(Blocks.DARK_OAK_LOG)
			.build());

	public static final Palette SANDSTONE = register(Palette.builder("sandstone", "песчаный", "песчан", "пустынн", "египетск", "sandstone", "desert")
			.foundation(Blocks.CUT_SANDSTONE)
			.wall(Blocks.SANDSTONE)
			.accent(Blocks.CUT_SANDSTONE)
			.pillar(Blocks.CHISELED_SANDSTONE)
			.floor(Blocks.SMOOTH_SANDSTONE)
			.wallStairs(Blocks.SANDSTONE_STAIRS)
			.wallSlab(Blocks.SANDSTONE_SLAB)
			.lowWall(Blocks.SANDSTONE_WALL)
			.roof(Blocks.SMOOTH_SANDSTONE)
			.roofStairs(Blocks.SMOOTH_SANDSTONE_STAIRS)
			.roofSlab(Blocks.SMOOTH_SANDSTONE_SLAB)
			.fence(Blocks.ACACIA_FENCE)
			.fenceGate(Blocks.ACACIA_FENCE_GATE)
			.door(Blocks.ACACIA_DOOR)
			.trapdoor(Blocks.ACACIA_TRAPDOOR)
			.detail(Blocks.CHISELED_SANDSTONE)
			.carpet(Blocks.ORANGE_CARPET)
			.path(Blocks.SMOOTH_SANDSTONE)
			.beam(Blocks.ACACIA_LOG)
			.build());

	public static final Palette QUARTZ = register(Palette.builder("quartz", "кварцевый", "кварц", "бел", "мраморн", "античн", "quartz", "marble")
			.foundation(Blocks.SMOOTH_QUARTZ)
			.wall(Blocks.QUARTZ_BLOCK)
			.accent(Blocks.QUARTZ_BRICKS)
			.pillar(Blocks.QUARTZ_PILLAR)
			.floor(Blocks.SMOOTH_QUARTZ)
			.wallStairs(Blocks.QUARTZ_STAIRS)
			.wallSlab(Blocks.QUARTZ_SLAB)
			.lowWall(Blocks.STONE_BRICK_WALL)
			.roof(Blocks.QUARTZ_BRICKS)
			.roofStairs(Blocks.SMOOTH_QUARTZ_STAIRS)
			.roofSlab(Blocks.SMOOTH_QUARTZ_SLAB)
			.fence(Blocks.BIRCH_FENCE)
			.fenceGate(Blocks.BIRCH_FENCE_GATE)
			.door(Blocks.BIRCH_DOOR)
			.trapdoor(Blocks.BIRCH_TRAPDOOR)
			.glass(Blocks.WHITE_STAINED_GLASS_PANE)
			.detail(Blocks.CHISELED_QUARTZ_BLOCK)
			.carpet(Blocks.LIGHT_BLUE_CARPET)
			.path(Blocks.SMOOTH_QUARTZ)
			.build());

	public static final Palette BRICK = register(Palette.builder("brick", "кирпичный", "кирпич", "красн", "викториан", "brick")
			.foundation(Blocks.STONE_BRICKS)
			.wall(Blocks.BRICKS)
			.accent(Blocks.POLISHED_ANDESITE)
			.pillar(Blocks.BRICKS)
			.floor(Blocks.POLISHED_ANDESITE)
			.wallStairs(Blocks.BRICK_STAIRS)
			.wallSlab(Blocks.BRICK_SLAB)
			.lowWall(Blocks.BRICK_WALL)
			.roof(Blocks.DEEPSLATE_TILES)
			.roofStairs(Blocks.DEEPSLATE_TILE_STAIRS)
			.roofSlab(Blocks.DEEPSLATE_TILE_SLAB)
			.fence(Blocks.SPRUCE_FENCE)
			.fenceGate(Blocks.SPRUCE_FENCE_GATE)
			.door(Blocks.SPRUCE_DOOR)
			.trapdoor(Blocks.SPRUCE_TRAPDOOR)
			.detail(Blocks.CHISELED_STONE_BRICKS)
			.carpet(Blocks.BROWN_CARPET)
			.beam(Blocks.SPRUCE_LOG)
			.build());

	public static final Palette PRISMARINE = register(Palette.builder("prismarine", "призмариновый", "призмарин", "морск", "океанск", "водян", "prismarine", "ocean")
			.foundation(Blocks.PRISMARINE)
			.wall(Blocks.PRISMARINE_BRICKS)
			.accent(Blocks.DARK_PRISMARINE)
			.pillar(Blocks.PRISMARINE)
			.floor(Blocks.DARK_PRISMARINE)
			.wallStairs(Blocks.PRISMARINE_BRICK_STAIRS)
			.wallSlab(Blocks.PRISMARINE_BRICK_SLAB)
			.lowWall(Blocks.PRISMARINE_WALL)
			.roof(Blocks.DARK_PRISMARINE)
			.roofStairs(Blocks.DARK_PRISMARINE_STAIRS)
			.roofSlab(Blocks.DARK_PRISMARINE_SLAB)
			.fence(Blocks.WARPED_FENCE)
			.fenceGate(Blocks.WARPED_FENCE_GATE)
			.door(Blocks.WARPED_DOOR)
			.trapdoor(Blocks.WARPED_TRAPDOOR)
			.glass(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE)
			.light(Blocks.SEA_LANTERN)
			.detail(Blocks.SEA_LANTERN)
			.carpet(Blocks.CYAN_CARPET)
			.path(Blocks.PRISMARINE)
			.build());

	public static final Palette NETHER = register(Palette.builder("nether", "адский", "адск", "незер", "демонич", "nether")
			.foundation(Blocks.NETHER_BRICKS)
			.wall(Blocks.NETHER_BRICKS)
			.accent(Blocks.RED_NETHER_BRICKS)
			.pillar(Blocks.CHISELED_NETHER_BRICKS)
			.floor(Blocks.RED_NETHER_BRICKS)
			.wallStairs(Blocks.NETHER_BRICK_STAIRS)
			.wallSlab(Blocks.NETHER_BRICK_SLAB)
			.lowWall(Blocks.NETHER_BRICK_WALL)
			.roof(Blocks.RED_NETHER_BRICKS)
			.roofStairs(Blocks.RED_NETHER_BRICK_STAIRS)
			.roofSlab(Blocks.RED_NETHER_BRICK_SLAB)
			.fence(Blocks.NETHER_BRICK_FENCE)
			.fenceGate(Blocks.CRIMSON_FENCE_GATE)
			.door(Blocks.CRIMSON_DOOR)
			.trapdoor(Blocks.CRIMSON_TRAPDOOR)
			.glass(Blocks.RED_STAINED_GLASS_PANE)
			.light(Blocks.SHROOMLIGHT)
			.detail(Blocks.CHISELED_NETHER_BRICKS)
			.carpet(Blocks.RED_CARPET)
			.path(Blocks.NETHER_BRICKS)
			.build());

	public static final Palette SNOW = register(Palette.builder("snow", "снежный", "снеж", "снег", "зимн", "ледян", "льд", "лед", "snow", "ice")
			.foundation(Blocks.PACKED_ICE)
			.wall(Blocks.SNOW_BLOCK)
			.accent(Blocks.PACKED_ICE)
			.pillar(Blocks.SPRUCE_LOG)
			.floor(Blocks.SPRUCE_PLANKS)
			.wallStairs(Blocks.SPRUCE_STAIRS)
			.wallSlab(Blocks.SPRUCE_SLAB)
			.lowWall(Blocks.COBBLESTONE_WALL)
			.roof(Blocks.SPRUCE_PLANKS)
			.roofStairs(Blocks.SPRUCE_STAIRS)
			.roofSlab(Blocks.SPRUCE_SLAB)
			.fence(Blocks.SPRUCE_FENCE)
			.fenceGate(Blocks.SPRUCE_FENCE_GATE)
			.door(Blocks.SPRUCE_DOOR)
			.trapdoor(Blocks.SPRUCE_TRAPDOOR)
			.glass(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE)
			.detail(Blocks.BLUE_ICE)
			.carpet(Blocks.WHITE_CARPET)
			.path(Blocks.SNOW_BLOCK)
			.build());

	public static final Palette COPPER = register(Palette.builder("copper", "медный", "медн", "мед", "стимпанк", "steampunk", "copper")
			.foundation(Blocks.POLISHED_ANDESITE)
			.wall(Blocks.CUT_COPPER)
			.accent(Blocks.COPPER_BLOCK)
			.pillar(Blocks.CHISELED_COPPER)
			.floor(Blocks.POLISHED_ANDESITE)
			.wallStairs(Blocks.CUT_COPPER_STAIRS)
			.wallSlab(Blocks.CUT_COPPER_SLAB)
			.lowWall(Blocks.COBBLESTONE_WALL)
			.roof(Blocks.OXIDIZED_CUT_COPPER)
			.roofStairs(Blocks.OXIDIZED_CUT_COPPER_STAIRS)
			.roofSlab(Blocks.OXIDIZED_CUT_COPPER_SLAB)
			.fence(Blocks.DARK_OAK_FENCE)
			.fenceGate(Blocks.DARK_OAK_FENCE_GATE)
			.door(Blocks.COPPER_DOOR)
			.trapdoor(Blocks.COPPER_TRAPDOOR)
			.light(Blocks.COPPER_BULB)
			.detail(Blocks.COPPER_GRATE)
			.carpet(Blocks.BROWN_CARPET)
			.path(Blocks.POLISHED_ANDESITE)
			.beam(Blocks.DARK_OAK_LOG)
			.build());

	private Palettes() {
	}

	private static Palette register(Palette palette) {
		BY_ID.put(palette.id(), palette);
		return palette;
	}

	public static Collection<Palette> all() {
		return BY_ID.values();
	}

	public static Palette byId(String id) {
		return BY_ID.get(id);
	}

	/**
	 * Finds the palette a word refers to. Matching is prefix based on purpose: Russian adjectives change
	 * their ending depending on the noun ("каменный дом", "каменная башня"), so the aliases are stems.
	 */
	public static Palette match(String word) {
		for (Palette palette : BY_ID.values()) {
			if (palette.id().equals(word)) {
				return palette;
			}

			for (String alias : palette.aliases()) {
				if (!alias.contains(" ") && word.startsWith(alias)) {
					return palette;
				}
			}
		}

		return null;
	}

	/**
	 * Matches palettes whose name takes more than one word, such as "каменный кирпич". Checked before
	 * single word matching so that "каменный кирпич" does not come out as plain stone.
	 */
	public static Palette matchPhrase(List<String> words) {
		for (Palette palette : BY_ID.values()) {
			for (String alias : palette.aliases()) {
				if (!alias.contains(" ")) {
					continue;
				}

				if (containsAllStems(words, alias.split(" "))) {
					return palette;
				}
			}
		}

		return null;
	}

	private static boolean containsAllStems(List<String> words, String[] stems) {
		for (String stem : stems) {
			boolean found = false;

			for (String word : words) {
				if (word.startsWith(stem)) {
					found = true;
					break;
				}
			}

			if (!found) {
				return false;
			}
		}

		return true;
	}
}
