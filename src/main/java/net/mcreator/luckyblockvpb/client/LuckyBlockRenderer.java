package net.mcreator.luckyblockvpb.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.mcreator.luckyblockvpb.block.entity.LuckyBlockEntity;
import net.mcreator.luckyblockvpb.config.LuckyBlockConfig;

/**
 * Renders the lucky-block item floating, bobbing and spinning inside the block.
 * Render toggle/scale/spin/bob come from the common config (see TACZ
 * {@code LuckyBlockRenderer}).
 */
public class LuckyBlockRenderer implements BlockEntityRenderer<LuckyBlockEntity> {
	private final ItemRenderer itemRenderer;

	public LuckyBlockRenderer(ItemRenderer itemRenderer) {
		this.itemRenderer = itemRenderer;
	}

	@Override
	public boolean shouldRender(LuckyBlockEntity be, Vec3 cameraPos) {
		if (!LuckyBlockConfig.boolOf(LuckyBlockConfig.RENDER_ENABLED))
			return false;
		return Vec3.atCenterOf(be.getBlockPos()).closerThan(cameraPos, getViewDistance());
	}

	@Override
	public int getViewDistance() {
		return 256;
	}

	@Override
	public AABB getRenderBoundingBox(LuckyBlockEntity be) {
		return new AABB(be.getBlockPos()).inflate(1.0D);
	}

	@Override
	public void render(LuckyBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
		if (!LuckyBlockConfig.boolOf(LuckyBlockConfig.RENDER_ENABLED))
			return;
		ItemStack stack = be.getRenderStack();
		if (stack.isEmpty())
			return;
		Level level = be.getLevel();
		float time = (level != null ? level.getGameTime() : 0L) + partialTick;
		double spin = Math.max(0.0D, LuckyBlockConfig.doubleOf(LuckyBlockConfig.RENDER_SPIN));
		double scale = Math.max(0.01D, LuckyBlockConfig.doubleOf(LuckyBlockConfig.RENDER_SCALE));
		double bob = Math.max(0.0D, LuckyBlockConfig.doubleOf(LuckyBlockConfig.RENDER_BOB));
		pose.pushPose();
		pose.translate(0.5D, 0.5D + Mth.sin((float) (time * 0.2D)) * (float) bob, 0.5D);
		pose.mulPose(Axis.YP.rotationDegrees((float) ((time * spin) % 360.0D)));
		pose.scale((float) scale, (float) scale, (float) scale);
		itemRenderer.renderStatic(stack, ItemDisplayContext.GROUND, light, overlay, pose, buffers, level, 0);
		pose.popPose();
	}
}
