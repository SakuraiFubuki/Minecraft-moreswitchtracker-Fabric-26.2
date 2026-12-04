package com.heishandashu.moreswitches.client.ui;

import com.heishandashu.moreswitches.MoreSwitchesMod;
import com.heishandashu.moreswitches.client.gui.FreeGuiScale;
import com.heishandashu.moreswitches.client.gui.GuiScaleApplier;
import com.heishandashu.moreswitches.config.ModSettings;
import com.heishandashu.moreswitches.i18n.ModLang;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

final class FreeGuiScaleTab implements SettingsTab {
    private static final int PADDING_X = 24;
    private static final int LABEL_STEP = 10;
    private static final int LABEL_PAD = 2;
    private static final int ROW_HEIGHT = 20;
    private static final int PREFERRED_GAP = 12;
    private static final int MIN_GAP = 4;
    private static final int PRESET_GAP = 4;
    private static final int APPLY_WIDTH = 56;
    private static final int MIN_ROW_WIDTH = 140;
    private static final int TEXT_PRIMARY = -1;
    private static final int TEXT_HINT = -7303024;
    private static final int TEXT_ACTIVE = -8399253;
    private static final int[] VANILLA_LEVELS = new int[]{0, 1, 2, 3, 4};
    private SettingsScreen host;
    private GuiScaleSlider slider;
    private EditBox field;
    private int titleY;
    private int sliderY;
    private int presetLabelY;
    private int presetY;
    private int inputLabelY;
    private int inputY;
    private int hintY;
    private boolean showRowLabels;
    private boolean quiet;

    @Override
    public String titleKey() {
        return "moreswitchtracker.tab.display";
    }

    @Override
    public String hintKey() {
        return "moreswitchtracker.hint.display";
    }

    @Override
    public void init(SettingsScreen host) {
        this.host = host;
        this.quiet = true;

        try {
            this.buildWidgets(host);
        } finally {
            this.quiet = false;
        }
    }

    private void buildWidgets(SettingsScreen host) {
        int left = 24;
        int right = host.guiWidth() - 24;
        int width = right - left;
        if (width >= 140) {
            int rowsHeight = 60;
            int labelBlock = 36;
            int available = host.contentBottom() - host.contentTop() - 8;
            this.showRowLabels = rowsHeight + labelBlock + 8 <= available;
            int gaps = 12;
            if (this.showRowLabels) {
                gaps = Math.max(4, (available - rowsHeight - labelBlock) / 2);
                gaps = Math.min(gaps, 12);
            } else {
                gaps = Math.max(4, Math.min(12, (available - rowsHeight) / 2));
            }

            int y = host.contentTop() + 4;
            this.titleY = this.showRowLabels ? y : -1000;
            if (this.showRowLabels) {
                y += 12;
            }

            this.sliderY = y;
            y += 20 + gaps;
            this.presetLabelY = this.showRowLabels ? y : -1000;
            if (this.showRowLabels) {
                y += 12;
            }

            this.presetY = y;
            y += 20 + gaps;
            this.inputLabelY = this.showRowLabels ? y : -1000;
            if (this.showRowLabels) {
                y += 12;
            }

            this.inputY = y;
            y += 20;
            this.hintY = y + 8;
            this.addSlider(left, width);
            this.addPresets(left, width);
            this.addManualEntry(left, width);
        }
    }

    private void addSlider(int left, int width) {
        float max = Math.max(0.55F, FreeGuiScale.maxUsableScale());
        this.slider = new GuiScaleSlider(left, this.sliderY, width, 20, 0.5F, max, currentScale(), this::sliderLabel);
        this.slider.setTooltip(Tooltip.create(Component.literal(ModLang.text("moreswitchtracker.display.slider.tooltip"))));
        this.host.addTabWidget(this.slider);
    }

    private void addPresets(int left, int width) {
        int count = VANILLA_LEVELS.length;
        int buttonWidth = Math.max(24, (width - 4 * (count - 1)) / count);
        int x = left;

        for (int level : VANILLA_LEVELS) {
            Button button = Button.builder(Component.literal(presetLabel(level)), pressed -> this.useVanillaLevel(level))
                .bounds(x, this.presetY, buttonWidth, 20)
                .tooltip(
                    Tooltip.create(
                        Component.literal(
                            level == 0
                                ? ModLang.text("moreswitchtracker.display.preset.auto.tooltip")
                                : ModLang.text("moreswitchtracker.display.preset.tooltip").replace("%s", Integer.toString(level))
                        )
                    )
                )
                .build();
            this.host.addTabWidget(button);
            x += buttonWidth + 4;
        }
    }

    private void addManualEntry(int left, int width) {
        int fieldWidth = Math.max(40, width - 56 - 4);
        this.field = new EditBox(this.host.guiFont(), left, this.inputY, fieldWidth, 20, Component.literal(ModLang.text("moreswitchtracker.display.field")));
        this.field.setMaxLength(8);
        this.field.setHint(Component.literal(ModLang.text("moreswitchtracker.display.field.hint")));
        this.field.setValue(formatScale(currentScale()));
        this.field.setResponder(text -> {
            if (!this.quiet) {
                this.field.setTextColor(isParsable(text) ? -2039584 : -38037);
            }
        });
        this.host.addTabWidget(this.field);
        Button apply = Button.builder(Component.literal(ModLang.text("moreswitchtracker.display.apply")), pressed -> this.applyTypedValue())
            .bounds(left + fieldWidth + 4, this.inputY, 56, 20)
            .build();
        this.host.addTabWidget(apply);
    }

    private void applyTypedValue() {
        if (this.field != null) {
            String text = this.field.getValue().trim().replace(',', '.');

            float parsed;
            try {
                parsed = Float.parseFloat(text);
            } catch (NumberFormatException var4) {
                MoreSwitchesMod.LOGGER.info("[{}] not a GUI scale: '{}'", "moreswitchtracker", text);
                this.field.setTextColor(-38037);
                return;
            }

            if (Float.isFinite(parsed) && !(parsed <= 0.0F)) {
                this.applyFreeScale(parsed);
            } else {
                this.field.setTextColor(-38037);
            }
        }
    }

    private void useVanillaLevel(int level) {
        if (!this.quiet) {
            if (level <= 0) {
                FreeGuiScale.disable();
                ModSettings.get().setGuiScale(0.0F);
                GuiScaleApplier.requestApply();
                MoreSwitchesMod.LOGGER.info("[{}] GUI scale: back to vanilla", "moreswitchtracker");
            } else {
                this.applyFreeScale(level);
            }
        }
    }

    private void applyFreeScale(float requested) {
        if (!this.quiet) {
            float snapped = FreeGuiScale.snap(requested);
            float max = FreeGuiScale.maxUsableScale();
            float effective = Math.min(snapped, max);
            FreeGuiScale.setScale(snapped);
            ModSettings.get().setGuiScale(FreeGuiScale.requested());
            GuiScaleApplier.requestApply();
            MoreSwitchesMod.LOGGER
                .info(
                    "[{}] GUI scale: free {}x (applied {}x, window allows up to {}x)",
                    new Object[]{"moreswitchtracker", formatScale(snapped), formatScale(effective), formatScale(max)}
                );
        }
    }

    private Component sliderLabel(float scale) {
        String caption = FreeGuiScale.active()
            ? ModLang.text("moreswitchtracker.display.slider.value")
            : ModLang.text("moreswitchtracker.display.slider.vanilla");
        return Component.literal(caption.replace("%s", formatScale(scale)));
    }

    private static String presetLabel(int level) {
        return level == 0
            ? ModLang.text("moreswitchtracker.display.preset.auto")
            : ModLang.text("moreswitchtracker.display.preset.level").replace("%s", Integer.toString(level));
    }

    private static float currentScale() {
        if (FreeGuiScale.active()) {
            return FreeGuiScale.scale();
        } else {
            Minecraft minecraft = Minecraft.getInstance();
            return minecraft != null && minecraft.getWindow() != null ? minecraft.getWindow().getGuiScale() : 1.0F;
        }
    }

    private static String formatScale(float scale) {
        return String.format(Locale.ROOT, "%.2f", scale);
    }

    private static boolean isParsable(String text) {
        try {
            float value = Float.parseFloat(text.trim().replace(',', '.'));
            return Float.isFinite(value) && value > 0.0F;
        } catch (NumberFormatException var2) {
            return false;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (this.slider != null) {
            int left = 24;
            int right = this.host.guiWidth() - 24;
            if (this.showRowLabels) {
                graphics.text(this.host.guiFont(), ModLang.text("moreswitchtracker.display.slider.label"), left, this.titleY, -1);
                graphics.text(this.host.guiFont(), ModLang.text("moreswitchtracker.display.presets.label"), left, this.presetLabelY, -7303024);
                graphics.text(this.host.guiFont(), ModLang.text("moreswitchtracker.display.field.label"), left, this.inputLabelY, -7303024);
            }

            this.drawHint(graphics, left, right);
        }
    }

    private void drawHint(GuiGraphicsExtractor graphics, int left, int right) {
        if (this.hintY + 10 <= this.host.contentBottom()) {
            int maxWidth = right - left;
            String status = ModLang.text(FreeGuiScale.active() ? "moreswitchtracker.display.status.free" : "moreswitchtracker.display.status.vanilla")
                .replace("%s", formatScale(currentScale()));
            graphics.text(this.host.guiFont(), this.fit(status, maxWidth), left, this.hintY, -8399253);
            String note = ModLang.text("moreswitchtracker.display.note").replace("%s", formatScale(FreeGuiScale.maxUsableScale()));
            List<FormattedCharSequence> lines = this.host.guiFont().split(Component.literal(note), Math.max(1, maxWidth));
            int y = this.hintY + 10 + 2;

            for (int index = 0; index < lines.size() && y + 10 <= this.host.contentBottom(); index++) {
                graphics.text(this.host.guiFont(), lines.get(index), left, y, -7303024);
                y += 10;
            }
        }
    }

    private String fit(String text, int maxWidth) {
        if (this.host.guiFont().width(text) <= maxWidth) {
            return text;
        } else {
            String ellipsis = "…";
            int budget = maxWidth - this.host.guiFont().width(ellipsis);
            return budget <= 0 ? "" : this.host.guiFont().plainSubstrByWidth(text, budget) + ellipsis;
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        // 26.2 用 GLFW，event.key() 就是 GLFW 键码：257 = GLFW_KEY_ENTER，335 = GLFW_KEY_KP_ENTER。
        // （26.3 迁到 SDL 后有 shortcutKey()，26.2 没有。）
        if (this.field == null || !this.field.isFocused() || event.key() != 257 && event.key() != 335) {
            return false;
        } else {
            this.applyTypedValue();
            return true;
        }
    }

    @Override
    public void mouseReleased() {
        if (!this.quiet && this.slider != null && this.slider.consumeRelease()) {
            this.applyFreeScale(this.slider.scale());
        }
    }
}
