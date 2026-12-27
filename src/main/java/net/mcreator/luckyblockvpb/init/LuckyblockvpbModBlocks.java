package net.mcreator.luckyblockvpb.init;

import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;

import net.mcreator.luckyblockvpb.LuckyblockvpbMod;
import net.mcreator.luckyblockvpb.block.LuckyBlockVpbBlock;

public class LuckyblockvpbModBlocks {
	public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(Registries.BLOCK, LuckyblockvpbMod.MODID);
	public static final DeferredHolder<Block, Block> LUCKY_BLOCK_VPB;

	static {
		LUCKY_BLOCK_VPB = REGISTRY.register("lucky_block_vpb", LuckyBlockVpbBlock::new);
	}
}
