package dev.jammersmurph.astronauticscompat.mixin;

import com.encdata.astronautics.content.misc.OxygenStorage;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(OxygenStorage.class)
public abstract class OxygenStorageMixin {
    @ModifyReturnValue(method = "get", at = @At("RETURN"))
    private static int compat$nonnegative(int amount) { return Math.max(0, amount); }
}
