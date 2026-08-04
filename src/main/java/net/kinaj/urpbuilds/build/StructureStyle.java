package net.kinaj.urpbuilds.build;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public enum StructureStyle {
	CLASSIC(Blocks.STONE_BRICKS, Blocks.OAK_PLANKS, Blocks.OAK_PLANKS, Blocks.GLASS_PANE, Blocks.OAK_DOOR, Blocks.STONE_BRICK_STAIRS),
	MODERN(Blocks.WHITE_CONCRETE, Blocks.SMOOTH_STONE, Blocks.LIGHT_GRAY_CONCRETE, Blocks.GLASS, Blocks.IRON_DOOR, Blocks.SMOOTH_QUARTZ),
	BRICK(Blocks.BRICKS, Blocks.OAK_PLANKS, Blocks.BRICKS, Blocks.GLASS_PANE, Blocks.OAK_DOOR, Blocks.BRICK_STAIRS),
	WOOD(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.OAK_PLANKS, Blocks.GLASS_PANE, Blocks.SPRUCE_DOOR, Blocks.SPRUCE_STAIRS),
	STONE(Blocks.COBBLESTONE, Blocks.STONE, Blocks.STONE_BRICKS, Blocks.GLASS_PANE, Blocks.IRON_DOOR, Blocks.COBBLESTONE_STAIRS),
	INDUSTRIAL(Blocks.IRON_BLOCK, Blocks.GRAY_CONCRETE, Blocks.IRON_BLOCK, Blocks.IRON_BARS, Blocks.IRON_DOOR, Blocks.IRON_BLOCK),
	MEDICAL(Blocks.QUARTZ_BLOCK, Blocks.WHITE_CONCRETE, Blocks.LIGHT_BLUE_CONCRETE, Blocks.GLASS_PANE, Blocks.IRON_DOOR, Blocks.QUARTZ_STAIRS),
	GOVERNMENT(Blocks.STONE_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.CHISELED_STONE_BRICKS, Blocks.GLASS_PANE, Blocks.IRON_DOOR, Blocks.STONE_BRICK_STAIRS),
	POLICE(Blocks.LIGHT_BLUE_CONCRETE, Blocks.WHITE_CONCRETE, Blocks.BLUE_CONCRETE, Blocks.GLASS_PANE, Blocks.IRON_DOOR, Blocks.SMOOTH_STONE),
	CIVIC(Blocks.SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.CHISELED_SANDSTONE, Blocks.GLASS_PANE, Blocks.OAK_DOOR, Blocks.SANDSTONE_STAIRS),
	TRANSPORT(Blocks.GRAY_CONCRETE, Blocks.BLACK_CONCRETE, Blocks.LIGHT_GRAY_CONCRETE, Blocks.GLASS, Blocks.IRON_DOOR, Blocks.SMOOTH_STONE),
	NATURE(Blocks.GRASS_BLOCK, Blocks.DIRT_PATH, Blocks.OAK_PLANKS, Blocks.AIR, Blocks.OAK_FENCE_GATE, Blocks.OAK_LEAVES);

	public final Block wall;
	public final Block floor;
	public final Block accent;
	public final Block window;
	public final Block door;
	public final Block roof;

	StructureStyle(Block wall, Block floor, Block accent, Block window, Block door, Block roof) {
		this.wall = wall;
		this.floor = floor;
		this.accent = accent;
		this.window = window;
		this.door = door;
		this.roof = roof;
	}
}
