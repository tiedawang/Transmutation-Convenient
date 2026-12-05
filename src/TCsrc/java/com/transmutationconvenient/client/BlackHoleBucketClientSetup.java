package com.transmutationconvenient.client;

import com.transmutationconvenient.registry.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** 客戶端註冊：黑洞之桶的按鍵綁定與容器介面。 */
public final class BlackHoleBucketClientSetup {

	private BlackHoleBucketClientSetup() {
	}

	public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
		event.register(BlackHoleBucketClient.CYCLE_MODE);
	}

	public static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> MenuScreens.register(
				ModMenus.BLACK_HOLE_BUCKET.get(),
				BlackHoleBucketScreen::new));
	}
}
