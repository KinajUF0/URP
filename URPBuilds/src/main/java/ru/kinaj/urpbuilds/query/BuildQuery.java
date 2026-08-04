package ru.kinaj.urpbuilds.query;

import ru.kinaj.urpbuilds.palette.Palette;

/**
 * A build request after parsing: what to build, how big, out of what.
 *
 * @param floors requested storey count, or 0 to let the generator decide
 * @param length requested length for bridges and walls, or 0 to let the generator decide
 */
public record BuildQuery(
		BuildKind kind,
		SizeClass size,
		Palette palette,
		boolean paletteRequested,
		int floors,
		int length,
		long seed,
		String raw) {

	public int floorsOr(int fallback) {
		return floors > 0 ? floors : fallback;
	}

	public int lengthOr(int fallback) {
		return length > 0 ? length : fallback;
	}

	/** Short human readable summary, used in chat feedback. */
	public String describe() {
		StringBuilder builder = new StringBuilder();
		builder.append(kind.displayName());
		builder.append(", ").append(size.displayName());
		builder.append(", ").append(palette.displayName());

		if (floors > 0 && kind.usesFloors()) {
			builder.append(", этажей: ").append(floors);
		}

		if (length > 0 && kind.usesLength()) {
			builder.append(", длина: ").append(length);
		}

		return builder.toString();
	}
}
