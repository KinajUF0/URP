package ru.kinaj.urpbuilds.gen;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.block.enums.SlabType;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;

import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.query.BuildQuery;
import ru.kinaj.urpbuilds.world.BuildCanvas;

/**
 * Everything a generator needs: the canvas to draw on, the palette to draw with, the dimensions that were
 * negotiated for this build, and a pile of shape helpers so that generators read like a description of the
 * building instead of a pile of nested loops.
 *
 * <p>Local space: {@code x} grows to the right of the entrance, {@code z} grows away from the viewer,
 * {@code y == 0} is the ground floor surface. The entrance side is {@code z == 0} and faces
 * {@link Direction#NORTH} in local space.
 */
public final class BuildContext {
	/** Local direction the front of a build faces. */
	public static final Direction FRONT = Direction.NORTH;

	private final BuildCanvas canvas;
	private final BuildQuery query;
	private final Palette palette;
	private final Random random;
	private final int width;
	private final int depth;
	private final int height;

	public BuildContext(BuildCanvas canvas, BuildQuery query, Random random, Dimensions dimensions) {
		this.canvas = canvas;
		this.query = query;
		this.palette = query.palette();
		this.random = random;
		this.width = dimensions.width();
		this.depth = dimensions.depth();
		this.height = dimensions.height();
	}

	public BuildCanvas canvas() {
		return canvas;
	}

	public BuildQuery query() {
		return query;
	}

	public Palette palette() {
		return palette;
	}

	public Random random() {
		return random;
	}

	public int width() {
		return width;
	}

	public int depth() {
		return depth;
	}

	public int height() {
		return height;
	}

	/** Half the width, so the footprint spans {@code -half() .. +half()} on the x axis. */
	public int half() {
		return (width - 1) / 2;
	}

	public boolean chance(float probability) {
		return random.nextFloat() < probability;
	}

	// ---------------------------------------------------------------- primitives

	public void set(int x, int y, int z, Block block) {
		canvas.set(x, y, z, block);
	}

	public void set(int x, int y, int z, BlockState state) {
		canvas.set(x, y, z, state);
	}

	public void air(int x, int y, int z) {
		canvas.set(x, y, z, Blocks.AIR);
	}

	public BlockState peek(int x, int y, int z) {
		return canvas.peek(x, y, z);
	}

	public void fill(int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
		fill(x1, y1, z1, x2, y2, z2, block.getDefaultState());
	}

	public void fill(int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
		for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
			for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
				for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
					canvas.set(x, y, z, state);
				}
			}
		}
	}

	public void clear(int x1, int y1, int z1, int x2, int y2, int z2) {
		fill(x1, y1, z1, x2, y2, z2, Blocks.AIR);
	}

	/** Flat slab of blocks at one height. */
	public void plate(int x1, int z1, int x2, int z2, int y, Block block) {
		fill(x1, y, z1, x2, y, z2, block);
	}

	/** Outline of a rectangle at one height. */
	public void ring(int x1, int z1, int x2, int z2, int y, Block block) {
		for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
			canvas.set(x, y, z1, block);
			canvas.set(x, y, z2, block);
		}

		for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
			canvas.set(x1, y, z, block);
			canvas.set(x2, y, z, block);
		}
	}

	/** Four vertical walls of a room, leaving floor and ceiling alone. */
	public void walls(int x1, int z1, int x2, int z2, int y1, int y2, Block block) {
		for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
			ring(x1, z1, x2, z2, y, block);
		}
	}

	public void column(int x, int z, int y1, int y2, Block block) {
		fill(x, y1, z, x, y2, z, block);
	}

	// ---------------------------------------------------------------- oriented blocks

	public void stairs(int x, int y, int z, Block block, Direction facing, boolean upsideDown) {
		BlockState state = block.getDefaultState()
				.with(StairsBlock.FACING, facing)
				.with(StairsBlock.HALF, upsideDown ? BlockHalf.TOP : BlockHalf.BOTTOM);
		canvas.set(x, y, z, state);
	}

	public void slab(int x, int y, int z, Block block, boolean top) {
		canvas.set(x, y, z, block.getDefaultState().with(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM));
	}

	public void doubleSlab(int x, int y, int z, Block block) {
		canvas.set(x, y, z, block.getDefaultState().with(SlabBlock.TYPE, SlabType.DOUBLE));
	}

	/** Places a log or pillar block along an axis; other blocks are placed as they are. */
	public void pillar(int x, int y, int z, Block block, Direction.Axis axis) {
		BlockState state = block.getDefaultState();

		if (state.contains(PillarBlock.AXIS)) {
			state = state.with(PillarBlock.AXIS, axis);
		}

		canvas.set(x, y, z, state);
	}

	public void pillarColumn(int x, int z, int y1, int y2, Block block) {
		for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
			pillar(x, y, z, block, Direction.Axis.Y);
		}
	}

	/** Two block tall door with the given outward facing. */
	public void door(int x, int y, int z, Block block, Direction facing, boolean hingeRight) {
		BlockState base = block.getDefaultState()
				.with(DoorBlock.FACING, facing)
				.with(DoorBlock.HINGE, hingeRight ? DoorHinge.RIGHT : DoorHinge.LEFT);
		canvas.set(x, y, z, base.with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
		canvas.set(x, y + 1, z, base.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
	}

	public void trapdoor(int x, int y, int z, Block block, Direction facing, boolean top, boolean open) {
		canvas.set(x, y, z, block.getDefaultState()
				.with(TrapdoorBlock.FACING, facing)
				.with(TrapdoorBlock.HALF, top ? BlockHalf.TOP : BlockHalf.BOTTOM)
				.with(TrapdoorBlock.OPEN, open));
	}

	public void pane(int x, int y, int z) {
		canvas.set(x, y, z, palette.glass());
	}

	public void window(int x, int y1, int z, int y2) {
		for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
			pane(x, y, z);
		}
	}

	/** Light source sitting on the floor or on top of a block. */
	public void light(int x, int y, int z) {
		canvas.set(x, y, z, palette.light().getDefaultState());
	}

	/** Light source hanging from the ceiling above. */
	public void hangingLight(int x, int y, int z) {
		BlockState state = palette.light().getDefaultState();

		if (state.contains(LanternBlock.HANGING)) {
			state = state.with(LanternBlock.HANGING, true);
		}

		canvas.set(x, y, z, state);
	}

	public void wallTorch(int x, int y, int z, Direction facing) {
		BlockState state = Blocks.WALL_TORCH.getDefaultState().with(Properties.HORIZONTAL_FACING, facing);
		canvas.set(x, y, z, state);
	}

	/** Places furniture and other blocks that only care about which way they face. */
	public void facing(int x, int y, int z, Block block, Direction direction) {
		BlockState state = block.getDefaultState();

		if (state.contains(Properties.HORIZONTAL_FACING)) {
			state = state.with(Properties.HORIZONTAL_FACING, direction);
		} else if (state.contains(Properties.FACING)) {
			state = state.with(Properties.FACING, direction);
		}

		canvas.set(x, y, z, state);
	}

	public void carpet(int x, int y, int z) {
		canvas.set(x, y, z, palette.carpet());
	}

	/** Two block bed with its head towards {@code facing}. */
	public void bed(int x, int y, int z, Block block, Direction facing) {
		BlockState base = block.getDefaultState().with(Properties.HORIZONTAL_FACING, facing);
		canvas.set(x, y, z, base.with(BedBlock.PART, BedPart.FOOT));
		canvas.set(x + facing.getOffsetX(), y, z + facing.getOffsetZ(), base.with(BedBlock.PART, BedPart.HEAD));
	}

	/** Ladder attached to a wall, {@code facing} pointing away from that wall. */
	public void ladder(int x, int y1, int z, int y2, Direction facing) {
		for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
			canvas.set(x, y, z, Blocks.LADDER.getDefaultState().with(Properties.HORIZONTAL_FACING, facing));
		}
	}

	// ---------------------------------------------------------------- terrain

	/**
	 * Fills the gap between the underside of the build and the terrain, and levels the ground the build
	 * stands on so it does not float over a slope.
	 */
	public void foundation(int x1, int z1, int x2, int z2) {
		foundation(x1, z1, x2, z2, palette.foundation());
	}

	public void foundation(int x1, int z1, int x2, int z2, Block block) {
		for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
			for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
				int terrain = canvas.terrainY(x, z);

				for (int y = -1; y >= terrain - 1 && y >= -28; y--) {
					canvas.set(x, y, z, block);
				}
			}
		}
	}

	/** Clears space for the build, including any hillside or trees it runs into. */
	public void clearSpace(int x1, int z1, int x2, int z2, int y1, int y2) {
		clear(x1, y1, z1, x2, y2, z2);
	}

	public int terrainY(int x, int z) {
		return canvas.terrainY(x, z);
	}

	public int surfaceY(int x, int z) {
		return canvas.surfaceY(x, z);
	}

	// ---------------------------------------------------------------- round shapes

	public void disc(double cx, double cz, double radius, int y, Block block) {
		cylinder(cx, cz, radius, y, y, block, false);
	}

	public void circle(double cx, double cz, double radius, int y, Block block) {
		cylinder(cx, cz, radius, y, y, block, true);
	}

	/**
	 * Vertical cylinder. When {@code hollow} only the wall ring is drawn, which is what towers want.
	 */
	public void cylinder(double cx, double cz, double radius, int y1, int y2, Block block, boolean hollow) {
		int from = (int) Math.floor(-radius - 1);
		int to = (int) Math.ceil(radius + 1);

		for (int dx = from; dx <= to; dx++) {
			for (int dz = from; dz <= to; dz++) {
				int x = (int) Math.floor(cx) + dx;
				int z = (int) Math.floor(cz) + dz;
				double distance = Math.sqrt(Math.pow(x - cx, 2) + Math.pow(z - cz, 2));

				if (distance > radius + 0.4) {
					continue;
				}

				if (hollow && distance < radius - 0.6) {
					continue;
				}

				fill(x, y1, z, x, y2, z, block);
			}
		}
	}

	/** Cone shaped roof for round towers, drawn from a base ring upwards. */
	public void cone(double cx, double cz, double radius, int baseY, Block block) {
		double current = radius;
		int y = baseY;

		while (current > 0.6) {
			circle(cx, cz, current, y, block);
			current -= 0.8;
			y++;
		}

		fill((int) Math.floor(cx), y, (int) Math.floor(cz), (int) Math.floor(cx), y, (int) Math.floor(cz), block);
	}

	/** Upper half of a sphere, used for domes. */
	public void dome(double cx, double cz, double radius, int baseY, Block block) {
		for (int dy = 0; dy <= (int) Math.ceil(radius); dy++) {
			double ringRadius = Math.sqrt(Math.max(0.0, radius * radius - dy * dy));

			if (ringRadius < 0.5) {
				fill((int) Math.floor(cx), baseY + dy, (int) Math.floor(cz), (int) Math.floor(cx), baseY + dy, (int) Math.floor(cz), block);
				break;
			}

			circle(cx, cz, ringRadius, baseY + dy, block);
		}
	}

	// ---------------------------------------------------------------- roofs

	/**
	 * Gable roof with the ridge running front to back, so the slopes drop off to the left and right.
	 *
	 * @param overhang how far the eaves stick out past the walls
	 * @return the y of the ridge
	 */
	public int gableRoof(int x1, int z1, int x2, int z2, int baseY, int overhang) {
		return gableRoof(x1, z1, x2, z2, baseY, overhang, Integer.MAX_VALUE);
	}

	/**
	 * @param maxRise caps how tall the roof may get; wide buildings get a flat ridge instead of a spire
	 */
	public int gableRoof(int x1, int z1, int x2, int z2, int baseY, int overhang, int maxRise) {
		int left = Math.min(x1, x2) - overhang;
		int right = Math.max(x1, x2) + overhang;
		int front = Math.min(z1, z2) - overhang;
		int back = Math.max(z1, z2) + overhang;
		int y = baseY;
		int rise = 0;

		while (left < right && rise < maxRise) {
			for (int z = front; z <= back; z++) {
				stairs(left, y, z, palette.roofStairs(), Direction.EAST, false);
				stairs(right, y, z, palette.roofStairs(), Direction.WEST, false);
			}

			left++;
			right--;
			y++;
			rise++;
		}

		fill(Math.min(left, right), y, front, Math.max(left, right), y, back, palette.roof());
		return y;
	}

	/**
	 * Hipped roof: all four sides slope inwards. Used for larger buildings where a plain gable would look
	 * like a shed.
	 *
	 * @return the y of the ridge
	 */
	public int hipRoof(int x1, int z1, int x2, int z2, int baseY, int overhang) {
		return hipRoof(x1, z1, x2, z2, baseY, overhang, Integer.MAX_VALUE);
	}

	public int hipRoof(int x1, int z1, int x2, int z2, int baseY, int overhang, int maxRise) {
		int left = Math.min(x1, x2) - overhang;
		int right = Math.max(x1, x2) + overhang;
		int front = Math.min(z1, z2) - overhang;
		int back = Math.max(z1, z2) + overhang;
		int y = baseY;
		int rise = 0;

		while (left < right && front < back && rise < maxRise) {
			for (int x = left; x <= right; x++) {
				stairs(x, y, front, palette.roofStairs(), Direction.SOUTH, false);
				stairs(x, y, back, palette.roofStairs(), Direction.NORTH, false);
			}

			for (int z = front; z <= back; z++) {
				stairs(left, y, z, palette.roofStairs(), Direction.EAST, false);
				stairs(right, y, z, palette.roofStairs(), Direction.WEST, false);
			}

			left++;
			right--;
			front++;
			back--;
			y++;
			rise++;
		}

		fill(Math.min(left, right), y, Math.min(front, back), Math.max(left, right), y, Math.max(front, back), palette.roof());
		return y;
	}

	/**
	 * Fills the triangular wall that a gable roof leaves open at the end of a building.
	 *
	 * @param maxRise must match the value the roof was drawn with, otherwise the wall overshoots the roof
	 */
	public void gableEnd(int x1, int x2, int z, int baseY, int maxRise, Block block) {
		int left = Math.min(x1, x2);
		int right = Math.max(x1, x2);
		int y = baseY;
		int rise = 0;

		while (left + 1 <= right - 1 && rise < maxRise) {
			fill(left + 1, y, z, right - 1, y, z, block);
			left++;
			right--;
			y++;
			rise++;
		}
	}

	/** Flat roof with a walkable surface and a low parapet around the edge. */
	public void flatRoof(int x1, int z1, int x2, int z2, int y) {
		plate(x1, z1, x2, z2, y, palette.roof());
		ring(x1, z1, x2, z2, y + 1, palette.wallSlab());
	}

	/** Battlements: alternating merlons and gaps around a rectangle. */
	public void crenellation(int x1, int z1, int x2, int z2, int y) {
		int minX = Math.min(x1, x2);
		int maxX = Math.max(x1, x2);
		int minZ = Math.min(z1, z2);
		int maxZ = Math.max(z1, z2);

		for (int x = minX; x <= maxX; x++) {
			boolean merlon = (x - minX) % 2 == 0;
			set(x, y, minZ, merlon ? palette.wall() : palette.lowWall());
			set(x, y, maxZ, merlon ? palette.wall() : palette.lowWall());
		}

		for (int z = minZ; z <= maxZ; z++) {
			boolean merlon = (z - minZ) % 2 == 0;
			set(minX, y, z, merlon ? palette.wall() : palette.lowWall());
			set(maxX, y, z, merlon ? palette.wall() : palette.lowWall());
		}
	}

	/** Battlements around a circle. */
	public void crenellationCircle(double cx, double cz, double radius, int y) {
		int steps = Math.max(12, (int) Math.round(radius * 8));

		for (int i = 0; i < steps; i++) {
			double angle = Math.PI * 2 * i / steps;
			int x = (int) Math.round(cx + Math.cos(angle) * radius);
			int z = (int) Math.round(cz + Math.sin(angle) * radius);
			set(x, y, z, i % 2 == 0 ? palette.wall() : palette.lowWall());
		}
	}

	/** Straight run of stairs climbing in +z, used for entrances and interiors. */
	public void stairRun(int x, int y, int z, int steps, Block block) {
		for (int i = 0; i < steps; i++) {
			stairs(x, y + i, z + i, block, Direction.SOUTH, false);
		}
	}
}
