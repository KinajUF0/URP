package com.kinaj.urpbuilds.build;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * A set of blocks used to skin a structure: walls, accents, floor, roof and so on.
 * Every {@link Material} produces one of these so the same generator code can be reused
 * for a stone castle, a wooden house or a sandstone pyramid.
 */
public record Palette(
		Block wall,
		Block wallAccent,
		Block floor,
		Block roofBlock,
		Block roofStairs,
		Block roofSlab,
		Block door,
		Block fence,
		Block fenceGate,
		Block glass,
		Block light
) {

	public static Palette forMaterial(Material material) {
		return switch (material) {
			case STONE -> new Palette(
					Blocks.STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS, Blocks.STONE_BRICKS,
					Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_SLAB,
					Blocks.DARK_OAK_DOOR, Blocks.COBBLESTONE_WALL, Blocks.DARK_OAK_FENCE_GATE,
					Blocks.GLASS_PANE, Blocks.LANTERN);
			case WOOD -> new Palette(
					Blocks.OAK_PLANKS, Blocks.OAK_LOG, Blocks.SPRUCE_PLANKS,
					Blocks.OAK_PLANKS, Blocks.OAK_STAIRS, Blocks.OAK_SLAB,
					Blocks.OAK_DOOR, Blocks.OAK_FENCE, Blocks.OAK_FENCE_GATE,
					Blocks.GLASS_PANE, Blocks.LANTERN);
			case BRICK -> new Palette(
					Blocks.BRICKS, Blocks.CHISELED_STONE_BRICKS, Blocks.BRICKS,
					Blocks.DARK_OAK_PLANKS, Blocks.BRICK_STAIRS, Blocks.BRICK_SLAB,
					Blocks.SPRUCE_DOOR, Blocks.BRICK_WALL, Blocks.SPRUCE_FENCE_GATE,
					Blocks.GLASS_PANE, Blocks.LANTERN);
			case SANDSTONE -> new Palette(
					Blocks.SANDSTONE, Blocks.CHISELED_SANDSTONE, Blocks.CUT_SANDSTONE,
					Blocks.SMOOTH_SANDSTONE, Blocks.SANDSTONE_STAIRS, Blocks.SANDSTONE_SLAB,
					Blocks.ACACIA_DOOR, Blocks.SANDSTONE_WALL, Blocks.ACACIA_FENCE_GATE,
					Blocks.GLASS_PANE, Blocks.LANTERN);
			case NETHER -> new Palette(
					Blocks.NETHER_BRICKS, Blocks.RED_NETHER_BRICKS, Blocks.NETHER_BRICKS,
					Blocks.NETHER_BRICKS, Blocks.NETHER_BRICK_STAIRS, Blocks.NETHER_BRICK_SLAB,
					Blocks.CRIMSON_DOOR, Blocks.NETHER_BRICK_FENCE, Blocks.CRIMSON_FENCE_GATE,
					Blocks.GLASS_PANE, Blocks.SOUL_LANTERN);
			case ICE -> new Palette(
					Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.SNOW_BLOCK,
					Blocks.PACKED_ICE, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB,
					Blocks.SPRUCE_DOOR, Blocks.SPRUCE_FENCE, Blocks.SPRUCE_FENCE_GATE,
					Blocks.BLUE_ICE, Blocks.LANTERN);
		};
	}
}
