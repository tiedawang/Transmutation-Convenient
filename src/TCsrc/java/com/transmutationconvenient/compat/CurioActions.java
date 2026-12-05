package com.transmutationconvenient.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;

/**
 * Curios 行動的安全入口。
 *
 * <p>這個類別不直接引用任何 Curios 類別；只有在 Curios 已載入時才用反射呼叫
 * {@link CuriosCompat}。因此 Curios 缺席時，攻擊事件不會因為缺類而崩潰。
 */
public final class CurioActions {

	private static final String COMPAT_CLASS = "com.transmutationconvenient.compat.CuriosCompat";

	private CurioActions() {
	}

	/** 玩家身上是否戴著 連擊石（Curios 吊墜或護符）。 */
	public static boolean hasOneSevenStone(Player player) {
		Object result = invoke("hasOneSevenStone", Player.class, player);
		return result instanceof Boolean value && value;
	}

	private static Object invoke(String method, Class<?> parameter, Object argument) {
		if (!ModList.get().isLoaded("curios")) {
			return null;
		}
		try {
			return Class.forName(COMPAT_CLASS)
					.getMethod(method, parameter)
					.invoke(null, argument);
		} catch (ReflectiveOperationException | LinkageError error) {
			return null;
		}
	}
}
