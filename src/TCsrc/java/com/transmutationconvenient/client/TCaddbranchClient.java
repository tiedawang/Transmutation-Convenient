package com.transmutationconvenient.client;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;

/**
 * TCaddbranch 的客戶端註冊入口。
 *
 * <p>只在客戶端載入；伺服器端不會碰這個類別。
 */
public final class TCaddbranchClient {

	private TCaddbranchClient() {
	}

	public static void register(IEventBus modEventBus) {
		BlackHoleBucketClient.register();
		MinecraftForge.EVENT_BUS.addListener(ClientEvents::onLogout);
		MinecraftForge.EVENT_BUS.addListener(ClientEvents::onContainerForeground);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, StunClientEvents::onMovementInput);
		MinecraftForge.EVENT_BUS.addListener(StunClientEvents::onClientTick);
		MinecraftForge.EVENT_BUS.addListener(OneSevenStoneAutoAttack::onClientTick);
		MinecraftForge.EVENT_BUS.addListener(DawnZoneClientRemesh::onClientTick);

		modEventBus.addListener(BlackHoleBucketClientSetup::onRegisterKeyMappings);
		modEventBus.addListener(BlackHoleBucketClientSetup::onClientSetup);
		if (ModList.get().isLoaded("projecte")) {
			modEventBus.addListener(EmcPipeClientSetup::onClientSetup);
		}
	}
}
