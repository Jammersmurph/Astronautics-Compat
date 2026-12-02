package dev.jammersmurph.astronauticscompat;

import com.encdata.astronautics.space.ThrusterFuelData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.fml.ModList;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public final class PropulsionFuels {
    private record Api(MethodHandle properties, MethodHandle efficiency, MethodHandle thrust, MethodHandle consumption) {}
    private static final Api API = discover();
    private static volatile boolean disabled;
    private PropulsionFuels() {}

    public static ThrusterFuelData get(ResourceLocation id) {
        if (API == null || disabled || !BuiltInRegistries.FLUID.containsKey(id)) return null;
        try {
            Fluid fluid = BuiltInRegistries.FLUID.get(id);
            Object props = API.properties.invoke(fluid);
            if (props == null) return null;
            double thrust = (float) API.thrust.invoke(props);
            double consumption = (float) API.consumption.invoke(props);
            double efficiency = (float) API.efficiency.invoke(fluid);
            if (!Double.isFinite(thrust) || thrust < 0 || !Double.isFinite(consumption) || consumption <= 0
                    || !Double.isFinite(efficiency) || efficiency <= 0) return null;
            double converted = .65 * efficiency / consumption;
            if (!Double.isFinite(converted) || converted <= 0) return null;
            return new ThrusterFuelData(id, converted, .75 * thrust, 8, 1, 18.3333, 73.3333);
        } catch (Throwable failure) {
            if (failure instanceof Error error && !(error instanceof LinkageError)) throw error;
            disabled = true;
            Compat.LOGGER.warn("Optional Propulsion fuel bridge disabled after API failure", failure);
            return null;
        }
    }

    private static Api discover() {
        if (!ModList.get().isLoaded("createpropulsion")) return null;
        try {
            Class<?> manager = Class.forName("dev.propulsionteam.propulsionsimulated.content.thruster.ThrusterFuelManager");
            Class<?> props = Class.forName("dev.propulsionteam.propulsionsimulated.content.thruster.FluidThrusterProperties");
            var lookup = MethodHandles.publicLookup();
            return new Api(lookup.findStatic(manager, "getProperties", MethodType.methodType(props, Fluid.class)),
                    lookup.findStatic(manager, "getEfficiency", MethodType.methodType(float.class, Fluid.class)),
                    lookup.findVirtual(props, "thrustMultiplier", MethodType.methodType(float.class)),
                    lookup.findVirtual(props, "consumptionMultiplier", MethodType.methodType(float.class)));
        } catch (ReflectiveOperationException | LinkageError failure) {
            Compat.LOGGER.warn("Optional Propulsion API unavailable", failure);
            return null;
        }
    }
}
