package com.transmutationconvenient.mixin;

import com.transmutationconvenient.client.DawnSkyState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 黎明機器範圍內把原版天空底色換成黎明色。 */
@Mixin(ClientLevel.class)
public abstract class DawnSkyClientLevelMixin {

	@Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
	private void tc$applyDawnSkyColor(Vec3 cameraPos, float partialTick, CallbackInfoReturnable<Vec3> cir) {
		ClientLevel level = (ClientLevel) (Object) this;
		float intensity = DawnSkyState.intensity(level, cameraPos);
		Vec3 vanilla = cir.getReturnValue();
		if (intensity > 0.0F && !cir.isCancelled() && vanilla != null) {
			cir.setReturnValue(DawnSkyState.blendSky(vanilla, intensity));
		}
	}
}
