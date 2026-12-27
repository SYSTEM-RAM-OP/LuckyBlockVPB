package net.mcreator.luckyblockvpb.procedures;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

import net.mcreator.luckyblockvpb.LuckyblockvpbMod;
import net.mcreator.luckyblockvpb.advancement.LuckyAdvancements;
import net.mcreator.luckyblockvpb.jackpot.JackpotTracker;
import net.mcreator.luckyblockvpb.loot.LuckyBlockLoot;

/**
 * Routes lucky-block breaks to the loot engine, advancements and the jackpot
 * tracker. All real work happens here on {@link BlockEvent.BreakEvent}; the
 * block's own destroy hook is intentionally a no-op so drops never double-fire
 * (matching the TACZ version).
 */
@EventBusSubscriber(modid = LuckyblockvpbMod.MODID)
public class LuckyBlockDropProcedure {

	@SubscribeEvent
	public static void onBlockBreak(BlockEvent.BreakEvent event) {
		if (!(event.getLevel() instanceof Level level)) {
			return;
		}
		ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(event.getState().getBlock());
		if (blockId == null || !blockId.toString().equals(LuckyblockvpbMod.MODID + ":lucky_block_vpb")) {
			return;
		}
		ServerPlayer player = event.getPlayer() instanceof ServerPlayer serverPlayer ? serverPlayer : null;
		LuckyBlockLoot.dropRandomGunAndAmmo(level, event.getPos(), player);
		if (player != null) {
			LuckyAdvancements.onLuckyBlockBroken(player);
		}
		if (level instanceof ServerLevel serverLevel) {
			JackpotTracker.onLuckyBlockBroken(serverLevel, event.getPos(), player);
		}
	}

	/** No-op kept for source compatibility with the block-level destroy hook. */
	public static void execute() {
	}

	private LuckyBlockDropProcedure() {
	}
}
