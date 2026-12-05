package com.transmutationconvenient.branch.peandcbranch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PEandCbranch 的識別碼與共用常數。
 *
 * <p>Forge 入口在 {@code PEandCbranchMod}；這一類只放 Branch 常數，避免與 Mixin 套件混淆。
 */
public final class PEandCbranch {

	public static final String MOD_ID = "transmutationconvenient_peandcbranch";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private PEandCbranch() {
	}
}
