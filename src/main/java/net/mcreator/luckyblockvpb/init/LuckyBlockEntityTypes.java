package net.mcreator.luckyblockvpb.init;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.world.level.block.entity.BlockEntityType;

import net.mcreator.luckyblockvpb.block.entity.LuckyBlockEntity;
import net.mcreator.luckyblockvpb.LuckyblockvpbMod;

public class LuckyBlockEntityTypes {
	public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, LuckyblockvpbMod.MODID);
	public static final RegistryObject<BlockEntityType<LuckyBlockEntity>> LUCKY_BLOCK = REGISTRY.register("lucky_block_vpb",
			() -> BlockEntityType.Builder.of(LuckyBlockEntity::new, LuckyblockvpbModBlocks.LUCKY_BLOCK_VPB.get()).build(null));
}
