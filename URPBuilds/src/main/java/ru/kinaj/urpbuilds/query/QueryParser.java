package ru.kinaj.urpbuilds.query;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import ru.kinaj.urpbuilds.palette.Palette;
import ru.kinaj.urpbuilds.palette.Palettes;

/**
 * Turns a free form request such as {@code "большой особняк из тёмного дуба в 3 этажа"} into a
 * {@link BuildQuery}.
 *
 * <p>Matching is deliberately loose. Words are compared by stem prefix because Russian endings change with
 * case and gender ("каменный дом", "каменная башня", "из камня"), and anything the parser does not
 * recognise is reported back instead of failing the whole request.
 */
public final class QueryParser {
	private static final Map<String, Integer> FLOOR_ADJECTIVES = Map.of(
			"одноэтаж", 1,
			"двухэтаж", 2,
			"трехэтаж", 3,
			"четырехэтаж", 4,
			"пятиэтаж", 5,
			"шестиэтаж", 6,
			"семиэтаж", 7);

	private static final Set<String> FILLER_WORDS = Set.of(
			"из", "в", "во", "с", "со", "на", "и", "у", "по", "для", "мне", "тут", "здесь", "мой", "моя",
			"пожалуйста", "плиз", "a", "an", "the", "of", "with", "me", "here");

	private static final int MAX_FLOORS = 12;
	private static final int MAX_LENGTH = 220;

	private QueryParser() {
	}

	public static Result parse(String input, Random random) {
		List<String> words = tokenize(input);

		if (words.isEmpty()) {
			return Result.failure("Пустой запрос. Напиши, что построить, например: /urpbuild особняк");
		}

		BuildKind kind = null;
		SizeClass size = null;
		Palette palette = Palettes.matchPhrase(words);
		boolean paletteRequested = palette != null;
		int floors = 0;
		int length = 0;
		long seed = random.nextLong();
		boolean seedRequested = false;

		List<String> unknown = new ArrayList<>();
		Integer pendingNumber = null;
		String expecting = null;

		for (String word : words) {
			if (isNumber(word)) {
				int number = parseNumber(word);

				if ("floors".equals(expecting)) {
					floors = number;
				} else if ("length".equals(expecting)) {
					length = number;
				} else if ("seed".equals(expecting)) {
					seed = number;
					seedRequested = true;
				} else {
					pendingNumber = number;
					continue;
				}

				expecting = null;
				continue;
			}

			if (startsWithAny(word, "этаж")) {
				if (pendingNumber != null) {
					floors = pendingNumber;
					pendingNumber = null;
				} else {
					expecting = "floors";
				}

				continue;
			}

			if (startsWithAny(word, "длин", "длинн", "length", "протяж")) {
				if (pendingNumber != null) {
					length = pendingNumber;
					pendingNumber = null;
				} else {
					expecting = "length";
				}

				continue;
			}

			if (startsWithAny(word, "сид", "seed", "вариант", "версия")) {
				if (pendingNumber != null) {
					seed = pendingNumber;
					seedRequested = true;
					pendingNumber = null;
				} else {
					expecting = "seed";
				}

				continue;
			}

			Integer floorsFromAdjective = matchFloorAdjective(word);

			if (floorsFromAdjective != null) {
				floors = floorsFromAdjective;
				continue;
			}

			if (kind == null) {
				BuildKind matched = BuildKind.match(word);

				if (matched != null) {
					kind = matched;
					continue;
				}
			}

			if (size == null) {
				SizeClass matchedSize = SizeClass.match(word);

				if (matchedSize != null) {
					size = matchedSize;
					continue;
				}
			}

			Palette matchedPalette = Palettes.match(word);

			if (matchedPalette != null) {
				// Later material words are ignored rather than reported: "из тёмного дуба" is two words
				// for one palette and the builder should not be told that one of them was skipped.
				if (!paletteRequested) {
					palette = matchedPalette;
					paletteRequested = true;
				}

				continue;
			}

			if (isFiller(word)) {
				continue;
			}

			unknown.add(word);
		}

		if (kind == null) {
			return Result.failure("Не понял, что построить: «" + input.trim()
					+ "». Список построек: /urpbuild list, подсказка: /urpbuild help");
		}

		if (pendingNumber != null) {
			if (kind.usesLength()) {
				length = pendingNumber;
			} else if (kind.usesFloors() && pendingNumber <= MAX_FLOORS) {
				floors = pendingNumber;
			}
		}

		if (size == null) {
			size = SizeClass.MEDIUM;
		}

		if (palette == null) {
			palette = kind.defaultPalette();
		}

		floors = clamp(floors, MAX_FLOORS);
		length = clamp(length, MAX_LENGTH);

		BuildQuery query = new BuildQuery(kind, size, palette, paletteRequested, floors, length, seed, input.trim());
		return new Result(query, null, unknown, seedRequested);
	}

	private static int clamp(int value, int max) {
		if (value <= 0) {
			return 0;
		}

		return Math.min(value, max);
	}

	/** Splits into lowercase words, folding "ё" so that "тёмный" and "темный" behave the same. */
	private static List<String> tokenize(String input) {
		String normalized = input.toLowerCase(Locale.ROOT).replace('ё', 'е');
		List<String> words = new ArrayList<>();
		StringBuilder current = new StringBuilder();

		for (int i = 0; i < normalized.length(); i++) {
			char character = normalized.charAt(i);

			if (Character.isLetterOrDigit(character)) {
				current.append(character);
			} else if (current.length() > 0) {
				words.add(current.toString());
				current.setLength(0);
			}
		}

		if (current.length() > 0) {
			words.add(current.toString());
		}

		return words;
	}

	private static boolean isNumber(String word) {
		for (int i = 0; i < word.length(); i++) {
			if (!Character.isDigit(word.charAt(i))) {
				return false;
			}
		}

		return !word.isEmpty();
	}

	private static int parseNumber(String word) {
		try {
			return Integer.parseInt(word);
		} catch (NumberFormatException exception) {
			return 0;
		}
	}

	private static Integer matchFloorAdjective(String word) {
		for (Map.Entry<String, Integer> entry : FLOOR_ADJECTIVES.entrySet()) {
			if (word.startsWith(entry.getKey())) {
				return entry.getValue();
			}
		}

		return null;
	}

	/**
	 * Words that only glue the request together and carry no build information. Short function words are
	 * matched exactly: "в" must not swallow "вилла" and "с" must not swallow "стена".
	 */
	private static boolean isFiller(String word) {
		return FILLER_WORDS.contains(word)
				|| startsWithAny(word, "постро", "сдела", "хочу", "нужен", "нужна", "нужно", "давай",
						"build", "make", "please");
	}

	private static boolean startsWithAny(String word, String... prefixes) {
		for (String prefix : prefixes) {
			if (word.startsWith(prefix)) {
				return true;
			}
		}

		return false;
	}

	/**
	 * Parse outcome: either a query or an error message meant to be shown to the builder.
	 *
	 * @param unknownWords words that were ignored, so the builder can be told about typos
	 */
	public record Result(BuildQuery query, String error, List<String> unknownWords, boolean seedRequested) {
		static Result failure(String error) {
			return new Result(null, error, List.of(), false);
		}

		public boolean ok() {
			return query != null;
		}
	}
}
