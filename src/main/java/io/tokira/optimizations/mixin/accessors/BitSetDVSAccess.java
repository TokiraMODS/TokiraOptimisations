package io.tokira.optimizations.mixin.accessors;

import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.BitSet;

@Mixin(BitSetDiscreteVoxelShape.class)
public interface BitSetDVSAccess extends DiscreteVSAccess {
    @Accessor("storage")
    BitSet tokira$getStorage();

    @Accessor("xMin") int tokira$getXMin();
    @Accessor("yMin") int tokira$getYMin();
    @Accessor("zMin") int tokira$getZMin();
    @Accessor("xMax") int tokira$getXMax();
    @Accessor("yMax") int tokira$getYMax();
    @Accessor("zMax") int tokira$getZMax();
}
