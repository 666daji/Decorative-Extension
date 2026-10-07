package org.dfoodexpand.sign;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.ItemStack;

/**
 * @param front 正面悬挂物，空栈表示该面未悬挂
 * @param back  背面悬挂物，空栈表示该面未悬挂
 */
public record SignHangingEntry(ItemStack front, ItemStack back) {
    /** 两面皆空的取值，用于表示未悬挂。 */
    public static final SignHangingEntry EMPTY = new SignHangingEntry(ItemStack.EMPTY, ItemStack.EMPTY);

    public static final Codec<SignHangingEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.CODEC.optionalFieldOf("front", ItemStack.EMPTY).forGetter(SignHangingEntry::front),
            ItemStack.CODEC.optionalFieldOf("back", ItemStack.EMPTY).forGetter(SignHangingEntry::back)
    ).apply(instance, SignHangingEntry::new));

    /**
     * 读取指定面的悬挂物。
     *
     * @param front {@code true} 取正面，{@code false} 取背面
     * @return 该面的悬挂物，未悬挂时为空栈
     */
    public ItemStack get(boolean front) {
        return front ? this.front : this.back;
    }

    /**
     * 该面是否已悬挂物品。
     *
     * @param front {@code true} 判断正面，{@code false} 判断背面
     * @return 该面已有悬挂物时返回 {@code true}
     */
    public boolean has(boolean front) {
        return !get(front).isEmpty();
    }

    /**
     * 两面是否均未悬挂。
     *
     * @return 两面都没有悬挂物时返回 {@code true}
     */
    public boolean isEmpty() {
        return this.front.isEmpty() && this.back.isEmpty();
    }

    /**
     * 已悬挂的物品数量。
     *
     * @return 该告示牌上挂着几件，取值 0 至 2
     */
    public int count() {
        return (this.front.isEmpty() ? 0 : 1) + (this.back.isEmpty() ? 0 : 1);
    }

    /**
     * 替换指定面的悬挂物。
     *
     * @param front {@code true} 替换正面，{@code false} 替换背面
     * @param stack 新的悬挂物
     * @return 替换后的悬挂数据
     */
    public SignHangingEntry with(boolean front, ItemStack stack) {
        return front ? new SignHangingEntry(stack, this.back) : new SignHangingEntry(this.front, stack);
    }
}
