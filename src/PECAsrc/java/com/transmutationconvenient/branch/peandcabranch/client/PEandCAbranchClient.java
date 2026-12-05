package com.transmutationconvenient.branch.peandcabranch.client;

import net.minecraftforge.eventbus.api.IEventBus;

/**
 * PEandCAbranch 的客戶端註冊入口。
 *
 * <p>只在客戶端載入；伺服器端不會碰這個類別。
 */
public final class PEandCAbranchClient {

	private PEandCAbranchClient() {
	}

	public static void register(IEventBus modEventBus) {
		CurioFallbackClient.register();
		InterdictionTorchPlayerRangeRenderer.register();

		modEventBus.addListener(CurioFallbackClient::registerKeyMappings);
		modEventBus.addListener(InterdictionTorchRangeClientSetup::onRegisterRenderers);
	}
}
