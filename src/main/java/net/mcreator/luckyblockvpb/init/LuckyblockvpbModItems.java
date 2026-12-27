package net.mcreator.luckyblockvpb.init;

import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;

import net.mcreator.luckyblockvpb.LuckyblockvpbMod;

public class LuckyblockvpbModItems {
	public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(Registries.ITEM, LuckyblockvpbMod.MODID);

	public static final DeferredHolder<Item, BlockItem> LUCKY_BLOCK_VPB =
			block(LuckyblockvpbModBlocks.LUCKY_BLOCK_VPB, new Properties().fireResistant());

	private static DeferredHolder<Item, BlockItem> block(
			DeferredHolder<Block, ?> block, Item.Properties properties) {
		return REGISTRY.register(block.getId().getPath(), () -> new BlockItem(block.get(), properties));
	}
}
