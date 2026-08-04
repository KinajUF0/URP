package ru.kinaj.urpbuilds.gen;

/** Footprint and height a generator settled on for one build, in blocks. */
public record Dimensions(int width, int depth, int height) {
	public Dimensions {
		width = Math.max(1, width);
		depth = Math.max(1, depth);
		height = Math.max(1, height);
	}

	public long volume() {
		return (long) width * depth * height;
	}
}
