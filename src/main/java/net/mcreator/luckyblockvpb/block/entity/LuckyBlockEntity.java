package net.mcreator.luckyblockvpb.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.mcreator.luckyblockvpb.init.LuckyBlockEntityTypes;
import net.mcreator.luckyblockvpb.init.LuckyblockvpbModBlocks;

public class LuckyBlockEntity extends BlockEntity {
	private ItemStack renderStack = ItemStack.EMPTY;

	public LuckyBlockEntity(BlockPos pos, BlockState state) {
		super(LuckyBlockEntityTypes.LUCKY_BLOCK.get(), pos, state);
	}

	public ItemStack getRenderStack() {
		if (renderStack.isEmpty()) {
			renderStack = new ItemStack(LuckyblockvpbModBlocks.LUCKY_BLOCK_VPB.get().asItem());
		}
		return renderStack;
	}
}
