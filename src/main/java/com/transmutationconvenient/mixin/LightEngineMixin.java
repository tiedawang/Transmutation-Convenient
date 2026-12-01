package com.transmutationconvenient.mixin;

import com.transmutationconvenient.machine.DawnZoneManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.LightEngine;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 黎明機器：範圍內的光照值直接由真正的光照引擎提供。
 *
 * <p>原版所有亮度查詢（{@code BlockAndTintGetter#getBrightness}、
 * {@code Level#getRawBrightness}、生怪判定、實體與顆粒的著色）最後都會走到
 * {@link LightEngine#getLightValue}。在這裡回傳 15，等於讓範圍內的方塊光與
 * 天空光在整個遊戲邏輯中都跟被火把／螢石照亮一樣，而不是只改畫面。
 *
 * <p>只改查詢、不改 {@link LightEngine} 的儲存陣列：半徑 1000 的球形範圍
 * 約有十億格，為每一格寫入真正的 {@code DataLayer} 會需要數百 MB 到數 GB，
 * 還會在放置機器時產生海量光照封包。查詢層的覆寫讓生怪、AI、亮度顯示與
 * 區塊編譯都看到 15，但不會把虛擬亮度寫進存檔。
 */
@Mixin(LightEngine.class)
public abstract class LightEngineMixin {

	@Shadow
	@Final
	protected LightChunkGetter chunkSource;

	@Inject(method = "getLightValue", at = @At("HEAD"), cancellable = true)
	private void transmutationconvenient$dawnLightValue(BlockPos pos,
			CallbackInfoReturnable<Integer> cir) {
		BlockGetter getter = this.chunkSource.getLevel();
		if (getter instanceof Level level && DawnZoneManager.isInZone(level, pos)) {
			cir.setReturnValue(15);
		}
	}
}
