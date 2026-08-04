package com.kinaj.urpbuilds.build;

import java.util.Locale;

/** Turns a free-text chat-style request ("большой каменный особняк") into a structured build order. */
public final class RequestParser {

	private RequestParser() {
	}

	public record ParsedRequest(StructureType type, Material material, BuildSize size) {
	}

	public static ParsedRequest parse(String rawQuery) {
		String normalized = normalize(rawQuery);

		StructureType type = StructureType.fromQuery(normalized);
		if (type == null) {
			return null;
		}

		Material material = Material.parseOrDefault(normalized, type.defaultMaterial());
		BuildSize size = parseSize(normalized);

		return new ParsedRequest(type, material, size);
	}

	private static BuildSize parseSize(String normalizedQuery) {
		if (containsAny(normalizedQuery, "огромн", "гигант", "громадн", "large", "huge", "big")) {
			return BuildSize.LARGE;
		}
		if (containsAny(normalizedQuery, "маленьк", "небольш", "мини", "крошечн", "small", "tiny")) {
			return BuildSize.SMALL;
		}
		return BuildSize.MEDIUM;
	}

	private static boolean containsAny(String haystack, String... needles) {
		for (String needle : needles) {
			if (haystack.contains(needle)) {
				return true;
			}
		}
		return false;
	}

	private static String normalize(String input) {
		return input.toLowerCase(Locale.ROOT).replace('ё', 'е');
	}
}
