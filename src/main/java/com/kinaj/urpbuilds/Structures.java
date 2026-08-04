package com.kinaj.urpbuilds;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.block.enums.SlabType;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;

/**
 * Процедурные генераторы построек URPBuilds.
 * Все планы проектируются фасадом на игрока: фасад при z=0, вглубь по +Z (юг),
 * ширина центрирована относительно x=0.
 */
public final class Structures {
    private Structures() {
    }

    private static BlockState stairs(net.minecraft.block.Block block, Direction facing) {
        return block.getDefaultState().with(Properties.HORIZONTAL_FACING, facing);
    }

    private static BlockState slabTop(net.minecraft.block.Block block) {
        return block.getDefaultState().with(Properties.SLAB_TYPE, SlabType.TOP);
    }

    private static void door(StructurePlan p, int x, int y, int z, net.minecraft.block.Block doorBlock, Direction facing) {
        BlockState lower = doorBlock.getDefaultState()
                .with(Properties.HORIZONTAL_FACING, facing)
                .with(Properties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
        BlockState upper = doorBlock.getDefaultState()
                .with(Properties.HORIZONTAL_FACING, facing)
                .with(Properties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
        p.set(x, y, z, lower);
        p.set(x, y + 1, z, upper);
    }

    private static BlockState hangingLantern() {
        return Blocks.LANTERN.getDefaultState().with(Properties.HANGING, true);
    }

    // ------------------------------------------------------------------
    // Особняк: двухэтажный, тёмный дуб, двускатная крыша, лестница внутри.
    // ------------------------------------------------------------------
    public static StructurePlan mansion() {
        StructurePlan p = new StructurePlan();
        int x1 = -9, x2 = 9, z1 = 0, z2 = 14;

        // Расчистить место (включая чердак и свес крыши)
        p.fill(x1 - 1, 1, z1 - 1, x2 + 1, 21, z2 + 1, Blocks.AIR);

        // Фундамент и пол первого этажа
        p.fill(x1, 0, z1, x2, 0, z2, Blocks.DARK_OAK_PLANKS);
        p.walls(x1, 0, z1, x2, 0, z2, Blocks.STONE_BRICKS);

        // Стены двух этажей (y1..9), затем межэтажные балки поверх
        p.walls(x1, 1, z1, x2, 9, z2, Blocks.DARK_OAK_PLANKS);
        // Угловые и промежуточные колонны из брёвен
        for (int x : new int[]{x1, -3, 3, x2}) {
            p.fill(x, 1, z1, x, 9, z1, Blocks.DARK_OAK_LOG);
            p.fill(x, 1, z2, x, 9, z2, Blocks.DARK_OAK_LOG);
        }
        for (int z : new int[]{z1, 7, z2}) {
            p.fill(x1, 1, z, x1, 9, z, Blocks.DARK_OAK_LOG);
            p.fill(x2, 1, z, x2, 9, z, Blocks.DARK_OAK_LOG);
        }
        // Горизонтальные пояса из брёвен (цоколь и межэтажный)
        for (int y : new int[]{5}) {
            p.fill(x1, y, z1, x2, y, z1, Blocks.STRIPPED_DARK_OAK_LOG);
            p.fill(x1, y, z2, x2, y, z2, Blocks.STRIPPED_DARK_OAK_LOG);
            p.fill(x1, y, z1, x1, y, z2, Blocks.STRIPPED_DARK_OAK_LOG);
            p.fill(x2, y, z1, x2, y, z2, Blocks.STRIPPED_DARK_OAK_LOG);
        }

        // Окна: фасад и тыл (первый этаж y2..3, второй y7..8)
        for (int x : new int[]{-6, -5, 5, 6}) {
            p.fill(x, 2, z1, x, 3, z1, Blocks.GLASS_PANE);
            p.fill(x, 2, z2, x, 3, z2, Blocks.GLASS_PANE);
        }
        for (int x : new int[]{-6, -5, -1, 0, 1, 5, 6}) {
            p.fill(x, 7, z1, x, 8, z1, Blocks.GLASS_PANE);
            p.fill(x, 7, z2, x, 8, z2, Blocks.GLASS_PANE);
        }
        // Окна: боковые стены
        for (int z : new int[]{3, 4, 10, 11}) {
            p.fill(x1, 2, z, x1, 3, z, Blocks.GLASS_PANE);
            p.fill(x2, 2, z, x2, 3, z, Blocks.GLASS_PANE);
            p.fill(x1, 7, z, x1, 8, z, Blocks.GLASS_PANE);
            p.fill(x2, 7, z, x2, 8, z, Blocks.GLASS_PANE);
        }

        // Вход: двойная дверь, крыльцо, светильники
        p.fill(-1, 1, z1, 0, 2, z1, Blocks.AIR);
        door(p, -1, 1, z1, Blocks.DARK_OAK_DOOR, Direction.NORTH);
        door(p, 0, 1, z1, Blocks.DARK_OAK_DOOR, Direction.NORTH);
        p.fill(-2, 0, z1 - 1, 1, 0, z1 - 1, stairs(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH));
        p.set(-2, 3, z1 - 1, hangingLantern());
        p.set(1, 3, z1 - 1, hangingLantern());
        // Козырёк над входом
        p.fill(-2, 4, z1 - 1, 1, 4, z1 - 1, slabTop(Blocks.DARK_OAK_SLAB));

        // Перекрытие второго этажа
        p.fill(x1 + 1, 5, z1 + 1, x2 - 1, 5, z2 - 1, Blocks.OAK_PLANKS);

        // Внутренняя лестница вдоль западной стены (подъём к северу, к фасаду)
        p.fill(-8, 5, 2, -8, 5, 6, Blocks.AIR); // проём в перекрытии
        p.set(-8, 1, 6, stairs(Blocks.OAK_STAIRS, Direction.NORTH));
        p.set(-8, 2, 5, stairs(Blocks.OAK_STAIRS, Direction.NORTH));
        p.fill(-8, 1, 5, -8, 1, 5, Blocks.OAK_PLANKS);
        p.set(-8, 3, 4, stairs(Blocks.OAK_STAIRS, Direction.NORTH));
        p.fill(-8, 1, 4, -8, 2, 4, Blocks.OAK_PLANKS);
        p.set(-8, 4, 3, stairs(Blocks.OAK_STAIRS, Direction.NORTH));
        p.fill(-8, 1, 3, -8, 3, 3, Blocks.OAK_PLANKS);
        p.set(-8, 5, 2, Blocks.OAK_PLANKS);

        // Освещение: подвесные фонари под перекрытием и потолком
        for (int x : new int[]{-4, 4}) {
            for (int z : new int[]{4, 10}) {
                p.set(x, 4, z, hangingLantern());
                p.set(x, 9, z, hangingLantern());
            }
        }

        // Немного интерьера
        p.set(4, 1, 12, Blocks.CRAFTING_TABLE);
        p.set(5, 1, 12, Blocks.FURNACE);
        p.set(6, 1, 12, Blocks.BOOKSHELF);
        p.fill(-6, 1, 12, -4, 1, 12, Blocks.BOOKSHELF);
        p.set(0, 1, 7, Blocks.RED_CARPET);
        p.fill(-1, 1, 6, 1, 1, 8, Blocks.RED_CARPET);

        // Потолок / пол чердака
        p.fill(x1, 10, z1, x2, 10, z2, Blocks.DARK_OAK_PLANKS);

        // Двускатная крыша (конёк вдоль X), со свесом в 1 блок
        for (int i = 0; i <= 7; i++) {
            int y = 11 + i;
            p.fill(x1 - 1, y, z1 - 1 + i, x2 + 1, y, z1 - 1 + i, stairs(Blocks.DARK_OAK_STAIRS, Direction.SOUTH));
            p.fill(x1 - 1, y, z2 + 1 - i, x2 + 1, y, z2 + 1 - i, stairs(Blocks.DARK_OAK_STAIRS, Direction.NORTH));
            if (i > 0 && i < 7) {
                // Фронтоны (торцевые треугольники)
                p.fill(x1, y, z1 + i, x1, y, z2 - i, Blocks.DARK_OAK_PLANKS);
                p.fill(x2, y, z1 + i, x2, y, z2 - i, Blocks.DARK_OAK_PLANKS);
            }
        }
        // Конёк крыши
        p.fill(x1 - 1, 18, 7, x2 + 1, 18, 7, Blocks.DARK_OAK_PLANKS);
        p.fill(x1 - 1, 19, 7, x2 + 1, 19, 7, Blocks.DARK_OAK_SLAB);

        return p;
    }

    // ------------------------------------------------------------------
    // Небольшой уютный дом из дуба.
    // ------------------------------------------------------------------
    public static StructurePlan house() {
        StructurePlan p = new StructurePlan();
        int x1 = -4, x2 = 4, z1 = 0, z2 = 6;

        p.fill(x1 - 1, 1, z1 - 1, x2 + 1, 10, z2 + 1, Blocks.AIR);

        p.fill(x1, 0, z1, x2, 0, z2, Blocks.OAK_PLANKS);
        p.walls(x1, 0, z1, x2, 0, z2, Blocks.COBBLESTONE);
        p.walls(x1, 1, z1, x2, 4, z2, Blocks.OAK_PLANKS);
        for (int[] c : new int[][]{{x1, z1}, {x1, z2}, {x2, z1}, {x2, z2}}) {
            p.fill(c[0], 1, c[1], c[0], 4, c[1], Blocks.OAK_LOG);
        }

        // Дверь и окна
        p.fill(0, 1, z1, 0, 2, z1, Blocks.AIR);
        door(p, 0, 1, z1, Blocks.OAK_DOOR, Direction.NORTH);
        for (int x : new int[]{-2, 2}) {
            p.fill(x, 2, z1, x, 2, z1, Blocks.GLASS_PANE);
        }
        for (int z : new int[]{2, 4}) {
            p.set(x1, 2, z, Blocks.GLASS_PANE);
            p.set(x2, 2, z, Blocks.GLASS_PANE);
        }
        p.set(0, 2, z2, Blocks.GLASS_PANE);

        // Двускатная крыша (конёк вдоль Z)
        for (int i = 0; i <= 4; i++) {
            int y = 4 + i;
            p.fill(x1 - 1 + i, y, z1 - 1, x1 - 1 + i, y, z2 + 1, stairs(Blocks.SPRUCE_STAIRS, Direction.EAST));
            p.fill(x2 + 1 - i, y, z1 - 1, x2 + 1 - i, y, z2 + 1, stairs(Blocks.SPRUCE_STAIRS, Direction.WEST));
            if (i > 0 && i < 4) {
                p.fill(x1 + i, y, z1, x2 - i, y, z1, Blocks.OAK_PLANKS);
                p.fill(x1 + i, y, z2, x2 - i, y, z2, Blocks.OAK_PLANKS);
            }
        }
        p.fill(0, 8, z1 - 1, 0, 8, z2 + 1, Blocks.SPRUCE_SLAB);

        // Интерьер
        p.set(-3, 1, 5, Blocks.CRAFTING_TABLE);
        p.set(3, 1, 5, Blocks.FURNACE);
        p.set(-2, 3, 3, hangingLantern());
        p.set(2, 3, 3, hangingLantern());
        p.set(0, 0, z1 - 1, stairs(Blocks.COBBLESTONE_STAIRS, Direction.SOUTH));

        return p;
    }

    // ------------------------------------------------------------------
    // Сторожевая башня из каменного кирпича с зубцами.
    // ------------------------------------------------------------------
    public static StructurePlan tower() {
        StructurePlan p = new StructurePlan();
        int x1 = -3, x2 = 3, z1 = 0, z2 = 6;
        int h = 20;

        p.fill(x1 - 1, 1, z1 - 1, x2 + 1, h + 3, z2 + 1, Blocks.AIR);

        p.fill(x1, 0, z1, x2, 0, z2, Blocks.STONE_BRICKS);
        p.walls(x1, 1, z1, x2, h - 1, z2, Blocks.STONE_BRICKS);
        for (int[] c : new int[][]{{x1, z1}, {x1, z2}, {x2, z1}, {x2, z2}}) {
            p.fill(c[0], 1, c[1], c[0], h - 1, c[1], Blocks.POLISHED_ANDESITE);
        }

        // Вход
        p.fill(0, 1, z1, 0, 2, z1, Blocks.AIR);
        door(p, 0, 1, z1, Blocks.SPRUCE_DOOR, Direction.NORTH);

        // Бойницы
        for (int y = 4; y <= h - 4; y += 4) {
            p.set(0, y, z1, Blocks.GLASS_PANE);
            p.set(0, y, z2, Blocks.GLASS_PANE);
            p.set(x1, y, 3, Blocks.GLASS_PANE);
            p.set(x2, y, 3, Blocks.GLASS_PANE);
        }

        // Лестница-стремянка внутри у южной стены
        BlockState ladder = Blocks.LADDER.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH);
        for (int y = 1; y <= h; y++) {
            p.set(0, y, z2 - 1, ladder);
        }

        // Верхняя площадка с люком-проёмом и зубцами
        p.fill(x1, h, z1, x2, h, z2, Blocks.STONE_BRICKS);
        p.set(0, h, z2 - 1, Blocks.AIR); // проём для лестницы
        for (int x = x1; x <= x2; x++) {
            for (int z = z1; z <= z2; z++) {
                boolean edge = x == x1 || x == x2 || z == z1 || z == z2;
                if (edge && ((x + z) % 2 == 0)) {
                    p.set(x, h + 1, z, Blocks.STONE_BRICK_WALL);
                    p.set(x, h + 2, z, slabTop(Blocks.STONE_BRICK_SLAB));
                }
            }
        }
        // Факелы наверху
        p.set(0, h + 1, 3, Blocks.LANTERN);
        // Освещение внутри
        for (int y = 5; y <= h - 5; y += 5) {
            p.set(0, y, 3, hangingLantern());
        }

        return p;
    }

    // ------------------------------------------------------------------
    // Замок: стены с зубцами, четыре угловые башни, донжон в центре.
    // ------------------------------------------------------------------
    public static StructurePlan castle() {
        StructurePlan p = new StructurePlan();
        int x1 = -12, x2 = 12, z1 = 0, z2 = 24;
        int wallH = 8;
        int towerH = 13;

        p.fill(x1 - 1, 1, z1 - 1, x2 + 1, towerH + 4, z2 + 1, Blocks.AIR);

        // Двор
        p.fill(x1, 0, z1, x2, 0, z2, Blocks.STONE_BRICKS);
        p.fill(x1 + 3, 0, z1 + 3, x2 - 3, 0, z2 - 3, Blocks.GRASS_BLOCK);

        // Внешние стены
        p.walls(x1, 1, z1, x2, wallH, z2, Blocks.STONE_BRICKS);
        // Боевой ход и зубцы
        for (int x = x1; x <= x2; x++) {
            if (x % 2 == 0) {
                p.set(x, wallH + 1, z1, Blocks.STONE_BRICKS);
                p.set(x, wallH + 1, z2, Blocks.STONE_BRICKS);
            }
        }
        for (int z = z1; z <= z2; z++) {
            if (z % 2 == 0) {
                p.set(x1, wallH + 1, z, Blocks.STONE_BRICKS);
                p.set(x2, wallH + 1, z, Blocks.STONE_BRICKS);
            }
        }

        // Угловые башни 5x5
        int[][] towers = {{x1, z1}, {x2 - 4, z1}, {x1, z2 - 4}, {x2 - 4, z2 - 4}};
        for (int[] t : towers) {
            int tx = t[0], tz = t[1];
            p.walls(tx, 1, tz, tx + 4, towerH, tz + 4, Blocks.STONE_BRICKS);
            p.fill(tx, towerH, tz, tx + 4, towerH, tz + 4, Blocks.STONE_BRICKS);
            for (int x = tx; x <= tx + 4; x++) {
                for (int z = tz; z <= tz + 4; z++) {
                    boolean edge = x == tx || x == tx + 4 || z == tz || z == tz + 4;
                    if (edge && (x + z) % 2 == 0) {
                        p.set(x, towerH + 1, z, Blocks.STONE_BRICKS);
                    }
                }
            }
            p.set(tx + 2, towerH + 1, tz + 2, Blocks.LANTERN);
        }

        // Ворота (проём 3x4 в фасадной стене)
        p.fill(-1, 1, z1, 1, 4, z1, Blocks.AIR);
        p.fill(-2, 1, z1, -2, 4, z1, Blocks.POLISHED_ANDESITE);
        p.fill(2, 1, z1, 2, 4, z1, Blocks.POLISHED_ANDESITE);
        p.fill(-2, 5, z1, 2, 5, z1, Blocks.POLISHED_ANDESITE);
        p.set(-2, 5, z1 - 1, Blocks.LANTERN);
        p.set(2, 5, z1 - 1, Blocks.LANTERN);

        // Донжон в центре двора
        int kx1 = -4, kx2 = 4, kz1 = 8, kz2 = 16, kh = 10;
        p.fill(kx1, 0, kz1, kx2, 0, kz2, Blocks.STONE_BRICKS);
        p.walls(kx1, 1, kz1, kx2, kh - 1, kz2, Blocks.STONE_BRICKS);
        p.fill(kx1, kh, kz1, kx2, kh, kz2, Blocks.STONE_BRICKS);
        for (int x = kx1; x <= kx2; x++) {
            for (int z = kz1; z <= kz2; z++) {
                boolean edge = x == kx1 || x == kx2 || z == kz1 || z == kz2;
                if (edge && (x + z) % 2 == 0) {
                    p.set(x, kh + 1, z, Blocks.STONE_BRICKS);
                }
            }
        }
        p.fill(0, 1, kz1, 0, 2, kz1, Blocks.AIR);
        door(p, 0, 1, kz1, Blocks.SPRUCE_DOOR, Direction.NORTH);
        for (int x : new int[]{-2, 2}) {
            p.set(x, 3, kz1, Blocks.GLASS_PANE);
            p.set(x, 3, kz2, Blocks.GLASS_PANE);
        }
        p.set(0, kh - 1, (kz1 + kz2) / 2, hangingLantern());
        p.set(-3, 1, kz2 - 1, Blocks.CRAFTING_TABLE);
        p.set(3, 1, kz2 - 1, Blocks.FURNACE);

        // Освещение двора
        for (int[] c : new int[][]{{-8, 5}, {8, 5}, {-8, 19}, {8, 19}}) {
            p.set(c[0], 1, c[1], Blocks.OAK_FENCE);
            p.set(c[0], 2, c[1], Blocks.OAK_FENCE);
            p.set(c[0], 3, c[1], Blocks.LANTERN);
        }

        return p;
    }

    // ------------------------------------------------------------------
    // Ферма: грядки с пшеницей, морковью и картофелем, ограда, вода.
    // ------------------------------------------------------------------
    public static StructurePlan farm() {
        StructurePlan p = new StructurePlan();
        int x1 = -6, x2 = 6, z1 = 0, z2 = 8;

        p.fill(x1, 1, z1, x2, 4, z2, Blocks.AIR);

        BlockState farmland = Blocks.FARMLAND.getDefaultState().with(Properties.MOISTURE, 7);
        BlockState wheat = Blocks.WHEAT.getDefaultState().with(Properties.AGE_7, 7);
        BlockState carrots = Blocks.CARROTS.getDefaultState().with(Properties.AGE_7, 7);
        BlockState potatoes = Blocks.POTATOES.getDefaultState().with(Properties.AGE_7, 7);

        // Грядки и центральный канал с водой
        p.fill(x1, 0, z1, x2, 0, z2, farmland);
        p.fill(0, 0, z1, 0, 0, z2, Blocks.WATER);
        // Дорожка по периметру
        p.walls(x1, 0, z1, x2, 0, z2, Blocks.OAK_PLANKS);

        for (int z = z1 + 1; z <= z2 - 1; z++) {
            for (int x = x1 + 1; x <= x2 - 1; x++) {
                if (x == 0) continue;
                BlockState crop = x < -2 ? wheat : (x <= 2 ? carrots : potatoes);
                p.set(x, 1, z, crop);
            }
        }

        // Ограда с калиткой
        p.walls(x1, 1, z1, x2, 1, z2, Blocks.OAK_FENCE);
        p.set(0, 1, z1, Blocks.OAK_FENCE_GATE.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH));
        p.set(0, 1, z2, Blocks.OAK_FENCE_GATE.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH));

        // Освещение и декор
        for (int[] c : new int[][]{{x1, z1}, {x2, z1}, {x1, z2}, {x2, z2}}) {
            p.set(c[0], 2, c[1], Blocks.OAK_FENCE);
            p.set(c[0], 3, c[1], Blocks.LANTERN);
        }
        p.set(x2 - 1, 1, z2 - 1, Blocks.COMPOSTER);
        p.set(x1 + 1, 1, z2 - 1, Blocks.HAY_BLOCK);

        return p;
    }

    // ------------------------------------------------------------------
    // Каменный мост с перилами и фонарями.
    // ------------------------------------------------------------------
    public static StructurePlan bridge() {
        StructurePlan p = new StructurePlan();
        int x1 = -2, x2 = 2, z1 = 0, z2 = 24;

        p.fill(x1, 1, z1, x2, 4, z2, Blocks.AIR);

        // Полотно моста
        p.fill(x1, 0, z1, x2, 0, z2, Blocks.STONE_BRICKS);
        p.fill(x1 + 1, 0, z1, x2 - 1, 0, z2, Blocks.POLISHED_ANDESITE);

        // Перила
        p.fill(x1, 1, z1, x1, 1, z2, Blocks.STONE_BRICK_WALL);
        p.fill(x2, 1, z1, x2, 1, z2, Blocks.STONE_BRICK_WALL);

        // Фонарные столбы каждые 6 блоков
        for (int z = z1; z <= z2; z += 6) {
            p.set(x1, 1, z, Blocks.STONE_BRICKS);
            p.set(x1, 2, z, Blocks.STONE_BRICK_WALL);
            p.set(x1, 3, z, Blocks.LANTERN);
            p.set(x2, 1, z, Blocks.STONE_BRICKS);
            p.set(x2, 2, z, Blocks.STONE_BRICK_WALL);
            p.set(x2, 3, z, Blocks.LANTERN);
        }

        // Опоры моста (немного вниз, чтобы мост «стоял»)
        for (int z = z1 + 2; z <= z2 - 2; z += 10) {
            p.fill(x1, -3, z, x1, -1, z, Blocks.STONE_BRICKS);
            p.fill(x2, -3, z, x2, -1, z, Blocks.STONE_BRICKS);
        }

        return p;
    }

    // ------------------------------------------------------------------
    // Песчаная пирамида с входом и сокровищницей.
    // ------------------------------------------------------------------
    public static StructurePlan pyramid() {
        StructurePlan p = new StructurePlan();
        int half = 10; // основание 21x21, центр при z=half

        p.fill(-half - 1, 1, -1, half + 1, half + 2, 2 * half + 1, Blocks.AIR);

        for (int i = 0; i <= half; i++) {
            p.fill(-half + i, i, i, half - i, i, 2 * half - i, Blocks.SANDSTONE);
        }
        // Вершина
        p.set(0, half, half, Blocks.GOLD_BLOCK);

        // Вход и коридор к камере
        p.fill(0, 1, 0, 0, 2, half - 3, Blocks.AIR);
        // Камера 5x5x3 в центре
        p.fill(-2, 1, half - 2, 2, 3, half + 2, Blocks.AIR);
        p.fill(-2, 0, half - 2, 2, 0, half + 2, Blocks.CUT_SANDSTONE);
        p.set(0, 1, half, Blocks.CHISELED_SANDSTONE);
        p.set(0, 2, half, Blocks.GOLD_BLOCK);
        for (int[] c : new int[][]{{-2, half - 2}, {2, half - 2}, {-2, half + 2}, {2, half + 2}}) {
            p.set(c[0], 1, c[1], Blocks.LANTERN);
        }

        return p;
    }

    // ------------------------------------------------------------------
    // Маяк: бело-красная башня со светящейся вершиной.
    // ------------------------------------------------------------------
    public static StructurePlan lighthouse() {
        StructurePlan p = new StructurePlan();
        int x1 = -2, x2 = 2, z1 = 0, z2 = 4;
        int h = 22;

        p.fill(x1 - 2, 1, z1 - 2, x2 + 2, h + 5, z2 + 2, Blocks.AIR);

        // Основание
        p.fill(x1 - 1, 0, z1 - 1, x2 + 1, 0, z2 + 1, Blocks.STONE_BRICKS);

        // Ствол с чередованием бело-красных полос
        for (int y = 1; y <= h; y++) {
            boolean red = ((y - 1) / 4) % 2 == 1;
            net.minecraft.block.Block band = red ? Blocks.RED_CONCRETE : Blocks.WHITE_CONCRETE;
            p.walls(x1, y, z1, x2, y, z2, band);
        }
        p.fill(x1 + 1, 1, z1 + 1, x2 - 1, h, z2 - 1, Blocks.AIR);

        // Вход
        p.fill(0, 1, z1, 0, 2, z1, Blocks.AIR);
        door(p, 0, 1, z1, Blocks.IRON_DOOR, Direction.NORTH);
        p.set(0, 0, z1 - 1, stairs(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH));
        p.set(-1, 3, z1, Blocks.LANTERN);
        p.set(1, 3, z1, Blocks.LANTERN);

        // Лестница внутри
        BlockState ladder = Blocks.LADDER.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH);
        for (int y = 1; y <= h; y++) {
            p.set(0, y, z2 - 1, ladder);
        }

        // Смотровая площадка
        p.fill(x1 - 1, h, z1 - 1, x2 + 1, h, z2 + 1, Blocks.STONE_BRICKS);
        p.set(0, h, z2 - 1, Blocks.AIR);
        p.walls(x1 - 1, h + 1, z1 - 1, x2 + 1, h + 1, z2 + 1, Blocks.IRON_BARS);

        // Фонарная комната
        p.fill(-1, h + 1, 1, 1, h + 3, 3, Blocks.GLASS);
        p.fill(0, h + 1, 2, 0, h + 2, 2, Blocks.GLOWSTONE);
        p.fill(-1, h + 4, 1, 1, h + 4, 3, slabTop(Blocks.STONE_BRICK_SLAB));

        return p;
    }

    // ------------------------------------------------------------------
    // Колодец.
    // ------------------------------------------------------------------
    public static StructurePlan well() {
        StructurePlan p = new StructurePlan();

        p.fill(-2, 1, 0, 2, 5, 4, Blocks.AIR);

        // Кольцо из булыжника и вода
        p.walls(-1, 0, 1, 1, 1, 3, Blocks.COBBLESTONE);
        p.fill(0, 0, 2, 0, 0, 2, Blocks.WATER);
        p.fill(0, -2, 2, 0, -1, 2, Blocks.WATER);
        p.set(0, 1, 2, Blocks.AIR);

        // Стойки и крыша
        for (int[] c : new int[][]{{-1, 1}, {1, 1}, {-1, 3}, {1, 3}}) {
            p.fill(c[0], 2, c[1], c[0], 3, c[1], Blocks.OAK_FENCE);
        }
        p.fill(-1, 4, 1, 1, 4, 3, Blocks.COBBLESTONE_SLAB);
        p.set(0, 4, 2, Blocks.COBBLESTONE);
        p.set(0, 3, 2, hangingLantern());

        return p;
    }
}
