package com.transmutationconvenient.compat;

import com.transmutationconvenient.registry.ModItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * TCaddbranch 的 Curios 兼容：把 連擊石註冊成吊墜／護符。
 *
 * <p>只有在 Curios 已載入時才由 Branch 入口用反射呼叫；Curios 缺席時
 * 不會載入任何 Curios 類別。
 */
public final class CuriosCompat {

	private CuriosCompat() {
	}

	public static void register() {
		CuriosApi.registerCurio(ModItems.ONE_SEVEN_STONE.get(), new OneSevenStoneCurio());
	}

	/** 玩家身上是否戴著 連擊石；客戶端與伺服器都可以查。 */
	public static boolean hasOneSevenStone(Player player) {
		return CuriosApi.getCuriosInventory(player)
				.resolve()
				.flatMap(handler -> handler.findFirstCurio(ModItems.ONE_SEVEN_STONE.get()))
				.isPresent();
	}

	/**
	 * 連擊石：物品本身不需要 curio tick；效果由攻擊事件查詢佩戴狀態。
	 * 這裡只需要讓 Curios 接受它作為飾品。
	 */
	private static final class OneSevenStoneCurio implements ICurioItem {

		@Override
		public boolean hasCurioCapability(ItemStack stack) {
			return true;
		}
	}
}
