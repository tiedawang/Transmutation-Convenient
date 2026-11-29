package com.transmutationconvenient.client;

import com.transmutationconvenient.TransmutationConvenientMod;
import moze_intel.projecte.gameObjs.registries.PEBlockEntityTypes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 把禁止火把的範圍線框掛到 ProjectE 的方塊實體上（只在客戶端）。 */
@Mod.EventBusSubscriber(modid = TransmutationConvenientMod.MOD_ID, value = Dist.CLIENT,
		bus = Mod.EventBusSubscriber.Bus.MOD)
public final class InterdictionTorchRangeClientSetup {

	private InterdictionTorchRangeClientSetup() {
	}

	@SubscribeEvent
	public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		// ProjectE 自己沒有為禁止火把註冊 BER；這裡只補上線框，不會覆蓋掉原本的方塊模型。
		event.registerBlockEntityRenderer(
				PEBlockEntityTypes.INTERDICTION_TORCH.get(),
				context -> new InterdictionTorchRangeRenderer());
	}
}
