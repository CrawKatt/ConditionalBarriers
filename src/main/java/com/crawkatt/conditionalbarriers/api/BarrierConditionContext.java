package com.crawkatt.conditionalbarriers.api;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public record BarrierConditionContext(PlayerEntity player, BlockView world, BlockPos barrierPos) {
}
