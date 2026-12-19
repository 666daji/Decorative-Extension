package org.dfoodexpand.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import org.dfoodexpand.DFoodExpand;
import org.dfoodexpand.sign.SignHangingEntry;
import java.util.Optional;

public final class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(DFoodExpand.MOD_ID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static boolean registered;
    private ModNetwork() {}
    public static synchronized void register() {
        if (registered) return;
        CHANNEL.messageBuilder(SignHangingS2CPacket.class, 0)
                .encoder(SignHangingS2CPacket::encode).decoder(SignHangingS2CPacket::decode)
                .consumerMainThread(SignHangingS2CPacket::handle).add();
        registered = true;
    }
    public static void syncSignHanging(Level level, BlockPos pos, SignHangingEntry entry) {
        if (level instanceof ServerLevel server) CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> server.getChunkAt(pos)), new SignHangingS2CPacket(pos, entry));
    }
}
