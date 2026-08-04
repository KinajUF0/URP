package net.kinaj.urpbuilds.build;

import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class SmartBuildResolver {
	private record KeywordRule(String[] keywords, BuildBlueprint blueprint) {
		int score(String query) {
			int total = 0;
			for (String keyword : keywords) {
				if (query.contains(keyword)) {
					total += keyword.length();
				}
			}
			return total;
		}
	}

	private static final List<KeywordRule> RULES = new ArrayList<>();
	private static final List<String> EXAMPLES = new ArrayList<>();

	static {
		register("mansion", "Особняк", BuildingCategory.RESIDENTIAL, 24, 14, 20, StructureStyle.CLASSIC,
				"mansion", "особняк", "villa", "усадьба", "особнякъ");
		register("house", "Дом", BuildingCategory.RESIDENTIAL, 10, 7, 10, StructureStyle.WOOD,
				"house", "дом", "домик", "хата", "home", "жилье", "жильё");
		register("cottage", "Коттедж", BuildingCategory.RESIDENTIAL, 12, 8, 12, StructureStyle.WOOD,
				"cottage", "коттедж", "избушка", "дача");
		register("apartment", "Многоквартирный дом", BuildingCategory.RESIDENTIAL, 18, 16, 14, StructureStyle.MODERN,
				"apartment", "квартира", "многоквартир", "жилой_дом", "панелька", "высотка");
		register("hotel", "Отель", BuildingCategory.COMMERCIAL, 20, 18, 16, StructureStyle.MODERN,
				"hotel", "отель", "гостиница", "hostel", "мотель");

		register("shop", "Магазин", BuildingCategory.COMMERCIAL, 12, 7, 12, StructureStyle.BRICK,
				"shop", "магазин", "store", "лавка", "бутик", "супермаркет", "market");
		register("mall", "Торговый центр", BuildingCategory.COMMERCIAL, 28, 10, 24, StructureStyle.MODERN,
				"mall", "тц", "торговый", "shopping", "центр");
		register("restaurant", "Ресторан", BuildingCategory.COMMERCIAL, 14, 6, 12, StructureStyle.BRICK,
				"restaurant", "ресторан", "кафе", "cafe", "бар", "bar", "пиццерия");
		register("bank", "Банк", BuildingCategory.COMMERCIAL, 16, 10, 14, StructureStyle.CLASSIC,
				"bank", "банк", "финанс");
		register("gas_station", "АЗС", BuildingCategory.COMMERCIAL, 16, 6, 12, StructureStyle.INDUSTRIAL,
				"azs", "азс", "gas", "заправка", "бензин");

		register("city_hall", "Мэрия", BuildingCategory.GOVERNMENT, 26, 14, 22, StructureStyle.GOVERNMENT,
				"city_hall", "мерия", "мэрия", "ратуша", "администрац", "мэри", "горсовет", "городская");
		register("police", "Полицейский департамент", BuildingCategory.GOVERNMENT, 22, 10, 18, StructureStyle.POLICE,
				"police", "полиц", "департамент", "участок", "пост", "полицейск");
		register("court", "Суд", BuildingCategory.GOVERNMENT, 20, 12, 16, StructureStyle.GOVERNMENT,
				"court", "суд", "justice", "прокуратур");
		register("embassy", "Посольство", BuildingCategory.GOVERNMENT, 18, 10, 16, StructureStyle.CIVIC,
				"embassy", "посольство", "консульств");

		register("hospital", "Больница", BuildingCategory.MEDICAL, 28, 14, 22, StructureStyle.MEDICAL,
				"hospital", "больниц", "клиник", "медицин", "поликлиник", "госпиталь", "медцентр");
		register("pharmacy", "Аптека", BuildingCategory.MEDICAL, 10, 5, 8, StructureStyle.MEDICAL,
				"pharmacy", "аптек", "drugstore");

		register("school", "Школа", BuildingCategory.EDUCATION, 24, 10, 18, StructureStyle.BRICK,
				"school", "школ", "гимназ", "лицей", "колледж");
		register("university", "Университет", BuildingCategory.EDUCATION, 32, 16, 26, StructureStyle.CLASSIC,
				"university", "университет", "институт", "академ");
		register("library", "Библиотека", BuildingCategory.EDUCATION, 18, 10, 16, StructureStyle.CIVIC,
				"library", "библиотек", "читальн");

		register("factory", "Завод", BuildingCategory.INDUSTRIAL, 26, 12, 20, StructureStyle.INDUSTRIAL,
				"factory", "завод", "фабрик", "производств", "plant");
		register("warehouse", "Склад", BuildingCategory.INDUSTRIAL, 22, 8, 16, StructureStyle.INDUSTRIAL,
				"warehouse", "склад", "depot", "storage", "логистик");
		register("power_plant", "Электростанция", BuildingCategory.INDUSTRIAL, 24, 14, 20, StructureStyle.INDUSTRIAL,
				"power", "электростанц", "тэц", "энерго", "substation", "подстанц");

		register("parking", "Парковка", BuildingCategory.TRANSPORT, 24, 3, 20, StructureStyle.TRANSPORT,
				"parking", "парков", "стоянк", "гараж", "garage", "автостоян");
		register("airport", "Аэропорт", BuildingCategory.TRANSPORT, 40, 12, 28, StructureStyle.MODERN,
				"airport", "аэропорт", "авиа", "terminal", "терминал");
		register("station", "Вокзал", BuildingCategory.TRANSPORT, 30, 12, 20, StructureStyle.STONE,
				"station", "вокзал", "жд", "railway", "поезд");
		register("metro", "Станция метро", BuildingCategory.TRANSPORT, 18, 8, 14, StructureStyle.MODERN,
				"metro", "метро", "subway", "underground");
		register("port", "Порт", BuildingCategory.TRANSPORT, 28, 8, 22, StructureStyle.INDUSTRIAL,
				"port", "порт", "причал", "dock", "harbor", "гавань");

		register("bridge", "Мост", BuildingCategory.INFRASTRUCTURE, 6, 5, 28, StructureStyle.WOOD,
				"bridge", "мост", "переправа", "эстакада");
		register("tower", "Башня", BuildingCategory.INFRASTRUCTURE, 10, 26, 10, StructureStyle.STONE,
				"tower", "башн", "watchtower", "смотровая");
		register("castle", "Замок", BuildingCategory.MILITARY, 32, 16, 32, StructureStyle.STONE,
				"castle", "замок", "крепость", "fortress", "цитадель");

		register("radio_center", "Радиоцентр", BuildingCategory.COMMUNICATION, 20, 28, 18, StructureStyle.INDUSTRIAL,
				"radio", "радио", "телецентр", "телебашн", "антенн", "вышк", "broadcast", "связь");
		register("datacenter", "Дата-центр", BuildingCategory.COMMUNICATION, 20, 10, 16, StructureStyle.INDUSTRIAL,
				"datacenter", "дата", "сервер", "server", "it_центр");

		register("church", "Церковь", BuildingCategory.RELIGIOUS, 16, 14, 20, StructureStyle.STONE,
				"church", "церков", "храм", "temple", "собор", "часовн", "мечет", "синагог");
		register("monastery", "Монастырь", BuildingCategory.RELIGIOUS, 22, 10, 20, StructureStyle.STONE,
				"monastery", "монастыр");

		register("stadium", "Стадион", BuildingCategory.RECREATION, 36, 10, 28, StructureStyle.MODERN,
				"stadium", "стадион", "арена", "arena", "спорткомплекс");
		register("park", "Парк", BuildingCategory.RECREATION, 24, 6, 24, StructureStyle.NATURE,
				"park", "парк", "сквер", "garden", "сад");
		register("cinema", "Кинотеатр", BuildingCategory.RECREATION, 20, 10, 16, StructureStyle.MODERN,
				"cinema", "кино", "театр", "theater", "theatre");
		register("museum", "Музей", BuildingCategory.RECREATION, 22, 12, 18, StructureStyle.CIVIC,
				"museum", "музей", "галере", "gallery");
		register("zoo", "Зоопарк", BuildingCategory.RECREATION, 30, 6, 26, StructureStyle.NATURE,
				"zoo", "зоопарк");

		register("farm", "Ферма", BuildingCategory.RESIDENTIAL, 22, 8, 22, StructureStyle.WOOD,
				"farm", "ферма", "хозяйств", "ranch");
		register("barn", "Амбар", BuildingCategory.INDUSTRIAL, 16, 10, 20, StructureStyle.WOOD,
				"barn", "амбар", "сарай", "хлев");
		register("fire_station", "Пожарная станция", BuildingCategory.GOVERNMENT, 18, 8, 14, StructureStyle.BRICK,
				"fire", "пожарн", "мчс");
		register("prison", "Тюрьма", BuildingCategory.MILITARY, 26, 12, 22, StructureStyle.STONE,
				"prison", "тюрьм", "тюрем", "jail", "колони");
		register("military", "Военная база", BuildingCategory.MILITARY, 30, 8, 26, StructureStyle.INDUSTRIAL,
				"military", "военн", "база", "казарм", "армейск");
		register("modern", "Современный дом", BuildingCategory.RESIDENTIAL, 16, 10, 14, StructureStyle.MODERN,
				"modern", "современ", "модерн");
	}

	private SmartBuildResolver() {
	}

	private static void register(
			String id,
			String displayName,
			BuildingCategory category,
			int width,
			int height,
			int depth,
			StructureStyle style,
			String... keywords
	) {
		BuildBlueprint blueprint = new BuildBlueprint(
				id,
				Component.literal(displayName),
				category,
				width,
				height,
				depth,
				style
		);
		RULES.add(new KeywordRule(keywords, blueprint));
		for (String keyword : keywords) {
			EXAMPLES.add(keyword.replace('_', ' '));
		}
	}

	public static BuildBlueprint resolve(String rawQuery) {
		String query = normalize(rawQuery);
		if (query.isEmpty()) {
			return fallback("building", rawQuery);
		}

		int bestScore = 0;
		BuildBlueprint best = null;

		for (KeywordRule rule : RULES) {
			int score = rule.score(query);
			if (score > bestScore) {
				bestScore = score;
				best = rule.blueprint();
			}
		}

		if (best != null) {
			return best.withDisplayName(prettify(rawQuery));
		}

		return fallback(generateId(query), rawQuery);
	}

	private static BuildBlueprint fallback(String id, String rawQuery) {
		String query = normalize(rawQuery);
		int width = 12 + Math.min(query.length() * 2, 20);
		int depth = 10 + Math.min(query.length(), 16);
		int height = 6 + Math.min(query.length(), 12);
		StructureStyle style = StructureStyle.values()[Math.floorMod(query.hashCode(), StructureStyle.values().length - 1)];
		if (style == StructureStyle.NATURE) {
			style = StructureStyle.MODERN;
		}
		BuildingCategory category = guessCategory(query);
		return new BuildBlueprint(id, Component.literal(prettify(rawQuery)), category, width, height, depth, style);
	}

	private static BuildingCategory guessCategory(String query) {
		if (containsAny(query, "дорог", "мост", "тоннел", "эстакад")) {
			return BuildingCategory.INFRASTRUCTURE;
		}
		if (containsAny(query, "дом", "жил", "квартир", "особняк")) {
			return BuildingCategory.RESIDENTIAL;
		}
		if (containsAny(query, "завод", "склад", "цех", "пром")) {
			return BuildingCategory.INDUSTRIAL;
		}
		return BuildingCategory.GENERIC;
	}

	private static boolean containsAny(String query, String... parts) {
		for (String part : parts) {
			if (query.contains(part)) {
				return true;
			}
		}
		return false;
	}

	private static String generateId(String query) {
		return "custom_" + Math.floorMod(query.hashCode(), 100000);
	}

	private static String prettify(String rawQuery) {
		String trimmed = rawQuery.trim();
		if (trimmed.isEmpty()) {
			return "Здание";
		}
		return Character.toUpperCase(trimmed.charAt(0)) + trimmed.substring(1);
	}

	public static List<String> examples() {
		return EXAMPLES.stream().distinct().sorted().toList();
	}

	public static List<String> suggestions(String prefix) {
		String normalized = normalize(prefix);
		return EXAMPLES.stream()
				.filter(example -> example.startsWith(normalized) || normalized.isEmpty())
				.distinct()
				.sorted()
				.limit(40)
				.toList();
	}

	private static String normalize(String input) {
		return input.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
	}
}
