package io.tokira.optimizations.mixin;

import io.tokira.optimizations.config.OptimizationSettings;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/** Applies the configuration-dependent mixins before their targets are loaded. */
public final class TokiraMixinConfig implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
        OptimizationSettings.load();
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String name = mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1);
        OptimizationSettings settings = OptimizationSettings.get();
        return switch (name) {
            case "FastMapStateHolderMixin", "StateDefinitionMixin", "StateHolderAccess" ->
                    settings.neighborLookup();
            case "PatchedDataComponentMapMixin" -> settings.dataComponentEmptyMap();
            case "BlockStateCacheMixin", "ArrayVSAccess", "BitSetDVSAccess",
                 "DiscreteVSAccess", "SliceShapeAccess", "SubShapeAccess", "VoxelShapeAccess" ->
                    settings.blockstateCacheDedup();
            default -> true;
        };
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
