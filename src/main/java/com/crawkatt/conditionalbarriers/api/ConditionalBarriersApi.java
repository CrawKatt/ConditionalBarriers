package com.crawkatt.conditionalbarriers.api;

import com.crawkatt.conditionalbarriers.config.ConditionalBarriersConfigManager;
import com.crawkatt.conditionalbarriers.internal.BarrierAccessService;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

import java.util.Objects;

public final class ConditionalBarriersApi {
    private ConditionalBarriersApi() {
    }

    public static void registerCondition(Identifier id, BarrierCondition condition) {
        BarrierAccessService.registerCondition(
                Objects.requireNonNull(id, "id"),
                Objects.requireNonNull(condition, "condition")
        );
    }

    public static void unregisterCondition(Identifier id) {
        BarrierAccessService.unregisterCondition(Objects.requireNonNull(id, "id"));
    }

    public static boolean canPlayerPassBarrier(PlayerEntity player, BlockView world, BlockPos barrierPos) {
        return BarrierAccessService.canPlayerPassBarrier(
                Objects.requireNonNull(player, "player"),
                world,
                barrierPos
        );
    }

    public static void setPlayerOverride(PlayerEntity player, PlayerBarrierOverride overrideState) {
        BarrierAccessService.setPlayerOverride(
                Objects.requireNonNull(player, "player"),
                Objects.requireNonNull(overrideState, "overrideState")
        );
    }

    public static PlayerBarrierOverride getPlayerOverride(PlayerEntity player) {
        return BarrierAccessService.getPlayerOverride(Objects.requireNonNull(player, "player"));
    }

    public static void reloadConfig() {
        ConditionalBarriersConfigManager.reload();
    }

    public static boolean areBarriersEnabled() {
        return BarrierAccessService.areBarriersEnabled();
    }

    public static void setBarriersEnabled(boolean enabled) {
        BarrierAccessService.setBarriersEnabled(enabled);
    }

    public static void setBarriersEnabled(MinecraftServer server, boolean enabled) {
        BarrierAccessService.setBarriersEnabled(server, enabled);
    }
}
