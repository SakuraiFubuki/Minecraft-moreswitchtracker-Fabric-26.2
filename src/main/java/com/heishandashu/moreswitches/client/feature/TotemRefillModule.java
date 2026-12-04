package com.heishandashu.moreswitches.client.feature;

import com.heishandashu.moreswitches.MoreSwitchesMod;
import com.heishandashu.moreswitches.client.ClientTickHook;
import com.heishandashu.moreswitches.totem.TotemSlots;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class TotemRefillModule implements ClientFeature {
    private static final int RETRY_TICKS = 10;
    private boolean active;
    private int cooldown;

    @Override
    public void register(String switchId) {
        this.active = this.enabled(switchId);
        MoreSwitchesMod.LOGGER.info("[{}] switch '{}' starts {}", new Object[]{"moreswitchtracker", "totem_refill", this.active ? "on" : "off"});
        ClientTickHook.onEndTick(this::tick);
    }

    @Override
    public void onEnabledChanged(boolean enabled) {
        if (this.active != enabled) {
            this.active = enabled;
            this.cooldown = 0;
            MoreSwitchesMod.LOGGER.info("[{}] switch '{}' -> {}", new Object[]{"moreswitchtracker", "totem_refill", enabled});
        }
    }

    private void tick(Minecraft client) {
        if (this.active) {
            if (this.cooldown > 0) {
                this.cooldown--;
            } else {
                LocalPlayer player = client.player;
                if (player != null && client.gameMode != null && client.gui.screen() == null) {
                    if (player.containerMenu == player.inventoryMenu) {
                        if (!isTotem(player.getOffhandItem())) {
                            int source = findTotemSlot(player);
                            if (source < 0) {
                                this.cooldown = 10;
                            } else {
                                if (TotemSlots.isHotbar(source)) {
                                    swapWithOffhand(client, player, TotemSlots.menuSlotFor(source));
                                } else {
                                    int staging = TotemSlots.stagingHotbarIndex(hotbarOccupied(player));
                                    swapSlots(client, player, TotemSlots.menuSlotFor(source), staging);
                                    swapWithOffhand(client, player, 36 + staging);
                                }

                                this.cooldown = 10;
                            }
                        }
                    }
                }
            }
        }
    }

    private static boolean isTotem(ItemStack stack) {
        return !stack.isEmpty() && stack.is(Items.TOTEM_OF_UNDYING);
    }

    private static int findTotemSlot(LocalPlayer player) {
        for (int index = 0; index < 36; index++) {
            if (isTotem(player.getInventory().getItem(index))) {
                return index;
            }
        }

        return -1;
    }

    private static boolean[] hotbarOccupied(LocalPlayer player) {
        boolean[] occupied = new boolean[9];

        for (int index = 0; index < 9; index++) {
            occupied[index] = !player.getInventory().getItem(index).isEmpty();
        }

        return occupied;
    }

    private static void swapWithOffhand(Minecraft client, LocalPlayer player, int menuSlot) {
        client.gameMode.handleContainerInput(player.inventoryMenu.containerId, menuSlot, 40, ContainerInput.SWAP, player);
    }

    private static void swapSlots(Minecraft client, LocalPlayer player, int menuSlot, int hotbarIndex) {
        client.gameMode.handleContainerInput(player.inventoryMenu.containerId, menuSlot, hotbarIndex, ContainerInput.SWAP, player);
    }
}
