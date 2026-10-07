package org.dfoodexpand.network;

import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.dfoodexpand.DFoodExpand;
import org.dfoodexpand.sign.SignHangingEntry;

/**
 * @param pos   告示牌所在位置
 * @param front 正面悬挂物，空栈表示该面未悬挂
 * @param back  背面悬挂物，空栈表示该面未悬挂
 * @see ModNetwork#syncSignHanging
 */
public record SignHangingS2CPacket(BlockPos pos, ItemStack front, ItemStack back) implements FabricPacket {
    public static final PacketType<SignHangingS2CPacket> TYPE = PacketType.create(
            new Identifier(DFoodExpand.MOD_ID, "sign_hanging"),
            SignHangingS2CPacket::new
    );

    public SignHangingS2CPacket(BlockPos pos, SignHangingEntry entry) {
        this(pos, entry.front(), entry.back());
    }

    public SignHangingS2CPacket(PacketByteBuf buf) {
        this(buf.readBlockPos(), buf.readItemStack(), buf.readItemStack());
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeBlockPos(this.pos);
        buf.writeItemStack(this.front);
        buf.writeItemStack(this.back);
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}
