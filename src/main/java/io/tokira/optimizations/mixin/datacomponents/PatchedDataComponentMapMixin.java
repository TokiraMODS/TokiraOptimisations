package io.tokira.optimizations.mixin.datacomponents;

import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.PatchedDataComponentMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Shares one immutable empty patch map between component holders. */
@Mixin(PatchedDataComponentMap.class)
public abstract class PatchedDataComponentMapMixin {
    @Shadow
    private Reference2ObjectMap<DataComponentType<?>, Object> patch;

    @Shadow
    private boolean copyOnWrite;

    /** Canonicalize the two-argument constructor used by fromPatch and copy. */
    @Inject(
            method = "<init>(Lnet/minecraft/core/component/DataComponentMap;Lit/unimi/dsi/fastutil/objects/Reference2ObjectMap;Z)V",
            at = @At("TAIL"),
            require = 1
    )
    private void tokira$shareEmptyOnConstruction(CallbackInfo ci) {
        tokira$shareIfEmpty();
    }

    @Inject(
            method = {
                    "applyPatch(Lnet/minecraft/core/component/DataComponentPatch;)V",
                    "restorePatch(Lnet/minecraft/core/component/DataComponentPatch;)V",
                    "clearPatch()V",
                    "setAll(Lnet/minecraft/core/component/DataComponentMap;)V"
            },
            at = @At("RETURN"),
            require = 4
    )
    private void tokira$shareAfterPatch(CallbackInfo ci) {
        tokira$shareIfEmpty();
    }

    @Inject(
            method = "set(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;",
            at = @At("RETURN"),
            require = 1
    )
    private void tokira$shareAfterSet(CallbackInfoReturnable<?> cir) {
        tokira$shareIfEmpty();
    }

    @Inject(
            method = "set(Lnet/minecraft/core/component/TypedDataComponent;)Ljava/lang/Object;",
            at = @At("RETURN"),
            require = 1
    )
    private void tokira$shareAfterSetTyped(CallbackInfoReturnable<?> cir) {
        tokira$shareIfEmpty();
    }

    @Inject(
            method = "remove(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;",
            at = @At("RETURN"),
            require = 1
    )
    private void tokira$shareAfterRemove(CallbackInfoReturnable<?> cir) {
        tokira$shareIfEmpty();
    }

    @Unique
    private void tokira$shareIfEmpty() {
        if (this.patch != null && this.patch.isEmpty()) {
            // Normal copy-on-write mutation allocates a private map before changing
            // the patch, so the shared empty map is not modified by that path.
            this.patch = Reference2ObjectMaps.emptyMap();
            this.copyOnWrite = true;
        }
    }
}
