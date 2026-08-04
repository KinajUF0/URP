package com.kinaj.urpbuilds;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/** Каталог доступных построек и разбор текстового запроса игрока. */
public enum StructureType {
    MANSION("особняк", Structures::mansion, "mansion", "поместье", "вилла", "усадьба"),
    HOUSE("дом", Structures::house, "house", "домик", "изба", "хижина"),
    TOWER("башня", Structures::tower, "tower", "вышка"),
    CASTLE("замок", Structures::castle, "castle", "крепость", "форт"),
    FARM("ферма", Structures::farm, "farm", "огород", "поле", "грядки"),
    BRIDGE("мост", Structures::bridge, "bridge"),
    PYRAMID("пирамида", Structures::pyramid, "pyramid"),
    LIGHTHOUSE("маяк", Structures::lighthouse, "lighthouse"),
    WELL("колодец", Structures::well, "well");

    private final String displayName;
    private final Supplier<StructurePlan> generator;
    private final List<String> aliases;

    StructureType(String displayName, Supplier<StructurePlan> generator, String... aliases) {
        this.displayName = displayName;
        this.generator = generator;
        this.aliases = List.of(aliases);
    }

    public String displayName() {
        return displayName;
    }

    public StructurePlan generate() {
        return generator.get();
    }

    private static String normalize(String s) {
        return s.toLowerCase(Locale.ROOT).replace('ё', 'е').trim();
    }

    private boolean matches(String query) {
        if (normalize(displayName).equals(query)) {
            return true;
        }
        for (String alias : aliases) {
            if (normalize(alias).equals(query)) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesLoosely(String query) {
        String name = normalize(displayName);
        if (name.contains(query) || query.contains(name)) {
            return true;
        }
        for (String alias : aliases) {
            String a = normalize(alias);
            if (a.contains(query) || query.contains(a)) {
                return true;
            }
        }
        return false;
    }

    /** Находит постройку по свободному текстовому запросу («построй особняк» тоже сработает). */
    public static StructureType find(String rawQuery) {
        String query = normalize(rawQuery);
        for (StructureType type : values()) {
            if (type.matches(query)) {
                return type;
            }
        }
        for (StructureType type : values()) {
            if (type.matchesLoosely(query)) {
                return type;
            }
        }
        return null;
    }
}
