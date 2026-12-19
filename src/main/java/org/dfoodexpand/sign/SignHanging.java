package org.dfoodexpand.sign;

import com.mojang.serialization.JsonOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.dfoodexpand.DFoodExpand;

/** Persistent sign attachment stored alongside the vanilla sign block entity NBT. */
public final class SignHanging {
    public static final String NBT_KEY = DFoodExpand.MOD_ID + ":hanging";
    private static final String DATA_KEY = "dfood_expand_hanging";
    private SignHanging() {}
    public static SignHangingEntry get(BlockEntity entity) {
        if (entity == null) return SignHangingEntry.EMPTY;
        CompoundTag data = entity.getPersistentData();
        if (!data.contains(DATA_KEY, CompoundTag.TAG_COMPOUND)) return SignHangingEntry.EMPTY;
        return SignHangingEntry.CODEC.parse(NbtOps.INSTANCE, data.get(DATA_KEY)).result().orElse(SignHangingEntry.EMPTY);
    }
    public static void set(BlockEntity entity, SignHangingEntry entry) {
        if (entity == null) return;
        if (entry == null || entry.isEmpty()) entity.getPersistentData().remove(DATA_KEY);
        else SignHangingEntry.CODEC.encodeStart(NbtOps.INSTANCE, entry).result().ifPresent(tag -> entity.getPersistentData().put(DATA_KEY, (CompoundTag) tag));
        entity.setChanged();
        if (entity.getLevel() != null) entity.getLevel().sendBlockUpdated(entity.getBlockPos(), entity.getBlockState(), entity.getBlockState(), 3);
    }
    public static void writeNbt(BlockEntity entity, CompoundTag tag) {
        SignHangingEntry entry = get(entity);
        if (!entry.isEmpty()) SignHangingEntry.CODEC.encodeStart(NbtOps.INSTANCE, entry).result().ifPresent(nbt -> tag.put(NBT_KEY, nbt));
    }
    public static void readNbt(BlockEntity entity, CompoundTag tag) {
        if (tag.contains(NBT_KEY)) SignHangingEntry.CODEC.parse(NbtOps.INSTANCE, tag.get(NBT_KEY)).result().ifPresent(e -> set(entity, e));
    }
}
