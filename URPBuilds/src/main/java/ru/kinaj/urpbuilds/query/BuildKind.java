package ru.kinaj.urpbuilds.query;

import java.util.List;
import java.util.function.Supplier;

import ru.kinaj.urpbuilds.gen.Generator;
import ru.kinaj.urpbuilds.gen.structure.BarnGenerator;
import ru.kinaj.urpbuilds.gen.structure.BridgeGenerator;
import ru.kinaj.urpbuilds.gen.structure.CastleGenerator;
import ru.kinaj.urpbuilds.gen.structure.ChurchGenerator;
import ru.kinaj.urpbuilds.gen.structure.FountainGenerator;
import ru.kinaj.urpbuilds.gen.structure.GazeboGenerator;
import ru.kinaj.urpbuilds.gen.structure.HouseGenerator;
import ru.kinaj.urpbuilds.gen.structure.LighthouseGenerator;
import ru.kinaj.urpbuilds.gen.structure.MansionGenerator;
import ru.kinaj.urpbuilds.gen.structure.PyramidGenerator;
import ru.kinaj.urpbuilds.gen.structure.TowerGenerator;
import ru.kinaj.urpbuilds.gen.structure.WallGenerator;
import ru.kinaj.urpbuilds.gen.structure.WellGenerator;
import ru.kinaj.urpbuilds.gen.structure.WindmillGenerator;
import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.palette.Palettes;

/** Every structure the mod can build, together with the words a builder might use to ask for it. */
public enum BuildKind {
	MANSION("особняк", "многоэтажный особняк с крыльями, балконом и парадной лестницей",
			Palettes.DARK_OAK, MansionGenerator::new,
			"особняк", "усадьб", "поместь", "вилл", "мэнор", "mansion", "manor"),
	HOUSE("дом", "жилой дом с мебелью, окнами и двускатной крышей",
			Palettes.OAK, HouseGenerator::new,
			"дом", "коттедж", "изб", "хижин", "хат", "таверн", "трактир", "house", "cottage"),
	TOWER("башня", "круглая башня с винтовой лестницей и зубцами",
			Palettes.STONE_BRICK, TowerGenerator::new,
			"башн", "вышк", "донжон", "tower"),
	CASTLE("замок", "замок со стенами, угловыми башнями, воротами и внутренним двором",
			Palettes.STONE_BRICK, CastleGenerator::new,
			"замок", "замк", "крепост", "цитадел", "castle", "fortress"),
	CHURCH("храм", "храм с нефом, колоннами, витражами и колокольней",
			Palettes.QUARTZ, ChurchGenerator::new,
			"храм", "церк", "собор", "капелл", "church", "temple", "cathedral"),
	BRIDGE("мост", "арочный мост с опорами, перилами и фонарями",
			Palettes.STONE_BRICK, BridgeGenerator::new,
			"мост", "bridge"),
	WALL("стена", "оборонительная стена с боевым ходом и зубцами",
			Palettes.STONE_BRICK, WallGenerator::new,
			"стен", "вал", "wall", "rampart"),
	PYRAMID("пирамида", "ступенчатая пирамида с коридором и внутренней камерой",
			Palettes.SANDSTONE, PyramidGenerator::new,
			"пирамид", "зиккурат", "pyramid"),
	BARN("ферма", "амбар с сеновалом, загоном и вспаханным полем",
			Palettes.SPRUCE, BarnGenerator::new,
			"ферм", "амбар", "сара", "хлев", "barn", "farm"),
	FOUNTAIN("фонтан", "фонтан с чашей, водой и площадкой вокруг",
			Palettes.QUARTZ, FountainGenerator::new,
			"фонтан", "fountain"),
	LIGHTHOUSE("маяк", "маяк с сужающейся башней, галереей и светящейся вершиной",
			Palettes.BRICK, LighthouseGenerator::new,
			"маяк", "маяч", "lighthouse"),
	GAZEBO("беседка", "беседка с колоннами, перилами и шатровой крышей",
			Palettes.BIRCH, GazeboGenerator::new,
			"беседк", "павильон", "ротонд", "gazebo", "pavilion"),
	WELL("колодец", "колодец с водой, навесом и мостовой вокруг",
			Palettes.STONE, WellGenerator::new,
			"колодец", "колодц", "well"),
	WINDMILL("мельница", "ветряная мельница с лопастями и жерновом",
			Palettes.SPRUCE, WindmillGenerator::new,
			"мельниц", "windmill", "mill");

	private final String displayName;
	private final String description;
	private final Palette defaultPalette;
	private final Supplier<Generator> factory;
	private final List<String> aliases;

	BuildKind(String displayName, String description, Palette defaultPalette, Supplier<Generator> factory, String... aliases) {
		this.displayName = displayName;
		this.description = description;
		this.defaultPalette = defaultPalette;
		this.factory = factory;
		this.aliases = List.of(aliases);
	}

	public String displayName() {
		return displayName;
	}

	public String description() {
		return description;
	}

	public Palette defaultPalette() {
		return defaultPalette;
	}

	public Generator createGenerator() {
		return factory.get();
	}

	public List<String> aliases() {
		return aliases;
	}

	/** True for structures that are measured along their length rather than by footprint. */
	public boolean usesLength() {
		return this == BRIDGE || this == WALL;
	}

	/** True for structures where asking for extra floors makes sense. */
	public boolean usesFloors() {
		return this == MANSION || this == HOUSE || this == TOWER || this == LIGHTHOUSE;
	}

	public static BuildKind match(String word) {
		for (BuildKind kind : values()) {
			for (String alias : kind.aliases) {
				if (word.startsWith(alias)) {
					return kind;
				}
			}
		}

		return null;
	}
}
