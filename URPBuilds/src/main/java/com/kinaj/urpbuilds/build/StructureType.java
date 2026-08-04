package com.kinaj.urpbuilds.build;

import com.kinaj.urpbuilds.build.structures.BarnBuilder;
import com.kinaj.urpbuilds.build.structures.BridgeBuilder;
import com.kinaj.urpbuilds.build.structures.CastleBuilder;
import com.kinaj.urpbuilds.build.structures.FarmBuilder;
import com.kinaj.urpbuilds.build.structures.FountainBuilder;
import com.kinaj.urpbuilds.build.structures.HouseBuilder;
import com.kinaj.urpbuilds.build.structures.LighthouseBuilder;
import com.kinaj.urpbuilds.build.structures.MansionBuilder;
import com.kinaj.urpbuilds.build.structures.PyramidBuilder;
import com.kinaj.urpbuilds.build.structures.TowerBuilder;

import java.util.List;

/** Every structure the mod knows how to build: its Russian/English keywords, default material and generator. */
public enum StructureType {

	MANSION("особняк", Material.STONE, new MansionBuilder(),
			"особняк", "поместье", "усадьба", "вилла", "mansion", "manor"),
	HOUSE("дом", Material.WOOD, new HouseBuilder(),
			"дом", "домик", "хижина", "коттедж", "избушка", "house", "cottage", "cabin"),
	CASTLE("замок", Material.STONE, new CastleBuilder(),
			"замок", "крепость", "форт", "castle", "fortress", "stronghold"),
	TOWER("башня", Material.STONE, new TowerBuilder(),
			"башня", "вышка", "башню", "tower", "watchtower"),
	LIGHTHOUSE("маяк", Material.STONE, new LighthouseBuilder(),
			"маяк", "lighthouse"),
	BARN("сарай", Material.WOOD, new BarnBuilder(),
			"сарай", "конюшня", "хлев", "barn", "stable"),
	FARM("ферма", Material.WOOD, new FarmBuilder(),
			"ферма", "фермерский дом", "поле", "огород", "farm", "farmhouse"),
	PYRAMID("пирамида", Material.SANDSTONE, new PyramidBuilder(),
			"пирамида", "пирамиду", "pyramid"),
	FOUNTAIN("фонтан", Material.STONE, new FountainBuilder(),
			"фонтан", "fountain"),
	BRIDGE("мост", Material.STONE, new BridgeBuilder(),
			"мост", "мостик", "bridge");

	private final String displayName;
	private final Material defaultMaterial;
	private final StructureGenerator generator;
	private final List<String> keywords;

	StructureType(String displayName, Material defaultMaterial, StructureGenerator generator, String... keywords) {
		this.displayName = displayName;
		this.defaultMaterial = defaultMaterial;
		this.generator = generator;
		this.keywords = List.of(keywords);
	}

	public String displayName() {
		return displayName;
	}

	public Material defaultMaterial() {
		return defaultMaterial;
	}

	public StructureGenerator generator() {
		return generator;
	}

	public List<String> keywords() {
		return keywords;
	}

	/** Finds the structure whose keyword appears in the query, preferring the longest (most specific) match. */
	public static StructureType fromQuery(String normalizedQuery) {
		StructureType best = null;
		int bestLength = -1;
		for (StructureType type : values()) {
			for (String keyword : type.keywords) {
				if (normalizedQuery.contains(keyword) && keyword.length() > bestLength) {
					best = type;
					bestLength = keyword.length();
				}
			}
		}
		return best;
	}
}
