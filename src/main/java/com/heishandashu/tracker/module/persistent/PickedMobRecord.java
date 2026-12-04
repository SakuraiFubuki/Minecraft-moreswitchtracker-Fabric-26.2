package com.heishandashu.tracker.module.persistent;

import com.heishandashu.tracker.net.PickedMobNetworking;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

public final class PickedMobRecord {
    private final int id;
    private final UUID uuid;
    private final Identifier dimension;
    private BlockPos pos;
    private ItemStack stack;
    private final Identifier typeId;
    private final String customName;
    private long lastSeen;

    public PickedMobRecord(int id, Mob mob, ItemStack stack, long gameTime) {
        this.id = id;
        this.uuid = mob.getUUID();
        this.dimension = mob.level().dimension().identifier();
        this.pos = mob.blockPosition();
        this.stack = stack.copy();
        this.typeId = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        this.customName = mob.hasCustomName() ? mob.getName().getString() : "";
        this.lastSeen = gameTime;
    }

    public int id() {
        return this.id;
    }

    public String label() {
        return String.format("#%05d", this.id);
    }

    public UUID uuid() {
        return this.uuid;
    }

    public Identifier dimension() {
        return this.dimension;
    }

    public BlockPos pos() {
        return this.pos;
    }

    public ItemStack stack() {
        return this.stack;
    }

    public Identifier typeId() {
        return this.typeId;
    }

    public String customName() {
        return this.customName;
    }

    public long lastSeen() {
        return this.lastSeen;
    }

    public void refresh(BlockPos newPos, long gameTime) {
        this.lastSeen = gameTime;
        if (newPos != null) {
            this.pos = newPos;
        }
    }

    public void refreshStack(ItemStack newStack) {
        if (!newStack.isEmpty()) {
            this.stack = newStack.copy();
        }
    }

    public PickedMobNetworking.PickedMobSnap snapshot() {
        return new PickedMobNetworking.PickedMobSnap(
            this.id,
            this.uuid,
            this.dimension.toString(),
            this.pos.getX() + 0.5,
            this.pos.getY(),
            this.pos.getZ() + 0.5,
            this.typeId.toString(),
            BuiltInRegistries.ITEM.getKey(this.stack.getItem()).toString(),
            this.stack.getCount(),
            this.customName
        );
    }
}
