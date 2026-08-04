package ru.kinaj.urpbuilds.build;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class BuildingTemplates {
    private BuildingTemplates() {
    }

    public static BuildPlan create(BuildingType type, BlockPos center) {
        return switch (type) {
            case MANSION -> mansion(center);
            case HOUSE -> house(center);
            case CASTLE -> castle(center);
            case TOWER -> tower(center);
        };
    }

    private static BuildPlan mansion(BlockPos c) {
        BuildPlan plan = new BuildPlan();
        clear(plan, c, 14, 13, 11);
        box(plan, c, -12, -1, -9, 12, -1, 9, Blocks.STONE_BRICKS.defaultBlockState());
        box(plan, c, -11, 0, -8, 11, 0, 8, Blocks.POLISHED_ANDESITE.defaultBlockState());

        for (int floor = 0; floor < 2; floor++) {
            int baseY = floor * 5;
            walls(plan, c, -11, baseY + 1, -8, 11, baseY + 4, 8,
                    Blocks.WHITE_CONCRETE.defaultBlockState());
            box(plan, c, -10, baseY, -7, 10, baseY, 7, Blocks.DARK_OAK_PLANKS.defaultBlockState());
            windows(plan, c, baseY + 2, 11, 8, 4);
        }

        // Central entrance and a balcony above it.
        box(plan, c, -1, 1, -8, 1, 3, -8, Blocks.AIR.defaultBlockState());
        box(plan, c, -3, 4, -10, 3, 4, -8, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        box(plan, c, -3, 5, -10, -3, 6, -8, Blocks.DARK_OAK_FENCE.defaultBlockState());
        box(plan, c, 3, 5, -10, 3, 6, -8, Blocks.DARK_OAK_FENCE.defaultBlockState());
        box(plan, c, -2, 5, -10, 2, 5, -10, Blocks.DARK_OAK_FENCE.defaultBlockState());

        // Façade columns.
        for (int x : new int[]{-10, -5, 5, 10}) {
            box(plan, c, x, 1, -9, x, 9, -9, Blocks.QUARTZ_PILLAR.defaultBlockState());
        }

        // Grand stepped roof.
        for (int step = 0; step < 5; step++) {
            box(plan, c, -12 + step, 10 + step, -9 + step,
                    12 - step, 10 + step, 9 - step, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        }
        box(plan, c, -7, 15, -4, 7, 15, 4, Blocks.DARK_OAK_SLAB.defaultBlockState());

        // Front path, lamps, and hedges.
        box(plan, c, -1, 0, -15, 1, 0, -9, Blocks.SMOOTH_STONE.defaultBlockState());
        for (int x : new int[]{-5, 5}) {
            box(plan, c, x, 1, -11, x, 3, -11, Blocks.DARK_OAK_FENCE.defaultBlockState());
            set(plan, c, x, 4, -11, Blocks.LANTERN.defaultBlockState());
        }
        box(plan, c, -11, 1, -10, -4, 2, -10, Blocks.OAK_LEAVES.defaultBlockState());
        box(plan, c, 4, 1, -10, 11, 2, -10, Blocks.OAK_LEAVES.defaultBlockState());
        return plan;
    }

    private static BuildPlan house(BlockPos c) {
        BuildPlan plan = new BuildPlan();
        clear(plan, c, 8, 9, 7);
        box(plan, c, -6, -1, -5, 6, -1, 5, Blocks.COBBLESTONE.defaultBlockState());
        box(plan, c, -5, 0, -4, 5, 0, 4, Blocks.OAK_PLANKS.defaultBlockState());
        walls(plan, c, -5, 1, -4, 5, 4, 4, Blocks.SPRUCE_PLANKS.defaultBlockState());

        for (int x : new int[]{-3, 3}) {
            box(plan, c, x, 2, -4, x, 3, -4, Blocks.GLASS.defaultBlockState());
            box(plan, c, x, 2, 4, x, 3, 4, Blocks.GLASS.defaultBlockState());
        }
        box(plan, c, -1, 1, -4, 1, 3, -4, Blocks.AIR.defaultBlockState());
        for (int x : new int[]{-5, 5}) {
            box(plan, c, x, 1, -5, x, 4, -5, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
        }

        for (int step = 0; step < 4; step++) {
            box(plan, c, -7 + step, 5 + step, -6 + step,
                    7 - step, 5 + step, 6 - step, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        }
        box(plan, c, -3, 5, 1, -2, 8, 2, Blocks.BRICKS.defaultBlockState());
        set(plan, c, -3, 9, 1, Blocks.CAMPFIRE.defaultBlockState());
        box(plan, c, -1, 0, -8, 1, 0, -5, Blocks.COBBLESTONE.defaultBlockState());
        return plan;
    }

    private static BuildPlan castle(BlockPos c) {
        BuildPlan plan = new BuildPlan();
        clear(plan, c, 17, 16, 17);
        box(plan, c, -14, -1, -14, 14, -1, 14, Blocks.STONE_BRICKS.defaultBlockState());

        // Courtyard and outer walls.
        box(plan, c, -13, 0, -13, 13, 0, 13, Blocks.COBBLESTONE.defaultBlockState());
        walls(plan, c, -14, 1, -14, 14, 7, 14, Blocks.STONE_BRICKS.defaultBlockState());
        box(plan, c, -12, 1, -12, 12, 6, 12, Blocks.AIR.defaultBlockState());
        battlements(plan, c, -14, 8, -14, 14, 14);

        // Four solid corner towers.
        for (int x : new int[]{-14, 14}) {
            for (int z : new int[]{-14, 14}) {
                cylinder(plan, c, x, z, 4, 0, 11, Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), true);
                cylinder(plan, c, x, z, 5, 12, 12, Blocks.STONE_BRICKS.defaultBlockState(), true);
                for (int dx = -5; dx <= 5; dx += 2) {
                    set(plan, c, x + dx, 13, z - 5, Blocks.STONE_BRICKS.defaultBlockState());
                    set(plan, c, x + dx, 13, z + 5, Blocks.STONE_BRICKS.defaultBlockState());
                }
            }
        }

        // Gate and raised portcullis.
        box(plan, c, -2, 1, -14, 2, 5, -14, Blocks.AIR.defaultBlockState());
        for (int x = -2; x <= 2; x++) {
            set(plan, c, x, 6, -14, Blocks.IRON_BARS.defaultBlockState());
        }
        box(plan, c, -2, 0, -18, 2, 0, -15, Blocks.OAK_PLANKS.defaultBlockState());
        return plan;
    }

    private static BuildPlan tower(BlockPos c) {
        BuildPlan plan = new BuildPlan();
        clear(plan, c, 9, 22, 9);
        cylinder(plan, c, 0, 0, 6, -1, 0, Blocks.COBBLESTONE.defaultBlockState(), true);
        cylinder(plan, c, 0, 0, 6, 1, 17, Blocks.STONE_BRICKS.defaultBlockState(), false);
        box(plan, c, -1, 1, -6, 1, 3, -6, Blocks.AIR.defaultBlockState());

        for (int y : new int[]{5, 10, 15}) {
            cylinder(plan, c, 0, 0, 5, y, y, Blocks.SPRUCE_PLANKS.defaultBlockState(), true);
            set(plan, c, 0, y + 2, -6, Blocks.GLASS.defaultBlockState());
            set(plan, c, 0, y + 2, 6, Blocks.GLASS.defaultBlockState());
            set(plan, c, -6, y + 2, 0, Blocks.GLASS.defaultBlockState());
            set(plan, c, 6, y + 2, 0, Blocks.GLASS.defaultBlockState());
        }

        cylinder(plan, c, 0, 0, 7, 18, 18, Blocks.DARK_OAK_PLANKS.defaultBlockState(), true);
        for (int r = 6, y = 19; r >= 0; r--, y++) {
            cylinder(plan, c, 0, 0, r, y, y, Blocks.DEEPSLATE_TILES.defaultBlockState(), true);
        }
        set(plan, c, 0, 26, 0, Blocks.LANTERN.defaultBlockState());
        return plan;
    }

    private static void windows(BuildPlan plan, BlockPos c, int y, int halfX, int halfZ, int spacing) {
        for (int x = -halfX + 2; x <= halfX - 2; x += spacing) {
            box(plan, c, x, y, -halfZ, x, y + 1, -halfZ, Blocks.GLASS.defaultBlockState());
            box(plan, c, x, y, halfZ, x, y + 1, halfZ, Blocks.GLASS.defaultBlockState());
        }
        for (int z = -halfZ + 2; z <= halfZ - 2; z += spacing) {
            box(plan, c, -halfX, y, z, -halfX, y + 1, z, Blocks.GLASS.defaultBlockState());
            box(plan, c, halfX, y, z, halfX, y + 1, z, Blocks.GLASS.defaultBlockState());
        }
    }

    private static void battlements(BuildPlan plan, BlockPos c, int minX, int y, int minZ, int maxX, int maxZ) {
        for (int x = minX; x <= maxX; x += 2) {
            set(plan, c, x, y, minZ, Blocks.STONE_BRICKS.defaultBlockState());
            set(plan, c, x, y, maxZ, Blocks.STONE_BRICKS.defaultBlockState());
        }
        for (int z = minZ; z <= maxZ; z += 2) {
            set(plan, c, minX, y, z, Blocks.STONE_BRICKS.defaultBlockState());
            set(plan, c, maxX, y, z, Blocks.STONE_BRICKS.defaultBlockState());
        }
    }

    private static void cylinder(BuildPlan plan, BlockPos c, int centerX, int centerZ, int radius,
                                 int minY, int maxY, BlockState state, boolean filled) {
        int outer = radius * radius;
        int inner = (radius - 1) * (radius - 1);
        for (int y = minY; y <= maxY; y++) {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    int distance = x * x + z * z;
                    if (distance <= outer && (filled || distance >= inner)) {
                        set(plan, c, centerX + x, y, centerZ + z, state);
                    }
                }
            }
        }
    }

    private static void walls(BuildPlan plan, BlockPos c, int minX, int minY, int minZ,
                              int maxX, int maxY, int maxZ, BlockState state) {
        box(plan, c, minX, minY, minZ, maxX, maxY, minZ, state);
        box(plan, c, minX, minY, maxZ, maxX, maxY, maxZ, state);
        box(plan, c, minX, minY, minZ, minX, maxY, maxZ, state);
        box(plan, c, maxX, minY, minZ, maxX, maxY, maxZ, state);
    }

    private static void clear(BuildPlan plan, BlockPos c, int radiusX, int height, int radiusZ) {
        box(plan, c, -radiusX, 0, -radiusZ, radiusX, height, radiusZ, Blocks.AIR.defaultBlockState());
    }

    private static void box(BuildPlan plan, BlockPos c, int minX, int minY, int minZ,
                            int maxX, int maxY, int maxZ, BlockState state) {
        plan.fill(c.offset(minX, minY, minZ), c.offset(maxX, maxY, maxZ), state);
    }

    private static void set(BuildPlan plan, BlockPos c, int x, int y, int z, BlockState state) {
        plan.set(c.offset(x, y, z), state);
    }
}
