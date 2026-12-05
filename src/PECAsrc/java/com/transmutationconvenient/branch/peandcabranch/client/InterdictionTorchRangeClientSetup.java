package com.transmutationconvenient.branch.peandcabranch.client;

import moze_intel.projecte.gameObjs.registries.PEBlockEntityTypes;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** 把禁止火把的範圍線框掛到 ProjectE 的方塊實體上（只在客戶端）。 */
public final class InterdictionTorchRangeClientSetup {

	private InterdictionTorchRangeClientSetup() {
	}

	public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		// ProjectE 自己沒有為禁止火把註冊 BER；這裡只補上線框，不會覆蓋掉原本的方塊模型。
		event.registerBlockEntityRenderer(
				PEBlockEntityTypes.INTERDICTION_TORCH.get(),
				context -> new InterdictionTorchRangeRenderer());
	}
}
