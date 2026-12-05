package com.transmutationconvenient.branch.tcaddbranch;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * TCaddbranch 的 Mixin 開關。
 *
 * <p>ProjectE 缺席時整份設定不套用；Embeddium 的 {@code WorldSlice} mixin
 * 只在 Embeddium 存在時套用（它同時有 {@code @Pseudo}，這裡是第二道保險）。
 */
public final class TCaddbranchMixinPlugin implements IMixinConfigPlugin {

	@Override
	public void onLoad(String mixinPackage) {
	}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		if (LoadingModList.get().getModFileById("projecte") == null) {
			return false;
		}
		if (mixinClassName.endsWith("EmbeddiumWorldSliceMixin")) {
			return LoadingModList.get().getModFileById("embeddium") != null;
		}
		return true;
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
