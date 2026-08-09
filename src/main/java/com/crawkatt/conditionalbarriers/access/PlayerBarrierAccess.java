package com.crawkatt.conditionalbarriers.access;

import com.crawkatt.conditionalbarriers.api.PlayerBarrierOverride;

public interface PlayerBarrierAccess {
    PlayerBarrierOverride conditionalbarriers$getOverride();
    void conditionalbarriers$setOverride(PlayerBarrierOverride override);
    boolean conditionalbarriers$isAccessEnabled();
    void conditionalbarriers$setAccessEnabled(boolean enabled);
    int conditionalbarriers$getPermissionLevel();
    void conditionalbarriers$setPermissionLevel(int permissionLevel);
}
