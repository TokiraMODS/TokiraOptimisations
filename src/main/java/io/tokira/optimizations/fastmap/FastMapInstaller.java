package io.tokira.optimizations.fastmap;

import io.tokira.optimizations.config.OptimizationSettings;
import io.tokira.optimizations.duck.FastMapStateHolder;
import io.tokira.optimizations.mixin.accessors.StateHolderAccess;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.Collection;

/** Builds and attaches one shared matrix for a group of sibling states. */
public final class FastMapInstaller {
    private FastMapInstaller() {
    }

    @SuppressWarnings("unchecked")
    public static <S extends StateHolder<?, S>> void initialize(Collection<S> states, boolean compact) {
        if (states.isEmpty()) {
            return;
        }
        S sample = states.iterator().next();
        Property<?>[] keys = ((StateHolderAccess) sample).tokira$propertyKeys();
        FastMap<S> table = new FastMap<>(keys, compact);
        for (S state : states) {
            int index = table.insertAtIndex(state, StateHolder::getValue);
            ((FastMapStateHolder<S>) state).tokira$setStateMap(table, index);
        }
    }

    public static Comparable<?> resolvePropertyValue(
            Comparable<?>[] vanillaValues,
            FastMap<?> table,
            int tableIndex,
            int propertyIndex
    ) {
        if (vanillaValues != null) {
            return vanillaValues[propertyIndex];
        }
        if (table == null) {
            throw new IllegalStateException("Property values were cleared before the fast map was installed");
        }
        int valueIndex = table.getValueIndex(tableIndex, propertyIndex);
        return table.getProperties()[propertyIndex].getPossibleValues().get(valueIndex);
    }
}
