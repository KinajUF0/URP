package net.kinaj.urpbuilds.build;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class BuildRegistry {
	private static final Map<String, BuildType> ALIASES = new HashMap<>();

	static {
		register(BuildType.MANSION, "mansion", "особняк", "особнякъ", "villa", "усадьба");
		register(BuildType.HOUSE, "house", "дом", "хата", "домик", "home");
		register(BuildType.TOWER, "tower", "башня", "башенка", "watchtower");
		register(BuildType.CASTLE, "castle", "замок", "крепость", "fortress");
		register(BuildType.FARM, "farm", "ферма", "хозяйство");
		register(BuildType.TEMPLE, "temple", "храм", "церковь", "church");
		register(BuildType.BRIDGE, "bridge", "мост", "переправа");
		register(BuildType.BARN, "barn", "амбар", "сарай", "хлев");
		register(BuildType.COTTAGE, "cottage", "коттедж", "избушка", "дача");
		register(BuildType.MODERN, "modern", "современный", "модерн", "modern_house");
		register(BuildType.SHOP, "shop", "магазин", "лавка", "store");
		register(BuildType.WAREHOUSE, "warehouse", "склад", "depot", "storage");
	}

	private BuildRegistry() {
	}

	private static void register(BuildType type, String... aliases) {
		for (String alias : aliases) {
			ALIASES.put(normalize(alias), type);
		}
		ALIASES.put(normalize(type.getId()), type);
	}

	public static Optional<BuildType> resolve(String query) {
		return Optional.ofNullable(ALIASES.get(normalize(query)));
	}

	public static List<BuildType> allTypes() {
		return List.of(BuildType.values());
	}

	public static List<String> suggestions(String prefix) {
		String normalizedPrefix = normalize(prefix);
		List<String> results = new ArrayList<>();
		for (String alias : ALIASES.keySet()) {
			if (alias.startsWith(normalizedPrefix)) {
				results.add(alias);
			}
		}
		results.sort(String::compareTo);
		return results;
	}

	private static String normalize(String input) {
		return input.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
	}
}
