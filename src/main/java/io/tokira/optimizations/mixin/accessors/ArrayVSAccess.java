package io.tokira.optimizations.mixin.accessors;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.world.phys.shapes.ArrayVoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ArrayVoxelShape.class)
public interface ArrayVSAccess extends VoxelShapeAccess {
    @Accessor("xs")
    DoubleList tokira$getXPoints();

    @Accessor("ys")
    DoubleList tokira$getYPoints();

    @Accessor("zs")
    DoubleList tokira$getZPoints();
}
