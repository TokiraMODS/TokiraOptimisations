package io.tokira.optimizations.mixin.accessors;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.SliceShape;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SliceShape.class)
public interface SliceShapeAccess extends VoxelShapeAccess {
    @Accessor("delegate") VoxelShape tokira$getDelegate();
    @Accessor("axis") Direction.Axis tokira$getAxis();
}
