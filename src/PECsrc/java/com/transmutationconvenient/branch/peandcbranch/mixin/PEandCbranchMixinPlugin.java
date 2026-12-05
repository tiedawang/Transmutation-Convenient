package com.transmutationconvenient.branch.peandcbranch.mixin;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * PEandCbranch 的 Mixin 開關。
 *
 * <p>Branch 的 Mixin 目標全部在 ProjectE 裡。ProjectE 不存在時，Forge 仍會載入
 * Branch 的 Mixin 設定；如果直接套用，找不到目標類別會讓啟動失敗。這裡在 Mixin
 * 套用前先檢查 ProjectE 是否在載入清單中，缺席時整份設定都不套用。
 */
public final class PEandCbranchMixinPlugin implements IMixinConfigPlugin {

	private static final String PROJECTE_MOD_ID = "projecte";

	@Override
	public void onLoad(String mixinPackage) {
	}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		return LoadingModList.get().getModFileById(PROJECTE_MOD_ID) != null;
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
	}

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass,
			String mixinClassName, IMixinInfo mixinInfo) {
	}

	@Override
	public void postApply(String targetClassName, ClassNode targetClass,
			String mixinClassName, IMixinInfo mixinInfo) {
	}
}
