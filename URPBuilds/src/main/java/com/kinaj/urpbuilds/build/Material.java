package com.kinaj.urpbuilds.build;

import java.util.Locale;

/** Building material theme, selectable from the free-text request (e.g. "каменный замок"). */
public enum Material {
	STONE("камень", "каменный", "каменная", "камня", "stone"),
	WOOD("дерево", "деревянный", "деревянная", "древесина", "wood", "wooden"),
	BRICK("кирпич", "кирпичный", "кирпичная", "brick"),
	SANDSTONE("песчаник", "песок", "пустын", "sandstone", "desert"),
	NETHER("адский", "нижний мир", "незер", "nether"),
	ICE("лёд", "лед", "ледяной", "снег", "снежный", "ice", "snow");

	private final String[] keywords;

	Material(String... keywords) {
		this.keywords = keywords;
	}

	public static Material fromQuery(String normalizedQuery) {
		for (Material material : values()) {
			for (String keyword : material.keywords) {
				if (normalizedQuery.contains(keyword)) {
					return material;
				}
			}
		}
		return null;
	}

	public String displayName() {
		return switch (this) {
			case STONE -> "камень";
			case WOOD -> "дерево";
			case BRICK -> "кирпич";
			case SANDSTONE -> "песчаник";
			case NETHER -> "адский камень";
			case ICE -> "лёд";
		};
	}

	public static Material parseOrDefault(String normalizedQuery, Material fallback) {
		Material found = fromQuery(normalizedQuery);
		return found != null ? found : fallback;
	}

	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}
}
