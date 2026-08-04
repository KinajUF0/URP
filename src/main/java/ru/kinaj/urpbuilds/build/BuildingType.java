package ru.kinaj.urpbuilds.build;

import java.util.Locale;

public enum BuildingType {
    MANSION("особняк"),
    HOUSE("дом"),
    CASTLE("замок"),
    TOWER("башня");

    private final String russianName;

    BuildingType(String russianName) {
        this.russianName = russianName;
    }

    public String russianName() {
        return russianName;
    }

    public static BuildingType fromPrompt(String prompt) {
        String normalized = prompt.toLowerCase(Locale.ROOT);
        if (containsAny(normalized, "особня", "усадьб", "mansion", "villa")) {
            return MANSION;
        }
        if (containsAny(normalized, "замок", "крепост", "castle", "fortress")) {
            return CASTLE;
        }
        if (containsAny(normalized, "башн", "tower", "маяк", "lighthouse")) {
            return TOWER;
        }
        if (containsAny(normalized, "дом", "коттедж", "хижин", "house", "cottage", "cabin")) {
            return HOUSE;
        }
        return null;
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }
}
