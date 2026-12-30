package com.transmutationconvenient.branch.jeiandpebranch;

import com.transmutationconvenient.branch.jeiandpebranch.network.NetworkHandler;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * JEIandPEbranch 的 Forge 巢狀模組入口。
 *
 * <p>由 Forge 的 JarJar 從 Root JAR 載入。第三方模組全部是選填依賴：
 * JEI 或 ProjectE 不存在時仍載入這個 Branch，只是不註冊依賴它們的功能。
 */
@Mod(JEIandPEbranch.MOD_ID)
public final class JEIandPEbranchMod {

	public JEIandPEbranchMod() {
		if (!ModList.get().isLoaded("transmutationconvenient")) {
			JEIandPEbranch.LOGGER.error("[{}] 找不到 Root；Branch 不得單獨使用。", JEIandPEbranch.MOD_ID);
			return;
		}
		if (!ModList.get().isLoaded("jei")) {
			JEIandPEbranch.LOGGER.info("[{}] Branch 已載入；缺少選填模組 {}，相關功能停用。",
					JEIandPEbranch.MOD_ID, "jei");
			return;
		}
		if (!ModList.get().isLoaded("projecte")) {
			JEIandPEbranch.LOGGER.info("[{}] Branch 已載入；缺少選填模組 {}，相關功能停用。",
					JEIandPEbranch.MOD_ID, "projecte");
			return;
		}

		FMLJavaModLoadingContext.get().getModEventBus().addListener(this::commonSetup);
		JEIandPEbranch.LOGGER.info("[{}] Forge Branch 已載入：JEI 快速填入與工作台整合。",
				JEIandPEbranch.MOD_ID);
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(NetworkHandler::register);
	}
}
