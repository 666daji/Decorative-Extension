package org.dfoodexpand.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.dfoodexpand.sign.SignHanging;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SignBlockEntity.class)
public abstract class SignBlockEntitySyncMixin {
    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void dfoodexpand$writeHanging(CompoundTag tag, CallbackInfo ci) { SignHanging.writeNbt((BlockEntity)(Object)this, tag); }
    @Inject(method = "load", at = @At("TAIL"))
    private void dfoodexpand$readHanging(CompoundTag tag, CallbackInfo ci) { SignHanging.readNbt((BlockEntity)(Object)this, tag); }
}
