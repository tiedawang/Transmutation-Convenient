package com.transmutationconvenient.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.transmutationconvenient.TransmutationConvenientMod;
import com.transmutationconvenient.compat.CurioActions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 禁止火把戴在 Curios 護符槽時，畫出以玩家中心為準的排斥範圍。
 *
 * <p>佩戴版本的範圍與 {@code CuriosCompat.InterdictionTorchCurio} 完全相同：
 * 玩家碰撞箱中心 ±8 格。只在使用者打開 F3+B 碰撞箱顯示時繪製。
 */
@Mod.EventBusSubscriber(modid = TransmutationConvenientMod.MOD_ID, value = Dist.CLIENT,
		bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class InterdictionTorchPlayerRangeRenderer {

	/** 與 CuriosCompat 的 INTERDICTION_RADIUS 相同。 */
	private static final double RADIUS = 8.0D;

	private InterdictionTorchPlayerRangeRenderer() {
	}

	@SubscribeEvent
	public static void onRenderLevel(RenderLevelStageEvent event) {
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null || minecraft.level == null) {
			return;
		}
		if (!InterdictionTorchRangeRenderer.hitBoxesVisible()) {
			return;
		}
		if (!CurioActions.hasInterdictionTorch(player)) {
			return;
		}

		Vec3 center = player.getBoundingBox().getCenter();
		AABB range = new AABB(
				center.x - RADIUS, center.y - RADIUS, center.z - RADIUS,
				center.x + RADIUS, center.y + RADIUS, center.z + RADIUS);

		PoseStack poseStack = event.getPoseStack();
		Vec3 camera = event.getCamera().getPosition();
		poseStack.pushPose();
		poseStack.translate(-camera.x, -camera.y, -camera.z);

		MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
		InterdictionTorchRangeRenderer.draw(poseStack, bufferSource, range);
		bufferSource.endBatch(RenderType.lines());

		poseStack.popPose();
	}
}
