package ru.kinaj.urpbuilds.palette;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;

/**
 * A named set of blocks addressed by role. Generators ask for roles ({@code wall()}, {@code roofStairs()}, ...)
 * instead of naming blocks directly, which is what lets a single generator build the same structure out of
 * dark oak, sandstone, deepslate and so on.
 */
public final class Palette {
	private final String id;
	private final String displayName;
	private final List<String> aliases;

	private final Block foundation;
	private final Block wall;
	private final Block accent;
	private final Block pillar;
	private final Block floor;
	private final Block wallStairs;
	private final Block wallSlab;
	private final Block lowWall;
	private final Block roof;
	private final Block roofStairs;
	private final Block roofSlab;
	private final Block fence;
	private final Block fenceGate;
	private final Block glass;
	private final Block door;
	private final Block trapdoor;
	private final Block light;
	private final Block detail;
	private final Block carpet;
	private final Block path;
	private final Block beam;

	private Palette(Builder builder) {
		this.id = builder.id;
		this.displayName = builder.displayName;
		this.aliases = List.copyOf(builder.aliases);
		this.foundation = builder.foundation;
		this.wall = builder.wall;
		this.accent = builder.accent != null ? builder.accent : builder.wall;
		this.pillar = builder.pillar != null ? builder.pillar : builder.wall;
		this.floor = builder.floor != null ? builder.floor : builder.wall;
		this.wallStairs = builder.wallStairs;
		this.wallSlab = builder.wallSlab;
		this.lowWall = builder.lowWall;
		this.roof = builder.roof != null ? builder.roof : builder.wall;
		this.roofStairs = builder.roofStairs != null ? builder.roofStairs : builder.wallStairs;
		this.roofSlab = builder.roofSlab != null ? builder.roofSlab : builder.wallSlab;
		this.fence = builder.fence;
		this.fenceGate = builder.fenceGate;
		this.glass = builder.glass;
		this.door = builder.door;
		this.trapdoor = builder.trapdoor;
		this.light = builder.light;
		this.detail = builder.detail != null ? builder.detail : this.accent;
		this.carpet = builder.carpet;
		this.path = builder.path;
		this.beam = builder.beam != null ? builder.beam : this.pillar;
	}

	public String id() {
		return id;
	}

	public String displayName() {
		return displayName;
	}

	public List<String> aliases() {
		return aliases;
	}

	/** Rough base course, also used for anything sunk into the terrain. */
	public Block foundation() {
		return foundation;
	}

	public Block wall() {
		return wall;
	}

	/** Secondary wall material used for bands, corners and patterns. */
	public Block accent() {
		return accent;
	}

	/** Axis aware block (log or pillar) for columns and corners. */
	public Block pillar() {
		return pillar;
	}

	public Block floor() {
		return floor;
	}

	public Block wallStairs() {
		return wallStairs;
	}

	public Block wallSlab() {
		return wallSlab;
	}

	/** Waist-high wall block used for railings and parapets. */
	public Block lowWall() {
		return lowWall;
	}

	public Block roof() {
		return roof;
	}

	public Block roofStairs() {
		return roofStairs;
	}

	public Block roofSlab() {
		return roofSlab;
	}

	public Block fence() {
		return fence;
	}

	public Block fenceGate() {
		return fenceGate;
	}

	/** Pane block used for windows. */
	public Block glass() {
		return glass;
	}

	public Block door() {
		return door;
	}

	public Block trapdoor() {
		return trapdoor;
	}

	public Block light() {
		return light;
	}

	/** Decorative block for keystones, friezes and centre pieces. */
	public Block detail() {
		return detail;
	}

	public Block carpet() {
		return carpet;
	}

	/** Ground cover for paths and courtyards. */
	public Block path() {
		return path;
	}

	/** Horizontal structural member for ceilings and frames. */
	public Block beam() {
		return beam;
	}

	public static Builder builder(String id, String displayName, String... aliases) {
		return new Builder(id, displayName, aliases);
	}

	public static final class Builder {
		private final String id;
		private final String displayName;
		private final List<String> aliases;

		private Block foundation = Blocks.COBBLESTONE;
		private Block wall = Blocks.OAK_PLANKS;
		private Block accent;
		private Block pillar;
		private Block floor;
		private Block wallStairs = Blocks.OAK_STAIRS;
		private Block wallSlab = Blocks.OAK_SLAB;
		private Block lowWall = Blocks.COBBLESTONE_WALL;
		private Block roof;
		private Block roofStairs;
		private Block roofSlab;
		private Block fence = Blocks.OAK_FENCE;
		private Block fenceGate = Blocks.OAK_FENCE_GATE;
		private Block glass = Blocks.GLASS_PANE;
		private Block door = Blocks.OAK_DOOR;
		private Block trapdoor = Blocks.OAK_TRAPDOOR;
		private Block light = Blocks.LANTERN;
		private Block detail;
		private Block carpet = Blocks.LIGHT_GRAY_CARPET;
		private Block path = Blocks.DIRT_PATH;
		private Block beam;

		private Builder(String id, String displayName, String... aliases) {
			this.id = id;
			this.displayName = displayName;
			this.aliases = List.of(aliases);
		}

		public Builder foundation(Block block) {
			this.foundation = block;
			return this;
		}

		public Builder wall(Block block) {
			this.wall = block;
			return this;
		}

		public Builder accent(Block block) {
			this.accent = block;
			return this;
		}

		public Builder pillar(Block block) {
			this.pillar = block;
			return this;
		}

		public Builder floor(Block block) {
			this.floor = block;
			return this;
		}

		public Builder wallStairs(Block block) {
			this.wallStairs = block;
			return this;
		}

		public Builder wallSlab(Block block) {
			this.wallSlab = block;
			return this;
		}

		public Builder lowWall(Block block) {
			this.lowWall = block;
			return this;
		}

		public Builder roof(Block block) {
			this.roof = block;
			return this;
		}

		public Builder roofStairs(Block block) {
			this.roofStairs = block;
			return this;
		}

		public Builder roofSlab(Block block) {
			this.roofSlab = block;
			return this;
		}

		public Builder fence(Block block) {
			this.fence = block;
			return this;
		}

		public Builder fenceGate(Block block) {
			this.fenceGate = block;
			return this;
		}

		public Builder glass(Block block) {
			this.glass = block;
			return this;
		}

		public Builder door(Block block) {
			this.door = block;
			return this;
		}

		public Builder trapdoor(Block block) {
			this.trapdoor = block;
			return this;
		}

		public Builder light(Block block) {
			this.light = block;
			return this;
		}

		public Builder detail(Block block) {
			this.detail = block;
			return this;
		}

		public Builder carpet(Block block) {
			this.carpet = block;
			return this;
		}

		public Builder path(Block block) {
			this.path = block;
			return this;
		}

		public Builder beam(Block block) {
			this.beam = block;
			return this;
		}

		public Palette build() {
			return new Palette(this);
		}
	}
}
