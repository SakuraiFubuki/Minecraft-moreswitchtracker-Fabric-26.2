package com.heishandashu.moreswitches.totem;

import com.heishandashu.moreswitches.config.ModSettings;

public final class TotemSlots {
    public static final int HOTBAR_START = 36;
    public static final int HOTBAR_END = 44;
    public static final int OFFHAND = 45;
    public static final int SWAP_TO_OFFHAND = 40;
    public static final int HOTBAR_SIZE = 9;

    private TotemSlots() {
    }

    public static boolean enabled() {
        return ModSettings.get().isEnabled("totem_refill");
    }

    public static int menuSlotFor(int inventoryIndex) {
        return inventoryIndex >= 0 && inventoryIndex < 9 ? 36 + inventoryIndex : inventoryIndex;
    }

    public static boolean isHotbar(int inventoryIndex) {
        return inventoryIndex >= 0 && inventoryIndex < 9;
    }

    public static int stagingHotbarIndex(boolean[] hotbarOccupied) {
        for (int i = 0; i < 9; i++) {
            if (i < hotbarOccupied.length && !hotbarOccupied[i]) {
                return i;
            }
        }

        return 8;
    }
}
