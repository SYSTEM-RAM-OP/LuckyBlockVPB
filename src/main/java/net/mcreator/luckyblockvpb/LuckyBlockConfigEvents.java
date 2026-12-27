package net.mcreator.luckyblockvpb;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import net.mcreator.luckyblockvpb.loot.LuckyBlockLoot;

/**
 * Rebuilds the loot cache whenever the common config loads or reloads, so
 * rarity/tier/weight edits take effect without a restart.
 */
@Mod.EventBusSubscriber(modid = LuckyblockvpbMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class LuckyBlockConfigEvents {

	@SubscribeEvent
	public static void onLoading(ModConfigEvent.Loading event) {
		LuckyBlockLoot.rebuildCache();
	}

	@SubscribeEvent
	public static void onReloading(ModConfigEvent.Reloading event) {
		LuckyBlockLoot.rebuildCache();
	}

	private LuckyBlockConfigEvents() {
	}
}
