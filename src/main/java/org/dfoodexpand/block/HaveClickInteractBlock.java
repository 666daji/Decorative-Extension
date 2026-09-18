package org.dfoodexpand.block;


import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.state.BlockState;

public interface HaveClickInteractBlock {

    /**
     * 当玩家左键轻击方块时调用(破坏时间<=5tick)。
     * <p>此方法只会在服务端调用。</p>
     *
     * @param state     方块状态
     * @param world     世界
     * @param pos       方块坐标
     * @param player    点击方块的玩家
     * @param hand      使用的手(破坏时为主手)
     * @param direction 破坏方向
     */
    void onClickBlock(BlockState state, ServerLevel world, BlockPos pos, ServerPlayer player, InteractionHand hand, Direction direction);
}
