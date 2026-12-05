package com.transmutationconvenient.branch.peandcbranch.client;

import com.transmutationconvenient.branch.peandcbranch.projecte.ProjectESimplificationClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

/**
 * PEandCbranch 的客戶端生命週期與創造標籤重建。
 *
 * <p>只在客戶端載入；伺服器端不會碰這個類別。
 */
public final class PEandCbranchClient {

	private PEandCbranchClient() {
	}

	/** 由 Branch 入口在客戶端呼叫一次。 */
	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(PEandCbranchClient::onLogout);
	}

	private static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
		ProjectESimplificationClientState.setEnabled(false);
	}

	public static void applySimplification(boolean simplified) {
		ProjectESimplificationClientState.setEnabled(simplified);
		rebuildCreativeTabs();
	}

	/**
	 * ProjectE 的精簡狀態改變時，必須把每個創造標籤重新 build 一次；
	 * 只改目前開啟的介面不會更新 ProjectE 自己的標籤與原版標籤。
	 */
	private static void rebuildCreativeTabs() {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null || minecraft.player == null) {
			return;
		}

		CreativeModeTab.ItemDisplayParameters parameters =
				new CreativeModeTab.ItemDisplayParameters(
						minecraft.level.enabledFeatures(),
						minecraft.player.hasPermissions(2),
						minecraft.level.registryAccess());
		for (CreativeModeTab tab : CreativeModeTabs.allTabs()) {
			tab.buildContents(parameters);
		}
	}
}
