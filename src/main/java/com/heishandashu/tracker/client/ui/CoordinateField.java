package com.heishandashu.tracker.client.ui;

import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public final class CoordinateField {
    private static final int MAX_LENGTH = 64;
    private final EditBox box;
    private final Consumer<String> onChanged;
    private boolean suppressCallback;

    public CoordinateField(Font font, int width, Consumer<String> onChanged) {
        this.onChanged = onChanged;
        this.box = new EditBox(font, 0, 0, width, 18, Component.translatable("tracker.coord.field"));
        this.box.setMaxLength(64);
        this.box.setHint(Component.translatable("tracker.coord.field.hint"));
        this.box.setResponder(this::handleChanged);
    }

    public EditBox widget() {
        return this.box;
    }

    public String text() {
        return this.box.getValue();
    }

    public void setTextQuietly(String text) {
        if (text != null && !text.equals(this.box.getValue())) {
            this.suppressCallback = true;

            try {
                this.box.setValue(text);
            } finally {
                this.suppressCallback = false;
            }
        }
    }

    private void handleChanged(String text) {
        if (!this.suppressCallback) {
            this.onChanged.accept(text);
        }
    }
}
