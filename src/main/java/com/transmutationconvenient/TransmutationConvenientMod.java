package com.transmutationconvenient;

import com.transmutationconvenient.root.BranchManager;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 便捷轉化的 Root。
 *
 * <p>Root 是專案的門面與唯一協調中心；它不包含任何具體修復或我們自己的內容。
 * Branch 由 Forge 的 JarJar 從 Root JAR 的 {@code META-INF/jarjar/} 載入；
 * Root 只負責讀取 Branch metadata、檢查環境、查詢 Forge 載入結果並記錄狀態。
 */
@Mod(TransmutationConvenientMod.MOD_ID)
public final class TransmutationConvenientMod {

	public static final String MOD_ID = "transmutationconvenient";
	public static final String VERSION = "1.0.0-1";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static BranchManager branchManager;

	public TransmutationConvenientMod(FMLJavaModLoadingContext context) {
		IEventBus modEventBus = context.getModEventBus();
		branchManager = new BranchManager();

		modEventBus.addListener(this::commonSetup);

		LOGGER.info("[便捷轉化] Root 初始化；開始掃描 Branch 狀態。");
		branchManager.discoverAndLoad();
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(branchManager::logSummary);
	}

	/** 給 Branch／除錯指令讀取目前狀態；Root 本身不依賴任何 Branch。 */
	public static BranchManager branchManager() {
		return branchManager;
	}
}
