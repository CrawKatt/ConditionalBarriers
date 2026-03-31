package com.crawkatt.conditionalbarriers.access;

public interface PlayerBarrierAccess {
    byte conditionalbarriers$getPlayerOverrideRaw();
    void conditionalbarriers$setPlayerOverrideRaw(byte rawState);
    boolean conditionalbarriers$isBarriersEnabledGlobally();
    void conditionalbarriers$setBarriersEnabledGlobally(boolean enabled);
}
