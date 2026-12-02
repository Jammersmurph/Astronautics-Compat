package com.encdata.astronautics.space;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ThrusterFuelCatalogTest {
    @BeforeAll
    static void loadBuiltInFuelData() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        Map<ResourceLocation, JsonElement> files = new HashMap<>();
        for (String name : new String[]{"bioethanol", "gasoline", "hydrogen", "kerosene", "methanol", "lava"}) {
            String path = "/data/astronautics/astronautics/fuels/" + name + ".json";
            try (var stream = ThrusterFuelCatalogTest.class.getResourceAsStream(path)) {
                assertNotNull(stream, path);
                files.put(ResourceLocation.parse("astronautics:" + name),
                        JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)));
            }
        }
        ThrusterFuelDataLoader.INSTANCE.apply(files, null, null);
    }

    @Test
    void lavaAndFlowingLavaUseTheSameExplicitProfile() {
        var lava = BuiltInRegistries.FLUID.getKey(Fluids.LAVA);
        var flowing = BuiltInRegistries.FLUID.getKey(Fluids.FLOWING_LAVA);
        assertTrue(ThrusterFuelDataLoader.isFuel(lava));
        assertTrue(ThrusterFuelDataLoader.isFuel(flowing));
        assertEquals(ThrusterFuelDataLoader.get(lava), ThrusterFuelDataLoader.get(flowing));
        assertEquals(0.45, ThrusterFuelDataLoader.get(lava).thrustMultiplier());
        assertEquals(1, ThrusterFuelDataLoader.get(lava).requiredThrusterTier());
    }

    @Test
    void waterAndMissingFluidsAreNotFuel() {
        assertFalse(ThrusterFuelDataLoader.isFuel(ResourceLocation.parse("minecraft:water")));
        assertFalse(ThrusterFuelDataLoader.isFuel(ResourceLocation.parse("missing:fuel")));
        assertFalse(ThrusterFuelDataLoader.isFuel(null));
    }
}
