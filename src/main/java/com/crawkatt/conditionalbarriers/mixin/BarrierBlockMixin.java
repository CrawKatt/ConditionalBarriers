package com.crawkatt.conditionalbarriers.mixin;

import com.crawkatt.conditionalbarriers.core.BarrierAccessController;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.EntityShapeContext;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class BarrierBlockMixin {
    @Inject(
            method = "getCollisionShape(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/ShapeContext;)Lnet/minecraft/util/shape/VoxelShape;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void conditionalbarriers$collision(
            BlockView world,
            BlockPos position,
            ShapeContext context,
            CallbackInfoReturnable<VoxelShape> callback
    ) {
        BlockState state = (BlockState) (Object) this;
        if (!state.isOf(Blocks.BARRIER) || !(context instanceof EntityShapeContext entityContext)) {
            return;
        }

        Entity entity = entityContext.getEntity();
        if (entity instanceof PlayerEntity player && BarrierAccessController.canPass(player, world, position)) {
            callback.setReturnValue(VoxelShapes.empty());
        }
    }

    @Inject(method = "shouldSuffocate", at = @At("HEAD"), cancellable = true)
    private void conditionalbarriers$noSuffocation(
            BlockView world,
            BlockPos position,
            CallbackInfoReturnable<Boolean> callback
    ) {
        BlockState state = (BlockState) (Object) this;
        if (state.isOf(Blocks.BARRIER)) {
            callback.setReturnValue(false);
        }
    }
}
