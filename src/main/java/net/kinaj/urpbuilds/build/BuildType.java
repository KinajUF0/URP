package net.kinaj.urpbuilds.build;

import net.minecraft.network.chat.Component;

public enum BuildType {
	MANSION("mansion", "Особняк", 24, 16, 20),
	HOUSE("house", "Дом", 9, 7, 9),
	TOWER("tower", "Башня", 9, 24, 9),
	CASTLE("castle", "Замок", 32, 18, 32),
	FARM("farm", "Ферма", 20, 8, 20),
	TEMPLE("temple", "Храм", 16, 14, 16),
	BRIDGE("bridge", "Мост", 5, 4, 24),
	BARN("barn", "Амбар", 14, 10, 18),
	COTTAGE("cottage", "Коттедж", 11, 8, 11),
	MODERN("modern", "Современный дом", 14, 10, 14),
	SHOP("shop", "Магазин", 10, 8, 10),
	WAREHOUSE("warehouse", "Склад", 18, 8, 14);

	private final String id;
	private final Component displayName;
	private final int width;
	private final int height;
	private final int depth;

	BuildType(String id, String displayName, int width, int height, int depth) {
		this.id = id;
		this.displayName = Component.literal(displayName);
		this.width = width;
		this.height = height;
		this.depth = depth;
	}

	public String getId() {
		return id;
	}

	public Component getDisplayName() {
		return displayName;
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}

	public int getDepth() {
		return depth;
	}
}
