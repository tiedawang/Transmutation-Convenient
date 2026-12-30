package com.transmutationconvenient.branch.peandiafcebranch;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PEandIAFCEbranch 的 Forge 巢狀模組入口。
 *
 * <p>由 Forge 的 JarJar 從 Root JAR 載入。第三方模組全部是選填依賴：
 * ProjectE 或 Ice and Fire 不存在時仍載入這個 Branch，只是不註冊依賴它們的功能。
 */
@Mod(PEandIAFCEbranch.MOD_ID)
public final class PEandIAFCEbranchMod {

	private static final Logger LOGGER = LoggerFactory.getLogger(PEandIAFCEbranch.MOD_ID);

	public PEandIAFCEbranchMod() {
		if (!ModList.get().isLoaded("transmutationconvenient")) {
			LOGGER.error("[{}] 找不到 Root；Branch 不得單獨使用。", PEandIAFCEbranch.MOD_ID);
			return;
		}
		if (!ModList.get().isLoaded("projecte")) {
			LOGGER.info("[{}] Branch 已載入；缺少選填模組 {}，相關功能停用。",
					PEandIAFCEbranch.MOD_ID, "projecte");
			return;
		}
		if (!ModList.get().isLoaded("iceandfire")) {
			LOGGER.info("[{}] Branch 已載入；缺少選填模組 {}，相關功能停用。",
					PEandIAFCEbranch.MOD_ID, "iceandfire");
			return;
		}
		LOGGER.info("[{}] Forge Branch 已載入：ProjectE 群體傷害與野生冰火龍兼容。", PEandIAFCEbranch.MOD_ID);
	}
}
