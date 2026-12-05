package com.transmutationconvenient.branch.peandcbranch;

import com.transmutationconvenient.branch.peandcbranch.client.PEandCbranchClient;
import com.transmutationconvenient.branch.peandcbranch.compat.PortableTabletLearner;
import com.transmutationconvenient.branch.peandcbranch.network.PEandCbranchNetwork;
import com.transmutationconvenient.branch.peandcbranch.projecte.ProjectESimplificationCreativeTabEvents;
import com.transmutationconvenient.branch.peandcbranch.projecte.ProjectESimplificationEvents;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.api.distmarker.Dist;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PEandCbranch 的 Forge 巢狀模組入口。
 *
 * <p>由 Forge 的 JarJar 從 Root JAR 載入；Root 的 branch.json 保留同一份
 * 依賴宣告，供 Root 記錄狀態。必要模組不存在時，這個 Branch 會在這裡自我
 * 停用，不註冊任何功能。
 */
@Mod(PEandCbranch.MOD_ID)
public final class PEandCbranchMod {

	private static final Logger LOGGER = LoggerFactory.getLogger(PEandCbranch.MOD_ID);

	public PEandCbranchMod() {
		if (!ModList.get().isLoaded("transmutationconvenient")) {
			LOGGER.error("[{}] 找不到 Root；Branch 不得單獨使用。", PEandCbranch.MOD_ID);
			return;
		}
		if (!ModList.get().isLoaded("projecte")) {
			LOGGER.info("[{}] 跳過：缺少必要模組 {}。", PEandCbranch.MOD_ID, "projecte");
			return;
		}

		IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

		// 這些事件處理器會碰到 ProjectE 的類別，所以只在確認 ProjectE 存在後才註冊。
		MinecraftForge.EVENT_BUS.addListener(ProjectESimplificationEvents::onRegisterCommands);
		MinecraftForge.EVENT_BUS.addListener(ProjectESimplificationEvents::onServerStarted);
		MinecraftForge.EVENT_BUS.addListener(ProjectESimplificationEvents::onDatapackSync);
		MinecraftForge.EVENT_BUS.addListener(PortableTabletLearner::onPlayerTick);
		modEventBus.addListener(EventPriority.LOWEST,
				ProjectESimplificationCreativeTabEvents::onBuildCreativeTab);
		modEventBus.addListener(this::commonSetup);

		// 客戶端才有的事件（斷線時清掉精簡狀態）。
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> PEandCbranchClient::register);

		LOGGER.info("[{}] Forge Branch 已載入：ProjectE 精簡、便攜式轉化桌自動學習、鞘翅 EMC、修復護符兼容。",
				PEandCbranch.MOD_ID);
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			PEandCbranchNetwork.register();
			PEandCbranchProjectE.registerElytraEmc();
		});
	}

}
