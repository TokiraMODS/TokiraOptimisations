package io.tokira.optimizations.fastmap;

import net.minecraft.world.level.block.state.properties.Property;

import java.util.ArrayList;
import java.util.List;

/**
 * Maps a complete property-value assignment to a state. All states of one
 * StateDefinition share this matrix instead of retaining neighbor arrays.
 */
public final class FastMap<Value> {
    private final Property<?>[] properties;
    private final List<FastMapKey> keys;
    private final Object[] valueMatrix;

    public FastMap(Property<?>[] properties, boolean compact) {
        this.properties = properties.clone();
        this.keys = new ArrayList<>(properties.length);
        int factorUpTo = 1;
        for (Property<?> property : properties) {
            for (int i = 0; i < property.getPossibleValues().size(); i++) {
                if (internalIndex(property, property.getPossibleValues().get(i)) != i) {
                    throw new IllegalStateException("Property value index mismatch for " + property.getName());
                }
            }
            FastMapKey nextKey = compact
                    ? new CompactFastMapKey(factorUpTo, property.getPossibleValues().size())
                    : BinaryFastMapKey.create(factorUpTo, property.getPossibleValues().size());
            keys.add(nextKey);
            factorUpTo *= nextKey.getFactorToNext();
        }
        this.valueMatrix = new Object[factorUpTo];
    }

    /** Returns the state obtained by replacing one property value. */
    public Value with(int oldIndex, int propertyIndex, int valueIndex) {
        int newIndex = keys.get(propertyIndex).replaceIn(oldIndex, valueIndex);
        if (newIndex < 0 || valueMatrix[newIndex] == null) {
            throw new IllegalArgumentException(
                    "Invalid state lookup: replacing property " + propertyIndex + " with value " + valueIndex
                            + " in state index " + oldIndex
            );
        }
        @SuppressWarnings("unchecked")
        Value value = (Value) valueMatrix[newIndex];
        return value;
    }

    public int getIndexOf(Value state, PropertyValueGetter<Value> getter) {
        int id = 0;
        for (int i = 0; i < properties.length; i++) {
            int valueIndex = internalIndex(properties[i], getter.getValue(state, properties[i]));
            if (valueIndex < 0) {
                throw new IllegalArgumentException("Unknown value for property " + properties[i].getName());
            }
            id += keys.get(i).toPartialMapIndex(valueIndex);
        }
        return id;
    }

    public int insertAtIndex(Value state, PropertyValueGetter<Value> getter) {
        int index = getIndexOf(state, getter);
        if (valueMatrix[index] != null) {
            throw new IllegalStateException("Duplicate state table slot " + index);
        }
        valueMatrix[index] = state;
        return index;
    }

    public int getValueIndex(int stateIndex, int propertyIndex) {
        return keys.get(propertyIndex).getIndexIn(stateIndex);
    }

    public Property<?>[] getProperties() {
        return properties;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static int internalIndex(Property<?> property, Comparable<?> value) {
        return ((Property) property).getInternalIndex(value);
    }

    @FunctionalInterface
    public interface PropertyValueGetter<Owner> {
        Comparable<?> getValue(Owner state, Property<?> property);
    }
}
