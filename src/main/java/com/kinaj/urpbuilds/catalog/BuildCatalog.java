package com.kinaj.urpbuilds.catalog;

import com.kinaj.urpbuilds.build.builder.BridgeBuilder;
import com.kinaj.urpbuilds.build.builder.CastleBuilder;
import com.kinaj.urpbuilds.build.builder.CottageBuilder;
import com.kinaj.urpbuilds.build.builder.FarmBuilder;
import com.kinaj.urpbuilds.build.builder.HouseBuilder;
import com.kinaj.urpbuilds.build.builder.LighthouseBuilder;
import com.kinaj.urpbuilds.build.builder.MansionBuilder;
import com.kinaj.urpbuilds.build.builder.PyramidBuilder;
import com.kinaj.urpbuilds.build.builder.TempleBuilder;
import com.kinaj.urpbuilds.build.builder.TowerBuilder;
import com.kinaj.urpbuilds.build.builder.WallBuilder;
import com.kinaj.urpbuilds.build.builder.WellBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class BuildCatalog {
	private static final Map<String, BuildType> BY_ALIAS = new LinkedHashMap<>();
	private static final List<BuildType> TYPES = new ArrayList<>();

	private BuildCatalog() {
	}

	public static void bootstrap() {
		register(new BuildType("mansion", "Особняк", List.of(
				"особняк", "mansion", "manor", "усадьба", "вилла", "villa"
		), new MansionBuilder()));

		register(new BuildType("house", "Дом", List.of(
				"дом", "house", "home", "хата"
		), new HouseBuilder()));

		register(new BuildType("cottage", "Коттедж", List.of(
				"коттедж", "cottage", "домик", "cabin", "изба"
		), new CottageBuilder()));

		register(new BuildType("tower", "Башня", List.of(
				"башня", "tower", "донжон", "keep"
		), new TowerBuilder()));

		register(new BuildType("castle", "Замок", List.of(
				"замок", "castle", "крепость", "fortress", "fort"
		), new CastleBuilder()));

		register(new BuildType("farm", "Ферма", List.of(
				"ферма", "farm", "поле", "огород"
		), new FarmBuilder()));

		register(new BuildType("bridge", "Мост", List.of(
				"мост", "bridge"
		), new BridgeBuilder()));

		register(new BuildType("lighthouse", "Маяк", List.of(
				"маяк", "lighthouse"
		), new LighthouseBuilder()));

		register(new BuildType("temple", "Храм", List.of(
				"храм", "temple", "церковь", "church", "святилище"
		), new TempleBuilder()));

		register(new BuildType("wall", "Стена", List.of(
				"стена", "wall", "ограда"
		), new WallBuilder()));

		register(new BuildType("pyramid", "Пирамида", List.of(
				"пирамида", "pyramid"
		), new PyramidBuilder()));

		register(new BuildType("well", "Колодец", List.of(
				"колодец", "well"
		), new WellBuilder()));
	}

	private static void register(BuildType type) {
		TYPES.add(type);
		BY_ALIAS.put(normalize(type.id()), type);
		for (String alias : type.aliases()) {
			BY_ALIAS.put(normalize(alias), type);
		}
	}

	public static Optional<BuildType> resolve(String query) {
		String normalized = normalize(query);
		BuildType exact = BY_ALIAS.get(normalized);
		if (exact != null) {
			return Optional.of(exact);
		}

		// Fuzzy: alias contained in query or query contained in alias
		for (Map.Entry<String, BuildType> entry : BY_ALIAS.entrySet()) {
			String alias = entry.getKey();
			if (normalized.contains(alias) || alias.contains(normalized)) {
				return Optional.of(entry.getValue());
			}
		}
		return Optional.empty();
	}

	public static Collection<BuildType> all() {
		return List.copyOf(TYPES);
	}

	public static int size() {
		return TYPES.size();
	}

	public static String normalize(String raw) {
		return raw.trim().toLowerCase(Locale.ROOT)
				.replace('ё', 'е')
				.replaceAll("[\"'`]", "")
				.replaceAll("\\s+", " ");
	}
}
