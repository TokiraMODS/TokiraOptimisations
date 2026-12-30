package io.tokira.optimizations.duck;

import net.minecraft.world.phys.shapes.VoxelShape;

/** Access to the private per-block-state cache through its mixin. */
public interface BlockStateCacheAccess {
    VoxelShape getCollisionShape();

    void setCollisionShape(VoxelShape shape);

    boolean[] getFaceSturdy();

    void setFaceSturdy(boolean[] faceSturdy);
}
