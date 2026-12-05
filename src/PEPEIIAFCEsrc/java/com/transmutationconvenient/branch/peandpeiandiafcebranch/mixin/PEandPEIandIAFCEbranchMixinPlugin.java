package com.transmutationconvenient.branch.peandpeiandiafcebranch.mixin;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * PEandPEIandIAFCEbranch 的 Mixin 開關。
 *
 * <p>這裡的 guard 需要 ProjectE、Ice and Fire 與 ProjectE Integration 三者同時存在；
 * 任一缺席都不套用。
 */
public final class PEandPEIandIAFCEbranchMixinPlugin implements IMixinConfigPlugin {

	@Override
	public void onLoad(String mixinPackage) {
	}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		return LoadingModList.get().getModFileById("projecte") != null
				&& LoadingModList.get().getModFileById("iceandfire") != null
				&& LoadingModList.get().getModFileById("projecteintegration") != null;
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
