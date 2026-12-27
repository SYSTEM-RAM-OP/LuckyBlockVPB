package net.mcreator.luckyblockvpb.loot;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

import net.mcreator.luckyblockvpb.LuckyblockvpbMod;
import net.mcreator.luckyblockvpb.advancement.LuckyAdvancements;
import net.mcreator.luckyblockvpb.config.LuckyBlockConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Central loot engine for the VPB lucky block.
 *
 * <p>VPB guns/ammo/attachments are each a standalone {@code pointblank:<id>}
 * item with <b>no NBT</b> — a dropped gun uses its gun-data {@code fireModes[0]}
 * as the default fire mode, so the TACZ fire-mode reflection patch is neither
 * needed nor applied here.
 *
 * <p>Every {@code LOOT_TABLE.add(...)} call below uses one of the six fixed
 * factory methods ({@code gun}, {@code ammo}, {@code attachment}, {@code misc},
 * {@code vpbBlock}, {@code vanilla}) whose ids the {@code validateLootIds}
 * Gradle task verifies against {@code tools/reference-ids.json}.
 */
public class LuckyBlockLoot {

	private enum Kind {
		GUN,
		GUN_WITH_ATTACHMENT,
		AMMO,
		ATTACHMENT,
		MISC,
		VPB_BLOCK,
		VANILLA
	}

	private static class LootEntry {
		String baseItem;
		int count;
		String requiredMod;

		LootEntry(String baseItem, int count, String requiredMod) {
			this.baseItem = baseItem;
			this.count = count;
			this.requiredMod = requiredMod;
		}

	}

	private static class LootSet {
		List<LootEntry> entries;
		String requiredMod;
		String secondaryMod;
		String key;
		Kind kind;
		Rarity rarity;
		Rarity forcedRarity;

		LootSet(List<LootEntry> entries, String requiredMod) {
			this(entries, requiredMod, null);
		}

		LootSet(List<LootEntry> entries, String requiredMod, String secondaryMod) {
			this.entries = entries;
			this.requiredMod = requiredMod;
			this.secondaryMod = secondaryMod;
		}

		LootSet tag(String key, Kind kind) {
			this.key = key;
			this.kind = kind;
			return this;
		}

		boolean isAvailable() {
			if (requiredMod != null && !net.minecraftforge.fml.ModList.get().isLoaded(requiredMod)) return false;
			if (secondaryMod != null && !net.minecraftforge.fml.ModList.get().isLoaded(secondaryMod)) return false;
			return true;
		}
	}

	private static final class Snapshot {
		final List<LootSet> all;
		final Map<Rarity, List<LootSet>> byRarity;
		final int[] tierChances;
		final int[][] tierWeights;
		final int[] dropChances;
		final int vanillaWeight;

		Snapshot(List<LootSet> all, Map<Rarity, List<LootSet>> byRarity, int[] tierChances, int[][] tierWeights, int[] dropChances, int vanillaWeight) {
			this.all = all;
			this.byRarity = byRarity;
			this.tierChances = tierChances;
			this.tierWeights = tierWeights;
			this.dropChances = dropChances;
			this.vanillaWeight = vanillaWeight;
		}

		List<LootSet> bucket(Rarity rarity) {
			List<LootSet> list = byRarity.get(rarity);
			return list != null ? list : List.of();
		}
	}

	private static final int[] DEFAULT_DROP_CHANCES = {50, 50, 0, 0};

	private static final int[] DEFAULT_TIER_CHANCES = {45, 30, 18, 7};

	private static final int[][] DEFAULT_TIER_WEIGHTS = {
		{100, 40, 8, 0, 0},
		{60, 70, 25, 5, 0},
		{20, 50, 60, 20, 3},
		{0, 15, 50, 45, 12}
	};

	private static volatile Snapshot CACHE;

	private static final List<LootSet> LOOT_TABLE = new ArrayList<>();

	/**
	 * Heavy weapons / anti-material snipers that should feel rarer than a
	 * common gun. The {@code gun} factory sets {@code forcedRarity} for these
	 * so the literal add-form of each call is preserved and still validated
	 * by {@code validateLootIds}.
	 */
	private static final java.util.Set<String> EPIC_GUNS = java.util.Set.of("m134minigun", "javelin", "smaw", "at4");

	private static final java.util.Set<String> RARE_GUNS = java.util.Set.of(
			"ballista", "c14", "gm6lynx", "l96a1", "lamg", "m950",
			"mk14ebr", "mk48", "uar10", "wa2000", "xm3", "xm7");

	private static final java.util.Map<String, Integer> VPB_AMMO_COUNTS = new java.util.HashMap<>();
	static {
		VPB_AMMO_COUNTS.put("ammo12gauge", 48);
		VPB_AMMO_COUNTS.put("ammo338lapua", 20);
		VPB_AMMO_COUNTS.put("ammo357", 30);
		VPB_AMMO_COUNTS.put("ammo45acp", 60);
		VPB_AMMO_COUNTS.put("ammo46", 60);
		VPB_AMMO_COUNTS.put("ammo50ae", 30);
		VPB_AMMO_COUNTS.put("ammo50bmg", 12);
		VPB_AMMO_COUNTS.put("ammo545", 60);
		VPB_AMMO_COUNTS.put("ammo556", 60);
		VPB_AMMO_COUNTS.put("ammo57", 60);
		VPB_AMMO_COUNTS.put("ammo68", 40);
		VPB_AMMO_COUNTS.put("ammo762", 60);
		VPB_AMMO_COUNTS.put("ammo762x51", 48);
		VPB_AMMO_COUNTS.put("ammo9mm", 60);
		VPB_AMMO_COUNTS.put("ammolasercharge", 16);
		VPB_AMMO_COUNTS.put("at4_rocket", 2);
		VPB_AMMO_COUNTS.put("grenade20mm", 8);
		VPB_AMMO_COUNTS.put("grenade40mm", 6);
		VPB_AMMO_COUNTS.put("javelin_rocket", 2);
		VPB_AMMO_COUNTS.put("smaw_rocket", 2);
	}

	private static LootSet gun(String gunId, String ammoId) {
		LootSet set = new LootSet(List.of(
			new LootEntry("pointblank:" + gunId, 1, "pointblank"),
			new LootEntry("pointblank:" + ammoId, VPB_AMMO_COUNTS.getOrDefault(ammoId, 60), "pointblank")
		), "pointblank").tag("gun:" + gunId, Kind.GUN);
		if (EPIC_GUNS.contains(gunId)) set.forcedRarity = Rarity.EPIC;
		else if (RARE_GUNS.contains(gunId)) set.forcedRarity = Rarity.RARE;
		return set;
	}

	private static LootSet ammo(String ammoId, int count) {
		return new LootSet(List.of(
			new LootEntry("pointblank:" + ammoId, count, "pointblank")
		), "pointblank").tag("ammo:" + ammoId, Kind.AMMO);
	}

	private static LootSet attachment(String attachmentId) {
		return new LootSet(List.of(
			new LootEntry("pointblank:" + attachmentId, 1, "pointblank")
		), "pointblank").tag("attachment:" + attachmentId, Kind.ATTACHMENT);
	}

	private static LootSet misc(String miscId) {
		return new LootSet(List.of(
			new LootEntry("pointblank:" + miscId, 1, "pointblank")
		), "pointblank").tag("misc:" + miscId, Kind.MISC);
	}

	private static LootSet vpbBlock(String blockId) {
		return new LootSet(List.of(
			new LootEntry("pointblank:" + blockId, 1, "pointblank")
		), "pointblank").tag("vpbblock:" + blockId, Kind.VPB_BLOCK);
	}

	private static LootSet vanilla(String itemId, int count, String overrideRarity) {
		LootSet set = new LootSet(List.of(
			new LootEntry("minecraft:" + itemId, count, null)
		), null).tag("vanilla:" + itemId, Kind.VANILLA);
		set.forcedRarity = overrideRarity != null ? Rarity.valueOf(overrideRarity) : null;
		return set;
	}

	static {
		// ---------- Guns (61, all from pointblank) ----------
		LOOT_TABLE.add(gun("aa12", "ammo12gauge"));
		LOOT_TABLE.add(gun("ak12", "ammo545"));
		LOOT_TABLE.add(gun("ak47", "ammo762"));
		LOOT_TABLE.add(gun("ak74", "ammo545"));
		LOOT_TABLE.add(gun("an94", "ammo545"));
		LOOT_TABLE.add(gun("ar57", "ammo57"));
		LOOT_TABLE.add(gun("at4", "at4_rocket"));
		LOOT_TABLE.add(gun("aug", "ammo556"));
		LOOT_TABLE.add(gun("aughbar", "ammo556"));
		LOOT_TABLE.add(gun("ballista", "ammo338lapua"));
		LOOT_TABLE.add(gun("c14", "ammo338lapua"));
		LOOT_TABLE.add(gun("citoricxs", "ammo12gauge"));
		LOOT_TABLE.add(gun("deserteagle", "ammo50ae"));
		LOOT_TABLE.add(gun("g3", "ammo762x51"));
		LOOT_TABLE.add(gun("g36c", "ammo556"));
		LOOT_TABLE.add(gun("g36k", "ammo556"));
		LOOT_TABLE.add(gun("g41", "ammo556"));
		LOOT_TABLE.add(gun("glock17", "ammo9mm"));
		LOOT_TABLE.add(gun("glock18", "ammo9mm"));
		LOOT_TABLE.add(gun("gm6lynx", "ammo50bmg"));
		LOOT_TABLE.add(gun("hk416", "ammo556"));
		LOOT_TABLE.add(gun("hs12", "ammo12gauge"));
		LOOT_TABLE.add(gun("javelin", "javelin_rocket"));
		LOOT_TABLE.add(gun("l96a1", "ammo338lapua"));
		LOOT_TABLE.add(gun("lamg", "ammo556"));
		LOOT_TABLE.add(gun("m1014", "ammo12gauge"));
		LOOT_TABLE.add(gun("m134minigun", "ammo762x51"));
		LOOT_TABLE.add(gun("m16a1", "ammo556"));
		LOOT_TABLE.add(gun("m1911a1", "ammo45acp"));
		LOOT_TABLE.add(gun("m249", "ammo556"));
		LOOT_TABLE.add(gun("m32mgl", "grenade40mm"));
		LOOT_TABLE.add(gun("m4a1", "ammo556"));
		LOOT_TABLE.add(gun("m4a1mod1", "ammo556"));
		LOOT_TABLE.add(gun("m4sopmodii", "ammo556"));
		LOOT_TABLE.add(gun("m590", "ammo12gauge"));
		LOOT_TABLE.add(gun("m870", "ammo12gauge"));
		LOOT_TABLE.add(gun("m9", "ammo9mm"));
		LOOT_TABLE.add(gun("m950", "ammo9mm"));
		LOOT_TABLE.add(gun("mk14ebr", "ammo762x51"));
		LOOT_TABLE.add(gun("mk48", "ammo762x51"));
		LOOT_TABLE.add(gun("mp5", "ammo9mm"));
		LOOT_TABLE.add(gun("mp7", "ammo46"));
		LOOT_TABLE.add(gun("p30l", "ammo9mm"));
		LOOT_TABLE.add(gun("p90", "ammo57"));
		LOOT_TABLE.add(gun("rhino", "ammo357"));
		LOOT_TABLE.add(gun("ro635", "ammo9mm"));
		LOOT_TABLE.add(gun("scarl", "ammo556"));
		LOOT_TABLE.add(gun("sl8", "ammo556"));
		LOOT_TABLE.add(gun("smaw", "smaw_rocket"));
		LOOT_TABLE.add(gun("spas12", "ammo12gauge"));
		LOOT_TABLE.add(gun("star15", "ammo556"));
		LOOT_TABLE.add(gun("tmp", "ammo9mm"));
		LOOT_TABLE.add(gun("tti_viper", "ammo45acp"));
		LOOT_TABLE.add(gun("uar10", "ammo762x51"));
		LOOT_TABLE.add(gun("ump45", "ammo45acp"));
		LOOT_TABLE.add(gun("usp45", "ammo45acp"));
		LOOT_TABLE.add(gun("vector", "ammo45acp"));
		LOOT_TABLE.add(gun("wa2000", "ammo762x51"));
		LOOT_TABLE.add(gun("xm29", "ammo556"));
		LOOT_TABLE.add(gun("xm3", "ammo762x51"));
		LOOT_TABLE.add(gun("xm7", "ammo68"));

		// ---------- Attachments (50) ----------
		LOOT_TABLE.add(attachment("acog"));
		LOOT_TABLE.add(attachment("aimpoint"));
		LOOT_TABLE.add(attachment("aimpoint_t2"));
		LOOT_TABLE.add(attachment("ak_romgrip"));
		LOOT_TABLE.add(attachment("ak_suppressor"));
		LOOT_TABLE.add(attachment("ar_muzzlebrake"));
		LOOT_TABLE.add(attachment("ar_suppressor"));
		LOOT_TABLE.add(attachment("ar_suppressor_tan"));
		LOOT_TABLE.add(attachment("cantedrail"));
		LOOT_TABLE.add(attachment("delta"));
		LOOT_TABLE.add(attachment("drake_scope"));
		LOOT_TABLE.add(attachment("eaglescope"));
		LOOT_TABLE.add(attachment("fn40"));
		LOOT_TABLE.add(attachment("foregrip"));
		LOOT_TABLE.add(attachment("foregrip_tan"));
		LOOT_TABLE.add(attachment("glockstock"));
		LOOT_TABLE.add(attachment("gp25"));
		LOOT_TABLE.add(attachment("hamr"));
		LOOT_TABLE.add(attachment("hawk_scope"));
		LOOT_TABLE.add(attachment("heragrip"));
		LOOT_TABLE.add(attachment("hi_red"));
		LOOT_TABLE.add(attachment("hi_red_zoom"));
		LOOT_TABLE.add(attachment("holographic"));
		LOOT_TABLE.add(attachment("holographic558"));
		LOOT_TABLE.add(attachment("holographic_em"));
		LOOT_TABLE.add(attachment("hp_suppressor"));
		LOOT_TABLE.add(attachment("m16a3kit"));
		LOOT_TABLE.add(attachment("m203launcher"));
		LOOT_TABLE.add(attachment("m870modshotgun"));
		LOOT_TABLE.add(attachment("m9_stock"));
		LOOT_TABLE.add(attachment("moa"));
		LOOT_TABLE.add(attachment("moa_hg"));
		LOOT_TABLE.add(attachment("operatorreflex"));
		LOOT_TABLE.add(attachment("precision_scope"));
		LOOT_TABLE.add(attachment("rf_suppressor"));
		LOOT_TABLE.add(attachment("rspec"));
		LOOT_TABLE.add(attachment("scarl_iss"));
		LOOT_TABLE.add(attachment("sg_suppressor"));
		LOOT_TABLE.add(attachment("shortgrip"));
		LOOT_TABLE.add(attachment("smg_muzzlebrake"));
		LOOT_TABLE.add(attachment("smg_suppressor"));
		LOOT_TABLE.add(attachment("spear"));
		LOOT_TABLE.add(attachment("spearblack"));
		LOOT_TABLE.add(attachment("specter"));
		LOOT_TABLE.add(attachment("srs"));
		LOOT_TABLE.add(attachment("star15mod3receiver"));
		LOOT_TABLE.add(attachment("stubbygriptan"));
		LOOT_TABLE.add(attachment("ulg99cannon"));
		LOOT_TABLE.add(attachment("wolf_scope"));
		LOOT_TABLE.add(attachment("xm7_suppressor"));

		// ---------- Misc (4) ----------
		LOOT_TABLE.add(misc("guninternals"));
		LOOT_TABLE.add(misc("gunmetal_mesh"));
		LOOT_TABLE.add(misc("gunmetal_nugget"));
		LOOT_TABLE.add(misc("processor"));

		// ---------- VPB blocks (2) ----------
		LOOT_TABLE.add(vpbBlock("printer"));
		LOOT_TABLE.add(vpbBlock("workstation"));

		// ---------- Vanilla (fallback pool) ----------
		LOOT_TABLE.add(vanilla("apple", 6, "COMMON"));
		LOOT_TABLE.add(vanilla("bread", 6, "COMMON"));
		LOOT_TABLE.add(vanilla("carrot", 8, "COMMON"));
		LOOT_TABLE.add(vanilla("potato", 8, "COMMON"));
		LOOT_TABLE.add(vanilla("beetroot", 8, "COMMON"));
		LOOT_TABLE.add(vanilla("wheat", 12, "COMMON"));
		LOOT_TABLE.add(vanilla("sugar", 12, "COMMON"));
		LOOT_TABLE.add(vanilla("cookie", 8, "COMMON"));
		LOOT_TABLE.add(vanilla("sweet_berries", 10, "COMMON"));
		LOOT_TABLE.add(vanilla("pumpkin_pie", 4, "COMMON"));
		LOOT_TABLE.add(vanilla("oak_log", 16, "COMMON"));
		LOOT_TABLE.add(vanilla("crafting_table", 4, "COMMON"));
		LOOT_TABLE.add(vanilla("torch", 24, "COMMON"));
		LOOT_TABLE.add(vanilla("white_wool", 16, "COMMON"));
		LOOT_TABLE.add(vanilla("string", 12, "COMMON"));
		LOOT_TABLE.add(vanilla("feather", 12, "COMMON"));
		LOOT_TABLE.add(vanilla("leather", 8, "COMMON"));
		LOOT_TABLE.add(vanilla("bone", 8, "COMMON"));
		LOOT_TABLE.add(vanilla("coal", 16, "COMMON"));
		LOOT_TABLE.add(vanilla("raw_iron", 8, "COMMON"));
		LOOT_TABLE.add(vanilla("raw_copper", 12, "COMMON"));
		LOOT_TABLE.add(vanilla("gunpowder", 8, "COMMON"));
		LOOT_TABLE.add(vanilla("slime_ball", 6, "COMMON"));
		LOOT_TABLE.add(vanilla("arrow", 24, "COMMON"));
		LOOT_TABLE.add(vanilla("hay_block", 8, "COMMON"));
		LOOT_TABLE.add(vanilla("glowstone", 6, "COMMON"));
		LOOT_TABLE.add(vanilla("obsidian", 8, "COMMON"));

		LOOT_TABLE.add(vanilla("iron_ingot", 8, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("gold_ingot", 6, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("copper_ingot", 12, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("redstone", 16, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("lapis_lazuli", 12, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("quartz", 12, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("amethyst_shard", 8, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("cooked_beef", 6, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("cooked_porkchop", 6, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("cooked_mutton", 6, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("cooked_chicken", 6, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("golden_carrot", 4, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("honey_bottle", 4, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("cake", 3, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("iron_block", 4, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("blaze_rod", 4, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("ghast_tear", 3, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("ender_pearl", 4, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("name_tag", 3, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("saddle", 2, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("lead", 4, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("compass", 3, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("clock", 3, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("fishing_rod", 2, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("flint_and_steel", 2, "UNCOMMON"));
		LOOT_TABLE.add(vanilla("shears", 3, "UNCOMMON"));

		LOOT_TABLE.add(vanilla("iron_sword", 1, "RARE"));
		LOOT_TABLE.add(vanilla("iron_pickaxe", 1, "RARE"));
		LOOT_TABLE.add(vanilla("iron_helmet", 1, "RARE"));
		LOOT_TABLE.add(vanilla("iron_chestplate", 1, "RARE"));
		LOOT_TABLE.add(vanilla("bow", 1, "RARE"));
		LOOT_TABLE.add(vanilla("crossbow", 1, "RARE"));
		LOOT_TABLE.add(vanilla("shield", 1, "RARE"));
		LOOT_TABLE.add(vanilla("golden_helmet", 1, "RARE"));
		LOOT_TABLE.add(vanilla("golden_sword", 1, "RARE"));
		LOOT_TABLE.add(vanilla("gold_block", 3, "RARE"));
		LOOT_TABLE.add(vanilla("golden_apple", 2, "RARE"));
		LOOT_TABLE.add(vanilla("experience_bottle", 8, "RARE"));
		LOOT_TABLE.add(vanilla("ender_eye", 3, "RARE"));
		LOOT_TABLE.add(vanilla("spyglass", 1, "RARE"));
		LOOT_TABLE.add(vanilla("music_disc_cat", 1, "RARE"));
		LOOT_TABLE.add(vanilla("firework_rocket", 16, "RARE"));
		LOOT_TABLE.add(vanilla("tnt", 8, "RARE"));
		LOOT_TABLE.add(vanilla("anvil", 1, "EPIC"));
		LOOT_TABLE.add(vanilla("enchanting_table", 1, "EPIC"));

		LOOT_TABLE.add(vanilla("diamond", 4, "EPIC"));
		LOOT_TABLE.add(vanilla("emerald", 6, "EPIC"));
		LOOT_TABLE.add(vanilla("diamond_block", 2, "EPIC"));
		LOOT_TABLE.add(vanilla("emerald_block", 2, "EPIC"));
		LOOT_TABLE.add(vanilla("diamond_sword", 1, "EPIC"));
		LOOT_TABLE.add(vanilla("diamond_pickaxe", 1, "EPIC"));
		LOOT_TABLE.add(vanilla("diamond_axe", 1, "EPIC"));
		LOOT_TABLE.add(vanilla("diamond_chestplate", 1, "EPIC"));
		LOOT_TABLE.add(vanilla("enchanted_book", 1, "EPIC"));
		LOOT_TABLE.add(vanilla("enchanted_golden_apple", 1, "EPIC"));
		LOOT_TABLE.add(vanilla("trident", 1, "EPIC"));
		LOOT_TABLE.add(vanilla("elytra", 1, "EPIC"));
		LOOT_TABLE.add(vanilla("totem_of_undying", 1, "EPIC"));
		LOOT_TABLE.add(vanilla("shulker_box", 1, "EPIC"));
		LOOT_TABLE.add(vanilla("netherite_ingot", 1, "EPIC"));
		LOOT_TABLE.add(vanilla("netherite_block", 1, "EPIC"));
		LOOT_TABLE.add(vanilla("netherite_sword", 1, "LEGENDARY"));
		LOOT_TABLE.add(vanilla("netherite_pickaxe", 1, "LEGENDARY"));
		LOOT_TABLE.add(vanilla("nether_star", 1, "LEGENDARY"));
		LOOT_TABLE.add(vanilla("dragon_egg", 1, "LEGENDARY"));
		LOOT_TABLE.add(vanilla("echo_shard", 1, "LEGENDARY"));
		LOOT_TABLE.add(vanilla("recovery_compass", 1, "LEGENDARY"));
	}

	public static synchronized void rebuildCache() {
		CACHE = buildSnapshot();
	}

	public static int cachedSetCount() {
		return snapshot().all.size();
	}

	public static Map<Rarity, Integer> rarityDistribution() {
		Snapshot snapshot = snapshot();
		Map<Rarity, Integer> distribution = new EnumMap<>(Rarity.class);
		for (Rarity rarity : Rarity.ORDERED) {
			distribution.put(rarity, snapshot.bucket(rarity).size());
		}
		return distribution;
	}

	public static List<String> keys(@Nullable Rarity rarity) {
		Snapshot snapshot = snapshot();
		List<String> result = new ArrayList<>();
		if (rarity == null) {
			for (LootSet set : snapshot.all) {
				if (set.key != null) result.add(set.key);
			}
		} else {
			for (LootSet set : snapshot.bucket(rarity)) {
				if (set.key != null) result.add(set.key);
			}
		}
		return result;
	}

	public static void giveTo(ServerPlayer player, int sets) {
		if (player == null) return;
		dropSets(player.level(), player.blockPosition(), player, sets);
	}

	public static void dropSets(Level level, BlockPos pos, @Nullable ServerPlayer player, int sets) {
		if (level.isClientSide()) return;
		Snapshot snapshot = snapshot();
		if (snapshot.all.isEmpty()) return;
		RandomSource random = level.random;
		double scatter = Math.max(0.0D, LuckyBlockConfig.doubleOf(LuckyBlockConfig.SCATTER_RADIUS));
		List<LootSet> chosen = pickDistinct(snapshot, random, Math.max(1, sets));
		for (LootSet set : chosen) {
			for (LootEntry entry : set.entries) {
				spawnItem(level, pos, entry, scatter);
			}
		}
		if (player != null) {
			awardDropAdvancements(player, chosen);
		}
	}

	private static List<LootSet> pickDistinct(Snapshot snapshot, RandomSource random, int wanted) {
		List<LootSet> chosen = new ArrayList<>();
		int attempts = 0;
		int maxAttempts = Math.max(8, wanted * 8);
		while (chosen.size() < wanted && attempts < maxAttempts) {
			attempts++;
			LootSet candidate = pick(snapshot, random, -1);
			if (candidate == null) break;
			boolean duplicate = false;
			for (LootSet picked : chosen) {
				if (picked == candidate) {
					duplicate = true;
					break;
				}
			}
			if (!duplicate) chosen.add(candidate);
			if (chosen.size() >= snapshot.all.size()) break;
		}
		return chosen;
	}

	private static Snapshot snapshot() {
		Snapshot current = CACHE;
		if (current == null) {
			rebuildCache();
			current = CACHE;
		}
		return current;
	}

	private static Snapshot buildSnapshot() {
		Map<Rarity, List<LootSet>> buckets = new EnumMap<>(Rarity.class);
		for (Rarity rarity : Rarity.ORDERED) {
			buckets.put(rarity, new ArrayList<>());
		}
		boolean vanillaEnabled = LuckyBlockConfig.boolOf(LuckyBlockConfig.VANILLA_ITEMS_ENABLED);
		List<LootSet> available = new ArrayList<>();
		for (LootSet set : LOOT_TABLE) {
			if (!set.isAvailable()) continue;
			if (!vanillaEnabled && set.kind == Kind.VANILLA) continue;
			Rarity rarity = classify(set);
			set.rarity = rarity;
			available.add(set);
			buckets.get(rarity).add(set);
		}
		Map<Rarity, List<LootSet>> frozen = new EnumMap<>(Rarity.class);
		for (Rarity rarity : Rarity.ORDERED) {
			frozen.put(rarity, List.copyOf(buckets.get(rarity)));
		}
		int vanillaWeight = vanillaEnabled ? LuckyBlockConfig.intOf(LuckyBlockConfig.VANILLA_WEIGHT) : 0;
		return new Snapshot(List.copyOf(available), frozen, readTierChances(), readTierWeights(), readDropChances(), vanillaWeight);
	}

	private static Rarity classify(LootSet set) {
		Rarity override = overrideFor(set);
		if (override != null) return override;
		if (set.forcedRarity != null) return set.forcedRarity;
		Kind kind = set.kind;
		if (kind == null) return Rarity.COMMON;
		switch (kind) {
			case GUN:
				return fallback(LuckyBlockConfig.enumOf(LuckyBlockConfig.GUN_RARITY));
			case GUN_WITH_ATTACHMENT:
				return fallback(LuckyBlockConfig.enumOf(LuckyBlockConfig.GUN_WITH_ATTACHMENT_RARITY));
			case AMMO:
				return fallback(LuckyBlockConfig.enumOf(LuckyBlockConfig.AMMO_RARITY));
			case ATTACHMENT:
				return fallback(LuckyBlockConfig.enumOf(LuckyBlockConfig.ATTACHMENT_RARITY));
			case MISC:
				return fallback(LuckyBlockConfig.enumOf(LuckyBlockConfig.MISC_RARITY));
			case VPB_BLOCK:
				return fallback(LuckyBlockConfig.enumOf(LuckyBlockConfig.VPB_BLOCK_RARITY));
			case VANILLA:
			default:
				return Rarity.COMMON;
		}
	}

	private static Rarity fallback(Rarity rarity) {
		return rarity != null ? rarity : Rarity.COMMON;
	}

	private static Rarity overrideFor(LootSet set) {
		if (set.key == null) return null;
		List<String> overrides = LuckyBlockConfig.listOf(LuckyBlockConfig.ID_OVERRIDES);
		for (String line : overrides) {
			if (line == null) continue;
			int split = line.indexOf('=');
			if (split <= 0 || split >= line.length() - 1) continue;
			String rawKey = line.substring(0, split).trim();
			if (!matchesKey(rawKey, set.key)) continue;
			String name = line.substring(split + 1).trim().toUpperCase(Locale.ROOT);
			try {
				Rarity parsed = Rarity.valueOf(name);
				if (parsed != null) return parsed;
			} catch (IllegalArgumentException ignored) {
			}
		}
		return null;
	}

	private static boolean matchesKey(String overrideKey, String setKey) {
		if (overrideKey.equals(setKey)) return true;
		String bare = overrideKey;
		if (bare.startsWith("pointblank:")) bare = bare.substring(11);
		else if (bare.startsWith("minecraft:")) bare = bare.substring(10);
		if (bare.indexOf(':') >= 0) return false;
		int colon = setKey.indexOf(':');
		String id = colon >= 0 ? setKey.substring(colon + 1) : setKey;
		return bare.equals(id);
	}

	private static int[] readDropChances() {
		int[] result = DEFAULT_DROP_CHANCES.clone();
		List<Integer> raw = LuckyBlockConfig.listOf(LuckyBlockConfig.DROP_CHANCES);
		if (raw.size() != result.length) return DEFAULT_DROP_CHANCES.clone();
		int sum = 0;
		for (int i = 0; i < result.length; i++) {
			Integer value = raw.get(i);
			if (value == null || value < 0) return DEFAULT_DROP_CHANCES.clone();
			result[i] = value;
			sum += value;
		}
		return sum > 0 ? result : DEFAULT_DROP_CHANCES.clone();
	}

	private static int rollDropCount(Snapshot snapshot, RandomSource random) {
		int[] chances = snapshot.dropChances;
		int total = 0;
		for (int chance : chances) total += chance;
		if (total <= 0) return 1;
		int roll = random.nextInt(total);
		for (int i = 0; i < chances.length; i++) {
			if (roll < chances[i]) return i;
			roll -= chances[i];
		}
		return 0;
	}

	private static int[] readTierChances() {
		int[] result = DEFAULT_TIER_CHANCES.clone();
		List<Integer> raw = LuckyBlockConfig.listOf(LuckyBlockConfig.TIER_CHANCES);
		if (raw.size() != result.length) return DEFAULT_TIER_CHANCES.clone();
		int sum = 0;
		for (int i = 0; i < result.length; i++) {
			Integer value = raw.get(i);
			if (value == null || value < 0) return DEFAULT_TIER_CHANCES.clone();
			result[i] = value;
			sum += value;
		}
		return sum > 0 ? result : DEFAULT_TIER_CHANCES.clone();
	}

	private static int[][] readTierWeights() {
		int[][] result = new int[DEFAULT_TIER_WEIGHTS.length][];
		result[0] = readWeights(LuckyBlockConfig.listOf(LuckyBlockConfig.TIER1_WEIGHTS), DEFAULT_TIER_WEIGHTS[0]);
		result[1] = readWeights(LuckyBlockConfig.listOf(LuckyBlockConfig.TIER2_WEIGHTS), DEFAULT_TIER_WEIGHTS[1]);
		result[2] = readWeights(LuckyBlockConfig.listOf(LuckyBlockConfig.TIER3_WEIGHTS), DEFAULT_TIER_WEIGHTS[2]);
		result[3] = readWeights(LuckyBlockConfig.listOf(LuckyBlockConfig.TIER4_WEIGHTS), DEFAULT_TIER_WEIGHTS[3]);
		return result;
	}

	private static int[] readWeights(List<Integer> raw, int[] defaults) {
		int[] result = defaults.clone();
		if (raw.size() != result.length) return defaults.clone();
		for (int i = 0; i < result.length; i++) {
			Integer value = raw.get(i);
			if (value == null || value < 0) return defaults.clone();
			result[i] = value;
		}
		return result;
	}

	private static int pickTier(Snapshot snapshot, RandomSource random) {
		int[] chances = snapshot.tierChances;
		int total = 0;
		for (int chance : chances) total += chance;
		if (total <= 0) return random.nextInt(chances.length);
		int roll = random.nextInt(total);
		for (int i = 0; i < chances.length; i++) {
			if (roll < chances[i]) return i;
			roll -= chances[i];
		}
		return 0;
	}

	private static List<LootSet> vanillaPool(Snapshot snapshot, Rarity rarity) {
		List<LootSet> bucket = snapshot.bucket(rarity);
		List<LootSet> result = new ArrayList<>();
		for (LootSet set : bucket) {
			if (set.kind == Kind.VANILLA) result.add(set);
		}
		return result;
	}

	private static LootSet pick(Snapshot snapshot, RandomSource random, int forcedTier) {
		if (snapshot.all.isEmpty()) return null;
		int tier = forcedTier >= 0 && forcedTier < snapshot.tierWeights.length ? forcedTier : pickTier(snapshot, random);
		int[] weights = snapshot.tierWeights[tier];
		int availableWeight = 0;
		for (int i = 0; i < weights.length; i++) {
			if (weights[i] > 0 && !snapshot.bucket(Rarity.ORDERED[i]).isEmpty()) availableWeight += weights[i];
		}
		if (availableWeight > 0) {
			int vanillaRoll = snapshot.vanillaWeight;
			boolean wantVanilla = false;
			if (vanillaRoll > 0) {
				wantVanilla = random.nextInt(100) < vanillaRoll;
			}
			List<LootSet> pool = wantVanilla ? vanillaPool(snapshot, Rarity.ORDERED[tier]) : null;
			if (pool != null && !pool.isEmpty()) {
				return pool.get(random.nextInt(pool.size()));
			}
			int roll = random.nextInt(availableWeight);
			for (int i = 0; i < weights.length; i++) {
				List<LootSet> bucket = snapshot.bucket(Rarity.ORDERED[i]);
				if (weights[i] <= 0 || bucket.isEmpty()) continue;
				if (roll < weights[i]) return bucket.get(random.nextInt(bucket.size()));
				roll -= weights[i];
			}
		}
		for (Rarity rarity : Rarity.ORDERED) {
			List<LootSet> bucket = snapshot.bucket(rarity);
			if (!bucket.isEmpty()) return bucket.get(random.nextInt(bucket.size()));
		}
		return snapshot.all.get(random.nextInt(snapshot.all.size()));
	}

	public static void dropRandomGunAndAmmo(Level level, BlockPos pos) {
		dropRandomGunAndAmmo(level, pos, null);
	}

	public static void dropRandomGunAndAmmo(Level level, BlockPos pos, @Nullable ServerPlayer player) {
		if (!LuckyBlockConfig.boolOf(LuckyBlockConfig.DROP_ENABLED)) return;
		if (level.isClientSide()) return;
		Snapshot snapshot = snapshot();
		if (snapshot.all.isEmpty()) return;
		int sets = rollDropCount(snapshot, level.random);
		if (sets <= 0) return;
		dropSets(level, pos, player, Math.min(sets, Math.max(1, LuckyBlockConfig.intOf(LuckyBlockConfig.DROP_SETS_PER_BREAK))));
	}

	public static void dropJackpot(Level level, BlockPos pos) {
		if (level.isClientSide()) return;
		Snapshot snapshot = snapshot();
		if (snapshot.all.isEmpty()) return;
		int sets = Math.max(1, LuckyBlockConfig.intOf(LuckyBlockConfig.JACKPOT_REWARD_SETS));
		int tier = Math.max(1, LuckyBlockConfig.intOf(LuckyBlockConfig.JACKPOT_REWARD_TIER)) - 1;
		double scatter = Math.max(0.5D, LuckyBlockConfig.doubleOf(LuckyBlockConfig.SCATTER_RADIUS));
		for (int i = 0; i < sets; i++) {
			LootSet set = pick(snapshot, level.random, tier);
			if (set == null) break;
			for (LootEntry entry : set.entries) {
				spawnItem(level, pos, entry, scatter);
			}
		}
	}

	private static void awardDropAdvancements(ServerPlayer player, List<LootSet> chosen) {
		boolean gun = false;
		boolean epic = false;
		for (LootSet set : chosen) {
			if (set.kind == Kind.GUN || set.kind == Kind.GUN_WITH_ATTACHMENT) gun = true;
			Rarity rarity = set.rarity;
			if (rarity != null && rarity.index() >= Rarity.EPIC.index()) epic = true;
		}
		if (gun) LuckyAdvancements.award(player, "first_gun");
		if (epic) LuckyAdvancements.award(player, "first_epic");
	}

	private static void spawnItem(Level level, BlockPos pos, LootEntry entry, double scatter) {
		spawnItem(level, pos, entry.baseItem, entry.count, scatter);
	}

	private static void spawnItem(Level level, BlockPos pos, String itemId, int count, double scatter) {
		ItemStack template = new ItemStack(ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(itemId)));
		if (template.isEmpty()) {
			LuckyblockvpbMod.LOGGER.warn("LuckyBlockVPB: cannot spawn unknown item id '{}' (missing required mod?)", itemId);
			return;
		}
		int max = template.getMaxStackSize();
		if (max <= 0) {
			max = 1;
		}
		int remaining = count;
		while (remaining > 0) {
			int size = Math.min(remaining, max);
			ItemStack stack = template.copy();
			stack.setCount(size);
			double offsetX = 0.0D;
			double offsetZ = 0.0D;
			if (scatter > 0.0D) {
				offsetX = (level.random.nextDouble() * 2.0D - 1.0D) * scatter;
				offsetZ = (level.random.nextDouble() * 2.0D - 1.0D) * scatter;
			}
			ItemEntity itemEntity = new ItemEntity(level, pos.getX() + 0.5D + offsetX, pos.getY() + 0.5D, pos.getZ() + 0.5D + offsetZ, stack);
			level.addFreshEntity(itemEntity);
			remaining -= size;
		}
	}

	private LuckyBlockLoot() {
	}
}
