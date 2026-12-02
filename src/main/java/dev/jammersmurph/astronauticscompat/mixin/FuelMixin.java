package dev.jammersmurph.astronauticscompat.mixin;

import com.encdata.astronautics.space.ThrusterFuelData;
import com.encdata.astronautics.space.ThrusterFuelDataLoader;
import com.google.gson.JsonElement;
import dev.jammersmurph.astronauticscompat.PropulsionFuels;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.material.FlowingFluid;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Map;

@Mixin(ThrusterFuelDataLoader.class)
public abstract class FuelMixin {
    @Shadow @Final private static Map<ResourceLocation, ThrusterFuelData> FUELS;
    @Shadow private static boolean reloadComplete;
    @Unique private static volatile Map<ResourceLocation, ThrusterFuelData> compat$fuels = Map.of();

    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("TAIL"))
    private void compat$publish(Map<ResourceLocation, JsonElement> files, ResourceManager manager,
                                ProfilerFiller profiler, CallbackInfo ci) {
        compat$fuels = Map.copyOf(FUELS);
    }

    @Unique private static ResourceLocation compat$still(ResourceLocation id) {
        if (id != null && BuiltInRegistries.FLUID.containsKey(id)
                && BuiltInRegistries.FLUID.get(id) instanceof FlowingFluid fluid)
            return BuiltInRegistries.FLUID.getKey(fluid.getSource());
        return id;
    }

    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private static void compat$get(ResourceLocation id, CallbackInfoReturnable<ThrusterFuelData> cir) {
        id = compat$still(id);
        ThrusterFuelData fuel = id == null ? null : compat$fuels.get(id);
        if (fuel == null && id != null) fuel = PropulsionFuels.get(id);
        cir.setReturnValue(fuel == null ? ThrusterFuelData.DEFAULT : fuel);
    }

    @Inject(method = "isFuel", at = @At("HEAD"), cancellable = true)
    private static void compat$isFuel(ResourceLocation id, CallbackInfoReturnable<Boolean> cir) {
        id = compat$still(id);
        if (id == null) { cir.setReturnValue(false); return; }
        boolean builtin = id.equals(ResourceLocation.withDefaultNamespace("lava"))
                || id.getNamespace().equals("astronautics") && switch (id.getPath()) {
                    case "bioethanol", "methanol", "gasoline", "kerosene", "hydrogen" -> true;
                    default -> false;
                };
        cir.setReturnValue(compat$fuels.containsKey(id) || !reloadComplete && builtin
                || PropulsionFuels.get(id) != null);
    }
}
