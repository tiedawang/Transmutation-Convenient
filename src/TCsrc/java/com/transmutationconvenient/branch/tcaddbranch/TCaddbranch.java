package com.transmutationconvenient.branch.tcaddbranch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * TCaddbranch 的識別碼與共用常數。
 *
 * <p>Forge 入口在 {@code TCaddbranchMod}。Branch 自己的 mod id 是
 * {@link #MOD_ID}；方塊、物品與配方仍使用 Root 的 {@link #CONTENT_NAMESPACE}，
 * 這樣舊存檔、既有配方與 Curios 標籤都不用改名。
 */
public final class TCaddbranch {

	public static final String MOD_ID = "transmutationconvenient_tcaddbranch";

	/** 內容（方塊、物品、配方、資源）沿用的命名空間，等於 Root 的 mod id。 */
	public static final String CONTENT_NAMESPACE = "transmutationconvenient";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private TCaddbranch() {
	}
}
