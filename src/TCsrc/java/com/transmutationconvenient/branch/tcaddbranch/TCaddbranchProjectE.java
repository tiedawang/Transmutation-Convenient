package com.transmutationconvenient.branch.tcaddbranch;

import com.transmutationconvenient.pipe.EmcNetworkManager;
import com.transmutationconvenient.registry.ModItems;
import com.transmutationconvenient.registry.ProjectEBlockEntities;
import com.transmutationconvenient.registry.ProjectEBlocks;
import com.transmutationconvenient.registry.ProjectEItems;
import moze_intel.projecte.api.ProjectEAPI;
import moze_intel.projecte.api.imc.CustomEMCRegistration;
import moze_intel.projecte.api.imc.IMCMethods;
import moze_intel.projecte.api.nss.NSSItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.InterModComms;

/**
 * TCaddbranch 的 ProjectE 相容層。
 *
 * <p>這個類別直接引用 ProjectE 型別，只能在確認 ProjectE 存在後載入。
 * 沒有 ProjectE 時，TCaddbranch 仍會註冊黑洞之桶、烈性賢者之石、連擊石、黎明機器；
 * EMC 管道、自動販賣機與連擊石的 EMC 值則由這裡在 ProjectE 存在時才註冊。
 */
final class TCaddbranchProjectE {

	private TCaddbranchProjectE() {
	}

	/** 註冊所有需要 ProjectE 的內容；呼叫端必須先確認 ProjectE 存在。 */
	static void registerContent(IEventBus modEventBus) {
		ProjectEBlocks.register(modEventBus);
		ProjectEBlockEntities.register(modEventBus);
		ProjectEItems.register(modEventBus);

		MinecraftForge.EVENT_BUS.addListener(EmcNetworkManager::onLevelTick);
		MinecraftForge.EVENT_BUS.addListener(EmcNetworkManager::onChunkLoad);
		MinecraftForge.EVENT_BUS.addListener(EmcNetworkManager::onLevelUnload);
	}

	/** 連擊石沒有合成配方；EMC 直接以使用者指定的 16000 註冊。 */
	static void registerOneSevenStoneEmc() {
		InterModComms.sendTo(
				ProjectEAPI.PROJECTE_MODID,
				IMCMethods.REGISTER_CUSTOM_EMC,
				() -> new CustomEMCRegistration(
						NSSItem.createItem(ModItems.ONE_SEVEN_STONE.get()), 16_000L));
	}
}
