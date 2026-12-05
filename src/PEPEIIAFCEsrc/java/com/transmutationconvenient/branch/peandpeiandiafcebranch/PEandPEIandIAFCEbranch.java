package com.transmutationconvenient.branch.peandpeiandiafcebranch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PEandPEIandIAFCEbranch 的識別碼與共用常數。
 *
 * <p>Forge 入口在 {@code PEandPEIandIAFCEbranchMod}；這一類只放 Branch 常數，避免與 Mixin 套件混淆。
 */
public final class PEandPEIandIAFCEbranch {

	public static final String MOD_ID = "transmutationconvenient_peandpeiandiafcebranch";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** 社區版龍爐配方類別；原版冰火沒有這個類別。 */
	public static final String CE_DRAGON_FORGE_RECIPE =
			"com.iafenvoy.iceandfire.recipe.DragonForgeRecipe";

	private PEandPEIandIAFCEbranch() {
	}
}
