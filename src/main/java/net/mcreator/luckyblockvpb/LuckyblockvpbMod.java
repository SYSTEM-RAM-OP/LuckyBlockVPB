package net.mcreator.luckyblockvpb;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.IEventBus;

import net.mcreator.luckyblockvpb.init.LuckyblockvpbModTabs;
import net.mcreator.luckyblockvpb.init.LuckyblockvpbModItems;
import net.mcreator.luckyblockvpb.init.LuckyblockvpbModBlocks;
import net.mcreator.luckyblockvpb.init.LuckyBlockEntityTypes;
import net.mcreator.luckyblockvpb.config.LuckyBlockConfig;

/**
 * Forge 1.20.1 entry point for [VPB] Lucky Block VPB.
 * Wires the DeferredRegisters onto the mod event bus and registers the common
 * config spec.
 *
 * <p>Creative tab sharing: when Lucky Block TACZ is installed it keeps the
 * shared tab ({@code luckyblocktacz:lucky_block_tacz_tab}) and this mod only
 * appends its lucky block to it. When Lucky Block TACZ is absent this mod
 * registers its own tab.
 */
@Mod(LuckyblockvpbMod.MODID)
public class LuckyblockvpbMod {
	public static final Logger LOGGER = LogManager.getLogger(LuckyblockvpbMod.class);
	public static final String MODID = "luckyblockvpb";

	public LuckyblockvpbMod(FMLJavaModLoadingContext context) {
		net.minecraftforge.fml.ModLoadingContext.get().registerConfig(
				net.minecraftforge.fml.config.ModConfig.Type.COMMON,
				LuckyBlockConfig.SPEC, "luckyblockvpb-common.toml");
		IEventBus bus = context.getModEventBus();
		LuckyblockvpbModBlocks.REGISTRY.register(bus);
		LuckyblockvpbModItems.REGISTRY.register(bus);
		if (LuckyblockvpbModTabs.leadTabPresent()) {
			bus.addListener(this::addToLeadCreativeTab);
		} else {
			LuckyblockvpbModTabs.REGISTRY.register(bus);
		}
		LuckyBlockEntityTypes.REGISTRY.register(bus);
		// [mc:init]
	}

	private void addToLeadCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (!LuckyblockvpbModTabs.isLeadCreativeTab(event)) return;
		event.accept(new ItemStack(LuckyblockvpbModItems.LUCKY_BLOCK_VPB.get()), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
	}
}
