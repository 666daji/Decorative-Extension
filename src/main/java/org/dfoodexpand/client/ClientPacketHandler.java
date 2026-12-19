package org.dfoodexpand.client;

import net.minecraft.client.Minecraft;
import org.dfoodexpand.network.SignHangingS2CPacket;
import org.dfoodexpand.sign.SignHanging;
import org.dfoodexpand.sign.SignHangingEntry;

public final class ClientPacketHandler {
    private ClientPacketHandler() {}
    public static void handle(SignHangingS2CPacket msg) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        var entity = minecraft.level.getBlockEntity(msg.pos());
        if (entity != null) SignHanging.set(entity, new SignHangingEntry(msg.front(), msg.back()));
    }
}
