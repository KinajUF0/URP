package ru.kinaj.urpbuilds.build;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BuildPlan {
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    public void set(BlockPos pos, BlockState state) {
        blocks.put(pos.immutable(), state);
    }

    public void fill(BlockPos from, BlockPos to, BlockState state) {
        int minX = Math.min(from.getX(), to.getX());
        int minY = Math.min(from.getY(), to.getY());
        int minZ = Math.min(from.getZ(), to.getZ());
        int maxX = Math.max(from.getX(), to.getX());
        int maxY = Math.max(from.getY(), to.getY());
        int maxZ = Math.max(from.getZ(), to.getZ());

        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    set(new BlockPos(x, y, z), state);
                }
            }
        }
    }

    public List<Placement> placements() {
        List<Placement> result = new ArrayList<>(blocks.size());
        blocks.forEach((pos, state) -> result.add(new Placement(pos, state)));
        return result;
    }

    public int size() {
        return blocks.size();
    }

    public record Placement(BlockPos pos, BlockState state) {
    }
}
