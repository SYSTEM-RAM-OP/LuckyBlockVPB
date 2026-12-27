/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.luckyblockvpb.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.level.block.Block;

import net.mcreator.luckyblockvpb.block.LuckyBlockVpbBlock;
import net.mcreator.luckyblockvpb.LuckyblockvpbMod;

public class LuckyblockvpbModBlocks {
	public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, LuckyblockvpbMod.MODID);
	public static final RegistryObject<Block> LUCKY_BLOCK_VPB;
	static {
		LUCKY_BLOCK_VPB = REGISTRY.register("lucky_block_vpb", LuckyBlockVpbBlock::new);
	}
	// Start of user code block custom blocks
	// End of user code block custom blocks
}
