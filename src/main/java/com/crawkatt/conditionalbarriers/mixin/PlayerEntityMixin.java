package com.crawkatt.conditionalbarriers.mixin;

import com.crawkatt.conditionalbarriers.api.PlayerBarrierOverride;
import com.crawkatt.conditionalbarriers.access.PlayerBarrierAccess;
import com.crawkatt.conditionalbarriers.core.BarrierAccessController;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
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
    private static final String OVERRIDE_NBT_KEY = "conditionalbarriers_player_override";

    @Unique
    private static final TrackedData<Byte> OVERRIDE = DataTracker.registerData(
            PlayerEntity.class,
            TrackedDataHandlerRegistry.BYTE
    );

    @Unique
    private static final TrackedData<Boolean> ACCESS_ENABLED = DataTracker.registerData(
            PlayerEntity.class,
            TrackedDataHandlerRegistry.BOOLEAN
    );

    @Unique
    private static final TrackedData<Integer> PERMISSION_LEVEL = DataTracker.registerData(
            PlayerEntity.class,
            TrackedDataHandlerRegistry.INTEGER
    );

    @Inject(method = "initDataTracker", at = @At("TAIL"))
    private void conditionalbarriers$initDataTracker(DataTracker.Builder builder, CallbackInfo ci) {
        builder.add(OVERRIDE, toRaw(PlayerBarrierOverride.DEFAULT));
        builder.add(ACCESS_ENABLED, BarrierAccessController.isEnabled());
        builder.add(PERMISSION_LEVEL, 0);
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void conditionalbarriers$writeCustomDataToNbt(NbtCompound nbt, CallbackInfo ci) {
        nbt.putByte(OVERRIDE_NBT_KEY, toRaw(this.conditionalbarriers$getOverride()));
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void conditionalbarriers$readCustomDataFromNbt(NbtCompound nbt, CallbackInfo ci) {
        if (nbt.contains(OVERRIDE_NBT_KEY, NbtElement.BYTE_TYPE)) {
            this.conditionalbarriers$setOverride(fromRaw(nbt.getByte(OVERRIDE_NBT_KEY)));
            return;
        }

        this.conditionalbarriers$setOverride(PlayerBarrierOverride.DEFAULT);
    }

    @Override
    public PlayerBarrierOverride conditionalbarriers$getOverride() {
        return fromRaw(((PlayerEntity) (Object) this).getDataTracker().get(OVERRIDE));
    }

    @Override
    public void conditionalbarriers$setOverride(PlayerBarrierOverride override) {
        ((PlayerEntity) (Object) this).getDataTracker().set(OVERRIDE, toRaw(override));
    }

    @Override
    public boolean conditionalbarriers$isAccessEnabled() {
        return ((PlayerEntity) (Object) this).getDataTracker().get(ACCESS_ENABLED);
    }

    @Override
    public void conditionalbarriers$setAccessEnabled(boolean enabled) {
        ((PlayerEntity) (Object) this).getDataTracker().set(ACCESS_ENABLED, enabled);
    }

    @Override
    public int conditionalbarriers$getPermissionLevel() {
        return ((PlayerEntity) (Object) this).getDataTracker().get(PERMISSION_LEVEL);
    }

    @Override
    public void conditionalbarriers$setPermissionLevel(int permissionLevel) {
        ((PlayerEntity) (Object) this).getDataTracker().set(PERMISSION_LEVEL, permissionLevel);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void conditionalbarriers$syncPermissionLevel(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player instanceof ServerPlayerEntity serverPlayer) {
            int permissionLevel = 0;
            for (int level = 4; level > 0; level--) {
                if (serverPlayer.hasPermissionLevel(level)) {
                    permissionLevel = level;
                    break;
                }
            }
            this.conditionalbarriers$setPermissionLevel(permissionLevel);
        }
    }

    @Unique
    private static byte toRaw(PlayerBarrierOverride override) {
        return switch (override) {
            case ALLOW -> 1;
            case DENY -> 0;
            case DEFAULT -> -1;
        };
    }

    @Unique
    private static PlayerBarrierOverride fromRaw(byte raw) {
        return switch (raw) {
            case 1 -> PlayerBarrierOverride.ALLOW;
            case 0 -> PlayerBarrierOverride.DENY;
            default -> PlayerBarrierOverride.DEFAULT;
        };
    }
}
