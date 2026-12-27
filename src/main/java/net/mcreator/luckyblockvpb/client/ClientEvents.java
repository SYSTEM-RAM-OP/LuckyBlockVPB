package net.mcreator.luckyblockvpb.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import net.mcreator.luckyblockvpb.LuckyblockvpbMod;
import net.mcreator.luckyblockvpb.init.LuckyBlockEntityTypes;

@EventBusSubscriber(modid = LuckyblockvpbMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEvents {
	@SubscribeEvent
	public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(LuckyBlockEntityTypes.LUCKY_BLOCK.get(), ctx -> new LuckyBlockRenderer(ctx.getItemRenderer()));
	}

	private ClientEvents() {
	}
}
