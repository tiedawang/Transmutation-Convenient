package com.transmutationconvenient.branch.jeiandpebranch;

import com.transmutationconvenient.branch.jeiandpebranch.network.NetworkHandler;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * JEIandPEbranch 的 Forge 巢狀模組入口。
 *
 * <p>由 Forge 的 JarJar 從 Root JAR 載入；Root 的 branch.json 保留同一份
 * 依賴宣告，供 Root 記錄狀態。必要模組不存在時，這個 Branch 會在這裡自我
 * 停用，不註冊任何功能。
 */
@Mod(JEIandPEbranch.MOD_ID)
public final class JEIandPEbranchMod {

	public JEIandPEbranchMod() {
		if (!ModList.get().isLoaded("transmutationconvenient")) {
			JEIandPEbranch.LOGGER.error("[{}] 找不到 Root；Branch 不得單獨使用。", JEIandPEbranch.MOD_ID);
			return;
		}
		if (!ModList.get().isLoaded("jei")) {
			JEIandPEbranch.LOGGER.info("[{}] 跳過：缺少必要模組 {}。", JEIandPEbranch.MOD_ID, "jei");
			return;
		}
		if (!ModList.get().isLoaded("projecte")) {
			JEIandPEbranch.LOGGER.info("[{}] 跳過：缺少必要模組 {}。", JEIandPEbranch.MOD_ID, "projecte");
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
