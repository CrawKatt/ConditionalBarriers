package com.crawkatt.conditionalbarriers.api;

import com.crawkatt.conditionalbarriers.config.BarrierConfigManager;
import com.crawkatt.conditionalbarriers.core.BarrierAccessController;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public final class ConditionalBarriersApi {
    private ConditionalBarriersApi() {
    }

    public static void registerCondition(Identifier id, BarrierCondition condition) {
        BarrierAccessController.registerCondition(id, condition);
    }

    public static void unregisterCondition(Identifier id) {
        BarrierAccessController.unregisterCondition(id);
    }

    public static boolean canPass(PlayerEntity player, BlockView world, BlockPos position) {
        return BarrierAccessController.canPass(player, world, position);
    }

    public static void setOverride(PlayerEntity player, PlayerBarrierOverride override) {
        BarrierAccessController.setOverride(player, override);
    }

    public static PlayerBarrierOverride getOverride(PlayerEntity player) {
        return BarrierAccessController.getOverride(player);
    }

    public static void reloadConfig() {
        BarrierConfigManager.reload();
    }

    public static boolean isEnabled() {
        return BarrierAccessController.isEnabled();
    }

    public static void setEnabled(boolean enabled) {
        BarrierAccessController.setEnabled(enabled);
    }

    public static void setEnabled(MinecraftServer server, boolean enabled) {
        BarrierAccessController.setEnabled(server, enabled);
    }
}
