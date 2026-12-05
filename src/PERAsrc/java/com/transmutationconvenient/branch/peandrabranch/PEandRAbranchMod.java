package com.transmutationconvenient.branch.peandrabranch;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PEandRAbranch 的 Forge 巢狀模組入口。
 *
 * <p>由 Forge 的 JarJar 從 Root JAR 載入；Root 的 branch.json 保留同一份
 * 依賴宣告，供 Root 記錄狀態。必要模組不存在時，這個 Branch 會在這裡自我
 * 停用，不註冊任何功能。
 */
@Mod(PEandRAbranch.MOD_ID)
public final class PEandRAbranchMod {

	private static final Logger LOGGER = LoggerFactory.getLogger(PEandRAbranch.MOD_ID);

	public PEandRAbranchMod() {
		if (!ModList.get().isLoaded("transmutationconvenient")) {
			LOGGER.error("[{}] 找不到 Root；Branch 不得單獨使用。", PEandRAbranch.MOD_ID);
			return;
		}
		if (!ModList.get().isLoaded("projecte")) {
			LOGGER.info("[{}] 跳過：缺少必要模組 {}。", PEandRAbranch.MOD_ID, "projecte");
			return;
		}
		if (!ModList.get().isLoaded("avaritia")) {
			LOGGER.info("[{}] 跳過：缺少必要模組 {}。", PEandRAbranch.MOD_ID, "avaritia");
			return;
		}
		LOGGER.info("[{}] Forge Branch 已載入：終焉鍛造台與無盡貪婪工作台 EMC。", PEandRAbranch.MOD_ID);
	}
}
