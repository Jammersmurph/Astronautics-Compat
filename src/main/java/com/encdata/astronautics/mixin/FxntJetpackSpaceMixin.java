package com.encdata.astronautics.mixin;

import com.encdata.astronautics.space.JetpackSpaceSupport;
import com.encdata.astronautics.space.SpaceConstants;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Optional FXNT Storage 1.3.9 compatibility; no dependency on its classes at load time. */
@Pseudo
@Mixin(targets = "net.fxnt.fxntstorage.backpack.upgrade.jetpack.JetpackHandler", remap = false)
public abstract class FxntJetpackSpaceMixin {
    @Shadow @Final private Player player;

    @Inject(method = "getDistanceToGround", at = @At("HEAD"), cancellable = true)
    private static void astronautics$allowThrustWithoutTerrain(Player player, CallbackInfoReturnable<Double> cir) {
        // FXNT uses -1 for permitted void flight. Space has no planetary ground/height limit.
        // This also avoids its long downward ray cast across large space coordinates.
        if (SpaceConstants.isSpace(player.level())) cir.setReturnValue(-1.0);
    }

    @WrapOperation(method = {"executeClient", "executeServer", "toggleHover", "toggleAlternateFlight", "stopFlight"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setNoGravity(Z)V"))
    private void astronautics$preserveVacuumGravity(Player player, boolean requested, Operation<Void> original) {
        original.call(player, JetpackSpaceSupport.noGravity(requested,
                SpaceConstants.isSpace(player.level()), player.isNoGravity()));
    }

    @ModifyConstant(method = "calculateVerticalSpeed", constant = @Constant(doubleValue = -0.44))
    private double astronautics$noArtificialFallInVacuum(double normalTarget) {
        return JetpackSpaceSupport.passiveVerticalTarget(normalTarget, player.getDeltaMovement().y,
                SpaceConstants.isSpace(player.level()) && player.isNoGravity());
    }
}
