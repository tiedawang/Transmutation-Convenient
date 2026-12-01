package com.transmutationconvenient.client;

import com.transmutationconvenient.machine.DawnZoneManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/**
 * 黎明機器範圍內的原版天空顏色。
 *
 * <p>只改 {@link ClientLevel#getSkyColor} 與
 * {@link DimensionSpecialEffects#getSunriseColor}，不另外畫幾何。原版
 * {@code FogRenderer#setupColor} 本來就會用 {@code getSkyColor} 的結果混合霧色，
 * 所以霧會自然跟著黎明的天空色走；水中、岩漿、粉雪的霧不走這條路，維持原版。
 */
public final class DawnSkyState {

	/** 黎明時天空圓盤的底色（偏低飽和的藍紫）。 */
	private static final Vec3 SKY_COLOR = new Vec3(0.34D, 0.44D, 0.70D);
	/** 地平線日出光暈的紅、綠、藍；透明度沿用原版扇形。 */
	private static final float[] SUNRISE_COLOR = {1.0F, 0.58F, 0.30F};

	private DawnSkyState() {
	}

	/** 目前相機位置的黎明強度；不在 NORMAL 天空維度或不在範圍內時為 0。 */
	public static float currentIntensity() {
		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		if (level == null) {
			return 0.0F;
		}
		return intensity(level, minecraft.gameRenderer.getMainCamera().getPosition());
	}

	/** 指定相機位置的黎明強度。 */
	public static float intensity(ClientLevel level, Vec3 cameraPos) {
		if (level.effects().skyType() != DimensionSpecialEffects.SkyType.NORMAL) {
			return 0.0F;
		}
		return DawnZoneManager.zoneIntensity(level, cameraPos.x, cameraPos.y, cameraPos.z);
	}

	/** 把原版天空色往黎明色混合；intensity 為 1 時完全是黎明色。 */
	public static Vec3 blendSky(Vec3 vanilla, float intensity) {
		double t = intensity;
		return new Vec3(
				vanilla.x + (SKY_COLOR.x - vanilla.x) * t,
				vanilla.y + (SKY_COLOR.y - vanilla.y) * t,
				vanilla.z + (SKY_COLOR.z - vanilla.z) * t);
	}

	/**
	 * 回傳一份新的日出光暈顏色，避免改到共用的常數陣列。
	 *
	 * <p>alpha 沿用原版日出扇形當下的 alpha，只把顏色換成黎明橙；這樣扇形的
	 * 幾何形狀與原版一致，不會在正午或午夜把扇形畫到錯誤的方向。
	 */
	public static float[] sunriseColor(float intensity, float vanillaAlpha) {
		return new float[]{
				SUNRISE_COLOR[0],
				SUNRISE_COLOR[1],
				SUNRISE_COLOR[2],
				vanillaAlpha * intensity
		};
	}
}
