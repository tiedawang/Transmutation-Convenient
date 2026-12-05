package com.transmutationconvenient.branch.peandcabranch;

import com.transmutationconvenient.branch.peandcabranch.client.PEandCAbranchClient;
import com.transmutationconvenient.branch.peandcabranch.compat.CuriosCompat;
import com.transmutationconvenient.branch.peandcabranch.network.NetworkHandler;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PEandCAbranch 的 Forge 巢狀模組入口。
 *
 * <p>由 Forge 的 JarJar 從 Root JAR 載入；Root 的 branch.json 保留同一份
 * 依賴宣告，供 Root 記錄狀態。必要模組不存在時，這個 Branch 會在這裡自我
 * 停用，不註冊任何功能。
 */
@Mod(PEandCAbranch.MOD_ID)
public final class PEandCAbranchMod {

	private static final Logger LOGGER = LoggerFactory.getLogger(PEandCAbranch.MOD_ID);

	public PEandCAbranchMod() {
		if (!ModList.get().isLoaded("transmutationconvenient")) {
			LOGGER.error("[{}] 找不到 Root；Branch 不得單獨使用。", PEandCAbranch.MOD_ID);
			return;
		}
		if (!ModList.get().isLoaded("projecte")) {
			LOGGER.info("[{}] 跳過：缺少必要模組 {}。", PEandCAbranch.MOD_ID, "projecte");
			return;
		}
		if (!ModList.get().isLoaded("curios")) {
			LOGGER.info("[{}] 跳過：缺少必要模組 {}。", PEandCAbranch.MOD_ID, "curios");
			return;
		}

		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
		modEventBus.addListener(this::commonSetup);
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
				() -> () -> PEandCAbranchClient.register(modEventBus));

		LOGGER.info("[{}] Forge Branch 已載入：ProjectE 飾品 Curios 兼容與禁止火把範圍線框。",
				PEandCAbranch.MOD_ID);
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			NetworkHandler.register();
			CuriosCompat.register();
		});
	}
}
