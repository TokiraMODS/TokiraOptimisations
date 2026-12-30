package io.tokira.optimizations.cache;

import io.tokira.optimizations.duck.BlockStateCacheAccess;
import io.tokira.optimizations.hash.VoxelShapeHash;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Interns structurally identical collision shapes and face-sturdiness arrays.
 * The shape comparison includes discrete voxel-grid data, not just merged
 * AABBs, to avoid conflating shapes with different grid data. Duplicate shapes
 * are not modified: only the cache's references are replaced with canonical ones.
 */
public final class BlockStateCacheDeduper {
    private static final Map<ShapeKey, VoxelShape> SHAPES = new ConcurrentHashMap<>();
    private static final Map<FaceKey, boolean[]> FACE_STURDY = new ConcurrentHashMap<>();

    private BlockStateCacheDeduper() {
    }

    /** Called after vanilla has computed a cache's shape and face data. */
    public static void deduplicate(BlockStateCacheAccess cache) {
        if (cache == null) {
            return;
        }

        VoxelShape shape = cache.getCollisionShape();
        if (shape != null) {
            ShapeKey key = new ShapeKey(shape);
            VoxelShape canonical = SHAPES.computeIfAbsent(key, ignored -> shape);
            cache.setCollisionShape(canonical);
        }

        boolean[] faces = cache.getFaceSturdy();
        if (faces != null) {
            FaceKey key = new FaceKey(faces);
            boolean[] canonical = FACE_STURDY.computeIfAbsent(key, ignored -> key.values);
            cache.setFaceSturdy(canonical);
        }
    }

    private static final class ShapeKey {
        private final VoxelShape shape;
        private final int hashCode;

        private ShapeKey(VoxelShape shape) {
            this.shape = shape;
            this.hashCode = VoxelShapeHash.INSTANCE.hashCode(shape);
        }

        @Override
        public boolean equals(Object other) {
            return this == other || other instanceof ShapeKey key
                    && VoxelShapeHash.INSTANCE.equals(this.shape, key.shape);
        }

        @Override
        public int hashCode() {
            return hashCode;
        }
    }

    private static final class FaceKey {
        private final boolean[] values;
        private final int hashCode;

        private FaceKey(boolean[] values) {
            this.values = values.clone();
            this.hashCode = Arrays.hashCode(this.values);
        }

        @Override
        public boolean equals(Object other) {
            return this == other || other instanceof FaceKey key && Arrays.equals(this.values, key.values);
        }

        @Override
        public int hashCode() {
            return hashCode;
        }
    }
}
