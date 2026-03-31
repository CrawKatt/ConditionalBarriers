package com.crawkatt.conditionalbarriers.api;

public enum PlayerBarrierOverride {
    NONE((byte) -1),
    FORCE_DENY((byte) 0),
    FORCE_ALLOW((byte) 1);

    private final byte trackedValue;

    PlayerBarrierOverride(byte trackedValue) {
        this.trackedValue = trackedValue;
    }

    public byte toTrackedValue() {
        return trackedValue;
    }

    public static PlayerBarrierOverride fromTrackedValue(byte trackedValue) {
        return switch (trackedValue) {
            case 1 -> FORCE_ALLOW;
            case 0 -> FORCE_DENY;
            default -> NONE;
        };
    }
}
