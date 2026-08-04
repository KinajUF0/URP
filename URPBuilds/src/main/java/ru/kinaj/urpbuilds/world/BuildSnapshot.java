package ru.kinaj.urpbuilds.world;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.objects.ObjectIterator;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** The states a build replaced, kept so the build can be rolled back. */
public final class BuildSnapshot {
	private static final int PLACE_FLAGS = Block.NOTIFY_LISTENERS | Block.FORCE_STATE;

	private final RegistryKey<World> dimension;
	private final BlockPos origin;
	private final String description;
	private final Long2ObjectMap<BlockState> replaced;

	BuildSnapshot(RegistryKey<World> dimension, BlockPos origin, String description, Long2ObjectMap<BlockState> replaced) {
		this.dimension = dimension;
		this.origin = origin;
		this.description = description;
		this.replaced = replaced;
	}

	public RegistryKey<World> dimension() {
		return dimension;
	}

	public BlockPos origin() {
		return origin;
	}

	public String description() {
		return description;
	}

	public int blockCount() {
		return replaced.size();
	}

	/** Puts the old blocks back. Returns the number of positions restored. */
	public int restore(ServerWorld world) {
		int restored = 0;
		ObjectIterator<Long2ObjectMap.Entry<BlockState>> iterator = Long2ObjectMaps.fastIterator(replaced);

		while (iterator.hasNext()) {
			Long2ObjectMap.Entry<BlockState> entry = iterator.next();
			world.setBlockState(BlockPos.fromLong(entry.getLongKey()), entry.getValue(), PLACE_FLAGS);
			restored++;
		}

		iterator = Long2ObjectMaps.fastIterator(replaced);

		while (iterator.hasNext()) {
			Long2ObjectMap.Entry<BlockState> entry = iterator.next();
			BlockState state = entry.getValue();

			if (!BuildCanvas.connects(state)) {
				continue;
			}

			BlockPos pos = BlockPos.fromLong(entry.getLongKey());
			BlockState connected = Block.postProcessState(state, world, pos);

			if (connected != state) {
				world.setBlockState(pos, connected, PLACE_FLAGS);
			}
		}

		return restored;
	}
}
