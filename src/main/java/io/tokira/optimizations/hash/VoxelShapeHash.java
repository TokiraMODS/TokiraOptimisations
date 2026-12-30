package io.tokira.optimizations.hash;

import io.tokira.optimizations.mixin.accessors.ArrayVSAccess;
import io.tokira.optimizations.mixin.accessors.SliceShapeAccess;
import io.tokira.optimizations.mixin.accessors.VoxelShapeAccess;
import net.minecraft.world.phys.shapes.CubeVoxelShape;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Structural equality that retains discrete-grid details hidden by AABBs. */
public final class VoxelShapeHash {
    public static final VoxelShapeHash INSTANCE = new VoxelShapeHash();

    private VoxelShapeHash() {
    }

    public int hashCode(VoxelShape shape) {
        return hashCode((VoxelShapeAccess) shape);
    }

    public int hashCode(VoxelShapeAccess shape) {
        if (shape instanceof SliceShapeAccess access) {
            return SliceShapeHash.INSTANCE.hashCode(access);
        }
        if (shape instanceof ArrayVSAccess access) {
            return ArrayVoxelShapeHash.INSTANCE.hashCode(access);
        }
        if (shape instanceof CubeVoxelShape) {
            return DiscreteVSHash.INSTANCE.hashCode(shape.tokira$getShape());
        }
        return shape.hashCode();
    }

    public boolean equals(VoxelShape a, VoxelShape b) {
        return equals((VoxelShapeAccess) a, (VoxelShapeAccess) b);
    }

    public boolean equals(VoxelShapeAccess a, VoxelShapeAccess b) {
        if (a == b) return true;
        if (a == null || b == null || a.getClass() != b.getClass()) return false;
        if (a instanceof SliceShapeAccess access) {
            return SliceShapeHash.INSTANCE.equals(access, (SliceShapeAccess) b);
        }
        if (a instanceof ArrayVSAccess access) {
            return ArrayVoxelShapeHash.INSTANCE.equals(access, (ArrayVSAccess) b);
        }
        if (a instanceof CubeVoxelShape) {
            return DiscreteVSHash.INSTANCE.equals(a.tokira$getShape(), b.tokira$getShape());
        }
        return a.equals(b);
    }
}
