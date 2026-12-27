package net.mcreator.luckyblockvpb.loot;

/**
 * Rarity tiers shared by the lucky-block loot engine.
 */
public enum Rarity {
	COMMON,
	UNCOMMON,
	RARE,
	EPIC,
	LEGENDARY;

	public static final Rarity[] ORDERED = values();

	public int index() {
		return ordinal();
	}
}
