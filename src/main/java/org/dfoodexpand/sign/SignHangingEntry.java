package org.dfoodexpand.sign;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;

/** Two independent item slots on the front and back of a wall sign. */
public record SignHangingEntry(ItemStack front, ItemStack back) {
    public static final SignHangingEntry EMPTY = new SignHangingEntry(ItemStack.EMPTY, ItemStack.EMPTY);
    public static final Codec<SignHangingEntry> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.CODEC.optionalFieldOf("front", ItemStack.EMPTY).forGetter(SignHangingEntry::front),
            ItemStack.CODEC.optionalFieldOf("back", ItemStack.EMPTY).forGetter(SignHangingEntry::back)
    ).apply(i, SignHangingEntry::new));
    public ItemStack get(boolean isFront) { return isFront ? front : back; }
    public boolean has(boolean isFront) { return !get(isFront).isEmpty(); }
    public boolean isEmpty() { return front.isEmpty() && back.isEmpty(); }
    public int count() { return (front.isEmpty() ? 0 : 1) + (back.isEmpty() ? 0 : 1); }
    public SignHangingEntry with(boolean isFront, ItemStack stack) {
        return isFront ? new SignHangingEntry(stack, back) : new SignHangingEntry(front, stack);
    }
}
