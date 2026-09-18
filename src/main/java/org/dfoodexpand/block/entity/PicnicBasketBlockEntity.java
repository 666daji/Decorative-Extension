package org.dfoodexpand.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.dfoodexpand.registry.ModBlockEntityTypes;

import java.util.HashMap;
import java.util.Map;

public class PicnicBasketBlockEntity extends BlockEntity implements Container {
    public static final Map<Item, Integer> CAN_PLACE_COUNT = new HashMap<>();

    protected final NonNullList<ItemStack> inventory = NonNullList.withSize(1, ItemStack.EMPTY);

    public PicnicBasketBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.PICNIC_BASKET.get(), pos, state);
    }

    public static int getCanPlaceCount(Item item) {
        return CAN_PLACE_COUNT.getOrDefault(item, 0);
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return inventory.get(0).isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot == 0 ? inventory.get(0) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (slot != 0) return ItemStack.EMPTY;
        ItemStack result = ContainerHelper.removeItem(this.inventory, slot, amount);
        if (!result.isEmpty()) this.setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot != 0) return ItemStack.EMPTY;
        ItemStack result = ContainerHelper.takeItem(this.inventory, slot);
        if (!result.isEmpty()) this.setChanged();
        return result;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot == 0) {
            inventory.set(0, stack);
            this.setChanged();
        }
    }

    @Override
    public boolean stillValid(Player player) {
        BlockPos pos = this.worldPosition;
        return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    @Override
    public void clearContent() {
        inventory.set(0, ItemStack.EMPTY);
        this.setChanged();
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        inventory.clear();
        ContainerHelper.loadAllItems(tag, inventory);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, inventory);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null) {
            level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    static {
        CAN_PLACE_COUNT.put(Items.SALMON, 6);
        CAN_PLACE_COUNT.put(Items.COOKED_SALMON, 6);
        CAN_PLACE_COUNT.put(Items.GLOW_BERRIES, 6);
        CAN_PLACE_COUNT.put(Items.CARROT, 6);
        CAN_PLACE_COUNT.put(Items.GOLDEN_CARROT, 6);
        CAN_PLACE_COUNT.put(Items.SWEET_BERRIES, 6);
        CAN_PLACE_COUNT.put(Items.BREAD, 4);
        CAN_PLACE_COUNT.put(Items.APPLE, 6);
        CAN_PLACE_COUNT.put(Items.GOLDEN_APPLE, 6);
        CAN_PLACE_COUNT.put(Items.BEETROOT, 6);
        CAN_PLACE_COUNT.put(Items.POTATO, 6);
        CAN_PLACE_COUNT.put(Items.BAKED_POTATO, 6);
        CAN_PLACE_COUNT.put(Items.COD, 6);
        CAN_PLACE_COUNT.put(Items.COOKED_COD, 6);
        CAN_PLACE_COUNT.put(Items.CHORUS_FRUIT, 6);
    }
}