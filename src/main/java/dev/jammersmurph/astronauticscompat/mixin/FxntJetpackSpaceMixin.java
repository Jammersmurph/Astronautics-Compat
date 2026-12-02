package dev.jammersmurph.astronauticscompat.mixin;

import com.encdata.astronautics.space.SpaceConstants;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.fxnt.fxntstorage.backpack.upgrade.jetpack.JetpackHandler", remap = false)
public abstract class FxntJetpackSpaceMixin {
    @Shadow @Final private Player player;

    @Inject(method = "getDistanceToGround", at = @At("HEAD"), cancellable = true)
    private static void compat$voidFlight(Player player, CallbackInfoReturnable<Double> cir) {
        if (SpaceConstants.isSpace(player.level())) cir.setReturnValue(-1.0);
    }

    @WrapOperation(method = {"executeClient", "executeServer", "toggleHover", "toggleAlternateFlight", "stopFlight"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setNoGravity(Z)V"))
    private void compat$gravity(Player player, boolean requested, Operation<Void> original) {
        original.call(player, requested || SpaceConstants.isSpace(player.level()) && player.isNoGravity());
    }

    @ModifyConstant(method = "calculateVerticalSpeed", constant = @Constant(doubleValue = -.44))
    private double compat$coast(double normal) {
        return SpaceConstants.isSpace(player.level()) && player.isNoGravity() ? player.getDeltaMovement().y : normal;
    }
}
