package com.crawkatt.conditionalbarriers.mixin;

import com.crawkatt.conditionalbarriers.api.PlayerBarrierOverride;
import com.crawkatt.conditionalbarriers.access.PlayerBarrierAccess;
import com.crawkatt.conditionalbarriers.internal.BarrierAccessService;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements PlayerBarrierAccess {
    @Unique
    private static final String CONDITIONAL_BARRIERS_OVERRIDE_NBT_KEY = "conditionalbarriers_player_override";

    @Unique
    private static final TrackedData<Byte> CONDITIONAL_BARRIERS_OVERRIDE = DataTracker.registerData(
            PlayerEntity.class,
            TrackedDataHandlerRegistry.BYTE
    );

    @Unique
    private static final TrackedData<Boolean> CONDITIONAL_BARRIERS_GLOBAL_ENABLED = DataTracker.registerData(
            PlayerEntity.class,
            TrackedDataHandlerRegistry.BOOLEAN
    );

    @Inject(method = "initDataTracker", at = @At("TAIL"))
    private void conditionalbarriers$initDataTracker(DataTracker.Builder builder, CallbackInfo ci) {
        builder.add(CONDITIONAL_BARRIERS_OVERRIDE, PlayerBarrierOverride.NONE.toTrackedValue());

        // Global State for Sync
        builder.add(CONDITIONAL_BARRIERS_GLOBAL_ENABLED, BarrierAccessService.areBarriersEnabled());
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void conditionalbarriers$writeCustomDataToNbt(NbtCompound nbt, CallbackInfo ci) {
        nbt.putByte(CONDITIONAL_BARRIERS_OVERRIDE_NBT_KEY, this.conditionalbarriers$getPlayerOverrideRaw());
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void conditionalbarriers$readCustomDataFromNbt(NbtCompound nbt, CallbackInfo ci) {
        if (nbt.contains(CONDITIONAL_BARRIERS_OVERRIDE_NBT_KEY, NbtElement.BYTE_TYPE)) {
            this.conditionalbarriers$setPlayerOverrideRaw(nbt.getByte(CONDITIONAL_BARRIERS_OVERRIDE_NBT_KEY));
            return;
        }

        this.conditionalbarriers$setPlayerOverrideRaw(PlayerBarrierOverride.NONE.toTrackedValue());
    }

    @Override
    public byte conditionalbarriers$getPlayerOverrideRaw() {
        return ((PlayerEntity) (Object) this).getDataTracker().get(CONDITIONAL_BARRIERS_OVERRIDE);
    }

    @Override
    public void conditionalbarriers$setPlayerOverrideRaw(byte rawState) {
        ((PlayerEntity) (Object) this).getDataTracker().set(CONDITIONAL_BARRIERS_OVERRIDE, rawState);
    }

    @Override
    public boolean conditionalbarriers$isBarriersEnabledGlobally() {
        return ((PlayerEntity) (Object) this).getDataTracker().get(CONDITIONAL_BARRIERS_GLOBAL_ENABLED);
    }

    @Override
    public void conditionalbarriers$setBarriersEnabledGlobally(boolean enabled) {
        ((PlayerEntity) (Object) this).getDataTracker().set(CONDITIONAL_BARRIERS_GLOBAL_ENABLED, enabled);
    }
}
