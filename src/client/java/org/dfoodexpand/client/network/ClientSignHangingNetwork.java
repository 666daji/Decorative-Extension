package org.dfoodexpand.client.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.world.ClientWorld;
import org.dfoodexpand.network.SignHangingS2CPacket;
import org.dfoodexpand.sign.SignHanging;
import org.dfoodexpand.sign.SignHangingEntry;

/**
 * 客户端侧的悬挂数据接收。
 * <p>
 * 服务端每次变更悬挂内容都会发送 {@link SignHangingS2CPacket}，本类将其写入客户端方块
 * 实体；渲染器随后从同一处读取，两端数据形状一致。
 * </p>
 * <p>
 * 区块加载时客户端已能从区块数据恢复悬挂数据，故本类仅负责补充运行期间发生的变更。
 * 收到包时方块实体尚未加载（玩家刚进入）属正常情况，跳过即可，区块数据会携带正确内容。
 * </p>
 */
public final class ClientSignHangingNetwork {
    private ClientSignHangingNetwork() {}

    /**
     * 注册 S2C 接收器。仅在客户端初始化阶段调用。
     */
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(SignHangingS2CPacket.TYPE, (packet, player, responseSender) -> {
            if (!(player.getWorld() instanceof ClientWorld world)) {
                return;
            }

            BlockEntity blockEntity = world.getBlockEntity(packet.pos());

            // 方块实体尚未加载时跳过：区块数据已携带正确内容
            if (blockEntity == null) {
                return;
            }

            SignHanging.set(blockEntity, new SignHangingEntry(packet.front(), packet.back()));
        });
    }
}
