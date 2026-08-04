package net.kinaj.urpbuilds.build;

import net.minecraft.network.chat.Component;

public record BuildBlueprint(
		String id,
		Component displayName,
		BuildingCategory category,
		int width,
		int height,
		int depth,
		StructureStyle style
) {
	public BuildBlueprint withDisplayName(String query) {
		return new BuildBlueprint(id, Component.literal(query.trim()), category, width, height, depth, style);
	}

	public int footprint() {
		return Math.max(width, depth);
	}
}
