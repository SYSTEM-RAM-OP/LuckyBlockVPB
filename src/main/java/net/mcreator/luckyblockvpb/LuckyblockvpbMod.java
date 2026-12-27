package net.mcreator.luckyblockvpb;

import com.mojang.logging.LogUtils;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import org.slf4j.Logger;

import net.mcreator.luckyblockvpb.config.LuckyBlockConfig;
import net.mcreator.luckyblockvpb.init.LuckyBlockEntityTypes;
import net.mcreator.luckyblockvpb.init.LuckyblockvpbModBlocks;
import net.mcreator.luckyblockvpb.init.LuckyblockvpbModItems;
import net.mcreator.luckyblockvpb.init.LuckyblockvpbModTabs;

/**
 * NeoForge 1.21.1 entry point for [VPB] Lucky Block.
 *
 * <p>Wires the DeferredRegisters onto the mod event bus and registers the common
 * config spec. No {@code @SubscribeEvent} handler lives on this class, so the
 * {@code NeoForge.EVENT_BUS.register(this)} call is deliberately omitted —
 * registering a subscriber with no {@code @SubscribeEvent} methods throws
 * {@code IllegalArgumentException} at startup.
 *
 * <p>Creative tab sharing: when Lucky Block TACZ is installed it keeps the
 * shared tab ({@code luckyblocktacz:lucky_block_tacz_tab}) and this mod only
 * appends its lucky block to it. When Lucky Block TACZ is absent this mod
 * registers its own tab.
 */
@Mod(LuckyblockvpbMod.MODID)
public class LuckyblockvpbMod {
	public static final String MODID = "luckyblockvpb";
	public static final Logger LOGGER = LogUtils.getLogger();

	public LuckyblockvpbMod(IEventBus modEventBus, ModContainer modContainer) {
		modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, LuckyBlockConfig.SPEC);
		LuckyblockvpbModBlocks.REGISTRY.register(modEventBus);
		LuckyblockvpbModItems.REGISTRY.register(modEventBus);
		if (LuckyblockvpbModTabs.leadTabPresent()) {
			modEventBus.addListener(this::addToLeadCreativeTab);
		} else {
			LuckyblockvpbModTabs.REGISTRY.register(modEventBus);
		}
		LuckyBlockEntityTypes.REGISTRY.register(modEventBus);
	}

	private void addToLeadCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (!LuckyblockvpbModTabs.isLeadCreativeTab(event)) return;
		event.accept(new ItemStack(LuckyblockvpbModItems.LUCKY_BLOCK_VPB.get()), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
	}
}
