package ru.kinaj.urpbuilds.world;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.fluid.FluidState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.WorldChunk;

/**
 * Collects the blocks of one structure and writes them to the world in a single pass.
 *
 * <p>Generators work in local coordinates so they never have to think about where the player stands or which
 * way they look: {@code x} runs to the right of the entrance, {@code z} runs away from the viewer into the
 * structure, and {@code y} is up with {@code y == 0} being the ground floor surface. The canvas maps those
 * onto the world using an origin and a rotation, and rotates block states to match.
 *
 * <p>Nothing touches the world until {@link #apply(String)} is called, which also captures the replaced
 * states so the build can be undone.
 */
public final class BuildCanvas {
	/** Hard ceiling on a single build, so a mistyped size cannot lock up the server. */
	public static final int MAX_BLOCKS = 400_000;

	private static final int PLACE_FLAGS = Block.NOTIFY_LISTENERS | Block.FORCE_STATE;

	private final ServerWorld world;
	private final BlockPos origin;
	private final BlockRotation rotation;
	private final Long2ObjectLinkedOpenHashMap<BlockState> pending = new Long2ObjectLinkedOpenHashMap<>();
	private final Long2IntMap terrainCache = new Long2IntOpenHashMap();

	private boolean truncated;

	public BuildCanvas(ServerWorld world, BlockPos origin, BlockRotation rotation) {
		this.world = world;
		this.origin = origin;
		this.rotation = rotation;
	}

	public ServerWorld world() {
		return world;
	}

	public BlockPos origin() {
		return origin;
	}

	public BlockRotation rotation() {
		return rotation;
	}

	/** True when the build hit {@link #MAX_BLOCKS} and was cut short. */
	public boolean truncated() {
		return truncated;
	}

	public int blockCount() {
		return pending.size();
	}

	public BlockPos toWorld(int x, int y, int z) {
		int worldX;
		int worldZ;

		switch (rotation) {
			case CLOCKWISE_90 -> {
				worldX = -z;
				worldZ = x;
			}
			case CLOCKWISE_180 -> {
				worldX = -x;
				worldZ = -z;
			}
			case COUNTERCLOCKWISE_90 -> {
				worldX = z;
				worldZ = -x;
			}
			default -> {
				worldX = x;
				worldZ = z;
			}
		}

		return new BlockPos(origin.getX() + worldX, origin.getY() + y, origin.getZ() + worldZ);
	}

	/** Turns a local direction into the world direction it ends up pointing at. */
	public Direction turn(Direction local) {
		return rotation.rotate(local);
	}

	public void set(int x, int y, int z, BlockState state) {
		BlockPos pos = toWorld(x, y, z);

		if (world.isOutOfHeightLimit(pos)) {
			return;
		}

		if (pending.size() >= MAX_BLOCKS && !pending.containsKey(pos.asLong())) {
			truncated = true;
			return;
		}

		pending.put(pos.asLong(), state.rotate(rotation));
	}

	public void set(int x, int y, int z, Block block) {
		set(x, y, z, block.getDefaultState());
	}

	/** The state that will be at this local position once the build is applied. */
	public BlockState peek(int x, int y, int z) {
		BlockPos pos = toWorld(x, y, z);
		BlockState staged = pending.get(pos.asLong());
		return staged != null ? staged : world.getBlockState(pos);
	}

	/** Local y of the first free space above the solid terrain in this column, ignoring water. */
	public int terrainY(int x, int z) {
		return sample(x, z, Heightmap.Type.OCEAN_FLOOR, terrainCache) - origin.getY();
	}

	/**
	 * Reads a heightmap for one column in world space.
	 *
	 * <p>The chunk is fetched explicitly because {@code World#getTopY} answers with the bottom of the world
	 * for chunks that are not currently loaded, which would drop builds into the void. Results are cached
	 * because generators ask about the same columns repeatedly while laying foundations.
	 */
	private int sample(int x, int z, Heightmap.Type type, Long2IntMap cache) {
		BlockPos pos = toWorld(x, 0, z);
		long key = ChunkPos.toLong(pos.getX(), pos.getZ());

		if (cache.containsKey(key)) {
			return cache.get(key);
		}

		WorldChunk chunk = world.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
		// sampleHeightmap answers with the highest matching block; callers want the free space above it.
		int height = chunk.sampleHeightmap(type, pos.getX(), pos.getZ()) + 1;
		cache.put(key, height);
		return height;
	}

	/**
	 * Writes every staged block, returning a snapshot of what was replaced.
	 */
	public BuildSnapshot apply(String description) {
		Long2ObjectMap<BlockState> replaced = new Long2ObjectLinkedOpenHashMap<>(pending.size());

		ObjectIterator<Long2ObjectMap.Entry<BlockState>> iterator = pending.long2ObjectEntrySet().fastIterator();

		while (iterator.hasNext()) {
			Long2ObjectMap.Entry<BlockState> entry = iterator.next();
			BlockPos pos = BlockPos.fromLong(entry.getLongKey());
			BlockState previous = world.getBlockState(pos);
			BlockState next = entry.getValue();

			if (previous == next) {
				continue;
			}

			replaced.put(entry.getLongKey(), previous);
			world.setBlockState(pos, next, PLACE_FLAGS);
		}

		connectPlacedBlocks();
		startFluids();

		return new BuildSnapshot(world.getRegistryKey(), origin, description, replaced);
	}

	/** Second pass so fences, panes, walls and stairs pick up the neighbours placed after them. */
	private void connectPlacedBlocks() {
		ObjectIterator<Long2ObjectMap.Entry<BlockState>> iterator = pending.long2ObjectEntrySet().fastIterator();

		while (iterator.hasNext()) {
			Long2ObjectMap.Entry<BlockState> entry = iterator.next();
			BlockState state = entry.getValue();

			if (!connects(state)) {
				continue;
			}

			BlockPos pos = BlockPos.fromLong(entry.getLongKey());

			if (!world.getBlockState(pos).equals(state)) {
				continue;
			}

			BlockState connected = Block.postProcessState(state, world, pos);

			if (connected != state) {
				world.setBlockState(pos, connected, PLACE_FLAGS);
			}
		}
	}

	private void startFluids() {
		ObjectIterator<Long2ObjectMap.Entry<BlockState>> iterator = pending.long2ObjectEntrySet().fastIterator();

		while (iterator.hasNext()) {
			Long2ObjectMap.Entry<BlockState> entry = iterator.next();
			FluidState fluid = entry.getValue().getFluidState();

			if (fluid.isEmpty()) {
				continue;
			}

			world.scheduleFluidTick(BlockPos.fromLong(entry.getLongKey()), fluid.getFluid(), 4);
		}
	}

	static boolean connects(BlockState state) {
		Block block = state.getBlock();
		return block instanceof FenceBlock
				|| block instanceof FenceGateBlock
				|| block instanceof PaneBlock
				|| block instanceof WallBlock
				|| block instanceof StairsBlock
				|| state.isOf(Blocks.IRON_CHAIN);
	}
}
