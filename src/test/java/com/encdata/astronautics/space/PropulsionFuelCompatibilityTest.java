package com.encdata.astronautics.space;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PropulsionFuelCompatibilityTest {
    private static final ResourceLocation TURPENTINE = ResourceLocation.parse("createpropulsion:turpentine");

    @Test
    void mapsRelativeThrustAndConsumptionWithoutLosingFractions() {
        var base = PropulsionFuelCompatibility.convert(TURPENTINE, 1, 1, 1);
        var diesel = PropulsionFuelCompatibility.convert(TURPENTINE, 1.1, 0.85, 1);
        assertNotNull(base);
        assertNotNull(diesel);
        assertEquals(0.75, base.thrustMultiplier());
        assertEquals(base.thrustMultiplier() * 1.1, diesel.thrustMultiplier(), 1e-10);
        assertEquals(base.fuelConsumption() / base.efficiency() * 0.85,
                diesel.fuelConsumption() / diesel.efficiency(), 1e-10);
        assertEquals(1, diesel.requiredThrusterTier());
    }

    @Test
    void preservesPropulsionEfficiencyOverrides() {
        var fuel = PropulsionFuelCompatibility.convert(TURPENTINE, 1, 1, 2);
        assertNotNull(fuel);
        assertEquals(1.3, fuel.efficiency());
    }

    @Test
    void rejectsInvalidOrFreeFuelProfiles() {
        for (double bad : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertNull(PropulsionFuelCompatibility.convert(TURPENTINE, 1, bad, 1));
            assertNull(PropulsionFuelCompatibility.convert(TURPENTINE, 1, 1, bad));
        }
        assertNull(PropulsionFuelCompatibility.convert(TURPENTINE, Double.NaN, 1, 1));
        assertNull(PropulsionFuelCompatibility.convert(TURPENTINE, -1, 1, 1));
    }
}
