/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.luckyblockvpb.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;

import net.mcreator.luckyblockvpb.LuckyblockvpbMod;

public class LuckyblockvpbModTabs {
	/** Modid of Lucky Block TACZ, which owns the shared creative tab when present. */
	public static final String LEAD_MODID = "luckyblocktacz";
	/** Tab path registered by Lucky Block TACZ in its own namespace. */
	public static final String LEAD_TAB_PATH = "lucky_block_tacz_tab";

	public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LuckyblockvpbMod.MODID);
	public static final RegistryObject<CreativeModeTab> LUCKY_BLOCK_VPB_TAB = REGISTRY.register("lucky_block_vpb_tab",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.luckyblockvpb.lucky_block_vpb_tab")).icon(() -> new ItemStack(LuckyblockvpbModBlocks.LUCKY_BLOCK_VPB.get())).displayItems((parameters, tabData) -> {
				tabData.accept(LuckyblockvpbModBlocks.LUCKY_BLOCK_VPB.get().asItem());
			}).build());

	/**
	 * True when Lucky Block TACZ is installed: it keeps its tab and we append our
	 * item to it instead of registering a second tab.
	 */
	public static boolean leadTabPresent() {
		try {
			return net.minecraftforge.fml.ModList.get() != null
					&& net.minecraftforge.fml.ModList.get().isLoaded(LEAD_MODID);
		} catch (Throwable ignored) {
			return false;
		}
	}

	/** True when the event targets {@code luckyblocktacz:lucky_block_tacz_tab}. */
	public static boolean isLeadCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event == null || event.getTabKey() == null) return false;
		return LEAD_MODID.equals(event.getTabKey().location().getNamespace())
				&& LEAD_TAB_PATH.equals(event.getTabKey().location().getPath());
	}
}
