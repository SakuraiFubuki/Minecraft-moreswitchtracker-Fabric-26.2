package com.heishandashu.tracker.module.legacy;

import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public final class TrackedDrop {
    private final UUID uuid;
    private final ItemStack stack;
    private TrackedDrop.State state = TrackedDrop.State.ALIVE;
    private int lastAge;
    private int entityId = -1;
    private ItemEntity entity;
    private Component detail;
    private boolean reported;

    public TrackedDrop(UUID uuid, ItemStack stack) {
        this.uuid = uuid;
        this.stack = stack.copy();
    }

    public UUID uuid() {
        return this.uuid;
    }

    public ItemStack stack() {
        return this.stack;
    }

    public TrackedDrop.State state() {
        return this.state;
    }

    public void state(TrackedDrop.State state) {
        this.state = state;
    }

    public int lastAge() {
        return this.lastAge;
    }

    public void lastAge(int age) {
        this.lastAge = age;
    }

    public int entityId() {
        return this.entityId;
    }

    public void entityId(int entityId) {
        this.entityId = entityId;
    }

    public ItemEntity entity() {
        return this.entity;
    }

    public void entity(ItemEntity entity) {
        this.entity = entity;
    }

    public Component detail() {
        return this.detail;
    }

    public void detail(Component detail) {
        this.detail = detail;
    }

    public boolean reported() {
        return this.reported;
    }

    public void reported(boolean reported) {
        this.reported = reported;
    }

    public boolean stillInWorld() {
        return this.state == TrackedDrop.State.ALIVE || this.state == TrackedDrop.State.PAUSED;
    }

    public static enum State {
        ALIVE,
        PAUSED,
        DESTROYED,
        TAKEN_BY_MOB,
        TAKEN_BY_PLAYER,
        MERGED,
        EXPIRED,
        UNKNOWN;
    }
}
