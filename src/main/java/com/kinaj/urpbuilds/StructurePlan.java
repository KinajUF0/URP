package com.kinaj.urpbuilds;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * План постройки в локальных координатах.
 * Соглашение: постройка проектируется «лицом» на игрока — фасад при z=0,
 * вглубь по +Z, ширина центрирована относительно x=0. Затем план
 * поворачивается под направление взгляда игрока и переносится в мир.
 */
public class StructurePlan {
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    public void set(int x, int y, int z, BlockState state) {
        blocks.put(new BlockPos(x, y, z), state);
    }

    public void set(int x, int y, int z, Block block) {
        set(x, y, z, block.getDefaultState());
    }

    /** Заполняет параллелепипед (границы включительно, в любом порядке). */
    public void fill(int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        int minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
        int minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
        int minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
        for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int x = minX; x <= maxX; x++) {
                    set(x, y, z, state);
                }
            }
        }
    }

    public void fill(int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
        fill(x1, y1, z1, x2, y2, z2, block.getDefaultState());
    }

    /** Четыре вертикальные стены по периметру прямоугольника. */
    public void walls(int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
        fill(x1, y1, z1, x2, y2, z1, block);
        fill(x1, y1, z2, x2, y2, z2, block);
        fill(x1, y1, z1, x1, y2, z2, block);
        fill(x2, y1, z1, x2, y2, z2, block);
    }

    /** Переносит план в мир: поворот вокруг Y и сдвиг к origin. Порядок — снизу вверх. */
    public List<Placement> bake(BlockPos origin, BlockRotation rotation) {
        List<Placement> result = new ArrayList<>(blocks.size());
        for (Map.Entry<BlockPos, BlockState> e : blocks.entrySet()) {
            BlockPos rotated = e.getKey().rotate(rotation);
            result.add(new Placement(origin.add(rotated), e.getValue().rotate(rotation)));
        }
        result.sort(Comparator.comparingInt(p -> p.pos().getY()));
        return result;
    }

    public int size() {
        return blocks.size();
    }
}
