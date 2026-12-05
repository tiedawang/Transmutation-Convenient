package com.transmutationconvenient.branch.peandpeiandiafcebranch;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

/**
 * PEandPEIandIAFCEbranch 的 Forge 巢狀模組入口。
 *
 * <p>這個 Branch 的 mapper 只在冰火社區版（CE）環境真正生效；原版冰火仍由
 * ProjectE Integration 原本的映射器處理。Branch 本身在 ProjectE、ProjectE
 * Integration 與 Ice and Fire 都存在時載入，狀態與 Root 的 metadata 檢查一致。
 */
@Mod(PEandPEIandIAFCEbranch.MOD_ID)
public final class PEandPEIandIAFCEbranchMod {

	public PEandPEIandIAFCEbranchMod() {
		if (!ModList.get().isLoaded("transmutationconvenient")) {
			PEandPEIandIAFCEbranch.LOGGER.error("[{}] 找不到 Root；Branch 不得單獨使用。",
					PEandPEIandIAFCEbranch.MOD_ID);
			return;
		}
		if (!ModList.get().isLoaded("projecte")) {
			PEandPEIandIAFCEbranch.LOGGER.info("[{}] 跳過：缺少必要模組 {}。",
					PEandPEIandIAFCEbranch.MOD_ID, "projecte");
			return;
		}
		if (!ModList.get().isLoaded("iceandfire")) {
			PEandPEIandIAFCEbranch.LOGGER.info("[{}] 跳過：缺少必要模組 {}。",
					PEandPEIandIAFCEbranch.MOD_ID, "iceandfire");
			return;
		}
		if (!ModList.get().isLoaded("projecteintegration")) {
			PEandPEIandIAFCEbranch.LOGGER.info("[{}] 跳過：缺少必要模組 {}。",
					PEandPEIandIAFCEbranch.MOD_ID, "projecteintegration");
			return;
		}

		PEandPEIandIAFCEbranch.LOGGER.info("[{}] Forge Branch 已載入：冰火社區版龍爐 EMC mapper（原版冰火不啟用 mapper）。",
				PEandPEIandIAFCEbranch.MOD_ID);
	}
}
