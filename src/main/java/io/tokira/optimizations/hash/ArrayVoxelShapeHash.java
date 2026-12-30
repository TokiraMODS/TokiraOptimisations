package io.tokira.optimizations.hash;

import io.tokira.optimizations.mixin.accessors.ArrayVSAccess;

import java.util.Objects;

public final class ArrayVoxelShapeHash {
    public static final ArrayVoxelShapeHash INSTANCE = new ArrayVoxelShapeHash();

    private ArrayVoxelShapeHash() {
    }

    public int hashCode(ArrayVSAccess shape) {
        return 31 * Objects.hash(
                shape.tokira$getXPoints(),
                shape.tokira$getYPoints(),
                shape.tokira$getZPoints()
        ) + DiscreteVSHash.INSTANCE.hashCode(shape.tokira$getShape());
    }

    public boolean equals(ArrayVSAccess a, ArrayVSAccess b) {
        if (a == b) return true;
        if (a == null || b == null) return false;
        return Objects.equals(a.tokira$getXPoints(), b.tokira$getXPoints())
                && Objects.equals(a.tokira$getYPoints(), b.tokira$getYPoints())
                && Objects.equals(a.tokira$getZPoints(), b.tokira$getZPoints())
                && DiscreteVSHash.INSTANCE.equals(a.tokira$getShape(), b.tokira$getShape());
    }
}
