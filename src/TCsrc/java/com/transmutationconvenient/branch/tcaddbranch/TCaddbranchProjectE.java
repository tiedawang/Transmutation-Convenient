package com.transmutationconvenient.branch.tcaddbranch;

import com.transmutationconvenient.registry.ModItems;
import moze_intel.projecte.api.ProjectEAPI;
import moze_intel.projecte.api.imc.CustomEMCRegistration;
import moze_intel.projecte.api.imc.IMCMethods;
import moze_intel.projecte.api.nss.NSSItem;
import net.minecraftforge.fml.InterModComms;

/**
 * TCaddbranch 中直接引用 ProjectE 型別的初始化程式。
 *
 * <p>只有確認 ProjectE 已載入後才會載入這個類別；{@code TCaddbranchMod}
 * 本身不留下任何 ProjectE 型別，缺少 ProjectE 時才能安全地自我停用。
 */
final class TCaddbranchProjectE {

	private TCaddbranchProjectE() {
	}

	/** 連擊石沒有合成配方；EMC 直接以使用者指定的 16000 註冊。 */
	static void registerOneSevenStoneEmc() {
		InterModComms.sendTo(
				ProjectEAPI.PROJECTE_MODID,
				IMCMethods.REGISTER_CUSTOM_EMC,
				() -> new CustomEMCRegistration(
						NSSItem.createItem(ModItems.ONE_SEVEN_STONE.get()), 16_000L));
	}
}
