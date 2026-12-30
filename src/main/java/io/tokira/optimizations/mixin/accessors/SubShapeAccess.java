package io.tokira.optimizations.mixin.accessors;

import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.phys.shapes.SubShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SubShape.class)
public interface SubShapeAccess extends DiscreteVSAccess {
    @Accessor("parent") DiscreteVoxelShape tokira$getParent();
    @Accessor("startX") int tokira$getStartX();
    @Accessor("startY") int tokira$getStartY();
    @Accessor("startZ") int tokira$getStartZ();
    @Accessor("endX") int tokira$getEndX();
    @Accessor("endY") int tokira$getEndY();
    @Accessor("endZ") int tokira$getEndZ();
}
