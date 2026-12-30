package com.transmutationconvenient.branch.tcaddbranch;

import com.transmutationconvenient.client.TCaddbranchClient;
import com.transmutationconvenient.item.OneSevenStoneEvents;
import com.transmutationconvenient.machine.DawnZoneManager;
import com.transmutationconvenient.network.NetworkHandler;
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
 * <p>這是我們自己的內容（黑洞之桶、烈性賢者之石、連擊石、黎明機器，以及
 * ProjectE 存在時的 EMC 管道、自動販賣機）的載入器。所有第三方模組都是
 * 選填依賴：沒有 ProjectE 時，只停用需要它的內容；Curios、Re:Avaritia、
 * Embeddium 仍然各自在存在時才啟用對應相容。
 */
@Mod(TCaddbranch.MOD_ID)
public final class TCaddbranchMod {

	public TCaddbranchMod() {
		if (!ModList.get().isLoaded("transmutationconvenient")) {
			TCaddbranch.LOGGER.error("[{}] 找不到 Root；Branch 不得單獨使用。", TCaddbranch.MOD_ID);
			return;
		}
		boolean hasProjectE = ModList.get().isLoaded("projecte");

		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

		// 註冊順序：方塊 → 物品。需要 ProjectE 的方塊／物品由 ProjectE 相容層另外註冊。
		ModBlocks.register(modEventBus);
		ModItems.register(modEventBus);
		ModEffects.register(modEventBus);
		ModMenus.register(modEventBus);
		ModRecipes.register(modEventBus);

		// 以下功能不需要 ProjectE：黎明機器、連擊石與黑洞之桶。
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

		if (hasProjectE) {
			// 這個類別直接引用 ProjectE 型別，所以必須在 if 裡面才呼叫。
			TCaddbranchProjectE.registerContent(modEventBus);
		}

		modEventBus.addListener(this::commonSetup);
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
				() -> () -> TCaddbranchClient.register(modEventBus));

		if (hasProjectE) {
			TCaddbranch.LOGGER.info("[{}] Forge Branch 已載入：黑洞之桶、烈性賢者之石、連擊石、"
					+ "黎明機器；ProjectE 相容內容（EMC 管道、自動販賣機）已啟用。", TCaddbranch.MOD_ID);
		} else {
			TCaddbranch.LOGGER.info("[{}] Forge Branch 已載入（沒有 ProjectE）：黑洞之桶、烈性賢者之石、"
					+ "連擊石、黎明機器；EMC 管道、自動販賣機與需要 ProjectE 的配方停用。", TCaddbranch.MOD_ID);
		}
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			NetworkHandler.register();
			if (ModList.get().isLoaded("projecte")) {
				TCaddbranchProjectE.registerOneSevenStoneEmc();
			}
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
