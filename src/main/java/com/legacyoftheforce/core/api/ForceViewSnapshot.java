package com.legacyoftheforce.core.api;

/** Ephemeral server projection. No target ID, inventory, coordinates or writable gameplay state. */
public record ForceViewSnapshot(int kind, boolean held, int count, double mass, double range,
        double cost, boolean maintenance, String reason, String feedback) {
    public static final int NONE=0, ITEM=1, BLOCK=2, GROUP=3, MOB=4, VEHICLE=5, CHANNEL=6;
    public ForceViewSnapshot {
        if(kind<0||kind>6||count<0||count>32||!bounded(mass,1_000_000)||!bounded(range,24)
                ||!bounded(cost,1_000_000_000)||reason==null||!reason.matches("[a-z0-9_]{1,48}")
                ||feedback==null||!feedback.matches("[a-z0-9_]{0,48}"))throw new IllegalArgumentException("Invalid Force view");
    }
    private static boolean bounded(double value,double maximum){return Double.isFinite(value)&&value>=0&&value<=maximum;}
}
