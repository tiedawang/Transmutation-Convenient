package com.transmutationconvenient.client;

import com.transmutationconvenient.branch.tcaddbranch.TCaddbranch;
import com.transmutationconvenient.machine.DawnZoneManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 客戶端連線生命週期：斷線時清掉上一個世界的僵直與黎明機器狀態。 */
public final class ClientEvents {

	private ClientEvents() {
	}

	@SubscribeEvent
	public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
		StunClientState.clear();
		DawnZoneManager.clearClientZones();
		DawnZoneClientRemesh.clear();
	}

	/** 黑洞之桶的總量數字要畫在物品格之後，才不會被物品圖示遮住。 */
	@SubscribeEvent
	public static void onContainerForeground(ContainerScreenEvent.Render.Foreground event) {
		if (event.getContainerScreen() instanceof BlackHoleBucketScreen screen) {
			screen.renderStoredCounts(event.getGuiGraphics());
		}
	}
}
