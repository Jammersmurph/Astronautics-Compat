package com.encdata.astronautics.space;

import com.encdata.astronautics.Astronautics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.fml.ModList;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** Optional, live access to Propulsion's public fuel API, including config/KubeJS edits. */
public final class PropulsionFuelCompatibility {
    private static final Api API = loadApi();
    private static volatile boolean failed;

    private PropulsionFuelCompatibility() {}

    public static ThrusterFuelData get(ResourceLocation id) {
        if (id == null || API == null || failed || !BuiltInRegistries.FLUID.containsKey(id)) return null;
        Fluid fluid = BuiltInRegistries.FLUID.get(id);
        try {
            Object properties = API.properties.invoke(fluid);
            if (properties == null) return null;
            float thrust = (float) API.thrust.invoke(properties);
            float consumption = (float) API.consumption.invoke(properties);
            float efficiency = (float) API.efficiency.invoke(fluid);
            return convert(id, thrust, consumption, efficiency);
        } catch (Throwable exception) {
            if (exception instanceof Error error && !(error instanceof LinkageError)) throw error;
            failed = true;
            Astronautics.LOGGER.warn("Disabling optional Propulsion fuel API bridge after an API failure", exception);
            return null;
        }
    }

    static ThrusterFuelData convert(ResourceLocation id, double thrust, double consumption, double efficiency) {
        if (!Double.isFinite(thrust) || thrust < 0
                || !Double.isFinite(consumption) || consumption <= 0
                || !Double.isFinite(efficiency) || efficiency <= 0) return null;
        // Normalize Propulsion's relative multipliers against Astronautics' kerosene baseline.
        double convertedEfficiency = 0.65 * efficiency / consumption;
        double convertedThrust = 0.75 * thrust;
        if (!Double.isFinite(convertedEfficiency) || convertedEfficiency <= 0
                || !Double.isFinite(convertedThrust)) return null;
        return new ThrusterFuelData(id, convertedEfficiency, convertedThrust, 8, 1, 18.3333, 73.3333);
    }

    private static Api loadApi() {
        if (ModList.get() == null || !ModList.get().isLoaded("createpropulsion")) return null;
        try {
            Class<?> manager = Class.forName(
                    "dev.propulsionteam.propulsionsimulated.content.thruster.ThrusterFuelManager");
            Class<?> properties = Class.forName(
                    "dev.propulsionteam.propulsionsimulated.content.thruster.FluidThrusterProperties");
            var lookup = MethodHandles.publicLookup();
            return new Api(
                    lookup.findStatic(manager, "getProperties", MethodType.methodType(properties, Fluid.class)),
                    lookup.findStatic(manager, "getEfficiency", MethodType.methodType(float.class, Fluid.class)),
                    lookup.findVirtual(properties, "thrustMultiplier", MethodType.methodType(float.class)),
                    lookup.findVirtual(properties, "consumptionMultiplier", MethodType.methodType(float.class)));
        } catch (ReflectiveOperationException | LinkageError exception) {
            Astronautics.LOGGER.warn("Propulsion fuel API unavailable; explicit Astronautics fuel data still works", exception);
            return null;
        }
    }

    private record Api(MethodHandle properties, MethodHandle efficiency, MethodHandle thrust, MethodHandle consumption) {}
}
