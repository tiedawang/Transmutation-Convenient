package com.transmutationconvenient.mixin;

import com.transmutationconvenient.client.DawnSkyState;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 黎明機器範圍內把原版日出光暈換成黎明橙。
 *
 * <p>原版 {@code LevelRenderer#renderSky} 與 {@code FogRenderer#setupColor} 都會呼叫
 * {@code getSunriseColor}；這裡只換顏色，仍然交給原版畫扇形與混霧。原版在正午／
 * 午夜回傳 null 時保持 null，避免扇形出現在錯誤的方向。
 */
@Mixin(DimensionSpecialEffects.class)
public abstract class DawnSkyDimensionEffectsMixin {

	@Inject(method = "getSunriseColor", at = @At("RETURN"), cancellable = true)
	private void tc$applyDawnSunriseColor(float timeOfDay, float partialTick, CallbackInfoReturnable<float[]> cir) {
		float intensity = DawnSkyState.currentIntensity();
		float[] vanilla = cir.getReturnValue();
		// 只在原版本來就有日出光暈時換色。正午／午夜原版回傳 null，這時硬塞
		// 顏色會讓同一個扇形出現在錯誤的方向；Oculus 在水下、粉雪、岩漿或
		// 失明時也會在 HEAD 取消並回傳 null，這裡同樣不要把它加回來。
		if (intensity > 0.0F && !cir.isCancelled() && vanilla != null) {
			cir.setReturnValue(DawnSkyState.sunriseColor(intensity, vanilla[3]));
		}
	}
}
