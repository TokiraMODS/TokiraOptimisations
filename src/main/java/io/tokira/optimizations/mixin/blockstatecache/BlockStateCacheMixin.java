package io.tokira.optimizations.mixin.blockstatecache;

import io.tokira.optimizations.cache.BlockStateCacheDeduper;
import io.tokira.optimizations.duck.BlockStateCacheAccess;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Direct access to the private BlockStateBase.Cache fields. */
@Mixin(targets = "net.minecraft.world.level.block.state.BlockBehaviour$BlockStateBase$Cache")
public class BlockStateCacheMixin implements BlockStateCacheAccess {
    @Shadow
    @Final
    @Mutable
    public VoxelShape collisionShape;

    @Shadow
    @Final
    @Mutable
    private boolean[] faceSturdy;

    /** Run after vanilla has computed both cache values. */
    @Inject(method = "<init>", at = @At("TAIL"))
    private void tokira$deduplicateCache(CallbackInfo ci) {
        BlockStateCacheDeduper.deduplicate(this);
    }

    @Override
    public VoxelShape getCollisionShape() {
        return this.collisionShape;
    }

    @Override
    public void setCollisionShape(VoxelShape shape) {
        this.collisionShape = shape;
    }

    @Override
    public boolean[] getFaceSturdy() {
        return this.faceSturdy;
    }

    @Override
    public void setFaceSturdy(boolean[] faceSturdy) {
        this.faceSturdy = faceSturdy;
    }
}
