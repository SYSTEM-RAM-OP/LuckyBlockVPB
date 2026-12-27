package net.mcreator.luckyblockvpb.block;

import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;

import net.mcreator.luckyblockvpb.block.entity.LuckyBlockEntity;

import java.util.List;

/**
 * The VPB lucky block. Rewires break drops to the loot engine, emits full
 * light and yields no vanilla drops (everything comes from the lucky loot
 * table).
 */
public class LuckyBlockVpbBlock extends Block implements EntityBlock {
	public LuckyBlockVpbBlock() {
		super(BlockBehaviour.Properties.of().sound(SoundType.WOOD).strength(1f, 10f));
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new LuckyBlockEntity(pos, state);
	}

	@Override
	public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
		return 15;
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
		return List.of();
	}

	@Override
	public boolean onDestroyedByPlayer(BlockState blockstate, Level world, BlockPos pos, Player entity, boolean willHarvest, FluidState fluid) {
		boolean retval = super.onDestroyedByPlayer(blockstate, world, pos, entity, willHarvest, fluid);
		// Drops are handled exclusively by the BlockEvent.BreakEvent listener in
		// LuckyBlockDropProcedure; a direct call here would double-drop, so the
		// block-level hook is a no-op (same as the TACZ version).
		return retval;
	}
}
