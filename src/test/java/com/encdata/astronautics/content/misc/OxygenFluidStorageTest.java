package com.encdata.astronautics.content.misc;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class OxygenFluidStorageTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static OxygenFluidStorage acceptingTwoVariants(Runnable changed) {
        // Vanilla fluids stand in for two registry-distinct oxygen variants.
        return new OxygenFluidStorage(changed,
                stack -> stack.getFluid() == Fluids.WATER || stack.getFluid() == Fluids.LAVA);
    }

    @Test
    void recognizesBothModsOxygenIdsButNotHydrogenOrOtherFluids() {
        for (String id : new String[]{"astronautics:oxygen", "astronautics:oxygen_flowing",
                "create_submarine:oxygen", "create_submarine:flowing_oxygen", "create_submarine:oxygen_flowing"}) {
            assertTrue(OxygenFluidStorage.isKnownOxygenId(ResourceLocation.parse(id)), id);
        }
        for (String id : new String[]{"astronautics:hydrogen", "create_submarine:hydrogen",
                "minecraft:water", "minecraft:lava", "other:oxygen"}) {
            assertFalse(OxygenFluidStorage.isKnownOxygenId(ResourceLocation.parse(id)), id);
        }
        assertFalse(OxygenFluidStorage.isKnownOxygenId(null));
    }

    @Test
    void acceptsDifferentCompatibleVariantsInEitherOrderWithoutConversionLoss() {
        for (boolean reverse : new boolean[]{false, true}) {
            var first = reverse ? Fluids.LAVA : Fluids.WATER;
            var second = reverse ? Fluids.WATER : Fluids.LAVA;
            var tank = acceptingTwoVariants(() -> {});
            assertEquals(1000, tank.fill(new FluidStack(first, 1000), FluidAction.EXECUTE));
            assertEquals(500, tank.fill(new FluidStack(second, 500), FluidAction.EXECUTE));
            assertEquals(1500, tank.getFluidAmount());
            assertSame(first, tank.getFluid().getFluid());
            assertEquals(1500, tank.drain(2000, FluidAction.EXECUTE).getAmount());
            assertTrue(tank.isEmpty());
        }
    }

    @Test
    void simulationDoesNotChangeContentsOrNotifyAndCapacityIsEnforced() {
        AtomicInteger changes = new AtomicInteger();
        var tank = acceptingTwoVariants(changes::incrementAndGet);
        assertEquals(8000, tank.fill(new FluidStack(Fluids.WATER, 9000), FluidAction.SIMULATE));
        assertTrue(tank.isEmpty());
        assertEquals(0, changes.get());
        assertEquals(8000, tank.fill(new FluidStack(Fluids.WATER, 9000), FluidAction.EXECUTE));
        assertEquals(0, tank.fill(new FluidStack(Fluids.LAVA, 1), FluidAction.EXECUTE));
        assertEquals(8000, tank.getFluidAmount());
        assertEquals(100, tank.drain(100, FluidAction.SIMULATE).getAmount());
        assertEquals(8000, tank.getFluidAmount());
    }

    @Test
    void rejectsNonOxygenAndEmptyStacks() {
        var tank = new OxygenFluidStorage(() -> {});
        assertEquals(0, tank.fill(new FluidStack(Fluids.WATER, 1000), FluidAction.EXECUTE));
        assertEquals(0, tank.fill(new FluidStack(Fluids.LAVA, 1000), FluidAction.EXECUTE));
        assertEquals(0, tank.fill(FluidStack.EMPTY, FluidAction.EXECUTE));
        assertTrue(tank.isEmpty());
    }
}
