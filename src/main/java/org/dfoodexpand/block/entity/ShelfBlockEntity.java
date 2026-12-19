package org.dfoodexpand.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.dfoodexpand.block.ShelfBlock;
import org.dfoodexpand.config.ModConfigs;
import org.dfoodexpand.registry.ModBlockEntityTypes;
import org.dfoodexpand.mixin.FlowerPotBlockAccessor;
import org.twcore.api.block.UpPlaceBlockEntity;
import java.util.Map;

/** Two-slot shelf inventory. Each slot stores one item; flower pots can hold a flower id. */
public class ShelfBlockEntity extends UpPlaceBlockEntity {
    private String flower0 = "";
    private String flower1 = "";
    public ShelfBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntityTypes.SHELF.get(), pos, state, 2); }
    @Override public void load(CompoundTag tag) { super.load(tag); flower0=tag.getString("Flower0"); flower1=tag.getString("Flower1"); }
    @Override protected void saveAdditional(CompoundTag tag) { super.saveAdditional(tag); tag.putString("Flower0",flower0); tag.putString("Flower1",flower1); }
    @Override public VoxelShape getContentShape(BlockState state, net.minecraft.world.level.BlockGetter world, BlockPos pos, CollisionContext context) {
        VoxelShape result=Shapes.empty(); Direction facing=getBlockState().getValue(ShelfBlock.FACING);
        for(int i=0;i<2;i++) { ItemStack stack=getItem(i); if(stack.isEmpty()) continue; BlockState shown=getInventoryBlockState(i); if(shown.isAir()) continue;
            VoxelShape shape=shown.getShape(world,pos,context).move(0,5.0/16.0,0);
            double x=(i==0?-1:1)*0.25, z=-0.25;
            switch(facing) { case SOUTH -> {x=-x;z=0.25;} case EAST -> {double t=x;x=-z;z=t;} case WEST -> {double t=x;x=z;z=-t;} default -> {} }
            result=Shapes.or(result,shape.move(x,0,z));
        } return result;
    }
    public BlockState getInventoryBlockState(int slot) {
        ItemStack stack=getItem(slot); if(stack.getItem() instanceof BlockItem bi) {
            Block block=bi.getBlock();
            if(block instanceof FlowerPotBlock && !flower(slot).isEmpty()) {
                Block flower=BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.tryParse(flower(slot)));
                Block potted=FlowerPotBlockAccessor.getContentToPotted().get(flower);
                if(potted!=null) return potted.defaultBlockState();
            }
            BlockState state=block.defaultBlockState();
            if(state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) state=state.setValue(BlockStateProperties.HORIZONTAL_FACING,getBlockState().getValue(ShelfBlock.FACING));
            return state;
        } return Blocks.AIR.defaultBlockState();
    }
    @Override public boolean isValidItem(ItemStack stack) { return ModConfigs.shelfContent().allowsItem(stack.getItem()) || (ModConfigs.shelfContent().allowFlowerPots() && isPot(stack)); }
    public boolean canInsertFlower(ItemStack stack) { return stack.getItem() instanceof BlockItem bi && FlowerPotBlockAccessor.getContentToPotted().containsKey(bi.getBlock()); }
    public boolean hasEmptyFlowerPot() { for(int i=0;i<2;i++) if(isPot(getItem(i)) && flower(i).isEmpty()) return true; return false; }
    private boolean isPot(ItemStack stack) { return stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof FlowerPotBlock; }
    private String flower(int slot) { return slot==0?flower0:flower1; }
    private void setFlower(int slot,String id) { if(slot==0) flower0=id; else flower1=id; }
    public int foundSlot() { for(int i=0;i<2;i++) if(getItem(i).isEmpty()) return i; return -1; }
    @Override public Result tryAddItem(ItemStack stack, BlockHitResult hit) {
        if(stack.isEmpty()) return Result.of(InteractionResult.PASS);
        if(canInsertFlower(stack)) {
            for(int i=0;i<2;i++) if(isPot(getItem(i)) && flower(i).isEmpty()) { setFlower(i,BuiltInRegistries.BLOCK.getKey(((BlockItem)stack.getItem()).getBlock()).toString()); markDirtyAndSync(); return Result.of(stack.copy(),InteractionResult.SUCCESS); }
            return Result.of(InteractionResult.PASS);
        }
        if(!isValidItem(stack)) return Result.of(InteractionResult.PASS);
        int slot=foundSlot(); if(slot<0) return Result.of(InteractionResult.PASS);
        ItemStack one=stack.copy(); one.setCount(1); setItem(slot,one); markDirtyAndSync(); return Result.of(one,InteractionResult.SUCCESS);
    }
    @Override public Result tryFetchItem(Player player, BlockHitResult hit) {
        for (int i = getContainerSize() - 1; i >= 0; i--) {
            ItemStack stack = getItem(i);
            if (stack.isEmpty()) continue;
            if (isPot(stack) && !flower(i).isEmpty()) {
                net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(flower(i));
                Block flowerBlock = id == null ? Blocks.AIR : BuiltInRegistries.BLOCK.get(id);
                if (flowerBlock != Blocks.AIR) {
                    ItemStack flowerStack = new ItemStack(flowerBlock);
                    giveOrDrop(player, flowerStack);
                    setFlower(i, "");
                    markDirtyAndSync();
                    return Result.of(flowerStack, InteractionResult.SUCCESS);
                }
                setFlower(i, "");
            }
            ItemStack extracted = stack.copy();
            extracted.setCount(1);
            setItem(i, ItemStack.EMPTY);
            setFlower(i, "");
            giveOrDrop(player, extracted);
            markDirtyAndSync();
            return Result.of(extracted, InteractionResult.SUCCESS);
        }
        return Result.of(InteractionResult.PASS);
    }
    private static void giveOrDrop(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }
    public java.util.List<ItemStack> getDroppedStacks() {
        java.util.List<ItemStack> drops = new java.util.ArrayList<>();
        for (int i=0;i<2;i++) {
            ItemStack stack=getItem(i);
            if (!stack.isEmpty()) {
                if (isPot(stack) && !flower(i).isEmpty()) {
                    net.minecraft.resources.ResourceLocation id=net.minecraft.resources.ResourceLocation.tryParse(flower(i));
                    Block flowerBlock=id==null?Blocks.AIR:BuiltInRegistries.BLOCK.get(id);
                    if (flowerBlock!=Blocks.AIR) drops.add(new ItemStack(flowerBlock));
                }
                drops.add(stack.copy());
            }
        }
        return drops;
    }
    @Override public net.minecraft.nbt.CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() { return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this); }
    @Override public int getMaxStackSize() { return 1; }
}
