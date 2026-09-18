package org.dfoodexpand.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.dfoodexpand.registry.ModEntities;

public class ChairEntity extends Entity {

    public ChairEntity(EntityType<? extends ChairEntity> type, Level world) {
        super(type, world);
        this.noPhysics = true;
        this.setInvulnerable(true);
        this.setInvisible(true);
    }

    public ChairEntity(Level world, BlockPos pos) {
        this(ModEntities.CHAIR.get(), world);
        this.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5); // 方块中心偏上
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive()) return InteractionResult.PASS; // 对应 shouldCancelInteraction
        if (this.isVehicle()) return InteractionResult.PASS;
        if (!this.level().isClientSide) {
            player.startRiding(this);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void tick() {
        super.tick();
        // 如果椅子没有乘客，自动移除（例如玩家下车后）
        if (!this.level().isClientSide && !this.isVehicle()) {
            this.discard();
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        // 乘客下车后，如果还有乘客就不移除，否则在 tick 中移除
        if (!this.level().isClientSide && !this.isVehicle()) {
            this.discard();
        }
    }

    @Override
    public double getPassengersRidingOffset() {
        return -0.3; // 原 getMountedHeightOffset
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        // 下车时让乘客回到椅子方块的位置
        BlockPos pos = this.blockPosition();
        return new Vec3(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
    }
}