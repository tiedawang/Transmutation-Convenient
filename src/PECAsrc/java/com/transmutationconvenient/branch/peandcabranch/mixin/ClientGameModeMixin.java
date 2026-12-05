package com.transmutationconvenient.branch.peandcabranch.mixin;

import com.transmutationconvenient.branch.peandcabranch.client.CurioFallbackClient;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 記錄客戶端這次右鍵／左鍵是不是已經被原版或其他模組的互動接手。 */
@Mixin(MultiPlayerGameMode.class)
public abstract class ClientGameModeMixin {

	@Inject(method = "useItemOn", at = @At("RETURN"))
	private void tc$useItemOn(LocalPlayer player, InteractionHand hand, BlockHitResult hitResult,
			CallbackInfoReturnable<InteractionResult> cir) {
		tc$markRight(cir.getReturnValue());
	}

	@Inject(method = "useItem", at = @At("RETURN"))
	private void tc$useItem(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
		tc$markRight(cir.getReturnValue());
	}

	@Inject(method = "interact", at = @At("RETURN"))
	private void tc$interact(Player player, Entity entity, InteractionHand hand,
			CallbackInfoReturnable<InteractionResult> cir) {
		tc$markRight(cir.getReturnValue());
	}

	@Inject(method = "interactAt", at = @At("RETURN"))
	private void tc$interactAt(Player player, Entity entity, EntityHitResult hitResult, InteractionHand hand,
			CallbackInfoReturnable<InteractionResult> cir) {
		tc$markRight(cir.getReturnValue());
	}

	@Inject(method = "attack", at = @At("HEAD"))
	private void tc$attack(Player player, Entity entity, CallbackInfo ci) {
		CurioFallbackClient.markLeftClickResponse();
	}

	@Inject(method = "startDestroyBlock", at = @At("HEAD"))
	private void tc$startDestroyBlock(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
		CurioFallbackClient.markLeftClickResponse();
	}

	private static void tc$markRight(InteractionResult result) {
		if (result != InteractionResult.PASS) {
			CurioFallbackClient.markRightClickResponse();
		}
	}
}
