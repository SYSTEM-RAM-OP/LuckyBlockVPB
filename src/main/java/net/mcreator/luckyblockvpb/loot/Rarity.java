package net.mcreator.luckyblockvpb.loot;

/**
 * Loot rarity tiers for Lucky Block VPB (see PLAN §4).
 */
public enum Rarity {
	COMMON(0),
	UNCOMMON(1),
	RARE(2),
	EPIC(3),
	LEGENDARY(4);

	public static final Rarity[] ORDERED = values();

	private final int index;

	Rarity(int index) {
		this.index = index;
	}

	public int index() {
		return index;
	}
}
