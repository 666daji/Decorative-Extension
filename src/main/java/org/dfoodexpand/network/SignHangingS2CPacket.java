package org.dfoodexpand.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import org.dfoodexpand.sign.SignHanging;
import org.dfoodexpand.sign.SignHangingEntry;
import java.util.function.Supplier;

public record SignHangingS2CPacket(BlockPos pos, ItemStack front, ItemStack back) {
    public SignHangingS2CPacket(BlockPos pos, SignHangingEntry entry) { this(pos, entry.front().copy(), entry.back().copy()); }
    public static void encode(SignHangingS2CPacket msg, FriendlyByteBuf buf) { buf.writeBlockPos(msg.pos); buf.writeItem(msg.front); buf.writeItem(msg.back); }
    public static SignHangingS2CPacket decode(FriendlyByteBuf buf) { return new SignHangingS2CPacket(buf.readBlockPos(), buf.readItem(), buf.readItem()); }
    public static void handle(SignHangingS2CPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> org.dfoodexpand.client.ClientPacketHandler.handle(msg)));
        c.setPacketHandled(true);
    }
}
