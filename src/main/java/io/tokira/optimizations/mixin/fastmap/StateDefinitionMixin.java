package io.tokira.optimizations.mixin.fastmap;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.tokira.optimizations.config.OptimizationSettings;
import io.tokira.optimizations.fastmap.FastMapInstaller;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/** Installs the shared matrix while StateDefinition creates its finite state lists. */
@Mixin(StateDefinition.class)
public class StateDefinitionMixin {
    @Redirect(
            method = "createMultiPropertyStates",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;forEach(Ljava/util/function/BiConsumer;)V")
    )
    private static <O, S extends StateHolder<O, S>> void tokira$installMultiStateTable(
            Map<List<Comparable<?>>, S> states,
            BiConsumer<?, ?> unusedConsumer
    ) {
        FastMapInstaller.initialize(states.values(), OptimizationSettings.get().compactFastMap());
    }

    @Redirect(
            method = "createSinglePropertyStates(Ljava/lang/Object;Lnet/minecraft/world/level/block/state/StateDefinition$Factory;Lnet/minecraft/world/level/block/state/properties/Property;)Lcom/google/common/collect/ImmutableList;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/StateHolder;initializeNeighbors([[Ljava/lang/Object;)V"
            )
    )
    private static <S> void tokira$skipSingleNeighborArray(StateHolder<?, ?> instance, S[][] neighbors) {
        // The shared matrix is installed immediately after the list is built.
    }

    @WrapOperation(
            method = "createSinglePropertyStates(Ljava/lang/Object;Lnet/minecraft/world/level/block/state/StateDefinition$Factory;Lnet/minecraft/world/level/block/state/properties/Property;)Lcom/google/common/collect/ImmutableList;",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/google/common/collect/ImmutableList$Builder;build()Lcom/google/common/collect/ImmutableList;"
            )
    )
    private static <O, S extends StateHolder<O, S>, T extends Comparable<T>> ImmutableList<S> tokira$initSinglePropertyFastMap(
            ImmutableList.Builder<S> instance,
            Operation<ImmutableList<S>> original,
            O owner,
            StateDefinition.Factory<O, S> factory,
            Property<T> property
    ) {
        ImmutableList<S> states = original.call(instance);
        FastMapInstaller.initialize(states, OptimizationSettings.get().compactFastMap());
        return states;
    }
}
