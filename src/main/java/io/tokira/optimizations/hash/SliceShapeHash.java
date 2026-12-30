package io.tokira.optimizations.hash;

import io.tokira.optimizations.mixin.accessors.SliceShapeAccess;

import java.util.Objects;

public final class SliceShapeHash {
    public static final SliceShapeHash INSTANCE = new SliceShapeHash();

    private SliceShapeHash() {
    }

    public int hashCode(SliceShapeAccess shape) {
        int result = Objects.hashCode(shape.tokira$getAxis());
        result = 31 * result + DiscreteVSHash.INSTANCE.hashCode(shape.tokira$getShape());
        return 31 * result + VoxelShapeHash.INSTANCE.hashCode(shape.tokira$getDelegate());
    }

    public boolean equals(SliceShapeAccess a, SliceShapeAccess b) {
        if (a == b) return true;
        if (a == null || b == null) return false;
        return Objects.equals(a.tokira$getAxis(), b.tokira$getAxis())
                && VoxelShapeHash.INSTANCE.equals(a.tokira$getDelegate(), b.tokira$getDelegate())
                && DiscreteVSHash.INSTANCE.equals(a.tokira$getShape(), b.tokira$getShape());
    }
}
