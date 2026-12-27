package net.mcreator.luckyblockvpb;

import static org.junit.jupiter.api.Assertions.assertTrue;

import net.mcreator.luckyblockvpb.loot.Rarity;

import org.junit.jupiter.api.Test;

/**
 * Compilable skeleton test stub. Feature-stage tests replace these.
 */
class SkeletonStubTest {

	@Test
	void raritiesAreOrdered() {
		assertTrue(Rarity.ORDERED.length == 5);
		assertTrue(Rarity.COMMON.index() < Rarity.LEGENDARY.index());
	}
}
