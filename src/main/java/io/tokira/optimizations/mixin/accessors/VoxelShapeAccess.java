package io.tokira.optimizations.mixin.accessors;

import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(VoxelShape.class)
public interface VoxelShapeAccess {
    @Accessor("shape")
    DiscreteVoxelShape tokira$getShape();

    @Accessor("faces")
    @Nullable
    VoxelShape[] tokira$getFaces();
}
