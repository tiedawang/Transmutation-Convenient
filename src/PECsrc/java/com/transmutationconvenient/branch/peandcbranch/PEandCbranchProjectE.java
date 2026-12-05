package com.transmutationconvenient.branch.peandcbranch;

import moze_intel.projecte.api.ProjectEAPI;
import moze_intel.projecte.api.imc.CustomEMCRegistration;
import moze_intel.projecte.api.imc.IMCMethods;
import moze_intel.projecte.api.nss.NSSItem;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.InterModComms;

/**
 * PEandCbranch 中直接引用 ProjectE 型別的初始化程式。
 *
 * <p>只有確認 ProjectE 已載入後才會載入這個類別；{@code PEandCbranchMod}
 * 本身不留下任何 ProjectE 型別，缺少 ProjectE 時才能安全地自我停用。
 */
final class PEandCbranchProjectE {

	private PEandCbranchProjectE() {
	}

	/**
	 * 把鞘翅的基礎 EMC 值註冊進 ProjectE 的 EMC 表（無 NBT 的鞘翅 = 5000）。
	 *
	 * <p>帶耐久／附魔的鞘翅由 {@code NBTManagerMixin} 在查值時一律回報 5000；
	 * 兩邊合起來才是完整的「鞘翅 EMC 恆為 5000」。
	 */
	static void registerElytraEmc() {
		InterModComms.sendTo(
				ProjectEAPI.PROJECTE_MODID,
				IMCMethods.REGISTER_CUSTOM_EMC,
				() -> new CustomEMCRegistration(NSSItem.createItem(Items.ELYTRA), 5_000L));
	}
}
