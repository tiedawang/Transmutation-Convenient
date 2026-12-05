package com.transmutationconvenient.client;

import com.transmutationconvenient.bucket.BlackHoleBucketItem;
import com.transmutationconvenient.network.NetworkHandler;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.event.TickEvent;
import org.lwjgl.glfw.GLFW;

/**
 * 客戶端：回車鍵切換黑洞之桶的模式。
 *
 * <p>Curios 大天使的 G 鍵在 PEandCAbranch 自己的客戶端入口，不在這裡；
 * 這樣移除 TCaddbranch 時不會帶走 Curios 的按鍵。
 */
public final class BlackHoleBucketClient {

	public static final KeyMapping CYCLE_MODE = new KeyMapping(
			"key.transmutationconvenient.cycle_mode",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_ENTER,
			"key.categories.transmutationconvenient");

	private BlackHoleBucketClient() {
	}

	public static void register() {
		net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
				BlackHoleBucketClient::onClientTick);
	}

	private static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.START) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		while (CYCLE_MODE.consumeClick()) {
			if (minecraft.screen != null || minecraft.player == null) {
				continue;
			}
			if (!BlackHoleBucketItem.isHeldBy(minecraft.player)) {
				continue;
			}
			if (NetworkHandler.CHANNEL == null) {
				continue;
			}
			NetworkHandler.CHANNEL.sendToServer(new NetworkHandler.CycleModePacket());
		}
	}
}
