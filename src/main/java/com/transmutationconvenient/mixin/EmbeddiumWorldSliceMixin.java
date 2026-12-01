package com.transmutationconvenient.mixin;

import com.transmutationconvenient.machine.DawnZoneManager;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Embeddium 的區塊編譯不會使用 {@code RenderChunkRegion}，而是自己的
 * {@code WorldSlice}；它又直接覆寫了 {@code getBrightness}／
 * {@code getRawBrightness}，所以介面的預設方法不會被呼叫。這裡只在 Embeddium
 * 存在時補上同一組 15 的查詢，讓 Embeddium 的區塊頂點亮度也變亮。
 *
 * <p>Embeddium 是選填依賴，因此用 {@link Pseudo}：沒有安裝時整個 mixin 會被跳過。
 * 方法名同時列出正式環境的 SRG 名稱與開發環境的官方名稱，哪一個存在就注入哪一個。
 */
@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.world.WorldSlice")
public abstract class EmbeddiumWorldSliceMixin {

	@Shadow(remap = false)
	@Final
	public ClientLevel world;

	@Inject(method = "m_45517_", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void transmutationconvenient$dawnBrightnessSrg(LightLayer layer, BlockPos pos,
			CallbackInfoReturnable<Integer> cir) {
		transmutationconvenient$applyDawn(pos, cir);
	}

	@Inject(method = "getBrightness", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void transmutationconvenient$dawnBrightnessOfficial(LightLayer layer, BlockPos pos,
			CallbackInfoReturnable<Integer> cir) {
		transmutationconvenient$applyDawn(pos, cir);
	}

	@Inject(method = "m_45524_", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void transmutationconvenient$dawnRawBrightnessSrg(BlockPos pos, int amount,
			CallbackInfoReturnable<Integer> cir) {
		transmutationconvenient$applyDawn(pos, cir);
	}

	@Inject(method = "getRawBrightness", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void transmutationconvenient$dawnRawBrightnessOfficial(BlockPos pos, int amount,
			CallbackInfoReturnable<Integer> cir) {
		transmutationconvenient$applyDawn(pos, cir);
	}

	private void transmutationconvenient$applyDawn(BlockPos pos, CallbackInfoReturnable<Integer> cir) {
		if (DawnZoneManager.isInZone(this.world, pos)) {
			cir.setReturnValue(15);
		}
	}
}
