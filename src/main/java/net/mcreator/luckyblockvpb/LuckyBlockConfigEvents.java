package net.mcreator.luckyblockvpb;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;

import net.mcreator.luckyblockvpb.config.LuckyBlockConfig;
import net.mcreator.luckyblockvpb.loot.LuckyBlockLoot;

@EventBusSubscriber(modid = LuckyblockvpbMod.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class LuckyBlockConfigEvents {
	@SubscribeEvent
	public static void onLoading(ModConfigEvent.Loading event) {
		handle(event);
	}

	@SubscribeEvent
	public static void onReloading(ModConfigEvent.Reloading event) {
		handle(event);
	}

	private static void handle(ModConfigEvent event) {
		if (event.getConfig().getSpec() != LuckyBlockConfig.SPEC)
			return;
		LuckyBlockLoot.rebuildCache();
	}

	private LuckyBlockConfigEvents() {
	}
}
