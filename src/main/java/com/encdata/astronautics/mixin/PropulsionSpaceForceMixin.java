package com.encdata.astronautics.mixin;

import com.encdata.astronautics.space.SpaceConstants;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Extend Propulsion's existing Astronautics force routing to dynamic space-grid levels. */
@Pseudo
@Mixin(targets = "dev.propulsionteam.propulsionsimulated.content.thruster.SimulatedThrustAdapter", remap = false)
public abstract class PropulsionSpaceForceMixin {
    @ModifyExpressionValue(
            method = "applyImpulseAtPoint(Ldev/ryanhcode/sable/sublevel/ServerSubLevel;Lorg/joml/Vector3d;Lorg/joml/Vector3d;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/ResourceLocation;equals(Ljava/lang/Object;)Z"))
    private static boolean astronautics$routeAllSpaceFrames(boolean original, ServerSubLevel ship,
                                                            Vector3d point, Vector3d impulse) {
        return original || SpaceConstants.isSpace(ship.getLevel());
    }
}
