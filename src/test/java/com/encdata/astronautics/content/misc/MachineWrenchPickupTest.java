package com.encdata.astronautics.content.misc;

import net.minecraft.nbt.CompoundTag;
import com.encdata.astronautics.content.blocks.atmospheric_control.AtmosphericControlUnitBlock;
import com.encdata.astronautics.content.blocks.center_of_mass_core.CenterOfMassCoreBlock;
import com.encdata.astronautics.content.blocks.oxygen_compressor.OxygenCompressorBlock;
import com.encdata.astronautics.content.blocks.rcs_thruster.RcsThrusterBlock;
import com.encdata.astronautics.content.blocks.ship_computer.ShipComputerBlock;
import com.encdata.astronautics.content.blocks.stabilizing_thruster.StabilizingThrusterBlock;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MachineWrenchPickupTest {
    @Test
    void everyFunctionalBlockSupportsContentPreservingCreateWrenchPickup() {
        for (Class<?> block : new Class<?>[]{AtmosphericControlUnitBlock.class, OxygenCompressorBlock.class,
                CenterOfMassCoreBlock.class, RcsThrusterBlock.class, StabilizingThrusterBlock.class,
                ShipComputerBlock.class}) {
            assertTrue(WrenchableMachine.class.isAssignableFrom(block), block.getSimpleName());
        }
    }

    @Test
    void preservesContentsAndSettingsButNotKineticNetworkOrWorldPosition() {
        CompoundTag saved = new CompoundTag();
        CompoundTag oxygen = new CompoundTag();
        oxygen.putInt("amount", 1234);
        saved.put("OxygenFluid", oxygen);
        saved.put("Fuel", oxygen.copy());
        saved.putDouble("FuelRemainder", 0.25);
        saved.put("Tank", new CompoundTag());
        saved.putInt("Mode", 2);
        saved.putString("TargetBody", "astronautics:moon");
        saved.putInt("TargetAltitude", 300);
        saved.putLong("Network", 999);
        saved.putFloat("Speed", 64);
        saved.putInt("x", 100);
        saved.putString("id", "astronautics:oxygen_compressor");

        CompoundTag portable = MachineWrenchPickup.portableData(saved);
        assertEquals(1234, portable.getCompound("OxygenFluid").getInt("amount"));
        assertTrue(portable.contains("Fuel"));
        assertEquals(0.25, portable.getDouble("FuelRemainder"));
        assertTrue(portable.contains("Tank"));
        assertEquals(2, portable.getInt("Mode"));
        assertEquals("astronautics:moon", portable.getString("TargetBody"));
        assertEquals(300, portable.getInt("TargetAltitude"));
        assertFalse(portable.contains("Network"));
        assertFalse(portable.contains("Speed"));
        assertFalse(portable.contains("x"));
        assertFalse(portable.contains("id"));
        portable.getCompound("OxygenFluid").putInt("amount", 0);
        assertEquals(1234, saved.getCompound("OxygenFluid").getInt("amount"));
    }
}
