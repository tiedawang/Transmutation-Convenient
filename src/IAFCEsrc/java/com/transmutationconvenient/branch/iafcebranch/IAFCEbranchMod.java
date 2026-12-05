package com.transmutationconvenient.branch.iafcebranch;

import com.transmutationconvenient.branch.iafcebranch.compat.DragonFallImmunity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * IAFCEbranch 的 Forge 巢狀模組入口。
 *
 * <p>由 Forge 的 JarJar 從 Root JAR 載入；Root 的 branch.json 保留同一份
 * 依賴宣告，供 Root 記錄狀態。必要模組不存在時，這個 Branch 會在這裡自我
 * 停用，不註冊任何功能。
 */
@Mod(IAFCEbranch.MOD_ID)
public final class IAFCEbranchMod {

	private static final Logger LOGGER = LoggerFactory.getLogger(IAFCEbranch.MOD_ID);

	public IAFCEbranchMod() {
		if (!ModList.get().isLoaded("transmutationconvenient")) {
			LOGGER.error("[{}] 找不到 Root；Branch 不得單獨使用。", IAFCEbranch.MOD_ID);
			return;
		}
		if (!ModList.get().isLoaded("iceandfire")) {
			LOGGER.info("[{}] 跳過：缺少必要模組 {}。", IAFCEbranch.MOD_ID, "iceandfire");
			return;
		}
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, DragonFallImmunity::onDismount);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, DragonFallImmunity::onFall);
		LOGGER.info("[{}] Forge Branch 已載入：龍騎乘摔落免疫。", IAFCEbranch.MOD_ID);
	}
}
