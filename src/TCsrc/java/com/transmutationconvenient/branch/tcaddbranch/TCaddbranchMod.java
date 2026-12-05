package com.transmutationconvenient.branch.tcaddbranch;

import com.transmutationconvenient.client.TCaddbranchClient;
import com.transmutationconvenient.item.OneSevenStoneEvents;
import com.transmutationconvenient.machine.DawnZoneManager;
import com.transmutationconvenient.network.NetworkHandler;
import com.transmutationconvenient.pipe.EmcNetworkManager;
import com.transmutationconvenient.registry.ModBlockEntities;
import com.transmutationconvenient.registry.ModBlocks;
import com.transmutationconvenient.registry.ModEffects;
import com.transmutationconvenient.registry.ModItems;
import com.transmutationconvenient.registry.ModMenus;
import com.transmutationconvenient.registry.ModRecipes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * TCaddbranch 的 Forge 巢狀模組入口。
 *
 * <p>這是我們自己的內容（機器、管道、黑洞之桶、烈性賢者之石、連擊石、黎明機器）的
 * 載入器。ProjectE 是必要依賴；Curios、Re:Avaritia、Embeddium 是選填。
 */
@Mod(TCaddbranch.MOD_ID)
public final class TCaddbranchMod {

	public TCaddbranchMod() {
		if (!ModList.get().isLoaded("transmutationconvenient")) {
			TCaddbranch.LOGGER.error("[{}] 找不到 Root；Branch 不得單獨使用。", TCaddbranch.MOD_ID);
			return;
		}
		if (!ModList.get().isLoaded("projecte")) {
			TCaddbranch.LOGGER.info("[{}] 跳過：缺少必要模組 {}。", TCaddbranch.MOD_ID, "projecte");
			return;
		}

		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

		// 註冊順序不可調換：方塊 → 方塊實體 → 物品（物品要為方塊建立 BlockItem）。
		ModBlocks.register(modEventBus);
		ModBlockEntities.register(modEventBus);
		ModItems.register(modEventBus);
		ModEffects.register(modEventBus);
		ModMenus.register(modEventBus);
		ModRecipes.register(modEventBus);

		MinecraftForge.EVENT_BUS.addListener(EmcNetworkManager::onLevelTick);
		MinecraftForge.EVENT_BUS.addListener(EmcNetworkManager::onChunkLoad);
		MinecraftForge.EVENT_BUS.addListener(EmcNetworkManager::onLevelUnload);

		MinecraftForge.EVENT_BUS.addListener(DawnZoneManager::onPlayerLoggedIn);
		MinecraftForge.EVENT_BUS.addListener(DawnZoneManager::onPlayerChangedDimension);
		MinecraftForge.EVENT_BUS.addListener(DawnZoneManager::onPlayerRespawn);
		MinecraftForge.EVENT_BUS.addListener(DawnZoneManager::onLevelLoad);
		MinecraftForge.EVENT_BUS.addListener(DawnZoneManager::onLevelUnload);

		MinecraftForge.EVENT_BUS.addListener(OneSevenStoneEvents::onAttack);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, OneSevenStoneEvents::onLivingHurt);
		MinecraftForge.EVENT_BUS.addListener(OneSevenStoneEvents::onLivingTick);
		MinecraftForge.EVENT_BUS.addListener(OneSevenStoneEvents::onLivingAttack);
		MinecraftForge.EVENT_BUS.addListener(OneSevenStoneEvents::onLivingDeath);
		MinecraftForge.EVENT_BUS.addListener(OneSevenStoneEvents::onPlayerLoggedOut);
		MinecraftForge.EVENT_BUS.addListener(OneSevenStoneEvents::onLivingDrops);
		MinecraftForge.EVENT_BUS.addListener(OneSevenStoneEvents::onPotionColor);

		modEventBus.addListener(this::commonSetup);
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
				() -> () -> TCaddbranchClient.register(modEventBus));

		TCaddbranch.LOGGER.info("[{}] Forge Branch 已載入：EMC 管道、自動販賣機、黑洞之桶、"
				+ "烈性賢者之石、連擊石、黎明機器與相關配方。", TCaddbranch.MOD_ID);
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			NetworkHandler.register();
			TCaddbranchProjectE.registerOneSevenStoneEmc();
			registerCuriosIfPresent();
		});
	}


	/** 有 Curios 時才載入 Curios 兼容類別；用反射避免缺少 Curios 時提前載入。 */
	private static void registerCuriosIfPresent() {
		if (!ModList.get().isLoaded("curios")) {
			return;
		}
		try {
			Class.forName("com.transmutationconvenient.compat.CuriosCompat")
					.getMethod("register")
					.invoke(null);
			TCaddbranch.LOGGER.info("[{}] 已註冊 連擊石 的 Curios 飾品兼容。", TCaddbranch.MOD_ID);
		} catch (ReflectiveOperationException | LinkageError error) {
			TCaddbranch.LOGGER.warn("[{}] 無法註冊 Curios 飾品兼容。", TCaddbranch.MOD_ID, error);
		}
	}
}
