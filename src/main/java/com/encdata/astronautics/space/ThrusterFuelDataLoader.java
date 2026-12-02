package com.encdata.astronautics.space;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.encdata.astronautics.Astronautics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FlowingFluid;

import java.util.HashMap;
import java.util.Map;

public final class ThrusterFuelDataLoader extends SimpleJsonResourceReloadListener {
    private static final String FUEL_DIRECTORY = "astronautics/fuels";
    private static final Gson GSON = new Gson();
    private static volatile Map<ResourceLocation, ThrusterFuelData> fuels = Map.of();
    private static volatile boolean reloadComplete;
    public static final ThrusterFuelDataLoader INSTANCE = new ThrusterFuelDataLoader();

    private ThrusterFuelDataLoader() {
        super(GSON, FUEL_DIRECTORY);
    }

    public static ThrusterFuelData get(ResourceLocation fluid) {
        if (fluid == null) return ThrusterFuelData.DEFAULT;
        ResourceLocation still = stillFluid(fluid);
        ThrusterFuelData explicit = fuels.get(still);
        if (explicit != null) return explicit;
        ThrusterFuelData compatible = PropulsionFuelCompatibility.get(still);
        return compatible != null ? compatible : ThrusterFuelData.DEFAULT;
    }

    public static boolean isFuel(ResourceLocation fluid) {
        if (fluid == null) return false;
        ResourceLocation still = stillFluid(fluid);
        return fuels.containsKey(still) || (!reloadComplete && isBuiltInFuel(still))
                || PropulsionFuelCompatibility.get(still) != null;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        Map<ResourceLocation, ThrusterFuelData> loaded = new HashMap<>();
        for (var entry : files.entrySet()) {
            try {
                var json = entry.getValue().getAsJsonObject();
                ResourceLocation fluid = ResourceLocation.parse(json.get("fluid").getAsString());
                ThrusterFuelData fuel = new ThrusterFuelData(
                        fluid,
                        json.get("efficiency").getAsDouble(),
                        json.get("thrust_multiplier").getAsDouble(),
                        json.get("fuel_consumption").getAsInt(),
                        json.get("required_thruster_tier").getAsInt(),
                        json.get("max_acceleration").getAsDouble(),
                        json.get("max_speed").getAsDouble()
                );
                validate(fuel);
                loaded.put(fluid, fuel);
            } catch (RuntimeException exception) {
                Astronautics.LOGGER.error("Could not load thruster fuel {}", entry.getKey(), exception);
            }
        }
        fuels = Map.copyOf(loaded);
        reloadComplete = true;
        Astronautics.LOGGER.info("Loaded {} Astronautics thruster fuels", loaded.size());
    }

    private static void validate(ThrusterFuelData fuel) {
        if (!Double.isFinite(fuel.efficiency()) || fuel.efficiency() <= 0.0
                || !Double.isFinite(fuel.thrustMultiplier()) || fuel.thrustMultiplier() < 0.0
                || fuel.fuelConsumption() <= 0 || fuel.requiredThrusterTier() <= 0
                || !Double.isFinite(fuel.maxAcceleration()) || fuel.maxAcceleration() < 0.0
                || !Double.isFinite(fuel.maxSpeed()) || fuel.maxSpeed() < 0.0) {
            throw new IllegalArgumentException("Invalid thruster fuel values for " + fuel.fluid());
        }
    }

    private static boolean isBuiltInFuel(ResourceLocation fluid) {
        if (ResourceLocation.withDefaultNamespace("lava").equals(fluid)) return true;
        if (fluid == null || !fluid.getNamespace().equals(Astronautics.MOD_ID)) return false;
        return switch (fluid.getPath()) {
            case "bioethanol", "methanol", "gasoline", "kerosene", "hydrogen" -> true;
            default -> false;
        };
    }

    private static ResourceLocation stillFluid(ResourceLocation id) {
        if (id != null && BuiltInRegistries.FLUID.containsKey(id)
                && BuiltInRegistries.FLUID.get(id) instanceof FlowingFluid flowing) {
            return BuiltInRegistries.FLUID.getKey(flowing.getSource());
        }
        return id;
    }

    @Override
    public String getName() {
        return "Astronautics thruster fuels";
    }
}
