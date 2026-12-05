package com.transmutationconvenient.branch.peandcabranch.mixin;

import com.transmutationconvenient.branch.peandcabranch.client.CurioFallbackClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 在客戶端完整處理一次右鍵／左鍵後，才決定 Curio 是否接手。 */
@Mixin(Minecraft.class)
public abstract class MinecraftInputMixin {

	@Inject(method = "startUseItem", at = @At("HEAD"))
	private void tc$beginUseItem(CallbackInfo ci) {
		Minecraft minecraft = (Minecraft) (Object) this;
		if (minecraft.player == null || minecraft.screen != null || minecraft.gameMode == null
				|| minecraft.gameMode.isDestroying() || minecraft.player.isHandsBusy()) {
			CurioFallbackClient.cancelRightClick();
			return;
		}
		CurioFallbackClient.beginRightClick();
	}

	@Inject(method = "startUseItem", at = @At("RETURN"))
	private void tc$endUseItem(CallbackInfo ci) {
		CurioFallbackClient.endRightClick();
	}

	@Inject(method = "startAttack", at = @At("HEAD"))
	private void tc$beginAttack(CallbackInfoReturnable<Boolean> cir) {
		Minecraft minecraft = (Minecraft) (Object) this;
		if (minecraft.player == null || minecraft.screen != null || minecraft.level == null) {
			CurioFallbackClient.cancelLeftClick();
			return;
		}
		CurioFallbackClient.beginLeftClick();
	}

	@Inject(method = "startAttack", at = @At("RETURN"))
	private void tc$endAttack(CallbackInfoReturnable<Boolean> cir) {
		CurioFallbackClient.endLeftClick();
	}
}
