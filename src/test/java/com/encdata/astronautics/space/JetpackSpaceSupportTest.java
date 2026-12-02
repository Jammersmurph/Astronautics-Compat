package com.encdata.astronautics.space;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JetpackSpaceSupportTest {
    @Test
    void idleJetpackCannotSwitchOffExistingZeroGravityInSpace() {
        assertTrue(JetpackSpaceSupport.noGravity(false, true, true));
        assertTrue(JetpackSpaceSupport.noGravity(true, true, false));
    }

    @Test
    void doesNotIntroduceZeroGravityInsideGravityRoomsOrOnPlanets() {
        assertFalse(JetpackSpaceSupport.noGravity(false, true, false));
        assertFalse(JetpackSpaceSupport.noGravity(false, false, true));
        assertTrue(JetpackSpaceSupport.noGravity(true, false, false));
    }

    @Test
    void passiveVacuumFlightKeepsBothUpwardAndDownwardMomentum() {
        assertEquals(0.25, JetpackSpaceSupport.passiveVerticalTarget(-0.44, 0.25, true));
        assertEquals(-0.15, JetpackSpaceSupport.passiveVerticalTarget(-0.44, -0.15, true));
        assertEquals(0.0, JetpackSpaceSupport.passiveVerticalTarget(-0.44, 0.0, true));
        assertEquals(-0.44, JetpackSpaceSupport.passiveVerticalTarget(-0.44, 0.25, false));
    }
}
