package org.dfoodexpand.sign;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.dfoodexpand.DFoodExpand;
import org.dfoodexpand.config.ModConfigs;
import org.dfoodexpand.network.ModNetwork;
import java.util.List;

@Mod.EventBusSubscriber(modid = DFoodExpand.MOD_ID)
public final class SignHangingHandler {
    private SignHangingHandler() {}
    public static void register() { ModNetwork.register(); }
    public static boolean isHangableSign(BlockState state) { return state.is(BlockTags.WALL_SIGNS); }
    private static boolean allowed(ItemStack stack) {
        return !stack.isEmpty() && ModConfigs.signHanging().allows(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }
    @SubscribeEvent
    public static void onUse(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel(); BlockPos pos = event.getPos();
        if (!isHangableSign(level.getBlockState(pos)) || !(level.getBlockEntity(pos) instanceof SignBlockEntity sign)) return;
        Player player = event.getEntity();
        // Preserve vanilla editing when the player's hand does not meet all hanging requirements.
        ItemStack held = player.getItemInHand(event.getHand());
        ItemStack nugget = player.getOffhandItem();
        if (!allowed(held) || !nugget.is(Items.IRON_NUGGET)) return;
        boolean front = player.getDirection() == level.getBlockState(pos).getValue(net.minecraft.world.level.block.WallSignBlock.FACING);
        SignHangingEntry current = SignHanging.get(sign);
        if (current.has(front)) return;
        event.setCancellationResult(InteractionResult.SUCCESS); event.setCanceled(true);
        if (level.isClientSide) return;
        ItemStack one = held.copy(); one.setCount(1);
        SignHangingEntry updated = current.with(front, one);
        SignHanging.set(sign, updated);
        if (!player.getAbilities().instabuild) { held.shrink(1); nugget.shrink(1); }
        ModNetwork.syncSignHanging(level, pos, updated);
        level.levelEvent(2001, pos, net.minecraft.world.level.block.Block.getId(level.getBlockState(pos)));
    }
    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof Level level) || !isHangableSign(event.getState()) || !(level.getBlockEntity(event.getPos()) instanceof SignBlockEntity sign)) return;
        SignHangingEntry entry = SignHanging.get(sign); if (entry.isEmpty()) return;
        if (!event.getPlayer().getAbilities().instabuild) {
            if (!entry.front().isEmpty()) net.minecraft.world.level.block.Block.popResource(level, event.getPos(), entry.front().copy());
            if (!entry.back().isEmpty()) net.minecraft.world.level.block.Block.popResource(level, event.getPos(), entry.back().copy());
            net.minecraft.world.level.block.Block.popResource(level, event.getPos(), new ItemStack(Items.IRON_NUGGET, entry.count()));
        }
    }
}
