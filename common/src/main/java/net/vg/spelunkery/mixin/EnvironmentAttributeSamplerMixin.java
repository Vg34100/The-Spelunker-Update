package net.vg.spelunkery.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla reads the per-tick cache twice ("if (cache != null) return cache"). When world generation threads ask for
 * a value (e.g. the moon phase while spawning mobs into new chunks) while the server tick clears the cache, the
 * second read can be null and the game crashes. Read it once.
 */
@Mixin(targets = "net.minecraft.world.attribute.EnvironmentAttributeSystem$ValueSampler")
public abstract class EnvironmentAttributeSamplerMixin<V> {
    @Shadow
    private V cachedTickValue;

    @Shadow
    private V computeValueNotPositional() {
        throw new AssertionError();
    }

    @Inject(method = "getDimensionValue", at = @At("HEAD"), cancellable = true)
    private void spelunkery$readCacheOnce(CallbackInfoReturnable<V> cir) {
        V cached = this.cachedTickValue;
        if (cached == null) {
            cached = this.computeValueNotPositional();
            this.cachedTickValue = cached;
        }
        cir.setReturnValue(cached);
    }
}
