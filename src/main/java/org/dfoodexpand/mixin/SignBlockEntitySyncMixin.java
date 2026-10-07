package org.dfoodexpand.mixin;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.nbt.NbtCompound;
import org.dfoodexpand.sign.SignHanging;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 将悬挂数据接入告示牌自身的 NBT 读写。
 * <p>
 * 原版告示牌文本经 {@code writeNbt} / {@code readNbt} 覆盖两条传输路径：区块数据
 * （重进游戏、新玩家加入、客户端由远处返回）与方块实体更新包（运行期间变更）。本类将
 * 悬挂数据的读写挂接到这两个方法的末尾，使其与告示牌文本共用同一条传输路径。
 * </p>
 * <p>
 * 本类仅作挂钩：不新增字段，不改动原版已有键，因此不存在与其他模组的字段冲突或数据覆盖。
 * </p>
 */
@Mixin(SignBlockEntity.class)
public abstract class SignBlockEntitySyncMixin {
    @Inject(method = "writeNbt(Lnet/minecraft/nbt/NbtCompound;)V", at = @At("TAIL"))
    private void dfoodexpand$writeHanging(NbtCompound nbt, CallbackInfo ci) {
        SignHanging.writeNbt((BlockEntity) (Object) this, nbt);
    }

    @Inject(method = "readNbt(Lnet/minecraft/nbt/NbtCompound;)V", at = @At("TAIL"))
    private void dfoodexpand$readHanging(NbtCompound nbt, CallbackInfo ci) {
        SignHanging.readNbt((BlockEntity) (Object) this, nbt);
    }
}
