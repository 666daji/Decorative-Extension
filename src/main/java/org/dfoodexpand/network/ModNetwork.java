package org.dfoodexpand.network;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.dfoodexpand.sign.SignHangingEntry;

/**
 * 本模组的网络发送工具。
 * <p>
 * 负责将服务端发生的变更同步给追踪目标方块的客户端，目前仅用于悬挂数据。
 * </p>
 */
public final class ModNetwork {
    private ModNetwork() {}

    /**
     * 将一座告示牌的悬挂内容同步给所有正在追踪该方块的玩家。
     * <p>
     * 仅在逻辑服务端生效；客户端调用会被静默忽略，调用方无需判断端。
     * </p>
     *
     * @param world 告示牌所在世界
     * @param pos   告示牌位置
     * @param entry 最新的悬挂数据
     * @see SignHangingS2CPacket
     */
    public static void syncSignHanging(World world, BlockPos pos, SignHangingEntry entry) {
        if (!(world instanceof ServerWorld serverWorld)) {
            return;
        }

        SignHangingS2CPacket packet = new SignHangingS2CPacket(pos, entry);

        for (ServerPlayerEntity player : PlayerLookup.tracking(serverWorld, pos)) {
            ServerPlayNetworking.send(player, packet);
        }
    }
}
