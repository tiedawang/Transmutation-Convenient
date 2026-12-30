package com.transmutationconvenient.branch.peandrabranch;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PEandRAbranch 的 Forge 巢狀模組入口。
 *
 * <p>由 Forge 的 JarJar 從 Root JAR 載入。第三方模組全部是選填依賴：
 * ProjectE 或 Re:Avaritia 不存在時仍載入這個 Branch，只是不註冊依賴它們的功能。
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
			LOGGER.info("[{}] Branch 已載入；缺少選填模組 {}，相關功能停用。",
					PEandRAbranch.MOD_ID, "projecte");
			return;
		}
		if (!ModList.get().isLoaded("avaritia")) {
			LOGGER.info("[{}] Branch 已載入；缺少選填模組 {}，相關功能停用。",
					PEandRAbranch.MOD_ID, "avaritia");
			return;
		}
		LOGGER.info("[{}] Forge Branch 已載入：終焉鍛造台與無盡貪婪工作台 EMC。", PEandRAbranch.MOD_ID);
	}
}
