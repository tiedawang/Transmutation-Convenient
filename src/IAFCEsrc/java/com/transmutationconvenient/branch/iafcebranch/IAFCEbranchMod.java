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
 * <p>由 Forge 的 JarJar 從 Root JAR 載入。第三方模組全部是選填依賴：
 * Ice and Fire 不存在時仍載入這個 Branch，只是不註冊依賴它的功能。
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
			LOGGER.info("[{}] Branch 已載入；缺少選填模組 {}，相關功能停用。",
					IAFCEbranch.MOD_ID, "iceandfire");
			return;
		}
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, DragonFallImmunity::onDismount);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, DragonFallImmunity::onFall);
		LOGGER.info("[{}] Forge Branch 已載入：龍騎乘摔落免疫。", IAFCEbranch.MOD_ID);
	}
}
