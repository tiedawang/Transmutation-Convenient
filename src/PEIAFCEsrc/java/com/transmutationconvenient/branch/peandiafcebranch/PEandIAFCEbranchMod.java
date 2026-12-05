package com.transmutationconvenient.branch.peandiafcebranch;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PEandIAFCEbranch 的 Forge 巢狀模組入口。
 *
 * <p>由 Forge 的 JarJar 從 Root JAR 載入；Root 的 branch.json 保留同一份
 * 依賴宣告，供 Root 記錄狀態。必要模組不存在時，這個 Branch 會在這裡自我
 * 停用，不註冊任何功能。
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
			LOGGER.info("[{}] 跳過：缺少必要模組 {}。", PEandIAFCEbranch.MOD_ID, "projecte");
			return;
		}
		if (!ModList.get().isLoaded("iceandfire")) {
			LOGGER.info("[{}] 跳過：缺少必要模組 {}。", PEandIAFCEbranch.MOD_ID, "iceandfire");
			return;
		}
		LOGGER.info("[{}] Forge Branch 已載入：ProjectE 群體傷害與野生冰火龍兼容。", PEandIAFCEbranch.MOD_ID);
	}
}
