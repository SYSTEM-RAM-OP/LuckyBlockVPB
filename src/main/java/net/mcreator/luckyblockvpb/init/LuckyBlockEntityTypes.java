package net.mcreator.luckyblockvpb.init;

import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.mcreator.luckyblockvpb.LuckyblockvpbMod;
import net.mcreator.luckyblockvpb.block.entity.LuckyBlockEntity;

public class LuckyBlockEntityTypes {
	public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, LuckyblockvpbMod.MODID);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LuckyBlockEntity>> LUCKY_BLOCK = REGISTRY.register("lucky_block_vpb",
			() -> BlockEntityType.Builder.of(LuckyBlockEntity::new, LuckyblockvpbModBlocks.LUCKY_BLOCK_VPB.get()).build(null));
}
