package com.crawkatt.conditionalbarriers.core;

import com.crawkatt.conditionalbarriers.ConditionalBarriers;
import com.crawkatt.conditionalbarriers.access.PlayerBarrierAccess;
import com.crawkatt.conditionalbarriers.api.BarrierCondition;
import com.crawkatt.conditionalbarriers.api.BarrierConditionContext;
import com.crawkatt.conditionalbarriers.api.BarrierDecision;
import com.crawkatt.conditionalbarriers.api.PlayerBarrierOverride;
import com.crawkatt.conditionalbarriers.config.BarrierConfigManager;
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

public final class BarrierAccessController {
    private static final Object CONDITION_LOCK = new Object();
    private static final Map<Identifier, BarrierCondition> CONDITIONS = new LinkedHashMap<>();
    private static volatile boolean enabled = true;

    private BarrierAccessController() {
    }

    public static void registerCondition(Identifier id, BarrierCondition condition) {
        synchronized (CONDITION_LOCK) {
            CONDITIONS.put(
                    Objects.requireNonNull(id, "id"),
                    Objects.requireNonNull(condition, "condition")
            );
        }
    }

    public static void unregisterCondition(Identifier id) {
        synchronized (CONDITION_LOCK) {
            CONDITIONS.remove(Objects.requireNonNull(id, "id"));
        }
    }

    public static boolean canPass(PlayerEntity player, BlockView world, BlockPos position) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(position, "position");

        PlayerBarrierAccess state = stateOf(player);
        if (!state.conditionalbarriers$isAccessEnabled()) {
            return false;
        }

        return switch (state.conditionalbarriers$getOverride()) {
            case ALLOW -> true;
            case DENY -> false;
            case DEFAULT -> decide(player, world, position);
        };
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean enabled) {
        BarrierAccessController.enabled = enabled;
    }

    public static void setEnabled(MinecraftServer server, boolean enabled) {
        Objects.requireNonNull(server, "server");
        BarrierAccessController.enabled = enabled;
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            stateOf(player).conditionalbarriers$setAccessEnabled(enabled);
        }
    }

    public static void setOverride(PlayerEntity player, PlayerBarrierOverride override) {
        stateOf(Objects.requireNonNull(player, "player"))
                .conditionalbarriers$setOverride(Objects.requireNonNull(override, "override"));
    }

    public static PlayerBarrierOverride getOverride(PlayerEntity player) {
        return stateOf(Objects.requireNonNull(player, "player"))
                .conditionalbarriers$getOverride();
    }

    private static boolean decide(PlayerEntity player, BlockView world, BlockPos position) {
        BarrierDecision decision = evaluateConditions(player, world, position);
        if (decision == BarrierDecision.ALLOW) {
            return true;
        }
        if (decision == BarrierDecision.DENY) {
            return false;
        }

        return BarrierConfigManager.get().isPassableFor(player);
    }

    private static BarrierDecision evaluateConditions(PlayerEntity player, BlockView world, BlockPos position) {
        List<Map.Entry<Identifier, BarrierCondition>> conditions;
        synchronized (CONDITION_LOCK) {
            conditions = new ArrayList<>(CONDITIONS.entrySet());
        }

        BarrierConditionContext context = new BarrierConditionContext(player, world, position);
        for (Map.Entry<Identifier, BarrierCondition> entry : conditions) {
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

        return BarrierDecision.ABSTAIN;
    }

    private static PlayerBarrierAccess stateOf(PlayerEntity player) {
        if (player instanceof PlayerBarrierAccess state) {
            return state;
        }

        throw new IllegalStateException("ConditionalBarriers PlayerEntity mixin is missing");
    }
}
