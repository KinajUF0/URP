package ru.kinaj.urpbuilds.query;

import java.util.List;

/** How big the builder asked for it. Generators multiply their base footprint by {@link #scale()}. */
public enum SizeClass {
	TINY("крошечный", 0.6f, "крошечн", "малюсеньк", "мини", "tiny"),
	SMALL("маленький", 0.8f, "маленьк", "небольш", "малы", "мал", "компактн", "скромн", "small"),
	MEDIUM("средний", 1.0f, "средн", "обычн", "normal", "medium"),
	LARGE("большой", 1.35f, "больш", "крупн", "просторн", "широк", "large", "big"),
	HUGE("огромный", 1.8f, "огромн", "гигантск", "громадн", "колоссальн", "величествен", "huge", "giant");

	private final String displayName;
	private final float scale;
	private final List<String> aliases;

	SizeClass(String displayName, float scale, String... aliases) {
		this.displayName = displayName;
		this.scale = scale;
		this.aliases = List.of(aliases);
	}

	public String displayName() {
		return displayName;
	}

	public float scale() {
		return scale;
	}

	public List<String> aliases() {
		return aliases;
	}

	/** Scales a base measurement and keeps it odd, so the structure stays symmetric around its centre. */
	public int scaleOdd(int base) {
		int scaled = Math.round(base * scale);
		return scaled % 2 == 0 ? scaled + 1 : scaled;
	}

	public int scale(int base) {
		return Math.max(1, Math.round(base * scale));
	}

	public static SizeClass match(String word) {
		for (SizeClass size : values()) {
			for (String alias : size.aliases) {
				if (word.startsWith(alias)) {
					return size;
				}
			}
		}

		return null;
	}
}
