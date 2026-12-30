package com.transmutationconvenient.branch.peandpeiandiafcebranch;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

/**
 * PEandPEIandIAFCEbranch 的 Forge 巢狀模組入口。
 *
 * <p>這個 Branch 的 mapper 只在冰火社區版（CE）環境真正生效；原版冰火仍由
 * ProjectE Integration 原本的映射器處理。第三方模組全部是選填依賴：
 * ProjectE、ProjectE Integration 或 Ice and Fire 不存在時仍載入這個 Branch，
 * 只是不註冊依賴它們的功能。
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
			PEandPEIandIAFCEbranch.LOGGER.info("[{}] Branch 已載入；缺少選填模組 {}，相關功能停用。",
					PEandPEIandIAFCEbranch.MOD_ID, "projecte");
			return;
		}
		if (!ModList.get().isLoaded("iceandfire")) {
			PEandPEIandIAFCEbranch.LOGGER.info("[{}] Branch 已載入；缺少選填模組 {}，相關功能停用。",
					PEandPEIandIAFCEbranch.MOD_ID, "iceandfire");
			return;
		}
		if (!ModList.get().isLoaded("projecteintegration")) {
			PEandPEIandIAFCEbranch.LOGGER.info("[{}] Branch 已載入；缺少選填模組 {}，相關功能停用。",
					PEandPEIandIAFCEbranch.MOD_ID, "projecteintegration");
			return;
		}

		PEandPEIandIAFCEbranch.LOGGER.info("[{}] Forge Branch 已載入：冰火社區版龍爐 EMC mapper（原版冰火不啟用 mapper）。",
				PEandPEIandIAFCEbranch.MOD_ID);
	}
}
