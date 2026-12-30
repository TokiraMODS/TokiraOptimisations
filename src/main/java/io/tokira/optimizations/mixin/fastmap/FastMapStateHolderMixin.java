package io.tokira.optimizations.mixin.fastmap;

import io.tokira.optimizations.config.OptimizationSettings;
import io.tokira.optimizations.duck.FastMapStateHolder;
import io.tokira.optimizations.fastmap.FastMap;
import io.tokira.optimizations.fastmap.FastMapInstaller;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Replaces per-state neighbor arrays and optionally the per-state property array. */
@Mixin(value = StateHolder.class, priority = 900)
public abstract class FastMapStateHolderMixin<O, S> implements FastMapStateHolder<S> {
    @Shadow
    @Final
    @Mutable
    private Comparable<?>[] propertyValues;

    @Shadow
    @Final
    protected O owner;

    @Unique
    private int tokira$tableIndex;

    @Unique
    private FastMap<S> tokira$table;

    /**
     * @author Tokira
     * @reason The shared matrix contains the same state selected by vanilla's property replacement.
     */
    @Overwrite
    private <T extends Comparable<T>, V extends T> S setValueInternal(
            Property<T> property,
            int propertyIndex,
            V value
    ) {
        int valueIndex = property.getInternalIndex(value);
        if (valueIndex < 0) {
            throw new IllegalArgumentException(
                    "Cannot set property " + property + " to " + value + " on " + this.owner
                            + ", it is not an allowed value"
            );
        }
        return this.tokira$table.with(this.tokira$tableIndex, propertyIndex, valueIndex);
    }

    @Redirect(
            method = {"getNullableValue", "lambda$getValues$0"},
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/level/block/state/StateHolder;propertyValues:[Ljava/lang/Comparable;",
                    opcode = Opcodes.GETFIELD,
                    args = "array=get"
            ),
            require = 2
    )
    private Comparable<?> tokira$readPropertyValue(Comparable<?>[] values, int index) {
        return FastMapInstaller.resolvePropertyValue(values, this.tokira$table, this.tokira$tableIndex, index);
    }

    @Override
    public void tokira$setStateMap(FastMap<S> table, int index) {
        this.tokira$table = table;
        this.tokira$tableIndex = index;
        if (OptimizationSettings.get().propertyStorage()) {
            this.propertyValues = null;
        }
    }
}
