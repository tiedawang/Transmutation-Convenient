package com.transmutationconvenient.branch.peandcabranch.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import moze_intel.projecte.gameObjs.block_entities.InterdictionTorchBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.phys.AABB;

/**
 * 禁止火把方塊的排斥範圍線框。
 *
 * <p>ProjectE 的 {@code InterdictionTorchBlockEntity#tick} 用
 * {@code new AABB(pos.offset(-8, -8, -8), pos.offset(8, 8, 8))} 當排斥範圍；
 * 這裡畫同一個 AABB。方塊實體渲染器的 {@link PoseStack} 已經平移到方塊座標，
 * 所以線框用相對於方塊的 {@code -8..8} 表示。
 *
 * <p>只有原版 F3+B 的碰撞箱顯示開啟時才畫，關閉時完全不產生頂點。
 */
public final class InterdictionTorchRangeRenderer
		implements BlockEntityRenderer<InterdictionTorchBlockEntity> {

	/** 與 ProjectE 方塊形式完全相同的範圍。 */
	private static final AABB BLOCK_RANGE = new AABB(-8.0D, -8.0D, -8.0D, 8.0D, 8.0D, 8.0D);

	private static final float RED = 0.25F;
	private static final float GREEN = 0.55F;
	private static final float BLUE = 1.0F;
	private static final float ALPHA = 1.0F;

	/** 範圍向方塊外延伸 8 格，因此相機在 64 格外的邊緣仍可能看得到線框。 */
	private static final int VIEW_DISTANCE = 80;

	/** 原版 F3+B 的碰撞箱顯示是否開啟。 */
	public static boolean hitBoxesVisible() {
		return Minecraft.getInstance().getEntityRenderDispatcher().shouldRenderHitBoxes();
	}

	/** 在目前 pose 的座標系畫一個藍色線框；呼叫端負責設定座標與 flush。 */
	public static void draw(PoseStack poseStack, MultiBufferSource bufferSource, AABB range) {
		VertexConsumer consumer = bufferSource.getBuffer(RenderType.lines());
		LevelRenderer.renderLineBox(poseStack, consumer, range, RED, GREEN, BLUE, ALPHA);
	}

	@Override
	public void render(InterdictionTorchBlockEntity blockEntity, float partialTick,
			PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
		if (!hitBoxesVisible()) {
			return;
		}
		draw(poseStack, bufferSource, BLOCK_RANGE);
	}

	@Override
	public int getViewDistance() {
		return VIEW_DISTANCE;
	}
}
