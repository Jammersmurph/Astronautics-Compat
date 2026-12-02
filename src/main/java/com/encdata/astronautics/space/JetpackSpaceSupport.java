package com.encdata.astronautics.space;

/** Shared policy for optional jetpacks that otherwise restore vanilla gravity. */
public final class JetpackSpaceSupport {
    private JetpackSpaceSupport() {}

    public static boolean noGravity(boolean requested, boolean inSpace, boolean alreadyWeightless) {
        return requested || inSpace && alreadyWeightless;
    }

    public static double passiveVerticalTarget(double normalTarget, double currentVelocity, boolean weightless) {
        return weightless ? currentVelocity : normalTarget;
    }
}
