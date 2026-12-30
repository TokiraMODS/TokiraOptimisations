package io.tokira.optimizations.mixin.accessors;

import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DiscreteVoxelShape.class)
public interface DiscreteVSAccess {
    @Accessor("xSize")
    int tokira$getXSize();

    @Accessor("ySize")
    int tokira$getYSize();

    @Accessor("zSize")
    int tokira$getZSize();
}
