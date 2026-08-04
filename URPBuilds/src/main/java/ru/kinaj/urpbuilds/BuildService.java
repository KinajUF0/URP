package ru.kinaj.urpbuilds;

import java.util.Arrays;
import java.util.Random;
import java.util.UUID;

import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import ru.kinaj.urpbuilds.gen.BuildContext;
import ru.kinaj.urpbuilds.gen.Dimensions;
import ru.kinaj.urpbuilds.gen.Generator;
import ru.kinaj.urpbuilds.query.BuildQuery;
import ru.kinaj.urpbuilds.world.BuildCanvas;
import ru.kinaj.urpbuilds.world.BuildSnapshot;
import ru.kinaj.urpbuilds.world.UndoHistory;

/** Places a parsed request into the world: works out where and which way round, then runs the generator. */
public final class BuildService {
	/** How far in front of the builder the near edge of the structure ends up. */
	private static final int FRONT_OFFSET = 3;

	/** Identity used for undo history when a command comes from the console rather than a player. */
	private static final UUID CONSOLE = new UUID(0L, 0L);

	private BuildService() {
	}

	public static Result run(ServerCommandSource source, BuildQuery query, boolean apply) {
		ServerWorld world = source.getWorld();
		Direction facing = facing(source);
		BlockRotation rotation = rotationFor(facing);

		Random random = new Random(query.seed());
		Generator generator = query.kind().createGenerator();
		Dimensions dimensions = generator.dimensions(query, random);

		BlockPos origin = origin(world, source.getPosition(), facing, rotation, dimensions);
		BuildCanvas canvas = new BuildCanvas(world, origin, rotation);
		BuildContext context = new BuildContext(canvas, query, random, dimensions);

		generator.generate(context);

		int blocks = canvas.blockCount();

		if (!apply) {
			return new Result(true, blocks, dimensions, origin, canvas.truncated(), 0);
		}

		BuildSnapshot snapshot = canvas.apply(query.describe());
		UndoHistory.push(builderId(source), snapshot);

		return new Result(true, blocks, dimensions, origin, canvas.truncated(), snapshot.blockCount());
	}

	public static UUID builderId(ServerCommandSource source) {
		ServerPlayerEntity player = source.getPlayer();
		return player != null ? player.getUuid() : CONSOLE;
	}

	private static Direction facing(ServerCommandSource source) {
		ServerPlayerEntity player = source.getPlayer();

		if (player != null) {
			return player.getHorizontalFacing();
		}

		return Direction.fromHorizontalDegrees(source.getRotation().y);
	}

	/**
	 * A structure is drawn facing local north, so it has to be turned until its front looks back at the
	 * builder and its depth runs away from them.
	 */
	private static BlockRotation rotationFor(Direction facing) {
		return switch (facing) {
			case WEST -> BlockRotation.CLOCKWISE_90;
			case NORTH -> BlockRotation.CLOCKWISE_180;
			case EAST -> BlockRotation.COUNTERCLOCKWISE_90;
			default -> BlockRotation.NONE;
		};
	}

	/**
	 * Puts the near edge of the structure a few blocks ahead of the builder and sits it on the ground.
	 * The height is the median of several samples along the front edge, so a single boulder or hole does
	 * not decide where the whole building sits.
	 */
	private static BlockPos origin(ServerWorld world, Vec3d position, Direction facing, BlockRotation rotation, Dimensions dimensions) {
		BlockPos standing = BlockPos.ofFloored(position);
		BlockPos ahead = standing.offset(facing, FRONT_OFFSET);
		BlockPos anchor = new BlockPos(ahead.getX(), standing.getY(), ahead.getZ());

		BuildCanvas probe = new BuildCanvas(world, anchor, rotation);
		int half = (dimensions.width() - 1) / 2;
		int[] samples = new int[]{
				probe.terrainY(0, 0),
				probe.terrainY(-half, 0),
				probe.terrainY(half, 0),
				probe.terrainY(-half / 2, Math.min(2, dimensions.depth() - 1)),
				probe.terrainY(half / 2, Math.min(2, dimensions.depth() - 1))
		};

		Arrays.sort(samples);
		int median = samples[samples.length / 2];
		int y = anchor.getY() + median - 1;
		y = Math.max(world.getBottomY() + 1, Math.min(world.getTopYInclusive() - 8, y));

		return new BlockPos(anchor.getX(), y, anchor.getZ());
	}

	/**
	 * @param blocks       blocks the generator drew
	 * @param changed      blocks that actually differed from the world, 0 for a preview
	 * @param truncated    true when the build hit the block limit
	 */
	public record Result(boolean ok, int blocks, Dimensions dimensions, BlockPos origin, boolean truncated, int changed) {
	}
}
