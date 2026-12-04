package com.heishandashu.moreswitches.client.ui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

public interface SettingsTab {
    String titleKey();

    String hintKey();

    void init(SettingsScreen var1);

    void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4);

    default boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return false;
    }

    default boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return false;
    }

    default void mouseReleased() {
    }

    default boolean keyPressed(KeyEvent event) {
        return false;
    }
}
