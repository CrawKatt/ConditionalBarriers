package com.crawkatt.conditionalbarriers.mixin;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class BarrierSuffocationMixin {
    @Inject(method = "shouldSuffocate", at = @At("HEAD"), cancellable = true)
    private void conditionalbarriers$noBarrierSuffocation(
            BlockView world,
            BlockPos pos,
            CallbackInfoReturnable<Boolean> cir
    ) {
        BlockState state = (BlockState) (Object) this;
        if (state.isOf(Blocks.BARRIER)) {
            cir.setReturnValue(false);
        }
    }
}
