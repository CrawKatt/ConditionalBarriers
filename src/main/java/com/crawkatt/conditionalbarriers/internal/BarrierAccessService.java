package com.crawkatt.conditionalbarriers.internal;

import com.crawkatt.conditionalbarriers.ConditionalBarriers;
import com.crawkatt.conditionalbarriers.access.PlayerBarrierAccess;
import com.crawkatt.conditionalbarriers.api.BarrierCondition;
import com.crawkatt.conditionalbarriers.api.BarrierConditionContext;
import com.crawkatt.conditionalbarriers.api.BarrierDecision;
import com.crawkatt.conditionalbarriers.api.PlayerBarrierOverride;
import com.crawkatt.conditionalbarriers.config.ConditionalBarriersConfigManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class BarrierAccessService {
    private static final Object CONDITION_LOCK = new Object();
    private static final Map<Identifier, BarrierCondition> CONDITIONS = new LinkedHashMap<>();
    private static volatile boolean barriersEnabled = true;

    private BarrierAccessService() {
    }

    public static void registerCondition(Identifier id, BarrierCondition condition) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(condition, "condition");

        synchronized (CONDITION_LOCK) {
            CONDITIONS.put(id, condition);
        }
    }

    public static void unregisterCondition(Identifier id) {
        Objects.requireNonNull(id, "id");

        synchronized (CONDITION_LOCK) {
            CONDITIONS.remove(id);
        }
    }

    public static boolean canPlayerPassBarrier(PlayerEntity player, BlockView world, BlockPos barrierPos) {
        if (player instanceof PlayerBarrierAccess access) {
            if (!access.conditionalbarriers$isBarriersEnabledGlobally()) {
                return false;
            }
        } else if (!barriersEnabled) {
            return false;
        }

        PlayerBarrierOverride overrideState = getPlayerOverride(player);
        if (overrideState == PlayerBarrierOverride.FORCE_ALLOW) {
            return true;
        }

        if (overrideState == PlayerBarrierOverride.FORCE_DENY) {
            return false;
        }

        BarrierDecision callbackDecision = evaluateRegisteredConditions(player, world, barrierPos);
        if (callbackDecision == BarrierDecision.ALLOW) {
            return true;
        }

        if (callbackDecision == BarrierDecision.DENY) {
            return false;
        }

        return ConditionalBarriersConfigManager.getConfig().isPassableFor(player);
    }

    public static boolean areBarriersEnabled() {
        return barriersEnabled;
    }

    public static void setBarriersEnabled(boolean enabled) {
        barriersEnabled = enabled;
    }

    public static void setBarriersEnabled(MinecraftServer server, boolean enabled) {
        barriersEnabled = enabled;
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (player instanceof PlayerBarrierAccess access) {
                access.conditionalbarriers$setBarriersEnabledGlobally(enabled);
            }
        }
    }

    public static void setPlayerOverride(PlayerEntity player, PlayerBarrierOverride overrideState) {
        if (!(player instanceof PlayerBarrierAccess access)) {
            throw new IllegalStateException("Conditional Barriers mixin is missing from PlayerEntity");
        }

        access.conditionalbarriers$setPlayerOverrideRaw(overrideState.toTrackedValue());
    }

    public static PlayerBarrierOverride getPlayerOverride(PlayerEntity player) {
        if (!(player instanceof PlayerBarrierAccess access)) {
            throw new IllegalStateException("Conditional Barriers mixin is missing from PlayerEntity");
        }

        return PlayerBarrierOverride.fromTrackedValue(access.conditionalbarriers$getPlayerOverrideRaw());
    }

    private static BarrierDecision evaluateRegisteredConditions(PlayerEntity player, BlockView world, BlockPos barrierPos) {
        List<Map.Entry<Identifier, BarrierCondition>> snapshot;
        synchronized (CONDITION_LOCK) {
            snapshot = new ArrayList<>(CONDITIONS.entrySet());
        }

        if (snapshot.isEmpty()) {
            return BarrierDecision.PASS;
        }

        BarrierConditionContext context = new BarrierConditionContext(player, world, barrierPos);
        for (Map.Entry<Identifier, BarrierCondition> entry : snapshot) {
            try {
                BarrierDecision decision = entry.getValue().evaluate(context);
                if (decision == BarrierDecision.ALLOW || decision == BarrierDecision.DENY) {
                    return decision;
                }
            } catch (Exception exception) {
                ConditionalBarriers.LOGGER.error(
                        "Condition {} failed while evaluating barrier access",
                        entry.getKey(),
                        exception
                );
            }
        }

        return BarrierDecision.PASS;
    }
}
