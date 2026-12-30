package io.tokira.optimizations.hash;

import io.tokira.optimizations.mixin.accessors.BitSetDVSAccess;
import io.tokira.optimizations.mixin.accessors.DiscreteVSAccess;
import io.tokira.optimizations.mixin.accessors.SubShapeAccess;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;

import java.util.Objects;

/** Structural equality for Minecraft's discrete voxel grids. */
public final class DiscreteVSHash {
    public static final DiscreteVSHash INSTANCE = new DiscreteVSHash();

    private DiscreteVSHash() {
    }

    public int hashCode(DiscreteVoxelShape shape) {
        return hashCode((DiscreteVSAccess) shape);
    }

    public int hashCode(DiscreteVSAccess shape) {
        int result = shape.tokira$getXSize();
        result = 31 * result + shape.tokira$getYSize();
        result = 31 * result + shape.tokira$getZSize();
        if (shape instanceof SubShapeAccess access) {
            result = 31 * result + access.tokira$getStartX();
            result = 31 * result + access.tokira$getStartY();
            result = 31 * result + access.tokira$getStartZ();
            result = 31 * result + access.tokira$getEndX();
            result = 31 * result + access.tokira$getEndY();
            result = 31 * result + access.tokira$getEndZ();
            return 31 * result + hashCode((DiscreteVSAccess) access.tokira$getParent());
        }
        if (shape instanceof BitSetDVSAccess access) {
            result = 31 * result + access.tokira$getXMin();
            result = 31 * result + access.tokira$getYMin();
            result = 31 * result + access.tokira$getZMin();
            result = 31 * result + access.tokira$getXMax();
            result = 31 * result + access.tokira$getYMax();
            result = 31 * result + access.tokira$getZMax();
            return 31 * result + Objects.hashCode(access.tokira$getStorage());
        }
        return 31 * result + Objects.hashCode(shape);
    }

    public boolean equals(DiscreteVoxelShape a, DiscreteVoxelShape b) {
        return equals((DiscreteVSAccess) a, (DiscreteVSAccess) b);
    }

    public boolean equals(DiscreteVSAccess a, DiscreteVSAccess b) {
        if (a == b) return true;
        if (a == null || b == null || a.getClass() != b.getClass()) return false;
        if (a.tokira$getXSize() != b.tokira$getXSize()
                || a.tokira$getYSize() != b.tokira$getYSize()
                || a.tokira$getZSize() != b.tokira$getZSize()) return false;
        if (a instanceof SubShapeAccess left) {
            SubShapeAccess right = (SubShapeAccess) b;
            return left.tokira$getEndX() == right.tokira$getEndX()
                    && left.tokira$getEndY() == right.tokira$getEndY()
                    && left.tokira$getEndZ() == right.tokira$getEndZ()
                    && left.tokira$getStartX() == right.tokira$getStartX()
                    && left.tokira$getStartY() == right.tokira$getStartY()
                    && left.tokira$getStartZ() == right.tokira$getStartZ()
                    && equals((DiscreteVSAccess) left.tokira$getParent(), (DiscreteVSAccess) right.tokira$getParent());
        }
        if (a instanceof BitSetDVSAccess left) {
            BitSetDVSAccess right = (BitSetDVSAccess) b;
            return left.tokira$getXMax() == right.tokira$getXMax()
                    && left.tokira$getYMax() == right.tokira$getYMax()
                    && left.tokira$getZMax() == right.tokira$getZMax()
                    && left.tokira$getXMin() == right.tokira$getXMin()
                    && left.tokira$getYMin() == right.tokira$getYMin()
                    && left.tokira$getZMin() == right.tokira$getZMin()
                    && left.tokira$getStorage().equals(right.tokira$getStorage());
        }
        return a.equals(b);
    }
}
